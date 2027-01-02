package com.rafyvitto.MotoFoldcher.fold

import android.content.Context
import androidx.compose.runtime.Immutable
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map

val Context.launcherDataStore by preferencesDataStore(name = "lawnchair_fold_prefs")

/** Visual design theme from expressive-launcher & LauncherMaterialPlus Aurora Expressive. */
enum class LauncherStyle(
    val key: String,
    val label: String,
    val tagline: String,
) {
    AURORA_EXPRESSIVE(
        key = "aurora_expressive",
        label = "Aurora Expressive",
        tagline = "Velvet aubergine surfaces, scalloped M3E badges, and luminous orchid-to-cyan rims",
    ),
    LIQUID_GLASS(
        key = "liquid_glass",
        label = "Liquid Glass",
        tagline = "AGSL SDF refraction, chromatic dispersion, and tilt-reactive specular rims",
    ),
    FROSTED_GLASS(
        key = "frosted_glass",
        label = "Material 3 Frosted",
        tagline = "Real-time Haze frosted blur, M3 tonal chrome, and live wallpaper blur",
    ),
    EXPRESSIVE(
        key = "expressive",
        label = "Material 3 Expressive",
        tagline = "Bold headlines, spring physics, and tonal accent chrome",
    ),
    LITE(
        key = "lite",
        label = "Material You Lite",
        tagline = "Zero blur, crisp uniform corners, and ultra-light performance",
    ),
    ;

    companion object {
        fun fromKey(key: String?): LauncherStyle = entries.find { it.key == key } ?: EXPRESSIVE
    }
}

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
        label = "Two pages (Horizontal)",
        description = "Side-by-side dual pages with horizontal swipe paging across app grid pages.",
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
    HINGE(
        key = "hinge",
        label = "Hinge blur",
        description = "The opening half spreads out from the hinge as if seen flat from the front, blurred and shaded toward its edge, then clears as it opens.",
    ),
    SIMPLE(
        key = "simple",
        label = "Simple",
        description = "A calm fade and a direct switch, without effects.",
    ),
    DOORS(
        key = "doors",
        label = "Doors",
        description = "Two panels part smoothly outward from the hinge with a luminous edge glow.",
    ),
    STRETCH(
        key = "stretch",
        label = "Stretch",
        description = "Parts from the center of the hinge like a drop pulling apart, stretching wider the faster you unfold.",
    ),
    CURTAIN(
        key = "curtain",
        label = "Curtain",
        description = "A sleek veil panel sweeps across the screen to uncover your unfolded workspace.",
    ),
    IRIS(
        key = "iris",
        label = "Iris",
        description = "A circular portal opens smoothly from the center of the screen.",
    ),
    BLINDS(
        key = "blinds",
        label = "Blinds",
        description = "Slats rotate open outward from the crease like window blinds.",
    ),
    ;

    /** True for Foldate-inspired full-screen reveal veil animations. */
    val isVeilReveal: Boolean
        get() = this == DOORS || this == STRETCH || this == CURTAIN || this == IRIS || this == BLINDS

    companion object {
        fun fromKey(key: String?): FoldTransitionStyle = entries.find { it.key == key } ?: WINDOW
    }
}

/** Setup mode for Flex / Tabletop StandBy: current clean setup ("Simple") or Foldate animated scenes. */
enum class FlexStandByMode(
    override val key: String,
    override val label: String,
    override val description: String,
) : FoldOption {
    SIMPLE(
        key = "simple",
        label = "Simple setup",
        description = "Clean Aurora/theme glow with sculptural clock, weather, events & media deck.",
    ),
    ANIMATED(
        key = "animated",
        label = "Animated scenes",
        description = "Live Foldate animated backgrounds paired with customizable clock styles.",
    ),
    ;

    companion object {
        fun fromKey(key: String?): FlexStandByMode = entries.find { it.key == key } ?: SIMPLE
    }
}

/** Foldate-inspired live animated backgrounds for Tabletop / Flex StandBy mode. */
enum class FlexStandByScene(
    val key: String,
    val label: String,
    val swatchArgb: Long,
) {
    AURORA("aurora", "Aurora", 0xFF35E8A4),
    SILK("silk", "Silk", 0xFFC24FE8),
    LAVA("lava", "Lava", 0xFFFF7A3C),
    WAVES("waves", "Waves", 0xFF1486C4),
    STARS("stars", "Stars", 0xFFC4D6FF),
    RAIN("rain", "Rain", 0xFF8FB6DC),
    SNOW("snow", "Snow", 0xFFD9E6FF),
    FIREFLIES("fireflies", "Fireflies", 0xFFFFD766),
    RIPPLES("ripples", "Ripples", 0xFF7490FF),
    ;

    companion object {
        fun fromKey(key: String?): FlexStandByScene = entries.find { it.key == key } ?: AURORA
    }
}

