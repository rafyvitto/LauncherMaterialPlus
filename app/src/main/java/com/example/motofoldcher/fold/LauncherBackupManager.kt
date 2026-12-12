package com.rafyvitto.MotoFoldcher.fold

import android.app.WallpaperManager
import android.content.ComponentName
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import androidx.core.graphics.drawable.toBitmap
import com.rafyvitto.MotoFoldcher.ui.fold.LauncherWidgetController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.io.OutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

data class BackupSelection(
    val includeSettings: Boolean = true,
    val includeLayoutAndIcons: Boolean = true,
    val includeWidgets: Boolean = true,
    val includeWallpaper: Boolean = true,
)

data class BackupManifest(
    val version: Int = 1,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val deviceModel: String = "${Build.MANUFACTURER} ${Build.MODEL}".trim(),
    val isFoldable: Boolean = false,
    val hasSettings: Boolean = false,
    val hasLayoutAndIcons: Boolean = false,
    val hasWidgets: Boolean = false,
    val hasWallpaper: Boolean = false,
    val widgetCount: Int = 0,
    val wallpaperNote: String? = null,
)

data class BackupPayload(
    val manifest: BackupManifest,
    val settingsJson: JSONObject? = null,
    val layoutAndIconsJson: JSONObject? = null,
    val widgetsJson: JSONArray? = null,
    val wallpaperBytes: ByteArray? = null,
)

data class BackupCreateResult(
    val success: Boolean,
    val wallpaperCaptured: Boolean,
    val wallpaperSkippedReason: String? = null,
    val errorMessage: String? = null,
)

data class BackupRestoreResult(
    val restoredSettings: Boolean,
    val restoredLayout: Boolean,
    val restoredWidgetsCount: Int,
    val skippedWidgetsCount: Int,
    val restoredWallpaper: Boolean,
)

object LauncherBackupManager {

    private const val ENTRY_MANIFEST = "manifest.json"
    private const val ENTRY_SETTINGS = "settings.json"
    private const val ENTRY_LAYOUT_ICONS = "layout_icons.json"
    private const val ENTRY_WIDGETS = "widgets.json"
    private const val ENTRY_WALLPAPER = "wallpaper.png"

    fun encodeSettingsJson(settings: LauncherSettings): JSONObject = JSONObject().apply {
        put("coverColumns", settings.coverColumns)
        put("unfoldedColumns", settings.unfoldedColumns)
        put("homeLayout", settings.homeLayout.key)
        put("pageOrder", settings.pageOrder.key)
        put("dockMode", settings.dockMode.key)
        put("drawerLayout", settings.drawerLayout.key)
        put("transitionStyle", settings.transitionStyle.key)
        put("afterFold", settings.afterFold.key)
        put("trackHingeAngle", settings.trackHingeAngle)
        put("launcherStyle", settings.launcherStyle.key)
        put("darkTheme", settings.darkTheme.key)
        put("useDynamicColors", settings.useDynamicColors)
        put("accentColor", settings.accentColor.key)
        put("colorStyle", settings.colorStyle.key)
        put("wallpaperScrimAlpha", settings.wallpaperScrimAlpha.toDouble())
        put("showAtAGlance", settings.showAtAGlance)
        put("showAtAGlancePosture", settings.showAtAGlancePosture)
        put("showSearchBar", settings.showSearchBar)
        put("searchBarProvider", settings.searchBarProvider.key)
        put("searchBarPlacement", settings.searchBarPlacement.key)
        put("searchBarCornerStyle", settings.searchBarCornerStyle.key)
        put("searchBarLook", settings.searchBarLook.key)
        put("showSearchVoice", settings.showSearchVoice)
        put("showSearchLens", settings.showSearchLens)
        put("showSearchAppPair", settings.showSearchAppPair)
        put("showPageIndicator", settings.showPageIndicator)
        put("lockDesktop", settings.lockDesktop)
        put("showDock", settings.showDock)
        put("showDockBackground", settings.showDockBackground)
        put("coverDockSlots", settings.coverDockSlots)
        put("drawerShowSuggestions", settings.drawerShowSuggestions)
        put("drawerSearchAtBottom", settings.drawerSearchAtBottom)
        put("drawerShowFastScroller", settings.drawerShowFastScroller)
        put("drawerExpandedColumns", settings.drawerExpandedColumns)
        put("swipeDownAction", settings.swipeDownAction.key)
        put("doubleTapAction", settings.doubleTapAction.key)
        put("appPairFirstPkg", settings.appPairFirstPkg)
        put("appPairSecondPkg", settings.appPairSecondPkg)
    }

