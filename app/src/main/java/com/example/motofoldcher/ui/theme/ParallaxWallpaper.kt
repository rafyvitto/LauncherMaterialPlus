package com.rafyvitto.MotoFoldcher.ui.theme

import android.annotation.SuppressLint
import android.app.WallpaperManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.max
import kotlin.math.roundToInt

/** Where the scrolling wallpaper image comes from (shown in settings). */
enum class ParallaxWallpaperSource { NONE, SYSTEM, PICKED_IMAGE, LIVE_WALLPAPER }

/**
 * Scrolling wallpaper drawn by the launcher itself.
 *
 * Modern wallpaper pickers crop the system wallpaper to exactly the screen, so
 * `WallpaperManager.setWallpaperOffsets` has nothing to scroll. Instead the launcher draws the
 * wallpaper image slightly wider than the screen and slides it with the Home pager, like Launcher3
 * did with wide wallpapers. Live wallpapers are left to the system.
 */
object ParallaxWallpaperMath {
    /** Extra width beyond the screen that the wallpaper travels across all Home pages. */
    const val PARALLAX_EXTRA = 0.25f

    /** Size of the wallpaper drawn to cover [rootW]x[rootH] plus the parallax slack. */
    fun drawSize(bitmapW: Int, bitmapH: Int, rootW: Int, rootH: Int): IntSize {
        if (bitmapW <= 0 || bitmapH <= 0 || rootW <= 0 || rootH <= 0) return IntSize(rootW, rootH)
        val minW = rootW * (1f + PARALLAX_EXTRA)
        val scale = max(minW / bitmapW, rootH.toFloat() / bitmapH)
        return IntSize((bitmapW * scale).roundToInt(), (bitmapH * scale).roundToInt())
    }

    /** Size of a fixed (non-scrolling) wallpaper covering [rootW]x[rootH], centre-cropped like Android does. */
    fun coverSize(bitmapW: Int, bitmapH: Int, rootW: Int, rootH: Int): IntSize {
        if (bitmapW <= 0 || bitmapH <= 0 || rootW <= 0 || rootH <= 0) return IntSize(rootW, rootH)
        val scale = max(rootW.toFloat() / bitmapW, rootH.toFloat() / bitmapH)
        return IntSize((bitmapW * scale).roundToInt(), (bitmapH * scale).roundToInt())
    }

    /** Top-left of the drawn wallpaper for scroll position [x] (0 = first page, 1 = last page). */
    fun offset(drawSize: IntSize, rootW: Int, rootH: Int, x: Float): IntOffset {
        val travel = (drawSize.width - rootW).coerceAtLeast(0)
        val dx = -(travel * x.coerceIn(0f, 1f)).roundToInt()
        val dy = -((drawSize.height - rootH).coerceAtLeast(0) / 2)
        return IntOffset(dx, dy)
    }
}

object ParallaxWallpaper {
    /** Last resolved source, so settings can explain when Android blocks wallpaper access. */
    val sourceFlow = MutableStateFlow(ParallaxWallpaperSource.NONE)

    private const val PICKED_CACHE = "frosted_wallpaper_cache.jpg"

    @SuppressLint("MissingPermission")
    internal fun load(context: Context, targetHeightPx: Int): Pair<Bitmap?, ParallaxWallpaperSource> {
        val wm = runCatching { WallpaperManager.getInstance(context) }.getOrNull()
            ?: return null to ParallaxWallpaperSource.NONE
        if (wm.wallpaperInfo != null) return null to ParallaxWallpaperSource.LIVE_WALLPAPER

        // 1) The real system wallpaper, when Android lets us read it.
        val drawable = runCatching { wm.drawable }.getOrNull()
        if (drawable != null) {
            val bmp = when (drawable) {
                is BitmapDrawable -> drawable.bitmap
                else -> runCatching {
                    val w = drawable.intrinsicWidth.coerceIn(64, 2160)
                    val h = drawable.intrinsicHeight.coerceIn(64, 3200)
                    Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888).also {
                        drawable.setBounds(0, 0, w, h)
                        drawable.draw(Canvas(it))
                    }
                }.getOrNull()
            }
            if (bmp != null && bmp.width > 4 && bmp.height > 4) {
                return downscale(bmp, targetHeightPx) to ParallaxWallpaperSource.SYSTEM
            }
        }

