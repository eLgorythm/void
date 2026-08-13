package labs.void.oxfnd.feature.downloader

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import labs.void.oxfnd.core.designsystem.components.VoidButton
import labs.void.oxfnd.core.designsystem.components.VoidCard
import labs.void.oxfnd.core.designsystem.components.VoidIconButton
import labs.void.oxfnd.core.designsystem.components.VoidProgressIndicator
import labs.void.oxfnd.core.designsystem.components.VoidTextField
import labs.void.oxfnd.core.designsystem.theme.AccentBlue
import labs.void.oxfnd.core.designsystem.theme.AccentGreen
import labs.void.oxfnd.core.designsystem.theme.BorderGray
import labs.void.oxfnd.core.designsystem.theme.CardSurface
import labs.void.oxfnd.core.designsystem.theme.DeepGraySurface
import labs.void.oxfnd.core.designsystem.theme.PitchBlack
import labs.void.oxfnd.core.designsystem.theme.PrimaryText
import labs.void.oxfnd.core.designsystem.theme.SecondaryText
import labs.void.oxfnd.core.download.domain.model.DownloadState
import labs.void.oxfnd.core.download.domain.model.DownloadTask

@Composable
fun DownloaderScreen(
    state: DownloaderUiState,
    onIntent: (DownloaderIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(PitchBlack)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        // High Density Header Status Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "VOID",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-1).sp,
                    color = PrimaryText
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(top = 2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(AccentGreen)
                    )
                    Text(
                        text = "ENGINE v1.4.2 • ACTIVE",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = FontFamily.Monospace,
                        color = SecondaryText
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(DeepGraySurface)
                        .border(1.dp, BorderGray, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Bolt,
                        contentDescription = "Fast Engine",
                        tint = AccentBlue,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // High Density URL Input Section
        VoidTextField(
            value = state.urlInput,
            onValueChange = { onIntent(DownloaderIntent.EnterUrl(it)) },
            placeholder = "Paste media or direct download URL...",
            trailingIcon = {
                VoidButton(
                    text = if (state.isAnalyzing) "..." else "ANALYZE",
                    onClick = { onIntent(DownloaderIntent.AnalyzeUrl) },
                    enabled = !state.isAnalyzing && state.urlInput.isNotBlank(),
                    modifier = Modifier.height(38.dp),
                    testTag = "analyze_button"
                )
            },
            testTag = "url_input_field"
        )

        if (state.errorMessage != null) {
            Text(
                text = state.errorMessage,
                fontSize = 12.sp,
                color = Color(0xFFEF4444),
                modifier = Modifier.padding(top = 6.dp, start = 4.dp)
            )
        }

        // Extracted Media Info Option Box
        if (state.mediaInfo != null) {
            Spacer(modifier = Modifier.height(12.dp))
            VoidCard(testTag = "media_info_card") {
                Text(
                    text = state.mediaInfo.title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Format: ${state.selectedQuality} • ${state.mediaInfo.mediaType.uppercase()}",
                    fontSize = 12.sp,
                    color = SecondaryText,
                    modifier = Modifier.padding(top = 2.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        state.mediaInfo.formats.take(3).forEach { fmt ->
                            val isSelected = state.selectedQuality == fmt.resolution
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (isSelected) AccentBlue else DeepGraySurface)
                                    .border(1.dp, BorderGray, RoundedCornerShape(6.dp))
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = fmt.resolution,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = if (isSelected) PrimaryText else SecondaryText
                                )
                            }
                        }
                    }

                    VoidButton(
                        text = "DOWNLOAD",
                        onClick = { onIntent(DownloaderIntent.StartDownload) },
                        testTag = "start_download_button"
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Active Queue Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "ACTIVE QUEUE (${state.activeTasks.size})",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                color = SecondaryText
            )
            val activeSpeed = state.activeTasks
                .filter { it.status == DownloadState.DOWNLOADING }
                .sumOf { it.speed }
            Text(
                text = if (activeSpeed > 0) "Speed: ${formatSpeed(activeSpeed)}" else "IDM Mode",
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                color = AccentBlue
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Active Downloads List
        if (state.activeTasks.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(DeepGraySurface)
                    .border(1.dp, BorderGray, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Download,
                        contentDescription = null,
                        tint = SecondaryText,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "No active downloads in queue",
                        fontSize = 13.sp,
                        color = SecondaryText
                    )
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(state.activeTasks, key = { it.id }) { task ->
                    TaskQueueCard(
                        task = task,
                        onPause = { onIntent(DownloaderIntent.PauseDownload(task.id)) },
                        onResume = { onIntent(DownloaderIntent.ResumeDownload(task.id)) },
                        onCancel = { onIntent(DownloaderIntent.CancelDownload(task.id)) },
                        onRetry = { onIntent(DownloaderIntent.RetryDownload(task.id)) }
                    )
                }
            }
        }
    }
}

@Composable
fun TaskQueueCard(
    task: DownloadTask,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onCancel: () -> Unit,
    onRetry: () -> Unit
) {
    VoidCard(testTag = "task_item_${task.id}") {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.fileName,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Segmented Download • ${task.segmentCount} Connections",
                    fontSize = 10.sp,
                    color = SecondaryText,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }

            val statusBg = when (task.status) {
                DownloadState.DOWNLOADING -> AccentBlue.copy(alpha = 0.15f)
                DownloadState.COMPLETED -> AccentGreen.copy(alpha = 0.15f)
                DownloadState.PAUSED -> DeepGraySurface
                else -> DeepGraySurface
            }
            val statusColor = when (task.status) {
                DownloadState.DOWNLOADING -> AccentBlue
                DownloadState.COMPLETED -> AccentGreen
                DownloadState.PAUSED -> SecondaryText
                else -> SecondaryText
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(statusBg)
                    .border(1.dp, statusColor.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "${(task.progressPercent * 100).toInt()}%",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = statusColor
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        VoidProgressIndicator(
            progress = task.progressPercent,
            speedText = if (task.status == DownloadState.DOWNLOADING) formatSpeed(task.speed) else "",
            etaText = if (task.status == DownloadState.DOWNLOADING && task.eta > 0) "${task.eta}s left" else "",
            downloadedSizeText = formatBytes(task.downloadedBytes),
            totalSizeText = formatBytes(task.totalBytes),
            segments = task.segmentCount
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = task.status.name,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                color = SecondaryText
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (task.status == DownloadState.DOWNLOADING) {
                    VoidIconButton(onClick = onPause, testTag = "pause_${task.id}") {
                        Icon(Icons.Default.Pause, contentDescription = "Pause", tint = PrimaryText)
                    }
                } else if (task.status == DownloadState.PAUSED || task.status == DownloadState.QUEUED) {
                    VoidIconButton(onClick = onResume, testTag = "resume_${task.id}") {
                        Icon(Icons.Default.PlayArrow, contentDescription = "Resume", tint = PrimaryText)
                    }
                } else if (task.status == DownloadState.FAILED) {
                    VoidIconButton(onClick = onRetry, testTag = "retry_${task.id}") {
                        Icon(Icons.Default.Refresh, contentDescription = "Retry", tint = PrimaryText)
                    }
                }
                VoidIconButton(onClick = onCancel, testTag = "cancel_${task.id}") {
                    Icon(Icons.Default.Close, contentDescription = "Cancel", tint = SecondaryText)
                }
            }
        }
    }
}

private fun formatBytes(bytes: Long): String {
    if (bytes <= 0) return "0 B"
    val kb = bytes / 1024.0
    val mb = kb / 1024.0
    val gb = mb / 1024.0
    return when {
        gb >= 1.0 -> String.format("%.2f GB", gb)
        mb >= 1.0 -> String.format("%.1f MB", mb)
        kb >= 1.0 -> String.format("%.0f KB", kb)
        else -> "$bytes B"
    }
}

private fun formatSpeed(bytesPerSec: Long): String {
    val kb = bytesPerSec / 1024.0
    val mb = kb / 1024.0
    return when {
        mb >= 1.0 -> String.format("%.1f MB/s", mb)
        else -> String.format("%.0f KB/s", kb)
    }
}
