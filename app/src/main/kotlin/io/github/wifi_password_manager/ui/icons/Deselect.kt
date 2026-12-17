package io.github.wifi_password_manager.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val Deselect: ImageVector
    get() {
        if (deselect != null) {
            return deselect!!
        }
        deselect =
            ImageVector.Builder(
                    name = "deselect",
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
                        moveTo(19.77f, 22.6f)
                        lineTo(14.18f, 17f)
                        horizontalLineTo(7f)
                        verticalLineToRelative(-7.17f)
                        lineTo(1.4f, 4.22f)
                        lineToRelative(1.4f, -1.43f)
                        lineToRelative(18.4f, 18.4f)
                        lineToRelative(-1.43f, 1.4f)
                        close()
                        moveTo(9f, 15f)
                        horizontalLineToRelative(3.17f)
                        lineTo(9f, 11.82f)
                        verticalLineToRelative(3.17f)
                        close()
                        moveToRelative(8f, -0.82f)
                        lineToRelative(-2f, -2f)
                        verticalLineToRelative(-3.17f)
                        horizontalLineTo(11.82f)
                        lineToRelative(-2f, -2f)
                        horizontalLineToRelative(7.17f)
                        verticalLineToRelative(7.17f)
                        close()
                        moveTo(5f, 19f)
                        verticalLineToRelative(2f)
                        quadToRelative(-0.82f, 0f, -1.41f, -0.59f)
                        reflectiveQuadTo(3f, 19f)
                        horizontalLineToRelative(2f)
                        close()
                        moveToRelative(-2f, -2f)
                        verticalLineToRelative(-2f)
                        horizontalLineToRelative(2f)
                        verticalLineToRelative(2f)
                        horizontalLineToRelative(-2f)
                        close()
                        moveToRelative(0f, -4f)
                        verticalLineToRelative(-2f)
                        horizontalLineToRelative(2f)
                        verticalLineToRelative(2f)
                        horizontalLineToRelative(-2f)
                        close()
                        moveToRelative(0f, -4f)
                        verticalLineToRelative(-2f)
                        horizontalLineToRelative(2f)
                        verticalLineToRelative(2f)
                        horizontalLineToRelative(-2f)
                        close()
                        moveToRelative(4f, 12f)
                        verticalLineToRelative(-2f)
                        horizontalLineToRelative(2f)
                        verticalLineToRelative(2f)
                        horizontalLineToRelative(-2f)
                        close()
                        moveToRelative(0f, -16f)
                        verticalLineToRelative(-2f)
                        horizontalLineToRelative(2f)
                        verticalLineToRelative(2f)
                        horizontalLineToRelative(-2f)
                        close()
                        moveToRelative(4f, 16f)
                        verticalLineToRelative(-2f)
                        horizontalLineToRelative(2f)
                        verticalLineToRelative(2f)
                        horizontalLineToRelative(-2f)
                        close()
                        moveToRelative(0f, -16f)
                        verticalLineToRelative(-2f)
                        horizontalLineToRelative(2f)
                        verticalLineToRelative(2f)
                        horizontalLineToRelative(-2f)
                        close()
                        moveToRelative(4f, 16f)
                        verticalLineToRelative(-2f)
                        horizontalLineToRelative(2f)
                        verticalLineToRelative(2f)
                        horizontalLineToRelative(-2f)
                        close()
                        moveToRelative(0f, -16f)
                        verticalLineToRelative(-2f)
                        horizontalLineToRelative(2f)
                        verticalLineToRelative(2f)
                        horizontalLineToRelative(-2f)
                        close()
                        moveToRelative(4f, 12f)
                        verticalLineToRelative(-2f)
                        horizontalLineToRelative(2f)
                        verticalLineToRelative(2f)
                        horizontalLineToRelative(-2f)
                        close()
                        moveToRelative(0f, -4f)
                        verticalLineToRelative(-2f)
                        horizontalLineToRelative(2f)
                        verticalLineToRelative(2f)
                        horizontalLineToRelative(-2f)
                        close()
                        moveToRelative(0f, -4f)
                        verticalLineToRelative(-2f)
                        horizontalLineToRelative(2f)
                        verticalLineToRelative(2f)
                        horizontalLineToRelative(-2f)
                        close()
                        moveToRelative(0f, -4f)
                        verticalLineToRelative(-2f)
                        quadToRelative(0.82f, 0f, 1.41f, 0.59f)
                        reflectiveQuadTo(21f, 5f)
                        horizontalLineToRelative(-2f)
                        close()
                    }
                }
                .build()
        return deselect!!
    }

private var deselect: ImageVector? = null
