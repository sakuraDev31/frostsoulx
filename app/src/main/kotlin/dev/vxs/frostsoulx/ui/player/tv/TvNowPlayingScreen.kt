/*
 * ArchiveTune (2026)
 * © Rukamori — github.com/rukamori
 * GPL-3.0 License | Contributors: see git history
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package dev.vxs.frostsoulx.ui.player.tv

import android.view.KeyEvent.KEYCODE_DPAD_LEFT
import android.view.KeyEvent.KEYCODE_DPAD_RIGHT
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.Player
import coil3.compose.AsyncImage
import dagger.hilt.android.EntryPointAccessors
import dev.vxs.frostsoulx.LocalDatabase
import dev.vxs.frostsoulx.R
import dev.vxs.frostsoulx.constants.AutoLoadMoreKey
import dev.vxs.frostsoulx.constants.StereoSurroundEnabledKey
import dev.vxs.frostsoulx.constants.TranslateLyricsKey
import dev.vxs.frostsoulx.db.entities.codecLabel
import dev.vxs.frostsoulx.db.entities.formattedBitrate
import dev.vxs.frostsoulx.db.entities.formattedFileSize
import dev.vxs.frostsoulx.db.entities.formattedSampleRate
import dev.vxs.frostsoulx.di.LyricsHelperEntryPoint
import dev.vxs.frostsoulx.extensions.metadata
import dev.vxs.frostsoulx.extensions.toMediaItem
import dev.vxs.frostsoulx.extensions.togglePlayPause
import dev.vxs.frostsoulx.innertube.YouTube
import dev.vxs.frostsoulx.innertube.models.WatchEndpoint
import dev.vxs.frostsoulx.models.MediaMetadata
import dev.vxs.frostsoulx.models.toMediaMetadata
import dev.vxs.frostsoulx.playback.PlayerConnection
import dev.vxs.frostsoulx.playback.queues.YouTubeQueue
import dev.vxs.frostsoulx.ui.player.frostsoul.FSAlbumArt
import dev.vxs.frostsoulx.ui.player.frostsoul.VinylFluidGlow
import dev.vxs.frostsoulx.ui.player.frostsoul.ensureDistinctGlowPair
import dev.vxs.frostsoulx.ui.player.frostsoul.glowTone
import dev.vxs.frostsoulx.ui.player.frostsoul.rememberFrostSoulPalette
import dev.vxs.frostsoulx.utils.rememberPreference
import dev.vxs.frostsoulx.viewmodels.LyricsMenuViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext

private data class TvSimilarFeed(
    val isLoading: Boolean = true,
    val similarTracks: List<MediaMetadata> = emptyList(),
    val albumTracks: List<MediaMetadata> = emptyList(),
)

/**
 * Landscape Smart TV Now Playing screen adapted from the FrostSoulX vinyl player design:
 * animated fluid glow backdrop, smoked vinyl turntable with tonearm, codec quality pills,
 * floating frosted Lyrics / Similar & Info / Playing / Up Next tabs, bottom frosted control
 * dock, and D-pad-friendly overlay pages (Spatial Audio, More Options, Sleep Timer, Offset,
 * Translate).
 */
