/*
 * ArchiveTune (2026)
 * © Rukamori — github.com/rukamori
 * GPL-3.0 License | Contributors: see git history
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package dev.vxs.frostsoulx.ui.player.frostsoul

import dev.vxs.frostsoulx.ui.player.LyricsZoomContainer

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.TextButton
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.HazeColorEffect
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import dev.vxs.frostsoulx.constants.BlurRadiusKey
import dev.vxs.frostsoulx.constants.GlassGrainIntensityKey
import dev.vxs.frostsoulx.ui.frostsoul.FSIcon as Icon
import dev.vxs.frostsoulx.ui.frostsoul.FSText as Text
import dev.vxs.frostsoulx.ui.frostsoul.FrostSoulTheme
import dev.vxs.frostsoulx.ui.frostsoul.LocalFrostSoulHazeState
import dev.vxs.frostsoulx.ui.frostsoul.frostSoulBackdropBorder
import dev.vxs.frostsoulx.ui.frostsoul.rememberFrostSoulDynamicAccent
import dev.vxs.frostsoulx.ui.theme.SpringFeedbackDefaults
import dev.vxs.frostsoulx.ui.theme.springPressFeedback
import androidx.compose.ui.graphics.luminance
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import me.bush.translator.Language
import me.bush.translator.Translator
import dagger.hilt.android.EntryPointAccessors
import dev.vxs.frostsoulx.R
import dev.vxs.frostsoulx.utils.TranslatorLang
import dev.vxs.frostsoulx.utils.TranslatorLanguages
import dev.vxs.frostsoulx.di.LyricsHelperEntryPoint
import dev.vxs.frostsoulx.lyrics.core.LyricsLine
import dev.vxs.frostsoulx.lyrics.core.LyricsSyncState
import dev.vxs.frostsoulx.lyrics.core.LyricsWord
import dev.vxs.frostsoulx.utils.rememberPreference

private val LyricsHeaderPadding = PlayerLayoutTokens.MasterHorizontalPadding
private val LyricsActiveFontSize = PlayerLayoutTokens.LyricsActiveFontSize
private val LyricsInactiveFontSize = PlayerLayoutTokens.LyricsInactiveFontSize
private val LyricsControlLabelSize = 9.sp

/**
 * Renders karaoke directly from the singleton lyrics synchronization engine.
 *
 * [rawLyrics], [positionMs], and [durationMs] remain part of the player-surface contract while
 * the service owns parsing, caching, offset correction, and timestamp resolution. This prevents
 * a second parser or clock from drifting away from notification and overlay lyric consumers.
 */
