/*
 * ArchiveTune (2026)
 * © Rukamori — github.com/rukamori
 * GPL-3.0 License | Contributors: see git history
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package dev.vxs.frostsoulx.ui.theme

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.interaction.FocusInteraction
import androidx.compose.foundation.interaction.HoverInteraction
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.node.CompositionLocalConsumerModifierNode
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.LayoutModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.currentValueOf
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.max
import kotlin.math.min

/** Spring feedback tuning constants and presets. */
object SpringFeedbackDefaults {
    const val MinStiffness = 100f
    const val MaxStiffness = 2500f
    const val DefaultStiffness = 550f
    const val StiffnessStep = 50f

    const val DefaultDampingRatio = 0.62f
    const val SettleDampingRatio = 0.78f

    const val DefaultPressScale = 0.96f
    const val SubtlePressScale = 0.98f
    const val CompactPressScale = 0.92f
    const val IconPressScale = 0.90f

    const val DefaultOverlayAlpha = 0.11f
    const val FocusOverlayAlpha = 0.08f
    const val TvFocusOverlayAlpha = 0.14f
    const val TvFocusScale = 1.08f
    const val HoverOverlayAlpha = 0.05f

    /** Quick-tap compress threshold ratio before triggering a release rebound dip. */
    private const val QuickTapThreshold = 0.5f

    /** Computes the adaptive press scale for an element of pixel size [widthPx] × [heightPx]. */
    fun adaptivePressScale(
        widthPx: Float,
        heightPx: Float,
        density: Float,
    ): Float {
        if (density <= 0f) return DefaultPressScale
        val widthDp = widthPx / density
        val heightDp = heightPx / density
        val maxDim = max(widthDp, heightDp)
        val minDim = min(widthDp, heightDp)
        return when {
            maxDim <= 56f -> IconPressScale
            minDim > 320f && maxDim > 500f -> 0.995f
            maxDim > 220f && heightDp <= 120f -> SubtlePressScale
            maxDim > 180f -> 0.965f
            else -> DefaultPressScale
        }
    }

    /** Returns whether a released press was brief enough to warrant a visible dip before rebound. */
    fun shouldPulseOnRelease(
        currentScale: Float,
        targetScale: Float,
    ): Boolean {
        val travel = 1f - targetScale
        if (travel <= 0.001f) return false
        return (1f - currentScale) < travel * QuickTapThreshold
    }

    /** Clamps spring stiffness `k` into the supported user-configurable range. */
    fun clampStiffness(stiffness: Float): Float =
        stiffness.coerceIn(MinStiffness, MaxStiffness)

    /** Human-readable feel label for a given stiffness `k`. */
    fun stiffnessLabel(stiffness: Float): String {
        val k = clampStiffness(stiffness)
        return when {
            k < 300f -> "Soft"
            k < 750f -> "Balanced"
            k < 1400f -> "Snappy"
            else -> "Crisp"
        }
    }

    val Presets: List<SpringStiffnessPreset> = listOf(
        SpringStiffnessPreset(label = "Soft", stiffness = 200f),
        SpringStiffnessPreset(label = "Balanced", stiffness = 550f),
        SpringStiffnessPreset(label = "Snappy", stiffness = 1000f),
        SpringStiffnessPreset(label = "Crisp", stiffness = 1800f),
    )
}

@Immutable
data class SpringStiffnessPreset(
    val label: String,
    val stiffness: Float,
)

/**
 * Global configuration for spring-driven tactile feedback across the UI.
 * Controlled via Appearance settings (`enabled` and stiffness `k`) and respects
 * app-wide `disableAnimations`.
 */
