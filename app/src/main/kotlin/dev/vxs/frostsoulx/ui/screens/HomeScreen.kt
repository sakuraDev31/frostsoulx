/*
 * ArchiveTune (2026)
 * © Rukamori — github.com/rukamori
 * GPL-3.0 License | Contributors: see git history
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package dev.vxs.frostsoulx.ui.screens

import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import dev.vxs.frostsoulx.LocalPlayerAwareWindowInsets
import dev.vxs.frostsoulx.LocalPlayerConnection
import dev.vxs.frostsoulx.home.HomeAction
import dev.vxs.frostsoulx.home.HomeScreenState
import dev.vxs.frostsoulx.constants.HomeLibraryGlassBackgroundKey
import dev.vxs.frostsoulx.ui.component.ExpressivePullToRefreshBox
import dev.vxs.frostsoulx.ui.component.LocalMenuState
import dev.vxs.frostsoulx.ui.frostsoul.FSEmptyState
import dev.vxs.frostsoulx.ui.frostsoul.FrostSoulCalmTheme
import dev.vxs.frostsoulx.ui.frostsoul.FrostSoulTheme
import dev.vxs.frostsoulx.ui.frostsoul.frostSoulCalmScreenBackground
import dev.vxs.frostsoulx.ui.frostsoul.frostSoulMaterialGlassBackground
import dev.vxs.frostsoulx.ui.frostsoul.rememberDynamicGlassTint
import dev.vxs.frostsoulx.ui.frostsoul.FSLoading
import dev.vxs.frostsoulx.utils.rememberPreference
import dev.vxs.frostsoulx.viewmodels.HomeViewModel

@Composable
fun HomeScreen(
    navController: NavController,
    headerScrollConnection: NestedScrollConnection? = null,
    viewModel: HomeViewModel = hiltViewModel(LocalContext.current as ComponentActivity),
) {
    val playerConnection = LocalPlayerConnection.current ?: return
    val menuState = LocalMenuState.current
    val haptic = LocalHapticFeedback.current
    val screenState by viewModel.screenState.collectAsStateWithLifecycle()
    val isPlaying by playerConnection.isPlaying.collectAsStateWithLifecycle()
    val mediaMetadata by playerConnection.mediaMetadata.collectAsStateWithLifecycle()
    val forYouListState = rememberLazyListState()
    val moodListState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val scrollToTop =
        backStackEntry
            ?.savedStateHandle
            ?.getStateFlow("scrollToTop", false)
            ?.collectAsStateWithLifecycle()
    val uiState = (screenState as? HomeScreenState.Success)?.uiState
    val lazyListState = if (uiState?.selectedChip == null) forYouListState else moodListState

    LaunchedEffect(uiState?.selectedChip?.endpoint) {
        if (uiState?.selectedChip != null) moodListState.scrollToItem(0)
    }

    LaunchedEffect(scrollToTop?.value) {
        if (scrollToTop?.value == true) {
            lazyListState.animateScrollToItem(0)
            backStackEntry?.savedStateHandle?.set("scrollToTop", false)
        }
    }

    // Home owns two list states (For You and mood-specific). Reset the active one
    // on a real Home-route re-entry; otherwise the shared header can expand over a
    // previously scrolled list and make the top chips appear to have vanished.
    LaunchedEffect(backStackEntry?.destination?.route) {
        if (dev.vxs.frostsoulx.BuildConfig.DEVICE != "tv" &&
            backStackEntry?.destination?.route == Screens.Home.route
        ) {
            lazyListState.scrollToItem(0)
        }
    }

    LaunchedEffect(uiState?.homePage?.continuation, uiState?.selectedChip, uiState?.isChipLoading, uiState?.chipLoadFailed, uiState?.isRefreshing) {
        if (uiState?.isChipLoading == true || uiState?.chipLoadFailed == true || uiState?.isRefreshing == true) return@LaunchedEffect
        val continuation = uiState?.homePage?.continuation ?: return@LaunchedEffect
        snapshotFlow {
            val layoutInfo = lazyListState.layoutInfo
            val lastVisibleIndex = layoutInfo.visibleItemsInfo.lastOrNull()?.index
            lastVisibleIndex != null && lastVisibleIndex >= layoutInfo.totalItemsCount - 3
        }.collect { shouldLoadMore ->
            if (shouldLoadMore) viewModel.onAction(HomeAction.LoadMore(continuation))
        }
    }

    val selectedChip = uiState?.selectedChip
    if (selectedChip != null) {
        BackHandler { viewModel.onAction(HomeAction.SelectChip(null)) }
    }
    LaunchedEffect(uiState?.showCategoryChips, selectedChip) {
        if (uiState?.showCategoryChips == false && selectedChip != null) {
            viewModel.onAction(HomeAction.SelectChip(null))
        }
    }

    val (glassBackgroundEnabled) = rememberPreference(HomeLibraryGlassBackgroundKey, defaultValue = true)
    val dynamicGlassTint = rememberDynamicGlassTint(mediaMetadata)

    FrostSoulCalmTheme {
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .then(
                        if (headerScrollConnection != null) Modifier.nestedScroll(headerScrollConnection) else Modifier,
                    ),
        ) {
            if (dev.vxs.frostsoulx.BuildConfig.DEVICE != "tv") {
                Box(
                    modifier =
                        Modifier
                            .matchParentSize()
                            .graphicsLayer()
                            .frostSoulMaterialGlassBackground(
                                enabled = glassBackgroundEnabled,
                                tintPrimary = dynamicGlassTint.primary,
                                tintTertiary = dynamicGlassTint.tertiary,
                                tintSecondary = dynamicGlassTint.secondary,
                            ),
                )
            }
            when (val state = screenState) {
                HomeScreenState.Loading -> FrostSoulHomeLoading()
                HomeScreenState.Empty -> FrostSoulHomeEmpty(onRetry = { viewModel.onAction(HomeAction.Refresh) })
                is HomeScreenState.Error -> FrostSoulHomeError(onRetry = { viewModel.onAction(HomeAction.Refresh) })
                is HomeScreenState.Success -> {
                    ExpressivePullToRefreshBox(
                        isRefreshing = state.uiState.isRefreshing,
                        onRefresh = { viewModel.onAction(HomeAction.Refresh) },
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        FrostSoulHomeFeed(
                            uiState = state.uiState,
                            mediaMetadata = mediaMetadata,
                            isPlaying = isPlaying,
                            navController = navController,
                            playerConnection = playerConnection,
                            menuState = menuState,
                            haptic = haptic,
                            scope = scope,
                            lazyListState = lazyListState,
                            onAction = viewModel::onAction,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FrostSoulHomeLoading() {
    val insets = LocalPlayerAwareWindowInsets.current.asPaddingValues()
    val top = insets.calculateTopPadding().coerceAtLeast(0.dp)
    val bottom = insets.calculateBottomPadding().coerceAtLeast(0.dp)
    Box(
        contentAlignment = androidx.compose.ui.Alignment.Center,
        modifier = Modifier.fillMaxSize().padding(top = top, bottom = bottom),
    ) {
        FSLoading()
    }
}

@Composable
private fun FrostSoulHomeEmpty(onRetry: () -> Unit) {
    FSEmptyState(
        title = "Your home is ready for music",
        message = "Refresh to reconnect your library and recommendations.",
        actionLabel = "Refresh",
        onAction = onRetry,
        modifier = Modifier.fillMaxSize(),
    )
}

@Composable
private fun FrostSoulHomeError(onRetry: () -> Unit) {
    FSEmptyState(
        title = "We could not load your listening home",
        message = "Check your connection, then refresh to restore your recommendations.",
        actionLabel = "Try Again",
        onAction = onRetry,
        modifier = Modifier.fillMaxSize(),
    )
}
