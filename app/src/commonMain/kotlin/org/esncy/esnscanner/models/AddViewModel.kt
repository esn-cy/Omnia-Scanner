package org.esncy.esnscanner.models

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.esncy.esnscanner.Firebase
import org.esncy.esnscanner.data.APIService
import org.esncy.esnscanner.data.KtorClients
import org.esncy.esnscanner.exceptions.ConfigurationException

typealias AddUIState = ScanUIState<AddResult>

data class AddResult(
    var cardNumber: String,
    var status: String
)

class AddViewModel(
    private val settingsDataFlow: StateFlow<Settings?>,
    private val clients: KtorClients
) : ViewModel(), ScanViewModel<AddResult> {
    private val apiService: APIService
        get() = APIService(
            publicClient = clients.publicClient,
            privateClient = clients.privateClient,
            settingsDataFlow = settingsDataFlow
        )

    private val _state = MutableStateFlow<AddUIState>(ScanUIState.Idle)
    override val state = _state.asStateFlow()

    override fun onScan(scannedString: String) {
        if (_state.value is ScanUIState.Loading) return

        val trace = Firebase.Trace("scan_card_duration")
        trace.start()

        val lastScan =
            if (_state.value is ScanUIState.Success) (_state.value as ScanUIState.Success).lastScan else if (_state.value is ScanUIState.Error) (_state.value as ScanUIState.Error).lastScan else null
        if (lastScan == scannedString) return

        _state.value = ScanUIState.Loading

        val [type, identifier] = ScanTypes.getType(scannedString)
        if (type != ScanTypes.ESNcard || identifier == null) {
            _state.value = ScanUIState.Error("Invalid", scannedString)
            return
        }

        viewModelScope.launch {
            val addResponse = try {
                apiService.addCard(identifier)
            } catch (e: ConfigurationException) {
                _state.value = ScanUIState.Error(e.message, "")
                return@launch
            }
            if (addResponse == null) {
                _state.value = ScanUIState.Error("Unknown Error", scannedString)
                return@launch
            }
            if (addResponse.status == "error") {
                _state.value = ScanUIState.Error(addResponse.message, scannedString)
                return@launch
            }
            _state.value = ScanUIState.Success(
                AddResult(
                    identifier,
                    "Success"
                ), scannedString
            )
            trace.stop()
        }
    }

    override fun reset() {
        _state.value = ScanUIState.Idle
    }
}