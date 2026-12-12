package com.rafyvitto.MotoFoldcher.fold

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.launcherDataStore by preferencesDataStore(name = "lawnchair_fold_prefs")

/** Marker interface for foldable customization options shown with animated previews. */
sealed interface FoldOption {
    val key: String
    val label: String
    val description: String
}

/** Home screen layout on the large (unfolded) screen. */
enum class FoldHomeLayout(
    override val key: String,
    override val label: String,
    override val description: String,
) : FoldOption {
    PAGES(
        key = "pages",
        label = "Two pages",
        description = "The page you were on stays in place and the next one opens beside it, like a book.",
    ),
    EXPAND(
        key = "expand",
        label = "Expand",
        description = "One wide page across both halves, swiped as one. Items stay in order.",
    ),
    MIRROR(
        key = "mirror",
        label = "Same as cover",
        description = "The exact layout of the cover screen, just larger. No need to arrange twice.",
    ),
    INDEPENDENT(
        key = "independent",
        label = "Independent",
        description = "A separate layout for the large screen. Starts as a copy of the cover and stays independent.",
    ),
    ;

    companion object {
        fun fromKey(key: String?): FoldHomeLayout = entries.find { it.key == key } ?: PAGES
    }
}

/** Order of paired pages on the large screen. */
enum class FoldPageOrder(
    override val key: String,
    override val label: String,
    override val description: String,
) : FoldOption {
    OPENING(
        key = "opening",
        label = "Opening direction",
        description = "The page you were on stays on the half you hold, and unfolding opens the next page beside it.",
    ),
    READING(
        key = "reading",
        label = "Reading direction",
        description = "Pages follow your language, like a book, regardless of which side the hinge is on.",
    ),
    ;

    companion object {
        fun fromKey(key: String?): FoldPageOrder = entries.find { it.key == key } ?: OPENING
    }
}

/** App drawer layout on the large (unfolded) screen. */
enum class FoldDrawerLayout(
    override val key: String,
    override val label: String,
    override val description: String,
) : FoldOption {
    EXPAND(
        key = "expand",
        label = "Expand",
        description = "Columns increase and apps flow in order into the new half.",
    ),
    PAGES(
        key = "pages",
        label = "Two pages",
        description = "The grid you see stays in place. Apps continue onto the second half like a book.",
    ),
    BIG_ICONS(
        key = "big_icons",
        label = "Bigger icons",
        description = "The cover's columns in the same order, with larger icons.",
    ),
    ;

    companion object {
        fun fromKey(key: String?): FoldDrawerLayout = entries.find { it.key == key } ?: EXPAND
    }
}

/** Animation played while folding and unfolding. */
enum class FoldTransitionStyle(
    override val key: String,
    override val label: String,
    override val description: String,
) : FoldOption {
    WINDOW(
        key = "window",
        label = "Window",
        description = "The whole screen comes into focus. The new half opens like a window.",
    ),
    WAVE(
        key = "wave",
        label = "Light wave",
        description = "Light spreads from the hinge side you were looking at across to the opening edge.",
    ),
    BOOK(
        key = "book",
        label = "Open book",
        description = "Both halves straighten together, like a book opening flat in your hands.",
    ),
    SIMPLE(
        key = "simple",
        label = "Simple",
        description = "A calm fade and a direct switch, without effects.",
    ),
    ;

    companion object {
        fun fromKey(key: String?): FoldTransitionStyle = entries.find { it.key == key } ?: WINDOW
    }
}

/** Which page the cover screen opens on after folding. */
enum class FoldAfterFold(
    override val key: String,
    override val label: String,
    override val description: String,
) : FoldOption {
    LAST_PANEL(
        key = "last_panel",
        label = "Last panel you used",
        description = "The page you used last, even if it was on the second half.",
    ),
    FIRST_PAGE(
        key = "first_page",
        label = "First page",
        description = "Always returns to the first page when folded.",
    ),
    ;

    companion object {
        fun fromKey(key: String?): FoldAfterFold = entries.find { it.key == key } ?: LAST_PANEL
    }
}