@Immutable
data class SpringFeedbackConfig(
    val enabled: Boolean = true,
    val stiffness: Float = SpringFeedbackDefaults.DefaultStiffness,
    val dampingRatio: Float = SpringFeedbackDefaults.DefaultDampingRatio,
    val pressScale: Float = SpringFeedbackDefaults.DefaultPressScale,
    val disabledByApp: Boolean = false,
) {
    val isActive: Boolean
        get() = enabled && !disabledByApp

    val clampedStiffness: Float
        get() = SpringFeedbackDefaults.clampStiffness(stiffness)

    fun <T> pressSpring(
        dampingRatio: Float = this.dampingRatio,
        stiffnessMultiplier: Float = 1f,
        visibilityThreshold: T? = null,
    ): FiniteAnimationSpec<T> =
        if (!isActive) {
            snap()
        } else {
            spring(
                dampingRatio = dampingRatio,
                stiffness = (clampedStiffness * stiffnessMultiplier).coerceIn(
                    SpringFeedbackDefaults.MinStiffness * 0.5f,
                    SpringFeedbackDefaults.MaxStiffness * 4f,
                ),
                visibilityThreshold = visibilityThreshold,
            )
        }

    fun <T> settleSpring(
        dampingRatio: Float = SpringFeedbackDefaults.SettleDampingRatio,
        stiffnessMultiplier: Float = 1f,
        visibilityThreshold: T? = null,
    ): FiniteAnimationSpec<T> =
        pressSpring(
            dampingRatio = dampingRatio,
            stiffnessMultiplier = stiffnessMultiplier,
            visibilityThreshold = visibilityThreshold,
        )

    fun feelLabel(): String = SpringFeedbackDefaults.stiffnessLabel(clampedStiffness)
}

/** Provides the active [SpringFeedbackConfig] to the entire Compose hierarchy. */
val LocalSpringFeedbackConfig = compositionLocalOf { SpringFeedbackConfig() }

/** Convenience helper returning a spring spec bound to the current global stiffness `k`. */
@Composable
fun <T> rememberSpringSpec(
    dampingRatio: Float = SpringFeedbackDefaults.DefaultDampingRatio,
    stiffnessMultiplier: Float = 1f,
    visibilityThreshold: T? = null,
): FiniteAnimationSpec<T> {
    val config = LocalSpringFeedbackConfig.current
    return remember(config, dampingRatio, stiffnessMultiplier, visibilityThreshold) {
        config.pressSpring(
            dampingRatio = dampingRatio,
            stiffnessMultiplier = stiffnessMultiplier,
            visibilityThreshold = visibilityThreshold,
        )
    }
}

/** Remembers a global [SpringFeedbackIndication] tied to [config] and theme brightness. */
@Composable
fun rememberSpringFeedbackIndication(
    config: SpringFeedbackConfig = LocalSpringFeedbackConfig.current,
    darkTheme: Boolean = true,
    isTvMode: Boolean = false,
    focusBorderColor: Color = if (darkTheme) Color.White else Color.Black,
): IndicationNodeFactory {
    val overlayColor = if (darkTheme) Color.White else Color.Black
    return remember(config, overlayColor, isTvMode, focusBorderColor) {
        SpringFeedbackIndication(
            config = config,
            overlayColor = overlayColor,
            isTvMode = isTvMode,
            focusBorderColor = focusBorderColor,
        )
    }
}

/**
 * Global [IndicationNodeFactory] that applies spring-based press compression/rebound
 * and a soft radial press highlight to every interactive element using `LocalIndication`.
 * When [isTvMode] is enabled, focused elements also lift slightly and render a crisp
 * rounded accent border so D-pad focus stays unmistakably visible from 10 feet.
 */
class SpringFeedbackIndication(
    private val config: SpringFeedbackConfig,
    private val overlayColor: Color = Color.White,
    private val isTvMode: Boolean = false,
    private val focusBorderColor: Color = Color.White,
) : IndicationNodeFactory {
    override fun create(interactionSource: InteractionSource): DelegatableNode =
        SpringFeedbackIndicationNode(
            interactionSource = interactionSource,
            config = config,
            overlayColor = overlayColor,
            isTvMode = isTvMode,
            focusBorderColor = focusBorderColor,
        )

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is SpringFeedbackIndication) return false
        return config == other.config &&
            overlayColor == other.overlayColor &&
            isTvMode == other.isTvMode &&
            focusBorderColor == other.focusBorderColor
    }

    override fun hashCode(): Int {
        var result = config.hashCode()
        result = 31 * result + overlayColor.hashCode()
        result = 31 * result + isTvMode.hashCode()
        result = 31 * result + focusBorderColor.hashCode()
        return result
    }
}

