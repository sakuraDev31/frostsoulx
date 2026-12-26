/*
 * ArchiveTune (2026)
 * © Rukamori — github.com/rukamori
 * GPL-3.0 License | Contributors: see git history
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package dev.vxs.frostsoulx.ui.frostsoul

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PointMode
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.graphics.ColorUtils
import dev.vxs.frostsoulx.LocalPlayerConnection
import dev.vxs.frostsoulx.constants.GlassGrainIntensityKey
import dev.vxs.frostsoulx.models.MediaMetadata
import dev.vxs.frostsoulx.ui.player.frostsoul.rememberFrostSoulPalette
import dev.vxs.frostsoulx.ui.screens.settings.spatial.ContrastGuard
import dev.vxs.frostsoulx.utils.rememberPreference
import kotlinx.coroutines.flow.MutableStateFlow
import kotlin.math.hypot
import kotlin.math.roundToInt

@Immutable
data class FrostSoulColors(
    val background: Color,
    val surface: Color,
    val surfaceRaised: Color,
    val surfaceGlass: Color,
    val surfaceGlassStrong: Color,
    val accent: Color,
    val accentBright: Color,
    val accentMuted: Color,
    val onBackground: Color,
    val onSurface: Color,
    val onSurfaceMuted: Color,
    val outline: Color,
    val error: Color,
    val scrim: Color,
)

@Immutable
data class FrostSoulTypography(
    val display: TextStyle,
    val title: TextStyle,
    val sectionTitle: TextStyle,
    val body: TextStyle,
    val bodyMuted: TextStyle,
    val label: TextStyle,
    val overline: TextStyle,
)

@Immutable
data class FrostSoulShapes(
    val tiny: Shape,
    val small: Shape,
    val medium: Shape,
    val large: Shape,
    val extraLarge: Shape,
    val pill: Shape,
)

@Immutable
data class FrostSoulElevation(
    val none: Dp = 0.dp,
    val low: Dp = 2.dp,
    val medium: Dp = 8.dp,
    val high: Dp = 18.dp,
)

@Immutable
data class FrostSoulEffects(
    val glassBlurRadius: Dp = 24.dp,
    val backdropBlurRadius: Dp = 48.dp,
    val activeGlowAlpha: Float = 0.24f,
    val ambientGlowAlpha: Float = 0.10f,
)

@Immutable
data class FrostSoulSpacing(
    val micro: Dp = 4.dp,
    val small: Dp = 8.dp,
    val medium: Dp = 12.dp,
    val large: Dp = 16.dp,
    val section: Dp = 24.dp,
    val page: Dp = 16.dp,
    val hero: Dp = 28.dp,
)

@Immutable
data class FrostSoulMotion(
    val quick: Int = 120,
    val standard: Int = 220,
    val expressive: Int = 420,
    val slow: Int = 650,
    val contentSpring: AnimationSpec<Float> = spring(
        dampingRatio = 0.82f,
        stiffness = Spring.StiffnessMediumLow,
    ),
    val controlSpring: AnimationSpec<Float> = spring(
        dampingRatio = 0.74f,
        stiffness = Spring.StiffnessMedium,
    ),
) {
    fun <T> quickTween(): AnimationSpec<T> = tween(durationMillis = quick)

    fun <T> standardTween(): AnimationSpec<T> = tween(durationMillis = standard)

    fun <T> expressiveTween(): AnimationSpec<T> = tween(durationMillis = expressive)
}

@Immutable
data class FrostSoulDesignTokens(
    val colors: FrostSoulColors,
    val typography: FrostSoulTypography,
    val shapes: FrostSoulShapes,
    val elevation: FrostSoulElevation,
    val effects: FrostSoulEffects,
    val spacing: FrostSoulSpacing,
    val motion: FrostSoulMotion,
)

private val DefaultFrostSoulTokens = FrostSoulDesignTokens(
    colors = FrostSoulColors(
        background = Color(0xFF070B10),
        surface = Color(0xFF0D131B),
        surfaceRaised = Color(0xFF18212A),
        surfaceGlass = Color(0xCC151D27),
        surfaceGlassStrong = Color(0xEB1B2430),
        accent = Color(0xFFEADCC5),
        accentBright = Color(0xFFFFE4AD),
        accentMuted = Color(0xFFBEB5A7),
        onBackground = Color(0xFFF4F2EF),
        onSurface = Color(0xFFF4F2EF),
        onSurfaceMuted = Color(0xFFA7ADB8),
        outline = Color(0xFF3A4552),
        error = Color(0xFFFF6B6B),
        scrim = Color.Black.copy(alpha = 0.72f),
    ),
    typography = FrostSoulTypography(
        display = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 32.sp, lineHeight = 40.sp, letterSpacing = (-0.5).sp),
        title = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 28.sp, lineHeight = 36.sp, letterSpacing = (-0.4).sp),
        sectionTitle = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 20.sp, lineHeight = 28.sp, letterSpacing = (-0.2).sp),
        body = TextStyle(fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 22.sp),
        bodyMuted = TextStyle(fontWeight = FontWeight.Normal, fontSize = 13.sp, lineHeight = 20.sp),
        label = TextStyle(fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp),
        overline = TextStyle(fontWeight = FontWeight.Medium, fontSize = 11.sp, lineHeight = 16.sp, letterSpacing = 0.8.sp),
    ),
    shapes = FrostSoulShapes(
        tiny = RoundedCornerShape(8.dp),
        small = RoundedCornerShape(12.dp),
        medium = RoundedCornerShape(16.dp),
        large = RoundedCornerShape(24.dp),
        extraLarge = RoundedCornerShape(24.dp),
        pill = RoundedCornerShape(50),
    ),
    elevation = FrostSoulElevation(),
    effects = FrostSoulEffects(),
    spacing = FrostSoulSpacing(),
    motion = FrostSoulMotion(),
)

val LocalFrostSoulTokens: ProvidableCompositionLocal<FrostSoulDesignTokens> =
    compositionLocalOf { DefaultFrostSoulTokens }

object FrostSoulTheme {
    val colors: FrostSoulColors
        @Composable get() = LocalFrostSoulTokens.current.colors

    val typography: FrostSoulTypography
        @Composable get() = LocalFrostSoulTokens.current.typography

    val shapes: FrostSoulShapes
        @Composable get() = LocalFrostSoulTokens.current.shapes

    val elevation: FrostSoulElevation
        @Composable get() = LocalFrostSoulTokens.current.elevation

    val effects: FrostSoulEffects
        @Composable get() = LocalFrostSoulTokens.current.effects

    val spacing: FrostSoulSpacing
        @Composable get() = LocalFrostSoulTokens.current.spacing

    val motion: FrostSoulMotion
        @Composable get() = LocalFrostSoulTokens.current.motion
}

@Composable
fun FrostSoulCalmTheme(content: @Composable () -> Unit) {
    val parent = LocalFrostSoulTokens.current
    val isLight = parent.colors.background.luminance() > 0.5f
    val calmTokens = remember(parent, isLight) {
        if (isLight) {
            parent.copy(
                colors = parent.colors.copy(
                    background = Color.White,
                    surface = Color.White,
                    surfaceRaised = Color(0xFFECEFF3),
                    surfaceGlass = Color(0xEBF0F3F7),
                    surfaceGlassStrong = Color(0xF5F2F5F8),
                    accent = Color.Black,
                    accentBright = Color.Black,
                    accentMuted = Color(0xFF555555),
                    onBackground = Color.Black,
                    onSurface = Color.Black,
                    onSurfaceMuted = Color(0xFF666666),
                    outline = Color(0x24000000),
                    scrim = Color.Black.copy(alpha = 0.48f),
                ),
                effects = parent.effects.copy(
                    activeGlowAlpha = 0f,
                    ambientGlowAlpha = 0f,
                ),
            )
        } else {
            parent.copy(
                colors = parent.colors.copy(
                    background = Color.Black,
                    surface = Color(0xFF0B0B0B),
                    surfaceRaised = Color(0xFF151515),
                    surfaceGlass = Color(0xFF111111),
                    surfaceGlassStrong = Color(0xFF181818),
                    accent = Color.White,
                    accentBright = Color.White,
                    accentMuted = Color(0xFFB6B6B6),
                    onBackground = Color(0xFFF5F5F5),
                    onSurface = Color(0xFFF5F5F5),
                    onSurfaceMuted = Color(0xFF9A9A9A),
                    outline = Color(0xFF292929),
                    scrim = Color.Black.copy(alpha = 0.78f),
                ),
                effects = parent.effects.copy(
                    activeGlowAlpha = 0f,
                    ambientGlowAlpha = 0f,
                ),
            )
        }
    }
    val inheritedScheme = MaterialTheme.colorScheme
    val calmScheme = remember(inheritedScheme, calmTokens, isLight) {
        if (isLight) {
            inheritedScheme.copy(
                background = Color.White,
                onBackground = calmTokens.colors.onBackground,
                surface = calmTokens.colors.surface,
                onSurface = calmTokens.colors.onSurface,
                surfaceVariant = calmTokens.colors.surfaceRaised,
                onSurfaceVariant = calmTokens.colors.onSurfaceMuted,
                surfaceContainerLowest = Color.White,
                surfaceContainerLow = Color(0xFFF5F7FA),
                surfaceContainer = calmTokens.colors.surfaceRaised,
                surfaceContainerHigh = Color(0xFFE4E8EE),
                surfaceContainerHighest = Color(0xFFDCE1E8),
                primary = Color.Black,
                onPrimary = Color.White,
                primaryContainer = calmTokens.colors.surfaceRaised,
                onPrimaryContainer = calmTokens.colors.onSurface,
                outline = calmTokens.colors.outline,
                outlineVariant = calmTokens.colors.outline,
            )
        } else {
            inheritedScheme.copy(
                background = Color.Black,
                onBackground = calmTokens.colors.onBackground,
                surface = calmTokens.colors.surface,
                onSurface = calmTokens.colors.onSurface,
                surfaceVariant = calmTokens.colors.surfaceRaised,
                onSurfaceVariant = calmTokens.colors.onSurfaceMuted,
                surfaceContainerLowest = Color.Black,
                surfaceContainerLow = calmTokens.colors.surface,
                surfaceContainer = calmTokens.colors.surfaceRaised,
                surfaceContainerHigh = calmTokens.colors.surfaceRaised,
                surfaceContainerHighest = Color(0xFF1D1D1D),
                primary = Color.White,
                onPrimary = Color.Black,
                primaryContainer = calmTokens.colors.surfaceRaised,
                onPrimaryContainer = calmTokens.colors.onSurface,
                outline = calmTokens.colors.outline,
                outlineVariant = calmTokens.colors.outline,
            )
        }
    }
    val springConfig = dev.vxs.frostsoulx.ui.theme.LocalSpringFeedbackConfig.current
    androidx.compose.runtime.CompositionLocalProvider(LocalFrostSoulTokens provides calmTokens) {
        MaterialTheme(colorScheme = calmScheme) {
            val springIndication = dev.vxs.frostsoulx.ui.theme.rememberSpringFeedbackIndication(
                config = springConfig,
                darkTheme = !isLight,
            )
            androidx.compose.runtime.CompositionLocalProvider(
                androidx.compose.foundation.LocalIndication provides springIndication,
                content = content,
            )
        }
    }
}

@Composable
fun FrostSoulDesignSystem(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    // Keep every surface on the user's selected font, including custom fonts.
    val fontFamily = MaterialTheme.typography.bodyLarge.fontFamily
    val springConfig = dev.vxs.frostsoulx.ui.theme.LocalSpringFeedbackConfig.current
    val tokens = remember(darkTheme, fontFamily, springConfig) {
        val typography = DefaultFrostSoulTokens.typography
        val motion = DefaultFrostSoulTokens.motion.copy(
            contentSpring = springConfig.settleSpring(dampingRatio = 0.82f, stiffnessMultiplier = 0.85f),
            controlSpring = springConfig.pressSpring(dampingRatio = 0.72f),
        )
        val base = DefaultFrostSoulTokens.copy(
            typography = typography.copy(
                display = typography.display.copy(fontFamily = fontFamily),
                title = typography.title.copy(fontFamily = fontFamily),
                sectionTitle = typography.sectionTitle.copy(fontFamily = fontFamily),
                body = typography.body.copy(fontFamily = fontFamily),
                bodyMuted = typography.bodyMuted.copy(fontFamily = fontFamily),
                label = typography.label.copy(fontFamily = fontFamily),
                overline = typography.overline.copy(fontFamily = fontFamily),
            ),
            motion = motion,
        )
        if (darkTheme) {
            base
        } else {
            base.copy(
                colors = DefaultFrostSoulTokens.colors.copy(
                    background = Color.White,
                    surface = Color.White,
                    surfaceRaised = Color(0xFFECEFF3),
                    surfaceGlass = Color(0xEBF0F3F7),
                    surfaceGlassStrong = Color(0xF5F2F5F8),
                    accent = Color.Black,
                    accentBright = Color.Black,
                    accentMuted = Color(0xFF555555),
                    onBackground = Color.Black,
                    onSurface = Color.Black,
                    onSurfaceMuted = Color(0xFF666666),
                    outline = Color(0x24000000),
                    scrim = Color.Black.copy(alpha = 0.48f),
                ),
            )
        }
    }
    androidx.compose.runtime.CompositionLocalProvider(LocalFrostSoulTokens provides tokens, content = content)
}

/** Static glass: cached brushes only, with no backdrop capture or offscreen blur layer. */
@Composable
fun Modifier.frostSoulGlass(
    shape: Shape = FrostSoulTheme.shapes.large,
    tint: Color = FrostSoulTheme.colors.accent,
): Modifier {
    val colors = FrostSoulTheme.colors
    val isLight = colors.background.luminance() > 0.5f
    val fill = remember(colors, tint, isLight) {
        if (isLight) {
            val baseTint = if (tint == colors.accent || tint == Color.Black) colors.surfaceRaised else tint
            Brush.linearGradient(
                listOf(
                    lerp(colors.surfaceGlassStrong, baseTint, 0.25f),
                    colors.surfaceGlass,
                    lerp(colors.surfaceGlass, baseTint, 0.12f),
                ),
            )
        } else {
            Brush.linearGradient(
                listOf(
                    lerp(colors.surfaceGlassStrong, tint, 0.08f),
                    colors.surfaceGlass,
                    lerp(colors.surfaceGlass, tint, 0.025f),
                ),
            )
        }
    }
    val edge = remember(colors, isLight) {
        if (isLight) {
            Brush.linearGradient(
                listOf(
                    Color.Black.copy(alpha = 0.09f),
                    Color.Black.copy(alpha = 0.03f),
                    Color.Black.copy(alpha = 0.06f),
                ),
            )
        } else {
            Brush.linearGradient(
                listOf(
                    colors.onSurface.copy(alpha = 0.20f),
                    colors.onSurface.copy(alpha = 0.04f),
                    colors.onSurface.copy(alpha = 0.09f),
                ),
            )
        }
    }
    return background(fill, shape).border(0.5.dp, edge, shape)
}

