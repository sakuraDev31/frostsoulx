package dev.vxs.frostsoulx.recommendation

import dev.vxs.frostsoulx.models.MediaMetadata
import androidx.media3.common.MediaItem
import dev.vxs.frostsoulx.extensions.toMediaItem
import kotlin.random.Random

/** Candidate provenance lets Home retain section semantics instead of flattening everything. */
enum class CandidateSource { Library, Recent, ForgottenFavorite, SimilarArtist, LastFm, Transition, Discovery }

data class RecommendationCandidate(
    val track: MediaMetadata,
    val feature: SongFeatureVector,
    val source: CandidateSource,
)

/** Pure merge/filter stage shared by Home and Autoplay adapters. */
class RecommendationCandidateGenerator {
    fun generate(
        sources: List<List<RecommendationCandidate>>,
        context: RecommendationContext,
        limit: Int = 600,
        maxPerArtist: Int = 3,
    ): List<RecommendationCandidate> {
        val seen = HashSet<String>()
        val artists = HashMap<String, Int>()
        val blocked = context.queueState.explicitSongIds.toHashSet() +
            context.recentSongIds.toHashSet() +
            context.queueState.generatedSongIds.toHashSet()
        val negative = context.userProfile?.negativeSongs.orEmpty()
        return buildList {
            sources.asSequence().flatten().forEach { candidate ->
                val id = candidate.track.id
                if (id.isBlank() || id in seen || id in blocked || id in negative) return@forEach
                val artistId = candidate.feature.artistId ?: candidate.track.artists.firstOrNull()?.id
                if (artistId != null && (artists[artistId] ?: 0) >= maxPerArtist) return@forEach
                seen += id
                if (artistId != null) artists[artistId] = (artists[artistId] ?: 0) + 1
                add(candidate)
                if (size >= limit) return@buildList
            }
        }
    }
}

data class AutoplayPlan(
    val appendOnlySongIds: List<String>,
    val probabilities: List<Float>,
    val rankedCandidates: List<IntelligenceCandidateSnapshot> = emptyList(),
    val candidateSourceCounts: Map<String, Int> = emptyMap(),
    val filteringCounts: Map<String, Int> = emptyMap(),
    val energyTrajectory: List<Float> = emptyList(),
    val sequenceOptimizationResult: String? = null,
)

/**
 * Greedy look-ahead planner. It scores each next step against the evolving session, so it does not
 * independently sort by similarity and then create abrupt energy/mood/genre jumps.
 */
class RecommendationSequenceOptimizer(
    private val ranker: ProbabilisticRecommendationRanker = ProbabilisticRecommendationRanker(),
) {
    fun plan(
        candidates: List<RecommendationCandidate>,
        context: RecommendationContext,
        count: Int,
        seed: Long,
    ): AutoplayPlan {
        if (!context.autoplayEnabled || context.queueState.isLocked || count <= 0) return AutoplayPlan(emptyList(), emptyList())
        val user = context.userProfile ?: UserTasteProfile()
        val selected = ArrayList<RecommendationCandidate>(count)
        val selectedProbabilities = ArrayList<Float>(count)
        val rankedSnapshots = ArrayList<IntelligenceCandidateSnapshot>()
        val remaining = candidates.toMutableList()
        var session = context.sessionState
        val energyTrajectory = ArrayList<Float>()
        session?.currentEnergy?.let(energyTrajectory::add)
        val random = Random(seed)
        while (selected.size < count && remaining.isNotEmpty()) {
            val ranked = ranker.rank(
                candidates = remaining.map { it.feature },
                user = user,
                session = session,
                temporal = context.temporalModel,
                context = context,
                nowMs = context.sessionState?.lastEventAtMs ?: 0L,
                limit = remaining.size,
            )
            if (ranked.isEmpty()) break
            val probability = ranker.probabilities(ranked.map { it.second.rawScore })
            ranked.forEachIndexed { index, (feature, score) ->
                val candidate = remaining.firstOrNull { it.feature.songId == feature.songId }
                if (candidate != null) {
                    rankedSnapshots += IntelligenceCandidateSnapshot(
                        songId = feature.songId,
                        title = candidate.track.title,
                        artist = candidate.track.artists.firstOrNull()?.name.orEmpty(),
                        probability = probability.getOrNull(index),
                        score = score.rawScore,
                        lastFm = score.lastFm,
                        userAffinity = score.user,
                        genreCompatibility = score.genre,
                        moodCompatibility = score.mood,
                        energyTransition = score.energy,
                        temporalCompatibility = score.temporal,
                        sessionCompatibility = score.session,
                        novelty = score.novelty,
                        repetitionPenalty = score.repetitionPenalty,
                    )
                }
            }
            val chosenIndex = IntelligenceMath.sampleIndex(probability, random.nextFloat())
            val chosenId = ranked[chosenIndex].first.songId
            val chosen = remaining.firstOrNull { it.feature.songId == chosenId } ?: break
            selected += chosen
            selectedProbabilities += probability[chosenIndex]
            remaining.removeAll { it.feature.songId == chosenId }
            session = session?.updateWith(chosen.feature, session.lastEventAtMs + 1L)
            session?.currentEnergy?.let(energyTrajectory::add)
        }
        return AutoplayPlan(
            appendOnlySongIds = selected.map { it.track.id },
            probabilities = selectedProbabilities,
            rankedCandidates = rankedSnapshots,
            energyTrajectory = energyTrajectory,
            sequenceOptimizationResult = "selected=${selected.size};remaining=${remaining.size}",
        )
    }
}

