package org.esncy.esnscanner

import kotlinx.cinterop.ExperimentalForeignApi
import swiftPMImport.org.esncy.esnscanner.app.FIRPerformance
import swiftPMImport.org.esncy.esnscanner.app.FIRTrace

@OptIn(ExperimentalForeignApi::class)
actual class Firebase {
    actual class Trace actual constructor(name: String) {
        actual var trace: Any = FIRPerformance.startTraceWithName(name)!!

        actual fun start() {
            (trace as FIRTrace).start()
        }

        actual fun stop() {
            (trace as FIRTrace).stop()
        }

        actual fun putMetric(name: String, value: Long) {
            (trace as FIRTrace).setIntValue(value, name)
        }
    }
}