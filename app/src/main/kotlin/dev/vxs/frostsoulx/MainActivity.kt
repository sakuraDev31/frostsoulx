/*
 * ArchiveTune (2026)
 * © Rukamori — github.com/rukamori
 * GPL-3.0 License | Contributors: see git history
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package dev.vxs.frostsoulx

import android.annotation.SuppressLint
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.IBinder
import android.provider.OpenableColumns
import android.view.View
import android.view.WindowManager
import android.webkit.MimeTypeMap
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.HazeColorEffect
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.vxs.frostsoulx.constants.AodAutoStartScreenOffKey
import androidx.compose.ui.util.fastAny
import androidx.compose.ui.util.fastFirstOrNull
import androidx.compose.ui.util.fastForEach
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.zIndex
import androidx.core.content.IntentCompat
import androidx.core.net.toUri
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.datastore.preferences.core.edit
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata.MEDIA_TYPE_MUSIC
import androidx.media3.common.Player
import androidx.media3.common.Timeline
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.window.core.layout.WindowSizeClass
import com.valentinilk.shimmer.LocalShimmerTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import dev.vxs.frostsoulx.aod.ACTION_AOD_MODE
import dev.vxs.frostsoulx.constants.AppBarHeight
import dev.vxs.frostsoulx.constants.AppFontPreference
import dev.vxs.frostsoulx.constants.AppLanguageKey
import dev.vxs.frostsoulx.constants.CustomFontUriKey
import dev.vxs.frostsoulx.constants.DarkModeKey
import dev.vxs.frostsoulx.constants.DefaultOpenTabKey
import dev.vxs.frostsoulx.constants.DisableAnimationsKey
import dev.vxs.frostsoulx.constants.DisableScreenshotKey
import dev.vxs.frostsoulx.constants.EnableHapticFeedbackKey
import dev.vxs.frostsoulx.constants.FontPreferenceKey
import dev.vxs.frostsoulx.constants.ForceHighRefreshRateKey
import dev.vxs.frostsoulx.constants.HasPressedStarKey
import dev.vxs.frostsoulx.constants.LaunchCountKey
import dev.vxs.frostsoulx.constants.MiniPlayerBottomSpacing
import dev.vxs.frostsoulx.constants.MiniPlayerHeight
import dev.vxs.frostsoulx.constants.MiniPlayerLastAnchorKey
import dev.vxs.frostsoulx.constants.NavigationBarAnimationSpec
import dev.vxs.frostsoulx.constants.NavigationBarBottomPadding
import dev.vxs.frostsoulx.constants.NavigationBarHeight
import dev.vxs.frostsoulx.constants.NavigationBarHorizontalPadding
import dev.vxs.frostsoulx.constants.PauseSearchHistoryKey
import dev.vxs.frostsoulx.constants.PlayerBackgroundStyle
import dev.vxs.frostsoulx.constants.PlayerBackgroundStyleKey
import dev.vxs.frostsoulx.constants.PlayerDesignStyle
import dev.vxs.frostsoulx.constants.PlayerDesignStyleKey
import dev.vxs.frostsoulx.constants.RemindAfterKey
import dev.vxs.frostsoulx.constants.SYSTEM_DEFAULT
import dev.vxs.frostsoulx.constants.SearchSource
import dev.vxs.frostsoulx.constants.SearchSourceKey
import dev.vxs.frostsoulx.constants.SpringFeedbackEnabledKey
import dev.vxs.frostsoulx.constants.SpringStiffnessKey
import dev.vxs.frostsoulx.constants.StopMusicOnTaskClearKey
import dev.vxs.frostsoulx.ui.theme.SpringFeedbackDefaults
import dev.vxs.frostsoulx.constants.UpdateChannel
import dev.vxs.frostsoulx.constants.UpdateChannelKey
import dev.vxs.frostsoulx.db.MusicDatabase
import dev.vxs.frostsoulx.db.entities.Album
import dev.vxs.frostsoulx.db.entities.Artist
import dev.vxs.frostsoulx.db.entities.Playlist
import dev.vxs.frostsoulx.db.entities.SearchHistory
import dev.vxs.frostsoulx.db.entities.Song
import dev.vxs.frostsoulx.extensions.toMediaItem
import dev.vxs.frostsoulx.innertube.YouTube
import dev.vxs.frostsoulx.innertube.models.AlbumItem
import dev.vxs.frostsoulx.innertube.models.ArtistItem
import dev.vxs.frostsoulx.innertube.models.PlaylistItem
import dev.vxs.frostsoulx.innertube.models.SongItem
import dev.vxs.frostsoulx.models.toMediaMetadata
import dev.vxs.frostsoulx.musicrecognition.ACTION_MUSIC_RECOGNITION
import dev.vxs.frostsoulx.musicrecognition.MusicRecognitionRoute
import dev.vxs.frostsoulx.musicrecognition.openMusicRecognition
import dev.vxs.frostsoulx.onboarding.OnboardingScreenState
import dev.vxs.frostsoulx.onboarding.OnboardingViewModel
import dev.vxs.frostsoulx.playback.DownloadUtil
import dev.vxs.frostsoulx.playback.MusicService
import dev.vxs.frostsoulx.playback.MusicService.MusicBinder
import dev.vxs.frostsoulx.playback.PlayerConnection
import dev.vxs.frostsoulx.recommendation.OfflineRecommendationScheduler
import dev.vxs.frostsoulx.playback.queues.ListQueue
import dev.vxs.frostsoulx.playback.queues.LocalAlbumRadio
import dev.vxs.frostsoulx.playback.queues.Queue
import dev.vxs.frostsoulx.playback.queues.YouTubeAlbumRadio
import dev.vxs.frostsoulx.playback.queues.YouTubeQueue
import dev.vxs.frostsoulx.ui.component.BottomSheetMenu
import dev.vxs.frostsoulx.ui.screens.onboarding.OnboardingRoute
import dev.vxs.frostsoulx.ui.component.BottomSheetPage
import dev.vxs.frostsoulx.ui.component.COLLAPSED_ANCHOR
import dev.vxs.frostsoulx.ui.component.DISMISSED_ANCHOR
import dev.vxs.frostsoulx.ui.component.EXPANDED_ANCHOR
import dev.vxs.frostsoulx.ui.component.FloatingNavigationToolbar
import dev.vxs.frostsoulx.ui.component.IconButton
import dev.vxs.frostsoulx.ui.component.LocalBottomSheetPageState
import dev.vxs.frostsoulx.ui.component.LocalMenuState
import dev.vxs.frostsoulx.ui.component.MarkdownText
import dev.vxs.frostsoulx.ui.component.NetworkStatusBanner
import dev.vxs.frostsoulx.ui.component.StarDialog
import dev.vxs.frostsoulx.ui.component.TopSearch
import dev.vxs.frostsoulx.ui.component.LocalTvFocusedArtworkUrl
import dev.vxs.frostsoulx.ui.component.TvBlurredBackdrop
import dev.vxs.frostsoulx.ui.component.TvNavigationRail
import dev.vxs.frostsoulx.ui.component.rememberTvAccentColor
import dev.vxs.frostsoulx.ui.component.rememberBottomSheetState
import dev.vxs.frostsoulx.ui.component.shimmer.ShimmerTheme
import dev.vxs.frostsoulx.ui.frostsoul.rememberFrostSoulDynamicAccent
import dev.vxs.frostsoulx.ui.menu.YouTubeSongMenu
import android.view.KeyEvent
import dev.vxs.frostsoulx.extensions.togglePlayPause
import dev.vxs.frostsoulx.ui.player.BottomSheetPlayer
import dev.vxs.frostsoulx.ui.player.tv.TvNowPlayingScreen
import dev.vxs.frostsoulx.ui.screens.LOGIN_URL_ARGUMENT
import dev.vxs.frostsoulx.ui.screens.Screens
import dev.vxs.frostsoulx.ui.screens.buildLoginRoute
import dev.vxs.frostsoulx.ui.screens.navigationBuilder
import dev.vxs.frostsoulx.ui.screens.search.LocalSearchScreen
import dev.vxs.frostsoulx.ui.screens.search.OnlineSearchResultArgument
import dev.vxs.frostsoulx.ui.screens.search.OnlineSearchResultRoutePrefix
import dev.vxs.frostsoulx.ui.screens.search.OnlineSearchScreen
import dev.vxs.frostsoulx.ui.screens.search.decodeOnlineSearchQuery
import dev.vxs.frostsoulx.ui.screens.search.onlineSearchResultRoute
import dev.vxs.frostsoulx.ui.screens.settings.DarkMode
import dev.vxs.frostsoulx.ui.screens.settings.NavigationTab
import dev.vxs.frostsoulx.ui.theme.ApplyRefreshRate
import dev.vxs.frostsoulx.ui.theme.HIGH_REFRESH_RATE_THRESHOLD_FPS
import dev.vxs.frostsoulx.ui.theme.ArchiveTuneTheme
import dev.vxs.frostsoulx.ui.theme.TARGET_REFRESH_RATE_FPS
import dev.vxs.frostsoulx.ui.theme.rememberSupportedHighestFps
import dev.vxs.frostsoulx.ui.frostsoul.FrostSoulTheme
import dev.vxs.frostsoulx.ui.frostsoul.LocalFrostSoulHazeState
import dev.vxs.frostsoulx.ui.frostsoul.SearchTheme
import dev.vxs.frostsoulx.ui.utils.appBarScrollBehavior
import dev.vxs.frostsoulx.ui.utils.backToMain
import dev.vxs.frostsoulx.ui.utils.resetHeightOffset
import dev.vxs.frostsoulx.utils.PreferenceStore
import dev.vxs.frostsoulx.utils.SyncUtils
import dev.vxs.frostsoulx.utils.Updater
import dev.vxs.frostsoulx.utils.dataStore
import dev.vxs.frostsoulx.utils.get
import dev.vxs.frostsoulx.utils.isLowRamDevice
import dev.vxs.frostsoulx.utils.rememberEnumPreference
import dev.vxs.frostsoulx.utils.rememberPreference
import dev.vxs.frostsoulx.utils.reportException
import dev.vxs.frostsoulx.utils.setAppLocale
import dev.vxs.frostsoulx.viewmodels.BackupCategory
import dev.vxs.frostsoulx.viewmodels.BackupRestoreViewModel
import dev.vxs.frostsoulx.viewmodels.HomeViewModel
import dev.vxs.frostsoulx.viewmodels.NetworkBannerViewModel
import dev.vxs.frostsoulx.viewmodels.OnlineSearchSort
import java.util.Locale
import javax.inject.Inject
import kotlin.math.roundToInt
import kotlin.random.Random
import kotlin.time.Duration.Companion.days

@Suppress("DEPRECATION", "ASSIGNED_BUT_NEVER_ACCESSED_VARIABLE")
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject
    lateinit var database: MusicDatabase

    @Inject
    lateinit var downloadUtil: DownloadUtil

    @Inject
    lateinit var syncUtils: SyncUtils

    private lateinit var navController: NavHostController
    private var pendingIntent: Intent? = null
    private var pendingDeepLinkQueue: Queue? = null
    private var pendingVoiceSearchQuery: String? = null
    private var pendingAodModeRequest = false
    private var pendingAodModeJob: Job? = null
    private var aodModeLaunchRequestCount by mutableIntStateOf(0)
    private var aodLockReceiver: BroadcastReceiver? = null
    private var dismissAodAction: (() -> Unit)? = null
    private var pendingTogetherJoinLink: String? = null
    private var pendingBackupRestoreUri by mutableStateOf<Uri?>(null)
    private var latestVersionName by mutableStateOf(BuildConfig.VERSION_NAME)
    private var latestUpdateChannel by mutableStateOf(defaultUpdateChannel)

    private var playerConnection by mutableStateOf<PlayerConnection?>(null)
    private var isMusicServiceBound = false
    private var immersiveStatusBarsHidden = false

    private val serviceConnection =
        object : ServiceConnection {
            override fun onServiceConnected(
                name: ComponentName?,
                service: IBinder?,
            ) {
                isMusicServiceBound = true
                if (service is MusicBinder) {
                    playerConnection =
                        PlayerConnection(this@MainActivity, service, database, lifecycleScope)
                    playPendingDeepLinkQueueIfReady()
                    playPendingVoiceSearchIfReady()
                    openPendingAodModeIfReady()
                    joinPendingTogetherIfReady()
                }
            }

            override fun onServiceDisconnected(name: ComponentName?) {
                isMusicServiceBound = false
                pendingAodModeJob?.cancel()
                pendingAodModeJob = null
                playerConnection?.dispose()
                playerConnection = null
            }
        }

    private fun playPendingDeepLinkQueueIfReady() {
        val pending = pendingDeepLinkQueue ?: return
        val connection = playerConnection ?: return
        pendingDeepLinkQueue = null
        connection.playQueue(pending)
    }

    private fun playPendingVoiceSearchIfReady() {
        val query = pendingVoiceSearchQuery ?: return
        val connection = playerConnection ?: return
        pendingVoiceSearchQuery = null
        connection.playFromVoiceSearch(query)
    }

    private fun applyAodWindowFlags(enabled: Boolean) {
        if (enabled) {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or
                    WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_ALLOW_LOCK_WHILE_SCREEN_ON or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON,
            )
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
                setShowWhenLocked(true)
                setTurnScreenOn(true)
            }
        } else {
            @Suppress("DEPRECATION")
            window.clearFlags(
                WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or
                    WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_ALLOW_LOCK_WHILE_SCREEN_ON or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON,
            )
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
                setShowWhenLocked(false)
                setTurnScreenOn(false)
            }
        }
    }

    private fun requestAodMode() {
        applyAodWindowFlags(true)
        pendingAodModeRequest = true
        playerConnection?.service?.cancelAodLaunchNotification()
        startMusicServiceSafely()
        val connection = playerConnection
        if (connection != null) {
            val hasActivePlayback =
                connection.player.isPlaying ||
                    (connection.player.playWhenReady && connection.player.currentMediaItem != null) ||
                    connection.player.currentMediaItem != null ||
                    connection.mediaMetadata.value != null
            if (hasActivePlayback) {
                connection.aodModeEnabled.value = true
                aodModeLaunchRequestCount++
                pendingAodModeRequest = false
                return
            }
        }
        openPendingAodModeIfReady()
    }

    private fun openPendingAodModeIfReady() {
        if (!pendingAodModeRequest) return
        val connection = playerConnection ?: return
        pendingAodModeRequest = false
        pendingAodModeJob?.cancel()
        pendingAodModeJob =
            lifecycleScope.launch {
                connection.queueRestoreCompleted.first { it }
                if (awaitRestorablePlayback(connection)) {
                    applyAodWindowFlags(true)
                    connection.service.cancelAodLaunchNotification()
                    connection.aodModeEnabled.value = true
                    aodModeLaunchRequestCount++
                }
            }
    }

    private fun registerAodLockReceiver() {
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_USER_PRESENT)
        }
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                when (intent?.action) {
                    Intent.ACTION_SCREEN_OFF -> {
                        lifecycleScope.launch {
                            val autoStartAod = runCatching {
                                dataStore.data.map { it[AodAutoStartScreenOffKey] ?: true }.first()
                            }.getOrDefault(true)
                            val player = playerConnection?.player
                            val isPlaying = player?.isPlaying == true ||
                                (player?.playWhenReady == true && player.currentMediaItem != null)
                            val hasMedia = player?.currentMediaItem != null ||
                                playerConnection?.mediaMetadata?.value != null
                            if (autoStartAod && (isPlaying || hasMedia)) {
                                runOnUiThread {
                                    requestAodMode()
                                }
                            }
                        }
                    }
                    Intent.ACTION_USER_PRESENT -> {
                        // Dismiss only on actual unlock so setTurnScreenOn(true) or Android's
                        // lock-delay window never kills AOD the instant it opens.
                        runOnUiThread {
                            dismissAodToPlayer()
                        }
                    }
                }
            }
        }
        aodLockReceiver = receiver
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(receiver, filter, Context.RECEIVER_EXPORTED)
        } else {
            registerReceiver(receiver, filter)
        }
    }

    private fun dismissAodToPlayer() {
        dismissAodAction?.invoke() ?: run {
            playerConnection?.let { conn ->
                if (conn.aodModeEnabled.value) {
                    conn.aodModeEnabled.value = false
                }
            }
            applyAodWindowFlags(false)
        }
    }

    private fun joinPendingTogetherIfReady() {
        val pending = pendingTogetherJoinLink ?: return
        val connection = playerConnection ?: return
        pendingTogetherJoinLink = null
        lifecycleScope.launch(Dispatchers.IO) {
            val displayName =
                runCatching { dataStore.data.first()[dev.vxs.frostsoulx.constants.TogetherDisplayNameKey] }
                    .getOrNull()
                    ?.trim()
                    .orEmpty()
                    .ifBlank { Build.MODEL ?: getString(R.string.app_name) }
            withContext(Dispatchers.Main) {
                connection.service.joinTogether(pending, displayName)
            }
        }
    }

    private suspend fun awaitRestorablePlayback(connection: PlayerConnection): Boolean {
        repeat(15) {
            if (
                connection.player.currentMediaItem != null ||
                connection.player.mediaItemCount > 0 ||
                connection.mediaMetadata.value != null
            ) {
                return true
            }
            delay(100)
        }

        return (
            connection.player.currentMediaItem != null ||
                connection.player.mediaItemCount > 0 ||
                connection.mediaMetadata.value != null
        )
    }

    override fun onStart() {
        super.onStart()
        isMusicServiceBound =
            bindService(
                Intent(this, MusicService::class.java),
                serviceConnection,
                Context.BIND_AUTO_CREATE,
            )
        playPendingDeepLinkQueueIfReady()
        openPendingAodModeIfReady()
    }

    private fun safeUnbindMusicService() {
        if (!isMusicServiceBound) return
        try {
            unbindService(serviceConnection)
        } catch (e: IllegalArgumentException) {
        } catch (e: Exception) {
            reportException(e)
        } finally {
            isMusicServiceBound = false
        }
    }

    override fun onStop() {
        if (
            !isMusicServiceBound ||
            pendingAodModeRequest ||
            pendingAodModeJob?.isActive == true ||
            playerConnection?.aodModeEnabled?.value == true
        ) {
            super.onStop()
            return
        }
        safeUnbindMusicService()
        super.onStop()
    }

    override fun onDestroy() {
        super.onDestroy()
        aodLockReceiver?.let {
            runCatching { unregisterReceiver(it) }
            aodLockReceiver = null
        }

        val shouldStopOnTaskClear =
            if (!isFinishing) {
                false
            } else {
                dataStore.get(StopMusicOnTaskClearKey, false)
            }

        if (shouldStopOnTaskClear) {
            playerConnection?.service?.stopAndClearPlayback(clearPersistentState = true)
            safeUnbindMusicService()
            stopService(Intent(this, MusicService::class.java))
            playerConnection = null
        }
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        val connection = playerConnection
        if (event.action == KeyEvent.ACTION_DOWN && connection != null) {
            val handled =
                when (event.keyCode) {
                    KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE -> {
                        if (event.repeatCount == 0) connection.player.togglePlayPause()
                        true
                    }

                    KeyEvent.KEYCODE_MEDIA_PLAY -> {
                        if (event.repeatCount == 0) connection.player.play()
                        true
                    }

                    KeyEvent.KEYCODE_MEDIA_PAUSE -> {
                        if (event.repeatCount == 0) connection.player.pause()
                        true
                    }

                    KeyEvent.KEYCODE_MEDIA_STOP -> {
                        if (event.repeatCount == 0) connection.player.stop()
                        true
                    }

                    KeyEvent.KEYCODE_MEDIA_NEXT -> {
                        if (event.repeatCount == 0) connection.seekToNext()
                        true
                    }

                    KeyEvent.KEYCODE_MEDIA_PREVIOUS -> {
                        if (event.repeatCount == 0) connection.seekToPrevious()
                        true
                    }

                    KeyEvent.KEYCODE_MEDIA_FAST_FORWARD -> {
                        val duration = connection.player.duration
                        if (duration > 0L) {
                            connection.player.seekTo((connection.player.currentPosition + 10_000L).coerceAtMost(duration))
                        }
                        true
                    }

                    KeyEvent.KEYCODE_MEDIA_REWIND -> {
                        connection.player.seekTo((connection.player.currentPosition - 10_000L).coerceAtLeast(0L))
                        true
                    }

                    else -> false
                }
            if (handled) return true
        }
        return super.dispatchKeyEvent(event)
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus && immersiveStatusBarsHidden) {
            setStatusBarsHidden(true)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.action == ACTION_AOD_MODE) {
            requestAodMode()
            return
        }
        if (::navController.isInitialized) {
            handleIntent(intent, navController)
        } else {
            pendingIntent = intent
        }
    }

    @SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (intent?.action == ACTION_AOD_MODE) {
            requestAodMode()
        }
        registerAodLockReceiver()
        OfflineRecommendationScheduler.enqueue(applicationContext)
        window.decorView.layoutDirection = View.LAYOUT_DIRECTION_LTR
        WindowCompat.setDecorFitsSystemWindows(window, false)

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            val initialLocale =
                PreferenceStore
                    .get(AppLanguageKey)
                    ?.takeUnless { it == SYSTEM_DEFAULT }
                    ?.let { Locale.forLanguageTag(it) }
                    ?: Locale.getDefault()
            setAppLocale(this, initialLocale)

            lifecycleScope.launch(Dispatchers.IO) {
                runCatching {
                    dataStore.data.first()[AppLanguageKey]
                }.onSuccess { lang ->
                    val targetLocale =
                        lang
                            ?.takeUnless { it == SYSTEM_DEFAULT }
                            ?.let { Locale.forLanguageTag(it) }
                            ?: Locale.getDefault()
                    if (targetLocale != initialLocale) {
                        withContext(Dispatchers.Main) {
                            setAppLocale(this@MainActivity, targetLocale)
                            recreate()
                        }
                    }
                }
            }
        }

        lifecycleScope.launch(Dispatchers.IO) {
            dataStore.data
                .map { it[DisableScreenshotKey] ?: false }
                .distinctUntilChanged()
                .collectLatest {
                    withContext(Dispatchers.Main) {
                        if (it) {
                            window.setFlags(
                                WindowManager.LayoutParams.FLAG_SECURE,
                                WindowManager.LayoutParams.FLAG_SECURE,
                            )
                        } else {
                            window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                        }
                    }
                }
        }

                setContent {
            val frostSoulHazeState = rememberHazeState()
            CompositionLocalProvider(LocalFrostSoulHazeState provides frostSoulHazeState) {
            val updateChannel by rememberEnumPreference(UpdateChannelKey, defaultValue = defaultUpdateChannel)

            LaunchedEffect(Unit) {
                while (playerConnection == null) {
                    delay(100)
                }
                delay(500)

                if (
                    BuildConfig.UPDATER_AVAILABLE &&
                    System.currentTimeMillis() - Updater.lastCheckTime > 1.days.inWholeMilliseconds
                ) {
                    val channelString = withContext(Dispatchers.IO) { dataStore.data.first()[UpdateChannelKey] }
                    val actualChannel = UpdateChannel.fromStoredName(channelString, defaultUpdateChannel)
                    val versionResult =
                        when (actualChannel) {
                            UpdateChannel.CANARY -> Updater.getLatestCanaryVersionName()
                            UpdateChannel.STABLE -> Updater.getLatestVersionName()
                        }
                    versionResult.onSuccess {
                        if (Updater.isUpdateAvailable(it, BuildConfig.VERSION_NAME)) {
                            latestUpdateChannel = actualChannel
                            latestVersionName = it
                        }
                    }
                }
                dev.vxs.frostsoulx.utils.UpdateNotificationManager
                    .checkForUpdates(this@MainActivity)
            }

            // Use remembered instances so the same state object is used everywhere
            // (previously retrieving the composition local directly created different
            // instances in different composition scopes which caused the update
            // bottom sheet to not appear and overlay interactions to be blocked).
            val bottomSheetPageState =
                remember {
                    dev.vxs.frostsoulx.ui.component
                        .BottomSheetPageState()
                }
            val menuState =
                remember {
                    dev.vxs.frostsoulx.ui.component
                        .MenuState()
                }
            val darkMode by rememberEnumPreference(DarkModeKey, defaultValue = DarkMode.AUTO)
            val systemDarkTheme = isSystemInDarkTheme()
            val useDarkTheme = remember(darkMode, systemDarkTheme) {
                if (darkMode == DarkMode.AUTO) systemDarkTheme else darkMode == DarkMode.ON
            }
            val pureBlack = useDarkTheme
            val defaultDisableAnimations = remember(this@MainActivity) { applicationContext.isLowRamDevice() }
            val disableAnimations by rememberPreference(
                DisableAnimationsKey,
                defaultValue = defaultDisableAnimations,
            )
            val springFeedbackEnabled by rememberPreference(
                SpringFeedbackEnabledKey,
                defaultValue = true,
            )
            val springStiffness by rememberPreference(
                SpringStiffnessKey,
                defaultValue = SpringFeedbackDefaults.DefaultStiffness,
            )
            val fontPreference by rememberEnumPreference(FontPreferenceKey, defaultValue = AppFontPreference.DEFAULT)
            val customFontUri by rememberPreference(CustomFontUriKey, defaultValue = "")
            val forceHighRefreshRate by rememberPreference(ForceHighRefreshRateKey, defaultValue = false)
            val supportedHighestFps = rememberSupportedHighestFps()

            ArchiveTuneTheme(
                darkTheme = useDarkTheme,
                disableAnimations = disableAnimations,
                springFeedbackEnabled = springFeedbackEnabled,
                springStiffness = springStiffness,
                fontPreference = fontPreference,
                customFontUri = customFontUri,
            ) {
                ApplyRefreshRate(
                    isEnabled = forceHighRefreshRate && supportedHighestFps > HIGH_REFRESH_RATE_THRESHOLD_FPS,
                    targetFps = supportedHighestFps.coerceAtMost(TARGET_REFRESH_RATE_FPS),
                )

                val onboardingViewModel: OnboardingViewModel = hiltViewModel()
                val onboardingState by onboardingViewModel.screenState.collectAsStateWithLifecycle()
                if (onboardingState is OnboardingScreenState.Loading) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier =
                            Modifier
                                .fillMaxSize()
                                .background(if (pureBlack) Color.Black else FrostSoulTheme.colors.background),
                    ) {
                        LoadingIndicator(
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(48.dp),
                        )
                    }
                    return@ArchiveTuneTheme
                }

                val onboardingSuccess = onboardingState as? OnboardingScreenState.Success
                if (onboardingSuccess?.uiState?.shouldShowOnboarding == true) {
                    OnboardingRoute(viewModel = onboardingViewModel)
                    return@ArchiveTuneTheme
                }


                BoxWithConstraints(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .background(
                                if (pureBlack) Color.Black else FrostSoulTheme.colors.background,
                            ),
                ) {
                    val focusManager = LocalFocusManager.current
                    val density = LocalDensity.current
                    val windowsInsets = WindowInsets.systemBars
                    val topInset = with(density) { windowsInsets.getTop(density).toDp() }
                    val bottomInset = with(density) { windowsInsets.getBottom(density).toDp() }
                    val bottomInsetDp = WindowInsets.systemBars.asPaddingValues().calculateBottomPadding()

                    val isTvDevice = remember { applicationContext.isTvDevice() }
                    val useRail =
                        isTvDevice ||
                            currentWindowAdaptiveInfo()
                                .windowSizeClass
                                .isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND)

                    val navController = rememberNavController()
                    DisposableEffect(navController) {
                        this@MainActivity.navController = navController
                        onDispose {}
                    }
                    val coroutineScope = rememberCoroutineScope()
                    val homeViewModel: HomeViewModel = hiltViewModel()
                    val networkBannerViewModel: NetworkBannerViewModel = hiltViewModel()
                    val allLocalItems by homeViewModel.allLocalItems.collectAsState()
                    val allYtItems by homeViewModel.allYtItems.collectAsState()
                    val networkBannerState by networkBannerViewModel.bannerState.collectAsStateWithLifecycle()
                    val navBackStackEntry by navController.currentBackStackEntryAsState()
                    val (previousTab) = rememberSaveable { mutableStateOf("home") }
                    val currentRoute = navBackStackEntry?.destination?.route
                    val onlineSearchEncodedQuery =
                        navBackStackEntry
                            ?.takeIf {
                                it.destination.route?.startsWith(OnlineSearchResultRoutePrefix) == true
                            }?.arguments
                            ?.getString(OnlineSearchResultArgument)
                    var onlineSearchSort by rememberSaveable { mutableStateOf(OnlineSearchSort.DEFAULT) }
                    val isYearInMusicScreen = currentRoute?.startsWith("year_in_music") == true

                    val navigationItems =
                        remember(isTvDevice) {
                            if (isTvDevice) Screens.TvMainScreens else Screens.MainScreens
                        }
                    val (savedMiniPlayerAnchor, setSavedMiniPlayerAnchor) =
                        rememberPreference(
                            MiniPlayerLastAnchorKey,
                            defaultValue = COLLAPSED_ANCHOR,
                        )
                    val defaultOpenTab by rememberEnumPreference(DefaultOpenTabKey, NavigationTab.HOME)
                    val pauseSearchHistory by rememberPreference(PauseSearchHistoryKey, defaultValue = false)
                    val tabOpenedFromShortcut =
                        remember {
                            when (intent?.action) {
                                ACTION_LIBRARY -> NavigationTab.LIBRARY
                                ACTION_SEARCH -> NavigationTab.SEARCH
                                else -> null
                            }
                        }
                    val launchMusicRecognitionFromShortcut =
                        remember {
                            intent?.action == ACTION_MUSIC_RECOGNITION
                        }

                    val topLevelScreens =
                        remember(navigationItems) {
                            navigationItems.map(Screens::route) + "settings"
                        }

                    val (query, onQueryChange) =
                        rememberSaveable(stateSaver = TextFieldValue.Saver) {
                            mutableStateOf(TextFieldValue())
                        }

                    var active by rememberSaveable {
                        mutableStateOf(false)
                    }

                    val onActiveChange: (Boolean) -> Unit = { newActive ->
                        active = newActive
                        if (!newActive) {
                            focusManager.clearFocus()
                            if (navigationItems.fastAny { it.route == navBackStackEntry?.destination?.route }) {
                                onQueryChange(TextFieldValue())
                            }
                        }
                    }

                    var searchSource by rememberEnumPreference(SearchSourceKey, SearchSource.ONLINE)

                    val searchBarFocusRequester = remember { FocusRequester() }
                    val tvRailFocusRequester = remember { FocusRequester() }
                    val tvNowPlayingRailFocusRequester = remember { FocusRequester() }
                    val contentAreaFocusRequester = remember { FocusRequester() }

                    LaunchedEffect(onlineSearchEncodedQuery) {
                        onlineSearchSort = OnlineSearchSort.DEFAULT
                    }

                    val openSearch: () -> Unit = {
                        onActiveChange(true)
                        searchBarFocusRequester.requestFocus()
                    }

                    val onSearch: (String) -> Unit = {
                        if (it.isNotEmpty()) {
                            onActiveChange(false)
                            navController.navigate(onlineSearchResultRoute(it))
                            if (!pauseSearchHistory) {
                                database.query {
                                    insert(SearchHistory(query = it))
                                }
                            }
                        }
                    }

                    var openSearchImmediately: Boolean by remember {
                        mutableStateOf(intent?.action == ACTION_SEARCH)
                    }

                    val shouldShowSearchBar =
                        remember(active, navBackStackEntry) {
                            active ||
                                navigationItems.fastAny { it.route == navBackStackEntry?.destination?.route } ||
                                navBackStackEntry?.destination?.route?.startsWith(OnlineSearchResultRoutePrefix) == true
                        }

                    val shouldShowNavigationBar =
                        remember(navBackStackEntry, active) {
                            navBackStackEntry?.destination?.route == null ||
                                navigationItems.fastAny { it.route == navBackStackEntry?.destination?.route } &&
                                !active
                        }

                    val shouldShowHomeShuffleButton =
                        currentRoute in setOf(Screens.Home.route, Screens.Library.route) &&
                            (allLocalItems.isNotEmpty() || allYtItems.isNotEmpty())

                    fun getBottomNavPadding(): Dp =
                        if (shouldShowNavigationBar && !useRail) {
                            NavigationBarHeight
                        } else {
                            0.dp
                        }

                    val floatingBarsBottomPadding = NavigationBarBottomPadding
                    val navVisibleHeight = NavigationBarHeight

                    val bottomNavigationBarHeight by animateDpAsState(
                        targetValue = if (shouldShowNavigationBar && !useRail) navVisibleHeight else 0.dp,
                        animationSpec = if (disableAnimations) snap() else NavigationBarAnimationSpec,
                        label = "",
                    )

                    // Keep the mini-player and bottom navigation on one stable compact contract.
                    // Opening the full player must not expand the bar beneath the center action.
                    val miniPlayerOccupiedHeight = MiniPlayerHeight
                    val playerBottomSheetState =
                        rememberBottomSheetState(
                            dismissedBound = 0.dp,
                            collapsedBound =
                                bottomInset +
                                    (if (shouldShowNavigationBar && !useRail) floatingBarsBottomPadding else 0.dp) +
                                    getBottomNavPadding() +
                                    MiniPlayerBottomSpacing +
                                    miniPlayerOccupiedHeight,
                            expandedBound = maxHeight,
                        )
                    var homeOverflowMenuExpanded by rememberSaveable { mutableStateOf(false) }
                    val showHomeOverflowFab =
                        shouldShowHomeShuffleButton &&
                            (currentRoute == Screens.Home.route || currentRoute == Screens.Library.route) &&
                            !useRail &&
                            !playerBottomSheetState.isExpandedOrExpanding &&
                            (playerBottomSheetState.isDismissed || playerBottomSheetState.isCollapsed)

                    LaunchedEffect(showHomeOverflowFab) {
                        if (!showHomeOverflowFab) {
                            homeOverflowMenuExpanded = false
                        }
                    }

                    val playerBackground by rememberEnumPreference(
                        key = PlayerBackgroundStyleKey,
                        defaultValue = PlayerBackgroundStyle.GLOW_ANIMATED,
                    )
                    val playerDesignStyle by rememberEnumPreference(
                        key = PlayerDesignStyleKey,
                        defaultValue = PlayerDesignStyle.FROSTSOUL,
                    )

                    val aodModeEnabled by remember(playerConnection) {
                        playerConnection?.aodModeEnabled ?: MutableStateFlow(false)
                    }.collectAsStateWithLifecycle()

                    DisposableEffect(playerBottomSheetState, playerConnection) {
                        dismissAodAction = {
                            val connection = playerConnection
                            if (connection?.aodModeEnabled?.value == true) {
                                connection.aodModeEnabled.value = false
                                if (!playerBottomSheetState.isExpandedOrExpanding) {
                                    playerBottomSheetState.expandSoft()
                                }
                            }
                        }
                        onDispose {
                            dismissAodAction = null
                        }
                    }

                    LaunchedEffect(aodModeLaunchRequestCount, playerConnection) {
                        val launchRequestCount = aodModeLaunchRequestCount
                        if (launchRequestCount == 0) return@LaunchedEffect
                        val connection = playerConnection ?: return@LaunchedEffect
                        if (!awaitRestorablePlayback(connection)) return@LaunchedEffect
                        if (!playerBottomSheetState.isExpandedOrExpanding) {
                            playerBottomSheetState.expandSoft()
                        }
                        connection.aodModeEnabled.value = true
                        if (aodModeLaunchRequestCount == launchRequestCount) {
                            aodModeLaunchRequestCount = 0
                        }
                    }

                    LaunchedEffect(aodModeEnabled) {
                        val controller = WindowCompat.getInsetsController(window, window.decorView)
                        if (aodModeEnabled) {
                            playerConnection?.service?.cancelAodLaunchNotification()
                            controller.systemBarsBehavior =
                                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                            controller.hide(WindowInsetsCompat.Type.systemBars())
                            applyAodWindowFlags(true)
                        } else if (!pendingAodModeRequest && pendingAodModeJob?.isActive != true) {
                            controller.show(WindowInsetsCompat.Type.systemBars())
                            controller.systemBarsBehavior =
                                WindowInsetsControllerCompat.BEHAVIOR_DEFAULT
                            applyAodWindowFlags(false)
                        }
                    }

                    LaunchedEffect(useDarkTheme, playerBottomSheetState.isExpanded, playerBackground, aodModeEnabled) {
                        if (aodModeEnabled) return@LaunchedEffect
                        val isDarkStatusBar =
                            if (playerBottomSheetState.isExpanded &&
                                playerBackground != PlayerBackgroundStyle.DEFAULT
                            ) {
                                true
                            } else {
                                useDarkTheme
                            }
                        setSystemBarAppearance(isDarkStatusBar)
                    }

                    val miniPlayerAnchor by remember {
                        derivedStateOf {
                            when {
                                playerBottomSheetState.isExpanded -> EXPANDED_ANCHOR
                                playerBottomSheetState.isDismissed -> DISMISSED_ANCHOR
                                else -> COLLAPSED_ANCHOR
                            }
                        }
                    }

                    var miniPlayerAnchorPersistenceEnabled by remember(playerConnection) {
                        mutableStateOf(false)
                    }

                    LaunchedEffect(miniPlayerAnchor, isYearInMusicScreen, miniPlayerAnchorPersistenceEnabled) {
                        if (!isYearInMusicScreen && miniPlayerAnchorPersistenceEnabled) {
                            setSavedMiniPlayerAnchor(miniPlayerAnchor)
                        }
                    }

                    var yearInMusicSavedPlayerAnchor by rememberSaveable { mutableStateOf(-1) }

                    // Status-bar visibility must not drive player-sheet expansion. Keep this
                    // independent from the main player state so inset changes cannot auto-expand
                    // either player design.
                    val shouldHideStatusBars = isYearInMusicScreen

                    LaunchedEffect(shouldHideStatusBars, aodModeEnabled) {
                        if (aodModeEnabled) return@LaunchedEffect
                        setStatusBarsHidden(shouldHideStatusBars)
                    }

                    LaunchedEffect(isYearInMusicScreen, playerConnection) {
                        val connection = playerConnection ?: return@LaunchedEffect
                        val player = connection.player

                        if (isYearInMusicScreen) {
                            if (yearInMusicSavedPlayerAnchor == -1) {
                                yearInMusicSavedPlayerAnchor =
                                    when {
                                        playerBottomSheetState.isExpanded -> EXPANDED_ANCHOR
                                        playerBottomSheetState.isCollapsed -> COLLAPSED_ANCHOR
                                        playerBottomSheetState.isDismissed -> DISMISSED_ANCHOR
                                        else -> COLLAPSED_ANCHOR
                                    }
                            }

                            if (!playerBottomSheetState.isDismissed) {
                                playerBottomSheetState.dismiss()
                            }
                        } else if (yearInMusicSavedPlayerAnchor != -1) {
                            val anchorToRestore = yearInMusicSavedPlayerAnchor
                            yearInMusicSavedPlayerAnchor = -1

                            if (!awaitRestorablePlayback(connection)) {
                                playerBottomSheetState.dismiss()
                            } else {
                                when (anchorToRestore) {
                                    EXPANDED_ANCHOR -> playerBottomSheetState.expandSoft()
                                    COLLAPSED_ANCHOR -> playerBottomSheetState.collapseSoft()
                                    DISMISSED_ANCHOR -> playerBottomSheetState.collapseSoft()
                                    else -> playerBottomSheetState.collapseSoft()
                                }
                            }
                        }
                    }

                    val playerAwareWindowInsets =
                        remember(
                            useRail,
                            bottomInset,
                            shouldShowNavigationBar,
                            playerBottomSheetState.isDismissed,
                            miniPlayerOccupiedHeight,
                        ) {
                            var bottom = bottomInset.coerceAtLeast(0.dp)
                            if (shouldShowNavigationBar && !useRail) {
                                bottom += (getBottomNavPadding() + floatingBarsBottomPadding).coerceAtLeast(0.dp)
                            }
                            if (!playerBottomSheetState.isDismissed) {
                                bottom += (miniPlayerOccupiedHeight + MiniPlayerBottomSpacing).coerceAtLeast(0.dp)
                            }
                            windowsInsets
                                .only(
                                    (
                                        if (useRail) {
                                            WindowInsetsSides.Right
                                        } else {
                                            WindowInsetsSides.Horizontal
                                        }
                                    ) + WindowInsetsSides.Top,
                                ).add(WindowInsets(top = AppBarHeight.coerceAtLeast(0.dp), bottom = bottom.coerceAtLeast(0.dp)))
                        }

                    val homeScrollBehavior =
                        appBarScrollBehavior(
                            canScroll = {
                                navBackStackEntry?.destination?.route?.startsWith(OnlineSearchResultRoutePrefix) == false &&
                                    navBackStackEntry?.destination?.route != Screens.Library.route &&
                                    (playerBottomSheetState.isCollapsed || playerBottomSheetState.isDismissed)
                            },
                        )
                    val searchScrollBehavior =
                        appBarScrollBehavior(
                            canScroll = {
                                navBackStackEntry?.destination?.route?.startsWith(OnlineSearchResultRoutePrefix) == false &&
                                    navBackStackEntry?.destination?.route != Screens.Library.route &&
                                    (playerBottomSheetState.isCollapsed || playerBottomSheetState.isDismissed)
                            },
                        )
                    val topAppBarScrollBehavior =
                        appBarScrollBehavior(
                            canScroll = {
                                navBackStackEntry?.destination?.route?.startsWith(OnlineSearchResultRoutePrefix) == false &&
                                    navBackStackEntry?.destination?.route != Screens.Library.route &&
                                    (playerBottomSheetState.isCollapsed || playerBottomSheetState.isDismissed)
                            },
                        )

                    val handlePrimaryNavigationClick: (Screens, Boolean) -> Unit = { screen, isSelected ->
                        if (!playerBottomSheetState.isCollapsed && !playerBottomSheetState.isDismissed) {
                            playerBottomSheetState.collapseSoft()
                        }
                        if (isSelected) {
                            if (screen == Screens.Search) {
                                openSearch()
                                coroutineScope.launch { searchScrollBehavior.state.resetHeightOffset() }
                            } else {
                                navController.currentBackStackEntry?.savedStateHandle?.set("scrollToTop", true)
                                when (screen) {
                                    Screens.Home -> {
                                        coroutineScope.launch { homeScrollBehavior.state.resetHeightOffset() }
                                    }

                                    else -> {}
                                }
                            }
                        } else if (screen == Screens.Search) {
                            // Search is a front-layer portal, not a separate middle destination.
                            openSearch()
                        } else {
                            if (navController.currentDestination?.route != screen.route) {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.startDestinationId) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        }
                    }

                    LaunchedEffect(currentRoute) {
                        when (currentRoute) {
                            Screens.Home.route -> {
                                homeScrollBehavior.state.resetHeightOffset()
                            }

                            Screens.Search.route -> {
                                searchScrollBehavior.state.resetHeightOffset()
                            }

                            else -> {}
                        }
                    }

                    var previousRoute by rememberSaveable { mutableStateOf<String?>(null) }

                    LaunchedEffect(navBackStackEntry) {
                        val currentRoute = navBackStackEntry?.destination?.route

                        val isEnteringSubScreen =
                            currentRoute != null &&
                                currentRoute !in topLevelScreens &&
                                currentRoute.startsWith(OnlineSearchResultRoutePrefix) != true
                        if (isEnteringSubScreen) {
                            topAppBarScrollBehavior.state.heightOffset = 0f
                            topAppBarScrollBehavior.state.contentOffset = 0f
                        }

                        previousRoute = currentRoute

                        if ((
                                currentRoute?.startsWith("artist/") == true ||
                                    currentRoute?.startsWith("album/") == true
                            ) &&
                            playerBottomSheetState.isExpanded
                        ) {
                            playerBottomSheetState.collapseSoft()
                        }

                        if (navBackStackEntry?.destination?.route?.startsWith(OnlineSearchResultRoutePrefix) == true) {
                            val searchQuery =
                                decodeOnlineSearchQuery(
                                    navBackStackEntry
                                        ?.arguments
                                        ?.getString(OnlineSearchResultArgument)
                                        .orEmpty(),
                                )
                            onQueryChange(
                                TextFieldValue(
                                    searchQuery,
                                    TextRange(searchQuery.length),
                                ),
                            )
                        } else if (navigationItems.fastAny { it.route == navBackStackEntry?.destination?.route } ||
                            navBackStackEntry?.destination?.route in topLevelScreens
                        ) {
                            onQueryChange(TextFieldValue())
                        }
                    }
                    LaunchedEffect(active) {
                        if (active) {
                            when (currentRoute) {
                                Screens.Home.route -> {
                                    homeScrollBehavior.state.resetHeightOffset()
                                }

                                Screens.Search.route -> {
                                    searchScrollBehavior.state.resetHeightOffset()
                                }

                                else -> {}
                            }
                            searchBarFocusRequester.requestFocus()
                        }
                    }

                    LaunchedEffect(isTvDevice, useRail, active, currentRoute, shouldShowNavigationBar) {
                        if (!isTvDevice || active) return@LaunchedEffect
                        delay(100)
                        if (useRail && shouldShowNavigationBar && currentRoute in topLevelScreens) {
                            runCatching { tvRailFocusRequester.requestFocus() }
                        } else if (currentRoute != null && currentRoute !in topLevelScreens) {
                            runCatching { contentAreaFocusRequester.requestFocus() }
                        }
                    }

                    var restoredMiniPlayerAnchor by remember(playerConnection) { mutableStateOf(false) }

                    LaunchedEffect(playerConnection, savedMiniPlayerAnchor, isYearInMusicScreen) {
                        if (restoredMiniPlayerAnchor) return@LaunchedEffect
                        val connection = playerConnection ?: return@LaunchedEffect
                        connection.queueRestoreCompleted.first { it }
                        if (!awaitRestorablePlayback(connection)) {
                            if (!playerBottomSheetState.isDismissed) {
                                playerBottomSheetState.dismiss()
                            }
                        } else {
                            if (!isYearInMusicScreen) {
                                when (savedMiniPlayerAnchor) {
                                    EXPANDED_ANCHOR -> playerBottomSheetState.expandSoft()
                                    COLLAPSED_ANCHOR -> playerBottomSheetState.collapseSoft()
                                    DISMISSED_ANCHOR -> playerBottomSheetState.collapseSoft()
                                    else -> playerBottomSheetState.collapseSoft()
                                }
                            }
                        }
                        restoredMiniPlayerAnchor = true
                        miniPlayerAnchorPersistenceEnabled = true
                    }

                    val currentPlayerBottomSheetState = rememberUpdatedState(playerBottomSheetState)
                    val currentIsYearInMusicScreen = rememberUpdatedState(isYearInMusicScreen)

                    DisposableEffect(playerConnection) {
                        val player =
                            playerConnection?.player ?: return@DisposableEffect onDispose { }
                        val listener =
                            object : Player.Listener {
                                private fun collapseDismissedMiniPlayerForActivePlayback() {
                                    if (
                                        player.mediaItemCount > 0 &&
                                        player.currentMediaItem != null &&
                                        player.playWhenReady &&
                                        player.playbackState != Player.STATE_IDLE &&
                                        player.playbackState != Player.STATE_ENDED &&
                                        currentPlayerBottomSheetState.value.isDismissed &&
                                        !currentIsYearInMusicScreen.value
                                    ) {
                                        currentPlayerBottomSheetState.value.collapseSoft()
                                    }
                                }

                                override fun onMediaItemTransition(
                                    mediaItem: MediaItem?,
                                    reason: Int,
                                ) {
                                    collapseDismissedMiniPlayerForActivePlayback()
                                }

                                override fun onTimelineChanged(
                                    timeline: Timeline,
                                    reason: Int,
                                ) {
                                    collapseDismissedMiniPlayerForActivePlayback()
                                }

                                override fun onPlaybackStateChanged(playbackState: Int) {
                                    collapseDismissedMiniPlayerForActivePlayback()
                                }

                                override fun onPlayWhenReadyChanged(
                                    playWhenReady: Boolean,
                                    reason: Int,
                                ) {
                                    collapseDismissedMiniPlayerForActivePlayback()
                                }
                            }
                        player.addListener(listener)
                        onDispose {
                            player.removeListener(listener)
                        }
                    }

                    var shouldShowTopBar by rememberSaveable { mutableStateOf(false) }

                    LaunchedEffect(navBackStackEntry) {
                        shouldShowTopBar =
                            !active && navBackStackEntry?.destination?.route in topLevelScreens &&
                            navBackStackEntry?.destination?.route != "settings"
                    }

                    var sharedSong: SongItem? by remember {
                        mutableStateOf(null)
                    }

                    LaunchedEffect(Unit) {
                        if (pendingIntent != null) {
                            handleIntent(pendingIntent, navController)
                            pendingIntent = null
                        } else {
                            handleIntent(intent, navController)
                        }
                    }

                    var showStarDialog by remember { mutableStateOf(false) }

                    LaunchedEffect(Unit) {
                        kotlinx.coroutines.delay(3000)

                        withContext(Dispatchers.IO) {
                            val current = dataStore[LaunchCountKey] ?: 0
                            val newCount = current + 1
                            dataStore.edit { prefs ->
                                prefs[LaunchCountKey] = newCount
                            }
                        }

                        val shouldShow =
                            withContext(Dispatchers.IO) {
                                val hasPressed = dataStore[HasPressedStarKey] ?: false
                                val remindAfter = dataStore[RemindAfterKey] ?: 3
                                !hasPressed && (dataStore[LaunchCountKey] ?: 0) >= remindAfter
                            }

                        if (shouldShow) {
                            var waited = 0L
                            val waitStep = 500L
                            val maxWait = 30_000L
                            while (bottomSheetPageState.isVisible && waited < maxWait) {
                                delay(waitStep)
                                waited += waitStep
                            }
                            showStarDialog = true
                        }
                    }

                    if (showStarDialog) {
                        StarDialog(
                            onDismissRequest = { showStarDialog = false },
                            onSupport = {
                                coroutineScope.launch {
                                    try {
                                        withContext(Dispatchers.IO) {
                                            dataStore.edit { prefs ->
                                                prefs[HasPressedStarKey] = true
                                                prefs[RemindAfterKey] = Int.MAX_VALUE
                                            }
                                        }
                                    } catch (e: Exception) {
                                        reportException(e)
                                    } finally {
                                        showStarDialog = false
                                    }
                                }
                            },
                            onLater = {
                                coroutineScope.launch {
                                    try {
                                        val launch = withContext(Dispatchers.IO) { dataStore[LaunchCountKey] ?: 0 }
                                        withContext(Dispatchers.IO) {
                                            dataStore.edit { prefs ->
                                                prefs[RemindAfterKey] = launch + 20
                                            }
                                        }
                                    } catch (e: Exception) {
                                        reportException(e)
                                    } finally {
                                        showStarDialog = false
                                    }
                                }
                            },
                        )
                    }

                    val currentTitleRes =
                        remember(navBackStackEntry) {
                            when (navBackStackEntry?.destination?.route) {
                                Screens.Home.route -> R.string.home
                                Screens.Search.route -> R.string.search
                                Screens.Library.route -> R.string.filter_library
                                else -> null
                            }
                        }
                    val haptic = LocalHapticFeedback.current
                    val (enableHapticFeedback) = rememberPreference(EnableHapticFeedbackKey, true)
                    val customHaptic =
                        remember(haptic, enableHapticFeedback) {
                            object : HapticFeedback {
                                override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) {
                                    if (enableHapticFeedback) {
                                        haptic.performHapticFeedback(hapticFeedbackType)
                                    }
                                }
                            }
                        }

                    val tvFocusedArtworkUrl = remember { mutableStateOf<String?>(null) }
                    val tvMediaMetadata =
                        if (isTvDevice) {
                            playerConnection?.mediaMetadata?.collectAsStateWithLifecycle()?.value
                        } else {
                            null
                        }
                    val tvBackdropUrl = tvFocusedArtworkUrl.value ?: tvMediaMetadata?.thumbnailUrl
                    val tvAccent =
                        if (isTvDevice) {
                            rememberTvAccentColor(tvBackdropUrl)
                        } else {
                            MaterialTheme.colorScheme.primary
                        }

                    CompositionLocalProvider(
                        LocalHapticFeedback provides customHaptic,
                        LocalAnimationsDisabled provides disableAnimations,
                        LocalDatabase provides database,
                        LocalContentColor provides if (pureBlack) Color.White else contentColorFor(MaterialTheme.colorScheme.surface),
                        LocalPlayerConnection provides playerConnection,
                        LocalPlayerAwareWindowInsets provides playerAwareWindowInsets,
                        LocalDownloadUtil provides downloadUtil,
                        LocalShimmerTheme provides ShimmerTheme,
                        LocalSyncUtils provides syncUtils,
                        dev.vxs.frostsoulx.ui.component.LocalBottomSheetPageState provides bottomSheetPageState,
                        dev.vxs.frostsoulx.ui.component.LocalMenuState provides menuState,
                        LocalTvFocusedArtworkUrl provides if (isTvDevice) tvFocusedArtworkUrl else null,
                    ) {
                        var showTvNowPlaying by rememberSaveable { mutableStateOf(false) }
                        var wasTvNowPlayingVisible by remember { mutableStateOf(false) }
                        val isTvNowPlayingVisible = isTvDevice && (showTvNowPlaying || playerBottomSheetState.isExpanded) && playerConnection != null
                        LaunchedEffect(isTvDevice, playerBottomSheetState.isExpandedOrExpanding) {
                            if (isTvDevice && playerBottomSheetState.isExpandedOrExpanding) {
                                showTvNowPlaying = true
                            }
                        }
                        LaunchedEffect(isTvDevice, playerConnection) {
                            if (!isTvDevice) return@LaunchedEffect
                            playerConnection?.tvPlayOpenEvents?.collect {
                                showTvNowPlaying = true
                            }
                        }
                        LaunchedEffect(isTvNowPlayingVisible) {
                            if (wasTvNowPlayingVisible && !isTvNowPlayingVisible) {
                                delay(90)
                                val restored = runCatching {
                                    tvNowPlayingRailFocusRequester.requestFocus()
                                }.isSuccess
                                if (!restored) {
                                    val railFocused = runCatching { tvRailFocusRequester.requestFocus() }.isSuccess
                                    if (!railFocused) {
                                        runCatching { contentAreaFocusRequester.requestFocus() }
                                    }
                                }
                            }
                            wasTvNowPlayingVisible = isTvNowPlayingVisible
                        }
                        if (isTvDevice) {
                            TvBlurredBackdrop(
                                artworkUrl = tvBackdropUrl,
                                darkScrimAlpha = 0.66f,
                            )
                        }
                        Row {
                            AnimatedVisibility(
                                visible = useRail && shouldShowNavigationBar,
                                enter = fadeIn(animationSpec = tween(durationMillis = if (disableAnimations) 0 else 150)),
                                exit = fadeOut(animationSpec = tween(durationMillis = if (disableAnimations) 0 else 100)),
                            ) {
                                if (isTvDevice) {
                                    TvNavigationRail(
                                        items = navigationItems,
                                        selectedItemRoute =
                                            if (active) {
                                                Screens.Search.route
                                            } else {
                                                currentRoute
                                            },
                                        modifier = Modifier.focusProperties { canFocus = !isTvNowPlayingVisible },
                                        firstItemFocusRequester = tvRailFocusRequester,
                                        nowPlayingFocusRequester = tvNowPlayingRailFocusRequester,
                                        contentFocusRequester =
                                            if (active ||
                                                navBackStackEntry?.destination?.route?.startsWith(OnlineSearchResultRoutePrefix) == true
                                            ) {
                                                searchBarFocusRequester
                                            } else {
                                                contentAreaFocusRequester
                                            },
                                        showNowPlayingButton = tvMediaMetadata != null,
                                        nowPlayingSelected = showTvNowPlaying || playerBottomSheetState.isExpanded,
                                        accentColor = tvAccent,
                                        onOpenNowPlaying = {
                                            showTvNowPlaying = true
                                        },
                                        onItemClick = { screen ->
                                            val wasPlayerActive = showTvNowPlaying || playerBottomSheetState.isExpanded
                                            if (wasPlayerActive) {
                                                showTvNowPlaying = false
                                                playerBottomSheetState.collapse(if (disableAnimations) snap() else spring())
                                            }
                                            val isSelected =
                                                navBackStackEntry?.destination?.hierarchy?.any { it.route == screen.route } == true
                                            if (wasPlayerActive && isSelected) {
                                                return@TvNavigationRail
                                            }
                                            handlePrimaryNavigationClick(screen, isSelected)
                                        },
                                    )
                                } else {
                                    NavigationRail(
                                        containerColor = if (pureBlack) Color.Black else MaterialTheme.colorScheme.surfaceContainer,
                                        contentColor = if (pureBlack) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                        header = { Spacer(Modifier.height(24.dp)) },
                                    ) {
                                        navigationItems.fastForEach { screen ->
                                            val isSelected =
                                                navBackStackEntry?.destination?.hierarchy?.any { it.route == screen.route } == true

                                            NavigationRailItem(
                                                selected = isSelected,
                                                icon = {
                                                    Icon(
                                                        painter =
                                                            painterResource(
                                                                id = if (isSelected) screen.iconIdActive else screen.iconIdInactive,
                                                            ),
                                                        contentDescription = null,
                                                    )
                                                },
                                                label = {
                                                    Text(
                                                        text = stringResource(screen.titleId),
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                    )
                                                },
                                                onClick = {
                                                    val wasPlayerActive = playerBottomSheetState.isExpanded

                                                    if (wasPlayerActive) {
                                                        playerBottomSheetState.collapse(if (disableAnimations) snap() else spring())
                                                    }

                                                    if (wasPlayerActive && isSelected) return@NavigationRailItem
                                                    handlePrimaryNavigationClick(screen, isSelected)
                                                },
                                            )
                                        }
                                    }
                                }
                            }

                            Scaffold(
                                topBar = {
                                    // Home and Library share the same safe-inset brand/action row.
                                    if (shouldShowTopBar) {
                                        val shouldUseFloatingTopBar =
                                            remember(navBackStackEntry) {
                                                navBackStackEntry?.destination?.route == Screens.Home.route ||
                                                    navBackStackEntry?.destination?.route == Screens.Search.route ||
                                                    navBackStackEntry?.destination?.route == Screens.Library.route
                                            }
                                        val shouldShowBlurBackground =
                                            remember(navBackStackEntry) {
                                                shouldUseFloatingTopBar
                                            }

                                        val surfaceColor = MaterialTheme.colorScheme.surface
                                        val currentScrollBehavior =
                                            when (navBackStackEntry?.destination?.route) {
                                                Screens.Home.route -> homeScrollBehavior

                                                Screens.Search.route -> searchScrollBehavior

                                                // Library hits else but is offset 0 (self-contained);
                                                // sub-screens use the shared shell behavior.
                                                else -> topAppBarScrollBehavior
                                            }
                                        val isLibraryRoute = navBackStackEntry?.destination?.route == Screens.Library.route
                                        val isTopBarScrolled = currentScrollBehavior.state.heightOffset < -1f

                                        // Rigid slide (Step 3): the header translates as a block via
                                        // Modifier.offset while the M3 TopAppBar itself gets
                                        // scrollBehavior = null (below), so it never collapses or
                                        // double-renders. The floating behavior only listens to
                                        // scroll (non-consuming) and updates heightOffset.
                                        //
                                        // heightOffsetLimit must be set from the measured header
                                        // height. The header Box is a single shared shell composable
                                        // whose size is identical for Home/Search, so onSizeChanged
                                        // fires only once (size doesn't change on tab switch).
                                        // Therefore: measure once here, then apply the limit to the
                                        // CURRENT route's state via LaunchedEffect so every route gets
                                        // its limit on entry (not just the first-measured one).
                                        var headerHeightPx by remember { mutableStateOf(0) }
                                        LaunchedEffect(currentScrollBehavior, headerHeightPx) {
                                            if (headerHeightPx > 0 && !isLibraryRoute) {
                                                val limit = -headerHeightPx.toFloat()
                                                val state = currentScrollBehavior.state
                                                if (state.heightOffsetLimit != limit) {
                                                    state.heightOffsetLimit = limit
                                                    state.heightOffset = state.heightOffset.coerceIn(limit, 0f)
                                                }
                                            }
                                        }

                                        Box(
                                            modifier =
                                                Modifier
                                                    .onSizeChanged { size ->
                                                        if (size.height > 0) headerHeightPx = size.height
                                                    }.offset {
                                                        IntOffset(
                                                            x = 0,
                                                            y =
                                                                if (isLibraryRoute) {
                                                                    0
                                                                } else {
                                                                    currentScrollBehavior.state.heightOffset
                                                                        .roundToInt()
                                                                },
                                                        )
                                                    },
                                        ) {
                                            // Gradient shadow background. It lives inside the
                                            // translating Box (which moves by the full heightOffset,
                                            // so the TopAppBar fully hides), but a counter-offset
                                            // clamps the gradient's net translation to [-appBarHeight, 0]
                                            // so it parks with its top band over the status bar instead
                                            // of sliding fully off â€” a legibility scrim once the header
                                            // is hidden.
                                            if (shouldShowBlurBackground) {
                                                val appBarHeightPx = with(LocalDensity.current) { AppBarHeight.toPx() }
                                                Box(
                                                    modifier =
                                                        Modifier
                                                            .offset {
                                                                if (isLibraryRoute) {
                                                                    // Library owns its scroll; the shell gradient
                                                                    // stays static (mirrors the header Box above and
                                                                    // matches upstream, which ships a static Library
                                                                    // gradient). Keeping it rendered avoids the
                                                                    // Libraryâ†’Home predictive-back scrim pop.
                                                                    IntOffset(x = 0, y = 0)
                                                                } else {
                                                                    val raw = currentScrollBehavior.state.heightOffset
                                                                    val clamped = raw.coerceAtLeast(-appBarHeightPx)
                                                                    IntOffset(x = 0, y = (clamped - raw).roundToInt())
                                                                }
                                                            }.fillMaxWidth()
                                                            .height(
                                                                AppBarHeight +
                                                                    with(LocalDensity.current) {
                                                                        WindowInsets.systemBars.getTop(LocalDensity.current).toDp()
                                                                    },
                                                            ).background(
                                                                Brush.verticalGradient(
                                                                    colors =
                                                                        listOf(
                                                                            surfaceColor.copy(alpha = 0.95f),
                                                                            surfaceColor.copy(alpha = 0.85f),
                                                                            surfaceColor.copy(alpha = 0.6f),
                                                                            Color.Transparent,
                                                                        ),
                                                                ),
                                                            ),
                                                )
                                            }

                                            TopAppBar(
                                                modifier =
                                                    Modifier.shadow(
                                                        elevation = if (isTopBarScrolled) 7.dp else 0.dp,
                                                        shape = RoundedCornerShape(0.dp),
                                                        clip = false,
                                                        spotColor = Color.Black.copy(alpha = 0.28f),
                                                        ambientColor = Color.Black.copy(alpha = 0.12f),
                                                    ),
                                                windowInsets =
                                                    WindowInsets.safeDrawing.only(
                                                        (
                                                            if (useRail) {
                                                                WindowInsetsSides.Right
                                                            } else {
                                                                WindowInsetsSides.Horizontal
                                                            }
                                                        ) + WindowInsetsSides.Top,
                                                    ),
                                                title = {
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        // app icon
                                                        Image(
                                                            painter = painterResource(R.mipmap.ic_launcher_foreground),
                                                            contentDescription = null,
                                                            contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                                                            modifier =
                                                                Modifier
                                                                    .size(35.dp)
                                                                    .clip(CircleShape)
                                                                    .padding(end = 3.dp),
                                                        )
                                                        val appName = stringResource(R.string.app_name)
                                                        val (brandNamePrefix, brandNameX) = remember(appName) {
                                                            if (appName.endsWith("x", ignoreCase = true)) {
                                                                val prefix = if (appName.equals("frostsoulx", ignoreCase = true)) "FrostSoul" else appName.dropLast(1)
                                                                val suffix = if (appName.last().isLowerCase()) "x" else "X"
                                                                prefix to suffix
                                                            } else {
                                                                appName to ""
                                                            }
                                                        }
                                                        Row(
                                                            verticalAlignment = Alignment.CenterVertically,
                                                        ) {
                                                            Text(
                                                                text = brandNamePrefix,
                                                                style = MaterialTheme.typography.titleLarge.copy(
                                                                    fontWeight = FontWeight.Bold,
                                                                    color = MaterialTheme.colorScheme.onSurface,
                                                                ),
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis,
                                                            )
                                                            if (brandNameX.isNotEmpty()) {
                                                                val brandXColor = rememberFrostSoulDynamicAccent()
                                                                Text(
                                                                    text = brandNameX,
                                                                    style = MaterialTheme.typography.titleLarge.copy(
                                                                        fontWeight = FontWeight.Black,
                                                                        fontSize = 25.sp,
                                                                        letterSpacing = 0.5.sp,
                                                                        color = brandXColor,
                                                                    ),
                                                                    modifier = Modifier
                                                                        .padding(start = 1.dp)
                                                                        .graphicsLayer {
                                                                            rotationZ = 3.5f
                                                                        },
                                                                    maxLines = 1,
                                                                )
                                                            }
                                                        }
                                                    }
                                                },
                                                actions = {
                                                    TranslucentTopAppBarIconButton(
                                                        onClick = { navController.navigate("history") },
                                                    ) {
                                                        Icon(
                                                            painter = painterResource(R.drawable.history),
                                                            contentDescription = stringResource(R.string.history),
                                                        )
                                                    }
                                                    TranslucentTopAppBarIconButton(
                                                        onClick = { navController.navigate("new_release") },
                                                    ) {
                                                        Icon(
                                                            painter = painterResource(R.drawable.new_release),
                                                            contentDescription = stringResource(R.string.new_release_albums),
                                                        )
                                                    }
                                                    TranslucentTopAppBarIconButton(
                                                        onClick = { navController.navigate("settings") },
                                                    ) {
                                                        BadgedBox(badge = {
                                                            if (
                                                                BuildConfig.UPDATER_AVAILABLE &&
                                                                latestUpdateChannel == updateChannel &&
                                                                Updater.isUpdateAvailable(latestVersionName, BuildConfig.VERSION_NAME)
                                                            ) {
                                                                Badge()
                                                            }
                                                        }) {
                                                            Icon(
                                                                painter = painterResource(R.drawable.settings),
                                                                contentDescription = stringResource(R.string.settings),
                                                                modifier = Modifier.size(24.dp),
                                                            )
                                                        }
                                                    }
                                                },
                                                scrollBehavior =
                                                    if (navBackStackEntry?.destination?.route == Screens.Library.route ||
                                                        shouldUseFloatingTopBar
                                                    ) {
                                                        // Library is fixed, and floating routes
                                                        // (Home/Search) now slide rigidly via the
                                                        // outer Box.offset â€” passing a behavior here
                                                        // would make M3 collapse/co-render and
                                                        // double-move the header. Only non-floating
                                                        // sub-screens use M3's collapse behavior.
                                                        null
                                                    } else {
                                                        topAppBarScrollBehavior
                                                    },
                                                colors =
                                                    TopAppBarDefaults.topAppBarColors(
                                                        containerColor =
                                                            if (shouldUseFloatingTopBar) {
                                                                Color.Transparent
                                                            } else if (pureBlack) {
                                                                Color.Black
                                                            } else {
                                                                MaterialTheme.colorScheme.surface
                                                            },
                                                        scrolledContainerColor =
                                                            if (shouldUseFloatingTopBar) {
                                                                Color.Transparent
                                                            } else if (pureBlack) {
                                                                Color.Black
                                                            } else {
                                                                MaterialTheme.colorScheme.surface
                                                            },
                                                        titleContentColor = MaterialTheme.colorScheme.onSurface,
                                                        actionIconContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        navigationIconContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    ),
                                            )
                                        }
                                    }

                                    var searchOverlayOpen by rememberSaveable { mutableStateOf(false) }
                                    LaunchedEffect(active) {
                                        if (active) {
                                            searchOverlayOpen = true
                                        }
                                    }

                                    val isOnlineSearchResultRoute =
                                        navBackStackEntry?.destination?.route?.startsWith(OnlineSearchResultRoutePrefix) == true
                                    val isSearchUiVisible =
                                        active || isOnlineSearchResultRoute || searchOverlayOpen

                                    AnimatedVisibility(
                                        visible = isSearchUiVisible,
                                        enter = fadeIn(
                                            animationSpec =
                                                if (disableAnimations) snap()
                                                else spring(dampingRatio = 0.88f, stiffness = Spring.StiffnessMediumLow),
                                        ),
                                        exit = fadeOut(
                                            animationSpec =
                                                if (disableAnimations) snap()
                                                else tween(durationMillis = 150, easing = FastOutLinearInEasing),
                                        ),
                                    ) {
                                        TopSearch(
                                            query = query,
                                            onQueryChange = onQueryChange,
                                            onSearch = onSearch,
                                            active = active,
                                            onActiveChange = onActiveChange,
                                            onCloseFinished = {
                                                searchOverlayOpen = false
                                            },
                                            placeholder = {
                                                Text(
                                                    text =
                                                        stringResource(
                                                            when (searchSource) {
                                                                SearchSource.LOCAL -> R.string.search_library
                                                                SearchSource.ONLINE -> R.string.search_yt_music
                                                            },
                                                        ),
                                                )
                                            },
                                            leadingIcon = {
                                                IconButton(
                                                    onClick = {
                                                        when {
                                                            active -> {
                                                                onActiveChange(false)
                                                            }

                                                            !navigationItems.fastAny {
                                                                it.route == navBackStackEntry?.destination?.route
                                                            } -> {
                                                                navController.navigateUp()
                                                            }

                                                            else -> {
                                                                onActiveChange(true)
                                                            }
                                                        }
                                                    },
                                                    onLongClick = {
                                                        when {
                                                            active -> {}

                                                            !navigationItems.fastAny {
                                                                it.route == navBackStackEntry?.destination?.route
                                                            } -> {
                                                                navController.backToMain()
                                                            }

                                                            else -> {}
                                                        }
                                                    },
                                                ) {
                                                    Icon(
                                                        painterResource(
                                                            if (active ||
                                                                !navigationItems.fastAny {
                                                                    it.route == navBackStackEntry?.destination?.route
                                                                }
                                                            ) {
                                                                R.drawable.arrow_back
                                                            } else {
                                                                R.drawable.search
                                                            },
                                                        ),
                                                        contentDescription = null,
                                                    )
                                                }
                                            },
                                            trailingIcon = {
                                                Row {
                                                    if (active) {
                                                        if (query.text.isNotEmpty()) {
                                                            IconButton(
                                                                onClick = {
                                                                    onQueryChange(
                                                                        TextFieldValue(
                                                                            "",
                                                                        ),
                                                                    )
                                                                },
                                                            ) {
                                                                Icon(
                                                                    painter = painterResource(R.drawable.close),
                                                                    contentDescription = null,
                                                                )
                                                            }
                                                        }
                                                        IconButton(
                                                            onClick = {
                                                                searchSource =
                                                                    if (searchSource ==
                                                                        SearchSource.ONLINE
                                                                    ) {
                                                                        SearchSource.LOCAL
                                                                    } else {
                                                                        SearchSource.ONLINE
                                                                    }
                                                            },
                                                        ) {
                                                            Icon(
                                                                painter =
                                                                    painterResource(
                                                                        when (searchSource) {
                                                                            SearchSource.LOCAL -> R.drawable.library_music
                                                                            SearchSource.ONLINE -> R.drawable.language
                                                                        },
                                                                    ),
                                                                contentDescription = null,
                                                            )
                                                        }
                                                    } else if (currentRoute?.startsWith(OnlineSearchResultRoutePrefix) == true) {
                                                        OnlineSearchSortMenu(
                                                            selectedSort = onlineSearchSort,
                                                            onSortSelected = { onlineSearchSort = it },
                                                        )
                                                    }
                                                }
                                            },
                                            modifier =
                                                Modifier
                                                    .focusRequester(searchBarFocusRequester)
                                                    .then(
                                                        if (isTvDevice) {
                                                            Modifier.focusProperties { canFocus = !isTvNowPlayingVisible }
                                                        } else {
                                                            Modifier
                                                        },
                                                    )
                                                    .let { with(this@BoxWithConstraints) { it.align(Alignment.TopCenter) } },
                                            focusRequester = searchBarFocusRequester,
                                            leftFocusRequester = tvRailFocusRequester,
                                            downFocusRequester = contentAreaFocusRequester,
                                            colors =
                                                if (pureBlack && active) {
                                                    SearchBarDefaults.colors(
                                                        containerColor = SearchTheme.SearchBarBackground,
                                                        dividerColor = Color.White.copy(alpha = 0.10f),
                                                        inputFieldColors =
                                                            TextFieldDefaults.colors(
                                                                focusedTextColor = Color.White,
                                                                unfocusedTextColor = Color.Gray,
                                                                focusedContainerColor = Color.Transparent,
                                                                unfocusedContainerColor = Color.Transparent,
                                                                cursorColor = Color.White,
                                                                focusedIndicatorColor = Color.Transparent,
                                                                unfocusedIndicatorColor = Color.Transparent,
                                                            ),
                                                    )
                                                } else {
                                                    SearchBarDefaults.colors(
                                                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                                    )
                                                },
                                        ) {
                                            Crossfade(
                                                targetState = searchSource,
                                                animationSpec = tween(durationMillis = if (disableAnimations) 0 else 300),
                                                label = "",
                                                modifier =
                                                    Modifier
                                                        .fillMaxSize()
                                                        .padding(
                                                            bottom = if (!playerBottomSheetState.isDismissed) MiniPlayerHeight else 0.dp,
                                                        ).navigationBarsPadding(),
                                            ) { searchSource ->
                                                when (searchSource) {
                                                    SearchSource.LOCAL -> {
                                                        LocalSearchScreen(
                                                            query = query.text,
                                                            navController = navController,
                                                            onDismiss = { onActiveChange(false) },
                                                            pureBlack = pureBlack,
                                                        )
                                                    }

                                                    SearchSource.ONLINE -> {
                                                        OnlineSearchScreen(
                                                            query = query.text,
                                                            onQueryChange = onQueryChange,
                                                            navController = navController,
                                                            onSearch = {
                                                                navController.navigate(onlineSearchResultRoute(it))
                                                                if (!pauseSearchHistory) {
                                                                    database.query {
                                                                        insert(SearchHistory(query = it))
                                                                    }
                                                                }
                                                            },
                                                            onDismiss = { onActiveChange(false) },
                                                            pureBlack = pureBlack,
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                },
                                bottomBar = {
                                    Box {
                                        // Keep the floating navigation geometry fixed. The mini-player
                                        // must not reflow or expand the pill when it opens.
                                        val areBottomBarsPaired = false

                                        if (useRail) return@Box

                                        val navSlideDistance =
                                            bottomInset + floatingBarsBottomPadding + navVisibleHeight

                                        Box(
                                            modifier =
                                                Modifier
                                                    .align(Alignment.BottomCenter)
                                                    .height(navSlideDistance)
                                                    .offset {
                                                        if (bottomNavigationBarHeight == 0.dp) {
                                                            IntOffset(
                                                                x = 0,
                                                                y = navSlideDistance.roundToPx(),
                                                            )
                                                        } else {
                                                            val slideOffset =
                                                                navSlideDistance *
                                                                    playerBottomSheetState.progress.coerceIn(
                                                                        0f,
                                                                        1f,
                                                                    )
                                                            val hideOffset =
                                                                navSlideDistance *
                                                                    (
                                                                        1 -
                                                                            bottomNavigationBarHeight.coerceAtMost(navVisibleHeight) /
                                                                            navVisibleHeight
                                                                    )
                                                            IntOffset(
                                                                x = 0,
                                                                y = (slideOffset + hideOffset).roundToPx(),
                                                            )
                                                        }
                                                    }
                                                    .zIndex(10f),
                                        ) {
                                            val navBlurFallbackColor =
                                                (if (pureBlack) Color.Black else MaterialTheme.colorScheme.background).copy(alpha = 0.62f)
                                            val navBlurInput = remember(frostSoulHazeState) { HazeInput.Sources(frostSoulHazeState) }
                                            val navBlurStyle = remember(navBlurFallbackColor) {
                                                HazeBlurStyle {
                                                    blurRadius(26.dp)
                                                    noiseFactor(0f)
                                                    backgroundColor(Color.Transparent)
                                                    fallbackColorEffect(HazeColorEffect.tint(navBlurFallbackColor))
                                                }
                                            }
                                            // Full-width progressive blur beneath the floating nav bar so scrolling
                                            // Home/Library content glides smoothly under the navigation chrome.
                                            Box(
                                                modifier =
                                                    Modifier
                                                        .align(Alignment.BottomCenter)
                                                        .fillMaxWidth()
                                                        .height(navSlideDistance)
                                                        .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                                                        .drawWithContent {
                                                            drawContent()
                                                            drawRect(
                                                                brush = Brush.verticalGradient(
                                                                    0.0f to Color.Transparent,
                                                                    0.28f to Color.Black,
                                                                    1.0f to Color.Black,
                                                                ),
                                                                blendMode = BlendMode.DstIn,
                                                            )
                                                        }
                                                        .then(
                                                            if (isTvDevice) {
                                                                Modifier
                                                            } else {
                                                                Modifier.hazeBlur(
                                                                    input = navBlurInput,
                                                                    style = navBlurStyle,
                                                                )
                                                            },
                                                        ),
                                            )
                                            FloatingNavigationToolbar(
                                                items = navigationItems,
                                                pureBlack = pureBlack,
                                                isPairedWithMiniPlayer = areBottomBarsPaired,
                                                modifier =
                                                    Modifier
                                                        .align(Alignment.BottomCenter)
                                                        .padding(
                                                            start = NavigationBarHorizontalPadding,
                                                            end = NavigationBarHorizontalPadding,
                                                            bottom = (bottomInset + floatingBarsBottomPadding).coerceAtLeast(0.dp),
                                                        )
                                                        .height(navVisibleHeight),
                                                isSelected = { screen ->
                                                    navBackStackEntry?.destination?.hierarchy?.any { it.route == screen.route } ==
                                                        true
                                                },
                                                onItemClick = { screen, isSelected ->
                                                    handlePrimaryNavigationClick(screen, isSelected)
                                                },
                                                onSearchItemDoubleClick = {
                                                    searchSource = SearchSource.ONLINE
                                                    openSearch()
                                                },
                                                onMoreClick = {
                                                    if (showHomeOverflowFab) homeOverflowMenuExpanded = !homeOverflowMenuExpanded
                                                },
                                            )
                                        }

                                        // The existing BottomSheetPlayer is intentionally rendered after
                                        // navigation, making its collapsed row the independent front layer.
        BottomSheetPlayer(
            state = playerBottomSheetState,
            navController = navController,
            pureBlack = pureBlack,
            isMiniPlayerPairedWithNavigation = areBottomBarsPaired,
            // Smart-peek is intentionally disabled: the compact height is always reserved.
            onMiniPlayerPeekChanged = {},
            modifier = Modifier
                .zIndex(1f)
                .then(if (isTvDevice) Modifier.focusProperties { canFocus = !isTvNowPlayingVisible } else Modifier),
        )
        androidx.compose.animation.AnimatedVisibility(
            visible = isTvNowPlayingVisible,
            enter =
                slideInVertically(tween(durationMillis = if (disableAnimations) 0 else 280)) { it } +
                    fadeIn(tween(durationMillis = if (disableAnimations) 0 else 220)),
            exit =
                slideOutVertically(tween(durationMillis = if (disableAnimations) 0 else 220)) { it } +
                    fadeOut(tween(durationMillis = if (disableAnimations) 0 else 180)),
            modifier = Modifier.fillMaxSize().zIndex(30f),
        ) {
            playerConnection?.let { connection ->
                TvNowPlayingScreen(
                    playerConnection = connection,
                    onDismiss = {
                        showTvNowPlaying = false
                        playerBottomSheetState.collapseSoft()
                    },
                    onOpenAlbum = { albumId ->
                        showTvNowPlaying = false
                        playerBottomSheetState.collapseSoft()
                        navController.navigate("album/$albumId") { launchSingleTop = true }
                    },
                    onOpenArtist = { artistId ->
                        showTvNowPlaying = false
                        playerBottomSheetState.collapseSoft()
                        navController.navigate("artist/$artistId") { launchSingleTop = true }
                    },
                )
            }
        }

                                        val homeOverflowFabBottomPadding =
                                            (bottomInset + floatingBarsBottomPadding +
                                                (navVisibleHeight / 2f).coerceAtLeast(0.dp)).coerceAtLeast(0.dp)
                                        HomeOverflowFabVisibility(
                                            visible = showHomeOverflowFab,
                                            modifier =
                                                Modifier
                                                    .align(Alignment.BottomEnd)
                                                    .zIndex(12f)
                                                    .then(
                                                        if (isTvDevice) {
                                                            Modifier.focusProperties { canFocus = !isTvNowPlayingVisible }
                                                        } else {
                                                            Modifier
                                                        },
                                                    )
                                                    .padding(
                                                        end = NavigationBarHorizontalPadding + 4.dp,
                                                        bottom = homeOverflowFabBottomPadding,
                                                    ),
                                        ) {
                                            HomeOverflowFab(
                                                expanded = homeOverflowMenuExpanded,
                                                pureBlack = pureBlack,
                                                onExpandedChange = { homeOverflowMenuExpanded = it },
                                                onShuffleClick = {
                                                    val useLocalSource =
                                                        when {
                                                            allLocalItems.isNotEmpty() && allYtItems.isNotEmpty() -> {
                                                                Random.nextFloat() < 0.5f
                                                            }

                                                            allLocalItems.isNotEmpty() -> {
                                                                true
                                                            }

                                                            else -> {
                                                                false
                                                            }
                                                        }

                                                    coroutineScope.launch(Dispatchers.Main) {
                                                        if (useLocalSource) {
                                                            when (val luckyItem = allLocalItems.random()) {
                                                                is Song -> {
                                                                    playerConnection?.playQueue(
                                                                        if (luckyItem.song.isLocal) {
                                                                            ListQueue(items = listOf(luckyItem.toMediaItem()))
                                                                        } else {
                                                                            YouTubeQueue.radio(luckyItem.toMediaMetadata())
                                                                        },
                                                                    )
                                                                }

                                                                is Album -> {
                                                                    val albumWithSongs =
                                                                        withContext(Dispatchers.IO) {
                                                                            database.albumWithSongs(luckyItem.id).first()
                                                                        }

                                                                    albumWithSongs?.let {
                                                                        playerConnection?.playQueue(LocalAlbumRadio(it))
                                                                    }
                                                                }

                                                                is Artist -> {
                                                                    Unit
                                                                }

                                                                is Playlist -> {
                                                                    Unit
                                                                }
                                                            }
                                                        } else {
                                                            when (val luckyItem = allYtItems.random()) {
                                                                is SongItem -> {
                                                                    playerConnection?.playQueue(
                                                                        YouTubeQueue.radio(luckyItem.toMediaMetadata()),
                                                                    )
                                                                }

                                                                is AlbumItem -> {
                                                                    playerConnection?.playQueue(
                                                                        YouTubeAlbumRadio(luckyItem.playlistId),
                                                                    )
                                                                }

                                                                is ArtistItem -> {
                                                                    luckyItem.radioEndpoint?.let {
                                                                        playerConnection?.playQueue(YouTubeQueue(it))
                                                                    }
                                                                }

                                                                is PlaylistItem -> {
                                                                    luckyItem.playEndpoint?.let {
                                                                        playerConnection?.playQueue(YouTubeQueue.playlist(it))
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                },
                                                onMusicRecognitionClick = {
                                                    navController.navigate(MusicRecognitionRoute)
                                                },
                                                onMusicTogetherClick = {
                                                    navController.navigate("settings/music_together")
                                                },
                                            )
                                        }
                                    }
                                },
                                modifier = Modifier.fillMaxSize(),
                            ) {
                                var transitionDirection =
                                    AnimatedContentTransitionScope.SlideDirection.Left

                                if (navigationItems.fastAny { it.route == navBackStackEntry?.destination?.route }) {
                                    if (navigationItems.fastAny { it.route == previousTab }) {
                                        val curIndex =
                                            navigationItems.indexOf(
                                                navigationItems.fastFirstOrNull {
                                                    it.route == navBackStackEntry?.destination?.route
                                                },
                                            )

                                        val prevIndex =
                                            navigationItems.indexOf(
                                                navigationItems.fastFirstOrNull {
                                                    it.route == previousTab
                                                },
                                            )

                                        if (prevIndex > curIndex) {
                                            AnimatedContentTransitionScope.SlideDirection.Right.also {
                                                transitionDirection = it
                                            }
                                        }
                                    }
                                }

                                NavHost(
                                    navController = navController,
                                    startDestination =
                                        if (launchMusicRecognitionFromShortcut) {
                                            MusicRecognitionRoute
                                        } else {
                                            when (tabOpenedFromShortcut ?: defaultOpenTab) {
                                                NavigationTab.HOME -> Screens.Home.route
                                                NavigationTab.LIBRARY -> Screens.Library.route
                                                else -> Screens.Home.route
                                            }
                                        },
                                    enterTransition = {
                                        if (disableAnimations) {
                                            fadeIn(tween(0))
                                        } else if (initialState.destination.route in topLevelScreens &&
                                            targetState.destination.route in topLevelScreens
                                        ) {
                                            fadeIn(tween(durationMillis = 220, easing = LinearOutSlowInEasing))
                                        } else {
                                            fadeIn(
                                                animationSpec = tween(
                                                    durationMillis = 280,
                                                    easing = LinearOutSlowInEasing,
                                                ),
                                            ) + slideInHorizontally(
                                                animationSpec = spring(
                                                    dampingRatio = 0.88f,
                                                    stiffness = 380f,
                                                ),
                                                initialOffsetX = { fullWidth -> fullWidth },
                                            )
                                        }
                                    },
                                    exitTransition = {
                                        if (disableAnimations) {
                                            fadeOut(tween(0))
                                        } else if (initialState.destination.route in topLevelScreens &&
                                            targetState.destination.route in topLevelScreens
                                        ) {
                                            fadeOut(tween(durationMillis = 180, easing = FastOutLinearInEasing))
                                        } else {
                                            fadeOut(
                                                animationSpec = tween(
                                                    durationMillis = 240,
                                                    easing = FastOutLinearInEasing,
                                                ),
                                            ) + slideOutHorizontally(
                                                animationSpec = spring(
                                                    dampingRatio = 0.90f,
                                                    stiffness = 400f,
                                                ),
                                                targetOffsetX = { fullWidth -> -fullWidth / 4 },
                                            ) + scaleOut(
                                                targetScale = 0.95f,
                                                animationSpec = spring(
                                                    dampingRatio = 0.90f,
                                                    stiffness = 400f,
                                                ),
                                            )
                                        }
                                    },
                                    popEnterTransition = {
                                        if (disableAnimations) {
                                            fadeIn(tween(0))
                                        } else {
                                            fadeIn(
                                                animationSpec = tween(
                                                    durationMillis = 260,
                                                    easing = LinearOutSlowInEasing,
                                                ),
                                            ) + scaleIn(
                                                initialScale = 0.94f,
                                                animationSpec = spring(
                                                    dampingRatio = 0.88f,
                                                    stiffness = 380f,
                                                ),
                                            ) + slideInHorizontally(
                                                animationSpec = spring(
                                                    dampingRatio = 0.88f,
                                                    stiffness = 380f,
                                                ),
                                                initialOffsetX = { fullWidth -> -fullWidth / 4 },
                                            )
                                        }
                                    },
                                    popExitTransition = {
                                        if (disableAnimations) {
                                            fadeOut(tween(0))
                                        } else {
                                            fadeOut(
                                                animationSpec = tween(
                                                    durationMillis = 240,
                                                    easing = FastOutLinearInEasing,
                                                ),
                                            ) + slideOutHorizontally(
                                                animationSpec = spring(
                                                    dampingRatio = 0.88f,
                                                    stiffness = 380f,
                                                ),
                                                targetOffsetX = { fullWidth -> fullWidth },
                                            ) + scaleOut(
                                                targetScale = 0.96f,
                                                animationSpec = spring(
                                                    dampingRatio = 0.88f,
                                                    stiffness = 380f,
                                                ),
                                            )
                                        }
                                    },
                                    modifier =
                                        Modifier
                                            .then(
                                                if (isTvDevice) {
                                                    Modifier
                                                        .focusRequester(contentAreaFocusRequester)
                                                        .focusGroup()
                                                        .focusProperties { canFocus = !isTvNowPlayingVisible }
                                                } else {
                                                    Modifier
                                                },
                                            ).then(
                                                if (isTvDevice) Modifier else Modifier.hazeSource(frostSoulHazeState),
                                            ).nestedScroll(
                                                // Step 2b: the NavHost-level connection now serves
                                                // ONLY shell-driven sub-screens (Album/Artist/
                                                // Playlist/...). Home and Search attach their own
                                                // per-route connection inside their screen, so a
                                                // departing screen's fling can no longer reach the
                                                // incoming route's header state (fling carry-over is
                                                // severed structurally). Library is self-contained
                                                // and OnlineSearchResult is gated by canScroll=false,
                                                // so routing them through this shared arm is harmless.
                                                topAppBarScrollBehavior.nestedScrollConnection,
                                            ),
                                ) {
                                    navigationBuilder(
                                        navController,
                                        topAppBarScrollBehavior,
                                        { latestVersionName },
                                        disableAnimations,
                                        onClearUpdateBadge = { latestVersionName = BuildConfig.VERSION_NAME },
                                        homeScrollConnection = homeScrollBehavior.nestedScrollConnection,
                                        searchScrollConnection = searchScrollBehavior.nestedScrollConnection,
                                        onlineSearchSort = onlineSearchSort,
                                        homeViewModel = homeViewModel,
                                    )
                                }
                            }
                        }

                        BackHandler(enabled = playerBottomSheetState.isExpanded) {
                            playerBottomSheetState.collapseSoft()
                        }

                        BottomSheetMenu(
                            state = LocalMenuState.current,
                            modifier = Modifier.align(Alignment.BottomCenter),
                        )

                        BottomSheetPage(
                            state = LocalBottomSheetPageState.current,
                            modifier = Modifier.align(Alignment.BottomCenter),
                        )

                        sharedSong?.let { song ->
                            playerConnection?.let {
                                Dialog(
                                    onDismissRequest = { sharedSong = null },
                                    properties = DialogProperties(usePlatformDefaultWidth = false),
                                ) {
                                    Surface(
                                        modifier = Modifier.padding(24.dp),
                                        shape = RoundedCornerShape(16.dp),
                                        color = AlertDialogDefaults.containerColor,
                                        tonalElevation = AlertDialogDefaults.TonalElevation,
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                        ) {
                                            YouTubeSongMenu(
                                                song = song,
                                                navController = navController,
                                                onDismiss = { sharedSong = null },
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        NetworkStatusBanner(
                            state = networkBannerState,
                            modifier =
                                Modifier
                                    .align(Alignment.TopCenter)
                                    .padding(
                                        top = if (shouldShowTopBar) topInset + AppBarHeight + 8.dp else topInset + 8.dp,
                                        start = 16.dp,
                                        end = 16.dp,
                                    ).zIndex(10f),
                        )
                    }

                    pendingBackupRestoreUri?.let { uri ->
                        BackupRestoreFromIntentDialog(uri = uri)
                    }

                    LaunchedEffect(shouldShowSearchBar, openSearchImmediately) {
                        if (shouldShowSearchBar && openSearchImmediately) {
                            onActiveChange(true)
                            try {
                                delay(100)
                                searchBarFocusRequester.requestFocus()
                            } catch (_: Exception) {
                            }
                            openSearchImmediately = false
                        }
                    }

                    val openSearchFromRoute =
                        navBackStackEntry
                            ?.savedStateHandle
                            ?.getStateFlow("openSearch", false)
                            ?.collectAsStateWithLifecycle()

                    LaunchedEffect(openSearchFromRoute?.value) {
                        if (openSearchFromRoute?.value == true) {
                            navBackStackEntry?.savedStateHandle?.set("openSearch", false)
                            openSearch()
                        }
                    }
                }
            }
                }
            }
    }
    private fun isBackupUri(uri: Uri?): Boolean {
        if (uri == null) return false
        val path = uri.lastPathSegment?.lowercase(Locale.US)
        return path?.endsWith(".backup") == true || uri.toString().lowercase(Locale.US).endsWith(".backup")
    }

    private fun handleIntent(
        intent: Intent?,
        navController: NavHostController,
    ) {
        if (intent == null) return
        intent.getStringExtra("navigate_to")?.takeIf { it.isNotBlank() }?.let { route ->
            navController.navigate(route) {
                launchSingleTop = true
            }
            intent.removeExtra("navigate_to")
            return
        }
        val dataUri = intent.data
        if (isBackupUri(dataUri)) {
            pendingBackupRestoreUri = dataUri
            return
        }
        if (intent.action == ACTION_MUSIC_RECOGNITION) {
            navController.openMusicRecognition(0L)
            return
        }
        if (intent.action == ACTION_AOD_MODE) {
            requestAodMode()
            return
        }
        if (intent.action == "android.media.action.MEDIA_PLAY_FROM_SEARCH") {
            val query =
                (
                    intent.getStringExtra("query")
                        ?: intent.getStringExtra("android.intent.extra.TITLE")
                        ?: ""
                ).trim()
            if (query.isNotBlank()) {
                pendingVoiceSearchQuery = query
                startMusicServiceSafely()
                playPendingVoiceSearchIfReady()
            }
            return
        }
        if (handleExternalAudioIntent(intent)) {
            return
        }
        handleDeepLinkIntent(intent, navController)
    }

    private fun handleExternalAudioIntent(intent: Intent): Boolean {
        val incomingUris =
            buildList {
                intent.data?.let(::add)
                when (intent.action) {
                    Intent.ACTION_SEND -> {
                        IntentCompat.getParcelableExtra(intent, Intent.EXTRA_STREAM, Uri::class.java)?.let(::add)
                    }

                    Intent.ACTION_SEND_MULTIPLE -> {
                        addAll(
                            IntentCompat
                                .getParcelableArrayListExtra(
                                    intent,
                                    Intent.EXTRA_STREAM,
                                    Uri::class.java,
                                ).orEmpty(),
                        )
                    }
                }
            }.distinct()

        if (incomingUris.isEmpty()) return false

        val fallbackMimeType = intent.type
        val playableUris =
            incomingUris.filter { uri ->
                val mimeType = contentResolver.getType(uri)
                mimeType.isAudioMimeType() || fallbackMimeType.isAudioMimeType() || uri.hasAudioExtension()
            }
        if (playableUris.isEmpty()) return false

        pendingDeepLinkQueue = ListQueue(items = playableUris.map(::toExternalAudioMediaItem))
        startMusicServiceSafely()
        playPendingDeepLinkQueueIfReady()
        return true
    }

    private fun toExternalAudioMediaItem(uri: Uri): MediaItem {
        val mediaId = uri.toString()
        val title = resolveExternalAudioTitle(uri)
        val metadata =
            dev.vxs.frostsoulx.models.MediaMetadata(
                id = mediaId,
                title = title,
                artists = emptyList(),
                duration = -1,
            )
        return MediaItem
            .Builder()
            .setMediaId(mediaId)
            .setUri(uri)
            .setTag(metadata)
            .setMediaMetadata(
                androidx.media3.common.MediaMetadata
                    .Builder()
                    .setTitle(title)
                    .setIsPlayable(true)
                    .setMediaType(MEDIA_TYPE_MUSIC)
                    .build(),
            ).build()
    }

    private fun resolveExternalAudioTitle(uri: Uri): String {
        val displayName =
            runCatching {
                contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                    val columnIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (columnIndex >= 0 && cursor.moveToFirst()) cursor.getString(columnIndex) else null
                }
            }.getOrNull()
        return displayName
            ?.trim()
            ?.takeIf { it.isNotBlank() }
            ?: uri.lastPathSegment
                ?.substringAfterLast('/')
                ?.substringBefore('?')
                ?.trim()
                ?.takeIf { it.isNotBlank() }
            ?: getString(R.string.unknown)
    }

    private fun String?.isAudioMimeType(): Boolean = this?.startsWith("audio/", ignoreCase = true) == true

    private fun Uri.hasAudioExtension(): Boolean {
        val extension = MimeTypeMap.getFileExtensionFromUrl(toString()).orEmpty()
        val normalized = extension.lowercase(Locale.US)
        return normalized in setOf("aac", "flac", "m4a", "mp3", "ogg", "opus", "wav", "webm")
    }

    private fun handleDeepLinkIntent(
        intent: Intent,
        navController: NavHostController,
    ) {
        val uri = intent.data ?: intent.extras?.getString(Intent.EXTRA_TEXT)?.toUri() ?: return
        val coroutineScope = lifecycleScope

        val authority = uri.authority?.lowercase()
        val scheme = uri.scheme?.lowercase()
        if ((scheme == "frostsoulx" || scheme == "archivetune") && authority == "together") {
            pendingTogetherJoinLink = uri.toString()
            startMusicServiceSafely()
            joinPendingTogetherIfReady()
            return
        }

        if ((scheme == "frostsoulx" || scheme == "archivetune") && authority == "login") {
            navController.navigate(buildLoginRoute(uri.getQueryParameter(LOGIN_URL_ARGUMENT)))
            return
        }

        when (val path = uri.pathSegments.firstOrNull()) {
            "playlist" -> {
                uri.getQueryParameter("list")?.let { playlistId ->
                    if (playlistId.startsWith("OLAK5uy_")) {
                        coroutineScope.launch {
                            YouTube
                                .albumSongs(playlistId)
                                .onSuccess { songs ->
                                    songs.firstOrNull()?.album?.id?.let { browseId ->
                                        navController.navigate("album/$browseId")
                                    }
                                }.onFailure { reportException(it) }
                        }
                    } else {
                        navController.navigate("online_playlist/$playlistId")
                    }
                }
            }

            "browse" -> {
                uri.lastPathSegment?.let { browseId ->
                    navController.navigate("album/$browseId")
                }
            }

            "channel", "c" -> {
                uri.lastPathSegment?.let { artistId ->
                    navController.navigate("artist/$artistId")
                }
            }

            else -> {
                val videoId =
                    when {
                        path == "watch" -> uri.getQueryParameter("v")
                        uri.host == "youtu.be" -> uri.pathSegments.firstOrNull()
                        else -> null
                    }
                val playlistId = uri.getQueryParameter("list")
                val shouldShufflePlaylist = uri.requestsShuffledPlayback()

                videoId?.let { vid ->
                    coroutineScope.launch {
                        val result =
                            withContext(Dispatchers.IO) {
                                YouTube.queue(listOf(vid), playlistId)
                            }

                        result
                            .onSuccess { queued ->
                                val mediaItem =
                                    queued.firstOrNull { it.id == vid }?.toMediaItem()
                                        ?: queued.firstOrNull()?.toMediaItem()
                                        ?: MediaItem
                                            .Builder()
                                            .setMediaId(vid)
                                            .setUri(vid)
                                            .setCustomCacheKey(vid)
                                            .build()
                                pendingDeepLinkQueue = ListQueue(items = listOf(mediaItem))
                                startMusicServiceSafely()
                                playPendingDeepLinkQueueIfReady()
                            }.onFailure {
                                reportException(it)
                            }
                    }
                    return
                }

                if (path == "watch" && !playlistId.isNullOrBlank()) {
                    coroutineScope.launch {
                        val result =
                            withContext(Dispatchers.IO) {
                                YouTube.playlist(playlistId)
                            }

                        result
                            .onSuccess { playlistPage ->
                                val endpoint =
                                    when {
                                        shouldShufflePlaylist -> {
                                            playlistPage.playlist.shuffleEndpoint
                                                ?: playlistPage.playlist.playEndpoint
                                        }

                                        else -> {
                                            playlistPage.playlist.playEndpoint
                                                ?: playlistPage.playlist.shuffleEndpoint
                                        }
                                    }

                                endpoint?.let {
                                    pendingDeepLinkQueue = YouTubeQueue.playlist(it)
                                    startMusicServiceSafely()
                                    playPendingDeepLinkQueueIfReady()
                                } ?: navController.navigate("online_playlist/$playlistId")
                            }.onFailure {
                                reportException(it)
                            }
                    }
                }
            }
        }
    }

    private fun android.net.Uri.requestsShuffledPlayback(): Boolean {
        val value = getQueryParameter("shuffle")?.trim()?.lowercase(Locale.US) ?: return false
        return value == "1" || value == "true"
    }

    private fun startMusicServiceSafely() {
        runCatching { startService(Intent(this, dev.vxs.frostsoulx.playback.MusicService::class.java)) }
            .onFailure { reportException(it) }
    }

    @SuppressLint("ObsoleteSdkInt")
    private fun setSystemBarAppearance(isDark: Boolean) {
        WindowCompat.getInsetsController(window, window.decorView.rootView).apply {
            isAppearanceLightStatusBars = !isDark
            isAppearanceLightNavigationBars = !isDark
        }
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) {
            window.statusBarColor =
                (if (isDark) Color.Transparent else Color.Black.copy(alpha = 0.2f)).toArgb()
        }
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            window.navigationBarColor =
                (if (isDark) Color.Transparent else Color.Black.copy(alpha = 0.2f)).toArgb()
        }
    }

    private fun setStatusBarsHidden(hidden: Boolean) {
        immersiveStatusBarsHidden = hidden
        val controller = WindowCompat.getInsetsController(window, window.decorView)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.attributes =
                window.attributes.apply {
                    layoutInDisplayCutoutMode =
                        if (hidden) {
                            WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                        } else {
                            WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_DEFAULT
                        }
                }
        }

        if (hidden) {
            window.addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN)
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controller.hide(WindowInsetsCompat.Type.statusBars())
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN)
            controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_DEFAULT
            controller.show(WindowInsetsCompat.Type.statusBars())
        }
    }

    @Composable
    private fun BackupRestoreFromIntentDialog(
        uri: Uri,
        viewModel: BackupRestoreViewModel = hiltViewModel(),
    ) {
        var selected by remember { mutableStateOf(BackupCategory.entries.toSet()) }

        AlertDialog(
            onDismissRequest = { pendingBackupRestoreUri = null },
            icon = { Icon(painterResource(R.drawable.restore), null) },
            title = { Text(stringResource(R.string.restore_options_title)) },
            text = {
                Column {
                    BackupCategory.entries.forEach { category ->
                        val isChecked = category in selected
                        val labelRes =
                            when (category) {
                                BackupCategory.LIBRARY -> R.string.backup_category_library
                                BackupCategory.ACCOUNT -> R.string.backup_category_account
                                BackupCategory.SETTINGS -> R.string.backup_category_settings
                            }
                        val descRes =
                            when (category) {
                                BackupCategory.LIBRARY -> R.string.backup_category_library_desc
                                BackupCategory.ACCOUNT -> R.string.backup_category_account_desc
                                BackupCategory.SETTINGS -> R.string.backup_category_settings_desc
                            }
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.medium,
                            color = Color.Transparent,
                            onClick = {
                                selected = if (isChecked) selected - category else selected + category
                            },
                        ) {
                            Row(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 72.dp)
                                        .padding(horizontal = 4.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = stringResource(labelRes),
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = stringResource(descRes),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                androidx.compose.material3.Checkbox(
                                    checked = isChecked,
                                    onCheckedChange = { checked ->
                                        selected = if (checked) selected + category else selected - category
                                    },
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val uri = pendingBackupRestoreUri ?: return@TextButton
                        pendingBackupRestoreUri = null
                        viewModel.restore(this@MainActivity, uri, selected)
                    },
                    enabled = selected.isNotEmpty(),
                    shapes = ButtonDefaults.shapes(),
                ) {
                    Text(stringResource(R.string.action_restore))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { pendingBackupRestoreUri = null },
                    shapes = ButtonDefaults.shapes(),
                ) {
                    Text(stringResource(android.R.string.cancel))
                }
            },
        )
    }

    companion object {
        const val ACTION_SEARCH = "dev.vxs.frostsoulx.action.SEARCH"
        const val ACTION_LIBRARY = "dev.vxs.frostsoulx.action.LIBRARY"
    }
}

val LocalDatabase = staticCompositionLocalOf<MusicDatabase> { error("No database provided") }
val LocalPlayerConnection =
    staticCompositionLocalOf<PlayerConnection?> { error("No PlayerConnection provided") }
val LocalPlayerAwareWindowInsets =
    compositionLocalOf<WindowInsets> { error("No WindowInsets provided") }
val LocalDownloadUtil = staticCompositionLocalOf<DownloadUtil> { error("No DownloadUtil provided") }
val LocalSyncUtils = staticCompositionLocalOf<SyncUtils> { error("No SyncUtils provided") }

private val HomeOverflowMenuIconSize = 40.dp

@Composable
private fun HomeOverflowFabVisibility(
    visible: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val motionScheme = MaterialTheme.motionScheme

    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter =
            fadeIn(animationSpec = motionScheme.fastEffectsSpec()) +
                scaleIn(
                    initialScale = 0.8f,
                    animationSpec = motionScheme.defaultSpatialSpec(),
                ),
        exit =
            fadeOut(animationSpec = motionScheme.fastEffectsSpec()) +
                scaleOut(
                    targetScale = 0.8f,
                    animationSpec = motionScheme.fastSpatialSpec(),
                ),
        label = "homeOverflowFabVisibility",
    ) {
        content()
    }
}

@Composable
private fun HomeOverflowFab(
    expanded: Boolean,
    pureBlack: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onShuffleClick: () -> Unit,
    onMusicRecognitionClick: () -> Unit,
    onMusicTogetherClick: () -> Unit,
) {
    val menuItemColors =
        MenuDefaults.itemColors(
            textColor = if (pureBlack) Color.White else MaterialTheme.colorScheme.onSurface,
            leadingIconColor =
                if (pureBlack) {
                    Color.White.copy(alpha = 0.82f)
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
        )

    Box {
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { onExpandedChange(false) },
            shape = RoundedCornerShape(24.dp),
            containerColor = if (pureBlack) Color.Black else MaterialTheme.colorScheme.surfaceContainerHigh,
            tonalElevation = 6.dp,
        ) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.music_recognition)) },
                onClick = {
                    onExpandedChange(false)
                    onMusicRecognitionClick()
                },
                leadingIcon = {
                    HomeOverflowMenuIcon(
                        iconRes = R.drawable.mic,
                        contentDescription = stringResource(R.string.music_recognition),
                        pureBlack = pureBlack,
                    )
                },
                colors = menuItemColors,
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.music_together)) },
                onClick = {
                    onExpandedChange(false)
                    onMusicTogetherClick()
                },
                leadingIcon = {
                    HomeOverflowMenuIcon(
                        iconRes = R.drawable.multi_user,
                        contentDescription = null,
                        pureBlack = pureBlack,
                    )
                },
                colors = menuItemColors,
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.shuffle)) },
                onClick = {
                    onExpandedChange(false)
                    onShuffleClick()
                },
                leadingIcon = {
                    HomeOverflowMenuIcon(
                        iconRes = R.drawable.shuffle,
                        contentDescription = stringResource(R.string.shuffle),
                        pureBlack = pureBlack,
                    )
                },
                colors = menuItemColors,
            )
        }
    }
}

@Composable
private fun HomeOverflowMenuIcon(
    @DrawableRes iconRes: Int,
    contentDescription: String?,
    pureBlack: Boolean,
) {
    Surface(
        modifier = Modifier.size(HomeOverflowMenuIconSize),
        shape = CircleShape,
        color =
            if (pureBlack) {
                Color.White.copy(alpha = 0.12f)
            } else {
                MaterialTheme.colorScheme.secondaryContainer
            },
        contentColor = if (pureBlack) Color.White else MaterialTheme.colorScheme.onSecondaryContainer,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = contentDescription,
            )
        }
    }
}

private const val TopAppBarIconButtonContainerAlpha = 0.48f

@Composable
private fun TranslucentTopAppBarIconButton(
    onClick: () -> Unit,
    content: @Composable () -> Unit,
) {
    IconButton(
        onClick = onClick,
        colors =
            IconButtonDefaults.iconButtonColors(
                containerColor =
                    MaterialTheme.colorScheme.surfaceContainerHighest.copy(
                        alpha = TopAppBarIconButtonContainerAlpha,
                    ),
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            ),
        content = content,
    )
}

@Composable
private fun OnlineSearchSortMenu(
    selectedSort: OnlineSearchSort,
    onSortSelected: (OnlineSearchSort) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val options =
        remember {
            listOf(
                OnlineSearchSort.DEFAULT,
                OnlineSearchSort.VIEWS,
            )
        }

    Box {
        IconButton(onClick = { expanded = true }) {
            Icon(
                painter = painterResource(R.drawable.filter_alt),
                contentDescription = null,
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            options.forEach { sort ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text =
                                stringResource(
                                    when (sort) {
                                        OnlineSearchSort.DEFAULT -> R.string.default_style
                                        OnlineSearchSort.VIEWS -> R.string.views
                                    },
                                ),
                        )
                    },
                    onClick = {
                        expanded = false
                        onSortSelected(sort)
                    },
                    leadingIcon = {
                        if (sort == selectedSort) {
                            Icon(
                                painter = painterResource(R.drawable.done),
                                contentDescription = null,
                            )
                        } else {
                            Spacer(Modifier.size(24.dp))
                        }
                    },
                )
            }
        }
    }
}

private fun Context.isTvDevice(): Boolean {
    if (BuildConfig.DEVICE == "tv") return true
    val isTelevisionUiMode =
        (resources.configuration.uiMode and Configuration.UI_MODE_TYPE_MASK) ==
            Configuration.UI_MODE_TYPE_TELEVISION
    return isTelevisionUiMode ||
        packageManager.hasSystemFeature(PackageManager.FEATURE_LEANBACK) ||
        packageManager.hasSystemFeature(PackageManager.FEATURE_TELEVISION)
}
