/*
 * ArchiveTune (2026)
 * © Rukamori — github.com/rukamori
 * GPL-3.0 License | Contributors: see git history
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package dev.vxs.frostsoulx.ui.screens.settings

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.snap
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import dev.vxs.frostsoulx.LocalAnimationsDisabled
import dev.vxs.frostsoulx.ui.theme.LocalSpringFeedbackConfig

object SettingsDimensions {
    val GroupCardCornerRadius = 18.dp
    val BannerCardCornerRadius = 18.dp

    private val isTv = dev.vxs.frostsoulx.BuildConfig.DEVICE == "tv"

    val ScreenHorizontalPadding = if (isTv) 36.dp else 16.dp
    val ScreenBottomPadding = if (isTv) 48.dp else 32.dp
    val SectionSpacing = if (isTv) 26.dp else 22.dp
    val SegmentedGroupHorizontalPadding = if (isTv) 36.dp else 16.dp
    val SegmentedItemGap = if (isTv) 4.dp else 2.dp
    val RowVerticalPadding = if (isTv) 16.dp else 12.dp
    val RowHorizontalPadding = if (isTv) 22.dp else 16.dp

    val RowIconSize = if (isTv) 42.dp else 36.dp
    val RowIconInnerSize = if (isTv) 22.dp else 19.dp
    val BannerIconSize = if (isTv) 50.dp else 44.dp
    val BannerIconInnerSize = if (isTv) 26.dp else 22.dp
    val ChevronSize = if (isTv) 22.dp else 18.dp

    val ProfileCardAvatarSize = if (isTv) 68.dp else 56.dp
    val ProfileCardAvatarIconSize = if (isTv) 34.dp else 28.dp

    val DividerThickness = 0.5.dp
    val DividerStartIndent = if (isTv) 76.dp else 60.dp

    val SectionHeaderBottomPadding = if (isTv) 10.dp else 8.dp
    val SectionHeaderHorizontalPadding = if (isTv) 40.dp else 20.dp
}

object SettingsAnimations {
    val PressScale = 0.97f

    @Composable
    fun <T> pressSpring(): FiniteAnimationSpec<T> {
        val springConfig = LocalSpringFeedbackConfig.current
        return if (LocalAnimationsDisabled.current || !springConfig.isActive) {
            snap()
        } else {
            springConfig.pressSpring()
        }
    }
}
