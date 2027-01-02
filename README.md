<p align="center">
  <img src="docs/app-icon-m3e.png" width="160" alt="LauncherMaterialPlus app icon" />
</p>

<p align="center">
  <a href="https://github.com/rafyvitto/LauncherMaterialPlus/releases/latest"><img src="https://img.shields.io/github/v/release/rafyvitto/LauncherMaterialPlus?label=release&color=007ec6" alt="Latest release" /></a>
  <a href="app/src/test/java/com/example/motofoldcher"><img src="https://img.shields.io/badge/tests-192%20passing-brightgreen" alt="Unit tests: 192 passing" /></a>
  <a href="LICENSE"><img src="https://img.shields.io/github/license/rafyvitto/LauncherMaterialPlus?color=007ec6" alt="License: GPL-3.0" /></a>
  <a href="https://github.com/rafyvitto/LauncherMaterialPlus/stargazers"><img src="https://img.shields.io/github/stars/rafyvitto/LauncherMaterialPlus?style=social" alt="GitHub stars" /></a>
</p>

# LauncherMaterialPlus

> Formerly **MotoFoldcher** (repository `rafyvitto/MotoFoldCher`). Since v1.7.2 the app installs as LauncherMaterialPlus. It's the same app, so updating from MotoFoldcher keeps your layout and settings, and old links to the repository redirect here.

A pure **Jetpack Compose** Android launcher combining **Lawnchair 16**-style customization, hardware-accelerated **Liquid Glass** (AGSL refraction & tilt-reactive specular rims) and **Material 3 Frosted** (Haze 2 real-time blur & wallpaper blur), **Material 3 Expressive**, **Material You Lite**, and **first-class foldable support** powered by Jetpack WindowManager (`androidx.window`).

<p align="center">
  <img src="docs/feature-showcase.gif" width="880" alt="LauncherMaterialPlus Feature Showcase" />
</p>

---

## Download

