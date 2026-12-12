# MotoFoldcher

A pure **Jetpack Compose** Android launcher combining **Lawnchair**-style customization, **expressive-launcher** visual design systems (**Liquid Glass**, **Material 3 Expressive**, and **Material You Lite**), and **first-class foldable support** powered by Jetpack WindowManager (`androidx.window`).

---

## Highlights

- **Built 100% in Jetpack Compose** with asynchronous LRU icon caching (`AppIconCache`), DataStore preferences (`launcherDataStore`), and live `WindowInfoTracker` posture & hinge-angle reactivity.
- **First-Class Foldable Support** modeled after Moto / book-style & Razr / flip-style foldables: independent cover vs. unfolded layouts, two-page book spreads, synchronized unfold animations, and split-screen App Pairs.
- **Three Selectable Design Systems**: switch seamlessly between **Material 3 Expressive**, **Liquid Glass** (specular rims & frosted translucency), and **Material You Lite** (zero-blur ultra-light UI).
- **First-Run Welcome Setup Wizard**: guided onboarding on fresh install to pick theme style, icon pack, app drawer layout, foldable home layout, and search bar provider.
- **Full `.lawnchair` Backup & Restore**: export and selectively restore settings, multi-page layouts, icon packs, pinned widgets, and wallpaper in a single ZIP archive.

---

## Credits

- **Lawnchair** JOC for the foldable adaptations https://github.com/LawnchairLauncher/lawnchair/discussions/7400
- **Kotlolipapos** for the Liquid Glass, Material 3 Expressive and Material You Lite UI https://github.com/kotlalipopus/expressive-launcher

---

## Screenshots

### Settings Hub, Theme, Home, Dock, App Drawer, Gestures & About

<table>
  <tr>
    <td align="center">
      <img src="docs/screenshots/00-launcher-settings.jpg" width="210" alt="Launcher Settings Hub" /><br />
      <sub><b>Launcher Settings</b><br />Searchable settings dashboard</sub>
    </td>
    <td align="center">
      <img src="docs/screenshots/01-theme-design-system.jpg" width="210" alt="Theme &amp; Design System" /><br />
      <sub><b>Theme &amp; Design System</b><br />Liquid Glass, Expressive &amp; Lite</sub>
    </td>
    <td align="center">
      <img src="docs/screenshots/02-theme-accent-color-style.jpg" width="210" alt="Accent Color &amp; Color Style" /><br />
      <sub><b>Accent Color &amp; Color Style</b><br />Swatches, Expressive &amp; AMOLED</sub>
    </td>
    <td align="center">
      <img src="docs/screenshots/03-home-search-bar.jpg" width="210" alt="Home &amp; Search Bar Settings" /><br />
      <sub><b>Home &amp; Search Bar</b><br />Movable items &amp; live QSB preview</sub>
    </td>
  </tr>
  <tr>
    <td align="center">
      <img src="docs/screenshots/08-dock-style-color.jpg" width="210" alt="Dock Style &amp; Color" /><br />
      <sub><b>Dock Customization</b><br />Frosted Glass, tint &amp; opacity</sub>
    </td>
    <td align="center">
      <img src="docs/screenshots/09-app-drawer-style-color.jpg" width="210" alt="App Drawer Style &amp; Color" /><br />
      <sub><b>App Drawer</b><br />Surface style, tint &amp; suggestions</sub>
    </td>
    <td align="center">
      <img src="docs/screenshots/10-gestures-app-pair.jpg" width="210" alt="Gestures &amp; App Pair" /><br />
      <sub><b>Gestures &amp; App Pair</b><br />Swipe anywhere &amp; custom actions</sub>
    </td>
    <td align="center">
      <img src="docs/screenshots/11-about-credits.jpg" width="210" alt="About &amp; Credits" /><br />
      <sub><b>About &amp; Credits</b><br />GitHub profile, repo &amp; credits</sub>
    </td>
  </tr>
</table>

### Foldable Screen Settings