@Composable
internal fun FSLyrics(
    rawLyrics: String?,
    title: String,
    artist: String,
    isPlaying: Boolean,
    isLiked: Boolean,
    positionMs: Long,
    durationMs: Long,
    onSeek: (Long) -> Unit,
    onTogglePlayPause: () -> Unit = {},
    onToggleLike: () -> Unit = {},
    onOpenAudioOutput: () -> Unit = {},
    onRefetchLyrics: () -> Unit = {},
    isRefetchingLyrics: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val applicationContext = LocalContext.current.applicationContext
    val synchronizationEngine =
        remember(applicationContext) {
            EntryPointAccessors
                .fromApplication(applicationContext, LyricsHelperEntryPoint::class.java)
                .lyricsSynchronizationEngine()
        }
    val document by synchronizationEngine.documentState.collectAsState()
    val syncState by synchronizationEngine.state.collectAsState()
    val lines = document?.original?.lines.orEmpty()
    val currentIndex = syncState.currentLineIndex.takeIf { it in lines.indices } ?: -1
    val listState = rememberLazyListState()
    val lyricsHazeState = rememberHazeState()
    val bottomInset = with(LocalDensity.current) { WindowInsets.systemBars.getBottom(this).toDp() }
    val (glassBlurRadius) = rememberPreference(BlurRadiusKey, defaultValue = 32f)
    val bottomBlurRadius = glassBlurRadius.coerceIn(18f, 44f)
    val coroutineScope = rememberCoroutineScope()
    val translatorLanguages = remember(applicationContext) { TranslatorLanguages.load(applicationContext) }
    var languageMenuExpanded by remember(rawLyrics) { mutableStateOf(false) }
    var showTranslation by remember(rawLyrics) { mutableStateOf(false) }
    var selectedLanguageCode by remember(rawLyrics) { mutableStateOf("ENGLISH") }
    var translatedLines by remember(rawLyrics) { mutableStateOf<Map<Int, String>>(emptyMap()) }
    var isTranslating by remember(rawLyrics) { mutableStateOf(false) }
    var showOffsetDialog by remember(document?.songId) { mutableStateOf(false) }
    var draftOffsetMs by remember(document?.songId, document?.offsetMs) {
        mutableStateOf(document?.offsetMs ?: 0L)
    }
    val lyricsRepository = remember(applicationContext) {
        EntryPointAccessors
            .fromApplication(applicationContext, LyricsHelperEntryPoint::class.java)
            .lyricsRepository()
    }

    fun applyLyricsOffset(offsetMs: Long) {
        val safeOffset = offsetMs.coerceIn(-5_000L, 5_000L)
        synchronizationEngine.setOffset(safeOffset)
        document?.songId?.let { songId ->
            coroutineScope.launch { lyricsRepository.updateOffset(songId, safeOffset) }
        }
    }

    fun translateCurrentLyrics(languageCode: String) {
        if (lines.isEmpty() || isTranslating) return
        isTranslating = true
        coroutineScope.launch {
            try {
                val language = Language(languageCode)
                val translated =
                    withContext(Dispatchers.IO) {
                        val translator = Translator()
                        lines.mapIndexed { index, line ->
                            index to translator.translateBlocking(line.text, language).translatedText
                        }.toMap()
                    }
                translatedLines = translated
                showTranslation = true
            } catch (error: Exception) {
                Toast.makeText(
                    applicationContext,
                    "Translation failed: ${error.localizedMessage ?: "try again"}",
                    Toast.LENGTH_SHORT,
                ).show()
            } finally {
                isTranslating = false
            }
        }
    }

    // Park the active line roughly a third down the sheet, matching QQ's reading position,
    // and never fight a user-initiated scroll.
    LaunchedEffect(currentIndex, lines.size, isPlaying) {
        if (isPlaying && currentIndex >= 0 && listState.isScrollInProgress.not()) {
            listState.animateScrollToItem(
                index = (currentIndex - 2).coerceAtLeast(0),
                scrollOffset = 0,
            )
        }
    }

    PremiumLyricsBackgroundContainer(modifier = modifier) {
        if (lines.isEmpty()) {
            Column(
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = PlayerLayoutTokens.MasterHorizontalPadding + LyricsHeaderPadding),
            ) {
                Text(
                    text = if (rawLyrics.isNullOrBlank()) "Lyrics are unavailable for this track." else "Preparing synchronized lyrics for this track.",
                    color = FrostSoulOnSurfaceMuted,
                    fontSize = 18.sp,
                    lineHeight = 26.sp,
                )
                Text(
                    text = "FrostSoul keeps lyrics, notification updates, and overlays on one shared timeline.",
                    color = FrostSoulOnSurfaceMuted.copy(alpha = 0.62f),
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    modifier = Modifier.padding(top = 10.dp),
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .hazeSource(lyricsHazeState),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(
                        start = PlayerLayoutTokens.MasterHorizontalPadding + LyricsHeaderPadding,
                        end = PlayerLayoutTokens.MasterHorizontalPadding + LyricsHeaderPadding,
                        top = 10.dp,
                        bottom = 10.dp,
                    ),
                ) {
                    Text(
                        text = title,
                        color = FrostSoulOnSurface,
                        fontSize = 20.sp,
                        lineHeight = 26.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = artist,
                        color = FrostSoulOnSurfaceMuted,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 3.dp),
                    )
                }
                // Lyric column: text begins flush with the page gutter on the left and keeps a
                // wider right inset, so long lines wrap instead of appearing to slide under the
                // right screen edge (QQ Music lyric-sheet behaviour).
                LyricsZoomContainer(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                ) {
                    LazyColumn(
                        state = listState,
                        contentPadding = PaddingValues(
                            start = PlayerLayoutTokens.MasterHorizontalPadding + PlayerLayoutTokens.LyricsTextStartInset,
                            end = PlayerLayoutTokens.MasterHorizontalPadding + PlayerLayoutTokens.LyricsTextEndInset,
                            top = 4.dp,
                            bottom = PlayerLayoutTokens.LyricsBottomControlsReserve + bottomInset,
                        ),
                        verticalArrangement = Arrangement.spacedBy(PlayerLayoutTokens.LyricsLineSpacing),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                    itemsIndexed(
                        items = lines,
                        key = { _, line -> "${line.startMs}-${line.endMs}-${line.text}" },
                    ) { index, line ->
                        val displayLine = if (showTranslation) {
                            line.copy(text = translatedLines[index] ?: line.text, words = emptyList(), translation = null)
                        } else {
                            line
                        }
                        val isCurrent = index == currentIndex
                        FrostSoulKaraokeLine(
                            line = displayLine,
                            isCurrent = isCurrent,
                            isPast = currentIndex >= 0 && index < currentIndex,
                            currentWordIndex = if (isCurrent) syncState.currentWordIndex else -1,
                            wordProgress = if (isCurrent) syncState.wordProgress else 0f,
                            lineProgress = if (isCurrent) syncState.lineProgress else 0f,
                            onSeek = onSeek,
                        )
                    }
                }
                }
            }
        }

        // Full-width progressive frosted blur fade beneath the floating utility pill so lyrics
        // emerge smoothly from underneath the toggle bar without any hard-edged shadow box.
        Box(
            modifier =
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(106.dp + bottomInset)
                    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                    .drawWithContent {
                        drawContent()
                        drawRect(
                            brush = Brush.verticalGradient(
                                0.0f to Color.Transparent,
                                0.36f to Color.Black,
                                1.0f to Color.Black,
                            ),
                            blendMode = BlendMode.DstIn,
                        )
                    }
                    .hazeBlur(
                        input = remember(lyricsHazeState) { HazeInput.Sources(lyricsHazeState) },
                        style = remember(bottomBlurRadius) {
                            HazeBlurStyle {
                                blurRadius(bottomBlurRadius.dp)
                                noiseFactor(0f)
                                backgroundColor(Color.Transparent)
                                fallbackColorEffect(HazeColorEffect.tint(Color.Black.copy(alpha = 0.28f)))
                            }
                        },
                    ),
        )

        FrostSoulLyricsBottomControls(
            lyricsHazeState = lyricsHazeState,
            onToggleLike = onToggleLike,
            onTogglePlayPause = onTogglePlayPause,
            onRefetchLyrics = onRefetchLyrics,
            isRefetchingLyrics = isRefetchingLyrics,
            isPlaying = isPlaying,
            isLiked = isLiked,
            showTranslation = showTranslation,
            isTranslating = isTranslating,
            onToggleTranslation = {
                if (showTranslation) {
                    showTranslation = false
                } else if (translatedLines.isNotEmpty()) {
                    showTranslation = true
                } else {
                    translateCurrentLyrics(selectedLanguageCode)
                }
            },
            onChooseTranslationLanguage = { code ->
                selectedLanguageCode = code
                languageMenuExpanded = false
                translateCurrentLyrics(code)
            },
            languageMenuExpanded = languageMenuExpanded,
            onLanguageMenuExpandedChange = { languageMenuExpanded = it },
            languages = translatorLanguages,
            selectedLanguageCode = selectedLanguageCode,
            currentOffsetMs = document?.offsetMs ?: 0L,
            onOpenOffset = {
                draftOffsetMs = document?.offsetMs ?: 0L
                showOffsetDialog = true
            },
        )

        // Blur + ambient shadow scrim beneath the open utility page (Sync offset / Translation picker)
        AnimatedVisibility(
            visible = showOffsetDialog || languageMenuExpanded,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(150)),
            modifier = Modifier.fillMaxSize(),
        ) {
            val hazeState = LocalFrostSoulHazeState.current
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .hazeBlur(
                            input = HazeInput.Sources(hazeState),
                            style = HazeBlurStyle {
                                blurRadius(26.dp)
                                noiseFactor(0.05f)
                                backgroundColor(Color.Transparent)
                                fallbackColorEffect(HazeColorEffect.tint(Color.Black.copy(alpha = 0.56f)))
                            },
                        )
                        .background(
                            Brush.verticalGradient(
                                0.0f to Color.Black.copy(alpha = 0.36f),
                                0.6f to Color.Black.copy(alpha = 0.58f),
                                1.0f to Color.Black.copy(alpha = 0.78f),
                            ),
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) {
                            showOffsetDialog = false
                            languageMenuExpanded = false
                        },
            )
        }

        if (showOffsetDialog) {
            val offsetAccent = rememberFrostSoulDynamicAccent()
            AlertDialog(
                onDismissRequest = { showOffsetDialog = false },
                containerColor = Color(0xFF13151C).copy(alpha = 0.94f),
                tonalElevation = 12.dp,
                shape = RoundedCornerShape(28.dp),
                title = {
                    Text(
                        text = "Lyrics sync offset",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                },
                text = {
                    Column {
                        Text(
                            text = "%+d ms".format(draftOffsetMs),
                            color = offsetAccent,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Slider(
                            value = draftOffsetMs.toFloat(),
                            onValueChange = { draftOffsetMs = it.toLong() },
                            valueRange = -5_000f..5_000f,
                            steps = 99,
                            colors = SliderDefaults.colors(
                                thumbColor = offsetAccent,
                                activeTrackColor = offsetAccent,
                                inactiveTrackColor = Color.White.copy(alpha = 0.18f),
                            ),
                        )
                        Text(
                            text = "Positive values advance lyric selection; negative values delay it.",
                            color = FrostSoulOnSurfaceMuted,
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                        )
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            applyLyricsOffset(draftOffsetMs)
                            showOffsetDialog = false
                        },
                    ) { Text("Apply", color = offsetAccent, fontWeight = FontWeight.SemiBold) }
                },
                dismissButton = {
                    TextButton(onClick = { showOffsetDialog = false }) { Text("Cancel", color = FrostSoulOnSurfaceMuted) }
                },
            )
        }

        // Compact inline spinner instead of a full-screen scrim, so lyrics stay readable
        // while a refetch or translation is in flight.
        if (isRefetchingLyrics || isTranslating) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 84.dp)
                    .size(40.dp)
                    .background(Color.Black.copy(alpha = 0.62f), androidx.compose.foundation.shape.CircleShape),
            ) {
                androidx.compose.material3.CircularProgressIndicator(
                    color = Color.White,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(22.dp),
                )
            }
        }

    }
}

