/*
 * ArchiveTune (2026)
 * © Rukamori — github.com/rukamori
 * GPL-3.0 License | Contributors: see git history
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package dev.vxs.frostsoulx.ui.player.tv

import android.view.KeyEvent.KEYCODE_DPAD_CENTER
import android.view.KeyEvent.KEYCODE_DPAD_LEFT
import android.view.KeyEvent.KEYCODE_DPAD_RIGHT
import android.view.KeyEvent.KEYCODE_ENTER
import android.view.KeyEvent.KEYCODE_NUMPAD_ENTER
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.Player
import coil3.compose.AsyncImage
import dagger.hilt.android.EntryPointAccessors
import dev.vxs.frostsoulx.R
import dev.vxs.frostsoulx.constants.AutoLoadMoreKey
import dev.vxs.frostsoulx.di.LyricsHelperEntryPoint
import dev.vxs.frostsoulx.extensions.metadata
import dev.vxs.frostsoulx.extensions.togglePlayPause
import dev.vxs.frostsoulx.extensions.toggleRepeatMode
import dev.vxs.frostsoulx.playback.PlayerConnection
import dev.vxs.frostsoulx.utils.rememberPreference
import kotlinx.coroutines.delay

/**
 * Unified landscape Smart TV Now Playing screen containing the main player (artwork + controls),
 * synced lyrics, and separated Playing / Up next queues in one responsive screen.
 */
