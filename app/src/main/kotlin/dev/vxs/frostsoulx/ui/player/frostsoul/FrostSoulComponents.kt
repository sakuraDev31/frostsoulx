/*
 * ArchiveTune (2026)
 * © Rukamori — github.com/rukamori
 * GPL-3.0 License | Contributors: see git history
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package dev.vxs.frostsoulx.ui.player.frostsoul

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import dev.vxs.frostsoulx.ui.theme.SpringFeedbackDefaults
import dev.vxs.frostsoulx.ui.theme.springPressFeedback
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import dev.vxs.frostsoulx.ui.component.playerArtwork
import coil3.compose.AsyncImage
import dev.vxs.frostsoulx.R
import dev.vxs.frostsoulx.ui.frostsoul.FSIcon
import dev.vxs.frostsoulx.ui.frostsoul.FrostSoulTheme
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlinx.coroutines.isActive

/** Park outward, clear of the record rim, without crossing the enlarged artwork label. */
private const val TonearmParkedDegrees = -12f

@Composable
internal fun FSGlassCard(
    modifier: Modifier = Modifier,
    accent: Color = Color.White,
    content: @Composable BoxScope.() -> Unit,
) {
    val shape = RoundedCornerShape(20.dp)
    Box(
        modifier =
            modifier
                .clip(shape)
                .background(FrostSoulSurface.copy(alpha = 0.98f))
                .border(
                    width = 1.dp,
                    color = accent.copy(alpha = 0.16f),
                    shape = shape,
                ),
        content = content,
    )
}

@Composable
internal fun FSIconButton(
    painter: Painter,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    active: Boolean = false,
    enabled: Boolean = true,
    compact: Boolean = false,
    buttonSize: Dp = if (compact) 42.dp else 50.dp,
    iconSize: Dp = if (compact) 20.dp else 23.dp,
    showContainer: Boolean = true,
    forceWhite: Boolean = false,
    dimBackdrop: Boolean = true,
    tintOverride: Color? = null,
) {
    val isLightTheme = FrostSoulTheme.colors.background.luminance() > 0.5f
    // Containerless icons (showContainer = false) sit directly on the artwork / ambient-blur
    // backdrop, which stays dark-ish regardless of the app's light/dark theme setting. Only
    // let the theme flip the tint to a dark color when there is an actual background chip
    // behind the icon (showContainer = true) that also flips color for contrast — otherwise
    // always keep it near-white so it never disappears in light theme. See FS-BUG-LIGHTMODE.
    val baseTint =
        if (isLightTheme && showContainer) FrostSoulTheme.colors.onSurface else Color.White
    val iconTint =
        tintOverride ?: if (forceWhite) {
            Color.White
        } else {
            when {
                !enabled -> baseTint.copy(alpha = 0.28f)
                active -> FrostSoulTheme.colors.accentBright
                else -> baseTint
            }
        }
    val background =
        if (active) {
            baseTint.copy(alpha = if (isLightTheme && showContainer) 0.10f else 0.14f)
        } else {
            if (isLightTheme && showContainer) FrostSoulTheme.colors.surfaceRaised else Color.White.copy(alpha = 0.08f)
        }
    val buttonModifier = modifier.size(buttonSize)
    val styledModifier =
        if (forceWhite) {
            buttonModifier
        } else if (showContainer) {
            buttonModifier
                .clip(CircleShape)
                .background(background)
                .border(1.dp, iconTint.copy(alpha = if (active) 0.52f else 0.15f), CircleShape)
        } else if (dimBackdrop) {
            // No chip behind the icon, so give it a faint dark scrim disc instead — enough to
            // guarantee contrast over bright artwork or a light-themed backdrop without
            // looking like a full button, matching the reference UI's soft icon shadowing.
            buttonModifier
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = if (active) 0.0f else 0.16f))
        } else {
            buttonModifier
        }

    val interactionSource = remember { MutableInteractionSource() }
    Box(
        contentAlignment = Alignment.Center,
        modifier =
            Modifier
                .springPressFeedback(
                    interactionSource = interactionSource,
                    enabled = enabled,
                    pressedScale = SpringFeedbackDefaults.IconPressScale,
                ).then(styledModifier)
                .clickable(
                    enabled = enabled,
                    role = Role.Button,
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick,
                ).semantics { this.contentDescription = contentDescription },
    ) {
        FSIcon(
            painter = painter,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(iconSize),
        )
    }
}

