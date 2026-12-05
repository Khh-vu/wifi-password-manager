package io.github.wifi_password_manager.ui.screen.network.list.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ToggleButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.retain.retain
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalAutofillManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewWrapper
import androidx.compose.ui.unit.dp
import io.github.wifi_password_manager.R
import io.github.wifi_password_manager.domain.model.ExportOption
import io.github.wifi_password_manager.ui.UiConfig
import io.github.wifi_password_manager.ui.icons.Check
import io.github.wifi_password_manager.ui.shared.PasswordTextField
import io.github.wifi_password_manager.ui.theme.SurfaceWrapper

@Composable
fun ExportDialog(
    modifier: Modifier = Modifier,
    onDismiss: () -> Unit,
    onSelect: (ExportOption, String) -> Unit,
) {
    val autofillManager = LocalAutofillManager.current

    var encrypted by retain { mutableStateOf(false) }
    var selectedOption by retain { mutableStateOf(ExportOption.entries.first()) }
    var showPasswordError by retain { mutableStateOf(false) }

    val passwordState = rememberTextFieldState()

    AlertDialog(
        modifier = modifier,
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(R.string.export_action)) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = stringResource(R.string.export_format),
                        style = MaterialTheme.typography.labelLarge,
                    )

                    Row(
                        horizontalArrangement =
                            Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
                    ) {
                        ExportOption.entries.forEach { option ->
                            ToggleButton(
                                modifier = Modifier.weight(1f),
                                checked = option == selectedOption,
                                onCheckedChange = { selectedOption = option },
                                icon =
                                    if (option == selectedOption) {
                                        {
                                            Icon(
                                                imageVector = Check,
                                                contentDescription = null,
                                            )
                                        }
                                    } else null,
                                shapes =
                                    when (ExportOption.entries.indexOf(option)) {
                                        0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                                        ExportOption.entries.lastIndex ->
                                            ButtonGroupDefaults.connectedTrailingButtonShapes()
                                        else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                                    },
                            ) {
                                Text(text = stringResource(option.titleResId))
                            }
                        }
                    }

                    Text(
                        text = stringResource(selectedOption.descriptionResId),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }

                ListItem(
                    onClick = { encrypted = !encrypted },
                    trailingContent = {
                        Switch(checked = encrypted, onCheckedChange = { encrypted = it })
                    },
                    contentPadding = PaddingValues.Zero,
                    shapes = UiConfig.listItemShapes(),
                    colors = UiConfig.listItemColors(),
                ) {
                    Text(text = stringResource(R.string.encrypt_export))
                }

                AnimatedVisibility(visible = encrypted, modifier = Modifier.fillMaxWidth()) {
                    PasswordTextField(
                        state = passwordState,
                        isError = showPasswordError,
                        errorText = stringResource(R.string.password_required),
                        onKeyboardAction = {
                            showPasswordError = encrypted && passwordState.text.isBlank()
                            if (!showPasswordError) {
                                autofillManager?.commit()
                                onSelect(selectedOption, passwordState.text.toString())
                            }
                        },
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    showPasswordError = encrypted && passwordState.text.isBlank()
                    if (!showPasswordError) {
                        autofillManager?.commit()
                        onSelect(selectedOption, passwordState.text.toString())
                    }
                },
                shapes = ButtonDefaults.shapes(),
            ) {
                Text(text = stringResource(R.string.export_label))
            }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    autofillManager?.cancel()
                    onDismiss()
                },
                shapes = ButtonDefaults.shapes(),
            ) {
                Text(text = stringResource(R.string.cancel))
            }
        },
    )
}

@PreviewLightDark
@Composable
@PreviewWrapper(SurfaceWrapper::class)
private fun ExportDialogPreview() {
    ExportDialog(onDismiss = {}, onSelect = { _, _ -> })
}