@Composable
internal fun TvNowPlayingScreen(
    playerConnection: PlayerConnection,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onDismiss)

    val mediaMetadata by playerConnection.mediaMetadata.collectAsStateWithLifecycle()
    val currentSong by playerConnection.currentSong.collectAsState(initial = null)
    val isPlaying by playerConnection.isPlaying.collectAsStateWithLifecycle()
    val canSkipPrevious by playerConnection.canSkipPrevious.collectAsStateWithLifecycle()
    val canSkipNext by playerConnection.canSkipNext.collectAsStateWithLifecycle()
    val repeatMode by playerConnection.repeatMode.collectAsStateWithLifecycle()
    val shuffleEnabled by playerConnection.shuffleModeEnabled.collectAsStateWithLifecycle()
    val queueWindows by playerConnection.queueWindows.collectAsStateWithLifecycle()
    val currentMediaItemIndex by playerConnection.currentMediaItemIndex.collectAsStateWithLifecycle()
    val userQueuedIds by playerConnection.service.userQueuedMediaIds.collectAsStateWithLifecycle()
    val (autoLoadMore, onAutoLoadMoreChange) = rememberPreference(AutoLoadMoreKey, defaultValue = true)

    val applicationContext = LocalContext.current.applicationContext
    val lyricsEngine = remember(applicationContext) {
        EntryPointAccessors
            .fromApplication(applicationContext, LyricsHelperEntryPoint::class.java)
            .lyricsSynchronizationEngine()
    }
    val lyricsDocument by lyricsEngine.documentState.collectAsState()
    val lyricsSyncState by lyricsEngine.state.collectAsState()
    val lyricLines = lyricsDocument?.original?.lines.orEmpty()
    val activeLyricIndex = lyricsSyncState.currentLineIndex.takeIf { it in lyricLines.indices } ?: -1

    // 0 = Lyrics, 1 = Playing (app/radio queue), 2 = Up next (user-added priority queue)
    var activeTab by remember { mutableIntStateOf(0) }
    var positionMs by remember { mutableLongStateOf(0L) }
    var durationMs by remember { mutableLongStateOf(0L) }

    val showQueue = activeTab != 0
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
    val shownQueue = if (activeTab == 2) upNextQueue else appQueue

    val playPauseFocusRequester = remember { FocusRequester() }
    val lyricsListState = rememberLazyListState()
    val queueListState = rememberLazyListState()

    LaunchedEffect(Unit) {
        delay(80L)
        runCatching { playPauseFocusRequester.requestFocus() }
    }

    LaunchedEffect(playerConnection, mediaMetadata?.id, isPlaying) {
        while (true) {
            positionMs = playerConnection.player.currentPosition.coerceAtLeast(0L)
            val playerDuration = playerConnection.player.duration
            val metaDuration = (mediaMetadata?.duration ?: 0).coerceAtLeast(0).toLong() * 1_000L
            durationMs = if (playerDuration > 0L) playerDuration else metaDuration
            delay(if (isPlaying) 250L else 600L)
        }
    }

    LaunchedEffect(activeLyricIndex, activeTab) {
        if (activeTab == 0 && activeLyricIndex >= 0) {
            lyricsListState.animateScrollToItem((activeLyricIndex - 2).coerceAtLeast(0))
        }
    }

    LaunchedEffect(currentMediaItemIndex, activeTab) {
        if (activeTab == 1 && currentMediaItemIndex >= 0) {
            val pos = appQueue.indexOfFirst { it.first == currentMediaItemIndex }
            if (pos >= 0) queueListState.animateScrollToItem(pos)
        }
    }

    val title = mediaMetadata?.title?.ifBlank { "Nothing playing" } ?: "Nothing playing"
    val artist = mediaMetadata?.artists?.joinToString(" • ") { it.name }.orEmpty().ifBlank { "FrostSoulX TV" }
    val album = mediaMetadata?.album?.title.orEmpty()
    val artworkUrl = mediaMetadata?.thumbnailUrl
    val isLiked = currentSong?.song?.liked ?: mediaMetadata?.liked ?: false
    val accent = MaterialTheme.colorScheme.primary

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0A0C10)),
    ) {
        val compact = maxHeight < 520.dp
        val hPad = if (compact) 20.dp else 48.dp
        val vPad = if (compact) 12.dp else 32.dp
        val colGap = if (compact) 20.dp else 48.dp
        val artFraction = if (compact) 0.62f else 0.86f
        val titleSp = if (compact) 18.sp else 30.sp
        val subtitleSp = if (compact) 13.sp else 18.sp
        val activeLyricSp = if (compact) 19.sp else 30.sp
        val inactiveLyricSp = if (compact) 14.sp else 22.sp
        val ctrlPrimarySize = if (compact) 52.dp else 72.dp
        val ctrlSecondarySize = if (compact) 44.dp else 58.dp
        val ctrlSmallSize = if (compact) 40.dp else 52.dp

        if (!artworkUrl.isNullOrBlank()) {
            AsyncImage(
                model = artworkUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .blur(48.dp),
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xCC0A0C10),
                            Color(0xE00A0C10),
                            Color(0xF5080A0D),
                        ),
                    ),
                ),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = hPad, vertical = vPad),
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(colGap),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Left column: large artwork + readable track metadata.
                Column(
                    modifier = Modifier
                        .weight(0.38f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(artFraction)
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(if (compact) 16.dp else 24.dp))
                            .background(Color(0xFF1A1E26)),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (!artworkUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = artworkUrl,
                                contentDescription = title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        } else {
                            Icon(
                                painter = painterResource(R.drawable.lyrics),
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.45f),
                                modifier = Modifier.size(if (compact) 40.dp else 64.dp),
                            )
                        }
                    }
                    Spacer(Modifier.height(if (compact) 10.dp else 22.dp))
                    Text(
                        text = title,
                        color = Color.White,
                        fontSize = titleSp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (album.isNotBlank()) "$artist • $album" else artist,
                        color = Color.White.copy(alpha = 0.72f),
                        fontSize = subtitleSp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                // Right column: unified Lyrics | Playing | Up next tabs inside the main player.
                Column(
                    modifier = Modifier
                        .weight(0.62f)
                        .fillMaxHeight(),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = if (compact) 8.dp else 16.dp),
                    ) {
                        TvPillButton(
                            label = "Lyrics",
                            selected = activeTab == 0,
                            accent = accent,
                            onClick = { activeTab = 0 },
                        )
                        TvPillButton(
                            label = "Playing (${appQueue.size})",
                            selected = activeTab == 1,
                            accent = accent,
                            onClick = { activeTab = 1 },
                        )
                        TvPillButton(
                            label = "Up next (${upNextQueue.size})",
                            selected = activeTab == 2,
                            accent = accent,
                            onClick = { activeTab = 2 },
                        )
                        Spacer(Modifier.weight(1f))
                        TvControlButton(
                            iconRes = R.drawable.expand_more,
                            contentDescription = "Minimize player",
                            accent = accent,
                            size = if (compact) 36.dp else 44.dp,
                            iconSize = if (compact) 20.dp else 24.dp,
                            onClick = onDismiss,
                        )
                    }

                    if (activeTab == 0) {
                        if (lyricLines.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                                contentAlignment = Alignment.CenterStart,
                            ) {
                                Text(
                                    text = "No synced lyrics for this track",
                                    color = Color.White.copy(alpha = 0.48f),
                                    fontSize = inactiveLyricSp,
                                )
                            }
                        } else {
                            LazyColumn(
                                state = lyricsListState,
                                contentPadding = PaddingValues(vertical = if (compact) 12.dp else 28.dp),
                                verticalArrangement = Arrangement.spacedBy(if (compact) 10.dp else 18.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                            ) {
                                itemsIndexed(lyricLines) { index, line ->
                                    val isActive = index == activeLyricIndex
                                    Text(
                                        text = line.text,
                                        color = if (isActive) Color.White else Color.White.copy(alpha = 0.36f),
                                        fontSize = if (isActive) activeLyricSp else inactiveLyricSp,
                                        fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                                        lineHeight = if (isActive) activeLyricSp * 1.28f else inactiveLyricSp * 1.32f,
                                    )
                                }
                            }
                        }
                    } else if (shownQueue.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            Text(
                                text = if (activeTab == 2) {
                                    "No songs added to Up next yet"
                                } else {
                                    "Queue is empty"
                                },
                                color = Color.White.copy(alpha = 0.48f),
                                fontSize = inactiveLyricSp,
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

            Spacer(Modifier.height(if (compact) 6.dp else 16.dp))

            // D-pad friendly seekbar: Left/Right jumps 10 seconds when focused.
            val safeDuration = durationMs.coerceAtLeast(1L)
            val progress = (positionMs.toFloat() / safeDuration.toFloat()).coerceIn(0f, 1f)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = formatTvClock(positionMs),
                    color = Color.White.copy(alpha = 0.78f),
                    fontSize = 15.sp,
                    modifier = Modifier.width(56.dp),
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
                        thumbColor = accent,
                        activeTrackColor = accent,
                        inactiveTrackColor = Color.White.copy(alpha = 0.22f),
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .onKeyEvent { event ->
                            if (event.type != KeyEventType.KeyDown || durationMs <= 0L) {
                                return@onKeyEvent false
                            }
                            when (event.key) {
                                Key(KEYCODE_DPAD_LEFT.toLong()) -> {
                                    val target = (playerConnection.player.currentPosition - 10_000L).coerceAtLeast(0L)
                                    positionMs = target
                                    playerConnection.player.seekTo(target)
                                    true
                                }

                                Key(KEYCODE_DPAD_RIGHT.toLong()) -> {
                                    val target = (playerConnection.player.currentPosition + 10_000L).coerceAtMost(durationMs)
                                    positionMs = target
                                    playerConnection.player.seekTo(target)
                                    true
                                }

                                else -> false
                            }
                        },
                )
                Text(
                    text = formatTvClock(durationMs),
                    color = Color.White.copy(alpha = 0.78f),
                    fontSize = 15.sp,
                    modifier = Modifier.width(56.dp),
                )
            }

            Spacer(Modifier.height(if (compact) 6.dp else 14.dp))

            // 10-foot transport controls with crisp D-pad focus rings.
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(if (compact) 10.dp else 18.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TvControlButton(
                    iconRes = if (shuffleEnabled) R.drawable.shuffle_on else R.drawable.shuffle,
                    contentDescription = "Toggle shuffle",
                    active = shuffleEnabled,
                    accent = accent,
                    size = ctrlSmallSize,
                    iconSize = if (compact) 20.dp else 26.dp,
                    onClick = {
                        playerConnection.player.shuffleModeEnabled = !playerConnection.player.shuffleModeEnabled
                    },
                )
                TvControlButton(
                    iconRes = R.drawable.skip_previous,
                    contentDescription = "Previous track",
                    enabled = canSkipPrevious,
                    accent = accent,
                    size = ctrlSecondarySize,
                    iconSize = if (compact) 24.dp else 32.dp,
                    onClick = playerConnection::seekToPrevious,
                )
                TvControlButton(
                    iconRes = if (isPlaying) R.drawable.pause else R.drawable.play,
                    contentDescription = if (isPlaying) "Pause" else "Play",
                    accent = accent,
                    primary = true,
                    size = ctrlPrimarySize,
                    iconSize = if (compact) 28.dp else 38.dp,
                    modifier = Modifier.focusRequester(playPauseFocusRequester),
                    onClick = { playerConnection.player.togglePlayPause() },
                )
                TvControlButton(
                    iconRes = R.drawable.skip_next,
                    contentDescription = "Next track",
                    enabled = canSkipNext,
                    accent = accent,
                    size = ctrlSecondarySize,
                    iconSize = if (compact) 24.dp else 32.dp,
                    onClick = playerConnection::seekToNext,
                )
                TvControlButton(
                    iconRes = if (repeatMode == Player.REPEAT_MODE_ONE) R.drawable.repeat_one else R.drawable.repeat,
                    contentDescription = "Toggle repeat",
                    active = repeatMode != Player.REPEAT_MODE_OFF,
                    accent = accent,
                    size = ctrlSmallSize,
                    iconSize = if (compact) 20.dp else 26.dp,
                    onClick = { playerConnection.player.toggleRepeatMode() },
                )
                TvControlButton(
                    iconRes = if (isLiked) R.drawable.favorite else R.drawable.favorite_border,
                    contentDescription = if (isLiked) "Unlike" else "Like",
                    active = isLiked,
                    accent = Color(0xFFFF4D5A),
                    size = ctrlSmallSize,
                    iconSize = if (compact) 20.dp else 26.dp,
                    onClick = playerConnection::toggleLike,
                )
                TvControlButton(
                    iconRes = if (showQueue) R.drawable.lyrics else R.drawable.queue_music,
                    contentDescription = if (showQueue) "Show lyrics" else "Show queue",
                    active = showQueue,
                    accent = accent,
                    size = ctrlSmallSize,
                    iconSize = if (compact) 20.dp else 26.dp,
                    onClick = { activeTab = (activeTab + 1) % 3 },
                )
                TvControlButton(
                    iconRes = R.drawable.all_inclusive,
                    contentDescription = "Toggle infinity mode",
                    active = autoLoadMore,
                    accent = accent,
                    size = ctrlSmallSize,
                    iconSize = if (compact) 20.dp else 26.dp,
                    onClick = {
                        val next = !autoLoadMore
                        onAutoLoadMoreChange(next)
                        playerConnection.service.setInfiniteQueueEnabled(next)
                    },
                )
            }
        }
    }
}

