package io.github.wifi_password_manager.ui.shared

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewWrapper
import androidx.compose.ui.tooling.preview.datasource.LoremIpsum
import androidx.compose.ui.unit.dp
import io.github.wifi_password_manager.ui.icons.Info
import io.github.wifi_password_manager.ui.theme.ThemeWrapper

@Composable
fun GroupedSection(
    modifier: Modifier = Modifier,
    imageVector: ImageVector? = null,
    title: String,
    subtitle: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(modifier = modifier) {
        CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.primary) {
            Row(
                modifier = Modifier.padding(vertical = 8.dp, horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (imageVector != null) {
                    Icon(
                        imageVector = imageVector,
                        contentDescription = title,
                        modifier = Modifier.size(ButtonDefaults.IconSize),
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }

        if (subtitle != null) {
            Text(
                text = subtitle,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
            )
        }

        Card { content() }
    }
}

@Composable
fun GroupedSectionItemDivider(modifier: Modifier = Modifier) {
    HorizontalDivider(modifier = modifier, color = MaterialTheme.colorScheme.background)
}

@PreviewLightDark
@Composable
@PreviewWrapper(ThemeWrapper::class)
private fun GroupedSectionPreview() {
    GroupedSection(imageVector = Info, title = LoremIpsum(2).values.joinToString(" ")) {
        repeat(4) {
            ListItem(supportingContent = { Text(text = LoremIpsum(10).values.joinToString(" ")) }) {
                Text(text = LoremIpsum(5).values.joinToString(" "))
            }
            GroupedSectionItemDivider()
        }
    }
}

@PreviewLightDark
@Composable
@PreviewWrapper(ThemeWrapper::class)
private fun GroupedSectionWithSubtitlePreview() {
    GroupedSection(
        imageVector = Info,
        title = LoremIpsum(2).values.joinToString(" "),
        subtitle = LoremIpsum(8).values.joinToString(" "),
    ) {
        repeat(4) {
            ListItem(supportingContent = { Text(text = LoremIpsum(10).values.joinToString(" ")) }) {
                Text(text = LoremIpsum(5).values.joinToString(" "))
            }
            GroupedSectionItemDivider()
        }
    }
}
