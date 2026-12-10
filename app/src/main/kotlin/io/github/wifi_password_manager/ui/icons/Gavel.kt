package io.github.wifi_password_manager.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val Gavel: ImageVector
    get() {
        if (gavel != null) {
            return gavel!!
        }
        gavel =
            ImageVector.Builder(
                    name = "gavel",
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
                        moveTo(4f, 21f)
                        verticalLineTo(19f)
                        horizontalLineTo(16f)
                        verticalLineToRelative(2f)
                        horizontalLineTo(4f)
                        close()
                        moveTo(9.65f, 16.15f)
                        lineTo(4f, 10.5f)
                        lineTo(6.1f, 8.35f)
                        lineTo(11.8f, 14f)
                        lineTo(9.65f, 16.15f)
                        close()
                        moveTo(16f, 9.8f)
                        lineTo(10.35f, 4.1f)
                        lineTo(12.5f, 2f)
                        lineToRelative(5.65f, 5.65f)
                        lineTo(16f, 9.8f)
                        close()
                        moveTo(20.6f, 20f)
                        lineTo(7.55f, 6.95f)
                        lineToRelative(1.4f, -1.4f)
                        lineTo(22f, 18.6f)
                        lineTo(20.6f, 20f)
                        close()
                    }
                }
                .build()
        return gavel!!
    }

private var gavel: ImageVector? = null