@Composable
private fun TvControlButton(
    iconRes: Int,
    contentDescription: String,
    accent: Color,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    active: Boolean = false,
    primary: Boolean = false,
    size: Dp = 52.dp,
    iconSize: Dp = 26.dp,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val focused = interactionSource.collectIsFocusedAsState().value
    val scale by animateFloatAsState(
        targetValue = if (focused) 1.12f else 1f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 360f),
        label = "tv_ctrl_scale",
    )
    val bgColor by animateColorAsState(
        targetValue = when {
            primary -> if (focused) Color.White else accent
            focused -> Color.White.copy(alpha = 0.24f)
            active -> accent.copy(alpha = 0.24f)
            else -> Color.White.copy(alpha = 0.10f)
        },
        label = "tv_ctrl_bg",
    )
    val tint = when {
        primary -> Color(0xFF0A0C10)
        !enabled -> Color.White.copy(alpha = 0.30f)
        active -> accent
        else -> Color.White
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .scale(scale)
            .size(size)
            .clip(CircleShape)
            .background(bgColor, CircleShape)
            .border(
                width = if (focused) 2.5.dp else 1.dp,
                color = if (focused) Color.White else Color.White.copy(alpha = 0.14f),
                shape = CircleShape,
            )
            .onKeyEvent { event ->
                if (enabled && event.type == KeyEventType.KeyDown && event.key.isTvSelectKey()) {
                    onClick()
                    true
                } else {
                    false
                }
            }
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            ),
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(iconSize),
        )
    }
}