@Composable
internal fun FSAlbumArt(
    artworkUrl: String?,
    title: String,
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    palette: FrostSoulPalette = FrostSoulPalette.Default,
) {
    // A cancellable Animatable is essential here. An infinite transition keeps advancing while
    // paused, so snapshotting its value on pause makes resume jump to a later angle. Cancelling
    // this animation preserves the exact in-flight value; the next play starts from that value.
    val rotation = remember(artworkUrl) { Animatable(0f) }
    LaunchedEffect(artworkUrl, isPlaying) {
        if (isPlaying) {
            while (isActive) {
                rotation.animateTo(
                    targetValue = rotation.value + 360f,
                    animationSpec = tween(durationMillis = 26_000, easing = LinearEasing),
                )
            }
        }
    }
    // Playing → the stylus tracks a groove in the record's outer band (angle 0 = the resting
    // geometry authored below). Off → the arm swings OUTWARD to the right and parks on its
    // rest post, clear of the record, exactly like the reference deck.
    //
    // Canvas rotate() is clockwise-positive, and the authored arm already points down-left
    // (~7 o'clock) from its top-right pivot, so clockwise would drag it further LEFT across
    // the label. Parking therefore needs a NEGATIVE (counter-clockwise) angle — this is the
    // bug that used to swing the arm the wrong way and drop the stylus onto the artwork.
    val tonearmAngle by animateFloatAsState(
        targetValue = if (isPlaying) 0f else TonearmParkedDegrees,
        animationSpec = tween(durationMillis = 560),
        label = "fs-tonearm-angle",
    )

    if (compact) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = modifier.aspectRatio(1f).clip(RoundedCornerShape(16.dp)).background(FrostSoulSurfaceElevated),
        ) {
            AsyncImage(
                model = artworkUrl,
                contentDescription = "Album artwork for $title",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            if (artworkUrl.isNullOrBlank()) {
                FSIcon(
                    painter = painterResource(R.drawable.music_note),
                    contentDescription = null,
                    tint = FrostSoulOnSurfaceMuted,
                    modifier = Modifier.size(26.dp),
                )
            }
        }
        return
    }

    val cardShape = RoundedCornerShape(26.dp)
    val cardSize = PlayerLayoutTokens.TurntableCardSize.value
    val platterFraction = PlayerLayoutTokens.TurntablePlatterSize.value / cardSize
    val labelFraction = PlayerLayoutTokens.TurntableLabelSize.value / cardSize
    val labelArtFraction = PlayerLayoutTokens.TurntableLabelArtSize.value / cardSize

    Box(
        modifier = modifier.aspectRatio(1f),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .shadow(elevation = 26.dp, shape = cardShape, clip = false)
                .clip(cardShape)
                .background(
                    // Deck plate: lifted off pure black so the whole card reads as a distinct panel
                    // sitting on the page instead of melting into it. The page background behind it
                    // is itself near-black, so contrast has to come from the card's own floor tone
                    // and a crisper border rather than from the page ever going lighter.
                    Brush.linearGradient(
                        colors = listOf(Color(0xFF23252A), Color(0xFF17191D), Color(0xFF111216)),
                    ),
                )
                .border(1.dp, Color.White.copy(alpha = 0.10f), cardShape),
        ) {
        // Matte neutral deck, as in the reference; atmosphere belongs behind the player,
        // not in a second full-size blurred artwork layer inside the turntable.
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.28f)),
                    center = center,
                    radius = size.minDimension * 0.72f,
                ),
            )
        }

        // A soft platter well separates the record from the deck without adding another hard ring.
        // A faint hint of the album's secondary color is mixed in so the well reads as part of
        // the same tinted-plastic material as the disc, not a neutral grey gutter around it.
        Box(
            modifier = Modifier
                .fillMaxSize(platterFraction + 0.035f)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            lerp(Color(0xFF0D0E12), palette.artworkSecondary, 0.08f),
                            Color(0xFF3A3D44),
                            Color(0xFF101115),
                        ),
                    ),
                ),
        )

        // Spinning record: sized relative to the deck so it never overflows the card.
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize(platterFraction)
                .graphicsLayer { rotationZ = rotation.value },
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val platterRadius = size.minDimension / 2f
                val labelRadius = platterRadius *
                    (PlayerLayoutTokens.TurntableLabelSize.value / PlayerLayoutTokens.TurntablePlatterSize.value)

                // Smoked, artwork-tinted vinyl; keep the groove floor visible on OLED black.
                drawCircle(
                    brush = Brush.radialGradient(
                        colorStops = arrayOf(
                            0.00f to lerp(Color(0xFF202631), palette.artworkPrimary, 0.28f),
                            0.36f to lerp(Color(0xFF18202D), palette.artworkSecondary, 0.32f),
                            0.74f to lerp(Color(0xFF202735), palette.artworkPrimary, 0.24f),
                            0.96f to lerp(Color(0xFF303642), palette.artworkSecondary, 0.20f),
                            1.00f to Color(0xFF111319),
                        ),
                        center = center,
                        radius = platterRadius,
                    ),
                    radius = platterRadius,
                    center = center,
                )

                // A soft moving sheen across the groove annulus; lower contrast by design.
                drawCircle(
                    brush = Brush.sweepGradient(
                        0.00f to Color.Transparent,
                        0.16f to Color.White.copy(alpha = 0.06f),
                        0.30f to Color.Transparent,
                        0.62f to Color.Transparent,
                        0.78f to Color.White.copy(alpha = 0.035f),
                        1.00f to Color.Transparent,
                        center = center,
                    ),
                    radius = platterRadius * 0.86f,
                    center = center,
                    style = Stroke(width = platterRadius * 0.16f),
                )

                // Fine pressed grooves with dark valleys under the fixed room reflection.
                val grooveInner = labelRadius + 3.dp.toPx()
                val grooveOuter = platterRadius * 0.968f
                val grooveCount = 52
                for (index in 0 until grooveCount) {
                    val t = index / (grooveCount - 1f)
                    val eased = t // Even spacing avoids dense, aliasing rings at the outer rim.
                    val ringRadius = grooveInner + (grooveOuter - grooveInner) * eased
                    drawCircle(
                        color = Color.White.copy(alpha = 0.075f + 0.065f * (1f - t)),
                        radius = ringRadius,
                        center = center,
                        style = Stroke(width = 0.45.dp.toPx()),
                    )
                    drawCircle(
                        color = Color.Black.copy(alpha = 0.30f),
                        radius = ringRadius + (grooveOuter - grooveInner) / grooveCount * 0.5f,
                        center = center,
                        style = Stroke(width = 0.45.dp.toPx()),
                    )
                }

                // Rim depth with restrained contrast.
                drawCircle(
                    color = Color.Black.copy(alpha = 0.62f),
                    radius = platterRadius - 1.dp.toPx(),
                    center = center,
                    style = Stroke(width = 2.dp.toPx()),
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.22f),
                    radius = platterRadius,
                    center = center,
                    style = Stroke(width = 1.dp.toPx()),
                )
                drawCircle(
                    color = Color.Black.copy(alpha = 0.32f),
                    radius = labelRadius + 1.dp.toPx(),
                    center = center,
                    style = Stroke(width = 2.dp.toPx()),
                )
            }

            // Large circular artwork label with a fine warm edge, matching the reference.
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize(labelFraction / platterFraction)
                    .clip(CircleShape)
                    .background(Color(0xFF111317)),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxSize(labelArtFraction / labelFraction)
                        .clip(CircleShape)
                        .background(FrostSoulSurfaceElevated),
                ) {
                    AsyncImage(
                        model = artworkUrl,
                        contentDescription = "Album artwork for $title",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                            .playerArtwork(expanded = true, round = true, rotation = { rotation.value }),
                    )
                    if (artworkUrl.isNullOrBlank()) {
                        FSIcon(
                            painter = painterResource(R.drawable.music_note),
                            contentDescription = null,
                            tint = FrostSoulOnSurfaceMuted,
                            modifier = Modifier.size(28.dp),
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .border(1.dp, palette.artworkPrimary.copy(alpha = 0.40f), CircleShape),
                )
            }

        }

        // Anisotropic gloss, deliberately OUTSIDE the rotating layer: on a real deck the
        // reflection is cast by the room light, so it stays put while the record spins under
        // it. Clipping it to the groove annulus keeps the label crisp. This replaces the old
        // hard white arc that rotated with the disc and looked painted on.
        Box(
            modifier = Modifier.fillMaxSize(platterFraction).clip(CircleShape),
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val platterRadius = size.minDimension / 2f
                val labelRadius = platterRadius *
                    (PlayerLayoutTokens.TurntableLabelSize.value / PlayerLayoutTokens.TurntablePlatterSize.value)
                val bandWidth = platterRadius - labelRadius
                val bandRadius = labelRadius + bandWidth / 2f
                // Fixed room reflection over the groove band: neutral and very soft.
                drawCircle(
                    brush = Brush.sweepGradient(
                        0.00f to Color.Transparent,
                        0.14f to Color.White.copy(alpha = 0.32f),
                        0.28f to Color.Transparent,
                        0.58f to Color.Transparent,
                        0.74f to Color.White.copy(alpha = 0.25f),
                        0.88f to Color.Transparent,
                        1.00f to Color.Transparent,
                        center = center,
                    ),
                    radius = bandRadius,
                    center = center,
                    style = Stroke(width = bandWidth),
                )
                drawCircle(
                    brush = Brush.sweepGradient(
                        0.00f to Color.Transparent,
                        0.34f to Color.Black.copy(alpha = 0.09f),
                        0.46f to Color.Transparent,
                        0.84f to Color.Transparent,
                        0.94f to Color.Black.copy(alpha = 0.08f),
                        1.00f to Color.Transparent,
                        center = center,
                    ),
                    radius = bandRadius,
                    center = center,
                    style = Stroke(width = bandWidth),
                )
            }
        }

        // Source badge in the deck corner (kept inside the clipped deck card).
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.align(Alignment.BottomEnd).padding(14.dp).size(36.dp)
                .clip(CircleShape)
                .background(Color(0xFF08080A))
                .border(1.dp, Color.White.copy(alpha = 0.07f), CircleShape),
        ) {
            FSIcon(
                painter = painterResource(R.drawable.music_note),
                contentDescription = "Audio source",
                tint = FrostSoulTheme.colors.accentBright,
                modifier = Modifier.size(17.dp),
            )
        }
        }

        // ── Tonearm (QQ Music reference style) ───────────────────────────────────────────
        // Drawn unclipped over the deck card so the ribbed brushed-chrome counterweight peeks
        // cleanly past the top-right corner. Features: soft oval base pad, matte pearl-white
        // concentric gimbal cap, slender chrome shaft with smooth J-bend collar, pearl-white
        // rounded capsule headshell, and a delicate angled stylus resting on the outer grooves.
        Canvas(modifier = Modifier.fillMaxSize()) {
            val deck = size.minDimension
            fun armPx(dp: Float) = deck * dp / cardSize
            fun rotatedAround(point: Offset, about: Offset, degrees: Float): Offset {
                val radians = degrees * PI.toFloat() / 180f
                val dx = point.x - about.x
                val dy = point.y - about.y
                val c = cos(radians)
                val s = sin(radians)
                return Offset(about.x + dx * c - dy * s, about.y + dx * s + dy * c)
            }

            // Pivot in the upper-right corner; shaft tilts gently clockwise (~10.5 deg) so the
            // counterweight leans outward above the corner while the rod tracks the outer rim.
            val pivot = Offset(size.width * 0.915f, size.height * 0.145f)
            val shaftAngleDeg = 10.5f
            val shaftRad = shaftAngleDeg * PI.toFloat() / 180f
            val shaftUnit = Offset(-sin(shaftRad), cos(shaftRad))
            val shaftNormal = Offset(cos(shaftRad), sin(shaftRad)) // points right-down

            val shaftLength = deck * 0.545f
            val elbow = pivot + shaftUnit * shaftLength

            // Smooth bend into the tangent-aligned pearl-white capsule headshell.
            val headUnit = Offset(-0.70710677f, 0.70710677f) // down-left (~135 deg)
            val headDegrees = (atan2(headUnit.y.toDouble(), headUnit.x.toDouble()) * 180.0 / PI).toFloat()
            val headPerp = Offset(0.70710677f, 0.70710677f) // down-right (~45 deg)
            val headLength = deck * 0.106f
            val headWidth = deck * 0.066f
            val joint = elbow + headUnit * (deck * 0.068f)
            val headCenter = joint + headUnit * (headLength * 0.42f)

            val control1 = elbow - shaftUnit * (deck * 0.01f)
            val control2 = joint - headUnit * (deck * 0.03f)

            val shadowOffset = Offset(armPx(3.0f), armPx(3.6f))
            val padRadius = armPx(42f) / 2f

            // Subtle static gimbal rest pad (frosted pearl-grey rounded vertical pill).
            val padWidth = padRadius * 2.15f
            val padHeight = padRadius * 3.10f
            val padTopLeft = Offset(pivot.x - padWidth / 2f, pivot.y - padRadius * 0.92f)
            drawRoundRect(
                color = Color.Black.copy(alpha = 0.24f),
                topLeft = padTopLeft + Offset(armPx(2.0f), armPx(3.5f)),
                size = Size(padWidth, padHeight),
                cornerRadius = CornerRadius(padWidth * 0.5f),
            )
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFECEFF3).copy(alpha = 0.26f), Color(0xFFD5DAE1).copy(alpha = 0.12f)),
                    startY = padTopLeft.y,
                    endY = padTopLeft.y + padHeight,
                ),
                topLeft = padTopLeft,
                size = Size(padWidth, padHeight),
                cornerRadius = CornerRadius(padWidth * 0.5f),
            )

            // Rest peg derived from the parked arm angle so the capsule always lands cleanly.
            val pegCenter = rotatedAround(headCenter, pivot, TonearmParkedDegrees)
            drawCircle(
                color = Color.Black.copy(alpha = 0.30f),
                radius = armPx(PlayerLayoutTokens.TurntableRestPegSize.value) * 0.62f,
                center = pegCenter + Offset(armPx(1.0f), armPx(1.4f)),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFF3F5F8), Color(0xFFC5CBD3)),
                    center = pegCenter,
                    radius = armPx(PlayerLayoutTokens.TurntableRestPegSize.value) * 0.44f,
                ),
                radius = armPx(PlayerLayoutTokens.TurntableRestPegSize.value) * 0.44f,
                center = pegCenter,
            )

            withTransform({ rotate(tonearmAngle, pivot) }) {
                // 1) Rear shaft stub + ribbed brushed-chrome counterweight barrel.
                val stubEnd = pivot - shaftUnit * (deck * 0.088f)
                val weightCenter = pivot - shaftUnit * (deck * 0.126f)
                val weightWidth = deck * 0.086f
                val weightLength = deck * 0.068f
                val capWidth = weightWidth * 0.72f
                val capLength = weightLength * 0.28f

                // Soft shadow under rear stub & counterweight.
                drawLine(
                    color = Color.Black.copy(alpha = 0.30f),
                    start = pivot + shadowOffset,
                    end = stubEnd + shadowOffset,
                    strokeWidth = armPx(6.8f),
                    cap = StrokeCap.Round,
                )
                drawLine(
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFF4F545C), Color(0xFFECEFF3), Color(0xFF9EA4AE), Color(0xFF2D3036)),
                        start = pivot - shaftNormal * armPx(3.2f),
                        end = pivot + shaftNormal * armPx(3.2f),
                    ),
                    start = pivot,
                    end = stubEnd,
                    strokeWidth = armPx(5.6f),
                    cap = StrokeCap.Round,
                )

                withTransform({ rotate(shaftAngleDeg, weightCenter) }) {
                    // Counterweight drop shadow.
                    drawRoundRect(
                        color = Color.Black.copy(alpha = 0.28f),
                        topLeft = Offset(
                            weightCenter.x - weightWidth / 2f + armPx(3.0f),
                            weightCenter.y - weightLength / 2f + armPx(3.8f),
                        ),
                        size = Size(weightWidth, weightLength),
                        cornerRadius = CornerRadius(armPx(2.8f)),
                    )
                    // Lower & upper stepped chrome caps.
                    val capBrush = Brush.horizontalGradient(
                        colorStops = arrayOf(
                            0.00f to Color(0xFF3E4249),
                            0.20f to Color(0xFFDDE1E7),
                            0.38f to Color(0xFFFFFFFF),
                            0.62f to Color(0xFFB4BAC3),
                            0.85f to Color(0xFF464B53),
                            1.00f to Color(0xFF7D838D),
                        ),
                        startX = weightCenter.x - capWidth / 2f,
                        endX = weightCenter.x + capWidth / 2f,
                    )
                    drawRoundRect(
                        brush = capBrush,
                        topLeft = Offset(
                            weightCenter.x - capWidth / 2f,
                            weightCenter.y - weightLength / 2f - capLength * 0.72f,
                        ),
                        size = Size(capWidth, capLength),
                        cornerRadius = CornerRadius(armPx(2.0f)),
                    )
                    drawRoundRect(
                        brush = capBrush,
                        topLeft = Offset(
                            weightCenter.x - capWidth / 2f,
                            weightCenter.y + weightLength / 2f - capLength * 0.28f,
                        ),
                        size = Size(capWidth, capLength),
                        cornerRadius = CornerRadius(armPx(2.0f)),
                    )
                    // Main brushed metallic counterweight drum.
                    drawRoundRect(
                        brush = Brush.horizontalGradient(
                            colorStops = arrayOf(
                                0.00f to Color(0xFF2B2E34),
                                0.14f to Color(0xFFC2C7D0),
                                0.30f to Color(0xFFFFFFFF),
                                0.48f to Color(0xFFDFE3E9),
                                0.68f to Color(0xFF8C929C),
                                0.86f to Color(0xFF34383F),
                                1.00f to Color(0xFF6B717A),
                            ),
                            startX = weightCenter.x - weightWidth / 2f,
                            endX = weightCenter.x + weightWidth / 2f,
                        ),
                        topLeft = Offset(
                            weightCenter.x - weightWidth / 2f,
                            weightCenter.y - weightLength / 2f,
                        ),
                        size = Size(weightWidth, weightLength),
                        cornerRadius = CornerRadius(armPx(2.4f)),
                    )
                    // Machined dark groove rings framing the drum collar.
                    for (grooveFrac in floatArrayOf(-0.24f, 0.24f)) {
                        val gy = weightCenter.y + weightLength * grooveFrac
                        drawLine(
                            color = Color(0xFF1F2227).copy(alpha = 0.72f),
                            start = Offset(weightCenter.x - weightWidth / 2f, gy),
                            end = Offset(weightCenter.x + weightWidth / 2f, gy),
                            strokeWidth = armPx(1.5f),
                        )
                    }
                    // Thin white specular rim along top & bottom shoulders.
                    drawLine(
                        color = Color.White.copy(alpha = 0.55f),
                        start = Offset(weightCenter.x - weightWidth * 0.44f, weightCenter.y - weightLength * 0.46f),
                        end = Offset(weightCenter.x + weightWidth * 0.44f, weightCenter.y - weightLength * 0.46f),
                        strokeWidth = armPx(0.8f),
                    )
                }

                // 2) Straight slender chrome shaft + smooth curved J-bend into headshell collar.
                val tubePath = Path().apply {
                    moveTo(pivot.x, pivot.y)
                    lineTo(elbow.x, elbow.y)
                    cubicTo(control1.x, control1.y, control2.x, control2.y, joint.x, joint.y)
                }
                val tubeShadowPath = Path().apply {
                    moveTo(pivot.x + shadowOffset.x, pivot.y + shadowOffset.y)
                    lineTo(elbow.x + shadowOffset.x, elbow.y + shadowOffset.y)
                    cubicTo(
                        control1.x + shadowOffset.x,
                        control1.y + shadowOffset.y,
                        control2.x + shadowOffset.x,
                        control2.y + shadowOffset.y,
                        joint.x + shadowOffset.x,
                        joint.y + shadowOffset.y,
                    )
                }
                val hiOffset = shaftNormal * (-armPx(1.1f))
                val tubeHighlightPath = Path().apply {
                    moveTo(pivot.x + hiOffset.x, pivot.y + hiOffset.y)
                    lineTo(elbow.x + hiOffset.x, elbow.y + hiOffset.y)
                    cubicTo(
                        control1.x + hiOffset.x,
                        control1.y + hiOffset.y,
                        control2.x + hiOffset.x,
                        control2.y + hiOffset.y,
                        joint.x + hiOffset.x,
                        joint.y + hiOffset.y,
                    )
                }
                // Soft wide shadow under chrome shaft.
                drawPath(
                    path = tubeShadowPath,
                    color = Color.Black.copy(alpha = 0.28f),
                    style = Stroke(width = armPx(5.2f), cap = StrokeCap.Round),
                )
                // Dark steel base outline for crisp chrome depth.
                drawPath(
                    path = tubePath,
                    color = Color(0xFF3E434B),
                    style = Stroke(width = armPx(4.8f), cap = StrokeCap.Round),
                )
                // Bright polished chrome rod body.
                drawPath(
                    path = tubePath,
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFFCFD4DC), Color(0xFFF6F8FB), Color(0xFFAAB0BA)),
                        start = pivot,
                        end = joint,
                    ),
                    style = Stroke(width = armPx(3.6f), cap = StrokeCap.Round),
                )
                // Specular white reflection streak running down the rod.
                drawPath(
                    path = tubeHighlightPath,
                    color = Color.White.copy(alpha = 0.72f),
                    style = Stroke(width = armPx(1.0f), cap = StrokeCap.Round),
                )

                // Dark metallic collar ring connecting the curved tube to the white headshell.
                val collarStart = joint - headUnit * armPx(5.5f)
                val collarEnd = joint + headUnit * armPx(2.0f)
                drawLine(
                    color = Color(0xFF262A30),
                    start = collarStart,
                    end = collarEnd,
                    strokeWidth = armPx(6.6f),
                    cap = StrokeCap.Butt,
                )
                drawLine(
                    color = Color(0xFFE3E6EC),
                    start = collarStart + headPerp * (-armPx(1.4f)),
                    end = collarEnd + headPerp * (-armPx(1.4f)),
                    strokeWidth = armPx(1.8f),
                    cap = StrokeCap.Round,
                )

                // 3) Matte pearl-white circular gimbal cap with concentric inner groove ring.
                val gimbalRadius = armPx(34f) / 2f
                drawCircle(
                    color = Color.Black.copy(alpha = 0.28f),
                    radius = gimbalRadius * 1.04f,
                    center = pivot + Offset(armPx(1.5f), armPx(3.0f)),
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFFFFFFF), Color(0xFFF2F4F7), Color(0xFFDADEE5)),
                        center = pivot - Offset(gimbalRadius * 0.25f, gimbalRadius * 0.25f),
                        radius = gimbalRadius * 1.35f,
                    ),
                    radius = gimbalRadius,
                    center = pivot,
                )
                drawCircle(
                    color = Color(0xFF9EA5AF).copy(alpha = 0.40f),
                    radius = gimbalRadius,
                    center = pivot,
                    style = Stroke(width = armPx(0.9f)),
                )
                // Inner recessed circular dial ring.
                drawCircle(
                    color = Color(0xFFBFC5CE).copy(alpha = 0.72f),
                    radius = gimbalRadius * 0.62f,
                    center = pivot,
                    style = Stroke(width = armPx(1.2f)),
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFFFFFFF), Color(0xFFEAECEF)),
                        center = pivot - Offset(gimbalRadius * 0.14f, gimbalRadius * 0.14f),
                        radius = gimbalRadius * 0.75f,
                    ),
                    radius = gimbalRadius * 0.56f,
                    center = pivot,
                )

                // 4) Delicate angled stylus / needle extending from the capsule onto the grooves.
                val needleRoot = headCenter + headPerp * (headWidth * 0.22f) + headUnit * (headLength * 0.18f)
                val needleTip = needleRoot + headPerp * (deck * 0.052f)
                drawLine(
                    color = Color.Black.copy(alpha = 0.26f),
                    start = needleRoot + Offset(armPx(1.2f), armPx(2.0f)),
                    end = needleTip + Offset(armPx(1.2f), armPx(2.0f)),
                    strokeWidth = armPx(3.6f),
                    cap = StrokeCap.Round,
                )
                drawLine(
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFFDDE2E8), Color(0xFFF6F8FA), Color(0xFFB5BCC6)),
                        start = needleRoot,
                        end = needleTip,
                    ),
                    start = needleRoot,
                    end = needleTip,
                    strokeWidth = armPx(3.2f),
                    cap = StrokeCap.Round,
                )
                if (isPlaying) {
                    drawCircle(
                        color = Color(0xFFD9F3F7).copy(alpha = 0.26f),
                        radius = armPx(3.6f),
                        center = needleTip,
                    )
                }

                // 5) Pearl-white rounded capsule headshell (QQ Music iconic style).
                withTransform({ rotate(headDegrees - 90f, headCenter) }) {
                    // Soft drop shadow beneath capsule.
                    drawRoundRect(
                        color = Color.Black.copy(alpha = 0.30f),
                        topLeft = Offset(
                            headCenter.x - headWidth / 2f + armPx(1.8f),
                            headCenter.y - headLength / 2f + armPx(2.8f),
                        ),
                        size = Size(headWidth, headLength),
                        cornerRadius = CornerRadius(headWidth * 0.5f),
                    )
                    // Smooth matte pearl-white capsule body.
                    drawRoundRect(
                        brush = Brush.linearGradient(
                            colors = listOf(Color(0xFFFFFFFF), Color(0xFFF1F3F6), Color(0xFFDCE0E7)),
                            start = Offset(headCenter.x - headWidth / 2f, headCenter.y - headLength / 2f),
                            end = Offset(headCenter.x + headWidth / 2f, headCenter.y + headLength / 2f),
                        ),
                        topLeft = Offset(
                            headCenter.x - headWidth / 2f,
                            headCenter.y - headLength / 2f,
                        ),
                        size = Size(headWidth, headLength),
                        cornerRadius = CornerRadius(headWidth * 0.5f),
                    )
                    // Subtle metallic rim.
                    drawRoundRect(
                        color = Color(0xFF9EA5AF).copy(alpha = 0.35f),
                        topLeft = Offset(
                            headCenter.x - headWidth / 2f,
                            headCenter.y - headLength / 2f,
                        ),
                        size = Size(headWidth, headLength),
                        cornerRadius = CornerRadius(headWidth * 0.5f),
                        style = Stroke(width = armPx(0.8f)),
                    )
                    // Tiny recessed dot pin near the rear of the capsule (matching reference).
                    drawCircle(
                        color = Color(0xFF9098A4).copy(alpha = 0.55f),
                        radius = headWidth * 0.12f,
                        center = Offset(headCenter.x, headCenter.y - headLength * 0.18f),
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.85f),
                        radius = headWidth * 0.06f,
                        center = Offset(headCenter.x - headWidth * 0.02f, headCenter.y - headLength * 0.20f),
                    )
                }
            }
        }
    }
}

