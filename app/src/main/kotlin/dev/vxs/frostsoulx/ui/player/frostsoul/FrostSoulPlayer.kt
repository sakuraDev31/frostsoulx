/*
 * ArchiveTune (2026)
 * © Rukamori — github.com/rukamori
 * GPL-3.0 License | Contributors: see git history
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package dev.vxs.frostsoulx.ui.player.frostsoul
import androidx.compose.material3.MaterialTheme
import dev.vxs.frostsoulx.ui.player.legibleArtworkAccent
import dev.vxs.frostsoulx.ui.utils.formatLikeCount

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import android.os.Build
import androidx.compose.foundation.Image
import coil3.compose.rememberAsyncImagePainter
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.graphics.asComposeRenderEffect
import dev.vxs.frostsoulx.constants.DisableBlurKey
import dev.vxs.frostsoulx.constants.BlurRadiusKey
import dev.vxs.frostsoulx.constants.GlassGrainIntensityKey
import dev.vxs.frostsoulx.utils.rememberPreference
import dev.vxs.frostsoulx.ui.frostsoul.LocalFrostSoulHazeState
import dev.vxs.frostsoulx.ui.frostsoul.frostSoulGlass
import dev.vxs.frostsoulx.ui.frostsoul.rememberFrostSoulDynamicAccent
import dev.vxs.frostsoulx.ui.frostsoul.rememberMaterialSystemTint
import dev.vxs.frostsoulx.ui.screens.settings.spatial.ContrastGuard
import androidx.compose.ui.draw.shadow
import androidx.compose.material3.DropdownMenu
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.DpOffset
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.HazeColorEffect
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import dev.vxs.frostsoulx.ui.frostsoul.FSIcon as Icon
import dev.vxs.frostsoulx.ui.frostsoul.FSText as Text
import dev.vxs.frostsoulx.ui.component.LocalPlayerArtworkTransition
import dev.vxs.frostsoulx.ui.component.playerArtwork
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.State
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.palette.graphics.Palette
import coil3.compose.AsyncImage
import coil3.imageLoader
import coil3.request.ImageRequest
import coil3.request.allowHardware
import coil3.size.Size
import coil3.toBitmap
import dev.vxs.frostsoulx.LocalDatabase
import dev.vxs.frostsoulx.R
import dev.vxs.frostsoulx.constants.PlayerBackgroundStyle
import dev.vxs.frostsoulx.constants.PlayerDesignStyle
import dev.vxs.frostsoulx.lyrics.core.LyricsLine
import dev.vxs.frostsoulx.innertube.YouTube
import dev.vxs.frostsoulx.innertube.models.MediaInfo
import dev.vxs.frostsoulx.innertube.models.SongItem
import dev.vxs.frostsoulx.innertube.models.WatchEndpoint
import dev.vxs.frostsoulx.models.MediaMetadata
import dev.vxs.frostsoulx.models.toMediaMetadata
import dev.vxs.frostsoulx.ui.frostsoul.FSButton
import dev.vxs.frostsoulx.ui.frostsoul.MinimalistMetadataChip
import dev.vxs.frostsoulx.ui.frostsoul.FrostSoulTheme
import dev.vxs.frostsoulx.ui.player.CanvasArtworkPlayer
import dev.vxs.frostsoulx.ui.theme.PlayerColorExtractor
import dev.vxs.frostsoulx.ui.theme.SpringFeedbackDefaults
import dev.vxs.frostsoulx.ui.theme.springPressFeedback
import dev.vxs.frostsoulx.utils.makeTimeString
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.isActive
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext
import java.util.LinkedHashMap
import kotlin.math.cos
import kotlin.math.sin

@Composable
internal fun FrostSoulPlayer(
    uiState: FrostSoulPlayerUiState,
    actions: FrostSoulPlayerActions,
    playerDesignStyle: dev.vxs.frostsoulx.constants.PlayerDesignStyle = dev.vxs.frostsoulx.constants.PlayerDesignStyle.FROSTSOUL,
    onSearchTrack: () -> Unit = {},
    onOpenArtist: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    // QQ-style pager: Recommendations stay on the left, Main Player in the center, Lyrics on the right.
    val pages = remember { listOf(FrostSoulPage.Recommendations, FrostSoulPage.MainPlayer, FrostSoulPage.Lyrics) }
    val pagerState = rememberPagerState(initialPage = 1, pageCount = { pages.size })
    val scope = rememberCoroutineScope()
    var queueVisible by remember { mutableStateOf(false) }
    var queueTab by remember { mutableStateOf(0) }
    val currentQueuePosition = remember(uiState.queue) { uiState.queue.indexOfFirst { it.isCurrent } }
    val previousQueue = remember(uiState.queue, currentQueuePosition) {
        if (currentQueuePosition >= 0) uiState.queue.take(currentQueuePosition) else emptyList()
    }
    val userUpNextQueue = remember(uiState.queue, currentQueuePosition) {
        uiState.queue.filterIndexed { index, item ->
            (currentQueuePosition < 0 || index > currentQueuePosition) && item.isUserQueued
        }
    }
    val playingQueue = remember(uiState.queue, currentQueuePosition) {
        uiState.queue.filterIndexed { index, item ->
            (currentQueuePosition >= 0 && index <= currentQueuePosition) || !item.isUserQueued
        }
    }
    val visibleQueue = when (queueTab) {
        1 -> previousQueue
        2 -> userUpNextQueue
        else -> playingQueue
    }
    BackHandler(enabled = queueVisible) { queueVisible = false }
    val queueListState = androidx.compose.foundation.lazy.rememberLazyListState()
    var showArtistDialog by remember(uiState.track.id) { mutableStateOf(false) }
    var showPagerDots by remember { mutableStateOf(true) }
    // While the seekbar is being dragged, the pager's own horizontal-swipe gesture must not
    // compete with it — otherwise a horizontal drag on the seekbar can get interpreted as a
    // page-change swipe instead of a seek. Disabling userScrollEnabled for the duration of the
    // drag is the reliable fix (plain pointerInput consumption on the seekbar alone doesn't
    // reliably win against the pager's own scrollable gesture detection).
    var isSeekbarDragging by remember { mutableStateOf(false) }
    val artworkTransition = LocalPlayerArtworkTransition.current
    SideEffect {
        artworkTransition?.enabled = pagerState.currentPage == 1 && !pagerState.isScrollInProgress
    }
    // The enclosing sheet owns vertical drag, fling, and collapse progress. A second
    // drag offset here would snap back on release and detach artwork from its destination.
    // On the ARTWORK_BLUR ("Immersive") style the cover reaches the true top of the screen,
    // under the status bar, with the collapse chevron + pager dots floating over it. The system
    // top inset is therefore not applied to the whole player; each non-immersive page reserves
    // (status bar + header row) itself. Keeping that reservation per page, instead of on the pager,
    // stops the artwork jumping down/up mid-swipe when the current page flips at the halfway point.
    val isImmersiveStyle = playerDesignStyle == dev.vxs.frostsoulx.constants.PlayerDesignStyle.ARTWORK_BLUR
    val statusTop = if (isImmersiveStyle) {
        with(LocalDensity.current) { WindowInsets.systemBars.getTop(this).toDp() }
    } else {
        0.dp
    }
    LaunchedEffect(pagerState.currentPage, pagerState.isScrollInProgress) {
        showPagerDots = true
        if (!pagerState.isScrollInProgress) {
            delay(1_000L)
            if (!pagerState.isScrollInProgress) showPagerDots = false
        }
    }

    val playerBackdropHazeState = rememberHazeState()
    Box(
        modifier =
            modifier
                .fillMaxSize()
                .background(Color.Black)
,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .hazeSource(playerBackdropHazeState),
            ) {
                FrostSoulDynamicBackground(
                    artworkUrl = uiState.track.artworkUrl,
                    playerDesignStyle = playerDesignStyle,
                    playerBackgroundStyle = uiState.playerBackgroundStyle,
                    blurRadius = uiState.blurRadius,
                    palette = uiState.palette,
                    moodSeed = "${uiState.track.title} ${uiState.track.artist} ${uiState.track.album}",
                )
            }
            Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(
                        WindowInsets.systemBars.only(
                            if (isImmersiveStyle) {
                                WindowInsetsSides.Horizontal
                            } else {
                                WindowInsetsSides.Top + WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom
                            },
                        ),
                    ),
        ) {
            // Overlay a real, tappable header instead of constraining its children to 0dp.
            // Artwork starts at y=0; only non-immersive pages reserve header space.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = statusTop)
                    .then(
                        // Compact 26dp chevron inside the existing generous 56dp touch target.
                        Modifier.height(64.dp),
                    )
                    .zIndex(12f)
                    .then(
                        if (isImmersiveStyle) {
                            // The travelling cover is drawn above the page while the sheet is dragged;
                            // fade these controls out first so they never pop behind it.
                            Modifier.graphicsLayer {
                                val sheetProgress = artworkTransition?.let { it.sheet.progress } ?: 1f
                                alpha = ((sheetProgress - 0.90f) / 0.08f).coerceIn(0f, 1f)
                            }
                        } else {
                            Modifier
                        },
                    )
                    .padding(
                        start = PlayerLayoutTokens.MasterHorizontalPadding,
                        end = PlayerLayoutTokens.MasterHorizontalPadding,
                        top = 4.dp,
                        bottom = 4.dp,
                    ),
            ) {
                Icon(
                    painter = painterResource(R.drawable.expand_more),
                    contentDescription = "Collapse player",
                    tint = Color.White.copy(alpha = 0.86f),
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .size(56.dp)
                        .clickable(role = Role.Button, onClick = actions.onDismiss)
                        .padding(15.dp),
                )
                if (showPagerDots) {
                    FrostSoulPagerDots(
                        pageCount = pages.size,
                        selectedPage = pagerState.currentPage,
                        selectedPageOffsetFraction = pagerState.currentPageOffsetFraction,
                        emphasizeSelected = pagerState.isScrollInProgress,
                        onPageSelected = { targetPage ->
                            scope.launch { pagerState.animateScrollToPage(targetPage) }
                        },
                        modifier = Modifier.align(Alignment.Center),
                    )
                }
            }
            HorizontalPager(
                state = pagerState,
                key = { index -> pages[index].name },
                beyondViewportPageCount = 1,
                userScrollEnabled = !isSeekbarDragging,
                modifier = Modifier.fillMaxSize(),
            ) { pageIndex ->
                val pageDistance = (pagerState.currentPage - pageIndex) + pagerState.currentPageOffsetFraction
                // Only the Immersive main page is full-bleed; every other page sits below the header row.
                val isImmersivePage = isImmersiveStyle && pages[pageIndex] == FrostSoulPage.MainPlayer
                Box(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                // Keep pages flat and full-bleed: only a light cross-fade so
                                // adjacent pages never look scaled-in or pushed off-centre.
                                val distance = kotlin.math.abs(pageDistance).coerceIn(0f, 1f)
                                alpha = (1f - distance * 0.28f).coerceIn(0.70f, 1f)
                            }
                            .padding(top = if (isImmersivePage) 0.dp else statusTop + 64.dp),
                ) {
                    when (pages[pageIndex]) {
                        FrostSoulPage.Lyrics ->
                            FSLyrics(
                                rawLyrics = uiState.lyrics,
                                title = uiState.track.title,
                                artist = uiState.track.artist,
                                isPlaying = uiState.isPlaying,
                                isLiked = uiState.track.isLiked,
                                positionMs = uiState.positionMs,
                                durationMs = uiState.safeDurationMs,
                                onSeek = actions.onSeek,
                                onTogglePlayPause = actions.onTogglePlayPause,
                                onToggleLike = actions.onToggleLike,
                                onOpenAudioOutput = actions.onOpenAudioOutput,
                                onRefetchLyrics = actions.onRefetchLyrics,
                                isRefetchingLyrics = actions.isRefetchingLyrics,
                                backdropHazeState = playerBackdropHazeState,
                            )

                        FrostSoulPage.MainPlayer ->
                            if (playerDesignStyle == dev.vxs.frostsoulx.constants.PlayerDesignStyle.ARTWORK_BLUR) {
                                FrostSoulArtworkBlurAlbumPage(
                                    uiState = uiState,
                                    actions = actions,
                                    topInset = statusTop,
                                    // 0 = settled on this page, 1 = fully swiped away: drives the cover
                                    // dissolving into the blurred backdrop instead of sliding out as a hard-edged card.
                                    swipeDistance = {
                                        kotlin.math.abs(
                                            (pagerState.currentPage - pageIndex) + pagerState.currentPageOffsetFraction,
                                        ).coerceIn(0f, 1f)
                                    },
                                    onOpenQueue = { queueVisible = true },
                                    onOpenOptions = actions.onOpenOptions,
                                    onSearchTrack = onSearchTrack,
                                    onShowArtists = { showArtistDialog = true },
                                    onSeekDraggingChanged = { isSeekbarDragging = it },
                                )
                            } else {
                                FrostSoulAlbumPage(
                                    uiState = uiState,
                                    actions = actions,
                                    onOpenQueue = { queueVisible = true },
                                    onOpenOptions = actions.onOpenOptions,
                                    onSearchTrack = onSearchTrack,
                                    onShowArtists = { showArtistDialog = true },
                                    onSeekDraggingChanged = { isSeekbarDragging = it },
                                    onOpenLyrics = {
                                        scope.launch {
                                            pagerState.animateScrollToPage(pages.indexOf(FrostSoulPage.Lyrics))
                                        }
                                    },
                                )
                            }
                        FrostSoulPage.Recommendations -> FrostSoulRecommendationsPage(
                            uiState = uiState,
                            actions = actions,
                            onOpenArtist = onOpenArtist,
                        )
                    }
                }
            }
        }
        if (showArtistDialog) {
            Dialog(
                onDismissRequest = { showArtistDialog = false },
                properties = DialogProperties(usePlatformDefaultWidth = false),
            ) {
                Box(
                    contentAlignment = Alignment.BottomCenter,
                    modifier = Modifier.fillMaxSize().padding(12.dp),
                ) {
                    FrostSoulArtistDialog(
                        artists = uiState.track.artists.ifEmpty {
                            uiState.track.artist
                                .split(" • ")
                                .map { name -> FrostSoulArtist(name = name.trim()) }
                                .filter { it.name.isNotBlank() }
                        },
                        onDismiss = { showArtistDialog = false },
                        onOpenArtist = { artistId ->
                            showArtistDialog = false
                            onOpenArtist(artistId)
                        },
                    )
                }
            }
        }
        // Blurred shadow scrim beneath the song queue page; tapping outside or Back closes the queue.
        AnimatedVisibility(
            visible = queueVisible,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(140)),
            modifier = Modifier.fillMaxSize(),
        ) {
            val isLight = MaterialTheme.colorScheme.background.luminance() > 0.5f || FrostSoulTheme.colors.background.luminance() > 0.5f
            val hazeState = LocalFrostSoulHazeState.current
            Box(
                Modifier
                    .fillMaxSize()
                    .hazeBlur(
                        input = HazeInput.Sources(hazeState),
                        style = HazeBlurStyle {
                            blurRadius(28.dp)
                            noiseFactor(0.05f)
                            backgroundColor(Color.Transparent)
                            fallbackColorEffect(
                                HazeColorEffect.tint(Color.Black.copy(alpha = if (isLight) 0.36f else 0.62f)),
                            )
                        },
                    )
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color.Black.copy(alpha = if (isLight) 0.24f else 0.44f),
                            0.45f to Color.Black.copy(alpha = if (isLight) 0.42f else 0.66f),
                            1.0f to Color.Black.copy(alpha = if (isLight) 0.62f else 0.86f),
                        ),
                    )
                    .clickable(
                        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                        indication = null,
                    ) { queueVisible = false },
            )
        }
        AnimatedVisibility(
            visible = queueVisible,
            enter = fadeIn(tween(160)) + slideInVertically(tween(220)) { it },
            exit = fadeOut(tween(120)) + slideOutVertically(tween(180)) { it },
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth(),
        ) {
            val isLight = MaterialTheme.colorScheme.background.luminance() > 0.5f || FrostSoulTheme.colors.background.luminance() > 0.5f
            val queueShape = RoundedCornerShape(0.dp)
            val queueSheetBackground = if (isLight) Color(0xFFF6F7FB).copy(alpha = 0.96f) else Color(0xFF14161D).copy(alpha = 0.96f)
            val queueSheetOnSurface = if (isLight) MaterialTheme.colorScheme.onSurface else Color.White
            val queueSheetMuted = if (isLight) MaterialTheme.colorScheme.onSurfaceVariant else Color.White.copy(alpha = 0.48f)
            val queueAccentTarget = rememberFrostSoulDynamicAccent()
            val queueAccent by animateColorAsState(
                targetValue = queueAccentTarget,
                animationSpec = tween(durationMillis = 400),
                label = "queueAccent",
            )
            val queueSheetBorder = Brush.horizontalGradient(
                colors = listOf(
                    queueAccent.copy(alpha = 0.36f),
                    if (isLight) Color.White.copy(alpha = 0.72f) else Color.White.copy(alpha = 0.16f),
                    queueAccent.copy(alpha = 0.32f),
                ),
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .shadow(
                        elevation = 28.dp,
                        shape = queueShape,
                        clip = false,
                        spotColor = Color.Black.copy(alpha = 0.65f),
                        ambientColor = Color.Black.copy(alpha = 0.45f),
                    )
                    .clip(queueShape)
                    .background(queueSheetBackground)
                    .border(width = 0.dp, brush = queueSheetBorder, shape = queueShape)
                    .windowInsetsPadding(
                        WindowInsets.systemBars.only(WindowInsetsSides.Top + WindowInsetsSides.Bottom),
                    ),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                ) {
                    var queueDismissDrag by remember { mutableFloatStateOf(0f) }
                    val dismissThreshold = with(LocalDensity.current) { 64.dp.toPx() }
                    Column(
                        Modifier.fillMaxWidth().pointerInput(dismissThreshold) {
                            detectVerticalDragGestures(
                                onDragStart = { queueDismissDrag = 0f },
                                onVerticalDrag = { change, amount ->
                                    change.consume()
                                    queueDismissDrag = (queueDismissDrag + amount).coerceAtLeast(0f)
                                },
                                onDragEnd = {
                                    if (queueDismissDrag > dismissThreshold) queueVisible = false
                                    queueDismissDrag = 0f
                                },
                                onDragCancel = { queueDismissDrag = 0f },
                            )
                        },
                    ) {
                        Box(
                            Modifier
                                .padding(top = 8.dp, bottom = 2.dp)
                                .width(36.dp)
                                .height(4.dp)
                                .clip(CircleShape)
                                .background(queueSheetMuted.copy(alpha = 0.35f))
                                .align(Alignment.CenterHorizontally),
                        )
                        Row(
                            Modifier.fillMaxWidth().padding(top = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            // Playing shows the app/radio queue; Up next shows only user-added priority tracks.
                            val tabs = listOf("Playing" to playingQueue.size, "Previous" to previousQueue.size, "Up next" to userUpNextQueue.size)
                            tabs.forEachIndexed { index, (label, count) ->
                                Column(
                                    Modifier.weight(1f).clickable(role = Role.Tab) {
                                        queueTab = index
                                        scope.launch { queueListState.scrollToItem(0) }
                                    }.padding(vertical = 8.dp),
                                ) {
                                    Text(
                                        buildAnnotatedString {
                                            append(label)
                                            withStyle(SpanStyle(fontSize = 10.sp)) { append(" $count") }
                                        },
                                        color = if (queueTab == index) queueSheetOnSurface else queueSheetMuted,
                                        fontSize = 16.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Box(
                                        Modifier
                                            .width(62.dp)
                                            .height(2.5.dp)
                                            .clip(CircleShape)
                                            .background(if (queueTab == index) queueAccent else Color.Transparent),
                                    )
                                }
                            }
                        }
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            FSIconButton(
                                painterResource(R.drawable.shuffle), "Toggle shuffle", actions.onToggleShuffle,
                                active = uiState.shuffleModeEnabled, buttonSize = 48.dp, iconSize = 20.dp,
                                showContainer = false, dimBackdrop = false,
                                tintOverride = if (uiState.shuffleModeEnabled) queueAccent else queueSheetMuted,
                            )
                            Text(
                                if (uiState.shuffleModeEnabled) "Shuffle on" else "Shuffle",
                                color = if (uiState.shuffleModeEnabled) queueAccent else queueSheetMuted, fontSize = 12.sp,
                                modifier = Modifier.weight(1f),
                            )
                            FSIconButton(
                                painterResource(R.drawable.all_inclusive),
                                if (uiState.infiniteQueueEnabled) {
                                    "Infinity mode on (loads up to 4 hours ahead)"
                                } else {
                                    "Infinity mode off"
                                },
                                actions.onToggleInfiniteQueue,
                                active = uiState.infiniteQueueEnabled,
                                buttonSize = 48.dp,
                                iconSize = 21.dp,
                                showContainer = uiState.infiniteQueueEnabled,
                                dimBackdrop = false,
                                tintOverride = if (uiState.infiniteQueueEnabled) queueAccent else queueSheetMuted,
                            )
                            FSIconButton(
                                painterResource(R.drawable.download), "Download queue", actions.onDownloadQueue,
                                buttonSize = 48.dp, iconSize = 20.dp, showContainer = false, dimBackdrop = false,
                                tintOverride = queueSheetMuted,
                            )
                            FSIconButton(
                                painterResource(R.drawable.more_vert), "Queue options", actions.onOpenOptions,
                                buttonSize = 48.dp, iconSize = 20.dp, showContainer = false, dimBackdrop = false,
                                tintOverride = queueSheetMuted,
                            )
                        }
                    }
                    if (queueTab == 2 && userUpNextQueue.isEmpty()) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                        ) {
                            Text(
                                text = "No songs added yet\nSearch & add songs to Up next for priority play",
                                color = queueSheetMuted,
                                fontSize = 14.sp,
                                textAlign = TextAlign.Center,
                            )
                        }
                    } else {
                        FSQueue(
                            title = "",
                            queue = visibleQueue,
                            listState = queueListState,
                            isPlaying = uiState.isPlaying,
                            onToggleLike = actions.onToggleQueueLike,
                            onRemove = actions.onRemoveQueueItem,
                            onSelect = actions.onSelectQueueItem,
                            accent = queueAccent,
                            textColor = queueSheetOnSurface,
                            mutedTextColor = queueSheetMuted,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                // Floating locate-current-track button on the bottom-right, using the refined
                // concentric-circles crosshair icon.
                val locateInteraction = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 18.dp, bottom = 24.dp)
                        .size(46.dp)
                        .springPressFeedback(
                            interactionSource = locateInteraction,
                            pressedScale = SpringFeedbackDefaults.CompactPressScale,
                        )
                        .shadow(
                            elevation = 10.dp,
                            shape = CircleShape,
                            spotColor = Color.Black.copy(alpha = 0.55f),
                            ambientColor = Color.Black.copy(alpha = 0.35f),
                        )
                        .clip(CircleShape)
                        .background(
                            if (isLight) Color(0xFFFFFFFF).copy(alpha = 0.92f) else Color(0xFF1A1E26).copy(alpha = 0.90f),
                            CircleShape,
                        )
                        .border(
                            width = 1.dp,
                            color = queueAccent.copy(alpha = 0.42f),
                            shape = CircleShape,
                        )
                        .clickable(
                            interactionSource = locateInteraction,
                            indication = null,
                            role = Role.Button,
                            onClick = {
                                queueTab = 0
                                val targetIndex = playingQueue.indexOfFirst { it.isCurrent }
                                if (targetIndex >= 0) {
                                    scope.launch { queueListState.animateScrollToItem(targetIndex) }
                                }
                            },
                        ),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.locate_current_track),
                        contentDescription = "Scroll to current song",
                        tint = queueAccent,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }
    }
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
internal fun FSMiniPlayer(
    track: FrostSoulTrack,
    positionMs: Long,
    durationMs: Long,
    isPlaying: Boolean,
    palette: FrostSoulPalette,
    height: androidx.compose.ui.unit.Dp,
    artworkSize: androidx.compose.ui.unit.Dp,
    peeked: Boolean,
    shape: RoundedCornerShape,
    interactionSource: androidx.compose.foundation.interaction.MutableInteractionSource,
    onCardClick: () -> Unit,
    onLongPress: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val rawProgress =
        if (durationMs > 0L) {
            (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
        } else {
            0f
        }
    val progress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = tween(220),
        label = "frostsoul-mini-player-progress",
    )
    val themeColors = FrostSoulTheme.colors
    val isLightTheme = themeColors.background.luminance() > 0.5f
    val systemTint = rememberMaterialSystemTint()
    val systemFallbackAccent = rememberFrostSoulDynamicAccent()
    val hasArtworkAccent = palette.artworkPrimary != Color.White &&
        palette.artworkPrimary != Color.Transparent &&
        palette.artworkPrimary != Color(0xFF242424)
    val resolvedPrimary = if (hasArtworkAccent) palette.artworkPrimary else systemFallbackAccent
    val resolvedSecondary = if (hasArtworkAccent &&
        palette.artworkSecondary != Color.White &&
        palette.artworkSecondary != Color.Transparent &&
        palette.artworkSecondary != Color(0xFF242424)
    ) {
        palette.artworkSecondary
    } else {
        systemTint.tertiary
    }
    val lightTintPrimary = remember(resolvedPrimary) { artworkLightTint(resolvedPrimary) }
    val lightTintSecondary = remember(resolvedSecondary, lightTintPrimary) {
        artworkLightSecondaryTint(resolvedSecondary, lightTintPrimary)
    }
    val miniCardSurface = if (isLightTheme) lightTintPrimary else Color(0xFF121419)
    val guardedAccent = remember(resolvedPrimary, miniCardSurface) {
        ContrastGuard.ensureGraphicContrast(resolvedPrimary, miniCardSurface)
    }
    val animatedAccent by animateColorAsState(
        targetValue = guardedAccent,
        animationSpec = tween(380),
        label = "mini_player_dynamic_accent",
    )
    val primaryTextColor = if (isLightTheme) themeColors.onSurface else FrostSoulOnSurface
    val mutedTextColor = themeColors.onSurfaceMuted
    // Retain high-contrast Material-linked accent on the rectangular arc progress bar.
    val progressColor = animatedAccent
    val progressTrackColor = (if (isLightTheme) Color.Black else Color.White).copy(alpha = 0.20f)

    val hazeState = LocalFrostSoulHazeState.current
    val (glassGrain) = rememberPreference(GlassGrainIntensityKey, defaultValue = 0.35f)
    val (glassBlurRadius) = rememberPreference(BlurRadiusKey, defaultValue = 32f)
    val safeGrain = glassGrain.coerceIn(0f, 1f)
    val safeBlur = glassBlurRadius.coerceIn(0f, 64f)

    val shadowElevation = if (isLightTheme) {
        if (isPlaying) 10.dp else 5.dp
    } else {
        if (isPlaying) 8.dp else 3.dp
    }
    val shadowModifier = if (isLightTheme) {
        Modifier.shadow(
            elevation = shadowElevation,
            shape = shape,
            clip = false,
            spotColor = resolvedPrimary.copy(alpha = 0.16f),
            ambientColor = Color(0x10000000),
        )
    } else {
        Modifier.shadow(
            elevation = shadowElevation,
            shape = shape,
            clip = false,
            spotColor = resolvedPrimary.copy(alpha = 0.24f),
            ambientColor = Color.Black.copy(alpha = 0.30f),
        )
    }

    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .height(height)
                .springPressFeedback(
                    interactionSource = interactionSource,
                    pressedScale = SpringFeedbackDefaults.SubtlePressScale,
                ).then(shadowModifier)
                .clip(shape)
                .hazeBlur(
                    input = HazeInput.Sources(hazeState),
                    style = HazeBlurStyle {
                        blurRadius(safeBlur.dp)
                        noiseFactor((safeGrain * 0.14f).coerceIn(0f, 0.14f))
                        backgroundColor(Color.Transparent)
                        fallbackColorEffect(
                            HazeColorEffect.tint(
                                if (isLightTheme) lightTintPrimary.copy(alpha = 0.65f)
                                else lerp(themeColors.surface, resolvedPrimary, 0.14f).copy(alpha = 0.88f),
                            ),
                        )
                    },
                )
                .then(
                    if (isLightTheme) {
                        val lightBorder = Brush.horizontalGradient(
                            colors = listOf(
                                lerp(Color.White, resolvedPrimary, 0.35f).copy(alpha = 0.88f),
                                Color.White.copy(alpha = 0.72f),
                                lerp(Color.White, resolvedSecondary, 0.35f).copy(alpha = 0.82f),
                            ),
                        )
                        Modifier
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        lightTintPrimary.copy(alpha = 0.72f),
                                        lightTintSecondary.copy(alpha = 0.56f),
                                        Color.White.copy(alpha = 0.64f),
                                    ),
                                ),
                            )
                            .drawWithCache {
                                val specularHighlight = Brush.verticalGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = 0.58f),
                                        Color.White.copy(alpha = 0.14f),
                                        Color.Transparent,
                                    ),
                                    startY = 0f,
                                    endY = size.height * 0.45f,
                                )
                                onDrawWithContent {
                                    drawContent()
                                    drawRect(brush = specularHighlight)
                                }
                            }
                            .border(width = 1.dp, brush = lightBorder, shape = shape)
                    } else {
                        val accentBorder = Brush.horizontalGradient(
                            colors = listOf(
                                animatedAccent.copy(alpha = 0.72f),
                                resolvedSecondary.copy(alpha = 0.36f),
                                animatedAccent.copy(alpha = 0.64f),
                            ),
                        )
                        Modifier
                            .background(Color(0xFF101216).copy(alpha = 0.86f))
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        resolvedPrimary.copy(alpha = 0.24f),
                                        resolvedSecondary.copy(alpha = 0.12f),
                                        Color.Transparent,
                                    ),
                                ),
                            )
                            .drawWithCache {
                                val topRim = Brush.verticalGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = 0.12f),
                                        Color.Transparent,
                                    ),
                                    startY = 0f,
                                    endY = size.height * 0.35f,
                                )
                                onDrawWithContent {
                                    drawContent()
                                    drawRect(brush = topRim)
                                }
                            }
                            .border(1.1.dp, accentBorder, shape)
                    },
                )
                .combinedClickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onCardClick,
                    onLongClick = onLongPress,
                ),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxSize().padding(start = 6.dp, end = 12.dp, top = 4.dp, bottom = 4.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(artworkSize + 8.dp),
            ) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    val strokeWidth = 1.5.dp.toPx()
                    val inset = strokeWidth / 2f
                    val left = inset
                    val top = inset
                    val right = size.width - inset
                    val bottom = size.height - inset
                    val cornerRadius = 10.dp.toPx().coerceAtMost((minOf(size.width, size.height) / 2f) - inset)
                    val topMidX = (left + right) / 2f
                    val timelineColor = progressColor
                    // Built by hand (instead of Path.addRoundRect, whose start point sits near a
                    // corner and which Compose defaults to counter-clockwise) so distance=0 on
                    // this path is exactly the middle of the top edge and the path winds
                    // clockwise from there — matching the requested start point/direction for
                    // the progress sweep below.
                    val perimeterPath = Path().apply {
                        moveTo(topMidX, top)
                        lineTo(right - cornerRadius, top)
                        arcTo(
                            rect = androidx.compose.ui.geometry.Rect(right - 2 * cornerRadius, top, right, top + 2 * cornerRadius),
                            startAngleDegrees = -90f,
                            sweepAngleDegrees = 90f,
                            forceMoveTo = false,
                        )
                        lineTo(right, bottom - cornerRadius)
                        arcTo(
                            rect = androidx.compose.ui.geometry.Rect(right - 2 * cornerRadius, bottom - 2 * cornerRadius, right, bottom),
                            startAngleDegrees = 0f,
                            sweepAngleDegrees = 90f,
                            forceMoveTo = false,
                        )
                        lineTo(left + cornerRadius, bottom)
                        arcTo(
                            rect = androidx.compose.ui.geometry.Rect(left, bottom - 2 * cornerRadius, left + 2 * cornerRadius, bottom),
                            startAngleDegrees = 90f,
                            sweepAngleDegrees = 90f,
                            forceMoveTo = false,
                        )
                        lineTo(left, top + cornerRadius)
                        arcTo(
                            rect = androidx.compose.ui.geometry.Rect(left, top, left + 2 * cornerRadius, top + 2 * cornerRadius),
                            startAngleDegrees = 180f,
                            sweepAngleDegrees = 90f,
                            forceMoveTo = false,
                        )
                        lineTo(topMidX, top)
                        close()
                    }
                    val perimeterMeasure = PathMeasure()
                    perimeterMeasure.setPath(perimeterPath, forceClosed = true)
                    val stroke = androidx.compose.ui.graphics.drawscope.Stroke(
                        width = strokeWidth,
                        cap = StrokeCap.Round,
                        join = androidx.compose.ui.graphics.StrokeJoin.Round,
                    )
                    drawPath(
                        path = perimeterPath,
                        color = progressTrackColor,
                        style = stroke,
                    )
                    if (progress > 0f) {
                        val progressPath = Path()
                        perimeterMeasure.getSegment(
                            startDistance = 0f,
                            stopDistance = perimeterMeasure.length * progress,
                            destination = progressPath,
                            startWithMoveTo = true,
                        )
                        drawPath(
                            path = progressPath,
                            color = timelineColor,
                            style = stroke,
                        )
                    }
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(artworkSize)
                        .playerArtwork(expanded = false)
                        .clip(RoundedCornerShape(10.dp)).background(FrostSoulSurface),
                ) {
                    AsyncImage(
                        model = track.artworkUrl,
                        contentDescription = "Album artwork for ${track.title}",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    if (track.artworkUrl.isNullOrBlank()) {
                        Icon(
                            painter = painterResource(R.drawable.music_note),
                            contentDescription = null,
                            tint = mutedTextColor,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }
            Spacer(Modifier.width(10.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                // Full song name: scrolls sideways on its own when it doesn't fit, stays still when it does.
                Text(
                    text = track.title,
                    color = primaryTextColor,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                        .drawWithContent {
                            drawContent()
                            // Soft fade on the trailing edge so scrolling text doesn't hard-clip.
                            drawRect(
                                brush = Brush.horizontalGradient(
                                    0f to Color.Black,
                                    0.92f to Color.Black,
                                    1f to Color.Transparent,
                                ),
                                blendMode = BlendMode.DstIn,
                            )
                        }
                        .basicMarquee(
                            iterations = Int.MAX_VALUE,
                            initialDelayMillis = 1_200,
                            velocity = 36.dp,
                        ),
                )
                if (track.artist.isNotBlank()) {
                    Text(
                        text = track.artist,
                        color = mutedTextColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Normal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            // Play / Pause prominent filled Material-linked circular button
            val playButtonBg = animatedAccent
            val playButtonIconTint = if (animatedAccent.luminance() > 0.5f) Color(0xFF14161A) else Color.White
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .zIndex(1f)
                    .clip(CircleShape)
                    .background(playButtonBg)
                    .border(
                        width = 0.8.dp,
                        color = Color.White.copy(alpha = if (isLightTheme) 0.35f else 0.22f),
                        shape = CircleShape,
                    )
                    .clickable(role = Role.Button, onClick = onTogglePlayPause),
            ) {
                Icon(
                    painter = painterResource(if (isPlaying) R.drawable.pause else R.drawable.play),
                    contentDescription = if (isPlaying) "Pause" else "Play",
                    tint = playButtonIconTint,
                    modifier = Modifier.size(19.dp),
                )
            }
            Spacer(Modifier.width(8.dp))
            // Skip Next button inside frosted glass capsule ring
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(36.dp)
                    .zIndex(1f)
                    .clip(CircleShape)
                    .background(
                        if (isLightTheme) Color.Black.copy(alpha = 0.06f)
                        else Color.White.copy(alpha = 0.08f),
                    )
                    .border(
                        width = 0.8.dp,
                        color = animatedAccent.copy(alpha = if (isLightTheme) 0.24f else 0.30f),
                        shape = CircleShape,
                    )
                    .clickable(role = Role.Button, onClick = onSkipNext),
            ) {
                Icon(
                    painter = painterResource(R.drawable.skip_next),
                    contentDescription = "Next track",
                    tint = primaryTextColor,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
internal fun FSPlayerControls(
    state: FrostSoulPlayerUiState,
    actions: FrostSoulPlayerActions,
    onOpenQueue: () -> Unit,
    modifier: Modifier = Modifier,
    immersive: Boolean = false,
    onSeekDraggingChanged: (Boolean) -> Unit = {},
) {
    Column(
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().height(40.dp),
        ) {
            FSSpatialSoundButton(
                active = state.spatialAudioEnabled,
                accent = state.palette.accent,
                onClick = actions.onOpenSpatialAudio,
                immersive = immersive,
            )
            FSDownloadButton(
                progress = state.downloadProgress,
                accent = state.palette.accent,
                onClick = actions.onDownload,
                immersive = immersive,
            )
            FSSleepTimerButton(
                active = state.sleepTimerActive,
                remainingMs = state.sleepTimerRemainingMs,
                accent = state.palette.accent,
                onClick = actions.onOpenSleepTimer,
                immersive = immersive,
            )
            FrostSoulOutputDeviceButton(
                device = state.outputDevice,
                accent = state.palette.accent,
                onClick = actions.onOpenAudioOutput,
                immersive = immersive,
            )
            FSTwoDotButton(onClick = actions.onOpenOptions, immersive = immersive)
        }
        FSSeekbar(
            progress = state.progress,
            durationMs = state.safeDurationMs,
            onSeek = actions.onSeek,
            accent = state.palette.accent,
            onDraggingChanged = onSeekDraggingChanged,
        )
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                state.positionMs.asFrostSoulTime(),
                style = PlayerLayoutTokens.TimelineTimeStyle.copy(color = FrostSoulOnSurfaceMuted),
            )
            Text(
                state.safeDurationMs.asFrostSoulTime(),
                style = PlayerLayoutTokens.TimelineTimeStyle.copy(color = FrostSoulOnSurfaceMuted),
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Repeat and queue are toggle-style controls, so they keep a soft container to make
            // their active/inactive state readable at a glance (also bumped up in size for a
            // sturdier touch target, matching the reference design).
            FSPlaybackModeButton(
                repeatMode = state.repeatMode,
                shuffleEnabled = state.shuffleModeEnabled,
                accent = state.palette.accent,
                buttonSize = 36.dp,
                iconSize = 19.dp,
                inactiveTint = Color(0xFFD7DBE0),
                activeTint = Color.White,
                onSetPlaybackMode = actions.onSetPlaybackMode,
            )
            FSIconButton(
                painter = painterResource(R.drawable.skip_previous),
                contentDescription = "Previous track",
                onClick = actions.onSkipPrevious,
                enabled = state.canSkipPrevious,
                buttonSize = 44.dp,
                iconSize = 34.dp,
                showContainer = false,
                forceWhite = true,
            )
            FSPlayButton(
                isPlaying = state.isPlaying,
                isBuffering = state.isBuffering,
                onClick = actions.onTogglePlayPause,
            )
            FSIconButton(
                painter = painterResource(R.drawable.skip_next),
                contentDescription = "Next track",
                onClick = actions.onSkipNext,
                enabled = state.canSkipNext,
                buttonSize = 44.dp,
                iconSize = 34.dp,
                showContainer = false,
                forceWhite = true,
            )
            FSIconButton(
                painter = painterResource(R.drawable.queue_music),
                contentDescription = "Open playback queue",
                onClick = onOpenQueue,
                buttonSize = 36.dp,
                iconSize = 19.dp,
                showContainer = false,
                forceWhite = true,
                tintOverride = Color(0xFFD7DBE0),
            )
        }
    }
}

@Composable
private fun FSPlaybackModeButton(
    repeatMode: Int,
    shuffleEnabled: Boolean,
    accent: Color,
    buttonSize: androidx.compose.ui.unit.Dp,
    iconSize: androidx.compose.ui.unit.Dp,
    inactiveTint: Color,
    activeTint: Color,
    onSetPlaybackMode: (repeatMode: Int, shuffleEnabled: Boolean) -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    var menuExpanded by remember { mutableStateOf(false) }

    val isLoopOne = !shuffleEnabled && repeatMode == androidx.media3.common.Player.REPEAT_MODE_ONE
    val isLoopAll = !shuffleEnabled && repeatMode == androidx.media3.common.Player.REPEAT_MODE_ALL
    val isActive = shuffleEnabled || isLoopOne || isLoopAll
    val iconRes = when {
        shuffleEnabled -> R.drawable.shuffle_on
        isLoopOne -> R.drawable.repeat_one
        else -> R.drawable.repeat
    }
    val contentDescription = when {
        shuffleEnabled -> "Shuffle is on (hold for options)"
        isLoopOne -> "Loop 1 is on (hold for options)"
        isLoopAll -> "Loop playlist is on (hold for options)"
        else -> "Playback mode off (tap to cycle, hold for options)"
    }

    Box(contentAlignment = Alignment.Center) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(buttonSize)
                .springPressFeedback(
                    interactionSource = interactionSource,
                    pressedScale = SpringFeedbackDefaults.IconPressScale,
                )
                .clip(CircleShape)
                .combinedClickable(
                    interactionSource = interactionSource,
                    indication = null,
                    role = Role.Button,
                    onClick = {
                        when {
                            shuffleEnabled -> onSetPlaybackMode(
                                androidx.media3.common.Player.REPEAT_MODE_OFF,
                                false,
                            )
                            isLoopOne -> onSetPlaybackMode(
                                androidx.media3.common.Player.REPEAT_MODE_OFF,
                                true,
                            )
                            isLoopAll -> onSetPlaybackMode(
                                androidx.media3.common.Player.REPEAT_MODE_ONE,
                                false,
                            )
                            else -> onSetPlaybackMode(
                                androidx.media3.common.Player.REPEAT_MODE_ALL,
                                false,
                            )
                        }
                    },
                    onLongClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        menuExpanded = true
                    },
                ),
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = contentDescription,
                tint = if (isActive) activeTint else inactiveTint.copy(alpha = 0.78f),
                modifier = Modifier.size(iconSize),
            )
        }

        DropdownMenu(
            expanded = menuExpanded,
            onDismissRequest = { menuExpanded = false },
            offset = DpOffset(0.dp, (-10).dp),
            containerColor = Color(0xFF14161D).copy(alpha = 0.94f),
            shape = RoundedCornerShape(18.dp),
            border = androidx.compose.foundation.BorderStroke(0.9.dp, Color.White.copy(alpha = 0.14f)),
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            ) {
                PlaybackModeMenuOption(
                    iconRes = R.drawable.repeat,
                    label = "Loop playlist",
                    selected = isLoopAll,
                    accent = accent,
                    onClick = {
                        onSetPlaybackMode(androidx.media3.common.Player.REPEAT_MODE_ALL, false)
                        menuExpanded = false
                    },
                )
                PlaybackModeMenuOption(
                    iconRes = R.drawable.repeat_one,
                    label = "Loop 1",
                    selected = isLoopOne,
                    accent = accent,
                    onClick = {
                        onSetPlaybackMode(androidx.media3.common.Player.REPEAT_MODE_ONE, false)
                        menuExpanded = false
                    },
                )
                PlaybackModeMenuOption(
                    iconRes = if (shuffleEnabled) R.drawable.shuffle_on else R.drawable.shuffle,
                    label = "Shuffle",
                    selected = shuffleEnabled,
                    accent = accent,
                    onClick = {
                        onSetPlaybackMode(androidx.media3.common.Player.REPEAT_MODE_OFF, true)
                        menuExpanded = false
                    },
                )
            }
        }
    }
}

@Composable
private fun PlaybackModeMenuOption(
    iconRes: Int,
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
) {
    val optionShape = RoundedCornerShape(12.dp)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .widthIn(min = 148.dp)
            .clip(optionShape)
            .background(if (selected) accent.copy(alpha = 0.20f) else Color.Transparent, optionShape)
            .border(
                width = if (selected) 0.9.dp else 0.dp,
                color = if (selected) accent.copy(alpha = 0.45f) else Color.Transparent,
                shape = optionShape,
            )
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 9.dp),
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = if (selected) accent else Color.White.copy(alpha = 0.86f),
            modifier = Modifier.size(18.dp),
        )
        Text(
            text = label,
            color = if (selected) Color.White else Color.White.copy(alpha = 0.86f),
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            maxLines = 1,
        )
    }
}

@Composable
private fun FSSleepTimerButton(
    active: Boolean,
    remainingMs: Long,
    accent: Color,
    onClick: () -> Unit,
    immersive: Boolean,
) {
    val label =
        if (!active) {
            ""
        } else if (remainingMs > 0L) {
            val totalSeconds = (remainingMs / 1_000L).toInt().coerceAtLeast(0)
            "%02d:%02d".format(totalSeconds / 60, totalSeconds % 60)
        } else {
            "END"
        }
    val interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    val baseInk = if (immersive) Color(0xFFD7DBE0) else FrostSoulTheme.colors.onSurface
    val iconTint = if (active) accent else baseInk.copy(alpha = 0.90f)
    val bgColor = if (active) accent.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.08f)
    val borderColor = if (active) accent.copy(alpha = 0.42f) else Color.White.copy(alpha = 0.14f)
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .height(40.dp)
            .springPressFeedback(
                interactionSource = interactionSource,
                pressedScale = SpringFeedbackDefaults.CompactPressScale,
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            ),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
            modifier = Modifier
                .height(34.dp)
                .then(if (active) Modifier.padding(horizontal = 0.dp) else Modifier.size(34.dp))
                .clip(CircleShape)
                .background(bgColor, CircleShape)
                .border(0.9.dp, borderColor, CircleShape)
                .padding(horizontal = if (active) 9.dp else 0.dp),
        ) {
            Icon(
                painter = painterResource(R.drawable.bedtime),
                contentDescription = if (active) "Cancel sleep timer ($label)" else "Set sleep timer",
                tint = iconTint,
                modifier = Modifier.size(17.dp),
            )
            if (active) {
                Text(
                    text = label,
                    color = accent,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun FSSpatialSoundButton(
    active: Boolean,
    accent: Color,
    onClick: () -> Unit,
    immersive: Boolean,
) {
    val interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    val baseInk = if (immersive) Color(0xFFD7DBE0) else FrostSoulTheme.colors.onSurface
    val iconTint = if (active) accent else baseInk.copy(alpha = 0.90f)
    val bgColor = if (active) accent.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.08f)
    val borderColor = if (active) accent.copy(alpha = 0.42f) else Color.White.copy(alpha = 0.14f)
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(width = 36.dp, height = 40.dp)
            .springPressFeedback(
                interactionSource = interactionSource,
                pressedScale = SpringFeedbackDefaults.IconPressScale,
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            ),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(bgColor, CircleShape)
                .border(0.9.dp, borderColor, CircleShape),
        ) {
            Icon(
                painter = painterResource(R.drawable.spatial_audio_ring),
                contentDescription = if (active) "Spatial audio (On)" else "Spatial audio shortcut",
                tint = iconTint,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun FSDownloadButton(
    progress: Float?,
    accent: Color = Color(0xFFD7DBE0),
    onClick: () -> Unit,
    immersive: Boolean = false,
) {
    val normalizedProgress = progress?.coerceIn(0f, 1f)
    val isDownloaded = normalizedProgress == 1f
    val isDownloading = normalizedProgress != null && normalizedProgress < 1f
    val interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    val baseInk = if (immersive) Color(0xFFD7DBE0) else FrostSoulTheme.colors.onSurface
    val contentColor = if (isDownloaded) Color(0xFFF4F6F9) else baseInk.copy(alpha = 0.90f)
    val pillFill = if (isDownloaded || isDownloading) accent.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.08f)
    val pillBorder = if (isDownloaded || isDownloading) accent.copy(alpha = 0.42f) else Color.White.copy(alpha = 0.14f)

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .height(40.dp)
            .springPressFeedback(
                interactionSource = interactionSource,
                pressedScale = SpringFeedbackDefaults.CompactPressScale,
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            ),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier
                .height(34.dp)
                .clip(CircleShape)
                .background(pillFill, CircleShape)
                .border(0.9.dp, pillBorder, CircleShape)
                .padding(horizontal = 9.dp),
        ) {
            if (isDownloading && normalizedProgress != null) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(14.dp),
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawArc(
                            color = contentColor.copy(alpha = 0.24f),
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.8.dp.toPx()),
                        )
                        drawArc(
                            color = accent,
                            startAngle = -90f,
                            sweepAngle = 360f * normalizedProgress,
                            useCenter = false,
                            style = androidx.compose.ui.graphics.drawscope.Stroke(
                                width = 1.8.dp.toPx(),
                                cap = StrokeCap.Round,
                            ),
                        )
                    }
                }
            } else {
                Icon(
                    painter = painterResource(R.drawable.ic_download),
                    contentDescription =
                        when {
                            isDownloaded -> "Downloaded"
                            else -> "Download song"
                        },
                    tint = if (isDownloaded) accent else contentColor,
                    modifier = Modifier.size(14.dp),
                )
            }
            Column(
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.Start,
            ) {
                Text(
                    text = "Download",
                    color = contentColor,
                    fontSize = 10.sp,
                    lineHeight = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                )
                when {
                    isDownloaded -> {
                        Text(
                            text = "Downloaded",
                            color = accent.copy(alpha = 0.92f),
                            fontSize = 8.sp,
                            lineHeight = 9.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                        )
                    }
                    normalizedProgress != null -> {
                        Text(
                            text = "${(normalizedProgress * 100f).toInt()}%",
                            color = contentColor.copy(alpha = 0.78f),
                            fontSize = 8.sp,
                            lineHeight = 9.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FSTwoDotButton(
    onClick: () -> Unit,
    immersive: Boolean = false,
) {
    val interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .size(width = 24.dp, height = 40.dp)
            .springPressFeedback(
                interactionSource = interactionSource,
                pressedScale = SpringFeedbackDefaults.IconPressScale,
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            ),
    ) {
        repeat(2) {
            Box(
                modifier = Modifier
                    .size(if (immersive) 6.dp else 5.5.dp)
                    .background(
                        if (immersive) Color(0xFFD7DBE0) else FrostSoulTheme.colors.onSurface,
                        androidx.compose.foundation.shape.CircleShape,
                    ),
            )
        }
    }
}

@Composable
private fun FSPlayButton(
    isPlaying: Boolean,
    isBuffering: Boolean,
    onClick: () -> Unit,
    // Flat = borderless, larger glyph (Immersive player); default keeps the ringed button.
    flat: Boolean = false,
) {
    val scale by animateFloatAsState(
        targetValue = if (isPlaying) 1f else 0.94f,
        animationSpec = spring(dampingRatio = 0.66f, stiffness = 540f),
        label = "fs-play-button-scale",
    )
    Box(
        contentAlignment = Alignment.Center,
        modifier =
            Modifier
                .size(if (flat) 72.dp else 64.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .clip(CircleShape)
                .then(if (flat) Modifier else Modifier.border(1.5.dp, Color.White.copy(alpha = 0.72f), CircleShape))
                .clickable(role = Role.Button, onClick = onClick)
                .semantics { contentDescription = if (isPlaying) "Pause" else "Play" },
    ) {
        if (isBuffering) {
            FSPlaybackBars(Modifier.size(30.dp), contentDescription = "Fetching song")
        } else {
            Icon(
                painter = painterResource(if (isPlaying) R.drawable.pause else R.drawable.play),
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(if (flat) 48.dp else 32.dp),
            )
        }
    }
}

/** One draw-only clock for all five bars; no recomposition or per-bar animators. */
@Composable
private fun FSPlaybackBars(
    modifier: Modifier = Modifier,
    color: Color = Color.White,
    animated: Boolean = true,
    contentDescription: String = "Playing",
) {
    val phase = remember { mutableFloatStateOf(0f) }
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(animated, lifecycleOwner) {
        if (!animated) return@LaunchedEffect
        val durationScale = coroutineContext[MotionDurationScale]
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            snapshotFlow { durationScale?.scaleFactor ?: 1f }.collectLatest { scale ->
                if (scale <= 0f) return@collectLatest
                var previousFrame = 0L
                while (isActive) {
                    withFrameNanos { now ->
                        if (previousFrame != 0L) {
                            val elapsed = (now - previousFrame).coerceAtMost(100_000_000L)
                            phase.floatValue = (phase.floatValue + elapsed / 1_000_000_000f * GlowTwoPi / (1.1f * scale)) % GlowTwoPi
                        }
                        previousFrame = now
                    }
                    delay(24L)
                }
            }
        }
    }
    Canvas(modifier.semantics { this.contentDescription = contentDescription }) {
        val step = size.width / 6f
        repeat(5) { index ->
            val wave = (sin(phase.floatValue + index * 1.15f) + 1f) * 0.5f
            val height = size.height * (0.22f + 0.64f * wave)
            val x = step * (index + 1)
            drawLine(color, Offset(x, center.y - height / 2f), Offset(x, center.y + height / 2f), strokeWidth = step * 0.48f, cap = StrokeCap.Round)
        }
    }
}

