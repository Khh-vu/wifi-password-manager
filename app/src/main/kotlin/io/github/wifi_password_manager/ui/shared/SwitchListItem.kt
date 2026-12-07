package io.github.wifi_password_manager.ui.shared

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewWrapper
import androidx.compose.ui.tooling.preview.datasource.LoremIpsum
import io.github.wifi_password_manager.ui.UiConfig
import io.github.wifi_password_manager.ui.theme.ThemeWrapper
import kotlin.random.Random

@Composable
fun SwitchListItem(
    modifier: Modifier = Modifier,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    enabled: Boolean = true,
    overlineContent: @Composable (() -> Unit)? = null,
    supportingContent: @Composable (() -> Unit)? = null,
    contentPadding: PaddingValues = ListItemDefaults.ContentPadding,
    content: @Composable () -> Unit,
) {
    ListItem(
        modifier =
            modifier.semantics {
                role = Role.Switch
                toggleableState = ToggleableState(checked)
            },
        onClick = { onCheckedChange(!checked) },
        enabled = enabled,
        overlineContent = overlineContent,
        supportingContent = supportingContent,
        trailingContent = {
            AppSwitch(checked = checked, onCheckedChange = null, enabled = enabled)
        },
        contentPadding = contentPadding,
        shapes = UiConfig.listItemShapes(),
        colors = UiConfig.listItemColors(),
        content = content,
    )
}

@PreviewLightDark
@Composable
@PreviewWrapper(ThemeWrapper::class)
private fun SwitchListItemPreview() {
    SwitchListItem(
        checked = Random.nextBoolean(),
        onCheckedChange = {},
        supportingContent = { Text(text = LoremIpsum(4).values.joinToString(" ")) },
    ) {
        Text(text = LoremIpsum(2).values.joinToString(" "))
    }
}