    fun applySettingsJson(base: LauncherSettings, json: JSONObject): LauncherSettings = base.copy(
        coverColumns = json.optInt("coverColumns", base.coverColumns).coerceIn(3, 5),
        unfoldedColumns = json.optInt("unfoldedColumns", base.unfoldedColumns).coerceIn(3, 5),
        homeLayout = FoldHomeLayout.fromKey(json.optString("homeLayout", base.homeLayout.key)),
        pageOrder = FoldPageOrder.fromKey(json.optString("pageOrder", base.pageOrder.key)),
        dockMode = FoldDockMode.fromKey(json.optString("dockMode", base.dockMode.key)),
        drawerLayout = FoldDrawerLayout.fromKey(json.optString("drawerLayout", base.drawerLayout.key)),
        transitionStyle = FoldTransitionStyle.fromKey(json.optString("transitionStyle", base.transitionStyle.key)),
        afterFold = FoldAfterFold.fromKey(json.optString("afterFold", base.afterFold.key)),
        trackHingeAngle = json.optBoolean("trackHingeAngle", base.trackHingeAngle),
        launcherStyle = LauncherStyle.fromKey(json.optString("launcherStyle", base.launcherStyle.key)),
        darkTheme = DarkThemeOption.fromKey(json.optString("darkTheme", base.darkTheme.key)),
        useDynamicColors = json.optBoolean("useDynamicColors", base.useDynamicColors),
        accentColor = AccentColorOption.fromKey(json.optString("accentColor", base.accentColor.key)),
        colorStyle = ColorStyleOption.fromKey(json.optString("colorStyle", base.colorStyle.key)),
        wallpaperScrimAlpha = json.optDouble("wallpaperScrimAlpha", base.wallpaperScrimAlpha.toDouble()).toFloat().coerceIn(0f, 0.85f),
        showAtAGlance = json.optBoolean("showAtAGlance", base.showAtAGlance),
        showAtAGlancePosture = json.optBoolean("showAtAGlancePosture", base.showAtAGlancePosture),
        showSearchBar = json.optBoolean("showSearchBar", base.showSearchBar),
        searchBarProvider = SearchBarProvider.fromKey(json.optString("searchBarProvider", base.searchBarProvider.key)),
        searchBarPlacement = SearchBarPlacement.fromKey(json.optString("searchBarPlacement", base.searchBarPlacement.key)),
        searchBarCornerStyle = SearchBarCornerStyle.fromKey(json.optString("searchBarCornerStyle", base.searchBarCornerStyle.key)),
        searchBarLook = SearchBarLook.fromKey(json.optString("searchBarLook", base.searchBarLook.key)),
        showSearchVoice = json.optBoolean("showSearchVoice", base.showSearchVoice),
        showSearchLens = json.optBoolean("showSearchLens", base.showSearchLens),
        showSearchAppPair = json.optBoolean("showSearchAppPair", base.showSearchAppPair),
        showPageIndicator = json.optBoolean("showPageIndicator", base.showPageIndicator),
        lockDesktop = json.optBoolean("lockDesktop", base.lockDesktop),
        showDock = json.optBoolean("showDock", base.showDock),
        showDockBackground = json.optBoolean("showDockBackground", base.showDockBackground),
        coverDockSlots = json.optInt("coverDockSlots", base.coverDockSlots).coerceIn(3, 5),
        drawerShowSuggestions = json.optBoolean("drawerShowSuggestions", base.drawerShowSuggestions),
        drawerSearchAtBottom = json.optBoolean("drawerSearchAtBottom", base.drawerSearchAtBottom),
        drawerShowFastScroller = json.optBoolean("drawerShowFastScroller", base.drawerShowFastScroller),
        drawerExpandedColumns = json.optInt("drawerExpandedColumns", base.drawerExpandedColumns).coerceIn(5, 8),
        swipeDownAction = SwipeDownAction.fromKey(json.optString("swipeDownAction", base.swipeDownAction.key)),
        doubleTapAction = DoubleTapAction.fromKey(json.optString("doubleTapAction", base.doubleTapAction.key)),
        appPairFirstPkg = json.optString("appPairFirstPkg", base.appPairFirstPkg),
        appPairSecondPkg = json.optString("appPairSecondPkg", base.appPairSecondPkg),
    )

