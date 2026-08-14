package labs.voidapp.oxfnd.feature.downloader

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import labs.voidapp.oxfnd.core.designsystem.components.ErrorBanner
import labs.voidapp.oxfnd.core.designsystem.components.ErrorDialog
import labs.voidapp.oxfnd.core.designsystem.components.VoidButton
import labs.voidapp.oxfnd.core.designsystem.components.VoidCard
import labs.voidapp.oxfnd.core.designsystem.components.VoidIconButton
import labs.voidapp.oxfnd.core.designsystem.components.VoidOutlinedButton
import labs.voidapp.oxfnd.core.designsystem.components.VoidProgressIndicator
import labs.voidapp.oxfnd.core.designsystem.components.VoidTextField
import labs.voidapp.oxfnd.core.designsystem.theme.AccentBlue
import labs.voidapp.oxfnd.core.designsystem.theme.AccentGreen
import labs.voidapp.oxfnd.core.designsystem.theme.BorderGray
import labs.voidapp.oxfnd.core.designsystem.theme.CardSurface
import labs.voidapp.oxfnd.core.designsystem.theme.DeepGraySurface
import labs.voidapp.oxfnd.core.designsystem.theme.PitchBlack
import labs.voidapp.oxfnd.core.designsystem.theme.PrimaryText
import labs.voidapp.oxfnd.core.designsystem.theme.SecondaryText
import labs.voidapp.oxfnd.core.download.domain.model.DownloadCategory
import labs.voidapp.oxfnd.core.download.domain.model.DownloadMetadata
import labs.voidapp.oxfnd.core.download.domain.model.DownloadState
import labs.voidapp.oxfnd.core.download.domain.model.DownloadTask
import labs.voidapp.oxfnd.core.download.domain.model.MediaSlide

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
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        // High-Density Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "VOID ENGINE",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.5).sp,
                    color = PrimaryText
                )
                Text(
                    text = "High Density Segmented Downloader",
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    color = SecondaryText
                )
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(DeepGraySurface)
                    .border(1.dp, BorderGray, RoundedCornerShape(6.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(AccentGreen)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "NATIVE IDM ENGINE",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = AccentGreen
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Quick Mode Bar (Batch, Wi-Fi Only, Scheduling)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Batch Mode Toggle
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (state.isBatchModeOpen) AccentBlue.copy(alpha = 0.2f) else DeepGraySurface)
                    .border(1.dp, if (state.isBatchModeOpen) AccentBlue else BorderGray, RoundedCornerShape(8.dp))
                    .clickable { onIntent(DownloaderIntent.SetBatchModeOpen(!state.isBatchModeOpen)) }
                    .padding(vertical = 8.dp, horizontal = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "⚡ BATCH LINKS",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (state.isBatchModeOpen) PrimaryText else SecondaryText,
                    fontFamily = FontFamily.Monospace
                )
            }

            // Wi-Fi Only Toggle
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (state.wifiOnlyActive) AccentGreen.copy(alpha = 0.2f) else DeepGraySurface)
                    .border(1.dp, if (state.wifiOnlyActive) AccentGreen else BorderGray, RoundedCornerShape(8.dp))
                    .clickable { onIntent(DownloaderIntent.ToggleWifiOnly(!state.wifiOnlyActive)) }
                    .padding(vertical = 8.dp, horizontal = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (state.wifiOnlyActive) "📶 WI-FI ONLY: ON" else "📶 WI-FI ONLY: OFF",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (state.wifiOnlyActive) AccentGreen else SecondaryText,
                    fontFamily = FontFamily.Monospace
                )
            }

            // Schedule Toggle
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (state.scheduleEnabled) AccentBlue.copy(alpha = 0.2f) else DeepGraySurface)
                    .border(1.dp, if (state.scheduleEnabled) AccentBlue else BorderGray, RoundedCornerShape(8.dp))
                    .clickable { onIntent(DownloaderIntent.ToggleScheduling(!state.scheduleEnabled)) }
                    .padding(vertical = 8.dp, horizontal = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (state.scheduleEnabled) "⏰ NIGHT SCHED" else "⏰ SCHEDULER",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (state.scheduleEnabled) AccentBlue else SecondaryText,
                    fontFamily = FontFamily.Monospace
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Batch Download Input Modal/Card
        AnimatedVisibility(
            visible = state.isBatchModeOpen,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            VoidCard(testTag = "batch_input_card") {
                Text(
                    text = "BATCH MULTI-LINK INPUT",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    color = AccentBlue
                )
                Text(
                    text = "Paste multiple direct links (one link per line). Files will be auto-categorized into /Videos, /Music, /Documents, etc.",
                    fontSize = 10.sp,
                    color = SecondaryText,
                    modifier = Modifier.padding(top = 2.dp, bottom = 8.dp)
                )

                VoidTextField(
                    value = state.batchUrlsInput,
                    onValueChange = { onIntent(DownloaderIntent.EnterBatchUrls(it)) },
                    placeholder = "https://example.com/video1.mp4\nhttps://example.com/song.mp3\nhttps://example.com/file.pdf",
                    singleLine = false,
                    modifier = Modifier.height(110.dp),
                    testTag = "batch_urls_input"
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    VoidOutlinedButton(
                        text = "CANCEL",
                        onClick = { onIntent(DownloaderIntent.SetBatchModeOpen(false)) }
                    )

                    VoidButton(
                        text = "QUEUE BATCH DOWNLOADS",
                        onClick = { onIntent(DownloaderIntent.ProcessBatchDownload) },
                        enabled = state.batchUrlsInput.isNotBlank(),
                        testTag = "queue_batch_button"
                    )
                }
            }
        }

        if (state.isBatchModeOpen) {
            Spacer(modifier = Modifier.height(10.dp))
        }

        // Clipboard Detected Link Banner
        AnimatedVisibility(
            visible = state.detectedClipboardUrl != null,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            VoidCard(testTag = "clipboard_banner_card") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "📋 LINK DETECTED IN CLIPBOARD",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = AccentBlue
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = state.detectedClipboardUrl ?: "",
                            fontSize = 11.sp,
                            color = PrimaryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        VoidOutlinedButton(
                            text = "DISMISS",
                            onClick = { onIntent(DownloaderIntent.DismissClipboardAlert) }
                        )

                        VoidButton(
                            text = "ANALYZE & DOWNLOAD",
                            onClick = { onIntent(DownloaderIntent.UseClipboardUrl) },
                            testTag = "clipboard_use_button"
                        )
                    }
                }
            }
        }

        if (state.detectedClipboardUrl != null) {
            Spacer(modifier = Modifier.height(10.dp))
        }

        Spacer(modifier = Modifier.height(16.dp))

        // URL Input & Analyze Section
        VoidCard(testTag = "url_input_card") {
            Text(
                text = "MEDIA URL & EXTRACTION",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                color = SecondaryText
            )

            Spacer(modifier = Modifier.height(10.dp))

            VoidTextField(
                value = state.urlInput,
                onValueChange = { onIntent(DownloaderIntent.EnterUrl(it)) },
                placeholder = "Paste YouTube, MP4, HLS or Direct Link...",
                singleLine = false,
                modifier = Modifier.height(64.dp),
                trailingIcon = {
                    if (state.urlInput.isNotEmpty()) {
                        VoidIconButton(
                            onClick = { onIntent(DownloaderIntent.EnterUrl("")) },
                            testTag = "clear_url_button"
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear",
                                tint = SecondaryText,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                },
                testTag = "url_input_field"
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                VoidButton(
                    text = if (state.isAnalyzing) "ANALYZING..." else "ANALYZE MEDIA",
                    onClick = { onIntent(DownloaderIntent.AnalyzeUrl) },
                    enabled = !state.isAnalyzing && state.urlInput.isNotBlank(),
                    testTag = "analyze_button"
                )
            }

            ErrorBanner(
                message = state.errorMessage,
                onDismiss = { onIntent(DownloaderIntent.DismissError) },
                bannerText = "Analysis failed. Tap to view full error."
            )
        }

        // Full error dialog (copyable, scrollable)
        ErrorDialog(
            error = state.errorMessage,
            onDismiss = { onIntent(DownloaderIntent.DismissError) },
            title = "ANALYSIS FAILED"
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Extracted Metadata Section
        AnimatedVisibility(
            visible = state.mediaInfo != null,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            state.mediaInfo?.let { metadata ->
                var showSlides by remember { mutableStateOf(false) }
                MediaMetadataCard(
                    metadata = metadata,
                    selectedQuality = state.selectedQuality,
                    selectedFormat = state.selectedFormat,
                    selectedSlides = state.selectedSlides,
                    onQualitySelected = { onIntent(DownloaderIntent.ChangeQuality(it)) },
                    onFormatSelected = { onIntent(DownloaderIntent.ChangeFormat(it)) },
                    onOpenSlides = { showSlides = true },
                    onStartDownload = { onIntent(DownloaderIntent.StartDownload) }
                )
                if (showSlides) {
                    SlideSelectorDialog(
                        slides = metadata.slides,
                        selectedSlides = state.selectedSlides,
                        onToggleSlide = { onIntent(DownloaderIntent.ToggleSlide(it)) },
                        onSelectAllSlides = { onIntent(DownloaderIntent.SelectAllSlides) },
                        onDismiss = { showSlides = false }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Active Queue Header & Category Filter
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "DOWNLOAD QUEUE (${state.activeTasks.size})",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                color = SecondaryText
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Category Filter Chips
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            DownloadCategory.entries.forEach { category ->
                val selected = state.selectedCategoryFilter == category
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (selected) AccentBlue else DeepGraySurface)
                        .border(1.dp, if (selected) AccentBlue else BorderGray, RoundedCornerShape(12.dp))
                        .clickable { onIntent(DownloaderIntent.SelectCategoryFilter(category)) }
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = category.displayName,
                        fontSize = 10.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) PitchBlack else PrimaryText,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        val filteredTasks = if (state.selectedCategoryFilter == DownloadCategory.ALL) {
            state.activeTasks
        } else {
            state.activeTasks.filter { it.category == state.selectedCategoryFilter }
        }

        // Active Task Queue List
        if (filteredTasks.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(DeepGraySurface)
                    .border(1.dp, BorderGray, RoundedCornerShape(10.dp)),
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
                        text = if (state.activeTasks.isEmpty()) "Queue is empty. Paste link above to start." else "No files in category '${state.selectedCategoryFilter.displayName}'",
                        fontSize = 12.sp,
                        color = SecondaryText
                    )
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                filteredTasks.forEach { task ->
                    TaskQueueItemCard(
                        task = task,
                        onPause = { onIntent(DownloaderIntent.PauseDownload(task.id)) },
                        onResume = { onIntent(DownloaderIntent.ResumeDownload(task.id)) },
                        onCancel = { onIntent(DownloaderIntent.CancelDownload(task.id)) },
                        onRetry = { onIntent(DownloaderIntent.RetryDownload(task.id)) },
                        onRemove = { onIntent(DownloaderIntent.RemoveDownload(task.id)) }
                    )
                }
            }
        }

    }
}

@Composable
fun MediaMetadataCard(
    metadata: DownloadMetadata,
    selectedQuality: String,
    selectedFormat: String,
    selectedSlides: List<Int>,
    onQualitySelected: (String) -> Unit,
    onFormatSelected: (String) -> Unit,
    onOpenSlides: () -> Unit,
    onStartDownload: () -> Unit
) {
    VoidCard(testTag = "metadata_card") {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (metadata.thumbnail.isNotEmpty()) {
                AsyncImage(
                    model = metadata.thumbnail,
                    contentDescription = "Thumbnail",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(80.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .border(1.dp, BorderGray, RoundedCornerShape(8.dp))
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = metadata.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "${metadata.resolution} • ${metadata.mediaType.uppercase()}",
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    color = AccentBlue
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (metadata.slides.size > 1) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(6.dp))
                    .background(AccentBlue.copy(alpha = 0.2f))
                    .border(1.dp, AccentBlue, RoundedCornerShape(6.dp))
                    .clickable { onOpenSlides() }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "SLIDES (${metadata.slides.size})",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = PrimaryText
                    )
                    Text(
                        text = "PILIH ▸",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = AccentBlue
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        if (metadata.isYoutube) {
            // Format: YouTube hanya mendukung MP4 (video)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val fmt = "mp4"
                val selected = selectedFormat == fmt
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (selected) AccentBlue.copy(alpha = 0.2f) else DeepGraySurface)
                        .border(1.dp, if (selected) AccentBlue else BorderGray, RoundedCornerShape(6.dp))
                        .clickable { onFormatSelected(fmt) }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "MP4 • VIDEO",
                        fontSize = 12.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                        color = if (selected) PrimaryText else SecondaryText,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }

        // Quality Selector (video only)
        if (selectedFormat != "mp3") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                metadata.formats.take(3).forEach { format ->
                    val selected = selectedQuality == format.resolution
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (selected) AccentBlue.copy(alpha = 0.2f) else DeepGraySurface)
                            .border(1.dp, if (selected) AccentBlue else BorderGray, RoundedCornerShape(6.dp))
                            .clickable { onQualitySelected(format.resolution) }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = format.resolution,
                            fontSize = 12.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                            color = if (selected) PrimaryText else SecondaryText,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            VoidButton(
                text = downloadButtonLabel(metadata, selectedSlides),
                onClick = onStartDownload,
                testTag = "start_download_button"
            )
        }
    }
}

@Composable
fun TaskQueueItemCard(
    task: DownloadTask,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onCancel: () -> Unit,
    onRetry: () -> Unit,
    onRemove: () -> Unit
) {
    VoidCard(testTag = "task_item_${task.id}") {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(DeepGraySurface)
                            .border(1.dp, BorderGray, RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = task.category.displayName.uppercase(),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = AccentBlue
                        )
                    }

                    Text(
                        text = task.fileName,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                val statusDisplay = when (task.status) {
                    DownloadState.WAITING_FOR_WIFI -> "WAITING FOR WI-FI 📶"
                    DownloadState.SCHEDULED -> "SCHEDULED (${task.scheduledTime ?: "Night"}) ⏰"
                    else -> task.status.name
                }

                Text(
                    text = "${task.quality} • $statusDisplay",
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    color = when (task.status) {
                        DownloadState.DOWNLOADING -> AccentGreen
                        DownloadState.PAUSED -> SecondaryText
                        DownloadState.FAILED -> Color(0xFFEF4444)
                        DownloadState.COMPLETED -> AccentBlue
                        DownloadState.WAITING_FOR_WIFI -> AccentGreen
                        DownloadState.SCHEDULED -> AccentBlue
                        else -> SecondaryText
                    }
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                when (task.status) {
                    DownloadState.DOWNLOADING -> {
                        VoidIconButton(onClick = onPause, testTag = "pause_button_${task.id}") {
                            Icon(Icons.Default.Pause, contentDescription = "Pause", tint = PrimaryText, modifier = Modifier.size(16.dp))
                        }
                    }
                    DownloadState.PAUSED, DownloadState.QUEUED, DownloadState.WAITING_FOR_WIFI, DownloadState.SCHEDULED -> {
                        VoidIconButton(onClick = onResume, testTag = "resume_button_${task.id}") {
                            Icon(Icons.Default.PlayArrow, contentDescription = "Resume", tint = PrimaryText, modifier = Modifier.size(16.dp))
                        }
                    }
                    DownloadState.FAILED -> {
                        VoidIconButton(onClick = onRetry, testTag = "retry_button_${task.id}") {
                            Icon(Icons.Default.Refresh, contentDescription = "Retry", tint = PrimaryText, modifier = Modifier.size(16.dp))
                        }
                    }
                    else -> {}
                }

                VoidIconButton(onClick = onRemove, testTag = "remove_button_${task.id}") {
                    Icon(Icons.Default.Close, contentDescription = "Remove", tint = SecondaryText, modifier = Modifier.size(16.dp))
                }
            }
        }


        Spacer(modifier = Modifier.height(10.dp))

        VoidProgressIndicator(
            progress = task.progressPercent,
            speedText = if (task.status == DownloadState.DOWNLOADING && task.speed > 0) "${formatBytes(task.speed)}/s" else "",
            etaText = if (task.status == DownloadState.DOWNLOADING && task.eta > 0) "${task.eta}s" else "",
            downloadedSizeText = formatBytes(task.downloadedBytes),
            totalSizeText = formatBytes(task.totalBytes),
            segments = task.segmentCount
        )

        if (task.status == DownloadState.FAILED && !task.errorMessage.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = task.errorMessage,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                color = Color(0xFFEF4444),
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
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

private fun downloadButtonLabel(metadata: DownloadMetadata, selectedSlides: List<Int>): String {
    if (metadata.slides.size <= 1) return "START MULTI-SEGMENT DOWNLOAD"
    val count = if (selectedSlides.isEmpty()) metadata.slides.size else selectedSlides.size
    return if (selectedSlides.isEmpty()) "DOWNLOAD ALL ($count)" else "DOWNLOAD $count SELECTED"
}

@Composable
fun SlideSelector(
    slides: List<MediaSlide>,
    selectedSlides: List<Int>,
    onToggleSlide: (Int) -> Unit
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(slides.indices.toList(), key = { it }) { index ->
                val slide = slides[index]
                val selected = selectedSlides.isEmpty() || index in selectedSlides
                val previewUrl = slide.thumbnail.ifBlank { slide.url }
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(DeepGraySurface)
                        .border(
                            width = 2.dp,
                            color = if (selected) AccentBlue else BorderGray,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .clickable { onToggleSlide(index) },
                    contentAlignment = Alignment.BottomStart
                ) {
                    if (previewUrl.isNotEmpty()) {
                        AsyncImage(
                            model = previewUrl,
                            contentDescription = "Slide ${index + 1}",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.matchParentSize()
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(topEnd = 6.dp))
                            .background(PitchBlack.copy(alpha = 0.7f))
                            .padding(horizontal = 5.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "${index + 1}",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) AccentBlue else PrimaryText,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }
    }

@Composable
fun SlideSelectorDialog(
    slides: List<MediaSlide>,
    selectedSlides: List<Int>,
    onToggleSlide: (Int) -> Unit,
    onSelectAllSlides: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "PILIH SLIDE (${slides.size})",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (selectedSlides.isEmpty()) "SEMUA TERPILIH" else "${selectedSlides.size} TERPILIH",
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        color = SecondaryText
                    )
                    TextButton(onClick = onSelectAllSlides) {
                        Text("PILIH SEMUA")
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                SlideSelector(
                    slides = slides,
                    selectedSlides = selectedSlides,
                    onToggleSlide = onToggleSlide
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("SELESAI")
            }
        }
    )
}
