package com.rafyvitto.MotoFoldcher.fold

import android.app.WallpaperManager
import android.content.ComponentName
import android.content.Context
import android.database.sqlite.SQLiteDatabase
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
import org.w3c.dom.Element
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.InputStream
import java.io.OutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
import javax.xml.parsers.DocumentBuilderFactory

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
        put("dockSurfaceStyle", settings.dockSurfaceStyle.key)
        put("dockBackgroundColor", settings.dockBackgroundColor.key)
        put("dockBackgroundAlpha", settings.dockBackgroundAlpha.toDouble())
        put("drawerShowSuggestions", settings.drawerShowSuggestions)
        put("drawerSearchAtBottom", settings.drawerSearchAtBottom)
        put("drawerShowFastScroller", settings.drawerShowFastScroller)
        put("drawerExpandedColumns", settings.drawerExpandedColumns)
        put("drawerSurfaceStyle", settings.drawerSurfaceStyle.key)
        put("drawerBackgroundColor", settings.drawerBackgroundColor.key)
        put("drawerBackgroundAlpha", settings.drawerBackgroundAlpha.toDouble())
        put("swipeUpAction", settings.swipeUpAction.key)
        put("swipeDownAction", settings.swipeDownAction.key)
        put("doubleTapAction", settings.doubleTapAction.key)
        put("homeButtonAction", settings.homeButtonAction.key)
        put("swipeUpAnywhere", settings.swipeUpAnywhere)
        put("gestureSensitivity", settings.gestureSensitivity.toDouble())
        put("appPairFirstPkg", settings.appPairFirstPkg)
        put("appPairSecondPkg", settings.appPairSecondPkg)
        put("homeSwipeAnimation", settings.homeSwipeAnimation.key)
        put("wallpaperDepthEffect", settings.wallpaperDepthEffect)
        put("wallpaperTopShadow", settings.wallpaperTopShadow)
        put("wallpaperTopShadowStrength", settings.wallpaperTopShadowStrength.toDouble())
        put("popupShowWallpaper", settings.popupShowWallpaper)
        put("popupShowWidgets", settings.popupShowWidgets)
        put("popupShowHomeSettings", settings.popupShowHomeSettings)
        put("popupShowAppDrawer", settings.popupShowAppDrawer)
        put("popupShowLockLayout", settings.popupShowLockLayout)
        put("popupShowFoldableSettings", settings.popupShowFoldableSettings)
        put("widgetCornerRadiusDp", settings.widgetCornerRadiusDp.toDouble())
        put("widgetPaddingDp", settings.widgetPaddingDp.toDouble())
        put("widgetShowBackground", settings.widgetShowBackground)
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
        dockSurfaceStyle = SurfaceStyleOption.fromKey(json.optString("dockSurfaceStyle", base.dockSurfaceStyle.key)),
        dockBackgroundColor = SurfaceTintOption.fromKey(json.optString("dockBackgroundColor", base.dockBackgroundColor.key)),
        dockBackgroundAlpha = json.optDouble("dockBackgroundAlpha", base.dockBackgroundAlpha.toDouble()).toFloat().coerceIn(0.15f, 1f),
        drawerShowSuggestions = json.optBoolean("drawerShowSuggestions", base.drawerShowSuggestions),
        drawerSearchAtBottom = json.optBoolean("drawerSearchAtBottom", base.drawerSearchAtBottom),
        drawerShowFastScroller = json.optBoolean("drawerShowFastScroller", base.drawerShowFastScroller),
        drawerExpandedColumns = json.optInt("drawerExpandedColumns", base.drawerExpandedColumns).coerceIn(5, 8),
        drawerSurfaceStyle = SurfaceStyleOption.fromKey(json.optString("drawerSurfaceStyle", base.drawerSurfaceStyle.key)),
        drawerBackgroundColor = SurfaceTintOption.fromKey(json.optString("drawerBackgroundColor", base.drawerBackgroundColor.key)),
        drawerBackgroundAlpha = json.optDouble("drawerBackgroundAlpha", base.drawerBackgroundAlpha.toDouble()).toFloat().coerceIn(0.25f, 1f),
        swipeUpAction = SwipeUpAction.fromKey(json.optString("swipeUpAction", base.swipeUpAction.key)),
        swipeDownAction = SwipeDownAction.fromKey(json.optString("swipeDownAction", base.swipeDownAction.key)),
        doubleTapAction = DoubleTapAction.fromKey(json.optString("doubleTapAction", base.doubleTapAction.key)),
        homeButtonAction = HomeButtonAction.fromKey(json.optString("homeButtonAction", base.homeButtonAction.key)),
        swipeUpAnywhere = json.optBoolean("swipeUpAnywhere", base.swipeUpAnywhere),
        gestureSensitivity = json.optDouble("gestureSensitivity", base.gestureSensitivity.toDouble()).toFloat().coerceIn(0.6f, 1.6f),
        appPairFirstPkg = json.optString("appPairFirstPkg", base.appPairFirstPkg),
        appPairSecondPkg = json.optString("appPairSecondPkg", base.appPairSecondPkg),
        homeSwipeAnimation = HomeSwipeAnimation.fromKey(json.optString("homeSwipeAnimation", base.homeSwipeAnimation.key)),
        wallpaperDepthEffect = json.optBoolean("wallpaperDepthEffect", base.wallpaperDepthEffect),
        wallpaperTopShadow = json.optBoolean("wallpaperTopShadow", base.wallpaperTopShadow),
        wallpaperTopShadowStrength = json.optDouble("wallpaperTopShadowStrength", base.wallpaperTopShadowStrength.toDouble()).toFloat().coerceIn(0.15f, 0.85f),
        popupShowWallpaper = json.optBoolean("popupShowWallpaper", base.popupShowWallpaper),
        popupShowWidgets = json.optBoolean("popupShowWidgets", base.popupShowWidgets),
        popupShowHomeSettings = json.optBoolean("popupShowHomeSettings", base.popupShowHomeSettings),
        popupShowAppDrawer = json.optBoolean("popupShowAppDrawer", base.popupShowAppDrawer),
        popupShowLockLayout = json.optBoolean("popupShowLockLayout", base.popupShowLockLayout),
        popupShowFoldableSettings = json.optBoolean("popupShowFoldableSettings", base.popupShowFoldableSettings),
        widgetCornerRadiusDp = json.optDouble("widgetCornerRadiusDp", base.widgetCornerRadiusDp.toDouble()).toFloat().coerceIn(0f, 32f),
        widgetPaddingDp = json.optDouble("widgetPaddingDp", base.widgetPaddingDp.toDouble()).toFloat().coerceIn(0f, 16f),
        widgetShowBackground = json.optBoolean("widgetShowBackground", base.widgetShowBackground),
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
        fun readDockSlots(key: String, fallback: List<String>): List<String> {
            val arr = json.optJSONArray(key) ?: return fallback
            val raw = List(arr.length()) { i -> arr.optString(i).trim() }
            return HotseatLogic.normalizeSlots(raw, maxSlots = 8)
        }
        return base.copy(
            iconShape = IconShapeOption.fromKey(json.optString("iconShape", base.iconShape.key)),
            iconPackMode = IconPackOption.fromKey(json.optString("iconPackMode", base.iconPackMode.key)),
            customIconPackPackage = json.optString("customIconPackPackage", base.customIconPackPackage),
            iconSizeDp = json.optDouble("iconSizeDp", base.iconSizeDp.toDouble()).toFloat().coerceIn(40f, 68f),
            showLabels = json.optBoolean("showLabels", base.showLabels),
            dockPackages = readDockSlots("dockPackages", base.dockPackages),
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
                    put("spanCols", entry.spanCols)
                    put("spanRows", entry.spanRows)
                },
            )
        }
    }

    fun decodeWidgetsJson(arr: JSONArray): List<PinnedWidgetEntry> = buildList {
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val provider = obj.optString("providerComponent")
            if (provider.isBlank()) continue
            val h = obj.optInt("heightDp", 180).coerceIn(72, 520)
            add(
                PinnedWidgetEntry(
                    appWidgetId = obj.optInt("appWidgetId", -1),
                    providerComponent = provider,
                    label = obj.optString("label", "Widget"),
                    heightDp = h,
                    paneIndex = obj.optInt("paneIndex", 0).coerceIn(0, 1),
                    spanFullWidth = obj.optBoolean("spanFullWidth", false),
                    pageIndex = obj.optInt("pageIndex", 0).coerceAtLeast(0),
                    placeAtBottom = obj.optBoolean("placeAtBottom", false),
                    spanCols = obj.optInt("spanCols", 4).coerceIn(1, 8),
                    spanRows = obj.optInt("spanRows", ((h + 40) / 88).coerceIn(1, 5)).coerceIn(1, 5),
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

    fun readBackupArchive(
        inputStream: InputStream,
        cacheDir: File? = null,
    ): BackupPayload? {
        var manifestJson: JSONObject? = null
        var settingsJson: JSONObject? = null
        var layoutJson: JSONObject? = null
        var widgetsJson: JSONArray? = null
        var wallpaperBytes: ByteArray? = null

        // Fallback buffers for official Lawnchair (.lawnchair) backup archives
        var lawnchairPrefsXml: ByteArray? = null
        var lawnchairDbBytes: ByteArray? = null
        var isOfficialLawnchairArchive = false

        ZipInputStream(inputStream).use { zip ->
            var entry = zip.nextEntry
            while (entry != null) {
                if (!entry.isDirectory) {
                    val baseName = entry.name.substringAfterLast('/').lowercase()
                    val bytes = zip.readBytes()
                    when {
                        baseName == ENTRY_MANIFEST -> {
                            runCatching { manifestJson = JSONObject(String(bytes, Charsets.UTF_8)) }
                        }
                        baseName == ENTRY_SETTINGS -> {
                            runCatching { settingsJson = JSONObject(String(bytes, Charsets.UTF_8)) }
                        }
                        baseName == ENTRY_LAYOUT_ICONS -> {
                            runCatching { layoutJson = JSONObject(String(bytes, Charsets.UTF_8)) }
                        }
                        baseName == ENTRY_WIDGETS -> {
                            runCatching { widgetsJson = JSONArray(String(bytes, Charsets.UTF_8)) }
                        }
                        baseName == ENTRY_WALLPAPER || baseName.startsWith("wallpaper") -> {
                            if (bytes.isNotEmpty()) wallpaperBytes = bytes
                        }
                        baseName == "lcbkp" || baseName.endsWith(".pb") -> {
                            isOfficialLawnchairArchive = true
                        }
                        baseName.endsWith(".xml") && (baseName.contains("pref") || baseName.contains("lawnchair")) -> {
                            isOfficialLawnchairArchive = true
                            lawnchairPrefsXml = bytes
                        }
                        baseName.endsWith(".db") && baseName.contains("launcher") -> {
                            isOfficialLawnchairArchive = true
                            lawnchairDbBytes = bytes
                        }
                    }
                }
                zip.closeEntry()
                entry = zip.nextEntry
            }
        }

        // Convert official Lawnchair XML preferences & SQLite launcher.db into MotoFoldcher JSON payload
        if (settingsJson == null && lawnchairPrefsXml != null) {
            val (parsedSettings, parsedIcons) = parseOfficialLawnchairPrefsXml(lawnchairPrefsXml!!)
            if (parsedSettings.length() > 0) settingsJson = parsedSettings
            if (layoutJson == null && parsedIcons.length() > 0) layoutJson = parsedIcons
        }

        if (lawnchairDbBytes != null && cacheDir != null && (layoutJson == null || widgetsJson == null)) {
            val (dbLayout, dbWidgets) = parseOfficialLawnchairDatabase(lawnchairDbBytes!!, cacheDir)
            if (dbLayout != null) {
                if (layoutJson == null) {
                    layoutJson = dbLayout
                } else {
                    dbLayout.keys().forEach { k ->
                        if (!layoutJson!!.has(k)) layoutJson!!.put(k, dbLayout.get(k))
                    }
                }
            }
            if (widgetsJson == null && dbWidgets != null && dbWidgets.length() > 0) {
                widgetsJson = dbWidgets
            }
        }

        val hasAnyData = manifestJson != null ||
            settingsJson != null ||
            layoutJson != null ||
            widgetsJson != null ||
            wallpaperBytes != null
        if (!hasAnyData) return null

        val mJson = manifestJson ?: JSONObject()
        val defaultModel = if (isOfficialLawnchairArchive) "Lawnchair backup" else "MotoFoldcher backup"

        val manifest = BackupManifest(
            version = mJson.optInt("version", 1),
            createdAtMillis = mJson.optLong("createdAtMillis", System.currentTimeMillis()),
            deviceModel = mJson.optString("deviceModel").ifBlank { defaultModel },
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

    private fun parseOfficialLawnchairPrefsXml(xmlBytes: ByteArray): Pair<JSONObject, JSONObject> {
        val settingsObj = JSONObject()
        val layoutObj = JSONObject()
        runCatching {
            val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder()
                .parse(ByteArrayInputStream(xmlBytes))
            val nodes = doc.documentElement?.childNodes ?: return settingsObj to layoutObj
            for (i in 0 until nodes.length) {
                val el = nodes.item(i) as? Element ?: continue
                val tag = el.tagName
                val name = el.getAttribute("name").orEmpty()
                val valueAttr = el.getAttribute("value").takeIf { it.isNotEmpty() }
                when (tag) {
                    "int" -> {
                        val v = valueAttr?.toIntOrNull()
                        if (v != null) {
                            when {
                                name.contains("workspaceColumns", true) || name == "pref_workspaceColumns" ->
                                    settingsObj.put("coverColumns", v.coerceIn(3, 5))
                                name.contains("dockColumns", true) || name == "pref_hotseatColumns" ->
                                    settingsObj.put("coverDockSlots", v.coerceIn(3, 5))
                                name.contains("drawerColumns", true) ->
                                    settingsObj.put("drawerExpandedColumns", v.coerceIn(5, 8))
                            }
                        }
                    }
                    "boolean" -> {
                        val b = valueAttr?.toBooleanStrictOrNull()
                        if (b != null) {
                            when {
                                name.contains("showIconLabels", true) || name.contains("hideAppLabels", true) ->
                                    layoutObj.put("showLabels", if (name.contains("hide", true)) !b else b)
                                name.contains("lockDesktop", true) ->
                                    settingsObj.put("lockDesktop", b)
                                name.contains("dockSearchBar", true) || name.contains("showSearchBar", true) ->
                                    settingsObj.put("showSearchBar", b)
                                name.contains("showDock", true) ->
                                    settingsObj.put("showDock", b)
                                name.contains("smartspace", true) || name.contains("atAGlance", true) ->
                                    settingsObj.put("showAtAGlance", b)
                                name.contains("suggestions", true) ->
                                    settingsObj.put("drawerShowSuggestions", b)
                            }
                        }
                    }
                    "string" -> {
                        val text = el.textContent.orEmpty().trim().lowercase()
                        when {
                            name.contains("themeChoice", true) || name.contains("darkTheme", true) -> {
                                val themeKey = when {
                                    text.contains("dark") -> DarkThemeOption.DARK.key
                                    text.contains("light") -> DarkThemeOption.LIGHT.key
                                    else -> DarkThemeOption.SYSTEM.key
                                }
                                settingsObj.put("darkTheme", themeKey)
                            }
                            name.contains("iconShape", true) -> {
                                val shapeKey = when {
                                    text.contains("circle") -> IconShapeOption.CIRCLE.key
                                    text.contains("squircle") -> IconShapeOption.SQUIRCLE.key
                                    text.contains("rounded") -> IconShapeOption.ROUNDED_SQUARE.key
                                    else -> IconShapeOption.ROUNDED_SQUARE.key
                                }
                                layoutObj.put("iconShape", shapeKey)
                            }
                        }
                    }
                }
            }
        }
        return settingsObj to layoutObj
    }

    private fun parseOfficialLawnchairDatabase(
        dbBytes: ByteArray,
        cacheDir: File,
    ): Pair<JSONObject?, JSONArray?> {
        val tempFile = File(cacheDir, "lc_restore_${System.currentTimeMillis()}.db")
        return try {
            tempFile.writeBytes(dbBytes)
            val db = SQLiteDatabase.openDatabase(tempFile.absolutePath, null, SQLiteDatabase.OPEN_READONLY)
            val pagesMap = sortedMapOf<Int, MutableList<String>>()
            val dockList = mutableListOf<String>()
            val widgetsArr = JSONArray()

            db.use { sqlite ->
                val cursor = sqlite.rawQuery(
                    "SELECT container, screen, cellX, cellY, intent, appWidgetProvider, spanY FROM favorites ORDER BY screen ASC, cellY ASC, cellX ASC",
                    null,
                )
                cursor.use { c ->
                    while (c.moveToNext()) {
                        val container = c.getInt(0)
                        val screen = c.getInt(1).coerceAtLeast(0)
                        val intentStr = if (c.isNull(4)) null else c.getString(4)
                        val widgetProvider = if (c.isNull(5)) null else c.getString(5)
                        val spanY = if (c.isNull(6)) 2 else c.getInt(6).coerceIn(1, 5)

                        if (!widgetProvider.isNullOrBlank()) {
                            widgetsArr.put(
                                JSONObject().apply {
                                    put("appWidgetId", -1)
                                    put("providerComponent", widgetProvider)
                                    put("label", widgetProvider.substringAfterLast('.').ifBlank { "Widget" })
                                    put("heightDp", (spanY * 80).coerceIn(110, 320))
                                    put("paneIndex", screen % 2)
                                    put("spanFullWidth", false)
                                    put("pageIndex", screen)
                                    put("placeAtBottom", false)
                                },
                            )
                        } else if (!intentStr.isNullOrBlank()) {
                            val pkg = extractPackageFromIntentUri(intentStr)
                            if (!pkg.isNullOrBlank()) {
                                if (container == -101) {
                                    if (!dockList.contains(pkg)) dockList.add(pkg)
                                } else if (container == -100) {
                                    val list = pagesMap.getOrPut(screen) { mutableListOf() }
                                    if (!list.contains(pkg)) list.add(pkg)
                                }
                            }
                        }
                    }
                }
            }

            val layoutObj = if (pagesMap.isNotEmpty() || dockList.isNotEmpty()) {
                val pages = pagesMap.values.filter { it.isNotEmpty() }
                JSONObject().apply {
                    if (dockList.isNotEmpty()) put("dockPackages", JSONArray(dockList))
                    if (pages.isNotEmpty()) {
                        put("coverHomePages", JSONArray(pages.map { JSONArray(it) }))
                        put("unfoldedHomePages", JSONArray(pages.map { JSONArray(it) }))
                    }
                }
            } else {
                null
            }
            layoutObj to widgetsArr.takeIf { it.length() > 0 }
        } catch (_: Exception) {
            null to null
        } finally {
            runCatching { tempFile.delete() }
        }
    }

    private fun extractPackageFromIntentUri(intentUri: String): String? {
        val compMatch = Regex("component=([^/;\"]+/)").find(intentUri)
        if (compMatch != null) {
            return compMatch.groupValues[1].removeSuffix("/")
        }
        val pkgMatch = Regex("package=([^;\"]+)").find(intentUri)
        if (pkgMatch != null) {
            return pkgMatch.groupValues[1]
        }
        return null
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
                context.contentResolver.openInputStream(uri)?.use {
                    readBackupArchive(it, cacheDir = context.cacheDir)
                }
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
        var updated = currentSettings.copy(hasCompletedOnboarding = true)
        var restoredSettings = false
        var restoredLayout = false
        var restoredWidgetsCount = 0
        var skippedWidgetsCount = 0
        var restoredWallpaper = false

        if (selection.includeSettings && payload.settingsJson != null) {
            updated = applySettingsJson(updated, payload.settingsJson).copy(hasCompletedOnboarding = true)
            restoredSettings = true
        }

        if (selection.includeLayoutAndIcons && payload.layoutAndIconsJson != null) {
            updated = applyLayoutAndIconsJson(updated, payload.layoutAndIconsJson).copy(hasCompletedOnboarding = true)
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
                    val friendlyLabel = runCatching { info.loadLabel(context.packageManager) }
                        .getOrNull()
                        ?.takeIf { it.isNotBlank() }
                        ?: entry.label
                    rebound.add(entry.copy(appWidgetId = newId, label = friendlyLabel))
                    restoredWidgetsCount++
                } else {
                    widgetController.deleteId(newId)
                    skippedWidgetsCount++
                }
            }
            updated = updated.copy(pinnedWidgets = rebound.distinctBy { it.appWidgetId })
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
