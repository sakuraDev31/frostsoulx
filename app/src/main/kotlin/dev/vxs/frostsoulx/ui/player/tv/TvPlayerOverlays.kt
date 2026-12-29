/*
 * ArchiveTune (2026)
 * © Rukamori — github.com/rukamori
 * GPL-3.0 License | Contributors: see git history
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package dev.vxs.frostsoulx.ui.player.tv

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.edit
import coil3.compose.AsyncImage
import dev.vxs.frostsoulx.R
import dev.vxs.frostsoulx.constants.ConvolverActiveIrPresetKey
import dev.vxs.frostsoulx.constants.EqualizerBandLevelsMbKey
import dev.vxs.frostsoulx.constants.EqualizerEnabledKey
import dev.vxs.frostsoulx.constants.EqualizerSelectedProfileIdKey
import dev.vxs.frostsoulx.constants.SpatialActiveEffectIdKey
import dev.vxs.frostsoulx.constants.StereoSurroundSavedPresetsKey
import dev.vxs.frostsoulx.models.MediaMetadata
import dev.vxs.frostsoulx.playback.EqualizerJson
import dev.vxs.frostsoulx.playback.ImmersiveAudioPreset
import dev.vxs.frostsoulx.playback.ImmersiveAudioRuntime
import dev.vxs.frostsoulx.playback.ImmersiveControls
import dev.vxs.frostsoulx.playback.ImmersiveRoomPreset
import dev.vxs.frostsoulx.playback.PlayerConnection
import dev.vxs.frostsoulx.ui.screens.settings.readSpatialControls
import dev.vxs.frostsoulx.ui.screens.settings.spatial.BuiltInSpatialEffects
import dev.vxs.frostsoulx.ui.screens.settings.spatial.EqPreset
import dev.vxs.frostsoulx.ui.screens.settings.writeSpatialControls
import dev.vxs.frostsoulx.utils.dataStore
import dev.vxs.frostsoulx.utils.oem.SystemMediaControlResolver
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

internal enum class TvPlayerOverlayPage {
    NONE,
    SPATIAL,
    MORE_OPTIONS,
    SLEEP_TIMER,
    LYRICS_OFFSET,
    TRANSLATE,
}

@Composable
private fun TvOverlayScrimFrame(
    title: String,
    subtitle: String,
    accent: Color,
    onDismiss: () -> Unit,
    headerAction: @Composable (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    BackHandler(onBack = onDismiss)
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .focusGroup()
            .background(Color(0xB8050609))
            .padding(horizontal = 32.dp, vertical = 24.dp),
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 1040.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xEE181A22),
                            Color(0xF4101218),
                        ),
                    ),
                    RoundedCornerShape(28.dp),
                )
                .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(28.dp))
                .padding(horizontal = 28.dp, vertical = 22.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height(34.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(accent),
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = subtitle,
                        color = Color.White.copy(alpha = 0.65f),
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (headerAction != null) {
                    headerAction()
                }
                TvIconCircleButton(
                    iconRes = R.drawable.close,
                    contentDescription = "Close",
                    accent = accent,
                    size = 42.dp,
                    iconSize = 20.dp,
                    onClick = onDismiss,
                )
            }
            Spacer(Modifier.height(18.dp))
            content()
        }
    }
}

/**
 * Shared D-pad-first Spatial Sound page used both inside the TV Now Playing player
 * and when opening Settings -> Spatial Audio on Smart TV.
 */
