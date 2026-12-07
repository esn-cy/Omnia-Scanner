package org.esncy.esnscanner.models

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.esncy.esnscanner.Firebase
import org.esncy.esnscanner.data.APIService
import org.esncy.esnscanner.data.KtorClients
import org.esncy.esnscanner.exceptions.ConfigurationException
import kotlin.time.Clock

sealed interface OnlineUIState {
    data object Idle : OnlineUIState
    data object Loading : OnlineUIState
    data class Success(val result: OnlineResult) : OnlineUIState
}

enum class OnlineStatus(val isAvailable: Boolean) {
    Idle(false),
    Loading(false),
    Online(true),
    Offline(false),
    Disabled(false)
}

data class OnlineResult(
    val timestamp: Long,
    var serviceStatus: String,
    var isLocalOnline: OnlineStatus,
    var isInternationalOnline: OnlineStatus,
    val isDatasetOnline: OnlineStatus
)

class OnlineViewModel(
    private val settingsDataFlow: StateFlow<Settings?>,
    private val clients: KtorClients
) : ViewModel() {
    private val apiService: APIService
        get() = APIService(
            publicClient = clients.publicClient,
            privateClient = clients.privateClient,
            settingsDataFlow = settingsDataFlow
        )

    private val _state = MutableStateFlow<OnlineUIState>(OnlineUIState.Idle)
    val state = _state.asStateFlow()

    private var lastTestedSettings: Settings? = null

    init {
        viewModelScope.launch {
            settingsDataFlow.collectLatest { settings ->
                val isDataChanged = settings != lastTestedSettings

                if (!isDataChanged && isCacheValid()) {
                    return@collectLatest
                }

                lastTestedSettings = settings
                performTest()
            }
        }
    }

    private fun isCacheValid(): Boolean {
        val currentState = _state.value

        if (currentState is OnlineUIState.Success) {
            val successResult = (_state.value as OnlineUIState.Success).result
            val localTime = Clock.System.now().epochSeconds

            val isFresh = localTime - successResult.timestamp < 1800
            val isFull =
                successResult.isLocalOnline.isAvailable &&
                        successResult.isInternationalOnline.isAvailable &&
                        successResult.isDatasetOnline.isAvailable

            return isFresh && isFull
        }
        return false
    }

    fun runTest() {
        if (_state.value is OnlineUIState.Loading) return

        viewModelScope.launch {
            performTest()
        }
    }

    private suspend fun performTest() {
        _state.value = OnlineUIState.Loading

        val trace = Firebase.Trace("online_test_duration")

        trace.start()

        try {
            val results = withContext(Dispatchers.IO) {
                val localDef = async {
                    try {
                        if (apiService.localOnlineTest()) OnlineStatus.Online else OnlineStatus.Offline
                    } catch (_: ConfigurationException) {
                        OnlineStatus.Disabled
                    }
                }
                val interDef = async {
                    if (apiService.internationalOnlineTest()) OnlineStatus.Online else OnlineStatus.Offline
                }
                val dataDef = async {
                    try {
                        if (apiService.datasetOnlineTest()) OnlineStatus.Online else OnlineStatus.Offline
                    } catch (_: ConfigurationException) {
                        OnlineStatus.Disabled
                    }
                }

                Triple(localDef.await(), interDef.await(), dataDef.await())
            }

            val [isLocalOnline, isInternationalOnline, isDatasetOnline] = results

            val serviceStatus =
                when (Triple(
                    isLocalOnline.isAvailable,
                    isInternationalOnline.isAvailable,
                    isDatasetOnline.isAvailable
                )) {
                    Triple(true, true, true) -> "Full Information Available"
                    Triple(true, false, true) -> "Section Information Only"
                    Triple(true, false, false) -> "Website Information Only"
                    Triple(false, false, true) -> "Dataset Information Only"
                    Triple(false, true, false) -> "International Information Only"
                    Triple(true, true, false) -> "Partial Information"
                    Triple(false, true, true) -> "Partial Information"
                    Triple(false, false, false) -> "No Information Available"
                    else -> "Unknown Information Availability"
                }

            _state.value = OnlineUIState.Success(
                OnlineResult(
                    timestamp = Clock.System.now().epochSeconds,
                    serviceStatus = serviceStatus,
                    isLocalOnline = isLocalOnline,
                    isInternationalOnline = isInternationalOnline,
                    isDatasetOnline = isDatasetOnline
                )
            )
            trace.putMetric("was_cancelled", 0)
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) {
                trace.putMetric("was_cancelled", 1)
                throw e
            }
            _state.value = OnlineUIState.Idle
        } finally {
            trace.stop()
        }
    }
}