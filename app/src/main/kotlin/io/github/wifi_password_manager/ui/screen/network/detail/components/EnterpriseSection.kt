package io.github.wifi_password_manager.ui.screen.network.detail.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewWrapper
import io.github.wifi_password_manager.R
import io.github.wifi_password_manager.domain.model.EnterpriseConfig
import io.github.wifi_password_manager.ui.icons.Security
import io.github.wifi_password_manager.ui.shared.GroupedSection
import io.github.wifi_password_manager.ui.shared.GroupedSectionItemDivider
import io.github.wifi_password_manager.ui.theme.ThemeWrapper

@Composable
fun EnterpriseSection(modifier: Modifier = Modifier, enterprise: EnterpriseConfig) {
    val rows =
        listOfNotNull(
            enterprise.eapMethod?.let {
                stringResource(R.string.eap_method) to
                    (EnterpriseConfig.EapMethod.fromValue(it)?.label
                        ?: stringResource(R.string.unknown_value, it))
            },
            enterprise.phase2Method?.let {
                stringResource(R.string.eap_phase2) to
                    (EnterpriseConfig.Phase2Method.fromValue(it)?.label
                        ?: stringResource(R.string.unknown_value, it))
            },
            enterprise.identity?.let { stringResource(R.string.eap_identity) to it },
            enterprise.anonymousIdentity?.let {
                stringResource(R.string.eap_anonymous_identity) to it
            },
            enterprise.domainSuffixMatch?.let { stringResource(R.string.eap_domain) to it },
        )
    GroupedSection(
        modifier = modifier,
        imageVector = Security,
        title = stringResource(R.string.security_eap),
    ) {
        rows.forEachIndexed { index, [label, value] ->
            if (index > 0) GroupedSectionItemDivider()
            CopyableItem(label = label, value = value)
        }
    }
}

@PreviewLightDark
@Composable
@PreviewWrapper(ThemeWrapper::class)
private fun EnterpriseSectionPreview() {
    EnterpriseSection(
        enterprise =
            EnterpriseConfig(
                eapMethod = EnterpriseConfig.EapMethod.PEAP.value,
                phase2Method = EnterpriseConfig.Phase2Method.MSCHAPV2.value,
                identity = "user@example.com",
                anonymousIdentity = "anonymous@example.com",
                domainSuffixMatch = "example.com",
            ),
    )
}