/** Dock behavior on the large (unfolded) screen. */
enum class FoldDockMode(
    override val key: String,
    override val label: String,
    override val description: String,
) : FoldOption {
    MERGE(
        key = "merge",
        label = "Merge",
        description = "Your familiar cover dock stays in its half and extra slots arrive with the new half.",
    ),
    SAME(
        key = "same",
        label = "Same dock",
        description = "The same icons and the same count on both screens.",
    ),
    SIDE(
        key = "side",
        label = "Side dock",
        description = "A vertical dock on the outer screen edge where your thumb rests.",
    ),
    ;

    companion object {
        fun fromKey(key: String?): FoldDockMode = entries.find { it.key == key } ?: MERGE
    }
}

/** Lawnchair icon container mask style. */
enum class IconShapeOption(val key: String, val label: String) {
    SYSTEM("system", "System default"),
    CIRCLE("circle", "Circle"),
    SQUIRCLE("squircle", "Squircle"),
    ROUNDED_SQUARE("rounded_square", "Rounded square"),
    ;

    companion object {
        fun fromKey(key: String?): IconShapeOption = entries.find { it.key == key } ?: SYSTEM
    }
}

/** Lawnchair theme mode. */
enum class DarkThemeOption(val key: String, val label: String) {
    SYSTEM("system", "Follow system"),
    DARK("dark", "Dark"),
    LIGHT("light", "Light"),
    ;

    companion object {
        fun fromKey(key: String?): DarkThemeOption = entries.find { it.key == key } ?: DARK
    }
}

/** Swipe-down gesture action on home screen. */
enum class SwipeDownAction(val key: String, val label: String) {
    NOTIFICATIONS("notifications", "Open notifications"),
    SEARCH("search", "Open app search"),
    SETTINGS("settings", "Open launcher settings"),
    NONE("none", "Disabled"),
    ;

    companion object {
        fun fromKey(key: String?): SwipeDownAction = entries.find { it.key == key } ?: NOTIFICATIONS
    }
}

/** Persisted Android AppWidget instance pinned to the launcher home screen. */
data class PinnedWidgetEntry(
    val appWidgetId: Int,
    val providerComponent: String,
    val label: String,
    val heightDp: Int = 180,
) {
    fun encode(): String = "$appWidgetId|$providerComponent|${label.replace("|", " ")}|$heightDp"

    companion object {
        fun decode(raw: String): PinnedWidgetEntry? {
            val parts = raw.split('|')
            if (parts.size < 4) return null
            val id = parts[0].toIntOrNull() ?: return null
            val h = parts[3].toIntOrNull() ?: 180
            return PinnedWidgetEntry(
                appWidgetId = id,
                providerComponent = parts[1],
                label = parts[2],
                heightDp = h.coerceIn(96, 360),
            )
        }
    }
}

object PrefKeys {
    val COVER_COLUMNS = intPreferencesKey("cover_columns")
    val UNFOLDED_COLUMNS = intPreferencesKey("unfolded_columns")
    val ICON_SIZE = floatPreferencesKey("icon_size")
    val SHOW_LABELS = booleanPreferencesKey("show_labels")
    val DOCK_PACKAGES = stringSetPreferencesKey("dock_packages")
    val DOCK_ORDER = stringPreferencesKey("dock_order")

    // Foldable settings
    val FOLD_HOME_LAYOUT = stringPreferencesKey("fold_home_layout")
    val FOLD_PAGE_ORDER = stringPreferencesKey("fold_page_order")
    val FOLD_DOCK_MODE = stringPreferencesKey("fold_dock_mode")
    val FOLD_DRAWER_LAYOUT = stringPreferencesKey("fold_drawer_layout")
    val FOLD_TRANSITION_STYLE = stringPreferencesKey("fold_transition_style")
    val FOLD_AFTER_FOLD = stringPreferencesKey("fold_after_fold")
    val FOLD_TRACK_HINGE = booleanPreferencesKey("fold_track_hinge")

    val COVER_HOME_ORDER = stringPreferencesKey("cover_home_order")
    val UNFOLDED_HOME_ORDER = stringPreferencesKey("unfolded_home_order")

    // Lawnchair general, home, dock, drawer, gesture & widget settings
    val ICON_SHAPE = stringPreferencesKey("lc_icon_shape")
    val DARK_THEME = stringPreferencesKey("lc_dark_theme")
    val USE_DYNAMIC_COLORS = booleanPreferencesKey("lc_dynamic_colors")
    val WALLPAPER_SCRIM = floatPreferencesKey("lc_wallpaper_scrim")