/** Adapter used by the service's existing background infinite-queue job. */
class IntelligenceAutoplayCoordinator {
    private val generator = RecommendationCandidateGenerator()
    private val optimizer = RecommendationSequenceOptimizer()
    @Volatile private var _lastPlan = AutoplayPlan(emptyList(), emptyList())
    val lastPlan: AutoplayPlan get() = _lastPlan

    fun orderMediaItems(
        items: List<MediaItem>,
        context: RecommendationContext,
        seed: Long,
        additionalCandidates: List<RecommendationCandidate> = emptyList(),
        knownListenedSongIds: Set<String> = emptySet(),
    ): List<MediaItem> {
        if (items.isEmpty() && additionalCandidates.isEmpty() || !context.autoplayEnabled || context.queueState.isLocked) {
            _lastPlan = AutoplayPlan(emptyList(), emptyList())
            return items
        }
        val radioCandidates = items.mapIndexed { index, item ->
            val title = item.mediaMetadata.title?.toString().orEmpty().ifBlank { item.mediaId }
            val artist = item.mediaMetadata.artist?.toString().orEmpty()
            val normalizedArtist = artist.trim().lowercase().takeIf { it.isNotBlank() }
            RecommendationCandidate(
                track = MediaMetadata(
                    id = item.mediaId,
                    title = title,
                    artists = listOf(MediaMetadata.Artist(id = normalizedArtist ?: "unknown", name = artist)),
                    duration = (item.mediaMetadata.durationMs ?: 0L).coerceIn(0L, Int.MAX_VALUE.toLong()).toInt(),
                ),
                feature = SongFeatureVector(
                    songId = item.mediaId,
                    artistId = normalizedArtist,
                    genreDistribution = normalizedArtist?.let { mapOf(it to 1.0f) }.orEmpty(),
                    // Preserve high session-mode relevance for early tracks transitions from current song.
                    moodDistribution = mapOf("session" to (1.0f - (index * 0.03f)).coerceIn(0.35f, 1.0f)),
                ),
                source = CandidateSource.Transition,
            )
        }
        val filtered = generator.generate(
            sources = listOf(radioCandidates, additionalCandidates),
            context = context,
            limit = items.size + additionalCandidates.size,
            maxPerArtist = 3,
        )
        // Strictly separate unheard discovery tracks from already-listened tracks so radio
        // repeats don't crowd out fresh recommendations across sessions.
        val unheardPool = filtered.filter { candidate ->
            candidate.track.id !in knownListenedSongIds &&
                candidate.feature.interaction.plays == 0 &&
                candidate.feature.interaction.likes == 0
        }
        val familiarPool = filtered.filter { candidate ->
            candidate.track.id in knownListenedSongIds ||
                candidate.feature.interaction.plays > 0 ||
                candidate.feature.interaction.likes > 0
        }
        val targetDiscoveryRatio = context.explorationLevel.coerceIn(0.60f, 0.63f)
        val balancedPool =
            if (unheardPool.isNotEmpty() && familiarPool.isNotEmpty()) {
                val mixed = ArrayList<RecommendationCandidate>(filtered.size)
                var u = 0
                var f = 0
                var accumulator = 0f
                while (u < unheardPool.size || f < familiarPool.size) {
                    accumulator += targetDiscoveryRatio
                    if (accumulator >= 1f && u < unheardPool.size) {
                        mixed += unheardPool[u++]
                        accumulator -= 1f
                    } else if (f < familiarPool.size) {
                        mixed += familiarPool[f++]
                    } else if (u < unheardPool.size) {
                        mixed += unheardPool[u++]
                    }
                }
                mixed
            } else {
                filtered
            }
        val plan = optimizer.plan(balancedPool, context, count = balancedPool.size, seed = seed).copy(
            candidateSourceCounts = (radioCandidates + additionalCandidates)
                .groupingBy { it.source.name }
                .eachCount(),
            filteringCounts = mapOf("filtered" to ((radioCandidates.size + additionalCandidates.size) - filtered.size).coerceAtLeast(0)),
        )
        _lastPlan = plan
        if (plan.appendOnlySongIds.isEmpty()) return items
        val byId = items.associateBy { it.mediaId } + additionalCandidates.associate { it.track.id to it.track.toMediaItem() }
        return plan.appendOnlySongIds.mapNotNull(byId::get)
    }
}
