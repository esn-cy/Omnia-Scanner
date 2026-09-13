package org.esncy.esnscanner

import cnames.structs.opaqueCMSampleBuffer
import kotlinx.cinterop.CPointer
import kotlinx.cinterop.ExperimentalForeignApi
import platform.UIKit.UIImageOrientation
import swiftPMImport.org.esncy.esnscanner.app.MLKBarcode
import swiftPMImport.org.esncy.esnscanner.app.MLKBarcodeFormatAztec
import swiftPMImport.org.esncy.esnscanner.app.MLKBarcodeFormatCode128
import swiftPMImport.org.esncy.esnscanner.app.MLKBarcodeFormatQRCode
import swiftPMImport.org.esncy.esnscanner.app.MLKBarcodeScanner
import swiftPMImport.org.esncy.esnscanner.app.MLKBarcodeScannerOptions
import swiftPMImport.org.esncy.esnscanner.app.MLKCompatibleImageProtocol
import swiftPMImport.org.esncy.esnscanner.app.MLKVisionImage
import kotlin.native.runtime.GC
import kotlin.native.runtime.NativeRuntimeApi

actual class BarcodeScanner actual constructor(private val onBarcodesScanned: (List<String>) -> Unit) {
    @OptIn(ExperimentalForeignApi::class)
    private val options = MLKBarcodeScannerOptions(
        formats = MLKBarcodeFormatCode128 or MLKBarcodeFormatQRCode or MLKBarcodeFormatAztec
    )

    @OptIn(ExperimentalForeignApi::class)
    private val scanner = MLKBarcodeScanner.barcodeScannerWithOptions(options)

    @OptIn(ExperimentalForeignApi::class, NativeRuntimeApi::class)
    actual fun analyze(image: Any) {
        val visionImage = MLKVisionImage(image as CPointer<opaqueCMSampleBuffer>?)
        visionImage.orientation = UIImageOrientation.UIImageOrientationRight

        scanner.processImage(visionImage as MLKCompatibleImageProtocol) { barcodes, error ->
            if (error != null) {
                println("Error scanning: ${error.localizedDescription}")
                return@processImage
            }

            if (!barcodes.isNullOrEmpty()) {
                val results = barcodes.mapNotNull {
                    (it as? MLKBarcode)?.rawValue
                }

                if (results.isNotEmpty()) {
                    onBarcodesScanned(results)
                }
            }
            GC.collect()
        }
    }
}