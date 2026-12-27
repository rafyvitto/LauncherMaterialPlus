package com.rafyvitto.MotoFoldcher.ui.fold

import android.Manifest
import android.app.Activity
import android.app.WallpaperManager
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import com.rafyvitto.MotoFoldcher.BuildConfig
import com.rafyvitto.MotoFoldcher.ui.theme.AuroraPalette
import com.rafyvitto.MotoFoldcher.ui.theme.LocalAuroraGlow
import com.rafyvitto.MotoFoldcher.ui.theme.LocalThemeSpec
import com.rafyvitto.MotoFoldcher.ui.theme.WallpaperFrostCache
import androidx.compose.ui.graphics.luminance
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.FolderSpecial
import androidx.compose.material.icons.outlined.RestorePage
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.core.content.ContextCompat
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rafyvitto.MotoFoldcher.fold.BackupPayload
import com.rafyvitto.MotoFoldcher.fold.BackupRestoreResult
import com.rafyvitto.MotoFoldcher.fold.BackupSelection
import com.rafyvitto.MotoFoldcher.fold.FoldScreenState
import com.rafyvitto.MotoFoldcher.fold.LauncherBackupManager
import com.rafyvitto.MotoFoldcher.fold.LauncherSettings
import com.rafyvitto.MotoFoldcher.fold.PendingWidgetBind
import com.rafyvitto.MotoFoldcher.ui.theme.ExpressiveLoadingIndicator
import com.rafyvitto.MotoFoldcher.fold.PinnedWidgetEntry
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class ActiveWidgetBindSession(
    val settingsSnapshot: LauncherSettings,
    val baseResult: BackupRestoreResult,
    val currentPrompt: PendingWidgetBind,
    val remainingQueue: List<PendingWidgetBind>,
    val boundEntries: List<PinnedWidgetEntry>,
    val deniedCount: Int,
)

