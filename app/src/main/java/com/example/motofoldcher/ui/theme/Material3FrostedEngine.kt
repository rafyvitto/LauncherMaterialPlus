package com.rafyvitto.MotoFoldcher.ui.theme

import android.annotation.SuppressLint
import android.app.Activity
import android.app.WallpaperManager
import android.content.Context
import android.content.ContextWrapper
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.graphics.drawable.BitmapDrawable
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.view.WindowManager
import androidx.annotation.RequiresApi
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.positionOnScreen
import androidx.compose.ui.node.CompositionLocalConsumerModifierNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.GlobalPositionAwareModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.currentValueOf
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.ExperimentalHazeApi
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazePerformanceMode
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.HazeColorEffect
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.glass.GlassAccessibilitySettings
import dev.chrisbanes.haze.glass.GlassOptics
import dev.chrisbanes.haze.glass.GlassStyle
import dev.chrisbanes.haze.glass.OpticalSizeValue
import dev.chrisbanes.haze.glass.SurfaceProfile
import dev.chrisbanes.haze.glass.hazeGlass
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.function.Consumer
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Tracks whether in-app translucent glass/frosted rendering (Haze 2 + AGSL optics) is active.
 * Driven strictly by the user's in-app `Reduce transparency` accessibility toggle so OEM cross-window
 * blur flags (e.g. Samsung One UI `isCrossWindowBlurEnabled == false`) NEVER kill Liquid Glass or
 * Material 3 Frosted on the Dock, Google Search Bar, App Drawer, or Popup Menus.
 */
val LocalGlassAvailable = compositionLocalOf { true }

/**
 * Tracks whether Android 12+ platform cross-window blur (`FLAG_BLUR_BEHIND`) is currently permitted
 * by `WindowManager.isCrossWindowBlurEnabled` AND `!reduceTransparency`.
 */
val LocalSystemWindowBlurEnabled = compositionLocalOf { true }

/**
 * Haze 2 backdrop state sourced from the Home workspace (icons, folders, widgets).
 * Overlays floating ABOVE the Home workspace (App Drawer, Folder Popup, Home Options,
 * Widget Picker) read from this state without ever becoming part of its source subtree.
 */
val LocalHomeHazeState = compositionLocalOf<HazeState?> { null }

/**
 * Haze 2 backdrop state sourced from the scrolling App Drawer icon grid.
 * The transparent floating search bar reads from this state so scrolling app icons blur and
 * refract in real time underneath the pill.
 */
val LocalDrawerHazeState = compositionLocalOf<HazeState?> { null }

/** Origin of the live frosted wallpaper backdrop. */
enum class WallpaperFrostSource {
    /** Directly sampled from Android's `WallpaperManager` static wallpaper. */
    LIVE_SYSTEM,
    /** Loaded from the app's private cached wallpaper (synced via Photo Picker or backup restore). */
    CACHED_CUSTOM,
    /** Fallback luminous ambient bloom generated from zero-permission `WallpaperColors`. */
    COLORS_ONLY,
}

/**
 * Pre-blurred screen-aligned wallpaper snapshot + live `WallpaperColors` palette shared across
 * every Material 3 Frosted surface on screen for locked 120 FPS frosted glass backdrops.
 */
@Immutable
data class BlurredWallpaperSnapshot(
    val blurredBitmap: Bitmap?,
    val rootWidthPx: Int,
    val rootHeightPx: Int,
    val primaryColor: Color,
    val secondaryColor: Color,
    val tertiaryColor: Color,
    val sourceType: WallpaperFrostSource,
)

/**
 * Provides the pre-blurred live wallpaper snapshot so Dock, Google Search Bar, Home Folders,
 * Widget Card Backdrops, Popup Menus, and App Drawer blur the real wallpaper pixel-for-pixel
 * inside their rounded borders even on transparent `FLAG_SHOW_WALLPAPER` launcher windows.
 */
val LocalBlurredWallpaper = compositionLocalOf<BlurredWallpaperSnapshot?> { null }

/**
 * Live backdrop for Liquid Glass on Home: the wallpaper (drawn by the launcher) and the Home pages are
 * captured as layers, and the Dock, search bar, folders and widget frames bend whatever is behind them
 * in real time. Null when Liquid Glass isn't active or the wallpaper can't be drawn by the launcher.
 */
val LocalHomeBackdropHazeState = compositionLocalOf<HazeState?> { null }

/** Layer order for [LocalHomeBackdropHazeState]: glass inside a layer only bends the layers below it. */
const val HOME_BACKDROP_WALLPAPER_Z = 0f
const val HOME_BACKDROP_PAGES_Z = 1f

/** Pure deterministic calculations for Material 3 Frosted blur, fallbacks, and AOSP caps. */
object FrostedGlassMath {
    /** AOSP guidance from material-3-frosted: cap window blur-behind cleanly at 80 px. */
    const val MAX_WINDOW_BLUR_BEHIND_PX = 80
    const val MIN_HAZE_BLUR_DP = 14f
    const val MAX_HAZE_BLUR_DP = 44f
    const val WALLPAPER_SAMPLE_WIDTH_PX = 280

    /** Light blur for Liquid Glass over live Home content (shapes stay recognizable through the glass). */
    fun computeLiquidLiveBlurDp(blurStrength: Float): Float =
        2f + blurStrength.coerceIn(0f, 1f) * 8f

    /** How far Liquid Glass on Home pulls in content at its curved edge, in dp. */
    fun computeLiquidLiveDisplacementDp(refractionStrength: Float): Float =
        14f + refractionStrength.coerceIn(0f, 1f) * 18f

    /** Maps normalized `glassBlurStrength` (0f..1f) into a rich, creamy Haze blur radius in dp. */
    fun computeBlurRadiusDp(blurStrength: Float): Float {
        val clamped = blurStrength.coerceIn(0f, 1f)
        return MIN_HAZE_BLUR_DP + clamped * (MAX_HAZE_BLUR_DP - MIN_HAZE_BLUR_DP)
    }

    /**
     * Maps normalized `glassBlurStrength` (0f..1f) into a Gaussian blur radius on the downsampled
     * wallpaper buffer (~280px wide, so radius 18px ≈ 70px full-screen silky bloom).
     */
    fun computeWallpaperBlurRadiusPx(
        blurStrength: Float,
        sampleWidthPx: Int = WALLPAPER_SAMPLE_WIDTH_PX,
    ): Int {
        val clamped = blurStrength.coerceIn(0f, 1f)
        val scale = (sampleWidthPx.coerceAtLeast(64) / WALLPAPER_SAMPLE_WIDTH_PX.toFloat())
        val raw = ((8f + clamped * 20f) * scale).roundToInt()
        return raw.coerceIn(4, 42)
    }

    /**
     * Computes quantized cross-window wallpaper blur-behind radius (in 4px steps to avoid
     * thrashing `WindowManager.LayoutParams` every frame during interactive drawer drags).
     */
    fun computeWindowBlurBehindPx(
        progress: Float,
        blurStrength: Float,
        maxRadiusPx: Int = 56,
    ): Int {
        val p = progress.coerceIn(0f, 1f)
        if (p <= 0.02f) return 0
        val cappedMax = maxRadiusPx.coerceIn(0, MAX_WINDOW_BLUR_BEHIND_PX)
        val raw = (cappedMax * (0.45f + 0.55f * blurStrength.coerceIn(0f, 1f)) * p).roundToInt()
        val quantized = ((raw + 2) / 4) * 4
        return quantized.coerceIn(0, cappedMax)
    }

