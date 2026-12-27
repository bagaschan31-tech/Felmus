package com.felmusic.player.presentation.feature.settings

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.felmusic.player.BuildConfig
import com.felmusic.player.core.di.AppContainer
import com.felmusic.player.core.model.AppThemeMode
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

@Immutable
data class SettingsUiState(
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val appVersion: String = BuildConfig.VERSION_NAME,
    val applicationId: String = BuildConfig.APPLICATION_ID
)

class SettingsViewModel(
    private val appContainer: AppContainer
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> = appContainer.themeMode
        .map { mode ->
            SettingsUiState(
                themeMode = mode,
                appVersion = BuildConfig.VERSION_NAME,
                applicationId = BuildConfig.APPLICATION_ID
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = SettingsUiState(themeMode = appContainer.themeMode.value)
        )

    fun selectThemeMode(mode: AppThemeMode) {
        appContainer.setThemeMode(mode)
    }

    companion object {
        fun factory(appContainer: AppContainer): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return SettingsViewModel(appContainer) as T
                }
            }
    }
}
