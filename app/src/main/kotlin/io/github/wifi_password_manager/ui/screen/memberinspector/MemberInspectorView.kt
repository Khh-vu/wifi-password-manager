package io.github.wifi_password_manager.ui.screen.memberinspector

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.plus
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewWrapper
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.composeunstyled.Thumb
import com.composeunstyled.ThumbVisibility
import com.composeunstyled.UnstyledVerticalScrollbar
import com.composeunstyled.rememberScrollbarState
import io.github.wifi_password_manager.R
import io.github.wifi_password_manager.domain.model.Member
import io.github.wifi_password_manager.navigation.LocalBackButtonVisibility
import io.github.wifi_password_manager.navigation.LocalNavBackStack
import io.github.wifi_password_manager.navigation.Route
import io.github.wifi_password_manager.ui.LocalSettings
import io.github.wifi_password_manager.ui.UiConfig
import io.github.wifi_password_manager.ui.icons.Close
import io.github.wifi_password_manager.ui.icons.Download
import io.github.wifi_password_manager.ui.icons.Search
import io.github.wifi_password_manager.ui.shared.BackButton
import io.github.wifi_password_manager.ui.shared.ExpansionItem
import io.github.wifi_password_manager.ui.shared.LoadingDialog
import io.github.wifi_password_manager.ui.shared.SearchBar
import io.github.wifi_password_manager.ui.shared.TooltipIconButton
import io.github.wifi_password_manager.ui.theme.ThemeWrapper
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MemberInspectorView(
    state: MemberInspectorViewModel.State,
    searchState: TextFieldState,
    onAction: (MemberInspectorViewModel.Action) -> Unit,
) {
    val navBackStack = LocalNavBackStack.current
    val searchAtBottom = LocalSettings.current.searchBarAtBottom
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    val memberCount = state.members.values.sumOf { it.size }

    BackHandler(enabled = state.showingSearch) {
        onAction(MemberInspectorViewModel.Action.ToggleSearch)
    }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            AnimatedContent(
                targetState = state.showingSearch && !searchAtBottom,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
            ) { showingSearch ->
                if (showingSearch) {
                    SearchBar(
                        showingSearch = state.showingSearch,
                        state = searchState,
                        onBack = { onAction(MemberInspectorViewModel.Action.ToggleSearch) },
                        placeholder = stringResource(R.string.member_inspector_search_hint),
                    )
                } else {
                    TopAppBar(
                        navigationIcon = {
                            if (LocalBackButtonVisibility.current) {
                                BackButton(
                                    onClick = {
                                        navBackStack.removeAll { it is Route.SettingDetail }
                                    },
                                )
                            }
                        },
                        title = {
                            Text(
                                text =
                                    pluralStringResource(
                                        R.plurals.member_inspector_title,
                                        memberCount,
                                        memberCount,
                                    ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                autoSize =
                                    TextAutoSize.StepBased(
                                        minFontSize = 16.sp,
                                        maxFontSize = LocalTextStyle.current.fontSize,
                                    ),
                            )
                        },
                        actions = {
                            if (!state.showingSearch) {
                                TooltipIconButton(
                                    onClick = {
                                        onAction(MemberInspectorViewModel.Action.ToggleSearch)
                                    },
                                    imageVector = Search,
                                    tooltip = stringResource(R.string.search_tooltip),
                                    positioning = TooltipAnchorPosition.Below,
                                )
                            }
                            if (!LocalBackButtonVisibility.current) {
                                TooltipIconButton(
                                    onClick = {
                                        navBackStack.removeAll { it is Route.SettingDetail }
                                    },
                                    imageVector = Close,
                                    tooltip = stringResource(R.string.close),
                                    positioning = TooltipAnchorPosition.Below,
                                )
                            }
                        },
                        scrollBehavior = scrollBehavior,
                    )
                }
            }
        },
        bottomBar = {
            if (searchAtBottom) {
                AnimatedVisibility(visible = state.showingSearch) {
                    SearchBar(
                        showingSearch = state.showingSearch,
                        state = searchState,
                        onBack = { onAction(MemberInspectorViewModel.Action.ToggleSearch) },
                        placeholder = stringResource(R.string.member_inspector_search_hint),
                        atBottom = true,
                    )
                }
            }
        },
        floatingActionButton = {
            if (memberCount > 0) {
                ExtendedFloatingActionButton(
                    modifier = if (searchAtBottom) Modifier else Modifier.imePadding(),
                    text = { Text(text = stringResource(R.string.export_label)) },
                    icon = {
                        Icon(
                            imageVector = Download,
                            contentDescription = stringResource(R.string.export_label),
                        )
                    },
                    onClick = { onAction(MemberInspectorViewModel.Action.ExportMembers) },
                )
            }
        },
    ) { innerPadding ->
        val listState = rememberLazyListState()
        val scrollbarState = rememberScrollbarState(listState)

        Box(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                state = listState,
                contentPadding = innerPadding + PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                state.members.forEach { [section, members] ->
                    if (members.isEmpty()) return@forEach

                    item(key = section.name) {
                        Text(
                            text = stringResource(section.labelResId),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
                        )
                    }

                    items(items = members, key = { [_, signature] -> signature }) {
                        [name, signature] ->
                        Card {
                            ExpansionItem(
                                content = {
                                    ListItem(colors = UiConfig.listItemColors()) {
                                        Text(text = name)
                                    }
                                },
                            ) {
                                ListItem(colors = UiConfig.listItemColors()) {
                                    Text(text = signature)
                                }
                            }
                        }
                    }
                }
            }

            UnstyledVerticalScrollbar(
                scrollbarState = scrollbarState,
                modifier =
                    Modifier.align(Alignment.TopEnd)
                        .fillMaxHeight()
                        .width(8.dp)
                        .padding(
                            top = innerPadding.calculateTopPadding(),
                            bottom = innerPadding.calculateBottomPadding(),
                        )
                        .background(
                            MaterialTheme.colorScheme.onSurface.copy(alpha = .2f),
                            CircleShape,
                        ),
            ) {
                Thumb(
                    modifier =
                        Modifier.fillMaxWidth()
                            .heightIn(min = 36.dp)
                            .background(
                                MaterialTheme.colorScheme.primary.copy(alpha = .9f),
                                CircleShape,
                            ),
                    thumbVisibility =
                        ThumbVisibility.HideWhileIdle(
                            enter = fadeIn(),
                            exit = fadeOut(),
                            hideDelay = 500.milliseconds,
                        ),
                )
            }
        }
    }

    if (state.isExporting) {
        LoadingDialog()
    }
}

@PreviewLightDark
@Composable
@PreviewWrapper(ThemeWrapper::class)
private fun MemberInspectorViewPreview() {
    MemberInspectorView(
        state =
            MemberInspectorViewModel.State(
                members =
                    MemberInspectorViewModel.Section.entries
                        .zip(
                            Member.MOCK.chunked(
                                Member.MOCK.size / MemberInspectorViewModel.Section.entries.size,
                            ),
                        )
                        .toMap(),
            ),
        searchState = rememberTextFieldState(),
        onAction = {},
    )
}

@PreviewLightDark
@Composable
@PreviewWrapper(ThemeWrapper::class)
private fun SearchMemberInspectorViewPreview() {
    MemberInspectorView(
        state =
            MemberInspectorViewModel.State(
                members =
                    MemberInspectorViewModel.Section.entries
                        .zip(
                            Member.MOCK.chunked(
                                Member.MOCK.size / MemberInspectorViewModel.Section.entries.size,
                            ),
                        )
                        .toMap(),
                showingSearch = true,
            ),
        searchState = rememberTextFieldState(),
        onAction = {},
    )
}