@Composable
private fun BoxScope.FrostSoulLyricsBottomControls(
    lyricsHazeState: HazeState,
    onToggleLike: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onRefetchLyrics: () -> Unit,
    isRefetchingLyrics: Boolean,
    isPlaying: Boolean,
    isLiked: Boolean,
    showTranslation: Boolean,
    isTranslating: Boolean,
    onToggleTranslation: () -> Unit,
    onChooseTranslationLanguage: (String) -> Unit,
    languageMenuExpanded: Boolean,
    onLanguageMenuExpandedChange: (Boolean) -> Unit,
    languages: List<TranslatorLang>,
    selectedLanguageCode: String,
    currentOffsetMs: Long,
    onOpenOffset: () -> Unit,
) {
    val dynamicAccent = rememberFrostSoulDynamicAccent()
    val (glassGrain) = rememberPreference(GlassGrainIntensityKey, defaultValue = 0.35f)
    val (glassBlurRadius) = rememberPreference(BlurRadiusKey, defaultValue = 32f)
    val safeGrain = glassGrain.coerceIn(0f, 1f)
    val safeBlur = glassBlurRadius.coerceIn(12f, 64f)
    val dockShape = RoundedCornerShape(29.dp)
    val playIconTint = if (dynamicAccent.luminance() > 0.5f) Color(0xFF121418) else Color.White
    val hazeInput = remember(lyricsHazeState) { HazeInput.Sources(lyricsHazeState) }
    val blurStyle = remember(safeBlur, safeGrain) {
        HazeBlurStyle {
            blurRadius(safeBlur.dp)
            noiseFactor((safeGrain * 0.12f).coerceIn(0f, 0.12f))
            backgroundColor(Color.Transparent)
            fallbackColorEffect(HazeColorEffect.tint(Color(0xFF14161B).copy(alpha = 0.72f)))
        }
    }

    // Floating frosted glass pill matching FSNavigationBar so lyrics glide beneath it cleanly.
    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier =
            Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.systemBars.only(WindowInsetsSides.Bottom))
                .padding(horizontal = 16.dp, vertical = 14.dp)
                .height(58.dp)
                .clip(dockShape)
                .hazeBlur(
                    input = hazeInput,
                    style = blurStyle,
                )
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.10f),
                            dynamicAccent.copy(alpha = 0.08f),
                            Color.Black.copy(alpha = 0.24f),
                        ),
                    ),
                )
                .frostSoulBackdropBorder(dockShape)
                .padding(horizontal = 6.dp, vertical = 4.dp),
    ) {
        LyricsActionButton(
            painter = painterResource(R.drawable.tune),
            label = "Offset",
            contentDescription = "Adjust lyrics sync offset (${currentOffsetMs}ms)",
            onClick = onOpenOffset,
            enabled = !isRefetchingLyrics && !isTranslating,
            active = currentOffsetMs != 0L,
            accent = dynamicAccent,
        )
        LyricsActionButton(
            painter = painterResource(R.drawable.sync),
            label = "Refresh",
            contentDescription = "Refetch lyrics",
            onClick = onRefetchLyrics,
            enabled = !isRefetchingLyrics && !isTranslating,
            active = isRefetchingLyrics,
            accent = dynamicAccent,
        )
        Box {
            LyricsActionButton(
                painter = painterResource(R.drawable.translate),
                label = "Translate",
                contentDescription = "Translate lyrics",
                onClick = {
                    if (!isTranslating) {
                        if (showTranslation) onToggleTranslation() else onLanguageMenuExpandedChange(true)
                    }
                },
                enabled = !isRefetchingLyrics,
                active = showTranslation || isTranslating,
                accent = dynamicAccent,
            )
            if (languageMenuExpanded) {
                AlertDialog(
                    onDismissRequest = { onLanguageMenuExpandedChange(false) },
                    containerColor = Color(0xFF13151C).copy(alpha = 0.94f),
                    tonalElevation = 12.dp,
                    shape = RoundedCornerShape(28.dp),
                    title = {
                        Column {
                            Text(
                                text = "Translate lyrics",
                                color = Color.White,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = "Choose a language for this song",
                                color = FrostSoulOnSurfaceMuted,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(top = 4.dp),
                            )
                        }
                    },
                    text = {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(320.dp)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            languages.forEach { language ->
                                val selected = language.code == selectedLanguageCode
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(
                                            if (selected) dynamicAccent.copy(alpha = 0.18f)
                                            else Color.White.copy(alpha = 0.06f),
                                        )
                                        .border(
                                            width = 0.8.dp,
                                            color = if (selected) dynamicAccent.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.10f),
                                            shape = RoundedCornerShape(16.dp),
                                        )
                                        .clickable { onChooseTranslationLanguage(language.code) }
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                ) {
                                    Text(
                                        text = language.name,
                                        color = if (selected) dynamicAccent else Color.White,
                                        fontSize = 15.sp,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                        modifier = Modifier.weight(1f),
                                    )
                                    if (selected) {
                                        Text(
                                            text = "Selected",
                                            color = dynamicAccent,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                    }
                                }
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = { onLanguageMenuExpandedChange(false) }) {
                            Text("Cancel", color = dynamicAccent)
                        }
                    },
                )
            }
        }
        LyricsActionButton(
            painter = painterResource(if (isLiked) R.drawable.favorite else R.drawable.favorite_border),
            label = "Like",
            contentDescription = "Like this song",
            onClick = onToggleLike,
            enabled = !isRefetchingLyrics && !isTranslating,
            active = isLiked,
            accent = dynamicAccent,
        )
        val playPauseInteraction = remember { MutableInteractionSource() }
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .padding(start = 4.dp)
                .size(46.dp)
                .springPressFeedback(
                    interactionSource = playPauseInteraction,
                    enabled = !isRefetchingLyrics && !isTranslating,
                    pressedScale = SpringFeedbackDefaults.IconPressScale,
                ).clip(CircleShape)
                .background(dynamicAccent)
                .border(0.9.dp, Color.White.copy(alpha = 0.28f), CircleShape)
                .clickable(
                    enabled = !isRefetchingLyrics && !isTranslating,
                    interactionSource = playPauseInteraction,
                    indication = null,
                    onClick = onTogglePlayPause,
                ),
        ) {
            Icon(
                painter = painterResource(if (isPlaying) R.drawable.pause else R.drawable.play),
                contentDescription = "Play or pause",
                tint = playIconTint,
                modifier = Modifier.size(19.dp),
            )
        }
    }
}

