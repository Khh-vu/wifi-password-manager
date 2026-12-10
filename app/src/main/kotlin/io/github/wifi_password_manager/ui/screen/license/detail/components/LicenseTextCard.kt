package io.github.wifi_password_manager.ui.screen.license.detail.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewWrapper
import androidx.compose.ui.unit.dp
import com.mikepenz.aboutlibraries.ui.compose.util.strippedLicenseContent
import io.github.wifi_password_manager.R
import io.github.wifi_password_manager.ui.icons.Gavel
import io.github.wifi_password_manager.ui.screen.license.apache2
import io.github.wifi_password_manager.ui.screen.license.mit
import io.github.wifi_password_manager.ui.theme.ThemeWrapper
import kotlin.random.Random

@Composable
fun LicenseTextCard(name: String, text: String) {
    Card {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = name,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(text = text, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
fun NoLicenseTextCard() {
    Card {
        Column(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.tertiaryContainer,
            ) {
                Icon(
                    imageVector = Gavel,
                    contentDescription = null,
                    modifier = Modifier.padding(12.dp).size(24.dp),
                )
            }

            Text(
                text = stringResource(R.string.license_no_text_title),
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
            )

            Text(
                text = stringResource(R.string.license_no_text_description),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@PreviewLightDark
@Composable
@PreviewWrapper(ThemeWrapper::class)
private fun LicenseTextCardPreview() {
    val license = if (Random.nextBoolean()) mit else apache2
    LicenseTextCard(name = license.name, text = license.strippedLicenseContent.orEmpty())
}

@PreviewLightDark
@Composable
@PreviewWrapper(ThemeWrapper::class)
private fun NoLicenseTextCardPreview() {
    NoLicenseTextCard()
}