@Composable
internal fun TvNowPlayingScreen(
    playerConnection: PlayerConnection,
    onDismiss: () -> Unit,
    onOpenAlbum: (String) -> Unit = {},
    onOpenArtist: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var activeOverlay by remember { mutableStateOf(TvPlayerOverlayPage.NONE) }
    BackHandler(enabled = activeOverlay == TvPlayerOverlayPage.NONE, onBack = onDismiss)

    val mediaMetadata by playerConnection.mediaMetadata.collectAsStateWithLifecycle()
    val currentSong by playerConnection.currentSong.collectAsState(initial = null)
    val currentFormat by playerConnection.currentFormat.collectAsState(initial = null)
    val isPlaying by playerConnection.isPlaying.collectAsStateWithLifecycle()
    val canSkipPrevious by playerConnection.canSkipPrevious.collectAsStateWithLifecycle()
    val canSkipNext by playerConnection.canSkipNext.collectAsStateWithLifecycle()
    val repeatMode by playerConnection.repeatMode.collectAsStateWithLifecycle()
    val shuffleEnabled by playerConnection.shuffleModeEnabled.collectAsStateWithLifecycle()
    val playbackParameters by playerConnection.playbackParameters.collectAsStateWithLifecycle()
    val queueWindows by playerConnection.queueWindows.collectAsStateWithLifecycle()
    val currentMediaItemIndex by playerConnection.currentMediaItemIndex.collectAsStateWithLifecycle()
    val userQueuedIds by playerConnection.service.userQueuedMediaIds.collectAsStateWithLifecycle()

    val (autoLoadMore, onAutoLoadMoreChange) = rememberPreference(AutoLoadMoreKey, defaultValue = true)
    val (spatialEnabled) = rememberPreference(StereoSurroundEnabledKey, defaultValue = false)
    val (showTranslation, onShowTranslationChange) = rememberPreference(TranslateLyricsKey, defaultValue = false)
    var showRomanization by remember { mutableStateOf(false) }

    val lyricsMenuViewModel: LyricsMenuViewModel = hiltViewModel()
    val database = LocalDatabase.current
    val applicationContext = LocalContext.current.applicationContext
    val lyricsEngine = remember(applicationContext) {
        EntryPointAccessors
            .fromApplication(applicationContext, LyricsHelperEntryPoint::class.java)
            .lyricsSynchronizationEngine()
    }
    val lyricsDocument by lyricsEngine.documentState.collectAsState()
    val lyricsSyncState by lyricsEngine.state.collectAsState()
    val lyricLines = lyricsDocument?.original?.lines.orEmpty()
    val translationLines = lyricsDocument?.translation?.lines.orEmpty()
    val romanizationLines = lyricsDocument?.romanization?.lines.orEmpty()
    val activeLyricIndex = lyricsSyncState.currentLineIndex.takeIf { it in lyricLines.indices } ?: -1
    val currentLyricsOffsetMs = lyricsDocument?.offsetMs ?: 0L

    // 0 = Lyrics, 1 = Similar & Info, 2 = Playing (app queue), 3 = Up Next (user priority queue)
    var activeTab by remember { mutableIntStateOf(0) }
    var positionMs by remember { mutableLongStateOf(0L) }
    var durationMs by remember { mutableLongStateOf(0L) }
    var sleepTimerRemainingMs by remember { mutableLongStateOf(0L) }
    val sleepTimer = playerConnection.service.sleepTimer
    val sleepTimerLabel = when {
        sleepTimer.pauseWhenSongEnd -> "End"
        sleepTimer.triggerTime > 0L && sleepTimerRemainingMs > 0L -> {
            val mins = ((sleepTimerRemainingMs + 59_999L) / 60_000L).toInt().coerceAtLeast(1)
            "${mins}m"
        }
        else -> null
    }

    val indexedQueue = remember(queueWindows, currentMediaItemIndex, userQueuedIds) {
        queueWindows.mapIndexedNotNull { index, window ->
            val item = window.mediaItem.metadata ?: return@mapIndexedNotNull null
            Triple(index, item, item.id in userQueuedIds)
        }
    }
    val appQueue = remember(indexedQueue, currentMediaItemIndex) {
        indexedQueue.filter { (index, _, isUser) ->
            (currentMediaItemIndex >= 0 && index <= currentMediaItemIndex) || !isUser
        }
    }
    val upNextQueue = remember(indexedQueue, currentMediaItemIndex) {
        indexedQueue.filter { (index, _, isUser) ->
            (currentMediaItemIndex < 0 || index > currentMediaItemIndex) && isUser
        }
    }
    val shownQueue = if (activeTab == 3) upNextQueue else appQueue

    // Load Similar & Info lazily when track changes
    val currentTrackId = mediaMetadata?.id.orEmpty()
    val currentAlbumId = mediaMetadata?.album?.id.orEmpty()
    val similarFeed by produceState(
        initialValue = TvSimilarFeed(isLoading = true),
        key1 = currentTrackId,
        key2 = currentAlbumId,
    ) {
        if (currentTrackId.isBlank()) {
            value = TvSimilarFeed(isLoading = false)
            return@produceState
        }
        value = withContext(Dispatchers.IO) {
            coroutineScope {
                val relatedDeferred = async {
                    runCatching {
                        val next = YouTube.next(WatchEndpoint(videoId = currentTrackId)).getOrNull()
                        val related = next?.relatedEndpoint?.let { ep ->
                            YouTube.related(ep).getOrNull()?.songs.orEmpty()
                        }.orEmpty()
                        (related + next?.items.orEmpty())
                            .distinctBy { it.id }
                            .filter { it.id != currentTrackId }
                            .take(18)
                            .map { it.toMediaMetadata() }
                    }.getOrDefault(emptyList())
                }
                val albumDeferred = async {
                    if (currentAlbumId.isBlank()) {
                        emptyList()
                    } else {
                        runCatching {
                            val remote = YouTube.album(currentAlbumId).getOrNull()?.songs
                                ?.map { it.toMediaMetadata() }
                                .orEmpty()
                            remote.ifEmpty {
                                database.albumSongs(currentAlbumId).firstOrNull()
                                    ?.map { it.toMediaMetadata() }
                                    .orEmpty()
                            }.filter { it.id != currentTrackId }
                        }.getOrDefault(emptyList())
                    }
                }
                TvSimilarFeed(
                    isLoading = false,
                    similarTracks = relatedDeferred.await(),
                    albumTracks = albumDeferred.await(),
                )
            }
        }
    }

    val playPauseFocusRequester = remember { FocusRequester() }
    val spatialPillFocusRequester = remember { FocusRequester() }
    val sleepPillFocusRequester = remember { FocusRequester() }
    val offsetPillFocusRequester = remember { FocusRequester() }
    val translatePillFocusRequester = remember { FocusRequester() }
    val morePillFocusRequester = remember { FocusRequester() }
    var lastOverlayPage by remember { mutableStateOf(TvPlayerOverlayPage.NONE) }
    var previousOverlay by remember { mutableStateOf(TvPlayerOverlayPage.NONE) }
    // +1 = Next (slides right -> left), -1 = Previous (slides left -> right)
    var discSlideDirection by remember { mutableIntStateOf(1) }
    var lastQueueIndex by remember { mutableIntStateOf(currentMediaItemIndex) }
    val lyricsListState = rememberLazyListState()
    val queueListState = rememberLazyListState()

    LaunchedEffect(currentMediaItemIndex) {
        if (lastQueueIndex >= 0 && currentMediaItemIndex >= 0 && currentMediaItemIndex != lastQueueIndex) {
            discSlideDirection = if (currentMediaItemIndex < lastQueueIndex) -1 else 1
        }
        lastQueueIndex = currentMediaItemIndex
    }

    LaunchedEffect(Unit) {
        delay(80L)
        runCatching { playPauseFocusRequester.requestFocus() }
    }

    LaunchedEffect(activeOverlay) {
        if (previousOverlay != TvPlayerOverlayPage.NONE && activeOverlay == TvPlayerOverlayPage.NONE) {
            delay(60L)
            val target = when (lastOverlayPage) {
                TvPlayerOverlayPage.SPATIAL -> spatialPillFocusRequester
                TvPlayerOverlayPage.SLEEP_TIMER -> sleepPillFocusRequester
                TvPlayerOverlayPage.LYRICS_OFFSET -> offsetPillFocusRequester
                TvPlayerOverlayPage.TRANSLATE -> translatePillFocusRequester
                TvPlayerOverlayPage.MORE_OPTIONS -> morePillFocusRequester
                TvPlayerOverlayPage.NONE -> playPauseFocusRequester
            }
            val restored = runCatching { target.requestFocus() }.isSuccess
            if (!restored) {
                runCatching { playPauseFocusRequester.requestFocus() }
            }
        }
        if (activeOverlay != TvPlayerOverlayPage.NONE && previousOverlay == TvPlayerOverlayPage.NONE) {
            lastOverlayPage = activeOverlay
        }
        previousOverlay = activeOverlay
    }

    LaunchedEffect(playerConnection, mediaMetadata?.id, isPlaying) {
        while (true) {
            positionMs = playerConnection.player.currentPosition.coerceAtLeast(0L)
            val playerDuration = playerConnection.player.duration
            val metaDuration = (mediaMetadata?.duration ?: 0).coerceAtLeast(0).toLong() * 1_000L
            durationMs = if (playerDuration > 0L) playerDuration else metaDuration
            sleepTimerRemainingMs = if (sleepTimer.triggerTime > 0L) {
                (sleepTimer.triggerTime - System.currentTimeMillis()).coerceAtLeast(0L)
            } else {
                0L
            }
            delay(if (isPlaying) 250L else 600L)
        }
    }

    LaunchedEffect(activeLyricIndex, activeTab) {
        if (activeTab == 0 && activeLyricIndex >= 0) {
            lyricsListState.animateScrollToItem((activeLyricIndex - 1).coerceAtLeast(0))
        }
    }

    LaunchedEffect(currentMediaItemIndex, activeTab) {
        if (activeTab == 2 && currentMediaItemIndex >= 0) {
            val pos = appQueue.indexOfFirst { it.first == currentMediaItemIndex }
            if (pos >= 0) queueListState.animateScrollToItem(pos)
        }
    }

    val title = mediaMetadata?.title?.ifBlank { "Nothing playing" } ?: "Nothing playing"
    val artist = mediaMetadata?.artists?.joinToString(" • ") { it.name }.orEmpty().ifBlank { "FrostSoulX TV" }
    val artworkUrl = mediaMetadata?.thumbnailUrl
    val isLiked = currentSong?.song?.liked ?: mediaMetadata?.liked ?: false

    val codecBadges = remember(currentFormat) {
        currentFormat?.let { fmt ->
            listOfNotNull(
                fmt.formattedBitrate()?.uppercase(),
                fmt.codecLabel().takeIf { it.isNotBlank() }?.uppercase(),
                fmt.formattedSampleRate()?.uppercase(),
            )
        }.orEmpty()
    }

    // FrostSoulX animated fluid glow palette from current artwork
    val palette = rememberFrostSoulPalette(artworkUrl)
    val glowPrimaryTarget = remember(palette) { glowTone(palette.artworkPrimary) }
    val glowSecondaryTarget = remember(palette, glowPrimaryTarget) {
        ensureDistinctGlowPair(glowPrimaryTarget, glowTone(palette.artworkSecondary))
    }
    val glowPrimary = animateColorAsState(
        targetValue = glowPrimaryTarget,
        animationSpec = tween(850),
        label = "tv_glow_primary",
    )
    val glowSecondary = animateColorAsState(
        targetValue = glowSecondaryTarget,
        animationSpec = tween(850),
        label = "tv_glow_secondary",
    )
    val accent = remember(palette) {
        lerp(palette.artworkPrimary, Color(0xFFFF4D5A), 0.18f).copy(alpha = 1f)
    }
    val baseTint = remember(palette) {
        Brush.verticalGradient(
            listOf(
                lerp(Color(0xFF0A0B0E), palette.artworkPrimary, 0.24f),
                lerp(Color(0xFF06070A), palette.artworkPrimary, 0.16f),
                lerp(Color(0xFF07080A), palette.artworkSecondary, 0.20f),
            ),
        )
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .focusGroup()
            .background(baseTint),
    ) {
        val compact = maxHeight < 520.dp
        val hPad = if (compact) 20.dp else 44.dp
        val vPad = if (compact) 12.dp else 28.dp
        val colGap = if (compact) 20.dp else 42.dp
        val activeLyricSp = if (compact) 19.sp else 27.sp
        val inactiveLyricSp = if (compact) 14.sp else 21.sp
        val titleSp = if (compact) 20.sp else 30.sp
        val subtitleSp = if (compact) 13.sp else 17.sp
        val vinylMaxSize = if (compact) 210.dp else 360.dp

        // Animated FrostSoulX fluid glow mesh behind the entire TV player
        VinylFluidGlow(
            animated = isPlaying,
            primary = glowPrimary,
            secondary = glowSecondary,
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0x6606070B),
                            Color(0x4D06070B),
                            Color(0x9906070B),
                        ),
                    ),
                ),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .focusProperties { canFocus = activeOverlay == TvPlayerOverlayPage.NONE }
                .padding(horizontal = hPad, vertical = vPad),
        ) {
            // Main 2-column content area
            Row(
                horizontalArrangement = Arrangement.spacedBy(colGap),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) {
                // Left column: vinyl turntable deck + accent bar + title/artist + codec badges
                Column(
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.Start,
                    modifier = Modifier
                        .weight(0.37f)
                        .fillMaxHeight(),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false)
                            .clipToBounds(),
                    ) {
                        AnimatedContent(
                            targetState = Triple(currentTrackId, artworkUrl, title),
                            transitionSpec = {
                                val enterOffset: (Int) -> Int = { width -> if (discSlideDirection >= 0) width else -width }
                                val exitOffset: (Int) -> Int = { width -> if (discSlideDirection >= 0) -width else width }
                                (slideInHorizontally(tween(340), enterOffset) +
                                    fadeIn(tween(240)) +
                                    scaleIn(initialScale = 0.90f, animationSpec = tween(320))) togetherWith
                                    (slideOutHorizontally(tween(320), exitOffset) +
                                        fadeOut(tween(200)) +
                                        scaleOut(targetScale = 0.90f, animationSpec = tween(280)))
                            },
                            label = "tv_vinyl_disc_swipe",
                        ) { (_, discArtworkUrl, discTitle) ->
                            FSAlbumArt(
                                artworkUrl = discArtworkUrl,
                                title = discTitle,
                                isPlaying = isPlaying,
                                compact = compact,
                                palette = palette,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .sizeIn(maxWidth = vinylMaxSize, maxHeight = vinylMaxSize)
                                    .aspectRatio(1f),
                            )
                        }
                    }
                    Spacer(Modifier.height(if (compact) 10.dp else 20.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Box(
                            modifier = Modifier
                                .width(3.5.dp)
                                .height(if (compact) 40.dp else 54.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(accent),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = title,
                                color = Color.White,
                                fontSize = titleSp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = artist,
                                color = Color.White.copy(alpha = 0.74f),
                                fontSize = subtitleSp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    if (codecBadges.isNotEmpty()) {
                        Spacer(Modifier.height(if (compact) 6.dp else 12.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(start = 15.dp),
                        ) {
                            codecBadges.forEachIndexed { idx, badge ->
                                Text(
                                    text = badge,
                                    color = if (idx == 0) Color.White else Color.White.copy(alpha = 0.85f),
                                    fontSize = if (compact) 9.sp else 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = 0.4.sp,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(
                                            if (idx == 0) {
                                                accent.copy(alpha = 0.56f)
                                            } else {
                                                Color.White.copy(alpha = 0.13f)
                                            },
                                        )
                                        .border(
                                            width = 1.dp,
                                            color = if (idx == 0) accent.copy(alpha = 0.8f) else Color.White.copy(alpha = 0.16f),
                                            shape = RoundedCornerShape(6.dp),
                                        )
                                        .padding(horizontal = if (compact) 7.dp else 9.dp, vertical = 3.dp),
                                )
                            }
                        }
                    }
                }

                // Right column: frosted segmented tab pill bar + Lyrics / Similar & Info / Playing / Up Next
                Column(
                    modifier = Modifier
                        .weight(0.63f)
                        .fillMaxHeight(),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = if (compact) 8.dp else 16.dp),
                    ) {
                        Spacer(Modifier.width(if (compact) 36.dp else 44.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .weight(1f, fill = false)
                                .horizontalScroll(rememberScrollState())
                                .clip(RoundedCornerShape(999.dp))
                                .background(Color.White.copy(alpha = 0.10f))
                                .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(999.dp))
                                .padding(4.dp),
                        ) {
                            TvGlassPillButton(
                                label = "Lyrics",
                                selectedLight = activeTab == 0,
                                accent = accent,
                                fontSize = if (compact) 12.sp else 13.sp,
                                horizontalPadding = if (compact) 14.dp else 20.dp,
                                verticalPadding = if (compact) 6.dp else 8.dp,
                                onClick = { activeTab = 0 },
                            )
                            TvGlassPillButton(
                                label = "Similar & Info",
                                selectedLight = activeTab == 1,
                                accent = accent,
                                fontSize = if (compact) 12.sp else 13.sp,
                                horizontalPadding = if (compact) 12.dp else 18.dp,
                                verticalPadding = if (compact) 6.dp else 8.dp,
                                onClick = { activeTab = 1 },
                            )
                            TvGlassPillButton(
                                label = "Playing (${appQueue.size})",
                                selectedLight = activeTab == 2,
                                accent = accent,
                                fontSize = if (compact) 12.sp else 13.sp,
                                horizontalPadding = if (compact) 12.dp else 16.dp,
                                verticalPadding = if (compact) 6.dp else 8.dp,
                                onClick = { activeTab = 2 },
                            )
                            TvGlassPillButton(
                                label = "Up Next (${upNextQueue.size})",
                                selectedLight = activeTab == 3,
                                accent = accent,
                                fontSize = if (compact) 12.sp else 13.sp,
                                horizontalPadding = if (compact) 12.dp else 16.dp,
                                verticalPadding = if (compact) 6.dp else 8.dp,
                                onClick = { activeTab = 3 },
                            )
                        }
                        Spacer(Modifier.weight(1f))
                        TvIconCircleButton(
                            iconRes = R.drawable.expand_more,
                            contentDescription = "Minimize player",
                            accent = accent,
                            size = if (compact) 36.dp else 42.dp,
                            iconSize = if (compact) 18.dp else 22.dp,
                            onClick = onDismiss,
                        )
                    }

                    when (activeTab) {
                        0 -> {
                            if (lyricLines.isEmpty()) {
                                Box(
                                    contentAlignment = Alignment.CenterStart,
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth()
                                        .padding(horizontal = 8.dp),
                                ) {
                                    Text(
                                        text = "No synced lyrics for this track",
                                        color = Color.White.copy(alpha = 0.50f),
                                        fontSize = inactiveLyricSp,
                                    )
                                }
                            } else {
                                LazyColumn(
                                    state = lyricsListState,
                                    contentPadding = PaddingValues(top = 6.dp, bottom = if (compact) 24.dp else 56.dp),
                                    verticalArrangement = Arrangement.spacedBy(if (compact) 10.dp else 16.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth()
                                        .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                                        .drawWithContent {
                                            drawContent()
                                            drawRect(
                                                brush = Brush.verticalGradient(
                                                    0f to Color.White,
                                                    0.78f to Color.White,
                                                    1f to Color.Transparent,
                                                ),
                                                blendMode = BlendMode.DstIn,
                                            )
                                        },
                                ) {
                                    itemsIndexed(lyricLines) { index, line ->
                                        val isActive = index == activeLyricIndex
                                        val subLine = when {
                                            showTranslation && index in translationLines.indices ->
                                                translationLines[index].text.takeIf { it.isNotBlank() }
                                            showRomanization && index in romanizationLines.indices ->
                                                romanizationLines[index].text.takeIf { it.isNotBlank() }
                                            else -> null
                                        }
                                        if (isActive) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(999.dp))
                                                    .background(
                                                        Brush.horizontalGradient(
                                                            listOf(
                                                                accent.copy(alpha = 0.55f),
                                                                Color.White.copy(alpha = 0.16f),
                                                            ),
                                                        ),
                                                        RoundedCornerShape(999.dp),
                                                    )
                                                    .border(
                                                        width = 1.dp,
                                                        color = Color.White.copy(alpha = 0.28f),
                                                        shape = RoundedCornerShape(999.dp),
                                                    )
                                                    .padding(
                                                        horizontal = if (compact) 16.dp else 22.dp,
                                                        vertical = if (compact) 9.dp else 13.dp,
                                                    ),
                                            ) {
                                                Icon(
                                                    painter = painterResource(R.drawable.graphic_eq),
                                                    contentDescription = null,
                                                    tint = accent,
                                                    modifier = Modifier.size(if (compact) 18.dp else 22.dp),
                                                )
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = line.text,
                                                        color = Color.White,
                                                        fontSize = activeLyricSp,
                                                        fontWeight = FontWeight.Bold,
                                                        lineHeight = activeLyricSp * 1.2f,
                                                    )
                                                    if (!subLine.isNullOrBlank()) {
                                                        Text(
                                                            text = subLine,
                                                            color = Color.White.copy(alpha = 0.80f),
                                                            fontSize = (activeLyricSp.value * 0.62f).sp,
                                                            lineHeight = (activeLyricSp.value * 0.78f).sp,
                                                        )
                                                    }
                                                }
                                            }
                                        } else {
                                            Column(
                                                modifier = Modifier.padding(
                                                    horizontal = if (compact) 16.dp else 22.dp,
                                                ),
                                            ) {
                                                Text(
                                                    text = line.text,
                                                    color = Color.White.copy(alpha = 0.44f),
                                                    fontSize = inactiveLyricSp,
                                                    fontWeight = FontWeight.Medium,
                                                    lineHeight = inactiveLyricSp * 1.28f,
                                                )
                                                if (!subLine.isNullOrBlank()) {
                                                    Text(
                                                        text = subLine,
                                                        color = Color.White.copy(alpha = 0.28f),
                                                        fontSize = (inactiveLyricSp.value * 0.68f).sp,
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        1 -> {
                            LazyColumn(
                                contentPadding = PaddingValues(vertical = 6.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                            ) {
                                item {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        TvInfoChipCard(
                                            label = "ALBUM",
                                            value = mediaMetadata?.album?.title ?: "Single",
                                            modifier = Modifier.weight(1f),
                                        )
                                        TvInfoChipCard(
                                            label = "AUDIO",
                                            value = listOfNotNull(
                                                currentFormat?.codecLabel()?.takeIf { it.isNotBlank() },
                                                currentFormat?.formattedBitrate(),
                                                currentFormat?.formattedSampleRate(),
                                                currentFormat?.formattedFileSize()?.takeIf { it.isNotBlank() },
                                            ).joinToString(" • ").ifBlank { "Streaming" },
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                }
                                if (similarFeed.isLoading) {
                                    item {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            modifier = Modifier.padding(vertical = 18.dp),
                                        ) {
                                            CircularProgressIndicator(
                                                color = accent,
                                                strokeWidth = 2.5.dp,
                                                modifier = Modifier.size(20.dp),
                                            )
                                            Text(
                                                text = "Finding similar tracks…",
                                                color = Color.White.copy(alpha = 0.7f),
                                                fontSize = 14.sp,
                                            )
                                        }
                                    }
                                } else {
                                    if (similarFeed.similarTracks.isNotEmpty()) {
                                        item {
                                            Text(
                                                text = "SIMILAR TRACKS",
                                                color = Color.White.copy(alpha = 0.56f),
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                modifier = Modifier.padding(top = 6.dp),
                                            )
                                        }
                                        itemsIndexed(similarFeed.similarTracks) { _, item ->
                                            TvQueueRow(
                                                title = item.title,
                                                artist = item.artists.joinToString(" • ") { it.name },
                                                artworkUrl = item.thumbnailUrl,
                                                isCurrent = false,
                                                accent = accent,
                                                trailingIcon = R.drawable.add,
                                                onTrailingClick = {
                                                    playerConnection.addToQueue(listOf(item.toMediaItem()))
                                                },
                                                onClick = {
                                                    playerConnection.playQueue(
                                                        YouTubeQueue(
                                                            endpoint = WatchEndpoint(videoId = item.id),
                                                            preloadItem = item,
                                                        ),
                                                    )
                                                },
                                            )
                                        }
                                    }
                                    if (similarFeed.albumTracks.isNotEmpty()) {
                                        item {
                                            Text(
                                                text = "MORE FROM THIS ALBUM",
                                                color = Color.White.copy(alpha = 0.56f),
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                modifier = Modifier.padding(top = 8.dp),
                                            )
                                        }
                                        itemsIndexed(similarFeed.albumTracks) { _, item ->
                                            TvQueueRow(
                                                title = item.title,
                                                artist = item.artists.joinToString(" • ") { it.name },
                                                artworkUrl = item.thumbnailUrl,
                                                isCurrent = false,
                                                accent = accent,
                                                trailingIcon = R.drawable.add,
                                                onTrailingClick = {
                                                    playerConnection.addToQueue(listOf(item.toMediaItem()))
                                                },
                                                onClick = {
                                                    playerConnection.playQueue(
                                                        YouTubeQueue(
                                                            endpoint = WatchEndpoint(videoId = item.id),
                                                            preloadItem = item,
                                                        ),
                                                    )
                                                },
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        else -> {
                            if (shownQueue.isEmpty()) {
                                Box(
                                    contentAlignment = Alignment.CenterStart,
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth()
                                        .padding(horizontal = 8.dp),
                                ) {
                                    Text(
                                        text = if (activeTab == 3) {
                                            "No songs added to Up Next yet.\nAdd a song from Similar & Info or Search."
                                        } else {
                                            "Queue is empty"
                                        },
                                        color = Color.White.copy(alpha = 0.50f),
                                        fontSize = if (compact) 14.sp else 18.sp,
                                        lineHeight = if (compact) 20.sp else 26.sp,
                                    )
                                }
                            } else {
                                LazyColumn(
                                    state = queueListState,
                                    contentPadding = PaddingValues(vertical = 4.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth(),
                                ) {
                                    itemsIndexed(shownQueue) { _, (realIndex, item, _) ->
                                        TvQueueRow(
                                            title = item.title,
                                            artist = item.artists.joinToString(" • ") { it.name },
                                            artworkUrl = item.thumbnailUrl,
                                            isCurrent = realIndex == currentMediaItemIndex,
                                            accent = accent,
                                            onClick = {
                                                playerConnection.player.seekToDefaultPosition(realIndex)
                                                playerConnection.player.prepare()
                                                playerConnection.player.play()
                                            },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(if (compact) 8.dp else 18.dp))

            // Bottom floating frosted glass control dock (matches mockup layout)
            val safeDuration = durationMs.coerceAtLeast(1L)
            val progress = (positionMs.toFloat() / safeDuration.toFloat()).coerceIn(0f, 1f)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(if (compact) 20.dp else 26.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = 0.14f),
                                Color.White.copy(alpha = 0.08f),
                            ),
                        ),
                        RoundedCornerShape(if (compact) 20.dp else 26.dp),
                    )
                    .border(
                        width = 1.dp,
                        color = Color.White.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(if (compact) 20.dp else 26.dp),
                    )
                    .padding(
                        horizontal = if (compact) 14.dp else 22.dp,
                        vertical = if (compact) 8.dp else 12.dp,
                    ),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = formatTvClock(positionMs),
                        color = Color.White.copy(alpha = 0.80f),
                        fontSize = if (compact) 11.sp else 13.sp,
                        modifier = Modifier.width(if (compact) 38.dp else 44.dp),
                    )
                    Slider(
                        value = progress,
                        onValueChange = { fraction ->
                            if (durationMs > 0L) {
                                val target = (fraction * durationMs).toLong().coerceIn(0L, durationMs)
                                positionMs = target
                                playerConnection.player.seekTo(target)
                            }
                        },
                        colors = SliderDefaults.colors(
                            thumbColor = Color.White,
                            activeTrackColor = Color.White,
                            inactiveTrackColor = Color.White.copy(alpha = 0.24f),
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(if (compact) 22.dp else 28.dp)
                            .onKeyEvent { event ->
                                if (durationMs <= 0L) return@onKeyEvent false
                                val isLeft = event.key == Key(KEYCODE_DPAD_LEFT.toLong())
                                val isRight = event.key == Key(KEYCODE_DPAD_RIGHT.toLong())
                                if (!isLeft && !isRight) return@onKeyEvent false
                                if (event.type == KeyEventType.KeyDown) {
                                    val delta = if (isLeft) -10_000L else 10_000L
                                    val target = (playerConnection.player.currentPosition + delta).coerceIn(0L, durationMs)
                                    positionMs = target
                                    playerConnection.player.seekTo(target)
                                }
                                true
                            },
                    )
                    Text(
                        text = formatTvClock(durationMs),
                        color = Color.White.copy(alpha = 0.80f),
                        fontSize = if (compact) 11.sp else 13.sp,
                        modifier = Modifier.width(if (compact) 38.dp else 44.dp),
                    )
                }

                Spacer(Modifier.height(if (compact) 4.dp else 8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    // Left transport cluster
                    TvIconCircleButton(
                        iconRes = when {
                            repeatMode == Player.REPEAT_MODE_ONE -> R.drawable.repeat_one
                            shuffleEnabled -> R.drawable.shuffle_on
                            else -> R.drawable.repeat
                        },
                        contentDescription = "Cycle loop and shuffle",
                        active = repeatMode != Player.REPEAT_MODE_OFF || shuffleEnabled,
                        accent = accent,
                        size = if (compact) 36.dp else 44.dp,
                        iconSize = if (compact) 18.dp else 22.dp,
                        onClick = {
                            when {
                                shuffleEnabled -> {
                                    playerConnection.player.shuffleModeEnabled = false
                                    playerConnection.player.repeatMode = Player.REPEAT_MODE_OFF
                                }
                                repeatMode == Player.REPEAT_MODE_ONE -> {
                                    playerConnection.player.repeatMode = Player.REPEAT_MODE_OFF
                                    playerConnection.player.shuffleModeEnabled = true
                                }
                                repeatMode == Player.REPEAT_MODE_ALL -> {
                                    playerConnection.player.repeatMode = Player.REPEAT_MODE_ONE
                                }
                                else -> {
                                    playerConnection.player.repeatMode = Player.REPEAT_MODE_ALL
                                }
                            }
                        },
                    )
                    TvIconCircleButton(
                        iconRes = R.drawable.skip_previous,
                        contentDescription = "Previous track",
                        enabled = canSkipPrevious,
                        accent = accent,
                        size = if (compact) 38.dp else 46.dp,
                        iconSize = if (compact) 20.dp else 24.dp,
                        onClick = {
                            discSlideDirection = -1
                            playerConnection.seekToPrevious()
                        },
                    )
                    TvIconCircleButton(
                        iconRes = if (isPlaying) R.drawable.pause else R.drawable.play,
                        contentDescription = if (isPlaying) "Pause" else "Play",
                        primary = true,
                        accent = accent,
                        size = if (compact) 46.dp else 56.dp,
                        iconSize = if (compact) 24.dp else 30.dp,
                        modifier = Modifier.focusRequester(playPauseFocusRequester),
                        onClick = { playerConnection.player.togglePlayPause() },
                    )
                    TvIconCircleButton(
                        iconRes = R.drawable.skip_next,
                        contentDescription = "Next track",
                        enabled = canSkipNext,
                        accent = accent,
                        size = if (compact) 38.dp else 46.dp,
                        iconSize = if (compact) 20.dp else 24.dp,
                        onClick = {
                            discSlideDirection = 1
                            playerConnection.seekToNext()
                        },
                    )
                    TvIconCircleButton(
                        iconRes = R.drawable.queue_music,
                        contentDescription = "Show queue",
                        active = activeTab == 2 || activeTab == 3,
                        accent = accent,
                        size = if (compact) 36.dp else 44.dp,
                        iconSize = if (compact) 18.dp else 22.dp,
                        onClick = { activeTab = if (activeTab == 2) 3 else 2 },
                    )

                    Spacer(Modifier.weight(1f))

                    // Right shortcut pill cluster
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                    ) {
                        TvGlassPillButton(
                            label = "Spatial Audio",
                            iconRes = R.drawable.spatial_audio_ring,
                            active = spatialEnabled,
                            accent = accent,
                            fontSize = if (compact) 11.sp else 13.sp,
                            horizontalPadding = if (compact) 10.dp else 14.dp,
                            verticalPadding = if (compact) 6.dp else 8.dp,
                            iconSize = if (compact) 14.dp else 16.dp,
                            modifier = Modifier.focusRequester(spatialPillFocusRequester),
                            onClick = { activeOverlay = TvPlayerOverlayPage.SPATIAL },
                        )
                        TvGlassPillButton(
                            label = if (isLiked) "Liked" else "Like",
                            iconRes = if (isLiked) R.drawable.favorite else R.drawable.favorite_border,
                            active = isLiked,
                            accent = Color(0xFFFF4D5A),
                            fontSize = if (compact) 11.sp else 13.sp,
                            horizontalPadding = if (compact) 10.dp else 14.dp,
                            verticalPadding = if (compact) 6.dp else 8.dp,
                            iconSize = if (compact) 14.dp else 16.dp,
                            onClick = playerConnection::toggleLike,
                        )
                        TvGlassPillButton(
                            label = sleepTimerLabel?.let { "Sleep $it" } ?: "Sleep Timer",
                            iconRes = R.drawable.bedtime,
                            active = sleepTimerLabel != null,
                            accent = accent,
                            fontSize = if (compact) 11.sp else 13.sp,
                            horizontalPadding = if (compact) 10.dp else 14.dp,
                            verticalPadding = if (compact) 6.dp else 8.dp,
                            iconSize = if (compact) 14.dp else 16.dp,
                            modifier = Modifier.focusRequester(sleepPillFocusRequester),
                            onClick = { activeOverlay = TvPlayerOverlayPage.SLEEP_TIMER },
                        )
                        TvGlassPillButton(
                            label = if (currentLyricsOffsetMs == 0L) "Offset" else "%+dms".format(currentLyricsOffsetMs),
                            iconRes = R.drawable.sync,
                            active = currentLyricsOffsetMs != 0L,
                            accent = accent,
                            fontSize = if (compact) 11.sp else 13.sp,
                            horizontalPadding = if (compact) 10.dp else 14.dp,
                            verticalPadding = if (compact) 6.dp else 8.dp,
                            iconSize = if (compact) 14.dp else 16.dp,
                            modifier = Modifier.focusRequester(offsetPillFocusRequester),
                            onClick = { activeOverlay = TvPlayerOverlayPage.LYRICS_OFFSET },
                        )
                        TvGlassPillButton(
                            label = "Translate",
                            iconRes = R.drawable.translate,
                            active = showTranslation || showRomanization,
                            accent = accent,
                            fontSize = if (compact) 11.sp else 13.sp,
                            horizontalPadding = if (compact) 10.dp else 14.dp,
                            verticalPadding = if (compact) 6.dp else 8.dp,
                            iconSize = if (compact) 14.dp else 16.dp,
                            modifier = Modifier.focusRequester(translatePillFocusRequester),
                            onClick = { activeOverlay = TvPlayerOverlayPage.TRANSLATE },
                        )
                        TvGlassPillButton(
                            label = "More",
                            iconRes = R.drawable.more_horiz,
                            accent = accent,
                            fontSize = if (compact) 11.sp else 13.sp,
                            horizontalPadding = if (compact) 10.dp else 14.dp,
                            verticalPadding = if (compact) 6.dp else 8.dp,
                            iconSize = if (compact) 14.dp else 16.dp,
                            modifier = Modifier.focusRequester(morePillFocusRequester),
                            onClick = { activeOverlay = TvPlayerOverlayPage.MORE_OPTIONS },
                        )
                    }
                }
            }
        }

        // Adapted in-player pages (Spatial Audio, More Options, Sleep Timer, Offset, Translate)
        AnimatedVisibility(
            visible = activeOverlay != TvPlayerOverlayPage.NONE,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(140)),
        ) {
            when (activeOverlay) {
                TvPlayerOverlayPage.SPATIAL -> TvSpatialAudioContent(
                    accent = accent,
                    onDismiss = { activeOverlay = TvPlayerOverlayPage.NONE },
                )

                TvPlayerOverlayPage.MORE_OPTIONS -> TvMoreOptionsOverlay(
                    mediaMetadata = mediaMetadata,
                    codecBadges = codecBadges,
                    isLiked = isLiked,
                    spatialEnabled = spatialEnabled,
                    sleepTimerLabel = sleepTimerLabel,
                    lyricsOffsetMs = currentLyricsOffsetMs,
                    autoLoadMore = autoLoadMore,
                    playbackSpeed = playbackParameters.speed,
                    accent = accent,
                    playerConnection = playerConnection,
                    onOpenSpatial = { activeOverlay = TvPlayerOverlayPage.SPATIAL },
                    onOpenSleepTimer = { activeOverlay = TvPlayerOverlayPage.SLEEP_TIMER },
                    onOpenOffset = { activeOverlay = TvPlayerOverlayPage.LYRICS_OFFSET },
                    onOpenTranslate = { activeOverlay = TvPlayerOverlayPage.TRANSLATE },
                    onToggleInfinity = {
                        val next = !autoLoadMore
                        onAutoLoadMoreChange(next)
                        playerConnection.service.setInfiniteQueueEnabled(next)
                    },
                    onRefetchLyrics = {
                        mediaMetadata?.let { lyricsMenuViewModel.refetchLyrics(it) }
                    },
                    onOpenAlbum = {
                        mediaMetadata?.album?.id?.takeIf { it.isNotBlank() }?.let { albumId ->
                            onDismiss()
                            onOpenAlbum(albumId)
                        }
                    },
                    onOpenArtist = { artistId ->
                        onDismiss()
                        onOpenArtist(artistId)
                    },
                    onMinimizePlayer = onDismiss,
                    onDismiss = { activeOverlay = TvPlayerOverlayPage.NONE },
                )

                TvPlayerOverlayPage.SLEEP_TIMER -> TvSleepTimerOverlay(
                    playerConnection = playerConnection,
                    activeLabel = sleepTimerLabel,
                    accent = accent,
                    onDismiss = { activeOverlay = TvPlayerOverlayPage.NONE },
                )

                TvPlayerOverlayPage.LYRICS_OFFSET -> TvLyricsOffsetOverlay(
                    currentOffsetMs = currentLyricsOffsetMs,
                    accent = accent,
                    onSetOffsetMs = { lyricsEngine.setOffset(it) },
                    onDismiss = { activeOverlay = TvPlayerOverlayPage.NONE },
                )

                TvPlayerOverlayPage.TRANSLATE -> TvTranslateOverlay(
                    hasTranslation = translationLines.isNotEmpty(),
                    hasRomanization = romanizationLines.isNotEmpty(),
                    showTranslation = showTranslation,
                    showRomanization = showRomanization,
                    accent = accent,
                    onToggleTranslation = { onShowTranslationChange(!showTranslation) },
                    onToggleRomanization = { showRomanization = !showRomanization },
                    onRefetchLyrics = {
                        mediaMetadata?.let { lyricsMenuViewModel.refetchLyrics(it) }
                    },
                    onDismiss = { activeOverlay = TvPlayerOverlayPage.NONE },
                )

                TvPlayerOverlayPage.NONE -> Unit
            }
        }
    }
}

@Composable
private fun TvInfoChipCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.08f))
            .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
    ) {
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.52f),
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.height(3.dp))
        Text(
            text = value,
            color = Color.White,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun TvQueueRow(
    title: String,
    artist: String,
    artworkUrl: String?,
    isCurrent: Boolean,
    accent: Color,
    trailingIcon: Int? = null,
    onTrailingClick: (() -> Unit)? = null,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val focused = interactionSource.collectIsFocusedAsState().value
    val shape = RoundedCornerShape(14.dp)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                when {
                    focused -> Color.White.copy(alpha = 0.20f)
                    isCurrent -> accent.copy(alpha = 0.24f)
                    else -> Color.White.copy(alpha = 0.06f)
                },
                shape,
            )
            .border(
                width = if (focused) 2.dp else if (isCurrent) 1.dp else 0.dp,
                color = when {
                    focused -> Color.White
                    isCurrent -> accent.copy(alpha = 0.72f)
                    else -> Color.Transparent
                },
                shape = shape,
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 12.dp, vertical = 9.dp),
    ) {
        AsyncImage(
            model = artworkUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(46.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFF1E222A)),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = if (isCurrent) Color.White else Color.White.copy(alpha = 0.92f),
                fontSize = 15.sp,
                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (artist.isNotBlank()) {
                Text(
                    text = artist,
                    color = Color.White.copy(alpha = 0.65f),
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (isCurrent) {
            Icon(
                painter = painterResource(R.drawable.graphic_eq),
                contentDescription = "Now playing",
                tint = accent,
                modifier = Modifier.size(20.dp),
            )
        } else if (trailingIcon != null && onTrailingClick != null) {
            TvIconCircleButton(
                iconRes = trailingIcon,
                contentDescription = "Add to Up Next",
                accent = accent,
                size = 34.dp,
                iconSize = 18.dp,
                onClick = onTrailingClick,
            )
        }
    }
}