@Composable
private fun LyricsActionButton(
    painter: androidx.compose.ui.graphics.painter.Painter,
    label: String,
    contentDescription: String,
    onClick: () -> Unit,
    enabled: Boolean,
    active: Boolean,
    accent: Color,
) {
    val slotShape = RoundedCornerShape(23.dp)
    val fillAlpha = if (active) 0.18f else 0f
    val borderAlpha = if (active) 0.42f else 0f
    val interactionSource = remember { MutableInteractionSource() }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier =
            Modifier
                .width(56.dp)
                .springPressFeedback(
                    interactionSource = interactionSource,
                    enabled = enabled,
                    pressedScale = SpringFeedbackDefaults.CompactPressScale,
                ).clip(slotShape)
                .background(accent.copy(alpha = fillAlpha), slotShape)
                .border(1.dp, accent.copy(alpha = borderAlpha), slotShape)
                .clickable(
                    enabled = enabled,
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick,
                )
                .padding(vertical = 5.dp),
    ) {
        Icon(
            painter = painter,
            contentDescription = contentDescription,
            tint = if (active) accent else Color.White.copy(alpha = 0.86f),
            modifier = Modifier.size(20.dp),
        )
        Text(
            text = label,
            color = if (active) accent else FrostSoulOnSurfaceMuted,
            fontSize = LyricsControlLabelSize,
            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 3.dp),
        )
    }
}

