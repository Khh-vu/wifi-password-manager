package io.github.wifi_password_manager.ui.screen.license.list

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ListItem
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewWrapper
import androidx.compose.ui.unit.dp
import com.composeunstyled.rememberScrollbarState
import com.mikepenz.aboutlibraries.entity.Library
import com.mikepenz.aboutlibraries.ui.compose.util.author
import io.github.wifi_password_manager.R
import io.github.wifi_password_manager.navigation.LocalBackButtonVisibility
import io.github.wifi_password_manager.navigation.LocalNavBackStack
import io.github.wifi_password_manager.navigation.Route
import io.github.wifi_password_manager.navigation.openLicenseDetail
import io.github.wifi_password_manager.ui.UiConfig
import io.github.wifi_password_manager.ui.icons.Close
import io.github.wifi_password_manager.ui.screen.license.mockLibraries
import io.github.wifi_password_manager.ui.shared.BackButton
import io.github.wifi_password_manager.ui.shared.GroupedSection
import io.github.wifi_password_manager.ui.shared.GroupedSectionItemDivider
import io.github.wifi_password_manager.ui.shared.TooltipIconButton
import io.github.wifi_password_manager.ui.shared.VerticalScrollbar
import io.github.wifi_password_manager.ui.theme.ThemeWrapper

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun LicenseListView(libraries: List<Library>?) {
    val navBackStack = LocalNavBackStack.current

    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                navigationIcon = {
                    if (LocalBackButtonVisibility.current) {
                        BackButton(
                            onClick = { navBackStack.removeAll { it is Route.SettingDetail } },
                        )
                    }
                },
                title = { Text(text = stringResource(R.string.license_title)) },
                actions = {
                    if (!LocalBackButtonVisibility.current) {
                        TooltipIconButton(
                            onClick = { navBackStack.removeAll { it is Route.SettingDetail } },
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
        if (libraries == null) {
            Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                LoadingIndicator()
            }
        } else {
            val scrollState = rememberScrollState()

            Box(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier =
                        Modifier.fillMaxSize()
                            .verticalScroll(scrollState)
                            .padding(innerPadding)
                            .padding(12.dp),
                ) {
                    GroupedSection(
                        title =
                            pluralStringResource(
                                R.plurals.license_library_count,
                                libraries.size,
                                libraries.size,
                            ),
                    ) {
                        libraries.forEachIndexed { index, library ->
                            if (index > 0) GroupedSectionItemDivider()
                            ListItem(
                                onClick = { navBackStack.openLicenseDetail(library.uniqueId) },
                                supportingContent = {
                                    Column {
                                        if (library.author.isNotBlank()) {
                                            Text(
                                                text = library.author,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                        Text(
                                            text =
                                                if (library.licenses.isEmpty()) {
                                                    stringResource(R.string.license_no_license)
                                                } else {
                                                    library.licenses.joinToString { it.name }
                                                },
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                },
                                trailingContent =
                                    library.artifactVersion?.let { version ->
                                        { Text(text = version, fontFamily = FontFamily.Monospace) }
                                    },
                                shapes = UiConfig.listItemShapes(),
                                colors = UiConfig.listItemColors(),
                            ) {
                                Text(text = library.name)
                            }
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
private fun LicenseListViewPreview() {
    LicenseListView(libraries = mockLibraries)
}

@PreviewLightDark
@Composable
@PreviewWrapper(ThemeWrapper::class)
private fun LoadingLicenseListViewPreview() {
    LicenseListView(libraries = null)
}
