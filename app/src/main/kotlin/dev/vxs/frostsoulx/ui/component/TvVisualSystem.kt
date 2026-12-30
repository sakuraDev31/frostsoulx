/*
 * ArchiveTune (2026)
 * © Rukamori — github.com/rukamori
 * GPL-3.0 License | Contributors: see git history
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package dev.vxs.frostsoulx.ui.component

import android.graphics.Bitmap
import android.os.Build
import android.util.LruCache
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.imageLoader
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import coil3.request.allowHardware
import coil3.toBitmap
import dev.vxs.frostsoulx.ui.player.frostsoul.rememberFrostSoulPalette
import dev.vxs.frostsoulx.utils.ImageBlurUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Shared cinematic Smart TV design tokens (16dp corners, translucent dark panels, few borders). */
object TvStyleTokens {
    val PanelShape = RoundedCornerShape(16.dp)
    val PanelColor = Color(0x99101219)
    val PanelColorStrong = Color(0xCC0D0F15)
    val SubtleHairline = Color.White.copy(alpha = 0.08f)
    val BaseDark = Color(0xFF07080C)
    const val BackdropDecodePx = 64
    const val BackdropBlurRadius = 10f
    val NowPlayingBlurRadius: Dp = 60.dp
    /** Set to true if live RenderEffect blur stutters on target Android 12+ TV hardware. */
    const val ForceCachedBackdropBlur = false
    const val FocusScale = 1.08f
}

/** Focused item metadata shown in the Home Hero area and driving the full-screen TV backdrop. */
@Immutable
data class TvHeroItem(
    val title: String,
    val subtitle: String = "",
    val artworkUrl: String? = null,
    val badge: String? = null,
    val onPrimaryAction: (() -> Unit)? = null,
)

/** Global holder for the currently focused TV item's artwork URL so the shell backdrop follows focus. */
val LocalTvFocusedArtworkUrl = staticCompositionLocalOf<MutableState<String?>?> { null }

/**
 * In-memory LRU cache of pre-blurred ~64px artwork bitmaps for smooth, zero-jank
 * full-screen backdrops across Android TV API 28 and API 34 without live blur or Haze.
 */
private object TvArtworkBackdropCache {
    private val cache = object : LruCache<String, Bitmap>(28) {}

    fun get(url: String): Bitmap? = synchronized(cache) { cache.get(url) }

    fun put(url: String, bitmap: Bitmap) {
        synchronized(cache) { cache.put(url, bitmap) }
    }
}

/**
 * Decodes [artworkUrl] at ~64px off the main thread, blurs once with [ImageBlurUtils],
 * and caches the resulting bitmap per artwork URL.
 */
@Composable
fun rememberTvBlurredArtwork(
    artworkUrl: String?,
    blurRadius: Float = TvStyleTokens.BackdropBlurRadius,
): Bitmap? {
    val context = LocalContext.current
    val normalized = artworkUrl?.takeIf { it.isNotBlank() }
    val bitmap by produceState<Bitmap?>(
        initialValue = normalized?.let { TvArtworkBackdropCache.get(it) },
        key1 = normalized,
        key2 = blurRadius,
    ) {
        if (normalized == null) {
            value = null
            return@produceState
        }
        TvArtworkBackdropCache.get(normalized)?.let { cached ->
            value = cached
            return@produceState
        }
        val blurred = withContext(Dispatchers.IO) {
            runCatching {
                val request =
                    ImageRequest
                        .Builder(context)
                        .data(normalized)
                        .size(TvStyleTokens.BackdropDecodePx)
                        .allowHardware(false)
                        .memoryCachePolicy(CachePolicy.ENABLED)
                        .diskCachePolicy(CachePolicy.ENABLED)
                        .build()
                val result = context.imageLoader.execute(request)
                if (result is SuccessResult) {
                    val raw = result.image.toBitmap()
                    val safeCopy =
                        if (raw.config == Bitmap.Config.ARGB_8888) {
                            raw
                        } else {
                            raw.copy(Bitmap.Config.ARGB_8888, false) ?: raw
                        }
                    ImageBlurUtils.blur(safeCopy, blurRadius)
                } else {
                    null
                }
            }.getOrNull()
        }
        if (blurred != null) {
            TvArtworkBackdropCache.put(normalized, blurred)
        }
        value = blurred
    }
    return bitmap
}

