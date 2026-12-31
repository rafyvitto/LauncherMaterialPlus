package com.rafyvitto.MotoFoldcher.fold

import android.app.WallpaperManager
import android.appwidget.AppWidgetProviderInfo
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.database.sqlite.SQLiteDatabase
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Process
import androidx.core.graphics.drawable.toBitmap
import com.rafyvitto.MotoFoldcher.BuildConfig
import com.rafyvitto.MotoFoldcher.ui.fold.LauncherWidgetController
import com.rafyvitto.MotoFoldcher.ui.theme.WallpaperFrostCache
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

/** A restored widget whose provider is installed but requires `ACTION_APPWIDGET_BIND` user approval. */
data class PendingWidgetBind(
    val appWidgetId: Int,
    val providerInfo: AppWidgetProviderInfo,
    val entry: PinnedWidgetEntry,
)

data class BackupRestoreResult(
    val restoredSettings: Boolean,
    val restoredLayout: Boolean,
    val restoredWidgetsCount: Int,
    val skippedWidgetsCount: Int,
    val restoredWallpaper: Boolean,
    val pendingWidgetBinds: List<PendingWidgetBind> = emptyList(),
    val missingProviderWidgetsCount: Int = 0,
)

/** Lightweight pure-Kotlin descriptor for deterministic JVM-testable widget provider matching. */
data class WidgetProviderCandidate(
    val packageName: String,
    val className: String,
    val label: String = "",
)

/**
 * Pure 3-tier AppWidget provider resolver & non-foldable layout normalizer used during
 * MotoFoldcher / Lawnchair `.lawnchair` backup restoration.
 */
object WidgetProviderMatcher {

    /**
     * Parses a flattened Android component string (e.g. `com.pkg/.MyWidget` or
     * `com.pkg/com.pkg.sub.MyWidget`) into `(packageName, fullClassName)`.
     */
    fun normalizeComponent(raw: String): Pair<String, String>? {
        val trimmed = raw.trim()
        val slash = trimmed.indexOf('/')
        if (slash <= 0 || slash >= trimmed.lastIndex) return null
        val pkg = trimmed.substring(0, slash).trim()
        val rawCls = trimmed.substring(slash + 1).trim()
        if (pkg.isEmpty() || rawCls.isEmpty()) return null
        val fullCls = if (rawCls.startsWith(".")) "$pkg$rawCls" else rawCls
        return pkg to fullCls
    }

    /**
     * Resolves a backed-up widget provider string against installed providers on the target device:
     * 1. Exact normalized `packageName` + `className` match.
     * 2. Same `packageName` + matching simple class name (handles refactors across Android/app versions).
     * 3. Same `packageName` + matching label or single exposed provider in that package.
     */
    fun matchProvider(
        desiredProvider: String,
        desiredLabel: String,
        candidates: List<WidgetProviderCandidate>,
    ): WidgetProviderCandidate? {
        val (pkg, fullCls) = normalizeComponent(desiredProvider) ?: return null
        val samePkg = candidates.filter { it.packageName.equals(pkg, ignoreCase = true) }
        if (samePkg.isEmpty()) return null

        // Tier 1: exact normalized class name
        samePkg.firstOrNull { it.className.equals(fullCls, ignoreCase = true) }?.let { return it }

        // Tier 2: simple class name match within the same package (e.g. moved subpackage)
        val desiredSimple = fullCls.substringAfterLast('.')
        if (desiredSimple.isNotBlank()) {
            samePkg.firstOrNull {
                it.className.substringAfterLast('.').equals(desiredSimple, ignoreCase = true)
            }?.let { return it }
        }

        // Tier 3: same package label match or unique provider fallback
        val cleanLabel = desiredLabel.trim()
        if (cleanLabel.isNotBlank() && !cleanLabel.equals("Widget", ignoreCase = true)) {
            samePkg.firstOrNull { c ->
                c.label.isNotBlank() && (
                    c.label.equals(cleanLabel, ignoreCase = true) ||
                        c.label.contains(cleanLabel, ignoreCase = true) ||
                        cleanLabel.contains(c.label, ignoreCase = true)
                    )
            }?.let { return it }
        }

        return if (samePkg.size == 1) samePkg.first() else null
    }

    /**
     * On non-foldable phones (e.g., Galaxy S20, OnePlus 13R), ensures widgets restored from a
     * foldable backup (`isUnfolded = true`) are promoted to `isUnfolded = false` so they are
     * never hidden by `widgetsForScreen(isLargeScreen = false)`.
     */
    fun normalizeWidgetsForDevice(
        widgets: List<PinnedWidgetEntry>,
        isFoldable: Boolean,
    ): List<PinnedWidgetEntry> {
        if (isFoldable || widgets.isEmpty()) return widgets
        val cover = widgets.filter { !it.isUnfolded }
        if (cover.isNotEmpty()) return cover
        return widgets.map { it.copy(isUnfolded = false) }
    }

    /**
     * On non-foldable phones, promotes unfolded-only folders to cover (`isUnfolded = false`) so
     * folders backed up from a foldable inner screen still appear cleanly.
     */
    fun normalizeFoldersForDevice(
        folders: List<HomeFolderEntry>,
        isFoldable: Boolean,
    ): List<HomeFolderEntry> {
        if (isFoldable || folders.isEmpty()) return folders
        val cover = folders.filter { !it.isUnfolded }
        if (cover.isNotEmpty()) return cover
        return folders.map { it.copy(isUnfolded = false) }
    }
}

object LauncherBackupManager {

    private const val ENTRY_MANIFEST = "manifest.json"
    private const val ENTRY_SETTINGS = "settings.json"
    private const val ENTRY_LAYOUT_ICONS = "layout_icons.json"
    private const val ENTRY_WIDGETS = "widgets.json"
    private const val ENTRY_WALLPAPER = "wallpaper.png"

