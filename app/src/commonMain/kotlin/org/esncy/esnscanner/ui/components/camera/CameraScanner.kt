package org.esncy.esnscanner.ui.components.camera

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.esncy.esnscanner.models.CameraScanViewModel

@Composable
expect fun CameraScanner(
    cameraScanViewModel: CameraScanViewModel,
    modifier: Modifier = Modifier
)