    /** True when platform cross-window wallpaper blur must fall back to off. */
    fun shouldUseOpaqueFallback(
        systemBlurEnabled: Boolean,
        reduceTransparency: Boolean,
    ): Boolean = !systemBlurEnabled || reduceTransparency

    /** True when in-app Liquid Glass / Material 3 Frosted shaders & Haze 2 effects should render. */
    fun shouldRenderInAppGlass(reduceTransparency: Boolean): Boolean = !reduceTransparency

    /**
     * Gently boosts chroma vibrancy and highlight luminosity of blurred wallpaper pixels so bright
     * areas glow luminously through frosted acrylic instead of washing out to muddy gray.
     */
    fun boostFrostVibrancy(argb: Int, saturationBoost: Float = 1.18f, lift: Float = 0.055f): Int {
        val a = (argb ushr 24) and 0xFF
        val r = ((argb ushr 16) and 0xFF) / 255f
        val g = ((argb ushr 8) and 0xFF) / 255f
        val b = (argb and 0xFF) / 255f
        val luma = 0.2126f * r + 0.7152f * g + 0.0722f * b
        val nr = (luma + (r - luma) * saturationBoost + lift).coerceIn(0f, 1f)
        val ng = (luma + (g - luma) * saturationBoost + lift).coerceIn(0f, 1f)
        val nb = (luma + (b - luma) * saturationBoost + lift).coerceIn(0f, 1f)
        return (a shl 24) or
            ((nr * 255f).roundToInt().coerceIn(0, 255) shl 16) or
            ((ng * 255f).roundToInt().coerceIn(0, 255) shl 8) or
            (nb * 255f).roundToInt().coerceIn(0, 255)
    }

    /**
     * Fast O(W*H) 3-pass separable box blur approximating a true silky Gaussian bloom in-place
     * on an ARGB_8888 pixel buffer. Pure Kotlin for deterministic JVM testing and < 4ms execution
     * off-thread on downsampled wallpaper buffers.
     */
    fun gaussianBlurPixels(pixels: IntArray, width: Int, height: Int, radius: Int) {
        if (width <= 1 || height <= 1 || radius <= 0 || pixels.size < width * height) return
        val r = radius.coerceIn(1, max(width, height))
        val scratch = IntArray(width * height)
        // Three box-blur passes converge closely to a smooth Gaussian kernel (sigma ≈ 0.85 * r)
        repeat(3) {
            boxBlurHorizontal(pixels, scratch, width, height, r)
            boxBlurVertical(scratch, pixels, width, height, r)
        }
    }

    private fun boxBlurHorizontal(src: IntArray, dst: IntArray, w: Int, h: Int, r: Int) {
        val window = r * 2 + 1
        val lastX = w - 1
        for (y in 0 until h) {
            val row = y * w
            val firstPx = src[row]
            var sumR = ((firstPx ushr 16) and 0xFF) * (r + 1)
            var sumG = ((firstPx ushr 8) and 0xFF) * (r + 1)
            var sumB = (firstPx and 0xFF) * (r + 1)
            for (i in 1..r) {
                val px = src[row + min(i, lastX)]
                sumR += (px ushr 16) and 0xFF
                sumG += (px ushr 8) and 0xFF
                sumB += px and 0xFF
            }
            for (x in 0 until w) {
                dst[row + x] = (0xFF shl 24) or
                    ((sumR / window) shl 16) or
                    ((sumG / window) shl 8) or
                    (sumB / window)
                val addPx = src[row + min(x + r + 1, lastX)]
                val remPx = src[row + max(x - r, 0)]
                sumR += ((addPx ushr 16) and 0xFF) - ((remPx ushr 16) and 0xFF)
                sumG += ((addPx ushr 8) and 0xFF) - ((remPx ushr 8) and 0xFF)
                sumB += (addPx and 0xFF) - (remPx and 0xFF)
            }
        }
    }

    private fun boxBlurVertical(src: IntArray, dst: IntArray, w: Int, h: Int, r: Int) {
        val window = r * 2 + 1
        val lastY = h - 1
        for (x in 0 until w) {
            val firstPx = src[x]
            var sumR = ((firstPx ushr 16) and 0xFF) * (r + 1)
            var sumG = ((firstPx ushr 8) and 0xFF) * (r + 1)
            var sumB = (firstPx and 0xFF) * (r + 1)
            for (i in 1..r) {
                val px = src[min(i, lastY) * w + x]
                sumR += (px ushr 16) and 0xFF
                sumG += (px ushr 8) and 0xFF
                sumB += px and 0xFF
            }
            for (y in 0 until h) {
                dst[y * w + x] = (0xFF shl 24) or
                    ((sumR / window) shl 16) or
                    ((sumG / window) shl 8) or
                    (sumB / window)
                val addPx = src[min(y + r + 1, lastY) * w + x]
                val remPx = src[max(y - r, 0) * w + x]
                sumR += ((addPx ushr 16) and 0xFF) - ((remPx ushr 16) and 0xFF)
                sumG += ((addPx ushr 8) and 0xFF) - ((remPx ushr 8) and 0xFF)
                sumB += (addPx and 0xFF) - (remPx and 0xFF)
            }
        }
    }
}

/**
 * Manages an optional app-private cached wallpaper copy so Android 13–17 devices that restrict
 * `WallpaperManager.getDrawable()` can still render pixel-exact Gaussian-blurred frosted backdrops
 * via the permissionless system Photo Picker or `.lawnchair` backup restore.
 */
object WallpaperFrostCache {
    private const val CACHE_FILENAME = "frosted_wallpaper_cache.jpg"

    val versionFlow = MutableStateFlow(0)

    private fun cacheFile(context: Context): File = File(context.filesDir, CACHE_FILENAME)

    fun hasCachedCustomWallpaper(context: Context): Boolean =
        runCatching { cacheFile(context).let { it.exists() && it.length() > 1024L } }.getOrDefault(false)