@Composable
internal fun FrostSoulPagerDots(
    pageCount: Int,
    selectedPage: Int,
    selectedPageOffsetFraction: Float = 0f,
    emphasizeSelected: Boolean = true,
    onPageSelected: (Int) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val pagerPosition =
        (selectedPage + selectedPageOffsetFraction)
            .coerceIn(0f, (pageCount - 1).coerceAtLeast(0).toFloat())
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier,
    ) {
        repeat(pageCount) { index ->
            val selection = (1f - kotlin.math.abs(pagerPosition - index.toFloat())).coerceIn(0f, 1f)
            val width = if (emphasizeSelected) 7.dp + (22.dp - 7.dp) * selection else 7.dp
            val alpha = if (emphasizeSelected) 0.36f + (1f - 0.36f) * selection else if (index == selectedPage) 0.95f else 0.34f
            Box(
                modifier =
                    Modifier
                        .height(4.dp)
                        .width(width)
                        .graphicsLayer {
                            this.alpha = alpha
                            shadowElevation = 10.dp.toPx() * selection
                        }
                        .clip(androidx.compose.foundation.shape.CircleShape)
                        .background(if (selection > 0.5f) Color.White else Color.White.copy(alpha = 0.34f))
                        .clickable { onPageSelected(index) },
            )
        }
    }
}

