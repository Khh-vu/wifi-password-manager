package io.github.wifi_password_manager.ui.shared

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewWrapper
import io.github.wifi_password_manager.R
import io.github.wifi_password_manager.ui.icons.Close
import io.github.wifi_password_manager.ui.theme.ThemeWrapper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CloseButton(modifier: Modifier = Modifier, onClick: () -> Unit) {
    TooltipIconButton(
        modifier = modifier,
        onClick = onClick,
        imageVector = Close,
        tooltip = stringResource(R.string.close),
        positioning = TooltipAnchorPosition.Below,
    )
}

@PreviewLightDark
@Composable
@PreviewWrapper(ThemeWrapper::class)
private fun CloseButtonPreview() {
    CloseButton(onClick = {})
}
