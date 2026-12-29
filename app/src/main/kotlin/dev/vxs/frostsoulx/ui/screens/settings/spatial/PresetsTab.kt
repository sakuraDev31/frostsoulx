package dev.vxs.frostsoulx.ui.screens.settings.spatial

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.datastore.preferences.core.edit
import dev.vxs.frostsoulx.R
import dev.vxs.frostsoulx.constants.ConvolverActiveIrPresetKey
import dev.vxs.frostsoulx.constants.ConvolverIrPresetsKey
import dev.vxs.frostsoulx.constants.StereoSurroundSavedPresetsKey
import dev.vxs.frostsoulx.playback.ImmersiveAudioPreset
import dev.vxs.frostsoulx.playback.ImmersiveAudioRuntime
import dev.vxs.frostsoulx.playback.ImmersiveControls
import dev.vxs.frostsoulx.playback.WavImpulseResponse
import dev.vxs.frostsoulx.ui.utils.safeLaunch
import dev.vxs.frostsoulx.utils.dataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

@Composable
fun PresetsTab(
    presets: List<ImmersiveAudioPreset>,
    currentControls: ImmersiveControls,
    activeEffectName: String?,
    activeIrPresetId: String = "",
    onApplyPreset: (ImmersiveAudioPreset) -> Unit,
    onSaveCurrentAsPreset: (name: String) -> Unit,
    onRenamePreset: (index: Int, newName: String) -> Unit,
    onDeletePreset: (index: Int) -> Unit,
    onRestorePreset: (index: Int, preset: ImmersiveAudioPreset) -> Unit,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp),
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var showSaveDialog by remember { mutableStateOf(false) }
    var savePresetName by remember { mutableStateOf("") }
    var renameTargetIndex by remember { mutableStateOf<Int?>(null) }
    var renameTargetName by remember { mutableStateOf("") }

    var showSaveIrDialog by remember { mutableStateOf(false) }
    var pendingIrBytes by remember { mutableStateOf<ByteArray?>(null) }
    var pendingIrName by remember { mutableStateOf("") }

    val irPickerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    val bytes = withContext(Dispatchers.IO) {
                        context.contentResolver.openInputStream(uri)?.use { stream ->
                            val output = java.io.ByteArrayOutputStream()
                            val buffer = ByteArray(8192)
                            while (true) {
                                val count = stream.read(buffer)
                                if (count < 0) break
                                require(output.size() + count <= 32 * 1024 * 1024) { "IR WAV must be 32 MB or smaller" }
                                output.write(buffer, 0, count)
                            }
                            output.toByteArray()
                        } ?: error("Could not read selected file")
                    }
                    withContext(Dispatchers.Default) { WavImpulseResponse.decode(bytes) }
                    val defaultName = runCatching {
                        context.contentResolver.query(uri, arrayOf(android.provider.OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                            if (cursor.moveToFirst()) cursor.getString(0)?.substringBeforeLast('.') else null
                        }
                    }.getOrNull().orEmpty().ifBlank { "Custom Space" }.take(64)

                    pendingIrBytes = bytes
                    pendingIrName = defaultName
                    showSaveIrDialog = true
                }.onFailure {
                    snackbarHostState.showSnackbar(it.message ?: "Could not import WAV IR")
                }
            }
        }
    }

    if (presets.isEmpty()) {
        // Empty state: one sentence plus action buttons
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(horizontal = SpatialAudioTokens.ScreenPadding),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.padding(bottom = contentPadding.calculateBottomPadding() + 40.dp),
            ) {
                Surface(
                    modifier = Modifier.size(56.dp),
                    shape = CircleShape,
                    color = SpatialAudioTokens.SurfaceContainerHigh,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            painter = painterResource(R.drawable.bookmark),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp),
                        )
                    }
                }

                Text(
                    text = "No saved presets yet. Adjust your sound space, import custom room IRs (.wav), or save your current setup.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 24.dp),
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Button(
                        onClick = {
                            savePresetName = if (!activeEffectName.isNullOrBlank()) "$activeEffectName custom" else "My setup"
                            showSaveDialog = true
                        },
                        shape = SpatialAudioTokens.PillShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                    ) {
                        Text(
                            text = "Save setup",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            irPickerLauncher.safeLaunch(arrayOf("audio/*", "application/octet-stream"), context)
                        },
                        shape = SpatialAudioTokens.PillShape,
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.snippet_folder),
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(
                            text = "Import IR (.wav)",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }
    } else {
        LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = SpatialAudioTokens.ScreenPadding,
                end = SpatialAudioTokens.ScreenPadding,
                top = 8.dp,
                bottom = contentPadding.calculateBottomPadding() + SpatialAudioTokens.SectionGap,
            ),
            verticalArrangement = Arrangement.spacedBy(SpatialAudioTokens.RowGap),
        ) {
            // Count header + Save & Import buttons
            item(key = "presets_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${presets.size} ${if (presets.size == 1) "preset" else "presets"}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        TextButton(
                            onClick = {
                                irPickerLauncher.safeLaunch(arrayOf("audio/*", "application/octet-stream"), context)
                            },
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.snippet_folder),
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.primary,
                            )
                            Spacer(modifier = Modifier.size(4.dp))
                            Text(
                                text = "Import IR",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }

                        TextButton(
                            onClick = {
                                savePresetName = if (!activeEffectName.isNullOrBlank()) "$activeEffectName custom" else "My setup"
                                showSaveDialog = true
                            },
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.add),
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.primary,
                            )
                            Spacer(modifier = Modifier.size(4.dp))
                            Text(
                                text = "Save setup",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
            }

            // List of saved presets
            itemsIndexed(
                items = presets,
                key = { index, item -> "${item.name}_${item.createdAt}_$index" },
            ) { index, preset ->
                var menuExpanded by remember { mutableStateOf(false) }

                val formattedDate = remember(preset.createdAt) {
                    val sdf = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())
                    sdf.format(Date(preset.createdAt))
                }

                val isUsingThisPreset = remember(preset, currentControls, activeIrPresetId) {
                    if (preset.customIrPresetId.isNotBlank()) {
                        activeIrPresetId == preset.customIrPresetId
                    } else {
                        activeIrPresetId.isBlank() &&
                            preset.intensity == currentControls.intensity &&
                            preset.roomPreset == currentControls.roomPreset &&
                            preset.roomMix == currentControls.roomMix &&
                            preset.stereoWidth == currentControls.stereoWidth &&
                            preset.bassWidth == currentControls.bassWidth &&
                            preset.bassGainDb == currentControls.bassGainDb &&
                            preset.outputGainDb == currentControls.outputGainDb &&
                            preset.azimuth == currentControls.azimuth &&
                            preset.elevation == currentControls.elevation &&
                            preset.distance == currentControls.distance &&
                            preset.orbitEnabled == currentControls.orbitEnabled
                    }
                }

                SpatialCard(
                    isActive = isUsingThisPreset,
                    onClick = { onApplyPreset(preset) },
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        // 40dp leading tonal circle (keeps extra horizontal width for preset/IR names)
                        Surface(
                            modifier = Modifier.size(40.dp),
                            shape = CircleShape,
                            color = if (isUsingThisPreset) MaterialTheme.colorScheme.primaryContainer else SpatialAudioTokens.SurfaceContainerHigh,
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    painter = painterResource(R.drawable.bookmark),
                                    contentDescription = null,
                                    tint = if (isUsingThisPreset) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }

                        // Preset name (full width, up to 2 lines), then Custom IR badge + date/subtitle
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Text(
                                text = preset.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            val subtitle = buildString {
                                append(formattedDate)
                                if (preset.customIrPresetId.isBlank()) {
                                    if (preset.basedOn.isNotBlank()) {
                                        append(" · ")
                                        append(preset.basedOn)
                                    } else {
                                        append(" · ")
                                        append(preset.roomPreset.label)
                                    }
                                }
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                if (preset.customIrPresetId.isNotBlank()) {
                                    Surface(
                                        shape = SpatialAudioTokens.PillShape,
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                    ) {
                                        Text(
                                            text = "Custom IR",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            maxLines = 1,
                                            softWrap = false,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        )
                                    }
                                }
                                Text(
                                    text = subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false),
                                )
                            }
                        }

                        // Use / Using pill button
                        if (isUsingThisPreset) {
                            Button(
                                onClick = { onApplyPreset(preset) },
                                shape = SpatialAudioTokens.PillShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary,
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.height(34.dp),
                            ) {
                                Text(
                                    text = "Using ✓",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    maxLines = 1,
                                    softWrap = false,
                                )
                            }
                        } else {
                            OutlinedButton(
                                onClick = { onApplyPreset(preset) },
                                shape = SpatialAudioTokens.PillShape,
                                border = ButtonDefaults.outlinedButtonBorder.copy(
                                    width = SpatialAudioTokens.StrokeHairline,
                                ),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                modifier = Modifier.height(34.dp),
                            ) {
                                Text(
                                    text = "Use",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    softWrap = false,
                                )
                            }
                        }

                        // Overflow menu (Rename, Share as text/JSON, Delete with undo)
                        Box {
                            IconButton(
                                onClick = { menuExpanded = true },
                                modifier = Modifier.size(32.dp),
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.more_vert),
                                    contentDescription = "Preset options",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp),
                                )
                            }

                            DropdownMenu(
                                expanded = menuExpanded,
                                onDismissRequest = { menuExpanded = false },
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Rename") },
                                    leadingIcon = {
                                        Icon(
                                            painter = painterResource(R.drawable.edit),
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    },
                                    onClick = {
                                        menuExpanded = false
                                        renameTargetIndex = index
                                        renameTargetName = preset.name
                                    },
                                )

                                DropdownMenuItem(
                                    text = { Text("Share as text") },
                                    leadingIcon = {
                                        Icon(
                                            painter = painterResource(R.drawable.share),
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    },
                                    onClick = {
                                        menuExpanded = false
                                        val shareText = "FrostSoulX Spatial Preset: ${preset.name}\n" +
                                            "Room: ${preset.roomPreset.label}, Reverb: ${preset.reverbTimeSeconds}s\n" +
                                            "Stereo Width: ${preset.stereoWidth * 2}×, Bass Gain: ${preset.bassGainDb}dB"
                                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_SUBJECT, "Spatial Preset: ${preset.name}")
                                            putExtra(Intent.EXTRA_TEXT, shareText)
                                        }
                                        context.startActivity(Intent.createChooser(shareIntent, "Share Preset"))
                                    },
                                )

                                DropdownMenuItem(
                                    text = { Text("Share as JSON") },
                                    leadingIcon = {
                                        Icon(
                                            painter = painterResource(R.drawable.share),
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    },
                                    onClick = {
                                        menuExpanded = false
                                        val jsonString = preset.toJson().toString(2)
                                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                            type = "application/json"
                                            putExtra(Intent.EXTRA_SUBJECT, "${preset.name}.json")
                                            putExtra(Intent.EXTRA_TEXT, jsonString)
                                        }
                                        context.startActivity(Intent.createChooser(shareIntent, "Share Preset JSON"))
                                    },
                                )

                                DropdownMenuItem(
                                    text = { Text("Delete", color = MaterialTheme.colorScheme.error) },
                                    leadingIcon = {
                                        Icon(
                                            painter = painterResource(R.drawable.delete),
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    },
                                    onClick = {
                                        menuExpanded = false
                                        val deletedPreset = preset
                                        val deletedIndex = index
                                        onDeletePreset(deletedIndex)
                                        scope.launch {
                                            val result = snackbarHostState.showSnackbar(
                                                message = "Preset \"${deletedPreset.name}\" deleted",
                                                actionLabel = "Undo",
                                            )
                                            if (result == SnackbarResult.ActionPerformed) {
                                                onRestorePreset(deletedIndex, deletedPreset)
                                            }
                                        }
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Save Preset Dialog
    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text("Save current setup") },
            text = {
                OutlinedTextField(
                    value = savePresetName,
                    onValueChange = { savePresetName = it },
                    label = { Text("Preset name") },
                    singleLine = true,
                    shape = SpatialAudioTokens.InputShape,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val name = savePresetName.trim().ifEmpty { "My setup" }
                        onSaveCurrentAsPreset(name)
                        showSaveDialog = false
                        scope.launch {
                            snackbarHostState.showSnackbar("Preset \"$name\" saved")
                        }
                    },
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) {
                    Text("Cancel")
                }
            },
            shape = SpatialAudioTokens.CardShape,
            containerColor = SpatialAudioTokens.SurfaceContainerHigh,
        )
    }

    // Rename Preset Dialog
    renameTargetIndex?.let { targetIndex ->
        AlertDialog(
            onDismissRequest = { renameTargetIndex = null },
            title = { Text("Rename preset") },
            text = {
                OutlinedTextField(
                    value = renameTargetName,
                    onValueChange = { renameTargetName = it },
                    label = { Text("New name") },
                    singleLine = true,
                    shape = SpatialAudioTokens.InputShape,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val name = renameTargetName.trim()
                        if (name.isNotEmpty()) {
                            onRenamePreset(targetIndex, name)
                        }
                        renameTargetIndex = null
                    },
                ) {
                    Text("Rename")
                }
            },
            dismissButton = {
                TextButton(onClick = { renameTargetIndex = null }) {
                    Text("Cancel")
                }
            },
            shape = SpatialAudioTokens.CardShape,
            containerColor = SpatialAudioTokens.SurfaceContainerHigh,
        )
    }

    // Save Custom IR Dialog
    if (showSaveIrDialog) {
        AlertDialog(
            onDismissRequest = { showSaveIrDialog = false },
            title = { Text("Save custom acoustic space") },
            text = {
                OutlinedTextField(
                    value = pendingIrName,
                    onValueChange = { pendingIrName = it.take(64) },
                    label = { Text("Room / venue name") },
                    singleLine = true,
                    shape = SpatialAudioTokens.InputShape,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val bytes = pendingIrBytes
                        val name = pendingIrName.trim()
                        if (bytes != null && name.isNotBlank()) {
                            val id = UUID.randomUUID().toString()
                            val filename = "$id.wav"
                            scope.launch {
                                withContext(Dispatchers.IO) {
                                    File(File(context.filesDir, "convolver-ir").apply { mkdirs() }, filename).writeBytes(bytes)
                                }
                                val decoded = withContext(Dispatchers.Default) { WavImpulseResponse.decode(bytes) }
                                ImmersiveAudioRuntime.setCustomIr(decoded)

                                context.dataStore.edit { prefs ->
                                    val raw = prefs[ConvolverIrPresetsKey] ?: "[]"
                                    val array = JSONArray(raw)
                                    array.put(JSONObject().put("id", id).put("name", name).put("file", filename))
                                    prefs[ConvolverIrPresetsKey] = array.toString()
                                    prefs[ConvolverActiveIrPresetKey] = id

                                    val irPreset = ImmersiveAudioPreset.fromControls(
                                        name = name,
                                        controls = currentControls,
                                        customIrPresetId = id,
                                        basedOn = "Custom IR",
                                    )
                                    val updated = presets + irPreset
                                    prefs[StereoSurroundSavedPresetsKey] = ImmersiveAudioPreset.encodeAll(updated)
                                }
                                snackbarHostState.showSnackbar("Imported and activated \"$name\"")
                            }
                        }
                        showSaveIrDialog = false
                    },
                ) {
                    Text("Save & Activate")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveIrDialog = false }) {
                    Text("Cancel")
                }
            },
            shape = SpatialAudioTokens.CardShape,
            containerColor = SpatialAudioTokens.SurfaceContainerHigh,
        )
    }
}
