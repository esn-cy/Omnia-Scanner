package org.esncy.esnscanner.ui.components.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.esncy.esnscanner.models.OnlineStatus
import org.esncy.esnscanner.models.OnlineUIState
import org.esncy.esnscanner.models.OnlineViewModel
import org.esncy.esnscanner.ui.theme.statusColorScheme

@Composable
fun OnlineIndicator(
    modifier: Modifier = Modifier,
    viewModel: OnlineViewModel
) {
    val uiState by viewModel.state.collectAsState()

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        when (uiState) {
            is OnlineUIState.Loading -> {
                StatusRow(label = "Local Status", status = OnlineStatus.Loading)
                StatusRow(label = "International Status", status = OnlineStatus.Loading)
                StatusRow(label = "Dataset Status", status = OnlineStatus.Loading)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(color = MaterialTheme.colorScheme.surfaceContainerHigh)
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = "LOADING...",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }

            is OnlineUIState.Success -> {
                val serviceStatus = (uiState as OnlineUIState.Success).result.serviceStatus
                val isLocalOnline = (uiState as OnlineUIState.Success).result.isLocalOnline
                val isInternationalOnline =
                    (uiState as OnlineUIState.Success).result.isInternationalOnline
                val isDatasetOnline =
                    (uiState as OnlineUIState.Success).result.isDatasetOnline

                StatusRow(
                    label = "Local Status",
                    status = isLocalOnline
                )
                StatusRow(
                    label = "International Status",
                    status = isInternationalOnline
                )
                StatusRow(
                    label = "Dataset Status",
                    status = isDatasetOnline
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            color =
                                if (serviceStatus == "Full Information Available")
                                    MaterialTheme.colorScheme.surfaceContainerHigh
                                else if (serviceStatus.endsWith("Only"))
                                    MaterialTheme.statusColorScheme.warningContainer
                                else MaterialTheme.colorScheme.errorContainer
                        )
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = serviceStatus,
                        color =
                            if (serviceStatus == "Full Information Available")
                                MaterialTheme.colorScheme.onSurface
                            else if (serviceStatus.endsWith("Only"))
                                MaterialTheme.statusColorScheme.onSuccessContainer
                            else MaterialTheme.colorScheme.onErrorContainer,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                if (serviceStatus != "Full Information Available") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(color = MaterialTheme.colorScheme.error)
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                            .clickable {
                                viewModel.runTest()
                            }
                    ) {
                        Text(
                            text = "Rerun Test",
                            color = MaterialTheme.colorScheme.onError,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                }
            }

            is OnlineUIState.Idle -> {
                StatusRow(label = "Local Status", status = OnlineStatus.Idle)
                StatusRow(label = "International Status", status = OnlineStatus.Idle)
                StatusRow(label = "Dataset Status", status = OnlineStatus.Idle)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(color = MaterialTheme.colorScheme.surfaceContainerHigh)
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = "LOADING...",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }
        }
    }
}

@Composable
fun StatusRow(label: String, status: OnlineStatus) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (status != OnlineStatus.Offline) MaterialTheme.colorScheme.surfaceContainerHigh else MaterialTheme.colorScheme.errorContainer)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 14.sp
        )
        Spacer(Modifier.weight(1f))
        StatusText(status = status)
    }
}

@Composable
fun StatusText(status: OnlineStatus) {
    val textColor = when (status) {
        OnlineStatus.Online -> MaterialTheme.statusColorScheme.success
        OnlineStatus.Offline, OnlineStatus.Disabled -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.onSurface
    }
    Text(
        text = status.name,
        color = textColor,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp
    )
}