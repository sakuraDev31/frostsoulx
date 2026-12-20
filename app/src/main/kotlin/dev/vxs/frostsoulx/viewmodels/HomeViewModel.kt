/*
 * ArchiveTune (2026)
 * © Rukamori — github.com/rukamori
 * GPL-3.0 License | Contributors: see git history
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package dev.vxs.frostsoulx.viewmodels

import android.content.Context
import android.os.SystemClock
import androidx.compose.runtime.Immutable
import androidx.datastore.preferences.core.edit
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.common.collect.ImmutableList
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope
import dev.vxs.frostsoulx.R
import dev.vxs.frostsoulx.aicontentfilter.FilterAiContentUseCase
import dev.vxs.frostsoulx.aicontentfilter.LoadAiContentFilterPolicyUseCase
import dev.vxs.frostsoulx.aicontentfilter.ObserveAiContentFilterUseCase
import dev.vxs.frostsoulx.auth.SwitchSavedYouTubeAccountUseCase
import dev.vxs.frostsoulx.constants.AccountChannelHandleKey
import dev.vxs.frostsoulx.constants.AccountEmailKey
import dev.vxs.frostsoulx.constants.AccountNameKey
import dev.vxs.frostsoulx.constants.DataSyncIdKey
import dev.vxs.frostsoulx.constants.ContentCountryKey
import dev.vxs.frostsoulx.constants.CountryCodeToName
import dev.vxs.frostsoulx.constants.HideExplicitKey
import dev.vxs.frostsoulx.constants.HideVideoKey
import dev.vxs.frostsoulx.constants.SYSTEM_DEFAULT
import dev.vxs.frostsoulx.constants.InnerTubeCookieKey
import dev.vxs.frostsoulx.constants.QuickPicks
import dev.vxs.frostsoulx.constants.QuickPicksDisplayMode
import dev.vxs.frostsoulx.constants.QuickPicksKey
import dev.vxs.frostsoulx.constants.SpeedDialSongIdsKey
import dev.vxs.frostsoulx.constants.YtmSyncKey
import dev.vxs.frostsoulx.db.MusicDatabase
import dev.vxs.frostsoulx.db.entities.*
import dev.vxs.frostsoulx.extensions.filterBlockedArtists
import dev.vxs.frostsoulx.extensions.toEnum
import dev.vxs.frostsoulx.home.HomeAction
import dev.vxs.frostsoulx.home.HomePageCache
import dev.vxs.frostsoulx.home.HomePresentationPreferences
import dev.vxs.frostsoulx.home.HomeScreenState
import dev.vxs.frostsoulx.home.HomeUiState
import dev.vxs.frostsoulx.home.ObserveHomePresentationPreferencesUseCase
import dev.vxs.frostsoulx.innertube.YouTube
import dev.vxs.frostsoulx.innertube.models.AccountChannel
import dev.vxs.frostsoulx.innertube.models.AlbumItem
import dev.vxs.frostsoulx.innertube.models.PlaylistItem
import dev.vxs.frostsoulx.innertube.models.SongItem
import dev.vxs.frostsoulx.innertube.models.WatchEndpoint
import dev.vxs.frostsoulx.innertube.models.YTItem
import dev.vxs.frostsoulx.innertube.models.filterExplicit
import dev.vxs.frostsoulx.innertube.models.filterVideo
import dev.vxs.frostsoulx.innertube.pages.HomePage
import dev.vxs.frostsoulx.innertube.utils.completed
import dev.vxs.frostsoulx.innertube.utils.hasYouTubeLoginCookie
import dev.vxs.frostsoulx.models.SimilarRecommendation
import dev.vxs.frostsoulx.models.toMediaMetadata
import dev.vxs.frostsoulx.recommendation.OfflineRecommendationEngine
import dev.vxs.frostsoulx.recommendation.HomeChipSignals
import dev.vxs.frostsoulx.recommendation.HomeIntelligencePlanner
import dev.vxs.frostsoulx.recommendation.HomeSectionCandidate
import dev.vxs.frostsoulx.recommendation.IntelligenceChipSnapshot
import dev.vxs.frostsoulx.recommendation.IntelligenceTelemetryStore
import dev.vxs.frostsoulx.recommendation.RecommendationContext
import dev.vxs.frostsoulx.recommendation.RecommendationSignalType
import dev.vxs.frostsoulx.repository.LibraryTopMixRepository
import dev.vxs.frostsoulx.taste.GetTasteProfileUseCase
import dev.vxs.frostsoulx.taste.TasteProfile
import dev.vxs.frostsoulx.taste.affinityOf
import dev.vxs.frostsoulx.utils.SavedAccount
import dev.vxs.frostsoulx.utils.SpeedDialPinType
import dev.vxs.frostsoulx.utils.SyncUtils
import dev.vxs.frostsoulx.utils.dataStore
import dev.vxs.frostsoulx.utils.get
import dev.vxs.frostsoulx.utils.isLowDataModeActive
import dev.vxs.frostsoulx.utils.parseSpeedDialPins
import dev.vxs.frostsoulx.utils.reportException
import dev.vxs.frostsoulx.utils.toPlaybackAuthState
import timber.log.Timber
import javax.inject.Inject
import kotlin.random.Random

/** How strongly the taste profile pulls a candidate's similarity away from its source prior. */
private const val TasteBlendWeight = 0.5f

/** Extra score for candidates that match the taste profile, scaled by profile confidence. */
private const val TasteBonusWeight = 0.24f

/** Random tie-breaker so refreshes seed discovery from different favourites. */
private const val SeedJitter = 0.15f

/** Longest the pull-to-refresh indicator waits for remote shelves to settle. */
private const val RefreshSettleTimeoutMs = 15_000L

sealed interface AccountChannelsState {
    data object Loading : AccountChannelsState

    data class Success(
        val channels: AccountChannelCollection,
    ) : AccountChannelsState

    data object Empty : AccountChannelsState

    data class Error(
        val message: String,
    ) : AccountChannelsState
}

@Immutable
data class AccountChannelCollection(
    val items: List<AccountChannelUiModel>,
)

@Immutable
data class AccountChannelUiModel(
    val name: String,
    val byline: String,
    val channelHandle: String,
    val thumbnailUrl: String?,
    val dataSyncId: String,
    val isSelected: Boolean,
)

private data class HomePrimaryLocalContent(
    val quickPicks: List<Song>,
    val featuredForYou: List<Song>,
    val forThisMoment: List<Song>,
    val recentlyPlayed: List<Song>,
    val speedDialItems: List<LocalItem>,
)

private data class HomeLocalContent(
    val quickPicks: List<Song>,
    val featuredForYou: List<Song>,
    val forThisMoment: List<Song>,
    val recentlyPlayed: List<Song>,
    val speedDialItems: List<LocalItem>,
    val forgottenFavorites: List<Song>,
    val keepListening: List<LocalItem>,
    val offlineMixes: List<dev.vxs.frostsoulx.library.LibraryTopMix>,
)

private data class HomeRemoteContent(
    val homePage: HomePage?,
    val similarRecommendations: List<SimilarRecommendation>,
    val accountPlaylists: List<PlaylistItem>,
    val accountName: String,
    val accountImageUrl: String?,
)

private data class HomeContent(
    val local: HomeLocalContent,
    val remote: HomeRemoteContent,
    val newReleases: List<AlbumItem>,
    val selectedChip: HomePage.Chip?,
    val isChipLoading: Boolean,
    val chipLoadFailed: Boolean,
) {
    val hasContent: Boolean
        get() =
                selectedChip != null ||
                remote.homePage?.chips?.isNotEmpty() == true ||
                local.quickPicks.isNotEmpty() ||
                local.featuredForYou.isNotEmpty() ||
                local.forThisMoment.isNotEmpty() ||
                local.recentlyPlayed.isNotEmpty() ||
                local.speedDialItems.isNotEmpty() ||
                local.forgottenFavorites.isNotEmpty() ||
                local.keepListening.isNotEmpty() ||
                local.offlineMixes.isNotEmpty() ||
                remote.similarRecommendations.isNotEmpty() ||
                remote.accountPlaylists.isNotEmpty() ||
                newReleases.isNotEmpty() ||
                remote.homePage?.sections?.any { it.items.isNotEmpty() } == true
}