    suspend fun saveCustomWallpaperFromUri(
        context: Context,
        uri: Uri,
        alsoApplyAsSystemWallpaper: Boolean = false,
    ): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val rawBytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                ?: return@withContext false
            if (rawBytes.isEmpty()) return@withContext false

            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, bounds)
            val maxDim = max(bounds.outWidth, bounds.outHeight).coerceAtLeast(1)
            val sampleSize = (maxDim / 1440).coerceAtLeast(1)
            val decoded = BitmapFactory.decodeByteArray(
                rawBytes,
                0,
                rawBytes.size,
                BitmapFactory.Options().apply {
                    inSampleSize = sampleSize
                    inPreferredConfig = Bitmap.Config.ARGB_8888
                },
            ) ?: return@withContext false

            FileOutputStream(cacheFile(context)).use { fos ->
                decoded.compress(Bitmap.CompressFormat.JPEG, 92, fos)
            }
            if (alsoApplyAsSystemWallpaper) {
                runCatching {
                    WallpaperManager.getInstance(context).setBitmap(decoded)
                }
            }
            decoded.recycle()
            versionFlow.value = versionFlow.value + 1
            true
        }.getOrDefault(false)
    }

    suspend fun saveWallpaperBytes(context: Context, bytes: ByteArray) = withContext(Dispatchers.IO) {
        if (bytes.isEmpty()) return@withContext
        runCatching {
            FileOutputStream(cacheFile(context)).use { fos ->
                fos.write(bytes)
            }
            versionFlow.value = versionFlow.value + 1
        }
    }

    fun clearCustomWallpaper(context: Context) {
        runCatching {
            cacheFile(context).delete()
        }
        versionFlow.value = versionFlow.value + 1
    }

    internal fun loadCachedBitmap(context: Context): Bitmap? {
        val file = cacheFile(context)
        if (!file.exists() || file.length() <= 1024L) return null
        return runCatching {
            val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.absolutePath, opts)
            val maxSide = max(opts.outWidth, opts.outHeight).coerceAtLeast(1)
            val sample = (maxSide / 720).coerceAtLeast(1)
            BitmapFactory.decodeFile(
                file.absolutePath,
                BitmapFactory.Options().apply {
                    inSampleSize = sample
                    inPreferredConfig = Bitmap.Config.ARGB_8888
                },
            )
        }.getOrNull()
    }
}

/**
 * Loads, center-crops (matching Android's static `(0.5f, 0.5f)` wallpaper alignment), and pre-blurs
 * the active wallpaper off-thread whenever Frosted Glass is active, wallpaper changes, or screen
 * dimensions change (fold/unfold). Falls back seamlessly to zero-permission `WallpaperColors`.
 */
@Composable
fun rememberBlurredWallpaperSnapshot(
    enabled: Boolean,
    blurStrength: Float,
    syncSignal: Int,
    rootWidthPx: Int,
    rootHeightPx: Int,
): BlurredWallpaperSnapshot? {
    val context = LocalContext.current
    val cacheVersion by WallpaperFrostCache.versionFlow.collectAsState()
    var systemWallpaperVersion by remember { mutableIntStateOf(0) }
    // Quantize blur strength to 5% buckets so slider drags feel fluid without thrashing IO
    val blurBucket = (blurStrength.coerceIn(0f, 1f) * 20f).roundToInt()
    var snapshot by remember { mutableStateOf<BlurredWallpaperSnapshot?>(null) }

    DisposableEffect(context, enabled) {
        if (!enabled) return@DisposableEffect onDispose {}
        val wm = runCatching { WallpaperManager.getInstance(context) }.getOrNull()
        val listener = WallpaperManager.OnColorsChangedListener { _, which ->
            if ((which and WallpaperManager.FLAG_SYSTEM) != 0) {
                systemWallpaperVersion++
            }
        }
        runCatching { wm?.addOnColorsChangedListener(listener, Handler(Looper.getMainLooper())) }
        onDispose {
            runCatching { wm?.removeOnColorsChangedListener(listener) }
        }
    }

    LaunchedEffect(enabled, blurBucket, syncSignal, cacheVersion, systemWallpaperVersion, rootWidthPx, rootHeightPx) {
        if (!enabled || rootWidthPx <= 32 || rootHeightPx <= 32) {
            if (!enabled) snapshot = null
            return@LaunchedEffect
        }
        val computed = withContext(Dispatchers.IO) {
            buildBlurredWallpaperSnapshot(
                context = context,
                blurStrength = blurBucket / 20f,
                rootWidthPx = rootWidthPx,
                rootHeightPx = rootHeightPx,
            )
        }
        snapshot = computed
    }

    return snapshot
}

// Wallpaper pixel reads are best-effort: Android 13+ may throw SecurityException (caught via
// runCatching) and we fall back to the cached Photo Picker copy or WallpaperColors ambient bloom.
@SuppressLint("MissingPermission")
private fun buildBlurredWallpaperSnapshot(
    context: Context,
    blurStrength: Float,
    rootWidthPx: Int,
    rootHeightPx: Int,
): BlurredWallpaperSnapshot {
    val wm = runCatching { WallpaperManager.getInstance(context) }.getOrNull()
    val colors = runCatching {
        wm?.getWallpaperColors(WallpaperManager.FLAG_SYSTEM)
    }.getOrNull()
    val primary = colors?.primaryColor?.toArgb()?.let { Color(it) } ?: Color(0xFF8B9DFF)
    val secondary = colors?.secondaryColor?.toArgb()?.let { Color(it) } ?: Color(0xFF9DF2FF)
    val tertiary = colors?.tertiaryColor?.toArgb()?.let { Color(it) } ?: Color(0xFFE4A9FF)

    var sourceType = WallpaperFrostSource.COLORS_ONLY
    var rawBitmap: Bitmap? = WallpaperFrostCache.loadCachedBitmap(context)
    var ownsRawBitmap = rawBitmap != null
    if (rawBitmap != null) {
        sourceType = WallpaperFrostSource.CACHED_CUSTOM
    } else if (wm != null && wm.wallpaperInfo == null) {
        val drawable = runCatching { wm.fastDrawable }.getOrNull()
            ?: runCatching { wm.drawable }.getOrNull()
        if (drawable != null) {
            rawBitmap = when (drawable) {
                is BitmapDrawable -> drawable.bitmap
                else -> runCatching {
                    val dw = drawable.intrinsicWidth.coerceIn(64, 1080)
                    val dh = drawable.intrinsicHeight.coerceIn(64, 1920)
                    val bmp = Bitmap.createBitmap(dw, dh, Bitmap.Config.ARGB_8888)
                    val c = Canvas(bmp)
                    drawable.setBounds(0, 0, dw, dh)
                    drawable.draw(c)
                    ownsRawBitmap = true
                    bmp
                }.getOrNull()
            }
            if (rawBitmap != null) {
                sourceType = WallpaperFrostSource.LIVE_SYSTEM
            }
        }
    }

    if (rawBitmap == null || rawBitmap.isRecycled || rawBitmap.width <= 4 || rawBitmap.height <= 4) {
        return BlurredWallpaperSnapshot(
            blurredBitmap = null,
            rootWidthPx = rootWidthPx,
            rootHeightPx = rootHeightPx,
            primaryColor = primary,
            secondaryColor = secondary,
            tertiaryColor = tertiary,
            sourceType = WallpaperFrostSource.COLORS_ONLY,
        )
    }

    // Center-crop raw wallpaper to match Android's dead-center (0.5f, 0.5f) static aspect ratio
    val sampleW = FrostedGlassMath.WALLPAPER_SAMPLE_WIDTH_PX
    val sampleH = ((sampleW.toFloat() * rootHeightPx.toFloat()) / rootWidthPx.toFloat())
        .roundToInt()
        .coerceIn(120, 640)

    val cropped = Bitmap.createBitmap(sampleW, sampleH, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(cropped)
    val srcW = rawBitmap.width.toFloat()
    val srcH = rawBitmap.height.toFloat()
    val scale = max(sampleW / srcW, sampleH / srcH)
    val drawW = srcW * scale
    val drawH = srcH * scale
    val dx = (sampleW - drawW) * 0.5f
    val dy = (sampleH - drawH) * 0.5f
    val matrix = Matrix().apply {
        setScale(scale, scale)
        postTranslate(dx, dy)
    }
    canvas.drawBitmap(rawBitmap, matrix, Paint(Paint.FILTER_BITMAP_FLAG))
    if (ownsRawBitmap) {
        rawBitmap.recycle()
    }

    val pixels = IntArray(sampleW * sampleH)
    cropped.getPixels(pixels, 0, sampleW, 0, 0, sampleW, sampleH)
    val blurRadius = FrostedGlassMath.computeWallpaperBlurRadiusPx(blurStrength, sampleW)
    FrostedGlassMath.gaussianBlurPixels(pixels, sampleW, sampleH, blurRadius)
    for (i in pixels.indices) {
        pixels[i] = FrostedGlassMath.boostFrostVibrancy(pixels[i])
    }
    cropped.setPixels(pixels, 0, sampleW, 0, 0, sampleW, sampleH)

    return BlurredWallpaperSnapshot(
        blurredBitmap = cropped,
        rootWidthPx = rootWidthPx,
        rootHeightPx = rootHeightPx,
        primaryColor = primary,
        secondaryColor = secondary,
        tertiaryColor = tertiary,
        sourceType = sourceType,
    )
}

/**
 * Full physical display size in px (re-evaluated on configuration changes such as fold/unfold),
 * used by overlay windows (floating taskbar) that don't span the whole screen themselves.
 */
@Composable
fun rememberFullDisplaySizePx(): Pair<Int, Int> {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    return remember(context, configuration) {
        val fromMetrics = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            runCatching {
                val bounds = context.getSystemService(WindowManager::class.java)!!.maximumWindowMetrics.bounds
                bounds.width() to bounds.height()
            }.getOrNull()
        } else {
            null
        }
        fromMetrics ?: run {
            val dm = context.resources.displayMetrics
            dm.widthPixels to dm.heightPixels
        }
    }
}

