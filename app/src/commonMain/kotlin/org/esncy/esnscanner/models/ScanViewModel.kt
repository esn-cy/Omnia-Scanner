package org.esncy.esnscanner.models

import kotlinx.coroutines.flow.StateFlow

sealed interface ScanUIState<out T> {
    data object Idle : ScanUIState<Nothing>
    data object Loading : ScanUIState<Nothing>
    data class AwaitingConfirmation(
        val identifier: String,
        val title: String,
        val body: String,
        val lastScan: String
    ) : ScanUIState<Nothing>

    data class Success<out T>(val result: T, val lastScan: String) : ScanUIState<T>
    data class Error(val message: String, val lastScan: String) : ScanUIState<Nothing>
}

interface ScanViewModel<T> {
    val state: StateFlow<ScanUIState<T>>
    fun onScan(scannedString: String)
    fun reset()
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
            for (type in entries) {
                if (type.exactMatchRequired && type.regex.matches(scannedString)) {
                    return Pair(type, scannedString)
                }
            }

            for (type in entries) {
                if (!type.exactMatchRequired) {
                    val match = type.regex.find(scannedString)
                    if (match != null) {
                        return Pair(type, match.value)
                    }
                }
            }

            return Pair(null, null)
        }
    }
}