/**
 * A real, deterministic glass surface: translucent body, broad reflected light bands,
 * soft atmospheric color pooling, and controlled micro-grain. All geometry is cached and
 * static; this intentionally avoids a per-frame noise animation or an expensive bitmap.
 */
@Composable
fun Modifier.frostSoulTexturedGlass(
    grain: Float = 0.35f,
    shape: Shape = FrostSoulTheme.shapes.large,
    tint: Color = FrostSoulTheme.colors.accent,
): Modifier {
    val colors = FrostSoulTheme.colors
    val isLight = colors.background.luminance() > 0.5f
    val safeGrain = grain.coerceIn(0f, 1f)
    return frostSoulGlass(shape = shape, tint = tint).drawWithCache {
        val speckCount = (12f + safeGrain * 96f).roundToInt()
        val speckAlpha = (0.018f + safeGrain * 0.075f).coerceIn(0.018f, 0.095f)
        val baseWash = if (isLight) {
            Color.White.copy(alpha = 0.25f)
        } else if (tint.luminance() < 0.5f) {
            Color.White.copy(alpha = 0.105f)
        } else {
            Color.Black.copy(alpha = 0.065f)
        }
        val glassWash = Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = if (isLight) 0.18f else 0.075f),
                tint.copy(alpha = 0.035f),
                Color.Black.copy(alpha = if (isLight) 0.04f else 0.105f),
            ),
            start = Offset(0f, 0f),
            end = Offset(size.width, size.height),
        )
        val topReflection = Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = if (isLight) 0.35f else 0.11f),
                Color.White.copy(alpha = if (isLight) 0.08f else 0.025f),
                Color.Transparent,
            ),
            startY = 0f,
            endY = size.height * 0.46f,
        )
        val atmosphere = Brush.radialGradient(
            colors = listOf(
                (if (isLight) Color.White.copy(alpha = 0.14f) else colors.accentBright.copy(alpha = 0.065f)),
                tint.copy(alpha = if (isLight) 0.04f else 0.022f),
                Color.Transparent,
            ),
            center = Offset(size.width * 0.72f, size.height * 0.82f),
            radius = size.maxDimension * 0.92f,
        )
        onDrawWithContent {
            drawRect(color = baseWash)
            drawRect(brush = glassWash)
            drawRect(brush = atmosphere)
            drawRect(brush = topReflection)
            drawContent()
            repeat(speckCount) { index ->
                val x = ((index * 83 + 17) % 101) / 100f * size.width
                val y = ((index * 47 + 29) % 97) / 96f * size.height
                drawCircle(
                    color = colors.onSurface.copy(alpha = if (index % 3 == 0) speckAlpha else speckAlpha * 0.45f),
                    radius = 0.55f + ((index % 4) * 0.28f),
                    center = Offset(x, y),
                )
            }
        }
    }
}

