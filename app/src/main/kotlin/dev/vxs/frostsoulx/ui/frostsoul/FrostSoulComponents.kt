/*
 * ArchiveTune (2026)
 * © Rukamori — github.com/rukamori
 * GPL-3.0 License | Contributors: see git history
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package dev.vxs.frostsoulx.ui.frostsoul

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.InfiniteTransition
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.ui.draw.shadow
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.graphics.luminance
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.animation.animateColorAsState
import dev.vxs.frostsoulx.LocalPlayerConnection
import dev.vxs.frostsoulx.ui.player.frostsoul.rememberFrostSoulPalette
import dev.vxs.frostsoulx.ui.screens.settings.spatial.ContrastGuard
import kotlinx.coroutines.flow.MutableStateFlow
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import coil3.compose.AsyncImage
import dev.vxs.frostsoulx.R
import dev.vxs.frostsoulx.constants.BlurRadiusKey
import dev.vxs.frostsoulx.constants.GlassGrainIntensityKey
import dev.vxs.frostsoulx.ui.theme.LocalSpringFeedbackConfig
import dev.vxs.frostsoulx.ui.theme.SpringFeedbackDefaults
import dev.vxs.frostsoulx.ui.theme.springPressFeedback
import dev.vxs.frostsoulx.utils.rememberPreference
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.request.crossfade
import kotlin.math.abs

@Composable
fun FSButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    emphasized: Boolean = true,
) {
    val colors = FrostSoulTheme.colors
    val shape = FrostSoulTheme.shapes.pill
    val emphasizedSurface = Color.Black.copy(alpha = if (colors.background.luminance() < 0.5f) 0.92f else 1f)
    val emphasizedInk = if (emphasizedSurface.luminance() < 0.5f) Color.White else Color.Black
    val interactionSource = remember { MutableInteractionSource() }
    Row(
        horizontalArrangement = Arrangement.spacedBy(FrostSoulTheme.spacing.small, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
        modifier =
            modifier
                .heightIn(min = 48.dp)
                .springPressFeedback(
                    interactionSource = interactionSource,
                    enabled = enabled,
                    pressedScale = SpringFeedbackDefaults.DefaultPressScale,
                ).clip(shape)
                .background(
                    if (emphasized) {
                        Brush.horizontalGradient(listOf(emphasizedSurface, emphasizedSurface))
                    } else {
                        Brush.horizontalGradient(
                            listOf(colors.surfaceRaised, colors.surface),
                        )
                    },
                    shape,
                ).border(
                    BorderStroke(1.dp, if (emphasized) colors.onSurface.copy(alpha = 0.28f) else colors.outline),
                    shape,
                ).clickable(
                    enabled = enabled,
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick,
                ).padding(horizontal = FrostSoulTheme.spacing.large, vertical = FrostSoulTheme.spacing.medium),
    ) {
        leading?.invoke()
        FSText(
            text = label,
            style = FrostSoulTheme.typography.label,
            color = if (emphasized) emphasizedInk else colors.onSurface,
            maxLines = 1,
        )
        trailing?.invoke()
    }
}

@Composable
fun FSIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    enabled: Boolean = true,
    highlighted: Boolean = false,
    icon: @Composable () -> Unit,
) {
    val colors = FrostSoulTheme.colors
    val shape = CircleShape
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        contentAlignment = Alignment.Center,
        modifier =
            modifier
                .size(44.dp)
                .springPressFeedback(
                    interactionSource = interactionSource,
                    enabled = enabled,
                    pressedScale = SpringFeedbackDefaults.IconPressScale,
                ).clip(shape)
                .background(
                    if (highlighted) colors.accent.copy(alpha = 0.16f) else colors.surfaceGlass,
                    shape,
                ).border(
                    BorderStroke(1.dp, if (highlighted) colors.accent.copy(alpha = 0.52f) else colors.outline.copy(alpha = 0.72f)),
                    shape,
                ).clickable(enabled = enabled, indication = null, interactionSource = interactionSource) {
                    onClick()
                }.frostSoulGlow(if (highlighted) colors.accent else Color.Transparent, alpha = 0.22f),
    ) {
        icon()
    }
}

@Composable
fun FSGlassCard(
    modifier: Modifier = Modifier,
    shape: androidx.compose.ui.graphics.Shape = FrostSoulTheme.shapes.large,
    contentPadding: PaddingValues = PaddingValues(FrostSoulTheme.spacing.large),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val (glassGrain) = rememberPreference(GlassGrainIntensityKey, defaultValue = 0.35f)
    val isLight = FrostSoulTheme.colors.background.luminance() > 0.5f
    val interactionSource = remember { MutableInteractionSource() }
    val shadowModifier = if (isLight) {
        Modifier.shadow(
            elevation = 3.dp,
            shape = shape,
            clip = false,
            spotColor = Color(0x18000000),
            ambientColor = Color(0x0C000000),
        )
    } else {
        Modifier
    }
    Column(
        modifier =
            modifier
                .then(
                    if (onClick != null) {
                        Modifier.springPressFeedback(
                            interactionSource = interactionSource,
                            pressedScale = SpringFeedbackDefaults.SubtlePressScale,
                        )
                    } else {
                        Modifier
                    },
                ).then(shadowModifier)
                .clip(shape)
                .frostSoulTexturedGlass(grain = glassGrain, shape = shape)
                .then(
                    if (onClick != null) {
                        Modifier.clickable(
                            indication = null,
                            interactionSource = interactionSource,
                            onClick = onClick,
                        )
                    } else {
                        Modifier
                    },
                ).padding(contentPadding),
        content = content,
    )
}

@Composable
fun FSAlbumArt(
    artworkUrl: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    shape: androidx.compose.ui.graphics.Shape = FrostSoulTheme.shapes.medium,
    circular: Boolean = false,
    showGlow: Boolean = false,
) {
    val context = LocalContext.current
    val actualShape = if (circular) CircleShape else shape
    val request = remember(artworkUrl, context) {
        ImageRequest.Builder(context)
            .data(artworkUrl)
            .memoryCachePolicy(CachePolicy.ENABLED)
            .diskCachePolicy(CachePolicy.ENABLED)
            .crossfade(true)
            .build()
    }
    Box(
        modifier =
            modifier
                .clip(actualShape)
                .background(FrostSoulTheme.colors.surfaceRaised, actualShape)
                .then(if (showGlow) Modifier.frostSoulGlow() else Modifier),
    ) {
        AsyncImage(
            model = request,
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, Color.Black.copy(alpha = 0.14f)),
                        ),
                    ),
        )
    }
}

@Composable
fun FSListItem(
    title: String,
    subtitle: String?,
    artworkUrl: String?,
    modifier: Modifier = Modifier,
    isActive: Boolean = false,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val colors = FrostSoulTheme.colors
    val shape = FrostSoulTheme.shapes.medium
    val interactionSource = remember { MutableInteractionSource() }
    Row(
        horizontalArrangement = Arrangement.spacedBy(FrostSoulTheme.spacing.medium),
        verticalAlignment = Alignment.CenterVertically,
        modifier =
            modifier
                .springPressFeedback(
                    interactionSource = interactionSource,
                    pressedScale = SpringFeedbackDefaults.SubtlePressScale,
                ).clip(shape)
                .background(if (isActive) colors.accent.copy(alpha = 0.12f) else Color.Transparent, shape)
                .combinedClickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick,
                    onLongClick = onLongClick,
                ).padding(horizontal = FrostSoulTheme.spacing.medium, vertical = FrostSoulTheme.spacing.small),
    ) {
        FSAlbumArt(
            artworkUrl = artworkUrl,
            contentDescription = null,
            modifier = Modifier.size(54.dp),
        )
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(FrostSoulTheme.spacing.micro)) {
            FSText(
                text = title,
                color = if (isActive) colors.accentBright else colors.onSurface,
                style = FrostSoulTheme.typography.body,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            subtitle?.takeIf { it.isNotBlank() }?.let {
                FSText(
                    text = it,
                    color = colors.onSurfaceMuted,
                    style = FrostSoulTheme.typography.bodyMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        trailing?.invoke()
    }
}

@Composable
fun FSAlbumCard(
    title: String,
    subtitle: String?,
    artworkUrl: String?,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    badge: String? = null,
    width: Dp = 154.dp,
    artworkAspectRatio: Float = 1f,
    showPlayOverlay: Boolean = false,
) {
    val interactionSource = remember { MutableInteractionSource() }
    Column(
        verticalArrangement = Arrangement.spacedBy(FrostSoulTheme.spacing.small),
        modifier = modifier
            .width(width)
            .springPressFeedback(
                interactionSource = interactionSource,
                pressedScale = SpringFeedbackDefaults.DefaultPressScale,
            ).clickable(
                indication = null,
                interactionSource = interactionSource,
                onClick = onClick,
            ),
    ) {
        Box {
            FSAlbumArt(
                artworkUrl = artworkUrl,
                contentDescription = title,
                showGlow = false,
                modifier = Modifier.fillMaxWidth().aspectRatio(artworkAspectRatio),
            )
            if (showPlayOverlay) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier =
                        Modifier
                            .align(Alignment.Center)
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.92f)),
                ) {
                    FSIcon(
                        painter = painterResource(R.drawable.play),
                        contentDescription = "Play $title",
                        tint = Color(0xFF001416),
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
            badge?.let {
                FSText(
                    text = it,
                    color = Color(0xFF001416),
                    style = FrostSoulTheme.typography.overline,
                    modifier =
                        Modifier
                            .align(Alignment.TopStart)
                            .padding(FrostSoulTheme.spacing.small)
                            .clip(FrostSoulTheme.shapes.pill)
                            .background(FrostSoulTheme.colors.accentBright)
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
        }
        FSText(
            text = title,
            color = FrostSoulTheme.colors.onSurface,
            style = FrostSoulTheme.typography.label,
            maxLines = 2,
            minLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        subtitle?.takeIf { it.isNotBlank() }?.let {
            FSText(
                text = it,
                color = FrostSoulTheme.colors.onSurfaceMuted,
                style = FrostSoulTheme.typography.bodyMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun FSArtistCard(
    name: String,
    artworkUrl: String?,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(FrostSoulTheme.spacing.small),
        modifier = modifier
            .width(128.dp)
            .springPressFeedback(
                interactionSource = interactionSource,
                pressedScale = SpringFeedbackDefaults.DefaultPressScale,
            ).clip(FrostSoulTheme.shapes.medium)
            .clickable(
                indication = null,
                interactionSource = interactionSource,
                onClick = onClick,
            ),
    ) {
        FSAlbumArt(
            artworkUrl = artworkUrl,
            contentDescription = name,
            circular = true,
            showGlow = true,
            modifier = Modifier.size(112.dp),
        )
        FSText(
            text = name,
            color = FrostSoulTheme.colors.onSurface,
            style = FrostSoulTheme.typography.label,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
        subtitle?.let {
            FSText(
                text = it,
                color = FrostSoulTheme.colors.onSurfaceMuted,
                style = FrostSoulTheme.typography.bodyMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
fun FSSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    eyebrow: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    val dynamicAccent = rememberFrostSoulDynamicAccent()
    Row(
        horizontalArrangement = Arrangement.spacedBy(FrostSoulTheme.spacing.medium),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.fillMaxWidth().padding(horizontal = FrostSoulTheme.spacing.page),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f),
        ) {
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(16.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(dynamicAccent),
            )
            Column(verticalArrangement = Arrangement.spacedBy(FrostSoulTheme.spacing.micro)) {
                eyebrow?.let {
                    FSText(
                        text = it.uppercase(),
                        color = dynamicAccent,
                        style = FrostSoulTheme.typography.overline,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                FSText(
                    text = title,
                    color = FrostSoulTheme.colors.onSurface,
                    style = FrostSoulTheme.typography.sectionTitle,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (actionLabel != null && onAction != null) {
            val actionInteraction = remember { MutableInteractionSource() }
            FSText(
                text = actionLabel,
                color = dynamicAccent,
                style = FrostSoulTheme.typography.label.copy(fontWeight = FontWeight.SemiBold),
                modifier = Modifier
                    .springPressFeedback(
                        interactionSource = actionInteraction,
                        pressedScale = SpringFeedbackDefaults.CompactPressScale,
                    ).clip(FrostSoulTheme.shapes.pill)
                    .clickable(
                        indication = null,
                        interactionSource = actionInteraction,
                        onClick = onAction,
                    )
                    .padding(horizontal = 8.dp, vertical = 6.dp),
            )
        }
    }
}

/** Low-profile metadata badge for codec, quality, and queue information. */
@Composable
fun MinimalistMetadataChip(
    text: String,
    modifier: Modifier = Modifier,
) {
    val colors = FrostSoulTheme.colors
    val shape = RoundedCornerShape(6.dp)
    FSText(
        text = text,
        color = colors.onSurfaceMuted,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.5.sp,
        maxLines = 1,
        modifier =
            modifier
                .clip(shape)
                .background(colors.surfaceGlass.copy(alpha = 0.06f), shape)
                .border(width = 0.5.dp, color = colors.onSurfaceMuted.copy(alpha = 0.24f), shape = shape)
                .padding(horizontal = 10.dp, vertical = 5.dp),
    )
}