<table>
  <tr>
    <td align="center">
      <img src="docs/screenshots/04-foldable-home-layout.jpg" width="210" alt="Foldable Home Layouts" /><br />
      <sub><b>Unfolded Home Layout</b><br />Two pages, Expand, Mirror &amp; Independent</sub>
    </td>
    <td align="center">
      <img src="docs/screenshots/05-foldable-page-order-dock.jpg" width="210" alt="Foldable Page Order &amp; Dock Modes" /><br />
      <sub><b>Page Order &amp; Foldable Dock</b><br />Opening direction, Merge &amp; Side dock</sub>
    </td>
    <td align="center">
      <img src="docs/screenshots/06-foldable-drawer-transitions.jpg" width="210" alt="Foldable App Drawer &amp; Transitions" /><br />
      <sub><b>Drawer &amp; Fold Transitions</b><br />Window, Light wave, Open book &amp; Simple</sub>
    </td>
    <td align="center">
      <img src="docs/screenshots/07-foldable-hinge-after-fold.jpg" width="210" alt="Hinge Angle &amp; After Folding" /><br />
      <sub><b>Hinge Tracking &amp; After Fold</b><br />Real-time hinge angle &amp; landing page</sub>
    </td>
  </tr>
</table>

---

## Feature Overview

### 1. First-Run Welcome Onboarding
Displayed automatically on first launch (`!settings.hasCompletedOnboarding`) and re-openable anytime from **Settings → Theme & Icon Pack → Run Welcome Setup Wizard again**:
- **Step 1 — Visual Style**: Choose between **Material You (Expressive)**, **Liquid Glass**, or **Material You Lite**, and toggle **Wallpaper dynamic colors**.
- **Step 2 — Icon Pack & Shape**: Live preview strip of installed apps with **Material You Themed**, **System Default**, **Monochrome Ink**, or any detected third-party icon pack APK + quick icon shapes.
- **Step 3 — App Drawer Layout**: Interactive animated foldable previews for **Expand**, **Two pages**, or **Bigger icons**, plus drawer search position and app suggestions toggles.
- **Step 4 — Foldable Home & Search**: Pick your unfolded home layout, home search provider (**Google Search**, **Launcher search**, **DuckDuckGo**) and placement, and launch the system default-home picker.

---

### 2. First-Class Foldable Screen Support
Located in **Launcher Settings → Foldable screen** with live animated fold/unfold previews:

| Category | Options |
| :--- | :--- |
| **Unfolded Home Layout** | **Two pages** (`PAGES`), **Expand** (`EXPAND`), **Same as cover** (`MIRROR`), **Independent** (`INDEPENDENT`) |
| **Page Order** | **Opening direction** (keeps cover half anchored), **Reading direction** (follows language/LTR-RTL layout) |
| **Foldable Dock Mode** | **Merge** (cover slots remain in fixed half, extra slots appear on unfold), **Same dock**, **Side dock** (vertical edge rail) |
| **App Drawer Layout** | **Expand**, **Two pages**, **Bigger icons** |
| **Fold/Unfold Transitions** | **Window**, **Light wave** (`WaveFoldOverlay`), **Open book**, **Simple** |
| **After Folding Behavior** | **Last panel you used**, **First page** |
| **Hinge Angle Tracking** | Toggle real-time `HingeAngleProvider` synchronization during fold/unfold gestures |

---

### 3. Home Screen & Hero Layout
Matches a clean two-pane foldable workspace on unfolded screens (and compact single-pane on cover displays):
- **Hero Clock, Weather & Live Battery Card**: Live system clock, date/weather pill, live `BatteryManager` percentage & charging status, and optional posture chip.
- **Media & Quick-Actions Hero Card**: Side-by-side recent-app/Calendar shortcut pills + interactive media transport controls (Play/Pause, Previous, Next, and Volume UI trigger).
- **Minimal At a Glance**: Toggle Hero Cards off in **Home & Search Bar** to switch to compact wallpaper-shadowed date/calendar text (`LawnchairAtAGlance`).
- **Multi-Page Drag & Drop Workspace**:
  - **Movable Icons & Widgets**: Long-press and drag app icons between home slots, dock slots, or into a trailing **Drop here for new page** zone (`NewPageDropZone`) with automatic edge-hold page flipping (`DragEdgeAutoFlip`).
  - **Movable & Resizable AppWidgets**: Host Android system widgets via `AppWidgetHost`, drag between pages/panes, place top/bottom, adjust height (`96dp–360dp`), or resize/swap panes in Edit Mode.
  - **Desktop Locking & Grid Guides**: Customize cover columns (`3–5`), unfolded columns per pane (`3–5`), edit-mode drop guides, drag haptics, labels, page dots, or lock desktop edits.

