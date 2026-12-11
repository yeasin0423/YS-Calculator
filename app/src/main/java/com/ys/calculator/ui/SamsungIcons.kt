package com.ys.calculator.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

/**
 * The toolbar glyphs, drawn the way One UI draws them instead of borrowed from Material.
 *
 * Material's equivalents (`Straighten` for the converter, `OpenInFull`/`CloseFullscreen` for the
 * scientific toggle) use a different stroke weight and a different metaphor, so the top bar used to
 * look like a different app next to the keypad. These three are traced from the stock calculator:
 * a calculator frame holding `+` and `÷` for basic mode, the same frame holding `√` for scientific
 * mode, and a tilted ruler for the unit converter.
 */
object SamsungIcons {

    private const val HEAD_LENGTH = 6.2f
    private const val HEAD_HALF_WIDTH = 3.7f
    private const val SHAFT_WIDTH = 2.3f

    /** 45° unit vector pointing north-east, and its mirror. */
    private const val DX = 0.70710678f
    private const val DY = -0.70710678f

    /** Outline weight of the traced icons - matches One UI's 1.8dp at 24dp. */
    private const val STROKE = 1.8f

    /** The rounded square both calculator glyphs sit in. */
    private const val FRAME_LEFT = 3.4f
    private const val FRAME_TOP = 3.4f
    private const val FRAME_RIGHT = 20.6f
    private const val FRAME_BOTTOM = 20.6f
    private const val FRAME_RADIUS = 4.6f

    val ExpandDiagonal: ImageVector by lazy { buildDiagonal(expand = true) }
    val CollapseDiagonal: ImageVector by lazy { buildDiagonal(expand = false) }

    /** Calculator frame with `+` top-left and `÷` bottom-right - "basic mode". */
    val BasicCalculator: ImageVector by lazy {
        ImageVector.Builder(
            name = "BasicCalculator",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            roundRect(
                left = FRAME_LEFT,
                top = FRAME_TOP,
                right = FRAME_RIGHT,
                bottom = FRAME_BOTTOM,
                radius = FRAME_RADIUS,
                width = STROKE,
            )

            // "+" in the upper-left quadrant.
            line(7.15f, 9.1f, 10.85f, 9.1f)
            line(9.0f, 7.25f, 9.0f, 10.95f)

            // "÷" in the lower-right quadrant: dot, bar, dot.
            line(14.2f, 15.1f, 17.6f, 15.1f)
            dot(15.9f, 12.7f, 1.0f)
            dot(15.9f, 17.5f, 1.0f)
        }.build()
    }

