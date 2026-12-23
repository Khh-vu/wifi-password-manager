package io.github.wifi_password_manager.ui.screen.setting

import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.plus
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.compose.ui.tooling.preview.PreviewWrapper
import androidx.compose.ui.unit.dp
import androidx.window.core.layout.WindowSizeClass
import io.github.wifi_password_manager.BuildConfig
import io.github.wifi_password_manager.R
import io.github.wifi_password_manager.domain.model.InspectorTarget
import io.github.wifi_password_manager.domain.model.PrivilegedMode
import io.github.wifi_password_manager.navigation.LocalNavBackStack
import io.github.wifi_password_manager.navigation.Route
import io.github.wifi_password_manager.navigation.closeSetting
import io.github.wifi_password_manager.navigation.openSettingDetail
import io.github.wifi_password_manager.ui.LocalSettings
import io.github.wifi_password_manager.ui.UiConfig
import io.github.wifi_password_manager.ui.icons.BugReport
import io.github.wifi_password_manager.ui.icons.Info
import io.github.wifi_password_manager.ui.icons.IntegrationInstructions
import io.github.wifi_password_manager.ui.icons.OpenInNew
import io.github.wifi_password_manager.ui.icons.Palette
import io.github.wifi_password_manager.ui.icons.Security
import io.github.wifi_password_manager.ui.icons.Sync
import io.github.wifi_password_manager.ui.icons.Tune
import io.github.wifi_password_manager.ui.screen.setting.components.AppLockItem
import io.github.wifi_password_manager.ui.screen.setting.components.BackgroundLastConnectedItem
import io.github.wifi_password_manager.ui.screen.setting.components.ConnectedWifiInfoItem
import io.github.wifi_password_manager.ui.screen.setting.components.LanguageItem
import io.github.wifi_password_manager.ui.screen.setting.components.PlaintextPasswordsItem
import io.github.wifi_password_manager.ui.screen.setting.components.ThemeModeItem
import io.github.wifi_password_manager.ui.shared.BackButton
import io.github.wifi_password_manager.ui.shared.GroupedSection
import io.github.wifi_password_manager.ui.shared.GroupedSectionItemDivider
import io.github.wifi_password_manager.ui.shared.SwitchListItem
import io.github.wifi_password_manager.ui.theme.ThemeWrapper
import io.github.wifi_password_manager.ui.theme.isDark
import io.github.wifi_password_manager.utils.label