/**
 * Renders the pixel-exact pre-blurred live wallpaper backdrop (or a luminous screen-aligned
 * `WallpaperColors` ambient frost bloom when raw wallpaper read is restricted) strictly inside
 * [shape], followed by a luminous milky frost veil so frosted glass matches the reference look
 * across Dock, Google Search Bar, Folders, Widget Frames, Popups, and the App Drawer.
 */
fun Modifier.frostedWallpaperBackdrop(
    shape: Shape,
    enabled: Boolean,
    dark: Boolean = false,
    frostOpacity: Float = 0.44f,
    tintColor: Color? = null,
    suppressFallbackWhenLiveHazeActive: Boolean = false,
): Modifier {
    if (!enabled) return this
    return this then FrostedWallpaperBackdropElement(
        shape = shape,
        dark = dark,
        frostOpacity = frostOpacity,
        tintColor = tintColor,
        suppressFallback = suppressFallbackWhenLiveHazeActive,
    )
}

private data class FrostedWallpaperBackdropElement(
    val shape: Shape,
    val dark: Boolean,
    val frostOpacity: Float,
    val tintColor: Color?,
    val suppressFallback: Boolean,
) : ModifierNodeElement<FrostedWallpaperBackdropNode>() {
    override fun create() = FrostedWallpaperBackdropNode(shape, dark, frostOpacity, tintColor, suppressFallback)

    override fun update(node: FrostedWallpaperBackdropNode) {
        node.update(shape, dark, frostOpacity, tintColor, suppressFallback)
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "frostedWallpaperBackdrop"
    }
}

/**
 * Modifier.Node implementation of [frostedWallpaperBackdrop]. Caches the clip path (per size /
 * shape), the wallpaper [BitmapShader] (per bitmap) and the fallback glow gradients (per size /
 * colors), so steady-state frames allocate nothing. Glow gradients are built around the origin and
 * moved with a local matrix, so position changes only update a matrix.
 */
