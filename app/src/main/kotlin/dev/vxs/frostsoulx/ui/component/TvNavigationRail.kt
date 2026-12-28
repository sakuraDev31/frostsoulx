/*
 * ArchiveTune (2026)
 * © Rukamori — github.com/rukamori
 * GPL-3.0 License | Contributors: see git history
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package dev.vxs.frostsoulx.ui.component

import android.view.KeyEvent.KEYCODE_DPAD_CENTER
import android.view.KeyEvent.KEYCODE_ENTER
import android.view.KeyEvent.KEYCODE_NUMPAD_ENTER
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.vxs.frostsoulx.R
import dev.vxs.frostsoulx.ui.screens.Screens
import dev.vxs.frostsoulx.ui.theme.SpringFeedbackDefaults
import dev.vxs.frostsoulx.ui.theme.springPressFeedback

@Composable
fun TvNavigationRail(
    items: List<Screens>,
    selectedItemRoute: String?,
    modifier: Modifier = Modifier,
    firstItemFocusRequester: FocusRequester? = null,
    contentFocusRequester: FocusRequester? = null,
    showNowPlayingButton: Boolean = false,
    nowPlayingSelected: Boolean = false,
    onOpenNowPlaying: (() -> Unit)? = null,
    onItemClick: (Screens) -> Unit,
) {
    LaunchedEffect(firstItemFocusRequester) {
        firstItemFocusRequester?.requestFocus()
    }

    Surface(
        modifier = modifier.fillMaxHeight(),
        color = MaterialTheme.colorScheme.surfaceContainer,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (showNowPlayingButton && onOpenNowPlaying != null) {
                TvNavigationRailItem(
                    label = "Playing",
                    iconRes = R.drawable.play,
                    focusedIconRes = R.drawable.play,
                    selected = nowPlayingSelected,
                    modifier =
                        Modifier.then(
                            if (contentFocusRequester != null) {
                                Modifier.focusProperties {
                                    right = contentFocusRequester
                                }
                            } else {
                                Modifier
                            },
                        ),
                    onClick = onOpenNowPlaying,
                )
            }
            items.forEachIndexed { index, screen ->
                TvNavigationRailItem(
                    label = stringResource(screen.titleId),
                    iconRes = if (selectedItemRoute == screen.route) screen.iconIdActive else screen.iconIdInactive,
                    focusedIconRes = screen.iconIdActive,
                    selected = selectedItemRoute == screen.route,
                    modifier =
                        Modifier
                            .then(
                                if (index == 0 && firstItemFocusRequester != null) {
                                    Modifier.focusRequester(firstItemFocusRequester)
                                } else {
                                    Modifier
                                },
                            ).then(
                                if (contentFocusRequester != null) {
                                    Modifier.focusProperties {
                                        right = contentFocusRequester
                                    }
                                } else {
                                    Modifier
                                },
                            ),
                    onClick = { onItemClick(screen) },
                )
            }
        }
    }
}

@Composable
private fun TvNavigationRailItem(
    label: String,
    iconRes: Int,
    focusedIconRes: Int,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val focused = interactionSource.collectIsFocusedAsState().value
    val scale by animateFloatAsState(
        targetValue = if (focused) 1.06f else 1f,
        animationSpec =
            spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow,
            ),
        label = "tv_rail_scale",
    )
    val containerColor by animateColorAsState(
        targetValue =
            when {
                focused -> MaterialTheme.colorScheme.secondaryContainer
                selected -> MaterialTheme.colorScheme.surfaceContainerHighest
                else -> MaterialTheme.colorScheme.surfaceContainerLow
            },
        label = "tv_rail_container",
    )
    val contentColor by animateColorAsState(
        targetValue =
            when {
                focused -> MaterialTheme.colorScheme.onSecondaryContainer
                selected -> MaterialTheme.colorScheme.onSurface
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            },
        label = "tv_rail_content",
    )
    val borderColor by animateColorAsState(
        targetValue = if (focused) MaterialTheme.colorScheme.primary else Color.Transparent,
        label = "tv_rail_border",
    )
    val itemShape = RoundedCornerShape(24.dp)

    Column(
        modifier =
            modifier
                .scale(scale)
                .width(96.dp)
                .springPressFeedback(
                    interactionSource = interactionSource,
                    pressedScale = SpringFeedbackDefaults.CompactPressScale,
                ).clip(itemShape)
                .background(containerColor, itemShape)
                .border(width = if (focused) 2.dp else 0.dp, color = borderColor, shape = itemShape)
                .onKeyEvent { event ->
                    if (event.type != KeyEventType.KeyDown) return@onKeyEvent false
                    when (event.key) {
                        Key(KEYCODE_DPAD_CENTER.toLong()),
                        Key(KEYCODE_ENTER.toLong()),
                        Key(KEYCODE_NUMPAD_ENTER.toLong()),
                        -> {
                            onClick()
                            true
                        }

                        else -> {
                            false
                        }
                    }
                }.clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    role = Role.Tab,
                    onClick = onClick,
                ).padding(horizontal = 8.dp, vertical = 9.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(
            modifier = Modifier.size(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(if (selected || focused) focusedIconRes else iconRes),
                contentDescription = label,
                tint = contentColor,
            )
        }
        Text(
            text = label,
            color = contentColor,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected || focused) FontWeight.SemiBold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