@Composable
private fun PremiumLyricsBackgroundContainer(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    // Full-bleed container so bottom progressive blur reaches screen edges; horizontal
    // gutter is applied directly to the header and lyric list.
    Box(
        modifier = modifier.fillMaxSize(),
        content = content,
    )
}

@Composable
private fun FrostSoulKaraokeLine(
    line: LyricsLine,
    isCurrent: Boolean,
    isPast: Boolean,
    currentWordIndex: Int,
    wordProgress: Float,
    lineProgress: Float,
    onSeek: (Long) -> Unit,
) {
    val emphasis by animateFloatAsState(
        targetValue = if (isCurrent) 1f else if (isPast) 0.60f else 0f,
        animationSpec = spring(dampingRatio = 0.82f, stiffness = 500f),
        label = "fs-karaoke-line-emphasis",
    )
    val scale by animateFloatAsState(
        targetValue = if (isCurrent) 1.02f else 1f,
        animationSpec = spring(dampingRatio = 0.84f, stiffness = 420f),
        label = "fs-karaoke-line-scale",
    )
    val lineColor =
        when {
            isCurrent -> FrostSoulOnSurface
            isPast -> FrostSoulOnSurfaceMuted.copy(alpha = 0.70f)
            else -> FrostSoulOnSurfaceMuted.copy(alpha = 0.45f)
        }
    val annotatedText =
        remember(line, currentWordIndex, wordProgress, lineProgress, isCurrent, lineColor, emphasis) {
            line.asKaraokeAnnotatedText(
                activeLine = isCurrent,
                currentWordIndex = currentWordIndex,
                wordProgress = wordProgress,
                lineProgress = lineProgress,
                inactiveColor = lineColor,
                activeColor = Color.White,
                glowStrength = emphasis,
            )
        }

    val lineInteraction = remember { MutableInteractionSource() }
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .springPressFeedback(
                    interactionSource = lineInteraction,
                    enabled = line.startMs >= 0L,
                    pressedScale = SpringFeedbackDefaults.SubtlePressScale,
                ).graphicsLayer {
                    // Grow the active line from its left edge so emphasis never pushes text
                    // beyond the right gutter.
                    transformOrigin = TransformOrigin(0f, 0.5f)
                    scaleX = scale
                    scaleY = scale
                    alpha = 1f
                }.clickable(
                    enabled = line.startMs >= 0L,
                    interactionSource = lineInteraction,
                    indication = null,
                    onClick = { onSeek(line.startMs) },
                ),
    ) {
        Text(
            text = annotatedText,
            color = lineColor,
            fontSize = if (isCurrent) LyricsActiveFontSize else LyricsInactiveFontSize,
            lineHeight = PlayerLayoutTokens.LyricsLineHeight,
            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
            textAlign = TextAlign.Start,
            maxLines = 4,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth(),
        )
        line.translation?.takeIf { it.isNotBlank() }?.let { translation ->
            Text(
                text = translation,
                color = if (isCurrent) FrostSoulOnSurface.copy(alpha = 0.88f) else FrostSoulOnSurfaceMuted,
                fontSize = 15.sp,
                lineHeight = 20.sp,
                textAlign = TextAlign.Start,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            )
        }
        line.romanization?.takeIf { it.isNotBlank() }?.let { romanization ->
            Text(
                text = romanization,
                color = if (isCurrent) FrostSoulOnSurface.copy(alpha = 0.72f) else FrostSoulOnSurfaceMuted.copy(alpha = 0.78f),
                fontSize = 13.sp,
                lineHeight = 17.sp,
                textAlign = TextAlign.Start,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
            )
        }
    }
}

