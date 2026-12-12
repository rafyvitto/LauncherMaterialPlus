package com.rafyvitto.MotoFoldcher.fold

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.util.LruCache
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.core.graphics.createBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.withContext
import kotlinx.coroutines.yield

/**
 * Lightweight immutable app descriptor without holding heavy Drawables or blocking the UI thread.
 */
@Immutable
data class AppInfo(
    val label: String,
    val packageName: String,
)

/**
 * High-performance asynchronous LRU icon bitmap cache (inspired by expressive-launcher's AppRepository).
 * Eliminates synchronous Drawable.toBitmap() calls on the main thread during LazyVerticalGrid scroll.
 */
@Stable
object AppIconCache {
    private const val MAX_CACHED_ICONS = 320
    private val cache = LruCache<String, ImageBitmap>(MAX_CACHED_ICONS)

    @OptIn(ExperimentalCoroutinesApi::class)
    private val dispatcher = Dispatchers.Default.limitedParallelism(2)

    fun getCached(packageName: String): ImageBitmap? = cache.get(packageName)

    suspend fun loadInstalledAppsFast(context: Context): List<AppInfo> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        pm.queryIntentActivities(intent, PackageManager.MATCH_ALL)
            .asSequence()
            .filter { it.activityInfo.packageName != context.packageName }
            .distinctBy { it.activityInfo.packageName }
            .map { info ->
                AppInfo(
                    label = info.loadLabel(pm).toString(),
                    packageName = info.activityInfo.packageName,
                )
            }
            .sortedBy { it.label.lowercase() }
            .toList()
    }

    suspend fun warmIconsInBackground(context: Context, apps: List<AppInfo>) {
        val pm = context.packageManager
        val iconPx = (context.resources.displayMetrics.density * 56f * 1.25f)
            .toInt()
            .coerceIn(96, 176)

        withContext(dispatcher) {
            for (app in apps) {
                if (cache.get(app.packageName) == null) {
                    runCatching {
                        val drawable = pm.getApplicationIcon(app.packageName)
                        val bmp = drawableToBitmap(drawable, iconPx)
                        cache.put(app.packageName, bmp.asImageBitmap())
                    }
                }
                yield()
            }
        }
    }

    suspend fun getOrLoad(context: Context, packageName: String): ImageBitmap? {
        cache.get(packageName)?.let { return it }
        return withContext(dispatcher) {
            cache.get(packageName)?.let { return@withContext it }
            runCatching {
                val pm = context.packageManager
                val drawable = pm.getApplicationIcon(packageName)
                val iconPx = (context.resources.displayMetrics.density * 56f * 1.25f)
                    .toInt()
                    .coerceIn(96, 176)
                val img = drawableToBitmap(drawable, iconPx).asImageBitmap()
                cache.put(packageName, img)
                img
            }.getOrNull()
        }
    }

    private fun drawableToBitmap(drawable: Drawable, sizePx: Int): Bitmap {
        val bitmap = createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, sizePx, sizePx)
        drawable.draw(canvas)
        return bitmap
    }
}

@Composable
fun rememberAppIconBitmap(packageName: String): ImageBitmap? {
    val context = LocalContext.current
    val initial = AppIconCache.getCached(packageName)
    val state by produceState(initialValue = initial, key1 = packageName) {
        if (value == null) {
            value = AppIconCache.getOrLoad(context, packageName)
        }
    }
    return state
}
