package org.esncy.esnscanner.ui.components.checkin

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.annotation.ExperimentalCoilApi
import coil3.compose.rememberAsyncImagePainter
import coil3.network.ktor3.KtorNetworkFetcherFactory
import coil3.request.crossfade
import org.esncy.esnscanner.data.KtorClients
import org.esncy.esnscanner.getPlatformContext
import org.esncy.esnscanner.models.CheckInUIState
import org.esncy.esnscanner.models.GuestCheckInResult
import org.esncy.esnscanner.models.PassCheckInResult
import org.esncy.esnscanner.models.ScanUIState
import org.esncy.esnscanner.ui.theme.ESNCyan
import org.esncy.esnscanner.ui.theme.ESNDarkBlue
import org.esncy.esnscanner.ui.theme.statusColorScheme

@OptIn(ExperimentalCoilApi::class)
@Composable
fun CheckInTopBox(
    uiState: CheckInUIState,
    modifier: Modifier,
    clients: KtorClients
) {
    val imageLoader = ImageLoader.Builder(getPlatformContext() as PlatformContext)
        .components { add(KtorNetworkFetcherFactory(clients.privateClient)) }
        .crossfade(true)
        .build()

    SingletonImageLoader.setSafe {
        imageLoader
    }

    Box(
        modifier = modifier
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(16.dp)
    ) {
        if (uiState is ScanUIState.Success) {
            Row(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight(0.5f)
                        .align(Alignment.CenterVertically)
                        .aspectRatio(2f / 3f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                )
                {
                    Image(
                        painter = rememberAsyncImagePainter(uiState.result.profileImageURL),
                        contentDescription = "Cardholder Picture",
                        contentScale = ContentScale.Crop
                    )
                    if (uiState.result.profileImageURL == "UNKNOWN" || uiState.result.profileImageURL == "Valid" || uiState.result.profileImageURL == "Invalid") {
                        Text(
                            text = when (uiState.result.profileImageURL) {
                                "UNKNOWN" -> "?"
                                "Valid" -> "\u2713"
                                "Invalid" -> "\u2715"
                                else -> ""
                            },
                            color = when (uiState.result.profileImageURL) {
                                "UNKNOWN" -> MaterialTheme.statusColorScheme.warning
                                "Valid" -> MaterialTheme.statusColorScheme.success
                                "Invalid" -> MaterialTheme.colorScheme.error
                                else -> Color.Transparent
                            },
                            fontWeight = FontWeight.Bold,
                            fontSize = 64.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                when (uiState.result) {
                    is PassCheckInResult -> {
                        Column(
                            modifier = Modifier.fillMaxHeight(),
                            verticalArrangement = Arrangement.SpaceEvenly
                        ) {
                            InfoRow("Name:", uiState.result.fullName)
                            InfoRow("Country:", uiState.result.nationality)
                            InfoRow("Status:", uiState.result.cardStatus)
                            InfoRow("Section:", uiState.result.issuingSection)
                            InfoRow("Expires:", uiState.result.expirationDate)
                            InfoRow("Last Scan:", uiState.result.lastScanDate)
                        }
                    }

                    is GuestCheckInResult -> {
                        Column(
                            modifier = Modifier.fillMaxHeight(),
                            verticalArrangement = Arrangement.SpaceEvenly
                        ) {
                            InfoRow("Name:", uiState.result.fullName)
                            InfoRow("Referrer Name:", uiState.result.refererFullName)
                            InfoRow("Referrer Status:", uiState.result.refererMobilityStatus)
                            InfoRow("Date Redeemed:", uiState.result.dateRedeemed)
                        }
                    }
                }
            }
        }
        if (uiState is ScanUIState.Loading) {
            CircularProgressIndicator(
                modifier = Modifier
                    .fillMaxSize(0.25f)
                    .align(Alignment.Center),
                color = ESNCyan,
                trackColor = ESNDarkBlue,
                strokeWidth = 6.dp
            )
        }
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    val textColor =
        if (
            value.contains("UNKNOWN") ||
            value == "NOT REGISTERED" ||
            value.contains("INCONSISTENT")
        )
            MaterialTheme.statusColorScheme.warning
        else if (value == "EXPIRED" ||
            value.contains("REDEEMED")
        )
            MaterialTheme.colorScheme.error
        else
            MaterialTheme.colorScheme.onSurface
    Column {
        Text(text = label, color = MaterialTheme.colorScheme.onSurface, fontSize = 12.sp)
        Text(text = value, color = textColor, fontWeight = FontWeight.Bold, fontSize = 16.sp)
    }
}