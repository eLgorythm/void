package labs.voidapp.oxfnd.feature.settings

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import labs.voidapp.oxfnd.core.designsystem.components.VoidButton
import labs.voidapp.oxfnd.core.designsystem.components.VoidCard
import labs.voidapp.oxfnd.core.designsystem.components.VoidOutlinedButton
import labs.voidapp.oxfnd.core.designsystem.theme.AccentBlue
import labs.voidapp.oxfnd.core.designsystem.theme.AccentGreen
import labs.voidapp.oxfnd.core.designsystem.theme.BorderGray
import labs.voidapp.oxfnd.core.designsystem.theme.CardSurface
import labs.voidapp.oxfnd.core.designsystem.theme.DeepGraySurface
import labs.voidapp.oxfnd.core.designsystem.theme.PitchBlack
import labs.voidapp.oxfnd.core.designsystem.theme.PrimaryText
import labs.voidapp.oxfnd.core.designsystem.theme.SecondaryText
import labs.voidapp.oxfnd.core.download.domain.model.DownloadSettings

@Composable
fun SettingsScreen(
    state: SettingsUiState,
    onUpdateSettings: (DownloadSettings) -> Unit,
    onCheckEngineUpdate: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(PitchBlack)
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        Column {
            Text(
                text = "SETTINGS & ENGINE",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.5).sp,
                color = PrimaryText
            )
            Text(
                text = "High Density Engine & System Configuration",
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                color = SecondaryText
            )
        }

        // Engine Status & Dynamic Update Card
        VoidCard(testTag = "engine_status_card") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(AccentBlue.copy(alpha = 0.15f))
                            .border(1.dp, AccentBlue.copy(alpha = 0.3f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Bolt,
                            contentDescription = null,
                            tint = AccentBlue,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Column {
                        Text(
                            text = "Native Downloader Engine",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryText
                        )
                        Text(
                            text = "Version: ${state.engineVersion}",
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            color = AccentGreen
                        )
                    }
                }

                VoidOutlinedButton(
                    text = if (state.isUpdatingEngine) "Checking..." else "UPDATE",
                    onClick = onCheckEngineUpdate,
                    enabled = !state.isUpdatingEngine,
                    testTag = "update_engine_button"
                )
            }

            if (state.updateStatusMessage != null) {
                Text(
                    text = state.updateStatusMessage,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    color = SecondaryText,
                    modifier = Modifier.padding(top = 10.dp)
                )
            }
        }

        // Connection & Parallel Segment Options
        VoidCard(testTag = "connection_settings_card") {
            Text(
                text = "CONCURRENCY & SEGMENTATION",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                color = SecondaryText
            )

            Spacer(modifier = Modifier.height(12.dp))

            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Connections per download",
                        fontSize = 13.sp,
                        color = PrimaryText
                    )
                    Text(
                        text = "${state.settings.maxConnectionsPerDownload} Segments",
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        color = AccentBlue
                    )
                }

                Slider(
                    value = state.settings.maxConnectionsPerDownload.toFloat(),
                    onValueChange = {
                        onUpdateSettings(state.settings.copy(maxConnectionsPerDownload = it.toInt()))
                    },
                    valueRange = 1f..16f,
                    steps = 14,
                    colors = SliderDefaults.colors(
                        thumbColor = AccentBlue,
                        activeTrackColor = AccentBlue,
                        inactiveTrackColor = DeepGraySurface
                    ),
                    modifier = Modifier.testTag("segment_slider")
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Max concurrent downloads",
                        fontSize = 13.sp,
                        color = PrimaryText
                    )
                    Text(
                        text = "${state.settings.maxConcurrentDownloads} Active",
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        color = AccentBlue
                    )
                }

                Slider(
                    value = state.settings.maxConcurrentDownloads.toFloat(),
                    onValueChange = {
                        onUpdateSettings(state.settings.copy(maxConcurrentDownloads = it.toInt()))
                    },
                    valueRange = 1f..8f,
                    steps = 6,
                    colors = SliderDefaults.colors(
                        thumbColor = AccentBlue,
                        activeTrackColor = AccentBlue,
                        inactiveTrackColor = DeepGraySurface
                    ),
                    modifier = Modifier.testTag("concurrent_slider")
                )
            }
        }

        // Preferences & Automation
        VoidCard(testTag = "preferences_card") {
            Text(
                text = "AUTOMATION & PREFERENCES",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                color = SecondaryText
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Auto-retry failed downloads",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = PrimaryText
                    )
                    Text(
                        text = "Automatically attempt resume up to 3 times",
                        fontSize = 10.sp,
                        color = SecondaryText
                    )
                }

                Switch(
                    checked = state.settings.autoRetry,
                    onCheckedChange = {
                        onUpdateSettings(state.settings.copy(autoRetry = it))
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = PrimaryText,
                        checkedTrackColor = AccentBlue,
                        uncheckedThumbColor = SecondaryText,
                        uncheckedTrackColor = DeepGraySurface
                    ),
                    modifier = Modifier.testTag("auto_retry_switch")
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "AMOLED Pitch Black Theme",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = PrimaryText
                    )
                    Text(
                        text = "High Density contrast styling",
                        fontSize = 10.sp,
                        color = SecondaryText
                    )
                }

                Switch(
                    checked = state.settings.amoledMode,
                    onCheckedChange = {
                        onUpdateSettings(state.settings.copy(amoledMode = it))
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = PrimaryText,
                        checkedTrackColor = AccentBlue,
                        uncheckedThumbColor = SecondaryText,
                        uncheckedTrackColor = DeepGraySurface
                    ),
                    modifier = Modifier.testTag("amoled_switch")
                )
            }
        }
    }
}