    fun encodeSettingsJson(settings: LauncherSettings): JSONObject = JSONObject().apply {
        put("coverColumns", settings.coverColumns)
        put("unfoldedColumns", settings.unfoldedColumns)
        put("coverRows", settings.coverRows)
        put("unfoldedRows", settings.unfoldedRows)
        put("homeLayout", settings.homeLayout.key)
        put("pageOrder", settings.pageOrder.key)
        put("dockMode", settings.dockMode.key)
        put("drawerLayout", settings.drawerLayout.key)
        put("transitionStyle", settings.transitionStyle.key)
        put("foldAnimationSpeed", settings.foldAnimationSpeed.toDouble())
        put("flexStandByEnabled", settings.flexStandByEnabled)
        put("flexStandByShowSeconds", settings.flexStandByShowSeconds)
        put("flexStandByMode", settings.flexStandByMode.key)
        put("flexStandByScene", settings.flexStandByScene.key)
        put("flexStandByClockStyle", settings.flexStandByClockStyle.key)
        put("phoneStandByAutoChargingLandscape", settings.phoneStandByAutoChargingLandscape)
        put("afterFold", settings.afterFold.key)
        put("trackHingeAngle", settings.trackHingeAngle)
        put("launcherStyle", settings.launcherStyle.key)
        put("glassOpacity", settings.glassOpacity.toDouble())
        put("glassBlurStrength", settings.glassBlurStrength.toDouble())
        put("glassHighlightStrength", settings.glassHighlightStrength.toDouble())
        put("liquidSensorLighting", settings.liquidSensorLighting)
        put("liquidRefractionStrength", settings.liquidRefractionStrength.toDouble())
        put("frostedReduceTransparency", settings.frostedReduceTransparency)
        put("glassSettingsScreen", settings.glassSettingsScreen)
        put("auroraRimGlow", settings.auroraRimGlow.toDouble())
        put("drawerRememberScroll", settings.drawerRememberScroll)
        put("drawerShowScrollBar", settings.drawerShowScrollBar)
        put("drawerIconScale", settings.drawerIconScale.toDouble())
        put("dockIconScale", settings.dockIconScale.toDouble())
        put("dockSidePaddingDp", settings.dockSidePaddingDp.toDouble())
        put("dockVerticalPaddingDp", settings.dockVerticalPaddingDp.toDouble())
        put("searchBarSidePaddingDp", settings.searchBarSidePaddingDp.toDouble())
        put("searchBarVerticalPaddingDp", settings.searchBarVerticalPaddingDp.toDouble())
        put("drawerCategorized", settings.drawerCategorized)
        put("homeInfiniteScroll", settings.homeInfiniteScroll)
        put("appDrawerEnabled", settings.appDrawerEnabled)
        put("wallpaperScrolls", settings.wallpaperScrolls)
        put("widgetRoundCorners", settings.widgetRoundCorners)
        put("taskbarShape", settings.taskbarShape.key)
        put("taskbarShowBackground", settings.taskbarShowBackground)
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
        put("enableGoogleFeed", settings.enableGoogleFeed)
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
        put("twoFingerSwipeUpAction", settings.twoFingerSwipeUpAction.key)
        put("twoFingerSwipeDownAction", settings.twoFingerSwipeDownAction.key)
        put("swipeDownAction", settings.swipeDownAction.key)
        put("doubleTapAction", settings.doubleTapAction.key)
        put("homeButtonAction", settings.homeButtonAction.key)
        put("swipeUpAnywhere", settings.swipeUpAnywhere)
        put("gestureSensitivity", settings.gestureSensitivity.toDouble())
        put("appPairFirstPkg", settings.appPairFirstPkg)
        put("appPairSecondPkg", settings.appPairSecondPkg)
        put("unfoldedDrawerPagesRows", settings.unfoldedDrawerPagesRows)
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
        put("popupShowEditHomeScreen", settings.popupShowEditHomeScreen)
        put("defaultHomePageIndex", settings.defaultHomePageIndex)
        put("widgetCornerRadiusDp", settings.widgetCornerRadiusDp.toDouble())
        put("widgetPaddingDp", settings.widgetPaddingDp.toDouble())
        put("widgetSpacingDp", settings.widgetSpacingDp.toDouble())
        put("widgetShowBackground", settings.widgetShowBackground)
        put("folderPopupMode", settings.folderPopupMode.key)
        put("folderAutoSize", settings.folderAutoSize)
        put("folderOpenAnimation", settings.folderOpenAnimation.key)
        put("drawerTransitionAnimation", settings.drawerTransitionAnimation.key)
        put("popupMenuAnimation", settings.popupMenuAnimation.key)
        put("appOpenAnimation", settings.appOpenAnimation.key)
        put("taskbarShowAppDrawer", settings.taskbarShowAppDrawer)
        put("taskbarDrawerTransitionAnimation", settings.taskbarDrawerTransitionAnimation.key)
    }

