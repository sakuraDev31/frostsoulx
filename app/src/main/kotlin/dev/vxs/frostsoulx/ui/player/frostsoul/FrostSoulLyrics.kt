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
import androidx.compose.foundation.layout.fillMaxHeight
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
import dev.vxs.frostsoulx.ui.frostsoul.LocalFrostSoulHazeState
import dev.vxs.frostsoulx.ui.frostsoul.frostSoulBackdropBorder
import dev.vxs.frostsoulx.ui.frostsoul.rememberFrostSoulDynamicAccent
import dev.vxs.frostsoulx.ui.theme.SpringFeedbackDefaults
import dev.vxs.frostsoulx.ui.theme.springPressFeedback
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
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Shadow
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
import dev.vxs.frostsoulx.lyrics.core.LyricsWord
import dev.vxs.frostsoulx.utils.rememberPreference

private val LyricsHeaderPadding = PlayerLayoutTokens.MasterHorizontalPadding
private val LyricsActiveFontSize = PlayerLayoutTokens.LyricsActiveFontSize
private val LyricsInactiveFontSize = PlayerLayoutTokens.LyricsInactiveFontSize
private val LyricsControlLabelSize = 10.sp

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
    backdropHazeState: HazeState? = null,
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
    val dynamicAccent = rememberFrostSoulDynamicAccent()
    val coroutineScope = rememberCoroutineScope()
    val translatorLanguages = remember(applicationContext) { TranslatorLanguages.load(applicationContext) }
    val songKey = "${document?.songId.orEmpty()}|$title|$artist"
    var languageMenuExpanded by remember(songKey) { mutableStateOf(false) }
    var showTranslation by remember(songKey) { mutableStateOf(false) }
    var selectedLanguageCode by remember(songKey) { mutableStateOf("ENGLISH") }
    var translatedLines by remember(songKey) { mutableStateOf<Map<Int, String>>(emptyMap()) }
    var isTranslating by remember(songKey) { mutableStateOf(false) }
    var showOffsetDialog by remember(songKey) { mutableStateOf(false) }
    var draftOffsetMs by remember(songKey, document?.offsetMs) {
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth().padding(
                        start = PlayerLayoutTokens.MasterHorizontalPadding,
                        end = PlayerLayoutTokens.MasterHorizontalPadding,
                        top = 10.dp,
                        bottom = 12.dp,
                    ),
                ) {
                    Box(
                        modifier = Modifier
                            .width(3.dp)
                            .height(38.dp)
                            .background(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        dynamicAccent.copy(alpha = 0.95f),
                                        dynamicAccent.copy(alpha = 0.42f),
                                    ),
                                ),
                                shape = CircleShape,
                            ),
                    )
                    Column(modifier = Modifier.weight(1f)) {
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
                            modifier = Modifier.padding(top = 2.dp),
                        )
                    }
                }
                // Full-screen scrollable lyric sheet keeping the earlier hierarchy; horizontal
                // margins align with the header and bottom quick-toggles dock so the active line
                // pill sits cleanly across the viewport.
                LyricsZoomContainer(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                ) {
                    LazyColumn(
                        state = listState,
                        contentPadding = PaddingValues(
                            start = PlayerLayoutTokens.MasterHorizontalPadding,
                            end = PlayerLayoutTokens.MasterHorizontalPadding,
                            top = 6.dp,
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
                            accent = dynamicAccent,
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
            backdropHazeState = backdropHazeState,
            accent = dynamicAccent,
            onToggleLike = onToggleLike,
            onRefetchLyrics = onRefetchLyrics,
            isRefetchingLyrics = isRefetchingLyrics,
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
            val hazeState = backdropHazeState ?: LocalFrostSoulHazeState.current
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
                            onValueChange = { raw ->
                                draftOffsetMs = (Math.round(raw / 50f) * 50L).coerceIn(-5_000L, 5_000L)
                            },
                            valueRange = -5_000f..5_000f,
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
    backdropHazeState: HazeState?,
    accent: Color,
    onToggleLike: () -> Unit,
    onRefetchLyrics: () -> Unit,
    isRefetchingLyrics: Boolean,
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
    val (glassGrain) = rememberPreference(GlassGrainIntensityKey, defaultValue = 0.35f)
    val (glassBlurRadius) = rememberPreference(BlurRadiusKey, defaultValue = 32f)
    val safeGrain = glassGrain.coerceIn(0f, 1f)
    val safeBlur = glassBlurRadius.coerceIn(22f, 52f)
    val dockShape = RoundedCornerShape(29.dp)
    val dockHazeSource = backdropHazeState ?: lyricsHazeState
    val hazeInput = remember(dockHazeSource) { HazeInput.Sources(dockHazeSource) }
    val blurStyle = remember(safeBlur, safeGrain) {
        HazeBlurStyle {
            blurRadius(safeBlur.dp)
            noiseFactor((safeGrain * 0.14f).coerceIn(0f, 0.14f))
            backgroundColor(Color(0xFF141219).copy(alpha = 0.28f))
            fallbackColorEffect(HazeColorEffect.tint(Color(0xFF16141C).copy(alpha = 0.68f)))
        }
    }

    // Floating segmented frosted glass quick-toggles dock (Offset, Refresh, Translate, Like)
    // with thin hairline dividers and no playback transport buttons.
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier =
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.systemBars.only(WindowInsetsSides.Bottom))
                .padding(horizontal = PlayerLayoutTokens.MasterHorizontalPadding, vertical = 14.dp)
                .height(58.dp)
                .clip(dockShape)
                .hazeBlur(
                    input = hazeInput,
                    style = blurStyle,
                )
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.13f),
                            accent.copy(alpha = 0.10f),
                            Color(0xFF100E15).copy(alpha = 0.42f),
                        ),
                    ),
                )
                .frostSoulBackdropBorder(dockShape)
                .padding(horizontal = 5.dp, vertical = 4.dp),
    ) {
        LyricsActionButton(
            painter = painterResource(R.drawable.tune),
            label = "Offset",
            contentDescription = "Adjust lyrics sync offset (${currentOffsetMs}ms)",
            onClick = onOpenOffset,
            enabled = !isRefetchingLyrics && !isTranslating,
            active = currentOffsetMs != 0L,
            accent = accent,
            modifier = Modifier.weight(1f).fillMaxHeight(),
        )
        LyricsDockDivider()
        LyricsActionButton(
            painter = painterResource(R.drawable.sync),
            label = "Refresh",
            contentDescription = "Refetch lyrics",
            onClick = onRefetchLyrics,
            enabled = !isRefetchingLyrics && !isTranslating,
            active = isRefetchingLyrics,
            accent = accent,
            modifier = Modifier.weight(1f).fillMaxHeight(),
        )
        LyricsDockDivider()
        Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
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
                accent = accent,
                modifier = Modifier.fillMaxSize(),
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
                                            if (selected) accent.copy(alpha = 0.18f)
                                            else Color.White.copy(alpha = 0.06f),
                                        )
                                        .border(
                                            width = 0.8.dp,
                                            color = if (selected) accent.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.10f),
                                            shape = RoundedCornerShape(16.dp),
                                        )
                                        .clickable { onChooseTranslationLanguage(language.code) }
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                ) {
                                    Text(
                                        text = language.name,
                                        color = if (selected) accent else Color.White,
                                        fontSize = 15.sp,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                        modifier = Modifier.weight(1f),
                                    )
                                    if (selected) {
                                        Text(
                                            text = "Selected",
                                            color = accent,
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
                            Text("Cancel", color = accent)
                        }
                    },
                )
            }
        }
        LyricsDockDivider()
        LyricsActionButton(
            painter = painterResource(if (isLiked) R.drawable.favorite else R.drawable.favorite_border),
            label = "Like",
            contentDescription = "Like this song",
            onClick = onToggleLike,
            enabled = !isRefetchingLyrics && !isTranslating,
            active = isLiked,
            accent = accent,
            modifier = Modifier.weight(1f).fillMaxHeight(),
        )
    }
}