private class SpringFeedbackIndicationNode(
    private val interactionSource: InteractionSource,
    private val config: SpringFeedbackConfig,
    private val overlayColor: Color,
    private val isTvMode: Boolean,
    private val focusBorderColor: Color,
) : Modifier.Node(),
    DrawModifierNode {
    private val scaleAnim = Animatable(1f)
    private val overlayAlpha = Animatable(0f)
    private val focusRingAlpha = Animatable(0f)
    private var pressPosition: Offset = Offset.Unspecified
    private var targetPressedScale: Float = config.pressScale
    private var isPressed = false
    private var isHovered = false
    private var isFocused = false

    private var scaleJob: Job? = null
    private var alphaJob: Job? = null
    private var focusRingJob: Job? = null

    override fun onAttach() {
        coroutineScope.launch {
            interactionSource.interactions.collect { interaction ->
                when (interaction) {
                    is PressInteraction.Press -> {
                        isPressed = true
                        pressPosition = interaction.pressPosition
                        animatePress()
                    }
                    is PressInteraction.Release -> {
                        isPressed = false
                        animateRelease(pulseIfQuick = true)
                    }
                    is PressInteraction.Cancel -> {
                        isPressed = false
                        animateRelease(pulseIfQuick = false)
                    }
                    is HoverInteraction.Enter -> {
                        isHovered = true
                        updateRestingOverlay()
                    }
                    is HoverInteraction.Exit -> {
                        isHovered = false
                        updateRestingOverlay()
                    }
                    is FocusInteraction.Focus -> {
                        isFocused = true
                        updateFocusAppearance()
                    }
                    is FocusInteraction.Unfocus -> {
                        isFocused = false
                        updateFocusAppearance()
                    }
                }
            }
        }
    }

    private fun restingScale(): Float =
        if (isTvMode && isFocused) SpringFeedbackDefaults.TvFocusScale else 1f

    private fun animatePress() {
        scaleJob?.cancel()
        alphaJob?.cancel()
        if (!config.isActive) {
            scaleJob = coroutineScope.launch { scaleAnim.snapTo(restingScale()) }
            alphaJob = coroutineScope.launch {
                overlayAlpha.snapTo(SpringFeedbackDefaults.DefaultOverlayAlpha)
            }
            return
        }
        val pressedScale = targetPressedScale
        scaleJob = coroutineScope.launch {
            scaleAnim.animateTo(
                targetValue = pressedScale,
                animationSpec = config.pressSpring(),
            )
        }
        alphaJob = coroutineScope.launch {
            overlayAlpha.animateTo(
                targetValue = SpringFeedbackDefaults.DefaultOverlayAlpha,
                animationSpec = tween(durationMillis = 80),
            )
        }
    }

    private fun animateRelease(pulseIfQuick: Boolean) {
        scaleJob?.cancel()
        alphaJob?.cancel()
        val restingAlpha = restingOverlayAlpha()
        val targetScale = restingScale()
        if (!config.isActive) {
            scaleJob = coroutineScope.launch { scaleAnim.snapTo(targetScale) }
            alphaJob = coroutineScope.launch { overlayAlpha.snapTo(restingAlpha) }
            return
        }
        val pressedScale = targetPressedScale
        scaleJob = coroutineScope.launch {
            if (pulseIfQuick && SpringFeedbackDefaults.shouldPulseOnRelease(scaleAnim.value, pressedScale)) {
                scaleAnim.animateTo(
                    targetValue = pressedScale,
                    animationSpec = config.pressSpring(
                        dampingRatio = 1f,
                        stiffnessMultiplier = 1.8f,
                    ),
                )
            }
            scaleAnim.animateTo(
                targetValue = targetScale,
                animationSpec = config.pressSpring(),
            )
        }
        alphaJob = coroutineScope.launch {
            overlayAlpha.animateTo(
                targetValue = restingAlpha,
                animationSpec = config.settleSpring(dampingRatio = 1f, stiffnessMultiplier = 0.9f),
            )
        }
    }

    private fun restingOverlayAlpha(): Float =
        when {
            isFocused -> if (isTvMode) SpringFeedbackDefaults.TvFocusOverlayAlpha else SpringFeedbackDefaults.FocusOverlayAlpha
            isHovered -> SpringFeedbackDefaults.HoverOverlayAlpha
            else -> 0f
        }

    private fun updateFocusAppearance() {
        updateRestingOverlay()
        if (isTvMode) {
            focusRingJob?.cancel()
            val targetRing = if (isFocused) 1f else 0f
            focusRingJob = coroutineScope.launch {
                if (!config.isActive) {
                    focusRingAlpha.snapTo(targetRing)
                } else {
                    focusRingAlpha.animateTo(
                        targetValue = targetRing,
                        animationSpec = tween(durationMillis = if (isFocused) 120 else 90),
                    )
                }
            }
            if (!isPressed) {
                scaleJob?.cancel()
                val targetScale = restingScale()
                scaleJob = coroutineScope.launch {
                    if (!config.isActive) {
                        scaleAnim.snapTo(targetScale)
                    } else {
                        scaleAnim.animateTo(
                            targetValue = targetScale,
                            animationSpec = config.settleSpring(dampingRatio = 0.78f, stiffnessMultiplier = 1.1f),
                        )
                    }
                }
            }
        }
    }

    private fun updateRestingOverlay() {
        if (isPressed) return
        alphaJob?.cancel()
        val target = restingOverlayAlpha()
        alphaJob = coroutineScope.launch {
            if (!config.isActive) {
                overlayAlpha.snapTo(target)
            } else {
                overlayAlpha.animateTo(
                    targetValue = target,
                    animationSpec = config.settleSpring(dampingRatio = 1f),
                )
            }
        }
    }

    override fun ContentDrawScope.draw() {
        targetPressedScale = SpringFeedbackDefaults.adaptivePressScale(
            widthPx = size.width,
            heightPx = size.height,
            density = density,
        )
        val currentScale = scaleAnim.value
        val currentAlpha = overlayAlpha.value
        val ringAlpha = focusRingAlpha.value

        if (currentScale != 1f) {
            scale(scale = currentScale, pivot = center) {
                this@draw.drawContent()
                drawPressOverlay(currentAlpha)
                if (isTvMode && ringAlpha > 0.01f) {
                    drawTvFocusRing(ringAlpha)
                }
            }
        } else {
            drawContent()
            drawPressOverlay(currentAlpha)
            if (isTvMode && ringAlpha > 0.01f) {
                drawTvFocusRing(ringAlpha)
            }
        }
    }

    private fun DrawScope.drawTvFocusRing(alpha: Float) {
        val strokePx = 2.5.dp.toPx()
        val inset = strokePx / 2f
        val radiusPx = min(16.dp.toPx(), min(size.width, size.height) * 0.28f)
        val corner = CornerRadius(radiusPx, radiusPx)
        drawRoundRect(
            color = focusBorderColor.copy(alpha = alpha),
            topLeft = Offset(inset, inset),
            size = Size(
                width = (size.width - strokePx).coerceAtLeast(0f),
                height = (size.height - strokePx).coerceAtLeast(0f),
            ),
            cornerRadius = corner,
            style = Stroke(width = strokePx),
        )
    }

    private fun DrawScope.drawPressOverlay(alpha: Float) {
        if (alpha <= 0.002f) return
        val origin = if (pressPosition != Offset.Unspecified) pressPosition else center
        val radius = max(size.width, size.height).coerceAtLeast(1f) * 0.85f
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    overlayColor.copy(alpha = alpha),
                    overlayColor.copy(alpha = alpha * 0.55f),
                ),
                center = origin,
                radius = radius,
            ),
        )
    }
}

