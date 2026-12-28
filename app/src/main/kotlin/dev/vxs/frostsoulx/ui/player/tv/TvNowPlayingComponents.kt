/*
 * ArchiveTune (2026)
 * © Rukamori — github.com/rukamori
 * GPL-3.0 License | Contributors: see git history
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package dev.vxs.frostsoulx.ui.player.tv

import android.view.KeyEvent.KEYCODE_DPAD_CENTER
import android.view.KeyEvent.KEYCODE_DPAD_LEFT
import android.view.KeyEvent.KEYCODE_DPAD_RIGHT
import android.view.KeyEvent.KEYCODE_ENTER
import android.view.KeyEvent.KEYCODE_NUMPAD_ENTER
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

internal fun Key.isTvSelectKey(): Boolean =
    this == Key(KEYCODE_DPAD_CENTER.toLong()) ||
        this == Key(KEYCODE_ENTER.toLong()) ||
        this == Key(KEYCODE_NUMPAD_ENTER.toLong())

internal fun formatTvClock(durationMs: Long): String {
    val totalSeconds = (durationMs.coerceAtLeast(0L) / 1_000L).toInt()
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%d:%02d".format(minutes, seconds)
}

@Composable
internal fun TvIconCircleButton(
    iconRes: Int,
    contentDescription: String,
    accent: Color,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    active: Boolean = false,
    primary: Boolean = false,
    size: Dp = 48.dp,
    iconSize: Dp = 24.dp,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val focused = interactionSource.collectIsFocusedAsState().value
    val scale by animateFloatAsState(
        targetValue = if (focused) 1.12f else 1f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 380f),
        label = "tv_icon_scale",
    )
    val bgColor by animateColorAsState(
        targetValue = when {
            primary -> if (focused) Color.White else Color.White.copy(alpha = 0.16f)
            focused -> Color.White.copy(alpha = 0.24f)
            active -> accent.copy(alpha = 0.26f)
            else -> Color.White.copy(alpha = 0.08f)
        },
        label = "tv_icon_bg",
    )
    val borderColor = when {
        focused -> Color.White
        primary -> Color.White.copy(alpha = 0.85f)
        active -> accent.copy(alpha = 0.82f)
        else -> Color.White.copy(alpha = 0.16f)
    }
    val tint = when {
        primary -> if (focused) Color(0xFF0A0C10) else Color.White
        !enabled -> Color.White.copy(alpha = 0.30f)
        active -> Color.White
        else -> Color.White.copy(alpha = 0.90f)
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .scale(scale)
            .size(size)
            .clip(CircleShape)
            .background(bgColor, CircleShape)
            .border(
                width = if (focused || primary) 2.dp else 1.dp,
                color = borderColor,
                shape = CircleShape,
            )
            .onKeyEvent { event ->
                if (enabled && event.type == KeyEventType.KeyDown && event.key.isTvSelectKey()) {
                    onClick()
                    true
                } else {
                    false
                }
            }
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            ),
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(iconSize),
        )
    }
}

@Composable
internal fun TvGlassPillButton(
    label: String,
    accent: Color,
    modifier: Modifier = Modifier,
    iconRes: Int? = null,
    active: Boolean = false,
    selectedLight: Boolean = false,
    enabled: Boolean = true,
    fontSize: TextUnit = 13.sp,
    horizontalPadding: Dp = 14.dp,
    verticalPadding: Dp = 8.dp,
    iconSize: Dp = 16.dp,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val focused = interactionSource.collectIsFocusedAsState().value
    val scale by animateFloatAsState(
        targetValue = if (focused) 1.05f else 1f,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 400f),
        label = "tv_pill_scale",
    )
    val shape = RoundedCornerShape(999.dp)
    val bgBrush = when {
        selectedLight -> Brush.horizontalGradient(
            listOf(Color.White.copy(alpha = 0.94f), Color.White.copy(alpha = 0.80f)),
        )
        focused -> Brush.horizontalGradient(
            listOf(Color.White.copy(alpha = 0.28f), Color.White.copy(alpha = 0.18f)),
        )
        active -> Brush.horizontalGradient(
            listOf(accent.copy(alpha = 0.44f), accent.copy(alpha = 0.22f)),
        )
        else -> Brush.horizontalGradient(
            listOf(Color.White.copy(alpha = 0.13f), Color.White.copy(alpha = 0.08f)),
        )
    }
    val borderColor = when {
        focused -> Color.White
        selectedLight -> Color.White.copy(alpha = 0.95f)
        active -> accent.copy(alpha = 0.85f)
        else -> Color.White.copy(alpha = 0.18f)
    }
    val contentColor = when {
        selectedLight -> accent
        !enabled -> Color.White.copy(alpha = 0.36f)
        focused || active -> Color.White
        else -> Color.White.copy(alpha = 0.86f)
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier
            .scale(scale)
            .clip(shape)
            .background(bgBrush, shape)
            .border(
                width = if (focused) 2.dp else 1.dp,
                color = borderColor,
                shape = shape,
            )
            .onKeyEvent { event ->
                if (enabled && event.type == KeyEventType.KeyDown && event.key.isTvSelectKey()) {
                    onClick()
                    true
                } else {
                    false
                }
            }
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = horizontalPadding, vertical = verticalPadding),
    ) {
        if (iconRes != null) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(iconSize),
            )
        }
        Text(
            text = label,
            color = contentColor,
            fontSize = fontSize,
            fontWeight = if (selectedLight || active || focused) FontWeight.SemiBold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
internal fun TvGlassActionCard(
    iconRes: Int,
    title: String,
    subtitle: String? = null,
    accent: Color,
    modifier: Modifier = Modifier,
    active: Boolean = false,
    enabled: Boolean = true,
    trailingBadge: String? = null,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val focused = interactionSource.collectIsFocusedAsState().value
    val scale by animateFloatAsState(
        targetValue = if (focused) 1.03f else 1f,
        animationSpec = spring(dampingRatio = 0.8f, stiffness = 400f),
        label = "tv_card_scale",
    )
    val shape = RoundedCornerShape(16.dp)
    val bgColor by animateColorAsState(
        targetValue = when {
            focused -> Color.White.copy(alpha = 0.22f)
            active -> accent.copy(alpha = 0.26f)
            else -> Color.White.copy(alpha = 0.08f)
        },
        label = "tv_card_bg",
    )
    val borderColor = when {
        focused -> Color.White
        active -> accent.copy(alpha = 0.80f)
        else -> Color.White.copy(alpha = 0.14f)
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
            .scale(scale)
            .clip(shape)
            .background(bgColor, shape)
            .border(
                width = if (focused) 2.dp else 1.dp,
                color = borderColor,
                shape = shape,
            )
            .onKeyEvent { event ->
                if (enabled && event.type == KeyEventType.KeyDown && event.key.isTvSelectKey()) {
                    onClick()
                    true
                } else {
                    false
                }
            }
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 14.dp, vertical = 12.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(if (active || focused) accent.copy(alpha = 0.34f) else Color.White.copy(alpha = 0.10f)),
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = if (enabled) Color.White else Color.White.copy(alpha = 0.36f),
                modifier = Modifier.size(20.dp),
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = if (enabled) Color.White else Color.White.copy(alpha = 0.42f),
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    color = Color.White.copy(alpha = if (enabled) 0.68f else 0.30f),
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (!trailingBadge.isNullOrBlank()) {
            Text(
                text = trailingBadge,
                color = if (active) Color.White else accent,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (active) accent.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.12f))
                    .padding(horizontal = 8.dp, vertical = 3.dp),
            )
        }
    }
}

@Composable
internal fun TvDpadSliderRow(
    label: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    step: Float,
    accent: Color,
    enabled: Boolean = true,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val focused = interactionSource.collectIsFocusedAsState().value
    val shape = RoundedCornerShape(14.dp)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                if (focused) Color.White.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.06f),
                shape,
            )
            .border(
                width = if (focused) 1.5.dp else 1.dp,
                color = if (focused) Color.White.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.10f),
                shape = shape,
            )
            .padding(horizontal = 14.dp, vertical = 6.dp),
    ) {
        Text(
            text = label,
            color = if (enabled) Color.White.copy(alpha = 0.88f) else Color.White.copy(alpha = 0.36f),
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.width(116.dp),
        )
        Slider(
            value = value.coerceIn(valueRange.start, valueRange.endInclusive),
            onValueChange = onValueChange,
            valueRange = valueRange,
            enabled = enabled,
            interactionSource = interactionSource,
            colors = SliderDefaults.colors(
                thumbColor = if (focused) Color.White else accent,
                activeTrackColor = accent,
                inactiveTrackColor = Color.White.copy(alpha = 0.22f),
                disabledThumbColor = Color.White.copy(alpha = 0.25f),
                disabledActiveTrackColor = Color.White.copy(alpha = 0.25f),
            ),
            modifier = Modifier
                .weight(1f)
                .onKeyEvent { event ->
                    if (!enabled || event.type != KeyEventType.KeyDown) return@onKeyEvent false
                    when (event.key) {
                        Key(KEYCODE_DPAD_LEFT.toLong()) -> {
                            onValueChange((value - step).coerceIn(valueRange.start, valueRange.endInclusive))
                            true
                        }
                        Key(KEYCODE_DPAD_RIGHT.toLong()) -> {
                            onValueChange((value + step).coerceIn(valueRange.start, valueRange.endInclusive))
                            true
                        }
                        else -> false
                    }
                },
        )
        Spacer(Modifier.width(2.dp))
        Text(
            text = valueText,
            color = if (enabled) Color.White else Color.White.copy(alpha = 0.36f),
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.width(58.dp),
        )
    }
}
