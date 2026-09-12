package org.esncy.esnscanner

import androidx.compose.runtime.remember
import androidx.compose.ui.window.ComposeUIViewController
import org.esncy.esnscanner.models.SettingsViewModel
import org.esncy.esnscanner.models.TokenViewModel
import org.esncy.esnscanner.models.UpdateViewModel

@Suppress("unused")
fun MainViewController() = ComposeUIViewController {
    val updateViewModel = remember { UpdateViewModel() }
    val settingsViewModel = remember { SettingsViewModel() }
    val tokenViewModel = remember { TokenViewModel(settingsViewModel) }

    App(updateViewModel, settingsViewModel, tokenViewModel, null)
}