/**
 * Outer GPU-layer spring press feedback modifier backed by [ModifierNodeElement].
 * Use this on custom surfaces (cards, glass buttons, nav pills, chips, list cards)
 * before `.clip(...)`/`.background(...)` so the entire surface, border, and content
 * compress and spring back as one unit. Pass `indication = null` to the paired
 * `.clickable(interactionSource = ...)` to avoid double-scaling.
 *
 * When [pressedScale] is `Float.NaN`, an adaptive scale is chosen from the element size.
 */
fun Modifier.springPressFeedback(
    interactionSource: InteractionSource,
    enabled: Boolean = true,
    pressedScale: Float = Float.NaN,
    baseScale: Float = 1f,
    dampingRatio: Float = Float.NaN,
    stiffnessMultiplier: Float = 1f,
): Modifier =
    this then SpringPressFeedbackElement(
        interactionSource = interactionSource,
        enabled = enabled,
        pressedScale = pressedScale,
        baseScale = baseScale,
        dampingRatio = dampingRatio,
        stiffnessMultiplier = stiffnessMultiplier,
    )

private data class SpringPressFeedbackElement(
    val interactionSource: InteractionSource,
    val enabled: Boolean,
    val pressedScale: Float,
    val baseScale: Float,
    val dampingRatio: Float,
    val stiffnessMultiplier: Float,
) : ModifierNodeElement<SpringPressFeedbackNode>() {
    override fun create(): SpringPressFeedbackNode =
        SpringPressFeedbackNode(
            interactionSource = interactionSource,
            enabled = enabled,
            pressedScale = pressedScale,
            baseScale = baseScale,
            dampingRatio = dampingRatio,
            stiffnessMultiplier = stiffnessMultiplier,
        )

    override fun update(node: SpringPressFeedbackNode) {
        node.updateParams(
            newInteractionSource = interactionSource,
            newEnabled = enabled,
            newPressedScale = pressedScale,
            newBaseScale = baseScale,
            newDampingRatio = dampingRatio,
            newStiffnessMultiplier = stiffnessMultiplier,
        )
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "springPressFeedback"
        properties["enabled"] = enabled
        properties["pressedScale"] = pressedScale
        properties["baseScale"] = baseScale
        properties["dampingRatio"] = dampingRatio
        properties["stiffnessMultiplier"] = stiffnessMultiplier
    }
}