@Composable
fun FSChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = FrostSoulTheme.colors.surfaceGlass,
    leadingIcon: (@Composable () -> Unit)? = null,
) {
    val colors = FrostSoulTheme.colors
    val shape = FrostSoulTheme.shapes.pill
            val selectedInk = Color(0xFF101318)

    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            FSText(
                text = label,
                style = FrostSoulTheme.typography.label,
                color = if (selected) selectedInk else colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        leadingIcon = leadingIcon,
        shape = shape,
        border = null,
        colors = FilterChipDefaults.filterChipColors(
            containerColor = Color.Transparent,
            selectedContainerColor = Color.White,
            selectedLabelColor = selectedInk,
            selectedLeadingIconColor = selectedInk,
            iconColor = colors.onSurfaceMuted,
        ),
        modifier = modifier.heightIn(min = 48.dp).then(
            if (selected) Modifier else Modifier.frostSoulGlass(shape, tint = containerColor),
        ),
    )
}

@Composable
fun FSBottomSheet(
    visible: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    var dragOffset by remember { mutableFloatStateOf(0f) }
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(durationMillis = FrostSoulTheme.motion.expressive)) + scaleIn(initialScale = 0.96f),
        exit = fadeOut(animationSpec = tween(durationMillis = FrostSoulTheme.motion.standard)) + scaleOut(targetScale = 0.98f),
        modifier = modifier.fillMaxSize(),
    ) {
        Box(
            modifier = Modifier.fillMaxSize().background(FrostSoulTheme.colors.scrim).clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() },
                onClick = onDismiss,
            ),
        ) {
            Column(
                modifier =
                    Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .clip(FrostSoulTheme.shapes.extraLarge)
                        .frostSoulGlass(FrostSoulTheme.shapes.extraLarge)
                        .graphicsLayer { translationY = dragOffset.coerceAtLeast(0f) }
                        .pointerInput(Unit) {
                            detectVerticalDragGestures(
                                onVerticalDrag = { _, amount -> dragOffset = (dragOffset + amount).coerceAtLeast(0f) },
                                onDragEnd = {
                                    if (dragOffset > 160f) onDismiss()
                                    dragOffset = 0f
                                },
                            )
                        }.clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) {},
                content = content,
            )
        }
    }
}

