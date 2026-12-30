/*
 * ArchiveTune (2026)
 * © Rukamori — github.com/rukamori
 * GPL-3.0 License | Contributors: see git history
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package dev.vxs.frostsoulx.ui.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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

/**
 * Cinematic Smart TV side navigation rail:
 * - Icons-only (68dp) at rest so artwork fills the screen.
 * - Smoothly expands to 196dp with labels when any rail item receives D-pad focus.
 * - Uses translucent dark styling, 16dp corners, 1.08x focus lift, and a white focus ring.
 */
@Composable
fun TvNavigationRail(
    items: List<Screens>,
    selectedItemRoute: String?,
    modifier: Modifier = Modifier,
    firstItemFocusRequester: FocusRequester? = null,
    nowPlayingFocusRequester: FocusRequester? = null,
    contentFocusRequester: FocusRequester? = null,
    showNowPlayingButton: Boolean = false,
    nowPlayingSelected: Boolean = false,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    onOpenNowPlaying: (() -> Unit)? = null,
    onItemClick: (Screens) -> Unit,
) {
    var isRailFocused by remember { mutableStateOf(false) }
    val railWidth by animateDpAsState(
        targetValue = if (isRailFocused) 196.dp else 72.dp,
        animationSpec = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow),
        label = "tv_rail_width",
    )

    LaunchedEffect(firstItemFocusRequester) {
        firstItemFocusRequester?.requestFocus()
    }

    Box(
        modifier =
            modifier
                .width(railWidth)
                .fillMaxHeight()
                .onFocusChanged { isRailFocused = it.hasFocus }
                .background(
                    Brush.horizontalGradient(
                        0f to Color(0xD907080C),
                        0.78f to Color(0x9907080C),
                        1f to if (isRailFocused) Color(0x5507080C) else Color.Transparent,
                    ),
                ),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.Start,
        ) {
            if (showNowPlayingButton && onOpenNowPlaying != null) {
                TvNavigationRailItem(
                    label = "Playing",
                    iconRes = R.drawable.play,
                    focusedIconRes = R.drawable.play,
                    selected = nowPlayingSelected,
                    expanded = isRailFocused,
                    accentColor = accentColor,
                    modifier =
                        Modifier
                            .then(
                                if (nowPlayingFocusRequester != null) {
                                    Modifier.focusRequester(nowPlayingFocusRequester)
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
                    onClick = onOpenNowPlaying,
                )
            }
            items.forEachIndexed { index, screen ->
                TvNavigationRailItem(
                    label = stringResource(screen.titleId),
                    iconRes = if (selectedItemRoute == screen.route) screen.iconIdActive else screen.iconIdInactive,
                    focusedIconRes = screen.iconIdActive,
                    selected = selectedItemRoute == screen.route,
                    expanded = isRailFocused,
                    accentColor = accentColor,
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
    expanded: Boolean,
    accentColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val focused = interactionSource.collectIsFocusedAsState().value
    val scale by animateFloatAsState(
        targetValue = if (focused) TvStyleTokens.FocusScale else 1f,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow),
        label = "tv_rail_scale",
    )
    val containerColor by animateColorAsState(
        targetValue =
            when {
                focused -> Color.White.copy(alpha = 0.18f)
                selected -> accentColor.copy(alpha = 0.24f)
                else -> Color.Transparent
            },
        label = "tv_rail_container",
    )
    val contentColor by animateColorAsState(
        targetValue =
            when {
                focused -> Color.White
                selected -> accentColor
                else -> Color.White.copy(alpha = 0.68f)
            },
        label = "tv_rail_content",
    )
    val borderColor by animateColorAsState(
        targetValue = if (focused) Color.White else Color.Transparent,
        label = "tv_rail_border",
    )
    val itemShape = TvStyleTokens.PanelShape

    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .scale(scale)
                .springPressFeedback(
                    interactionSource = interactionSource,
                    pressedScale = SpringFeedbackDefaults.CompactPressScale,
                ).clip(itemShape)
                .background(containerColor, itemShape)
                .border(width = if (focused) 2.dp else 0.dp, color = borderColor, shape = itemShape)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    role = Role.Tab,
                    onClick = onClick,
                ).padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start,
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
        AnimatedVisibility(
            visible = expanded,
            enter = fadeIn(tween(150)) + expandHorizontally(tween(180)),
            exit = fadeOut(tween(100)) + shrinkHorizontally(tween(140)),
        ) {
            Text(
                text = label,
                color = contentColor,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = if (selected || focused) FontWeight.SemiBold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(start = 14.dp),
            )
        }
    }
}