    fun applySettingsJson(base: LauncherSettings, json: JSONObject): LauncherSettings = base.copy(
        coverColumns = json.optInt("coverColumns", base.coverColumns).coerceIn(3, 6),
        unfoldedColumns = json.optInt("unfoldedColumns", base.unfoldedColumns).coerceIn(3, 6),
        coverRows = json.optInt("coverRows", base.coverRows).coerceIn(4, 10),
        unfoldedRows = json.optInt("unfoldedRows", base.unfoldedRows).coerceIn(4, 10),
        homeLayout = FoldHomeLayout.fromKey(json.optString("homeLayout", base.homeLayout.key)),
        pageOrder = FoldPageOrder.fromKey(json.optString("pageOrder", base.pageOrder.key)),
        dockMode = FoldDockMode.fromKey(json.optString("dockMode", base.dockMode.key)),
        drawerLayout = FoldDrawerLayout.fromKey(json.optString("drawerLayout", base.drawerLayout.key)),
        transitionStyle = FoldTransitionStyle.fromKey(json.optString("transitionStyle", base.transitionStyle.key)),
        foldAnimationSpeed = json.optDouble("foldAnimationSpeed", base.foldAnimationSpeed.toDouble())
            .toFloat()
            .coerceIn(FoldTunables.MIN_ANIMATION_SPEED, FoldTunables.MAX_ANIMATION_SPEED),
        flexStandByEnabled = json.optBoolean("flexStandByEnabled", base.flexStandByEnabled),
        flexStandByShowSeconds = json.optBoolean("flexStandByShowSeconds", base.flexStandByShowSeconds),
        flexStandByMode = FlexStandByMode.fromKey(json.optString("flexStandByMode", base.flexStandByMode.key)),
        flexStandByScene = FlexStandByScene.fromKey(json.optString("flexStandByScene", base.flexStandByScene.key)),
        flexStandByClockStyle = FlexStandByClockStyle.fromKey(json.optString("flexStandByClockStyle", base.flexStandByClockStyle.key)),
        phoneStandByAutoChargingLandscape = json.optBoolean(
            "phoneStandByAutoChargingLandscape",
            base.phoneStandByAutoChargingLandscape,
        ),
        afterFold = FoldAfterFold.fromKey(json.optString("afterFold", base.afterFold.key)),
        trackHingeAngle = json.optBoolean("trackHingeAngle", base.trackHingeAngle),
        launcherStyle = LauncherStyle.fromKey(json.optString("launcherStyle", base.launcherStyle.key)),
        glassOpacity = json.optDouble("glassOpacity", base.glassOpacity.toDouble()).toFloat().coerceIn(0.15f, 0.88f),
        glassBlurStrength = json.optDouble("glassBlurStrength", base.glassBlurStrength.toDouble()).toFloat().coerceIn(0f, 1f),
        glassHighlightStrength = json.optDouble("glassHighlightStrength", base.glassHighlightStrength.toDouble()).toFloat().coerceIn(0f, 1.4f),
        liquidSensorLighting = json.optBoolean("liquidSensorLighting", base.liquidSensorLighting),
        liquidRefractionStrength = json.optDouble("liquidRefractionStrength", base.liquidRefractionStrength.toDouble()).toFloat().coerceIn(0f, 1f),
        frostedReduceTransparency = json.optBoolean("frostedReduceTransparency", base.frostedReduceTransparency),
        glassSettingsScreen = json.optBoolean("glassSettingsScreen", base.glassSettingsScreen),
        auroraRimGlow = json.optDouble("auroraRimGlow", base.auroraRimGlow.toDouble()).toFloat().coerceIn(0f, 1.2f),
        drawerRememberScroll = json.optBoolean("drawerRememberScroll", base.drawerRememberScroll),
        drawerShowScrollBar = json.optBoolean("drawerShowScrollBar", base.drawerShowScrollBar),
        drawerIconScale = json.optDouble("drawerIconScale", base.drawerIconScale.toDouble()).toFloat().coerceIn(0.8f, 1.3f),
        dockIconScale = json.optDouble("dockIconScale", base.dockIconScale.toDouble()).toFloat().coerceIn(0.8f, 1.3f),
        dockSidePaddingDp = json.optDouble("dockSidePaddingDp", base.dockSidePaddingDp.toDouble()).toFloat().coerceIn(0f, 48f),
        dockVerticalPaddingDp = json.optDouble("dockVerticalPaddingDp", base.dockVerticalPaddingDp.toDouble()).toFloat().coerceIn(0f, 16f),
        searchBarSidePaddingDp = json.optDouble("searchBarSidePaddingDp", base.searchBarSidePaddingDp.toDouble()).toFloat().coerceIn(0f, 48f),
        searchBarVerticalPaddingDp = json.optDouble("searchBarVerticalPaddingDp", base.searchBarVerticalPaddingDp.toDouble()).toFloat().coerceIn(0f, 24f),
        drawerCategorized = json.optBoolean("drawerCategorized", base.drawerCategorized),
        homeInfiniteScroll = json.optBoolean("homeInfiniteScroll", base.homeInfiniteScroll),
        appDrawerEnabled = json.optBoolean("appDrawerEnabled", base.appDrawerEnabled),
        wallpaperScrolls = json.optBoolean("wallpaperScrolls", base.wallpaperScrolls),
        widgetRoundCorners = json.optBoolean("widgetRoundCorners", base.widgetRoundCorners),
        taskbarShape = TaskbarShape.fromKey(json.optString("taskbarShape", base.taskbarShape.key)),
        taskbarShowBackground = json.optBoolean("taskbarShowBackground", base.taskbarShowBackground),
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
        enableGoogleFeed = json.optBoolean("enableGoogleFeed", base.enableGoogleFeed),
        showPageIndicator = json.optBoolean("showPageIndicator", base.showPageIndicator),
        lockDesktop = json.optBoolean("lockDesktop", base.lockDesktop),
        showDock = json.optBoolean("showDock", base.showDock),
        showDockBackground = json.optBoolean("showDockBackground", base.showDockBackground),
        coverDockSlots = json.optInt("coverDockSlots", base.coverDockSlots).coerceIn(3, 7),
        dockSurfaceStyle = SurfaceStyleOption.fromKey(json.optString("dockSurfaceStyle", base.dockSurfaceStyle.key)),
        dockBackgroundColor = SurfaceTintOption.fromKey(json.optString("dockBackgroundColor", base.dockBackgroundColor.key)),
        dockBackgroundAlpha = json.optDouble("dockBackgroundAlpha", base.dockBackgroundAlpha.toDouble()).toFloat().coerceIn(0.15f, 1f),
        drawerShowSuggestions = json.optBoolean("drawerShowSuggestions", base.drawerShowSuggestions),
        drawerSearchAtBottom = json.optBoolean("drawerSearchAtBottom", base.drawerSearchAtBottom),
        drawerShowFastScroller = json.optBoolean("drawerShowFastScroller", base.drawerShowFastScroller),
        drawerExpandedColumns = json.optInt("drawerExpandedColumns", base.drawerExpandedColumns).coerceIn(5, 8),
        drawerSurfaceStyle = SurfaceStyleOption.fromKey(json.optString("drawerSurfaceStyle", base.drawerSurfaceStyle.key)),
        drawerBackgroundColor = SurfaceTintOption.fromKey(json.optString("drawerBackgroundColor", base.drawerBackgroundColor.key)),
        drawerBackgroundAlpha = json.optDouble("drawerBackgroundAlpha", base.drawerBackgroundAlpha.toDouble()).toFloat().coerceIn(0.05f, 1f),
        swipeUpAction = SwipeUpAction.fromKey(json.optString("swipeUpAction", base.swipeUpAction.key)),
        twoFingerSwipeUpAction = SwipeUpAction.fromKey(json.optString("twoFingerSwipeUpAction", base.twoFingerSwipeUpAction.key)),
        twoFingerSwipeDownAction = SwipeUpAction.fromKey(json.optString("twoFingerSwipeDownAction", base.twoFingerSwipeDownAction.key)),
        swipeDownAction = SwipeDownAction.fromKey(json.optString("swipeDownAction", base.swipeDownAction.key)),
        doubleTapAction = DoubleTapAction.fromKey(json.optString("doubleTapAction", base.doubleTapAction.key)),
        homeButtonAction = HomeButtonAction.fromKey(json.optString("homeButtonAction", base.homeButtonAction.key)),
        swipeUpAnywhere = json.optBoolean("swipeUpAnywhere", base.swipeUpAnywhere),
        gestureSensitivity = json.optDouble("gestureSensitivity", base.gestureSensitivity.toDouble()).toFloat().coerceIn(0.6f, 1.6f),
        appPairFirstPkg = json.optString("appPairFirstPkg", base.appPairFirstPkg),
        appPairSecondPkg = json.optString("appPairSecondPkg", base.appPairSecondPkg),
        unfoldedDrawerPagesRows = json.optInt("unfoldedDrawerPagesRows", base.unfoldedDrawerPagesRows).coerceIn(3, 7),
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
        popupShowEditHomeScreen = json.optBoolean("popupShowEditHomeScreen", base.popupShowEditHomeScreen),
        defaultHomePageIndex = json.optInt("defaultHomePageIndex", base.defaultHomePageIndex).coerceAtLeast(0),
        widgetCornerRadiusDp = json.optDouble("widgetCornerRadiusDp", base.widgetCornerRadiusDp.toDouble()).toFloat().coerceIn(0f, 32f),
        widgetPaddingDp = json.optDouble("widgetPaddingDp", base.widgetPaddingDp.toDouble()).toFloat().coerceIn(0f, 20f),
        widgetSpacingDp = json.optDouble("widgetSpacingDp", base.widgetSpacingDp.toDouble()).toFloat().coerceIn(0f, 28f),
        widgetShowBackground = json.optBoolean("widgetShowBackground", base.widgetShowBackground),
        folderPopupMode = FolderPopupMode.fromKey(json.optString("folderPopupMode", base.folderPopupMode.key)),
        folderAutoSize = json.optBoolean("folderAutoSize", base.folderAutoSize),
        folderOpenAnimation = FolderOpenAnimation.fromKey(json.optString("folderOpenAnimation", base.folderOpenAnimation.key)),
        drawerTransitionAnimation = DrawerTransitionAnimation.fromKey(json.optString("drawerTransitionAnimation", base.drawerTransitionAnimation.key)),
        popupMenuAnimation = PopupMenuAnimation.fromKey(json.optString("popupMenuAnimation", base.popupMenuAnimation.key)),
        appOpenAnimation = AppOpenAnimation.fromKey(json.optString("appOpenAnimation", base.appOpenAnimation.key)),
        taskbarShowAppDrawer = json.optBoolean("taskbarShowAppDrawer", base.taskbarShowAppDrawer),
        taskbarDrawerTransitionAnimation = DrawerTransitionAnimation.fromKey(json.optString("taskbarDrawerTransitionAnimation", base.taskbarDrawerTransitionAnimation.key)),
    )