private data class HomeStateInputs(
    val content: HomeContent,
    val preferences: HomePresentationPreferences,
    val isLoading: Boolean,
    val isInitialLoadComplete: Boolean,
    val loadError: Int?,
) {
    fun toScreenState(
        isRefreshing: Boolean,
        isLoadingMore: Boolean,
    ): HomeScreenState {
        if (!content.hasContent) {
            if (loadError != null && isInitialLoadComplete) {
                return HomeScreenState.Error(loadError)
            }
            if (isLoading || !isInitialLoadComplete) {
                return HomeScreenState.Loading
            }
            return HomeScreenState.Empty
        }

        // History and pins are navigation anchors, not recommendation slots. Never let
        // discovery remove or reorder the user's recent listening history.
        val recentlyPlayed = content.local.recentlyPlayed.distinctBy { it.id }
        val keepListening = content.local.keepListening.distinctBy { it.id }
        val speedDialItems = content.local.speedDialItems.distinctBy { it.id }

        // Recommended items: Don't starve recommendations when the user listens to music.
        // Featured for you: prioritize smart picks, falling back gracefully to quick picks or recent favorites.
        val featured = (content.local.featuredForYou.distinctBy { it.id }
            .ifEmpty { content.local.quickPicks.distinctBy { it.id } }
            .ifEmpty { recentlyPlayed })
            .distinctBy { it.id }

        val featuredIds = featured.mapTo(HashSet()) { it.id }

        // For this moment: Contextual picks, avoiding direct duplicates with featured shelf
        val rawMoment = content.local.forThisMoment.distinctBy { it.id }
        val moment = rawMoment.filterNot { it.id in featuredIds }.ifEmpty { rawMoment }

        // Quick picks: User's top picks / heavy rotation
        val rawQuickPicks = content.local.quickPicks.distinctBy { it.id }
        val quickPicks = (rawQuickPicks.ifEmpty { recentlyPlayed }).distinctBy { it.id }

        // Forgotten favorites: Deep library rediscoveries
        val forgottenFavorites = content.local.forgottenFavorites.distinctBy { it.id }

        // Similar recommendations: Keep high-quality distinct items per shelf
        val similarRecommendations =
            content.remote.similarRecommendations
                .map { recommendation ->
                    recommendation.copy(
                        items = recommendation.items.distinctBy { it.id },
                    )
                }.filter { it.items.isNotEmpty() }

        return HomeScreenState.Success(
            HomeUiState(
                quickPicks = ImmutableList.copyOf(quickPicks),
                featuredForYou = ImmutableList.copyOf(featured),
                forThisMoment = ImmutableList.copyOf(moment),
                recentlyPlayed = ImmutableList.copyOf(recentlyPlayed),
                speedDialItems = ImmutableList.copyOf(speedDialItems),
                forgottenFavorites = ImmutableList.copyOf(forgottenFavorites),
                keepListening = ImmutableList.copyOf(keepListening),
                offlineMixes = ImmutableList.copyOf(content.local.offlineMixes),
                similarRecommendations = ImmutableList.copyOf(similarRecommendations),
                accountPlaylists = ImmutableList.copyOf(content.remote.accountPlaylists),
                newReleases = ImmutableList.copyOf(content.newReleases),
                homePage = content.remote.homePage,
                selectedChip = content.selectedChip,
                accountName = content.remote.accountName,
                accountImageUrl = content.remote.accountImageUrl,
                quickPicksDisplayMode = preferences.quickPicksDisplayMode,
                showCategoryChips = preferences.showCategoryChips,
                showTonalBackdrop = preferences.showTonalBackdrop,
                isRefreshing = isRefreshing,
                isLoadingMore = isLoadingMore,
                isChipLoading = content.isChipLoading,
                chipLoadFailed = content.chipLoadFailed,
            ),
        )
    }
}

