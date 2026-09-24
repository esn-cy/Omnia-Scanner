package org.esncy.esnscanner.models

import kotlinx.coroutines.flow.StateFlow

interface ScanViewModel<T> {
    val state: StateFlow<T>
    fun onScan(scannedString: String)
}

enum class ScanTypes(
    val regex: Regex,
    val exactMatchRequired: Boolean
) {
    ESNcard(Regex("\\d{7}[A-Z]{3}[A-Z0-9]"), false),
    FreePass(Regex("^[A-F0-9]{32}$"), true),
    GuestPass(Regex("^GUEST[A-F0-9]{27}$"), true);

    companion object {
        fun getType(scannedString: String): Pair<ScanTypes?, String?> {
            for (type in entries.filter { it.exactMatchRequired }) {
                if (type.regex.matches(scannedString)) {
                    return Pair(type, scannedString)
                }
            }

            for (type in entries.filter { !it.exactMatchRequired }) {
                val match = type.regex.find(scannedString)
                if (match != null) {
                    return Pair(type, match.value)
                }
            }

            return Pair(null, null)
        }
    }
}