private class FrostedWallpaperBackdropNode(
    private var shape: Shape,
    private var dark: Boolean,
    private var frostOpacity: Float,
    private var tintColor: Color?,
    private var suppressFallback: Boolean,
) : Modifier.Node(),
    DrawModifierNode,
    GlobalPositionAwareModifierNode,
    CompositionLocalConsumerModifierNode {

    private var posX = 0f
    private var posY = 0f

    private val bmpPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val veilPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val bloomPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val shaderMatrix = Matrix()
    private val glowMatrix = Matrix()

    private var shaderBitmap: Bitmap? = null
    private var bitmapShader: BitmapShader? = null

    private val clipPath = Path()
    private var clipSize = Size.Unspecified
    private var clipDirection: LayoutDirection? = null
    private var clipDensity = 0f
    private var clipValid = false

    private var glow1: RadialGradient? = null
    private var glow2: RadialGradient? = null
    private var glowRadius = 0f
    private var glowC1 = Color.Unspecified
    private var glowC2 = Color.Unspecified
    private var glowC3 = Color.Unspecified
    private var glowDark = false

    fun update(shape: Shape, dark: Boolean, frostOpacity: Float, tintColor: Color?, suppressFallback: Boolean) {
        if (shape != this.shape) clipValid = false
        if (dark != this.dark) glow1 = null
        this.shape = shape
        this.dark = dark
        this.frostOpacity = frostOpacity
        this.tintColor = tintColor
        this.suppressFallback = suppressFallback
        invalidateDraw()
    }

    override fun onGloballyPositioned(coordinates: LayoutCoordinates) {
        // Screen coordinates so the frosted wallpaper stays aligned both in the launcher
        // window and in separate overlay windows (floating taskbar & its App Drawer).
        val p = runCatching { coordinates.positionOnScreen() }.getOrNull() ?: return
        if (p.x != posX || p.y != posY) {
            posX = p.x
            posY = p.y
            invalidateDraw()
        }
    }

    private fun ContentDrawScope.ensureClipPath(): android.graphics.Path {
        if (!clipValid || clipSize != size || clipDirection != layoutDirection || clipDensity != density) {
            clipPath.reset()
            clipPath.addOutline(shape.createOutline(size, layoutDirection, this))
            clipSize = size
            clipDirection = layoutDirection
            clipDensity = density
            clipValid = true
        }
        return clipPath.asAndroidPath()
    }

    private fun ensureGlows(radius: Float, c1: Color, c2: Color, c3: Color) {
        if (glow1 != null && radius == glowRadius && c1 == glowC1 && c2 == glowC2 && c3 == glowC3 && dark == glowDark) return
        val glow1Alpha = if (dark) 0.24f else 0.30f
        glow1 = RadialGradient(
            0f, 0f, radius,
            intArrayOf(
                lerp(c2, Color.White, 0.45f).copy(alpha = glow1Alpha).toArgb(),
                c1.copy(alpha = glow1Alpha * 0.42f).toArgb(),
                android.graphics.Color.TRANSPARENT,
            ),
            floatArrayOf(0f, 0.52f, 1f),
            Shader.TileMode.CLAMP,
        )
        glow2 = RadialGradient(
            0f, 0f, radius * 0.95f,
            intArrayOf(
                lerp(c3, Color.White, 0.38f).copy(alpha = glow1Alpha * 0.85f).toArgb(),
                android.graphics.Color.TRANSPARENT,
            ),
            floatArrayOf(0f, 1f),
            Shader.TileMode.CLAMP,
        )
        glowRadius = radius
        glowC1 = c1
        glowC2 = c2
        glowC3 = c3
        glowDark = dark
    }

    override fun ContentDrawScope.draw() {
        if (!currentValueOf(LocalGlassAvailable)) {
            drawContent()
            return
        }
        val snapshot = currentValueOf(LocalBlurredWallpaper)
        val opacity = frostOpacity.coerceIn(0.16f, 0.88f)
        val baseTint = tintColor ?: if (dark) Color(0xFFCBD6EE) else Color(0xFFF6F8FF)
        val clip = ensureClipPath()

        val bmp = snapshot?.blurredBitmap?.takeIf { !it.isRecycled }
        if (bmp !== shaderBitmap) {
            shaderBitmap = bmp
            bitmapShader = bmp?.let { BitmapShader(it, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP) }
        }
        val shader = bitmapShader

        drawIntoCanvas { canvas ->
            val nc = canvas.nativeCanvas
            val saveCount = nc.save()
            nc.clipPath(clip)

            if (shader != null && bmp != null && snapshot.rootWidthPx > 0 && snapshot.rootHeightPx > 0) {
                val sx = snapshot.rootWidthPx.toFloat() / bmp.width.toFloat()
                val sy = snapshot.rootHeightPx.toFloat() / bmp.height.toFloat()
                shaderMatrix.reset()
                shaderMatrix.setScale(sx, sy)
                shaderMatrix.postTranslate(-posX, -posY)
                shader.setLocalMatrix(shaderMatrix)
                bmpPaint.shader = shader
                bmpPaint.alpha = 255
                nc.drawRect(0f, 0f, size.width, size.height, bmpPaint)

                // Luminous milky frost veil over the blurred wallpaper
                val veilColor = if (dark) {
                    lerp(Color(0xFF1F2636), lerp(baseTint, Color.White, 0.42f), 0.56f)
                        .copy(alpha = (opacity * 0.44f).coerceIn(0.14f, 0.46f))
                } else {
                    lerp(Color.White, baseTint, 0.25f)
                        .copy(alpha = (opacity * 0.46f).coerceIn(0.16f, 0.52f))
                }
                veilPaint.color = veilColor.toArgb()
                nc.drawRect(0f, 0f, size.width, size.height, veilPaint)
            } else if (!suppressFallback) {
                // Zero-permission luminous screen-aligned ambient frost bloom from live WallpaperColors
                val c1 = snapshot?.primaryColor ?: Color(0xFF8C9EFF)
                val c2 = snapshot?.secondaryColor ?: Color(0xFF8CEEFF)
                val c3 = snapshot?.tertiaryColor ?: Color(0xFFE4A8FF)
                val rootW = (snapshot?.rootWidthPx?.takeIf { it > 0 } ?: 1080).toFloat()
                val rootH = (snapshot?.rootHeightPx?.takeIf { it > 0 } ?: 2340).toFloat()

                // Base milky luminous translucent fill
                val baseMilky = if (dark) {
                    lerp(Color(0xFF2A3244), lerp(c1, Color.White, 0.45f), 0.34f)
                        .copy(alpha = (opacity * 0.68f).coerceIn(0.24f, 0.62f))
                } else {
                    lerp(Color(0xFFF4F7FF), c1, 0.14f)
                        .copy(alpha = (opacity * 0.66f).coerceIn(0.26f, 0.66f))
                }
                veilPaint.color = baseMilky.toArgb()
                nc.drawRect(0f, 0f, size.width, size.height, veilPaint)

                // Soft diffused wallpaper-color glow orbs anchored in screen coordinates
                val radius = max(size.width, size.height).coerceAtLeast(160f) * 1.05f
                ensureGlows(radius, c1, c2, c3)

                val cx1 = ((rootW * 0.38f) - posX).coerceIn(-radius * 0.4f, size.width + radius * 0.4f)
                val cy1 = ((rootH * 0.30f) - posY).coerceIn(-radius * 0.4f, size.height + radius * 0.4f)
                glowMatrix.setTranslate(cx1, cy1)
                glow1?.setLocalMatrix(glowMatrix)
                bloomPaint.shader = glow1
                nc.drawRect(0f, 0f, size.width, size.height, bloomPaint)

                val cx2 = ((rootW * 0.78f) - posX).coerceIn(-radius * 0.4f, size.width + radius * 0.4f)
                val cy2 = ((rootH * 0.74f) - posY).coerceIn(-radius * 0.4f, size.height + radius * 0.4f)
                glowMatrix.setTranslate(cx2, cy2)
                glow2?.setLocalMatrix(glowMatrix)
                bloomPaint.shader = glow2
                nc.drawRect(0f, 0f, size.width, size.height, bloomPaint)
            }
            nc.restoreToCount(saveCount)
        }

        drawContent()
    }
}

/**
 * API 33+ AGSL Frosted Acrylic SDF Shader:
 * Recreates the studio frosted-glass look with:
 * 1. Airy luminous top-to-bottom milky frost scatter,
 * 2. Velvety ~9.5dp inner frosted bevel glow strongest along the top edge & curved top corners,
 * 3. Crisp ~1.4dp translucent ice-white outer hairline rim softly tapering down the sides,
 * 4. Subtle bead-blasted frosted micro-grain.
 */