@Composable
private fun LyricsDockDivider() {
    Box(
        modifier = Modifier
            .width(0.8.dp)
            .height(24.dp)
            .background(Color.White.copy(alpha = 0.14f)),
    )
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
    modifier: Modifier = Modifier,
) {
    val slotShape = RoundedCornerShape(24.dp)
    val interactionSource = remember { MutableInteractionSource() }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier =
            modifier
                .springPressFeedback(
                    interactionSource = interactionSource,
                    enabled = enabled,
                    pressedScale = SpringFeedbackDefaults.CompactPressScale,
                )
                .clip(slotShape)
                .then(
                    if (active) {
                        Modifier
                            .background(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        accent.copy(alpha = 0.36f),
                                        accent.copy(alpha = 0.14f),
                                    ),
                                ),
                                shape = slotShape,
                            )
                            .border(
                                width = 1.dp,
                                color = accent.copy(alpha = 0.50f),
                                shape = slotShape,
                            )
                    } else {
                        Modifier
                    },
                )
                .clickable(
                    enabled = enabled,
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick,
                )
                .padding(horizontal = 4.dp, vertical = 4.dp),
    ) {
        Icon(
            painter = painter,
            contentDescription = contentDescription,
            tint = if (active) Color.White else Color.White.copy(alpha = 0.84f),
            modifier = Modifier.size(19.dp),
        )
        Text(
            text = label,
            color = if (active) Color.White else FrostSoulOnSurfaceMuted,
            fontSize = LyricsControlLabelSize,
            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 2.dp),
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
    accent: Color,
    onSeek: (Long) -> Unit,
) {
    val emphasis by animateFloatAsState(
        targetValue = if (isCurrent) 1f else if (isPast) 0.60f else 0f,
        animationSpec = spring(dampingRatio = 0.82f, stiffness = 500f),
        label = "fs-karaoke-line-emphasis",
    )
    val pillEmphasis by animateFloatAsState(
        targetValue = if (isCurrent) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.84f, stiffness = 420f),
        label = "fs-karaoke-pill-emphasis",
    )
    val lineColor =
        when {
            isCurrent -> Color.White.copy(alpha = 0.70f)
            isPast -> FrostSoulOnSurfaceMuted.copy(alpha = 0.68f)
            else -> FrostSoulOnSurfaceMuted.copy(alpha = 0.44f)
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

    val pillShape = RoundedCornerShape(26.dp)
    val lineInteraction = remember { MutableInteractionSource() }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier =
            Modifier
                .fillMaxWidth()
                .springPressFeedback(
                    interactionSource = lineInteraction,
                    enabled = line.startMs >= 0L,
                    pressedScale = SpringFeedbackDefaults.SubtlePressScale,
                )
                .clip(pillShape)
                .then(
                    if (pillEmphasis > 0.01f) {
                        Modifier
                            .background(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(
                                        accent.copy(alpha = 0.34f * pillEmphasis),
                                        Color(0xFF121015).copy(alpha = 0.50f * pillEmphasis),
                                        accent.copy(alpha = 0.18f * pillEmphasis),
                                    ),
                                ),
                                shape = pillShape,
                            )
                            .border(
                                width = 1.dp,
                                brush = Brush.horizontalGradient(
                                    colors = listOf(
                                        accent.copy(alpha = 0.72f * pillEmphasis),
                                        accent.copy(alpha = 0.24f * pillEmphasis),
                                        accent.copy(alpha = 0.52f * pillEmphasis),
                                    ),
                                ),
                                shape = pillShape,
                            )
                    } else {
                        Modifier
                    },
                )
                .clickable(
                    enabled = line.startMs >= 0L,
                    interactionSource = lineInteraction,
                    indication = null,
                    onClick = { onSeek(line.startMs) },
                )
                .padding(
                    horizontal = 14.dp,
                    vertical = if (isCurrent) 10.dp else 2.dp,
                ),
    ) {
        if (isCurrent) {
            Icon(
                painter = painterResource(R.drawable.graphic_eq),
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(18.dp),
            )
        }
        Column(modifier = Modifier.weight(1f)) {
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