---

### 4. Home Search Bar (Lawnchair QSB)
Accessible in **Settings → Home & Search Bar** (or by long-pressing the home search bar directly):
- **Providers**:
  - **Google Search**: Launches Google Search / QSB / web fallback.
  - **Launcher search**: Opens the App Drawer focused for app search.
  - **DuckDuckGo**: Launches DuckDuckGo app or web search.
- **Placement**: **Above dock / Right pane** (bottom-right pane when unfolded), **Bottom (Below dock)**, or **Top of home screen**.
- **Surface Style**: **Full pill**, **Rounded card**, or **Translucent glass**.
- **Action Shortcuts**: Independently toggle **Voice Search (Mic)**, **Google Lens**, and **Foldable App Pair** quick button.

---

### 5. Theme, Design Systems & Icon Packs
Located in **Settings → Theme & Icon Pack**:
- **Design Systems**:
  - **Liquid Glass**: Adjustable glass opacity and specular corner rim highlight strength.
  - **Material 3 Expressive**: Tunable spring bounce intensity, bold headlines, and tonal accent chrome.
  - **Material You Lite**: Uniform `16dp` corners with zero blur for maximum frame smoothness.
- **Color Mode**: **Follow system**, **Dark**, **Light**, Material You dynamic wallpaper colors (`Build.VERSION_CODES.S`+), and adjustable wallpaper scrim alpha.
- **Icon Packs**:
  - **Material You Themed**: Uses Android 13+ (`TIRAMISU`) native monochrome adaptive layers tinted to `onPrimaryContainer` over `primaryContainer` (with harmonized desaturation fallback).
  - **System Default**: Full-color native adaptive icons.
  - **Monochrome Ink**: High-contrast monochrome tiles.
  - **Third-Party Icon Packs**: Automatically discovers installed ADW / Nova / Apex-compatible icon pack APKs and resolves `appfilter.xml` drawables.
- **Icon Shapes & Sizing**: **System default**, **Circle**, **Squircle**, **Rounded square**, **Clover**, **Cookie**, **Pill**, **Gem**, plus continuous icon size (`40dp–68dp`).

---

### 6. High-Performance App Drawer
Located in **Settings → App drawer**:
- **Stutter-Free Scrolling**: Pre-warmed off-thread `LruCache` bitmap decoding (`AppIconCache`) with zero synchronous `Drawable` allocation on scroll frames.
- **Full-Screen Gestures**: Swipe up from anywhere on empty home workspace space to open the drawer; swipe down when scrolled to the top (or swipe up from the bottom bar inside the drawer) to return home.
- **Drag-to-Home**: Long-press any app (including filtered search results) to open its quick menu or drag directly out of the drawer onto Home pages or the Dock.
- **Drawer Options**: App suggestions row, optional **A–Z fast scroller** rail, bottom or top search bar position, expanded column count (`5–8`), and hidden-apps manager.

---

### 7. Gestures, Dock & App Pair
- **Dock Settings**: Show/hide dock, toggle Glass/Expressive dock background panel, configure cover dock slots (`3–5`), and auto-expand slots when unfolded.
- **Swipe Down Action**: **Open notifications**, **Open app search**, **Open launcher settings**, or **Disabled**.
- **Double-Tap Action**: **Open app drawer**, **Launch App Pair**, **Open launcher settings**, or **Disabled**.
- **App Pair**: Pick any two installed apps to launch side-by-side in Android split-screen (`FLAG_ACTIVITY_LAUNCH_ADJACENT`).