    val SHOW_AT_A_GLANCE = booleanPreferencesKey("lc_show_at_a_glance")
    val SHOW_SEARCH_BAR = booleanPreferencesKey("lc_show_search_bar")
    val SHOW_PAGE_INDICATOR = booleanPreferencesKey("lc_show_page_indicator")
    val LOCK_DESKTOP = booleanPreferencesKey("lc_lock_desktop")

    val SHOW_DOCK = booleanPreferencesKey("lc_show_dock")
    val SHOW_DOCK_BACKGROUND = booleanPreferencesKey("lc_show_dock_bg")
    val COVER_DOCK_SLOTS = intPreferencesKey("lc_cover_dock_slots")

    val DRAWER_SHOW_SUGGESTIONS = booleanPreferencesKey("lc_drawer_suggestions")
    val DRAWER_SEARCH_BOTTOM = booleanPreferencesKey("lc_drawer_search_bottom")
    val DRAWER_COLUMNS_EXPANDED = intPreferencesKey("lc_drawer_cols_expanded")
    val HIDDEN_PACKAGES = stringSetPreferencesKey("lc_hidden_packages")
    val RECENT_PACKAGES = stringPreferencesKey("lc_recent_packages")

    val SWIPE_DOWN_ACTION = stringPreferencesKey("lc_swipe_down_action")
    val APP_PAIR_FIRST = stringPreferencesKey("lc_app_pair_first")
    val APP_PAIR_SECOND = stringPreferencesKey("lc_app_pair_second")

    val PINNED_WIDGETS = stringPreferencesKey("lc_pinned_widgets")
}

data class LauncherSettings(
    val coverColumns: Int = 4,
    val unfoldedColumns: Int = 4,
    val iconSizeDp: Float = 52f,
    val showLabels: Boolean = true,
    val dockPackages: List<String> = emptyList(),
    val homeLayout: FoldHomeLayout = FoldHomeLayout.PAGES,
    val pageOrder: FoldPageOrder = FoldPageOrder.OPENING,
    val dockMode: FoldDockMode = FoldDockMode.MERGE,
    val drawerLayout: FoldDrawerLayout = FoldDrawerLayout.EXPAND,
    val transitionStyle: FoldTransitionStyle = FoldTransitionStyle.WINDOW,
    val afterFold: FoldAfterFold = FoldAfterFold.LAST_PANEL,
    val trackHingeAngle: Boolean = true,
    val coverHomePackages: List<String> = emptyList(),
    val unfoldedHomePackages: List<String> = emptyList(),
    // Lawnchair general & home settings
    val iconShape: IconShapeOption = IconShapeOption.SYSTEM,
    val darkTheme: DarkThemeOption = DarkThemeOption.DARK,
    val useDynamicColors: Boolean = true,
    val wallpaperScrimAlpha: Float = 0.25f,
    val showAtAGlance: Boolean = true,
    val showSearchBar: Boolean = true,
    val showPageIndicator: Boolean = true,
    val lockDesktop: Boolean = false,
    // Dock
    val showDock: Boolean = true,
    val showDockBackground: Boolean = true,
    val coverDockSlots: Int = 4,
    // App drawer
    val drawerShowSuggestions: Boolean = true,
    val drawerSearchAtBottom: Boolean = false,
    val drawerExpandedColumns: Int = 6,
    val hiddenPackages: Set<String> = emptySet(),
    val recentPackages: List<String> = emptyList(),
    // Gestures & App Pair
    val swipeDownAction: SwipeDownAction = SwipeDownAction.NOTIFICATIONS,
    val appPairFirstPkg: String = "",
    val appPairSecondPkg: String = "",
    // Widgets
    val pinnedWidgets: List<PinnedWidgetEntry> = emptyList(),
)

private fun decodePackageList(encoded: String?): List<String> =
    encoded?.split(',')?.map { it.trim() }?.filter { it.isNotEmpty() }.orEmpty()

private fun encodePackageList(packages: List<String>): String =
    packages.distinct().joinToString(",")

private fun decodeWidgetList(encoded: String?): List<PinnedWidgetEntry> =
    encoded?.split(';')?.mapNotNull { PinnedWidgetEntry.decode(it) }.orEmpty()

