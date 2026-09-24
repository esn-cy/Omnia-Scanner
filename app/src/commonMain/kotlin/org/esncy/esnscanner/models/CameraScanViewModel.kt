package org.esncy.esnscanner.models

import androidx.compose.runtime.Composable
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.StateFlow

@Composable
expect fun CameraPermissionHandler(
    onPermissionGranted: @Composable () -> Unit,
    onPermissionDenied: @Composable () -> Unit
)

expect class CameraScanViewModel(
    onBarcodesScanned: (List<String>) -> Unit,
) : ViewModel {
    val isPermissionGranted: StateFlow<Boolean>
    val hasFlashUnit: StateFlow<Boolean>
    val isFlashOn: StateFlow<Boolean>
    fun setupCamera(
        cameraProvider: Any? = null,
        lifecycleOwner: LifecycleOwner? = null,
        surfaceProvider: Any? = null
    )

    fun onPermissionResult(granted: Boolean)
    fun toggleFlash()
    fun analyzeBarcode(image: Any)
}