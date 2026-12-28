/*
 * ArchiveTune (2026)
 * © Rukamori — github.com/rukamori
 * GPL-3.0 License | Contributors: see git history
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package dev.vxs.frostsoulx.ui.screens.library

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import dev.vxs.frostsoulx.ui.frostsoul.FrostSoulTheme
import dev.vxs.frostsoulx.ui.frostsoul.rememberFrostSoulDynamicAccent
import dev.vxs.frostsoulx.ui.frostsoul.rememberMaterialSystemTint
import androidx.compose.ui.graphics.luminance
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.ColorUtils
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import dev.vxs.frostsoulx.LocalDatabase
import dev.vxs.frostsoulx.LocalPlayerAwareWindowInsets
import dev.vxs.frostsoulx.LocalPlayerConnection
import dev.vxs.frostsoulx.R
import dev.vxs.frostsoulx.constants.LibraryFilter
import dev.vxs.frostsoulx.constants.ShowSpotifyPlaylistsKey
import dev.vxs.frostsoulx.extensions.toMediaItem
import dev.vxs.frostsoulx.playback.queues.ListQueue
import dev.vxs.frostsoulx.spotify.SpotifyLibraryViewModel
import dev.vxs.frostsoulx.spotify.SpotifyMapper
import dev.vxs.frostsoulx.spotify.models.SpotifyPlaylist
import dev.vxs.frostsoulx.ui.component.ExpressivePullToRefreshBox
import dev.vxs.frostsoulx.ui.component.IsTvBuild
import dev.vxs.frostsoulx.ui.component.TvOverscanHorizontalPadding
import dev.vxs.frostsoulx.ui.component.rememberRememberedRowState
import dev.vxs.frostsoulx.utils.rememberPreference
import dev.vxs.frostsoulx.viewmodels.LibraryMixViewModel
import dev.vxs.frostsoulx.viewmodels.LibraryTopMixEmptyReason
import dev.vxs.frostsoulx.viewmodels.LibraryTopMixUiModel
import dev.vxs.frostsoulx.viewmodels.LibraryTopMixesUiState
import dev.vxs.frostsoulx.viewmodels.MostPlayedAlbumUiModel
import dev.vxs.frostsoulx.viewmodels.MostPlayedAlbumUiState

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LibraryMixScreen(
    navController: NavController,
    filterContent: (@Composable () -> Unit)?,
    selectedTagIds: Set<String>,
    onTabSelected: (LibraryFilter) -> Unit,
    viewModel: LibraryMixViewModel = hiltViewModel(),
    spotifyLibraryViewModel: SpotifyLibraryViewModel = hiltViewModel(),
) {
    val haptic = LocalHapticFeedback.current
    val playerConnection = LocalPlayerConnection.current ?: return
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val showMessage: (String) -> Unit =
        remember(coroutineScope, snackbarHostState) {
            { message ->
                coroutineScope.launch { snackbarHostState.showSnackbar(message) }
                Unit
            }
        }
    val database = LocalDatabase.current

    val likedSongsCount by database.likedSongsCount().collectAsState(initial = 0)
    val recentSongs by database.recentSongs(15).collectAsState(initial = emptyList())
    val topSize by viewModel.topValue.collectAsStateWithLifecycle(initialValue = "50")
    val myTopTitle = stringResource(R.string.my_top)
    val topPlaylistTitle = remember(myTopTitle, topSize) { "$myTopTitle $topSize" }

    val albums by viewModel.albums.collectAsStateWithLifecycle()
    val artists by viewModel.artists.collectAsStateWithLifecycle()
    val playlists by viewModel.playlists.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()
    val mostPlayedAlbumUiState by viewModel.mostPlayedAlbumUiState.collectAsStateWithLifecycle()
    val topMixesUiState by viewModel.topMixesUiState.collectAsStateWithLifecycle()
    val spotifyPlaylists by spotifyLibraryViewModel.playlists.collectAsStateWithLifecycle()
    val (showSpotifyPlaylists) = rememberPreference(ShowSpotifyPlaylistsKey, false)
    val dynamicAccent = rememberFrostSoulDynamicAccent()
    val systemTint = rememberMaterialSystemTint()
    val dynamicAccentInk = remember(dynamicAccent) {
        if (dynamicAccent.luminance() > 0.5f) Color.Black else Color.White
    }

    val filteredPlaylistIds by database
        .playlistIdsByTags(
            if (selectedTagIds.isEmpty()) emptyList() else selectedTagIds.toList(),
        ).collectAsState(initial = emptyList())

    val visiblePlaylists =
        remember(playlists, selectedTagIds, filteredPlaylistIds) {
            playlists.filter { playlist ->
                val name = playlist.playlist.name
                val matchesName = !name.contains("episode", ignoreCase = true)
                val matchesTags = selectedTagIds.isEmpty() || playlist.id in filteredPlaylistIds
                matchesName && matchesTags
            }
        }
    val visibleSpotifyPlaylists =
        remember(showSpotifyPlaylists, spotifyPlaylists) {
            if (showSpotifyPlaylists) {
                spotifyPlaylists
            } else {
                emptyList()
            }
        }

    LaunchedEffect(viewModel) {
        viewModel.topMixEvents.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    val playerAwareBottomPadding =
        LocalPlayerAwareWindowInsets.current
            .only(WindowInsetsSides.Bottom)
            .asPaddingValues()
            .calculateBottomPadding() + 12.dp

    Box(modifier = Modifier.fillMaxSize()) {
        ExpressivePullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = { viewModel.syncAllLibrary() },
            modifier = Modifier.fillMaxSize(),
            indicatorOffset = LibraryPullToRefreshIndicatorOffset,
        ) {
            LazyColumn(
                state = rememberRememberedRowState("library_mix_vertical"),
                verticalArrangement = Arrangement.spacedBy(if (IsTvBuild) 28.dp else 20.dp),
                contentPadding =
                    PaddingValues(
                        top = LibraryHeaderContentPadding,
                        bottom = playerAwareBottomPadding,
                    ),
                modifier = Modifier.fillMaxSize(),
            ) {
                item(key = "most_played_album_spotlight", contentType = "spotlight") {
                    val state = mostPlayedAlbumUiState
                    if (state is MostPlayedAlbumUiState.Success) {
                        val album = state.album
                        val playAlbum =
                            remember(album.tracks, playerConnection) {
                                {
                                    playerConnection.playQueue(
                                        ListQueue(items = album.tracks.map { it.toMediaItem() }),
                                    )
                                }
                            }
                        val shuffleAlbum =
                            remember(album.tracks, playerConnection) {
                                {
                                    playerConnection.playQueue(
                                        ListQueue(items = album.tracks.shuffled().map { it.toMediaItem() }),
                                    )
                                }
                            }

                        MostPlayedAlbumSpotlightCard(
                            album = album,
                            onOpenAlbum = { navController.navigate("album/${album.id}") },
                            onPlayAll = playAlbum,
                            onShuffle = shuffleAlbum,
                        )
                    }
                }

                // 2. Shortcuts Grid (clean tonal quick-access grid below Editorial Spotlight)
                item(key = "shortcuts_grid", contentType = "shortcuts_grid") {
                    Column(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(horizontal = if (IsTvBuild) TvOverscanHorizontalPadding else 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            // Liked Songs
                            ShortcutCard(
                                title = stringResource(R.string.liked_songs),
                                countText = "$likedSongsCount ${stringResource(R.string.tracks_label)}",
                                iconRes = R.drawable.favorite,
                                containerColor = Color(0xFFFF5C7A),
                                iconColor = Color(0xFFFF6B86),
                                modifier = Modifier.weight(1f),
                                onClick = { navController.navigate("auto_playlist/liked") },
                            )

                            // Offline/Downloaded
                            ShortcutCard(
                                title = stringResource(R.string.offline_shortcut),
                                countText = stringResource(R.string.downloaded_desc),
                                iconRes = R.drawable.offline,
                                containerColor = dynamicAccent,
                                iconColor = dynamicAccent,
                                modifier = Modifier.weight(1f),
                                onClick = { navController.navigate("auto_playlist/downloaded") },
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            // Cached
                            ShortcutCard(
                                title = stringResource(R.string.cached),
                                countText = stringResource(R.string.instant_playback),
                                iconRes = R.drawable.cached,
                                containerColor = systemTint.tertiary,
                                iconColor = systemTint.tertiary,
                                modifier = Modifier.weight(1f),
                                onClick = { navController.navigate("cache_playlist/cached") },
                            )

                            // Local Files
                            ShortcutCard(
                                title = stringResource(R.string.local_files),
                                countText = stringResource(R.string.on_device),
                                iconRes = R.drawable.snippet_folder,
                                containerColor = systemTint.secondary,
                                iconColor = systemTint.secondary,
                                modifier = Modifier.weight(1f),
                                onClick = { navController.navigate("local_songs") },
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            ShortcutCard(
                                title = topPlaylistTitle,
                                countText = stringResource(R.string.all_time),
                                iconRes = R.drawable.trending_up,
                                containerColor = systemTint.tertiary,
                                iconColor = systemTint.tertiary,
                                modifier = Modifier.weight(1f),
                                onClick = { navController.navigate("top_playlist/$topSize") },
                            )

                            ShortcutCard(
                                title = stringResource(R.string.playlists),
                                countText = "Your collections",
                                iconRes = R.drawable.queue_music,
                                containerColor = dynamicAccent,
                                iconColor = dynamicAccent,
                                modifier = Modifier.weight(1f),
                                onClick = { onTabSelected(LibraryFilter.PLAYLISTS) },
                            )
                        }
                    }
                }

                // 3. Recently Played Horizontal Row
                if (recentSongs.isNotEmpty()) {
                    item(key = "recently_played") {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            LibrarySectionHeader(
                                title = stringResource(R.string.recently_played),
                                accentColor = dynamicAccent,
                            )
                            LazyRow(
                                state = rememberRememberedRowState("library_row_1"),
                                contentPadding = PaddingValues(horizontal = if (IsTvBuild) TvOverscanHorizontalPadding else 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(if (IsTvBuild) 18.dp else 12.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                items(
                                    items = recentSongs,
                                    key = { song -> "recent_${song.id}" },
                                    contentType = { "recent_song" },
                                ) { song ->
                                    val recentShape = RoundedCornerShape(18.dp)
                                    Column(
                                        modifier =
                                            Modifier
                                                .width(122.dp)
                                                .clip(recentShape)
                                                .background(MaterialTheme.colorScheme.surfaceContainerLow, recentShape)
                                                .border(
                                                    1.dp,
                                                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f),
                                                    recentShape,
                                                )
                                                .clickable {
                                                    playerConnection.playQueue(ListQueue(items = listOf(song.toMediaItem())))
                                                }
                                                .padding(8.dp),
                                    ) {
                                        Box(
                                            modifier =
                                                Modifier
                                                    .size(106.dp)
                                                    .clip(RoundedCornerShape(12.dp)),
                                        ) {
                                            AsyncImage(
                                                model = song.song.thumbnailUrl,
                                                contentDescription = null,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize(),
                                            )
                                            Box(
                                                modifier =
                                                    Modifier
                                                        .align(Alignment.BottomEnd)
                                                        .padding(6.dp)
                                                        .size(28.dp)
                                                        .clip(CircleShape)
                                                        .background(dynamicAccent),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Icon(
                                                    painter = painterResource(id = R.drawable.play),
                                                    contentDescription = null,
                                                    tint = dynamicAccentInk,
                                                    modifier = Modifier.size(14.dp),
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = song.song.title,
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        Text(
                                            text = song.artists.joinToString(", ") { it.name },
                                            style = MaterialTheme.typography.bodySmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (supportArchiveTuneAvailable) {
                    item(key = "support_archive_tune", contentType = "support_ad") {
                        SupportArchiveTuneSection(
                            onMessage = showMessage,
                            modifier = Modifier.padding(horizontal = if (IsTvBuild) TvOverscanHorizontalPadding else 16.dp),
                        )
                    }
                }

                item(key = "top_mixes") {
                    TopMixesForYouSection(
                        state = topMixesUiState,
                        onRefresh = viewModel::refreshTopMixes,
                        onConfigureAi = { navController.navigate("settings/ai_integration") },
                        onPlayMix = { mix ->
                            playerConnection.playQueue(
                                ListQueue(
                                    items = mix.tracks.map { it.toMediaItem() },
                                ),
                            )
                        },
                    )
                }

                val playlistTagFilterContent = filterContent
                if (playlistTagFilterContent != null) {
                    item(key = "playlist_tag_filters") {
                        playlistTagFilterContent()
                    }
                }

                // Playlists Row
                if (visiblePlaylists.isNotEmpty() || visibleSpotifyPlaylists.isNotEmpty()) {
                    item(key = "your_playlists") {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            LibrarySectionHeader(
                                title = stringResource(R.string.your_playlists),
                                accentColor = dynamicAccent,
                                actionLabel = stringResource(R.string.see_all),
                                onActionClick = { onTabSelected(LibraryFilter.PLAYLISTS) },
                            )

                            LazyRow(
                                state = rememberRememberedRowState("library_row_2"),
                                contentPadding = PaddingValues(horizontal = if (IsTvBuild) TvOverscanHorizontalPadding else 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(if (IsTvBuild) 18.dp else 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                items(
                                    items = visiblePlaylists.take(8),
                                    key = { playlist -> "playlist_${playlist.id}" },
                                    contentType = { "library_playlist" },
                                ) { playlist ->
                                    val interactionSource = remember { MutableInteractionSource() }
                                    val isPressed by interactionSource.collectIsPressedAsState()
                                    val springConfig = dev.vxs.frostsoulx.ui.theme.LocalSpringFeedbackConfig.current
                                    val scale by animateFloatAsState(
                                        targetValue = if (isPressed && springConfig.isActive) 0.97f else 1.0f,
                                        animationSpec = springConfig.pressSpring(),
                                        label = "MixPlaylistCardScale",
                                    )
                                    val playlistCardShape = RoundedCornerShape(20.dp)

                                    Column(
                                        modifier =
                                            Modifier
                                                .width(136.dp)
                                                .graphicsLayer {
                                                    scaleX = scale
                                                    scaleY = scale
                                                }.clip(playlistCardShape)
                                                .background(MaterialTheme.colorScheme.surfaceContainerLow, playlistCardShape)
                                                .border(
                                                    1.dp,
                                                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f),
                                                    playlistCardShape,
                                                )
                                                .clickable(
                                                    interactionSource = interactionSource,
                                                    indication = null,
                                                    onClick = {
                                                        if (!playlist.playlist.isEditable && playlist.songCount == 0 &&
                                                            playlist.playlist.remoteSongCount != 0
                                                        ) {
                                                            navController.navigate("online_playlist/${playlist.playlist.browseId}")
                                                        } else {
                                                            navController.navigate("local_playlist/${playlist.id}")
                                                        }
                                                    },
                                                ).padding(10.dp),
                                    ) {
                                        Box(
                                            modifier =
                                                Modifier
                                                    .size(116.dp)
                                                    .clip(RoundedCornerShape(14.dp)),
                                        ) {
                                            AsyncImage(
                                                model = playlist.thumbnails.getOrNull(0),
                                                contentDescription = null,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize(),
                                            )
                                            Box(
                                                modifier =
                                                    Modifier
                                                        .align(Alignment.BottomEnd)
                                                        .padding(6.dp)
                                                        .size(28.dp)
                                                        .clip(CircleShape)
                                                        .background(dynamicAccent)
                                                        .clickable {
                                                            playerConnection.let { conn ->
                                                                coroutineScope.launch {
                                                                    database.playlistSongs(playlist.id).firstOrNull()?.let { songs ->
                                                                        if (songs.isNotEmpty()) {
                                                                            conn.playQueue(
                                                                                ListQueue(items = songs.map { it.song.toMediaItem() }),
                                                                            )
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                        },
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Icon(
                                                    painter = painterResource(id = R.drawable.play),
                                                    contentDescription = null,
                                                    tint = dynamicAccentInk,
                                                    modifier = Modifier.size(14.dp),
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = playlist.playlist.name,
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        Text(
                                            text = "${playlist.songCount} ${stringResource(R.string.tracks_label)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }

                                items(
                                    items = visibleSpotifyPlaylists.take(8),
                                    key = { playlist -> "spotify_playlist_${playlist.id}" },
                                    contentType = { "library_spotify_playlist" },
                                ) { playlist ->
                                    SpotifyPlaylistCompactCard(
                                        playlist = playlist,
                                        accentColor = dynamicAccent,
                                        accentInk = dynamicAccentInk,
                                        onClick = {
                                            navController.navigate("spotify_playlist/${playlist.id}")
                                        },
                                    )
                                }

                                // Ending "More" card
                                item {
                                    val moreShape = RoundedCornerShape(20.dp)
                                    Column(
                                        modifier =
                                            Modifier
                                                .width(136.dp)
                                                .height(174.dp)
                                                .clip(moreShape)
                                                .background(MaterialTheme.colorScheme.surfaceContainerLow, moreShape)
                                                .border(
                                                    1.dp,
                                                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f),
                                                    moreShape,
                                                )
                                                .clickable {
                                                    onTabSelected(LibraryFilter.PLAYLISTS)
                                                },
                                        verticalArrangement = Arrangement.Center,
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                    ) {
                                        Box(
                                            modifier =
                                                Modifier
                                                    .size(50.dp)
                                                    .clip(CircleShape)
                                                    .background(dynamicAccent.copy(alpha = 0.14f))
                                                    .border(1.dp, dynamicAccent.copy(alpha = 0.35f), CircleShape),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(
                                                painter = painterResource(id = R.drawable.expand_more),
                                                contentDescription = stringResource(R.string.more_playlists_desc),
                                                tint = dynamicAccent,
                                                modifier = Modifier.size(24.dp),
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Text(
                                            text = stringResource(R.string.more_label),
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 5. Your Artists Row
                if (artists.isNotEmpty()) {
                    item(key = "your_artists") {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            LibrarySectionHeader(
                                title = stringResource(R.string.your_artists),
                                accentColor = dynamicAccent,
                                actionLabel = stringResource(R.string.see_all),
                                onActionClick = { onTabSelected(LibraryFilter.ARTISTS) },
                            )
                            LazyRow(
                                state = rememberRememberedRowState("library_row_3"),
                                contentPadding = PaddingValues(horizontal = if (IsTvBuild) TvOverscanHorizontalPadding else 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(if (IsTvBuild) 20.dp else 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                items(artists.take(10)) { item ->
                                    val artist = item.artist
                                    Column(
                                        modifier =
                                            Modifier
                                                .width(84.dp)
                                                .clickable {
                                                    navController.navigate("artist/${artist.id}")
                                                },
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                    ) {
                                        AsyncImage(
                                            model = artist.thumbnailUrl,
                                            contentDescription = null,
                                            contentScale = ContentScale.Crop,
                                            modifier =
                                                Modifier
                                                    .size(74.dp)
                                                    .clip(CircleShape)
                                                    .border(
                                                        1.5.dp,
                                                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                                                        CircleShape,
                                                    ),
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = artist.name,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                    }
                                }

                                // Ending "+" button
                                item {
                                    Column(
                                        modifier =
                                            Modifier
                                                .width(84.dp)
                                                .clickable {
                                                    onTabSelected(LibraryFilter.ARTISTS)
                                                },
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                    ) {
                                        Box(
                                            modifier =
                                                Modifier
                                                    .size(74.dp)
                                                    .clip(CircleShape)
                                                    .background(MaterialTheme.colorScheme.surfaceContainerLow, CircleShape)
                                                    .border(
                                                        1.dp,
                                                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.28f),
                                                        CircleShape,
                                                    ),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(
                                                painter = painterResource(id = R.drawable.add),
                                                contentDescription = stringResource(R.string.more_label),
                                                tint = dynamicAccent,
                                                modifier = Modifier.size(24.dp),
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = stringResource(R.string.more_label),
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier =
                Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = playerAwareBottomPadding),
        )
    }
}

@Composable
private fun LibrarySectionHeader(
    title: String,
    accentColor: Color,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier =
                    Modifier
                        .width(3.dp)
                        .height(16.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(accentColor),
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
        if (actionLabel != null && onActionClick != null) {
            Text(
                text = actionLabel,
                style =
                    MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = accentColor,
                    ),
                modifier =
                    Modifier
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh, CircleShape)
                        .border(
                            1.dp,
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.28f),
                            CircleShape,
                        )
                        .clickable(onClick = onActionClick)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
            )
        }
    }
}

@Composable
private fun SpotifyPlaylistCompactCard(
    playlist: SpotifyPlaylist,
    accentColor: Color,
    accentInk: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val thumbnailUrl = remember(playlist) { SpotifyMapper.getPlaylistThumbnail(playlist) }
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val springConfig = dev.vxs.frostsoulx.ui.theme.LocalSpringFeedbackConfig.current
    val scale by animateFloatAsState(
        targetValue = if (isPressed && springConfig.isActive) 0.97f else 1.0f,
        animationSpec = springConfig.pressSpring(),
        label = "SpotifyPlaylistCompactCardScale",
    )
    val cardShape = RoundedCornerShape(20.dp)

    Column(
        modifier =
            modifier
                .width(136.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }.clip(cardShape)
                .background(MaterialTheme.colorScheme.surfaceContainerLow, cardShape)
                .border(
                    1.dp,
                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f),
                    cardShape,
                )
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick,
                ).padding(10.dp),
    ) {
        Box(
            modifier =
                Modifier
                    .size(116.dp)
                    .clip(RoundedCornerShape(14.dp)),
        ) {
            AsyncImage(
                model = thumbnailUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier =
                    Modifier
                        .align(Alignment.BottomEnd)
                        .padding(6.dp)
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(accentColor),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.spotify_icon),
                    contentDescription = stringResource(R.string.spotify_account),
                    tint = accentInk,
                    modifier = Modifier.size(14.dp),
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = playlist.name,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = "${playlist.tracks?.total ?: 0} ${stringResource(R.string.tracks_label)}",
            style = MaterialTheme.typography.bodySmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun TopMixesForYouSection(
    state: LibraryTopMixesUiState,
    onRefresh: () -> Unit,
    onConfigureAi: () -> Unit,
    onPlayMix: (LibraryTopMixUiModel) -> Unit,
    modifier: Modifier = Modifier,
) {
    when (state) {
        LibraryTopMixesUiState.Loading -> {
            TopMixesMessageSection(
                message = stringResource(R.string.library_top_mixes_loading),
                isRefreshing = true,
                onRefresh = onRefresh,
                showRefresh = false,
                modifier = modifier,
            )
        }

        is LibraryTopMixesUiState.Empty -> {
            TopMixesEmptySection(
                reason = state.reason,
                isRefreshing = state.isRefreshing,
                onRefresh = onRefresh,
                onConfigureAi = onConfigureAi,
                modifier = modifier,
            )
        }

        is LibraryTopMixesUiState.Error -> {
            TopMixesMessageSection(
                message = state.message,
                isRefreshing = false,
                onRefresh = onRefresh,
                showRefresh = true,
                modifier = modifier,
            )
        }

        is LibraryTopMixesUiState.Success -> {
            if (state.mixes.isEmpty()) {
                TopMixesMessageSection(
                    message = stringResource(R.string.library_top_mixes_no_recent_history),
                    isRefreshing = state.isRefreshing,
                    onRefresh = onRefresh,
                    showRefresh = true,
                    modifier = modifier,
                )
            } else {
                Column(modifier = modifier.fillMaxWidth()) {
                    TopMixesHeader(
                        isRefreshing = state.isRefreshing,
                        onRefresh = onRefresh,
                        showRefresh = true,
                    )
                    LazyRow(
                        state = rememberRememberedRowState("library_row_4"),
                        contentPadding = PaddingValues(horizontal = if (IsTvBuild) TvOverscanHorizontalPadding else 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(if (IsTvBuild) 18.dp else 12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        items(
                            items = state.mixes,
                            key = { mix -> mix.id },
                            contentType = { "library_top_mix" },
                        ) { mix ->
                            LibraryTopMixCard(
                                mix = mix,
                                onPlay = { onPlayMix(mix) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TopMixesMessageSection(
    message: String,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    showRefresh: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        TopMixesHeader(
            isRefreshing = isRefreshing,
            onRefresh = onRefresh,
            showRefresh = showRefresh,
        )
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(horizontal = if (IsTvBuild) TvOverscanHorizontalPadding else 16.dp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun TopMixesEmptySection(
    reason: LibraryTopMixEmptyReason,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    onConfigureAi: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dynamicAccent = rememberFrostSoulDynamicAccent()
    val emptyShape = RoundedCornerShape(22.dp)
    Column(modifier = modifier.fillMaxWidth()) {
        TopMixesHeader(
            isRefreshing = isRefreshing,
            onRefresh = onRefresh,
            showRefresh = reason != LibraryTopMixEmptyReason.AI_NOT_CONFIGURED,
        )
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = if (IsTvBuild) TvOverscanHorizontalPadding else 16.dp)
                    .clip(emptyShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerLow, emptyShape)
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.28f),
                        emptyShape,
                    ),
        ) {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text =
                        stringResource(
                            when (reason) {
                                LibraryTopMixEmptyReason.AI_NOT_CONFIGURED -> R.string.library_top_mixes_ai_not_configured_title
                                LibraryTopMixEmptyReason.NO_RECENT_HISTORY -> R.string.library_top_mixes_no_recent_history_title
                            },
                        ),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text =
                        stringResource(
                            when (reason) {
                                LibraryTopMixEmptyReason.AI_NOT_CONFIGURED -> R.string.library_top_mixes_ai_not_configured_desc
                                LibraryTopMixEmptyReason.NO_RECENT_HISTORY -> R.string.library_top_mixes_no_recent_history
                            },
                        ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (reason == LibraryTopMixEmptyReason.AI_NOT_CONFIGURED) {
                    Button(
                        onClick = onConfigureAi,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = dynamicAccent,
                            contentColor = if (dynamicAccent.luminance() > 0.5f) Color.Black else Color.White,
                        ),
                    ) {
                        Text(text = stringResource(R.string.library_top_mixes_configure_ai))
                    }
                } else {
                    FilledTonalButton(
                        onClick = onRefresh,
                        enabled = !isRefreshing,
                    ) {
                        Text(text = stringResource(R.string.library_top_mixes_refresh))
                    }
                }
            }
        }
    }
}

@Composable
private fun TopMixesHeader(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    showRefresh: Boolean,
) {
    val dynamicAccent = rememberFrostSoulDynamicAccent()
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier =
                    Modifier
                        .width(3.dp)
                        .height(16.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(dynamicAccent),
            )
            Text(
                text = stringResource(R.string.top_mixes),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
        if (showRefresh) {
            IconButton(
                onClick = onRefresh,
                enabled = !isRefreshing,
            ) {
                if (isRefreshing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = dynamicAccent,
                    )
                } else {
                    Icon(
                        painter = painterResource(id = R.drawable.sync),
                        contentDescription = stringResource(R.string.library_top_mixes_refresh),
                        tint = dynamicAccent,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun LibraryTopMixCard(
    mix: LibraryTopMixUiModel,
    onPlay: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dynamicAccent = rememberFrostSoulDynamicAccent()
    val dynamicInk = remember(dynamicAccent) {
        if (dynamicAccent.luminance() > 0.5f) Color.Black else Color.White
    }
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1.0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "LibraryTopMixCardScale",
    )
    val mixShape = RoundedCornerShape(22.dp)

    Box(
        modifier =
            modifier
                .width(196.dp)
                .height(142.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .clip(mixShape)
                .background(MaterialTheme.colorScheme.surfaceContainerLow, mixShape)
                .border(
                    1.dp,
                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.28f),
                    mixShape,
                )
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onPlay,
                ),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxHeight()
                    .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Text(
                    text = mix.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = mix.description,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy((-8).dp)) {
                    mix.tracks.take(3).forEach { track ->
                        val artworkUrl = track.thumbnailUrl
                        if (artworkUrl == null) {
                            Box(
                                modifier =
                                    Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(dynamicAccent.copy(alpha = 0.22f)),
                            )
                        } else {
                            AsyncImage(
                                model = artworkUrl,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier =
                                    Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .border(1.dp, MaterialTheme.colorScheme.surfaceContainerHigh, CircleShape)
                                        .background(dynamicAccent.copy(alpha = 0.18f)),
                            )
                        }
                    }
                }

                IconButton(
                    onClick = onPlay,
                    colors =
                        IconButtonDefaults.iconButtonColors(
                            containerColor = dynamicAccent,
                            contentColor = dynamicInk,
                        ),
                    modifier = Modifier.size(44.dp),
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.play),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun MostPlayedAlbumSpotlightCard(
    album: MostPlayedAlbumUiModel,
    onOpenAlbum: () -> Unit,
    onPlayAll: () -> Unit,
    onShuffle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val trackCountText = pluralStringResource(R.plurals.n_song, album.trackCount, album.trackCount)
    val spotlightShape = RoundedCornerShape(24.dp)
    Box(
        modifier = modifier.fillMaxWidth().padding(horizontal = if (IsTvBuild) TvOverscanHorizontalPadding else 16.dp)
            .clip(spotlightShape)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.28f), spotlightShape)
            .clickable(onClick = onOpenAlbum),
    ) {
        AsyncImage(
            model = album.thumbnailUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize(),
        )
        Box(Modifier.matchParentSize().background(Brush.horizontalGradient(
            listOf(Color.Black.copy(alpha = 0.90f), Color.Black.copy(alpha = 0.52f)),
        )))
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth().heightIn(min = 204.dp).padding(20.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(painterResource(R.drawable.star), null, tint = Color.White, modifier = Modifier.size(14.dp))
                Text(stringResource(R.string.most_played_badge), color = Color.White.copy(alpha = 0.84f),
                    style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp)
            }
            Text(album.title, color = Color.White, style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(trackCountText, color = Color.White.copy(alpha = 0.78f), style = MaterialTheme.typography.bodySmall)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Button(
                    onClick = onPlayAll,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black),
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Icon(painterResource(R.drawable.play), null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.play_all), fontWeight = FontWeight.SemiBold)
                }
                IconButton(
                    onClick = onShuffle,
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = Color.White.copy(alpha = 0.16f), contentColor = Color.White,
                    ),
                    modifier = Modifier.size(48.dp),
                ) {
                    Icon(painterResource(R.drawable.shuffle), stringResource(R.string.shuffle), modifier = Modifier.size(22.dp))
                }
            }
        }
    }
}

@Composable
fun ShortcutCard(
    title: String,
    countText: String,
    iconRes: Int,
    containerColor: Color,
    iconColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val springConfig = dev.vxs.frostsoulx.ui.theme.LocalSpringFeedbackConfig.current
    val scale by animateFloatAsState(
        targetValue = if (isPressed && springConfig.isActive) 0.96f else 1.0f,
        animationSpec = springConfig.pressSpring(),
        label = "ShortcutCardScale",
    )

    val shortcutShape = RoundedCornerShape(20.dp)
    Box(
        modifier = modifier.graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(shortcutShape)
            .background(MaterialTheme.colorScheme.surfaceContainerLow, shortcutShape)
            .border(
                1.dp,
                containerColor.copy(alpha = 0.18f),
                shortcutShape,
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            .heightIn(min = 98.dp).padding(14.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(iconColor.copy(alpha = 0.14f))
                        .border(0.8.dp, iconColor.copy(alpha = 0.30f), CircleShape),
                ) {
                    Icon(painterResource(iconRes), null, tint = iconColor, modifier = Modifier.size(20.dp))
                }
                Icon(
                    painterResource(R.drawable.navigate_next),
                    null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    modifier = Modifier.size(16.dp),
                )
            }
            Column {
                Text(
                    title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    countText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
