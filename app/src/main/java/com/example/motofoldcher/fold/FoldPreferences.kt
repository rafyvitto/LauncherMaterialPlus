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

object PrefKeys {
    val COVER_COLUMNS = intPreferencesKey("cover_columns")
    val UNFOLDED_COLUMNS = intPreferencesKey("unfolded_columns")
    val ICON_SIZE = floatPreferencesKey("icon_size")
    val SHOW_LABELS = booleanPreferencesKey("show_labels")
    val DOCK_PACKAGES = stringSetPreferencesKey("dock_packages")
    val DOCK_ORDER = stringPreferencesKey("dock_order")

    val FOLD_HOME_LAYOUT = stringPreferencesKey("fold_home_layout")
    val FOLD_PAGE_ORDER = stringPreferencesKey("fold_page_order")
    val FOLD_DOCK_MODE = stringPreferencesKey("fold_dock_mode")
    val FOLD_DRAWER_LAYOUT = stringPreferencesKey("fold_drawer_layout")
    val FOLD_TRANSITION_STYLE = stringPreferencesKey("fold_transition_style")
    val FOLD_AFTER_FOLD = stringPreferencesKey("fold_after_fold")
    val FOLD_TRACK_HINGE = booleanPreferencesKey("fold_track_hinge")

    val COVER_HOME_ORDER = stringPreferencesKey("cover_home_order")
    val UNFOLDED_HOME_ORDER = stringPreferencesKey("unfolded_home_order")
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
)

private fun decodePackageList(encoded: String?): List<String> =
    encoded?.split(',')?.map { it.trim() }?.filter { it.isNotEmpty() }.orEmpty()

private fun encodePackageList(packages: List<String>): String =
    packages.distinct().joinToString(",")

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
        )
    }
}

suspend fun Context.updateLauncherSettings(transform: (LauncherSettings) -> LauncherSettings, current: LauncherSettings) {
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
    }
}