/**
 * Full-screen cinematic blurred artwork backdrop for Smart TV.
 * Crossfades smoothly on track or focus change with a dark gradient scrim for crisp contrast.
 *
 * When [useRealtimeBlurOnApi31] is true and running on API 31+ (unless
 * [TvStyleTokens.ForceCachedBackdropBlur] is enabled), only the static artwork image layer uses
 * [Modifier.blur] with [realtimeBlurRadius] — never text, lists, animations, or panels on top.
 * On API < 31 (or when cached mode is active), decodes a ~64px copy once with [ImageBlurUtils]
 * off the main thread and caches it in memory.
 */
@Composable
fun TvBlurredBackdrop(
    artworkUrl: String?,
    modifier: Modifier = Modifier,
    darkScrimAlpha: Float = 0.62f,
    baseColor: Color = TvStyleTokens.BaseDark,
    blurRadius: Float = TvStyleTokens.BackdropBlurRadius,
    useRealtimeBlurOnApi31: Boolean = false,
    realtimeBlurRadius: Dp = TvStyleTokens.NowPlayingBlurRadius,
) {
    val normalizedUrl = artworkUrl?.takeIf { it.isNotBlank() }
    val useLiveBlur =
        useRealtimeBlurOnApi31 &&
            !TvStyleTokens.ForceCachedBackdropBlur &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    Box(modifier = modifier.fillMaxSize().background(baseColor)) {
        if (useLiveBlur) {
            Crossfade(
                targetState = normalizedUrl,
                animationSpec = tween(durationMillis = 480),
                label = "tv_live_blurred_backdrop",
                modifier = Modifier.fillMaxSize(),
            ) { url ->
                if (url != null) {
                    AsyncImage(
                        model = url,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier =
                            Modifier
                                .fillMaxSize()
                                .blur(realtimeBlurRadius, BlurredEdgeTreatment.Rectangle),
                    )
                } else {
                    Box(modifier = Modifier.fillMaxSize().background(baseColor))
                }
            }
        } else {
            val blurredBitmap = rememberTvBlurredArtwork(artworkUrl = normalizedUrl, blurRadius = blurRadius)
            val imageKey = normalizedUrl to (blurredBitmap != null)
            Crossfade(
                targetState = imageKey to blurredBitmap,
                animationSpec = tween(durationMillis = 480),
                label = "tv_blurred_backdrop",
                modifier = Modifier.fillMaxSize(),
            ) { (_, bmp) ->
                if (bmp != null) {
                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Box(modifier = Modifier.fillMaxSize().background(baseColor))
                }
            }
        }
        // Rich dark gradient scrim keeps foreground typography and focused artwork legible.
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0f to Color.Black.copy(alpha = (darkScrimAlpha * 0.80f).coerceIn(0f, 1f)),
                            0.45f to Color.Black.copy(alpha = darkScrimAlpha.coerceIn(0f, 1f)),
                            1f to Color.Black.copy(alpha = (darkScrimAlpha + 0.24f).coerceIn(0f, 1f)),
                        ),
                    ),
        )
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            0f to Color.Black.copy(alpha = 0.44f),
                            0.55f to Color.Transparent,
                            1f to Color.Black.copy(alpha = 0.22f),
                        ),
                    ),
        )
    }
}

/**
 * Extracts a single artwork-derived accent color with guaranteed readable contrast
 * on dark TV surfaces, smoothly animated across track or focus changes.
 */
@Composable
fun rememberTvAccentColor(
    artworkUrl: String?,
    fallback: Color = Color(0xFF9EC5FF),
): Color {
    val palette = rememberFrostSoulPalette(artworkUrl)
    val target = remember(palette, artworkUrl, fallback) {
        if (artworkUrl.isNullOrBlank()) {
            fallback
        } else {
            val raw = palette.artworkPrimary
            // Lift dark pigments so text, sliders, and active lyrics always stay legible on TV.
            val lum = raw.luminance()
            when {
                lum < 0.16f -> lerp(raw, Color.White, 0.52f)
                lum < 0.34f -> lerp(raw, Color.White, 0.30f)
                lum > 0.85f -> lerp(raw, fallback, 0.25f)
                else -> raw
            }
        }
    }
    val animated by animateColorAsState(
        targetValue = target,
        animationSpec = tween(durationMillis = 420),
        label = "tv_accent_color",
    )
    return animated
}