private fun LyricsLine.asKaraokeAnnotatedText(
    activeLine: Boolean,
    currentWordIndex: Int,
    wordProgress: Float,
    lineProgress: Float,
    inactiveColor: Color,
    activeColor: Color,
    glowStrength: Float,
) =
    buildAnnotatedString {
        if (!activeLine) {
            withStyle(SpanStyle(color = inactiveColor)) { append(text) }
            return@buildAnnotatedString
        }

        val timedWords =
            if (words.isNotEmpty()) {
                words
            } else {
                text.split(Regex("\\s+")).filter { it.isNotBlank() }.map { LyricsWord(it, 0L, 0L) }
            }
        if (timedWords.isEmpty()) return@buildAnnotatedString

        val fallbackProgress = lineProgress.coerceIn(0f, 1f)
        val fallbackPosition = fallbackProgress * timedWords.size
        val fallbackIndex = fallbackPosition.toInt().coerceAtMost(timedWords.lastIndex)
        val fallbackWordProgress = (fallbackPosition - fallbackIndex).coerceIn(0f, 1f)
        val hasRealWordTiming = words.isNotEmpty()
        timedWords.forEachIndexed { index, word ->
            val progress =
                if (hasRealWordTiming) {
                    when {
                        index < currentWordIndex -> 1f
                        index == currentWordIndex -> wordProgress.coerceIn(0f, 1f)
                        else -> 0f
                    }
                } else {
                    when {
                        index < fallbackIndex -> 1f
                        index == fallbackIndex -> fallbackWordProgress
                        else -> 0f
                    }
                }
            withStyle(
                wordKaraokeStyle(
                    progress = progress,
                    inactiveColor = inactiveColor,
                    activeColor = activeColor,
                    glowStrength = glowStrength,
                ),
            ) {
                append(word.text)
                if (index < timedWords.lastIndex) append(" ")
            }
        }
    }

