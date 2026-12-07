package io.github.wifi_password_manager.ui.screen.integration

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.plus
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewWrapper
import androidx.compose.ui.unit.dp
import io.github.wifi_password_manager.BuildConfig
import io.github.wifi_password_manager.R
import io.github.wifi_password_manager.navigation.LocalBackButtonVisibility
import io.github.wifi_password_manager.navigation.LocalNavBackStack
import io.github.wifi_password_manager.navigation.Route
import io.github.wifi_password_manager.receivers.ExportWifiReceiver
import io.github.wifi_password_manager.ui.icons.Close
import io.github.wifi_password_manager.ui.screen.integration.components.SetupInfoField
import io.github.wifi_password_manager.ui.shared.BackButton
import io.github.wifi_password_manager.ui.shared.TooltipIconButton
import io.github.wifi_password_manager.ui.theme.ThemeWrapper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExportWifiSetupView() {
    val navBackStack = LocalNavBackStack.current
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                navigationIcon = {
                    if (LocalBackButtonVisibility.current) {
                        BackButton(
                            onClick = { navBackStack.removeAll { it is Route.SettingDetail } },
                        )
                    }
                },
                title = { Text(text = stringResource(R.string.export_wifi_setup_title)) },
                actions = {
                    if (!LocalBackButtonVisibility.current) {
                        TooltipIconButton(
                            onClick = { navBackStack.removeAll { it is Route.SettingDetail } },
                            imageVector = Close,
                            tooltip = stringResource(R.string.close),
                            positioning = TooltipAnchorPosition.Below,
                        )
                    }
                },
                scrollBehavior = scrollBehavior,
            )
        },
    ) { innerPadding ->
        LazyColumn(
            contentPadding = innerPadding + PaddingValues(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Action
            item {
                SetupInfoField(
                    label = "Action",
                    state = rememberTextFieldState(ExportWifiReceiver.ACTION_EXPORT_WIFI),
                )
            }

            // Extras
            item {
                SetupInfoField(
                    label = "Extra",
                    state = rememberTextFieldState(ExportWifiReceiver.EXTRA_FORMAT),
                    hint = stringResource(R.string.export_wifi_extra_format_hint),
                )
            }
            item {
                SetupInfoField(
                    label = "Extra",
                    state = rememberTextFieldState(ExportWifiReceiver.EXTRA_PASSWORD),
                    hint = stringResource(R.string.export_wifi_extra_password_hint),
                )
            }
            item {
                SetupInfoField(
                    label = "Extra",
                    state = rememberTextFieldState(ExportWifiReceiver.EXTRA_FILE_NAME),
                    hint = stringResource(R.string.export_wifi_extra_filename_hint),
                )
            }

            // Package
            item {
                SetupInfoField(
                    label = "Package",
                    state = rememberTextFieldState(BuildConfig.APPLICATION_ID),
                )
            }

            // Class
            item {
                SetupInfoField(
                    label = "Class",
                    state = rememberTextFieldState(ExportWifiReceiver::class.java.name),
                )
            }
        }
    }
}

@PreviewLightDark
@Composable
@PreviewWrapper(ThemeWrapper::class)
private fun ExportWifiSetupViewPreview() {
    ExportWifiSetupView()
}