@Composable
private fun FrostSoulArtistDialog(
    artists: List<FrostSoulArtist>,
    onDismiss: () -> Unit,
    onOpenArtist: (String) -> Unit,
) {
    FSGlassCard(
        accent = Color.White,
        modifier = Modifier.fillMaxWidth().height(300.dp),
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Artists involved",
                    color = FrostSoulOnSurface,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                )
                FSIconButton(
                    painter = painterResource(R.drawable.close),
                    contentDescription = "Close artists dialog",
                    onClick = onDismiss,
                    compact = true,
                )
            }
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(top = 12.dp),
            ) {
                artists.forEach { artist ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),

                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(androidx.compose.foundation.shape.CircleShape)
                                .background(FrostSoulSurfaceElevated)
                                .clickable(enabled = !artist.id.isNullOrBlank()) {
                                    artist.id?.let(onOpenArtist)
                                },
                        ) {
                            if (artist.artworkUrl.isNullOrBlank()) {
                                Icon(
                                    painter = painterResource(R.drawable.artist),
                                    contentDescription = null,
                                    tint = FrostSoulOnSurface.copy(alpha = 0.72f),
                                    modifier = Modifier.size(24.dp),
                                )
                            } else {
                                AsyncImage(
                                    model = artist.artworkUrl,
                                    contentDescription = "${artist.name} artist image",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                        }
                        Text(
                            text = artist.name,
                            color = FrostSoulOnSurface,
                            fontSize = 17.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(start = 14.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FrostSoulMainLyricPreview(
    uiState: FrostSoulPlayerUiState,
    onlyCurrentLine: Boolean = false,
    // The artwork-blur player wants exactly the current 2-line block, bigger and more
    // prominent, with no extra trailing preview lines below it (reference: a clean 2-line
    // block only). The vinyl page still uses onlyCurrentLine = true (single line) and is
    // unaffected by this flag.
    showExtraPreviewLines: Boolean = !onlyCurrentLine,
    maxLinesPerLyric: Int = 2,
    horizontalPadding: Dp = PlayerLayoutTokens.MasterHorizontalPadding,
    // The vinyl page pulls the lyric up under the artist name and centers it, QQ Music-style,
    // instead of leaving it start-aligned at the bottom of the page.
    centered: Boolean = false,
    // Optional typography overrides; defaults keep the existing look for every other page.
    currentWeight: FontWeight = FontWeight.Bold,
    currentFontSize: androidx.compose.ui.unit.TextUnit? = null,
    currentLineHeight: androidx.compose.ui.unit.TextUnit? = null,
    nextFontSize: androidx.compose.ui.unit.TextUnit = 14.sp,
    nextLineHeight: androidx.compose.ui.unit.TextUnit = 19.sp,
    nextAlpha: Float = 0.58f,
    lineSpacing: Dp = 6.dp,
    modifier: Modifier = Modifier,
) {
    val currentLine = uiState.currentLyricModel
    if (currentLine == null && uiState.lyricPreviewLines.isEmpty()) return
    val lyricTextAlign = if (centered) TextAlign.Center else TextAlign.Start

    Column(
        horizontalAlignment = if (centered) Alignment.CenterHorizontally else Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(lineSpacing),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = horizontalPadding),
    ) {
        currentLine?.let { line ->
            Text(
                text = line.asMainPlayerKaraokeText(
                    currentWordIndex = uiState.currentWordIndex,
                    wordProgress = uiState.currentWordProgress,
                    lineProgress = uiState.currentLineProgress,
                ),
                color = FrostSoulOnSurface.copy(alpha = 0.96f),
                fontSize = currentFontSize ?: if (onlyCurrentLine) 19.sp else 21.sp,
                lineHeight = currentLineHeight ?: if (onlyCurrentLine) 25.sp else 28.sp,
                fontWeight = currentWeight,
                maxLines = if (onlyCurrentLine) 1 else maxLinesPerLyric,
                overflow = TextOverflow.Ellipsis,
                textAlign = lyricTextAlign,
                modifier = Modifier.fillMaxWidth(),
            )
        } ?: uiState.currentLyricLine?.takeIf { it.isNotBlank() }?.let { line ->
            Text(
                text = line,
                color = FrostSoulOnSurface.copy(alpha = 0.96f),
                fontSize = currentFontSize ?: if (onlyCurrentLine) 19.sp else 21.sp,
                lineHeight = currentLineHeight ?: if (onlyCurrentLine) 25.sp else 28.sp,
                fontWeight = currentWeight,
                maxLines = if (onlyCurrentLine) 1 else maxLinesPerLyric,
                overflow = TextOverflow.Ellipsis,
                textAlign = lyricTextAlign,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (showExtraPreviewLines) {
            uiState.lyricPreviewLines.drop(1).take(1).forEach { line ->
                Text(
                    text = line,
                    color = FrostSoulOnSurfaceMuted.copy(alpha = nextAlpha),
                    fontSize = nextFontSize,
                    lineHeight = nextLineHeight,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = lyricTextAlign,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

private fun LyricsLine.asMainPlayerKaraokeText(
    currentWordIndex: Int,
    wordProgress: Float,
    lineProgress: Float,
): androidx.compose.ui.text.AnnotatedString =
    buildAnnotatedString {
        if (words.isEmpty()) {
            val fill = lineProgress.coerceIn(0f, 1f)
            withStyle(
                SpanStyle(
                    color = Color.White.copy(alpha = 0.68f + (0.32f * fill)),
                    shadow = Shadow(
                        color = Color.White.copy(alpha = 0.32f * fill),
                        blurRadius = 14f * fill,
                    ),
                ),
            ) {
                append(text)
            }
            return@buildAnnotatedString
        }

        words.forEachIndexed { index, word ->
            val fill = when {
                index < currentWordIndex -> 1f
                index == currentWordIndex -> wordProgress.coerceIn(0f, 1f)
                else -> 0f
            }
            val wordColor = when {
                fill <= 0.02f -> FrostSoulOnSurfaceMuted.copy(alpha = 0.72f)
                fill >= 0.98f -> Color.White
                else -> Color.Unspecified
            }
            val brush = if (fill > 0.02f && fill < 0.98f) {
                Brush.horizontalGradient(
                    colorStops = arrayOf(
                        0f to Color.White,
                        fill to Color.White,
                        (fill + 0.02f).coerceAtMost(1f) to FrostSoulOnSurfaceMuted.copy(alpha = 0.72f),
                        1f to FrostSoulOnSurfaceMuted.copy(alpha = 0.72f),
                    ),
                )
            } else {
                null
            }
            withStyle(
                if (brush != null) {
                    SpanStyle(
                        brush = brush,
                        shadow = if (fill > 0.02f) Shadow(color = Color.White.copy(alpha = 0.44f * fill), blurRadius = 14f * fill) else null,
                    )
                } else {
                    SpanStyle(
                        color = wordColor,
                        shadow = if (fill > 0.02f) Shadow(color = Color.White.copy(alpha = 0.44f * fill), blurRadius = 14f * fill) else null,
                    )
                },
            ) {
                append(word.text)
                if (index < words.lastIndex && word.text.lastOrNull()?.isWhitespace() != true) append(" ")
            }
        }
    }

@Composable
private fun FrostSoulAlbumPage(
    uiState: FrostSoulPlayerUiState,
    actions: FrostSoulPlayerActions,
    onOpenQueue: () -> Unit,
    onOpenOptions: () -> Unit,
    onSearchTrack: () -> Unit,
    onShowArtists: () -> Unit,
    onSeekDraggingChanged: (Boolean) -> Unit = {},
    onOpenLyrics: () -> Unit = {},
) {
    Box(modifier = Modifier.fillMaxSize().padding(horizontal = PlayerLayoutTokens.MasterHorizontalPadding)) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top,
            modifier = Modifier.fillMaxSize().padding(bottom = 8.dp),
        ) {
            Spacer(Modifier.height(8.dp))
            FSAlbumArt(
                artworkUrl = uiState.track.artworkUrl,
                title = uiState.track.title,
                isPlaying = uiState.isPlaying,
                palette = uiState.palette,
                modifier = Modifier
                    .fillMaxWidth()
                    .sizeIn(maxWidth = PlayerLayoutTokens.TurntableCardSize)
                    .aspectRatio(1f),
            )
            Row(
                horizontalArrangement = Arrangement.End,
                modifier = Modifier.fillMaxWidth().padding(top = 6.dp, end = 4.dp),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    FrostSoulFullPlayerLikeButton(
                        videoId = uiState.track.id,
                        isLiked = uiState.track.isLiked,
                        onClick = actions.onToggleLike,
                    )
                }
            }
            Column(
                horizontalAlignment = Alignment.Start,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
            ) {
                    Text(
                        text = uiState.track.title,
                        style = PlayerLayoutTokens.TrackTitleStyle.copy(color = FrostSoulOnSurface),
                        maxLines = 1,
                        modifier = Modifier
                            .fillMaxWidth()
                            .basicMarquee(iterations = Int.MAX_VALUE)
                            .clickable(onClick = onSearchTrack),
                    )
                    Text(
                        text = uiState.track.artist,
                        style = PlayerLayoutTokens.ArtistSubtitleStyle.copy(color = FrostSoulOnSurfaceMuted),
                        maxLines = 1,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 3.dp)
                            .basicMarquee(iterations = Int.MAX_VALUE)
                            .clickable(onClick = onShowArtists),
                    )
                    // Current lyric line sits directly under the artist name, flush with its
                    // left edge (same vertical line as the title/artist), and is tappable to jump
                    // straight to the full Lyrics page.
                    FrostSoulMainLyricPreview(
                        uiState = uiState,
                        onlyCurrentLine = true,
                        horizontalPadding = 0.dp,
                        centered = false,
                        modifier = Modifier
                            .padding(top = 10.dp)
                            .clickable(onClick = onOpenLyrics),
                    )
            }
            Spacer(modifier = Modifier.weight(1f))
            FSPlayerControls(
                    state = uiState,
                    actions = actions,
                    onOpenQueue = onOpenQueue,
                    modifier = Modifier.padding(top = 2.dp),
                    immersive = true,
                    onSeekDraggingChanged = onSeekDraggingChanged,
            )
        }
    }
}

@Composable
private fun FrostSoulArtworkBlurAlbumPage(
    uiState: FrostSoulPlayerUiState,
    actions: FrostSoulPlayerActions,
    onOpenQueue: () -> Unit,
    onOpenOptions: () -> Unit,
    onSearchTrack: () -> Unit,
    onShowArtists: () -> Unit,
    onSeekDraggingChanged: (Boolean) -> Unit = {},
    topInset: Dp = 0.dp,
    swipeDistance: () -> Float = { 0f },
    modifier: Modifier = Modifier,
) {
    val artworkHeaderBlur =
        if (uiState.blurRadius > 0f) {
            (uiState.blurRadius + 18f).coerceIn(18f, 120f)
        } else {
            0f
        }
    val immersiveBlurRadius = artworkHeaderBlur.coerceAtLeast(28f).coerceAtMost(72f)
    val sharpArtworkUrl = uiState.canvasStaticUrl ?: uiState.track.artworkUrl
    val hasCanvas = !uiState.canvasPrimaryUrl.isNullOrBlank() || !uiState.canvasFallbackUrl.isNullOrBlank()
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        // Artwork header scales with the page (about half the screen, matching the reference)
        // instead of a fixed dp, so title / lyrics / controls keep the same proportions on any device.
        val headerHeight = (maxHeight * 0.5f).coerceIn(280.dp, PlayerLayoutTokens.ArtworkBlurHeaderHeight + 34.dp)
        if (!sharpArtworkUrl.isNullOrBlank()) {
            AsyncImage(
                model = sharpArtworkUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .blur(immersiveBlurRadius.dp, BlurredEdgeTreatment.Rectangle)
                    .graphicsLayer { alpha = 0.92f * (1f - swipeDistance()).coerceIn(0f, 1f) },
            )
        } else {
            Box(
                modifier = Modifier.fillMaxSize().background(
                    Brush.verticalGradient(
                        colors = listOf(uiState.palette.artworkPrimary, uiState.palette.artworkSecondary),
                    ),
                ),
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = (1f - swipeDistance()).coerceIn(0f, 1f) }
                .background(
                Brush.verticalGradient(
                    0f to Color.Black.copy(alpha = 0.20f),
                    0.48f to Color.Transparent,
                    0.74f to Color.Black.copy(alpha = 0.56f),
                    1f to Color.Black.copy(alpha = 0.88f),
                ),
            ),
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .windowInsetsPadding(WindowInsets.systemBars.only(WindowInsetsSides.Bottom))
                .padding(bottom = PlayerLayoutTokens.ImmersiveControlsReserve),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
            // Full-bleed artwork header: the image spans the whole width with no card
       // inset, and fades edge-to-edge into the page background so the thumbnail
            // reads as one seamless surface (QQ Music "immersive cover" behaviour).
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    // Cover runs from the very top of the screen (under the status bar).
                    .height(headerHeight + topInset)
                    // Dissolve faster than the backdrop so the cover's vertical edge is gone
                    // before it can read as a hard-cut card while swiping.
                    .graphicsLayer { alpha = (1f - swipeDistance() * 1.6f).coerceIn(0f, 1f) }
                    .clipToBounds(),
            ) {
                if (!sharpArtworkUrl.isNullOrBlank()) {
                    // The blurred artwork is already rendered full-screen underneath this header.
                    // Mask the sharp cover at its lower edge instead of painting a black fade over
                    // it; this lets the two layers actually dissolve into one another like the
                    // original ArchiveTune Immersive Extended player.
                    AsyncImage(
                        model = sharpArtworkUrl,
                        contentDescription = "Album artwork",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .playerArtwork(expanded = true)
                            // FS-BUG-IMMERSIVE-BORDER: BlendMode.DstIn only combines correctly
                            // with what's *already inside this composable's own layer*. Without
                            // an explicit offscreen layer here, this image shares the pager
                            // page's layer, and DstIn ends up cutting into whatever else is
                            // already drawn there instead of just fading this image's own alpha
                            // to transparent — which is exactly why the header shows a hard
                            // rectangular edge (the "border line square") while settled on the
                            // current page. It only looked fixed mid-drag because the pager's
                            // own alpha-fade on adjacent pages happened to force an offscreen
                            // layer at that moment. Forcing it here directly makes the fade
                            // isolated and consistent regardless of pager/drag state.
                            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                            .drawWithContent {
                                drawContent()
                                drawRect(
                                    brush = Brush.verticalGradient(
                                        0.00f to Color.White,
                                        0.48f to Color.White,
                                        0.68f to Color.White.copy(alpha = 0.96f),
                                        0.82f to Color.White.copy(alpha = 0.72f),
                                        0.93f to Color.White.copy(alpha = 0.28f),
                                        1.00f to Color.Transparent,
                                    ),
                                    blendMode = BlendMode.DstIn,
                                )
                            },
                    )
                    if (hasCanvas) {
                        CanvasArtworkPlayer(
                            primaryUrl = uiState.canvasPrimaryUrl,
                            fallbackUrl = uiState.canvasFallbackUrl,
                            isPlaying = uiState.isPlaying,
                            resizeMode = androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_ZOOM,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier.fillMaxWidth().background(
                            Brush.verticalGradient(
                                colors = listOf(uiState.palette.artworkPrimary, uiState.palette.artworkSecondary),
                            ),
                        ),
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = PlayerLayoutTokens.ImmersiveHorizontalPadding,
                        end = PlayerLayoutTokens.ImmersiveHorizontalPadding,
                        top = 24.dp,
                        bottom = 18.dp,
                    ),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = uiState.track.title,
                        style = PlayerLayoutTokens.ImmersiveTitleStyle.copy(color = FrostSoulOnSurface),
                        maxLines = 1,
                        modifier = Modifier
                            .fillMaxWidth()
                            .basicMarquee(iterations = Int.MAX_VALUE)
                            .clickable(onClick = onSearchTrack),
                    )
                    Text(
                        text = uiState.track.artist,
                        style = PlayerLayoutTokens.ImmersiveArtistStyle.copy(color = FrostSoulOnSurfaceMuted.copy(alpha = 0.90f)),
                        maxLines = 1,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp)
                            .basicMarquee(iterations = Int.MAX_VALUE)
                            .clickable(onClick = onShowArtists),
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(start = 8.dp),
                ) {
                    FrostSoulFullPlayerLikeButton(
                        videoId = uiState.track.id,
                        isLiked = uiState.track.isLiked,
                        onClick = actions.onToggleLike,
                        flatCount = true,
                    )
                }
            }

            // Two even, regular-weight lines: current line bright, next line dimmed.
            FrostSoulMainLyricPreview(
                uiState = uiState,
                showExtraPreviewLines = true,
                maxLinesPerLyric = 1,
                horizontalPadding = PlayerLayoutTokens.ImmersiveHorizontalPadding,
                currentWeight = FontWeight.Medium,
                currentFontSize = 18.sp,
                currentLineHeight = 25.sp,
                nextFontSize = 18.sp,
                nextLineHeight = 25.sp,
                nextAlpha = 0.52f,
                lineSpacing = 12.dp,
                modifier = Modifier.heightIn(min = 68.dp),
            )
        }

        }

        // Seekbar + transport controls are pinned to the bottom of the page (as in the reference),
        // so the gap between lyrics and seekbar absorbs any spare height instead of leaving dead space below.
        FrostSoulImmersiveControls(
            state = uiState,
            actions = actions,
            accent = uiState.palette.accent,
            onOpenQueue = onOpenQueue,
            onSeekDraggingChanged = onSeekDraggingChanged,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.systemBars.only(WindowInsetsSides.Bottom))
                .padding(horizontal = PlayerLayoutTokens.ImmersiveHorizontalPadding)
                .padding(bottom = 12.dp),
        )
        // Top-right overflow menu, level with the collapse chevron / pager dots header.
        val artworkTransition = LocalPlayerArtworkTransition.current
        androidx.compose.material3.IconButton(
            onClick = onOpenOptions,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 8.dp + topInset, end = 14.dp)
                .size(48.dp)
                .graphicsLayer {
                    val sheetProgress = artworkTransition?.let { it.sheet.progress } ?: 1f
                    alpha = ((sheetProgress - 0.90f) / 0.08f).coerceIn(0f, 1f)
                },
        ) {
            Icon(
                painter = painterResource(R.drawable.more_vert),
                contentDescription = "More options",
                tint = Color.White.copy(alpha = 0.90f),
                modifier = Modifier.size(24.dp),
            )
        }
    }
}

@Composable
private fun FrostSoulImmersiveControls(
    state: FrostSoulPlayerUiState,
    actions: FrostSoulPlayerActions,
    accent: Color,
    onOpenQueue: () -> Unit,
    onSeekDraggingChanged: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val timeStyle = PlayerLayoutTokens.TimelineTimeStyle.copy(fontSize = 13.sp)
    Column(modifier = modifier.fillMaxWidth()) {
        // Thin rounded bar, no resting thumb; the thumb only appears while scrubbing.
        FSSeekbar(
            progress = state.progress,
            durationMs = state.safeDurationMs,
            onSeek = actions.onSeek,
            accent = accent,
            onDraggingChanged = onSeekDraggingChanged,
            showThumb = false,
            trackThickness = 5.dp,
            inactiveAlpha = 0.24f,
            modifier = Modifier.fillMaxWidth(),
        )
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(state.positionMs.asFrostSoulClockTime(), style = timeStyle)
            Text(state.safeDurationMs.asFrostSoulClockTime(), style = timeStyle)
        }
        // Minimal transport row: repeat | previous | play/pause | next | queue.
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 26.dp, bottom = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FSPlaybackModeButton(
                repeatMode = state.repeatMode,
                shuffleEnabled = state.shuffleModeEnabled,
                accent = accent,
                buttonSize = 48.dp,
                iconSize = 26.dp,
                inactiveTint = Color.White,
                activeTint = accent,
                onSetPlaybackMode = actions.onSetPlaybackMode,
            )
            androidx.compose.material3.IconButton(
                onClick = actions.onSkipPrevious,
                enabled = state.canSkipPrevious,
                modifier = Modifier.size(60.dp),
            ) {
                Icon(
                    painterResource(R.drawable.skip_previous),
                    "Previous track",
                    tint = Color.White.copy(alpha = if (state.canSkipPrevious) 1f else 0.3f),
                    modifier = Modifier.size(42.dp),
                )
            }
            FSPlayButton(
                isPlaying = state.isPlaying,
                isBuffering = state.isBuffering,
                onClick = actions.onTogglePlayPause,
                flat = true,
            )
            androidx.compose.material3.IconButton(
                onClick = actions.onSkipNext,
                enabled = state.canSkipNext,
                modifier = Modifier.size(60.dp),
            ) {
                Icon(
                    painterResource(R.drawable.skip_next),
                    "Next track",
                    tint = Color.White.copy(alpha = if (state.canSkipNext) 1f else 0.3f),
                    modifier = Modifier.size(42.dp),
                )
            }
            androidx.compose.material3.IconButton(onClick = onOpenQueue, modifier = Modifier.size(48.dp)) {
                Icon(
                    painterResource(R.drawable.list),
                    "Open queue",
                    tint = Color.White.copy(alpha = 0.78f),
                    modifier = Modifier.size(26.dp),
                )
            }
        }
    }
}

