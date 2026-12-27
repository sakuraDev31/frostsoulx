/*
 * ArchiveTune (2026)
 * © Rukamori — github.com/rukamori
 * GPL-3.0 License | Contributors: see git history
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package dev.vxs.frostsoulx.ui.player

import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.media3.exoplayer.offline.Download
import dev.vxs.frostsoulx.LocalDatabase
import dev.vxs.frostsoulx.LocalSyncUtils
import dev.vxs.frostsoulx.LocalDownloadUtil
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.vxs.frostsoulx.utils.oem.SystemMediaControlResolver
import dev.vxs.frostsoulx.viewmodels.LyricsMenuViewModel
import dagger.hilt.android.EntryPointAccessors
import dev.vxs.frostsoulx.db.entities.codecLabel
import dev.vxs.frostsoulx.db.entities.containerLabel
import dev.vxs.frostsoulx.db.entities.formattedBitrate
import dev.vxs.frostsoulx.db.entities.formattedFileSize
import dev.vxs.frostsoulx.db.entities.formattedSampleRate
import dev.vxs.frostsoulx.di.LyricsHelperEntryPoint
import androidx.media3.common.Timeline
import dev.vxs.frostsoulx.extensions.mediaItems
import dev.vxs.frostsoulx.extensions.metadata
import dev.vxs.frostsoulx.extensions.toMediaItem
import dev.vxs.frostsoulx.extensions.togglePlayPause
import dev.vxs.frostsoulx.extensions.toggleRepeatMode
import dev.vxs.frostsoulx.innertube.models.WatchEndpoint
import dev.vxs.frostsoulx.models.MediaMetadata
import dev.vxs.frostsoulx.playback.queues.YouTubeQueue
import dev.vxs.frostsoulx.constants.AutoLoadMoreKey
import dev.vxs.frostsoulx.constants.PlayerBackgroundStyle
import dev.vxs.frostsoulx.constants.PlayerDesignStyle
import dev.vxs.frostsoulx.constants.StereoSurroundEnabledKey
import dev.vxs.frostsoulx.playback.PlayerConnection
import dev.vxs.frostsoulx.ui.player.frostsoul.FrostSoulPlayer
import dev.vxs.frostsoulx.ui.player.frostsoul.FrostSoulPlayerActions
import dev.vxs.frostsoulx.ui.player.frostsoul.FrostSoulPlayerUiState
import dev.vxs.frostsoulx.ui.player.frostsoul.FrostSoulQueueItem
import dev.vxs.frostsoulx.ui.player.frostsoul.FrostSoulTrack
import dev.vxs.frostsoulx.ui.player.frostsoul.rememberFrostSoulPalette
import dev.vxs.frostsoulx.ui.utils.HeaderDownloadItem
import dev.vxs.frostsoulx.ui.utils.sendAddMissingDownloads
import dev.vxs.frostsoulx.utils.rememberPreference

@Composable
internal fun FrostSoulPlayerAdapter(
    mediaMetadata: MediaMetadata,
    playerDesignStyle: PlayerDesignStyle = PlayerDesignStyle.FROSTSOUL,
    playerBackgroundStyle: PlayerBackgroundStyle = PlayerBackgroundStyle.GLOW_ANIMATED,
    blurRadius: Float = 48f,
    positionMs: Long,
    durationMs: Long,
    isPlaying: Boolean,
    isLoading: Boolean,
    canSkipPrevious: Boolean,
    canSkipNext: Boolean,
    isLiked: Boolean,
    queueTitle: String?,
    queueWindows: List<Timeline.Window>,
    currentQueueIndex: Int,
    lyrics: String?,
    playerConnection: PlayerConnection,
    onCollapse: () -> Unit,
    onOpenOptions: () -> Unit = {},
    sleepTimerActive: Boolean = false,
    sleepTimerRemainingMs: Long = 0L,
    canvasStaticUrl: String? = null,
    canvasPrimaryUrl: String? = null,
    canvasFallbackUrl: String? = null,
    onOpenSleepTimer: () -> Unit = {},
    onOpenSpatialAudio: () -> Unit = {},
    onSearchTrack: () -> Unit = {},
    onOpenAlbum: () -> Unit = {},
    onOpenArtist: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val palette = rememberFrostSoulPalette(mediaMetadata.thumbnailUrl)
    val (spatialAudioEnabled) = rememberPreference(StereoSurroundEnabledKey, defaultValue = false)
    val (autoLoadMore, onAutoLoadMoreChange) = rememberPreference(AutoLoadMoreKey, defaultValue = true)
    val infiniteQueueLoading by playerConnection.service.infiniteQueueLoading.collectAsStateWithLifecycle()
    val lyricsMenuViewModel: LyricsMenuViewModel = hiltViewModel()
    val isRefetchingLyrics by lyricsMenuViewModel.isRefetching.collectAsStateWithLifecycle()
    val database = LocalDatabase.current
    val syncUtils = LocalSyncUtils.current
    val likedSongs by remember(database) { database.likedSongsByRowIdAsc() }.collectAsStateWithLifecycle(initialValue = emptyList())
    val likedIds = remember(likedSongs) { likedSongs.map { it.song.id }.toSet() }
    val downloadUtil = LocalDownloadUtil.current
    val downloads by downloadUtil.downloads.collectAsStateWithLifecycle()
    val downloadProgress =
        downloads[mediaMetadata.id]?.let { download ->
            when (download.state) {
                Download.STATE_COMPLETED -> 1f
                Download.STATE_QUEUED,
                Download.STATE_DOWNLOADING,
                Download.STATE_RESTARTING,
                -> download.percentDownloaded.takeIf { it >= 0f }?.div(100f) ?: 0f
                else -> null
            }
        }
    val applicationContext = LocalContext.current.applicationContext
    val lyricsSynchronizationEngine =
        remember(applicationContext) {
            EntryPointAccessors
                .fromApplication(applicationContext, LyricsHelperEntryPoint::class.java)
                .lyricsSynchronizationEngine()
        }
    val currentLyricLine by lyricsSynchronizationEngine.currentLine.collectAsState()
    val lyricSyncState by lyricsSynchronizationEngine.state.collectAsState()
    val lyricsDocument by lyricsSynchronizationEngine.documentState.collectAsState()
    val currentLyricText = currentLyricLine?.text?.trim()
    val nextLyricText = lyricSyncState.nextLine?.text?.trim()
    val lyricPreviewLines = remember(lyricsDocument, lyricSyncState.currentLineIndex) {
        val lines = lyricsDocument?.original?.lines.orEmpty()
        val currentIndex = lyricSyncState.currentLineIndex
        if (currentIndex < 0) {
            emptyList()
        } else {
            lines.drop(currentIndex)
                .mapNotNull { line -> line.text.trim().takeIf { it.isNotBlank() } }
                .take(4)
        }
    }
    val repeatMode by playerConnection.repeatMode.collectAsState()
    val shuffleModeEnabled by playerConnection.shuffleModeEnabled.collectAsState()
    val currentFormat by playerConnection.currentFormat.collectAsState(initial = null)
    val outputDevice by playerConnection.service.activeAudioDevice.collectAsStateWithLifecycle()
    val audioQualityBadge =
        remember(currentFormat) {
            currentFormat?.containerLabel()?.uppercase()?.takeIf { it.isNotBlank() }
        }
    val audioTechnicalInfo =
        remember(currentFormat) {
            currentFormat?.let { format ->
                listOfNotNull(
                    format.formattedSampleRate(),
                    format.formattedBitrate(),
                    format.codecLabel().takeIf { it.isNotBlank() },
                ).joinToString(separator = "  ").takeIf { it.isNotBlank() }
            }
        }
    val userQueuedIds by playerConnection.service.userQueuedMediaIds.collectAsStateWithLifecycle()
    val queue =
        remember(queueWindows, currentQueueIndex, likedIds, userQueuedIds) {
            queueWindows.mapIndexedNotNull { index, window ->
                val item = window.mediaItem.metadata ?: return@mapIndexedNotNull null
                FrostSoulQueueItem(
                    index = index,
                    id = item.id,
                    title = item.title,
                    artist = item.artists.joinToString(separator = " • ") { it.name }.ifBlank { "Unknown artist" },
                    artworkUrl = item.thumbnailUrl,
                    albumId = item.album?.id,
                    albumTitle = item.album?.title,
                    durationMs = item.duration.coerceAtLeast(0).toLong() * 1_000L,
                    isCurrent = index == currentQueueIndex,
                    isLiked = item.id in likedIds,
                    isUserQueued = item.id in userQueuedIds,
                )
            }
        }
    val uiState =
        remember(
            mediaMetadata,
            positionMs,
            durationMs,
            isPlaying,
            isLoading,
            canSkipPrevious,
            canSkipNext,
            isLiked,
            queueTitle,
            queue,
            lyrics,
            currentLyricText,
            nextLyricText,
            currentLyricLine,
            lyricSyncState.currentWordIndex,
            lyricSyncState.wordProgress,
            lyricSyncState.lineProgress,
            lyricPreviewLines,
            currentFormat,
            audioQualityBadge,
            audioTechnicalInfo,
            outputDevice,
            downloadProgress,
            isRefetchingLyrics,
            sleepTimerActive,
            sleepTimerRemainingMs,
            spatialAudioEnabled,
            repeatMode,
            shuffleModeEnabled,
            blurRadius,
            palette,
            playerBackgroundStyle,
            canvasStaticUrl,
            canvasPrimaryUrl,
            canvasFallbackUrl,
        ) {
            FrostSoulPlayerUiState(
                track = FrostSoulTrack.from(mediaMetadata, isLiked),
                positionMs = positionMs,
                durationMs = durationMs,
                isPlaying = isPlaying,
                isBuffering = isLoading,
                canSkipPrevious = canSkipPrevious,
                canSkipNext = canSkipNext,
                queueTitle = queueTitle,
                queue = queue,
                lyrics = lyrics,
                currentLyricLine = currentLyricText,
                nextLyricLine = nextLyricText,
                currentLyricModel = currentLyricLine,
                currentWordIndex = lyricSyncState.currentWordIndex,
                currentWordProgress = lyricSyncState.wordProgress,
                currentLineProgress = lyricSyncState.lineProgress,
                lyricPreviewLines = lyricPreviewLines,
                audioQualityBadge = audioQualityBadge,
                audioTechnicalInfo = audioTechnicalInfo,
                audioBitrateLabel = currentFormat?.formattedBitrate(),
                audioCodecLabel = currentFormat?.codecLabel()?.takeIf { it.isNotBlank() },
                audioSampleRateLabel = currentFormat?.formattedSampleRate(),
                audioFileSizeLabel = currentFormat?.formattedFileSize()?.takeIf { it.isNotBlank() },
                outputDevice = outputDevice,
                downloadProgress = downloadProgress,
                sleepTimerActive = sleepTimerActive,
                sleepTimerRemainingMs = sleepTimerRemainingMs,
                spatialAudioEnabled = spatialAudioEnabled,
                repeatMode = repeatMode,
                shuffleModeEnabled = shuffleModeEnabled,
                blurRadius = blurRadius,
                palette = palette,
                playerBackgroundStyle = playerBackgroundStyle,
                infiniteQueueEnabled = autoLoadMore,
                infiniteQueueLoading = infiniteQueueLoading,
                canvasStaticUrl = canvasStaticUrl,
                canvasPrimaryUrl = canvasPrimaryUrl,
                canvasFallbackUrl = canvasFallbackUrl,
            )
        }
    val actions =
        remember(playerConnection, queueWindows, onCollapse, applicationContext, mediaMetadata, isRefetchingLyrics, downloads, onOpenSleepTimer, onOpenSpatialAudio, onOpenOptions, onOpenAlbum, database, syncUtils, autoLoadMore, onAutoLoadMoreChange) {
            FrostSoulPlayerActions(
                onDismiss = onCollapse,
                onTogglePlayPause = { playerConnection.player.togglePlayPause() },
                onSkipPrevious = playerConnection::seekToPrevious,
                onSkipNext = playerConnection::seekToNext,
                onToggleRepeat = { playerConnection.player.toggleRepeatMode() },
                onToggleShuffle = {
                    playerConnection.player.shuffleModeEnabled = !playerConnection.player.shuffleModeEnabled
                },
                onSetPlaybackMode = { repeatMode, shuffleEnabled ->
                    playerConnection.player.repeatMode = repeatMode
                    playerConnection.player.shuffleModeEnabled = shuffleEnabled
                },
                onSeek = { targetPosition -> playerConnection.player.seekTo(targetPosition) },
                onToggleLike = playerConnection::toggleLike,
                onOpenAudioOutput = {
                    SystemMediaControlResolver.openMediaOutputSwitcher(applicationContext)
                },
                onOpenSpatialAudio = onOpenSpatialAudio,
                onDownload = {
                    sendAddMissingDownloads(
                        context = applicationContext,
                        songs = listOf(HeaderDownloadItem(id = mediaMetadata.id, title = mediaMetadata.title)),
                        downloads = downloads,
                    )
                },
                onOpenOptions = onOpenOptions,
                onOpenSleepTimer = onOpenSleepTimer,
                onOpenAlbum = onOpenAlbum,
                onRefetchLyrics = { lyricsMenuViewModel.refetchLyrics(mediaMetadata) },
                isRefetchingLyrics = isRefetchingLyrics,
                onRemoveQueueItem = { index ->
                    // Match the exact occurrence; duplicate tracks must not target the first copy.
                    val expected = queueWindows.getOrNull(index)?.mediaItem
                    if (expected != null && index < playerConnection.player.mediaItemCount &&
                        playerConnection.player.getMediaItemAt(index).mediaId == expected.mediaId) {
                        playerConnection.service.removeQueueItems(listOf(index))
                    }
                },
                onToggleQueueLike = { index ->
                    queueWindows.getOrNull(index)?.mediaItem?.metadata?.let { metadata ->
                        database.transaction {
                            insert(metadata)
                            getSongByIdBlocking(metadata.id)?.song?.toggleLike()?.let { song ->
                                update(song)
                                syncUtils.likeSong(song)
                            }
                        }
                    }
                },
                onDownloadQueue = {
                    sendAddMissingDownloads(
                        context = applicationContext,
                        songs = queueWindows.mapNotNull { it.mediaItem.metadata }
                            .distinctBy { it.id }.map { HeaderDownloadItem(id = it.id, title = it.title) },
                        downloads = downloads,
                    )
                },
                onToggleInfiniteQueue = {
                    val next = !autoLoadMore
                    onAutoLoadMoreChange(next)
                    playerConnection.service.setInfiniteQueueEnabled(next)
                },
                onSelectQueueItem = { queueIndex ->

                    val targetWindow = queueWindows.getOrNull(queueIndex)
                    if (targetWindow != null && queueIndex < playerConnection.player.mediaItemCount &&
                        playerConnection.player.getMediaItemAt(queueIndex).mediaId == targetWindow.mediaItem.mediaId) {
                        playerConnection.player.seekToDefaultPosition(queueIndex)
                        playerConnection.player.prepare()
                        playerConnection.player.play()
                    }
                },
                onPlayRecommendedSong = { recommended ->
                    playerConnection.playQueue(
                        YouTubeQueue(
                            endpoint = WatchEndpoint(videoId = recommended.id),
                            preloadItem = recommended,
                        ),
                    )
                },
                onQueueRecommendedSong = { recommended ->
                    playerConnection.addToQueue(listOf(recommended.toMediaItem()))
                },
            )
        }

    FrostSoulPlayer(
        uiState = uiState,
        actions = actions,
        playerDesignStyle = playerDesignStyle,
        onSearchTrack = onSearchTrack,
        onOpenArtist = onOpenArtist,
        modifier = modifier,
    )
}