- **Latest Release (`v1.7.18`)**: Download the signed release APK from the [GitHub Releases](https://github.com/rafyvitto/LauncherMaterialPlus/releases) page.
- **Changelog**: See [`CHANGELOG.md`](CHANGELOG.md) for the complete list of features, improvements, and bug fixes.

---

## Highlights

- **Built 100% in Jetpack Compose** with O(1) asynchronous LRU icon caching (`AppIconCache`), live newly-installed app updates via `LauncherApps.Callback`, DataStore preferences (`launcherDataStore`), and 60–120 FPS Draw-phase animations.
- **First-Class Foldable & Adaptive Support**: dual-pane book spreads, synchronized unfold animations, and split-screen App Pairs for book-style foldables (Galaxy Z Fold, Pixel Fold, etc.), tall single-pane conformance for clamshell foldables (Galaxy Z Flip 5+), and automatic hiding of foldable-only menus on standard non-foldable phones.
- **Five Unified Design Systems & Full Material 3 `1.5.0` Expressive UI**: powered by `MaterialExpressiveTheme`, `MotionScheme.expressive()` canonical 6-spring Spatial/Effects physics, `RoundedPolygon` contrasting shapes (`Cookie9Sided`, `Cookie10Sided`, `Clover4Leaf`, `SoftBurst`, `Sunny`, `Gem`), `ExpressiveSwitch`, `ExpressiveSlider`, `ExpressiveConnectedButtonGroup`, `ExpressiveFloatingToolbar`, segmented Settings cards & menus, and morphing `ContainedLoadingIndicator` — paired seamlessly with **Aurora Expressive** (signature velvet aubergine surfaces, scalloped medallions, and orchid-to-cyan gradient rims matching the new icon), **Liquid Glass** (QWEA0 API 33+ AGSL SDF optical refraction & tilt-reactive specular rims), **Material 3 Frosted** (Haze 2 `hazeBlur` & Android 12+ wallpaper blur), **Material 3 Expressive**, and **Material You Lite**.
- **Interactive Grid-Snapped Home & Lawnchair 16-dev Experience**: GPU spring-loaded drag zoom-out with adjacent page peeks, dual **`× Remove`** / **`⚙ Widget settings`** top drop pills, 3-tier app long-press menus with real Android App Shortcuts + app-filtered Widgets + Open in Store, collision-aware non-crushing widget resizing with crisp white circular handles, anchored in-place 3×3 folder morphing with bottom title & pill page dots, and customizable swipe/folder/popup/app opening animations.
- **Free-Placement Home Grid & Folder Drag-and-Drop**: icons and folders stay in the exact cell you drop them in (empty gaps kept, rows added on top of bottom-aligned pages), apps drag in and out of folders with live in-folder reordering and folder page flipping, and folders morph straight out of their icon when opened.
- **Expressive Micro-Motion Everywhere**: four distinct Home ↔ App Drawer transitions (**Supernova Depth & Blur**, **M3 Expressive Spring**, **OneUI Depth Slide**, **Classic Vertical Slide**) for both the Home and the floating taskbar drawers, edge-to-edge page swipes, and subtle Material 3 Expressive hint animations on settings and long-press menu icons.
- **Glass Settings & Tidy Sub-Menus**: on Liquid Glass and Material 3 Frosted, launcher settings sit on your blurred wallpaper with see-through glass cards and haloed text, and every group with more than 3 options opens as its own sub-page.
- **More Ways to Set Up Home**: turn the app drawer off to keep every app on Home pages, infinite Home scrolling, a scrolling wallpaper, rounded widget corners, separate drawer and dock icon sizes, a drawer scroll bar that remembers its position, and **Pixel Search** as a search provider.
- **One UI-Style Persistent Taskbar (Experimental)**: floating row of pinned Dock apps, live Recent apps, and a hardware-blurred in-app App Drawer overlay that stays accessible across apps (including Phone Settings via optional privacy-minimal Accessibility overlay), automatically docks alongside 3-button navigation on unfolded screens, hides reliably on outer/inner lock screens and Home (with an opt-in **"Show on inner home screen"** setting), and stays off on the outer screen unless enabled.
- **Full `.lawnchair` Backup & Restore**: create and selectively restore LauncherMaterialPlus (and older MotoFoldcher) and official Lawnchair backups including settings, multi-page icon layouts, home folders, custom icon labels/overrides, pinned widgets, and wallpaper.

---

## Credits

- **[Lawnchair (JOC)](https://github.com/LawnchairLauncher/lawnchair/discussions/7400)** — Foldable layout adaptations & Lawnchair 16 UX inspiration (`LawnchairLauncher/lawnchair`)
- **[Kotlolipapos — expressive-launcher](https://github.com/kotlalipopus/expressive-launcher)** — Liquid Glass, Material 3 Expressive, and Material You Lite design tokens & specular chrome (`kotlalipopus/expressive-launcher`)
- **[QWEA0 — Liquid-Glass-Android](https://github.com/QWEA0/Liquid-Glass-Android)** — API 33+ AGSL rounded-rectangle SDF optical refraction, chromatic dispersion, and gravity-sensor specular light architecture (`QWEA0/Liquid-Glass-Android`)
- **[marodriguezd — material-3-frosted](https://github.com/marodriguezd/material-3-frosted)** — Material 3 Frosted Haze 2 backdrop blur guidelines, accessibility fallbacks, and Android 12+ `WindowBlurEffect` patterns (`marodriguezd/material-3-frosted`)
- **[Chris Banes — Haze 2](https://github.com/chrisbanes/haze)** — Real-time Jetpack Compose backdrop blur (`hazeBlur`) and refractive glass (`hazeGlass`) rendering library (`chrisbanes/haze`)
- **[Canine Labs — M3 Expressive Design](https://github.com/canine-labs/m3-expressive-design-md)** — Material 3 Expressive typography, contrasting shapes, XS–XL sizing, and motion guidelines (`canine-labs/m3-expressive-design-md`)
- **[Eden Kollçinaku — ExpressiveUI](https://github.com/edenkollcinaku/ExpressiveUI)** — Canonical Material 3 Expressive 6-spring physics, segmented menu shapes, connected button groups, switches, sliders, and floating toolbar geometry (`edenkollcinaku/ExpressiveUI`)
- **[tanujnotes — Supernova Launcher](https://github.com/tanujnotes/Supernova)** — Inspiration for the v1.7.0 folder system: cover-mode folders (tap to launch, swipe up to open), per-folder swipe actions, nested folders, app drawer folders with a custom order, 2×2 / 3×3 folder previews, auto-sized folder grids, large 2×2 folders, and notification previews in app menus. LauncherMaterialPlus's versions are written from scratch in Jetpack Compose; no Supernova code is included (`tanujnotes/Supernova`)
- **[joeconsorti — duo-fold-live](https://github.com/joeconsorti/duo-fold-live)** and **[chuspeeism — iphone-duo](https://github.com/chuspeeism/iphone-duo)** (both MIT) — The projected-screen fold effect behind the v1.7.3 **Hinge blur** unfold transition: the opening half re-projected flat from the front, with the blur and shade curves toward its outer edge. Reimplemented as a Jetpack Compose AGSL effect (`joeconsorti/duo-fold-live`, `chuspeeism/iphone-duo`)
- **[wasimahin — Foldate](https://github.com/wasimahin/Foldate)** (GPL-3.0) — Inspiration and adaptation for the **Doors**, **Stretch**, **Curtain**, **Iris**, and **Blinds** unfold reveal animations, Samsung discrete 0°/90°/180° hinge sensor pacing, the modernized grouped-card Settings & studio-style Welcome showcase aesthetic, and the 9 animated Tabletop StandBy backgrounds (**Aurora**, **Silk**, **Lava**, **Waves**, **Stars**, **Rain**, **Snow**, **Fireflies**, **Ripples**) + 7 custom clock faces (**Line**, **Stacked**, **Outline**, **Flip**, **Ring**, **Dial**, **Words**), implemented cleanly in Jetpack Compose (`wasimahin/Foldate`)

---

## Screenshots

### New in v1.7.14–v1.7.16 — Panoramic Phone StandBy, Smart Widget Stacks &amp; Flex Tabletop StandBy

<p align="center">
  <img src="docs/renders/04-panoramic-phone-standby.png" width="840" alt="Panoramic StandBy Mode for Standard Phones" /><br />
  <sub><b>Panoramic StandBy Mode for Standard Phones (v1.7.16)</b> — Hinge-free 20:9 landscape OLED clock, Weather strip, Up Next Calendar, live background Media Deck, 9 Foldate scenes &amp; Android Lock-Screen Screen Saver (`DreamService`)</sub>
</p>

<p align="center">
  <img src="docs/renders/01-smart-widget-stacks.png" width="840" alt="Smart Widget Stacks &amp; Live 3D Flip" /><br />
  <sub><b>Smart Widget Stacks &amp; Live 3D Card-Deck Flip</b> — Stack up to 6 widgets into one Home slot with real 3D flipping cards &amp; Manage Widget Stack dialog</sub>
</p>

<p align="center">
  <img src="docs/renders/02-flex-tabletop-standby.png" width="840" alt="Flex Tabletop StandBy Simple Setup Mode" /><br />
  <sub><b>Flex / Tabletop StandBy (Simple Setup Mode)</b> — Full-screen desk dashboard with Weather, Up Next Calendar, live background Media Deck &amp; Sleep Mode OLED dim</sub>
</p>

<p align="center">
  <img src="docs/renders/03-foldate-animated-standby.png" width="840" alt="Foldate Animated StandBy Scenes and 8 Clock Faces" /><br />
  <sub><b>Foldate Animated StandBy Scenes &amp; 8 Clock Faces</b> — 9 live animated OLED backgrounds &amp; 8 customizable clock styles, switchable live inside StandBy or Settings</sub>
</p>

### Home Screen, Widgets & Menus

<table>
  <tr>
    <td align="center">
      <img src="docs/screenshots/16-home-aurora-expressive.jpg" width="240" alt="Aurora Expressive Home" /><br />
      <sub><b>Aurora Expressive Home</b><br />Velvet aubergine surfaces &amp; orchid-to-cyan gradient rims</sub>
    </td>
    <td align="center">
      <img src="docs/screenshots/01-home-liquid-glass-widgets.jpg" width="240" alt="Liquid Glass Home" /><br />
      <sub><b>Liquid Glass Home</b><br />Glass widget frame, folders, Dock &amp; Pixel Search bar</sub>
    </td>
    <td align="center">
      <img src="docs/screenshots/02-home-frosted-glass.jpg" width="240" alt="Material 3 Frosted Home" /><br />
      <sub><b>Material 3 Frosted Home</b><br />Milky frosted widget frame, folders &amp; Dock</sub>
    </td>
  </tr>
  <tr>
    <td align="center">
      <img src="docs/screenshots/15-home-expressive.jpg" width="240" alt="Material 3 Expressive Home" /><br />
      <sub><b>Material 3 Expressive Home</b><br />Solid tonal Dock, folders &amp; search bar</sub>
    </td>
    <td align="center">
      <img src="docs/screenshots/03-home-longpress-popup.jpg" width="240" alt="Segmented Home Long-Press Menu" /><br />
      <sub><b>Segmented Long-Press Menu</b><br />M3 Expressive segmented rows on frosted glass</sub>
    </td>
  </tr>
</table>

### Launcher Settings in Every Design System

<table>
  <tr>
    <td align="center">
      <img src="docs/screenshots/04-settings-dashboard.jpg" width="240" alt="Aurora Expressive Settings Dashboard" /><br />
      <sub><b>Modernized Settings Dashboard</b><br />Grouped sections, tinted icon tiles &amp; right-aligned live values</sub>
    </td>
    <td align="center">
      <img src="docs/screenshots/13-settings-liquid-glass.jpg" width="240" alt="Liquid Glass Settings" /><br />
      <sub><b>Liquid Glass Settings</b><br />Glass cards over your blurred wallpaper</sub>
    </td>
    <td align="center">
      <img src="docs/screenshots/14-settings-frosted-glass.jpg" width="240" alt="Material 3 Frosted Settings" /><br />
      <sub><b>Material 3 Frosted Settings</b><br />Milky frosted cards &amp; frosted top bar</sub>
    </td>
  </tr>
</table>

### Modernized Settings &amp; Features

<table>
  <tr>
    <td align="center">
      <img src="docs/screenshots/05-theme-design-system.jpg" width="240" alt="Theme &amp; Icon Pack" /><br />
      <sub><b>Theme &amp; Icon Pack</b><br />Aurora Expressive hero banner, 5 design system pills &amp; segmented appearance</sub>
    </td>
    <td align="center">
      <img src="docs/screenshots/06-home-search-bar-settings.jpg" width="240" alt="Home &amp; Search Bar Settings" /><br />
      <sub><b>Home &amp; Search Bar</b><br />Grouped sub-menus for editing, pages &amp; widgets, search bar &amp; animations</sub>
    </td>
    <td align="center">
      <img src="docs/screenshots/07-foldable-screen-settings.jpg" width="240" alt="Foldable Screen Settings" /><br />
      <sub><b>Foldable Screen</b><br />Live dual-pane preview, 4 unfolded modes &amp; 10 unfold animations</sub>
    </td>
  </tr>
  <tr>
    <td align="center">
      <img src="docs/screenshots/09-app-drawer-settings.jpg" width="240" alt="App Drawer Settings" /><br />
      <sub><b>App Drawer</b><br />Surface style, background tint swatches &amp; live opacity</sub>
    </td>
    <td align="center">
      <img src="docs/screenshots/17-dock-settings.jpg" width="240" alt="Dock Settings" /><br />
      <sub><b>Dock</b><br />Icon size, edge &amp; vertical padding, background style &amp; cover slots</sub>
    </td>
    <td align="center">
      <img src="docs/screenshots/08-taskbar-settings.jpg" width="240" alt="Persistent Taskbar Settings" /><br />
      <sub><b>Persistent Taskbar</b><br />Permission status badges &amp; Taskbar Options sub-menu</sub>
    </td>
  </tr>
  <tr>
    <td align="center">
      <img src="docs/screenshots/10-gestures-app-pair.jpg" width="240" alt="Gestures &amp; App Pair" /><br />
      <sub><b>Gestures &amp; App Pair</b><br />1- &amp; 2-finger swipes, double tap &amp; split-screen App Pair</sub>
    </td>
    <td align="center">
      <img src="docs/screenshots/11-backup-restore.jpg" width="240" alt="Backup &amp; Restore" /><br />
      <sub><b>Backup &amp; Restore</b><br />Live snapshot &amp; selective .lawnchair backup and restore</sub>
    </td>
    <td align="center">
      <img src="docs/screenshots/12-about-credits.jpg" width="240" alt="About &amp; Credits" /><br />
      <sub><b>About &amp; In-App Updates</b><br />GitHub updater, Ko-fi support, privacy policy, credits &amp; restart menu</sub>
    </td>
  </tr>
</table>

---

## Feature Overview

### 1. First-Run Welcome Onboarding
Displayed automatically on first launch (`!settings.hasCompletedOnboarding`) and re-openable anytime from **Settings → Theme & Icon Pack → Run Welcome Setup Wizard again**:
- **Step 1 — Visual Style**: Choose between **Material You (Expressive)**, **Liquid Glass**, **Material 3 Frosted**, or **Material You Lite**, with dynamic color toggle and high-contrast solid readable backgrounds.
- **Step 2 — Icon Pack & Shape**: Live preview strip of installed apps with **Material You Themed**, **System Default**, **Monochrome Ink**, or any detected third-party icon pack APK + quick icon shapes.
- **Step 3 — App Drawer Layout**: Interactive animated previews for **Expand**, **Two pages**, or **Bigger icons**, plus drawer search position and app suggestions toggles.
- **Step 4 — Home & Search**: Pick your unfolded home layout (automatically hidden on non-foldable devices), home search provider (**Google Search**, **Launcher search**, **DuckDuckGo**) and placement, and launch the system default-home picker.

---

### 2. First-Class Foldable & Adaptive Screen Support
Located in **Launcher Settings → Foldable screen** (automatically hidden on non-foldable devices) with live animated fold/unfold previews:

| Category | Options |
| :--- | :--- |
| **Unfolded Home Layout** | **Two pages** (`PAGES`), **Expand** (`EXPAND`), **Same as cover** (`MIRROR`), **Independent** (`INDEPENDENT`) |
| **Page Order** | **Opening direction** (keeps cover half anchored), **Reading direction** (follows language/LTR-RTL layout) |
| **Foldable Dock Mode** | **Merge** (cover slots remain in fixed half, extra slots appear on unfold), **Same dock**, **Side dock** (vertical edge rail) |
| **App Drawer Layout** | **Expand**, **Two pages**, **Bigger icons** |
| **Fold/Unfold Transitions** | **Window**, **Light wave** (`WaveFoldOverlay`), **Open book**, **Simple** |
| **After Folding Behavior** | **Last panel you used**, **First page** |
| **Hinge Angle Tracking** | Toggle real-time `HingeAngleProvider` synchronization during fold/unfold gestures |
| **Clamshell Adaptation** | Automatically detects horizontal-hinge clamshell foldables (e.g., Galaxy Z Flip 5) and keeps single-pane layouts properly proportioned |

---

### 3. Home Screen, Folders, Animations & Interactive Widgets
Wallpaper-first multi-page workspace with locked dead-center wallpaper alignment (`0.5f, 0.5f`), optional wallpaper depth zoom, top status-bar shadow gradient, and crisp **side-edge boundary vibration feedback** when reaching the first or last page:

- **Movable & Grid-Snapped Icons, Folders & Widgets**:
  - Live **finger-following, grid-snapped dashed silhouettes** preview the exact landing cell for icons, folders, and widgets with spring placement animations (`animateItem`) and subtle cell-crossing haptic ticks.
  - **Free placement**: icons and folders stay in the exact cell you drop them in, with empty cells kept between them (also after restarts and in `.lawnchair` backups). On pages whose icons line up from the bottom, dropping above the top row adds a new row there instead of shifting the layout.
  - Drag to the top **Remove** drop target bar, across pages via non-cancellable edge auto-flip (`DragEdgeAutoFlip`), or onto a trailing **+ New Page** drop zone.
  - **Edit home screen**: the page shrinks with its real proportions on the outer screen (neighbouring pages peek in at the sides), with grid guides and no icon jiggle.
- **Edit Home Icons on Long-Press**:
  - Long-press any icon on Home, Dock, or inside a Folder → **Edit icon** to rename its display label or pick any alternate drawable from installed icon packs (with pack filters & search), or reset back to default.
- **Home Screen Folders**:
  - Long-press any Home folder for a themed context menu (**Edit folder**, **Move to next/previous page**, **Remove folder**) or hold and drag to relocate it.
  - **Edit Folder Dialog**: Rename the folder, add/remove apps with search, toggle folder layout mode, or delete the folder.
  - **Paginated or Scrolling Folder Windows**: Choose **Paginated pages** (horizontal swipe with pill page indicators, default) or **Vertical scrolling** in **Settings → Home & Search Bar → Folder options**.
  - **Folder Drag & Drop**: drag apps from Home, the Dock or the App Drawer onto a folder (hold over a closed folder to spring it open), drag apps out of an open folder back onto Home, the Dock or Remove, and reorder apps live inside a folder. Hold an app at the folder panel's edge to flip to the folder's next or previous page. Long-pressing an app inside a folder opens the full app menu with **Remove from folder**.
  - **Edge-to-Edge Scrim & Fluid Opening Animations**: Full-screen backdrop scrim with selectable **Folder opening animations** (**OneUI Icon Morph**, **Spring Zoom**, **Fluid Expand**, **Glide Up**, **Soft Fade**, **Instant**). The three zoom styles morph the panel straight out of the folder icon and shrink it back into the icon on close.
- **Lawnchair 16-dev Floating Home Popup & Context Menus**:
  - Long-pressing empty home space anchors a themed floating popup right at your finger without shrinking the workspace; customize visible shortcuts and choose **Long-press popup menu animations** (**Spring Pop**, **Glide Reveal**, **Soft Fade**, **Instant**).
- **Interactive AppWidgets & Tight-Bounds Glass Frames**:
  - Open the async **Widget Drawer** and long-press to drag widgets directly onto any Home page.
  - Long-press a placed widget and lift to open the full-pane **WidgetResizeOverlay** with unclipped `46dp` handle hit targets on all 4 edges, live grid span badge (`cols×rows`), smart auto-positioned toolbar, and an in-widget **Edit** button for reconfigurable widgets.
  - **Analytical Tight-Bounds Widget Glass & Frosted Backdrops** (`WidgetSilhouetteEngine.kt`): Measures each widget's live visible content bounds (`WidgetBoundsExtractor`) with zero persistent bitmap memory and draws a crisp native-DPI 3-layer vector frame with a symmetrical `7dp` translucent glass cushion around both compact non-square widgets (Clock, Weather) and full card widgets (NPR, Calendar, Watchlist).
  - Customize widget corner roundness (`0–32dp`), outer padding (`0–20dp`), **space between widgets** (`0–28dp`), and optional subtle card backdrop, with dynamic aspect-ratio widget previews on both cover and unfolded inner screens.
  - Raw screen-coordinate touch tracking inside `LauncherAppWidgetHostView` ensures swiping Home pages or scrolling inside list widgets (Outlook, Gmail, NPR) never misfires long-presses, and scrolling inside a scrollable widget never triggers the App Drawer or other Home swipe gestures.
  - **Edge-to-edge page swipes**: on the outer screen, widgets and icons slide all the way off the screen edges when swiping between Home pages.
- **Page Swipe & App Opening Animations**:
  - **Page Swipe Animations**: **Default Slide**, **Zoom Out**, **Expressive Float**, **Crossfade**, **Carousel Tilt**, **Card Stack**.
  - **App Opening Animations**: **System default**, **Icon Zoom** (clip-reveal expanding from the tapped icon), **Slide Up**, **Crossfade**, **Horizontal Glide**.

---

### 4. Home Search Bar
Accessible in **Settings → Home & Search Bar** (or by long-pressing the home search bar directly):
- **Google Search Widget Look**: Choose **Material You**, **Default Google Search** (4-color Google G, mic & Lens), **Liquid Glass** (crystal-clear optical glass pill with tilt-reactive specular rim, chromatic dispersion & 4-color Google icons), or **Material 3 Frosted** (milky frosted acrylic pill with diffused sheen & M3 tonal surface).
- **Providers**: **Google Search**, **Launcher search**, or **DuckDuckGo**.
- **Placement**: **Above dock / Right pane** (bottom-right pane when unfolded), **Bottom (Below dock)**, or **Top of home screen**, with balanced `46dp` height and `max 500dp` centered width on unfolded inner screens.
- **Surface Shape**: **Full pill**, **Rounded card**, or **Liquid Glass pill**. Your shape and look choices stick independently of the global theme (switching the Design System resets them once to match the new theme).
- **Action Shortcuts**: Independently toggle **Gemini Voice Assistant (Mic)**, **Google Lens**, and **Foldable App Pair** quick button.

---

### 5. Theme, Accent Colors, Color Styles & Icon Packs
Located in **Settings → Theme & Icon Pack** (switching Design Systems automatically synchronizes the Dock, Google Search Bar, App Drawer, Folders, Widget Cards, and all Popup Menus while preserving per-component customization afterwards):
- **Design Systems**:
  - **Liquid Glass (QWEA0 + Haze 2)**: API 33+ AGSL rounded-rectangle SDF optical lens rim with 60 fps **Tilt-Reactive Gravity Sensor Specular Light**, sweeping liquid caustic sheen, prismatic RGB chromatic dispersion, and real-time Haze 2 `hazeGlass` refraction over Home/Drawer content. Tunable **Glass opacity**, **Optical blur depth**, **Specular rim highlight**, **Refraction & chromatic dispersion**, **Tilt-reactive specular light**, and **Reduce transparency**.
  - **Material 3 Frosted (marodriguezd + Haze 2)**: Real-time Haze 2 `hazeBlur` tonal frosted acrylic surfaces, Android 12+ cross-window live wallpaper blur (`FLAG_BLUR_BEHIND`) on overlays, subtle frosted noise grain, and **Reduce transparency** opaque fallback (decoupled from OEM `isCrossWindowBlurEnabled` so in-app glass/frost always works reliably on Samsung One UI). Tunable **Frost opacity**, **Frosted blur radius**, and **Frost sheen & hairline edge**.
  - **Material 3 Expressive**: Tunable spring bounce intensity, bold headlines, and tonal accent chrome.
  - **Material You Lite**: Uniform `16dp` corners with zero blur/shadows for maximum frame smoothness.
- **Material 3 `1.5.0` Expressive UI & Motion (`M3ExpressiveComponents.kt`, `M3ExpressiveMotion.kt`)**:
  - Powered by official `MaterialExpressiveTheme`, `MotionScheme.expressive()` canonical 6-spring Spatial/Effects physics, Android 16 segmented Settings rows (`24dp` outer / `6dp` inner / `2dp` gaps), `ExpressiveMenuShapes` segmented popup menus (`12dp` / `4dp`), `ExpressiveSwitch`, `16dp` pill-track `ExpressiveSlider`, `ExpressiveConnectedButtonGroup`, `ExpressiveFloatingToolbar`, morphing `ContainedLoadingIndicator`, and genuine `RoundedPolygon` contrasting shapes (`Cookie9Sided`, `Cookie12Sided`, `Clover4Leaf`, `SoftBurst`, `Sunny`, `Gem`).
- **Accent Color & Color Style**: 10 curated Accent Colors (including Dynamic Wallpaper) + 6 Color Styles (**Tonal Spot**, **Vibrant**, **Expressive**, **Soft Pastel**, **Monochrome**, **Pitch Black AMOLED**), plus Light/Dark/System theme mode and wallpaper dim scrim.
- **Icon Packs & Shapes**: **Material You Themed** (Android 13+ monochrome layers), **System Default**, **Monochrome Ink**, or third-party ADW/Nova/Apex icon pack APKs, with 8 shapes (**System**, **Circle**, **Squircle**, **Rounded square**, **Clover**, **Cookie**, **Pill**, **Gem**) and continuous sizing (`40dp–68dp`).

---

### 6. High-Performance App Drawer
Located in **Settings → App drawer**:
- **60–120 FPS Smooth Scrolling**: Pre-warmed off-thread `LruCache` bitmap decoding (`AppIconCache`) with zero synchronous `Drawable` allocation on scroll frames.
- **Rounded Top Sheet, Floating Transparent Search Pill & 1:1 Finger Swipe**: Swipe up anywhere (including fast bottom-edge flings across the Dock/Search Bar) and hold the drawer at any height under your finger; scrolling app icons glide cleanly behind the floating transparent search pill with live Haze 2 blur/refraction and progressive cross-window wallpaper blur.
- **Live Newly-Installed App Sync**: `LauncherApps.Callback` + `onResume` refresh immediately adds newly installed apps and refreshes updated/uninstalled packages.
- **Custom Surface Style & Tint**: Choose **Match theme**, **Liquid Glass**, **Material 3 Frosted**, **Solid**, or **Transparent** with custom background color tint and working `5%–100%` opacity slider.
- **Home ↔ Drawer Transitions**: four distinct, finger-following styles, each with its own release spring:
  - **Supernova Depth & Blur**: the drawer fades in while zooming down to size as Home zooms out and blurs.
  - **M3 Expressive Spring**: the drawer slides up with a visible bounce and app rows pop in one by one.
  - **OneUI Depth Slide**: the drawer rises a short distance while Home lifts and darkens.
  - **Classic Vertical Slide**: a plain 1:1 slide with no fade, zoom or bounce.
- **Two Pages Drawer (inner screen)**: search results are split evenly across both pages (never shown twice), the grid keeps 3 rows while the keyboard is open with icons shrinking to fit if needed, rows animate smoothly when the row count changes, and swiping down anywhere on the drawer closes it with real fling-velocity tracking.
- **Drawer Options**: App suggestions row, optional **A–Z fast scroller** rail (hidden by default), bottom or top search bar position, expanded column count (`5–8`), themed overflow popup menu, and hidden-apps manager.

---

### 7. Fixed-Slot Hotseat Dock, Gestures & App Pair
- **Lawnchair 16 Fixed-Slot Dock**: Preserves exact empty/occupied slot indices (`0..7`), compact `56dp` cover / `60dp` centered inner (`max 500dp`) floating capsule framing, drag-in from Home or App Drawer, drag-out to Home or Remove bar, in-dock swaps, custom surface style (**Match theme**, **Liquid Glass**, **Material 3 Frosted**, **Solid**, **Transparent**), tint & opacity, and cover slots (`3–5`) auto-expanding on unfold.
- **Gestures & App Pair**: Configure **Swipe Up**, **Swipe Down**, **Two-Finger Swipe Up/Down**, **Double-Tap**, and **Home Button** actions (including **Lock screen / Sleep device**, and notification shade / Quick Settings through the optional accessibility service), swipe-up anywhere toggle, gesture sensitivity slider, **Swipe right for Google app / feed** on the first Home page, and split-screen **App Pair** (`FLAG_ACTIVITY_LAUNCH_ADJACENT`).

---

### 8. Persistent Taskbar (Experimental)
- **Settings → Taskbar (Experimental)**:
  - **One UI-Style Floating Bar**: Shows a **3×3 App Drawer shortcut**, optional **pinned Dock apps**, vertical divider, and **2–6 live Recent apps** over running apps while automatically hiding on Home screens and the Lock Screen.
  - **Smooth Open & Close**: the bar grows out of its handle and shrinks back into it with your chosen taskbar animation, without window-resize lag, and the handle fades only once.
  - **In-App Floating Blurred App Drawer**: Tapping the 3×3 button opens a searchable, hardware-blurred App Drawer directly over the current app, honoring your icon pack, shape, hidden apps, and drawer surface theme with high-contrast labels. It has its own **Floating taskbar app drawer animation** setting (the same four styles as the Home drawer, adapted to the floating card), with a dim and blur that animate together with the card.
  - **Accessibility Overlay & Fallback Engine**: Optional privacy-minimal `TaskbarAccessibilityService` (`canRetrieveWindowContent="false"`) keeps the taskbar visible even inside Phone Settings with zero persistent notification, with automatic fallback to `TYPE_APPLICATION_OVERLAY`.
  - **Navigation & Foldable Awareness**: Automatically docks inline on the lower-left bar when 3-button navigation is active on unfolded screens, centers above the gesture pill in gesture mode, and stays strictly off the outer cover screen unless **Enable in the outer screen** is switched on.

---

### 9. Backup & Restore (`.lawnchair` Archives) & About
- **Backup & Restore** (**Settings → Backup & restore**): Export and selectively restore `.lawnchair` ZIP archives (including official Lawnchair backups with SQLite WAL/SHM & XML workspace icons, folders, and widgets) covering **Settings**, **Home Layout, Folders & Custom Icons**, **Widgets** (with interactive `ACTION_APPWIDGET_BIND` binding queue and `WidgetProviderMatcher` fallback across Android 10–17 devices), and **Wallpaper**.
- **About & Credits** (**Settings → About**): Displays developer GitHub profile avatar, direct repository link, version info, and upstream credits, navigated with smooth Material 3 Expressive & Shared-Axis X/Y settings transitions.
- **Update Checker** (**Settings → About**): checks GitHub Releases for a newer LauncherMaterialPlus version and opens the download in your browser. The result is cached for the session.
- **Animated Settings & Menu Icons**: each settings category icon and each long-press menu icon plays a subtle Material 3 Expressive hint of what it does (a hop for Home, a fold for Foldable screen, a blink for Hide, a pin press for Pin to dock, and so on), rippling down the list every few seconds.

---

## Project Architecture

```text
app/src/main/java/com/example/motofoldcher/
├── MainActivity.kt                     # Edge-to-edge host, LauncherApps callback, wallpaper sync, app launch transitions & root overlays
├── fold/
│   ├── AppIconCache.kt                 # Async O(1) LRU icon cache, LauncherApps app list, monochrome extraction, pack drawable browser & package invalidation
│   ├── DrawerPagesMath.kt              # Two-pages drawer search rows, even page split & icon-fit math
│   ├── FoldDockLayout.kt               # Cover vs. unfolded Merge & Side fixed-slot dock mapping
│   ├── FoldPagePairs.kt                # Two-page spread pairing & after-fold landing resolution
│   ├── FoldPosture.kt                  # Jetpack WindowInfoTracker FoldingFeature & clamshell/book posture classification
│   ├── FoldPreferences.kt              # DataStore keys, LauncherSettings model & all feature/animation enums
│   ├── FoldTransitionEngine.kt         # Window, Light Wave, Open Book & Simple transition modifiers
│   ├── FoldTunables.kt                 # Animation timing constants
│   ├── GitHubUpdateChecker.kt          # GitHub Releases update check & browser handoff
│   ├── HingeAngleProvider.kt           # Live hinge angle listener (Window / Sensor fallback)
│   ├── HomeLayoutEditor.kt             # Drag state, HotseatLogic, HomeReorderLogic & HomeFolderLogic (free placement, folder drag-and-drop & reordering)
│   └── LauncherBackupManager.kt        # ZIP export/import serialization, Lawnchair SQLite/XML parser & wallpaper/widget restore
├── taskbar/
│   ├── PersistentTaskbarService.kt     # Fallback TYPE_APPLICATION_OVERLAY foreground service host
│   ├── TaskbarAccessibilityService.kt  # Optional privacy-minimal TYPE_ACCESSIBILITY_OVERLAY host (works in Phone Settings)
│   ├── TaskbarLogic.kt                 # Foreground tracker, Display.Mode posture classifier, nav-mode detector & recents resolver
│   └── TaskbarOverlayHost.kt           # Shared Compose WindowManager host (floating taskbar pill + animated blurred App Drawer overlay)
└── ui/
    ├── fold/
    │   ├── BackupRestoreScreen.kt      # Selective backup/restore UI
    │   ├── FoldableSettingsSheet.kt    # Foldable layout screen & animated option pickers
    │   ├── FoldPreview.kt              # Draw-phase animated cover ↔ unfolded option cards
    │   ├── FrostedWallpaperSourceCard.kt # Photo Picker wallpaper source for Material 3 Frosted blur
    │   ├── HomeHeroWidgets.kt          # Search provider, voice search & Google Lens launch helpers
    │   ├── HomeItemEditors.kt          # Themed EditAppIconDialog & EditFolderDialog
    │   ├── LawnchairAppDrawer.kt       # High-FPS searchable drawer with drag-to-home & custom surface styling
    │   ├── LawnchairHomeComponents.kt  # Workspace pager, UnfoldedSplitPane, silhouettes, edge haptics, QSB, Dock, themed menus & folder popup
    │   ├── LawnchairSettingsScreen.kt  # Searchable settings hub with M3 Expressive / Shared-Axis transitions & About section
    │   ├── WelcomeOnboardingScreen.kt  # First-run setup wizard
    │   └── WidgetPickerSheet.kt        # Async Widget Drawer, LauncherAppWidgetHostView & full-pane WidgetResizeOverlay
    └── theme/
        ├── Color.kt
        ├── DrawerTransitionMath.kt     # Per-style Home ↔ drawer and floating taskbar drawer motion frames & release springs
        ├── ExpressiveTheme.kt          # MaterialExpressiveTheme, Liquid Glass / M3 Frosted / Expressive / Lite tokens & ThemedPanel
        ├── IconGestures.kt             # Material 3 Expressive hint animations for settings & menu icons
        ├── LiquidGlassEngine.kt        # QWEA0 API 33+ AGSL SDF optical rim, chromatic dispersion & 60 fps gravity-sensor lighting
        ├── M3ExpressiveComponents.kt   # ExpressiveSwitch, ExpressiveSlider, ConnectedButtonGroup, FloatingToolbar, SegmentedRows & RoundedPolygons
        ├── M3ExpressiveMotion.kt       # Canonical M3E 6-spring Spatial & Effects physics specs and press-morph helpers
        ├── Material3FrostedEngine.kt   # Haze 2 hazeBlur/hazeGlass modifiers, Android 12+ WindowBlurEffect & accessibility fallbacks
        ├── Theme.kt
        ├── Type.kt
        └── WidgetSilhouetteEngine.kt   # Live visible widget content-bounds extraction & native-DPI analytical glass/frosted frames
```

---

## Requirements & Build Instructions

- **Package / Namespace**: `com.rafyvitto.MotoFoldcher`
- **SDK**: `minSdk = 29` (Android 10), `compileSdk = 37`, `targetSdk = 35`
- **Toolchain**: AGP `9.5.3`, Kotlin `2.4.20`, Java `17`, Jetpack Compose BOM `2026.06.00`, Material 3 `1.5.0`, `graphics-shapes` `1.1.0`, Haze `2.0.1`

### Build Debug / Release APK & Run Unit Tests
From the project root:

```bash
./gradlew :app:testDebugUnitTest :app:assembleDebug :app:assembleRelease
```

On Windows PowerShell:

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug :app:assembleRelease
```

- Debug APK output: `app/build/outputs/apk/debug/app-debug.apk`
- Signed R8 Release APK output: `app/build/outputs/apk/release/app-release.apk` (requires local `release.properties` + `release.keystore`, excluded from git)
- Unit tests (`app/src/test/java/com/example/motofoldcher/`): **188 unit tests** across `FoldableLogicTest`, `WidgetStackAndFlexTest`, `HomeFreePlacementTest`, `HomeFolderDragTest`, `HomeFolderSlotsTest`, `DrawerTransitionMathTest`, `DrawerPagesMathTest`, `IconGestureTest` and `GitHubUpdateCheckerTest`, covering Smart Widget Stacks & live 3D stack flip physics, Flex / Tabletop StandBy posture/media/weather/calendar/Foldate clock math, free icon & folder placement, folder drag-and-drop & reordering, drawer transition styles, two-pages drawer search paging, icon hint mapping, update version checks, dock slot merging, page pair ordering, clamshell vs. book foldable classification, non-foldable gating, persistent taskbar visibility / lock-screen / physical panel classification & recents deduplication, `PinnedWidgetEntry` & `HomeFolderEntry` serialization, `.lawnchair` backup round-trips with `enableGoogleFeed` & `WidgetProviderMatcher`, multi-page drag reordering, widget grid snapping, tight-bounds `WidgetBoundsMath`, custom icon maps, Liquid Glass tilt sensor remapping & Material 3 Frosted blur/fallback rules, design-system synchronization (`withLauncherStyle`), and Material 3 `1.5.0` Expressive motion/shape helpers.