@Composable
private fun FrostSoulFullPlayerLikeButton(
    videoId: String,
    isLiked: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    // Flat = plain white heart with an un-chipped count beside it (Immersive player).
    flatCount: Boolean = false,
) {
    var likeCount by remember(videoId) { mutableStateOf<Int?>(null) }
    LaunchedEffect(videoId) {
        if (videoId.isNotBlank()) likeCount = YouTube.getMediaInfo(videoId).getOrNull()?.like
    }
    val tint = if (isLiked) Color(0xFFFF3B4D) else if (flatCount) Color.White.copy(alpha = 0.92f) else {
        if (FrostSoulTheme.colors.background.luminance() > 0.5f) Color.Black else Color(0xFFD7DBE0)
    }
    val count = likeCount ?: 0
    val interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier
            .height(40.dp)
            .springPressFeedback(
                interactionSource = interactionSource,
                pressedScale = SpringFeedbackDefaults.CompactPressScale,
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 4.dp),
    ) {
        if (count > 0) {
            if (flatCount) {
                Text(
                    text = formatLikeCount(count),
                    color = Color.White.copy(alpha = 0.80f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    softWrap = false,
                )
            } else {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.09f), CircleShape)
                        .border(0.8.dp, Color.White.copy(alpha = 0.14f), CircleShape)
                        .padding(horizontal = 7.dp, vertical = 2.dp),
                ) {
                    Text(
                        text = formatLikeCount(count),
                        color = tint,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
        }
        Icon(
            painter = painterResource(if (isLiked) R.drawable.favorite else R.drawable.favorite_border),
            contentDescription = if (isLiked) "Unlike track" else "Like track",
            tint = tint,
            modifier = Modifier.size(24.dp),
        )
    }
}