@Composable
fun Modifier.frostSoulGlow(
    color: Color = FrostSoulTheme.colors.accent,
    alpha: Float = FrostSoulTheme.effects.activeGlowAlpha,
): Modifier =
    drawWithCache {
        val radius = size.maxDimension.coerceAtLeast(1f) * 0.72f
        val glow = Brush.radialGradient(
            colors = listOf(color.copy(alpha = alpha), Color.Transparent),
            center = Offset(size.width / 2f, size.height / 2f),
            radius = radius,
        )
        onDrawBehind {
            if (alpha > 0f && color.alpha > 0f) drawCircle(brush = glow, radius = radius)
        }
    }

@Composable
fun Modifier.frostSoulCalmScreenBackground(): Modifier {
    val base = FrostSoulTheme.colors.background
    val colors = FrostSoulTheme.colors
    val isLight = base.luminance() > 0.5f
    return background(base).drawWithCache {
        val atmosphere = Brush.radialGradient(
            colors = if (isLight) {
                listOf(
                    colors.accent.copy(alpha = 0.03f),
                    Color.Transparent,
                )
            } else {
                listOf(
                    colors.surfaceGlassStrong.copy(alpha = 0.38f),
                    colors.accent.copy(alpha = 0.06f),
                    Color.Transparent,
                )
            },
            center = Offset(size.width * 0.74f, size.height * 0.14f),
            radius = size.maxDimension * 0.92f,
        )
        val lowerWash = if (isLight) {
            null
        } else {
            Brush.verticalGradient(
                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.22f)),
                startY = size.height * 0.40f,
                endY = size.height,
            )
        }
        onDrawWithContent {
            drawRect(brush = atmosphere)
            if (lowerWash != null) {
                drawRect(brush = lowerWash)
            }
            drawContent()
        }
    }
}

