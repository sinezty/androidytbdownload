package com.baris.musicdownloader.ui

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.DocumentsContract
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Usb
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.baris.musicdownloader.MusicDownloaderApp
import com.baris.musicdownloader.R
import com.baris.musicdownloader.data.model.Song
import com.baris.musicdownloader.data.model.SongStatus
import com.baris.musicdownloader.data.model.UsbVolume
import com.baris.musicdownloader.data.repository.ConnectedUsbInfo
import com.baris.musicdownloader.service.DownloadService
import com.baris.musicdownloader.ui.theme.MusicDownloaderTheme
import com.baris.musicdownloader.util.StorageUtils
import kotlinx.coroutines.launch
import java.io.File

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val appContainer = (application as MusicDownloaderApp).container
        val songRepository = appContainer.songRepository
        val networkMonitor = appContainer.networkMonitor
        val playerManager = appContainer.playerManager
        val usbRepository = appContainer.usbRepository
        val prefs = appContainer.preferencesManager

        DownloadService.start(this)

        setContent {
            MusicDownloaderTheme {
                val songs by songRepository.allSongs.collectAsStateWithLifecycle(initialValue = emptyList())
                val isUnmetered by networkMonitor.isUnmetered.collectAsStateWithLifecycle()
                val currentPlaying by playerManager.currentSong.collectAsStateWithLifecycle()
                val isPlaying by playerManager.isPlaying.collectAsStateWithLifecycle()
                val currentPos by playerManager.currentPositionMs.collectAsStateWithLifecycle()
                val duration by playerManager.durationMs.collectAsStateWithLifecycle()

                val coroutineScope = rememberCoroutineScope()
                val context = LocalContext.current

                var songToDelete by remember { mutableStateOf<Song?>(null) }
                var showSecretSettings by remember { mutableStateOf(false) }
                var titleTapCount by remember { mutableIntStateOf(0) }
                var lastTapTime by remember { mutableLongStateOf(0L) }

                var transferProgressText by remember { mutableStateOf<String?>(null) }
                var isTransferring by remember { mutableStateOf(false) }

                // Connected USB detection
                var connectedUsb by remember { mutableStateOf<ConnectedUsbInfo?>(null) }
                var savedUsbVolume by remember { mutableStateOf<UsbVolume?>(null) }

                val transferredVideoIds by remember(savedUsbVolume?.volumeUuid) {
                    if (savedUsbVolume != null) {
                        usbRepository.getTransferredVideoIdsFlow(savedUsbVolume!!.volumeUuid)
                    } else {
                        kotlinx.coroutines.flow.flowOf(emptyList())
                    }
                }.collectAsStateWithLifecycle(initialValue = emptyList())

                fun refreshUsbState() {
                    val usb = usbRepository.getConnectedUsbVolume()
                    connectedUsb = usb
                    if (usb != null) {
                        coroutineScope.launch {
                            savedUsbVolume = usbRepository.getSavedVolume(usb.uuid)
                        }
                    } else {
                        savedUsbVolume = null
                    }
                }

                val notificationPermissionLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestPermission()
                ) { /* Result handled */ }

                LaunchedEffect(Unit) {
                    refreshUsbState()
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        notificationPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                    }
                }

                // Dynamic USB detection & Lifecycle Resume listener
                val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
                DisposableEffect(lifecycleOwner) {
                    val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
                        if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                            refreshUsbState()
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)

                    val receiver = object : android.content.BroadcastReceiver() {
                        override fun onReceive(c: android.content.Context?, intent: Intent?) {
                            refreshUsbState()
                            // Fail-safe: OEM mount lag after physical USB connection
                            coroutineScope.launch {
                                kotlinx.coroutines.delay(800)
                                refreshUsbState()
                                kotlinx.coroutines.delay(1200)
                                refreshUsbState()
                            }
                        }
                    }
                    val mediaFilter = android.content.IntentFilter().apply {
                        addAction(Intent.ACTION_MEDIA_MOUNTED)
                        addAction(Intent.ACTION_MEDIA_UNMOUNTED)
                        addAction(Intent.ACTION_MEDIA_REMOVED)
                        addAction(Intent.ACTION_MEDIA_EJECT)
                        addAction(Intent.ACTION_MEDIA_BAD_REMOVAL)
                        addDataScheme("file")
                    }
                    val usbFilter = android.content.IntentFilter().apply {
                        addAction(android.hardware.usb.UsbManager.ACTION_USB_DEVICE_ATTACHED)
                        addAction(android.hardware.usb.UsbManager.ACTION_USB_DEVICE_DETACHED)
                    }

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        context.registerReceiver(receiver, mediaFilter, android.content.Context.RECEIVER_EXPORTED)
                        context.registerReceiver(receiver, usbFilter, android.content.Context.RECEIVER_EXPORTED)
                    } else {
                        context.registerReceiver(receiver, mediaFilter)
                        context.registerReceiver(receiver, usbFilter)
                    }

                    val storageManager = context.getSystemService(android.content.Context.STORAGE_SERVICE) as? android.os.storage.StorageManager
                    var volumeCallback: android.os.storage.StorageManager.StorageVolumeCallback? = null
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && storageManager != null) {
                        val cb = object : android.os.storage.StorageManager.StorageVolumeCallback() {
                            override fun onStateChanged(volume: android.os.storage.StorageVolume) {
                                refreshUsbState()
                            }
                        }
                        volumeCallback = cb
                        storageManager.registerStorageVolumeCallback(context.mainExecutor, cb)
                    }

                    onDispose {
                        lifecycleOwner.lifecycle.removeObserver(observer)
                        runCatching { context.unregisterReceiver(receiver) }
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && storageManager != null && volumeCallback != null) {
                            runCatching { storageManager.unregisterStorageVolumeCallback(volumeCallback) }
                        }
                    }
                }

                // Automatic background transfer when USB is ready
                val doneSongCount = songs.count { it.status == SongStatus.DONE }
                LaunchedEffect(savedUsbVolume?.volumeUuid, doneSongCount) {
                    val vol = savedUsbVolume ?: return@LaunchedEffect
                    if (isTransferring) return@LaunchedEffect
                    val doneSongs = songs.filter { it.status == SongStatus.DONE && File(it.filePath).exists() }
                    if (doneSongs.isEmpty()) return@LaunchedEffect

                    try {
                        isTransferring = true
                        com.baris.musicdownloader.util.AppLogger.log("UsbSync", "Auto-transfer check: ${doneSongs.size} done songs")
                        val uri = Uri.parse(vol.treeUri)
                        val untransferred = doneSongs.filter { !usbRepository.isTransferred(it.videoId, vol.volumeUuid) }
                        if (untransferred.isEmpty()) {
                            com.baris.musicdownloader.util.AppLogger.log("UsbSync", "All ${doneSongs.size} songs are already transferred")
                            return@LaunchedEffect
                        }
                        com.baris.musicdownloader.util.AppLogger.log("UsbSync", "Transferring ${untransferred.size} untransferred songs")
                        for ((index, song) in untransferred.withIndex()) {
                            transferProgressText = "${index + 1}/${untransferred.size}"
                            usbRepository.transferSongToUsb(
                                song = song,
                                treeUri = uri,
                                volumeUuid = vol.volumeUuid
                            )
                        }
                    } catch (e: Exception) {
                        com.baris.musicdownloader.util.AppLogger.log("UsbSync", "Auto-transfer exception: ${e.message}")
                    } finally {
                        isTransferring = false
                        transferProgressText = null
                        com.baris.musicdownloader.util.AppLogger.log("UsbSync", "Auto-transfer finished, isTransferring reset to false")
                    }
                }

                val usbTreeLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.OpenDocumentTree()
                ) { uri ->
                    if (uri != null) {
                        runCatching {
                            contentResolver.takePersistableUriPermission(
                                uri,
                                Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                            )
                        }
                        connectedUsb?.let { usb ->
                            val vol = UsbVolume(
                                volumeUuid = usb.uuid,
                                label = usb.label,
                                treeUri = uri.toString(),
                                fsType = usb.fsType,
                                lastSeenAt = System.currentTimeMillis()
                            )
                            coroutineScope.launch {
                                usbRepository.saveVolume(vol)
                                savedUsbVolume = vol
                                Toast.makeText(context, context.getString(R.string.usb_permission_granted), Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                }

                LaunchedEffect(isUnmetered) {
                    if (isUnmetered) {
                        DownloadService.start(context)
                    }
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        if (currentPlaying != null) {
                            MiniPlayer(
                                song = currentPlaying!!,
                                isPlaying = isPlaying,
                                currentPosMs = currentPos,
                                durationMs = duration,
                                onPlayPause = { playerManager.togglePlayPause() },
                                onNext = { playerManager.playNext() },
                                onSeek = { playerManager.seekTo(it) }
                            )
                        }
                    }
                ) { innerPadding ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        // Header
                        AppHeader(
                            songCount = songs.size,
                            onTitleClick = {
                                val now = System.currentTimeMillis()
                                if (now - lastTapTime < 800) {
                                    titleTapCount++
                                    if (titleTapCount >= 5) {
                                        showSecretSettings = true
                                        titleTapCount = 0
                                    }
                                } else {
                                    titleTapCount = 1
                                }
                                lastTapTime = now
                            }
                        )

                        // USB Card
                        UsbCard(
                            connectedUsb = connectedUsb,
                            savedVolume = savedUsbVolume,
                            transferProgress = transferProgressText,
                            isTransferring = isTransferring,
                            onRequestPermission = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && connectedUsb != null) {
                                    val intent = connectedUsb!!.volume.createOpenDocumentTreeIntent()
                                    usbTreeLauncher.launch(intent.getParcelableExtra(DocumentsContract.EXTRA_INITIAL_URI))
                                } else {
                                    usbTreeLauncher.launch(null)
                                }
                            },
                            onTransfer = {
                                val vol = savedUsbVolume ?: return@UsbCard
                                val uri = Uri.parse(vol.treeUri)
                                coroutineScope.launch {
                                    if (isTransferring) return@launch
                                    try {
                                        isTransferring = true
                                        val doneSongs = songs.filter { it.status == SongStatus.DONE && File(it.filePath).exists() }
                                        var copied = 0
                                        val total = doneSongs.size
                                        com.baris.musicdownloader.util.AppLogger.log("UsbManual", "Manual transfer started for $total songs")
                                        for ((index, song) in doneSongs.withIndex()) {
                                            transferProgressText = "${index + 1}/$total"
                                            val ok = usbRepository.transferSongToUsb(
                                                song = song,
                                                treeUri = uri,
                                                volumeUuid = vol.volumeUuid
                                            )
                                            if (ok) copied++
                                        }
                                        Toast.makeText(context, context.getString(R.string.usb_transfer_success, copied), Toast.LENGTH_SHORT).show()
                                    } catch (e: Exception) {
                                        com.baris.musicdownloader.util.AppLogger.log("UsbManual", "Manual transfer error: ${e.message}")
                                    } finally {
                                        isTransferring = false
                                        transferProgressText = null
                                        com.baris.musicdownloader.util.AppLogger.log("UsbManual", "Manual transfer finished, isTransferring reset to false")
                                    }
                                }
                            }
                        )

                        // Song list
                        if (songs.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = stringResource(R.string.empty_state_text),
                                    style = MaterialTheme.typography.titleMedium,
                                    textAlign = TextAlign.Center,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else {
                            val listState = androidx.compose.foundation.lazy.rememberLazyListState()
                            LazyColumn(
                                state = listState,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScrollbar(listState),
                                contentPadding = PaddingValues(16.dp)
                            ) {
                                items(songs, key = { it.videoId }) { song ->
                                    SongItemCard(
                                        song = song,
                                        isTransferredToCurrentUsb = transferredVideoIds.contains(song.videoId),
                                        canTransferToUsb = savedUsbVolume != null,
                                        isUsbTransferring = isTransferring,
                                        onClick = {
                                            if (song.status == SongStatus.DONE) {
                                                playerManager.playSong(song, songs)
                                            }
                                        },
                                        onLongClick = {
                                            songToDelete = song
                                        },
                                        onDelete = {
                                            songToDelete = song
                                        },
                                        onTransferUsb = {
                                            val vol = savedUsbVolume ?: return@SongItemCard
                                            val uri = Uri.parse(vol.treeUri)
                                            coroutineScope.launch {
                                                if (isTransferring) return@launch
                                                try {
                                                    isTransferring = true
                                                    val ok = usbRepository.transferSongToUsb(
                                                        song = song,
                                                        treeUri = uri,
                                                        volumeUuid = vol.volumeUuid
                                                    )
                                                    if (ok) {
                                                        Toast.makeText(context, context.getString(R.string.usb_single_success, song.titleOriginal), Toast.LENGTH_SHORT).show()
                                                    } else {
                                                        Toast.makeText(context, context.getString(R.string.usb_single_failed), Toast.LENGTH_SHORT).show()
                                                    }
                                                } finally {
                                                    isTransferring = false
                                                }
                                            }
                                        },
                                        onForceMetered = {
                                            coroutineScope.launch {
                                                songRepository.forceMeteredDownload(song.videoId)
                                                DownloadService.start(context)
                                            }
                                        },
                                        onRetry = {
                                            coroutineScope.launch {
                                                songRepository.retrySong(song.videoId)
                                                DownloadService.start(context)
                                            }
                                        }
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                }
                            }
                        }
                    }
                }

                // Delete Dialog
                val currentTarget = songToDelete
                if (currentTarget != null) {
                    AlertDialog(
                        onDismissRequest = { songToDelete = null },
                        title = { Text(stringResource(R.string.dialog_delete_title)) },
                        text = { Text(stringResource(R.string.dialog_delete_message, currentTarget.titleOriginal)) },
                        confirmButton = {
                            TextButton(
                                onClick = {
                                    coroutineScope.launch {
                                        songRepository.deleteSongWithFiles(currentTarget)
                                        songToDelete = null
                                        Toast.makeText(context, context.getString(R.string.toast_song_deleted), Toast.LENGTH_SHORT).show()
                                    }
                                }
                            ) {
                                Text(stringResource(R.string.action_delete), color = MaterialTheme.colorScheme.error)
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { songToDelete = null }) {
                                Text(stringResource(R.string.action_cancel))
                            }
                        }
                    )
                }

                // Secret Settings Dialog
                if (showSecretSettings) {
                    SecretSettingsDialog(onDismiss = { showSecretSettings = false })
                }
            }
        }
    }
}