@Immutable
data class FSNavigationItem(
    val route: String,
    val label: String,
    @DrawableRes val activeIcon: Int,
    @DrawableRes val inactiveIcon: Int,
)

@Composable
fun FSNavigationBar(
    items: List<FSNavigationItem>,
    selectedRoute: String?,
    pureBlack: Boolean = false,
    onItemClick: (FSNavigationItem, Boolean) -> Unit,
    modifier: Modifier = Modifier,
    pairedWithMiniPlayer: Boolean = false,
    onMoreClick: (() -> Unit)? = null,
) {
    val colors = FrostSoulTheme.colors
    val (glassGrain) = rememberPreference(GlassGrainIntensityKey, defaultValue = 0.35f)
    val (glassBlurRadius) = rememberPreference(BlurRadiusKey, defaultValue = 32f)

    // Sync nav bar chrome cleanly to active song artwork or Android 12+ Material You dynamic color.
    val playerConnection = LocalPlayerConnection.current
    val mediaMetadata by (playerConnection?.mediaMetadata ?: remember { MutableStateFlow(null) }).collectAsState()
    val dynamicTint = rememberDynamicGlassTint(mediaMetadata)
    val baseDynamicAccent = rememberFrostSoulDynamicAccent(mediaMetadata)

    val shape = RoundedCornerShape(29.dp)
    val pillShape = RoundedCornerShape(23.dp)
    val isLight = !pureBlack && colors.background.luminance() > 0.5f
    val navSurface = if (pureBlack) Color.Black else if (isLight) Color(0xFFF2F4F7) else colors.background
    val glassSurfaceTint =
        lerp(
            if (pureBlack) Color.White else navSurface,
            dynamicTint.primary,
            if (pureBlack) 0.22f else if (isLight) 0.14f else 0.18f,
        )

    val selectedAccent = remember(baseDynamicAccent, navSurface) {
        ContrastGuard.ensureGraphicContrast(baseDynamicAccent, navSurface)
    }

    val selectedTint by animateColorAsState(
        targetValue = selectedAccent,
        animationSpec = tween(400),
        label = "nav_selected_tint",
    )
    val shadowModifier =
        Modifier.shadow(
            elevation = if (isLight) 10.dp else 12.dp,
            shape = shape,
            clip = false,
            spotColor = dynamicTint.primary.copy(alpha = if (isLight) 0.14f else 0.24f),
            ambientColor = Color.Black.copy(alpha = if (isLight) 0.06f else 0.20f),
        )
    val displayItems =
        if (onMoreClick != null) {
            items + FSNavigationItem(
                route = "__frostsoul_more__",
                label = "More",
                activeIcon = R.drawable.more_vert,
                inactiveIcon = R.drawable.more_vert,
            )
        } else {
            items
        }
    FrostSoulBackdropSurface(
        modifier = modifier
            .then(shadowModifier)
            .height(58.dp)
            .frostSoulBackdropBorder(shape),
        shape = shape,
        grain = glassGrain,
        blurRadius = glassBlurRadius.coerceIn(0f, 64f),
        tint = glassSurfaceTint,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 5.dp, vertical = 4.dp),
        ) {
            val springConfig = LocalSpringFeedbackConfig.current
            displayItems.forEach { item ->
                val isMore = item.route == "__frostsoul_more__"
                val selected = !isMore && selectedRoute == item.route
                val itemInteraction = remember { MutableInteractionSource() }
                val itemScale by animateFloatAsState(
                    targetValue = if (selected) 1.04f else 0.96f,
                    animationSpec = springConfig.pressSpring(dampingRatio = 0.72f),
                    label = "nav_item_scale",
                )
                val pillFill by animateColorAsState(
                    targetValue =
                        if (selected) {
                            selectedTint.copy(alpha = if (isLight) 0.15f else 0.18f)
                        } else {
                            Color.Transparent
                        },
                    animationSpec = tween(260),
                    label = "nav_pill_fill",
                )
                val pillStroke by animateColorAsState(
                    targetValue =
                        if (selected) {
                            selectedTint.copy(alpha = if (isLight) 0.34f else 0.42f)
                        } else {
                            Color.Transparent
                        },
                    animationSpec = tween(260),
                    label = "nav_pill_stroke",
                )
                val indicatorWidth by animateDpAsState(
                    targetValue = if (selected) 18.dp else 0.dp,
                    animationSpec = springConfig.pressSpring(dampingRatio = 0.72f),
                    label = "nav_pill_dot",
                )

                Box(
                    contentAlignment = Alignment.Center,
                    modifier =
                        Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .springPressFeedback(
                                interactionSource = itemInteraction,
                                pressedScale = SpringFeedbackDefaults.CompactPressScale,
                            ).clip(pillShape)
                            .background(pillFill, pillShape)
                            .border(0.8.dp, pillStroke, pillShape)
                            .clickable(
                                indication = null,
                                interactionSource = itemInteraction,
                            ) {
                                if (isMore) onMoreClick?.invoke() else onItemClick(item, selected)
                            },
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .graphicsLayer {
                                scaleX = itemScale
                                scaleY = itemScale
                            }
                            .padding(vertical = 2.dp),
                    ) {
                        FSIcon(
                            painter = painterResource(if (selected) item.activeIcon else item.inactiveIcon),
                            contentDescription = item.label,
                            tint = if (selected) selectedTint else colors.onSurfaceMuted,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(Modifier.height(2.dp))
                        FSText(
                            text = item.label,
                            color = if (selected) selectedTint else colors.onSurfaceMuted,
                            style = FrostSoulTheme.typography.overline.copy(
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                            ),
                            maxLines = 1,
                        )
                        Spacer(Modifier.height(1.dp))
                        Box(
                            modifier = Modifier
                                .width(indicatorWidth)
                                .height(2.dp)
                                .clip(CircleShape)
                                .background(selectedTint),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FSTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
) {
    val colors = FrostSoulTheme.colors
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        textStyle = FrostSoulTheme.typography.body.copy(color = colors.onSurface),
        keyboardOptions = keyboardOptions,
        modifier = modifier.fillMaxWidth(),
        decorationBox = { innerTextField ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(FrostSoulTheme.spacing.small),
                verticalAlignment = Alignment.CenterVertically,
                modifier =
                    Modifier
                        .clip(FrostSoulTheme.shapes.medium)
                        .frostSoulGlass(FrostSoulTheme.shapes.medium)
                        .padding(horizontal = FrostSoulTheme.spacing.medium, vertical = 13.dp),
            ) {
                leading?.invoke()
                Box(modifier = Modifier.weight(1f)) {
                    if (value.isBlank()) {
                        FSText(
                            text = placeholder,
                            color = colors.onSurfaceMuted,
                            style = FrostSoulTheme.typography.body,
                        )
                    }
                    innerTextField()
                }
                trailing?.invoke()
            }
        },
    )
}

@Composable
fun FSDialog(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    title: String,
    message: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
    dismissLabel: String? = null,
) {
    if (!visible) return
    Dialog(onDismissRequest = onDismissRequest) {
        FSGlassCard(
            modifier = modifier.widthIn(max = 420.dp),
            shape = FrostSoulTheme.shapes.extraLarge,
        ) {
            FSText(title, style = FrostSoulTheme.typography.title, color = FrostSoulTheme.colors.onSurface)
            Spacer(Modifier.height(FrostSoulTheme.spacing.small))
            FSText(message, style = FrostSoulTheme.typography.body, color = FrostSoulTheme.colors.onSurfaceMuted)
            Spacer(Modifier.height(FrostSoulTheme.spacing.section))
            Row(horizontalArrangement = Arrangement.spacedBy(FrostSoulTheme.spacing.small), modifier = Modifier.fillMaxWidth()) {
                if (dismissLabel != null) {
                    FSButton(
                        label = dismissLabel,
                        onClick = onDismissRequest,
                        emphasized = false,
                        modifier = Modifier.weight(1f),
                    )
                }
                FSButton(
                    label = confirmLabel,
                    onClick = onConfirm,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
fun FSSnackbar(
    message: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    FSGlassCard(
        modifier = modifier.fillMaxWidth(),
        shape = FrostSoulTheme.shapes.medium,
        contentPadding = PaddingValues(horizontal = FrostSoulTheme.spacing.large, vertical = FrostSoulTheme.spacing.medium),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            FSText(
                text = message,
                style = FrostSoulTheme.typography.body,
                color = FrostSoulTheme.colors.onSurface,
                modifier = Modifier.weight(1f),
            )
            if (actionLabel != null && onAction != null) {
                FSButton(label = actionLabel, onClick = onAction, emphasized = false)
            }
        }
    }
}

@Composable
fun FSLoading(
    modifier: Modifier = Modifier,
    size: Dp = 34.dp,
) {
    val transition: InfiniteTransition = rememberInfiniteTransition(label = "frostSoulLoading")
    val accentColor = FrostSoulTheme.colors.accentBright
    val rotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing)),
        label = "frostSoulLoadingRotation",
    )
    Canvas(modifier = modifier.size(size).rotate(rotation)) {
        drawArc(
            color = accentColor,
            startAngle = 18f,
            sweepAngle = 282f,
            useCenter = false,
            style = Stroke(width = this.size.minDimension * 0.11f, cap = StrokeCap.Round),
        )
    }
}

@Composable
fun FSEmptyState(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    icon: (@Composable () -> Unit)? = null,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier.padding(FrostSoulTheme.spacing.hero),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(88.dp).clip(CircleShape).background(FrostSoulTheme.colors.accent.copy(alpha = 0.12f)).frostSoulGlow(),
        ) { icon?.invoke() }
        Spacer(Modifier.height(FrostSoulTheme.spacing.large))
        FSText(title, color = FrostSoulTheme.colors.onSurface, style = FrostSoulTheme.typography.title)
        Spacer(Modifier.height(FrostSoulTheme.spacing.small))
        FSText(
            text = message,
            color = FrostSoulTheme.colors.onSurfaceMuted,
            style = FrostSoulTheme.typography.body,
            textAlign = TextAlign.Center,
        )
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(FrostSoulTheme.spacing.section))
            FSButton(label = actionLabel, onClick = onAction)
        }
    }
}

