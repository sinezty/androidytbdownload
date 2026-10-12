package com.baris.musicdownloader.ui

import android.os.Build
import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.baris.musicdownloader.MusicDownloaderApp
import com.baris.musicdownloader.R
import com.baris.musicdownloader.util.AppLogger
import com.yausername.youtubedl_android.YoutubeDL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun SecretSettingsDialog(
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val app = context.applicationContext as MusicDownloaderApp
    val prefs = app.container.preferencesManager
    val usbRepo = app.container.usbRepository
    val scope = rememberCoroutineScope()

    val wifiOnly by prefs.wifiOnly.collectAsStateWithLifecycle(initialValue = false)
    val overwriteUsb by prefs.overwriteUsb.collectAsStateWithLifecycle(initialValue = true)
    val deleteAfterTransfer by prefs.deleteAfterTransfer.collectAsStateWithLifecycle(initialValue = false)
    val savedVolumes by usbRepo.savedVolumes.collectAsStateWithLifecycle(initialValue = emptyList())

    var isUpdatingYtDlp by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = stringResource(R.string.secret_settings_title), style = MaterialTheme.typography.titleLarge)
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                // Wifi only switch
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.secret_settings_wifi_only),
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = wifiOnly,
                        onCheckedChange = { scope.launch { prefs.setWifiOnly(it) } }
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Overwrite USB switch
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.secret_settings_overwrite),
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = overwriteUsb,
                        onCheckedChange = { scope.launch { prefs.setOverwriteUsb(it) } }
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Delete after transfer switch
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.secret_settings_delete_after_usb),
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = deleteAfterTransfer,
                        onCheckedChange = { scope.launch { prefs.setDeleteAfterTransfer(it) } }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(16.dp))

                // Saved USB volumes
                Text(
                    text = stringResource(R.string.secret_settings_saved_volumes, savedVolumes.size),
                    style = MaterialTheme.typography.titleMedium
                )
                if (savedVolumes.isEmpty()) {
                    Text(
                        text = stringResource(R.string.secret_settings_no_saved_volumes),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    savedVolumes.forEach { vol ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${vol.label.ifBlank { "USB" }} (${vol.fsType})",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(16.dp))

                // Actions
                Button(
                    onClick = {
                        scope.launch {
                            isUpdatingYtDlp = true
                            val result = withContext(Dispatchers.IO) {
                                try {
                                    val status = YoutubeDL.getInstance().updateYoutubeDL(context, YoutubeDL.UpdateChannel._STABLE)
                                    status?.name ?: "Güncellendi"
                                } catch (e: Exception) {
                                    "Hata: ${e.message}"
                                }
                            }
                            isUpdatingYtDlp = false
                            Toast.makeText(context, "yt-dlp: $result", Toast.LENGTH_SHORT).show()
                        }
                    },
                    enabled = !isUpdatingYtDlp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = if (isUpdatingYtDlp) stringResource(R.string.secret_settings_updating) else stringResource(R.string.secret_settings_update_now))
                }

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = { AppLogger.shareLogs(context) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    )
                ) {
                    Text(text = stringResource(R.string.secret_settings_share_log))
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Version info
                Text(
                    text = "Sürüm: 1.0.0 (Android ${Build.VERSION.RELEASE}, API ${Build.VERSION.SDK_INT})",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Geliştirici: BarışY (github.com/sinezty)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.secret_settings_close), style = MaterialTheme.typography.labelLarge)
            }
        }
    )
}