@Composable
private fun FrostSoulOutputDeviceButton(
    device: dev.vxs.frostsoulx.models.ActiveOutputDevice,
    accent: Color,
    onClick: () -> Unit,
    immersive: Boolean = false,
) {
    val interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    val isExternal =
        device.type.isProduct ||
            device.type == dev.vxs.frostsoulx.models.PlayerOutputDevice.Headset ||
            device.type == dev.vxs.frostsoulx.models.PlayerOutputDevice.Hdmi
    val baseInk = if (immersive) Color(0xFFD7DBE0) else FrostSoulTheme.colors.onSurface
    val iconTint = if (isExternal) accent else baseInk.copy(alpha = 0.90f)
    val contentColor = if (isExternal) Color(0xFFF4F6F9) else baseInk.copy(alpha = 0.90f)
    val pillFill = if (isExternal) accent.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.08f)
    val pillBorder = if (isExternal) accent.copy(alpha = 0.42f) else Color.White.copy(alpha = 0.14f)
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .height(40.dp)
            .springPressFeedback(
                interactionSource = interactionSource,
                pressedScale = SpringFeedbackDefaults.CompactPressScale,
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            ),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier
                .height(34.dp)
                .clip(CircleShape)
                .background(pillFill, CircleShape)
                .border(0.9.dp, pillBorder, CircleShape)
                .padding(horizontal = 9.dp),
        ) {
            androidx.compose.material3.Icon(
                imageVector = device.type.imageVector,
                contentDescription = "Audio output device",
                tint = iconTint,
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = device.name,
                color = contentColor,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.widthIn(max = 58.dp),
            )
        }
    }
}