private const val FROSTED_ACRYLIC_AGSL = """
uniform float2 uResolution;
uniform float4 uCornerRadii;
uniform float uSheenStrength;
uniform float uIsDark;
uniform float uDensity;

float sdRoundedBox4(float2 p, float2 b, float4 r) {
    float rad = (p.x > 0.0)
        ? ((p.y > 0.0) ? r.z : r.y)
        : ((p.y > 0.0) ? r.w : r.x);
    float2 q = abs(p) - b + rad;
    return min(max(q.x, q.y), 0.0) + length(max(q, 0.0)) - rad;
}

float hash21(float2 p) {
    p = fract(p * float2(123.34, 456.21));
    p += dot(p, p + 45.32);
    return fract(p.x * p.y);
}

half4 main(float2 fragCoord) {
    float2 size = max(uResolution, float2(2.0, 2.0));
    float2 halfSize = size * 0.5;
    float2 p = fragCoord - halfSize;
    float maxR = min(halfSize.x, halfSize.y);
    float4 r = clamp(uCornerRadii, float4(0.0), float4(maxR));

    float dist = sdRoundedBox4(p, halfSize, r);
    if (dist > 0.5) {
        return half4(0.0);
    }

    float depth = max(-dist, 0.0);
    float2 uv = clamp(fragCoord / size, float2(0.0), float2(1.0));
    float s = clamp(uSheenStrength, 0.0, 1.5);
    float dp = max(uDensity, 1.0);

    // 1. Airy top-to-bottom milky frost scatter
    float topGrad = pow(1.0 - uv.y, 1.45);
    float veilAlpha = mix(0.0, 0.08, topGrad) * mix(1.0, 0.68, uIsDark) * (0.45 + 0.55 * s);

    // 2. Signature thick velvety inner frost light-trap bevel (~9.5dp inward, brightest on top & corners)
    float bevelWidth = min(9.5 * dp, maxR * 0.22);
    float innerBevel = exp(-depth / max(bevelWidth, 1.0));
    float topLight = mix(0.24, 1.0, pow(1.0 - uv.y, 1.25));
    float edgeX = abs(uv.x * 2.0 - 1.0);
    float cornerBoost = 1.0 + 0.28 * pow(edgeX, 2.4) * pow(1.0 - uv.y, 0.8);
    float bevelAlpha = innerBevel * topLight * cornerBoost * mix(0.44, 0.34, uIsDark) * (0.55 + 0.45 * s);

    // 3. Crisp translucent ice-white outer hairline rim (~1.4dp)
    float rimWidth = 1.45 * dp;
    float outerRim = smoothstep(rimWidth, 0.0, depth);
    float rimLight = mix(0.28, 1.0, pow(1.0 - uv.y, 0.85));
    float rimAlpha = outerRim * rimLight * mix(0.86, 0.70, uIsDark) * (0.60 + 0.40 * s);

    // 4. Delicate bead-blasted frosted micro-grain
    float grain = (hash21(fragCoord) - 0.5) * mix(0.034, 0.026, uIsDark);

    float3 frostColor = mix(
        float3(0.95, 0.97, 1.0),
        float3(1.0, 1.0, 1.0),
        clamp(outerRim + innerBevel * 0.65, 0.0, 1.0)
    );
    float totalAlpha = clamp(veilAlpha + bevelAlpha + rimAlpha + grain, 0.0, 0.92);

    return half4(half3(frostColor * totalAlpha), half(totalAlpha));
}
"""

/**
 * Applies the frosted acrylic luminous bevel, crisp top-lit hairline rim, and micro-grain overlay.
 * Uses GPU AGSL [RuntimeShader] on Android 13+ (API 33+) and a crisp multi-layer native Canvas
 * bevel fallback on Android 10–12.
 */
fun Modifier.frostedAcrylicBevel(
    shape: Shape,
    enabled: Boolean,
    dark: Boolean = false,
    sheenStrength: Float = 0.85f,
): Modifier {
    if (!enabled) return this
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && frostedAcrylicShaderSupported) {
        this then FrostedAcrylicBevelElement(
            shape = shape,
            dark = dark,
            sheenStrength = sheenStrength,
        )
    } else {
        this.frostedAcrylicBevelFallback(
            shape = shape,
            dark = dark,
            sheenStrength = sheenStrength,
        )
    }
}

/** Compiles the AGSL once per process to learn whether the device supports it. */
private val frostedAcrylicShaderSupported: Boolean by lazy {
    Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && compileFrostedAcrylicShader() != null
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private fun compileFrostedAcrylicShader(): RuntimeShader? =
    runCatching { RuntimeShader(FROSTED_ACRYLIC_AGSL) }.getOrNull()

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private data class FrostedAcrylicBevelElement(
    val shape: Shape,
    val dark: Boolean,
    val sheenStrength: Float,
) : ModifierNodeElement<FrostedAcrylicBevelNode>() {
    override fun create() = FrostedAcrylicBevelNode(shape, dark, sheenStrength)

    override fun update(node: FrostedAcrylicBevelNode) {
        node.update(shape, dark, sheenStrength)
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "frostedAcrylicBevel"
    }
}

/**
 * Modifier.Node AGSL bevel. Each node owns its own [RuntimeShader] (uniforms are per surface) and
 * caches the corner radii per size / shape, so steady-state frames allocate nothing.
 */
@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private class FrostedAcrylicBevelNode(
    private var shape: Shape,
    private var dark: Boolean,
    private var sheenStrength: Float,
) : Modifier.Node(), DrawModifierNode {
    private val shader: RuntimeShader? = compileFrostedAcrylicShader()
    private val brush: ShaderBrush? = shader?.let { ShaderBrush(it) }

    private var radiiValid = false
    private var radiiSize = Size.Unspecified
    private var radiiDirection: LayoutDirection? = null
    private var radiiDensity = 0f
    private var rTL = 0f
    private var rTR = 0f
    private var rBR = 0f
    private var rBL = 0f

    fun update(shape: Shape, dark: Boolean, sheenStrength: Float) {
        if (shape != this.shape) radiiValid = false
        this.shape = shape
        this.dark = dark
        this.sheenStrength = sheenStrength
        invalidateDraw()
    }

    override fun ContentDrawScope.draw() {
        drawContent()
        val s = shader ?: return
        val b = brush ?: return
        val w = size.width
        val h = size.height
        if (w <= 2f || h <= 2f) return

        if (!radiiValid || radiiSize != size || radiiDirection != layoutDirection || radiiDensity != density) {
            when (val outline = shape.createOutline(size, layoutDirection, this)) {
                is Outline.Rounded -> {
                    val rr: RoundRect = outline.roundRect
                    rTL = rr.topLeftCornerRadius.x
                    rTR = rr.topRightCornerRadius.x
                    rBR = rr.bottomRightCornerRadius.x
                    rBL = rr.bottomLeftCornerRadius.x
                }
                is Outline.Rectangle -> {
                    rTL = 0f; rTR = 0f; rBR = 0f; rBL = 0f
                }
                is Outline.Generic -> {
                    val r = min(w, h) * 0.30f
                    rTL = r; rTR = r; rBR = r; rBL = r
                }
            }
            radiiSize = size
            radiiDirection = layoutDirection
            radiiDensity = density
            radiiValid = true
        }
        s.setFloatUniform("uResolution", w, h)
        s.setFloatUniform("uCornerRadii", rTL, rTR, rBR, rBL)
        s.setFloatUniform("uSheenStrength", sheenStrength.coerceIn(0f, 1.5f))
        s.setFloatUniform("uIsDark", if (dark) 1f else 0f)
        s.setFloatUniform("uDensity", density)
        drawRect(brush = b)
    }
}

private fun Modifier.frostedAcrylicBevelFallback(
    shape: Shape,
    dark: Boolean,
    sheenStrength: Float,
): Modifier = this.drawWithCache {
    val path = Path().apply {
        addOutline(shape.createOutline(size, layoutDirection, this@drawWithCache))
    }.asAndroidPath()
    val s = sheenStrength.coerceIn(0f, 1.4f)
    val h = size.height.coerceAtLeast(1f)

    // 1. Luminous top-to-bottom milky veil
    val topAlpha = ((if (dark) 0.06f else 0.10f) * s).coerceIn(0f, 0.16f)
    val midAlpha = ((if (dark) 0.02f else 0.04f) * s).coerceIn(0f, 0.08f)
    val botAlpha = 0f
    val frostPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = android.graphics.LinearGradient(
            0f, 0f, 0f, h,
            intArrayOf(
                android.graphics.Color.argb((topAlpha * 255f).toInt(), 255, 255, 255),
                android.graphics.Color.argb((midAlpha * 255f).toInt(), 245, 248, 255),
                android.graphics.Color.argb((botAlpha * 255f).toInt(), 234, 240, 252),
            ),
            floatArrayOf(0f, 0.45f, 1f),
            Shader.TileMode.CLAMP,
        )
    }

    // 2. Soft inner frost bevel glow (~6dp stroke clipped inside the rounded perimeter)
    val innerGlowWidth = 7.dp.toPx()
    val innerGlowTop = ((if (dark) 0.24f else 0.36f) * (0.55f + 0.45f * s)).coerceIn(0.08f, 0.50f)
    val innerGlowBot = innerGlowTop * 0.22f
    val innerGlowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = innerGlowWidth
        shader = android.graphics.LinearGradient(
            0f, 0f, 0f, h,
            intArrayOf(
                android.graphics.Color.argb((innerGlowTop * 255f).toInt(), 255, 255, 255),
                android.graphics.Color.argb((innerGlowBot * 255f).toInt(), 255, 255, 255),
            ),
            floatArrayOf(0f, 1f),
            Shader.TileMode.CLAMP,
        )
    }

    // 3. Crisp top-lit white outer hairline border
    val stroke = 1.25.dp.toPx()
    val borderTop = ((if (dark) 0.64f else 0.82f) * (0.60f + 0.40f * s)).coerceIn(0.18f, 0.90f)
    val borderBot = borderTop * 0.30f
    val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = stroke
        shader = android.graphics.LinearGradient(
            0f, 0f, 0f, h,
            intArrayOf(
                android.graphics.Color.argb((borderTop * 255f).toInt(), 255, 255, 255),
                android.graphics.Color.argb((borderTop * 0.58f * 255f).toInt(), 255, 255, 255),
                android.graphics.Color.argb((borderBot * 255f).toInt(), 255, 255, 255),
            ),
            floatArrayOf(0f, 0.52f, 1f),
            Shader.TileMode.CLAMP,
        )
    }
    val k = 1f - stroke / size.width.coerceAtLeast(1f)
    val cx = size.width / 2f
    val cy = size.height / 2f
    onDrawWithContent {
        drawContent()
        drawIntoCanvas { canvas ->
            val nc = canvas.nativeCanvas
            val saveCount = nc.save()
            nc.clipPath(path)
            nc.drawPath(path, frostPaint)
            nc.drawPath(path, innerGlowPaint)
            nc.restoreToCount(saveCount)

            nc.save()
            nc.scale(k, k, cx, cy)
            nc.drawPath(path, borderPaint)
            nc.restore()
        }
    }
}

