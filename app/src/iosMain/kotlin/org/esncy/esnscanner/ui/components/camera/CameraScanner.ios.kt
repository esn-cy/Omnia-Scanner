package org.esncy.esnscanner.ui.components.camera

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.UIKitView
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.readValue
import org.esncy.esnscanner.models.CameraScanViewModel
import platform.AVFoundation.AVCaptureDevice
import platform.AVFoundation.AVCaptureTorchModeOff
import platform.AVFoundation.AVCaptureTorchModeOn
import platform.AVFoundation.AVCaptureVideoPreviewLayer
import platform.AVFoundation.AVLayerVideoGravityResizeAspectFill
import platform.AVFoundation.AVMediaTypeVideo
import platform.AVFoundation.hasTorch
import platform.AVFoundation.torchMode
import platform.QuartzCore.CATransaction
import platform.UIKit.UIColor
import platform.UIKit.UIView

@Composable
actual fun CameraScanner(
    cameraScanViewModel: CameraScanViewModel,
    modifier: Modifier
) {
    val cameraView = remember { CameraPreviewView(cameraScanViewModel) }

    val isFlashOn by cameraScanViewModel.isFlashOn.collectAsState()

    UIKitView(
        factory = { cameraView },
        modifier = modifier,
        update = { view ->
            view.toggleFlash(isFlashOn)
        }
    )
}

@OptIn(ExperimentalForeignApi::class)
private class CameraPreviewView(
    cameraScanViewModel: CameraScanViewModel,
) : UIView(frame = platform.CoreGraphics.CGRectZero.readValue()) {
    private var previewLayer: AVCaptureVideoPreviewLayer

    init {
        backgroundColor = UIColor.blackColor

        cameraScanViewModel.setupCamera()

        previewLayer = AVCaptureVideoPreviewLayer(session = cameraScanViewModel.captureSession)
        previewLayer.videoGravity = AVLayerVideoGravityResizeAspectFill
        layer.addSublayer(previewLayer)
    }

    override fun layoutSubviews() {
        super.layoutSubviews()
        CATransaction.begin()
        CATransaction.setDisableActions(true)
        previewLayer.frame = bounds
        CATransaction.commit()
    }

    fun toggleFlash(on: Boolean) {
        val device = AVCaptureDevice.defaultDeviceWithMediaType(AVMediaTypeVideo) ?: return
        if (device.hasTorch) {
            try {
                device.lockForConfiguration(null)
                device.torchMode = if (on) AVCaptureTorchModeOn else AVCaptureTorchModeOff
                device.unlockForConfiguration()
            } catch (_: Exception) {
            }
        }
    }
}