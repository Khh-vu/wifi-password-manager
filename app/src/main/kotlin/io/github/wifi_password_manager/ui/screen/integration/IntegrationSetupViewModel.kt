package io.github.wifi_password_manager.ui.screen.integration

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.wifi_password_manager.domain.repository.SettingRepository
import io.github.wifi_password_manager.utils.Token
import kotlinx.coroutines.launch

class IntegrationSetupViewModel(private val settingRepository: SettingRepository) : ViewModel() {
    sealed interface Action {
        data object RegenerateToken : Action
    }

    init {
        viewModelScope.launch {
            settingRepository.updateSettings {
                it.copy(receiverToken = it.receiverToken.ifEmpty { Token.generateToken() })
            }
        }
    }

    fun onAction(action: Action) {
        when (action) {
            Action.RegenerateToken ->
                viewModelScope.launch {
                    settingRepository.updateSettings {
                        it.copy(receiverToken = Token.generateToken())
                    }
                }
        }
    }
}