private fun encodeWidgetList(widgets: List<PinnedWidgetEntry>): String =
    widgets.distinctBy { it.appWidgetId }.joinToString(";") { it.encode() }

fun Context.observeLauncherSettings(defaultInstalledPackages: List<String>): Flow<LauncherSettings> {
    return launcherDataStore.data.map { prefs ->
        val legacyDockSet = prefs[PrefKeys.DOCK_PACKAGES]
        val orderedDock = decodePackageList(prefs[PrefKeys.DOCK_ORDER])
        val effectiveDock = when {
            orderedDock.isNotEmpty() -> orderedDock
            legacyDockSet != null -> defaultInstalledPackages.filter { legacyDockSet.contains(it) }
                .ifEmpty { legacyDockSet.toList() }
            else -> defaultInstalledPackages.take(6)
        }

        val coverHome = decodePackageList(prefs[PrefKeys.COVER_HOME_ORDER])
            .ifEmpty { defaultInstalledPackages.take(16) }
        val unfoldedHome = decodePackageList(prefs[PrefKeys.UNFOLDED_HOME_ORDER])
            .ifEmpty { coverHome }

        LauncherSettings(
            coverColumns = prefs[PrefKeys.COVER_COLUMNS] ?: 4,
            unfoldedColumns = prefs[PrefKeys.UNFOLDED_COLUMNS] ?: 4,
            iconSizeDp = prefs[PrefKeys.ICON_SIZE] ?: 52f,
            showLabels = prefs[PrefKeys.SHOW_LABELS] ?: true,
            dockPackages = effectiveDock,
            homeLayout = FoldHomeLayout.fromKey(prefs[PrefKeys.FOLD_HOME_LAYOUT]),
            pageOrder = FoldPageOrder.fromKey(prefs[PrefKeys.FOLD_PAGE_ORDER]),
            dockMode = FoldDockMode.fromKey(prefs[PrefKeys.FOLD_DOCK_MODE]),
            drawerLayout = FoldDrawerLayout.fromKey(prefs[PrefKeys.FOLD_DRAWER_LAYOUT]),
            transitionStyle = FoldTransitionStyle.fromKey(prefs[PrefKeys.FOLD_TRANSITION_STYLE]),
            afterFold = FoldAfterFold.fromKey(prefs[PrefKeys.FOLD_AFTER_FOLD]),
            trackHingeAngle = prefs[PrefKeys.FOLD_TRACK_HINGE] ?: true,
            coverHomePackages = coverHome,
            unfoldedHomePackages = unfoldedHome,
            iconShape = IconShapeOption.fromKey(prefs[PrefKeys.ICON_SHAPE]),
            darkTheme = DarkThemeOption.fromKey(prefs[PrefKeys.DARK_THEME]),
            useDynamicColors = prefs[PrefKeys.USE_DYNAMIC_COLORS] ?: true,
            wallpaperScrimAlpha = prefs[PrefKeys.WALLPAPER_SCRIM] ?: 0.25f,
            showAtAGlance = prefs[PrefKeys.SHOW_AT_A_GLANCE] ?: true,
            showSearchBar = prefs[PrefKeys.SHOW_SEARCH_BAR] ?: true,
            showPageIndicator = prefs[PrefKeys.SHOW_PAGE_INDICATOR] ?: true,
            lockDesktop = prefs[PrefKeys.LOCK_DESKTOP] ?: false,
            showDock = prefs[PrefKeys.SHOW_DOCK] ?: true,
            showDockBackground = prefs[PrefKeys.SHOW_DOCK_BACKGROUND] ?: true,
            coverDockSlots = (prefs[PrefKeys.COVER_DOCK_SLOTS] ?: 4).coerceIn(3, 5),
            drawerShowSuggestions = prefs[PrefKeys.DRAWER_SHOW_SUGGESTIONS] ?: true,
            drawerSearchAtBottom = prefs[PrefKeys.DRAWER_SEARCH_BOTTOM] ?: false,
            drawerExpandedColumns = (prefs[PrefKeys.DRAWER_COLUMNS_EXPANDED] ?: 6).coerceIn(5, 8),
            hiddenPackages = prefs[PrefKeys.HIDDEN_PACKAGES] ?: emptySet(),
            recentPackages = decodePackageList(prefs[PrefKeys.RECENT_PACKAGES]),
            swipeDownAction = SwipeDownAction.fromKey(prefs[PrefKeys.SWIPE_DOWN_ACTION]),
            appPairFirstPkg = prefs[PrefKeys.APP_PAIR_FIRST] ?: defaultInstalledPackages.getOrNull(0).orEmpty(),
            appPairSecondPkg = prefs[PrefKeys.APP_PAIR_SECOND] ?: defaultInstalledPackages.getOrNull(1).orEmpty(),
            pinnedWidgets = decodeWidgetList(prefs[PrefKeys.PINNED_WIDGETS]),
        )
    }
}

