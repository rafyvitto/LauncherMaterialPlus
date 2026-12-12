package com.rafyvitto.MotoFoldcher.fold

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.Drawable
import android.os.Build
import android.util.LruCache
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.createBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.withContext
import kotlinx.coroutines.yield
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.util.concurrent.ConcurrentHashMap

/**
 * Lightweight immutable app descriptor without holding heavy Drawables or blocking the UI thread.
 */
@Immutable
data class AppInfo(
    val label: String,
    val packageName: String,
)

@Immutable
data class InstalledIconPack(
    val packageName: String,
    val label: String,
)

@Immutable
data class ResolvedAppIcon(
    val fullBitmap: ImageBitmap?,
    val monochromeBitmap: ImageBitmap?,
)

/**
 * High-performance asynchronous LRU icon bitmap cache with third-party Icon Pack & Android 13+ monochrome support.
 */
@Stable
object AppIconCache {
    private const val MAX_CACHED_ICONS = 380
    private val cache = LruCache<String, ResolvedAppIcon>(MAX_CACHED_ICONS)
    private val parsedPackFilters = ConcurrentHashMap<String, Map<String, String>>()

    @OptIn(ExperimentalCoroutinesApi::class)
    private val dispatcher = Dispatchers.Default.limitedParallelism(2)

    private fun cacheKey(packageName: String, packPkg: String): String =
        if (packPkg.isBlank()) packageName else "$packPkg::$packageName"

    fun getCached(packageName: String, customPackPkg: String = ""): ResolvedAppIcon? =
        cache.get(cacheKey(packageName, customPackPkg))

    suspend fun discoverInstalledIconPacks(context: Context): List<InstalledIconPack> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val themeActions = listOf(
            "org.adw.launcher.THEMES",
            "com.novalauncher.THEME",
            "com.anddoes.launcher.THEME",
        )
        themeActions
            .asSequence()
            .flatMap { action ->
                pm.queryIntentActivities(Intent(action), PackageManager.MATCH_ALL).asSequence()
            }
            .map { info ->
                InstalledIconPack(
                    packageName = info.activityInfo.packageName,
                    label = info.loadLabel(pm).toString(),
                )
            }
            .distinctBy { it.packageName }
            .sortedBy { it.label.lowercase() }
            .toList()
    }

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

    suspend fun warmIconsInBackground(
        context: Context,
        apps: List<AppInfo>,
        customPackPkg: String = "",
    ) {
        val pm = context.packageManager
        val iconPx = (context.resources.displayMetrics.density * 56f * 1.25f)
            .toInt()
            .coerceIn(96, 176)

        withContext(dispatcher) {
            for (app in apps) {
                val key = cacheKey(app.packageName, customPackPkg)
                if (cache.get(key) == null) {
                    runCatching {
                        val resolved = resolveIconForApp(context, pm, app.packageName, customPackPkg, iconPx)
                        cache.put(key, resolved)
                    }
                }
                yield()
            }
        }
    }

    suspend fun getOrLoad(
        context: Context,
        packageName: String,
        customPackPkg: String = "",
    ): ResolvedAppIcon? {
        val key = cacheKey(packageName, customPackPkg)
        cache.get(key)?.let { return it }
        return withContext(dispatcher) {
            cache.get(key)?.let { return@withContext it }
            runCatching {
                val pm = context.packageManager
                val iconPx = (context.resources.displayMetrics.density * 56f * 1.25f)
                    .toInt()
                    .coerceIn(96, 176)
                val resolved = resolveIconForApp(context, pm, packageName, customPackPkg, iconPx)
                cache.put(key, resolved)
                resolved
            }.getOrNull()
        }
    }

    private fun resolveIconForApp(
        context: Context,
        pm: PackageManager,
        packageName: String,
        customPackPkg: String,
        iconPx: Int,
    ): ResolvedAppIcon {
        val packDrawable = if (customPackPkg.isNotBlank()) {
            loadFromIconPack(pm, packageName, customPackPkg)
        } else {
            null
        }
        val sysDrawable = packDrawable ?: pm.getApplicationIcon(packageName)
        val full = drawableToBitmap(sysDrawable, iconPx).asImageBitmap()
        val mono = if (packDrawable == null) {
            extractMonochromeBitmap(sysDrawable, iconPx)?.asImageBitmap()
        } else {
            null
        }
        return ResolvedAppIcon(fullBitmap = full, monochromeBitmap = mono)
    }

    private fun extractMonochromeBitmap(drawable: Drawable, sizePx: Int): Bitmap? {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && drawable is AdaptiveIconDrawable) {
            val mono = drawable.monochrome
            if (mono != null) {
                val copy = mono.constantState?.newDrawable()?.mutate() ?: mono.mutate()
                copy.colorFilter = PorterDuffColorFilter(Color.WHITE, PorterDuff.Mode.SRC_IN)
                return drawableToBitmap(copy, sizePx)
            }
        }
        return null
    }

    private fun loadFromIconPack(
        pm: PackageManager,
        targetPkg: String,
        packPkg: String,
    ): Drawable? {
        return runCatching {
            val packRes = pm.getResourcesForApplication(packPkg)
            val map = parsedPackFilters.getOrPut(packPkg) {
                parseAppFilter(packRes, packPkg)
            }
            val launchIntent = pm.getLaunchIntentForPackage(targetPkg)
            val component: ComponentName? = launchIntent?.component
            val drawableName = component?.let { map["ComponentInfo{${it.packageName}/${it.className}}"] }
                ?: map.entries.firstOrNull { it.key.startsWith("ComponentInfo{$targetPkg/") }?.value
                ?: return null
            val resId = packRes.getIdentifier(drawableName, "drawable", packPkg)
            if (resId != 0) ResourcesCompat.getDrawable(packRes, resId, null) else null
        }.getOrNull()
    }

    private fun parseAppFilter(res: Resources, packPkg: String): Map<String, String> {
        val mapping = HashMap<String, String>()
        val xmlResId = res.getIdentifier("appfilter", "xml", packPkg)
        if (xmlResId != 0) {
            val parser = res.getXml(xmlResId)
            readAppFilterXml(parser, mapping)
            return mapping
        }
        runCatching {
            res.assets.open("appfilter.xml").use { input ->
                val factory = XmlPullParserFactory.newInstance()
                val parser = factory.newPullParser()
                parser.setInput(input, "UTF-8")
                readAppFilterXml(parser, mapping)
            }
        }
        return mapping
    }

    private fun readAppFilterXml(parser: XmlPullParser, mapping: MutableMap<String, String>) {
        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            if (event == XmlPullParser.START_TAG && parser.name == "item") {
                val component = parser.getAttributeValue(null, "component")
                val drawable = parser.getAttributeValue(null, "drawable")
                if (!component.isNullOrBlank() && !drawable.isNullOrBlank()) {
                    mapping[component] = drawable
                }
            }
            event = parser.next()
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
fun rememberResolvedAppIcon(
    packageName: String,
    customPackPkg: String = "",
): ResolvedAppIcon? {
    val context = LocalContext.current
    val initial = AppIconCache.getCached(packageName, customPackPkg)
    val state by produceState(initialValue = initial, key1 = packageName, key2 = customPackPkg) {
        if (value == null) {
            value = AppIconCache.getOrLoad(context, packageName, customPackPkg)
        }
    }
    return state
}

@Composable
fun rememberAppIconBitmap(
    packageName: String,
    customPackPkg: String = "",
): ImageBitmap? = rememberResolvedAppIcon(packageName, customPackPkg)?.fullBitmap
