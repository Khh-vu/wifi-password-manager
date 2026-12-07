package io.github.wifi_password_manager.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val OpenInNew: ImageVector
    get() {
        if (openInNew != null) {
            return openInNew!!
        }
        openInNew =
            ImageVector.Builder(
                    name = "open_in_new",
                    defaultWidth = 24.dp,
                    defaultHeight = 24.dp,
                    viewportWidth = 24f,
                    viewportHeight = 24f,
                )
                .apply {
                    path(
                        fill = SolidColor(Color.Black),
                        fillAlpha = 1f,
                        stroke = null,
                        strokeAlpha = 1f,
                        strokeLineWidth = 1f,
                        strokeLineCap = StrokeCap.Butt,
                        strokeLineJoin = StrokeJoin.Bevel,
                        strokeLineMiter = 1f,
                        pathFillType = PathFillType.NonZero,
                    ) {
                        moveTo(5f, 21f)
                        quadToRelative(-0.83f, 0f, -1.41f, -0.59f)
                        reflectiveQuadTo(3f, 19f)
                        verticalLineTo(5f)
                        quadToRelative(0f, -0.83f, 0.59f, -1.41f)
                        reflectiveQuadTo(5f, 3f)
                        horizontalLineToRelative(7f)
                        verticalLineToRelative(2f)
                        horizontalLineTo(5f)
                        verticalLineToRelative(14f)
                        horizontalLineToRelative(14f)
                        verticalLineToRelative(-7f)
                        horizontalLineToRelative(2f)
                        verticalLineToRelative(7f)
                        quadToRelative(0f, 0.83f, -0.59f, 1.41f)
                        reflectiveQuadTo(19f, 21f)
                        horizontalLineTo(5f)
                        close()
                        moveTo(9.7f, 15.7f)
                        lineToRelative(-1.4f, -1.4f)
                        lineToRelative(9.3f, -9.3f)
                        horizontalLineTo(14f)
                        verticalLineTo(3f)
                        horizontalLineToRelative(7f)
                        verticalLineToRelative(7f)
                        horizontalLineToRelative(-2f)
                        verticalLineTo(6.4f)
                        lineTo(9.7f, 15.7f)
                        close()
                    }
                }
                .build()
        return openInNew!!
    }

private var openInNew: ImageVector? = null
