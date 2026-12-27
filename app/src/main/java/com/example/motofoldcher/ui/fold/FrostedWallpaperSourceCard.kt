package com.rafyvitto.MotoFoldcher.ui.fold

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rafyvitto.MotoFoldcher.ui.theme.LocalBlurredWallpaper
import com.rafyvitto.MotoFoldcher.ui.theme.WallpaperFrostCache
import com.rafyvitto.MotoFoldcher.ui.theme.WallpaperFrostSource
import kotlinx.coroutines.launch

/**
 * Lets the user pick the wallpaper image used for Material 3 Frosted blur via the permissionless
 * system Photo Picker. Needed on Android 13+ / One UI where third-party launchers can no longer read
 * the raw system wallpaper pixels, so frosted surfaces can still blur the real wallpaper.
 */
@Composable
fun FrostedWallpaperSourceCard(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val cacheVersion by WallpaperFrostCache.versionFlow.collectAsState()
    val hasCustom = remember(cacheVersion) { WallpaperFrostCache.hasCachedCustomWallpaper(context) }
    val source = LocalBlurredWallpaper.current?.sourceType

    val pickLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val ok = WallpaperFrostCache.saveCustomWallpaperFromUri(
                context = context,
                uri = uri,
                alsoApplyAsSystemWallpaper = false,
            )
            Toast.makeText(
                context,
                if (ok) "Frosted blur now uses this wallpaper" else "Couldn't load that image",
                Toast.LENGTH_SHORT,
            ).show()
        }
    }

    val statusText = when {
        hasCustom -> "Using your picked wallpaper image for frosted blur"
        source == WallpaperFrostSource.LIVE_SYSTEM -> "Blurring your system wallpaper automatically"
        else -> "Android is blocking wallpaper access — showing a wallpaper-color frost. " +
            "Pick your wallpaper image for true blurred frosted glass."
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "Frosted wallpaper source",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = statusText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = {
                        pickLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                        )
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)),
                ) {
                    Text(
                        text = if (hasCustom) "Change image" else "Pick wallpaper image",
                        style = MaterialTheme.typography.labelLarge.copy(shadow = null),
                    )
                }
                if (hasCustom) {
                    OutlinedButton(onClick = { WallpaperFrostCache.clearCustomWallpaper(context) }) {
                        Text("Use system")
                    }
                }
            }
        }
    }
}