private fun wordKaraokeStyle(
    progress: Float,
    inactiveColor: Color,
    activeColor: Color,
    glowStrength: Float,
): SpanStyle {
    val fill = progress.coerceIn(0f, 1f)
    val brush =
        if (fill > 0.02f && fill < 0.98f) {
            Brush.horizontalGradient(
                colorStops =
                    arrayOf(
                        0f to activeColor,
                        fill to activeColor,
                        (fill + 0.018f).coerceAtMost(1f) to inactiveColor,
                        1f to inactiveColor,
                    ),
            )
        } else {
            null
        }
    val color =
        when {
            fill <= 0.02f -> inactiveColor
            fill >= 0.98f -> activeColor
            else -> Color.Unspecified
        }
    val shadow =
        if (fill > 0.02f) {
            Shadow(
                color = activeColor.copy(alpha = 0.52f * fill * glowStrength),
                blurRadius = 18f * fill,
            )
        } else {
            null
        }
    return if (brush != null) {
        SpanStyle(brush = brush, shadow = shadow)
    } else {
        SpanStyle(color = color, shadow = shadow)
    }
}

private fun lerpColor(
    start: Color,
    stop: Color,
    fraction: Float,
): Color =
    Color(
        red = start.red + (stop.red - start.red) * fraction,
        green = start.green + (stop.green - start.green) * fraction,
        blue = start.blue + (stop.blue - start.blue) * fraction,
        alpha = start.alpha + (stop.alpha - start.alpha) * fraction,
    )
