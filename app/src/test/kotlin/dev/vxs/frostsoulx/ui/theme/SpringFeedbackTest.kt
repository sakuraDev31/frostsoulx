package dev.vxs.frostsoulx.ui.theme

import androidx.compose.animation.core.SnapSpec
import androidx.compose.animation.core.SpringSpec
import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SpringFeedbackTest {
    @Test
    fun clampStiffnessRespectsBounds() {
        assertEquals(SpringFeedbackDefaults.MinStiffness, SpringFeedbackDefaults.clampStiffness(0f), 0.001f)
        assertEquals(SpringFeedbackDefaults.MinStiffness, SpringFeedbackDefaults.clampStiffness(-50f), 0.001f)
        assertEquals(SpringFeedbackDefaults.MaxStiffness, SpringFeedbackDefaults.clampStiffness(5000f), 0.001f)
        assertEquals(650f, SpringFeedbackDefaults.clampStiffness(650f), 0.001f)
    }

    @Test
    fun stiffnessLabelsMapAcrossAllRanges() {
        assertEquals("Soft", SpringFeedbackDefaults.stiffnessLabel(150f))
        assertEquals("Balanced", SpringFeedbackDefaults.stiffnessLabel(550f))
        assertEquals("Snappy", SpringFeedbackDefaults.stiffnessLabel(1000f))
        assertEquals("Crisp", SpringFeedbackDefaults.stiffnessLabel(1800f))
    }

    @Test
    fun adaptivePressScaleScalesWithElementSize() {
        val density = 2f
        assertEquals(
            SpringFeedbackDefaults.IconPressScale,
            SpringFeedbackDefaults.adaptivePressScale(widthPx = 96f, heightPx = 96f, density = density),
            0.001f,
        )
        assertEquals(
            SpringFeedbackDefaults.DefaultPressScale,
            SpringFeedbackDefaults.adaptivePressScale(widthPx = 280f, heightPx = 240f, density = density),
            0.001f,
        )
        assertEquals(
            SpringFeedbackDefaults.SubtlePressScale,
            SpringFeedbackDefaults.adaptivePressScale(widthPx = 720f, heightPx = 140f, density = density),
            0.001f,
        )
        assertEquals(
            0.995f,
            SpringFeedbackDefaults.adaptivePressScale(widthPx = 800f, heightPx = 1400f, density = density),
            0.001f,
        )
        assertEquals(
            SpringFeedbackDefaults.DefaultPressScale,
            SpringFeedbackDefaults.adaptivePressScale(widthPx = 100f, heightPx = 100f, density = 0f),
            0.001f,
        )
    }

    @Test
    fun shouldPulseOnReleaseDetectsQuickTapVsHeldPress() {
        assertTrue(SpringFeedbackDefaults.shouldPulseOnRelease(currentScale = 0.995f, targetScale = 0.96f))
        assertTrue(SpringFeedbackDefaults.shouldPulseOnRelease(currentScale = 0.99f, targetScale = 0.92f))
        assertFalse(SpringFeedbackDefaults.shouldPulseOnRelease(currentScale = 0.965f, targetScale = 0.96f))
        assertFalse(SpringFeedbackDefaults.shouldPulseOnRelease(currentScale = 0.92f, targetScale = 0.92f))
        assertFalse(SpringFeedbackDefaults.shouldPulseOnRelease(currentScale = 1.0f, targetScale = 1.0f))
    }

    @Test
    fun configReturnsSnapWhenDisabledOrAppAnimationsOff() {
        val disabledByToggle = SpringFeedbackConfig(enabled = false, stiffness = 900f)
        assertFalse(disabledByToggle.isActive)
        assertTrue(disabledByToggle.pressSpring<Float>() is SnapSpec)

        val disabledByApp = SpringFeedbackConfig(enabled = true, stiffness = 900f, disabledByApp = true)
        assertFalse(disabledByApp.isActive)
        assertTrue(disabledByApp.pressSpring<Float>() is SnapSpec)
    }

    @Test
    fun configReturnsSpringSpecWithConfiguredStiffness() {
        val config = SpringFeedbackConfig(enabled = true, stiffness = 1200f, dampingRatio = 0.65f)
        assertTrue(config.isActive)

        val spec = config.pressSpring<Float>() as SpringSpec<Float>
        assertEquals(1200f, spec.stiffness, 0.001f)
        assertEquals(0.65f, spec.dampingRatio, 0.001f)

        val multiplied = config.pressSpring<Float>(stiffnessMultiplier = 1.5f) as SpringSpec<Float>
        assertEquals(1800f, multiplied.stiffness, 0.001f)
    }

    @Test
    fun indicationFactoryImplementsValueEquality() {
        val configA = SpringFeedbackConfig(enabled = true, stiffness = 550f)
        val configB = SpringFeedbackConfig(enabled = true, stiffness = 550f)
        val configC = SpringFeedbackConfig(enabled = true, stiffness = 1000f)

        val indA = SpringFeedbackIndication(configA, Color.White)
        val indB = SpringFeedbackIndication(configB, Color.White)
        val indC = SpringFeedbackIndication(configC, Color.White)
        val indD = SpringFeedbackIndication(configA, Color.Black)

        assertEquals(indA, indB)
        assertEquals(indA.hashCode(), indB.hashCode())
        assertNotEquals(indA, indC)
        assertNotEquals(indA, indD)
    }
}
