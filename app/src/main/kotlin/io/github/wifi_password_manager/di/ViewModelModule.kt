package io.github.wifi_password_manager.di

import io.github.wifi_password_manager.MainViewModel
import io.github.wifi_password_manager.domain.model.WifiNetwork
import io.github.wifi_password_manager.domain.repository.FileRepository
import io.github.wifi_password_manager.domain.repository.SettingRepository
import io.github.wifi_password_manager.domain.repository.WifiRepository
import io.github.wifi_password_manager.manager.PrivilegedManager
import io.github.wifi_password_manager.ui.screen.integration.IntegrationSetupViewModel
import io.github.wifi_password_manager.ui.screen.locktimeout.LockTimeoutViewModel
import io.github.wifi_password_manager.ui.screen.methodinspector.MethodInspectorViewModel
import io.github.wifi_password_manager.ui.screen.network.add.AddNetworkViewModel
import io.github.wifi_password_manager.ui.screen.network.detail.NetworkDetailViewModel
import io.github.wifi_password_manager.ui.screen.network.list.NetworkListViewModel
import io.github.wifi_password_manager.ui.screen.setting.SettingViewModel
import kotlin.reflect.KClass
import kotlinx.coroutines.CoroutineScope
import kotlinx.serialization.json.Json
import org.koin.core.annotation.Configuration
import org.koin.core.annotation.InjectedParam
import org.koin.core.annotation.KoinViewModel
import org.koin.core.annotation.Module

@Module
@Configuration
class ViewModelModule {
    @KoinViewModel
    fun mainViewModel(
        settingRepository: SettingRepository,
        privilegedManager: PrivilegedManager,
        @InjectedParam isBiometricSupported: Boolean,
    ) = MainViewModel(settingRepository, privilegedManager, isBiometricSupported)

    @KoinViewModel
    fun networkListViewModel(
        wifiRepository: WifiRepository,
        fileRepository: FileRepository,
        privilegedManager: PrivilegedManager,
    ) = NetworkListViewModel(wifiRepository, fileRepository, privilegedManager)

    @KoinViewModel
    fun addNetworkViewModel(wifiRepository: WifiRepository, privilegedManager: PrivilegedManager) =
        AddNetworkViewModel(wifiRepository, privilegedManager)

    @KoinViewModel
    fun networkDetailViewModel(
        wifiRepository: WifiRepository,
        privilegedManager: PrivilegedManager,
        applicationScope: CoroutineScope,
        @InjectedParam network: WifiNetwork,
    ) = NetworkDetailViewModel(wifiRepository, privilegedManager, applicationScope, network)

    @KoinViewModel
    fun settingViewModel(
        settingRepository: SettingRepository,
        privilegedManager: PrivilegedManager,
    ) = SettingViewModel(settingRepository, privilegedManager)

    @KoinViewModel
    fun integrationSetupViewModel(settingRepository: SettingRepository) =
        IntegrationSetupViewModel(settingRepository)

    @KoinViewModel
    fun lockTimeoutViewModel(settingRepository: SettingRepository) =
        LockTimeoutViewModel(settingRepository)

    @KoinViewModel
    fun <T : Any> methodInspectorViewModel(@InjectedParam forClass: KClass<T>, json: Json) =
        MethodInspectorViewModel(forClass, json)
}