@Composable
internal fun TvSpatialAudioContent(
    accent: Color,
    onDismiss: () -> Unit,
    fullScreenBackdrop: Boolean = false,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val preferences by context.dataStore.data.collectAsState(initial = null)
    var controls by remember { mutableStateOf(ImmersiveAudioRuntime.currentControls()) }
    val activeEffectId = preferences?.get(SpatialActiveEffectIdKey) ?: "studio"
    val savedPresets = remember(preferences) {
        ImmersiveAudioPreset.decodeAll(preferences?.get(StereoSurroundSavedPresetsKey) ?: "[]")
    }
    var eqEnabled by remember { mutableStateOf(false) }
    var selectedEqPreset by remember { mutableStateOf(EqPreset.FLAT) }
    val eqBands = remember { mutableStateListOf(0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f) }
    val eqLabels = remember { listOf("31 Hz", "63 Hz", "125 Hz", "250 Hz", "500 Hz", "1 kHz", "2 kHz", "4 kHz", "8 kHz", "16 kHz") }
    var eqLoaded by remember { mutableStateOf(false) }
    // 0 = Effects & Tune, 1 = My Presets, 2 = Equalizer
    var spatialTab by remember { mutableIntStateOf(0) }
    val toggleFocusRequester = remember { FocusRequester() }

    LaunchedEffect(preferences) {
        val p = preferences ?: return@LaunchedEffect
        controls = readSpatialControls(p)
        if (!eqLoaded) {
            eqEnabled = p[EqualizerEnabledKey] ?: false
            val raw = p[EqualizerBandLevelsMbKey]
            if (!raw.isNullOrBlank()) {
                val levels = runCatching { EqualizerJson.json.decodeFromString<List<Int>>(raw) }.getOrNull()
                if (!levels.isNullOrEmpty()) {
                    levels.forEachIndexed { idx, mb ->
                        if (idx < eqBands.size) eqBands[idx] = (mb / 100f).coerceIn(-12f, 12f)
                    }
                }
            }
            val profile = p[EqualizerSelectedProfileIdKey]
            if (!profile.isNullOrBlank()) {
                selectedEqPreset = EqPreset.entries.firstOrNull { it.label.equals(profile, ignoreCase = true) } ?: EqPreset.CUSTOM
            }
            eqLoaded = true
        }
    }

    LaunchedEffect(Unit) {
        delay(60L)
        runCatching { toggleFocusRequester.requestFocus() }
    }

    fun applyControls(next: ImmersiveControls) {
        val sanitized = next.sanitized()
        controls = sanitized
        ImmersiveAudioRuntime.applyControls(sanitized)
        scope.launch {
            context.dataStore.edit { writeSpatialControls(it, sanitized) }
        }
    }

    fun saveEqState(preset: EqPreset, enabled: Boolean = eqEnabled) {
        selectedEqPreset = preset
        eqEnabled = enabled
        val levelsMb = eqBands.map { (it * 100f).roundToInt() }
        scope.launch {
            context.dataStore.edit { prefs ->
                prefs[EqualizerBandLevelsMbKey] = EqualizerJson.json.encodeToString(levelsMb)
                prefs[EqualizerEnabledKey] = enabled
                prefs[EqualizerSelectedProfileIdKey] = if (preset == EqPreset.CUSTOM) "custom" else preset.label.lowercase()
            }
        }
    }

    val roomPresets = remember {
        listOf(
            ImmersiveRoomPreset.STUDIO,
            ImmersiveRoomPreset.CONCERT_HALL,
            ImmersiveRoomPreset.CATHEDRAL,
            ImmersiveRoomPreset.MEDIUM_HALL,
            ImmersiveRoomPreset.OPEN_ROAD,
            ImmersiveRoomPreset.CLOSED_CAR,
            ImmersiveRoomPreset.STADIUM,
        )
    }

    val body: @Composable () -> Unit = {
        TvOverlayScrimFrame(
            title = "Spatial Audio & EQ",
            subtitle = if (controls.enabled) "Active • D-pad Left/Right adjusts sliders" else "Disabled • Turn on to preview room presets",
            accent = accent,
            onDismiss = onDismiss,
            headerAction = {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    TvGlassPillButton(
                        label = if (controls.enabled) "On" else "Off",
                        iconRes = R.drawable.spatial_audio_ring,
                        active = controls.enabled,
                        selectedLight = controls.enabled,
                        accent = accent,
                        horizontalPadding = 18.dp,
                        verticalPadding = 9.dp,
                        modifier = Modifier.focusRequester(toggleFocusRequester),
                        onClick = { applyControls(controls.copy(enabled = !controls.enabled)) },
                    )
                    TvGlassPillButton(
                        label = "Reset",
                        iconRes = R.drawable.replay,
                        accent = accent,
                        onClick = {
                            if (spatialTab == 2) {
                                eqBands.indices.forEach { eqBands[it] = 0f }
                                saveEqState(EqPreset.FLAT, eqEnabled)
                            } else {
                                applyControls(ImmersiveControls(enabled = controls.enabled))
                                scope.launch {
                                    context.dataStore.edit { it[SpatialActiveEffectIdKey] = "studio" }
                                }
                            }
                        },
                    )
                }
            },
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .padding(bottom = 14.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color.White.copy(alpha = 0.08f))
                    .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(999.dp))
                    .padding(4.dp),
            ) {
                TvGlassPillButton(
                    label = "Effects & Fine Tune",
                    selectedLight = spatialTab == 0,
                    accent = accent,
                    onClick = { spatialTab = 0 },
                )
                TvGlassPillButton(
                    label = "My Presets (${savedPresets.size})",
                    selectedLight = spatialTab == 1,
                    accent = accent,
                    onClick = { spatialTab = 1 },
                )
                TvGlassPillButton(
                    label = "Equalizer",
                    selectedLight = spatialTab == 2,
                    accent = accent,
                    onClick = { spatialTab = 2 },
                )
            }

            when (spatialTab) {
                0 -> Row(
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(336.dp),
                ) {
                    // Left column: Built-in spatial presets
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .weight(0.46f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                    ) {
                        Text(
                            text = "SOUNDSTAGE PRESETS",
                            color = Color.White.copy(alpha = 0.52f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(bottom = 2.dp),
                        )
                        BuiltInSpatialEffects.forEach { effect ->
                            val isSelected = controls.enabled && activeEffectId == effect.id
                            TvGlassActionCard(
                                iconRes = effect.iconRes,
                                title = effect.name,
                                subtitle = effect.description,
                                active = isSelected,
                                trailingBadge = if (isSelected) "Active" else effect.category.label,
                                accent = accent,
                                modifier = Modifier.fillMaxWidth(),
                                onClick = {
                                    applyControls(effect.toControls(enabled = true))
                                    scope.launch {
                                        context.dataStore.edit {
                                            it[SpatialActiveEffectIdKey] = effect.id
                                            it.remove(ConvolverActiveIrPresetKey)
                                        }
                                    }
                                },
                            )
                        }
                    }

                    // Right column: D-pad fine-tune controls
                    Column(
                        verticalArrangement = Arrangement.spacedBy(9.dp),
                        modifier = Modifier
                            .weight(0.54f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                    ) {
                        Text(
                            text = "FINE TUNE",
                            color = Color.White.copy(alpha = 0.52f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        TvDpadSliderRow(
                            label = "Intensity",
                            valueText = "${(controls.intensity * 100f).roundToInt()}%",
                            value = controls.intensity,
                            valueRange = 0f..1f,
                            step = 0.05f,
                            accent = accent,
                            enabled = controls.enabled,
                            onValueChange = { applyControls(controls.copy(intensity = it)) },
                        )
                        TvDpadSliderRow(
                            label = "Stereo Width",
                            valueText = "${(controls.stereoWidth * 100f).roundToInt()}%",
                            value = controls.stereoWidth,
                            valueRange = 0f..1f,
                            step = 0.05f,
                            accent = accent,
                            enabled = controls.enabled,
                            onValueChange = { applyControls(controls.copy(stereoWidth = it)) },
                        )
                        TvDpadSliderRow(
                            label = "Room Mix",
                            valueText = "${(controls.roomMix * 100f).roundToInt()}%",
                            value = controls.roomMix,
                            valueRange = 0f..1f,
                            step = 0.05f,
                            accent = accent,
                            enabled = controls.enabled,
                            onValueChange = { applyControls(controls.copy(roomMix = it)) },
                        )
                        TvDpadSliderRow(
                            label = "Reflection",
                            valueText = "${(controls.reflectionAmount * 100f).roundToInt()}%",
                            value = controls.reflectionAmount,
                            valueRange = 0f..1f,
                            step = 0.05f,
                            accent = accent,
                            enabled = controls.enabled,
                            onValueChange = { applyControls(controls.copy(reflectionAmount = it)) },
                        )
                        TvDpadSliderRow(
                            label = "Room Size",
                            valueText = "${(controls.roomSize * 100f).roundToInt()}%",
                            value = controls.roomSize,
                            valueRange = 0f..1f,
                            step = 0.05f,
                            accent = accent,
                            enabled = controls.enabled,
                            onValueChange = { applyControls(controls.copy(roomSize = it)) },
                        )
                        TvDpadSliderRow(
                            label = "Dampening",
                            valueText = "${(controls.dampening * 100f).roundToInt()}%",
                            value = controls.dampening,
                            valueRange = 0f..1f,
                            step = 0.05f,
                            accent = accent,
                            enabled = controls.enabled,
                            onValueChange = { applyControls(controls.copy(dampening = it)) },
                        )
                        TvDpadSliderRow(
                            label = "Bass Boost",
                            valueText = "%+.1f dB".format(controls.bassGainDb),
                            value = controls.bassGainDb,
                            valueRange = -12f..6f,
                            step = 0.5f,
                            accent = accent,
                            enabled = controls.enabled,
                            onValueChange = { applyControls(controls.copy(bassGainDb = it)) },
                        )
                        TvDpadSliderRow(
                            label = "Reverb Decay",
                            valueText = "%.1f s".format(controls.reverbTimeSeconds),
                            value = controls.reverbTimeSeconds,
                            valueRange = 0.2f..8f,
                            step = 0.2f,
                            accent = accent,
                            enabled = controls.enabled,
                            onValueChange = { applyControls(controls.copy(reverbTimeSeconds = it)) },
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(top = 4.dp),
                        ) {
                            TvGlassPillButton(
                                label = if (controls.orbitEnabled) "8D Orbit: On" else "8D Orbit: Off",
                                iconRes = R.drawable.waves,
                                active = controls.enabled && controls.orbitEnabled,
                                enabled = controls.enabled,
                                accent = accent,
                                onClick = { applyControls(controls.copy(orbitEnabled = !controls.orbitEnabled)) },
                            )
                        }
                        Text(
                            text = "ROOM ACOUSTICS",
                            color = Color.White.copy(alpha = 0.52f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                        ) {
                            roomPresets.forEach { preset ->
                                TvGlassPillButton(
                                    label = preset.label,
                                    active = controls.enabled && controls.roomPreset == preset,
                                    enabled = controls.enabled,
                                    accent = accent,
                                    fontSize = 12.sp,
                                    horizontalPadding = 12.dp,
                                    verticalPadding = 7.dp,
                                    onClick = { applyControls(controls.copy(roomPreset = preset)) },
                                )
                            }
                        }
                    }
                }

                1 -> Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(336.dp)
                        .verticalScroll(rememberScrollState()),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "SAVED PRESETS",
                            color = Color.White.copy(alpha = 0.52f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        TvGlassPillButton(
                            label = "Save Current Preset",
                            iconRes = R.drawable.add,
                            accent = accent,
                            onClick = {
                                val nextIndex = savedPresets.size + 1
                                val snapshot = ImmersiveAudioPreset.fromControls(
                                    name = "TV Preset $nextIndex",
                                    controls = controls,
                                    basedOn = activeEffectId,
                                )
                                scope.launch {
                                    context.dataStore.edit { prefs ->
                                        prefs[StereoSurroundSavedPresetsKey] = ImmersiveAudioPreset.encodeAll(savedPresets + snapshot)
                                    }
                                }
                            },
                        )
                    }
                    if (savedPresets.isEmpty()) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp),
                        ) {
                            Text(
                                text = "No saved presets yet. Tune Effects & click Save Current Preset.",
                                color = Color.White.copy(alpha = 0.55f),
                                fontSize = 14.sp,
                            )
                        }
                    } else {
                        savedPresets.forEach { preset ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                TvGlassActionCard(
                                    iconRes = R.drawable.tune,
                                    title = preset.name,
                                    subtitle = "${preset.roomPreset.label} • Width ${(preset.stereoWidth * 100f).roundToInt()}% • Bass %+.1f dB".format(preset.bassGainDb),
                                    trailingBadge = "Apply",
                                    accent = accent,
                                    modifier = Modifier.weight(1f),
                                    onClick = { applyControls(preset.toControls().copy(enabled = true)) },
                                )
                                TvIconCircleButton(
                                    iconRes = R.drawable.delete,
                                    contentDescription = "Delete preset",
                                    accent = Color(0xFFFF4D5A),
                                    size = 42.dp,
                                    iconSize = 18.dp,
                                    onClick = {
                                        val updated = savedPresets.filterNot { it.createdAt == preset.createdAt && it.name == preset.name }
                                        scope.launch {
                                            context.dataStore.edit { prefs ->
                                                prefs[StereoSurroundSavedPresetsKey] = ImmersiveAudioPreset.encodeAll(updated)
                                            }
                                        }
                                    },
                                )
                            }
                        }
                    }
                }

                else -> Column(
                    verticalArrangement = Arrangement.spacedBy(9.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(336.dp)
                        .verticalScroll(rememberScrollState()),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                    ) {
                        TvGlassPillButton(
                            label = if (eqEnabled) "EQ: On" else "EQ: Off",
                            iconRes = R.drawable.equalizer,
                            active = eqEnabled,
                            selectedLight = eqEnabled,
                            accent = accent,
                            onClick = { saveEqState(selectedEqPreset, !eqEnabled) },
                        )
                        EqPreset.entries.forEach { preset ->
                            TvGlassPillButton(
                                label = preset.label,
                                active = selectedEqPreset == preset,
                                accent = accent,
                                fontSize = 12.sp,
                                onClick = {
                                    if (preset != EqPreset.CUSTOM) {
                                        preset.gainsDb.forEachIndexed { idx, gain ->
                                            if (idx < eqBands.size) eqBands[idx] = gain
                                        }
                                    }
                                    saveEqState(preset, true)
                                },
                            )
                        }
                    }
                    eqLabels.forEachIndexed { idx, label ->
                        TvDpadSliderRow(
                            label = label,
                            valueText = "%+.1f dB".format(eqBands[idx]),
                            value = eqBands[idx],
                            valueRange = -12f..12f,
                            step = 0.5f,
                            accent = accent,
                            enabled = eqEnabled,
                            onValueChange = { next ->
                                eqBands[idx] = next
                                saveEqState(EqPreset.CUSTOM, true)
                            },
                        )
                    }
                }
            }
        }
    }

    if (fullScreenBackdrop) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF0A0C10)),
        ) {
            body()
        }
    } else {
        body()
    }
}