@Immutable
data class DynamicGlassTint(
    val primary: Color,
    val tertiary: Color,
    val secondary: Color,
)

private fun shiftHueAndTone(
    color: Color,
    hueDelta: Float,
    saturationBoost: Float = 0.08f,
    lightnessClamp: ClosedFloatingPointRange<Float> = 0.34f..0.72f,
): Color {
    val hsl = FloatArray(3)
    ColorUtils.colorToHSL(color.toArgb(), hsl)
    hsl[0] = ((hsl[0] + hueDelta) % 360f + 360f) % 360f
    // If the seed color is nearly neutral, keep a refined cool-blue tint instead of harsh neon.
    if (hsl[1] < 0.08f) {
        hsl[0] = ((215f + hueDelta) % 360f + 360f) % 360f
        hsl[1] = 0.42f
    } else {
        hsl[1] = (hsl[1] + saturationBoost).coerceIn(0.28f, 0.84f)
    }
    hsl[2] = hsl[2].coerceIn(lightnessClamp.start, lightnessClamp.endInclusive)
    return Color(ColorUtils.HSLToColor(hsl))
}

private fun isColorfulAccent(color: Color): Boolean {
    if (color == Color.White || color == Color.Black || color == Color.Transparent || color == Color(0xFF242424)) {
        return false
    }
    val hsl = FloatArray(3)
    ColorUtils.colorToHSL(color.toArgb(), hsl)
    return hsl[1] >= 0.12f
}