    fun encodeLayoutAndIconsJson(settings: LauncherSettings): JSONObject = JSONObject().apply {
        put("iconShape", settings.iconShape.key)
        put("iconPackMode", settings.iconPackMode.key)
        put("customIconPackPackage", settings.customIconPackPackage)
        put("iconSizeDp", settings.iconSizeDp.toDouble())
        put("showLabels", settings.showLabels)
        put("dockPackages", JSONArray(settings.dockPackages))
        put("coverHomePackages", JSONArray(settings.coverHomePackages))
        put("unfoldedHomePackages", JSONArray(settings.unfoldedHomePackages))
        put("coverHomePages", JSONArray(settings.coverHomePages.map { JSONArray(it) }))
        put("unfoldedHomePages", JSONArray(settings.unfoldedHomePages.map { JSONArray(it) }))
        put("hiddenPackages", JSONArray(settings.hiddenPackages.toList()))
    }

    fun applyLayoutAndIconsJson(base: LauncherSettings, json: JSONObject): LauncherSettings {
        fun readList(key: String, fallback: List<String>): List<String> {
            val arr = json.optJSONArray(key) ?: return fallback
            return buildList {
                for (i in 0 until arr.length()) {
                    val v = arr.optString(i).trim()
                    if (v.isNotEmpty()) add(v)
                }
            }
        }
        fun readPages(pagesKey: String, flatKey: String, fallback: List<List<String>>): List<List<String>> {
            val pagesArr = json.optJSONArray(pagesKey)
            if (pagesArr != null) {
                val parsed = buildList {
                    for (i in 0 until pagesArr.length()) {
                        val inner = pagesArr.optJSONArray(i) ?: continue
                        val page = buildList {
                            for (j in 0 until inner.length()) {
                                val v = inner.optString(j).trim()
                                if (v.isNotEmpty()) add(v)
                            }
                        }
                        if (page.isNotEmpty()) add(page)
                    }
                }
                if (parsed.isNotEmpty()) return parsed
            }
            val flat = readList(flatKey, emptyList())
            return if (flat.isNotEmpty()) flat.chunked(12) else fallback
        }
        return base.copy(
            iconShape = IconShapeOption.fromKey(json.optString("iconShape", base.iconShape.key)),
            iconPackMode = IconPackOption.fromKey(json.optString("iconPackMode", base.iconPackMode.key)),
            customIconPackPackage = json.optString("customIconPackPackage", base.customIconPackPackage),
            iconSizeDp = json.optDouble("iconSizeDp", base.iconSizeDp.toDouble()).toFloat().coerceIn(40f, 68f),
            showLabels = json.optBoolean("showLabels", base.showLabels),
            dockPackages = readList("dockPackages", base.dockPackages),
            coverHomePages = readPages("coverHomePages", "coverHomePackages", base.coverHomePages),
            unfoldedHomePages = readPages("unfoldedHomePages", "unfoldedHomePackages", base.unfoldedHomePages),
            hiddenPackages = readList("hiddenPackages", base.hiddenPackages.toList()).toSet(),
        )
    }