@Composable
private fun TvPillButton(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val focused = interactionSource.collectIsFocusedAsState().value
    val shape = RoundedCornerShape(20.dp)
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .clip(shape)
            .background(
                when {
                    selected -> accent.copy(alpha = 0.28f)
                    focused -> Color.White.copy(alpha = 0.18f)
                    else -> Color.White.copy(alpha = 0.08f)
                },
                shape,
            )
            .border(
                width = if (focused) 2.dp else 1.dp,
                color = when {
                    focused -> Color.White
                    selected -> accent.copy(alpha = 0.72f)
                    else -> Color.White.copy(alpha = 0.16f)
                },
                shape = shape,
            )
            .onKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown && event.key.isTvSelectKey()) {
                    onClick()
                    true
                } else {
                    false
                }
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Tab,
                onClick = onClick,
            )
            .padding(horizontal = 20.dp, vertical = 9.dp),
    ) {
        Text(
            text = label,
            color = if (selected || focused) Color.White else Color.White.copy(alpha = 0.72f),
            fontSize = 15.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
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
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val focused = interactionSource.collectIsFocusedAsState().value
    val shape = RoundedCornerShape(14.dp)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                when {
                    focused -> Color.White.copy(alpha = 0.18f)
                    isCurrent -> accent.copy(alpha = 0.18f)
                    else -> Color.White.copy(alpha = 0.05f)
                },
                shape,
            )
            .border(
                width = if (focused) 2.dp else 0.dp,
                color = if (focused) Color.White else Color.Transparent,
                shape = shape,
            )
            .onKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown && event.key.isTvSelectKey()) {
                    onClick()
                    true
                } else {
                    false
                }
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        AsyncImage(
            model = artworkUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFF1E222A)),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = if (isCurrent) accent else Color.White,
                fontSize = 17.sp,
                fontWeight = if (isCurrent) FontWeight.SemiBold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (artist.isNotBlank()) {
                Text(
                    text = artist,
                    color = Color.White.copy(alpha = 0.65f),
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (isCurrent) {
            Icon(
                painter = painterResource(R.drawable.play),
                contentDescription = "Now playing",
                tint = accent,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

private fun Key.isTvSelectKey(): Boolean =
    this == Key(KEYCODE_DPAD_CENTER.toLong()) ||
        this == Key(KEYCODE_ENTER.toLong()) ||
        this == Key(KEYCODE_NUMPAD_ENTER.toLong())

private fun formatTvClock(durationMs: Long): String {
    val totalSeconds = (durationMs.coerceAtLeast(0L) / 1_000L).toInt()
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%d:%02d".format(minutes, seconds)
}