@Composable
fun rememberMaterialSystemTint(): DynamicGlassTint {
    val context = LocalContext.current
    val isLight = FrostSoulTheme.colors.background.luminance() > 0.5f
    val fallbackAccent = FrostSoulTheme.colors.accent
    val schemePrimary = MaterialTheme.colorScheme.primary
    val schemeTertiary = MaterialTheme.colorScheme.tertiary
    val schemeSecondary = MaterialTheme.colorScheme.secondary

    return remember(context, isLight, fallbackAccent, schemePrimary, schemeTertiary, schemeSecondary) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val dynamicScheme = if (isLight) dynamicLightColorScheme(context) else dynamicDarkColorScheme(context)
            DynamicGlassTint(
                primary = dynamicScheme.primary,
                tertiary = dynamicScheme.tertiary,
                secondary = dynamicScheme.secondary,
            )
        } else {
            val seed = listOf(schemePrimary, fallbackAccent).firstOrNull(::isColorfulAccent)
                ?: Color(0xFF4F8DFF)
            val tertiary = schemeTertiary.takeIf(::isColorfulAccent)
                ?: shiftHueAndTone(seed, hueDelta = 38f)
            val secondary = schemeSecondary.takeIf(::isColorfulAccent)
                ?: shiftHueAndTone(seed, hueDelta = -32f, saturationBoost = 0.04f)
            DynamicGlassTint(
                primary = seed,
                tertiary = tertiary,
                secondary = secondary,
            )
        }
    }
}

@Composable
fun rememberFrostSoulDynamicAccent(
    mediaMetadata: MediaMetadata? = null,
): Color {
    val playerConnection = LocalPlayerConnection.current
    val liveMetadata by (playerConnection?.mediaMetadata ?: remember { MutableStateFlow(null) }).collectAsState()
    val effectiveMetadata = mediaMetadata ?: liveMetadata
    val artworkPalette = rememberFrostSoulPalette(effectiveMetadata?.thumbnailUrl)
    val systemTint = rememberMaterialSystemTint()
    val backgroundColor = FrostSoulTheme.colors.background

    val rawAccent = artworkPalette.artworkPrimary.takeIf(::isColorfulAccent)
        ?: systemTint.primary

    val guardedAccent = remember(rawAccent, backgroundColor) {
        ContrastGuard.ensureGraphicContrast(rawAccent, backgroundColor)
    }

    val animatedAccent by animateColorAsState(
        targetValue = guardedAccent,
        animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
        label = "FrostSoulDynamicAccent",
    )
    return animatedAccent
}