    fun encodeWidgetsJson(widgets: List<PinnedWidgetEntry>): JSONArray = JSONArray().apply {
        widgets.forEach { entry ->
            put(
                JSONObject().apply {
                    put("appWidgetId", entry.appWidgetId)
                    put("providerComponent", entry.providerComponent)
                    put("label", entry.label)
                    put("heightDp", entry.heightDp)
                    put("paneIndex", entry.paneIndex)
                    put("spanFullWidth", entry.spanFullWidth)
                    put("pageIndex", entry.pageIndex)
                    put("placeAtBottom", entry.placeAtBottom)
                },
            )
        }
    }

    fun decodeWidgetsJson(arr: JSONArray): List<PinnedWidgetEntry> = buildList {
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val provider = obj.optString("providerComponent")
            if (provider.isBlank()) continue
            add(
                PinnedWidgetEntry(
                    appWidgetId = obj.optInt("appWidgetId", -1),
                    providerComponent = provider,
                    label = obj.optString("label", "Widget"),
                    heightDp = obj.optInt("heightDp", 180).coerceIn(96, 360),
                    paneIndex = obj.optInt("paneIndex", 0).coerceIn(0, 1),
                    spanFullWidth = obj.optBoolean("spanFullWidth", false),
                    pageIndex = obj.optInt("pageIndex", 0).coerceAtLeast(0),
                    placeAtBottom = obj.optBoolean("placeAtBottom", false),
                ),
            )
        }
    }

    fun writeBackupArchive(
        outputStream: OutputStream,
        payload: BackupPayload,
    ) {
        ZipOutputStream(outputStream).use { zip ->
            val manifestJson = JSONObject().apply {
                put("version", payload.manifest.version)
                put("createdAtMillis", payload.manifest.createdAtMillis)
                put("deviceModel", payload.manifest.deviceModel)
                put("isFoldable", payload.manifest.isFoldable)
                put("hasSettings", payload.settingsJson != null)
                put("hasLayoutAndIcons", payload.layoutAndIconsJson != null)
                put("hasWidgets", payload.widgetsJson != null)
                put("hasWallpaper", payload.wallpaperBytes != null)
                put("widgetCount", payload.widgetsJson?.length() ?: 0)
                payload.manifest.wallpaperNote?.let { put("wallpaperNote", it) }
            }
            zip.putNextEntry(ZipEntry(ENTRY_MANIFEST))
            zip.write(manifestJson.toString(2).toByteArray(Charsets.UTF_8))
            zip.closeEntry()

            payload.settingsJson?.let {
                zip.putNextEntry(ZipEntry(ENTRY_SETTINGS))
                zip.write(it.toString(2).toByteArray(Charsets.UTF_8))
                zip.closeEntry()
            }

            payload.layoutAndIconsJson?.let {
                zip.putNextEntry(ZipEntry(ENTRY_LAYOUT_ICONS))
                zip.write(it.toString(2).toByteArray(Charsets.UTF_8))
                zip.closeEntry()
            }

            payload.widgetsJson?.let {
                zip.putNextEntry(ZipEntry(ENTRY_WIDGETS))
                zip.write(it.toString(2).toByteArray(Charsets.UTF_8))
                zip.closeEntry()
            }

            payload.wallpaperBytes?.let { bytes ->
                zip.putNextEntry(ZipEntry(ENTRY_WALLPAPER))
                zip.write(bytes)
                zip.closeEntry()
            }
        }
    }

    fun readBackupArchive(inputStream: InputStream): BackupPayload? {
        var manifestJson: JSONObject? = null
        var settingsJson: JSONObject? = null
        var layoutJson: JSONObject? = null
        var widgetsJson: JSONArray? = null
        var wallpaperBytes: ByteArray? = null

        ZipInputStream(inputStream).use { zip ->
            var entry = zip.nextEntry
            while (entry != null) {
                if (!entry.isDirectory) {
                    val bytes = zip.readBytes()
                    when (entry.name) {
                        ENTRY_MANIFEST -> manifestJson = JSONObject(String(bytes, Charsets.UTF_8))
                        ENTRY_SETTINGS -> settingsJson = JSONObject(String(bytes, Charsets.UTF_8))
                        ENTRY_LAYOUT_ICONS -> layoutJson = JSONObject(String(bytes, Charsets.UTF_8))
                        ENTRY_WIDGETS -> widgetsJson = JSONArray(String(bytes, Charsets.UTF_8))
                        ENTRY_WALLPAPER -> wallpaperBytes = bytes
                    }
                }
                zip.closeEntry()
                entry = zip.nextEntry
            }
        }

        val mJson = manifestJson ?: if (settingsJson != null || layoutJson != null || widgetsJson != null) {
            JSONObject()
        } else {
            return null
        }

        val manifest = BackupManifest(
            version = mJson.optInt("version", 1),
            createdAtMillis = mJson.optLong("createdAtMillis", System.currentTimeMillis()),
            deviceModel = mJson.optString("deviceModel", "Unknown device"),
            isFoldable = mJson.optBoolean("isFoldable", false),
            hasSettings = settingsJson != null,
            hasLayoutAndIcons = layoutJson != null,
            hasWidgets = widgetsJson != null,
            hasWallpaper = wallpaperBytes != null,
            widgetCount = widgetsJson?.length() ?: mJson.optInt("widgetCount", 0),
            wallpaperNote = mJson.optString("wallpaperNote").takeIf { it.isNotBlank() },
        )

        return BackupPayload(
            manifest = manifest,
            settingsJson = settingsJson,
            layoutAndIconsJson = layoutJson,
            widgetsJson = widgetsJson,
            wallpaperBytes = wallpaperBytes,
        )
    }

    suspend fun createBackupToUri(
        context: Context,
        uri: Uri,
        settings: LauncherSettings,
        selection: BackupSelection,
        isFoldable: Boolean,
    ): BackupCreateResult = withContext(Dispatchers.IO) {
        try {
            var wallpaperBytes: ByteArray? = null
            var wallpaperNote: String? = null

            if (selection.includeWallpaper) {
                val wm = WallpaperManager.getInstance(context)
                if (wm.wallpaperInfo != null) {
                    wallpaperNote = "Live wallpaper active; static image skipped"
                } else {
                    try {
                        val drawable = wm.drawable
                        if (drawable != null) {
                            val rawBitmap = drawable.toBitmap()
                            val scaled = scaleDownBitmap(rawBitmap, maxSide = 2560)
                            val bos = ByteArrayOutputStream()
                            scaled.compress(Bitmap.CompressFormat.PNG, 95, bos)
                            wallpaperBytes = bos.toByteArray()
                        } else {
                            wallpaperNote = "System wallpaper unavailable"
                        }
                    } catch (_: SecurityException) {
                        wallpaperNote = "Wallpaper read restricted by Android storage permissions"
                    } catch (_: Exception) {
                        wallpaperNote = "Unable to capture system wallpaper"
                    }
                }
            }

            val payload = BackupPayload(
                manifest = BackupManifest(
                    isFoldable = isFoldable,
                    hasSettings = selection.includeSettings,
                    hasLayoutAndIcons = selection.includeLayoutAndIcons,
                    hasWidgets = selection.includeWidgets,
                    hasWallpaper = wallpaperBytes != null,
                    widgetCount = if (selection.includeWidgets) settings.pinnedWidgets.size else 0,
                    wallpaperNote = wallpaperNote,
                ),
                settingsJson = if (selection.includeSettings) encodeSettingsJson(settings) else null,
                layoutAndIconsJson = if (selection.includeLayoutAndIcons) encodeLayoutAndIconsJson(settings) else null,
                widgetsJson = if (selection.includeWidgets) encodeWidgetsJson(settings.pinnedWidgets) else null,
                wallpaperBytes = wallpaperBytes,
            )

            val os = context.contentResolver.openOutputStream(uri)
                ?: return@withContext BackupCreateResult(
                    success = false,
                    wallpaperCaptured = false,
                    errorMessage = "Could not open destination file",
                )
            os.use { writeBackupArchive(it, payload) }

            BackupCreateResult(
                success = true,
                wallpaperCaptured = wallpaperBytes != null,
                wallpaperSkippedReason = wallpaperNote,
            )
        } catch (e: Exception) {
            BackupCreateResult(
                success = false,
                wallpaperCaptured = false,
                errorMessage = e.message ?: "Backup failed",
            )
        }
    }

    suspend fun inspectBackupFromUri(context: Context, uri: Uri): BackupPayload? =
        withContext(Dispatchers.IO) {
            try {
                context.contentResolver.openInputStream(uri)?.use { readBackupArchive(it) }
            } catch (_: Exception) {
                null
            }
        }

    suspend fun restoreBackup(
        context: Context,
        currentSettings: LauncherSettings,
        payload: BackupPayload,
        selection: BackupSelection,
        widgetController: LauncherWidgetController,
    ): Pair<LauncherSettings, BackupRestoreResult> = withContext(Dispatchers.IO) {
        var updated = currentSettings
        var restoredSettings = false
        var restoredLayout = false
        var restoredWidgetsCount = 0
        var skippedWidgetsCount = 0
        var restoredWallpaper = false

        if (selection.includeSettings && payload.settingsJson != null) {
            updated = applySettingsJson(updated, payload.settingsJson)
            restoredSettings = true
        }

        if (selection.includeLayoutAndIcons && payload.layoutAndIconsJson != null) {
            updated = applyLayoutAndIconsJson(updated, payload.layoutAndIconsJson)
            restoredLayout = true
        }

        if (selection.includeWidgets && payload.widgetsJson != null) {
            // Clear existing host widget IDs before rebinding restored widgets
            updated.pinnedWidgets.forEach { widgetController.deleteId(it.appWidgetId) }
            val desiredWidgets = decodeWidgetsJson(payload.widgetsJson)
            val installed = try {
                widgetController.appWidgetManager.installedProviders.associateBy { it.provider }
            } catch (_: Exception) {
                emptyMap()
            }

            val rebound = mutableListOf<PinnedWidgetEntry>()
            for (entry in desiredWidgets) {
                val cn = ComponentName.unflattenFromString(entry.providerComponent)
                val info = cn?.let { installed[it] }
                if (info == null) {
                    skippedWidgetsCount++
                    continue
                }
                val newId = widgetController.allocateId()
                val bound = try {
                    widgetController.appWidgetManager.bindAppWidgetIdIfAllowed(newId, info.provider)
                } catch (_: SecurityException) {
                    false
                }
                if (bound) {
                    rebound.add(entry.copy(appWidgetId = newId))
                    restoredWidgetsCount++
                } else {
                    widgetController.deleteId(newId)
                    skippedWidgetsCount++
                }
            }
            updated = updated.copy(pinnedWidgets = rebound)
        }

        if (selection.includeWallpaper && payload.wallpaperBytes != null) {
            try {
                val bmp = BitmapFactory.decodeByteArray(
                    payload.wallpaperBytes,
                    0,
                    payload.wallpaperBytes.size,
                )
                if (bmp != null) {
                    WallpaperManager.getInstance(context).setBitmap(bmp)
                    restoredWallpaper = true
                }
            } catch (_: Exception) {
                restoredWallpaper = false
            }
        }

        updated to BackupRestoreResult(
            restoredSettings = restoredSettings,
            restoredLayout = restoredLayout,
            restoredWidgetsCount = restoredWidgetsCount,
            skippedWidgetsCount = skippedWidgetsCount,
            restoredWallpaper = restoredWallpaper,
        )
    }

    private fun scaleDownBitmap(bitmap: Bitmap, maxSide: Int): Bitmap {
        val w = bitmap.width
        val h = bitmap.height
        val longest = maxOf(w, h)
        if (longest <= maxSide) return bitmap
        val ratio = maxSide.toFloat() / longest.toFloat()
        return Bitmap.createScaledBitmap(
            bitmap,
            (w * ratio).toInt().coerceAtLeast(1),
            (h * ratio).toInt().coerceAtLeast(1),
            true,
        )
    }
}