@Composable
private fun FrostSoulPlayerOptionsSheet(
    accent: Color,
    onDismiss: () -> Unit,
    onOpenAudioOutput: () -> Unit,
    onShareSong: () -> Unit,
    onOpenQueue: () -> Unit,
    onOpenLyrics: () -> Unit,
    onToggleLike: () -> Unit,
) {
    val options =
        listOf(
            Triple(R.drawable.playlist_play, "Queue", true),
            Triple(R.drawable.lyrics, "Lyrics", true),
            Triple(R.drawable.bluetooth, "Audio output", true),
            Triple(R.drawable.share, "Share Song", true),
            Triple(R.drawable.favorite_border, "Like track", true),
        )
    FSGlassCard(
        accent = accent,
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 14.dp)
                .height(468.dp)
                .graphicsLayer {
                    shadowElevation = 28.dp.toPx()
                    shape = RoundedCornerShape(30.dp)
                    clip = false
                },
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 10.dp),
        ) {
            Box(
                modifier =
                    Modifier
                        .align(Alignment.CenterHorizontally)
                        .width(42.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(FrostSoulOnSurfaceMuted.copy(alpha = 0.35f)),
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().padding(top = 14.dp, bottom = 12.dp),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Player controls",
                        color = FrostSoulTheme.colors.onSurface,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = "Quick access for this track",
                        color = FrostSoulTheme.colors.onSurfaceMuted,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 3.dp),
                    )
                }
                FSIconButton(
                    painter = painterResource(R.drawable.close),
                    contentDescription = "Close player options",
                    onClick = onDismiss,
                    compact = true,
                )
            }
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
            ) {
                options.forEach { (icon, label, actionable) ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    if (actionable) FrostSoulTheme.colors.surface.copy(alpha = 0.58f)
                                    else Color.Transparent,
                                )
                                .clickable(enabled = actionable) {
                                    if (actionable) {
                                        when (label) {
                                            "Queue" -> onOpenQueue()
                                            "Lyrics" -> onOpenLyrics()
                                            "Audio output" -> onOpenAudioOutput()
                                            "Share Song" -> onShareSong()
                                            "Like track" -> onToggleLike()
                                        }
                                        onDismiss()
                                    }
                                }
                                .padding(horizontal = 14.dp),
                    ) {
                        Icon(
                            painter = painterResource(icon),
                            contentDescription = null,
                            tint = if (actionable) accent else FrostSoulOnSurfaceMuted,
                            modifier = Modifier.size(21.dp),
                        )
                        Column(modifier = Modifier.padding(start = 14.dp)) {
                            Text(
                                text = label,
                                color = FrostSoulTheme.colors.onSurface,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class FrostSoulRecommendedTrack(
    val metadata: MediaMetadata,
    val badge: String? = null,
)

private data class FrostSoulRecommendationsFeed(
    val isLoading: Boolean = true,
    val mediaInfo: MediaInfo? = null,
    val releaseDateText: String? = null,
    val albumTracks: List<FrostSoulRecommendedTrack> = emptyList(),
    val artistPopularTracks: List<FrostSoulRecommendedTrack> = emptyList(),
    val similarTracks: List<FrostSoulRecommendedTrack> = emptyList(),
)

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun FrostSoulRecommendationsPage(
    uiState: FrostSoulPlayerUiState,
    actions: FrostSoulPlayerActions,
    onOpenArtist: (String) -> Unit = {},
) {
    val database = LocalDatabase.current
    val currentTrack = uiState.track
    val primaryArtist = currentTrack.artists.firstOrNull { !it.id.isNullOrBlank() || it.name.isNotBlank() }

    val recommendationFeed by produceState(
        initialValue = FrostSoulRecommendationsFeed(isLoading = true),
        key1 = currentTrack.id,
        key2 = currentTrack.albumId,
    ) {
        value = withContext(Dispatchers.IO) {
            coroutineScope {
                val mediaInfoDeferred = async { YouTube.getMediaInfo(currentTrack.id).getOrNull() }
                val localSongDeferred = async { runCatching { database.getSongById(currentTrack.id) }.getOrNull() }
                val albumDeferred = async {
                    currentTrack.albumId?.takeIf { it.isNotBlank() }?.let { albumId ->
                        val remoteAlbum = YouTube.album(albumId).getOrNull()
                        val remoteSongs = remoteAlbum?.songs?.map { songItem ->
                            val mapped = songItem.toMediaMetadata()
                            if (mapped.album == null) {
                                mapped.copy(album = MediaMetadata.Album(id = albumId, title = remoteAlbum.album.title))
                            } else {
                                mapped
                            }
                        }.orEmpty()
                        val localSongs = if (remoteSongs.isEmpty()) {
                            runCatching {
                                database.albumSongs(albumId).firstOrNull()?.map { it.toMediaMetadata() }.orEmpty()
                            }.getOrDefault(emptyList())
                        } else {
                            emptyList()
                        }
                        remoteAlbum?.album?.year to (remoteSongs.ifEmpty { localSongs })
                    }
                }
                val nextDeferred = async {
                    val nextResult = YouTube.next(WatchEndpoint(videoId = currentTrack.id)).getOrNull()
                    val relatedSongs = nextResult?.relatedEndpoint?.let { endpoint ->
                        YouTube.related(endpoint).getOrNull()?.songs.orEmpty()
                    }.orEmpty()
                    (nextResult?.items.orEmpty() + relatedSongs)
                        .distinctBy { it.id }
                        .map { it.toMediaMetadata() }
                }

                val mediaInfo = mediaInfoDeferred.await()
                val localSong = localSongDeferred.await()
                val resolvedArtistId = primaryArtist?.id?.takeIf { it.isNotBlank() }
                    ?: mediaInfo?.authorId?.takeIf { it.isNotBlank() }

                val artistPage = resolvedArtistId?.let { artistId ->
                    YouTube.artist(artistId).getOrNull()
                }
                val remoteArtistSongs = artistPage?.sections.orEmpty()
                    .sortedByDescending { section ->
                        val lower = section.title.lowercase()
                        when {
                            "song" in lower || "popular" in lower || "top" in lower -> 2
                            "single" in lower || "release" in lower -> 1
                            else -> 0
                        }
                    }
                    .flatMap { section -> section.items.filterIsInstance<SongItem>() }
                    .map { it.toMediaMetadata() }
                val localArtistSongs = if (remoteArtistSongs.isEmpty() && resolvedArtistId != null) {
                    runCatching {
                        database.artistSongsByPlayTimeAsc(resolvedArtistId).firstOrNull()?.map { it.toMediaMetadata() }.orEmpty()
                    }.getOrDefault(emptyList())
                } else {
                    emptyList()
                }
                val artistPool = (remoteArtistSongs.ifEmpty { localArtistSongs })
                    .filter { it.id != currentTrack.id }
                    .distinctBy { it.id }

                val albumPair = albumDeferred.await()
                val albumYear = albumPair?.first
                val albumPool = albumPair?.second.orEmpty()
                    .distinctBy { it.id }

                val currentArtistNames = currentTrack.artists
                    .map { it.name.trim().lowercase() }
                    .filter { it.isNotBlank() }
                    .toSet()
                val currentArtistIds = currentTrack.artists
                    .mapNotNull { it.id?.trim()?.takeIf(String::isNotBlank) }
                    .toSet()

                val isSameArtist: (MediaMetadata) -> Boolean = { meta ->
                    meta.artists.any { a ->
                        (a.id != null && a.id in currentArtistIds) ||
                            a.name.trim().lowercase() in currentArtistNames
                    }
                }
                val isSameAlbum: (MediaMetadata) -> Boolean = { meta ->
                    currentTrack.albumId != null && meta.album?.id == currentTrack.albumId
                }

                val relatedPool = nextDeferred.await()
                    .filter { it.id != currentTrack.id }
                    .distinctBy { it.id }

                // Recommendation pool strictly follows the current song ONLY, prioritizing:
                // 1) Current artist's popular / other tracks and current album tracks
                // 2) Songs directly related/similar to the current song.
                val similarOrdered = buildList {
                    val seen = HashSet<String>()
                    seen += currentTrack.id
                    fun appendAll(items: List<MediaMetadata>, badge: String?) {
                        items.forEach { meta ->
                            if (seen.add(meta.id)) {
                                add(FrostSoulRecommendedTrack(metadata = meta, badge = badge))
                            }
                        }
                    }
                    appendAll(relatedPool.filter(isSameArtist), "SAME ARTIST")
                    appendAll(albumPool.filter { it.id != currentTrack.id }, "FROM ALBUM")
                    appendAll(artistPool, "POPULAR")
                    appendAll(relatedPool.filter(isSameAlbum), "FROM ALBUM")
                    appendAll(relatedPool.filterNot { isSameArtist(it) || isSameAlbum(it) }, null)
                }.take(12)

                val releaseText = mediaInfo?.uploadDate?.takeIf { it.isNotBlank() }
                    ?: albumYear?.toString()
                    ?: localSong?.song?.year?.toString()
                    ?: localSong?.album?.year?.toString()

                FrostSoulRecommendationsFeed(
                    isLoading = false,
                    mediaInfo = mediaInfo,
                    releaseDateText = releaseText,
                    albumTracks = albumPool.take(8).map { FrostSoulRecommendedTrack(it, "ALBUM") },
                    artistPopularTracks = artistPool.take(6).map { FrostSoulRecommendedTrack(it, "POPULAR") },
                    similarTracks = similarOrdered,
                )
            }
        }
    }

    val similarIdsKey = remember(recommendationFeed.similarTracks) {
        recommendationFeed.similarTracks.joinToString("|") { it.metadata.id }
    }
    val viewCounts by produceState<Map<String, Int?>>(emptyMap(), similarIdsKey) {
        if (recommendationFeed.similarTracks.isEmpty()) {
            value = emptyMap()
            return@produceState
        }
        val requestLimiter = Semaphore(permits = 3)
        value = coroutineScope {
            recommendationFeed.similarTracks
                .map { item ->
                    async(Dispatchers.IO) {
                        requestLimiter.withPermit {
                            item.metadata.id to YouTube.getMediaInfo(item.metadata.id).getOrNull()?.viewCount
                        }
                    }
                }.awaitAll()
                .toMap()
        }
    }

    // This page renders directly over FrostSoulDynamicBackground's low-contrast artwork
    // which stays dark in both app themes — so text/chip colors stay white-based.
    val primaryText = FrostSoulOnSurface
    val mutedText = FrostSoulOnSurfaceMuted
    val dynamicAccent = rememberFrostSoulDynamicAccent()
    val chipText = Color.White
    val chipSurface = Color.White.copy(alpha = 0.08f)
    val chipOutline = Color.White.copy(alpha = 0.18f)
    val cardSurface = Color.White.copy(alpha = 0.07f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .windowInsetsPadding(WindowInsets.systemBars.only(WindowInsetsSides.Bottom))
            .padding(top = 10.dp, bottom = 18.dp),
    ) {
        // Header & Rich Current Song Details Card
        Column(
            verticalArrangement = Arrangement.spacedBy(2.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = PlayerLayoutTokens.MasterHorizontalPadding),
        ) {
            Text(
                text = "RECOMMENDATIONS • SIMILAR TO CURRENT SONG",
                color = dynamicAccent,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.4.sp,
                maxLines = 1,
            )
            Text(
                text = currentTrack.title,
                color = primaryText,
                fontSize = 20.sp,
                lineHeight = 26.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 6.dp),
            )
            Text(
                text = currentTrack.artist,
                color = mutedText,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.clickable(enabled = !primaryArtist?.id.isNullOrBlank()) {
                    primaryArtist?.id?.let(onOpenArtist)
                },
            )

            // Frosted Glass Song Details & Audio Quality Card (bitrate kbps, release date, artist, codec, sample rate)
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color.White.copy(alpha = 0.08f))
                    .border(
                        width = 0.9.dp,
                        color = dynamicAccent.copy(alpha = 0.30f),
                        shape = RoundedCornerShape(18.dp),
                    )
                    .padding(14.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    AsyncImage(
                        model = currentTrack.artworkUrl,
                        contentDescription = "Artwork for ${currentTrack.title}",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(0.8.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(12.dp)),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = currentTrack.album.ifBlank { "Single" },
                            color = primaryText,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = buildString {
                                append(currentTrack.artist)
                                recommendationFeed.releaseDateText?.let { append(" • $it") }
                            },
                            color = mutedText,
                            fontSize = 11.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    if (currentTrack.albumId != null) {
                        Icon(
                            painter = painterResource(R.drawable.arrow_forward),
                            contentDescription = "Open album",
                            tint = dynamicAccent,
                            modifier = Modifier
                                .size(22.dp)
                                .clickable(onClick = actions.onOpenAlbum),
                        )
                    }
                }

                // Bitrate (kbps) / Codec / Sample rate / Size chips
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                ) {
                    uiState.audioBitrateLabel?.let { bitrate ->
                        FrostSoulRecommendationChip(
                            label = bitrate,
                            textColor = dynamicAccent,
                            surfaceColor = dynamicAccent.copy(alpha = 0.16f),
                            outlineColor = dynamicAccent.copy(alpha = 0.42f),
                            emphasized = true,
                        )
                    }
                    (uiState.audioCodecLabel ?: uiState.audioQualityBadge)?.let { codec ->
                        FrostSoulRecommendationChip(
                            label = codec,
                            textColor = chipText,
                            surfaceColor = chipSurface,
                            outlineColor = chipOutline,
                        )
                    }
                    uiState.audioSampleRateLabel?.let { sampleRate ->
                        FrostSoulRecommendationChip(
                            label = sampleRate,
                            textColor = chipText,
                            surfaceColor = chipSurface,
                            outlineColor = chipOutline,
                        )
                    }
                    uiState.audioFileSizeLabel?.let { fileSize ->
                        FrostSoulRecommendationChip(
                            label = fileSize,
                            textColor = chipText,
                            surfaceColor = chipSurface,
                            outlineColor = chipOutline,
                        )
                    }
                    if (uiState.audioBitrateLabel == null && uiState.audioCodecLabel == null) {
                        FrostSoulRecommendationChip(
                            label = uiState.audioTechnicalInfo ?: "AUDIO STREAM",
                            textColor = chipText,
                            surfaceColor = chipSurface,
                            outlineColor = chipOutline,
                        )
                    }
                }

                // Detailed metadata grid (Artist, Release Date, Bitrate, Duration & Plays)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    FrostSoulSongDetailCell(
                        label = "ARTIST",
                        value = currentTrack.artist,
                        modifier = Modifier.weight(1f),
                    )
                    FrostSoulSongDetailCell(
                        label = "RELEASE DATE",
                        value = recommendationFeed.releaseDateText ?: "Unknown",
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    FrostSoulSongDetailCell(
                        label = "BITRATE / QUALITY",
                        value = listOfNotNull(
                            uiState.audioBitrateLabel,
                            uiState.audioCodecLabel ?: uiState.audioQualityBadge,
                            uiState.audioSampleRateLabel,
                        ).joinToString(" • ").ifBlank { uiState.audioTechnicalInfo ?: "Standard stream" },
                        modifier = Modifier.weight(1f),
                    )
                    FrostSoulSongDetailCell(
                        label = "DURATION • PLAYS",
                        value = buildString {
                            append(makeTimeString(uiState.safeDurationMs))
                            recommendationFeed.mediaInfo?.viewCount?.takeIf { it >= 0 }?.let { views ->
                                append(" • ${formatRecommendationViewCount(views)}")
                            }
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // Section 1: Tracks from the current song's album
        if (recommendationFeed.albumTracks.isNotEmpty()) {
            Column(
                verticalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = PlayerLayoutTokens.MasterHorizontalPadding,
                        end = PlayerLayoutTokens.MasterHorizontalPadding,
                        top = 16.dp,
                    ),
            ) {
                Text(
                    text = "Songs from this album",
                    color = primaryText,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                recommendationFeed.albumTracks.forEach { item ->
                    FrostSoulAlbumSongRow(
                        title = item.metadata.title,
                        artist = item.metadata.artists.joinToString(" • ") { it.name }.ifBlank { currentTrack.artist },
                        artworkUrl = item.metadata.thumbnailUrl,
                        isCurrent = item.metadata.id == currentTrack.id,
                        textColor = primaryText,
                        mutedTextColor = mutedText,
                        accent = dynamicAccent,
                        onClick = { actions.onPlayRecommendedSong(item.metadata) },
                    )
                }
            }
        }

        // Section 2: Current artist's popular & other tracks
        if (recommendationFeed.artistPopularTracks.isNotEmpty()) {
            val artistTitle = primaryArtist?.name?.takeIf { it.isNotBlank() } ?: "this artist"
            Column(
                verticalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = PlayerLayoutTokens.MasterHorizontalPadding,
                        end = PlayerLayoutTokens.MasterHorizontalPadding,
                        top = 16.dp,
                    ),
            ) {
                Text(
                    text = "Popular by $artistTitle",
                    color = primaryText,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                recommendationFeed.artistPopularTracks.forEach { item ->
                    FrostSoulAlbumSongRow(
                        title = item.metadata.title,
                        artist = item.metadata.album?.title?.takeIf { it.isNotBlank() }
                            ?: item.metadata.artists.joinToString(" • ") { it.name },
                        artworkUrl = item.metadata.thumbnailUrl,
                        isCurrent = item.metadata.id == currentTrack.id,
                        textColor = primaryText,
                        mutedTextColor = mutedText,
                        accent = dynamicAccent,
                        onClick = { actions.onPlayRecommendedSong(item.metadata) },
                    )
                }
            }
        }

        // Section 3: Similar to current song (with current artist/album preference)
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = PlayerLayoutTokens.MasterHorizontalPadding,
                    end = PlayerLayoutTokens.MasterHorizontalPadding,
                    top = 18.dp,
                ),
        ) {
            Text(
                text = "Similar to \"${currentTrack.title}\"",
                color = primaryText,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            if (recommendationFeed.isLoading && recommendationFeed.similarTracks.isEmpty()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                ) {
                    androidx.compose.material3.CircularProgressIndicator(
                        color = dynamicAccent,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(26.dp),
                    )
                }
            } else if (recommendationFeed.similarTracks.isEmpty()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp),
                ) {
                    Text(
                        text = "No similar songs found for this track.",
                        color = mutedText,
                        fontSize = 14.sp,
                    )
                }
            } else {
                recommendationFeed.similarTracks.chunked(3).forEach { rowItems ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        rowItems.forEach { rec ->
                            val item = rec.metadata
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .combinedClickable(
                                        onClick = { actions.onPlayRecommendedSong(item) },
                                        onLongClick = { actions.onQueueRecommendedSong(item) },
                                    ),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(cardSurface)
                                        .border(0.7.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(10.dp)),
                                ) {
                                    AsyncImage(
                                        model = item.thumbnailUrl,
                                        contentDescription = "Artwork for ${item.title}",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                    viewCounts[item.id]?.takeIf { it >= 0 }?.let { count ->
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier
                                                .align(Alignment.BottomStart)
                                                .padding(5.dp)
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(Color.Black.copy(alpha = 0.74f))
                                                .padding(horizontal = 5.dp, vertical = 2.dp),
                                        ) {
                                            Icon(
                                                painter = painterResource(R.drawable.play),
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(10.dp),
                                            )
                                            Text(
                                                text = formatRecommendationViewCount(count),
                                                color = Color.White,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Medium,
                                                maxLines = 1,
                                                modifier = Modifier.padding(start = 3.dp),
                                            )
                                        }
                                    }
                                    rec.badge?.let { tag ->
                                        Text(
                                            text = tag,
                                            color = Color.White,
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier
                                                .align(Alignment.TopStart)
                                                .padding(5.dp)
                                                .clip(RoundedCornerShape(5.dp))
                                                .background(dynamicAccent.copy(alpha = 0.86f))
                                                .padding(horizontal = 5.dp, vertical = 2.dp),
                                        )
                                    }
                                }
                                Text(
                                    text = item.title,
                                    color = primaryText,
                                    fontSize = 11.5.sp,
                                    lineHeight = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(top = 6.dp),
                                )
                                Text(
                                    text = item.artists.joinToString(" • ") { it.name },
                                    color = mutedText,
                                    fontSize = 10.sp,
                                    lineHeight = 13.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(top = 2.dp),
                                )
                            }
                        }
                        repeat(3 - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FrostSoulSongDetailCell(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            color = FrostSoulOnSurfaceMuted.copy(alpha = 0.80f),
            fontSize = 9.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.8.sp,
            maxLines = 1,
        )
        Text(
            text = value,
            color = FrostSoulOnSurface,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun FrostSoulAlbumSongRow(
    title: String,
    artist: String,
    artworkUrl: String?,
    isCurrent: Boolean,
    textColor: Color,
    mutedTextColor: Color,
    accent: Color,
    onClick: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp, horizontal = 4.dp),
    ) {
        AsyncImage(
            model = artworkUrl,
            contentDescription = "Artwork for $title",
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(46.dp).clip(RoundedCornerShape(10.dp)),
        )
        Column(modifier = Modifier.padding(start = 10.dp).weight(1f)) {
            Text(
                text = title,
                color = if (isCurrent) accent else textColor,
                fontSize = 14.sp,
                fontWeight = if (isCurrent) FontWeight.SemiBold else FontWeight.Normal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = artist,
                color = mutedTextColor,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 2.dp),
            )
        }
        Icon(
            painter = painterResource(if (isCurrent) R.drawable.pause else R.drawable.play),
            contentDescription = if (isCurrent) "Playing" else "Play $title",
            tint = if (isCurrent) accent else textColor.copy(alpha = 0.74f),
            modifier = Modifier.size(18.dp),
        )
    }
}

private fun formatRecommendationViewCount(count: Int): String {
    return when {
        count >= 1_000_000 -> "${"%.1f".format(count / 1_000_000f)}M"
        count >= 1_000 -> "${"%.1f".format(count / 1_000f)}K"
        else -> count.toString()
    }
}

@Composable
private fun FrostSoulRecommendationChip(
    label: String,
    textColor: Color,
    surfaceColor: Color,
    outlineColor: Color,
    emphasized: Boolean = false,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .clip(RoundedCornerShape(7.dp))
            .background(if (emphasized) textColor.copy(alpha = 0.14f) else surfaceColor)
            .border(1.dp, if (emphasized) textColor.copy(alpha = 0.32f) else outlineColor, RoundedCornerShape(7.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp),
    ) {
        Text(
            text = label.uppercase(),
            color = textColor.copy(alpha = if (emphasized) 0.96f else 0.78f),
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.6.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
internal fun FSQueue(
    title: String,
    queue: List<FrostSoulQueueItem>,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    listState: androidx.compose.foundation.lazy.LazyListState = androidx.compose.foundation.lazy.rememberLazyListState(),
    isPlaying: Boolean = false,
    onToggleLike: (Int) -> Unit = {},
    onRemove: (Int) -> Unit = {},
    accent: Color = FrostSoulQueueFallbackAccent,
    textColor: Color = Color.Unspecified,
    mutedTextColor: Color = Color.Unspecified,
) {
    val isLight = MaterialTheme.colorScheme.background.luminance() > 0.5f || FrostSoulTheme.colors.background.luminance() > 0.5f
    val resolvedTextColor = if (textColor != Color.Unspecified) textColor else if (isLight) MaterialTheme.colorScheme.onSurface else Color.White
    val resolvedMutedColor = if (mutedTextColor != Color.Unspecified) mutedTextColor else if (isLight) MaterialTheme.colorScheme.onSurfaceVariant else Color.White.copy(alpha = 0.40f)

    LazyColumn(
        state = listState,
        verticalArrangement = Arrangement.spacedBy(0.dp),
        modifier = modifier.fillMaxSize(),
    ) {
        if (title.isNotBlank()) {
            item {
                Text(
                    text = title.uppercase(),
                    color = resolvedTextColor,
                    fontSize = 12.sp,
                    letterSpacing = 1.7.sp,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 14.dp),
                )
            }
        }
        if (queue.isEmpty()) {
            item {
                Text(
                    text = "Your queue is empty.",
                    color = resolvedMutedColor,
                    fontSize = 17.sp,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 22.dp),
                )
            }
        }
        items(queue, key = { item -> "${item.index}-${item.id}" }) { item ->
            FrostSoulQueueRow(
                item = item,
                isPlaying = isPlaying,
                activeColor = accent,
                textColor = resolvedTextColor,
                mutedColor = resolvedMutedColor,
                onClick = { onSelect(item.index) },
                onToggleLike = { onToggleLike(item.index) },
                onRemove = { onRemove(item.index) },
            )
        }
    }
}

@Composable
private fun FrostSoulQueueRow(
    item: FrostSoulQueueItem,
    isPlaying: Boolean,
    activeColor: Color,
    textColor: Color,
    mutedColor: Color,
    onClick: () -> Unit,
    onToggleLike: () -> Unit,
    onRemove: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
            .clickable(role = Role.Button, onClick = onClick),
    ) {
        Text(
            text = buildAnnotatedString {
                append(item.title)
                withStyle(SpanStyle(color = if (item.isCurrent) activeColor.copy(alpha = 0.70f) else mutedColor, fontSize = 12.sp)) {
                    append(" - ${item.artist}")
                }
            },
            color = if (item.isCurrent) activeColor else textColor,
            fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).padding(start = 4.dp, end = 8.dp),
        )
        if (item.isCurrent) {
            FSPlaybackBars(Modifier.size(18.dp), color = activeColor, animated = isPlaying, contentDescription = if (isPlaying) "Playing" else "Paused")
        }
        FSIconButton(
            painterResource(if (item.isLiked) R.drawable.favorite else R.drawable.favorite_border),
            if (item.isLiked) "Unlike ${item.title}" else "Like ${item.title}", onToggleLike,
            buttonSize = 48.dp, iconSize = 19.dp, showContainer = false, dimBackdrop = false,
            tintOverride = if (item.isLiked) activeColor else mutedColor,
        )
        FSIconButton(
            painterResource(R.drawable.close), "Remove ${item.title} from queue", onRemove,
            buttonSize = 48.dp, iconSize = 18.dp, showContainer = false, dimBackdrop = false,
            tintOverride = mutedColor,
        )
    }
}

@Composable
internal fun rememberFrostSoulPalette(artworkUrl: String?): FrostSoulPalette {
    val context = LocalContext.current
    var palette by remember(artworkUrl) {
        mutableStateOf(
            if (artworkUrl.isNullOrBlank()) {
                FrostSoulPalette.Default
            } else {
                synchronized(FrostSoulPaletteCache) { FrostSoulPaletteCache[artworkUrl] } ?: FrostSoulPalette.Default
            },
        )
    }

    LaunchedEffect(artworkUrl) {
        if (artworkUrl.isNullOrBlank()) {
            palette = FrostSoulPalette.Default
            return@LaunchedEffect
        }
        synchronized(FrostSoulPaletteCache) { FrostSoulPaletteCache[artworkUrl] }?.let {
            palette = it
            return@LaunchedEffect
        }
        val extracted =
            try {
                val request =
                    ImageRequest
                        .Builder(context)
                        .data(artworkUrl)
                        .size(Size(PlayerColorExtractor.Config.IMAGE_SIZE, PlayerColorExtractor.Config.IMAGE_SIZE))
                        .allowHardware(false)
                        .build()
                val bitmap =
                    withContext(Dispatchers.IO) {
                        context.imageLoader.execute(request).image?.toBitmap()
                    }
                if (bitmap == null) {
                    null
                } else {
                    val colors =
                        withContext(Dispatchers.Default) {
                            val nativePalette =
                                Palette
                                    .from(bitmap)
                                    .maximumColorCount(PlayerColorExtractor.Config.MAX_COLOR_COUNT)
                                    .resizeBitmapArea(PlayerColorExtractor.Config.BITMAP_AREA)
                                    .generate()
                            extractGlowColors(nativePalette)
                        }
                    FrostSoulPalette(
                        artworkPrimary = colors.firstOrNull() ?: Color.White,
                        artworkSecondary = colors.getOrElse(1) { FrostSoulSurfaceElevated },
                        accent = Color.White,
                    )
                }
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                null
            }
        val resolved = extracted ?: FrostSoulPalette.Default
        palette = resolved
        synchronized(FrostSoulPaletteCache) {
            FrostSoulPaletteCache[artworkUrl] = resolved
        }
    }
    return palette
}

private const val PaletteCacheCapacity = 32

private val FrostSoulPaletteCache =
    object : LinkedHashMap<String, FrostSoulPalette>(PaletteCacheCapacity, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, FrostSoulPalette>?): Boolean =
            size > PaletteCacheCapacity
    }