@Composable
fun rememberDynamicGlassTint(
    mediaMetadata: MediaMetadata?,
): DynamicGlassTint {
    val artworkPalette = rememberFrostSoulPalette(mediaMetadata?.thumbnailUrl)
    val systemTint = rememberMaterialSystemTint()

    val artworkPrimary = artworkPalette.artworkPrimary.takeIf(::isColorfulAccent)
    val artworkSecondary = artworkPalette.artworkSecondary.takeIf(::isColorfulAccent)

    val rawPrimary = artworkPrimary ?: systemTint.primary
    val rawTertiary =
        artworkSecondary?.takeIf { it != rawPrimary }
            ?: if (artworkPrimary != null) shiftHueAndTone(artworkPrimary, hueDelta = 42f) else systemTint.tertiary
    val rawSecondary =
        if (artworkPrimary != null) {
            shiftHueAndTone(artworkPrimary, hueDelta = -34f, saturationBoost = 0.04f)
        } else {
            systemTint.secondary
        }

    val animatedPrimary by animateColorAsState(
        targetValue = rawPrimary,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "GlassSongPrimary",
    )
    val animatedTertiary by animateColorAsState(
        targetValue = rawTertiary,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "GlassSongTertiary",
    )
    val animatedSecondary by animateColorAsState(
        targetValue = rawSecondary,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "GlassSongSecondary",
    )

    return remember(animatedPrimary, animatedTertiary, animatedSecondary) {
        DynamicGlassTint(
            primary = animatedPrimary,
            tertiary = animatedTertiary,
            secondary = animatedSecondary,
        )
    }
}

