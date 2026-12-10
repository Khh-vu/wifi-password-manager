package io.github.wifi_password_manager.ui.shared

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewWrapper
import androidx.compose.ui.tooling.preview.datasource.LoremIpsum
import androidx.compose.ui.unit.dp
import com.composeunstyled.ScrollbarState
import com.composeunstyled.Thumb
import com.composeunstyled.ThumbVisibility
import com.composeunstyled.UnstyledVerticalScrollbar
import com.composeunstyled.rememberScrollbarState
import io.github.wifi_password_manager.ui.theme.SurfaceWrapper
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun VerticalScrollbar(
    modifier: Modifier = Modifier,
    scrollbarState: ScrollbarState,
    contentPadding: PaddingValues = PaddingValues.Zero,
    thumbVisibility: ThumbVisibility =
        ThumbVisibility.HideWhileIdle(
            enter = fadeIn(),
            exit = fadeOut(),
            hideDelay = 500.milliseconds,
        ),
) {
    UnstyledVerticalScrollbar(
        scrollbarState = scrollbarState,
        modifier =
            modifier
                .fillMaxHeight()
                .width(8.dp)
                .padding(
                    top = contentPadding.calculateTopPadding(),
                    bottom = contentPadding.calculateBottomPadding(),
                )
                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = .2f), CircleShape),
    ) {
        Thumb(
            modifier =
                Modifier.fillMaxWidth()
                    .heightIn(min = 36.dp)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = .9f), CircleShape),
            thumbVisibility = thumbVisibility,
        )
    }
}

@PreviewLightDark
@Composable
@PreviewWrapper(SurfaceWrapper::class)
private fun VerticalScrollbarPreview() {
    val scrollState = rememberScrollState()
    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.verticalScroll(scrollState).padding(16.dp)) {
            Text(text = LoremIpsum(500).values.joinToString(" "))
        }
        VerticalScrollbar(
            modifier = Modifier.align(Alignment.TopEnd),
            scrollbarState = rememberScrollbarState(scrollState),
            thumbVisibility = ThumbVisibility.AlwaysVisible,
        )
    }
}
