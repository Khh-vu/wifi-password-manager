package io.github.wifi_password_manager.ui.screen.license.detail.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewWrapper
import androidx.compose.ui.unit.dp
import com.mikepenz.aboutlibraries.entity.Library
import com.mikepenz.aboutlibraries.ui.compose.util.author
import io.github.wifi_password_manager.R
import io.github.wifi_password_manager.ui.UiConfig
import io.github.wifi_password_manager.ui.screen.license.mockLibraries
import io.github.wifi_password_manager.ui.shared.GroupedSectionItemDivider
import io.github.wifi_password_manager.ui.theme.ThemeWrapper

@Composable
fun LibraryInfoCard(library: Library) {
    Card {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(text = library.name, style = MaterialTheme.typography.headlineSmall)

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (library.licenses.isEmpty()) {
                    LicenseChip(
                        text = stringResource(R.string.license_no_license),
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    )
                } else {
                    library.licenses.forEach {
                        LicenseChip(
                            text = it.name,
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                    }
                }
            }
        }

        library.artifactVersion?.let { version ->
            GroupedSectionItemDivider()
            ListItem(
                overlineContent = { Text(text = stringResource(R.string.version_title)) },
                shapes = UiConfig.listItemShapes(),
                colors = UiConfig.listItemColors(),
            ) {
                Text(text = version, fontFamily = FontFamily.Monospace)
            }
        }

        if (library.author.isNotBlank()) {
            GroupedSectionItemDivider()
            ListItem(
                overlineContent = { Text(text = stringResource(R.string.license_author)) },
                shapes = UiConfig.listItemShapes(),
                colors = UiConfig.listItemColors(),
            ) {
                Text(text = library.author)
            }
        }
    }
}

@Composable
private fun LicenseChip(text: String, containerColor: Color, contentColor: Color) {
    Surface(shape = CircleShape, color = containerColor, contentColor = contentColor) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
        )
    }
}

@PreviewLightDark
@Composable
@PreviewWrapper(ThemeWrapper::class)
private fun LibraryInfoCardPreview() {
    LibraryInfoCard(library = mockLibraries.filter { it.licenses.isNotEmpty() }.random())
}

@PreviewLightDark
@Composable
@PreviewWrapper(ThemeWrapper::class)
private fun NoLicenseLibraryInfoCardPreview() {
    LibraryInfoCard(library = mockLibraries.first { it.licenses.isEmpty() })
}