    fun encodeLayoutAndIconsJson(settings: LauncherSettings): JSONObject = JSONObject().apply {
        put("iconShape", settings.iconShape.key)
        put("iconPackMode", settings.iconPackMode.key)
        put("customIconPackPackage", settings.customIconPackPackage)
        put("iconSizeDp", settings.iconSizeDp.toDouble())
        put("showLabels", settings.showLabels)
        put("dockPackages", JSONArray(settings.dockPackages))
        put("unfoldedDockPackages", JSONArray(settings.unfoldedDockPackages))
        put("coverHomePackages", JSONArray(settings.coverHomePackages))
        put("unfoldedHomePackages", JSONArray(settings.unfoldedHomePackages))
        put("coverHomePages", JSONArray(settings.coverHomePages.map { JSONArray(it) }))
        put("unfoldedHomePages", JSONArray(settings.unfoldedHomePages.map { JSONArray(it) }))
        fun foldersJson(folders: List<HomeFolderEntry>) = JSONArray().apply {
            folders.forEach { folder ->
                put(
                    JSONObject().apply {
                        put("id", folder.id)
                        put("title", folder.title)
                        put("pageIndex", folder.pageIndex)
                        put("packages", JSONArray(folder.packages))
                        put("isUnfolded", folder.isUnfolded)
                        put("coverMode", folder.coverMode)
                        put("swipeUpAction", folder.swipeUpAction)
                        put("swipeDownAction", folder.swipeDownAction)
                        put("previewGrid", folder.previewGrid.key)
                        folder.parentId?.let { put("parentId", it) }
                        if (folder.positionInParent >= 0) put("positionInParent", folder.positionInParent)
                        if (folder.large) put("large", true)
                    },
                )
            }
        }
        put("homeFolders", foldersJson(settings.homeFolders))
        put("drawerFolders", foldersJson(settings.drawerFolders))
        put("nestedFolders", foldersJson(settings.nestedFolders))
        put("notificationPreviews", settings.notificationPreviews)
        put("drawerSortMode", settings.drawerSortMode.key)
        put("drawerOrder", JSONArray(settings.drawerOrder))
        put("hiddenPackages", JSONArray(settings.hiddenPackages.toList()))
        if (settings.customAppLabels.isNotEmpty()) {
            put("customAppLabels", JSONObject(settings.customAppLabels))
        }
        if (settings.customAppIcons.isNotEmpty()) {
            put("customAppIcons", JSONObject(settings.customAppIcons))
        }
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
                val parsed = mutableListOf<List<String>>()
                for (i in 0 until pagesArr.length()) {
                    val inner = pagesArr.optJSONArray(i) ?: continue
                    // Empty strings are free-placement gaps (empty Home grid cells); only trailing ones are dropped.
                    val page = buildList {
                        for (j in 0 until inner.length()) {
                            add(inner.optString(j).trim())
                        }
                    }.dropLastWhile { it.isEmpty() }
                    parsed.add(page)
                }
                while (parsed.size > 1 && parsed.last().isEmpty()) {
                    parsed.removeAt(parsed.lastIndex)
                }
                if (parsed.any { it.isNotEmpty() }) return parsed.toList()
            }
            val flat = readList(flatKey, emptyList())
            return if (flat.isNotEmpty()) flat.chunked(12) else fallback
        }
        fun readDockSlots(key: String, fallback: List<String>): List<String> {
            val arr = json.optJSONArray(key) ?: return fallback
            val raw = List(arr.length()) { i -> arr.optString(i).trim() }
            return HotseatLogic.normalizeSlots(raw, maxSlots = 8)
        }
        /** [allowEmpty]: Home and nested folders may hold only sub-folders. */
        fun readFolders(key: String, fallback: List<HomeFolderEntry>, allowEmpty: Boolean = false): List<HomeFolderEntry> {
            val arr = json.optJSONArray(key) ?: return fallback
            return buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val id = obj.optString("id").ifBlank { "folder_$i" }
                    val title = obj.optString("title").ifBlank { "Folder" }
                    val page = obj.optInt("pageIndex", 0).coerceAtLeast(0)
                    val pkgArr = obj.optJSONArray("packages") ?: continue
                    val pkgs = buildList {
                        for (j in 0 until pkgArr.length()) {
                            val p = pkgArr.optString(j).trim()
                            if (p.isNotEmpty()) add(p)
                        }
                    }.distinct()
                    if (pkgs.isNotEmpty() || allowEmpty) {
                        add(
                            HomeFolderEntry(
                                id = id,
                                title = title,
                                pageIndex = page,
                                packages = pkgs,
                                isUnfolded = obj.optBoolean("isUnfolded", false),
                                coverMode = obj.optBoolean("coverMode", false),
                                swipeUpAction = HomeFolderEntry.sanitizeGesture(obj.optInt("swipeUpAction", FolderGesture.NONE)),
                                swipeDownAction = HomeFolderEntry.sanitizeGesture(obj.optInt("swipeDownAction", FolderGesture.NONE)),
                                previewGrid = FolderPreviewGrid.fromKey(obj.optString("previewGrid", FolderPreviewGrid.GRID_2X2.key)),
                                parentId = obj.optString("parentId").trim().takeIf { it.isNotEmpty() && it != id },
                                positionInParent = obj.optInt("positionInParent", -1).coerceAtLeast(-1),
                                large = obj.optBoolean("large", false),
                            ),
                        )
                    }
                }
            }
        }
        fun readStringMap(key: String, fallback: Map<String, String>): Map<String, String> {
            val obj = json.optJSONObject(key) ?: return fallback
            val out = LinkedHashMap<String, String>()
            val keys = obj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                val v = obj.optString(k).trim()
                if (k.isNotBlank() && v.isNotEmpty()) out[k] = v
            }
            return out
        }
        return base.copy(
            iconShape = IconShapeOption.fromKey(json.optString("iconShape", base.iconShape.key)),
            iconPackMode = IconPackOption.fromKey(json.optString("iconPackMode", base.iconPackMode.key)),
            customIconPackPackage = json.optString("customIconPackPackage", base.customIconPackPackage),
            iconSizeDp = json.optDouble("iconSizeDp", base.iconSizeDp.toDouble()).toFloat().coerceIn(40f, 68f),
            showLabels = json.optBoolean("showLabels", base.showLabels),
            dockPackages = readDockSlots("dockPackages", base.dockPackages),
            unfoldedDockPackages = readDockSlots("unfoldedDockPackages", readDockSlots("dockPackages", base.unfoldedDockPackages)),
            coverHomePages = readPages("coverHomePages", "coverHomePackages", base.coverHomePages),
            unfoldedHomePages = readPages("unfoldedHomePages", "unfoldedHomePackages", base.unfoldedHomePages),
            homeFolders = readFolders("homeFolders", base.homeFolders, allowEmpty = true),
            drawerFolders = readFolders("drawerFolders", base.drawerFolders),
            nestedFolders = readFolders("nestedFolders", base.nestedFolders, allowEmpty = true),
            notificationPreviews = json.optBoolean("notificationPreviews", base.notificationPreviews),
        drawerSortMode = DrawerSortMode.fromKey(json.optString("drawerSortMode", base.drawerSortMode.key)),
        drawerOrder = readList("drawerOrder", base.drawerOrder),
            hiddenPackages = readList("hiddenPackages", base.hiddenPackages.toList()).toSet(),
            customAppLabels = readStringMap("customAppLabels", base.customAppLabels),
            customAppIcons = readStringMap("customAppIcons", base.customAppIcons),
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
                    put("offsetXFraction", entry.offsetXFraction.toDouble())
                    put("offsetYFraction", entry.offsetYFraction.toDouble())
                    put("isUnfolded", entry.isUnfolded)
                    if (entry.stackId.isNotBlank()) {
                        put("stackId", entry.stackId)
                        put("stackOrder", entry.stackOrder)
                    }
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
            val offX = obj.optDouble("offsetXFraction", 0.0).toFloat().coerceIn(0f, 1f)
            val rawOffY = obj.optDouble("offsetYFraction", -1.0).toFloat()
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
                    offsetXFraction = offX,
                    offsetYFraction = if (rawOffY < 0f) -1f else rawOffY.coerceIn(0f, 1f),
                    isUnfolded = obj.optBoolean("isUnfolded", false),
                    stackId = obj.optString("stackId", "").trim(),
                    stackOrder = obj.optInt("stackOrder", 0).coerceAtLeast(0),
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
        val lawnchairDbCandidates = mutableListOf<Pair<String, ByteArray>>()
        val lawnchairDbSidecars = mutableMapOf<String, ByteArray>()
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
                        baseName.endsWith(".db") && !baseName.contains("icon") -> {
                            isOfficialLawnchairArchive = true
                            lawnchairDbCandidates.add(baseName to bytes)
                        }
                        (baseName.endsWith(".db-wal") || baseName.endsWith(".db-shm")) && !baseName.contains("icon") -> {
                            isOfficialLawnchairArchive = true
                            lawnchairDbSidecars[baseName] = bytes
                        }
                    }
                }
                zip.closeEntry()
                entry = zip.nextEntry
            }
        }

        // Convert official Lawnchair XML preferences & SQLite launcher*.db into MotoFoldcher JSON payload
        if (settingsJson == null && lawnchairPrefsXml != null) {
            val (parsedSettings, parsedIcons) = parseOfficialLawnchairPrefsXml(lawnchairPrefsXml!!)
            if (parsedSettings.length() > 0) settingsJson = parsedSettings
            if (layoutJson == null && parsedIcons.length() > 0) layoutJson = parsedIcons
        }

        if (lawnchairDbCandidates.isNotEmpty() && cacheDir != null) {
            // Inspect all candidate SQLite DBs (e.g. launcher.db, launcher_4_by_5.db, launcher_6_by_5.db)
            // and pick the one with the richest favorites table (giving extra weight to widgets).
            val bestParsed = lawnchairDbCandidates
                .mapNotNull { (dbName, dbBytes) ->
                    parseOfficialLawnchairDatabase(
                        dbBytes = dbBytes,
                        walBytes = lawnchairDbSidecars["$dbName-wal"],
                        shmBytes = lawnchairDbSidecars["$dbName-shm"],
                        cacheDir = cacheDir,
                    )
                }
                .maxByOrNull { it.totalItems + (it.widgetsJson?.length() ?: 0) * 3 }

            if (bestParsed != null) {
                if (bestParsed.layoutJson != null) {
                    if (layoutJson == null) {
                        layoutJson = bestParsed.layoutJson
                    } else {
                        bestParsed.layoutJson.keys().forEach { k ->
                            layoutJson!!.put(k, bestParsed.layoutJson.get(k))
                        }
                    }
                }
                if (widgetsJson == null && bestParsed.widgetsJson != null && bestParsed.widgetsJson.length() > 0) {
                    widgetsJson = bestParsed.widgetsJson
                }
            }
        }

        val hasAnyData = manifestJson != null ||
            settingsJson != null ||
            layoutJson != null ||
            widgetsJson != null ||
            wallpaperBytes != null
        if (!hasAnyData) return null

        val mJson = manifestJson ?: JSONObject()
        val defaultModel = if (isOfficialLawnchairArchive) "Lawnchair backup" else "LauncherMaterialPlus backup"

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
                                    settingsObj.put("coverColumns", v.coerceIn(3, 6))
                                name.contains("dockColumns", true) || name == "pref_hotseatColumns" ->
                                    settingsObj.put("coverDockSlots", v.coerceIn(3, 7))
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

    private data class ParsedLawnchairDb(
        val layoutJson: JSONObject?,
        val widgetsJson: JSONArray?,
        val totalItems: Int,
    )

    private data class FolderMeta(
        val id: Int,
        val title: String,
        val container: Int,
        val screen: Int,
        val cellX: Int,
        val cellY: Int,
    )

    private data class WidgetRow(
        val screen: Int,
        val cellX: Int,
        val cellY: Int,
        val spanX: Int,
        val spanY: Int,
        val provider: String,
    )

    private fun parseOfficialLawnchairDatabase(
        dbBytes: ByteArray,
        walBytes: ByteArray? = null,
        shmBytes: ByteArray? = null,
        cacheDir: File,
    ): ParsedLawnchairDb? {
        val tempFile = File(cacheDir, "lc_restore_${System.nanoTime()}.db")
        val tempWal = File("${tempFile.absolutePath}-wal")
        val tempShm = File("${tempFile.absolutePath}-shm")
        return try {
            tempFile.writeBytes(dbBytes)
            if (walBytes != null && walBytes.isNotEmpty()) tempWal.writeBytes(walBytes)
            if (shmBytes != null && shmBytes.isNotEmpty()) tempShm.writeBytes(shmBytes)
            val db = SQLiteDatabase.openDatabase(tempFile.absolutePath, null, SQLiteDatabase.OPEN_READONLY)
            val workspaceAppsByScreen = sortedMapOf<Int, MutableList<Pair<Int, String>>>()
            val dockSlots = MutableList(8) { "" }
            val dockOverflow = mutableListOf<String>()
            val foldersById = linkedMapOf<Int, FolderMeta>()
            val folderChildren = linkedMapOf<Int, MutableList<Pair<Int, String>>>()
            val widgetRows = mutableListOf<WidgetRow>()
            var totalItems = 0

            db.use { sqlite ->
                val cursor = sqlite.rawQuery("SELECT * FROM favorites", null)
                cursor.use { c ->
                    val colId = c.getColumnIndex("_id")
                    val colTitle = c.getColumnIndex("title")
                    val colItemType = c.getColumnIndex("itemType")
                    val colContainer = c.getColumnIndex("container")
                    val colScreen = c.getColumnIndex("screen")
                    val colCellX = c.getColumnIndex("cellX")
                    val colCellY = c.getColumnIndex("cellY")
                    val colSpanX = c.getColumnIndex("spanX")
                    val colSpanY = c.getColumnIndex("spanY")
                    val colRank = c.getColumnIndex("rank")
                    val colIntent = c.getColumnIndex("intent")
                    val colWidgetProvider = c.getColumnIndex("appWidgetProvider")

                    while (c.moveToNext()) {
                        val rowId = if (colId >= 0 && !c.isNull(colId)) c.getInt(colId) else -1
                        val title = if (colTitle >= 0 && !c.isNull(colTitle)) c.getString(colTitle).orEmpty().trim() else ""
                        val itemType = if (colItemType >= 0 && !c.isNull(colItemType)) c.getInt(colItemType) else 0
                        val container = if (colContainer >= 0 && !c.isNull(colContainer)) c.getInt(colContainer) else -100
                        val screen = if (colScreen >= 0 && !c.isNull(colScreen)) c.getInt(colScreen).coerceAtLeast(0) else 0
                        val cellX = if (colCellX >= 0 && !c.isNull(colCellX)) c.getInt(colCellX).coerceAtLeast(0) else 0
                        val cellY = if (colCellY >= 0 && !c.isNull(colCellY)) c.getInt(colCellY).coerceAtLeast(0) else 0
                        val spanX = if (colSpanX >= 0 && !c.isNull(colSpanX)) c.getInt(colSpanX).coerceIn(1, 8) else 4
                        val spanY = if (colSpanY >= 0 && !c.isNull(colSpanY)) c.getInt(colSpanY).coerceIn(1, 5) else 2
                        val rank = if (colRank >= 0 && !c.isNull(colRank)) c.getInt(colRank).coerceAtLeast(0) else (cellY * 10 + cellX)
                        val intentStr = if (colIntent >= 0 && !c.isNull(colIntent)) c.getString(colIntent) else null
                        val widgetProvider = if (colWidgetProvider >= 0 && !c.isNull(colWidgetProvider)) c.getString(colWidgetProvider) else null

                        when {
                            // 1. AppWidget (itemType == 4 or 5 custom widget, or non-blank appWidgetProvider)
                            !widgetProvider.isNullOrBlank() || itemType == 4 || itemType == 5 -> {
                                val cleanedProvider = widgetProvider?.trim().orEmpty()
                                if (cleanedProvider.isNotEmpty()) {
                                    widgetRows.add(WidgetRow(screen, cellX, cellY, spanX, spanY, cleanedProvider))
                                    totalItems++
                                }
                            }

                            // 2. Folder (itemType == 2)
                            itemType == 2 && rowId > 0 -> {
                                foldersById[rowId] = FolderMeta(
                                    id = rowId,
                                    title = title.ifBlank { "Folder" },
                                    container = container,
                                    screen = screen,
                                    cellX = cellX,
                                    cellY = cellY,
                                )
                                totalItems++
                            }

                            // 3. App or Shortcut (workspace, hotseat/dock, or inside a folder)
                            !intentStr.isNullOrBlank() -> {
                                val pkg = extractPackageFromIntentUri(intentStr)
                                if (!pkg.isNullOrBlank()) {
                                    totalItems++
                                    when {
                                        container == -101 -> {
                                            // Hotseat / Dock: Launcher3 stores hotseat slot in `screen` (0..7)
                                            val slot = screen.coerceIn(0, 7)
                                            if (dockSlots[slot].isEmpty() && !dockSlots.contains(pkg)) {
                                                dockSlots[slot] = pkg
                                            } else if (!dockSlots.contains(pkg) && !dockOverflow.contains(pkg)) {
                                                dockOverflow.add(pkg)
                                            }
                                        }
                                        container == -100 -> {
                                            val orderKey = cellY * 100 + cellX
                                            val list = workspaceAppsByScreen.getOrPut(screen) { mutableListOf() }
                                            if (list.none { it.second == pkg }) {
                                                list.add(orderKey to pkg)
                                            }
                                        }
                                        container > 0 -> {
                                            // Child app inside a folder!
                                            val list = folderChildren.getOrPut(container) { mutableListOf() }
                                            if (list.none { it.second == pkg }) {
                                                list.add(rank to pkg)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (totalItems == 0) return null

            // Fill any dock overflow into open slots
            dockOverflow.forEach { pkg ->
                val freeIdx = dockSlots.indexOfFirst { it.isEmpty() }
                if (freeIdx >= 0) dockSlots[freeIdx] = pkg
            }

            // Remap sparse Launcher3 screen IDs (e.g., 0, 2, 5) to contiguous 0-based page indices
            // so apps, folders, and widgets stay 100% aligned on the exact same pages!
            val allScreens = sortedSetOf<Int>().apply {
                addAll(workspaceAppsByScreen.keys)
                foldersById.values.filter { it.container == -100 }.forEach { add(it.screen) }
                widgetRows.forEach { add(it.screen) }
            }
            val screenToPage = allScreens.withIndex().associate { (idx, s) -> s to idx }
            val pageCount = allScreens.size.coerceAtLeast(1)

            val pagesList = List(pageCount) { pageIdx ->
                val origScreen = allScreens.elementAtOrNull(pageIdx)
                if (origScreen != null) {
                    workspaceAppsByScreen[origScreen]
                        ?.sortedBy { it.first }
                        ?.map { it.second }
                        ?.distinct()
                        .orEmpty()
                } else {
                    emptyList()
                }
            }

            val foldersJson = JSONArray()
            foldersById.values
                .sortedWith(compareBy<FolderMeta> { it.screen }.thenBy { it.cellY }.thenBy { it.cellX })
                .forEach { meta ->
                    val children = folderChildren[meta.id]
                        ?.sortedBy { it.first }
                        ?.map { it.second }
                        ?.distinct()
                        .orEmpty()
                    if (children.isNotEmpty()) {
                        val mappedPage = if (meta.container == -100) {
                            screenToPage[meta.screen] ?: 0
                        } else {
                            0
                        }
                        foldersJson.put(
                            JSONObject().apply {
                                put("id", "lc_folder_${meta.id}")
                                put("title", meta.title)
                                put("pageIndex", mappedPage)
                                put("packages", JSONArray(children))
                            },
                        )
                    }
                }

            val detectedCols = maxOf(
                4,
                widgetRows.maxOfOrNull { it.cellX + it.spanX } ?: 4,
            )
            val detectedRows = maxOf(
                5,
                widgetRows.maxOfOrNull { it.cellY + it.spanY } ?: 5,
            )

            val widgetsArr = JSONArray()
            widgetRows
                .sortedWith(compareBy<WidgetRow> { it.screen }.thenBy { it.cellY }.thenBy { it.cellX })
                .forEach { w ->
                    val mappedPage = screenToPage[w.screen] ?: 0
                    val scaledSpanRows = if (detectedRows > 5) {
                        ((w.spanY.toFloat() * 5f) / detectedRows.toFloat()).toInt().coerceIn(1, 5)
                    } else {
                        w.spanY.coerceIn(1, 5)
                    }
                    val maxFreeX = (detectedCols - w.spanX).coerceAtLeast(1)
                    val maxFreeY = (detectedRows - w.spanY).coerceAtLeast(1)
                    val offX = (w.cellX.toFloat() / maxFreeX.toFloat()).coerceIn(0f, 1f)
                    val offY = (w.cellY.toFloat() / maxFreeY.toFloat()).coerceIn(0f, 1f)
                    widgetsArr.put(
                        JSONObject().apply {
                            put("appWidgetId", -1)
                            put("providerComponent", w.provider)
                            put("label", w.provider.substringAfterLast('.').ifBlank { "Widget" })
                            put("heightDp", (scaledSpanRows * 84).coerceIn(96, 360))
                            put("paneIndex", mappedPage % 2)
                            put("spanFullWidth", w.spanX >= detectedCols)
                            put("pageIndex", mappedPage)
                            put("placeAtBottom", offY >= 0.5f)
                            put("spanCols", w.spanX.coerceIn(1, 8))
                            put("spanRows", scaledSpanRows)
                            put("offsetXFraction", offX.toDouble())
                            put("offsetYFraction", offY.toDouble())
                        },
                    )
                }

            val hasDock = dockSlots.any { it.isNotEmpty() }
            val hasPages = pagesList.any { it.isNotEmpty() }
            val hasFolders = foldersJson.length() > 0

            val layoutObj = if (hasDock || hasPages || hasFolders) {
                JSONObject().apply {
                    if (hasDock) put("dockPackages", JSONArray(dockSlots))
                    if (hasPages) {
                        put("coverHomePages", JSONArray(pagesList.map { JSONArray(it) }))
                        put("unfoldedHomePages", JSONArray(pagesList.map { JSONArray(it) }))
                    }
                    if (hasFolders) {
                        put("homeFolders", foldersJson)
                    }
                }
            } else {
                null
            }

            ParsedLawnchairDb(
                layoutJson = layoutObj,
                widgetsJson = widgetsArr.takeIf { it.length() > 0 },
                totalItems = totalItems,
            )
        } catch (_: Exception) {
            null
        } finally {
            runCatching { tempFile.delete() }
            runCatching { tempWal.delete() }
            runCatching { tempShm.delete() }
        }
    }

    internal fun extractPackageFromIntentUri(intentUri: String): String? {
        val normalized = intentUri.replace("%2F", "/").replace("%2f", "/")
        // Try Android's native Intent URI parser first (handles all Launcher3/Lawnchair intent formats)
        runCatching {
            val parsed = Intent.parseUri(intentUri, 0)
            val fromComponent = parsed.component?.packageName?.takeIf { it.isNotBlank() }
            if (fromComponent != null) return fromComponent
            val fromPkg = parsed.`package`?.takeIf { it.isNotBlank() }
            if (fromPkg != null) return fromPkg
        }
        val compMatch = Regex("component=([^/;\"]+)/").find(normalized)
        if (compMatch != null) {
            return compMatch.groupValues[1].trim()
        }
        val pkgMatch = Regex("package=([^;\"]+)").find(normalized)
        if (pkgMatch != null) {
            return pkgMatch.groupValues[1].trim()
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
                if (!BuildConfig.ALLOW_STORAGE_WALLPAPER_READ) {
                    val cached = WallpaperFrostCache.loadCachedBitmap(context)
                    if (cached != null) {
                        val scaled = scaleDownBitmap(cached, maxSide = 2560)
                        val bos = ByteArrayOutputStream()
                        scaled.compress(Bitmap.CompressFormat.PNG, 95, bos)
                        wallpaperBytes = bos.toByteArray()
                        if (scaled !== cached) scaled.recycle()
                        cached.recycle()
                    } else {
                        wallpaperNote = "No picked wallpaper image saved; skipped"
                    }
                } else {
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
                            val cached = WallpaperFrostCache.loadCachedBitmap(context)
                            if (cached != null) {
                                val scaled = scaleDownBitmap(cached, maxSide = 2560)
                                val bos = ByteArrayOutputStream()
                                scaled.compress(Bitmap.CompressFormat.PNG, 95, bos)
                                wallpaperBytes = bos.toByteArray()
                                if (scaled !== cached) scaled.recycle()
                                cached.recycle()
                            } else {
                                wallpaperNote = "Wallpaper read restricted by Android storage permissions"
                            }
                        } catch (_: Exception) {
                            wallpaperNote = "Unable to capture system wallpaper"
                        }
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
        isFoldable: Boolean = true,
    ): Pair<LauncherSettings, BackupRestoreResult> = withContext(Dispatchers.IO) {
        var updated = currentSettings.copy(hasCompletedOnboarding = true)
        var restoredSettings = false
        var restoredLayout = false
        var restoredWidgetsCount = 0
        var skippedWidgetsCount = 0
        var missingProviderWidgetsCount = 0
        var restoredWallpaper = false
        val pendingWidgetBinds = mutableListOf<PendingWidgetBind>()

        if (selection.includeSettings && payload.settingsJson != null) {
            updated = applySettingsJson(updated, payload.settingsJson).copy(hasCompletedOnboarding = true)
            if (!isFoldable) {
                updated = updated.copy(showSearchAppPair = false)
            }
            restoredSettings = true
        }

        if (selection.includeLayoutAndIcons && payload.layoutAndIconsJson != null) {
            updated = applyLayoutAndIconsJson(updated, payload.layoutAndIconsJson).copy(hasCompletedOnboarding = true)
            if (!isFoldable) {
                updated = updated.copy(
                    homeFolders = WidgetProviderMatcher.normalizeFoldersForDevice(updated.homeFolders, isFoldable = false),
                )
            }
            restoredLayout = true
        }

        if (selection.includeWidgets && payload.widgetsJson != null) {
            // Clear existing host widget IDs before rebinding restored widgets
            updated.pinnedWidgets.forEach { widgetController.deleteId(it.appWidgetId) }
            val desiredWidgets = WidgetProviderMatcher.normalizeWidgetsForDevice(
                widgets = decodeWidgetsJson(payload.widgetsJson),
                isFoldable = isFoldable,
            )

            // Collect installed widget providers across calling profile + system default query
            val allProviders: List<AppWidgetProviderInfo> = try {
                val combined = LinkedHashMap<ComponentName, AppWidgetProviderInfo>()
                runCatching {
                    widgetController.appWidgetManager.getInstalledProvidersForProfile(Process.myUserHandle())
                }.getOrDefault(emptyList()).forEach { combined[it.provider] = it }
                runCatching {
                    widgetController.appWidgetManager.installedProviders
                }.getOrDefault(emptyList()).forEach { combined.putIfAbsent(it.provider, it) }
                combined.values.toList()
            } catch (_: Exception) {
                emptyList()
            }

            val candidatePairs: List<Pair<WidgetProviderCandidate, AppWidgetProviderInfo>> = allProviders.map { info ->
                val label = runCatching { info.loadLabel(context.packageManager) }.getOrNull().orEmpty()
                WidgetProviderCandidate(
                    packageName = info.provider.packageName,
                    className = info.provider.className,
                    label = label,
                ) to info
            }
            val candidateList = candidatePairs.map { it.first }
            val infoByCandidate = candidatePairs.associate { it.first to it.second }

            val rebound = mutableListOf<PinnedWidgetEntry>()
            for (entry in desiredWidgets) {
                val matchedCandidate = WidgetProviderMatcher.matchProvider(
                    desiredProvider = entry.providerComponent,
                    desiredLabel = entry.label,
                    candidates = candidateList,
                )
                val info = matchedCandidate?.let { infoByCandidate[it] }
                if (info == null) {
                    skippedWidgetsCount++
                    missingProviderWidgetsCount++
                    continue
                }
                val newId = widgetController.allocateId()
                val bound = tryBindWidgetSilently(widgetController, newId, info)
                val friendlyLabel = runCatching { info.loadLabel(context.packageManager) }
                    .getOrNull()
                    ?.takeIf { it.isNotBlank() }
                    ?: entry.label
                val normalizedEntry = entry.copy(
                    appWidgetId = newId,
                    providerComponent = info.provider.flattenToShortString(),
                    label = friendlyLabel,
                )
                if (bound) {
                    rebound.add(normalizedEntry)
                    restoredWidgetsCount++
                } else {
                    // Fresh phone / launcher doesn't yet have BIND_APPWIDGET grant:
                    // keep the allocated ID and queue it for Android's ACTION_APPWIDGET_BIND dialog!
                    pendingWidgetBinds.add(
                        PendingWidgetBind(
                            appWidgetId = newId,
                            providerInfo = info,
                            entry = normalizedEntry,
                        ),
                    )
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
                    WallpaperFrostCache.saveWallpaperBytes(context, payload.wallpaperBytes)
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
            pendingWidgetBinds = pendingWidgetBinds,
            missingProviderWidgetsCount = missingProviderWidgetsCount,
        )
    }

    /**
     * Attempts silent widget binding using the profile-aware API 21+ overload (more reliable on
     * Android 15–17), falling back to the 2-arg overload if needed.
     */
    fun tryBindWidgetSilently(
        widgetController: LauncherWidgetController,
        appWidgetId: Int,
        info: AppWidgetProviderInfo,
    ): Boolean {
        return try {
            widgetController.appWidgetManager.bindAppWidgetIdIfAllowed(
                appWidgetId,
                info.profile,
                info.provider,
                null,
            )
        } catch (_: SecurityException) {
            false
        } catch (_: Throwable) {
            try {
                widgetController.appWidgetManager.bindAppWidgetIdIfAllowed(appWidgetId, info.provider)
            } catch (_: SecurityException) {
                false
            }
        }
    }

    /**
     * Re-tries silent binding on a queue of pending widgets after the user approves the first
     * `ACTION_APPWIDGET_BIND` dialog. Returns `(newlyBoundEntries, stillPendingBinds)`.
     */
    suspend fun tryBindRemainingPendingWidgets(
        pendingBinds: List<PendingWidgetBind>,
        widgetController: LauncherWidgetController,
    ): Pair<List<PinnedWidgetEntry>, List<PendingWidgetBind>> = withContext(Dispatchers.IO) {
        val newlyBound = mutableListOf<PinnedWidgetEntry>()
        val stillPending = mutableListOf<PendingWidgetBind>()
        for (item in pendingBinds) {
            if (tryBindWidgetSilently(widgetController, item.appWidgetId, item.providerInfo)) {
                newlyBound.add(item.entry)
            } else {
                stillPending.add(item)
            }
        }
        newlyBound to stillPending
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
