package labs.void.oxfnd.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import labs.void.oxfnd.core.designsystem.theme.AccentBlue
import labs.void.oxfnd.core.designsystem.theme.BorderGray
import labs.void.oxfnd.core.designsystem.theme.CardSurface
import labs.void.oxfnd.core.designsystem.theme.DeepGraySurface
import labs.void.oxfnd.core.designsystem.theme.PrimaryText
import labs.void.oxfnd.core.designsystem.theme.SecondaryText

@Composable
fun VoidProgressIndicator(
    progress: Float,
    speedText: String = "",
    etaText: String = "",
    downloadedSizeText: String = "",
    totalSizeText: String = "",
    modifier: Modifier = Modifier,
    segments: Int = 1,
    segmentProgresses: List<Float> = emptyList()
) {
    Column(modifier = modifier.fillMaxWidth()) {
        if (segments > 1 && segmentProgresses.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(DeepGraySurface),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                segmentProgresses.forEach { segProgress ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(CardSurface)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(segProgress.coerceIn(0f, 1f))
                                .background(AccentBlue)
                        )
                    }
                }
            }
        } else {
            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = AccentBlue,
                trackColor = DeepGraySurface
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (downloadedSizeText.isNotEmpty() && totalSizeText.isNotEmpty()) {
                    "$downloadedSizeText / $totalSizeText"
                } else {
                    "${(progress * 100).toInt()}%"
                },
                fontSize = 12.sp,
                fontFamily = FontFamily.Monospace,
                color = PrimaryText
            )

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (speedText.isNotEmpty()) {
                    Text(
                        text = speedText,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        color = AccentBlue
                    )
                }
                if (etaText.isNotEmpty()) {
                    Text(
                        text = etaText,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        color = SecondaryText
                    )
                }
            }
        }
    }
}