private class SpringPressFeedbackNode(
    private var interactionSource: InteractionSource,
    private var enabled: Boolean,
    private var pressedScale: Float,
    private var baseScale: Float,
    private var dampingRatio: Float,
    private var stiffnessMultiplier: Float,
) : Modifier.Node(),
    LayoutModifierNode,
    CompositionLocalConsumerModifierNode {
    private val scaleAnim = Animatable(baseScale)
    private var lastWidthPx: Float = 0f
    private var lastHeightPx: Float = 0f
    private var isPressed = false
    private var collectJob: Job? = null
    private var scaleJob: Job? = null

    override fun onAttach() {
        startCollecting()
    }

    fun updateParams(
        newInteractionSource: InteractionSource,
        newEnabled: Boolean,
        newPressedScale: Float,
        newBaseScale: Float,
        newDampingRatio: Float,
        newStiffnessMultiplier: Float,
    ) {
        val sourceChanged = interactionSource !== newInteractionSource
        val baseScaleChanged = baseScale != newBaseScale
        interactionSource = newInteractionSource
        enabled = newEnabled
        pressedScale = newPressedScale
        baseScale = newBaseScale
        dampingRatio = newDampingRatio
        stiffnessMultiplier = newStiffnessMultiplier

        if (sourceChanged && isAttached) {
            collectJob?.cancel()
            isPressed = false
            startCollecting()
        }
        if (isAttached && !isPressed && baseScaleChanged) {
            animateToBase()
        }
    }

    private fun startCollecting() {
        collectJob?.cancel()
        collectJob = coroutineScope.launch {
            interactionSource.interactions.collect { interaction ->
                if (!enabled) return@collect
                when (interaction) {
                    is PressInteraction.Press -> {
                        isPressed = true
                        animatePress()
                    }
                    is PressInteraction.Release -> {
                        isPressed = false
                        animateRelease(pulseIfQuick = true)
                    }
                    is PressInteraction.Cancel -> {
                        isPressed = false
                        animateRelease(pulseIfQuick = false)
                    }
                }
            }
        }
    }

    private fun resolveConfig(): SpringFeedbackConfig =
        if (isAttached) currentValueOf(LocalSpringFeedbackConfig) else SpringFeedbackConfig()

    private fun resolveDamping(config: SpringFeedbackConfig): Float =
        if (dampingRatio.isNaN()) config.dampingRatio else dampingRatio

    private fun resolvePressedScale(): Float {
        if (!pressedScale.isNaN()) return pressedScale
        val d = if (isAttached) currentValueOf(androidx.compose.ui.platform.LocalDensity).density else 1f
        return if (lastWidthPx > 0f && lastHeightPx > 0f) {
            SpringFeedbackDefaults.adaptivePressScale(lastWidthPx, lastHeightPx, d) * baseScale
        } else {
            SpringFeedbackDefaults.DefaultPressScale * baseScale
        }
    }

    private fun animatePress() {
        val config = resolveConfig()
        scaleJob?.cancel()
        if (!config.isActive) {
            scaleJob = coroutineScope.launch { scaleAnim.snapTo(baseScale) }
            return
        }
        val target = resolvePressedScale()
        val damping = resolveDamping(config)
        scaleJob = coroutineScope.launch {
            scaleAnim.animateTo(
                targetValue = target,
                animationSpec = config.pressSpring(
                    dampingRatio = damping,
                    stiffnessMultiplier = stiffnessMultiplier,
                ),
            )
        }
    }

    private fun animateRelease(pulseIfQuick: Boolean) {
        val config = resolveConfig()
        scaleJob?.cancel()
        if (!config.isActive) {
            scaleJob = coroutineScope.launch { scaleAnim.snapTo(baseScale) }
            return
        }
        val targetDown = resolvePressedScale()
        val damping = resolveDamping(config)
        scaleJob = coroutineScope.launch {
            if (pulseIfQuick && SpringFeedbackDefaults.shouldPulseOnRelease(scaleAnim.value / baseScale.coerceAtLeast(0.01f), targetDown / baseScale.coerceAtLeast(0.01f))) {
                scaleAnim.animateTo(
                    targetValue = targetDown,
                    animationSpec = config.pressSpring(
                        dampingRatio = 1f,
                        stiffnessMultiplier = stiffnessMultiplier * 1.8f,
                    ),
                )
            }
            scaleAnim.animateTo(
                targetValue = baseScale,
                animationSpec = config.pressSpring(
                    dampingRatio = damping,
                    stiffnessMultiplier = stiffnessMultiplier,
                ),
            )
        }
    }

    private fun animateToBase() {
        val config = resolveConfig()
        scaleJob?.cancel()
        if (!config.isActive) {
            scaleJob = coroutineScope.launch { scaleAnim.snapTo(baseScale) }
            return
        }
        val damping = resolveDamping(config)
        scaleJob = coroutineScope.launch {
            scaleAnim.animateTo(
                targetValue = baseScale,
                animationSpec = config.pressSpring(
                    dampingRatio = damping,
                    stiffnessMultiplier = stiffnessMultiplier,
                ),
            )
        }
    }

    override fun MeasureScope.measure(
        measurable: Measurable,
        constraints: Constraints,
    ): MeasureResult {
        val placeable = measurable.measure(constraints)
        lastWidthPx = placeable.width.toFloat()
        lastHeightPx = placeable.height.toFloat()
        return layout(placeable.width, placeable.height) {
            placeable.placeWithLayer(0, 0) {
                val s = scaleAnim.value
                scaleX = s
                scaleY = s
            }
        }
    }
}
