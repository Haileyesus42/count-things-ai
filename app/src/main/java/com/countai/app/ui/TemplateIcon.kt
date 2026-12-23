package com.countai.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.countai.app.data.Shape

/** Flat pictogram per template shape, drawn on a 48-unit grid. Amber = the thing counted. */
@Composable
fun TemplateIcon(shape: Shape, ink: Color, amber: Color, modifier: Modifier) {
    Canvas(modifier) {
        val u = size.minDimension / 48f
        fun o(x: Float, y: Float) = Offset(x * u, y * u)
        val stroke = Stroke(width = 2.5f * u)
        when (shape) {
            Shape.AUTO -> {
                // Sparkle: the AI decides.
                spark(o(22f, 24f), 13f * u, amber)
                spark(o(36f, 12f), 6f * u, ink)
            }
            Shape.ENDS -> for (r in 0..2) for (k in 0..2) {
                val x = 12f + k * 12f + if (r == 1) 6f else 0f
                if (x < 42f) drawCircle(amber, 5f * u, o(x, 12f + r * 11f))
            }
            Shape.RINGS -> for (r in 0..1) for (k in 0..2) drawCircle(amber, 6.5f * u, o(11f + k * 13f, 17f + r * 14f), style = stroke)
            Shape.BLOCKS -> for (r in 0..2) for (k in 0..1) {
                val shift = if (r == 1) 6f else 0f
                drawRoundRect(amber, o(5f + shift + k * 19f, 8f + r * 12f), Size(17f * u, 10f * u), CornerRadius(2f * u))
            }
            Shape.SHEETS -> for (i in 0..3) drawRoundRect(amber, o(6f, 9f + i * 8f), Size(36f * u, 5f * u), CornerRadius(1.5f * u))
            Shape.SACKS -> for (k in 0..1) {
                val x = 6f + k * 19f
                val p = Path().apply {
                    moveTo((x + 3f) * u, 12f * u); lineTo((x + 14f) * u, 12f * u)
                    lineTo((x + 17f) * u, 38f * u); lineTo(x * u, 38f * u); close()
                }
                drawPath(p, amber)
                drawLine(ink, o(x + 4f, 12f), o(x + 13f, 12f), strokeWidth = 2.5f * u)
            }
            Shape.OVALS -> for (r in 0..1) for (k in 0..2) drawOval(amber, o(5f + k * 13f, 9f + r * 16f), Size(11f * u, 14f * u))
            Shape.BIRDS -> for (k in 0..1) {
                val x = 8f + k * 18f
                drawOval(amber, o(x, 20f), Size(16f * u, 14f * u))
                drawCircle(amber, 4.5f * u, o(x + 13f, 18f))
                drawLine(ink, o(x + 17f, 18f), o(x + 20f, 19f), strokeWidth = 2f * u)
            }
            Shape.PILLS -> for (r in 0..2) {
                val y = 10f + r * 11f
                drawRoundRect(amber, o(8f + (r % 2) * 6f, y), Size(26f * u, 8f * u), CornerRadius(4f * u))
            }
            Shape.BOXES -> for (r in 0..1) for (k in 0..1) {
                drawRoundRect(amber, o(7f + k * 18f, 8f + r * 17f), Size(15f * u, 14f * u), CornerRadius(2f * u))
                drawLine(ink, o(14.5f + k * 18f, 8f + r * 17f), o(14.5f + k * 18f, 14f + r * 17f), strokeWidth = 1.5f * u)
            }
            Shape.BOTTLES -> for (k in 0..2) {
                val x = 8f + k * 12f
                drawRoundRect(amber, o(x, 18f), Size(9f * u, 22f * u), CornerRadius(2.5f * u))
                drawRect(amber, o(x + 2.5f, 9f), Size(4f * u, 10f * u))
            }
            Shape.ANIMALS -> for (k in 0..1) {
                val x = 4f + k * 21f
                drawOval(amber, o(x, 16f), Size(18f * u, 11f * u))
                drawCircle(amber, 4f * u, o(x + 18f, 15f))
                drawLine(amber, o(x + 4f, 26f), o(x + 4f, 34f), strokeWidth = 2.5f * u)
                drawLine(amber, o(x + 14f, 26f), o(x + 14f, 34f), strokeWidth = 2.5f * u)
            }
            Shape.PLANTS -> for (k in 0..2) {
                val x = 10f + k * 14f
                drawLine(ink, o(x, 38f), o(x, 22f), strokeWidth = 2f * u)
                drawOval(amber, o(x - 9f, 14f), Size(9f * u, 6f * u))
                drawOval(amber, o(x, 18f), Size(9f * u, 6f * u))
            }
            Shape.PEOPLE -> for (k in 0..2) {
                val x = 10f + k * 14f
                drawCircle(amber, 4.5f * u, o(x, 15f))
                drawRoundRect(amber, o(x - 6f, 22f), Size(12f * u, 16f * u), CornerRadius(5f * u))
            }
        }
    }
}

private fun DrawScope.spark(c: Offset, r: Float, color: Color) {
    val p = Path().apply {
        moveTo(c.x, c.y - r)
        quadraticTo(c.x, c.y, c.x + r, c.y)
        quadraticTo(c.x, c.y, c.x, c.y + r)
        quadraticTo(c.x, c.y, c.x - r, c.y)
        quadraticTo(c.x, c.y, c.x, c.y - r)
        close()
    }
    drawPath(p, color)
}