@Composable
fun Modifier.frostSoulMaterialGlassBackground(
    enabled: Boolean = true,
    tintPrimary: Color = MaterialTheme.colorScheme.primary,
    tintTertiary: Color = MaterialTheme.colorScheme.tertiary,
    tintSecondary: Color = MaterialTheme.colorScheme.secondary,
): Modifier {
    if (!enabled) {
        return this.frostSoulCalmScreenBackground()
    }
    val base = FrostSoulTheme.colors.background
    val systemTint = rememberMaterialSystemTint()
    val effectivePrimary = tintPrimary.takeIf(::isColorfulAccent) ?: systemTint.primary
    val effectiveTertiary = tintTertiary.takeIf(::isColorfulAccent)
        ?: shiftHueAndTone(effectivePrimary, hueDelta = 40f)
    val effectiveSecondary = tintSecondary.takeIf(::isColorfulAccent)
        ?: shiftHueAndTone(effectivePrimary, hueDelta = -34f)
    val isLight = base.luminance() > 0.5f
    val (grainIntensity) = rememberPreference(GlassGrainIntensityKey, defaultValue = 0.35f)

    return background(base).drawWithCache {
        val w = size.width
        val h = size.height
        val maxDim = size.maxDimension
        val patternFocal = Offset(w * 0.86f, h * 0.10f)
        val secondaryFocal = Offset(w * 0.14f, h * 0.62f)
        val dotStep = 26.dp.toPx().coerceAtLeast(16f)
        val arcStrokeThin = 0.9.dp.toPx()
        val arcStrokeMedium = 1.25.dp.toPx()
        val patternTone = lerp(effectivePrimary, if (isLight) Color.Black else Color.White, if (isLight) 0.25f else 0.35f)
        val secondaryPatternTone = lerp(effectiveTertiary, if (isLight) Color.Black else Color.White, if (isLight) 0.20f else 0.30f)

        // 1. Top-right ambient Material 3 dynamic primary radial aura
        val primaryGlow = Brush.radialGradient(
            colors = if (isLight) {
                listOf(
                    effectivePrimary.copy(alpha = 0.24f),
                    effectivePrimary.copy(alpha = 0.09f),
                    Color.Transparent,
                )
            } else {
                listOf(
                    effectivePrimary.copy(alpha = 0.34f),
                    effectivePrimary.copy(alpha = 0.13f),
                    Color.Transparent,
                )
            },
            center = Offset(w * 0.84f, h * 0.11f),
            radius = maxDim * 0.86f,
        )

        // 2. Mid-left ambient Material 3 dynamic tertiary radial aura
        val tertiaryGlow = Brush.radialGradient(
            colors = if (isLight) {
                listOf(
                    effectiveTertiary.copy(alpha = 0.20f),
                    effectiveTertiary.copy(alpha = 0.07f),
                    Color.Transparent,
                )
            } else {
                listOf(
                    effectiveTertiary.copy(alpha = 0.26f),
                    effectiveTertiary.copy(alpha = 0.09f),
                    Color.Transparent,
                )
            },
            center = Offset(w * 0.10f, h * 0.54f),
            radius = maxDim * 0.78f,
        )

        // 3. Lower ambient split-complement wash
        val lowerGlow = Brush.radialGradient(
            colors = if (isLight) {
                listOf(
                    effectiveSecondary.copy(alpha = 0.15f),
                    Color.Transparent,
                )
            } else {
                listOf(
                    effectiveSecondary.copy(alpha = 0.19f),
                    Color.Transparent,
                )
            },
            center = Offset(w * 0.74f, h * 0.89f),
            radius = maxDim * 0.68f,
        )

        // 4. Seamless diagonal prism wash blending the 3 Material hues across the canvas
        val prismMixBrush = Brush.linearGradient(
            colors = listOf(
                effectivePrimary.copy(alpha = if (isLight) 0.08f else 0.11f),
                effectiveTertiary.copy(alpha = if (isLight) 0.05f else 0.065f),
                effectiveSecondary.copy(alpha = if (isLight) 0.04f else 0.07f),
                Color.Transparent,
            ),
            start = Offset(w, 0f),
            end = Offset(0f, h),
        )

        // 5. Architectural Material orbital arc stroke brush
        val orbitalArcBrush = Brush.radialGradient(
            colors = listOf(
                patternTone.copy(alpha = if (isLight) 0.12f else 0.14f),
                secondaryPatternTone.copy(alpha = if (isLight) 0.06f else 0.07f),
                Color.Transparent,
            ),
            center = patternFocal,
            radius = maxDim * 0.78f,
        )
        val counterArcBrush = Brush.radialGradient(
            colors = listOf(
                secondaryPatternTone.copy(alpha = if (isLight) 0.09f else 0.10f),
                Color.Transparent,
            ),
            center = secondaryFocal,
            radius = maxDim * 0.58f,
        )

        // 6. Frosted glass translucent veil & specular beam
        val glassVeil = Brush.verticalGradient(
            colors = if (isLight) {
                listOf(
                    Color.White.copy(alpha = 0.50f),
                    Color.White.copy(alpha = 0.36f),
                    Color.White.copy(alpha = 0.48f),
                )
            } else {
                listOf(
                    Color.White.copy(alpha = 0.032f),
                    Color.Transparent,
                    Color.Black.copy(alpha = 0.24f),
                )
            },
        )
        val glassSheen = Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = if (isLight) 0.20f else 0.052f),
                Color.Transparent,
                effectivePrimary.copy(alpha = if (isLight) 0.04f else 0.025f),
                Color.White.copy(alpha = if (isLight) 0.10f else 0.020f),
            ),
            start = Offset.Zero,
            end = Offset(w, h),
        )

        // 7. Micro-grain for authentic frosted glass texture
        val noiseCount = (24f + grainIntensity.coerceIn(0f, 1f) * 60f).roundToInt()
        val noiseAlpha = if (isLight) 0.018f else 0.028f
        val noiseColor = if (isLight) Color.Black else Color.White
        val noisePrimaryPoints = ArrayList<Offset>(noiseCount / 3 + 1)
        val noiseSecondaryPoints = ArrayList<Offset>(noiseCount)
        for (index in 0 until noiseCount) {
            val pt = Offset(
                x = ((index * 83 + 17) % 101) / 100f * w,
                y = ((index * 47 + 29) % 97) / 96f * h,
            )
            if (index % 3 == 0) noisePrimaryPoints.add(pt) else noiseSecondaryPoints.add(pt)
        }
        val noisePrimaryColor = noiseColor.copy(alpha = noiseAlpha)
        val noiseSecondaryColor = noiseColor.copy(alpha = noiseAlpha * 0.45f)
        val noisePrimaryDiameter = 1.05f * 2f
        val noiseSecondaryDiameter = 0.65f * 2f

        // 8. Precompute orbital rings & strokes once per size/theme change
        val ringRadii = floatArrayOf(maxDim * 0.18f, maxDim * 0.28f, maxDim * 0.40f, maxDim * 0.54f)
        val counterRadii = floatArrayOf(maxDim * 0.22f, maxDim * 0.34f)
        val strokeThin = Stroke(width = arcStrokeThin)
        val strokeMedium = Stroke(width = arcStrokeMedium)

        // 9. Precompute micro-dot lattice into 3 batched PointMode.Points tiers (zero hypot/allocs per frame)
        val dotRadius = 0.95.dp.toPx()
        val maxDotReach = maxDim * 0.62f
        val dotBaseAlpha = if (isLight) 0.11f else 0.13f
        val cols = (w / dotStep).toInt().coerceAtMost(24)
        val rows = (h / dotStep).toInt().coerceAtMost(42)
        val dotsLow = ArrayList<Offset>()
        val dotsMid = ArrayList<Offset>()
        val dotsHigh = ArrayList<Offset>()
        for (row in 1 until rows) {
            val y = row * dotStep
            val stagger = if (row % 2 == 0) 0f else dotStep * 0.5f
            for (col in 0..cols) {
                val x = col * dotStep + stagger
                if (x > w) continue
                val distPrimary = hypot(x - patternFocal.x, y - patternFocal.y)
                val distSecondary = hypot(x - secondaryFocal.x, y - secondaryFocal.y)
                val proximity = maxOf(
                    (1f - (distPrimary / maxDotReach)).coerceIn(0f, 1f),
                    (1f - (distSecondary / (maxDotReach * 0.85f))).coerceIn(0f, 1f) * 0.85f,
                )
                if (proximity > 0.08f) {
                    val pt = Offset(x, y)
                    when {
                        proximity < 0.36f -> dotsLow.add(pt)
                        proximity < 0.68f -> dotsMid.add(pt)
                        else -> dotsHigh.add(pt)
                    }
                }
            }
        }
        val dotColorLow = patternTone.copy(alpha = 0.22f * 0.22f * dotBaseAlpha)
        val dotColorMid = patternTone.copy(alpha = 0.52f * 0.52f * dotBaseAlpha)
        val dotColorHigh = patternTone.copy(alpha = 0.84f * 0.84f * dotBaseAlpha)
        val dotDiameterLow = dotRadius * (0.7f + 0.22f * 0.5f) * 2f
        val dotDiameterMid = dotRadius * (0.7f + 0.52f * 0.5f) * 2f
        val dotDiameterHigh = dotRadius * (0.7f + 0.84f * 0.5f) * 2f

        onDrawWithContent {
            // Draw ambient multi-stop dynamic Material auras & prism blend
            drawRect(brush = primaryGlow)
            drawRect(brush = tertiaryGlow)
            drawRect(brush = lowerGlow)
            drawRect(brush = prismMixBrush)

            // Draw subtle Material orbital rings anchored cleanly behind chrome
            for (idx in ringRadii.indices) {
                drawCircle(
                    brush = orbitalArcBrush,
                    radius = ringRadii[idx],
                    center = patternFocal,
                    style = if (idx % 2 == 0) strokeMedium else strokeThin,
                )
            }
            for (idx in counterRadii.indices) {
                drawCircle(
                    brush = counterArcBrush,
                    radius = counterRadii[idx],
                    center = secondaryFocal,
                    style = strokeThin,
                )
            }

            // Draw batched micro-dot lattice (3 draw calls total)
            if (dotsLow.isNotEmpty()) {
                drawPoints(
                    points = dotsLow,
                    pointMode = PointMode.Points,
                    color = dotColorLow,
                    strokeWidth = dotDiameterLow,
                    cap = StrokeCap.Round,
                )
            }
            if (dotsMid.isNotEmpty()) {
                drawPoints(
                    points = dotsMid,
                    pointMode = PointMode.Points,
                    color = dotColorMid,
                    strokeWidth = dotDiameterMid,
                    cap = StrokeCap.Round,
                )
            }
            if (dotsHigh.isNotEmpty()) {
                drawPoints(
                    points = dotsHigh,
                    pointMode = PointMode.Points,
                    color = dotColorHigh,
                    strokeWidth = dotDiameterHigh,
                    cap = StrokeCap.Round,
                )
            }

            // Draw frosted glass veil and refraction sheen
            drawRect(brush = glassVeil)
            drawRect(brush = glassSheen)

            // Draw batched fine noise particles (2 draw calls total)
            if (noisePrimaryPoints.isNotEmpty()) {
                drawPoints(
                    points = noisePrimaryPoints,
                    pointMode = PointMode.Points,
                    color = noisePrimaryColor,
                    strokeWidth = noisePrimaryDiameter,
                    cap = StrokeCap.Round,
                )
            }
            if (noiseSecondaryPoints.isNotEmpty()) {
                drawPoints(
                    points = noiseSecondaryPoints,
                    pointMode = PointMode.Points,
                    color = noiseSecondaryColor,
                    strokeWidth = noiseSecondaryDiameter,
                    cap = StrokeCap.Round,
                )
            }

            drawContent()
        }
    }
}

@Composable
fun Modifier.frostSoulScreenBackground(ambient: Color = Color(0xFF334760)): Modifier {
    val base = FrostSoulTheme.colors.background
    val isLight = base.luminance() > 0.5f
    // Static tonal atmosphere; no full-screen blur texture or animation loop.
    val wash = remember(base, ambient, isLight) {
        if (isLight) {
            Brush.verticalGradient(
                0f to base,
                1f to base,
            )
        } else {
            Brush.verticalGradient(
                0f to lerp(base, ambient, 0.20f),
                0.48f to lerp(base, ambient, 0.06f),
                1f to base,
            )
        }
    }
    return background(wash)
}