@Composable
internal fun TvMoreOptionsOverlay(
    mediaMetadata: MediaMetadata?,
    codecBadges: List<String>,
    isLiked: Boolean,
    spatialEnabled: Boolean,
    sleepTimerLabel: String?,
    lyricsOffsetMs: Long,
    autoLoadMore: Boolean,
    playbackSpeed: Float,
    accent: Color,
    playerConnection: PlayerConnection,
    onOpenSpatial: () -> Unit,
    onOpenSleepTimer: () -> Unit,
    onOpenOffset: () -> Unit,
    onOpenTranslate: () -> Unit,
    onToggleInfinity: () -> Unit,
    onRefetchLyrics: () -> Unit,
    onOpenAlbum: () -> Unit,
    onOpenArtist: (String) -> Unit,
    onMinimizePlayer: () -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val firstFocus = remember { FocusRequester() }
    val speedOptions = remember { listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f) }

    LaunchedEffect(Unit) {
        delay(60L)
        runCatching { firstFocus.requestFocus() }
    }

    val title = mediaMetadata?.title.orEmpty().ifBlank { "Nothing playing" }
    val artist = mediaMetadata?.artists?.joinToString(" • ") { it.name }.orEmpty().ifBlank { "Unknown artist" }
    val albumId = mediaMetadata?.album?.id?.takeIf { it.isNotBlank() }
    val artistId = mediaMetadata?.artists?.firstOrNull { !it.id.isNullOrBlank() }?.id

    TvOverlayScrimFrame(
        title = "More Options",
        subtitle = "Track details & quick controls",
        accent = accent,
        onDismiss = onDismiss,
    ) {
        // Track summary header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Color.White.copy(alpha = 0.06f))
                .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(18.dp))
                .padding(12.dp),
        ) {
            AsyncImage(
                model = mediaMetadata?.thumbnailUrl,
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF1C2029)),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = Color.White,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = artist,
                    color = Color.White.copy(alpha = 0.72f),
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (codecBadges.isNotEmpty()) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    codecBadges.forEachIndexed { idx, badge ->
                        Text(
                            text = badge,
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (idx == 0) accent.copy(alpha = 0.72f) else Color.White.copy(alpha = 0.14f))
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        // 2-column D-pad action grid
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                TvGlassActionCard(
                    iconRes = R.drawable.spatial_audio_ring,
                    title = "Spatial Audio",
                    subtitle = if (spatialEnabled) "Enabled" else "Off",
                    active = spatialEnabled,
                    accent = accent,
                    modifier = Modifier
                        .weight(1f)
                        .focusRequester(firstFocus),
                    onClick = onOpenSpatial,
                )
                TvGlassActionCard(
                    iconRes = R.drawable.bedtime,
                    title = "Sleep Timer",
                    subtitle = sleepTimerLabel ?: "Off",
                    active = sleepTimerLabel != null,
                    accent = accent,
                    modifier = Modifier.weight(1f),
                    onClick = onOpenSleepTimer,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                TvGlassActionCard(
                    iconRes = R.drawable.bluetooth,
                    title = "Audio Output",
                    subtitle = "Switch speaker or TV output",
                    accent = accent,
                    modifier = Modifier.weight(1f),
                    onClick = { SystemMediaControlResolver.openMediaOutputSwitcher(context) },
                )
                TvGlassActionCard(
                    iconRes = R.drawable.all_inclusive,
                    title = "Infinity Mode",
                    subtitle = if (autoLoadMore) "Auto-loading up to 4 hrs" else "Off",
                    active = autoLoadMore,
                    accent = accent,
                    modifier = Modifier.weight(1f),
                    onClick = onToggleInfinity,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                TvGlassActionCard(
                    iconRes = R.drawable.sync,
                    title = "Lyrics Offset",
                    subtitle = if (lyricsOffsetMs == 0L) "Default (0 ms)" else "%+d ms".format(lyricsOffsetMs),
                    active = lyricsOffsetMs != 0L,
                    accent = accent,
                    modifier = Modifier.weight(1f),
                    onClick = onOpenOffset,
                )
                TvGlassActionCard(
                    iconRes = R.drawable.translate,
                    title = "Lyrics Translation",
                    subtitle = "Toggle translated / romanized lines",
                    accent = accent,
                    modifier = Modifier.weight(1f),
                    onClick = onOpenTranslate,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                TvGlassActionCard(
                    iconRes = R.drawable.speed,
                    title = "Playback Speed",
                    subtitle = "Current: %.2gx (click to cycle)".format(playbackSpeed),
                    trailingBadge = "%.2gx".format(playbackSpeed),
                    active = playbackSpeed != 1.0f,
                    accent = accent,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        val currentIndex = speedOptions.indexOfFirst { kotlin.math.abs(it - playbackSpeed) < 0.05f }
                        val nextSpeed = speedOptions[(currentIndex + 1) % speedOptions.size]
                        playerConnection.service.setPlaybackSpeed(nextSpeed)
                    },
                )
                TvGlassActionCard(
                    iconRes = R.drawable.lyrics,
                    title = "Refetch Lyrics",
                    subtitle = "Reload synced lyrics for this track",
                    accent = accent,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        onRefetchLyrics()
                        onDismiss()
                    },
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                TvGlassActionCard(
                    iconRes = R.drawable.album,
                    title = "Go to Album",
                    subtitle = mediaMetadata?.album?.title ?: "No album link",
                    enabled = albumId != null,
                    accent = accent,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        onDismiss()
                        onOpenAlbum()
                    },
                )
                TvGlassActionCard(
                    iconRes = R.drawable.artist,
                    title = "Go to Artist",
                    subtitle = artist,
                    enabled = artistId != null,
                    accent = accent,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        if (artistId != null) {
                            onDismiss()
                            onOpenArtist(artistId)
                        }
                    },
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                TvGlassActionCard(
                    iconRes = if (isLiked) R.drawable.favorite else R.drawable.favorite_border,
                    title = if (isLiked) "Remove from Likes" else "Like Track",
                    subtitle = if (isLiked) "Saved in Liked Songs" else "Save to Liked Songs",
                    active = isLiked,
                    accent = Color(0xFFFF4D5A),
                    modifier = Modifier.weight(1f),
                    onClick = { playerConnection.toggleLike() },
                )
                TvGlassActionCard(
                    iconRes = R.drawable.share,
                    title = "Share Song",
                    subtitle = "Send YouTube Music link",
                    enabled = mediaMetadata?.id?.isNotBlank() == true,
                    accent = accent,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        val id = mediaMetadata?.id ?: return@TvGlassActionCard
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, "https://music.youtube.com/watch?v=$id")
                        }
                        runCatching {
                            context.startActivity(Intent.createChooser(sendIntent, title))
                        }
                        onDismiss()
                    },
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                TvGlassActionCard(
                    iconRes = R.drawable.auto_awesome,
                    title = "AOD Mode",
                    subtitle = "Open full-screen ambient lyrics display",
                    accent = accent,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        onDismiss()
                        playerConnection.aodModeEnabled.value = true
                    },
                )
                TvGlassActionCard(
                    iconRes = R.drawable.expand_more,
                    title = "Minimize Player",
                    subtitle = "Return to Home / Navigation",
                    accent = accent,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        onDismiss()
                        onMinimizePlayer()
                    },
                )
            }
        }
    }
}