/** Only used when no artwork palette is available. */
private val FrostSoulQueueFallbackAccent = Color(0xFF20B486)

/** Select actual artwork swatches; fall back to an analogous partner hue when monochrome/single-tone so fluid motion never collapses. Runs off-main. */
private fun extractGlowColors(palette: Palette): List<Color> {
    val swatches = palette.swatches.sortedByDescending { it.population }
    // Prefer vibrant/dominant swatches with real chroma over a dark/muted background
    val candidateSwatches = listOfNotNull(
        palette.vibrantSwatch,
        palette.lightVibrantSwatch,
        palette.dominantSwatch,
        palette.darkVibrantSwatch,
    )
    val bestChromatic = candidateSwatches.maxByOrNull { it.hsl[1] }
    val primary = (bestChromatic ?: swatches.maxByOrNull { it.hsl[1] } ?: swatches.firstOrNull())
        ?.let { Color(it.rgb) } ?: Color(0xFF5A728A)
    // Prefer the next populous, visibly distinct color over another quantization of the first.
    val secondary = swatches.sortedByDescending { it.hsl[1] * (1f - kotlin.math.abs(it.hsl[2] - 0.5f)) }.firstOrNull { swatch ->
        val candidate = Color(swatch.rgb)
        val r = candidate.red - primary.red
        val g = candidate.green - primary.green
        val b = candidate.blue - primary.blue
        r * r + g * g + b * b > 0.022f
    }?.let { Color(it.rgb) } ?: derivePartnerGlowColor(primary)
    return listOf(primary, secondary)
}

