package io.github.wifi_password_manager.ui.screen.network.add

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.ListItem
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.compose.ui.tooling.preview.PreviewWrapper
import androidx.compose.ui.unit.dp
import androidx.window.core.layout.WindowSizeClass
import io.github.wifi_password_manager.R
import io.github.wifi_password_manager.domain.model.WifiNetwork
import io.github.wifi_password_manager.ui.UiConfig
import io.github.wifi_password_manager.ui.shared.BackButton
import io.github.wifi_password_manager.ui.shared.ChipGroup
import io.github.wifi_password_manager.ui.shared.ExpansionItem
import io.github.wifi_password_manager.ui.shared.PasswordTextField
import io.github.wifi_password_manager.ui.theme.ThemeWrapper
import io.github.wifi_password_manager.utils.plus
import kotlin.random.Random

@Composable
fun AddNetworkView(
    state: AddNetworkViewModel.State,
    ssidState: TextFieldState,
    passwordState: TextFieldState,
    noteState: TextFieldState,
    onAction: (AddNetworkViewModel.Action) -> Unit,
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    val ssid = ssidState.text.toString()
    val password = passwordState.text.toString()

    val ssidError = AddNetworkViewModel.ssidError(ssid)
    val passwordError = AddNetworkViewModel.passwordError(state.security, password)

    val fieldModifier =
        Modifier.widthIn(max = WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND.dp).fillMaxWidth()

    Scaffold(
        modifier =
            Modifier.nestedScroll(scrollBehavior.nestedScrollConnection).pointerInput(Unit) {
                detectTapGestures {
                    keyboardController?.hide()
                    focusManager.clearFocus()
                }
            },
        topBar = {
            TopAppBar(
                navigationIcon = { BackButton() },
                title = { Text(text = stringResource(R.string.add_network)) },
                scrollBehavior = scrollBehavior,
            )
        },
        bottomBar = {
            Box(
                modifier =
                    Modifier.fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(16.dp),
                contentAlignment = Alignment.Center,
            ) {
                Button(
                    onClick = { onAction(AddNetworkViewModel.Action.Save) },
                    modifier = fieldModifier,
                    enabled = ssidError == null && passwordError == null && !state.isSaving,
                    shapes = ButtonDefaults.shapes(),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = stringResource(R.string.save),
                            modifier = Modifier.alpha(if (state.isSaving) 0f else 1f),
                        )
                        if (state.isSaving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(ButtonDefaults.IconSize),
                                color = LocalContentColor.current,
                                strokeWidth = 2.dp,
                            )
                        }
                    }
                }
            }
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = innerPadding + PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (state.canSaveToDevice) {
                item {
                    Column(
                        modifier = fieldModifier,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.save_to_section),
                            style = MaterialTheme.typography.labelLarge,
                        )

                        Row(
                            horizontalArrangement =
                                Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
                        ) {
                            ToggleButton(
                                modifier = Modifier.weight(1f),
                                checked = !state.saveToDevice,
                                onCheckedChange = {
                                    onAction(AddNetworkViewModel.Action.SaveToDeviceToggled(false))
                                },
                                shapes = ButtonGroupDefaults.connectedLeadingButtonShapes(),
                            ) {
                                Text(text = stringResource(R.string.import_to_app))
                            }
                            ToggleButton(
                                modifier = Modifier.weight(1f),
                                checked = state.saveToDevice,
                                onCheckedChange = {
                                    onAction(AddNetworkViewModel.Action.SaveToDeviceToggled(true))
                                },
                                shapes = ButtonGroupDefaults.connectedTrailingButtonShapes(),
                            ) {
                                Text(text = stringResource(R.string.import_to_device))
                            }
                        }
                    }
                }
            }

            item {
                val showError = ssidError.takeIf { ssid.isNotEmpty() }
                OutlinedTextField(
                    state = ssidState,
                    modifier = fieldModifier,
                    label = { Text(text = stringResource(R.string.ssid)) },
                    isError = showError != null,
                    supportingText = showError?.let { { Text(text = stringResource(it)) } },
                    lineLimits = TextFieldLineLimits.SingleLine,
                )
            }

            item {
                var expanded by remember { mutableStateOf(false) }
                val securityLabel = stringResource(state.security.labelResId)
                val securityState = rememberTextFieldState(securityLabel)
                LaunchedEffect(securityLabel) {
                    securityState.setTextAndPlaceCursorAtEnd(securityLabel)
                }

                ExposedDropdownMenuBox(
                    modifier = fieldModifier,
                    expanded = expanded,
                    onExpandedChange = { expanded = it },
                ) {
                    OutlinedTextField(
                        state = securityState,
                        modifier =
                            Modifier.fillMaxWidth()
                                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
                        readOnly = true,
                        lineLimits = TextFieldLineLimits.SingleLine,
                        label = { Text(text = stringResource(R.string.security_section)) },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                        },
                        colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                    )

                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false },
                    ) {
                        WifiNetwork.SecurityType.entries.forEach { security ->
                            DropdownMenuItem(
                                text = { Text(text = stringResource(security.labelResId)) },
                                onClick = {
                                    onAction(AddNetworkViewModel.Action.SecurityChanged(security))
                                    expanded = false
                                },
                                contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding,
                            )
                        }
                    }
                }
            }

            if (state.security !in WifiNetwork.SecurityType.withoutPassword) {
                item {
                    PasswordTextField(
                        modifier = fieldModifier,
                        state = passwordState,
                        isError = password.isNotEmpty() && passwordError != null,
                        errorText = passwordError?.let { stringResource(it) }.orEmpty(),
                    )
                }
            }

            item {
                OutlinedTextField(
                    state = noteState,
                    modifier = fieldModifier,
                    label = { Text(text = stringResource(R.string.note_optional)) },
                    placeholder = { Text(text = stringResource(R.string.note_hint)) },
                    lineLimits = TextFieldLineLimits.MultiLine(minHeightInLines = 3),
                )
            }

            item {
                Column(modifier = fieldModifier) {
                    ExpansionItem(
                        content = { Text(text = stringResource(R.string.advanced_section)) },
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            ListItem(
                                modifier =
                                    Modifier.toggleable(
                                        value = state.hidden,
                                        role = Role.Switch,
                                        onValueChange = {
                                            onAction(AddNetworkViewModel.Action.HiddenToggled(it))
                                        },
                                    ),
                                trailingContent = {
                                    Switch(checked = state.hidden, onCheckedChange = null)
                                },
                                contentPadding = PaddingValues.Zero,
                                shapes = UiConfig.listItemShapes(),
                                colors = UiConfig.listItemColors(),
                            ) {
                                Text(text = stringResource(R.string.hidden_network))
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = stringResource(R.string.metered_section),
                                    style = MaterialTheme.typography.labelLarge,
                                )
                                ChipGroup(
                                    options = WifiNetwork.MeteredOverride.entries,
                                    selected = { it == state.meteredOverride },
                                    label = { stringResource(it.labelResId) },
                                    onSelect = {
                                        onAction(AddNetworkViewModel.Action.MeteredChanged(it))
                                    },
                                )
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = stringResource(R.string.mac_randomization_section),
                                    style = MaterialTheme.typography.labelLarge,
                                )
                                ChipGroup(
                                    options = WifiNetwork.Randomization.supported,
                                    selected = { it == state.macRandomization },
                                    label = { stringResource(it.labelResId) },
                                    onSelect = {
                                        onAction(
                                            AddNetworkViewModel.Action.MacRandomizationChanged(it),
                                        )
                                    },
                                )
                            }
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
private fun AddNetworkViewPreview() {
    AddNetworkView(
        state =
            AddNetworkViewModel.State(
                security = WifiNetwork.SecurityType.entries.random(),
                canSaveToDevice = true,
                saveToDevice = Random.nextBoolean(),
            ),
        ssidState = rememberTextFieldState("Home WiFi"),
        passwordState = rememberTextFieldState("password"),
        noteState = rememberTextFieldState(),
        onAction = {},
    )
}

@PreviewScreenSizes
@Composable
@PreviewWrapper(ThemeWrapper::class)
private fun AdaptiveAddNetworkViewPreview() {
    AddNetworkView(
        state = AddNetworkViewModel.State(),
        ssidState = rememberTextFieldState(),
        passwordState = rememberTextFieldState(),
        noteState = rememberTextFieldState(),
        onAction = {},
    )
}