@Composable
internal fun TvSleepTimerOverlay(
    playerConnection: PlayerConnection,
    activeLabel: String?,
    accent: Color,
    onDismiss: () -> Unit,
) {
    val firstFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        delay(60L)
        runCatching { firstFocus.requestFocus() }
    }
    val presets = remember {
        listOf(
            -1 to "End of song",
            10 to "10 minutes",
            15 to "15 minutes",
            30 to "30 minutes",
            45 to "45 minutes",
            60 to "60 minutes",
            90 to "90 minutes",
        )
    }

    TvOverlayScrimFrame(
        title = "Sleep Timer",
        subtitle = if (activeLabel != null) "Timer active • $activeLabel remaining" else "Automatically pause playback",
        accent = accent,
        onDismiss = onDismiss,
        headerAction = if (activeLabel != null) {
            {
                TvGlassPillButton(
                    label = "Turn Off",
                    iconRes = R.drawable.close,
                    active = true,
                    accent = Color(0xFFFF4D5A),
                    onClick = {
                        playerConnection.service.sleepTimer.clear()
                        onDismiss()
                    },
                )
            }
        } else {
            null
        },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            presets.chunked(2).forEachIndexed { rowIdx, pair ->
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    pair.forEachIndexed { colIdx, (minutes, label) ->
                        TvGlassActionCard(
                            iconRes = if (minutes == -1) R.drawable.music_note else R.drawable.timer,
                            title = label,
                            subtitle = if (minutes == -1) "Pause after current track" else "Pause in $minutes min",
                            accent = accent,
                            modifier = Modifier
                                .weight(1f)
                                .then(if (rowIdx == 0 && colIdx == 0) Modifier.focusRequester(firstFocus) else Modifier),
                            onClick = {
                                playerConnection.service.sleepTimer.start(minutes)
                                onDismiss()
                            },
                        )
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
internal fun TvLyricsOffsetOverlay(
    currentOffsetMs: Long,
    accent: Color,
    onSetOffsetMs: (Long) -> Unit,
    onDismiss: () -> Unit,
) {
    val centerFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        delay(60L)
        runCatching { centerFocus.requestFocus() }
    }

    TvOverlayScrimFrame(
        title = "Lyrics Sync Offset",
        subtitle = "Fine-tune lyric timing with live preview",
        accent = accent,
        onDismiss = onDismiss,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
        ) {
            Text(
                text = if (currentOffsetMs == 0L) "0 ms" else "%+d ms".format(currentOffsetMs),
                color = Color.White,
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "Positive values show lyrics earlier • Negative values delay lyrics",
                color = Color.White.copy(alpha = 0.65f),
                fontSize = 13.sp,
            )
            TvDpadSliderRow(
                label = "Sync Offset",
                valueText = "%+d ms".format(currentOffsetMs),
                value = currentOffsetMs.toFloat(),
                valueRange = -3_000f..3_000f,
                step = 100f,
                accent = accent,
                onValueChange = { onSetOffsetMs(it.roundToInt().toLong()) },
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TvGlassPillButton(
                    label = "-500 ms",
                    accent = accent,
                    onClick = { onSetOffsetMs((currentOffsetMs - 500L).coerceIn(-30_000L, 30_000L)) },
                )
                TvGlassPillButton(
                    label = "-100 ms",
                    accent = accent,
                    onClick = { onSetOffsetMs((currentOffsetMs - 100L).coerceIn(-30_000L, 30_000L)) },
                )
                TvGlassPillButton(
                    label = "Reset",
                    iconRes = R.drawable.replay,
                    active = currentOffsetMs == 0L,
                    selectedLight = currentOffsetMs == 0L,
                    accent = accent,
                    modifier = Modifier.focusRequester(centerFocus),
                    onClick = { onSetOffsetMs(0L) },
                )
                TvGlassPillButton(
                    label = "+100 ms",
                    accent = accent,
                    onClick = { onSetOffsetMs((currentOffsetMs + 100L).coerceIn(-30_000L, 30_000L)) },
                )
                TvGlassPillButton(
                    label = "+500 ms",
                    accent = accent,
                    onClick = { onSetOffsetMs((currentOffsetMs + 500L).coerceIn(-30_000L, 30_000L)) },
                )
            }
        }
    }
}

@Composable
internal fun TvTranslateOverlay(
    hasTranslation: Boolean,
    hasRomanization: Boolean,
    showTranslation: Boolean,
    showRomanization: Boolean,
    accent: Color,
    onToggleTranslation: () -> Unit,
    onToggleRomanization: () -> Unit,
    onRefetchLyrics: () -> Unit,
    onDismiss: () -> Unit,
) {
    val firstFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        delay(60L)
        runCatching { firstFocus.requestFocus() }
    }

    TvOverlayScrimFrame(
        title = "Translate & Romanize",
        subtitle = "Display extra lyric layers right below the active line",
        accent = accent,
        onDismiss = onDismiss,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            TvGlassActionCard(
                iconRes = R.drawable.translate,
                title = "Show Translation",
                subtitle = if (hasTranslation) {
                    if (showTranslation) "Visible under synced lyrics" else "Available for this track"
                } else {
                    "No translated lyric track loaded for this song yet"
                },
                active = hasTranslation && showTranslation,
                trailingBadge = when {
                    !hasTranslation -> "Unavailable"
                    showTranslation -> "On"
                    else -> "Off"
                },
                accent = accent,
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(firstFocus),
                onClick = onToggleTranslation,
            )
            TvGlassActionCard(
                iconRes = R.drawable.lyrics,
                title = "Show Romanization",
                subtitle = if (hasRomanization) {
                    if (showRomanization) "Visible under synced lyrics" else "Available for this track"
                } else {
                    "No romanized lyric track loaded for this song yet"
                },
                active = hasRomanization && showRomanization,
                trailingBadge = when {
                    !hasRomanization -> "Unavailable"
                    showRomanization -> "On"
                    else -> "Off"
                },
                accent = accent,
                modifier = Modifier.fillMaxWidth(),
                onClick = onToggleRomanization,
            )
            if (!hasTranslation && !hasRomanization) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = 0.06f))
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.info),
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.72f),
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = "Tip: Refetching lyrics or opening the track on mobile to translate with AI stores translated lines for TV playback.",
                        color = Color.White.copy(alpha = 0.72f),
                        fontSize = 12.sp,
                        modifier = Modifier.weight(1f),
                    )
                    TvGlassPillButton(
                        label = "Refetch",
                        iconRes = R.drawable.sync,
                        accent = accent,
                        onClick = {
                            onRefetchLyrics()
                            onDismiss()
                        },
                    )
                }
            }
        }
    }
}