@Composable
fun BackupRestoreContent(
    settings: LauncherSettings,
    screenState: FoldScreenState,
    widgetController: LauncherWidgetController,
    onApplyRestoredSettings: (LauncherSettings) -> Unit,
    modifier: Modifier = Modifier,
    isFoldableDevice: Boolean = screenState.supportsBookFoldLayout,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val latestSettings by rememberUpdatedState(settings)
    val latestOnApplyRestoredSettings by rememberUpdatedState(onApplyRestoredSettings)

    var createSelection by remember { mutableStateOf(BackupSelection()) }
    var isWorking by remember { mutableStateOf(false) }

    var permissionTrigger by remember { mutableStateOf(0) }
    val frostCacheVersion by WallpaperFrostCache.versionFlow.collectAsState()
    val hasCachedWallpaper = remember(context, frostCacheVersion) {
        WallpaperFrostCache.hasCachedCustomWallpaper(context)
    }
    val hasStorageAccess = remember(context, isWorking, permissionTrigger, hasCachedWallpaper) {
        if (!BuildConfig.ALLOW_STORAGE_WALLPAPER_READ) {
            hasCachedWallpaper
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Environment.isExternalStorageManager() ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.READ_MEDIA_IMAGES) == PackageManager.PERMISSION_GRANTED
        } else {
            ContextCompat.checkSelfPermission(context, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) {
        permissionTrigger++
    }

    val pickWallpaperLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val saved = WallpaperFrostCache.saveCustomWallpaperFromUri(
                context = context,
                uri = uri,
                alsoApplyAsSystemWallpaper = false,
            )
            Toast.makeText(
                context,
                if (saved) "Wallpaper image selected for backup" else "Couldn't load selected image",
                Toast.LENGTH_SHORT,
            ).show()
        }
    }

    var pendingRestorePayload by remember { mutableStateOf<BackupPayload?>(null) }
    var restoreSelection by remember { mutableStateOf(BackupSelection()) }
    var activeBindSession by remember { mutableStateOf<ActiveWidgetBindSession?>(null) }

    fun showRestoreSummaryToast(
        base: BackupRestoreResult,
        totalWidgetsRestored: Int,
        deniedWidgetsCount: Int,
    ) {
        val summary = buildList {
            if (base.restoredSettings) add("settings")
            if (base.restoredLayout) add("layout & icons")
            if (totalWidgetsRestored > 0) add("$totalWidgetsRestored widget(s)")
            if (base.restoredWallpaper) add("wallpaper")
        }.joinToString(", ")
        val notes = buildList {
            if (base.missingProviderWidgetsCount > 0) {
                add("${base.missingProviderWidgetsCount} widget app(s) not installed")
            }
            if (deniedWidgetsCount > 0) {
                add("$deniedWidgetsCount widget(s) denied permission")
            }
        }
        val skippedNote = if (notes.isNotEmpty()) " (${notes.joinToString(", ")})" else ""
        Toast.makeText(
            context,
            if (summary.isNotEmpty()) "Restored $summary$skippedNote" else "Nothing restored$skippedNote",
            Toast.LENGTH_LONG,
        ).show()
    }

    fun buildBindIntent(item: PendingWidgetBind): Intent =
        Intent(AppWidgetManager.ACTION_APPWIDGET_BIND).apply {
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, item.appWidgetId)
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER, item.providerInfo.provider)
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER_PROFILE, item.providerInfo.profile)
        }

    lateinit var launchNextWidgetBind: (PendingWidgetBind) -> Unit

    val bindWidgetLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) { activityResult ->
        val session = activeBindSession ?: return@rememberLauncherForActivityResult
        scope.launch {
            val prompted = session.currentPrompt
            val boundNow = activityResult.resultCode == Activity.RESULT_OK ||
                runCatching { widgetController.appWidgetManager.getAppWidgetInfo(prompted.appWidgetId) != null }
                    .getOrDefault(false)

            val updatedBound = session.boundEntries.toMutableList()
            var denied = session.deniedCount
            if (boundNow) {
                updatedBound.add(prompted.entry)
            } else {
                widgetController.deleteId(prompted.appWidgetId)
                denied++
            }

            // If user checked "Always allow" on Android's widget permission dialog, this immediately
            // binds EVERY remaining widget in one silent pass!
            val (silentlyBound, stillPending) = LauncherBackupManager.tryBindRemainingPendingWidgets(
                pendingBinds = session.remainingQueue,
                widgetController = widgetController,
            )
            updatedBound.addAll(silentlyBound)

            val mergedSettings = session.settingsSnapshot.copy(
                hasCompletedOnboarding = true,
                pinnedWidgets = (session.settingsSnapshot.pinnedWidgets + updatedBound)
                    .distinctBy { it.appWidgetId },
            )
            latestOnApplyRestoredSettings(mergedSettings)

            if (stillPending.isNotEmpty()) {
                val nextPrompt = stillPending.first()
                activeBindSession = session.copy(
                    settingsSnapshot = mergedSettings,
                    currentPrompt = nextPrompt,
                    remainingQueue = stillPending.drop(1),
                    boundEntries = emptyList(),
                    deniedCount = denied,
                )
                launchNextWidgetBind(nextPrompt)
            } else {
                activeBindSession = null
                isWorking = false
                showRestoreSummaryToast(
                    base = session.baseResult,
                    totalWidgetsRestored = mergedSettings.pinnedWidgets.size,
                    deniedWidgetsCount = denied,
                )
            }
        }
    }

    launchNextWidgetBind = { item ->
        try {
            bindWidgetLauncher.launch(buildBindIntent(item))
        } catch (_: Exception) {
            widgetController.deleteId(item.appWidgetId)
            val session = activeBindSession
            activeBindSession = null
            isWorking = false
            if (session != null) {
                session.remainingQueue.forEach { widgetController.deleteId(it.appWidgetId) }
                showRestoreSummaryToast(
                    base = session.baseResult,
                    totalWidgetsRestored = session.settingsSnapshot.pinnedWidgets.size,
                    deniedWidgetsCount = session.deniedCount + 1 + session.remainingQueue.size,
                )
            }
        }
    }

    val hasLiveWallpaper = remember(context) {
        try {
            WallpaperManager.getInstance(context).wallpaperInfo != null
        } catch (_: Exception) {
            false
        }
    }

    val createDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/octet-stream"),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            isWorking = true
            try {
                val result = LauncherBackupManager.createBackupToUri(
                    context = context,
                    uri = uri,
                    settings = latestSettings,
                    selection = createSelection,
                    isFoldable = isFoldableDevice,
                )
                if (result.success) {
                    val note = if (createSelection.includeWallpaper && !result.wallpaperCaptured && result.wallpaperSkippedReason != null) {
                        " (${result.wallpaperSkippedReason})"
                    } else {
                        ""
                    }
                    Toast.makeText(context, "Backup saved$note", Toast.LENGTH_LONG).show()
                } else {
                    Toast.makeText(context, result.errorMessage ?: "Failed to save backup", Toast.LENGTH_LONG).show()
                }
            } finally {
                isWorking = false
            }
        }
    }

    val openDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            isWorking = true
            try {
                val payload = LauncherBackupManager.inspectBackupFromUri(context, uri)
                if (payload == null) {
                    Toast.makeText(context, "Invalid or unsupported .lawnchair backup file", Toast.LENGTH_LONG).show()
                } else {
                    pendingRestorePayload = payload
                    restoreSelection = BackupSelection(
                        includeSettings = payload.manifest.hasSettings,
                        includeLayoutAndIcons = payload.manifest.hasLayoutAndIcons,
                        includeWidgets = payload.manifest.hasWidgets,
                        includeWallpaper = payload.manifest.hasWallpaper,
                    )
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Could not read backup: ${e.message}", Toast.LENGTH_LONG).show()
            } finally {
                isWorking = false
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Create Backup Card
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Backup,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Column {
                        Text(
                            text = "Create backup",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "Export a .lawnchair archive of your launcher configuration",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                // Current layout snapshot summary
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = "Current snapshot",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = if (isFoldableDevice) {
                                "Home: ${settings.homeLayout.label} • Cover ${settings.coverColumns} cols • Dock ${settings.dockPackages.count { it.isNotEmpty() }} apps"
                            } else {
                                "Home: ${settings.coverColumns} columns • Dock ${settings.dockPackages.count { it.isNotEmpty() }} apps"
                            },
                            style = MaterialTheme.typography.bodySmall,
                        )
                        Text(
                            text = "Icons: ${settings.iconShape.label} (${settings.iconSizeDp.toInt()}dp) • Widgets: ${settings.pinnedWidgets.size}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                BackupCheckboxRow(
                    title = "Home screen layout & icons",
                    subtitle = if (isFoldableDevice) {
                        "Cover & independent unfolded pages, dock order, icon shape/size, hidden apps"
                    } else {
                        "Home pages, folders, dock order, icon shape/size, hidden apps"
                    },
                    checked = createSelection.includeLayoutAndIcons,
                    onCheckedChange = { createSelection = createSelection.copy(includeLayoutAndIcons = it) },
                )
                BackupCheckboxRow(
                    title = "Settings",
                    subtitle = if (isFoldableDevice) {
                        "General, home, dock, drawer, gestures & foldable screen settings"
                    } else {
                        "Theme, home, dock, drawer & gesture settings"
                    },
                    checked = createSelection.includeSettings,
                    onCheckedChange = { createSelection = createSelection.copy(includeSettings = it) },
                )
                BackupCheckboxRow(
                    title = "Widgets (${settings.pinnedWidgets.size})",
                    subtitle = "Widget providers and heights on your home screen",
                    checked = createSelection.includeWidgets,
                    onCheckedChange = { createSelection = createSelection.copy(includeWidgets = it) },
                )
                BackupCheckboxRow(
                    title = "Wallpaper",
                    subtitle = when {
                        !BuildConfig.ALLOW_STORAGE_WALLPAPER_READ && hasCachedWallpaper ->
                            "Includes your picked wallpaper image"
                        !BuildConfig.ALLOW_STORAGE_WALLPAPER_READ ->
                            "Pick a wallpaper image below to include it in this backup"
                        hasLiveWallpaper ->
                            "Live wallpaper active (static image backup unavailable)"
                        else ->
                            "Current static home wallpaper (if readable by system permissions)"
                    },
                    checked = createSelection.includeWallpaper,
                    onCheckedChange = { createSelection = createSelection.copy(includeWallpaper = it) },
                )

                if (createSelection.includeWallpaper && !hasStorageAccess) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.FolderSpecial,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (BuildConfig.ALLOW_STORAGE_WALLPAPER_READ) {
                                        "Storage access needed for wallpaper"
                                    } else {
                                        "Pick wallpaper image to back up"
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                )
                                Text(
                                    text = if (BuildConfig.ALLOW_STORAGE_WALLPAPER_READ) {
                                        "Grant storage/media permission to capture system wallpaper image"
                                    } else {
                                        "Choose your wallpaper via Android Photo Picker (no storage permission required)"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.80f),
                                )
                            }
                            TextButton(
                                onClick = {
                                    if (!BuildConfig.ALLOW_STORAGE_WALLPAPER_READ) {
                                        pickWallpaperLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                                        )
                                    } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                                        val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION).apply {
                                            data = Uri.parse("package:${context.packageName}")
                                        }
                                        runCatching { context.startActivity(intent) }.onFailure {
                                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                                permissionLauncher.launch(Manifest.permission.READ_MEDIA_IMAGES)
                                            } else {
                                                permissionLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE)
                                            }
                                        }
                                    } else {
                                        permissionLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE)
                                    }
                                },
                            ) {
                                Text(if (BuildConfig.ALLOW_STORAGE_WALLPAPER_READ) "Grant" else "Pick image")
                            }
                        }
                    }
                }

                @OptIn(ExperimentalMaterial3ExpressiveApi::class)
                if (isWorking) {
                    LinearWavyProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                    )
                }

                val anythingSelected = createSelection.includeLayoutAndIcons ||
                    createSelection.includeSettings ||
                    createSelection.includeWidgets ||
                    createSelection.includeWallpaper

                val saveEnabled = anythingSelected && !isWorking
                val isAurora = LocalThemeSpec.current.aurora
                val auroraGlow = LocalAuroraGlow.current
                val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
                Button(
                    onClick = {
                        val stamp = SimpleDateFormat("yyyyMMdd-HHmm", Locale.US).format(Date())
                        createDocumentLauncher.launch("LauncherMaterialPlus-$stamp.lawnchair")
                    },
                    enabled = saveEnabled,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    ),
                    border = when {
                        !saveEnabled -> null
                        isAurora -> AuroraPalette.rimBorder(glow = auroraGlow, dark = isDark, width = 1.3.dp)
                        else -> BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.65f))
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    if (isWorking) {
                        ExpressiveLoadingIndicator(size = 24.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text(
                        text = "Save .lawnchair backup",
                        style = MaterialTheme.typography.labelLarge.copy(shadow = null),
                    )
                }
            }
        }

        HorizontalDivider()

        // Restore Backup Card
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.RestorePage,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Column {
                        Text(
                            text = "Restore backup",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "Load a previously saved .lawnchair backup file",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                FilledTonalButton(
                    onClick = { openDocumentLauncher.launch(arrayOf("*/*")) },
                    enabled = !isWorking,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Choose .lawnchair backup file")
                }

                val loaded = pendingRestorePayload
                AnimatedVisibility(visible = loaded != null) {
                    if (loaded != null) {
                        val dateStr = remember(loaded.manifest.createdAtMillis) {
                            SimpleDateFormat("MMM d, yyyy • h:mm a", Locale.getDefault())
                                .format(Date(loaded.manifest.createdAtMillis))
                        }
                        val wallpaperPreview = remember(loaded.wallpaperBytes) {
                            loaded.wallpaperBytes?.let { bytes ->
                                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
                            }
                        }

                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                .padding(14.dp),
                        ) {
                            Text(
                                text = "Backup details",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "${loaded.manifest.deviceModel} • $dateStr",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            if (wallpaperPreview != null) {
                                Image(
                                    bitmap = wallpaperPreview,
                                    contentDescription = "Backed up wallpaper",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(120.dp)
                                        .clip(RoundedCornerShape(12.dp)),
                                )
                            } else if (loaded.manifest.wallpaperNote != null) {
                                Text(
                                    text = loaded.manifest.wallpaperNote,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }

                            if (loaded.manifest.hasLayoutAndIcons) {
                                BackupCheckboxRow(
                                    title = "Layout & icons",
                                    subtitle = "Home grids, dock apps, icon shape/size & hidden apps",
                                    checked = restoreSelection.includeLayoutAndIcons,
                                    onCheckedChange = { restoreSelection = restoreSelection.copy(includeLayoutAndIcons = it) },
                                )
                            }
                            if (loaded.manifest.hasSettings) {
                                BackupCheckboxRow(
                                    title = "Settings",
                                    subtitle = if (isFoldableDevice) {
                                        "Launcher preferences & foldable screen configuration"
                                    } else {
                                        "Launcher preferences & theme configuration"
                                    },
                                    checked = restoreSelection.includeSettings,
                                    onCheckedChange = { restoreSelection = restoreSelection.copy(includeSettings = it) },
                                )
                            }
                            if (loaded.manifest.hasWidgets) {
                                BackupCheckboxRow(
                                    title = "Widgets (${loaded.manifest.widgetCount})",
                                    subtitle = "Re-binds installed widget providers on home",
                                    checked = restoreSelection.includeWidgets,
                                    onCheckedChange = { restoreSelection = restoreSelection.copy(includeWidgets = it) },
                                )
                            }
                            if (loaded.manifest.hasWallpaper) {
                                BackupCheckboxRow(
                                    title = "Wallpaper",
                                    subtitle = "Applies backed-up wallpaper to home screen",
                                    checked = restoreSelection.includeWallpaper,
                                    onCheckedChange = { restoreSelection = restoreSelection.copy(includeWallpaper = it) },
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                OutlinedButton(
                                    onClick = { pendingRestorePayload = null },
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Text("Cancel")
                                }
                                val isAurora = LocalThemeSpec.current.aurora
                                val auroraGlow = LocalAuroraGlow.current
                                val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
                                val restoreEnabled = !isWorking && (
                                    restoreSelection.includeSettings ||
                                        restoreSelection.includeLayoutAndIcons ||
                                        restoreSelection.includeWidgets ||
                                        restoreSelection.includeWallpaper
                                    )
                                Button(
                                    onClick = {
                                        scope.launch {
                                            isWorking = true
                                            try {
                                                val (restoredSettings, result) = LauncherBackupManager.restoreBackup(
                                                    context = context,
                                                    currentSettings = latestSettings,
                                                    payload = loaded,
                                                    selection = restoreSelection,
                                                    widgetController = widgetController,
                                                    isFoldable = isFoldableDevice,
                                                )
                                                val applied = restoredSettings.copy(hasCompletedOnboarding = true)
                                                latestOnApplyRestoredSettings(applied)
                                                pendingRestorePayload = null

                                                if (result.pendingWidgetBinds.isNotEmpty()) {
                                                    val first = result.pendingWidgetBinds.first()
                                                    activeBindSession = ActiveWidgetBindSession(
                                                        settingsSnapshot = applied,
                                                        baseResult = result,
                                                        currentPrompt = first,
                                                        remainingQueue = result.pendingWidgetBinds.drop(1),
                                                        boundEntries = emptyList(),
                                                        deniedCount = 0,
                                                    )
                                                    Toast.makeText(
                                                        context,
                                                        "Approve widget permission to restore ${result.pendingWidgetBinds.size} widget(s)",
                                                        Toast.LENGTH_SHORT,
                                                    ).show()
                                                    launchNextWidgetBind(first)
                                                } else {
                                                    isWorking = false
                                                    showRestoreSummaryToast(
                                                        base = result,
                                                        totalWidgetsRestored = result.restoredWidgetsCount,
                                                        deniedWidgetsCount = 0,
                                                    )
                                                }
                                            } catch (e: Exception) {
                                                isWorking = false
                                                Toast.makeText(
                                                    context,
                                                    "Restore failed: ${e.message ?: "unknown error"}",
                                                    Toast.LENGTH_LONG,
                                                ).show()
                                            }
                                        }
                                    },
                                    enabled = restoreEnabled,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    ),
                                    border = when {
                                        !restoreEnabled -> null
                                        isAurora -> AuroraPalette.rimBorder(glow = auroraGlow, dark = isDark, width = 1.3.dp)
                                        else -> BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.65f))
                                    },
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Text(
                                        text = "Restore",
                                        style = MaterialTheme.typography.labelLarge.copy(shadow = null),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun BackupCheckboxRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(checked = checked, onCheckedChange = onCheckedChange)
        Column(modifier = Modifier.padding(start = 6.dp)) {
            Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
