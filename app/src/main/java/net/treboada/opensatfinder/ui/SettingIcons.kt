/*
 * Copyright (C) 2026 Rafa Couto <caligari@treboada.net>
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Full licence text: LICENSE, at the root of this repository.
 */

package net.treboada.opensatfinder.ui

import androidx.compose.foundation.Canvas
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke

/**
 * The glyphs the settings' section headings carry: drawn rather than imported for the same
 * reason as the gear, because the Material icon set is not on the classpath and four glyphs
 * are not worth the dependency. Each is one drawing on a square box, a tenth of the side for
 * a stroke, so it holds up at the size of a heading.
 */
private const val STROKE = 0.1f

/** A phone standing up, for the heading about the screen. */
@Composable
fun ScreenIcon(
    modifier: Modifier = Modifier,
    color: Color = LocalContentColor.current,
) {
    Canvas(modifier = modifier) {
        val stroke = size.minDimension * STROKE
        drawRoundRect(
            color = color,
            topLeft = Offset(size.width * 0.31f, size.height * 0.06f),
            size = Size(size.width * 0.38f, size.height * 0.88f),
            cornerRadius = CornerRadius(size.width * 0.09f),
            style = Stroke(width = stroke),
        )
        // The line a phone carries under its screen, which says "phone" where a bare
        // rectangle could be a window. Kept clear of the bottom edge, or at heading size the
        // two would read as one thick border.
        drawLine(
            color = color,
            start = Offset(size.width * 0.44f, size.height * 0.76f),
            end = Offset(size.width * 0.56f, size.height * 0.76f),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
    }
}

/** Half lit, half dark, for the heading that decides which scheme the app wears. */
@Composable
fun ContrastIcon(
    modifier: Modifier = Modifier,
    color: Color = LocalContentColor.current,
) {
    Canvas(modifier = modifier) {
        val stroke = size.minDimension * STROKE
        val disc = size.minDimension * 0.42f
        drawCircle(
            color = color,
            radius = disc,
            style = Stroke(width = stroke),
        )
        drawArc(
            color = color,
            startAngle = -90f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = center - Offset(disc, disc),
            size = Size(disc * 2f, disc * 2f),
        )
    }
}

/** A speaker with two arcs, for the heading that sets how loud the cues are. */
@Composable
fun SpeakerIcon(
    modifier: Modifier = Modifier,
    color: Color = LocalContentColor.current,
) {
    Canvas(modifier = modifier) {
        val stroke = size.minDimension * STROKE
        val body =
            Path().apply {
                moveTo(size.width * 0.08f, size.height * 0.38f)
                lineTo(size.width * 0.28f, size.height * 0.38f)
                lineTo(size.width * 0.50f, size.height * 0.16f)
                lineTo(size.width * 0.50f, size.height * 0.84f)
                lineTo(size.width * 0.28f, size.height * 0.62f)
                lineTo(size.width * 0.08f, size.height * 0.62f)
                close()
            }
        drawPath(path = body, color = color)
        // The sound leaving the cone: two arcs, the near one inside the far one.
        for (reach in listOf(0.20f, 0.36f)) {
            val radius = size.minDimension * reach
            drawArc(
                color = color,
                startAngle = -55f,
                sweepAngle = 110f,
                useCenter = false,
                topLeft = Offset(size.width * 0.50f - radius, size.height * 0.50f - radius),
                size = Size(radius * 2f, radius * 2f),
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
        }
    }
}
