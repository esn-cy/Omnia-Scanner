package org.esncy.esnscanner.models

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.esncy.esnscanner.data.APIService
import org.esncy.esnscanner.data.KtorClients
import org.esncy.esnscanner.exceptions.ConfigurationException

typealias StatusUIState = ScanUIState<StatusResult>

data class StatusResult(
    var cardNumber: String,
    var status: String
)

enum class Statuses {
    Paid,
    Issued,
    Delivered,
    Blacklisted
}

class StatusViewModel(
    private val settingsDataFlow: StateFlow<Settings?>,
    val status: Statuses,
    private val clients: KtorClients
) : ViewModel(), ScanViewModel<StatusResult> {
    private val apiService: APIService
        get() = APIService(
            publicClient = clients.publicClient,
            privateClient = clients.privateClient,
            settingsDataFlow = settingsDataFlow
        )

    private val _state = MutableStateFlow<StatusUIState>(ScanUIState.Idle)
    override val state = _state.asStateFlow()

    override fun onScan(scannedString: String) {
        if (_state.value is ScanUIState.Loading) return

        val lastScan =
            if (_state.value is ScanUIState.Success) (_state.value as ScanUIState.Success).lastScan else if (_state.value is ScanUIState.Error) (_state.value as ScanUIState.Error).lastScan else null
        if (lastScan == scannedString) return

        _state.value = ScanUIState.Loading

        val (type, identifier) = ScanTypes.getType(scannedString)
        when (type) {
            ScanTypes.ESNcard, ScanTypes.FreePass -> {
                if (identifier == null) {
                    _state.value = ScanUIState.Error("Invalid", scannedString)
                    return
                }
            }

            else -> {
                _state.value = ScanUIState.Error("Invalid", scannedString)
                return
            }
        }

        when (status) {
            Statuses.Paid -> {
                _state.value = ScanUIState.AwaitingConfirmation(
                    identifier = identifier,
                    title = "ESNcard Assignment Warning",
                    body = "You are about to assign an ESNcard to a person that hasn't paid online.",
                    lastScan = scannedString
                )
            }

            Statuses.Blacklisted -> {
                _state.value = ScanUIState.AwaitingConfirmation(
                    identifier = identifier,
                    title = "Blacklist Warning",
                    body = "You are about to blacklist a pass.",
                    lastScan = scannedString
                )
            }

            else -> {
                updateStatus(identifier, scannedString)
            }
        }

    }

    fun updateStatus(identifier: String, lastScan: String) {
        viewModelScope.launch {
            val statusResponse = try {
                apiService.updateStatus(identifier, status.name)
            } catch (e: ConfigurationException) {
                _state.value = ScanUIState.Error(e.message, "")
                return@launch
            }
            if (statusResponse == null) {
                _state.value = ScanUIState.Error("Unknown Error", lastScan)
                return@launch
            }
            if (statusResponse.status == "error") {
                _state.value = ScanUIState.Error(statusResponse.message, lastScan)
                return@launch
            }
            _state.value = ScanUIState.Success(
                StatusResult(
                    identifier,
                    "Success"
                ), lastScan
            )
        }
    }

    override fun reset() {
        _state.value = ScanUIState.Idle
    }
}