/**
 * Observes `WindowManager.isCrossWindowBlurEnabled` on Android 12+ (API 31+) via
 * `addCrossWindowBlurEnabledListener`, combined with the user's in-app `reduceTransparency`
 * accessibility preference, to gate platform cross-window `FLAG_BLUR_BEHIND` effects cleanly.
 */
@Composable
fun rememberSystemWindowBlurEnabled(reduceTransparency: Boolean): State<Boolean> {
    val context = LocalContext.current
    val systemBlurEnabled = remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val wm = context.getSystemService(WindowManager::class.java)
                runCatching { wm?.isCrossWindowBlurEnabled ?: true }.getOrDefault(true)
            } else {
                true
            },
        )
    }

    DisposableEffect(context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            return@DisposableEffect onDispose {}
        }
        val wm = context.getSystemService(WindowManager::class.java)
            ?: return@DisposableEffect onDispose {}
        val listener = Consumer<Boolean> { enabled ->
            systemBlurEnabled.value = enabled
        }
        runCatching { wm.addCrossWindowBlurEnabledListener(listener) }
        onDispose {
            runCatching { wm.removeCrossWindowBlurEnabledListener(listener) }
        }
    }

    return remember(systemBlurEnabled.value, reduceTransparency) {
        mutableStateOf(
            !FrostedGlassMath.shouldUseOpaqueFallback(
                systemBlurEnabled = systemBlurEnabled.value,
                reduceTransparency = reduceTransparency,
            ),
        )
    }
}

/**
 * Applies platform Android 12+ cross-window wallpaper blur (`FLAG_BLUR_BEHIND` +
 * `blurBehindRadius`) whenever translucent launcher overlays (App Drawer, Folder Popup,
 * Widget Picker, Home Options) open over the live wallpaper, and cleanly clears it when idle.
 *
 * Ported from `marodriguezd/material-3-frosted` (`WindowBlur.kt`).
 */
@Composable
fun LauncherWindowBlurEffect(
    blurBehindRadiusPx: Int,
    enabled: Boolean,
) {
    val context = LocalContext.current
    val windowBlurAvailable = LocalSystemWindowBlurEnabled.current
    val effectiveRadius = if (enabled && windowBlurAvailable) {
        blurBehindRadiusPx.coerceIn(0, FrostedGlassMath.MAX_WINDOW_BLUR_BEHIND_PX)
    } else {
        0
    }

    DisposableEffect(context, effectiveRadius) {
        val activity = context.findActivity()
        if (activity != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val window = activity.window
            runCatching {
                val attrs = window.attributes
                if (effectiveRadius > 0) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
                    if (attrs.blurBehindRadius != effectiveRadius) {
                        attrs.blurBehindRadius = effectiveRadius
                        window.attributes = attrs
                    }
                } else {
                    if (attrs.blurBehindRadius != 0) {
                        attrs.blurBehindRadius = 0
                        window.attributes = attrs
                    }
                    window.clearFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
                }
            }
        }
        onDispose {}
    }

    // Ensure clean removal if the composable leaves the tree altogether
    DisposableEffect(context) {
        onDispose {
            val activity = context.findActivity()
            if (activity != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                runCatching {
                    val window = activity.window
                    val attrs = window.attributes
                    if (attrs.blurBehindRadius != 0) {
                        attrs.blurBehindRadius = 0
                        window.attributes = attrs
                    }
                    window.clearFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
                }
            }
        }
    }
}

/**
 * Applies Android 12+ (`API 31+`) cross-window blur directly to a Compose `Popup` window
 * (e.g., Home icon/folder long-press context menu) so both the Home icons and live wallpaper
 * behind the popup window blur in real time.
 */
@Composable
fun PopupWindowBlurEffect(
    blurBehindRadiusPx: Int,
    enabled: Boolean,
) {
    val view = LocalView.current
    val context = LocalContext.current
    val windowBlurAvailable = LocalSystemWindowBlurEnabled.current
    val effectiveRadius = if (enabled && windowBlurAvailable) {
        blurBehindRadiusPx.coerceIn(0, FrostedGlassMath.MAX_WINDOW_BLUR_BEHIND_PX)
    } else {
        0
    }

    DisposableEffect(view, effectiveRadius) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && effectiveRadius > 0) {
            runCatching {
                val root = view.rootView
                val lp = root.layoutParams as? WindowManager.LayoutParams
                val wm = context.getSystemService(WindowManager::class.java)
                if (lp != null && wm != null) {
                    lp.flags = lp.flags or WindowManager.LayoutParams.FLAG_BLUR_BEHIND
                    lp.blurBehindRadius = effectiveRadius
                    wm.updateViewLayout(root, lp)
                }
            }
        }
        onDispose {}
    }
}

