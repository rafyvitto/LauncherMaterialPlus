package com.rafyvitto.MotoFoldcher

import android.app.ActivityOptions
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Splitscreen
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import androidx.window.layout.FoldingFeature
import androidx.window.layout.WindowInfoTracker
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

val Context.launcherDataStore by preferencesDataStore(name = "lawnchair_fold_prefs")

object PrefKeys {
    val COVER_COLUMNS = intPreferencesKey("cover_columns")
    val UNFOLDED_COLUMNS = intPreferencesKey("unfolded_columns")
    val ICON_SIZE = floatPreferencesKey("icon_size")
    val SHOW_LABELS = booleanPreferencesKey("show_labels")
    val DOCK_PACKAGES = stringSetPreferencesKey("dock_packages")
}

data class LauncherSettings(
    val coverColumns: Int = 4,
    val unfoldedColumns: Int = 4,
    val iconSizeDp: Float = 52f,
    val showLabels: Boolean = true,
    val dockPackages: Set<String> = emptySet()
)

data class AppItem(
    val label: String,
    val packageName: String,
    val icon: Drawable
)

enum class Posture { FOLDED_COVER, UNFOLDED_TABLET, HALF_OPENED_TENT }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val installedApps = loadInstalledApps(this)

        setContent {
            val context = LocalContext.current
            // Lawnchair Material You Dynamic Theme
            val colorScheme = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                dynamicDarkColorScheme(context)
            } else {
                darkColorScheme()
            }

            MaterialTheme(colorScheme = colorScheme) {
                LawnchairFoldableHome(
                    apps = installedApps,
                    onLaunchApp = { pkg -> launchSingleApp(this, pkg) },
                    onLaunchAppPair = { pkg1, pkg2 -> launchSplitScreenPair(this, pkg1, pkg2) }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LawnchairFoldableHome(
    apps: List<AppItem>,
    onLaunchApp: (String) -> Unit,
    onLaunchAppPair: (String, String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val configuration = LocalConfiguration.current

    var foldingFeature by remember { mutableStateOf<FoldingFeature?>(null) }
    var isDrawerOpen by remember { mutableStateOf(false) }
    var isSettingsOpen by remember { mutableStateOf(false) }

    // Load Lawnchair Customization Preferences
    val settings by context.launcherDataStore.data.map { prefs ->
        LauncherSettings(
            coverColumns = prefs[PrefKeys.COVER_COLUMNS] ?: 4,
            unfoldedColumns = prefs[PrefKeys.UNFOLDED_COLUMNS] ?: 4,
            iconSizeDp = prefs[PrefKeys.ICON_SIZE] ?: 52f,
            showLabels = prefs[PrefKeys.SHOW_LABELS] ?: true,
            dockPackages = prefs[PrefKeys.DOCK_PACKAGES] ?: apps.take(5).map { it.packageName }.toSet()
        )
    }.collectAsState(initial = LauncherSettings())

    // Hardware Hinge Listener
    LaunchedEffect(context) {
        val activity = context as? ComponentActivity ?: return@LaunchedEffect
        WindowInfoTracker.getOrCreate(activity)
            .windowLayoutInfo(activity)
            .collect { info ->
                foldingFeature = info.displayFeatures.filterIsInstance<FoldingFeature>().firstOrNull()
            }
    }

    val posture = remember(foldingFeature, configuration.screenWidthDp) {
        when {
            foldingFeature?.state == FoldingFeature.State.HALF_OPENED -> Posture.HALF_OPENED_TENT
            foldingFeature?.state == FoldingFeature.State.FLAT || configuration.screenWidthDp >= 600 -> Posture.UNFOLDED_TABLET
            else -> Posture.FOLDED_COVER
        }
    }

    // Handle hardware Back button when Drawer is open
    BackHandler(enabled = isDrawerOpen) {
        isDrawerOpen = false
    }

    val dockApps = remember(apps, settings.dockPackages) {
        apps.filter { settings.dockPackages.contains(it.packageName) }.ifEmpty { apps.take(4) }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0E1116))
            // Swipe up anywhere on home screen to open Lawnchair App Drawer
            .pointerInput(Unit) {
                detectVerticalDragGestures { _, dragAmount ->
                    if (dragAmount < -35) isDrawerOpen = true
                }
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(16.dp)
        ) {
            // 1. Lawnchair "At a Glance" Header + Moto Fold Controls
            AtAGlanceHeader(
                posture = posture,
                onOpenSettings = { isSettingsOpen = true },
                onTriggerAppPair = {
                    if (apps.size >= 2) onLaunchAppPair(apps[0].packageName, apps[1].packageName)
                }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 2. Adaptive Foldable Workspace
            val pinnedHomeApps = remember(apps) { apps.take(16) }
            if (posture == Posture.UNFOLDED_TABLET) {
                val half = (pinnedHomeApps.size + 1) / 2
                Row(modifier = Modifier.weight(1f)) {
                    AppGridPane(
                        apps = pinnedHomeApps.take(half),
                        columns = settings.unfoldedColumns,
                        settings = settings,
                        onAppClick = onLaunchApp,
                        onTogglePin = { pkg -> toggleDockPin(scope, context, settings.dockPackages, pkg) },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(20.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.65f))
                            .padding(8.dp)
                    )
                    Spacer(modifier = Modifier.width(20.dp)) // Hinge clearance
                    AppGridPane(
                        apps = pinnedHomeApps.drop(half),
                        columns = settings.unfoldedColumns,
                        settings = settings,
                        onAppClick = onLaunchApp,
                        onTogglePin = { pkg -> toggleDockPin(scope, context, settings.dockPackages, pkg) },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(20.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.65f))
                            .padding(8.dp)
                    )
                }
            } else {
                AppGridPane(
                    apps = pinnedHomeApps.take(12),
                    columns = settings.coverColumns,
                    settings = settings,
                    onAppClick = onLaunchApp,
                    onTogglePin = { pkg -> toggleDockPin(scope, context, settings.dockPackages, pkg) },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 3. Lawnchair Search Pill (opens App Drawer directly to search)
            LawnchairSearchPill(onClick = { isDrawerOpen = true })
            
           Spacer(modifier = Modifier.height(10.dp))
// 4. Persistent Dock + Drawer Trigger
PersistentDock(
dockApps = dockApps.take(if (posture == Posture.UNFOLDED_TABLET) 6 else 4),
iconSizeDp = settings.iconSizeDp,
onAppClick = onLaunchApp,
onOpenDrawer = { isDrawerOpen = true }
)
}
// 5. Fullscreen Lawnchair App Drawer Overlay
AnimatedVisibility(
visible = isDrawerOpen,
enter = slideInVertically(initialOffsetY = { it }),
exit = slideOutVertically(targetOffsetY = { it })
) {
LawnchairAppDrawer(
apps = apps,
columns = if (posture == Posture.UNFOLDED_TABLET) 6 else settings.coverColumns,
settings = settings,
onAppClick = { pkg ->
isDrawerOpen = false
onLaunchApp(pkg)
},
onTogglePin = { pkg -> toggleDockPin(scope, context, settings.dockPackages, pkg) },
onClose = { isDrawerOpen = false }
)
}
// 6. Lawnchair Customization Bottom Sheet
if (isSettingsOpen) {
ModalBottomSheet(onDismissRequest = { isSettingsOpen = false }) {
LawnchairSettingsSheet(
settings = settings,
onUpdate = { updated ->
scope.launch {
context.launcherDataStore.edit { prefs ->
prefs[PrefKeys.COVER_COLUMNS] = updated.coverColumns
prefs[PrefKeys.UNFOLDED_COLUMNS] = updated.unfoldedColumns
prefs[PrefKeys.ICON_SIZE] = updated.iconSizeDp
prefs[PrefKeys.SHOW_LABELS] = updated.showLabels
}
}
}
)
}
}
}
}
@Composable
fun AtAGlanceHeader(
posture: Posture,
onOpenSettings: () -> Unit,
onTriggerAppPair: () -> Unit
) {
val dateText = remember {
SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(Date())
}
Row(
modifier = Modifier.fillMaxWidth(),
horizontalArrangement = Arrangement.SpaceBetween,
verticalAlignment = Alignment.CenterVertically
) {
Column {
Text(
text = dateText,
color = MaterialTheme.colorScheme.onSurface,
fontSize = 22.sp,
fontWeight = FontWeight.Bold
)
Text(
text = when (posture) {
Posture.FOLDED_COVER -> "Cover Display"
Posture.UNFOLDED_TABLET -> "Unfolded Dual-Pane"
Posture.HALF_OPENED_TENT -> "Flex Mode"
},
color = MaterialTheme.colorScheme.primary,
fontSize = 12.sp,
fontWeight = FontWeight.Medium
)
}
Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
FilledTonalIconButton(onClick = onTriggerAppPair) {
Icon(Icons.Default.Splitscreen, contentDescription = "Launch App Pair")
}
FilledTonalIconButton(onClick = onOpenSettings) {
Icon(Icons.Default.Settings, contentDescription = "Home Settings")
}
}
}
}
@Composable
fun LawnchairSearchPill(onClick: () -> Unit) {
Surface(
modifier = Modifier
.fillMaxWidth()
.height(48.dp)
.clip(CircleShape)
.clickable(onClick = onClick),
color = MaterialTheme.colorScheme.surfaceContainerHigh
) {
Row(
modifier = Modifier.padding(horizontal = 16.dp),
verticalAlignment = Alignment.CenterVertically
) {
Icon(
imageVector = Icons.Default.Search,
contentDescription = "Search",
tint = MaterialTheme.colorScheme.primary
)
Spacer(modifier = Modifier.width(12.dp))
Text(
text = "Search apps & web...",
color = MaterialTheme.colorScheme.onSurfaceVariant,
fontSize = 14.sp
)
}
}
}
@Composable
fun LawnchairAppDrawer(
apps: List<AppItem>,
columns: Int,
settings: LauncherSettings,
onAppClick: (String) -> Unit,
onTogglePin: (String) -> Unit,
onClose: () -> Unit
) {
var query by remember { mutableStateOf("") }
val filteredApps = remember(apps, query) {
if (query.isBlank()) apps
else apps.filter { it.label.contains(query, ignoreCase = true) }
}
Surface(
modifier = Modifier.fillMaxSize(),
color = MaterialTheme.colorScheme.background.copy(alpha = 0.97f)
) {
Column(
modifier = Modifier
.fillMaxSize()
.systemBarsPadding()
.padding(16.dp)
) {
OutlinedTextField(
value = query,
onValueChange = { query = it },
modifier = Modifier.fillMaxWidth(),
placeholder = { Text("Search ${apps.size} apps...") },
leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
trailingIcon = {
IconButton(onClick = { if (query.isNotEmpty()) query = "" else onClose() }) {
Icon(Icons.Default.Close, contentDescription = "Close")
}
},
shape = CircleShape,
singleLine = true,
keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
keyboardActions = KeyboardActions(
onGo = {
// Lawnchair feature: pressing Go launches top search match
filteredApps.firstOrNull()?.let { onAppClick(it.packageName) }
}
)
)
Spacer(modifier = Modifier.height(16.dp))
AppGridPane(
apps = filteredApps,
columns = columns,
settings = settings,
onAppClick = onAppClick,
onTogglePin = onTogglePin,
modifier = Modifier.weight(1f)
)
}
}
}
@Composable
fun AppGridPane(
apps: List<AppItem>,
columns: Int,
settings: LauncherSettings,
onAppClick: (String) -> Unit,
onTogglePin: (String) -> Unit,
modifier: Modifier = Modifier
) {
LazyVerticalGrid(
columns = GridCells.Fixed(columns),
modifier = modifier,
verticalArrangement = Arrangement.spacedBy(14.dp),
horizontalArrangement = Arrangement.spacedBy(8.dp)
) {
items(apps, key = { it.packageName }) { app ->
LawnchairAppTile(
app = app,
iconSizeDp = settings.iconSizeDp,
showLabel = settings.showLabels,
isPinned = settings.dockPackages.contains(app.packageName),
onClick = { onAppClick(app.packageName) },
onTogglePin = { onTogglePin(app.packageName) }
)
}
}
}
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LawnchairAppTile(
app: AppItem,
iconSizeDp: Float,
showLabel: Boolean,
isPinned: Boolean,
onClick: () -> Unit,
onTogglePin: () -> Unit
) {
val context = LocalContext.current
var showMenu by remember { mutableStateOf(false) }
val bitmap = remember(app.packageName) {
app.icon.toBitmap(width = 128, height = 128).asImageBitmap()
}
Box(contentAlignment = Alignment.Center) {
Column(
modifier = Modifier
.clip(RoundedCornerShape(14.dp))
.combinedClickable(
onClick = onClick,
onLongClick = { showMenu = true }
)
.padding(6.dp),
horizontalAlignment = Alignment.CenterHorizontally
) {
Image(
bitmap = bitmap,
contentDescription = app.label,
modifier = Modifier.size(iconSizeDp.dp)
)
if (showLabel) {
Spacer(modifier = Modifier.height(6.dp))
Text(
text = app.label,
color = MaterialTheme.colorScheme.onBackground,
fontSize = 11.sp,
maxLines = 1,
overflow = TextOverflow.Ellipsis,
textAlign = TextAlign.Center
)
}
}
// Lawnchair Long-Press Popup Menu
DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
DropdownMenuItem(
text = { Text(if (isPinned) "Unpin from Dock" else "Pin to Dock") },
onClick = {
showMenu = false
onTogglePin()
}
)
DropdownMenuItem(
text = { Text("App Info") },
onClick = {
showMenu = false
val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
data = Uri.fromParts("package", app.packageName, null)
}
context.startActivity(intent)
}
)
DropdownMenuItem(
text = { Text("Uninstall") },
onClick = {
showMenu = false
val intent = Intent(Intent.ACTION_DELETE).apply {
data = Uri.fromParts("package", app.packageName, null)
}
context.startActivity(intent)
}
)
}
}
}
@Composable
fun PersistentDock(
dockApps: List<AppItem>,
iconSizeDp: Float,
onAppClick: (String) -> Unit,
onOpenDrawer: () -> Unit
) {
Row(
modifier = Modifier
.fillMaxWidth()
.clip(RoundedCornerShape(24.dp))
.background(MaterialTheme.colorScheme.surfaceContainer)
.padding(vertical = 10.dp, horizontal = 14.dp),
horizontalArrangement = Arrangement.SpaceEvenly,
verticalAlignment = Alignment.CenterVertically
) {
dockApps.forEach { app ->
val bitmap = remember(app.packageName) {
app.icon.toBitmap(width = 112, height = 112).asImageBitmap()
}
Image(
bitmap = bitmap,
contentDescription = app.label,
modifier = Modifier
.size((iconSizeDp * 0.88f).dp)
.clip(RoundedCornerShape(12.dp))
.clickable { onAppClick(app.packageName) }
)
}
FilledIconButton(
onClick = onOpenDrawer,
modifier = Modifier.size(44.dp)
) {
Icon(Icons.Default.Apps, contentDescription = "All Apps")
}
}
}
@Composable
fun LawnchairSettingsSheet(
settings: LauncherSettings,
onUpdate: (LauncherSettings) -> Unit
) {
Column(
modifier = Modifier
.fillMaxWidth()
.padding(horizontal = 24.dp, vertical = 16.dp),
verticalArrangement = Arrangement.spacedBy(16.dp)
) {
Text("Home & Fold Settings", fontSize = 20.sp, fontWeight = FontWeight.Bold)
Text("Icon Size: ${settings.iconSizeDp.toInt()}dp")
Slider(
value = settings.iconSizeDp,
onValueChange = { onUpdate(settings.copy(iconSizeDp = it)) },
valueRange = 40f..68f
)
Text("Cover Screen Columns: ${settings.coverColumns}")
Slider(
value = settings.coverColumns.toFloat(),
onValueChange = { onUpdate(settings.copy(coverColumns = it.toInt())) },
valueRange = 3f..5f,
steps = 1
)
Text("Unfolded Columns (Per Pane): ${settings.unfoldedColumns}")
Slider(
value = settings.unfoldedColumns.toFloat(),
onValueChange = { onUpdate(settings.copy(unfoldedColumns = it.toInt())) },
valueRange = 3f..5f,
steps = 1
)
Row(
modifier = Modifier.fillMaxWidth(),
horizontalArrangement = Arrangement.SpaceBetween,
verticalAlignment = Alignment.CenterVertically
) {
Text("Show App Labels")
Switch(
checked = settings.showLabels,
onCheckedChange = { onUpdate(settings.copy(showLabels = it)) }
)
}
Spacer(modifier = Modifier.height(16.dp))
}
}
fun toggleDockPin(
scope: kotlinx.coroutines.CoroutineScope,
context: Context,
currentSet: Set<String>,
packageName: String
) {
scope.launch {
context.launcherDataStore.edit { prefs ->
val updated = currentSet.toMutableSet()
if (updated.contains(packageName)) updated.remove(packageName) else updated.add(packageName)
prefs[PrefKeys.DOCK_PACKAGES] = updated
}
}
}
fun loadInstalledApps(context: Context): List<AppItem> {
val pm = context.packageManager
val intent = Intent(Intent.ACTION_MAIN, null).apply {
addCategory(Intent.CATEGORY_LAUNCHER)
}
return pm.queryIntentActivities(intent, PackageManager.MATCH_ALL)
.filter { it.activityInfo.packageName != context.packageName }
.map { resolveInfo ->
AppItem(
label = resolveInfo.loadLabel(pm).toString(),
packageName = resolveInfo.activityInfo.packageName,
icon = resolveInfo.loadIcon(pm)
)
}
.sortedBy { it.label.lowercase() }
}
fun launchSingleApp(context: Context, packageName: String) {
context.packageManager.getLaunchIntentForPackage(packageName)?.let {
context.startActivity(it)
}
}
fun launchSplitScreenPair(context: Context, primaryPkg: String, secondaryPkg: String) {
val pm = context.packageManager
val primaryIntent = pm.getLaunchIntentForPackage(primaryPkg)?.apply {
addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
}
val secondaryIntent = pm.getLaunchIntentForPackage(secondaryPkg)?.apply {
addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_LAUNCH_ADJACENT)
}
if (primaryIntent != null && secondaryIntent != null) {
context.startActivities(arrayOf(primaryIntent, secondaryIntent), ActivityOptions.makeBasic().toBundle())
} else {
Toast.makeText(context, "Unable to launch app pair", Toast.LENGTH_SHORT).show()
}}