@Composable
fun AppHeader(
    songCount: Int,
    onTitleClick: () -> Unit
) {
    val context = LocalContext.current
    val freeBytes = StorageUtils.getAvailableStorageBytes(context)
    val freeGb = freeBytes / (1024 * 1024 * 1024)
    val isLowStorage = freeGb < 2

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { onTitleClick() }.weight(1f)
                )
                if (songCount > 0) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.song_count_badge, songCount),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            val storageText = if (isLowStorage) {
                stringResource(R.string.storage_low, freeGb)
            } else {
                stringResource(R.string.storage_free, freeGb)
            }
            Text(
                text = storageText,
                style = MaterialTheme.typography.bodySmall,
                color = if (isLowStorage) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(3.dp))
            LinearProgressIndicator(
                progress = { 1f - (freeGb.toFloat() / 64f).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(3.dp),
                color = if (isLowStorage) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
fun UsbCard(
    connectedUsb: ConnectedUsbInfo?,
    savedVolume: UsbVolume?,
    transferProgress: String?,
    isTransferring: Boolean,
    onRequestPermission: () -> Unit,
    onTransfer: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Usb,
                contentDescription = null,
                tint = if (connectedUsb != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))

            Box(modifier = Modifier.weight(1f)) {
                if (connectedUsb == null) {
                    Text(
                        text = stringResource(R.string.usb_card_insert),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                } else if (savedVolume == null) {
                    Text(
                        text = stringResource(R.string.usb_card_connected_need_permission, connectedUsb.label),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                } else {
                    Text(
                        text = if (isTransferring) {
                            stringResource(R.string.usb_card_transferring, transferProgress ?: "")
                        } else {
                            stringResource(R.string.usb_card_ready, savedVolume.label.ifBlank { "USB" })
                        },
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = if (isTransferring) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (connectedUsb != null) {
                Spacer(modifier = Modifier.width(8.dp))
                if (savedVolume == null) {
                    Button(
                        onClick = onRequestPermission,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                        modifier = Modifier.height(30.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text(
                            text = stringResource(R.string.usb_card_grant_permission),
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                } else {
                    Button(
                        onClick = onTransfer,
                        enabled = !isTransferring,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                        modifier = Modifier.height(30.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text(
                            text = if (isTransferring) {
                                transferProgress ?: "..."
                            } else {
                                stringResource(R.string.usb_card_transfer_button)
                            },
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SongItemCard(
    song: Song,
    isTransferredToCurrentUsb: Boolean,
    canTransferToUsb: Boolean,
    isUsbTransferring: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onDelete: () -> Unit,
    onTransferUsb: () -> Unit,
    onForceMetered: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val displayTitle = if (song.titleOriginal.isNotBlank() && song.titleOriginal != song.videoId) {
        song.titleOriginal
    } else {
        stringResource(R.string.song_preparing)
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            ),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 300x300 square cover image
            if (!song.coverPath.isNullOrBlank() && File(song.coverPath).exists()) {
                AsyncImage(
                    model = File(song.coverPath),
                    contentDescription = null,
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop
                )
            } else {
                Surface(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.MusicNote,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = displayTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    modifier = Modifier.basicMarquee(
                        initialDelayMillis = 1500,
                        repeatDelayMillis = 1500,
                        velocity = 35.dp
                    )
                )
                if (song.artistOriginal.isNotBlank()) {
                    Text(
                        text = song.artistOriginal,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                when (song.status) {
                    SongStatus.DOWNLOADING -> {
                        Text(
                            text = stringResource(R.string.status_downloading, song.progress),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        LinearProgressIndicator(
                            progress = { song.progress / 100f },
                            modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                        )
                    }
                    SongStatus.PROCESSING -> {
                        Text(
                            text = stringResource(R.string.status_processing),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                        )
                    }
                    SongStatus.WAITING_WIFI -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = stringResource(R.string.status_waiting_wifi),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.weight(1f)
                            )
                            Button(onClick = onForceMetered) {
                                Text(stringResource(R.string.action_download_anyway))
                            }
                        }
                    }
                    SongStatus.FAILED -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = stringResource(R.string.status_failed),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.weight(1f)
                            )
                            Button(onClick = onRetry) {
                                Text(stringResource(R.string.action_retry))
                            }
                        }
                    }
                    SongStatus.QUEUED -> {
                        Text(
                            text = stringResource(R.string.status_queued),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    SongStatus.DONE -> {
                        Text(
                            text = if (isTransferredToCurrentUsb) stringResource(R.string.status_on_usb) else stringResource(R.string.status_done),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Action buttons: USB transfer & Delete
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(start = 4.dp)
            ) {
                // USB Transfer button (only active if song is DONE and USB OTG is connected and permitted)
                IconButton(
                    onClick = onTransferUsb,
                    enabled = song.status == SongStatus.DONE && canTransferToUsb && !isUsbTransferring
                ) {
                    Icon(
                        imageVector = Icons.Default.Usb,
                        contentDescription = stringResource(R.string.content_desc_usb_transfer),
                        tint = if (song.status == SongStatus.DONE && canTransferToUsb) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
                        }
                    )
                }

                // Delete button
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = stringResource(R.string.content_desc_delete),
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
fun MiniPlayer(
    song: Song,
    isPlaying: Boolean,
    currentPosMs: Long,
    durationMs: Long,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onSeek: (Long) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = song.titleOriginal,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        modifier = Modifier.basicMarquee(
                            initialDelayMillis = 1500,
                            repeatDelayMillis = 1500,
                            velocity = 35.dp
                        )
                    )
                    Text(
                        text = song.artistOriginal,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(onClick = onPlayPause) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(36.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                IconButton(onClick = onNext) {
                    Icon(
                        imageVector = Icons.Default.SkipNext,
                        contentDescription = null,
                        modifier = Modifier.size(36.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            if (durationMs > 0) {
                Slider(
                    value = currentPosMs.toFloat(),
                    onValueChange = { onSeek(it.toLong()) },
                    valueRange = 0f..durationMs.toFloat(),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

fun Modifier.verticalScrollbar(
    state: androidx.compose.foundation.lazy.LazyListState,
    width: Dp = 4.dp
): Modifier = composed {
    val isScrolling = state.isScrollInProgress
    val alpha by animateFloatAsState(
        targetValue = if (isScrolling) 0.85f else 0.35f,
        animationSpec = tween(durationMillis = 300),
        label = "scrollbar_alpha"
    )

    drawWithContent {
        drawContent()

        val layoutInfo = state.layoutInfo
        val totalItems = layoutInfo.totalItemsCount
        val visibleItems = layoutInfo.visibleItemsInfo.size

        if (totalItems > 0 && totalItems > visibleItems) {
            val viewportHeight = size.height
            val thumbHeight = (viewportHeight * (visibleItems.toFloat() / totalItems.toFloat()))
                .coerceIn(36.dp.toPx(), viewportHeight * 0.8f)

            val firstItem = layoutInfo.visibleItemsInfo.firstOrNull()
            val firstIndex = firstItem?.index ?: 0
            val itemOffset = firstItem?.offset ?: 0
            val itemSize = firstItem?.size?.takeIf { it > 0 } ?: 1

            val scrollProgress = ((firstIndex.toFloat() + (-itemOffset.toFloat() / itemSize)) / totalItems.toFloat())
                .coerceIn(0f, 1f)

            val maxOffsetY = viewportHeight - thumbHeight
            val thumbOffsetY = (scrollProgress * maxOffsetY).coerceIn(0f, maxOffsetY)

            drawRoundRect(
                color = Color(0xFFFF5722).copy(alpha = alpha),
                topLeft = Offset(size.width - width.toPx() - 2.dp.toPx(), thumbOffsetY),
                size = Size(width.toPx(), thumbHeight),
                cornerRadius = CornerRadius(width.toPx() / 2, width.toPx() / 2)
            )
        }
    }
}