@Immutable
data class FrostSoulTabItem(
    val label: String,
    @DrawableRes val iconRes: Int? = null,
)

/**
 * Shared Material-linked underline tab bar used across Home, Library, Search, and Downloads.
 * Indicator width and ink smoothly animate to the active dynamic/Material accent color.
 */
@Composable
fun FrostSoulUnderlineTabBar(
    tabs: List<FrostSoulTabItem>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(horizontal = FrostSoulTheme.spacing.page),
    itemSpacing: Dp = 24.dp,
    showBottomDivider: Boolean = false,
) {
    if (tabs.isEmpty()) return

    val dynamicAccent = rememberFrostSoulDynamicAccent()
    val colors = FrostSoulTheme.colors
    val tabWidths = remember { mutableStateMapOf<Int, Int>() }
    val density = LocalDensity.current

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(itemSpacing),
            verticalAlignment = Alignment.Bottom,
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(contentPadding)
                .heightIn(min = 50.dp),
        ) {
            tabs.forEachIndexed { index, tab ->
                val selected = index == selectedIndex
                val indicatorWidth = tabWidths[index]?.let { with(density) { it.toDp() } } ?: 0.dp
                val animatedIndicatorWidth by animateDpAsState(
                    targetValue = if (selected) indicatorWidth else 0.dp,
                    animationSpec = spring(
                        dampingRatio = 0.72f,
                        stiffness = Spring.StiffnessMedium,
                    ),
                    label = "frostsoul_tab_underline",
                )
                val inkColor = if (selected) dynamicAccent else colors.onSurfaceMuted

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clickable { onSelected(index) }
                        .padding(top = 8.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.onSizeChanged { tabWidths[index] = it.width },
                    ) {
                        tab.iconRes?.let { iconRes ->
                            Icon(
                                painter = painterResource(iconRes),
                                contentDescription = null,
                                tint = inkColor,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                        Text(
                            text = tab.label,
                            color = inkColor,
                            style = FrostSoulTheme.typography.body.copy(
                                fontSize = 15.5.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .padding(top = 8.dp)
                            .width(animatedIndicatorWidth)
                            .height(2.5.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(dynamicAccent),
                    )
                }
            }
        }
        if (showBottomDivider) {
            HorizontalDivider(
                thickness = 0.5.dp,
                color = colors.outline.copy(alpha = 0.35f),
            )
        }
    }
}
