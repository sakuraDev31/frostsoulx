/*
 * ArchiveTune (2026)
 * © Rukamori — github.com/rukamori
 * GPL-3.0 License | Contributors: see git history
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package dev.vxs.frostsoulx.ui.component

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.dp
import dev.vxs.frostsoulx.BuildConfig

internal val IsTvBuild: Boolean = BuildConfig.DEVICE == "tv"
internal val TvOverscanHorizontalPadding = 36.dp

/**
 * In-memory scroll position cache for horizontal TV shelves so D-pad navigation
 * remembers each row's exact position even after scrolling vertically off-screen
 * or returning from a detail page.
 */
private object TvShelfScrollMemory {
    private val positions = mutableMapOf<String, Pair<Int, Int>>()

    fun get(key: String): Pair<Int, Int> = positions[key] ?: (0 to 0)

    fun save(key: String, index: Int, offset: Int) {
        positions[key] = index to offset
    }
}

@Composable
fun rememberRememberedRowState(key: String): LazyListState {
    val (initialIndex, initialOffset) = remember(key) { TvShelfScrollMemory.get(key) }
    val state = remember(key) {
        LazyListState(
            firstVisibleItemIndex = initialIndex,
            firstVisibleItemScrollOffset = initialOffset,
        )
    }
    DisposableEffect(key, state) {
        onDispose {
            TvShelfScrollMemory.save(
                key = key,
                index = state.firstVisibleItemIndex,
                offset = state.firstVisibleItemScrollOffset,
            )
        }
    }
    return state
}