/** Synthesize a distinct analogous companion color when artwork is single-hue or moody. */
private fun derivePartnerGlowColor(primary: Color): Color {
    val hsv = FloatArray(3)
    android.graphics.Color.colorToHSV(primary.toArgb(), hsv)
    if (hsv[1] > 0.08f) {
        hsv[0] = (hsv[0] + 34f) % 360f
        hsv[1] = (hsv[1] * 1.10f).coerceIn(0.28f, 0.96f)
        hsv[2] = (hsv[2] * 0.86f).coerceIn(0.45f, 0.92f)
    } else {
        // Neutral/B&W cover: pair with a cooler smoky slate highlight so motion stays visible.
        hsv[0] = 215f
        hsv[1] = 0.22f
        hsv[2] = (hsv[2] * 0.78f).coerceIn(0.32f, 0.68f)
    }
    return Color(android.graphics.Color.HSVToColor(hsv))
}

internal fun ensureDistinctGlowPair(primary: Color, secondary: Color): Color {
    val r = secondary.red - primary.red
    val g = secondary.green - primary.green
    val b = secondary.blue - primary.blue
    return if (r * r + g * g + b * b < 0.018f) derivePartnerGlowColor(primary) else secondary
}

private object FluidGlowSpec {
    const val Columns = 24
    const val Rows = 18
    const val FrameIntervalNanos = 16_666_667L
    const val CycleSeconds = 18f
}

private val GlowTwoPi = (2.0 * Math.PI).toFloat()

/**
 * A single untextured mesh, feathered by vertex alpha, replaces full-screen blur and additive
 * layers. All arrays and spatial waves are reused; only colors change on a motion frame.
 * Two counter-moving wave fields fold the color boundary like slowly stirred paint. The
 * broad blend retains both pigments instead of adding them into a washed-out third color.
 */
private class VinylGlowMesh {
    private val stride = FluidGlowSpec.Columns + 1
    private val vertexCount = stride * (FluidGlowSpec.Rows + 1)
    private val positions = FloatArray(vertexCount * 2)
    private val colors = IntArray(vertexCount)
    private val waveSin = FloatArray(vertexCount)
    private val waveCos = FloatArray(vertexCount)
    private val curlSin = FloatArray(vertexCount)
    private val curlCos = FloatArray(vertexCount)
    private val indices = ShortArray(FluidGlowSpec.Columns * FluidGlowSpec.Rows * 6)
    private val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
    // Hardware drawVertices starts at API 29. Older devices rasterize the same mesh into a
    // reusable 36 KiB tile rather than enabling a full-screen software layer or blur buffer.
    private val legacyBitmap = if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
        android.graphics.Bitmap.createBitmap(96, 96, android.graphics.Bitmap.Config.ARGB_8888)
    } else {
        null
    }
    private val legacyCanvas = legacyBitmap?.let { android.graphics.Canvas(it) }
    private val legacyBounds = android.graphics.RectF()
    private val bitmapPaint = android.graphics.Paint(android.graphics.Paint.FILTER_BITMAP_FLAG)
    private var width = -1f
    private var height = -1f

    init {
        for (row in 0..FluidGlowSpec.Rows) {
            for (column in 0..FluidGlowSpec.Columns) {
                val i = row * stride + column
                val x = column.toFloat() / FluidGlowSpec.Columns
                val y = row.toFloat() / FluidGlowSpec.Rows
                waveSin[i] = sin(x * 5.2f + y * 3.8f)
                waveCos[i] = cos(x * 5.2f + y * 3.8f)
                curlSin[i] = sin(x * 8.6f - y * 6.4f)
                curlCos[i] = cos(x * 8.6f - y * 6.4f)
            }
        }
        var offset = 0
        for (row in 0 until FluidGlowSpec.Rows) {
            for (column in 0 until FluidGlowSpec.Columns) {
                val i = row * stride + column
                indices[offset++] = i.toShort()
                indices[offset++] = (i + 1).toShort()
                indices[offset++] = (i + stride).toShort()
                indices[offset++] = (i + 1).toShort()
                indices[offset++] = (i + stride + 1).toShort()
                indices[offset++] = (i + stride).toShort()
            }
        }
    }

    fun draw(canvas: android.graphics.Canvas, w: Float, h: Float, phase: Float, primary: Color, secondary: Color) {
        if (w <= 0f || h <= 0f) return
        if (canvas.isHardwareAccelerated && legacyBitmap != null && legacyCanvas != null) {
            legacyBitmap.eraseColor(android.graphics.Color.TRANSPARENT)
            draw(legacyCanvas, 96f, 96f, phase, primary, secondary)
            legacyBounds.set(0f, 0f, w, h)
            canvas.drawBitmap(legacyBitmap, null, legacyBounds, bitmapPaint)
            return
        }
        if (w != width || h != height) {
            width = w
            height = h
            for (row in 0..FluidGlowSpec.Rows) {
                for (column in 0..FluidGlowSpec.Columns) {
                    val i = row * stride + column
                    positions[i * 2] = column.toFloat() / FluidGlowSpec.Columns * w
                    // Rise up softly behind the cover while keeping the top header dark and legible.
                    positions[i * 2 + 1] = (0.18f + row.toFloat() / FluidGlowSpec.Rows * 0.82f) * h
                }
            }
        }
        // Integer harmonics keep the 18-second phase wrap perfectly seamless.
        val flowSin = sin(phase * 2f)
        val flowCos = cos(phase * 2f)
        val mixSin = sin(-phase * 3f)
        val mixCos = cos(-phase * 3f)
        val breath = sin(phase * 2f)
        val drift = sin(phase) * 0.28f
        val red = primary.red * 255f
        val green = primary.green * 255f
        val blue = primary.blue * 255f
        val redDelta = secondary.red * 255f - red
        val greenDelta = secondary.green * 255f - green
        val blueDelta = secondary.blue * 255f - blue
        for (row in 0..FluidGlowSpec.Rows) {
            val y = row.toFloat() / FluidGlowSpec.Rows
            for (column in 0..FluidGlowSpec.Columns) {
                val i = row * stride + column
                val x = column.toFloat() / FluidGlowSpec.Columns
                val fold = waveSin[i] * flowCos + waveCos[i] * flowSin
                val curl = curlSin[i] * mixCos + curlCos[i] * mixSin
                val mix = glowSmoothStep(0.08f, 0.92f, x + fold * 0.38f + curl * 0.24f + drift)
                val rise = y + fold * 0.12f + breath * 0.08f
                val envelope = glowSmoothStep(0f, 0.26f, y) * glowSmoothStep(0.04f, 0.72f, rise)
                val alpha = (255f * envelope * (0.86f + 0.12f * breath)).toInt().coerceIn(0, 255)
                colors[i] = android.graphics.Color.argb(
                    alpha,
                    (red + redDelta * mix).toInt().coerceIn(0, 255),
                    (green + greenDelta * mix).toInt().coerceIn(0, 255),
                    (blue + blueDelta * mix).toInt().coerceIn(0, 255),
                )
            }
        }
        canvas.drawVertices(
            android.graphics.Canvas.VertexMode.TRIANGLES,
            positions.size, positions, 0, null, 0, colors, 0, indices, 0, indices.size, paint,
        )
    }
}

private fun glowSmoothStep(low: Float, high: Float, value: Float): Float {
    val t = ((value - low) / (high - low)).coerceIn(0f, 1f)
    return t * t * (3f - 2f * t)
}

@Composable
internal fun VinylFluidGlow(animated: Boolean, primary: State<Color>, secondary: State<Color>) {
    val mesh = remember { VinylGlowMesh() }
    val phase = remember { mutableFloatStateOf(0.15f) }
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(animated, lifecycleOwner) {
        if (!animated) return@LaunchedEffect
        val durationScale = coroutineContext[MotionDurationScale]
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            snapshotFlow { durationScale?.scaleFactor ?: 1f }.collectLatest { scale ->
                val effectiveScale = if (scale > 0f) scale else 1f
                var previousFrame = 0L
                while (isActive) {
                    withFrameNanos { now ->
                        if (previousFrame == 0L) previousFrame = now
                        val elapsed = now - previousFrame
                        if (elapsed >= FluidGlowSpec.FrameIntervalNanos) {
                            // Resume from the same phase; never jump after suspension/jank.
                            val seconds = elapsed.coerceAtMost(100_000_000L) / 1_000_000_000f
                            phase.floatValue = (phase.floatValue + seconds * GlowTwoPi /
                                (FluidGlowSpec.CycleSeconds * effectiveScale)) % GlowTwoPi
                            previousFrame = now
                        }
                    }
                }
            }
        }
    }
    Canvas(Modifier.fillMaxSize()) {
        // State is read only during drawing: motion never recomposes the player or cache.
        drawIntoCanvas { canvas ->
            mesh.draw(canvas.nativeCanvas, size.width, size.height, phase.floatValue, primary.value, secondary.value)
        }
    }
}

/**
 * Pixel size the ambient backdrop artwork is decoded at. The image is blurred into a soft wash,
 * so full-resolution detail is thrown away anyway — decoding a small bitmap and letting it scale
 * up costs a fraction of the memory and bandwidth, and lets the blur radius drop sharply.
 */
private const val AmbientArtworkSampleSize = 192

/**
 * Background styles that paint a palette-tinted gradient over the artwork.
 * Hoisted to file scope so the set is allocated once rather than on every recomposition.
 */
private val GradientBackgroundStyles: Set<PlayerBackgroundStyle> =
    java.util.EnumSet.of(
        PlayerBackgroundStyle.GRADIENT,
        PlayerBackgroundStyle.COLORING,
        PlayerBackgroundStyle.BLUR_GRADIENT,
    )

private const val GlowTransitionDurationMs = 850

/** Lift artwork pigments for OLED visibility; preserve hue and leave neutral artwork smoky. */
internal fun glowTone(color: Color): Color {
    val hsv = FloatArray(3)
    android.graphics.Color.colorToHSV(color.toArgb(), hsv)
    if (hsv[1] > 0.10f) hsv[1] = (hsv[1] * 1.28f).coerceAtMost(0.96f)
    hsv[2] = hsv[2].coerceIn(0.68f, 0.98f)
    return Color(android.graphics.Color.HSVToColor(hsv))
}

@Composable
private fun FrostSoulDynamicBackground(
    artworkUrl: String?,
    playerDesignStyle: PlayerDesignStyle,
    playerBackgroundStyle: PlayerBackgroundStyle,
    blurRadius: Float,
    palette: FrostSoulPalette,
    moodSeed: String,
) {
    val isVinyl = playerDesignStyle == PlayerDesignStyle.FROSTSOUL
    val isImmersiveArtwork = playerDesignStyle == PlayerDesignStyle.ARTWORK_BLUR
    val isAnimatedGlow = isVinyl && playerBackgroundStyle == PlayerBackgroundStyle.GLOW_ANIMATED
    val isStaticGlow = isVinyl && playerBackgroundStyle == PlayerBackgroundStyle.GLOW
    val isGlow = isAnimatedGlow || isStaticGlow
    val isBlur = isVinyl && (
        playerBackgroundStyle == PlayerBackgroundStyle.BLUR ||
            playerBackgroundStyle == PlayerBackgroundStyle.BLUR_GRADIENT
    )
    val isGradient = isVinyl && playerBackgroundStyle in GradientBackgroundStyles
    val context = LocalContext.current
    val artworkRequest = remember(artworkUrl, context) {
        artworkUrl?.takeIf { it.isNotBlank() }?.let { url ->
            ImageRequest.Builder(context)
                .data(url)
                .size(Size(AmbientArtworkSampleSize, AmbientArtworkSampleSize))
                .build()
        }
    }
    val shouldRenderArtworkBlur = (isBlur || isImmersiveArtwork) && artworkRequest != null

    // Palette colors crossfade only when artwork changes; keep endpoints distinct so motion stays vivid.
    val primaryTarget = remember(palette) { glowTone(palette.artworkPrimary) }
    val secondaryTarget = remember(palette, primaryTarget) {
        ensureDistinctGlowPair(primaryTarget, glowTone(palette.artworkSecondary))
    }
    val primary = animateColorAsState(
        targetValue = primaryTarget,
        animationSpec = tween(GlowTransitionDurationMs),
        label = "vinyl-glow-primary",
    )
    val secondary = animateColorAsState(
        targetValue = secondaryTarget,
        animationSpec = tween(GlowTransitionDurationMs),
        label = "vinyl-glow-secondary",
    )
    // Base layer: a very low-alpha wash of the track's own palette mixed into near-black, so
    // the page never reads as flat pure-black even when no glow/blur/gradient style is active.
    // The style-specific layers below (blur, glow, gradient) still layer on top of this as
    // before; this only replaces what used to be plain solid black underneath them.
    val baseTint = remember(palette) {
        Brush.verticalGradient(
            colors = listOf(
                lerp(Color(0xFF0A0B0E), palette.artworkPrimary, 0.12f),
                Color(0xFF050506),
                lerp(Color(0xFF07080A), palette.artworkSecondary, 0.10f),
            ),
        )
    }
    Box(modifier = Modifier.fillMaxSize().background(baseTint)) {
        if (shouldRenderArtworkBlur) {
            AsyncImage(
                model = artworkRequest,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { scaleX = 1.08f; scaleY = 1.08f }
                    .blur(
                        radius = (if (isImmersiveArtwork) blurRadius.coerceAtLeast(42f) else blurRadius)
                            .coerceIn(0f, 72f)
                            .dp,
                        edgeTreatment = BlurredEdgeTreatment.Unbounded,
                    )
                    .alpha(if (isImmersiveArtwork) 0.86f else 0.72f),
            )
            Box(
                modifier = Modifier.fillMaxSize().background(
                    Color.Black.copy(alpha = if (isImmersiveArtwork) 0.30f else 0.38f),
                ),
            )
        }

        if (isVinyl) {
            Box(
                modifier = Modifier.fillMaxSize().background(
                    Brush.verticalGradient(
                        0f to Color.Black.copy(alpha = 0.76f),
                        0.44f to Color.Black.copy(alpha = 0.58f),
                        0.78f to Color.Black.copy(alpha = 0.34f),
                        1f to Color.Black.copy(alpha = 0.22f),
                    ),
                ),
            )
        }

        if (isGradient) {
            val gradient = remember(palette) {
                Brush.verticalGradient(
                    colors = listOf(
                        Color.Black.copy(alpha = 0.92f),
                        palette.artworkPrimary.copy(alpha = 0.34f),
                        palette.artworkSecondary.copy(alpha = 0.24f),
                        Color.Black.copy(alpha = 0.84f),
                    ),
                )
            }
            Box(modifier = Modifier.fillMaxSize().background(gradient))
        }

        if (isGlow) {
            VinylFluidGlow(animated = isAnimatedGlow, primary = primary, secondary = secondary)
        }
    }
}