        // 2) The wallpaper image the user picked (Theme -> Frosted wallpaper source).
        val file = File(context.filesDir, PICKED_CACHE)
        if (file.exists() && file.length() > 1024L) {
            val bmp = runCatching {
                val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeFile(file.absolutePath, opts)
                val sample = (opts.outHeight / targetHeightPx.coerceAtLeast(1)).coerceAtLeast(1)
                BitmapFactory.decodeFile(file.absolutePath, BitmapFactory.Options().apply { inSampleSize = sample })
            }.getOrNull()
            if (bmp != null) return bmp to ParallaxWallpaperSource.PICKED_IMAGE
        }
        return null to ParallaxWallpaperSource.NONE
    }

    private fun downscale(src: Bitmap, targetHeightPx: Int): Bitmap {
        val target = targetHeightPx.coerceAtLeast(480)
        if (src.height <= target * 1.2f) return src
        val scale = target.toFloat() / src.height
        return Bitmap.createScaledBitmap(src, (src.width * scale).roundToInt().coerceAtLeast(1), target, true)
    }
}

/**
 * Loads the scrolling-wallpaper image off-thread (and reloads on wallpaper changes). Null when the
 * option is off or Android blocks access - the system wallpaper shows instead.
 */
@Composable
fun rememberParallaxWallpaperImage(enabled: Boolean, rootHeightPx: Int): ImageBitmap? {
    val context = LocalContext.current
    var image by remember { mutableStateOf<ImageBitmap?>(null) }
    var wallpaperVersion by remember { mutableIntStateOf(0) }
    val pickedVersion by WallpaperFrostCache.versionFlow.collectAsState()

    DisposableEffect(context, enabled) {
        if (!enabled) return@DisposableEffect onDispose {}
        val wm = runCatching { WallpaperManager.getInstance(context) }.getOrNull()
        val listener = WallpaperManager.OnColorsChangedListener { _, which ->
            if ((which and WallpaperManager.FLAG_SYSTEM) != 0) wallpaperVersion++
        }
        runCatching { wm?.addOnColorsChangedListener(listener, Handler(Looper.getMainLooper())) }
        onDispose { runCatching { wm?.removeOnColorsChangedListener(listener) } }
    }

    LaunchedEffect(enabled, wallpaperVersion, pickedVersion, rootHeightPx) {
        if (!enabled || rootHeightPx <= 32) {
            image = null
            if (!enabled) ParallaxWallpaper.sourceFlow.value = ParallaxWallpaperSource.NONE
            return@LaunchedEffect
        }
        val (bmp, source) = withContext(Dispatchers.IO) { ParallaxWallpaper.load(context, rootHeightPx) }
        ParallaxWallpaper.sourceFlow.value = source
        image = bmp?.asImageBitmap()
    }

    return if (enabled) image else null
}

/**
 * Draws the launcher's own copy of the wallpaper behind the content: sliding with the Home pages when
 * [scrolls], otherwise fixed and centre-cropped like the system wallpaper. No-op when [image] is null.
 */
fun Modifier.homeWallpaper(image: ImageBitmap?, scrolls: Boolean, scrollX: () -> Float): Modifier = when {
    image == null -> this
    scrolls -> parallaxWallpaper(image, scrollX)
    else -> drawBehind {
        val rootW = size.width.roundToInt()
        val rootH = size.height.roundToInt()
        val drawSize = ParallaxWallpaperMath.coverSize(image.width, image.height, rootW, rootH)
        drawImage(
            image = image,
            dstOffset = IntOffset((rootW - drawSize.width) / 2, (rootH - drawSize.height) / 2),
            dstSize = drawSize,
            filterQuality = FilterQuality.Medium,
        )
    }
}

/**
 * Draws [image] behind the content, slid by [scrollX] (read only in the draw phase, so page swipes
 * never recompose). No-op when [image] is null.
 */
fun Modifier.parallaxWallpaper(image: ImageBitmap?, scrollX: () -> Float): Modifier =
    if (image == null) {
        this
    } else {
        drawBehind {
            val rootW = size.width.roundToInt()
            val rootH = size.height.roundToInt()
            val drawSize = ParallaxWallpaperMath.drawSize(image.width, image.height, rootW, rootH)
            drawImage(
                image = image,
                dstOffset = ParallaxWallpaperMath.offset(drawSize, rootW, rootH, scrollX()),
                dstSize = drawSize,
                filterQuality = FilterQuality.Medium,
            )
        }
    }
