package labs.voidapp.oxfnd.feature.browser

import android.graphics.Bitmap
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import labs.voidapp.oxfnd.core.designsystem.components.VoidButton
import labs.voidapp.oxfnd.core.designsystem.components.VoidCard
import labs.voidapp.oxfnd.core.designsystem.components.VoidIconButton
import labs.voidapp.oxfnd.core.designsystem.components.VoidTextField
import labs.voidapp.oxfnd.core.designsystem.theme.AccentBlue
import labs.voidapp.oxfnd.core.designsystem.theme.AccentGreen
import labs.voidapp.oxfnd.core.designsystem.theme.BorderGray
import labs.voidapp.oxfnd.core.designsystem.theme.CardSurface
import labs.voidapp.oxfnd.core.designsystem.theme.DeepGraySurface
import labs.voidapp.oxfnd.core.designsystem.theme.PitchBlack
import labs.voidapp.oxfnd.core.designsystem.theme.PrimaryText
import labs.voidapp.oxfnd.core.designsystem.theme.SecondaryText

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrowserScreen(
    viewModel: BrowserViewModel,
    onSendToDownloader: (String) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val webView = remember { WebView(context) }

    val bottomSheetState = rememberModalBottomSheetState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PitchBlack)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Address Bar & Controls
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DeepGraySurface)
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                VoidIconButton(
                    onClick = { if (webView.canGoBack()) webView.goBack() },
                    testTag = "browser_back"
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = PrimaryText, modifier = Modifier.size(18.dp))
                }

                VoidIconButton(
                    onClick = { if (webView.canGoForward()) webView.goForward() },
                    testTag = "browser_forward"
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Forward", tint = PrimaryText, modifier = Modifier.size(18.dp))
                }

                VoidIconButton(
                    onClick = { webView.reload() },
                    testTag = "browser_refresh"
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = "Refresh", tint = PrimaryText, modifier = Modifier.size(18.dp))
                }

                VoidTextField(
                    value = uiState.inputUrl,
                    onValueChange = { viewModel.updateInputUrl(it) },
                    placeholder = "Search or enter URL...",
                    modifier = Modifier.weight(1f),
                    testTag = "browser_url_input"
                )

                VoidIconButton(
                    onClick = { viewModel.navigateToUrl(uiState.inputUrl) },
                    testTag = "browser_go"
                ) {
                    Icon(Icons.Default.Search, contentDescription = "Go", tint = AccentBlue, modifier = Modifier.size(18.dp))
                }
            }

            if (uiState.isLoading) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth().height(2.dp),
                    color = AccentBlue,
                    trackColor = PitchBlack
                )
            }

            // WebView
            AndroidView(
                factory = {
                    webView.apply {
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.useWideViewPort = true
                        settings.loadWithOverviewMode = true

                        webViewClient = object : WebViewClient() {
                            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                super.onPageStarted(view, url, favicon)
                                url?.let { viewModel.onPageStarted(it) }
                            }

                            override fun onPageFinished(view: WebView?, url: String?) {
                                super.onPageFinished(view, url)
                                url?.let { viewModel.onPageFinished(it, view?.title) }
                            }

                            override fun shouldInterceptRequest(
                                view: WebView?,
                                request: WebResourceRequest?
                            ): WebResourceResponse? {
                                request?.url?.toString()?.let { url ->
                                    viewModel.onResourceIntercepted(url)
                                }
                                return super.shouldInterceptRequest(view, request)
                            }
                        }
                        loadUrl(uiState.currentUrl)
                    }
                },
                update = { view ->
                    if (view.url != uiState.currentUrl && !uiState.isLoading) {
                        view.loadUrl(uiState.currentUrl)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )
        }

        // Floating Link Sniffer Badge
        AnimatedVisibility(
            visible = uiState.sniffedMediaList.isNotEmpty(),
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(AccentBlue)
                    .clickable { viewModel.toggleSnifferSheet(true) }
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Download,
                        contentDescription = "Sniffed Media",
                        tint = PitchBlack,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "⚡ ${uiState.sniffedMediaList.size} Media Found",
                        color = PitchBlack,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }

        // Sniffed Media Inspector Bottom Sheet
        if (uiState.isSnifferSheetOpen) {
            ModalBottomSheet(
                onDismissRequest = { viewModel.toggleSnifferSheet(false) },
                sheetState = bottomSheetState,
                containerColor = CardSurface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "MEDIA SNIFFER RESULTS",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = AccentBlue
                        )
                        Text(
                            text = "${uiState.sniffedMediaList.size} items",
                            fontSize = 11.sp,
                            color = SecondaryText
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth().height(300.dp)
                    ) {
                        items(uiState.sniffedMediaList) { media ->
                            VoidCard {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = media.title,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = PrimaryText,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${media.quality} • ${media.mimeType}",
                                            fontSize = 10.sp,
                                            fontFamily = FontFamily.Monospace,
                                            color = AccentGreen
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(8.dp))

                                    VoidButton(
                                        text = "DOWNLOAD",
                                        onClick = {
                                            viewModel.toggleSnifferSheet(false)
                                            onSendToDownloader(media.url)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