@Composable
internal fun FSSeekbar(
    progress: Float,
    durationMs: Long,
    onSeek: (Long) -> Unit,
    modifier: Modifier = Modifier,
    accent: Color = Color.White,
    isEnabled: Boolean = durationMs > 0L,
    onDraggingChanged: (Boolean) -> Unit = {},
    showThumb: Boolean = true,
    trackThickness: androidx.compose.ui.unit.Dp = 5.dp,
    inactiveAlpha: Float = 0.16f,
) {
    var containerSize by remember { mutableStateOf(IntSize.Zero) }
    var dragProgress by remember { mutableFloatStateOf(progress) }
    var isDragging by remember { mutableStateOf(false) }
    val visibleProgress = (if (isDragging) dragProgress else progress).coerceIn(0f, 1f)
    val targetDuration = durationMs.coerceAtLeast(1L)

    fun seekAt(x: Float) {
        if (!isEnabled || containerSize.width == 0) return
        val fraction = (x / containerSize.width.toFloat()).coerceIn(0f, 1f)
        dragProgress = fraction
        onSeek((targetDuration * fraction).toLong())
    }

    Box(
        modifier =
            modifier
                .height(30.dp)
                .fillMaxWidth()
                .onSizeChanged { containerSize = it }
                .pointerInput(isEnabled, targetDuration) {
                    detectTapGestures { offset -> seekAt(offset.x) }
                }.pointerInput(isEnabled, targetDuration) {
                    detectDragGestures(
                        onDragStart = { offset ->
                            isDragging = true
                            onDraggingChanged(true)
                            seekAt(offset.x)
                        },
                        onDragEnd = {
                            isDragging = false
                            onDraggingChanged(false)
                        },
                        onDragCancel = {
                            isDragging = false
                            onDraggingChanged(false)
                        },
                        onDrag = { change, _ ->
                            change.consume()
                            seekAt(change.position.x)
                        },
                    )
                }.semantics { contentDescription = "Playback progress" },
        contentAlignment = Alignment.CenterStart,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val trackHeight = trackThickness.toPx()
            val y = this.size.height / 2f
            val trackStart = Offset(0f, y)
            val trackEnd = Offset(this.size.width, y)
            val activeEnd = Offset(this.size.width * visibleProgress, y)
            drawLine(
                color = Color.White.copy(alpha = inactiveAlpha),
                start = trackStart,
                end = trackEnd,
                strokeWidth = trackHeight,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = accent,
                start = trackStart,
                end = activeEnd,
                strokeWidth = trackHeight,
                cap = StrokeCap.Round,
            )
            // The Immersive player hides the thumb at rest and only shows it while scrubbing.
            if (showThumb || isDragging) {
                drawCircle(
                    color = Color.White,
                    radius = if (isDragging) 7.dp.toPx() else 5.dp.toPx(),
                    center = activeEnd,
                )
            }
        }
    }
}

@Composable
internal fun FSTopBar(
    selectedPage: Int,
    pageOffsetFraction: Float,
    pageCount: Int,
    onPageSelected: (Int) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.fillMaxWidth(),
    ) {
        FSIconButton(
            painter = painterResource(R.drawable.expand_more),
            contentDescription = "Collapse player",
            onClick = onDismiss,
            buttonSize = 56.dp,
            iconSize = 40.dp,
            showContainer = false,
            dimBackdrop = false,
        )
        Spacer(Modifier.width(12.dp))
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.weight(1f),
        ) {
            FrostSoulPagerDots(
                pageCount = pageCount,
                selectedPage = selectedPage,
                selectedPageOffsetFraction = pageOffsetFraction,
                onPageSelected = onPageSelected,
            )
        }
    }
}
