package io.github.wifi_password_manager.ui.screen.license.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewWrapper
import androidx.compose.ui.unit.dp
import com.composeunstyled.rememberScrollbarState
import com.mikepenz.aboutlibraries.entity.Library
import com.mikepenz.aboutlibraries.ui.compose.util.strippedLicenseContent
import io.github.wifi_password_manager.R
import io.github.wifi_password_manager.navigation.LocalBackButtonVisibility
import io.github.wifi_password_manager.navigation.LocalNavBackStack
import io.github.wifi_password_manager.navigation.Route
import io.github.wifi_password_manager.ui.icons.Close
import io.github.wifi_password_manager.ui.icons.OpenInNew
import io.github.wifi_password_manager.ui.screen.license.detail.components.LibraryInfoCard
import io.github.wifi_password_manager.ui.screen.license.detail.components.LicenseTextCard
import io.github.wifi_password_manager.ui.screen.license.detail.components.NoLicenseTextCard
import io.github.wifi_password_manager.ui.screen.license.mockLibraries
import io.github.wifi_password_manager.ui.shared.BackButton
import io.github.wifi_password_manager.ui.shared.TooltipIconButton
import io.github.wifi_password_manager.ui.shared.VerticalScrollbar
import io.github.wifi_password_manager.ui.theme.ThemeWrapper

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun LicenseDetailView(library: Library?) {
    val uriHandler = LocalUriHandler.current
    val navBackStack = LocalNavBackStack.current

    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                navigationIcon = {
                    if (LocalBackButtonVisibility.current) {
                        BackButton(
                            onClick = {
                                navBackStack.removeAll { it is Route.LicenseDetailScreen }
                            },
                        )
                    }
                },
                title = { Text(text = stringResource(R.string.license_title)) },
                actions = {
                    library?.website?.let { website ->
                        FilledTonalButton(
                            onClick = { uriHandler.openUri(website) },
                            shapes = ButtonDefaults.shapes(),
                        ) {
                            Text(text = stringResource(R.string.license_website))
                            Spacer(modifier = Modifier.width(ButtonDefaults.IconSpacing))
                            Icon(
                                imageVector = OpenInNew,
                                contentDescription = null,
                                modifier = Modifier.size(ButtonDefaults.IconSize),
                            )
                        }
                    }
                    if (!LocalBackButtonVisibility.current) {
                        TooltipIconButton(
                            onClick = {
                                navBackStack.removeAll { it is Route.LicenseDetailScreen }
                            },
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
        if (library == null) {
            Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                LoadingIndicator()
            }
        } else {
            val licenseTexts =
                remember(library) {
                    library.licenses.mapNotNull { license ->
                        license.strippedLicenseContent
                            ?.takeIf { it.isNotBlank() }
                            ?.let { license.name to it }
                    }
                }
            val scrollState = rememberScrollState()

            Box(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier =
                        Modifier.fillMaxSize()
                            .verticalScroll(scrollState)
                            .padding(innerPadding)
                            .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    LibraryInfoCard(library = library)

                    if (licenseTexts.isEmpty()) {
                        NoLicenseTextCard()
                    } else {
                        licenseTexts.forEach { [name, text] ->
                            LicenseTextCard(name = name, text = text)
                        }
                    }
                }

                VerticalScrollbar(
                    modifier = Modifier.align(Alignment.TopEnd),
                    scrollbarState = rememberScrollbarState(scrollState),
                    contentPadding = innerPadding,
                )
            }
        }
    }
}

@PreviewLightDark
@Composable
@PreviewWrapper(ThemeWrapper::class)
private fun LicenseDetailViewPreview() {
    LicenseDetailView(library = mockLibraries.first())
}

@PreviewLightDark
@Composable
@PreviewWrapper(ThemeWrapper::class)
private fun NoLicenseDetailViewPreview() {
    LicenseDetailView(library = mockLibraries.first { it.licenses.isEmpty() })
}

@PreviewLightDark
@Composable
@PreviewWrapper(ThemeWrapper::class)
private fun LoadingLicenseDetailViewPreview() {
    LicenseDetailView(library = null)
}
