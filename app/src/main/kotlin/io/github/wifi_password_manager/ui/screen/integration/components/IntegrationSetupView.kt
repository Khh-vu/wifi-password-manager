package io.github.wifi_password_manager.ui.screen.integration.components

import android.content.BroadcastReceiver
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.plus
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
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
import io.github.wifi_password_manager.receivers.EXTRA_AUTH
import io.github.wifi_password_manager.receivers.ExportWifiReceiver
import io.github.wifi_password_manager.ui.UiConfig
import io.github.wifi_password_manager.ui.icons.Close
import io.github.wifi_password_manager.ui.icons.IntegrationInstructions
import io.github.wifi_password_manager.ui.icons.Lock
import io.github.wifi_password_manager.ui.icons.Refresh
import io.github.wifi_password_manager.ui.icons.Tune
import io.github.wifi_password_manager.ui.shared.BackButton
import io.github.wifi_password_manager.ui.shared.ExpansionItem
import io.github.wifi_password_manager.ui.shared.GroupedSection
import io.github.wifi_password_manager.ui.shared.GroupedSectionItemDivider
import io.github.wifi_password_manager.ui.shared.TooltipIconButton
import io.github.wifi_password_manager.ui.theme.ThemeWrapper
import io.github.wifi_password_manager.utils.Token
import kotlin.reflect.KClass

data class SetupExtra(val key: String, val description: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IntegrationSetupView(
    action: String,
    receiverClass: KClass<out BroadcastReceiver>,
    token: String?,
    onRegenerateToken: () -> Unit,
    extras: List<SetupExtra> = emptyList(),
) {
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
                title = { Text(text = stringResource(R.string.integration_setup_title)) },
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
            contentPadding = innerPadding + PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (token != null) {
                item {
                    GroupedSection(
                        imageVector = Lock,
                        title = stringResource(R.string.integration_token_section),
                    ) {
                        SetupInfoItem(label = "Extra: $EXTRA_AUTH", value = token)
                        GroupedSectionItemDivider()
                        ListItem(
                            onClick = onRegenerateToken,
                            leadingContent = {
                                Icon(imageVector = Refresh, contentDescription = null)
                            },
                            shapes = UiConfig.listItemShapes(),
                            colors = UiConfig.listItemColors(),
                        ) {
                            Text(text = stringResource(R.string.integration_regenerate_token))
                        }
                    }
                }
            }

            item {
                GroupedSection(
                    imageVector = IntegrationInstructions,
                    title = stringResource(R.string.integration_intent_section),
                ) {
                    SetupInfoItem(label = "Action", value = action)
                    GroupedSectionItemDivider()
                    SetupInfoItem(label = "Package", value = BuildConfig.APPLICATION_ID)
                    GroupedSectionItemDivider()
                    SetupInfoItem(label = "Class", value = receiverClass.java.name)
                    GroupedSectionItemDivider()
                    ListItem(
                        trailingContent = { Text(text = "Broadcast") },
                        shapes = UiConfig.listItemShapes(),
                        colors = UiConfig.listItemColors(),
                    ) {
                        Text(text = "Intent type")
                    }
                }
            }

            if (extras.isNotEmpty()) {
                item {
                    GroupedSection(
                        imageVector = Tune,
                        title = stringResource(R.string.integration_optional_extras_section),
                    ) {
                        extras.forEachIndexed { index, extra ->
                            if (index > 0) GroupedSectionItemDivider()
                            SetupInfoItem(value = extra.key, description = extra.description)
                        }
                    }
                }
            }

            item {
                Card {
                    ExpansionItem(
                        content = { Text(text = stringResource(R.string.integration_adb_command)) },
                    ) {
                        SetupInfoItem(
                            value =
                                buildString {
                                    append("adb shell am broadcast")
                                    append(" -a $action")
                                    append(
                                        " -n ${BuildConfig.APPLICATION_ID}/${receiverClass.java.name}",
                                    )
                                    token?.let { append(" --es $EXTRA_AUTH $it") }
                                },
                        )
                    }
                }
            }
        }
    }
}

@PreviewLightDark
@Composable
@PreviewWrapper(ThemeWrapper::class)
private fun IntegrationSetupViewPreview() {
    IntegrationSetupView(
        action = ExportWifiReceiver.ACTION_EXPORT_WIFI,
        receiverClass = ExportWifiReceiver::class,
        token = Token.generateToken(),
        onRegenerateToken = {},
        extras =
            listOf(
                SetupExtra(key = ExportWifiReceiver.EXTRA_FORMAT, description = "Export format"),
                SetupExtra(key = ExportWifiReceiver.EXTRA_PASSWORD, description = "Password"),
            ),
    )
}

@PreviewLightDark
@Composable
@PreviewWrapper(ThemeWrapper::class)
private fun IntegrationSetupViewNoTokenPreview() {
    IntegrationSetupView(
        action = ExportWifiReceiver.ACTION_EXPORT_WIFI,
        receiverClass = ExportWifiReceiver::class,
        token = null,
        onRegenerateToken = {},
    )
}
