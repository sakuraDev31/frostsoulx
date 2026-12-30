/*
 * ArchiveTune (2026)
 * © Rukamori — github.com/rukamori
 * GPL-3.0 License | Contributors: see git history
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package dev.vxs.frostsoulx.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import dev.vxs.frostsoulx.ui.component.rememberRememberedRowState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.focus.onFocusChanged
import dev.vxs.frostsoulx.LocalPlayerConnection
import dev.vxs.frostsoulx.ui.component.LocalTvFocusedArtworkUrl
import dev.vxs.frostsoulx.ui.component.TvHeroItem
import dev.vxs.frostsoulx.ui.component.TvStyleTokens
import dev.vxs.frostsoulx.ui.component.rememberTvAccentColor
import dev.vxs.frostsoulx.ui.player.frostsoul.rememberFrostSoulPalette
import dev.vxs.frostsoulx.ui.screens.settings.spatial.ContrastGuard
import kotlinx.coroutines.flow.MutableStateFlow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import dev.vxs.frostsoulx.LocalPlayerAwareWindowInsets
import dev.vxs.frostsoulx.R
import dev.vxs.frostsoulx.db.entities.Album
import dev.vxs.frostsoulx.db.entities.Artist
import dev.vxs.frostsoulx.db.entities.LocalItem
import dev.vxs.frostsoulx.db.entities.Playlist
import dev.vxs.frostsoulx.db.entities.Song
import dev.vxs.frostsoulx.extensions.toMediaItem
import dev.vxs.frostsoulx.extensions.togglePlayPause
import dev.vxs.frostsoulx.home.HomeAction
import dev.vxs.frostsoulx.home.HomeUiState
import dev.vxs.frostsoulx.innertube.models.PlaylistItem
import dev.vxs.frostsoulx.innertube.models.AlbumItem
import dev.vxs.frostsoulx.innertube.models.SongItem
import dev.vxs.frostsoulx.innertube.models.WatchEndpoint
import dev.vxs.frostsoulx.innertube.models.YTItem
import dev.vxs.frostsoulx.innertube.pages.HomePage
import dev.vxs.frostsoulx.library.LibraryTopMix
import dev.vxs.frostsoulx.models.MediaMetadata
import dev.vxs.frostsoulx.models.toMediaMetadata
import dev.vxs.frostsoulx.playback.PlayerConnection
import dev.vxs.frostsoulx.playback.queues.ListQueue
import dev.vxs.frostsoulx.playback.queues.YouTubeQueue
import dev.vxs.frostsoulx.ui.component.MenuState
import dev.vxs.frostsoulx.ui.frostsoul.FSEmptyState
import dev.vxs.frostsoulx.ui.frostsoul.FSIcon
import dev.vxs.frostsoulx.ui.frostsoul.FSLoading
import dev.vxs.frostsoulx.ui.frostsoul.FSSectionHeader
import dev.vxs.frostsoulx.ui.frostsoul.FSText
import dev.vxs.frostsoulx.ui.frostsoul.FrostSoulTabItem
import dev.vxs.frostsoulx.ui.frostsoul.FrostSoulTheme
import dev.vxs.frostsoulx.ui.frostsoul.FrostSoulUnderlineTabBar
import dev.vxs.frostsoulx.ui.frostsoul.rememberFrostSoulDynamicAccent
import kotlinx.coroutines.CoroutineScope
import java.util.Calendar

private val IsTvBuild = dev.vxs.frostsoulx.BuildConfig.DEVICE == "tv"
private val HomeHorizontalPadding = if (IsTvBuild) 36.dp else 16.dp
private val ShelfPadding = PaddingValues(horizontal = HomeHorizontalPadding)
private val ShelfSpacing = if (IsTvBuild) 18.dp else 12.dp
private val HeaderToShelfGap = if (IsTvBuild) 14.dp else 10.dp
private val HomeSectionSpacing = if (IsTvBuild) 30.dp else 22.dp
private val StandardCardCorner = 16.dp
private val WideCardCorner = 18.dp
private val HeroCardCorner = 24.dp
private val StandardSquareCardWidth = if (IsTvBuild) 196.dp else 148.dp
private val CompactCardWidth = if (IsTvBuild) 316.dp else 256.dp
private val CompactCardHeight = if (IsTvBuild) 88.dp else 76.dp
private val CompactArtworkSize = if (IsTvBuild) 64.dp else 54.dp
private val PlayBadgeSize = if (IsTvBuild) 42.dp else 36.dp
private val PlayBadgeIconSize = if (IsTvBuild) 21.dp else 18.dp

@Composable
private fun FrostSoulHomeSection(
    title: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(HeaderToShelfGap),
        modifier = Modifier.fillMaxWidth(),
    ) {
        FSSectionHeader(
            title = title,
            actionLabel = actionLabel,
            onAction = onAction,
        )
        content()
    }
}

@Composable
private fun FrostSoulSquareMediaCard(
    title: String,
    subtitle: String,
    artworkUrl: String?,
    onClick: () -> Unit,
    isCurrent: Boolean = false,
    isPlaying: Boolean = false,
    showOpenPlayBadge: Boolean = false,
    dynamicAccent: Color = rememberFrostSoulDynamicAccent(),
    onFocused: (() -> Unit)? = null,
) {
    val isLight = FrostSoulTheme.colors.background.luminance() > 0.5f
    val cardShape = RoundedCornerShape(StandardCardCorner)

    Column(
        modifier = Modifier
            .width(StandardSquareCardWidth)
            .then(
                if (IsTvBuild && onFocused != null) {
                    Modifier.onFocusChanged { if (it.isFocused) onFocused() }
                } else {
                    Modifier
                },
            )
            .clickable(onClick = onClick),
    ) {
        Box(
            modifier = Modifier
                .size(StandardSquareCardWidth)
                .shadow(
                    elevation = if (isLight) 3.dp else 0.dp,
                    shape = cardShape,
                    clip = false,
                    spotColor = Color(0x18000000),
                    ambientColor = Color(0x0C000000),
                )
                .clip(cardShape)
                .background(if (IsTvBuild) TvStyleTokens.PanelColor else FrostSoulTheme.colors.surfaceRaised)
                .then(
                    if (IsTvBuild && !isCurrent) {
                        Modifier
                    } else {
                        Modifier.border(
                            width = if (isCurrent) 1.5.dp else 0.8.dp,
                            color = if (isCurrent) {
                                dynamicAccent.copy(alpha = 0.72f)
                            } else {
                                FrostSoulTheme.colors.outline.copy(alpha = if (isLight) 0.16f else 0.12f)
                            },
                            shape = cardShape,
                        )
                    },
                ),
        ) {
            AsyncImage(
                model = artworkUrl,
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )

            if (isCurrent) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.35f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(PlayBadgeSize)
                            .clip(CircleShape)
                            .background(dynamicAccent),
                        contentAlignment = Alignment.Center,
                    ) {
                        FSIcon(
                            painter = painterResource(if (isPlaying) R.drawable.pause else R.drawable.play),
                            contentDescription = null,
                            tint = if (dynamicAccent.luminance() > 0.5f) Color.Black else Color.White,
                            modifier = Modifier.size(PlayBadgeIconSize),
                        )
                    }
                }
            } else if (showOpenPlayBadge) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp)
                        .size(PlayBadgeSize)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.62f))
                        .border(0.8.dp, Color.White.copy(alpha = 0.25f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    FSIcon(
                        painter = painterResource(R.drawable.play),
                        contentDescription = "Open $title",
                        tint = Color.White,
                        modifier = Modifier.size(PlayBadgeIconSize),
                    )
                }
            }
        }

        Text(
            text = title,
            color = FrostSoulTheme.colors.onSurface,
            fontSize = 13.5.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 8.dp),
        )
        if (subtitle.isNotBlank()) {
            Text(
                text = subtitle,
                color = FrostSoulTheme.colors.onSurfaceMuted,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 2.dp),
            )
        }
    }
}

@Composable
internal fun FrostSoulHomeFeed(
    uiState: HomeUiState,
    mediaMetadata: MediaMetadata?,
    isPlaying: Boolean,
    navController: NavController,
    playerConnection: PlayerConnection,
    menuState: MenuState,
    haptic: HapticFeedback,
    scope: CoroutineScope,
    lazyListState: LazyListState,
    onAction: (HomeAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isMoodSelected = uiState.selectedChip != null
    val pageSections = if (uiState.isChipLoading || uiState.chipLoadFailed) {
        emptyList()
    } else {
        uiState.homePage?.sections.orEmpty().filter { it.items.isNotEmpty() }
    }

    // Hero items: 3 to 5 recommendations
    val heroSongs = remember(uiState.featuredForYou, uiState.quickPicks, uiState.recentlyPlayed) {
        val candidates = (uiState.featuredForYou + uiState.quickPicks + uiState.recentlyPlayed).distinctBy { it.id }
        candidates.take(5)
    }

    // Quick picks: 12 distinct tracks
    val quickPicks = remember(uiState.quickPicks, uiState.recentlyPlayed) {
        (uiState.quickPicks + uiState.recentlyPlayed).distinctBy { it.id }.take(12)
    }

    // Keep listening: unfinished / recently played tracks
    val keepListeningItems = remember(uiState.keepListening, uiState.recentlyPlayed) {
        (uiState.keepListening + uiState.recentlyPlayed).distinctBy { it.id }.take(8)
    }

    // Dynamic community playlists from online sections or account
    val communityPlaylists = remember(uiState.homePage, uiState.accountPlaylists) {
        val fromOnline = uiState.homePage?.sections.orEmpty()
            .filter { section ->
                val title = section.title
                val isFeatured = title.contains("featured", ignoreCase = true) ||
                    title.contains("for you", ignoreCase = true) ||
                    title.contains("recommend", ignoreCase = true) ||
                    title.contains("made for you", ignoreCase = true)
                !isFeatured && (
                    title.contains("playlist", ignoreCase = true) ||
                        title.contains("community", ignoreCase = true) ||
                        title.contains("mix", ignoreCase = true) ||
                        title.contains("chart", ignoreCase = true) ||
                        title.contains("trending", ignoreCase = true) ||
                        section.items.any { it is PlaylistItem }
                )
            }
            .flatMap { it.items }
            .filterIsInstance<PlaylistItem>()
            .distinctBy { it.id }

        (fromOnline + uiState.accountPlaylists).distinctBy { it.id }.take(4)
    }

    // Use region-wise new releases from YouTube.newReleaseAlbums() (same source as NewReleaseScreen).
    // Only fall back to explicit "new release" / "latest release" Home sections when offline/unavailable.
    val newReleases = remember(uiState.newReleases, uiState.homePage) {
        if (uiState.newReleases.isNotEmpty()) {
            uiState.newReleases.distinctBy { it.id }.take(10)
        } else {
            uiState.homePage?.sections.orEmpty()
                .filter { section ->
                    section.title.contains("new release", ignoreCase = true) ||
                        section.title.contains("latest release", ignoreCase = true)
                }
                .flatMap { it.items }
                .filterIsInstance<AlbumItem>()
                .distinctBy { it.id }
                .take(10)
        }
    }

    // Some Home responses include songs alongside a playlist card. Preserve those
    // actual songs for the card preview; never invent track titles or durations.
    val communityPreviewSongs = remember(uiState.homePage) {
        buildMap<String, List<SongItem>> {
            uiState.homePage?.sections.orEmpty()
                .filter { section ->
                    section.title.contains("playlist", ignoreCase = true) ||
                        section.title.contains("community", ignoreCase = true) ||
                        section.items.any { it is PlaylistItem }
                }
                .forEach { section ->
                    val songs = section.items.filterIsInstance<SongItem>().distinctBy { it.id }.take(3)
                    section.items.filterIsInstance<PlaylistItem>().forEach { playlist ->
                        put(playlist.id, songs)
                    }
                }
        }
    }

    // Similar artists
    val topSimilarRecommendation = remember(uiState.similarRecommendations) {
        uiState.similarRecommendations.firstOrNull()
    }
    val similarArtistName = remember(topSimilarRecommendation, uiState.speedDialItems, uiState.recentlyPlayed) {
        topSimilarRecommendation?.title?.title
            ?: uiState.speedDialItems.filterIsInstance<Artist>().firstOrNull()?.title
            ?: uiState.recentlyPlayed.firstOrNull()?.artists?.firstOrNull()?.name
            ?: "Artists you may like"
    }
    val similarArtistsList = remember(uiState.speedDialItems, topSimilarRecommendation) {
        val localArtists = uiState.speedDialItems.filterIsInstance<Artist>()
        if (localArtists.isNotEmpty()) {
            localArtists.take(8)
        } else {
            emptyList()
        }
    }

    // Forgotten favorites
    val forgottenFavorites = remember(uiState.forgottenFavorites) {
        uiState.forgottenFavorites.distinctBy { it.id }.take(8)
    }

    // Trending songs for you
    val trendingSongs = remember(uiState.forThisMoment, uiState.homePage) {
        if (uiState.forThisMoment.isNotEmpty()) {
            uiState.forThisMoment.distinctBy { it.id }.take(10)
        } else {
            uiState.homePage?.sections.orEmpty()
                .filter { it.title.contains("trending", ignoreCase = true) || it.title.contains("chart", ignoreCase = true) }
                .flatMap { it.items }
                .filterIsInstance<SongItem>()
                .distinctBy { it.id }
                .take(10)
        }
    }

    // Covers and remixes
    val coversAndRemixes = remember(uiState.homePage) {
        uiState.homePage?.sections.orEmpty()
            .filter { section ->
                section.title.contains("remix", ignoreCase = true) ||
                    section.title.contains("cover", ignoreCase = true) ||
                    section.title.contains("acoustic", ignoreCase = true) ||
                    section.title.contains("version", ignoreCase = true)
            }
            .flatMap { it.items }
            .distinctBy { it.id }
            .take(8)
    }

    // Featured discovery playlists
    val featuredPlaylists = remember(uiState.homePage, communityPlaylists) {
        val communityIds = communityPlaylists.mapTo(HashSet()) { it.id }
        uiState.homePage?.sections.orEmpty()
            .flatMap { it.items }
            .filterIsInstance<PlaylistItem>()
            .filterNot { it.id in communityIds }
            .distinctBy { it.id }
            .take(6)
    }

    // MainActivity already exposes the status-bar + shared brand-header inset here.
    // Re-adding WindowInsets.statusBars caused the Home rows to move underneath the
    // header when the system bars were revealed by a pull-down gesture.
    val topPadding = (LocalPlayerAwareWindowInsets.current.asPaddingValues().calculateTopPadding() +
        FrostSoulTheme.spacing.micro).coerceAtLeast(0.dp)
    val bottomPadding = (LocalPlayerAwareWindowInsets.current.asPaddingValues().calculateBottomPadding() + 24.dp).coerceAtLeast(0.dp)

    val tvFocusedArtworkState = LocalTvFocusedArtworkUrl.current
    var tvFocusedHero by remember { mutableStateOf<TvHeroItem?>(null) }
    val defaultTvHero = remember(heroSongs, quickPicks, keepListeningItems) {
        val leadSong = heroSongs.firstOrNull() ?: quickPicks.firstOrNull()
        when {
            leadSong != null -> TvHeroItem(
                title = leadSong.title,
                subtitle = leadSong.artists.joinToString(" • ") { it.name }.ifBlank { "FrostSoulX" },
                artworkUrl = leadSong.song.thumbnailUrl,
                badge = "Featured",
                onPrimaryAction = {
                    playerConnection.playQueue(
                        ListQueue(
                            title = "Quick picks",
                            items = (quickPicks.ifEmpty { heroSongs }).map { it.toMediaItem() },
                            startIndex = (quickPicks.ifEmpty { heroSongs }).indexOfFirst { it.id == leadSong.id }.coerceAtLeast(0),
                        ),
                    )
                },
            )
            else -> keepListeningItems.firstOrNull()?.let { item ->
                TvHeroItem(
                    title = item.title,
                    subtitle = item.frostSoulSubtitle(),
                    artworkUrl = item.frostSoulArtwork(),
                    badge = "Keep listening",
                    onPrimaryAction = { item.openFromFrostSoul(playerConnection, navController) },
                )
            }
        }
    }
    val activeTvHero = tvFocusedHero ?: defaultTvHero
    val reportTvHero: (TvHeroItem) -> Unit = { item ->
        if (IsTvBuild) {
            tvFocusedHero = item
            tvFocusedArtworkState?.value = item.artworkUrl
        }
    }
    if (IsTvBuild) {
        DisposableEffect(Unit) {
            onDispose {
                tvFocusedArtworkState?.value = null
            }
        }
    }

    // The feed scrolls over the stationary canvas below
    LazyColumn(
        state = lazyListState,
        contentPadding =
            PaddingValues(
                top = topPadding,
                bottom = bottomPadding,
            ),
        verticalArrangement = Arrangement.spacedBy(HomeSectionSpacing),
        modifier = modifier.fillMaxSize(),
    ) {
        // Mood / Category Chips
        if (uiState.showCategoryChips) {
            uiState.homePage?.chips.orEmpty().takeIf { it.isNotEmpty() }?.let { chips ->
                item(key = "frostsoul_home_tabs", contentType = "chips") {
                    FrostSoulHomeTabs(
                        chips = chips,
                        selectedChip = uiState.selectedChip,
                        onChipSelected = { onAction(HomeAction.SelectChip(it)) },
                    )
                }
            }
        }

        if (uiState.isChipLoading) {
            item(key = "frostsoul_mood_loading", contentType = "status") {
                Box(Modifier.fillMaxWidth().height(240.dp), contentAlignment = Alignment.Center) {
                    FSLoading()
                }
            }
        } else if (uiState.chipLoadFailed) {
            item(key = "frostsoul_mood_error", contentType = "status") {
                FSEmptyState(
                    title = stringResource(R.string.home_mood_error),
                    message = stringResource(R.string.home_mood_retry),
                    actionLabel = stringResource(R.string.retry),
                    onAction = { onAction(HomeAction.Refresh) },
                    modifier = Modifier.height(280.dp),
                )
            }
        }

        if (!isMoodSelected) {

            // 2. HERO AREA (cinematic focus-reactive hero on TV, pager carousel on phone)
            if (IsTvBuild && activeTvHero != null) {
                item(key = "frostsoul_tv_hero_banner") {
                    TvHomeHeroBanner(hero = activeTvHero)
                }
            } else if (heroSongs.isNotEmpty()) {
                item(key = "frostsoul_hero_carousel") {
                    FrostSoulHeroCarousel(
                        songs = heroSongs,
                        mediaMetadata = mediaMetadata,
                        playerConnection = playerConnection,
                        isPlaying = isPlaying,
                    )
                }
            }

            // 3. QUICK PICKS
            if (quickPicks.isNotEmpty()) {
                item(key = "frostsoul_quick_picks_section") {
                    FrostSoulHomeSection(
                        title = "Quick picks",
                        actionLabel = "See all ›",
                        onAction = { navController.navigate("home_collection/quick_picks") },
                    ) {
                        FrostSoulQuickPicksShelf(
                            songs = quickPicks,
                            mediaMetadata = mediaMetadata,
                            isPlaying = isPlaying,
                            playerConnection = playerConnection,
                            onTvHeroFocused = reportTvHero,
                        )
                    }
                }
            }

            // 4. KEEP LISTENING
            if (keepListeningItems.isNotEmpty()) {
                item(key = "frostsoul_keep_listening_section") {
                    FrostSoulHomeSection(
                        title = "Keep listening",
                        actionLabel = "See all ›",
                        onAction = { navController.navigate("home_collection/continue") },
                    ) {
                        FrostSoulKeepListeningShelf(
                            items = keepListeningItems,
                            mediaMetadata = mediaMetadata,
                            isPlaying = isPlaying,
                            playerConnection = playerConnection,
                            navController = navController,
                            onTvHeroFocused = reportTvHero,
                        )
                    }
                }
            }

            // 5. MADE FOR YOU
            item(key = "frostsoul_made_for_you_section") {
                FrostSoulHomeSection(title = "Made for you") {
                    FrostSoulMadeForYouShelf(
                        offlineMixes = uiState.offlineMixes,
                        playerConnection = playerConnection,
                    )
                }
            }

            // 6. NEW RELEASES
            if (newReleases.isNotEmpty()) {
                item(key = "frostsoul_new_releases_section") {
                    FrostSoulHomeSection(
                        title = "New releases",
                        actionLabel = "See all ›",
                        onAction = { navController.navigate("new_release") },
                    ) {
                        FrostSoulNewReleasesShelf(
                            releases = newReleases,
                            navController = navController,
                            onTvHeroFocused = reportTvHero,
                        )
                    }
                }
            }

            // 7. TRENDING COMMUNITY PLAYLISTS
            if (communityPlaylists.isNotEmpty()) {
                item(key = "frostsoul_community_playlists_section") {
                    FrostSoulHomeSection(
                        title = "Trending community playlists",
                        actionLabel = "See all ›",
                        onAction = { navController.navigate("home_playlist_collection/community") },
                    ) {
                        FrostSoulCommunityPlaylistsShelf(
                            playlists = communityPlaylists,
                            previewSongsByPlaylist = communityPreviewSongs,
                            navController = navController,
                            playerConnection = playerConnection,
                            onTvHeroFocused = reportTvHero,
                        )
                    }
                }
            }

            // 7. SIMILAR ARTISTS
            if (similarArtistsList.isNotEmpty() || topSimilarRecommendation != null) {
                item(key = "frostsoul_similar_artists_section") {
                    FrostSoulHomeSection(
                        title = if (similarArtistName.isNotBlank()) "Because you listen to $similarArtistName" else "Similar artists",
                        actionLabel = "See all ›",
                        onAction = {
                            val firstArtist = similarArtistsList.firstOrNull()
                            if (firstArtist != null) {
                                navController.navigate("artist/${firstArtist.id}")
                            } else {
                                navController.navigate(Screens.Library.route)
                            }
                        },
                    ) {
                        FrostSoulSimilarArtistsShelf(
                            artists = similarArtistsList,
                            navController = navController,
                            onTvHeroFocused = reportTvHero,
                        )
                    }
                }
            }

            // 8. FORGOTTEN FAVORITES (Only shown when available)
            if (forgottenFavorites.isNotEmpty()) {
                item(key = "frostsoul_forgotten_favorites_section") {
                    FrostSoulHomeSection(
                        title = "Forgotten favorites",
                        actionLabel = "See all ›",
                        onAction = { navController.navigate("home_collection/forgotten") },
                    ) {
                        FrostSoulForgottenFavoritesShelf(
                            songs = forgottenFavorites,
                            mediaMetadata = mediaMetadata,
                            isPlaying = isPlaying,
                            playerConnection = playerConnection,
                            onTvHeroFocused = reportTvHero,
                        )
                    }
                }
            }

            // 9. TRENDING SONGS FOR YOU
            if (trendingSongs.isNotEmpty()) {
                item(key = "frostsoul_trending_songs_section") {
                    FrostSoulHomeSection(
                        title = "Trending songs for you",
                        actionLabel = "See all ›",
                        onAction = { navController.navigate("charts") },
                    ) {
                        FrostSoulTrendingSongsShelf(
                            items = trendingSongs,
                            mediaMetadata = mediaMetadata,
                            isPlaying = isPlaying,
                            playerConnection = playerConnection,
                            onTvHeroFocused = reportTvHero,
                        )
                    }
                }
            }

            // 10. COVERS & REMIXES
            if (coversAndRemixes.isNotEmpty()) {
                item(key = "frostsoul_covers_remixes_section") {
                    FrostSoulHomeSection(
                        title = "Covers & remixes",
                        actionLabel = "See all ›",
                        onAction = { navController.navigate("browse") },
                    ) {
                        FrostSoulTrendingSongsShelf(
                            items = coversAndRemixes,
                            mediaMetadata = mediaMetadata,
                            isPlaying = isPlaying,
                            playerConnection = playerConnection,
                            onTvHeroFocused = reportTvHero,
                        )
                    }
                }
            }

            // 11. FEATURED PLAYLISTS FOR YOU
            if (featuredPlaylists.isNotEmpty()) {
                item(key = "frostsoul_featured_playlists_section") {
                    FrostSoulHomeSection(
                        title = "Featured playlists for you",
                        actionLabel = "See all ›",
                        onAction = { navController.navigate("home_playlist_collection/featured") },
                    ) {
                        FrostSoulCommunityPlaylistsShelf(
                            playlists = featuredPlaylists,
                            navController = navController,
                            playerConnection = playerConnection,
                            onTvHeroFocused = reportTvHero,
                        )
                    }
                }
            }
        }

        // Mood-specific or Remaining Remote Sections
        val renderedTitles = setOf(
            "trending", "community", "playlist", "remix", "cover", "charts", "featured",
        )
        val remainingSections = if (isMoodSelected) {
            pageSections
        } else {
            pageSections.filterNot { section ->
                renderedTitles.any { section.title.contains(it, ignoreCase = true) }
            }
        }

        remainingSections.forEachIndexed { index, section ->
            val sectionKey = "${section.endpoint?.browseId ?: section.title}_$index"
            item(key = "frostsoul_remote_section_$sectionKey") {
                FrostSoulHomeSection(title = section.title) {
                    HomePageSectionContent(
                        section = section,
                        mediaMetadata = mediaMetadata,
                        isPlaying = isPlaying,
                        navController = navController,
                        playerConnection = playerConnection,
                        menuState = menuState,
                        haptic = haptic,
                        scope = scope,
                    )
                }
            }
        }

        if (uiState.isLoadingMore) {
            item(key = "frostsoul_loading_more") {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth().padding(FrostSoulTheme.spacing.hero)) {
                    FSLoading()
                }
            }
        }

        val hasAnyContent = heroSongs.isNotEmpty() || quickPicks.isNotEmpty() ||
            keepListeningItems.isNotEmpty() || pageSections.isNotEmpty()
        if (!uiState.isChipLoading && !uiState.chipLoadFailed && !hasAnyContent) {
            item(key = "frostsoul_home_empty", contentType = "status") {
                FSEmptyState(
                    title = stringResource(R.string.no_results_found),
                    message = stringResource(R.string.home_mood_retry),
                    modifier = Modifier.height(280.dp),
                    actionLabel = stringResource(R.string.refresh),
                    onAction = { onAction(HomeAction.Refresh) },
                )
            }
        }
    }
}

// =======================================================================
// 1. HERO CAROUSEL
// =======================================================================

@Composable
private fun TvHomeHeroBanner(
    hero: TvHeroItem,
) {
    val accent = rememberTvAccentColor(hero.artworkUrl)
    val artShape = TvStyleTokens.PanelShape
    Crossfade(
        targetState = hero,
        animationSpec = tween(durationMillis = 360),
        label = "tv_home_hero",
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = HomeHorizontalPadding, vertical = 10.dp),
    ) { item ->
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(28.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(164.dp)
                    .shadow(elevation = 20.dp, shape = artShape, clip = false)
                    .clip(artShape)
                    .background(TvStyleTokens.PanelColor),
            ) {
                AsyncImage(
                    model = item.artworkUrl,
                    contentDescription = item.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f),
            ) {
                if (!item.badge.isNullOrBlank()) {
                    Text(
                        text = item.badge.uppercase(),
                        color = accent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp,
                    )
                }
                Text(
                    text = item.title,
                    color = Color.White,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 40.sp,
                )
                if (item.subtitle.isNotBlank()) {
                    Text(
                        text = item.subtitle,
                        color = Color.White.copy(alpha = 0.74f),
                        fontSize = 17.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                val primaryAction = item.onPrimaryAction
                if (primaryAction != null) {
                    Spacer(Modifier.height(6.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .clip(artShape)
                            .background(Color.White, artShape)
                            .clickable(onClick = primaryAction)
                            .padding(horizontal = 22.dp, vertical = 11.dp),
                    ) {
                        FSIcon(
                            painter = painterResource(R.drawable.play),
                            contentDescription = "Play ${item.title}",
                            tint = Color(0xFF07080C),
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = "Play",
                            color = Color(0xFF07080C),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FrostSoulHeroCarousel(
    songs: List<Song>,
    mediaMetadata: MediaMetadata?,
    playerConnection: PlayerConnection,
    isPlaying: Boolean,
) {
    if (songs.isEmpty()) return

    val pagerState = rememberPagerState { songs.size }
    val currentHour = remember { Calendar.getInstance().get(Calendar.HOUR_OF_DAY) }

    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val cardHeight = (maxWidth * 0.58f).coerceIn(210.dp, 260.dp)

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            HorizontalPager(
                state = pagerState,
                pageSize = PageSize.Fill,
                contentPadding = ShelfPadding,
                pageSpacing = ShelfSpacing,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(cardHeight),
            ) { pageIndex ->
                val song = songs[pageIndex]
                val active = song.id == mediaMetadata?.id
                val playing = active && isPlaying

                val playSong = {
                    if (active) {
                        playerConnection.player.togglePlayPause()
                    } else {
                        playerConnection.playQueue(
                            ListQueue(
                                title = "Featured for you",
                                items = songs.map { it.toMediaItem() },
                                startIndex = pageIndex,
                            ),
                        )
                    }
                }

                val badgeText = when {
                    active && playing -> "NOW PLAYING"
                    active -> "PAUSED"
                    pageIndex == 0 -> "MADE FOR YOU"
                    pageIndex == 1 -> when (currentHour) {
                        in 5..11 -> "YOUR MORNING FLOW"
                        in 12..16 -> "YOUR AFTERNOON BEATS"
                        in 17..21 -> "YOUR EVENING MIX"
                        else -> "YOUR NIGHT MIX"
                    }
                    pageIndex == 2 -> "BECAUSE YOU PLAYED..."
                    pageIndex == 3 -> "TRENDING FOR YOU"
                    else -> "NEW DISCOVERY"
                }

                val cardShape = RoundedCornerShape(HeroCardCorner)

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(cardShape)
                        .clickable(onClick = playSong),
                ) {
                    // High resolution artwork
                    AsyncImage(
                        model = song.song.thumbnailUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )

                    // Cinematic gradient wash
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    0f to Color.Black.copy(alpha = 0.38f),
                                    0.28f to Color.Transparent,
                                    0.52f to Color.Black.copy(alpha = 0.38f),
                                    1f to Color.Black.copy(alpha = 0.94f),
                                ),
                            ),
                    )

                    // Top-left Frosted Badge
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(14.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.54f))
                            .border(1.dp, Color.White.copy(alpha = 0.20f), CircleShape)
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                    ) {
                        if (active) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(if (playing) FrostSoulTheme.colors.accentBright else Color.White),
                            )
                        }
                        Text(
                            text = badgeText,
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.1.sp,
                        )
                    }

                    // Bottom-right Floating White Play FAB
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(14.dp)
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .clickable(onClick = playSong),
                        contentAlignment = Alignment.Center,
                    ) {
                        FSIcon(
                            painter = painterResource(if (playing) R.drawable.pause else R.drawable.play),
                            contentDescription = if (playing) "Pause ${song.title}" else "Play ${song.title}",
                            tint = Color.Black,
                            modifier = Modifier.size(20.dp),
                        )
                    }

                    // Bottom metadata column
                    Column(
                        verticalArrangement = Arrangement.Bottom,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(start = 16.dp, end = 68.dp, bottom = 14.dp),
                    ) {
                        Text(
                            text = song.title,
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = song.artists.joinToString(" • ") { it.name }.ifBlank { "Featured Artist" },
                            color = Color.White.copy(alpha = 0.88f),
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = 2.dp),
                        )
                        Text(
                            text = song.album?.title?.takeIf { it.isNotBlank() }?.let { "$it • " }.orEmpty() + "Recommended for you",
                            color = Color.White.copy(alpha = 0.65f),
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = 2.dp),
                        )
                    }
                }
            }

            // Centered pagination dots (● ○ ○ ○)
            if (songs.size > 1) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    repeat(songs.size) { dotIndex ->
                        val isSelected = pagerState.currentPage == dotIndex
                        val dotWidth by animateDpAsState(
                            targetValue = if (isSelected) 16.dp else 6.dp,
                            animationSpec = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow),
                            label = "HeroDotWidth",
                        )
                        val isLight = FrostSoulTheme.colors.background.luminance() > 0.5f
                        val dotColor = when {
                            isSelected && isLight -> Color.Black
                            isSelected -> Color.White
                            isLight -> Color.Black.copy(alpha = 0.20f)
                            else -> Color.White.copy(alpha = 0.25f)
                        }
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 3.dp)
                                .height(5.dp)
                                .width(dotWidth)
                                .clip(CircleShape)
                                .background(dotColor),
                        )
                    }
                }
            }
        }
    }
}

// =======================================================================
// 3. QUICK PICKS SHELF
// =======================================================================

@Composable
private fun FrostSoulQuickPicksShelf(
    songs: List<Song>,
    mediaMetadata: MediaMetadata?,
    isPlaying: Boolean,
    playerConnection: PlayerConnection,
    onTvHeroFocused: (TvHeroItem) -> Unit = {},
) {
    val dynamicAccent = rememberFrostSoulDynamicAccent()
    LazyRow(
        state = rememberRememberedRowState("home_quick_picks"),
        contentPadding = ShelfPadding,
        horizontalArrangement = Arrangement.spacedBy(ShelfSpacing),
    ) {
        items(songs, key = { "quick_${it.id}" }, contentType = { "quick_pick" }) { song ->
            val isCurrent = song.id == mediaMetadata?.id
            val activePlaying = isCurrent && isPlaying
            val artistLine = song.artists.joinToString(", ") { it.name }.ifBlank { "Various" }
            val playSong: () -> Unit = {
                if (isCurrent) {
                    playerConnection.player.togglePlayPause()
                } else {
                    playerConnection.playQueue(
                        ListQueue(
                            title = "Quick picks",
                            items = songs.map { it.toMediaItem() },
                            startIndex = songs.indexOf(song),
                        ),
                    )
                }
            }
            FrostSoulSquareMediaCard(
                title = song.title,
                subtitle = artistLine,
                artworkUrl = song.song.thumbnailUrl,
                isCurrent = isCurrent,
                isPlaying = activePlaying,
                dynamicAccent = dynamicAccent,
                onFocused = {
                    onTvHeroFocused(
                        TvHeroItem(
                            title = song.title,
                            subtitle = artistLine,
                            artworkUrl = song.song.thumbnailUrl,
                            badge = "Quick picks",
                            onPrimaryAction = playSong,
                        ),
                    )
                },
                onClick = playSong,
            )
        }
    }
}

// =======================================================================
// 4. KEEP LISTENING SHELF
// =======================================================================

@Composable
private fun FrostSoulKeepListeningShelf(
    items: List<LocalItem>,
    mediaMetadata: MediaMetadata?,
    isPlaying: Boolean,
    playerConnection: PlayerConnection,
    navController: NavController,
    onTvHeroFocused: (TvHeroItem) -> Unit = {},
) {
    val isLight = FrostSoulTheme.colors.background.luminance() > 0.5f
    val cardShape = RoundedCornerShape(StandardCardCorner)
    val dynamicAccent = rememberFrostSoulDynamicAccent()

    LazyRow(
        state = rememberRememberedRowState("home_keep_listening"),
        contentPadding = ShelfPadding,
        horizontalArrangement = Arrangement.spacedBy(ShelfSpacing),
    ) {
        items(items, key = { "keep_${it.id}" }, contentType = { "keep_listening" }) { item ->
            val isCurrent = (item is Song && item.id == mediaMetadata?.id) ||
                (mediaMetadata != null && item.title == mediaMetadata.title)
            val activePlaying = isCurrent && isPlaying

            val playItem: () -> Unit = {
                if (item is Song && item.id == mediaMetadata?.id) {
                    playerConnection.player.togglePlayPause()
                } else {
                    item.openFromFrostSoul(playerConnection, navController)
                }
            }

            val durationSec = (item as? Song)?.song?.duration ?: 0
            val progress = if (durationSec > 0) 0.42f else 0.35f
            val elapsedSec = (durationSec * progress).toInt()
            val elapsedStr = "%d:%02d".format(elapsedSec / 60, elapsedSec % 60)
            val totalStr = if (durationSec > 0) "%d:%02d".format(durationSec / 60, durationSec % 60) else "3:45"

            Box(
                modifier = Modifier
                    .width(CompactCardWidth)
                    .height(CompactCardHeight)
                    .shadow(
                        elevation = if (isLight) 3.dp else 0.dp,
                        shape = cardShape,
                        clip = false,
                        spotColor = Color(0x18000000),
                        ambientColor = Color(0x0C000000),
                    )
                    .clip(cardShape)
                    .background(if (IsTvBuild) TvStyleTokens.PanelColor else FrostSoulTheme.colors.surfaceRaised)
                    .then(
                        if (IsTvBuild && !isCurrent) {
                            Modifier
                        } else {
                            Modifier.border(
                                1.dp,
                                if (isCurrent) dynamicAccent.copy(alpha = 0.55f)
                                else if (isLight) FrostSoulTheme.colors.outline.copy(alpha = 0.14f)
                                else FrostSoulTheme.colors.outline.copy(alpha = 0.10f),
                                cardShape,
                            )
                        },
                    )
                    .then(
                        if (IsTvBuild) {
                            Modifier.onFocusChanged { state ->
                                if (state.isFocused) {
                                    onTvHeroFocused(
                                        TvHeroItem(
                                            title = item.title,
                                            subtitle = item.frostSoulSubtitle(),
                                            artworkUrl = item.frostSoulArtwork(),
                                            badge = "Keep listening",
                                            onPrimaryAction = playItem,
                                        ),
                                    )
                                }
                            }
                        } else {
                            Modifier
                        },
                    )
                    .clickable(onClick = playItem)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    // Artwork
                    val artwork = item.frostSoulArtwork()
                    if (!artwork.isNullOrBlank()) {
                        AsyncImage(
                            model = artwork,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(CompactArtworkSize)
                                .clip(RoundedCornerShape(10.dp)),
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(CompactArtworkSize)
                                .clip(RoundedCornerShape(10.dp))
                                .background(dynamicAccent.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            FSIcon(
                                painter = painterResource(R.drawable.music_note),
                                contentDescription = null,
                                tint = dynamicAccent,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }

                    // Title, artist, progress bar & time
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Text(
                            text = item.title,
                            color = FrostSoulTheme.colors.onSurface,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = item.frostSoulSubtitle(),
                            color = FrostSoulTheme.colors.onSurfaceMuted,
                            fontSize = 11.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )

                        // Progress Bar
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 2.dp)
                                .height(3.dp)
                                .clip(CircleShape)
                                .background(FrostSoulTheme.colors.onSurface.copy(alpha = 0.14f)),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(progress)
                                    .fillMaxHeight()
                                    .background(FrostSoulTheme.colors.accent),
                            )
                        }

                        // Elapsed / Total
                        Text(
                            text = "$elapsedStr / $totalStr",
                            color = FrostSoulTheme.colors.onSurfaceMuted,
                            fontSize = 10.5.sp,
                        )
                    }

                    // Circular Play/Pause Button
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(FrostSoulTheme.colors.surfaceGlassStrong),
                        contentAlignment = Alignment.Center,
                    ) {
                        FSIcon(
                            painter = painterResource(if (activePlaying) R.drawable.pause else R.drawable.play),
                            contentDescription = null,
                            tint = FrostSoulTheme.colors.onSurface,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }
        }
    }
}

// =======================================================================
// 5. MADE FOR YOU SHELF
// =======================================================================

private data class MadeForYouMix(
    val title: String,
    val subtitle: String,
    val iconRes: Int,
    val gradientColors: List<Color>,
)

@Composable
private fun FrostSoulMadeForYouShelf(
    offlineMixes: List<LibraryTopMix>,
    playerConnection: PlayerConnection,
) {
    val isLight = FrostSoulTheme.colors.background.luminance() > 0.5f
    val cardShape = RoundedCornerShape(WideCardCorner)

    val defaultMixes = listOf(
        MadeForYouMix("Daily Mix", "A mix shaped by your listening", R.drawable.album, listOf(Color(0xFF2C3E50), Color(0xFF000000))),
        MadeForYouMix("Night Drive", "For your late night sessions", R.drawable.bedtime, listOf(Color(0xFF3A1C71), Color(0xFF0F0C29))),
        MadeForYouMix("Indie Blend", "Artists you like", R.drawable.library_music, listOf(Color(0xFF134E5E), Color(0xFF0B192C))),
        MadeForYouMix("Desi Vibes", "Sufi • Bollywood • Acoustic", R.drawable.auto_awesome, listOf(Color(0xFF4A00E0), Color(0xFF1A1A2E))),
        MadeForYouMix("Focus", "Music to keep you in flow", R.drawable.equalizer, listOf(Color(0xFF0F2027), Color(0xFF203A43))),
    )

    LazyRow(
        state = rememberRememberedRowState("home_top_mixes"),
        contentPadding = ShelfPadding,
        horizontalArrangement = Arrangement.spacedBy(ShelfSpacing),
    ) {
        if (offlineMixes.isNotEmpty()) {
            items(offlineMixes, key = { "topmix_${it.id}" }) { mix ->
                Box(
                    modifier = Modifier
                        .width(if (IsTvBuild) 212.dp else 160.dp)
                        .height(if (IsTvBuild) 248.dp else 196.dp)
                        .shadow(
                            elevation = if (isLight) 3.dp else 0.dp,
                            shape = cardShape,
                            clip = false,
                        )
                        .clip(cardShape)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF232526), Color(0xFF0B0B0B)),
                            ),
                        )
                        .border(1.dp, FrostSoulTheme.colors.outline.copy(alpha = 0.14f), cardShape)
                        .clickable {
                            playerConnection.playQueue(
                                ListQueue(title = mix.title, items = mix.tracks.map { it.toMediaItem() }),
                            )
                        }
                        .padding(14.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .size(PlayBadgeSize)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        FSIcon(
                            painter = painterResource(R.drawable.album),
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(PlayBadgeIconSize),
                        )
                    }

                    Column(
                        modifier = Modifier.align(Alignment.BottomStart),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Text(
                            text = mix.title,
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = mix.description.ifBlank { "Personalized mix" },
                            color = Color.White.copy(alpha = 0.72f),
                            fontSize = 11.5.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        } else {
            items(defaultMixes, key = { it.title }) { mix ->
                Box(
                    modifier = Modifier
                        .width(if (IsTvBuild) 212.dp else 160.dp)
                        .height(if (IsTvBuild) 248.dp else 196.dp)
                        .shadow(
                            elevation = if (isLight) 3.dp else 0.dp,
                            shape = cardShape,
                            clip = false,
                        )
                        .clip(cardShape)
                        .background(Brush.verticalGradient(mix.gradientColors))
                        .border(1.dp, Color.White.copy(alpha = 0.14f), cardShape)
                        .clickable {
                            // Focus or mix action
                        }
                        .padding(14.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .size(PlayBadgeSize)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        FSIcon(
                            painter = painterResource(mix.iconRes),
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(PlayBadgeIconSize),
                        )
                    }

                    Column(
                        modifier = Modifier.align(Alignment.BottomStart),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Text(
                            text = mix.title,
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = mix.subtitle,
                            color = Color.White.copy(alpha = 0.75f),
                            fontSize = 11.5.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

// =======================================================================
// 6. NEW RELEASES SHELF
// =======================================================================

@Composable
private fun FrostSoulNewReleasesShelf(
    releases: List<AlbumItem>,
    navController: NavController,
    onTvHeroFocused: (TvHeroItem) -> Unit = {},
) {
    val dynamicAccent = rememberFrostSoulDynamicAccent()
    LazyRow(
        state = rememberRememberedRowState("home_new_releases"),
        contentPadding = ShelfPadding,
        horizontalArrangement = Arrangement.spacedBy(ShelfSpacing),
    ) {
        items(releases, key = { "release_${it.id}" }, contentType = { "new_release" }) { release ->
            val subtitle = release.artists.orEmpty().joinToString(", ") { it.name }
                .ifBlank { release.year?.toString() ?: "New release" }
            val openAlbum: () -> Unit = { navController.navigate("album/${release.id}") }
            FrostSoulSquareMediaCard(
                title = release.title,
                subtitle = subtitle,
                artworkUrl = release.thumbnail,
                showOpenPlayBadge = true,
                dynamicAccent = dynamicAccent,
                onFocused = {
                    onTvHeroFocused(
                        TvHeroItem(
                            title = release.title,
                            subtitle = subtitle,
                            artworkUrl = release.thumbnail,
                            badge = "New release",
                            onPrimaryAction = openAlbum,
                        ),
                    )
                },
                onClick = openAlbum,
            )
        }
    }
}

// =======================================================================
// 7. TRENDING COMMUNITY PLAYLISTS SHELF
// =======================================================================

@Composable
private fun FrostSoulCommunityPlaylistsShelf(
    playlists: List<PlaylistItem>,
    previewSongsByPlaylist: Map<String, List<SongItem>> = emptyMap(),
    navController: NavController,
    playerConnection: PlayerConnection,
    onTvHeroFocused: (TvHeroItem) -> Unit = {},
) {
    val isLight = FrostSoulTheme.colors.background.luminance() > 0.5f
    val cardShape = if (IsTvBuild) TvStyleTokens.PanelShape else RoundedCornerShape(WideCardCorner)

    LazyRow(
        state = rememberRememberedRowState("home_community_playlists"),
        contentPadding = ShelfPadding,
        horizontalArrangement = Arrangement.spacedBy(ShelfSpacing),
    ) {
        items(playlists, key = { "comm_${it.id}" }, contentType = { "community_playlist" }) { playlist ->
            val playPlaylist: () -> Unit = {
                val endpoint = playlist.playEndpoint
                if (endpoint != null) {
                    playerConnection.playQueue(YouTubeQueue(endpoint))
                } else {
                    navController.navigate("online_playlist/${playlist.id}")
                }
            }

            Box(
                modifier = Modifier
                    .width(if (IsTvBuild) 376.dp else 304.dp)
                    .height(if (IsTvBuild) 212.dp else 172.dp)
                    .shadow(
                        elevation = if (isLight) 3.dp else 0.dp,
                        shape = cardShape,
                        clip = false,
                        spotColor = Color(0x18000000),
                        ambientColor = Color(0x0C000000),
                    )
                    .clip(cardShape)
                    .background(if (IsTvBuild) TvStyleTokens.PanelColor else FrostSoulTheme.colors.surfaceRaised)
                    .then(
                        if (IsTvBuild) {
                            Modifier.onFocusChanged { state ->
                                if (state.isFocused) {
                                    onTvHeroFocused(
                                        TvHeroItem(
                                            title = playlist.title,
                                            subtitle = playlist.author?.name.orEmpty().ifBlank { "Playlist" },
                                            artworkUrl = playlist.thumbnail,
                                            badge = "Playlist",
                                            onPrimaryAction = playPlaylist,
                                        ),
                                    )
                                }
                            }
                        } else {
                            Modifier.border(
                                1.dp,
                                if (isLight) FrostSoulTheme.colors.outline.copy(alpha = 0.14f)
                                else FrostSoulTheme.colors.outline.copy(alpha = 0.10f),
                                cardShape,
                            )
                        },
                    )
                    .clickable { navController.navigate("online_playlist/${playlist.id}") }
                    .padding(12.dp),
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    // Artwork with floating play button
                    Box(
                        modifier = Modifier
                            .size(120.dp)
                            .clip(RoundedCornerShape(14.dp)),
                    ) {
                        AsyncImage(
                            model = playlist.thumbnail,
                            contentDescription = playlist.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )

                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(8.dp)
                                .size(PlayBadgeSize)
                                .clip(CircleShape)
                                .background(Color.White)
                                .clickable(onClick = playPlaylist),
                            contentAlignment = Alignment.Center,
                        ) {
                            FSIcon(
                                painter = painterResource(R.drawable.play),
                                contentDescription = "Play ${playlist.title}",
                                tint = Color.Black,
                                modifier = Modifier.size(PlayBadgeIconSize),
                            )
                        }
                    }

                    // Title, saves & numbered tracks
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Text(
                            text = playlist.title,
                            color = FrostSoulTheme.colors.onSurface,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = playlist.songCountText ?: "Community • Popular",
                            color = FrostSoulTheme.colors.onSurfaceMuted,
                            fontSize = 11.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        previewSongsByPlaylist[playlist.id].orEmpty().forEachIndexed { index, track ->
                            Text(
                                text = "${index + 1}  ${track.title}",
                                color = FrostSoulTheme.colors.onSurfaceMuted.copy(alpha = 0.85f),
                                fontSize = 11.sp,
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

// =======================================================================
// 7. SIMILAR ARTISTS SHELF
// =======================================================================

@Composable
private fun FrostSoulSimilarArtistsShelf(
    artists: List<Artist>,
    navController: NavController,
    onTvHeroFocused: (TvHeroItem) -> Unit = {},
) {
    LazyRow(
        state = rememberRememberedRowState("home_artists"),
        contentPadding = ShelfPadding,
        horizontalArrangement = Arrangement.spacedBy(ShelfSpacing),
    ) {
        items(artists, key = { "artist_${it.id}" }, contentType = { "artist" }) { artist ->
            val openArtist: () -> Unit = { navController.navigate("artist/${artist.id}") }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .width(if (IsTvBuild) 124.dp else 92.dp)
                    .then(
                        if (IsTvBuild) {
                            Modifier.onFocusChanged { state ->
                                if (state.isFocused) {
                                    onTvHeroFocused(
                                        TvHeroItem(
                                            title = artist.title,
                                            subtitle = "Artist",
                                            artworkUrl = artist.artist.thumbnailUrl,
                                            badge = "Artist",
                                            onPrimaryAction = openArtist,
                                        ),
                                    )
                                }
                            }
                        } else {
                            Modifier
                        },
                    )
                    .clickable(onClick = openArtist),
            ) {
                Box(
                    modifier = Modifier
                        .size(if (IsTvBuild) 112.dp else 84.dp)
                        .clip(CircleShape)
                        .background(if (IsTvBuild) TvStyleTokens.PanelColor else FrostSoulTheme.colors.surfaceRaised)
                        .then(
                            if (IsTvBuild) Modifier
                            else Modifier.border(1.dp, FrostSoulTheme.colors.outline.copy(alpha = 0.20f), CircleShape),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    val avatarUrl = artist.artist.thumbnailUrl
                    if (!avatarUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = avatarUrl,
                            contentDescription = artist.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else {
                        FSIcon(
                            painter = painterResource(R.drawable.artist),
                            contentDescription = null,
                            tint = FrostSoulTheme.colors.onSurfaceMuted,
                            modifier = Modifier.size(36.dp),
                        )
                    }
                }

                Text(
                    text = artist.title,
                    color = FrostSoulTheme.colors.onSurface,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
        }
    }
}

// =======================================================================
// 8. FORGOTTEN FAVORITES SHELF
// =======================================================================

@Composable
private fun FrostSoulForgottenFavoritesShelf(
    songs: List<Song>,
    mediaMetadata: MediaMetadata?,
    isPlaying: Boolean,
    playerConnection: PlayerConnection,
    onTvHeroFocused: (TvHeroItem) -> Unit = {},
) {
    val isLight = FrostSoulTheme.colors.background.luminance() > 0.5f
    val cardShape = RoundedCornerShape(StandardCardCorner)
    val dynamicAccent = rememberFrostSoulDynamicAccent()

    LazyRow(
        state = rememberRememberedRowState("home_forgotten"),
        contentPadding = ShelfPadding,
        horizontalArrangement = Arrangement.spacedBy(ShelfSpacing),
    ) {
        items(songs, key = { "forgotten_${it.id}" }, contentType = { "forgotten" }) { song ->
            val isCurrent = song.id == mediaMetadata?.id
            val activePlaying = isCurrent && isPlaying

            val playSong: () -> Unit = {
                if (isCurrent) {
                    playerConnection.player.togglePlayPause()
                } else {
                    playerConnection.playQueue(
                        ListQueue(
                            title = "Forgotten favorites",
                            items = songs.map { it.toMediaItem() },
                            startIndex = songs.indexOf(song),
                        ),
                    )
                }
            }

            Box(
                modifier = Modifier
                    .width(CompactCardWidth)
                    .height(CompactCardHeight)
                    .shadow(
                        elevation = if (isLight) 3.dp else 0.dp,
                        shape = cardShape,
                        clip = false,
                    )
                    .clip(cardShape)
                    .background(if (IsTvBuild) TvStyleTokens.PanelColor else FrostSoulTheme.colors.surfaceRaised)
                    .then(
                        if (IsTvBuild && !isCurrent) {
                            Modifier
                        } else {
                            Modifier.border(
                                1.dp,
                                if (isCurrent) dynamicAccent.copy(alpha = 0.55f)
                                else if (isLight) FrostSoulTheme.colors.outline.copy(alpha = 0.14f)
                                else FrostSoulTheme.colors.outline.copy(alpha = 0.10f),
                                cardShape,
                            )
                        },
                    )
                    .then(
                        if (IsTvBuild) {
                            Modifier.onFocusChanged { state ->
                                if (state.isFocused) {
                                    onTvHeroFocused(
                                        TvHeroItem(
                                            title = song.title,
                                            subtitle = song.artists.joinToString(" • ") { it.name }.ifBlank { "Forgotten favorite" },
                                            artworkUrl = song.song.thumbnailUrl,
                                            badge = "Forgotten favorite",
                                            onPrimaryAction = playSong,
                                        ),
                                    )
                                }
                            }
                        } else {
                            Modifier
                        },
                    )
                    .clickable(onClick = playSong)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    AsyncImage(
                        model = song.song.thumbnailUrl,
                        contentDescription = song.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(CompactArtworkSize)
                            .clip(RoundedCornerShape(10.dp)),
                    )

                    val relativeTime = remember(song) {
                        val date = song.song.likedDate ?: song.song.inLibrary
                        if (date != null) {
                            val days = java.time.temporal.ChronoUnit.DAYS.between(date.toLocalDate(), java.time.LocalDate.now())
                            if (days > 0) "Last played $days days ago" else "Rediscover this favorite"
                        } else {
                            "Rediscover this favorite"
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = song.title,
                            color = FrostSoulTheme.colors.onSurface,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = relativeTime,
                            color = FrostSoulTheme.colors.onSurfaceMuted,
                            fontSize = 11.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(PlayBadgeSize)
                            .clip(CircleShape)
                            .background(FrostSoulTheme.colors.surfaceGlassStrong),
                        contentAlignment = Alignment.Center,
                    ) {
                        FSIcon(
                            painter = painterResource(if (activePlaying) R.drawable.pause else R.drawable.play),
                            contentDescription = null,
                            tint = FrostSoulTheme.colors.onSurface,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }
        }
    }
}

// =======================================================================
// 9. TRENDING SONGS SHELF
// =======================================================================

@Composable
private fun FrostSoulTrendingSongsShelf(
    items: List<Any>,
    mediaMetadata: MediaMetadata?,
    isPlaying: Boolean,
    playerConnection: PlayerConnection,
    onTvHeroFocused: (TvHeroItem) -> Unit = {},
) {
    val dynamicAccent = rememberFrostSoulDynamicAccent()
    LazyRow(
        state = rememberRememberedRowState("home_trending"),
        contentPadding = ShelfPadding,
        horizontalArrangement = Arrangement.spacedBy(ShelfSpacing),
    ) {
        items(items, key = { item ->
            when (item) {
                is Song -> "trend_song_${item.id}"
                is YTItem -> "trend_yt_${item.id}"
                else -> "trend_${item.hashCode()}"
            }
        }) { item ->
            val (title, artist, artworkUrl, id) = when (item) {
                is Song -> Tuple4(item.title, item.artists.joinToString(", ") { it.name }, item.song.thumbnailUrl, item.id)
                is SongItem -> Tuple4(item.title, item.artists.joinToString(", ") { it.name }, item.thumbnail, item.id)
                is YTItem -> Tuple4(item.title, "", item.thumbnail, item.id)
                else -> Tuple4("", "", null, "")
            }

            val isCurrent = id == mediaMetadata?.id
            val activePlaying = isCurrent && isPlaying
            val playItem: () -> Unit = {
                when (item) {
                    is Song -> {
                        if (isCurrent) playerConnection.player.togglePlayPause()
                        else playerConnection.playQueue(ListQueue(items = listOf(item.toMediaItem())))
                    }
                    is SongItem -> {
                        if (isCurrent) playerConnection.player.togglePlayPause()
                        else {
                            val endpoint = item.endpoint ?: WatchEndpoint(videoId = item.id)
                            playerConnection.playQueue(YouTubeQueue(endpoint, item.toMediaMetadata()))
                        }
                    }
                }
            }

            FrostSoulSquareMediaCard(
                title = title,
                subtitle = artist,
                artworkUrl = artworkUrl,
                isCurrent = isCurrent,
                isPlaying = activePlaying,
                dynamicAccent = dynamicAccent,
                onFocused = {
                    onTvHeroFocused(
                        TvHeroItem(
                            title = title,
                            subtitle = artist.ifBlank { "Trending" },
                            artworkUrl = artworkUrl,
                            badge = "Trending",
                            onPrimaryAction = playItem,
                        ),
                    )
                },
                onClick = playItem,
            )
        }
    }
}

private data class Tuple4<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)

// =======================================================================
// CATEGORY CHIPS / TABS
// =======================================================================

@Composable
private fun FrostSoulHomeTabs(
    chips: List<HomePage.Chip>,
    selectedChip: HomePage.Chip?,
    onChipSelected: (HomePage.Chip?) -> Unit,
) {
    if (chips.isEmpty()) return

    val tabs = listOf(FrostSoulTabItem(label = stringResource(R.string.home_for_you))) +
        chips.map { FrostSoulTabItem(label = it.title) }
    val selectedIndex = selectedChip?.endpoint?.let { endpoint ->
        chips.indexOfFirst { it.endpoint == endpoint } + 1
    } ?: 0

    FrostSoulUnderlineTabBar(
        tabs = tabs,
        selectedIndex = selectedIndex,
        onSelected = { index -> onChipSelected(chips.getOrNull(index - 1)) },
    )
}

// =======================================================================
// HELPER EXTENSIONS
// =======================================================================

private fun LocalItem.openFromFrostSoul(
    playerConnection: PlayerConnection,
    navController: NavController,
) {
    when (this) {
        is Song -> playerConnection.playQueue(ListQueue(items = listOf(toMediaItem())))
        is Album -> navController.navigate("album/$id")
        is Artist -> navController.navigate("artist/$id")
        is Playlist -> navController.navigate("local_playlist/$id")
    }
}

private fun LocalItem.frostSoulArtwork(): String? =
    when (this) {
        is Playlist -> thumbnails.firstOrNull()
        else -> thumbnailUrl
    }

private fun LocalItem.frostSoulSubtitle(): String =
    when (this) {
        is Song -> artists.joinToString(separator = " • ") { it.name }
        is Album -> artists.joinToString(separator = " • ") { it.name }.ifBlank { "Album" }
        is Artist -> "Artist"
        is Playlist -> "$songCount tracks"
    }
