/*
 * ArchiveTune (2026)
 * © Rukamori — github.com/rukamori
 * GPL-3.0 License | Contributors: see git history
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package dev.vxs.frostsoulx.ui.screens.downloads

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.HazeColorEffect
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import dev.vxs.frostsoulx.LocalPlayerAwareWindowInsets
import dev.vxs.frostsoulx.LocalPlayerConnection
import dev.vxs.frostsoulx.R
import dev.vxs.frostsoulx.constants.BlurRadiusKey
import dev.vxs.frostsoulx.constants.DisableBlurKey
import dev.vxs.frostsoulx.constants.HomeLibraryGlassBackgroundKey
import dev.vxs.frostsoulx.downloads.DownloadEntryUiModel
import dev.vxs.frostsoulx.downloads.DownloadMediaType
import dev.vxs.frostsoulx.downloads.DownloadSectionUiModel
import dev.vxs.frostsoulx.extensions.toMediaItem
import dev.vxs.frostsoulx.playback.queues.ListQueue
import dev.vxs.frostsoulx.ui.component.EmptyPlaceholder
import dev.vxs.frostsoulx.ui.frostsoul.FrostSoulCalmTheme
import dev.vxs.frostsoulx.ui.frostsoul.FrostSoulTabItem
import dev.vxs.frostsoulx.ui.frostsoul.FrostSoulTheme
import dev.vxs.frostsoulx.ui.frostsoul.FrostSoulUnderlineTabBar
import dev.vxs.frostsoulx.ui.frostsoul.frostSoulGlass
import dev.vxs.frostsoulx.ui.frostsoul.frostSoulMaterialGlassBackground
import dev.vxs.frostsoulx.ui.frostsoul.frostSoulTexturedGlass
import dev.vxs.frostsoulx.ui.frostsoul.rememberDynamicGlassTint
import dev.vxs.frostsoulx.ui.frostsoul.rememberFrostSoulDynamicAccent
import dev.vxs.frostsoulx.ui.premium.PremiumTopBar
import dev.vxs.frostsoulx.ui.utils.backToMain
import dev.vxs.frostsoulx.ui.utils.formatFileSize
import dev.vxs.frostsoulx.utils.makeTimeString
import dev.vxs.frostsoulx.utils.rememberPreference
import dev.vxs.frostsoulx.viewmodels.DownloadLibraryEvent
import dev.vxs.frostsoulx.viewmodels.DownloadLibraryScreenState
import dev.vxs.frostsoulx.viewmodels.DownloadLibraryTab
import dev.vxs.frostsoulx.viewmodels.DownloadLibraryViewModel

@Composable
fun DownloadLibraryScreen(
    navController: NavController,
    viewModel: DownloadLibraryViewModel = hiltViewModel(),
) {
    val state by viewModel.screenState.collectAsStateWithLifecycle()
    val playerConnection = LocalPlayerConnection.current
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel, playerConnection) {
        viewModel.events.collect { event ->
            when (event) {
                is DownloadLibraryEvent.Message -> {
                    snackbarHostState.showSnackbar(navController.context.getString(event.messageRes))
                }

                is DownloadLibraryEvent.Navigate -> {
                    navController.navigate(event.route)
                }

                is DownloadLibraryEvent.PlaySong -> {
                    playerConnection?.playQueue(
                        ListQueue(
                            title = event.metadata.title,
                            items = event.queue.map { metadata -> metadata.toMediaItem() },
                            startIndex = event.startIndex,
                        ),
                    )
                }
            }
        }
    }

    DownloadLibraryScreenContent(
        state = state,
        snackbarHostState = snackbarHostState,
        onBack = navController::navigateUp,
        onBackToMain = navController::backToMain,
        onActivateSearch = viewModel::activateSearch,
        onCloseSearch = viewModel::closeSearch,
        onSubmitSearch = viewModel::submitSearch,
        onQueryChange = viewModel::updateQuery,
        onClearQuery = viewModel::clearQuery,
        onTabSelected = viewModel::selectTab,
        onOpenEntry = viewModel::open,
        onPauseEntry = viewModel::pause,
        onResumeEntry = viewModel::resume,
        onRemoveEntry = viewModel::remove,
        onPauseSection = viewModel::pause,
        onResumeSection = viewModel::resume,
        onRemoveSection = viewModel::remove,
    )
}

@Composable
private fun DownloadLibraryScreenContent(
    state: DownloadLibraryScreenState,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onBackToMain: () -> Unit,
    onActivateSearch: () -> Unit,
    onCloseSearch: () -> Unit,
    onSubmitSearch: () -> Unit,
    onQueryChange: (String) -> Unit,
    onClearQuery: () -> Unit,
    onTabSelected: (DownloadLibraryTab) -> Unit,
    onOpenEntry: (DownloadEntryUiModel) -> Unit,
    onPauseEntry: (DownloadEntryUiModel) -> Unit,
    onResumeEntry: (DownloadEntryUiModel) -> Unit,
    onRemoveEntry: (DownloadEntryUiModel) -> Unit,
    onPauseSection: (DownloadSectionUiModel) -> Unit,
    onResumeSection: (DownloadSectionUiModel) -> Unit,
    onRemoveSection: (DownloadSectionUiModel) -> Unit,
) {
    val selectedTab = state.selectedTab()
    val query = state.query()
    val isSearchActive = state.isSearchActive()
    val tabs = remember { DownloadLibraryTab.entries }
    val pagerState = rememberPagerState(initialPage = tabs.indexOf(selectedTab), pageCount = { tabs.size })
    val scope = rememberCoroutineScope()
    val playerConnection = LocalPlayerConnection.current
    val mediaMetadata by (playerConnection?.mediaMetadata ?: remember { MutableStateFlow(null) }).collectAsState()
    val (useGlassBackground) = rememberPreference(HomeLibraryGlassBackgroundKey, defaultValue = true)
    val (disableBlur) = rememberPreference(DisableBlurKey, defaultValue = false)
    val (blurRadius) = rememberPreference(BlurRadiusKey, defaultValue = 32f)
    val dynamicGlassTint = rememberDynamicGlassTint(mediaMetadata)
    val downloadsHazeState = rememberHazeState()
    val density = LocalDensity.current
    var topBarHeightPx by remember { mutableIntStateOf(0) }
    val innerPadding = PaddingValues(top = with(density) { topBarHeightPx.toDp() })

    BackHandler(enabled = isSearchActive, onBack = onCloseSearch)

    LaunchedEffect(selectedTab) {
        val targetPage = tabs.indexOf(selectedTab)
        if (pagerState.currentPage != targetPage) pagerState.animateScrollToPage(targetPage)
    }
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage }
            .distinctUntilChanged()
            .collect { page -> onTabSelected(tabs[page]) }
    }

    FrostSoulCalmTheme {
        val dynamicAccent = rememberFrostSoulDynamicAccent(mediaMetadata)
        val colors = FrostSoulTheme.colors
        val isLightTheme = colors.background.luminance() > 0.5f
        val safeBlurRadius = blurRadius.coerceIn(12f, 48f)
        val headerBaseColor = if (isLightTheme) colors.background else Color.Black
        val headerTintWash =
            remember(headerBaseColor, isLightTheme, disableBlur) {
                Brush.verticalGradient(
                    0.0f to headerBaseColor.copy(alpha = if (disableBlur) 0.92f else if (isLightTheme) 0.72f else 0.68f),
                    0.78f to headerBaseColor.copy(alpha = if (disableBlur) 0.80f else if (isLightTheme) 0.48f else 0.44f),
                    1.0f to headerBaseColor.copy(alpha = 0f),
                )
            }
        val headerBlurInput = remember(downloadsHazeState) { HazeInput.Sources(downloadsHazeState) }
        val headerBlurStyle =
            remember(safeBlurRadius, headerBaseColor, isLightTheme) {
                HazeBlurStyle {
                    blurRadius(safeBlurRadius.dp)
                    noiseFactor(0.03f)
                    backgroundColor(Color.Transparent)
                    fallbackColorEffect(
                        HazeColorEffect.tint(
                            headerBaseColor.copy(alpha = if (isLightTheme) 0.78f else 0.72f),
                        ),
                    )
                }
            }

        Box(modifier = Modifier.fillMaxSize()) {
            // Sample both the dynamic glass background and the scrolling download list,
            // while keeping the top bar as a later sibling so it never samples itself.
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .then(
                            if (dev.vxs.frostsoulx.BuildConfig.DEVICE == "tv") Modifier else Modifier.hazeSource(downloadsHazeState),
                        )
                        .frostSoulMaterialGlassBackground(
                            enabled = useGlassBackground,
                            tintPrimary = dynamicGlassTint.primary,
                            tintTertiary = dynamicGlassTint.tertiary,
                            tintSecondary = dynamicGlassTint.secondary,
                        ),
            ) {
                when (state) {
                    is DownloadLibraryScreenState.Loading -> {
                        Box(
                            modifier = Modifier.fillMaxSize().padding(innerPadding),
                            contentAlignment = Alignment.Center,
                        ) {
                            ContainedLoadingIndicator()
                        }
                    }

                    is DownloadLibraryScreenState.Error -> {
                        EmptyPlaceholder(
                            icon = R.drawable.error,
                            text = stringResource(state.messageRes),
                            modifier = Modifier.padding(innerPadding),
                        )
                    }

                    is DownloadLibraryScreenState.Empty -> {
                        DownloadPager(
                            pagerState = pagerState,
                            query = query,
                            downloadedSections = emptyList(),
                            progressSections = emptyList(),
                            contentPadding = innerPadding,
                            onOpenEntry = onOpenEntry,
                            onPauseEntry = onPauseEntry,
                            onResumeEntry = onResumeEntry,
                            onRemoveEntry = onRemoveEntry,
                            onPauseSection = onPauseSection,
                            onResumeSection = onResumeSection,
                            onRemoveSection = onRemoveSection,
                        )
                    }

                    is DownloadLibraryScreenState.Success -> {
                        DownloadPager(
                            pagerState = pagerState,
                            query = query,
                            downloadedSections = state.library.downloadedSections,
                            progressSections = state.library.progressSections,
                            contentPadding = innerPadding,
                            onOpenEntry = onOpenEntry,
                            onPauseEntry = onPauseEntry,
                            onResumeEntry = onResumeEntry,
                            onRemoveEntry = onRemoveEntry,
                            onPauseSection = onPauseSection,
                            onResumeSection = onResumeSection,
                            onRemoveSection = onRemoveSection,
                        )
                    }
                }
            }

            // Frosted progressive blur header over the top of the Downloads page.
            Box(
                modifier =
                    Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .onSizeChanged { size -> topBarHeightPx = size.height },
            ) {
                if (!disableBlur) {
                    Box(
                        modifier =
                            Modifier
                                .matchParentSize()
                                .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                                .drawWithContent {
                                    drawContent()
                                    drawRect(
                                        brush = Brush.verticalGradient(
                                            0.0f to Color.Black,
                                            0.80f to Color.Black,
                                            1.0f to Color.Transparent,
                                        ),
                                        blendMode = BlendMode.DstIn,
                                    )
                                }
                                .then(
                                    if (dev.vxs.frostsoulx.BuildConfig.DEVICE == "tv") {
                                        Modifier.background(dev.vxs.frostsoulx.ui.component.TvStyleTokens.PanelColorStrong)
                                    } else {
                                        Modifier.hazeBlur(
                                            input = headerBlurInput,
                                            style = headerBlurStyle,
                                        )
                                    },
                                ),
                    )
                }
                Box(
                    modifier =
                        Modifier
                            .matchParentSize()
                            .background(headerTintWash),
                )
                AnimatedContent(
                    targetState = isSearchActive,
                    transitionSpec = {
                        fadeIn(spring(stiffness = Spring.StiffnessMediumLow)) togetherWith
                            fadeOut(spring(stiffness = Spring.StiffnessMediumLow))
                    },
                    label = "downloadLibraryTopBar",
                    modifier = Modifier.windowInsetsPadding(WindowInsets.systemBars.only(WindowInsetsSides.Top)),
                ) { searching ->
                    if (searching) {
                        SearchBar(
                            inputField = {
                                SearchBarDefaults.InputField(
                                    query = query,
                                    onQueryChange = onQueryChange,
                                    onSearch = { onSubmitSearch() },
                                    expanded = false,
                                    onExpandedChange = {},
                                    placeholder = { Text(stringResource(R.string.search_downloads)) },
                                    leadingIcon = {
                                        IconButton(onClick = onCloseSearch) {
                                            Icon(
                                                painter = painterResource(R.drawable.arrow_back),
                                                contentDescription = stringResource(R.string.back_button_desc),
                                            )
                                        }
                                    },
                                    trailingIcon =
                                        if (query.isNotEmpty()) {
                                            {
                                                IconButton(onClick = onClearQuery) {
                                                    Icon(
                                                        painter = painterResource(R.drawable.close),
                                                        contentDescription = stringResource(R.string.close),
                                                    )
                                                }
                                            }
                                        } else {
                                            null
                                        },
                                )
                            },
                            expanded = false,
                            onExpandedChange = {},
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
                                    .padding(top = 8.dp, bottom = 6.dp),
                        ) {}
                    } else {
                        Column {
                            PremiumTopBar(
                                title = stringResource(R.string.downloads),
                                eyebrow = stringResource(R.string.offline_shortcut),
                                navigationIcon = {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier =
                                            Modifier
                                                .size(40.dp)
                                                .clip(CircleShape)
                                                .frostSoulGlass(shape = CircleShape, tint = dynamicAccent)
                                                .combinedClickable(
                                                    onClick = onBack,
                                                    onLongClick = onBackToMain,
                                                ),
                                    ) {
                                        Icon(
                                            painter = painterResource(R.drawable.arrow_back),
                                            contentDescription = stringResource(R.string.back_button_desc),
                                            tint = colors.onSurface,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                },
                                trailingContent = {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier =
                                            Modifier
                                                .size(40.dp)
                                                .clip(CircleShape)
                                                .frostSoulGlass(shape = CircleShape, tint = dynamicAccent)
                                                .clickable(onClick = onActivateSearch),
                                    ) {
                                        Icon(
                                            painter = painterResource(R.drawable.search),
                                            contentDescription = stringResource(R.string.search),
                                            tint = colors.onSurface,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                },
                            )
                            DownloadTabs(
                                tabs = tabs,
                                pagerState = pagerState,
                                onSelect = { index -> scope.launch { pagerState.animateScrollToPage(index) } },
                            )
                        }
                    }
                }
            }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier =
                    Modifier
                        .align(Alignment.BottomCenter)
                        .windowInsetsPadding(LocalPlayerAwareWindowInsets.current.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal)),
            )
        }
    }
}

@Composable
private fun DownloadTabs(
    tabs: List<DownloadLibraryTab>,
    pagerState: PagerState,
    onSelect: (Int) -> Unit,
) {
    val tabItems =
        tabs.map { tab ->
            if (tab == DownloadLibraryTab.DOWNLOADED) {
                FrostSoulTabItem(
                    label = stringResource(R.string.filter_downloaded),
                    iconRes = R.drawable.offline,
                )
            } else {
                FrostSoulTabItem(
                    label = stringResource(R.string.download_in_progress),
                    iconRes = R.drawable.download,
                )
            }
        }
    FrostSoulUnderlineTabBar(
        tabs = tabItems,
        selectedIndex = pagerState.currentPage,
        onSelected = onSelect,
        showBottomDivider = true,
    )
}

@Composable
private fun DownloadPager(
    pagerState: PagerState,
    query: String,
    downloadedSections: List<DownloadSectionUiModel>,
    progressSections: List<DownloadSectionUiModel>,
    contentPadding: PaddingValues,
    onOpenEntry: (DownloadEntryUiModel) -> Unit,
    onPauseEntry: (DownloadEntryUiModel) -> Unit,
    onResumeEntry: (DownloadEntryUiModel) -> Unit,
    onRemoveEntry: (DownloadEntryUiModel) -> Unit,
    onPauseSection: (DownloadSectionUiModel) -> Unit,
    onResumeSection: (DownloadSectionUiModel) -> Unit,
    onRemoveSection: (DownloadSectionUiModel) -> Unit,
) {
    HorizontalPager(
        state = pagerState,
        modifier = Modifier.fillMaxSize(),
        verticalAlignment = Alignment.Top,
    ) { page ->
        val inProgress = page == DownloadLibraryTab.PROGRESS.ordinal
        DownloadSections(
            sections = if (inProgress) progressSections else downloadedSections,
            inProgress = inProgress,
            query = query,
            contentPadding = contentPadding,
            onOpenEntry = onOpenEntry,
            onPauseEntry = onPauseEntry,
            onResumeEntry = onResumeEntry,
            onRemoveEntry = onRemoveEntry,
            onPauseSection = onPauseSection,
            onResumeSection = onResumeSection,
            onRemoveSection = onRemoveSection,
        )
    }
}

@Composable
private fun DownloadSections(
    sections: List<DownloadSectionUiModel>,
    inProgress: Boolean,
    query: String,
    contentPadding: PaddingValues,
    onOpenEntry: (DownloadEntryUiModel) -> Unit,
    onPauseEntry: (DownloadEntryUiModel) -> Unit,
    onResumeEntry: (DownloadEntryUiModel) -> Unit,
    onRemoveEntry: (DownloadEntryUiModel) -> Unit,
    onPauseSection: (DownloadSectionUiModel) -> Unit,
    onResumeSection: (DownloadSectionUiModel) -> Unit,
    onRemoveSection: (DownloadSectionUiModel) -> Unit,
) {
    if (sections.isEmpty()) {
        EmptyPlaceholder(
            icon =
                if (query.isNotBlank()) {
                    R.drawable.search
                } else if (inProgress) {
                    R.drawable.download
                } else {
                    R.drawable.offline
                },
            text =
                stringResource(
                    if (query.isNotBlank()) {
                        R.string.no_matching_downloads
                    } else if (inProgress) {
                        R.string.no_downloads_in_progress
                    } else {
                        R.string.no_downloads
                    },
                ),
            modifier = Modifier.padding(contentPadding),
        )
        return
    }

    val layoutDirection = LocalLayoutDirection.current
    val playerPadding = LocalPlayerAwareWindowInsets.current.asPaddingValues()
    val dynamicAccent = rememberFrostSoulDynamicAccent()
    val colors = FrostSoulTheme.colors
    val totalItems = remember(sections) {
        sections.sumOf { section -> section.entries.sumOf { entry -> entry.totalCount.coerceAtLeast(1) } }
    }
    val activeSpeedBytes = remember(sections) { sections.sumOf { it.speedBytesPerSecond } }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding =
            PaddingValues(
                start = contentPadding.calculateStartPadding(layoutDirection) + 16.dp,
                top = contentPadding.calculateTopPadding() + 12.dp,
                end = contentPadding.calculateEndPadding(layoutDirection) + 16.dp,
                bottom = playerPadding.calculateBottomPadding() + 24.dp,
            ),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item(key = "download_overview_summary") {
            val summaryShape = RoundedCornerShape(22.dp)
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .widthIn(max = 840.dp)
                        .clip(summaryShape)
                        .frostSoulTexturedGlass(shape = summaryShape, tint = dynamicAccent)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier =
                            Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(dynamicAccent.copy(alpha = 0.16f))
                                .border(0.8.dp, dynamicAccent.copy(alpha = 0.40f), CircleShape),
                    ) {
                        Icon(
                            painter = painterResource(if (inProgress) R.drawable.download else R.drawable.offline),
                            contentDescription = null,
                            tint = dynamicAccent,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text =
                                stringResource(
                                    if (inProgress) R.string.download_in_progress else R.string.filter_downloaded,
                                ),
                            style = MaterialTheme.typography.labelMedium,
                            color = dynamicAccent,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = pluralStringResource(R.plurals.n_song, totalItems, totalItems),
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.onSurface,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    if (inProgress && activeSpeedBytes > 0L) {
                        Box(
                            modifier =
                                Modifier
                                    .clip(CircleShape)
                                    .background(dynamicAccent.copy(alpha = 0.14f))
                                    .border(0.7.dp, dynamicAccent.copy(alpha = 0.35f), CircleShape)
                                    .padding(horizontal = 10.dp, vertical = 5.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.download_speed, formatFileSize(activeSpeedBytes)),
                                style = MaterialTheme.typography.labelSmall,
                                color = dynamicAccent,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }
        }

        sections.forEach { section ->
            item(
                key = "header:${section.mediaType}",
                contentType = CONTENT_TYPE_SECTION_HEADER,
            ) {
                val pauseAction = remember(section, onPauseSection) { { onPauseSection(section) } }
                val resumeAction = remember(section, onResumeSection) { { onResumeSection(section) } }
                val removeAction = remember(section, onRemoveSection) { { onRemoveSection(section) } }
                DownloadSectionHeader(
                    section = section,
                    inProgress = inProgress,
                    onPause = pauseAction,
                    onResume = resumeAction,
                    onRemove = removeAction,
                    modifier = Modifier.fillMaxWidth().widthIn(max = 840.dp).animateItem(),
                )
            }
            items(
                items = section.entries,
                key = DownloadEntryUiModel::id,
                contentType = { CONTENT_TYPE_DOWNLOAD_ENTRY },
            ) { entry ->
                val openAction = remember(entry, onOpenEntry) { { onOpenEntry(entry) } }
                val pauseAction = remember(entry, onPauseEntry) { { onPauseEntry(entry) } }
                val resumeAction = remember(entry, onResumeEntry) { { onResumeEntry(entry) } }
                val removeAction = remember(entry, onRemoveEntry) { { onRemoveEntry(entry) } }
                DownloadEntry(
                    entry = entry,
                    inProgress = inProgress,
                    onOpen = openAction,
                    onPause = pauseAction,
                    onResume = resumeAction,
                    onRemove = removeAction,
                    modifier = Modifier.fillMaxWidth().widthIn(max = 840.dp).animateItem(),
                )
            }
            item(
                key = "spacer:${section.mediaType}",
                contentType = CONTENT_TYPE_SECTION_SPACER,
            ) {
                Spacer(Modifier.height(14.dp))
            }
        }
    }
}

@Composable
private fun DownloadSectionHeader(
    section: DownloadSectionUiModel,
    inProgress: Boolean,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dynamicAccent = rememberFrostSoulDynamicAccent()
    val colors = FrostSoulTheme.colors
    val shape = RoundedCornerShape(22.dp)

    Box(
        modifier =
            modifier
                .clip(shape)
                .frostSoulTexturedGlass(shape = shape, tint = dynamicAccent)
                .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier =
                    Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(dynamicAccent.copy(alpha = 0.16f))
                        .border(0.9.dp, dynamicAccent.copy(alpha = 0.40f), RoundedCornerShape(14.dp)),
            ) {
                Icon(
                    painter = painterResource(section.mediaType.iconRes()),
                    contentDescription = null,
                    tint = dynamicAccent,
                    modifier = Modifier.size(24.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(section.mediaType.titleRes()),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface,
                )
                Text(
                    text =
                        if (inProgress) {
                            stringResource(
                                R.string.download_progress_summary,
                                section.percent,
                                formatFileSize(section.speedBytesPerSecond),
                            )
                        } else {
                            section.countText()
                        },
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (inProgress) {
                    PrimaryFilledIconButton(
                        icon = if (section.paused) R.drawable.play else R.drawable.pause,
                        contentDescription =
                            stringResource(
                                if (section.paused) R.string.resume_download else R.string.pause_download,
                            ),
                        accent = dynamicAccent,
                        onClick = if (section.paused) onResume else onPause,
                    )
                }
                PrimaryFilledIconButton(
                    icon = if (inProgress) R.drawable.close else R.drawable.delete,
                    contentDescription =
                        stringResource(if (inProgress) android.R.string.cancel else R.string.remove_download),
                    accent = dynamicAccent,
                    subtle = !inProgress,
                    onClick = onRemove,
                )
            }
        }
    }
}

@Composable
private fun DownloadEntry(
    entry: DownloadEntryUiModel,
    inProgress: Boolean,
    onOpen: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dynamicAccent = rememberFrostSoulDynamicAccent()
    val colors = FrostSoulTheme.colors
    val shape = RoundedCornerShape(20.dp)

    Box(
        modifier =
            modifier
                .clip(shape)
                .frostSoulGlass(shape = shape, tint = dynamicAccent)
                .clickable(onClick = onOpen)
                .padding(horizontal = 14.dp, vertical = 12.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            AsyncImage(
                model = entry.thumbnailUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                placeholder = painterResource(entry.placeholderIcon()),
                error = painterResource(entry.placeholderIcon()),
                modifier =
                    Modifier
                        .size(58.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .border(0.8.dp, colors.outline.copy(alpha = 0.35f), RoundedCornerShape(14.dp)),
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = entry.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                entry.supportingText?.let { supportingText ->
                    Text(
                        text = supportingText,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (inProgress) {
                    if (entry.failed) {
                        Text(
                            text = stringResource(R.string.download_failed_state),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = stringResource(R.string.download_progress_percent, entry.percent),
                            style = MaterialTheme.typography.labelMedium,
                            color = dynamicAccent,
                        )
                        Text(
                            text = stringResource(R.string.download_speed, formatFileSize(entry.speedBytesPerSecond)),
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.onSurfaceMuted,
                        )
                    }
                    LinearWavyProgressIndicator(
                        progress = { entry.progress },
                        modifier = Modifier.fillMaxWidth(),
                        color = dynamicAccent,
                        trackColor = dynamicAccent.copy(alpha = 0.22f),
                        amplitude = { if (entry.paused) 0f else 1f },
                    )
                } else if (entry.destinationRoute != null || entry.totalCount > 1) {
                    Text(
                        text = pluralStringResource(R.plurals.n_song, entry.totalCount, entry.totalCount),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceMuted,
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (!inProgress) {
                    entry.durationSeconds?.let { durationSeconds ->
                        Box(
                            modifier =
                                Modifier
                                    .clip(CircleShape)
                                    .background(colors.surfaceGlassStrong.copy(alpha = 0.72f))
                                    .border(0.7.dp, colors.outline.copy(alpha = 0.35f), CircleShape)
                                    .padding(horizontal = 10.dp, vertical = 5.dp),
                        ) {
                            Text(
                                text = makeTimeString(durationSeconds * 1_000L),
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onSurfaceMuted,
                            )
                        }
                    }
                } else {
                    PrimaryFilledIconButton(
                        icon = if (entry.paused) R.drawable.play else R.drawable.pause,
                        contentDescription =
                            stringResource(
                                if (entry.paused) R.string.resume_download else R.string.pause_download,
                            ),
                        accent = dynamicAccent,
                        onClick = if (entry.paused) onResume else onPause,
                    )
                }
                PrimaryFilledIconButton(
                    icon = if (inProgress) R.drawable.close else R.drawable.delete,
                    contentDescription =
                        stringResource(if (inProgress) android.R.string.cancel else R.string.remove_download),
                    accent = dynamicAccent,
                    subtle = !inProgress,
                    onClick = onRemove,
                )
            }
        }
    }
}

@Composable
private fun PrimaryFilledIconButton(
    icon: Int,
    contentDescription: String,
    accent: Color,
    subtle: Boolean = false,
    onClick: () -> Unit,
) {
    val contentTint =
        if (subtle) {
            FrostSoulTheme.colors.onSurfaceMuted
        } else if (accent.luminance() > 0.5f) {
            Color.Black
        } else {
            Color.White
        }
    Box(
        contentAlignment = Alignment.Center,
        modifier =
            Modifier
                .size(38.dp)
                .clip(CircleShape)
                .then(
                    if (subtle) {
                        Modifier
                            .background(FrostSoulTheme.colors.surfaceGlassStrong.copy(alpha = 0.7f))
                            .border(0.8.dp, FrostSoulTheme.colors.outline.copy(alpha = 0.35f), CircleShape)
                    } else {
                        Modifier.background(accent)
                    },
                )
                .clickable(onClick = onClick),
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = contentDescription,
            tint = contentTint,
            modifier = Modifier.size(18.dp),
        )
    }
}

@Composable
private fun DownloadSectionUiModel.countText(): String =
    when (mediaType) {
        DownloadMediaType.PLAYLIST -> pluralStringResource(R.plurals.n_playlist, entries.size, entries.size)
        DownloadMediaType.ALBUM -> pluralStringResource(R.plurals.n_album, entries.size, entries.size)
        DownloadMediaType.SONG -> pluralStringResource(R.plurals.n_song, entries.size, entries.size)
    }

private fun DownloadMediaType.titleRes(): Int =
    when (this) {
        DownloadMediaType.PLAYLIST -> R.string.playlists
        DownloadMediaType.ALBUM -> R.string.albums
        DownloadMediaType.SONG -> R.string.songs
    }

private fun DownloadMediaType.iconRes(): Int =
    when (this) {
        DownloadMediaType.PLAYLIST -> R.drawable.queue_music
        DownloadMediaType.ALBUM -> R.drawable.album
        DownloadMediaType.SONG -> R.drawable.music_note
    }

private fun DownloadEntryUiModel.placeholderIcon(): Int =
    when {
        destinationRoute?.startsWith("album/") == true -> R.drawable.album
        destinationRoute != null -> R.drawable.queue_music
        else -> R.drawable.music_note
    }

private fun DownloadLibraryScreenState.selectedTab(): DownloadLibraryTab =
    when (this) {
        is DownloadLibraryScreenState.Loading -> selectedTab
        is DownloadLibraryScreenState.Success -> selectedTab
        is DownloadLibraryScreenState.Empty -> selectedTab
        is DownloadLibraryScreenState.Error -> selectedTab
    }

private fun DownloadLibraryScreenState.query(): String =
    when (this) {
        is DownloadLibraryScreenState.Loading -> query
        is DownloadLibraryScreenState.Success -> query
        is DownloadLibraryScreenState.Empty -> query
        is DownloadLibraryScreenState.Error -> query
    }

private fun DownloadLibraryScreenState.isSearchActive(): Boolean =
    when (this) {
        is DownloadLibraryScreenState.Loading -> isSearchActive
        is DownloadLibraryScreenState.Success -> isSearchActive
        is DownloadLibraryScreenState.Empty -> isSearchActive
        is DownloadLibraryScreenState.Error -> isSearchActive
    }

private const val CONTENT_TYPE_SECTION_HEADER = "download_section_header"
private const val CONTENT_TYPE_DOWNLOAD_ENTRY = "download_entry"
private const val CONTENT_TYPE_SECTION_SPACER = "download_section_spacer"