internal fun Context.findActivity(): Activity? {
    var ctx: Context? = this
    while (ctx is ContextWrapper) {
        if (ctx is Activity) return ctx
        ctx = ctx.baseContext
    }
    return null
}

/**
 * Builds the `GlassAccessibilitySettings` passed into Haze 2's `LocalGlassAccessibilitySettings`.
 */
@OptIn(ExperimentalHazeApi::class)
fun buildGlassAccessibilitySettings(reduceTransparency: Boolean): GlassAccessibilitySettings =
    GlassAccessibilitySettings(
        reduceTransparency = reduceTransparency,
        increaseContrast = false,
        showBorders = reduceTransparency,
    )

/**
 * Applies `marodriguezd/material-3-frosted`'s real-time Haze 2 frosted blur (`hazeBlur`) over
 * [hazeState], using creamy wide-radius Gaussian blur (`14dp..44dp`), luminous milky tinting,
 * subtle acrylic noise grain, and automatic opaque fallback when [LocalGlassAvailable] is false.
 */
@Composable
fun Modifier.material3FrostedBackdrop(
    hazeState: HazeState?,
    enabled: Boolean,
    blurStrength: Float = 0.75f,
    tintColor: Color? = null,
    tintAlpha: Float = 0.24f,
    noiseFactor: Float = 0.06f,
): Modifier {
    if (!enabled || hazeState == null) return this
    // @Composable factory instead of Modifier.composed: wraps Haze's own modifier and reads
    // MaterialTheme, so it can't be a Modifier.Node; the style is remembered per input.
    val glassAvailable = LocalGlassAvailable.current
    if (!glassAvailable) return this
    run {
        val cs = MaterialTheme.colorScheme
        val isDark = cs.surface.luminance() < 0.5f
        val baseTint = tintColor ?: if (isDark) {
            lerp(cs.surfaceContainerHigh, Color(0xFFDDE6FF), 0.28f)
        } else {
            lerp(Color.White, cs.surfaceContainerLowest, 0.25f)
        }
        val blurDp: Dp = FrostedGlassMath.computeBlurRadiusDp(blurStrength).dp
        // CRITICAL for transparent wallpaper-backed launcher windows:
        // Keep backgroundColor lightly translucent so our blurred wallpaper layer or real wallpaper
        // shines luminously right through while icons/widgets behind blur smoothly into a creamy haze!
        val style = remember(baseTint, blurDp, noiseFactor, tintAlpha, isDark) { HazeBlurStyle {
            blurEnabled(true)
            blurRadius(blurDp)
            noiseFactor(noiseFactor.coerceIn(0f, 0.16f))
            backgroundColor(baseTint.copy(alpha = (tintAlpha * 0.42f).coerceIn(0.06f, 0.26f)))
            colorEffects(
                listOf(
                    HazeColorEffect.tint(
                        baseTint.copy(alpha = tintAlpha.coerceIn(0.08f, 0.46f)),
                    ),
                ),
            )
            fallbackColorEffect(
                HazeColorEffect.tint(
                    baseTint.copy(alpha = if (isDark) 0.84f else 0.90f),
                ),
            )
        } }
        return this.hazeBlur(
            input = HazeInput.Backdrop(hazeState),
            style = style,
            performanceMode = HazePerformanceMode.Default,
        )
    }
}

/**
 * Applies real-time Haze 2 refractive `hazeGlass` over [hazeState] (for Liquid Glass chrome over
 * Home icons/widgets or scrolling App Drawer icons), combining M3 dynamic surface tones, physical
 * edge refraction, and modest RGB chromatic aberration (capped to 0.22 per `material-3-frosted`
 * guidance) with graceful fallback when [LocalGlassAvailable] is false.
 */
@OptIn(ExperimentalHazeApi::class)
@Composable
fun Modifier.liquidGlassHazeBackdrop(
    hazeState: HazeState?,
    shape: Shape,
    enabled: Boolean,
    blurStrength: Float = 0.75f,
    refractionStrength: Float = 0.72f,
    specularStrength: Float = 0.9f,
    containerColor: Color? = null,
    tintAlpha: Float = 0.14f,
    /**
     * Home surfaces over the live wallpaper / pages ([LocalHomeBackdropHazeState]): lighter blur and a stronger,
     * wider bend at the curved edge, like iOS-style liquid glass.
     */
    liveBackdrop: Boolean = false,
): Modifier {
    if (!enabled || hazeState == null) return this
    // @Composable factory instead of Modifier.composed (see material3FrostedBackdrop).
    val glassAvailable = LocalGlassAvailable.current
    if (!glassAvailable) return this
    run {
        val cs = MaterialTheme.colorScheme
        val baseContainer = containerColor ?: cs.surfaceContainerLow
        val blurDp: Dp = if (liveBackdrop) {
            FrostedGlassMath.computeLiquidLiveBlurDp(blurStrength).dp
        } else {
            (FrostedGlassMath.computeBlurRadiusDp(blurStrength) * 0.65f).coerceIn(8f, 24f).dp
        }
        val clampedRefract = LiquidLightMath.clampRefractionStrength(refractionStrength)
        val displacementDp = if (liveBackdrop) {
            FrostedGlassMath.computeLiquidLiveDisplacementDp(clampedRefract)
        } else {
            8f + clampedRefract * 12f
        }
        val clampedChroma = (clampedRefract * 0.22f).coerceIn(0f, 0.22f)
        val roundedShape = (shape as? RoundedCornerShape) ?: RoundedCornerShape(24.dp)

        // CRITICAL for transparent wallpaper-backed launcher windows:
        // Use a balanced translucent backgroundColor so empty home-screen areas still have rich
        // optical glass depth while icons/widgets behind the surface refract cleanly in real time.
        val style = remember(baseContainer, tintAlpha, roundedShape, specularStrength, clampedChroma, clampedRefract, blurDp, displacementDp, liveBackdrop) { GlassStyle.regular.then {
            // Over live content keep the glass clear so what's behind shows through in colour.
            backgroundColor(
                baseContainer.copy(
                    alpha = if (liveBackdrop) (tintAlpha * 0.8f).coerceIn(0.04f, 0.16f) else (tintAlpha * 1.15f).coerceIn(0.14f, 0.36f),
                ),
            )
            tint(Color.White.copy(alpha = tintAlpha.coerceIn(0.08f, 0.26f)))
            shape(roundedShape)
            specularIntensity((specularStrength * 0.68f).coerceIn(0.15f, 1f))
            ambientResponse(0.45f)
            edgeSoftness(10.dp)
            surfaceProfile(SurfaceProfile.Squircle)
            chromaticAberrationStrength(clampedChroma)
            optics(
                GlassOptics(
                    refractionStrength = if (liveBackdrop) (0.45f + clampedRefract * 0.55f) else clampedRefract,
                    refractionDisplacement = displacementDp.dp,
                    blurRadius = OpticalSizeValue.Fixed(blurDp),
                    refractionDetailIntensity = 0f,
                ),
            )
        } }
        return this.hazeGlass(
            input = HazeInput.Backdrop(hazeState),
            style = style,
            performanceMode = HazePerformanceMode.Default,
        )
    }
}
