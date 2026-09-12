package org.esncy.esnscanner.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.esncy.esnscanner.models.SettingsUIState
import org.esncy.esnscanner.models.SettingsViewModel
import org.esncy.esnscanner.models.TokenViewModel
import org.esncy.esnscanner.ui.components.AuthLauncher
import org.esncy.esnscanner.ui.components.settings.AccountControls
import org.esncy.esnscanner.ui.components.settings.GeneralSettingsFields

@Composable
fun SettingsScreen(
    settingsViewModel: SettingsViewModel,
    tokenViewModel: TokenViewModel,
    authLauncher: AuthLauncher
) {
    val uiState by settingsViewModel.state.collectAsState()

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        GeneralSettingsFields(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            onSave = { localSectionName,
                       localSectionCode,
                       localSectionDomain,
                       spreadsheetID ->

                settingsViewModel.updateSettings(
                    localSectionName,
                    localSectionCode,
                    localSectionDomain,
                    spreadsheetID
                )
            },
            viewModel = settingsViewModel,
        )
        Spacer(Modifier.weight(1f))
        if (uiState is SettingsUIState.Success && !(uiState as SettingsUIState.Success).result.localSectionDomain.isNullOrEmpty()) {
            AccountControls(
                modifier = Modifier,
                viewModel = tokenViewModel,
                authLauncher = authLauncher
            )
        }
    }
}