    /** The same frame holding a radical sign - "scientific mode". */
    val ScientificCalculator: ImageVector by lazy {
        ImageVector.Builder(
            name = "ScientificCalculator",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            roundRect(
                left = FRAME_LEFT,
                top = FRAME_TOP,
                right = FRAME_RIGHT,
                bottom = FRAME_BOTTOM,
                radius = FRAME_RADIUS,
                width = STROKE,
            )

            // Radical: short lead-in, the V, then the long horizontal roof.
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.7f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(7.2f, 12.9f)
                lineTo(9.3f, 16.5f)
                lineTo(12.4f, 8.4f)
                lineTo(17.0f, 8.4f)
            }
        }.build()
    }

    /** Tilted ruler with four ticks - "unit converter". */
    val Ruler: ImageVector by lazy {
        ImageVector.Builder(
            name = "Ruler",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            // A 17.2 x 5.4 rectangle rotated -45°, so the long axis runs bottom-left to top-right.
            val halfLength = 8.6f
            val halfWidth = 3.0f
            val corner = 1.3f
            val ux = 0.70710678f
            val uy = -0.70710678f
            val px = 0.70710678f
            val py = 0.70710678f

            fun x(along: Float, across: Float) = 12f + ux * along + px * across
            fun y(along: Float, across: Float) = 12f + uy * along + py * across

            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = STROKE,
                strokeLineJoin = StrokeJoin.Round,
                strokeLineCap = StrokeCap.Round,
            ) {
                // Corners are rounded with quadratics - a sharp 45° corner reads as a pencil tip.
                moveTo(x(-halfLength + corner, halfWidth), y(-halfLength + corner, halfWidth))
                quadTo(
                    x(-halfLength, halfWidth), y(-halfLength, halfWidth),
                    x(-halfLength, halfWidth - corner), y(-halfLength, halfWidth - corner),
                )
                lineTo(x(-halfLength, -halfWidth + corner), y(-halfLength, -halfWidth + corner))
                quadTo(
                    x(-halfLength, -halfWidth), y(-halfLength, -halfWidth),
                    x(-halfLength + corner, -halfWidth), y(-halfLength + corner, -halfWidth),
                )
                lineTo(x(halfLength - corner, -halfWidth), y(halfLength - corner, -halfWidth))
                quadTo(
                    x(halfLength, -halfWidth), y(halfLength, -halfWidth),
                    x(halfLength, -halfWidth + corner), y(halfLength, -halfWidth + corner),
                )
                lineTo(x(halfLength, halfWidth - corner), y(halfLength, halfWidth - corner))
                quadTo(
                    x(halfLength, halfWidth), y(halfLength, halfWidth),
                    x(halfLength - corner, halfWidth), y(halfLength - corner, halfWidth),
                )
                close()
            }

            // Ticks on the upper-left edge, growing inwards; alternating lengths like a real ruler.
            listOf(
                0.19f to 2.2f,
                0.37f to 1.5f,
                0.55f to 2.2f,
                0.73f to 1.5f,
            ).forEach { (t, len) ->
                val along = -halfLength + 2f * halfLength * t
                path(
                    stroke = SolidColor(Color.Black),
                    strokeLineWidth = 1.55f,
                    strokeLineCap = StrokeCap.Round,
                ) {
                    moveTo(x(along, -halfWidth), y(along, -halfWidth))
                    lineTo(x(along, -halfWidth + len), y(along, -halfWidth + len))
                }
            }
        }.build()
    }

    /**
     * Two arrows pointing opposite ways - the glyph the stock scientific keypad puts on this key.
     * A circular arrow was tried first and lost its head at 22dp; two solid arrows read at any size.
     */
    val Swap: ImageVector by lazy {
        // The glyph is deliberately narrow: spanning the full 24dp box made the key read as a
        // wide, flat bar next to the compact text labels (Rad is 28px wide, |x| only 15px), so it
        // sits at 13.6dp wide inside the box - roughly the footprint of the labels around it.
        val bar = 2.0f        // shaft thickness
        val headHalf = 2.6f   // half the height of a head
        val headLength = 4.2f // how far a head reaches back from its tip
        // Rows are mirrored around the 12f centreline (7.0f apart) and the shaft ends stop half a
        // stroke short of [left]/[right]: a round cap adds bar/2 past the endpoint, so without that
        // inset the capped tail of one arrow stuck out ~1dp further than the pointed tip of the
        // other and the two read as different lengths.
        val rowGap = 7.0f
        val topY = 12f - rowGap / 2f
        val bottomY = 12f + rowGap / 2f
        val left = 5.2f
        val right = 18.8f

        ImageVector.Builder(
            name = "Swap",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            // Upper arrow points left: head at the left edge, shaft running out to the right.
            bar(left + headLength, topY, right - bar / 2f, topY, bar)
            triangle(left, topY, left + headLength, topY, headHalf)

            // Lower arrow points right - the same shape rotated 180 degrees about the centre.
            bar(left + bar / 2f, bottomY, right - headLength, bottomY, bar)
            triangle(right, bottomY, right - headLength, bottomY, headHalf)
        }.build()
    }

    private fun buildDiagonal(expand: Boolean): ImageVector {
        val builder = ImageVector.Builder(
            name = if (expand) "ExpandDiagonal" else "CollapseDiagonal",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        )

        if (expand) {
            // Heads sit at the ends of the shaft and point away from the middle.
            builder.shaft(7.7f, 16.3f, 16.3f, 7.7f)
            builder.head(19.2f, 4.8f, DX, DY)
            builder.head(4.8f, 19.2f, -DX, -DY)
        } else {
            // Heads sit near the middle and point at each other, tails run out to the corners.
            builder.head(10.9f, 13.1f, -DX, -DY)
            builder.head(13.1f, 10.9f, DX, DY)
            builder.shaft(15.3f, 8.7f, 18.9f, 5.1f)
            builder.shaft(8.7f, 15.3f, 5.1f, 18.9f)
        }

        return builder.build()
    }

    // ---------------------------------------------------------------------------------------
    // Small path helpers - the icons above only need these primitives.
    // ---------------------------------------------------------------------------------------

    private fun ImageVector.Builder.line(x1: Float, y1: Float, x2: Float, y2: Float) {
        path(
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.65f,
            strokeLineCap = StrokeCap.Round,
        ) {
            moveTo(x1, y1)
            lineTo(x2, y2)
        }
    }

    private fun ImageVector.Builder.roundRect(
        left: Float,
        top: Float,
        right: Float,
        bottom: Float,
        radius: Float,
        width: Float,
    ) {
        path(
            stroke = SolidColor(Color.Black),
            strokeLineWidth = width,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(left + radius, top)
            lineTo(right - radius, top)
            arcTo(radius, radius, 0f, false, true, right, top + radius)
            lineTo(right, bottom - radius)
            arcTo(radius, radius, 0f, false, true, right - radius, bottom)
            lineTo(left + radius, bottom)
            arcTo(radius, radius, 0f, false, true, left, bottom - radius)
            lineTo(left, top + radius)
            arcTo(radius, radius, 0f, false, true, left + radius, top)
            close()
        }
    }

    private fun ImageVector.Builder.dot(cx: Float, cy: Float, radius: Float) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(cx - radius, cy)
            arcTo(radius, radius, 0f, false, true, cx + radius, cy)
            arcTo(radius, radius, 0f, false, true, cx - radius, cy)
            close()
        }
    }

    private fun ImageVector.Builder.shaft(x1: Float, y1: Float, x2: Float, y2: Float) {
        path(
            stroke = SolidColor(Color.Black),
            strokeLineWidth = SHAFT_WIDTH,
            strokeLineCap = StrokeCap.Round,
        ) {
            moveTo(x1, y1)
            lineTo(x2, y2)
        }
    }

    /** Solid triangle whose apex is at ([ax], [ay]) pointing along the unit vector ([dx], [dy]). */
    private fun ImageVector.Builder.head(ax: Float, ay: Float, dx: Float, dy: Float) {
        val baseX = ax - dx * HEAD_LENGTH
        val baseY = ay - dy * HEAD_LENGTH
        val px = -dy * HEAD_HALF_WIDTH
        val py = dx * HEAD_HALF_WIDTH

        path(fill = SolidColor(Color.Black)) {
            moveTo(ax, ay)
            lineTo(baseX + px, baseY + py)
            lineTo(baseX - px, baseY - py)
            close()
        }
    }

    /** Straight stroke of an arbitrary width - the swap arrows are heavier than the toolbar glyphs. */
    private fun ImageVector.Builder.bar(x1: Float, y1: Float, x2: Float, y2: Float, width: Float) {
        path(
            stroke = SolidColor(Color.Black),
            strokeLineWidth = width,
            strokeLineCap = StrokeCap.Round,
        ) {
            moveTo(x1, y1)
            lineTo(x2, y2)
        }
    }

    /** Solid head whose tip is at ([tipX], [tipY]); the base is a vertical edge at [baseX]. */
    private fun ImageVector.Builder.triangle(
        tipX: Float,
        tipY: Float,
        baseX: Float,
        baseY: Float,
        halfHeight: Float,
    ) {
        path(fill = SolidColor(Color.Black)) {
            moveTo(tipX, tipY)
            lineTo(baseX, baseY - halfHeight)
            lineTo(baseX, baseY + halfHeight)
            close()
        }
    }
}
