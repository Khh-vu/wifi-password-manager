package io.github.wifi_password_manager.ui.screen.integration.components

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewWrapper
import io.github.wifi_password_manager.R
import io.github.wifi_password_manager.ui.UiConfig
import io.github.wifi_password_manager.ui.icons.ContentCopy
import io.github.wifi_password_manager.ui.shared.TooltipIconButton
import io.github.wifi_password_manager.ui.theme.SurfaceWrapper
import io.github.wifi_password_manager.utils.plainTextClipEntry
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SetupInfoItem(
    modifier: Modifier = Modifier,
    value: String,
    label: String? = null,
    description: String? = null,
    isSensitive: Boolean = false,
) {
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()

    ListItem(
        modifier = modifier,
        overlineContent = label?.let { @Composable { Text(text = it) } },
        supportingContent = description?.let { @Composable { Text(text = it) } },
        trailingContent = {
            TooltipIconButton(
                onClick = {
                    scope.launch {
                        clipboard.setClipEntry(
                            plainTextClipEntry(label ?: value, value, isSensitive),
                        )
                    }
                },
                imageVector = ContentCopy,
                tooltip = stringResource(R.string.copy_action),
                positioning = TooltipAnchorPosition.Above,
            )
        },
        shapes = UiConfig.listItemShapes(),
        colors = UiConfig.listItemColors(),
    ) {
        Text(
            text = value,
            fontFamily = FontFamily.Monospace,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@PreviewLightDark
@Composable
@PreviewWrapper(SurfaceWrapper::class)
private fun SetupInfoItemPreview() {
    SetupInfoItem(label = "Label", value = "Content")
}

@PreviewLightDark
@Composable
@PreviewWrapper(SurfaceWrapper::class)
private fun SetupInfoItemWithDescriptionPreview() {
    SetupInfoItem(label = "Label", value = "Content", description = "Description")
}