@HiltViewModel
class HomeViewModel
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
        private val database: MusicDatabase,
        private val offlineMixRepository: LibraryTopMixRepository,
        private val syncUtils: SyncUtils,
        private val switchSavedYouTubeAccount: SwitchSavedYouTubeAccountUseCase,
        observeHomePresentationPreferences: ObserveHomePresentationPreferencesUseCase,
        observeAiContentFilter: ObserveAiContentFilterUseCase,
        private val loadAiContentFilterPolicy: LoadAiContentFilterPolicyUseCase,
        private val filterAiContent: FilterAiContentUseCase,
        private val getTasteProfile: GetTasteProfileUseCase,
        private val offlineRecommendationEngine: OfflineRecommendationEngine,
        private val intelligenceTelemetryStore: IntelligenceTelemetryStore,
    ) : ViewModel() {
        private val isRefreshing = MutableStateFlow(false)
        private val isLoading = MutableStateFlow(false)
        private val isInitialLoadComplete = MutableStateFlow(false)
        private val loadError = MutableStateFlow<Int?>(null)
        private val isLoadingMore = MutableStateFlow(false)

        private val quickPicksMode =
            context.dataStore.data
                .map {
                    it[QuickPicksKey].toEnum(QuickPicks.QUICK_PICKS)
                }.distinctUntilChanged()

        private val quickPicks = MutableStateFlow<List<Song>?>(null)
        private val featuredForYou = MutableStateFlow<List<Song>>(emptyList())
        private val forThisMoment = MutableStateFlow<List<Song>>(emptyList())
        private val recentlyPlayed = MutableStateFlow<List<Song>>(emptyList())
        private val speedDialItems = MutableStateFlow<List<LocalItem>>(emptyList())
        private val forgottenFavorites = MutableStateFlow<List<Song>?>(null)
        private val keepListening = MutableStateFlow<List<LocalItem>?>(null)
        private val similarRecommendations = MutableStateFlow<List<SimilarRecommendation>?>(null)
        private val accountPlaylists = MutableStateFlow<List<PlaylistItem>?>(null)
        private val newReleases = MutableStateFlow<List<AlbumItem>>(emptyList())
        private val homePage = MutableStateFlow<HomePage?>(null)
        private val selectedChip = MutableStateFlow<HomePage.Chip?>(null)
        private val isChipLoading = MutableStateFlow(false)
        private val chipLoadFailed = MutableStateFlow(false)
        private val previousHomePage = MutableStateFlow<HomePage?>(null)

        private val _allLocalItems = MutableStateFlow<List<LocalItem>>(emptyList())
        val allLocalItems: StateFlow<List<LocalItem>> = _allLocalItems.asStateFlow()
        private val _allYtItems = MutableStateFlow<List<YTItem>>(emptyList())
        val allYtItems: StateFlow<List<YTItem>> = _allYtItems.asStateFlow()

        private val _accountName = MutableStateFlow("")
        val accountName: StateFlow<String> = _accountName.asStateFlow()
        private val _accountImageUrl = MutableStateFlow<String?>(null)
        val accountImageUrl: StateFlow<String?> = _accountImageUrl.asStateFlow()
        private val _accountChannelsState = MutableStateFlow<AccountChannelsState>(AccountChannelsState.Empty)
        val accountChannelsState: StateFlow<AccountChannelsState> = _accountChannelsState.asStateFlow()

        private val presentationPreferences = observeHomePresentationPreferences()
            .onStart { emit(HomePresentationPreferences(true, QuickPicksDisplayMode.CARD, true)) }
        private val aiContentFilterSettings =
            observeAiContentFilter()
                .map { (settings, _) -> settings }
                .distinctUntilChanged()

        private val localContent =
            combine(
                combine(quickPicks, featuredForYou, forThisMoment, recentlyPlayed, speedDialItems) {
                        quickPicks: List<Song>?,
                        featuredForYou: List<Song>,
                        forThisMoment: List<Song>,
                        recentlyPlayed: List<Song>,
                        speedDialItems: List<LocalItem>,
                    ->
                    HomePrimaryLocalContent(
                        quickPicks = quickPicks.orEmpty(),
                        featuredForYou = featuredForYou,
                        forThisMoment = forThisMoment,
                        recentlyPlayed = recentlyPlayed,
                        speedDialItems = speedDialItems,
                    )
                },
                combine(forgottenFavorites, keepListening, offlineMixRepository.observePersistedTopMixes()
                    .onStart { emit(emptyList()) }
                    .catch { reportException(it); emit(emptyList()) }) {
                        forgottenFavorites: List<Song>?,
                        keepListening: List<LocalItem>?,
                        offlineMixes: List<dev.vxs.frostsoulx.library.LibraryTopMix>,
                    ->
                    Triple(forgottenFavorites.orEmpty(), keepListening.orEmpty(), offlineMixes)
                },
            ) { primary, secondary ->
                HomeLocalContent(
                    quickPicks = primary.quickPicks,
                    featuredForYou = primary.featuredForYou,
                    forThisMoment = primary.forThisMoment,
                    recentlyPlayed = primary.recentlyPlayed,
                    speedDialItems = primary.speedDialItems,
                    forgottenFavorites = secondary.first,
                    keepListening = secondary.second,
                    offlineMixes = secondary.third,
                )
            }

        private val remoteContent =
            combine(
                homePage,
                similarRecommendations,
                accountPlaylists,
                accountName,
                accountImageUrl,
            ) { homePage, similarRecommendations, accountPlaylists, accountName, accountImageUrl ->
                HomeRemoteContent(
                    homePage = homePage,
                    similarRecommendations = similarRecommendations.orEmpty(),
                    accountPlaylists = accountPlaylists.orEmpty(),
                    accountName = accountName,
                    accountImageUrl = accountImageUrl,
                )
            }

        private val homeContent =
            combine(
                localContent,
                remoteContent,
                newReleases,
                combine(selectedChip, isChipLoading, chipLoadFailed) { chip, loading, failed ->
                    Triple(chip, loading, failed)
                },
            ) { localContent, remoteContent, regionalNewReleases, chipState ->
                HomeContent(
                    local = localContent,
                    remote = remoteContent,
                    newReleases = regionalNewReleases,
                    selectedChip = chipState.first,
                    isChipLoading = chipState.second,
                    chipLoadFailed = chipState.third,
                )
            }

        val screenState: StateFlow<HomeScreenState> =
            combine(
                homeContent,
                presentationPreferences,
                isLoading,
                isInitialLoadComplete,
                loadError,
            ) { content, preferences, isLoading, isInitialLoadComplete, loadError ->
                HomeStateInputs(
                    content = content,
                    preferences = preferences,
                    isLoading = isLoading,
                    isInitialLoadComplete = isInitialLoadComplete,
                    loadError = loadError,
                )
            }.combine(
                combine(isRefreshing, isLoadingMore) { isRefreshing, isLoadingMore ->
                    isRefreshing to isLoadingMore
                },
            ) { inputs, loadingState ->
                inputs.toScreenState(
                    isRefreshing = loadingState.first,
                    isLoadingMore = loadingState.second,
                )
            }.flowOn(Dispatchers.Default).stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = HomeScreenState.Loading,
            )

        private var wasLoggedIn = false
        private var chipLoadJob: Job? = null
        private var loadMoreJob: Job? = null
        private var recommendationJob: Job? = null
        private var pageGeneration = 0
        private var previousHomeSessionSignals: Map<String, Float>? = null

        private fun filterHomeChips(chips: List<HomePage.Chip>?): List<HomePage.Chip>? =
            chips?.filter {
                (!it.endpoint?.params.isNullOrBlank() || !it.endpoint?.browseId.isNullOrBlank()) &&
                    !it.title.contains("podcasts", ignoreCase = true)
            }?.distinctBy { it.title }

        private enum class HomeCandidateSource {
            HISTORY,
            DISCOVERY,
            RELATED,
            SAME_ARTIST,
            LIBRARY,
        }

        private var discoveryAccount = ""
        private var discoveryFetchedAt = 0L
        private var discoveryCache = emptyList<SongItem>()
        private var recommendationRound = 0
        private var lastRecommendedIds = emptySet<String>()

        private data class HomeCandidate(
            val song: Song,
            val source: HomeCandidateSource,
        )

        private fun List<Song>.toQuickPickSample(): List<Song> =
            filter { song -> song.artists.none { it.blockedAt != null } }
                .distinctBy { it.id }
                .shuffled()
                .take(20)

        private fun rankHomeCandidates(
            candidates: List<HomeCandidate>,
            historyIds: Set<String>,
            recentIds: Set<String>,
            statsBySong: Map<String, SongWithStats>,
            signalsBySong: Map<String, List<RecommendationSignalEntity>>,
            taste: TasteProfile,
        ): Pair<List<Song>, List<Song>> {
            val dislikedIds =
                signalsBySong
                    .filterValues { signals -> signals.firstOrNull {
                        it.type == RecommendationSignalType.Dislike.name ||
                            it.type == RecommendationSignalType.Favorite.name
                    }?.type == RecommendationSignalType.Dislike.name }
                    .keys
            val maxPlayCount = statsBySong.values.maxOfOrNull { it.songCountListened }?.coerceAtLeast(1) ?: 1
            val round = recommendationRound++
            val tasteWeight = if (taste.isUsable) TasteBlendWeight * taste.confidence else 0f
            val ranked =
                candidates
                    .distinctBy { it.song.id }
                    .filterNot { it.song.id in dislikedIds }
                    .filterNot { candidate -> candidate.song.artists.any { it.id in taste.avoidedArtistIds } }
                    .map { candidate ->
                        val stats = statsBySong[candidate.song.id]
                        val frequency = ((stats?.songCountListened ?: 0).toFloat() / maxPlayCount).coerceIn(0f, 1f)
                        val recentPenalty = if (candidate.song.id in recentIds) 0.50f else 0f
                        val exposurePenalty = if (candidate.song.id in lastRecommendedIds) 0.45f else 0f
                        val sourcePrior =
                            when (candidate.source) {
                                HomeCandidateSource.DISCOVERY -> 0.88f
                                HomeCandidateSource.RELATED -> 1f
                                HomeCandidateSource.SAME_ARTIST -> 0.75f
                                HomeCandidateSource.HISTORY -> 0.50f
                                HomeCandidateSource.LIBRARY -> 0.30f
                            }
                        // Where a track came from is only a prior; how well it fits the listener's
                        // taste profile decides the rest.
                        val tasteFit = taste.affinityOf(candidate.song)
                        val similarity = sourcePrior * (1f - tasteWeight) + tasteFit * tasteWeight
                        val novelty = if (candidate.song.id !in historyIds && stats == null) 1f else 0.20f * (1f - frequency)
                        val feedback =
                            signalsBySong[candidate.song.id].orEmpty().take(20).sumOf { signal ->
                                when (signal.type) {
                                    RecommendationSignalType.Favorite.name -> 0.25
                                    RecommendationSignalType.Complete.name,
                                    RecommendationSignalType.Replay.name,
                                    -> 0.12
                                    RecommendationSignalType.Skip.name,
                                    RecommendationSignalType.Unlike.name,
                                    -> -0.22
                                    RecommendationSignalType.Dislike.name -> -1.0
                                    else -> 0.0
                                }
                            }.toFloat().coerceIn(-0.5f, 0.5f)
                        val contextBoost =
                            if (signalsBySong[candidate.song.id].orEmpty().any { it.contextFlags != 0 }) 0.08f else 0f
                        // Per-refresh dynamic exploration term so recommendations vary dynamically
                        val exploration = ((candidate.song.id.hashCode() xor (round * 0x45d9f3b)).ushr(1) % 1000) / 1000f
                        val score = (frequency * 0.05f) + (similarity * 0.34f) +
                            (novelty * 0.32f) + (feedback * 0.15f) + contextBoost +
                            (tasteFit * TasteBonusWeight * taste.confidence) +
                            exploration * 0.14f - recentPenalty - exposurePenalty
                        candidate to score
                    }.sortedByDescending { it.second }

            fun diversify(items: List<HomeCandidate>): List<Song> {
                val artistCounts = HashMap<String, Int>()
                return buildList {
                    items.forEach { candidate ->
                        val artistKey = candidate.song.artists.firstOrNull()?.name
                            ?.trim()?.lowercase(java.util.Locale.ROOT).orEmpty()
                        val count = artistCounts[artistKey] ?: 0
                        if (artistKey.isNotBlank() && count >= 2) return@forEach
                        artistCounts[artistKey] = count + 1
                        add(candidate.song)
                    }
                }
            }

            val fresh = ranked.filter { it.first.song.id !in historyIds }.map { it.first }
            val listened = ranked.filter { it.first.song.id in historyIds }.map { it.first }
            val featuredSize = 8
            // The Made for you banner is intentionally discovery-led: seven of eight slots
            // are unseen, taste-matched tracks and one slot is a familiar track. If one source
            // is unavailable, fill only the missing slots from the other source rather than
            // blocking the shelf on a small library.
            val newTarget = kotlin.math.ceil(featuredSize * 0.85f).toInt().coerceAtLeast(1)
            val listenedTarget = featuredSize - newTarget
            val newFeatured = diversify(fresh).take(newTarget)
            val listenedFeatured = diversify(listened)
                .filterNot { song -> song.id in newFeatured.mapTo(HashSet()) { it.id } }
                .take(listenedTarget)
            val featured = diversify(
                (newFeatured + listenedFeatured).map { song -> HomeCandidate(song, HomeCandidateSource.DISCOVERY) } +
                    ranked.map { it.first }.filterNot { candidate ->
                        candidate.song.id in (newFeatured + listenedFeatured).mapTo(HashSet()) { it.id }
                    },
            ).take(featuredSize)
            val featuredIds = featured.mapTo(HashSet()) { it.id }
            val moment = diversify(
                (fresh + ranked.map { it.first }).distinctBy { it.song.id }
                    .filterNot { it.song.id in featuredIds },
            ).take(12)
            lastRecommendedIds = (featured + moment).mapTo(HashSet()) { it.id }
            return featured to moment
        }

        private fun List<Song>.hasSameSongIdsAs(other: List<Song>): Boolean {
            if (size != other.size) return false

            val ids = HashSet<String>(size)
            for (song in this) {
                ids += song.id
            }
            for (song in other) {
                if (!ids.remove(song.id)) return false
            }
            return ids.isEmpty()
        }

        private fun Flow<List<Song>>.distinctUntilSongIdsChanged(): Flow<List<Song>> =
            distinctUntilChanged { old, new -> old.hasSameSongIdsAs(new) }

        private fun updateAllLocalItems() {
            _allLocalItems.value =
                (
                    quickPicks.value.orEmpty() +
                        featuredForYou.value +
                        forThisMoment.value +
                        recentlyPlayed.value +
                        forgottenFavorites.value.orEmpty() +
                        keepListening.value.orEmpty()
                ).filter { it is Song || it is Album }
        }

        private suspend fun quickPicksWithFallback(primary: List<Song>): List<Song> {
            val primaryPicks = primary.toQuickPickSample()
            if (primaryPicks.isNotEmpty()) return primaryPicks

            val recentPicks = database.recentSongs(limit = 60).first().toQuickPickSample()
            if (recentPicks.isNotEmpty()) return recentPicks

            return database.homeRecommendationCandidates(limit = 60).toQuickPickSample()
        }

        private fun lastListenQuickPicksFlow(): Flow<List<Song>> =
            database
                .lastEventSongId()
                .distinctUntilChanged()
                .flatMapLatest { lastSongId ->
                    flow {
                        if (!lastSongId.isNullOrBlank() && database.hasRelatedSongs(lastSongId)) {
                            val relatedSongs = database.getRelatedSongs(lastSongId).first().toQuickPickSample()
                            if (relatedSongs.isNotEmpty()) {
                                emit(relatedSongs)
                                return@flow
                            }
                        }

                        emitAll(
                            database
                                .quickPicks()
                                .distinctUntilSongIdsChanged()
                                .map { songs -> quickPicksWithFallback(songs) },
                        )
                    }
                }

        private fun observeQuickPicks() {
            viewModelScope.launch(Dispatchers.IO) {
                quickPicksMode
                    .flatMapLatest { mode ->
                        when (mode) {
                            QuickPicks.QUICK_PICKS -> {
                                database
                                    .quickPicks()
                                    .distinctUntilSongIdsChanged()
                                    .map { songs -> quickPicksWithFallback(songs) }
                            }

                            QuickPicks.LAST_LISTEN -> {
                                lastListenQuickPicksFlow()
                            }

                            QuickPicks.DONT_SHOW -> {
                                flowOf(null)
                            }
                        }
                    }.catch { throwable ->
                        reportException(throwable)
                        emit(quickPicksWithFallback(emptyList()))
                    }.collect { picks ->
                        quickPicks.value = picks
                        updateAllLocalItems()
                    }
            }
        }

        private suspend fun refreshQuickPicks() {
            val picks =
                when (quickPicksMode.first()) {
                    QuickPicks.QUICK_PICKS -> {
                        quickPicksWithFallback(database.quickPicks().first())
                    }

                    QuickPicks.LAST_LISTEN -> {
                        lastListenQuickPicksFlow().first()
                    }

                    QuickPicks.DONT_SHOW -> {
                        null
                    }
                }
            quickPicks.value = picks
            updateAllLocalItems()
        }

        private suspend fun loadSpeedDialItems() {
            val pins = parseSpeedDialPins(context.dataStore.get(SpeedDialSongIdsKey, ""))
            if (pins.isEmpty()) {
                speedDialItems.value = emptyList()
                return
            }
            val songIds = pins.filter { it.type == SpeedDialPinType.SONG }.map { it.id }
            val albumIds = pins.filter { it.type == SpeedDialPinType.ALBUM }.map { it.id }
            val artistIds = pins.filter { it.type == SpeedDialPinType.ARTIST }.map { it.id }
            val playlistIds = pins.filter { it.type == SpeedDialPinType.PLAYLIST }.map { it.id }

            val songsById = database.getSongsByIds(songIds).associateBy { it.id }
            val albumsById = albumIds.mapNotNull { id -> database.album(id).first() }.associateBy { it.id }
            val artistsById = artistIds.mapNotNull { id -> database.artist(id).first() }.associateBy { it.id }
            val playlistsById = playlistIds.mapNotNull { id -> database.getPlaylistById(id) }.associateBy { it.id }

            speedDialItems.value =
                pins
                    .mapNotNull { pin ->
                        when (pin.type.value) {
                            SpeedDialPinType.SONG.value -> songsById[pin.id]
                            SpeedDialPinType.ALBUM.value -> albumsById[pin.id]
                            SpeedDialPinType.ARTIST.value -> artistsById[pin.id]
                            SpeedDialPinType.PLAYLIST.value -> playlistsById[pin.id]
                            else -> null
                        }
                    }.filter { item ->
                        when (item) {
                            is Song -> item.artists.none { it.blockedAt != null }
                            is Album -> item.artists.none { it.blockedAt != null }
                            is Artist -> item.artist.blockedAt == null
                            else -> true
                        }
                    }
        }

        private fun observeRecentListening() {
            viewModelScope.launch(Dispatchers.IO) {
                combine(database.recentSongs(limit = 40), context.dataStore.data) { songs, preferences ->
                    songs.filter { song ->
                        song.artists.none { it.blockedAt != null } &&
                            (preferences[HideExplicitKey] != true || !song.song.explicit) &&
                            (preferences[HideVideoKey] != true || !song.song.isMusicVideo)
                    }.take(20)
                }.distinctUntilChanged().catch { reportException(it) }.collect { songs ->
                    recentlyPlayed.value = songs
                    keepListening.value = songs
                    updateAllLocalItems()
                }
            }
        }

        private suspend fun load(refreshTaste: Boolean = false) {
            if (!isLoading.compareAndSet(expect = false, update = true)) return
            loadError.value = null

            try {
                recommendationJob?.cancel()

                // Load cached home page immediately so offline mode shows chips and shelves without delay
                if (homePage.value == null) {
                    val cachedPage = HomePageCache.load(context)
                    if (cachedPage != null && homePage.value == null) {
                        withContext(Dispatchers.Main.immediate) {
                            if (homePage.value == null) {
                                if (selectedChip.value == null) homePage.value = cachedPage
                                else previousHomePage.value = cachedPage
                            }
                        }
                    }
                }

                coroutineScope {
                    // Cached/local ranking must not wait for filter downloads or YouTube.
                    launch { loadHistoryRecommendations(includeRemote = false, refreshTaste = refreshTaste) }
                    launch {
                        forgottenFavorites.value =
                            database
                                .forgottenFavorites()
                                .first()
                                .filter { song -> song.artists.none { it.blockedAt != null } }
                                .shuffled()
                                .take(20)
                    }

                    launch {
                        val page = withTimeoutOrNull(10_000L) {
                            YouTube.home().getOrNull()?.let { filteredHomePage(it, it.chips) }
                        }
                        withContext(Dispatchers.Main.immediate) {
                            if (page != null) {
                                if (selectedChip.value == null) homePage.value = page
                                else previousHomePage.value = page
                                HomePageCache.save(context, page)
                            } else if (homePage.value == null) {
                                loadError.value = R.string.error_unknown
                            }
                        }
                    }

                    launch { loadNewReleases() }
                }

                updateAllLocalItems()
                recommendationJob = viewModelScope.launch(Dispatchers.IO) {
                    try {
                        loadHistoryRecommendations(includeRemote = true, refreshTaste = refreshTaste)
                        withTimeoutOrNull(12_000L) { loadSimilarRecommendations() }
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        reportException(e)
                    }
                }

                _allYtItems.value = similarRecommendations.value?.flatMap { it.items }.orEmpty() +
                    homePage.value
                        ?.sections
                        ?.flatMap { it.items }
                        .orEmpty()

                isInitialLoadComplete.value = true
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                reportException(e)
                if (homePage.value == null) {
                    loadError.value = R.string.error_unknown
                }
            } finally {
                isInitialLoadComplete.value = true
                isLoading.value = false
            }
        }

        /** Mix fresh network discovery with bounded cached candidates, not download totals. */
        private suspend fun loadHistoryRecommendations(
            includeRemote: Boolean,
            refreshTaste: Boolean = false,
        ) {
            val fromTimeStamp = System.currentTimeMillis() - 86400000L * 30
            val hideExplicit = context.dataStore.get(HideExplicitKey, false)
            val hideVideo = context.dataStore.get(HideVideoKey, false)
            val blockedArtistIds = database.getBlockedArtistIds().toSet()
            val signalsBySong = database.recentRecommendationSignals(limit = 2_000).groupBy { it.songId }
            // Built on demand when absent, so first launch and cleared data still get a profile.
            val taste = getTasteProfile(forceRefresh = refreshTaste).getOrDefault(TasteProfile.Empty)
            val dislikedIds = signalsBySong.filterValues {
                it.firstOrNull { signal ->
                    signal.type == RecommendationSignalType.Dislike.name ||
                        signal.type == RecommendationSignalType.Favorite.name
                }?.type == RecommendationSignalType.Dislike.name
            }.keys
            fun eligible(song: Song): Boolean =
                song.id !in dislikedIds && (!hideExplicit || !song.song.explicit) &&
                    (!hideVideo || !song.song.isMusicVideo) &&
                    song.artists.none { it.blockedAt != null || it.id in blockedArtistIds }

            val recent = database.recentSongs(limit = 40).first().filter(::eligible)
            val history = (recent + database.mostPlayedSongs(fromTimeStamp, limit = 40).first())
                .filter(::eligible).distinctBy { it.id }
            val historyIds = history.mapTo(HashSet()) { it.id }
            val historyArtistIds = history.flatMapTo(HashSet()) { song -> song.artists.map { it.id } }
            val seeds = pickDiscoverySeeds(history, taste)
            val related = seeds.shuffled().take(3).flatMap { database.homeRelatedSongs(it.id) }
                .filter(::eligible).distinctBy { it.id }.take(120)
            val library = database.homeRecommendationCandidates(limit = 120).filter(::eligible)
            val liveRelated = if (includeRemote) loadLiveRelatedSongs(seeds, forceRefresh = refreshTaste) else emptyList()
            val discoveryPage = if (selectedChip.value == null) homePage.value else previousHomePage.value
            val remoteItems = if (!includeRemote) emptyList() else filterAiContent(
                (liveRelated + discoveryPage?.sections.orEmpty().flatMap { it.items }.filterIsInstance<SongItem>())
                    .distinctBy { it.id }
                    .filterNot { it.id in dislikedIds }
                    .filterExplicit(hideExplicit)
                    .filterVideo(hideVideo)
                    .filterBlockedArtists(blockedArtistIds),
                loadAiContentFilterPolicy(),
            ).filterIsInstance<SongItem>().take(96)
            // A failed/offline enrichment must not shuffle the already-visible cached picks.
            if (includeRemote && remoteItems.isEmpty()) return
            // Metadata only: these tracks are playable discoveries, not downloads. Reapply
            // current filters to cached network results before saving or showing them.
            if (remoteItems.isNotEmpty()) {
                database.withTransaction {
                    remoteItems.forEach { insert(it.toMediaMetadata()) }
                }
            }
            val discovery = if (remoteItems.isEmpty()) emptyList() else
                database.getSongsByIds(remoteItems.map { it.id }).filter(::eligible)
            val relatedIds = (related.map { it.id } + liveRelated.map { it.id }).toHashSet()
            val candidates = discovery.map {
                HomeCandidate(it, if (it.id in relatedIds) HomeCandidateSource.RELATED else HomeCandidateSource.DISCOVERY)
            } + related.map { HomeCandidate(it, HomeCandidateSource.RELATED) } +
                history.map { HomeCandidate(it, HomeCandidateSource.HISTORY) } +
                library.map { song ->
                    HomeCandidate(song, if (song.artists.any { it.id in historyArtistIds })
                        HomeCandidateSource.SAME_ARTIST else HomeCandidateSource.LIBRARY)
                }
            val recentShelfIds = recent.take(20).mapTo(HashSet()) { it.id }
            val (featured, moment) = rankHomeCandidates(
                candidates = candidates.filterNot { it.song.id in recentShelfIds },
                historyIds = historyIds,
                recentIds = recent.take(12).mapTo(HashSet()) { it.id },
                statsBySong = database.mostPlayedSongsStats(fromTimeStamp, limit = 200).first().associateBy { it.id },
                signalsBySong = signalsBySong,
                taste = taste,
            )
            currentCoroutineContext().ensureActive()
            featuredForYou.value = featured
            forThisMoment.value = moment
            updateAllLocalItems()
        }

        /**
         * Seeds live discovery from the artists the taste profile likes most, with a little random
         * jitter so consecutive refreshes explore different corners of the same taste instead of
         * replaying whatever was played last. Without a profile it falls back to history order.
         */
        private fun pickDiscoverySeeds(
            history: List<Song>,
            taste: TasteProfile,
        ): List<Song> {
            val streamable = history.filterNot { it.song.isLocal }
            val ordered =
                if (taste.isUsable) {
                    // Score once per song: a random selector inside sortedBy would break the
                    // comparator contract.
                    streamable
                        .map { song -> song to taste.affinityOf(song) + Random.nextFloat() * SeedJitter }
                        .sortedByDescending { scored -> scored.second }
                        .map { scored -> scored.first }
                } else {
                    streamable.shuffled()
                }
            return ordered.distinctBy { it.artists.firstOrNull()?.name ?: it.id }.take(12)
        }

        private suspend fun loadLiveRelatedSongs(
            seeds: List<Song>,
            forceRefresh: Boolean = false,
        ): List<SongItem> {
            val account = context.dataStore.get(DataSyncIdKey, "") + ":" +
                context.dataStore.get(AccountChannelHandleKey, "")
            if (discoveryAccount != account || forceRefresh) {
                discoveryAccount = account
                discoveryCache = emptyList()
                discoveryFetchedAt = 0L
                lastRecommendedIds = emptySet()
            }
            val now = SystemClock.elapsedRealtime()
            val ttl = if (discoveryCache.isEmpty()) 60_000L else 180_000L
            if (!forceRefresh && discoveryFetchedAt > 0L && now - discoveryFetchedAt < ttl && discoveryCache.isNotEmpty()) {
                return discoveryCache
            }
            if (seeds.isEmpty() || context.isLowDataModeActive()) return discoveryCache

            val items = ArrayList<SongItem>(96)
            // Dynamically shuffle and take up to 4 seeds to explore different facets of user taste
            val activeSeeds = seeds.shuffled().take(4)
            withTimeoutOrNull(10_000L) {
                for (seed in activeSeeds) {
                    currentCoroutineContext().ensureActive()
                    val endpoint = YouTube.next(WatchEndpoint(videoId = seed.id)).getOrNull()?.relatedEndpoint
                        ?: continue
                    val page = YouTube.related(endpoint).getOrNull() ?: continue
                    items += page.songs.shuffled().take(24)
                }
            }
            currentCoroutineContext().ensureActive()
            discoveryFetchedAt = now
            if (items.isNotEmpty()) discoveryCache = items.distinctBy { it.id }.take(96)
            return discoveryCache
        }

        private suspend fun loadSimilarRecommendations() {
            val hideExplicit = context.dataStore.get(HideExplicitKey, false)
            val hideVideo = context.dataStore.get(HideVideoKey, false)
            val blockedArtistIds = database.getBlockedArtistIds().toSet()
            val aiContentFilterPolicy = loadAiContentFilterPolicy()
            val fromTimeStamp = System.currentTimeMillis() - 86400000L * 30

            var topArtists = database
                .mostPlayedArtists(fromTimeStamp, limit = 20)
                .first()
                .filter { it.artist.blockedAt == null && it.artist.isYouTubeArtist }

            if (topArtists.size < 3) {
                topArtists = database
                    .mostPlayedArtists(0L, limit = 20)
                    .first()
                    .filter { it.artist.blockedAt == null && it.artist.isYouTubeArtist }
            }

            var topSongs = database
                .mostPlayedSongs(fromTimeStamp, limit = 20)
                .first()
                .filter { it.album != null }

            if (topSongs.size < 2) {
                topSongs = database
                    .mostPlayedSongs(0L, limit = 20)
                    .first()
                    .filter { it.album != null }
            }

            val playedSongIds = runCatching {
                database.recentSongs(limit = 100).first().map { it.id }.toSet()
            }.getOrDefault(emptySet())

            val artistRecommendations =
                topArtists
                    .shuffled()
                    .take(3)
                    .mapNotNull { artist ->
                        val items = mutableListOf<YTItem>()
                        YouTube.artist(artist.id).onSuccess { page ->
                            page.sections.forEach { section ->
                                items += section.items
                            }
                        }
                        val candidateItems = items.distinctBy { it.id }
                        val newItems = filterAiContent(
                            candidateItems
                                .filterExplicit(hideExplicit)
                                .filterVideo(hideVideo)
                                .filterBlockedArtists(blockedArtistIds)
                                .filterNot { it.id in playedSongIds },
                            aiContentFilterPolicy,
                        ).shuffled().take(12)

                        val finalItems = newItems.ifEmpty {
                            filterAiContent(
                                candidateItems
                                    .filterExplicit(hideExplicit)
                                    .filterVideo(hideVideo)
                                    .filterBlockedArtists(blockedArtistIds),
                                aiContentFilterPolicy,
                            ).shuffled().take(12)
                        }

                        SimilarRecommendation(
                            title = artist,
                            items = finalItems.ifEmpty { return@mapNotNull null },
                        )
                    }

            val songRecommendations =
                topSongs
                    .shuffled()
                    .take(2)
                    .mapNotNull { song ->
                        val endpoint =
                            YouTube.next(WatchEndpoint(videoId = song.id)).getOrNull()?.relatedEndpoint
                                ?: return@mapNotNull null
                        val page = YouTube.related(endpoint).getOrNull() ?: return@mapNotNull null
                        val newSongs = page.songs.filterNot { it.id in playedSongIds }
                        val songPool = if (newSongs.isNotEmpty()) newSongs else page.songs
                        SimilarRecommendation(
                            title = song,
                            items =
                                filterAiContent(
                                    (
                                        songPool.shuffled().take(8) +
                                            page.albums.shuffled().take(4) +
                                            page.artists.shuffled().take(4) +
                                            page.playlists.shuffled().take(4)
                                    ).filterExplicit(hideExplicit)
                                        .filterVideo(hideVideo)
                                        .filterBlockedArtists(blockedArtistIds),
                                    aiContentFilterPolicy,
                                ).shuffled().distinctBy { it.id }
                                    .ifEmpty { return@mapNotNull null },
                        )
                    }

            similarRecommendations.value = (artistRecommendations + songRecommendations).shuffled()

            _allYtItems.value = similarRecommendations.value?.flatMap { it.items }.orEmpty() +
                homePage.value
                    ?.sections
                    ?.flatMap { it.items }
                    .orEmpty()
        }

        private fun clearAccountData() {
            _accountName.value = ""
            _accountImageUrl.value = null
            accountPlaylists.value = null
            _accountChannelsState.value = AccountChannelsState.Empty
        }

        private fun prepareYouTubeAccount(cookie: String): Boolean =
            try {
                YouTube.cookie = cookie
                true
            } catch (e: Exception) {
                Timber.e(e, "Failed to set YouTube cookie")
                false
            }

        private suspend fun refreshAccountIdentity() {
            _accountName.value = ""
            _accountImageUrl.value = null
            _accountChannelsState.value = AccountChannelsState.Loading

            try {
                YouTube
                    .accountInfo()
                    .onSuccess { info ->
                        _accountName.value = info.name
                        _accountImageUrl.value = info.thumbnailUrl
                    }.onFailure { error ->
                        Timber.w(error, "Failed to fetch account info")
                    }

                YouTube
                    .accountChannels()
                    .onSuccess { channels ->
                        _accountChannelsState.value = channels
                            .map { it.toUiModel() }
                            .takeIf { it.size > 1 }
                            ?.let { AccountChannelsState.Success(AccountChannelCollection(it)) }
                            ?: AccountChannelsState.Empty
                    }.onFailure { error ->
                        Timber.w(error, "Failed to fetch account channels")
                        reportException(error)
                        _accountChannelsState.value = AccountChannelsState.Error(error.message.orEmpty())
                    }
            } catch (e: CancellationException) {
                _accountChannelsState.value = AccountChannelsState.Empty
                throw e
            } catch (e: Exception) {
                Timber.e(e, "Exception fetching account info")
                reportException(e)
                _accountChannelsState.value = AccountChannelsState.Error(e.message.orEmpty())
            }
        }

        private fun AccountChannel.toUiModel(): AccountChannelUiModel =
            AccountChannelUiModel(
                name = name,
                byline = byline.orEmpty(),
                channelHandle = channelHandle.orEmpty(),
                thumbnailUrl = thumbnailUrl,
                dataSyncId = dataSyncId,
                isSelected = isSelected,
            )

        private suspend fun refreshAccountPlaylistsInternal() {
            try {
                YouTube
                    .library("FEmusic_liked_playlists")
                    .completed()
                    .onSuccess {
                        val lists =
                            it.items.filterIsInstance<PlaylistItem>().filterNot { playlist ->
                                playlist.id == "SE"
                            }
                        accountPlaylists.value = lists
                    }.onFailure { error ->
                        if (error is CancellationException) throw error
                        Timber.w(error, "Failed to fetch account playlists")
                    }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Timber.e(e, "Exception fetching account playlists")
            }
        }

        private suspend fun filteredHomePage(page: HomePage, chips: List<HomePage.Chip>?): HomePage {
            val hideExplicit = context.dataStore.get(HideExplicitKey, false)
            val hideVideo = context.dataStore.get(HideVideoKey, false)
            val blockedArtistIds = database.getBlockedArtistIds().toSet()
            val policy = loadAiContentFilterPolicy()
            val filteredSections = page.sections.map { section ->
                section.copy(items = filterAiContent(
                    section.items.filterExplicit(hideExplicit).filterVideo(hideVideo)
                        .filterBlockedArtists(blockedArtistIds), policy,
                ))
            }.filter { it.items.isNotEmpty() }
            val filteredChips = filterHomeChips(chips)

            // Some YouTube responses contain a valid chip/section payload while the
            // content-policy pass cannot classify any of its items. Keeping the page
            // structure in that case is preferable to silently removing the whole
            // top chip row and every remote shelf from Home. Normal filtering still
            // applies whenever at least one usable remote section survives.
            val safeSections = if (filteredSections.isNotEmpty() || page.sections.none { it.items.isNotEmpty() }) {
                filteredSections
            } else {
                page.sections.filter { it.items.isNotEmpty() }
            }
            val safeChips = if (!filteredChips.isNullOrEmpty() || chips.isNullOrEmpty()) {
                filteredChips
            } else {
                chips.distinctBy { it.title }
            }
            val profile = getTasteProfile(forceRefresh = false).getOrNull()
            val sessionSignals = intelligenceTelemetryStore.snapshot.value.let { snapshot ->
                snapshot.moodDistribution + snapshot.genreDistribution
            }.takeIf { it.isNotEmpty() }
            val longTermSignals = buildMap {
                profile?.topArtists?.forEach { artist -> put(artist.name, artist.share) }
                profile?.dominantTraits?.forEachIndexed { index, trait ->
                    put(trait.name.replace('_', ' '), 1f - index * 0.1f)
                }
            }
            val chipScores = HomeIntelligencePlanner.scoreChips(
                candidates = safeChips.orEmpty().map { it.title },
                signals = HomeChipSignals(
                    longTerm = longTermSignals,
                    currentSession = sessionSignals.orEmpty(),
                    previousSession = previousHomeSessionSignals,
                ),
                limit = safeChips.orEmpty().size.coerceAtLeast(5),
            )
            if (sessionSignals != null) previousHomeSessionSignals = sessionSignals
            val chipsByTitle = safeChips.orEmpty().associateBy { it.title.trim().lowercase() }
            val plannedChips = buildList {
                val prioritized = chipScores.mapNotNull { chipsByTitle[it.title.trim().lowercase()] }
                addAll(prioritized)
                safeChips.orEmpty().forEach { chip ->
                    if (none { it.title.equals(chip.title, ignoreCase = true) }) {
                        add(chip)
                    }
                }
            }.ifEmpty { safeChips.orEmpty() }
            val sectionPlan = HomeIntelligencePlanner.planSections(
                safeSections.mapIndexed { sectionIndex, section ->
                    val relatedChip = chipScores.firstOrNull { score ->
                        section.title.contains(score.title, ignoreCase = true) || score.title.contains(section.title, ignoreCase = true)
                    }
                    HomeSectionCandidate(
                        id = section.endpoint?.browseId ?: section.title,
                        title = section.title,
                        // Avoid grouping all shelves as "FEmusic_home" which causes the planner
                        // to suppress shelves after 2 sections as duplicates.
                        source = section.endpoint?.browseId?.takeIf { it != "FEmusic_home" } ?: "home_section_$sectionIndex",
                        itemCount = section.items.size,
                        longTermAffinity = relatedChip?.longTerm ?: profile?.confidence ?: 0.5f,
                        currentSessionCompatibility = relatedChip?.currentSession ?: 0.5f,
                        freshness = if (section.title.contains("new", true) || section.title.contains("discover", true)) 0.8f else 0.5f,
                        novelty = if (section.title.contains("discover", true) || section.title.contains("similar", true)) 0.8f else 0.4f,
                        recentEngagement = if (section.title.contains("recent", true) || section.title.contains("continue", true)) 0.8f else 0.4f,
                        discoveryValue = if (section.title.contains("new", true) || section.title.contains("discover", true)) 0.8f else 0.5f,
                    )
                },
                maxSections = safeSections.size,
            )
            val scoreBySection = sectionPlan.selected.associate { it.id to it.selectionScore }
            intelligenceTelemetryStore.publish(
                intelligenceTelemetryStore.snapshot.value.copy(
                    homeChipScores = chipScores.map { score ->
                        IntelligenceChipSnapshot(score.title, score.longTerm, score.currentSession, score.previousSession, score.finalScore)
                    },
                    selectedHomeSections = sectionPlan.selected.map { it.title },
                    suppressedHomeSections = sectionPlan.suppressed.map { it.title },
                    homeContentScores = scoreBySection,
                ),
            )
            val plannedSections = buildList {
                val prioritized = sectionPlan.selected.mapNotNull { planned ->
                    safeSections.firstOrNull { it.title == planned.title }
                }
                addAll(prioritized)
                safeSections.forEach { section ->
                    if (none { it.title == section.title }) {
                        add(section)
                    }
                }
            }.ifEmpty { safeSections }
            return page.copy(chips = plannedChips, sections = plannedSections)
        }

        private fun loadMoreYouTubeItems(continuation: String?) {
            val page = homePage.value ?: return
            if (continuation == null || continuation != page.continuation ||
                isLoadingMore.value || isChipLoading.value || chipLoadFailed.value || isRefreshing.value) return
            val generation = pageGeneration
            isLoadingMore.value = true
            loadMoreJob = viewModelScope.launch {
                try {
                    val nextPage = withContext(Dispatchers.IO) {
                        withTimeoutOrNull(10_000L) {
                            YouTube.home(continuation).getOrNull()?.let { filteredHomePage(it, page.chips) }
                        }
                    } ?: return@launch
                    currentCoroutineContext().ensureActive()
                    if (generation != pageGeneration || homePage.value !== page) return@launch
                    val combinedPage = nextPage.copy(sections = page.sections + nextPage.sections)
                    homePage.value = combinedPage
                    updateAllYtItems()
                    if (selectedChip.value == null) {
                        HomePageCache.save(context, combinedPage)
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    reportException(e)
                } finally {
                    if (generation == pageGeneration) isLoadingMore.value = false
                }
            }
        }

        private fun updateAllYtItems() {
            _allYtItems.value = (similarRecommendations.value.orEmpty().flatMap { it.items } +
                homePage.value?.sections.orEmpty().flatMap { it.items }).distinctBy { it.id }
        }

        private fun toggleChip(chip: HomePage.Chip?, force: Boolean = false) {
            if (chip != null && chip.endpoint?.params.isNullOrBlank()) return
            if (!force && chip?.endpoint == selectedChip.value?.endpoint && !chipLoadFailed.value) return
            val generation = ++pageGeneration
            chipLoadJob?.cancel()
            loadMoreJob?.cancel()
            isLoadingMore.value = false
            chipLoadFailed.value = false
            if (chip == null) {
                previousHomePage.value?.let { homePage.value = it }
                previousHomePage.value = null
                selectedChip.value = null
                isChipLoading.value = false
                updateAllYtItems()
                return
            }
            if (selectedChip.value == null) previousHomePage.value = homePage.value
            // Highlight immediately; the UI keeps the chip row mounted while loading.
            isChipLoading.value = true
            selectedChip.value = chip
            val chips = previousHomePage.value?.chips ?: homePage.value?.chips
            chipLoadJob = viewModelScope.launch {
                try {
                    val page = withContext(Dispatchers.IO) {
                        withTimeoutOrNull(10_000L) {
                            YouTube.home(params = chip.endpoint?.params).getOrNull()?.let {
                                filteredHomePage(it, chips)
                            }
                        }
                    }
                    currentCoroutineContext().ensureActive()
                    if (generation != pageGeneration) return@launch
                    if (page == null) chipLoadFailed.value = true
                    else {
                        homePage.value = page
                        updateAllYtItems()
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    if (generation == pageGeneration) chipLoadFailed.value = true
                    reportException(e)
                } finally {
                    if (generation == pageGeneration) isChipLoading.value = false
                }
            }
        }

        fun onAction(action: HomeAction) {
            when (action) {
                HomeAction.Refresh -> refresh()
                is HomeAction.SelectChip -> toggleChip(action.chip)
                is HomeAction.LoadMore -> loadMoreYouTubeItems(action.continuation)
            }
        }

        private fun refresh() {
            selectedChip.value?.let { toggleChip(it, force = true); return }
            if (isRefreshing.value) return
            ++pageGeneration
            loadMoreJob?.cancel()
            isLoadingMore.value = false
            isRefreshing.value = true
            viewModelScope.launch(Dispatchers.IO) {
                try {
                    // A load already in flight (start-up, AI-filter change) makes load() bail out,
                    // which used to swallow the pull entirely. Let it finish, then refresh for real.
                    withTimeoutOrNull(RefreshSettleTimeoutMs) { isLoading.first { loading -> !loading } }
                    supervisorScope {
                        launch {
                            load(refreshTaste = true)
                            // load() hands remote enrichment to recommendationJob; keep the
                            // indicator up until those shelves settle instead of dropping it early.
                            withTimeoutOrNull(RefreshSettleTimeoutMs) { recommendationJob?.join() }
                        }
                        launch { refreshQuickPicks() }
                        // Daily Mix / Random Discovery used to wait for a WorkManager job that is
                        // deferred while the battery is low. Regenerate them in-process so a pull
                        // visibly changes them; the taste profile was just rebuilt by load().
                        launch {
                            offlineRecommendationEngine.refresh(
                                context = currentRecommendationContext(),
                                forceTasteRefresh = false,
                            )
                        }
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    reportException(e)
                } finally {
                    isRefreshing.value = false
                }
            }
        }

        private suspend fun loadNewReleases() {
            try {
                val configuredCountry = context.dataStore.get(ContentCountryKey, SYSTEM_DEFAULT)
                val resolvedCountry =
                    configuredCountry.takeIf { it != SYSTEM_DEFAULT && it in CountryCodeToName }
                        ?: java.util.Locale.getDefault().country.takeIf { it in CountryCodeToName }
                        ?: "US"
                if (YouTube.locale.gl != resolvedCountry) {
                    YouTube.locale = YouTube.locale.copy(gl = resolvedCountry)
                }
                val fetched = withTimeoutOrNull(10_000L) {
                    YouTube.newReleaseAlbums().getOrNull()
                } ?: return
                val blockedArtistIds = database.getBlockedArtistIds().toSet()
                val aiContentFilterPolicy = loadAiContentFilterPolicy()
                val filtered =
                    filterAiContent(
                        fetched
                            .filterExplicit(context.dataStore.get(HideExplicitKey, false))
                            .filterVideo(context.dataStore.get(HideVideoKey, false))
                            .filterBlockedArtists(blockedArtistIds),
                        aiContentFilterPolicy,
                    ).distinctBy { it.id }
                if (filtered.isNotEmpty()) {
                    newReleases.value = filtered
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                reportException(e)
            }
        }

        private fun currentRecommendationContext(): RecommendationContext {
            val now = java.time.LocalDateTime.now()
            return RecommendationContext(
                hourOfDay = now.hour,
                dayOfWeek = now.dayOfWeek.value,
                isHeadphones = false,
                isBluetooth = false,
                isCharging = false,
                isOffline = false,
            )
        }

        fun switchToAccount(
            account: SavedAccount,
            forceSyncOnSwitch: Boolean,
        ) {
            viewModelScope.launch(Dispatchers.IO) {
                try {
                    val authState = switchSavedYouTubeAccount(account).getOrThrow()

                    if (forceSyncOnSwitch && account.ytmSync && authState.hasLoginCookie) {
                        syncUtils.performFullSync(authoritative = true)
                    }
                } catch (e: Exception) {
                    Timber.e(e, "Error switching account")
                    reportException(e)
                }
            }
        }

        fun switchToAccountChannel(
            channel: AccountChannelUiModel,
            forceSyncOnSwitch: Boolean,
        ) {
            if (channel.dataSyncId.isBlank()) return

            viewModelScope.launch(Dispatchers.IO) {
                try {
                    _accountChannelsState.value = AccountChannelsState.Loading

                    context.dataStore.edit { preferences ->
                        preferences[DataSyncIdKey] = channel.dataSyncId
                        preferences[AccountNameKey] = channel.name
                        preferences[AccountChannelHandleKey] = channel.channelHandle
                        if (channel.byline.contains("@")) {
                            preferences[AccountEmailKey] = channel.byline
                        }
                    }

                    val authState =
                        context.dataStore.data
                            .first()
                            .toPlaybackAuthState()
                    YouTube.authState = authState

                    supervisorScope {
                        launch { refreshAccountIdentity() }
                        launch { refreshAccountPlaylistsInternal() }
                    }

                    if (forceSyncOnSwitch && context.dataStore.get(YtmSyncKey, true) && authState.hasLoginCookie) {
                        syncUtils.performFullSync(authoritative = true)
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Timber.e(e, "Error switching account channel")
                    reportException(e)
                    _accountChannelsState.value = AccountChannelsState.Error(e.message.orEmpty())
                }
            }
        }

        init {
            observeRecentListening()
            observeQuickPicks()

            viewModelScope.launch(Dispatchers.IO) {
                load()
            }

            viewModelScope.launch(Dispatchers.IO) {
                aiContentFilterSettings
                    .drop(1)
                    .collectLatest {
                        isLoading.filter { loading -> !loading }.first()
                        load()
                    }
            }

            viewModelScope.launch(Dispatchers.IO) {
                context.dataStore.data
                    .map { it[ContentCountryKey] ?: SYSTEM_DEFAULT }
                    .distinctUntilChanged()
                    .drop(1)
                    .collectLatest {
                        loadNewReleases()
                    }
            }

            viewModelScope.launch(Dispatchers.IO) {
                context.dataStore.data
                    .map { it[SpeedDialSongIdsKey].orEmpty() }
                    .distinctUntilChanged()
                    .collect {
                        loadSpeedDialItems()
                    }
            }

            viewModelScope.launch(Dispatchers.IO) {
                kotlinx.coroutines.delay(3000)

                syncUtils.cleanupDuplicatePlaylists()
            }

            viewModelScope.launch(Dispatchers.IO) {
                context.dataStore.data
                    .map { it[InnerTubeCookieKey] }
                    .distinctUntilChanged()
                    .collect { cookie ->
                        try {
                            val isLoggedIn = hasYouTubeLoginCookie(cookie)
                            val loginTransition = isLoggedIn && !wasLoggedIn
                            wasLoggedIn = isLoggedIn

                            if (isLoggedIn && cookie != null && cookie.isNotEmpty()) {
                                if (!prepareYouTubeAccount(cookie)) {
                                    clearAccountData()
                                    return@collect
                                }

                                supervisorScope {
                                    kotlinx.coroutines.delay(100)
                                    launch { refreshAccountIdentity() }
                                    launch { refreshAccountPlaylistsInternal() }
                                }

                                if (loginTransition) {
                                    launch {
                                        try {
                                            if (context.dataStore.get(YtmSyncKey, true)) {
                                                syncUtils.performFullSync()
                                            }
                                        } catch (e: Exception) {
                                            Timber.e(e, "Error during login-triggered sync")
                                            reportException(e)
                                        }
                                    }
                                }
                            } else {
                                clearAccountData()
                            }
                        } catch (e: CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            Timber.e(e, "Error processing cookie change")
                            clearAccountData()
                        }
                    }
            }
        }
    }