/** Clock face styles for Tabletop / Flex StandBy (includes Simple sculptural + all Foldate faces). */
enum class FlexStandByClockStyle(
    val key: String,
    val label: String,
) {
    SCULPTURAL("sculptural", "Sculptural"),
    LINE("line", "Line"),
    STACKED("stacked", "Stacked"),
    OUTLINE("outline", "Outline"),
    FLIP("flip", "Flip"),
    RING("ring", "Ring"),
    DIAL("dial", "Dial"),
    WORDS("words", "Words"),
    ;

    companion object {
        fun fromKey(key: String?): FlexStandByClockStyle = entries.find { it.key == key } ?: SCULPTURAL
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

/** Expressive & standard icon container shapes. */
enum class IconShapeOption(val key: String, val label: String) {
    SYSTEM("system", "System default"),
    CIRCLE("circle", "Circle"),
    SQUIRCLE("squircle", "Squircle"),
    ROUNDED_SQUARE("rounded_square", "Rounded square"),
    CLOVER("clover", "Clover"),
    COOKIE("cookie", "Cookie"),
    PILL("pill", "Pill"),
    GEM("gem", "Gem"),
    ;

    companion object {
        fun fromKey(key: String?): IconShapeOption = entries.find { it.key == key } ?: SQUIRCLE
    }
}

/** Launcher theme mode. */
enum class DarkThemeOption(val key: String, val label: String) {
    SYSTEM("system", "Follow system"),
    DARK("dark", "Dark"),
    LIGHT("light", "Light"),
    ;

    companion object {
        fun fromKey(key: String?): DarkThemeOption = entries.find { it.key == key } ?: SYSTEM
    }
}

/** Swipe-down gesture action on home screen. */
enum class SwipeDownAction(val key: String, val label: String) {
    NOTIFICATIONS("notifications", "Open notifications"),
    QUICK_SETTINGS("quick_settings", "Open Quick Settings"),
    SEARCH("search", "Open app search"),
    APP_PAIR("app_pair", "Launch App Pair"),
    SETTINGS("settings", "Open launcher settings"),
    NONE("none", "Disabled"),
    ;

    companion object {
        fun fromKey(key: String?): SwipeDownAction = entries.find { it.key == key } ?: NOTIFICATIONS
    }
}

/** Swipe-up gesture action on the home screen. */
enum class SwipeUpAction(val key: String, val label: String) {
    APP_DRAWER("app_drawer", "Open app drawer"),
    SEARCH("search", "Open app search"),
    NOTIFICATIONS("notifications", "Open notifications"),
    LOCK_SCREEN("lock_screen", "Lock screen / Sleep device"),
    APP_PAIR("app_pair", "Launch App Pair"),
    SETTINGS("settings", "Open launcher settings"),
    NONE("none", "Disabled"),
    ;

    companion object {
        fun fromKey(key: String?): SwipeUpAction = entries.find { it.key == key } ?: APP_DRAWER
    }
}

/** Double-tap gesture action on empty home screen space. */
enum class DoubleTapAction(val key: String, val label: String) {
    APP_DRAWER("app_drawer", "Open app drawer"),
    SEARCH("search", "Open app search"),
    LOCK_SCREEN("lock_screen", "Lock screen / Sleep device"),
    APP_PAIR("app_pair", "Launch App Pair"),
    WALLPAPER("wallpaper", "Open Wallpaper & style"),
    SETTINGS("settings", "Open launcher settings"),
    NONE("none", "Disabled"),
    ;

    companion object {
        fun fromKey(key: String?): DoubleTapAction = entries.find { it.key == key } ?: NONE
    }
}

/** Gesture action triggered when pressing Home while already on the home screen. */
enum class HomeButtonAction(val key: String, val label: String) {
    DEFAULT_PAGE("default_page", "Return to first page"),
    APP_DRAWER("app_drawer", "Open app drawer"),
    SEARCH("search", "Open app search"),
    SETTINGS("settings", "Open launcher settings"),
    NONE("none", "Do nothing"),
    ;

    companion object {
        fun fromKey(key: String?): HomeButtonAction = entries.find { it.key == key } ?: DEFAULT_PAGE
    }
}

/** Transition animation applied when swiping between home screen pages. */
enum class HomeSwipeAnimation(
    val key: String,
    val label: String,
    val description: String,
) {
    SLIDE("slide", "Default Slide", "Smooth native horizontal glide"),
    DEPTH("depth", "Zoom Out", "Pages gently zoom out and fade as you swipe"),
    SCALE_FADE("scale_fade", "Expressive Float", "Material 3 Expressive scale with soft vertical float"),
    FADE("fade", "Crossfade", "Clean opacity dissolve between pages"),
    CUBE("cube", "Carousel Tilt", "Gentle centered carousel perspective tilt"),
    STACK("stack", "Card Stack", "Incoming page rises cleanly behind the current page"),
    ;

    companion object {
        fun fromKey(key: String?): HomeSwipeAnimation = entries.find { it.key == key } ?: SLIDE
    }
}

/** Provider opened by the home screen search bar (QSB). */
enum class SearchBarProvider(
    val key: String,
    val label: String,
    val subtitle: String,
) {
    APP_SEARCH("app_search", "Launcher search", "Search installed apps and open the app drawer"),
    GOOGLE("google", "Google Search", "Open Google Search, Voice Search, and Google Lens"),
    DUCKDUCKGO("duckduckgo", "DuckDuckGo", "Search the web privately with DuckDuckGo"),
    PIXEL_SEARCH("pixel_search", "Pixel Search", "Pixel-style universal search for apps, contacts, settings & the web"),
    ;

    companion object {
        fun fromKey(key: String?): SearchBarProvider = entries.find { it.key == key } ?: GOOGLE
    }
}

/** Placement of the search bar on the home screen (cover and unfolded). */
enum class SearchBarPlacement(
    val key: String,
    val label: String,
    val description: String,
) {
    ABOVE_DOCK("above_dock", "Above dock", "Fixed directly above the dock on every page, on both screens"),
    BELOW_DOCK("below_dock", "Bottom (Below dock)", "Classic bottom search pill anchored below the dock"),
    TOP("top", "Top of home screen", "Placed near the top beneath the header widget"),
    ;

    companion object {
        fun fromKey(key: String?): SearchBarPlacement = entries.find { it.key == key } ?: ABOVE_DOCK
    }
}

/** Corner / surface treatment for the home screen search bar. */
enum class SearchBarCornerStyle(val key: String, val label: String) {
    PILL("pill", "Full pill"),
    ROUNDED("rounded", "Rounded card"),
    GLASS("glass", "Liquid Glass pill"),
    ;

    companion object {
        fun fromKey(key: String?): SearchBarCornerStyle = entries.find { it.key == key } ?: PILL
    }
}

/** Visual look & feel for the Google Search widget on the home screen. */
enum class SearchBarLook(
    val key: String,
    val label: String,
    val description: String,
) {
    MATERIAL_YOU(
        key = "material_you",
        label = "Material You",
        description = "Dynamic tonal surface with monochrome theme-tinted G, mic & Lens",
    ),
    DEFAULT_GOOGLE(
        key = "default_google",
        label = "Default Google Search",
        description = "Classic crisp search pill with official 4-color Google G, mic & Lens",
    ),
    LIQUID_GLASS(
        key = "liquid_glass",
        label = "Liquid Glass",
        description = "Crystal-clear optical glass pill with chromatic rim, tilt light & 4-color Google icons",
    ),
    FROSTED_GLASS(
        key = "frosted_glass",
        label = "Material 3 Frosted",
        description = "Translucent frosted acrylic pill with diffused sheen and M3 tonal surface",
    ),
    ;

    companion object {
        fun fromKey(key: String?): SearchBarLook = entries.find { it.key == key } ?: MATERIAL_YOU
    }
}

/** Icon pack theme mode applied across home, dock, and app drawer. */
enum class IconPackOption(
    val key: String,
    val label: String,
    val description: String,
) {
    MATERIAL_YOU("material_you", "Material You Themed", "Tonal monochrome icons tinted to your palette"),
    SYSTEM("system", "System Default", "Original full-color adaptive app icons"),
    MONOCHROME_INK("mono_ink", "Monochrome Ink", "Minimal high-contrast ink silhouettes"),
    CUSTOM_PACK("custom_pack", "Installed Icon Pack", "Use an installed Play Store icon pack APK"),
    ;

    companion object {
        fun fromKey(key: String?): IconPackOption = entries.find { it.key == key } ?: MATERIAL_YOU
    }
}

/** Accent seed color used for launcher chrome, Material You tiles, buttons, and highlights. */
enum class AccentColorOption(
    val key: String,
    val label: String,
    val seedColorArgb: Long,
) {
    WALLPAPER("wallpaper", "Wallpaper (Dynamic)", 0x00000000L),
    TERRACOTTA("terracotta", "Warm Terracotta", 0xFFB86B4BL),
    SAGE("sage", "Forest Sage", 0xFF4F7A5AL),
    PERIWINKLE("periwinkle", "Soft Periwinkle", 0xFF5B73B8L),
    OCEAN("ocean", "Ocean Teal", 0xFF006A6AL),
    INDIGO("indigo", "Deep Indigo", 0xFF4758B8L),
    VIOLET("violet", "Royal Violet", 0xFF7B4DA8L),
    ROSE("rose", "Crimson Rose", 0xFFB43F5FL),
    AMBER("amber", "Golden Amber", 0xFFB06D14L),
    SLATE("slate", "Monochrome Slate", 0xFF535D68L),
    ;

    companion object {
        fun fromKey(key: String?): AccentColorOption = entries.find { it.key == key } ?: WALLPAPER
    }
}

/** Material 3 color palette style controlling chroma, hue shifts, and surface tone. */
enum class ColorStyleOption(
    val key: String,
    val label: String,
    val description: String,
) {
    TONAL_SPOT("tonal_spot", "Tonal Spot", "Balanced Material You tones with calm surfaces"),
    VIBRANT("vibrant", "Vibrant", "Higher saturation accents and energetic controls"),
    EXPRESSIVE("expressive", "Expressive", "Bold contrasting secondary and tertiary hue shifts"),
    PASTEL("pastel", "Soft Pastel", "Gentle low-saturation creamy containers and muted accents"),
    MONOCHROME("monochrome", "Monochrome", "Pure neutral grayscale palette with crisp ink contrast"),
    AMOLED("amoled", "Pitch Black (AMOLED)", "True black surfaces in dark mode with sharp accents"),
    ;

    companion object {
        fun fromKey(key: String?): ColorStyleOption = entries.find { it.key == key } ?: TONAL_SPOT
    }
}

/** Background material style for the Dock and App Drawer surfaces. */
enum class SurfaceStyleOption(
    val key: String,
    val label: String,
    val description: String,
) {
    MATCH_THEME("match_theme", "Match Theme", "Follows your active Launcher Design System"),
    SOLID("solid", "Solid", "Opaque clean surface with crisp contrast"),
    LIQUID_GLASS("liquid_glass", "Liquid Glass", "QWEA0 optical rim, chromatic dispersion & tilt-reactive specular light"),
    FROSTED_GLASS("frosted_glass", "Material 3 Frosted", "Real-time frosted acrylic blur, diffused sheen & hairline edge"),
    TRANSPARENT("transparent", "Transparent", "No container backdrop, icons float over wallpaper"),
    ;

    companion object {
        fun fromKey(key: String?): SurfaceStyleOption = entries.find { it.key == key } ?: MATCH_THEME
    }
}

/** Custom background color swatch for the Dock and App Drawer. */
enum class SurfaceTintOption(
    val key: String,
    val label: String,
    val previewColorArgb: Long,
) {
    THEME_SURFACE("theme_surface", "Theme Surface", 0x00000000L),
    PRIMARY_CONTAINER("primary_container", "Accent Tint", 0x00000001L),
    SECONDARY_CONTAINER("secondary_container", "Secondary Tint", 0x00000002L),
    PURE_BLACK("pure_black", "Pure Black", 0xFF000000L),
    CHARCOAL("charcoal", "Charcoal", 0xFF1A1C20L),
    WARM_CREAM("warm_cream", "Warm Cream", 0xFFF5EFE6L),
    FROST_WHITE("frost_white", "Frost White", 0xFFFFFFFFL),
    NAVY("navy", "Midnight Navy", 0xFF121C34L),
    FOREST("forest", "Deep Forest", 0xFF13261CL),
    TERRACOTTA("terracotta", "Warm Clay", 0xFF3E241BL),
    ;

    companion object {
        fun fromKey(key: String?): SurfaceTintOption = entries.find { it.key == key } ?: THEME_SURFACE
    }
}

/** Persisted Android AppWidget instance pinned to the launcher home screen. */
@Immutable
data class PinnedWidgetEntry(
    val appWidgetId: Int,
    val providerComponent: String,
    val label: String,
    val heightDp: Int = 180,
    val paneIndex: Int = 0,
    val spanFullWidth: Boolean = false,
    val pageIndex: Int = 0,
    val placeAtBottom: Boolean = false,
    val spanCols: Int = 4,
    val spanRows: Int = 2,
    val offsetXFraction: Float = 0f,
    val offsetYFraction: Float = -1f,
    val isUnfolded: Boolean = false,
    val stackId: String = "",
    val stackOrder: Int = 0,
) {
    fun encode(): String =
        "$appWidgetId|$providerComponent|${label.replace("|", " ")}|$heightDp|$paneIndex|$spanFullWidth|$pageIndex|$placeAtBottom|$spanCols|$spanRows|$offsetXFraction|$offsetYFraction|$isUnfolded|${stackId.replace("|", "")}|$stackOrder"

    companion object {
        fun decode(raw: String): PinnedWidgetEntry? {
            val parts = raw.split('|')
            if (parts.size < 4) return null
            val id = parts[0].toIntOrNull() ?: return null
            val h = parts[3].toIntOrNull() ?: 180
            val pane = parts.getOrNull(4)?.toIntOrNull() ?: 0
            val full = parts.getOrNull(5)?.toBooleanStrictOrNull() ?: false
            val page = parts.getOrNull(6)?.toIntOrNull() ?: 0
            val bottom = parts.getOrNull(7)?.toBooleanStrictOrNull() ?: false
            val cols = parts.getOrNull(8)?.toIntOrNull() ?: if (full) 4 else 4
            val rows = parts.getOrNull(9)?.toIntOrNull() ?: ((h + 40) / 88).coerceIn(1, 5)
            val offX = parts.getOrNull(10)?.toFloatOrNull()?.coerceIn(0f, 1f) ?: 0f
            val offY = parts.getOrNull(11)?.toFloatOrNull()?.let { if (it < 0f) -1f else it.coerceIn(0f, 1f) } ?: -1f
            val unfolded = parts.getOrNull(12)?.toBooleanStrictOrNull() ?: false
            val stackId = parts.getOrNull(13)?.trim().orEmpty()
            val stackOrder = parts.getOrNull(14)?.toIntOrNull()?.coerceAtLeast(0) ?: 0
            return PinnedWidgetEntry(
                appWidgetId = id,
                providerComponent = parts[1],
                label = parts[2],
                heightDp = h.coerceIn(72, 720),
                paneIndex = pane.coerceIn(0, 1),
                spanFullWidth = full,
                pageIndex = page.coerceAtLeast(0),
                placeAtBottom = bottom,
                spanCols = cols.coerceIn(1, 8),
                spanRows = rows.coerceIn(1, 5),
                offsetXFraction = offX,
                offsetYFraction = offY,
                isUnfolded = unfolded,
                stackId = stackId,
                stackOrder = stackOrder,
            )
        }
    }
}

/** How many mini icons a folder icon previews. */
enum class FolderPreviewGrid(val key: String, val label: String) {
    GRID_2X2("2x2", "2×2"),
    GRID_3X3("3x3", "3×3"),

    /** 2×2 for up to 4 apps, 3×3 above that. */
    AUTO("auto", "Auto"),
    ;

    companion object {
        fun fromKey(key: String?): FolderPreviewGrid = entries.firstOrNull { it.key == key } ?: GRID_2X2
    }
}

/**
 * A folder tile's tap / swipe actions, stored as an Int: [OPEN] opens the folder, [NONE] does nothing,
 * and 0, 1, … launches the app at that position inside the folder.
 */
object FolderGesture {
    const val OPEN = -2
    const val NONE = -1
}

/** Persisted Home Screen folder containing grouped app icons (supported in Lawnchair backup restore). */
@Immutable
data class HomeFolderEntry(
    val id: String,
    val title: String,
    val pageIndex: Int = 0,
    val packages: List<String> = emptyList(),
    val isUnfolded: Boolean = false,
    /** Cover mode: tapping launches the first app, swiping up opens the folder. */
    val coverMode: Boolean = false,
    /** [FolderGesture] for a swipe up on the folder icon (ignored in cover mode, where swipe up opens it). */
    val swipeUpAction: Int = FolderGesture.NONE,
    /** [FolderGesture] for a swipe down on the folder icon. */
    val swipeDownAction: Int = FolderGesture.NONE,
    val previewGrid: FolderPreviewGrid = FolderPreviewGrid.GRID_2X2,
    /** Id of the folder this one is nested in, or null for a folder placed on Home (see [NestedFolders]). */
    val parentId: String? = null,
    /** Nested folders only: position among the parent's apps and sub-folders (-1 = after everything). */
    val positionInParent: Int = -1,
    /** Large folder: takes 2×2 Home cells and shows its first apps as tappable icons (Home folders only). */
    val large: Boolean = false,
) {
    /** Action for a tap on the folder icon. */
    val tapAction: Int get() = if (coverMode) 0 else FolderGesture.OPEN

    /** Action for a swipe up on the folder icon. */
    val effectiveSwipeUp: Int get() = if (coverMode) FolderGesture.OPEN else swipeUpAction

    /** True when the folder icon handles vertical swipes itself (Home swipe gestures must yield to it). */
    val ownsSwipes: Boolean get() = effectiveSwipeUp != FolderGesture.NONE || swipeDownAction != FolderGesture.NONE

    /** Number of preview rows/columns on the folder icon for [appCount] installed apps. */
    fun previewColumns(appCount: Int): Int = when (previewGrid) {
        FolderPreviewGrid.GRID_2X2 -> 2
        FolderPreviewGrid.GRID_3X3 -> 3
        FolderPreviewGrid.AUTO -> if (appCount <= 4) 2 else 3
    }

    fun encode(): String {
        val safeTitle = title.replace("|", " ").replace(";", " ").trim()
        val safeId = id.replace("|", "_").replace(";", "_")
        val pkgs = packages.filter { it.isNotBlank() }.distinct().joinToString(",")
        // Fields after isUnfolded are optional: older versions ignore them, and they default when missing.
        val safeParent = parentId?.replace("|", "_")?.replace(";", "_").orEmpty()
        return "$safeId|$safeTitle|$pageIndex|$pkgs|$isUnfolded|$coverMode|$swipeUpAction|$swipeDownAction|${previewGrid.key}|$safeParent|$positionInParent|$large"
    }

    companion object {
        /** Clamps a stored gesture to a valid value. */
        fun sanitizeGesture(value: Int?): Int = when {
            value == null -> FolderGesture.NONE
            value == FolderGesture.OPEN || value == FolderGesture.NONE -> value
            value in 0..8 -> value
            else -> FolderGesture.NONE
        }

        /** [allowEmpty] keeps folders without apps (a Home folder may hold only sub-folders). */
        fun decode(raw: String, allowEmpty: Boolean = false): HomeFolderEntry? {
            val parts = raw.split('|')
            if (parts.size < 4) return null
            val id = parts[0].trim().ifEmpty { return null }
            val title = parts[1].trim().ifEmpty { "Folder" }
            val page = parts[2].toIntOrNull()?.coerceAtLeast(0) ?: 0
            val pkgs = parts[3].split(',').map { it.trim() }.filter { it.isNotEmpty() }.distinct()
            if (pkgs.isEmpty() && !allowEmpty) return null
            val unfolded = parts.getOrNull(4)?.toBooleanStrictOrNull() ?: false
            return HomeFolderEntry(
                id = id,
                title = title,
                pageIndex = page,
                packages = pkgs,
                isUnfolded = unfolded,
                coverMode = parts.getOrNull(5)?.toBooleanStrictOrNull() ?: false,
                swipeUpAction = sanitizeGesture(parts.getOrNull(6)?.toIntOrNull()),
                swipeDownAction = sanitizeGesture(parts.getOrNull(7)?.toIntOrNull()),
                previewGrid = FolderPreviewGrid.fromKey(parts.getOrNull(8)),
                parentId = parts.getOrNull(9)?.trim()?.takeIf { it.isNotEmpty() && it != id },
                positionInParent = parts.getOrNull(10)?.toIntOrNull()?.coerceAtLeast(-1) ?: -1,
                large = parts.getOrNull(11)?.toBooleanStrictOrNull() ?: false,
            )
        }
    }
}

/**
 * Pure helpers for folder tile gestures, shared by Home and the app drawer.
 */
object FolderGestures {
    /** Package to launch for a launch [action] (0-based index into the installed apps), or null. */
    fun packageFor(folder: HomeFolderEntry, action: Int, isInstalled: (String) -> Boolean): String? {
        if (action < 0) return null
        return folder.packages.filter(isInstalled).getOrNull(action)
    }

    /** Folder card column count: sized to the item count, capped at [maxColumns]. */
    fun autoColumns(itemCount: Int, maxColumns: Int): Int = when {
        itemCount <= 4 -> 2
        itemCount <= 9 -> 3
        else -> 4
    }.coerceAtMost(maxColumns).coerceAtLeast(1)
}

object PrefKeys {
    val COVER_COLUMNS = intPreferencesKey("cover_columns")
    val UNFOLDED_COLUMNS = intPreferencesKey("unfolded_columns")
    val COVER_ROWS = intPreferencesKey("cover_rows")
    val UNFOLDED_ROWS = intPreferencesKey("unfolded_rows")
    val ICON_SIZE = floatPreferencesKey("icon_size")
    val SHOW_LABELS = booleanPreferencesKey("show_labels")
    val DOCK_PACKAGES = stringSetPreferencesKey("dock_packages")
    val DOCK_ORDER = stringPreferencesKey("dock_order")
    val UNFOLDED_DOCK_ORDER = stringPreferencesKey("unfolded_dock_order")

    // Foldable settings
    val FOLD_HOME_LAYOUT = stringPreferencesKey("fold_home_layout")
    val FOLD_PAGE_ORDER = stringPreferencesKey("fold_page_order")
    val FOLD_DOCK_MODE = stringPreferencesKey("fold_dock_mode")
    val FOLD_DRAWER_LAYOUT = stringPreferencesKey("fold_drawer_layout")
    val FOLD_TRANSITION_STYLE = stringPreferencesKey("fold_transition_style")
    val FOLD_ANIMATION_SPEED = floatPreferencesKey("fold_animation_speed")
    val FLEX_STANDBY_ENABLED = booleanPreferencesKey("flex_standby_enabled")
    val FLEX_STANDBY_SHOW_SECONDS = booleanPreferencesKey("flex_standby_show_seconds")
    val FLEX_STANDBY_MODE = stringPreferencesKey("flex_standby_mode")
    val FLEX_STANDBY_SCENE = stringPreferencesKey("flex_standby_scene")
    val FLEX_STANDBY_CLOCK_STYLE = stringPreferencesKey("flex_standby_clock_style")
    val PHONE_STANDBY_AUTO_CHARGING_LANDSCAPE = booleanPreferencesKey("phone_standby_auto_charging_landscape")
    val FOLD_AFTER_FOLD = stringPreferencesKey("fold_after_fold")
    val FOLD_TRACK_HINGE = booleanPreferencesKey("fold_track_hinge")
    val FOLD_INDEPENDENT_INITIALIZED = booleanPreferencesKey("fold_independent_initialized")

    val COVER_HOME_ORDER = stringPreferencesKey("cover_home_order")
    val UNFOLDED_HOME_ORDER = stringPreferencesKey("unfolded_home_order")

    // Expressive / Liquid Glass / Material 3 Frosted / Lite visual style
    val LAUNCHER_STYLE = stringPreferencesKey("exp_launcher_style")
    val GLASS_OPACITY = floatPreferencesKey("exp_glass_opacity")
    val GLASS_BLUR_STRENGTH = floatPreferencesKey("exp_glass_blur")
    val GLASS_HIGHLIGHT_STRENGTH = floatPreferencesKey("exp_glass_highlight")
    val LIQUID_SENSOR_LIGHTING = booleanPreferencesKey("exp_liquid_sensor_lighting")
    val LIQUID_REFRACTION_STRENGTH = floatPreferencesKey("exp_liquid_refraction")
    val FROSTED_REDUCE_TRANSPARENCY = booleanPreferencesKey("exp_frosted_reduce_transparency")
    val GLASS_SETTINGS_SCREEN = booleanPreferencesKey("exp_glass_settings_screen")
    val AURORA_RIM_GLOW = floatPreferencesKey("exp_aurora_rim_glow")
    val DRAWER_REMEMBER_SCROLL = booleanPreferencesKey("lc_drawer_remember_scroll")
    val DRAWER_SCROLL_BAR = booleanPreferencesKey("lc_drawer_scroll_bar")
    val DRAWER_ICON_SCALE = floatPreferencesKey("lc_drawer_icon_scale")
    val DOCK_ICON_SCALE = floatPreferencesKey("lc_dock_icon_scale")
    val DOCK_SIDE_PADDING = floatPreferencesKey("lc_dock_side_padding")
    val DOCK_VERTICAL_PADDING = floatPreferencesKey("lc_dock_vertical_padding")
    val QSB_SIDE_PADDING = floatPreferencesKey("lc_qsb_side_padding")
    val QSB_PIXEL_WIDGET_ID = intPreferencesKey("lc_qsb_pixel_widget_id")
    val QSB_VERTICAL_PADDING = floatPreferencesKey("lc_qsb_vertical_padding")
    val DRAWER_CATEGORIZED = booleanPreferencesKey("lc_drawer_categorized")
    val HOME_INFINITE_SCROLL = booleanPreferencesKey("lc_home_infinite_scroll")
    val APP_DRAWER_ENABLED = booleanPreferencesKey("lc_app_drawer_enabled")
    val HOME_ONLY_BACKUP = stringPreferencesKey("lc_home_only_backup")
    val WALLPAPER_SCROLLS = booleanPreferencesKey("lc_wallpaper_scrolls")
    val WIDGET_ROUND_CORNERS = booleanPreferencesKey("lc_widget_round_corners")
    val EXPRESSIVE_BOUNCE = floatPreferencesKey("exp_bounce")

    // Movable icons & widgets settings
    val ALLOW_MOVABLE_ITEMS = booleanPreferencesKey("exp_movable_items")
    val DRAG_HAPTICS = booleanPreferencesKey("exp_drag_haptics")
    val EDIT_GRID_GUIDES = booleanPreferencesKey("exp_edit_grid_guides")
    val ALLOW_WIDGET_RESIZE = booleanPreferencesKey("exp_widget_resize")

    // General, home, dock, drawer, gesture & widget settings
    val ICON_SHAPE = stringPreferencesKey("lc_icon_shape")
    val DARK_THEME = stringPreferencesKey("lc_dark_theme")
    val USE_DYNAMIC_COLORS = booleanPreferencesKey("lc_dynamic_colors")
    val ACCENT_COLOR = stringPreferencesKey("lc_accent_color")
    val COLOR_STYLE = stringPreferencesKey("lc_color_style")
    val WALLPAPER_SCRIM = floatPreferencesKey("lc_wallpaper_scrim")

    val SHOW_AT_A_GLANCE = booleanPreferencesKey("lc_show_at_a_glance")
    val AT_A_GLANCE_POSTURE = booleanPreferencesKey("lc_at_a_glance_posture")
    val SHOW_SEARCH_BAR = booleanPreferencesKey("lc_show_search_bar")
    val SEARCH_BAR_PROVIDER = stringPreferencesKey("lc_search_provider")
    val SEARCH_BAR_PLACEMENT = stringPreferencesKey("lc_search_placement")
    val SEARCH_BAR_STYLE = stringPreferencesKey("lc_search_style")
    val SEARCH_BAR_LOOK = stringPreferencesKey("lc_search_look")
    val SEARCH_BAR_VOICE = booleanPreferencesKey("lc_search_voice")
    val SEARCH_BAR_LENS = booleanPreferencesKey("lc_search_lens")
    val SEARCH_BAR_APP_PAIR = booleanPreferencesKey("lc_search_app_pair")
    val GOOGLE_FEED = booleanPreferencesKey("lc_enable_google_feed")
    val SHOW_PAGE_INDICATOR = booleanPreferencesKey("lc_show_page_indicator")
    val LOCK_DESKTOP = booleanPreferencesKey("lc_lock_desktop")
    val ONBOARDING_COMPLETED = booleanPreferencesKey("lc_onboarding_completed")
    val ICON_PACK_MODE = stringPreferencesKey("lc_icon_pack_mode")
    val ICON_PACK_PACKAGE = stringPreferencesKey("lc_icon_pack_pkg")

    val SHOW_DOCK = booleanPreferencesKey("lc_show_dock")
    val SHOW_DOCK_BACKGROUND = booleanPreferencesKey("lc_show_dock_bg")
    val COVER_DOCK_SLOTS = intPreferencesKey("lc_cover_dock_slots")
    val DOCK_SURFACE_STYLE = stringPreferencesKey("lc_dock_surface_style")
    val DOCK_BG_COLOR = stringPreferencesKey("lc_dock_bg_color")
    val DOCK_BG_ALPHA = floatPreferencesKey("lc_dock_bg_alpha")

    val DRAWER_SHOW_SUGGESTIONS = booleanPreferencesKey("lc_drawer_suggestions")
    val DRAWER_SEARCH_BOTTOM = booleanPreferencesKey("lc_drawer_search_bottom")
    val DRAWER_FAST_SCROLLER = booleanPreferencesKey("lc_drawer_az_rail")
    val DRAWER_COLUMNS_EXPANDED = intPreferencesKey("lc_drawer_cols_expanded")
    val UNFOLDED_DRAWER_PAGES_ROWS = intPreferencesKey("lc_unfolded_drawer_pages_rows")
    val DRAWER_SURFACE_STYLE = stringPreferencesKey("lc_drawer_surface_style")
    val DRAWER_BG_COLOR = stringPreferencesKey("lc_drawer_bg_color")
    val DRAWER_BG_ALPHA = floatPreferencesKey("lc_drawer_bg_alpha")
    val HIDDEN_PACKAGES = stringSetPreferencesKey("lc_hidden_packages")
    val RECENT_PACKAGES = stringPreferencesKey("lc_recent_packages")

    val SWIPE_UP_ACTION = stringPreferencesKey("lc_swipe_up_action")
    val TWO_FINGER_SWIPE_UP_ACTION = stringPreferencesKey("lc_two_finger_swipe_up_action")
    val TWO_FINGER_SWIPE_DOWN_ACTION = stringPreferencesKey("lc_two_finger_swipe_down_action")
    val SWIPE_DOWN_ACTION = stringPreferencesKey("lc_swipe_down_action")
    val DOUBLE_TAP_ACTION = stringPreferencesKey("lc_double_tap_action")
    val HOME_BUTTON_ACTION = stringPreferencesKey("lc_home_button_action")
    val SWIPE_UP_ANYWHERE = booleanPreferencesKey("lc_swipe_up_anywhere")
    val GESTURE_SENSITIVITY = floatPreferencesKey("lc_gesture_sensitivity")
    val APP_PAIR_FIRST = stringPreferencesKey("lc_app_pair_first")
    val APP_PAIR_SECOND = stringPreferencesKey("lc_app_pair_second")

    // Home page swipe animation, wallpaper depth/top shadow, popup menu items & widget styling
    val HOME_SWIPE_ANIMATION = stringPreferencesKey("lc_home_swipe_anim")
    val WALLPAPER_DEPTH_EFFECT = booleanPreferencesKey("lc_wallpaper_depth")
    val WALLPAPER_TOP_SHADOW = booleanPreferencesKey("lc_wallpaper_top_shadow")
    val WALLPAPER_TOP_SHADOW_STRENGTH = floatPreferencesKey("lc_wallpaper_top_shadow_strength")

    val POPUP_SHOW_WALLPAPER = booleanPreferencesKey("lc_popup_wallpaper")
    val POPUP_SHOW_WIDGETS = booleanPreferencesKey("lc_popup_widgets")
    val POPUP_SHOW_HOME_SETTINGS = booleanPreferencesKey("lc_popup_home_settings")
    val POPUP_SHOW_APP_DRAWER = booleanPreferencesKey("lc_popup_app_drawer")
    val POPUP_SHOW_LOCK_LAYOUT = booleanPreferencesKey("lc_popup_lock_layout")
    val POPUP_SHOW_FOLDABLE = booleanPreferencesKey("lc_popup_foldable")
    val POPUP_SHOW_EDIT_HOME = booleanPreferencesKey("lc_popup_edit_home")
    val DEFAULT_HOME_PAGE_INDEX = intPreferencesKey("lc_default_home_page_index")

    val WIDGET_CORNER_RADIUS_DP = floatPreferencesKey("lc_widget_corner_radius")
    val WIDGET_PADDING_DP = floatPreferencesKey("lc_widget_padding")
    val WIDGET_SPACING_DP = floatPreferencesKey("lc_widget_spacing")
    val WIDGET_SHOW_BACKGROUND = booleanPreferencesKey("lc_widget_show_bg")

    val FOLDER_POPUP_MODE = stringPreferencesKey("lc_folder_popup_mode")
    val FOLDER_AUTO_SIZE = booleanPreferencesKey("folder_auto_size")
    val FOLDER_OPEN_ANIMATION = stringPreferencesKey("lc_folder_open_anim")
    val DRAWER_TRANSITION_ANIMATION = stringPreferencesKey("lc_drawer_transition_anim")
    val POPUP_MENU_ANIMATION = stringPreferencesKey("lc_popup_menu_anim")
    val APP_OPEN_ANIMATION = stringPreferencesKey("lc_app_open_anim")
    val CUSTOM_APP_LABELS = stringPreferencesKey("lc_custom_app_labels")
    val CUSTOM_APP_ICONS = stringPreferencesKey("lc_custom_app_icons")

    val HOME_FOLDERS = stringPreferencesKey("lc_home_folders")
    val DRAWER_FOLDERS = stringPreferencesKey("drawer_folders")
    val NESTED_FOLDERS = stringPreferencesKey("nested_folders")
    val NOTIFICATION_PREVIEWS = booleanPreferencesKey("notification_previews")
    val DRAWER_SORT_MODE = stringPreferencesKey("drawer_sort_mode")
    val DRAWER_ORDER = stringPreferencesKey("drawer_order")
    val PINNED_WIDGETS = stringPreferencesKey("lc_pinned_widgets")

    // Experimental Persistent Taskbar (Recents + Dock + Floating Drawer Overlay)
    val TASKBAR_ENABLED = booleanPreferencesKey("exp_taskbar_enabled")
    val TASKBAR_DISPLAY_MODE = stringPreferencesKey("exp_taskbar_display_mode")
    val TASKBAR_ENABLE_OUTER_SCREEN = booleanPreferencesKey("exp_taskbar_enable_outer_screen")
    val TASKBAR_SHOW_ON_INNER_HOME = booleanPreferencesKey("exp_taskbar_show_on_inner_home")
    val TASKBAR_SHOW_DOCK_APPS = booleanPreferencesKey("exp_taskbar_show_dock_apps")
    val TASKBAR_SHOW_APP_DRAWER = booleanPreferencesKey("exp_taskbar_show_app_drawer")
    val TASKBAR_RECENT_COUNT = intPreferencesKey("exp_taskbar_recent_count")
    val TASKBAR_BOTTOM_OFFSET_DP = intPreferencesKey("exp_taskbar_bottom_offset_dp")
    val TASKBAR_AUTO_HIDE_SECONDS = intPreferencesKey("exp_taskbar_auto_hide_seconds")
    val TASKBAR_OPEN_ANIMATION = stringPreferencesKey("taskbar_open_animation")
    val TASKBAR_DRAWER_TRANSITION_ANIMATION = stringPreferencesKey("exp_taskbar_drawer_transition_anim")
    val TASKBAR_SHAPE = stringPreferencesKey("exp_taskbar_shape")
    val TASKBAR_SHOW_BACKGROUND = booleanPreferencesKey("exp_taskbar_show_background")
}

/** Outline of the expanded floating taskbar. */
enum class TaskbarShape(
    val key: String,
    val label: String,
) {
    /** The design system's own corners (previous behaviour). */
    MATCH_THEME("match_theme", "Theme"),
    CAPSULE("capsule", "Capsule"),
    ROUNDED("rounded", "Rounded"),
    SQUARE("square", "Square"),
    ;

    companion object {
        fun fromKey(key: String?): TaskbarShape =
            entries.firstOrNull { it.key == key } ?: MATCH_THEME
    }
}

enum class FolderPopupMode(
    val key: String,
    val label: String,
    val description: String,
) {
    PAGINATED(
        key = "paginated",
        label = "Paginated pages",
        description = "Swipe horizontally between clean pages of apps with page indicator dots",
    ),
    SCROLLING(
        key = "scrolling",
        label = "Vertical scrolling",
        description = "Scroll smoothly up and down through all apps inside the folder",
    );

    companion object {
        fun fromKey(key: String?): FolderPopupMode =
            entries.firstOrNull { it.key == key } ?: PAGINATED
    }
}

/** Fluid animation played when opening and closing a home screen folder window. */
enum class FolderOpenAnimation(
    val key: String,
    val label: String,
    val description: String,
) {
    ONE_UI_MORPH_ICON("one_ui_morph_icon", "OneUI Icon Morph", "Anchored 1:1 morph expansion directly from clicked folder icon bounds"),
    SPRING_ZOOM("spring_zoom", "Spring Zoom", "Expressive spring scale-up with soft blur-free backdrop fade"),
    MORPH_EXPAND("morph_expand", "Fluid Expand", "Smooth elastic expansion from a compact center card"),
    SLIDE_UP("slide_up", "Glide Up", "Silky upward float with subtle scale into focus"),
    FADE("fade", "Soft Fade", "Clean minimalist opacity dissolve"),
    INSTANT("instant", "Instant", "Snappy zero-delay reveal for maximum speed"),
    ;

    companion object {
        fun fromKey(key: String?): FolderOpenAnimation =
            entries.firstOrNull { it.key == key } ?: ONE_UI_MORPH_ICON
    }
}

/** Fluid transition animation scheme played when transitioning between Home and the App Drawer. */
enum class DrawerTransitionAnimation(
    val key: String,
    val label: String,
    val description: String,
    /** Description of the same style on the floating taskbar app drawer (a card over another app). */
    val taskbarDescription: String,
) {
    SUPERNOVA_DEPTH_ZOOM(
        "supernova_depth_zoom",
        "Supernova Depth & Blur",
        "Drawer zooms in and fades while Home falls back (0.85x) and blurs",
        "Card grows from 82% and fades in place while the app behind blurs and dims",
    ),
    M3_EXPRESSIVE_SPRING(
        "m3_expressive_spring",
        "M3 Expressive Spring",
        "Bouncy slide-up with app rows popping in one after another",
        "Card springs up out of the taskbar with a slight overshoot, app rows pop in one by one",
    ),
    ONE_UI_SLIDE(
        "one_ui_slide",
        "OneUI Depth Slide",
        "Short rise and fade while Home lifts up and darkens",
        "Card rises a short distance and fades in over a strongly darkened app",
    ),
    CLASSIC_SLIDE(
        "classic_slide",
        "Classic Vertical Slide",
        "Plain 1:1 slide-up, no fade, zoom or bounce",
        "Card slides up from below the screen: no fade, zoom or blur, light dim",
    ),
    ;

    companion object {
        fun fromKey(key: String?): DrawerTransitionAnimation =
            entries.firstOrNull { it.key == key } ?: SUPERNOVA_DEPTH_ZOOM
    }
}

/** Fluid animation played when opening home long-press options and icon/folder context menus. */
enum class PopupMenuAnimation(
    val key: String,
    val label: String,
    val description: String,
) {
    SPRING_POP("spring_pop", "Spring Pop", "Bouncy Material 3 Expressive scale-in pop"),
    GLIDE_REVEAL("glide_reveal", "Glide Reveal", "Smooth vertical glide with gentle fade"),
    FADE("fade", "Soft Fade", "Clean, understated opacity dissolve"),
    INSTANT("instant", "Instant", "Immediate pop-in with minimal transition"),
    ;

    companion object {
        fun fromKey(key: String?): PopupMenuAnimation =
            entries.firstOrNull { it.key == key } ?: SPRING_POP
    }
}

/** Transition animation used when launching apps from the home screen, dock, folders, or drawer. */
enum class AppOpenAnimation(
    val key: String,
    val label: String,
    val description: String,
) {
    ONE_UI_SPRING_ZOOM("one_ui_spring_zoom", "OneUI Spring Zoom", "Samsung OneUI icon spring scale-up with desktop depth scale & scrim"),
    LAWNCHAIR_GESTURE_ZOOM("lawnchair_gesture_zoom", "Lawnchair Gesture Zoom", "AOSP Lawnchair Floating Surface & SystemUI GestureNavContract return-home transition"),
    SYSTEM_DEFAULT("system_default", "System default", "Use your device's native Android app opening transition"),
    ICON_ZOOM("icon_zoom", "Icon Zoom", "Clip-reveal zoom smoothly expanding from the tapped app icon"),
    SLIDE_UP("slide_up", "Slide Up", "App smoothly glides up from the bottom"),
    CROSSFADE("crossfade", "Crossfade", "Clean, gentle fade transition into the app"),
    HORIZONTAL_GLIDE("horizontal_glide", "Horizontal Glide", "Crisp side-slide card transition"),
    ;

    companion object {
        fun fromKey(key: String?): AppOpenAnimation =
            entries.firstOrNull { it.key == key } ?: ONE_UI_SPRING_ZOOM
    }
}

/** Display behavior for the experimental Persistent Taskbar overlay outside the launcher. */
enum class TaskbarDisplayMode(
    val key: String,
    val label: String,
    val description: String,
) {
    ALWAYS_VISIBLE(
        key = "always_visible",
        label = "Always visible pill (Recommended)",
        description = "Floating taskbar stays persistently docked above the navigation bar over other apps (swipe down anytime to tuck away)",
    ),
    AUTO_HIDE_HANDLE(
        key = "auto_hide",
        label = "Auto-hide handle",
        description = "Subtle bottom handle above the nav bar; tap or swipe up over any app to reveal recents & drawer",
    ),
    ;

    companion object {
        fun fromKey(key: String?): TaskbarDisplayMode =
            entries.firstOrNull { it.key == key } ?: ALWAYS_VISIBLE
    }
}

@Immutable
data class LauncherSettings(
    val coverColumns: Int = 4,
    val unfoldedColumns: Int = 4,
    val coverRows: Int = 5,
    val unfoldedRows: Int = 5,
    val iconSizeDp: Float = 54f,
    val showLabels: Boolean = false,
    val dockPackages: List<String> = emptyList(),
    val unfoldedDockPackages: List<String> = emptyList(),
    val homeLayout: FoldHomeLayout = FoldHomeLayout.PAGES,
    val pageOrder: FoldPageOrder = FoldPageOrder.OPENING,
    val dockMode: FoldDockMode = FoldDockMode.MERGE,
    val drawerLayout: FoldDrawerLayout = FoldDrawerLayout.EXPAND,
    val transitionStyle: FoldTransitionStyle = FoldTransitionStyle.WINDOW,
    val foldAnimationSpeed: Float = 1.0f,
    val flexStandByEnabled: Boolean = true,
    val flexStandByShowSeconds: Boolean = false,
    val flexStandByMode: FlexStandByMode = FlexStandByMode.SIMPLE,
    val flexStandByScene: FlexStandByScene = FlexStandByScene.AURORA,
    val flexStandByClockStyle: FlexStandByClockStyle = FlexStandByClockStyle.SCULPTURAL,
    val phoneStandByAutoChargingLandscape: Boolean = true,
    val afterFold: FoldAfterFold = FoldAfterFold.LAST_PANEL,
    val trackHingeAngle: Boolean = true,
    val independentInitialized: Boolean = false,
    val coverHomePages: List<List<String>> = emptyList(),
    val unfoldedHomePages: List<List<String>> = emptyList(),
    // Expressive / Liquid Glass / Material 3 Frosted Theme settings
    val launcherStyle: LauncherStyle = LauncherStyle.EXPRESSIVE,
    val glassOpacity: Float = 0.36f,
    val glassBlurStrength: Float = 0.75f,
    val glassHighlightStrength: Float = 0.90f,
    val liquidSensorLighting: Boolean = true,
    val liquidRefractionStrength: Float = 0.72f,
    val frostedReduceTransparency: Boolean = false,
    /** Liquid Glass / Material 3 Frosted look for the launcher settings screen itself. */
    val glassSettingsScreen: Boolean = true,
    /** Luminous orchid-to-cyan gradient rim intensity for the Aurora Expressive design system (0f..1.2f). */
    val auroraRimGlow: Float = 0.72f,
    /** App drawer reopens where it was last scrolled instead of at the top. */
    val drawerRememberScroll: Boolean = false,
    /** Thin draggable scroll bar on the scrolling app drawer. */
    val drawerShowScrollBar: Boolean = false,
    /** App drawer icon size relative to the global icon size (0.8x - 1.3x). */
    val drawerIconScale: Float = 1f,
    /** Dock icon size relative to the global icon size (0.8x - 1.3x). */
    val dockIconScale: Float = 1f,
    /** Extra space (dp) between the dock and the screen edges, on each side. */
    val dockSidePaddingDp: Float = 0f,
    /** Extra space (dp) above and below the dock icons inside the dock. */
    val dockVerticalPaddingDp: Float = 0f,
    /** Extra space (dp) between the Home search bar and the screen edges, on each side. */
    val searchBarSidePaddingDp: Float = 0f,
    /**
     * Bound AppWidget id of the Pixel Search app's own widget, shown in place of the drawn search
     * bar while Pixel Search is the provider (-1 = use the drawn bar). Device-specific, so it isn't
     * part of backups.
     */
    val searchBarPixelWidgetId: Int = -1,
    /** Extra space (dp) above and below the Home search bar. */
    val searchBarVerticalPaddingDp: Float = 0f,
    /** Group the app drawer by app type (Games, Productivity, ...) with filter chips. */
    val drawerCategorized: Boolean = false,
    /** Swiping past the last Home page wraps to the first (and back). */
    val homeInfiniteScroll: Boolean = false,
    /** false = Home screen only: every app lives on Home pages and there is no app drawer. */
    val appDrawerEnabled: Boolean = true,
    /** Home layout saved when switching to Home screen only, restored when the drawer comes back. */
    val homeOnlyBackup: String = "",
    /** Wallpaper slides with Home pages (parallax) instead of staying centred. */
    val wallpaperScrolls: Boolean = false,
    /** Clip widgets themselves to rounded corners (not just their background card). */
    val widgetRoundCorners: Boolean = false,
    val expressiveBounce: Float = 0.65f,
    // Movable icons & widgets settings
    val allowMovableItems: Boolean = true,
    val dragHapticsEnabled: Boolean = true,
    val showEditGridGuides: Boolean = true,
    val allowWidgetResizing: Boolean = true,
    // General & home settings
    val iconShape: IconShapeOption = IconShapeOption.ROUNDED_SQUARE,
    val iconPackMode: IconPackOption = IconPackOption.MATERIAL_YOU,
    val customIconPackPackage: String = "",
    val darkTheme: DarkThemeOption = DarkThemeOption.SYSTEM,
    val useDynamicColors: Boolean = true,
    val accentColor: AccentColorOption = AccentColorOption.WALLPAPER,
    val colorStyle: ColorStyleOption = ColorStyleOption.TONAL_SPOT,
    val wallpaperScrimAlpha: Float = 0.08f,
    val showAtAGlance: Boolean = false,
    val showAtAGlancePosture: Boolean = false,
    val showSearchBar: Boolean = true,
    val searchBarProvider: SearchBarProvider = SearchBarProvider.GOOGLE,
    val searchBarPlacement: SearchBarPlacement = SearchBarPlacement.ABOVE_DOCK,
    val searchBarCornerStyle: SearchBarCornerStyle = SearchBarCornerStyle.PILL,
    val searchBarLook: SearchBarLook = SearchBarLook.MATERIAL_YOU,
    val showSearchVoice: Boolean = true,
    val showSearchLens: Boolean = true,
    val showSearchAppPair: Boolean = false,
    val enableGoogleFeed: Boolean = true,
    val showPageIndicator: Boolean = true,
    val lockDesktop: Boolean = false,
    val hasCompletedOnboarding: Boolean = false,
    // Dock
    val showDock: Boolean = true,
    val showDockBackground: Boolean = false,
    val coverDockSlots: Int = 7,
    val dockSurfaceStyle: SurfaceStyleOption = SurfaceStyleOption.MATCH_THEME,
    val dockBackgroundColor: SurfaceTintOption = SurfaceTintOption.THEME_SURFACE,
    val dockBackgroundAlpha: Float = 0.86f,
    // App drawer
    val drawerShowSuggestions: Boolean = true,
    val drawerSearchAtBottom: Boolean = false,
    val drawerShowFastScroller: Boolean = false,
    val drawerExpandedColumns: Int = 6,
    val unfoldedDrawerPagesRows: Int = 5,
    val drawerSurfaceStyle: SurfaceStyleOption = SurfaceStyleOption.MATCH_THEME,
    val drawerBackgroundColor: SurfaceTintOption = SurfaceTintOption.THEME_SURFACE,
    val drawerBackgroundAlpha: Float = 0.96f,
    val hiddenPackages: Set<String> = emptySet(),
    val recentPackages: List<String> = emptyList(),
    // Gestures & App Pair
    val swipeUpAction: SwipeUpAction = SwipeUpAction.APP_DRAWER,
    val twoFingerSwipeUpAction: SwipeUpAction = SwipeUpAction.SEARCH,
    val twoFingerSwipeDownAction: SwipeUpAction = SwipeUpAction.NOTIFICATIONS,
    val swipeDownAction: SwipeDownAction = SwipeDownAction.NOTIFICATIONS,
    val doubleTapAction: DoubleTapAction = DoubleTapAction.NONE,
    val homeButtonAction: HomeButtonAction = HomeButtonAction.DEFAULT_PAGE,
    val swipeUpAnywhere: Boolean = true,
    val gestureSensitivity: Float = 1.0f,
    val appPairFirstPkg: String = "",
    val appPairSecondPkg: String = "",
    // Home page swipe animation, wallpaper depth/top shadow, popup menu & widget options
    val homeSwipeAnimation: HomeSwipeAnimation = HomeSwipeAnimation.SLIDE,
    val wallpaperDepthEffect: Boolean = true,
    val wallpaperTopShadow: Boolean = true,
    val wallpaperTopShadowStrength: Float = 0.42f,
    val popupShowWallpaper: Boolean = true,
    val popupShowWidgets: Boolean = true,
    val popupShowHomeSettings: Boolean = true,
    val popupShowAppDrawer: Boolean = false,
    val popupShowLockLayout: Boolean = false,
    val popupShowFoldableSettings: Boolean = false,
    val popupShowEditHomeScreen: Boolean = true,
    val defaultHomePageIndex: Int = 0,
    val widgetCornerRadiusDp: Float = 22f,
    val widgetPaddingDp: Float = 6f,
    val widgetSpacingDp: Float = 10f,
    val widgetShowBackground: Boolean = false,
    // Folder behavior, open animations & per-app icon/label customization
    val folderPopupMode: FolderPopupMode = FolderPopupMode.PAGINATED,
    /** Size the open folder card's columns to the folder's app count. */
    val folderAutoSize: Boolean = true,
    val folderOpenAnimation: FolderOpenAnimation = FolderOpenAnimation.ONE_UI_MORPH_ICON,
    val drawerTransitionAnimation: DrawerTransitionAnimation = DrawerTransitionAnimation.SUPERNOVA_DEPTH_ZOOM,
    val popupMenuAnimation: PopupMenuAnimation = PopupMenuAnimation.SPRING_POP,
    val appOpenAnimation: AppOpenAnimation = AppOpenAnimation.ONE_UI_SPRING_ZOOM,
    val customAppLabels: Map<String, String> = emptyMap(),
    val customAppIcons: Map<String, String> = emptyMap(),
    // Folders & Widgets
    val homeFolders: List<HomeFolderEntry> = emptyList(),
    /** Folders placed inside other folders (each has a [HomeFolderEntry.parentId]); never on the Home grid. */
    val nestedFolders: List<HomeFolderEntry> = emptyList(),
    /** Show the app's notifications in its long-press menu (needs Notification access). */
    val notificationPreviews: Boolean = false,
    /** App drawer folders (see [DrawerFolders]); page fields are unused. */
    val drawerFolders: List<HomeFolderEntry> = emptyList(),
    val drawerSortMode: DrawerSortMode = DrawerSortMode.ALPHABETICAL,
    /** Custom drawer order: package names and folder tokens ([DrawerFolders.orderToken]). */
    val drawerOrder: List<String> = emptyList(),
    val pinnedWidgets: List<PinnedWidgetEntry> = emptyList(),
    // Experimental Persistent Taskbar (One UI-style recents + app drawer overlay)
    val taskbarEnabled: Boolean = false,
    val taskbarDisplayMode: TaskbarDisplayMode = TaskbarDisplayMode.ALWAYS_VISIBLE,
    val taskbarEnableOnOuterScreen: Boolean = false,
    val taskbarShowOnInnerHomeScreen: Boolean = false,
    val taskbarShowDockApps: Boolean = true,
    val taskbarShowAppDrawer: Boolean = true,
    val taskbarRecentCount: Int = 3,
    val taskbarBottomOffsetDp: Int = 8,
    val taskbarAutoHideSeconds: Int = 6,
    val taskbarOpenAnimation: FolderOpenAnimation = FolderOpenAnimation.SPRING_ZOOM,
    val taskbarShape: TaskbarShape = TaskbarShape.MATCH_THEME,
    /** False = One UI style: icons float with no bar background, border or shadow. */
    val taskbarShowBackground: Boolean = true,
    val taskbarDrawerTransitionAnimation: DrawerTransitionAnimation = DrawerTransitionAnimation.SUPERNOVA_DEPTH_ZOOM,
) {
    val coverHomePackages: List<String> get() = coverHomePages.flatten().filter { it.isNotEmpty() && !HomeFolderSlots.isToken(it) }
    val unfoldedHomePackages: List<String> get() = unfoldedHomePages.flatten().filter { it.isNotEmpty() && !HomeFolderSlots.isToken(it) }

    /**
     * Returns the fixed Hotseat dock slots owned by the requested display.
     * In [FoldHomeLayout.INDEPENDENT], cover and unfolded screens maintain separate docks.
     */
    fun dockSlotsForScreen(isLargeScreen: Boolean): List<String> =
        if (isLargeScreen && homeLayout == FoldHomeLayout.INDEPENDENT) {
            unfoldedDockPackages.ifEmpty { dockPackages }
        } else {
            dockPackages
        }

    /**
     * Returns the pinned widgets owned by the requested display.
     * In [FoldHomeLayout.INDEPENDENT], cover (`!isUnfolded`) and unfolded (`isUnfolded`) screens
     * have strictly isolated widget sets. In shared layouts, both screens render cover widgets.
     */
    fun widgetsForScreen(isLargeScreen: Boolean): List<PinnedWidgetEntry> {
        val wantUnfolded = isLargeScreen && homeLayout == FoldHomeLayout.INDEPENDENT
        return pinnedWidgets.filter { it.isUnfolded == wantUnfolded }
    }

    /**
     * Returns the home folders owned by the requested display.
     * In [FoldHomeLayout.INDEPENDENT], cover (`!isUnfolded`) and unfolded (`isUnfolded`) screens
     * have strictly isolated folder sets. In shared layouts, both screens render cover folders.
     */
    fun foldersForScreen(isLargeScreen: Boolean): List<HomeFolderEntry> {
        val wantUnfolded = isLargeScreen && homeLayout == FoldHomeLayout.INDEPENDENT
        return homeFolders.filter { it.isUnfolded == wantUnfolded }
    }

    /**
     * Switches the global [launcherStyle] design system and resets sticky per-surface overrides
     * (Dock, App Drawer, Google Search Bar, background tints & opacities) so the entire launcher
     * immediately reflects the newly chosen design system globally, while still allowing
     * per-component customization afterwards.
     */
    fun withLauncherStyle(newStyle: LauncherStyle): LauncherSettings {
        val nextSearchLook = when (newStyle) {
            LauncherStyle.LIQUID_GLASS -> SearchBarLook.LIQUID_GLASS
            LauncherStyle.FROSTED_GLASS -> SearchBarLook.FROSTED_GLASS
            LauncherStyle.AURORA_EXPRESSIVE, LauncherStyle.EXPRESSIVE, LauncherStyle.LITE -> SearchBarLook.MATERIAL_YOU
        }
        val nextSearchCorner = when (newStyle) {
            LauncherStyle.LIQUID_GLASS -> SearchBarCornerStyle.GLASS
            LauncherStyle.AURORA_EXPRESSIVE, LauncherStyle.FROSTED_GLASS, LauncherStyle.EXPRESSIVE -> SearchBarCornerStyle.PILL
            LauncherStyle.LITE -> SearchBarCornerStyle.ROUNDED
        }
        val nextDockAlpha = when (newStyle) {
            LauncherStyle.AURORA_EXPRESSIVE -> 0.88f
            LauncherStyle.LIQUID_GLASS -> 0.36f
            LauncherStyle.FROSTED_GLASS -> 0.54f
            LauncherStyle.EXPRESSIVE -> 0.94f
            LauncherStyle.LITE -> 0.98f
        }
        val nextDrawerAlpha = when (newStyle) {
            LauncherStyle.AURORA_EXPRESSIVE -> 0.94f
            LauncherStyle.LIQUID_GLASS -> 0.42f
            LauncherStyle.FROSTED_GLASS -> 0.52f
            LauncherStyle.EXPRESSIVE -> 0.94f
            LauncherStyle.LITE -> 0.98f
        }
        return copy(
            launcherStyle = newStyle,
            dockSurfaceStyle = SurfaceStyleOption.MATCH_THEME,
            dockBackgroundColor = SurfaceTintOption.THEME_SURFACE,
            dockBackgroundAlpha = nextDockAlpha,
            showDockBackground = true,
            drawerSurfaceStyle = SurfaceStyleOption.MATCH_THEME,
            drawerBackgroundColor = SurfaceTintOption.THEME_SURFACE,
            drawerBackgroundAlpha = nextDrawerAlpha,
            searchBarLook = nextSearchLook,
            searchBarCornerStyle = nextSearchCorner,
        )
    }

    /**
     * Updates [homeLayout]. When switching into [FoldHomeLayout.INDEPENDENT], snapshots independent
     * unfolded pages, dock slots, and folders (if not yet populated) so edits on the outer screen
     * never leak onto the inner screen and vice versa.
     */
    fun withHomeLayout(newLayout: FoldHomeLayout): LauncherSettings {
        if (newLayout != FoldHomeLayout.INDEPENDENT) {
            return copy(homeLayout = newLayout)
        }
        val nextUnfoldedPages = if (unfoldedHomePackages.isEmpty() && coverHomePackages.isNotEmpty()) {
            coverHomePages.map { it.toList() }
        } else {
            unfoldedHomePages
        }
        val nextUnfoldedDock = if (
            unfoldedDockPackages.isEmpty() ||
            (!independentInitialized && unfoldedDockPackages.all { it.isBlank() } && dockPackages.any { it.isNotBlank() })
        ) {
            HotseatLogic.normalizeSlots(dockPackages, maxSlots = 8)
        } else {
            unfoldedDockPackages
        }
        val hasUnfoldedFolders = homeFolders.any { it.isUnfolded }
        // Folder cell tokens copied from the cover pages must point at the unfolded clones.
        val tokenRemap = HashMap<String, String>()
        val nextFolders = if (!hasUnfoldedFolders && homeFolders.any { !it.isUnfolded }) {
            val existingIds = homeFolders.mapTo(HashSet()) { it.id }
            val cloned = homeFolders
                .filter { !it.isUnfolded }
                .map { folder ->
                    var candidateId = "${folder.id}_unfolded"
                    var suffix = 2
                    while (!existingIds.add(candidateId)) {
                        candidateId = "${folder.id}_unfolded_$suffix"
                        suffix++
                    }
                    tokenRemap[HomeFolderSlots.token(folder.id)] = HomeFolderSlots.token(candidateId)
                    folder.copy(id = candidateId, isUnfolded = true)
                }
            homeFolders + cloned
        } else {
            homeFolders
        }
        val remappedUnfoldedPages = if (tokenRemap.isEmpty()) {
            nextUnfoldedPages
        } else {
            nextUnfoldedPages.map { page -> page.map { tokenRemap[it] ?: it } }
        }
        return copy(
            homeLayout = newLayout,
            independentInitialized = true,
            unfoldedHomePages = remappedUnfoldedPages,
            unfoldedDockPackages = nextUnfoldedDock,
            homeFolders = nextFolders,
        )
    }

    /**
     * Updates the cover Home screen grid size and reflows [coverHomePages] (and cover folders) so
     * bottom-row icons move cleanly up or down instead of disappearing off-screen.
     */
    fun withCoverGrid(
        newColumns: Int = coverColumns,
        newRows: Int = coverRows,
    ): LauncherSettings {
        val cols = newColumns.coerceIn(3, 6)
        val rows = newRows.coerceIn(4, 10)
        val coverContextFolders = homeFolders.filter { !it.isUnfolded }
        val materialized = HomeFolderSlots.materialize(coverHomePages, coverContextFolders)
        val reflowed = HomeReorderLogic.reflowPagesForGridChange(
            pages = materialized,
            oldCols = coverColumns,
            oldRows = coverRows,
            newCols = cols,
            newRows = rows,
            spillAcrossPages = true,
        )
        val syncedFolders = HomeFolderSlots.syncFolderPages(
            pages = reflowed,
            folders = homeFolders,
            contextIsUnfolded = false,
        )
        return copy(
            coverColumns = cols,
            coverRows = rows,
            coverHomePages = reflowed,
            homeFolders = syncedFolders,
        )
    }

    /**
     * Updates the unfolded Home screen grid size independently of the cover grid.
     * Reflows [unfoldedHomePages] (and unfolded folders) when populated, without touching
     * [coverHomePages] so Cover and Unfolded remain independent even in [FoldHomeLayout.PAGES].
     */
    fun withUnfoldedGrid(
        newColumns: Int = unfoldedColumns,
        newRows: Int = unfoldedRows,
    ): LauncherSettings {
        val cols = newColumns.coerceIn(3, 6)
        val rows = newRows.coerceIn(4, 10)
        val unfoldedContextFolders = homeFolders.filter { it.isUnfolded }
        if (unfoldedHomePages.isEmpty() && unfoldedContextFolders.isEmpty()) {
            return copy(unfoldedColumns = cols, unfoldedRows = rows)
        }
        val materialized = HomeFolderSlots.materialize(unfoldedHomePages, unfoldedContextFolders)
        val reflowed = HomeReorderLogic.reflowPagesForGridChange(
            pages = materialized,
            oldCols = unfoldedColumns,
            oldRows = unfoldedRows,
            newCols = cols,
            newRows = rows,
            spillAcrossPages = true,
        )
        val syncedFolders = HomeFolderSlots.syncFolderPages(
            pages = reflowed,
            folders = homeFolders,
            contextIsUnfolded = true,
        )
        return copy(
            unfoldedColumns = cols,
            unfoldedRows = rows,
            unfoldedHomePages = reflowed,
            homeFolders = syncedFolders,
        )
    }
}

private fun decodePackageList(encoded: String?): List<String> =
    encoded?.split(',')?.map { it.trim() }?.filter { it.isNotEmpty() }.orEmpty()

private fun encodePackageList(packages: List<String>): String =
    packages.distinct().joinToString(",")

/** Encodes fixed Hotseat slots preserving empty ("") slot positions (Lawnchair 16-dev style). */
fun encodeDockSlots(slots: List<String>, maxSlots: Int = 8): String {
    val seen = HashSet<String>()
    val normalized = List(maxSlots) { idx ->
        val raw = slots.getOrElse(idx) { "" }.trim()
        if (raw.isNotEmpty() && seen.add(raw)) raw else ""
    }
    return normalized.joinToString(",")
}

/** Decodes fixed Hotseat slots preserving empty ("") positions. */
fun decodeDockSlots(encoded: String, maxSlots: Int = 8): List<String> {
    val parts = encoded.split(',')
    val seen = HashSet<String>()
    return List(maxSlots) { idx ->
        val raw = parts.getOrElse(idx) { "" }.trim()
        if (raw.isNotEmpty() && seen.add(raw)) raw else ""
    }
}

internal fun decodeHomePages(
    encoded: String?,
    fallbackPackages: List<String> = emptyList(),
    perPage: Int = 16,
): List<List<String>> {
    if (encoded == null) {
        return if (fallbackPackages.isEmpty()) emptyList() else fallbackPackages.chunked(perPage.coerceAtLeast(1))
    }
    if (encoded.isBlank()) {
        return emptyList()
    }
    return if (encoded.contains(';')) {
        // Empty entries inside a page are free-placement gaps (empty grid cells); trailing ones are dropped.
        val rawPages = encoded.split(';')
            .map { page -> page.split(',').map { it.trim() }.dropLastWhile { it.isEmpty() } }
            .toMutableList()
        while (rawPages.size > 1 && rawPages.last().isEmpty()) {
            rawPages.removeAt(rawPages.lastIndex)
        }
        if (rawPages.all { it.isEmpty() }) emptyList() else rawPages.toList()
    } else {
        val flat = decodePackageList(encoded)
        if (flat.isEmpty()) emptyList() else flat.chunked(perPage.coerceAtLeast(1))
    }
}

internal fun encodeHomePages(pages: List<List<String>>): String {
    val seen = HashSet<String>()
    // Keep empty cells (free placement) in place; a duplicate package becomes an empty cell so nothing shifts.
    val cleaned = pages.map { page ->
        page.map { if (it.isNotEmpty() && seen.add(it)) it else EMPTY_HOME_SLOT }.dropLastWhile { it.isEmpty() }
    }.toMutableList()
    while (cleaned.size > 1 && cleaned.last().isEmpty()) {
        cleaned.removeAt(cleaned.lastIndex)
    }
    val joined = cleaned.joinToString(";") { it.joinToString(",") }
    // A single page without ';' would be read back as the legacy flat list (which drops gaps),
    // so mark it as paged format; the trailing empty page is trimmed again on decode.
    // (Also for any non-empty single page: the legacy flat format re-chunks long pages into 16s,
    // which would split a page that has folder cells or extra rows.)
    return if (cleaned.size == 1 && cleaned[0].isNotEmpty()) "$joined;" else joined
}

private fun decodeFolderList(encoded: String?, allowEmpty: Boolean = false): List<HomeFolderEntry> =
    encoded?.split(';')?.mapNotNull { HomeFolderEntry.decode(it, allowEmpty) }.orEmpty()

private fun encodeFolderList(folders: List<HomeFolderEntry>): String =
    folders.distinctBy { it.id }.joinToString(";") { it.encode() }

private fun decodeWidgetList(encoded: String?): List<PinnedWidgetEntry> =
    encoded?.split(';')?.mapNotNull { PinnedWidgetEntry.decode(it) }.orEmpty()

private fun encodeWidgetList(widgets: List<PinnedWidgetEntry>): String =
    widgets.distinctBy { it.appWidgetId }.joinToString(";") { it.encode() }

internal fun encodeStringMap(map: Map<String, String>): String =
    map.entries
        .filter { it.key.isNotBlank() && it.value.isNotBlank() }
        .joinToString("\u001E") { (k, v) ->
            "${k.replace("\u001E", "").replace("\u001F", "")}\u001F${v.replace("\u001E", "").replace("\u001F", "")}"
        }

internal fun decodeStringMap(encoded: String?): Map<String, String> {
    if (encoded.isNullOrBlank()) return emptyMap()
    val result = LinkedHashMap<String, String>()
    encoded.split("\u001E").forEach { entry ->
        val sep = entry.indexOf('\u001F')
        if (sep > 0) {
            val k = entry.substring(0, sep).trim()
            val v = entry.substring(sep + 1).trim()
            if (k.isNotEmpty() && v.isNotEmpty()) result[k] = v
        }
    }
    return result
}

fun Context.observeLauncherSettings(defaultInstalledPackages: List<String>): Flow<LauncherSettings> {
    return launcherDataStore.data.map { prefs ->
        parseLauncherSettings(prefs, defaultInstalledPackages)
    }
        .distinctUntilChanged()
        .flowOn(Dispatchers.Default)
}

/**
 * Observes [LauncherSettings] using a stable single Flow combined with [defaultInstalledPackagesFlow]
 * so app installs/updates/resumes never tear down the DataStore collector or reset settings to null.
 */
fun Context.observeLauncherSettings(
    defaultInstalledPackagesFlow: StateFlow<List<String>>,
): Flow<LauncherSettings> {
    // Parsing every page / folder / widget list is done off the main thread, and identical results
    // (e.g. a save that changed nothing) don't recompose the launcher.
    return combine(launcherDataStore.data, defaultInstalledPackagesFlow) { prefs, defaults ->
        parseLauncherSettings(prefs, defaults)
    }
        .distinctUntilChanged()
        .flowOn(Dispatchers.Default)
}

private fun parseLauncherSettings(
    prefs: Preferences,
    defaultInstalledPackages: List<String>,
): LauncherSettings {
        val legacyDockSet = prefs[PrefKeys.DOCK_PACKAGES]
        val rawDockOrder = prefs[PrefKeys.DOCK_ORDER]
        val effectiveDock = when {
            rawDockOrder != null -> decodeDockSlots(rawDockOrder, maxSlots = 8)
            legacyDockSet != null -> {
                val ordered = defaultInstalledPackages.filter { legacyDockSet.contains(it) }
                    .ifEmpty { legacyDockSet.toList() }
                List(8) { idx -> ordered.getOrElse(idx) { "" } }
            }
            else -> {
                val seeded = defaultInstalledPackages.take(5)
                List(8) { idx -> seeded.getOrElse(idx) { "" } }
            }
        }

        val rawUnfoldedDockOrder = prefs[PrefKeys.UNFOLDED_DOCK_ORDER]
        val effectiveUnfoldedDock = if (rawUnfoldedDockOrder != null) {
            decodeDockSlots(rawUnfoldedDockOrder, maxSlots = 8)
        } else {
            effectiveDock
        }

        val coverCols = (prefs[PrefKeys.COVER_COLUMNS] ?: 4).coerceIn(3, 6)
        val unfoldedCols = (prefs[PrefKeys.UNFOLDED_COLUMNS] ?: 4).coerceIn(3, 6)
        val coverRows = (prefs[PrefKeys.COVER_ROWS] ?: 5).coerceIn(4, 10)
        val unfoldedRows = (prefs[PrefKeys.UNFOLDED_ROWS] ?: 5).coerceIn(4, 10)
        val coverPerPage = (coverCols * 4).coerceAtLeast(8)
        val unfoldedPerPage = (unfoldedCols * 4).coerceAtLeast(8)

        val coverPages = decodeHomePages(
            prefs[PrefKeys.COVER_HOME_ORDER],
            defaultInstalledPackages.take(12),
            coverPerPage,
        )
        val unfoldedPages = decodeHomePages(
            prefs[PrefKeys.UNFOLDED_HOME_ORDER],
            coverPages.flatten().filter { it.isNotEmpty() },
            unfoldedPerPage,
        )
        val (homeFolders, nestedFolders) = NestedFolders.sanitize(
            home = decodeFolderList(prefs[PrefKeys.HOME_FOLDERS], allowEmpty = true),
            nested = decodeFolderList(prefs[PrefKeys.NESTED_FOLDERS], allowEmpty = true),
        )

        return LauncherSettings(
            coverColumns = coverCols,
            unfoldedColumns = unfoldedCols,
            coverRows = coverRows,
            unfoldedRows = unfoldedRows,
            iconSizeDp = prefs[PrefKeys.ICON_SIZE] ?: 54f,
            showLabels = prefs[PrefKeys.SHOW_LABELS] ?: false,
            dockPackages = effectiveDock,
            unfoldedDockPackages = effectiveUnfoldedDock,
            homeLayout = FoldHomeLayout.fromKey(prefs[PrefKeys.FOLD_HOME_LAYOUT]),
            pageOrder = FoldPageOrder.fromKey(prefs[PrefKeys.FOLD_PAGE_ORDER]),
            dockMode = FoldDockMode.fromKey(prefs[PrefKeys.FOLD_DOCK_MODE]),
            drawerLayout = FoldDrawerLayout.fromKey(prefs[PrefKeys.FOLD_DRAWER_LAYOUT]),
            transitionStyle = FoldTransitionStyle.fromKey(prefs[PrefKeys.FOLD_TRANSITION_STYLE]),
            foldAnimationSpeed = (prefs[PrefKeys.FOLD_ANIMATION_SPEED] ?: 1.0f)
                .coerceIn(FoldTunables.MIN_ANIMATION_SPEED, FoldTunables.MAX_ANIMATION_SPEED),
        flexStandByEnabled = prefs[PrefKeys.FLEX_STANDBY_ENABLED] ?: true,
        flexStandByShowSeconds = prefs[PrefKeys.FLEX_STANDBY_SHOW_SECONDS] ?: false,
        flexStandByMode = FlexStandByMode.fromKey(prefs[PrefKeys.FLEX_STANDBY_MODE]),
        flexStandByScene = FlexStandByScene.fromKey(prefs[PrefKeys.FLEX_STANDBY_SCENE]),
        flexStandByClockStyle = FlexStandByClockStyle.fromKey(prefs[PrefKeys.FLEX_STANDBY_CLOCK_STYLE]),
        phoneStandByAutoChargingLandscape = prefs[PrefKeys.PHONE_STANDBY_AUTO_CHARGING_LANDSCAPE] ?: true,
            afterFold = FoldAfterFold.fromKey(prefs[PrefKeys.FOLD_AFTER_FOLD]),
            trackHingeAngle = prefs[PrefKeys.FOLD_TRACK_HINGE] ?: true,
            independentInitialized = prefs[PrefKeys.FOLD_INDEPENDENT_INITIALIZED] ?: false,
            coverHomePages = coverPages,
            unfoldedHomePages = unfoldedPages,
            launcherStyle = LauncherStyle.fromKey(prefs[PrefKeys.LAUNCHER_STYLE]),
            glassOpacity = prefs[PrefKeys.GLASS_OPACITY] ?: 0.36f,
            glassBlurStrength = prefs[PrefKeys.GLASS_BLUR_STRENGTH] ?: 0.75f,
            glassHighlightStrength = prefs[PrefKeys.GLASS_HIGHLIGHT_STRENGTH] ?: 0.90f,
            liquidSensorLighting = prefs[PrefKeys.LIQUID_SENSOR_LIGHTING] ?: true,
            liquidRefractionStrength = (prefs[PrefKeys.LIQUID_REFRACTION_STRENGTH] ?: 0.72f).coerceIn(0f, 1f),
            frostedReduceTransparency = prefs[PrefKeys.FROSTED_REDUCE_TRANSPARENCY] ?: false,
        glassSettingsScreen = prefs[PrefKeys.GLASS_SETTINGS_SCREEN] ?: true,
        auroraRimGlow = (prefs[PrefKeys.AURORA_RIM_GLOW] ?: 0.72f).coerceIn(0f, 1.2f),
        drawerRememberScroll = prefs[PrefKeys.DRAWER_REMEMBER_SCROLL] ?: false,
        drawerShowScrollBar = prefs[PrefKeys.DRAWER_SCROLL_BAR] ?: false,
        drawerIconScale = (prefs[PrefKeys.DRAWER_ICON_SCALE] ?: 1f).coerceIn(0.8f, 1.3f),
        dockIconScale = (prefs[PrefKeys.DOCK_ICON_SCALE] ?: 1f).coerceIn(0.8f, 1.3f),
        dockSidePaddingDp = (prefs[PrefKeys.DOCK_SIDE_PADDING] ?: 0f).coerceIn(0f, 48f),
        dockVerticalPaddingDp = (prefs[PrefKeys.DOCK_VERTICAL_PADDING] ?: 0f).coerceIn(0f, 16f),
        searchBarSidePaddingDp = (prefs[PrefKeys.QSB_SIDE_PADDING] ?: 0f).coerceIn(0f, 48f),
        searchBarPixelWidgetId = prefs[PrefKeys.QSB_PIXEL_WIDGET_ID] ?: -1,
        searchBarVerticalPaddingDp = (prefs[PrefKeys.QSB_VERTICAL_PADDING] ?: 0f).coerceIn(0f, 24f),
        drawerCategorized = prefs[PrefKeys.DRAWER_CATEGORIZED] ?: false,
        homeInfiniteScroll = prefs[PrefKeys.HOME_INFINITE_SCROLL] ?: false,
        appDrawerEnabled = prefs[PrefKeys.APP_DRAWER_ENABLED] ?: true,
        homeOnlyBackup = prefs[PrefKeys.HOME_ONLY_BACKUP] ?: "",
        wallpaperScrolls = prefs[PrefKeys.WALLPAPER_SCROLLS] ?: false,
        widgetRoundCorners = prefs[PrefKeys.WIDGET_ROUND_CORNERS] ?: false,
            expressiveBounce = prefs[PrefKeys.EXPRESSIVE_BOUNCE] ?: 0.65f,
            allowMovableItems = prefs[PrefKeys.ALLOW_MOVABLE_ITEMS] ?: true,
            dragHapticsEnabled = prefs[PrefKeys.DRAG_HAPTICS] ?: true,
            showEditGridGuides = prefs[PrefKeys.EDIT_GRID_GUIDES] ?: true,
            allowWidgetResizing = prefs[PrefKeys.ALLOW_WIDGET_RESIZE] ?: true,
            iconShape = if (prefs[PrefKeys.ICON_SHAPE] != null) IconShapeOption.fromKey(prefs[PrefKeys.ICON_SHAPE]) else IconShapeOption.ROUNDED_SQUARE,
            iconPackMode = IconPackOption.fromKey(prefs[PrefKeys.ICON_PACK_MODE]),
            customIconPackPackage = prefs[PrefKeys.ICON_PACK_PACKAGE].orEmpty(),
            darkTheme = DarkThemeOption.fromKey(prefs[PrefKeys.DARK_THEME]),
            useDynamicColors = prefs[PrefKeys.USE_DYNAMIC_COLORS] ?: true,
            accentColor = AccentColorOption.fromKey(prefs[PrefKeys.ACCENT_COLOR]),
            colorStyle = ColorStyleOption.fromKey(prefs[PrefKeys.COLOR_STYLE]),
            wallpaperScrimAlpha = prefs[PrefKeys.WALLPAPER_SCRIM] ?: 0.08f,
            showAtAGlance = false,
            showAtAGlancePosture = false,
            showSearchBar = prefs[PrefKeys.SHOW_SEARCH_BAR] ?: true,
            searchBarProvider = SearchBarProvider.fromKey(prefs[PrefKeys.SEARCH_BAR_PROVIDER]),
            searchBarPlacement = SearchBarPlacement.fromKey(prefs[PrefKeys.SEARCH_BAR_PLACEMENT]),
            searchBarCornerStyle = SearchBarCornerStyle.fromKey(prefs[PrefKeys.SEARCH_BAR_STYLE]),
            searchBarLook = SearchBarLook.fromKey(prefs[PrefKeys.SEARCH_BAR_LOOK]),
            showSearchVoice = prefs[PrefKeys.SEARCH_BAR_VOICE] ?: true,
            showSearchLens = prefs[PrefKeys.SEARCH_BAR_LENS] ?: true,
            showSearchAppPair = prefs[PrefKeys.SEARCH_BAR_APP_PAIR] ?: false,
            enableGoogleFeed = prefs[PrefKeys.GOOGLE_FEED] ?: true,
            showPageIndicator = prefs[PrefKeys.SHOW_PAGE_INDICATOR] ?: true,
            lockDesktop = prefs[PrefKeys.LOCK_DESKTOP] ?: false,
            hasCompletedOnboarding = prefs[PrefKeys.ONBOARDING_COMPLETED] ?: false,
            showDock = prefs[PrefKeys.SHOW_DOCK] ?: true,
            showDockBackground = prefs[PrefKeys.SHOW_DOCK_BACKGROUND] ?: false,
            coverDockSlots = (prefs[PrefKeys.COVER_DOCK_SLOTS] ?: 7).coerceIn(3, 7),
            dockSurfaceStyle = SurfaceStyleOption.fromKey(prefs[PrefKeys.DOCK_SURFACE_STYLE]),
            dockBackgroundColor = SurfaceTintOption.fromKey(prefs[PrefKeys.DOCK_BG_COLOR]),
            dockBackgroundAlpha = (prefs[PrefKeys.DOCK_BG_ALPHA] ?: 0.86f).coerceIn(0.15f, 1f),
            drawerShowSuggestions = prefs[PrefKeys.DRAWER_SHOW_SUGGESTIONS] ?: true,
            drawerSearchAtBottom = prefs[PrefKeys.DRAWER_SEARCH_BOTTOM] ?: false,
            drawerShowFastScroller = prefs[PrefKeys.DRAWER_FAST_SCROLLER] ?: false,
            drawerExpandedColumns = (prefs[PrefKeys.DRAWER_COLUMNS_EXPANDED] ?: 6).coerceIn(5, 8),
            unfoldedDrawerPagesRows = (prefs[PrefKeys.UNFOLDED_DRAWER_PAGES_ROWS] ?: 5).coerceIn(3, 7),
            drawerSurfaceStyle = SurfaceStyleOption.fromKey(prefs[PrefKeys.DRAWER_SURFACE_STYLE]),
            drawerBackgroundColor = SurfaceTintOption.fromKey(prefs[PrefKeys.DRAWER_BG_COLOR]),
            drawerBackgroundAlpha = (prefs[PrefKeys.DRAWER_BG_ALPHA] ?: 0.52f).coerceIn(0.05f, 1f),
            hiddenPackages = prefs[PrefKeys.HIDDEN_PACKAGES] ?: emptySet(),
            recentPackages = decodePackageList(prefs[PrefKeys.RECENT_PACKAGES]),
            swipeUpAction = SwipeUpAction.fromKey(prefs[PrefKeys.SWIPE_UP_ACTION]),
            twoFingerSwipeUpAction = SwipeUpAction.fromKey(prefs[PrefKeys.TWO_FINGER_SWIPE_UP_ACTION]),
            twoFingerSwipeDownAction = SwipeUpAction.fromKey(prefs[PrefKeys.TWO_FINGER_SWIPE_DOWN_ACTION]),
            swipeDownAction = SwipeDownAction.fromKey(prefs[PrefKeys.SWIPE_DOWN_ACTION]),
            doubleTapAction = DoubleTapAction.fromKey(prefs[PrefKeys.DOUBLE_TAP_ACTION]),
            homeButtonAction = HomeButtonAction.fromKey(prefs[PrefKeys.HOME_BUTTON_ACTION]),
            swipeUpAnywhere = prefs[PrefKeys.SWIPE_UP_ANYWHERE] ?: true,
            gestureSensitivity = (prefs[PrefKeys.GESTURE_SENSITIVITY] ?: 1.0f).coerceIn(0.6f, 1.6f),
            appPairFirstPkg = prefs[PrefKeys.APP_PAIR_FIRST] ?: defaultInstalledPackages.getOrNull(0).orEmpty(),
            appPairSecondPkg = prefs[PrefKeys.APP_PAIR_SECOND] ?: defaultInstalledPackages.getOrNull(1).orEmpty(),
            homeSwipeAnimation = HomeSwipeAnimation.fromKey(prefs[PrefKeys.HOME_SWIPE_ANIMATION]),
            wallpaperDepthEffect = prefs[PrefKeys.WALLPAPER_DEPTH_EFFECT] ?: true,
            wallpaperTopShadow = prefs[PrefKeys.WALLPAPER_TOP_SHADOW] ?: true,
            wallpaperTopShadowStrength = (prefs[PrefKeys.WALLPAPER_TOP_SHADOW_STRENGTH] ?: 0.42f).coerceIn(0.15f, 0.85f),
            popupShowWallpaper = prefs[PrefKeys.POPUP_SHOW_WALLPAPER] ?: true,
            popupShowWidgets = prefs[PrefKeys.POPUP_SHOW_WIDGETS] ?: true,
            popupShowHomeSettings = prefs[PrefKeys.POPUP_SHOW_HOME_SETTINGS] ?: true,
            popupShowAppDrawer = prefs[PrefKeys.POPUP_SHOW_APP_DRAWER] ?: false,
            popupShowLockLayout = prefs[PrefKeys.POPUP_SHOW_LOCK_LAYOUT] ?: false,
            popupShowFoldableSettings = prefs[PrefKeys.POPUP_SHOW_FOLDABLE] ?: false,
            popupShowEditHomeScreen = prefs[PrefKeys.POPUP_SHOW_EDIT_HOME] ?: true,
            defaultHomePageIndex = (prefs[PrefKeys.DEFAULT_HOME_PAGE_INDEX] ?: 0).coerceAtLeast(0),
            widgetCornerRadiusDp = (prefs[PrefKeys.WIDGET_CORNER_RADIUS_DP] ?: 22f).coerceIn(0f, 32f),
            widgetPaddingDp = (prefs[PrefKeys.WIDGET_PADDING_DP] ?: 6f).coerceIn(0f, 20f),
            widgetSpacingDp = (prefs[PrefKeys.WIDGET_SPACING_DP] ?: 10f).coerceIn(0f, 28f),
            widgetShowBackground = prefs[PrefKeys.WIDGET_SHOW_BACKGROUND] ?: false,
            folderPopupMode = FolderPopupMode.fromKey(prefs[PrefKeys.FOLDER_POPUP_MODE]),
    folderAutoSize = prefs[PrefKeys.FOLDER_AUTO_SIZE] ?: true,
            folderOpenAnimation = FolderOpenAnimation.fromKey(prefs[PrefKeys.FOLDER_OPEN_ANIMATION]),
            drawerTransitionAnimation = DrawerTransitionAnimation.fromKey(prefs[PrefKeys.DRAWER_TRANSITION_ANIMATION]),
            popupMenuAnimation = PopupMenuAnimation.fromKey(prefs[PrefKeys.POPUP_MENU_ANIMATION]),
            appOpenAnimation = AppOpenAnimation.fromKey(prefs[PrefKeys.APP_OPEN_ANIMATION]),
            customAppLabels = decodeStringMap(prefs[PrefKeys.CUSTOM_APP_LABELS]),
            customAppIcons = decodeStringMap(prefs[PrefKeys.CUSTOM_APP_ICONS]),
            homeFolders = homeFolders,
            nestedFolders = nestedFolders,
            notificationPreviews = prefs[PrefKeys.NOTIFICATION_PREVIEWS] ?: false,
    drawerFolders = decodeFolderList(prefs[PrefKeys.DRAWER_FOLDERS]),
    drawerSortMode = DrawerSortMode.fromKey(prefs[PrefKeys.DRAWER_SORT_MODE]),
    drawerOrder = prefs[PrefKeys.DRAWER_ORDER]?.split(',')?.map { it.trim() }?.filter { it.isNotEmpty() }.orEmpty(),
            pinnedWidgets = decodeWidgetList(prefs[PrefKeys.PINNED_WIDGETS]),
            taskbarEnabled = prefs[PrefKeys.TASKBAR_ENABLED] ?: false,
            taskbarDisplayMode = TaskbarDisplayMode.fromKey(prefs[PrefKeys.TASKBAR_DISPLAY_MODE]),
            taskbarEnableOnOuterScreen = prefs[PrefKeys.TASKBAR_ENABLE_OUTER_SCREEN] ?: false,
            taskbarShowOnInnerHomeScreen = prefs[PrefKeys.TASKBAR_SHOW_ON_INNER_HOME] ?: false,
            taskbarShowDockApps = prefs[PrefKeys.TASKBAR_SHOW_DOCK_APPS] ?: true,
            taskbarShowAppDrawer = prefs[PrefKeys.TASKBAR_SHOW_APP_DRAWER] ?: true,
            taskbarRecentCount = (prefs[PrefKeys.TASKBAR_RECENT_COUNT] ?: 3).coerceIn(2, 6),
            taskbarBottomOffsetDp = (prefs[PrefKeys.TASKBAR_BOTTOM_OFFSET_DP] ?: 8).coerceIn(0, 72),
            taskbarAutoHideSeconds = (prefs[PrefKeys.TASKBAR_AUTO_HIDE_SECONDS] ?: 6).coerceIn(0, 15),
            taskbarOpenAnimation = FolderOpenAnimation.fromKey(prefs[PrefKeys.TASKBAR_OPEN_ANIMATION]),
    taskbarShape = TaskbarShape.fromKey(prefs[PrefKeys.TASKBAR_SHAPE]),
    taskbarShowBackground = prefs[PrefKeys.TASKBAR_SHOW_BACKGROUND] ?: true,
            taskbarDrawerTransitionAnimation = DrawerTransitionAnimation.fromKey(prefs[PrefKeys.TASKBAR_DRAWER_TRANSITION_ANIMATION]),
        )
}

suspend fun Context.updateLauncherSettings(
    transform: (LauncherSettings) -> LauncherSettings,
    current: LauncherSettings,
) {
    val fallbackDefaults = (current.dockPackages.filter { it.isNotEmpty() } + current.coverHomePackages).distinct()
    launcherDataStore.edit { prefs ->
        val latest = parseLauncherSettings(prefs, fallbackDefaults)
        val updated = transform(latest)
        prefs[PrefKeys.COVER_COLUMNS] = updated.coverColumns
        prefs[PrefKeys.UNFOLDED_COLUMNS] = updated.unfoldedColumns
        prefs[PrefKeys.COVER_ROWS] = updated.coverRows
        prefs[PrefKeys.UNFOLDED_ROWS] = updated.unfoldedRows
        prefs[PrefKeys.ICON_SIZE] = updated.iconSizeDp
        prefs[PrefKeys.SHOW_LABELS] = updated.showLabels
        prefs[PrefKeys.DOCK_PACKAGES] = updated.dockPackages.filter { it.isNotEmpty() }.toSet()
        prefs[PrefKeys.DOCK_ORDER] = encodeDockSlots(updated.dockPackages, maxSlots = 8)
        prefs[PrefKeys.UNFOLDED_DOCK_ORDER] = encodeDockSlots(
            updated.unfoldedDockPackages.ifEmpty { updated.dockPackages },
            maxSlots = 8,
        )
        prefs[PrefKeys.FOLD_HOME_LAYOUT] = updated.homeLayout.key
        prefs[PrefKeys.FOLD_PAGE_ORDER] = updated.pageOrder.key
        prefs[PrefKeys.FOLD_DOCK_MODE] = updated.dockMode.key
        prefs[PrefKeys.FOLD_DRAWER_LAYOUT] = updated.drawerLayout.key
        prefs[PrefKeys.FOLD_TRANSITION_STYLE] = updated.transitionStyle.key
        prefs[PrefKeys.FOLD_ANIMATION_SPEED] = updated.foldAnimationSpeed
            .coerceIn(FoldTunables.MIN_ANIMATION_SPEED, FoldTunables.MAX_ANIMATION_SPEED)
        prefs[PrefKeys.FLEX_STANDBY_ENABLED] = updated.flexStandByEnabled
        prefs[PrefKeys.FLEX_STANDBY_SHOW_SECONDS] = updated.flexStandByShowSeconds
        prefs[PrefKeys.FLEX_STANDBY_MODE] = updated.flexStandByMode.key
        prefs[PrefKeys.FLEX_STANDBY_SCENE] = updated.flexStandByScene.key
        prefs[PrefKeys.FLEX_STANDBY_CLOCK_STYLE] = updated.flexStandByClockStyle.key
        prefs[PrefKeys.PHONE_STANDBY_AUTO_CHARGING_LANDSCAPE] = updated.phoneStandByAutoChargingLandscape
        prefs[PrefKeys.FOLD_AFTER_FOLD] = updated.afterFold.key
        prefs[PrefKeys.FOLD_TRACK_HINGE] = updated.trackHingeAngle
        prefs[PrefKeys.FOLD_INDEPENDENT_INITIALIZED] = updated.independentInitialized
        prefs[PrefKeys.COVER_HOME_ORDER] = encodeHomePages(updated.coverHomePages)
        prefs[PrefKeys.UNFOLDED_HOME_ORDER] = encodeHomePages(updated.unfoldedHomePages)

        prefs[PrefKeys.LAUNCHER_STYLE] = updated.launcherStyle.key
        prefs[PrefKeys.GLASS_OPACITY] = updated.glassOpacity
        prefs[PrefKeys.GLASS_BLUR_STRENGTH] = updated.glassBlurStrength
        prefs[PrefKeys.GLASS_HIGHLIGHT_STRENGTH] = updated.glassHighlightStrength
        prefs[PrefKeys.LIQUID_SENSOR_LIGHTING] = updated.liquidSensorLighting
        prefs[PrefKeys.LIQUID_REFRACTION_STRENGTH] = updated.liquidRefractionStrength
        prefs[PrefKeys.FROSTED_REDUCE_TRANSPARENCY] = updated.frostedReduceTransparency
        prefs[PrefKeys.GLASS_SETTINGS_SCREEN] = updated.glassSettingsScreen
        prefs[PrefKeys.AURORA_RIM_GLOW] = updated.auroraRimGlow
        prefs[PrefKeys.DRAWER_REMEMBER_SCROLL] = updated.drawerRememberScroll
        prefs[PrefKeys.DRAWER_SCROLL_BAR] = updated.drawerShowScrollBar
        prefs[PrefKeys.DRAWER_ICON_SCALE] = updated.drawerIconScale
        prefs[PrefKeys.DOCK_ICON_SCALE] = updated.dockIconScale
        prefs[PrefKeys.DOCK_SIDE_PADDING] = updated.dockSidePaddingDp
        prefs[PrefKeys.DOCK_VERTICAL_PADDING] = updated.dockVerticalPaddingDp
        prefs[PrefKeys.QSB_SIDE_PADDING] = updated.searchBarSidePaddingDp
        prefs[PrefKeys.QSB_PIXEL_WIDGET_ID] = updated.searchBarPixelWidgetId
        prefs[PrefKeys.QSB_VERTICAL_PADDING] = updated.searchBarVerticalPaddingDp
        prefs[PrefKeys.DRAWER_CATEGORIZED] = updated.drawerCategorized
        prefs[PrefKeys.HOME_INFINITE_SCROLL] = updated.homeInfiniteScroll
        prefs[PrefKeys.APP_DRAWER_ENABLED] = updated.appDrawerEnabled
        prefs[PrefKeys.HOME_ONLY_BACKUP] = updated.homeOnlyBackup
        prefs[PrefKeys.WALLPAPER_SCROLLS] = updated.wallpaperScrolls
        prefs[PrefKeys.WIDGET_ROUND_CORNERS] = updated.widgetRoundCorners
        prefs[PrefKeys.EXPRESSIVE_BOUNCE] = updated.expressiveBounce

        prefs[PrefKeys.ALLOW_MOVABLE_ITEMS] = updated.allowMovableItems
        prefs[PrefKeys.DRAG_HAPTICS] = updated.dragHapticsEnabled
        prefs[PrefKeys.EDIT_GRID_GUIDES] = updated.showEditGridGuides
        prefs[PrefKeys.ALLOW_WIDGET_RESIZE] = updated.allowWidgetResizing

        prefs[PrefKeys.ICON_SHAPE] = updated.iconShape.key
        prefs[PrefKeys.ICON_PACK_MODE] = updated.iconPackMode.key
        prefs[PrefKeys.ICON_PACK_PACKAGE] = updated.customIconPackPackage
        prefs[PrefKeys.DARK_THEME] = updated.darkTheme.key
        prefs[PrefKeys.USE_DYNAMIC_COLORS] = updated.useDynamicColors
        prefs[PrefKeys.ACCENT_COLOR] = updated.accentColor.key
        prefs[PrefKeys.COLOR_STYLE] = updated.colorStyle.key
        prefs[PrefKeys.WALLPAPER_SCRIM] = updated.wallpaperScrimAlpha
        prefs[PrefKeys.SHOW_AT_A_GLANCE] = updated.showAtAGlance
        prefs[PrefKeys.AT_A_GLANCE_POSTURE] = updated.showAtAGlancePosture
        prefs[PrefKeys.SHOW_SEARCH_BAR] = updated.showSearchBar
        prefs[PrefKeys.SEARCH_BAR_PROVIDER] = updated.searchBarProvider.key
        prefs[PrefKeys.SEARCH_BAR_PLACEMENT] = updated.searchBarPlacement.key
        prefs[PrefKeys.SEARCH_BAR_STYLE] = updated.searchBarCornerStyle.key
        prefs[PrefKeys.SEARCH_BAR_LOOK] = updated.searchBarLook.key
        prefs[PrefKeys.SEARCH_BAR_VOICE] = updated.showSearchVoice
        prefs[PrefKeys.SEARCH_BAR_LENS] = updated.showSearchLens
        prefs[PrefKeys.SEARCH_BAR_APP_PAIR] = updated.showSearchAppPair
        prefs[PrefKeys.GOOGLE_FEED] = updated.enableGoogleFeed
        prefs[PrefKeys.SHOW_PAGE_INDICATOR] = updated.showPageIndicator
        prefs[PrefKeys.LOCK_DESKTOP] = updated.lockDesktop
        prefs[PrefKeys.ONBOARDING_COMPLETED] = updated.hasCompletedOnboarding

        prefs[PrefKeys.SHOW_DOCK] = updated.showDock
        prefs[PrefKeys.SHOW_DOCK_BACKGROUND] = updated.showDockBackground
        prefs[PrefKeys.COVER_DOCK_SLOTS] = updated.coverDockSlots
        prefs[PrefKeys.DOCK_SURFACE_STYLE] = updated.dockSurfaceStyle.key
        prefs[PrefKeys.DOCK_BG_COLOR] = updated.dockBackgroundColor.key
        prefs[PrefKeys.DOCK_BG_ALPHA] = updated.dockBackgroundAlpha

        prefs[PrefKeys.DRAWER_SHOW_SUGGESTIONS] = updated.drawerShowSuggestions
        prefs[PrefKeys.DRAWER_SEARCH_BOTTOM] = updated.drawerSearchAtBottom
        prefs[PrefKeys.DRAWER_FAST_SCROLLER] = updated.drawerShowFastScroller
        prefs[PrefKeys.DRAWER_COLUMNS_EXPANDED] = updated.drawerExpandedColumns
        prefs[PrefKeys.UNFOLDED_DRAWER_PAGES_ROWS] = updated.unfoldedDrawerPagesRows
        prefs[PrefKeys.DRAWER_SURFACE_STYLE] = updated.drawerSurfaceStyle.key
        prefs[PrefKeys.DRAWER_BG_COLOR] = updated.drawerBackgroundColor.key
        prefs[PrefKeys.DRAWER_BG_ALPHA] = updated.drawerBackgroundAlpha
        prefs[PrefKeys.HIDDEN_PACKAGES] = updated.hiddenPackages
        prefs[PrefKeys.RECENT_PACKAGES] = encodePackageList(updated.recentPackages.take(8))

        prefs[PrefKeys.SWIPE_UP_ACTION] = updated.swipeUpAction.key
        prefs[PrefKeys.TWO_FINGER_SWIPE_UP_ACTION] = updated.twoFingerSwipeUpAction.key
        prefs[PrefKeys.TWO_FINGER_SWIPE_DOWN_ACTION] = updated.twoFingerSwipeDownAction.key
        prefs[PrefKeys.SWIPE_DOWN_ACTION] = updated.swipeDownAction.key
        prefs[PrefKeys.DOUBLE_TAP_ACTION] = updated.doubleTapAction.key
        prefs[PrefKeys.HOME_BUTTON_ACTION] = updated.homeButtonAction.key
        prefs[PrefKeys.SWIPE_UP_ANYWHERE] = updated.swipeUpAnywhere
        prefs[PrefKeys.GESTURE_SENSITIVITY] = updated.gestureSensitivity
        prefs[PrefKeys.APP_PAIR_FIRST] = updated.appPairFirstPkg
        prefs[PrefKeys.APP_PAIR_SECOND] = updated.appPairSecondPkg

        prefs[PrefKeys.HOME_SWIPE_ANIMATION] = updated.homeSwipeAnimation.key
        prefs[PrefKeys.WALLPAPER_DEPTH_EFFECT] = updated.wallpaperDepthEffect
        prefs[PrefKeys.WALLPAPER_TOP_SHADOW] = updated.wallpaperTopShadow
        prefs[PrefKeys.WALLPAPER_TOP_SHADOW_STRENGTH] = updated.wallpaperTopShadowStrength
        prefs[PrefKeys.POPUP_SHOW_WALLPAPER] = updated.popupShowWallpaper
        prefs[PrefKeys.POPUP_SHOW_WIDGETS] = updated.popupShowWidgets
        prefs[PrefKeys.POPUP_SHOW_HOME_SETTINGS] = updated.popupShowHomeSettings
        prefs[PrefKeys.POPUP_SHOW_APP_DRAWER] = updated.popupShowAppDrawer
        prefs[PrefKeys.POPUP_SHOW_LOCK_LAYOUT] = updated.popupShowLockLayout
        prefs[PrefKeys.POPUP_SHOW_FOLDABLE] = updated.popupShowFoldableSettings
        prefs[PrefKeys.POPUP_SHOW_EDIT_HOME] = updated.popupShowEditHomeScreen
        prefs[PrefKeys.DEFAULT_HOME_PAGE_INDEX] = updated.defaultHomePageIndex.coerceAtLeast(0)
        prefs[PrefKeys.WIDGET_CORNER_RADIUS_DP] = updated.widgetCornerRadiusDp
        prefs[PrefKeys.WIDGET_PADDING_DP] = updated.widgetPaddingDp
        prefs[PrefKeys.WIDGET_SPACING_DP] = updated.widgetSpacingDp
        prefs[PrefKeys.WIDGET_SHOW_BACKGROUND] = updated.widgetShowBackground
        prefs[PrefKeys.FOLDER_POPUP_MODE] = updated.folderPopupMode.key
    prefs[PrefKeys.FOLDER_AUTO_SIZE] = updated.folderAutoSize
        prefs[PrefKeys.FOLDER_OPEN_ANIMATION] = updated.folderOpenAnimation.key
        prefs[PrefKeys.DRAWER_TRANSITION_ANIMATION] = updated.drawerTransitionAnimation.key
        prefs[PrefKeys.POPUP_MENU_ANIMATION] = updated.popupMenuAnimation.key
        prefs[PrefKeys.APP_OPEN_ANIMATION] = updated.appOpenAnimation.key
        prefs[PrefKeys.CUSTOM_APP_LABELS] = encodeStringMap(updated.customAppLabels)
        prefs[PrefKeys.CUSTOM_APP_ICONS] = encodeStringMap(updated.customAppIcons)
        prefs[PrefKeys.HOME_FOLDERS] = encodeFolderList(updated.homeFolders)
    prefs[PrefKeys.DRAWER_FOLDERS] = encodeFolderList(updated.drawerFolders)
    prefs[PrefKeys.NESTED_FOLDERS] = encodeFolderList(updated.nestedFolders)
    prefs[PrefKeys.NOTIFICATION_PREVIEWS] = updated.notificationPreviews
    prefs[PrefKeys.DRAWER_SORT_MODE] = updated.drawerSortMode.key
    prefs[PrefKeys.DRAWER_ORDER] = updated.drawerOrder.joinToString(",")

        prefs[PrefKeys.PINNED_WIDGETS] = encodeWidgetList(updated.pinnedWidgets)

        prefs[PrefKeys.TASKBAR_ENABLED] = updated.taskbarEnabled
        prefs[PrefKeys.TASKBAR_DISPLAY_MODE] = updated.taskbarDisplayMode.key
        prefs[PrefKeys.TASKBAR_ENABLE_OUTER_SCREEN] = updated.taskbarEnableOnOuterScreen
        prefs[PrefKeys.TASKBAR_SHOW_ON_INNER_HOME] = updated.taskbarShowOnInnerHomeScreen
        prefs[PrefKeys.TASKBAR_SHOW_DOCK_APPS] = updated.taskbarShowDockApps
        prefs[PrefKeys.TASKBAR_SHOW_APP_DRAWER] = updated.taskbarShowAppDrawer
        prefs[PrefKeys.TASKBAR_RECENT_COUNT] = updated.taskbarRecentCount.coerceIn(2, 6)
        prefs[PrefKeys.TASKBAR_BOTTOM_OFFSET_DP] = updated.taskbarBottomOffsetDp.coerceIn(0, 72)
        prefs[PrefKeys.TASKBAR_AUTO_HIDE_SECONDS] = updated.taskbarAutoHideSeconds.coerceIn(0, 15)
        prefs[PrefKeys.TASKBAR_OPEN_ANIMATION] = updated.taskbarOpenAnimation.key
    prefs[PrefKeys.TASKBAR_SHAPE] = updated.taskbarShape.key
    prefs[PrefKeys.TASKBAR_SHOW_BACKGROUND] = updated.taskbarShowBackground
        prefs[PrefKeys.TASKBAR_DRAWER_TRANSITION_ANIMATION] = updated.taskbarDrawerTransitionAnimation.key
    }
}
