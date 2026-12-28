# Privacy Policy — LauncherMaterialPlus

**Last updated:** December 28, 2026  
**Developer:** Rafyvitto  
**Applications covered:** LauncherMaterialPlus (`com.rafyvitto.launchermaterialplus` on Google Play; `com.rafyvitto.MotoFoldcher` on GitHub)

---

## 1. Summary

**LauncherMaterialPlus does not collect, transmit, store off-device, sell, or share any personal or sensitive user data.**

- No user accounts or sign-ins.
- No analytics, telemetry, crash-reporting SDKs, or advertising networks.
- All launcher layouts, settings, widgets, icons, notification previews, recent-app lists, and backups remain strictly on your device.

---

## 2. How Permissions & On-Device Features Are Used

LauncherMaterialPlus is a home screen replacement launcher. Every permission it requests is used exclusively to provide local launcher functionality on your device:

| Permission / Feature | Purpose | Leaves Your Device? |
| :--- | :--- | :--- |
| **Installed Apps (`<queries>`)** | Displays your installed apps, app shortcuts, widgets, and icon packs in the home screen, app drawer, search, and taskbar. | **No** |
| **Display Over Other Apps (`SYSTEM_ALERT_WINDOW`) & Foreground Service (`FOREGROUND_SERVICE_SPECIAL_USE`)** | Draws the optional, user-enabled floating taskbar overlay above other apps and keeps it responsive while enabled. | **No** |
| **Usage Access (`PACKAGE_USAGE_STATS`, optional)** | Reads recent foreground app timestamps locally to populate the recent-apps strip in the floating taskbar. | **No** |
| **Notification Access (`BIND_NOTIFICATION_LISTENER_SERVICE`, optional)** | Shows live local notification previews inside an app's long-press context menu. Notification content is kept only in memory and never persisted or transmitted. | **No** |
| **Wallpaper & Photo Picker / Storage Access Framework (`SET_WALLPAPER`, Photo Picker, SAF)** | Lets you set wallpapers, select a blurred wallpaper image for frosted/glass surfaces, and export or import local `.lawnchair` / `.json` backup files to locations you explicitly choose. | **No** |
| **App Management & System Actions (`REQUEST_DELETE_PACKAGES`, `EXPAND_STATUS_BAR`, `POST_NOTIFICATIONS`)** | Lets you trigger Android's system uninstall dialog from app shortcuts, expand the notification shade via launcher gestures, and display the silent ongoing notification required when the floating taskbar foreground service is active. | **No** |
| **Internet (`INTERNET`)** | **Google Play edition:** Used only to fetch the developer's public GitHub profile avatar image when you open *Settings → About*. No device or user information is sent. <br> **GitHub edition only:** Also checks the public GitHub Releases API when you open *Settings → About* to see if a newer open-source release is available. | Only a standard HTTPS request to GitHub's public endpoints; **zero user data is transmitted**. |

---

## 3. Backups & Local Storage

Launcher settings and home layouts are stored locally on your device using Android DataStore Preferences and standard Android auto-backup (`android:allowBackup="true"`). When you export a `.lawnchair` or `.json` backup file, it is saved directly to the folder you select via Android's Storage Access Framework and is never uploaded by the app.

---

## 4. External Links

The *Settings → About* screen includes optional links to external websites (GitHub repository, Privacy Policy, open-source project credits, and a voluntary Ko-fi developer support page). Opening any link launches your device's web browser, where the respective website's own privacy policy applies.

---

## 5. Children's Privacy

LauncherMaterialPlus does not knowingly collect personal data from anyone, including children under the age of 13.

---

## 6. Changes to This Privacy Policy

If this policy is updated in the future, the revised version and updated date will be published at this URL before or alongside the corresponding app update.

---

## 7. Contact

If you have any questions about this Privacy Policy, you can contact the developer at:

- **Email:** rafymercenario@gmail.com
- **GitHub:** https://github.com/rafyvitto/LauncherMaterialPlus/issues
