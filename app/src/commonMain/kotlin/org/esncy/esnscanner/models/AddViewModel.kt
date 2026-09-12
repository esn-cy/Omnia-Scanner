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
import org.esncy.esnscanner.ui.screens.CameraViewModel

sealed interface AddUIState {
    data object Idle : AddUIState
    data object Loading : AddUIState
    data class Success(val result: AddResult, val lastScan: String) : AddUIState
    data class Error(val message: String, val lastScan: String) : AddUIState
}

data class AddResult(
    var cardNumber: String,
    var status: String
)

class AddViewModel(
    private val settingsDataFlow: StateFlow<Settings?>,
    private val clients: KtorClients
) : ViewModel(), CameraViewModel<AddUIState> {
    private val apiService: APIService
        get() = APIService(
            publicClient = clients.publicClient,
            privateClient = clients.privateClient,
            settingsDataFlow = settingsDataFlow
        )

    private val _state = MutableStateFlow<AddUIState>(AddUIState.Idle)
    override val state = _state.asStateFlow()

    override fun onScan(scannedString: String) {
        if (_state.value is AddUIState.Loading) return

        val trace = Firebase.Trace("scan_card_duration")
        trace.start()

        val lastScan =
            if (_state.value is AddUIState.Success) (_state.value as AddUIState.Success).lastScan else if (_state.value is AddUIState.Error) (_state.value as AddUIState.Error).lastScan else null
        if (lastScan == scannedString) return

        _state.value = AddUIState.Loading

        val (type, identifier) = ScanTypes.getType(scannedString)
        if (type != ScanTypes.ESNcard || identifier == null) {
            _state.value = AddUIState.Error("Invalid", scannedString)
            return
        }

        viewModelScope.launch {
            val addResponse = try {
                apiService.addCard(identifier)
            } catch (e: ConfigurationException) {
                _state.value = AddUIState.Error(e.message, "")
                return@launch
            }
            if (addResponse == null) {
                _state.value = AddUIState.Error("Unknown Error", scannedString)
                return@launch
            }
            if (addResponse.status == "error") {
                _state.value = AddUIState.Error(addResponse.message, scannedString)
                return@launch
            }
            _state.value = AddUIState.Success(
                AddResult(
                    identifier,
                    "Success"
                ), scannedString
            )
            trace.stop()
        }
    }
}