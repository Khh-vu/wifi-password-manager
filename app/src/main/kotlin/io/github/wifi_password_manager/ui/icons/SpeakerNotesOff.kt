package io.github.wifi_password_manager.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val SpeakerNotesOff: ImageVector
    get() {
        if (speakerNotesOff != null) {
            return speakerNotesOff!!
        }
        speakerNotesOff =
            ImageVector.Builder(
                    name = "speaker_notes_off",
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
                        moveTo(6.29f, 13.71f)
                        quadTo(6f, 13.43f, 6f, 13f)
                        reflectiveQuadToRelative(0.29f, -0.71f)
                        quadTo(6.58f, 12f, 7f, 12f)
                        reflectiveQuadToRelative(0.71f, 0.29f)
                        quadTo(8f, 12.57f, 8f, 13f)
                        reflectiveQuadToRelative(-0.29f, 0.71f)
                        quadTo(7.42f, 14f, 7f, 14f)
                        reflectiveQuadToRelative(-0.71f, -0.29f)
                        close()
                        moveTo(20.7f, 17.85f)
                        lineToRelative(-1.85f, -1.85f)
                        horizontalLineToRelative(1.15f)
                        verticalLineToRelative(-12f)
                        horizontalLineTo(6.85f)
                        lineToRelative(-2f, -2f)
                        horizontalLineToRelative(15.15f)
                        quadToRelative(0.82f, 0f, 1.41f, 0.59f)
                        reflectiveQuadTo(22f, 4f)
                        verticalLineToRelative(12f)
                        quadToRelative(0f, 0.65f, -0.36f, 1.14f)
                        reflectiveQuadTo(20.7f, 17.85f)
                        close()
                        moveTo(13.85f, 11f)
                        lineToRelative(-2f, -2f)
                        horizontalLineToRelative(6.15f)
                        verticalLineToRelative(2f)
                        horizontalLineTo(13.85f)
                        close()
                        moveTo(20.5f, 23.3f)
                        lineTo(15.15f, 18f)
                        horizontalLineTo(6f)
                        lineTo(2f, 22f)
                        verticalLineToRelative(-17.2f)
                        lineToRelative(-1.3f, -1.3f)
                        lineToRelative(1.4f, -1.4f)
                        lineTo(21.9f, 21.9f)
                        lineToRelative(-1.4f, 1.4f)
                        close()
                        moveTo(8.6f, 11.4f)
                        close()
                        moveToRelative(4.25f, -1.4f)
                        close()
                        moveToRelative(-6.56f, 0.71f)
                        quadTo(6f, 10.43f, 6f, 10f)
                        reflectiveQuadToRelative(0.29f, -0.71f)
                        quadTo(6.58f, 9f, 7f, 9f)
                        reflectiveQuadToRelative(0.71f, 0.29f)
                        quadTo(8f, 9.57f, 8f, 10f)
                        reflectiveQuadToRelative(-0.29f, 0.71f)
                        quadTo(7.42f, 11f, 7f, 11f)
                        reflectiveQuadToRelative(-0.71f, -0.29f)
                        close()
                        moveTo(10.85f, 8f)
                        lineToRelative(-0.85f, -0.85f)
                        verticalLineToRelative(-1.15f)
                        horizontalLineToRelative(8f)
                        verticalLineToRelative(2f)
                        horizontalLineTo(10.85f)
                        close()
                        moveToRelative(-6.85f, -1.2f)
                        verticalLineToRelative(10.32f)
                        lineToRelative(1.15f, -1.12f)
                        horizontalLineToRelative(8.05f)
                        lineTo(4f, 6.8f)
                        close()
                    }
                }
                .build()
        return speakerNotesOff!!
    }

private var speakerNotesOff: ImageVector? = null