---

### 8. Backup & Restore (`.lawnchair` Archives)
Located in **Settings → Backup & restore**:
- Creates standard ZIP backup archives (`BackupPayload`) with selective checkboxes for:
  - **Settings & Preferences** (`settings.json`)
  - **Home Layout, Dock & Icon Pack** (`layout_icons.json`)
  - **Widgets Metadata & Page/Pane Placement** (`widgets.json`)
  - **Wallpaper** (`wallpaper.png` via `WallpaperManager`)
- Restoring previews backup metadata (device model, foldable flag, date, widget count, and wallpaper thumbnail) and allows selective restoration per category.

---

## Project Architecture

```text
app/src/main/java/com/example/motofoldcher/
├── MainActivity.kt                     # Edge-to-edge host, gesture routing, drawer/settings/onboarding state
├── fold/
│   ├── AppIconCache.kt                 # Async LRU icon cache, monochrome extraction & icon pack appfilter parser
│   ├── FoldDockLayout.kt               # Cover vs. unfolded Merge & Side dock slot mapping
│   ├── FoldPagePairs.kt                # Two-page spread pairing & after-fold landing resolution
│   ├── FoldPosture.kt                  # Jetpack WindowInfoTracker FoldingFeature posture detection
│   ├── FoldPreferences.kt              # DataStore keys, LauncherSettings model & enums
│   ├── FoldTransitionEngine.kt         # Window, Light Wave, Open Book & Simple transition modifiers
│   ├── FoldTunables.kt                 # Animation timing constants
│   ├── HingeAngleProvider.kt           # Live hinge angle listener (Window / Sensor fallback)
│   ├── HomeLayoutEditor.kt             # Drag state & pure HomeReorderLogic (multi-page icons + widgets)
│   └── LauncherBackupManager.kt        # ZIP export/import serialization & wallpaper/widget restore
└── ui/
    ├── fold/
    │   ├── BackupRestoreScreen.kt      # Selective backup/restore UI
    │   ├── FoldableSettingsSheet.kt    # Foldable layout screen & animated option pickers
    │   ├── FoldPreview.kt              # Animated cover ↔ unfolded option cards
    │   ├── HomeHeroWidgets.kt          # Clock/Battery pill card, Media/Shortcuts card & search intents
    │   ├── LawnchairAppDrawer.kt       # Searchable fast drawer with A–Z rail & drag-to-home
    │   ├── LawnchairHomeComponents.kt  # Workspace pager, UnfoldedSplitPane, QSB, Dock & drag overlay
    │   ├── LawnchairSettingsScreen.kt  # Searchable multi-pane settings hub
    │   ├── WelcomeOnboardingScreen.kt  # First-run setup wizard
    │   └── WidgetPickerSheet.kt        # System AppWidget picker & draggable hosted widget cards
    └── theme/
        ├── Color.kt
        ├── ExpressiveTheme.kt          # Liquid Glass / Expressive / Lite tokens & specular shaders
        ├── Theme.kt
        └── Type.kt
```

---

## Requirements & Build Instructions

- **Package / Namespace**: `com.rafyvitto.MotoFoldcher`
- **SDK**: `minSdk = 29` (Android 10), `compileSdk = 35`, `targetSdk = 35`
- **Toolchain**: AGP `9.5.3`, Kotlin `2.2.10`, Java `17`, Jetpack Compose BOM `2024.11.00`

### Build Debug APK & Run Unit Tests
From the project root:

```bash
./gradlew :app:assembleDebug :app:testDebugUnitTest
```

On Windows PowerShell:

```powershell
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest
```

- Debug APK output: `app/build/outputs/apk/debug/app-debug.apk`
- Unit tests (`app/src/test/java/com/example/motofoldcher/FoldableLogicTest.kt`): covers dock slot merging, page pair ordering, transition styles, `PinnedWidgetEntry` encoding, `.lawnchair` backup round-trips, multi-page drag reordering, search bar enums, and icon pack preference serialization.