suspend fun Context.updateLauncherSettings(
    transform: (LauncherSettings) -> LauncherSettings,
    current: LauncherSettings,
) {
    val updated = transform(current)
    launcherDataStore.edit { prefs ->
        prefs[PrefKeys.COVER_COLUMNS] = updated.coverColumns
        prefs[PrefKeys.UNFOLDED_COLUMNS] = updated.unfoldedColumns
        prefs[PrefKeys.ICON_SIZE] = updated.iconSizeDp
        prefs[PrefKeys.SHOW_LABELS] = updated.showLabels
        prefs[PrefKeys.DOCK_PACKAGES] = updated.dockPackages.toSet()
        prefs[PrefKeys.DOCK_ORDER] = encodePackageList(updated.dockPackages)
        prefs[PrefKeys.FOLD_HOME_LAYOUT] = updated.homeLayout.key
        prefs[PrefKeys.FOLD_PAGE_ORDER] = updated.pageOrder.key
        prefs[PrefKeys.FOLD_DOCK_MODE] = updated.dockMode.key
        prefs[PrefKeys.FOLD_DRAWER_LAYOUT] = updated.drawerLayout.key
        prefs[PrefKeys.FOLD_TRANSITION_STYLE] = updated.transitionStyle.key
        prefs[PrefKeys.FOLD_AFTER_FOLD] = updated.afterFold.key
        prefs[PrefKeys.FOLD_TRACK_HINGE] = updated.trackHingeAngle
        prefs[PrefKeys.COVER_HOME_ORDER] = encodePackageList(updated.coverHomePackages)
        prefs[PrefKeys.UNFOLDED_HOME_ORDER] = encodePackageList(updated.unfoldedHomePackages)

        prefs[PrefKeys.ICON_SHAPE] = updated.iconShape.key
        prefs[PrefKeys.DARK_THEME] = updated.darkTheme.key
        prefs[PrefKeys.USE_DYNAMIC_COLORS] = updated.useDynamicColors
        prefs[PrefKeys.WALLPAPER_SCRIM] = updated.wallpaperScrimAlpha
        prefs[PrefKeys.SHOW_AT_A_GLANCE] = updated.showAtAGlance
        prefs[PrefKeys.SHOW_SEARCH_BAR] = updated.showSearchBar
        prefs[PrefKeys.SHOW_PAGE_INDICATOR] = updated.showPageIndicator
        prefs[PrefKeys.LOCK_DESKTOP] = updated.lockDesktop

        prefs[PrefKeys.SHOW_DOCK] = updated.showDock
        prefs[PrefKeys.SHOW_DOCK_BACKGROUND] = updated.showDockBackground
        prefs[PrefKeys.COVER_DOCK_SLOTS] = updated.coverDockSlots

        prefs[PrefKeys.DRAWER_SHOW_SUGGESTIONS] = updated.drawerShowSuggestions
        prefs[PrefKeys.DRAWER_SEARCH_BOTTOM] = updated.drawerSearchAtBottom
        prefs[PrefKeys.DRAWER_COLUMNS_EXPANDED] = updated.drawerExpandedColumns
        prefs[PrefKeys.HIDDEN_PACKAGES] = updated.hiddenPackages
        prefs[PrefKeys.RECENT_PACKAGES] = encodePackageList(updated.recentPackages.take(8))

        prefs[PrefKeys.SWIPE_DOWN_ACTION] = updated.swipeDownAction.key
        prefs[PrefKeys.APP_PAIR_FIRST] = updated.appPairFirstPkg
        prefs[PrefKeys.APP_PAIR_SECOND] = updated.appPairSecondPkg

        prefs[PrefKeys.PINNED_WIDGETS] = encodeWidgetList(updated.pinnedWidgets)
    }
}
