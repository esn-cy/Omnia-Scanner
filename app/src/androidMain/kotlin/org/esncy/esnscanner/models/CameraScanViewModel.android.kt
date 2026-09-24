package org.esncy.esnscanner.models

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraControl
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ViewModel
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.Executors


actual class CameraScanViewModel actual constructor(
    private val onBarcodesScanned: (List<String>) -> Unit
) : ViewModel() {
    private val _isPermissionGranted = MutableStateFlow(false)
    actual val isPermissionGranted = _isPermissionGranted.asStateFlow()

    private val _hasFlashUnit = MutableStateFlow(false)
    actual val hasFlashUnit: StateFlow<Boolean> = _hasFlashUnit.asStateFlow()

    private val _isFlashOn = MutableStateFlow(false)
    actual val isFlashOn: StateFlow<Boolean> = _isFlashOn.asStateFlow()

    private var cameraControl: CameraControl? = null

    private val barcodeScannerOptions = BarcodeScannerOptions.Builder()
        .setBarcodeFormats(Barcode.FORMAT_CODE_128, Barcode.FORMAT_QR_CODE, Barcode.FORMAT_AZTEC)
        .build()
    private val barcodeScanner = BarcodeScanning.getClient(barcodeScannerOptions)

    private val barcodeExecutor = Executors.newSingleThreadExecutor()

    actual fun setupCamera(
        cameraProvider: Any?,
        lifecycleOwner: LifecycleOwner?,
        surfaceProvider: Any?
    ) {
        val preview = Preview.Builder().build().also {
            it.surfaceProvider = (surfaceProvider as Preview.SurfaceProvider)
        }
        val cameraSelector = CameraSelector.Builder()
            .requireLensFacing(CameraSelector.LENS_FACING_BACK)
            .build()
        val imageAnalysis = ImageAnalysis.Builder()
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
            .build()
            .apply {
                setAnalyzer(barcodeExecutor) { imageProxy ->
                    analyzeBarcode(imageProxy)
                }
            }
        try {
            (cameraProvider as ProcessCameraProvider).unbindAll()
            val camera = cameraProvider.bindToLifecycle(
                lifecycleOwner!!,
                cameraSelector,
                preview,
                imageAnalysis
            )

            this.cameraControl = camera.cameraControl
            _isFlashOn.value = camera.cameraInfo.torchState.value == 1
            _hasFlashUnit.value = camera.cameraInfo.hasFlashUnit()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    actual fun onPermissionResult(granted: Boolean) {
        _isPermissionGranted.value = granted
    }

    actual fun toggleFlash() {
        val newState = _isFlashOn.value.not()
        _isFlashOn.value = newState
        cameraControl?.enableTorch(newState)
    }

    private var isScanning = false

    @androidx.annotation.OptIn(ExperimentalGetImage::class)
    actual fun analyzeBarcode(image: Any) {
        val imageProxy = image as ImageProxy

        if (isScanning) {
            imageProxy.close()
            return
        }

        val mediaImage = imageProxy.image
        if (mediaImage != null) {
            isScanning = true

            val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)

            barcodeScanner.process(image)
                .addOnSuccessListener(barcodeExecutor) { barcodes ->
                    val strings = barcodes.mapNotNull { it.rawValue }
                    if (barcodes.isNotEmpty()) {
                        onBarcodesScanned(strings)
                    }
                }
                .addOnFailureListener(barcodeExecutor) {
                    it.printStackTrace()
                }
                .addOnCompleteListener(barcodeExecutor) {
                    imageProxy.close()
                    isScanning = false
                }
        } else {
            imageProxy.close()
        }
    }
}

@Composable
actual fun CameraPermissionHandler(
    onPermissionGranted: @Composable (() -> Unit),
    onPermissionDenied: @Composable (() -> Unit)
) {
    val context = LocalContext.current
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted ->
            hasCameraPermission = granted
        }
    )

    if (hasCameraPermission) {
        onPermissionGranted()
    } else {
        LaunchedEffect(Unit) {
            launcher.launch(Manifest.permission.CAMERA)
        }
        onPermissionDenied()
    }
}