@Composable
fun SettingView(mode: PrivilegedMode, onAction: (SettingViewModel.Action) -> Unit) {
    val uriHandler = LocalUriHandler.current
    val navBackStack = LocalNavBackStack.current
    val settings = LocalSettings.current

    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    val sectionModifier =
        Modifier.widthIn(max = WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND.dp).fillMaxWidth()

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                navigationIcon = { BackButton(onClick = navBackStack::closeSetting) },
                title = { Text(text = stringResource(R.string.settings_title)) },
                scrollBehavior = scrollBehavior,
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = innerPadding + PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Appearance Section
            item {
                GroupedSection(
                    modifier = sectionModifier,
                    imageVector = Palette,
                    title = stringResource(R.string.appearance_section),
                ) {
                    LanguageItem(language = settings.language) {
                        onAction(SettingViewModel.Action.UpdateLanguage(it))
                    }

                    GroupedSectionItemDivider()

                    ThemeModeItem(themeMode = settings.themeMode) {
                        onAction(SettingViewModel.Action.UpdateThemeMode(it))
                    }

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        GroupedSectionItemDivider()

                        SwitchListItem(
                            checked = settings.useMaterialYou,
                            onCheckedChange = {
                                onAction(SettingViewModel.Action.ToggleMaterialYou(it))
                            },
                        ) {
                            Text(text = stringResource(R.string.material_you_title))
                        }
                    }

                    AnimatedVisibility(
                        visible = settings.themeMode.isDark,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically(),
                    ) {
                        Column {
                            GroupedSectionItemDivider()

                            SwitchListItem(
                                checked = settings.pureBlackTheme,
                                onCheckedChange = {
                                    onAction(SettingViewModel.Action.TogglePureBlackTheme(it))
                                },
                                supportingContent = {
                                    Text(
                                        text =
                                            stringResource(R.string.pure_black_theme_description),
                                    )
                                },
                            ) {
                                Text(text = stringResource(R.string.pure_black_theme_title))
                            }
                        }
                    }

                    GroupedSectionItemDivider()

                    SwitchListItem(
                        checked = settings.searchBarAtBottom,
                        onCheckedChange = {
                            onAction(SettingViewModel.Action.ToggleSearchBarAtBottom(it))
                        },
                        supportingContent = {
                            Text(text = stringResource(R.string.search_bar_at_bottom_description))
                        },
                    ) {
                        Text(text = stringResource(R.string.bottom_search_bar_title))
                    }
                }
            }

            // Security Section
            item {
                GroupedSection(
                    modifier = sectionModifier,
                    imageVector = Security,
                    title = stringResource(R.string.security_section),
                ) {
                    AppLockItem(
                        appLockEnabled = settings.appLockEnabled,
                        onToggleAppLock = { onAction(SettingViewModel.Action.ToggleAppLock(it)) },
                    )

                    AnimatedVisibility(
                        visible = settings.appLockEnabled,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically(),
                    ) {
                        Column {
                            GroupedSectionItemDivider()

                            ListItem(
                                onClick = {
                                    navBackStack.openSettingDetail(Route.LockTimeoutScreen)
                                },
                                supportingContent = {
                                    Text(text = stringResource(R.string.lock_timeout_description))
                                },
                                trailingContent = { Text(text = settings.lockTimeout.label) },
                                shapes = UiConfig.listItemShapes(),
                                colors = UiConfig.listItemColors(),
                            ) {
                                Text(text = stringResource(R.string.lock_timeout_title))
                            }
                        }
                    }

                    GroupedSectionItemDivider()

                    SwitchListItem(
                        checked = settings.secureScreenEnabled,
                        onCheckedChange = {
                            onAction(SettingViewModel.Action.ToggleSecureScreen(it))
                        },
                        supportingContent = {
                            Text(text = stringResource(R.string.secure_screen_description))
                        },
                    ) {
                        Text(text = stringResource(R.string.secure_screen_title))
                    }

                    GroupedSectionItemDivider()

                    PlaintextPasswordsItem(
                        enabled = settings.secureScreenEnabled,
                        value = settings.plaintextPasswords,
                        onValueChange = {
                            onAction(SettingViewModel.Action.TogglePlaintextPasswords(it))
                        },
                    )
                }
            }

            // External Integration Section
            item {
                GroupedSection(
                    modifier = sectionModifier,
                    imageVector = IntegrationInstructions,
                    title = stringResource(R.string.external_integration_section),
                ) {
                    SwitchListItem(
                        checked = settings.allowInsecureReceiver,
                        onCheckedChange = {
                            onAction(SettingViewModel.Action.ToggleAllowInsecureReceiver(it))
                        },
                        supportingContent = {
                            Text(
                                text = stringResource(R.string.allow_insecure_receiver_description),
                            )
                        },
                    ) {
                        Text(text = stringResource(R.string.allow_insecure_receiver_title))
                    }

                    AnimatedVisibility(
                        visible = settings.allowInsecureReceiver,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically(),
                    ) {
                        Column {
                            GroupedSectionItemDivider()

                            SwitchListItem(
                                checked = settings.requireReceiverToken,
                                onCheckedChange = {
                                    onAction(SettingViewModel.Action.ToggleRequireReceiverToken(it))
                                },
                                supportingContent = {
                                    Text(
                                        text =
                                            stringResource(
                                                R.string.require_receiver_token_description,
                                            ),
                                    )
                                },
                            ) {
                                Text(text = stringResource(R.string.require_receiver_token_title))
                            }

                            GroupedSectionItemDivider()

                            ListItem(
                                onClick = {
                                    navBackStack.openSettingDetail(Route.ExportWifiSetupScreen)
                                },
                                shapes = UiConfig.listItemShapes(),
                                colors = UiConfig.listItemColors(),
                            ) {
                                Text(text = stringResource(R.string.export_wifi_action))
                            }

                            GroupedSectionItemDivider()

                            ListItem(
                                onClick = {
                                    navBackStack.openSettingDetail(
                                        Route.PersistEphemeralNetworksSetupScreen,
                                    )
                                },
                                shapes = UiConfig.listItemShapes(),
                                colors = UiConfig.listItemColors(),
                            ) {
                                Text(
                                    text =
                                        stringResource(R.string.persist_ephemeral_networks_action),
                                )
                            }
                        }
                    }
                }
            }

            // Background Activity Section
            item {
                GroupedSection(
                    modifier = sectionModifier,
                    imageVector = Sync,
                    title = stringResource(R.string.background_activity_section),
                    subtitle = stringResource(R.string.background_activity_section_description),
                ) {
                    SwitchListItem(
                        checked = settings.autoPersistEphemeralNetworks,
                        onCheckedChange = {
                            onAction(SettingViewModel.Action.ToggleAutoPersistEphemeralNetworks(it))
                        },
                        supportingContent = {
                            Text(
                                text =
                                    stringResource(
                                        R.string.auto_persist_ephemeral_networks_description,
                                    ),
                            )
                        },
                    ) {
                        Text(text = stringResource(R.string.auto_persist_ephemeral_networks_title))
                    }

                    GroupedSectionItemDivider()

                    SwitchListItem(
                        checked = settings.autoSyncNetworks,
                        onCheckedChange = {
                            onAction(SettingViewModel.Action.ToggleAutoSyncNetworks(it))
                        },
                        supportingContent = {
                            Text(text = stringResource(R.string.auto_sync_networks_description))
                        },
                    ) {
                        Text(text = stringResource(R.string.auto_sync_networks_title))
                    }

                    GroupedSectionItemDivider()

                    BackgroundLastConnectedItem(
                        mode = mode,
                        checked = settings.backgroundLastConnected,
                        onCheckedChange = {
                            onAction(SettingViewModel.Action.ToggleBackgroundLastConnected(it))
                        },
                    )
                }
            }

            // Advanced Section
            item {
                GroupedSection(
                    modifier = sectionModifier,
                    imageVector = Tune,
                    title = stringResource(R.string.advanced_section),
                ) {
                    SwitchListItem(
                        checked = settings.allowCacheMode,
                        onCheckedChange = {
                            onAction(SettingViewModel.Action.ToggleAllowCacheMode(it))
                        },
                        supportingContent = {
                            Text(text = stringResource(R.string.allow_cache_mode_description))
                        },
                    ) {
                        Text(text = stringResource(R.string.allow_cache_mode_title))
                    }

                    GroupedSectionItemDivider()

                    ConnectedWifiInfoItem(mode = mode)
                }
            }

            // About Section
            item {
                GroupedSection(
                    modifier = sectionModifier,
                    imageVector = Info,
                    title = stringResource(R.string.about_section),
                ) {
                    ListItem(
                        onClick = { navBackStack.openSettingDetail(Route.LicenseListScreen) },
                        supportingContent = {
                            Text(text = stringResource(R.string.license_description))
                        },
                        shapes = UiConfig.listItemShapes(),
                        colors = UiConfig.listItemColors(),
                    ) {
                        Text(text = stringResource(R.string.license_title))
                    }

                    GroupedSectionItemDivider()

                    ListItem(
                        onClick = { uriHandler.openUri(BuildConfig.SOURCE_CODE_URL) },
                        supportingContent = {
                            Text(
                                text = BuildConfig.SOURCE_CODE_URL.removePrefix("https://"),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        trailingContent = {
                            Icon(imageVector = OpenInNew, contentDescription = null)
                        },
                        shapes = UiConfig.listItemShapes(),
                        colors = UiConfig.listItemColors(),
                    ) {
                        Text(text = stringResource(R.string.source_code_title))
                    }

                    GroupedSectionItemDivider()

                    ListItem(
                        supportingContent = { Text(text = BuildConfig.VERSION_NAME) },
                        shapes = UiConfig.listItemShapes(),
                        colors = UiConfig.listItemColors(),
                    ) {
                        Text(text = stringResource(R.string.version_title))
                    }

                    GroupedSectionItemDivider()

                    ListItem(
                        supportingContent = { Text(text = BuildConfig.BUILD_TYPE) },
                        shapes = UiConfig.listItemShapes(),
                        colors = UiConfig.listItemColors(),
                    ) {
                        Text(text = stringResource(R.string.build_type_title))
                    }
                }
            }

            // Debugging Section
            item {
                GroupedSection(
                    modifier = sectionModifier,
                    imageVector = BugReport,
                    title = stringResource(R.string.debugging),
                ) {
                    InspectorTarget.entries.forEachIndexed { index, target ->
                        if (index > 0) GroupedSectionItemDivider()
                        ListItem(
                            onClick = {
                                navBackStack.openSettingDetail(Route.MemberInspectorScreen(target))
                            },
                            shapes = UiConfig.listItemShapes(),
                            colors = UiConfig.listItemColors(),
                        ) {
                            Text(text = target.name)
                        }
                    }
                }
            }
        }
    }
}

@PreviewLightDark
@Composable
@PreviewWrapper(ThemeWrapper::class)
private fun SettingViewPreview() {
    SettingView(mode = PrivilegedMode.entries.random(), onAction = {})
}

@PreviewScreenSizes
@Composable
@PreviewWrapper(ThemeWrapper::class)
private fun AdaptiveSettingViewPreview() {
    SettingView(mode = PrivilegedMode.entries.random(), onAction = {})
}
