package com.ys.calculator.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ys.calculator.logic.CalcKey
import com.ys.calculator.logic.Symbols
import com.ys.calculator.ui.theme.OneUi

enum class KeyKind { Digit, Operator, Danger, Plain, Accent, Sci }

/** Every key is a 50% rounded rectangle: a circle when the key is square, a pill when it is wide. */
private val PillShape = RoundedCornerShape(percent = 50)

data class KeySpec(
    val label: String,
    val kind: KeyKind,
    val key: CalcKey,
    val icon: ImageVector? = null,
    val description: String = "",
)

private fun digitKey(d: Char) = KeySpec(d.toString(), KeyKind.Digit, CalcKey.Digit(d))

private val BasicRows: List<List<KeySpec>> = listOf(
    listOf(
        KeySpec("C", KeyKind.Danger, CalcKey.Clear),
        KeySpec("", KeyKind.Danger, CalcKey.Backspace, Icons.AutoMirrored.Outlined.Backspace, "Delete"),
        KeySpec("%", KeyKind.Plain, CalcKey.Percent),
        KeySpec("÷", KeyKind.Operator, CalcKey.Operator(Symbols.DIVIDE)),
    ),
    listOf(
        digitKey('7'), digitKey('8'), digitKey('9'),
        KeySpec("×", KeyKind.Operator, CalcKey.Operator(Symbols.TIMES)),
    ),
    listOf(
        digitKey('4'), digitKey('5'), digitKey('6'),
        KeySpec("−", KeyKind.Operator, CalcKey.Operator(Symbols.MINUS)),
    ),
    listOf(
        digitKey('1'), digitKey('2'), digitKey('3'),
        KeySpec("+", KeyKind.Operator, CalcKey.Operator(Symbols.PLUS)),
    ),
    listOf(
        KeySpec("( )", KeyKind.Plain, CalcKey.Parenthesis),
        digitKey('0'),
        KeySpec(".", KeyKind.Digit, CalcKey.Decimal),
        KeySpec("=", KeyKind.Accent, CalcKey.Equals),
    ),
)

/** The four function rows on their own: stacked above the digits in portrait, left of them in landscape. */
private val ScientificOnlyRows: List<List<KeySpec>> = listOf(
    listOf(
        KeySpec("", KeyKind.Sci, CalcKey.Swap, SamsungIcons.Swap, "Swap operands"),
        KeySpec("Rad", KeyKind.Sci, CalcKey.AngleMode),
        KeySpec("√", KeyKind.Sci, CalcKey.Function("√")),
        KeySpec("|x|", KeyKind.Sci, CalcKey.Absolute),
    ),
    listOf(
        KeySpec("sin", KeyKind.Sci, CalcKey.Function("sin")),
        KeySpec("cos", KeyKind.Sci, CalcKey.Function("cos")),
        KeySpec("tan", KeyKind.Sci, CalcKey.Function("tan")),
        KeySpec("π", KeyKind.Sci, CalcKey.ConstantPi),
    ),
    listOf(
        KeySpec("ln", KeyKind.Sci, CalcKey.Function("ln")),
        KeySpec("log", KeyKind.Sci, CalcKey.Function("log")),
        KeySpec("1/x", KeyKind.Sci, CalcKey.Reciprocal),
        KeySpec("e", KeyKind.Sci, CalcKey.ConstantE),
    ),
    listOf(
        KeySpec("eˣ", KeyKind.Sci, CalcKey.Exponential),
        KeySpec("x²", KeyKind.Sci, CalcKey.Square),
        KeySpec("xʸ", KeyKind.Sci, CalcKey.Power),
        KeySpec("+/−", KeyKind.Sci, CalcKey.Sign),
    ),
)

private val ScientificRows: List<List<KeySpec>> = ScientificOnlyRows + BasicRows

/**
 * The keypad. In portrait the scientific rows stack above the digit rows; in landscape the window is
 * too short for nine rows (they land at ~26dp, half a fingertip), so the function block moves to the
 * left of the digit block and the whole pad becomes eight columns by five rows.
 */
@Composable
fun Keypad(
    scientific: Boolean,
    degrees: Boolean,
    onKey: (CalcKey) -> Unit,
    modifier: Modifier = Modifier,
    sideBySide: Boolean = false,
) {
    if (sideBySide && scientific) {
        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            KeyGrid(
                rows = ScientificOnlyRows,
                degrees = degrees,
                onKey = onKey,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                horizontalGap = 10.dp,
                sidePadding = 12.dp,
                verticalPadding = 6.dp,
                minGap = 6.dp,
                maxGap = 14.dp,
                maxKeyHeight = 62.dp,
            )
            KeyGrid(
                rows = BasicRows,
                degrees = degrees,
                onKey = onKey,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                horizontalGap = 10.dp,
                sidePadding = 12.dp,
                verticalPadding = 6.dp,
                minGap = 6.dp,
                maxGap = 14.dp,
                maxKeyHeight = 62.dp,
            )
        }
        return
    }

    KeyGrid(
        rows = if (scientific) ScientificRows else BasicRows,
        degrees = degrees,
        onKey = onKey,
        modifier = modifier.fillMaxWidth(),
        horizontalGap = if (scientific) 21.dp else 13.5.dp,
        sidePadding = if (scientific) 18.dp else 14.dp,
        // Landscape has no height to spare, but a keypad whose first row sits on the very top edge
        // reads as clipped rather than as full. Six dp of breathing room is enough at 411dp tall.
        verticalPadding = if (sideBySide) 6.dp else 0.dp,
        minGap = if (scientific) 6.dp else 14.dp,
        maxGap = 22.dp,
        maxKeyHeight = if (scientific) 56.dp else 96.dp,
        // The scientific block hangs below a wide gap under the display, the way the stock app does:
        // letting the nine rows climb up into that gap is what made the keypad look pinned to the
        // result. The inset pushes the first row down; the rows give up the height by tightening
        // their gaps rather than by shrinking the keys. Landscape has no height to give away, so the
        // inset is zero whenever the two blocks sit side by side.
        topInsetFraction = if (scientific) 0.14f else 0f,
        topInsetMax = 70.dp,
    )
}

/** One block of four columns. Sizes every key from the space the block was handed. */
@Composable
private fun KeyGrid(
    rows: List<List<KeySpec>>,
    degrees: Boolean,
    onKey: (CalcKey) -> Unit,
    modifier: Modifier = Modifier,
    horizontalGap: Dp,
    sidePadding: Dp,
    minGap: Dp,
    maxGap: Dp,
    maxKeyHeight: Dp,
    maxKeyWidth: Dp = 96.dp,
    verticalPadding: Dp = 0.dp,
    topInsetFraction: Float = 0f,
    topInsetMax: Dp = 0.dp,
) {
    val colors = OneUi.colors

    BoxWithConstraints(modifier = modifier) {
        // Measured off the stock app: on a 411dp-wide phone the keys are ~83dp wide with a 13.5dp
        // gutter and an 18dp side margin, and the row height does the rest. The keys always fill
        // their column - they are wide pills in scientific mode (wider than tall) and circles in
        // basic mode, where the row is as tall as the column is wide. Drawing them as small circles
        // in the middle of a wide cell is what made the keypad look wrong before.
        val topInset = if (topInsetFraction > 0f) minOf(topInsetMax, maxHeight * topInsetFraction) else 0.dp

        val cellWidth = (maxWidth - sidePadding * 2 - horizontalGap * 3) / 4
        // Landscape hands the pad a pane that is wider than five short rows need, which turned the
        // basic keypad into 130dp slabs. Past 96dp a key stops reading as a key, so the row is capped
        // and centred instead of stretched. Portrait never reaches the cap, so it keeps the exact
        // weighted layout it has always had - down to the pixel the snapshots pin.
        val capped = cellWidth > maxKeyWidth
        val keyWidth = if (capped) maxKeyWidth else cellWidth

        // Rows share whatever vertical space the screen hands over, so the nine scientific rows grow
        // into the band that used to sit empty above the keypad instead of being squeezed into the
        // five-row footprint. Two things stop that from turning the keypad into slabs: a key is never
        // taller than it is wide, and the scientific rows are capped just above the stock 48.5dp so
        // they still read as the same keypad as basic mode. Whatever height is left over goes into
        // the gaps, which is how One UI spreads its rows over a tall screen.
        val usableHeight = (maxHeight - topInset - verticalPadding * 2).coerceAtLeast(0.dp)
        val rowSpace = ((usableHeight - minGap * (rows.size - 1)) / rows.size).coerceAtLeast(0.dp)
        val keyHeight = minOf(keyWidth, rowSpace, maxKeyHeight)
        val verticalGap = if (rows.size > 1) {
            ((usableHeight - keyHeight * rows.size) / (rows.size - 1)).coerceIn(minGap, maxGap)
        } else {
            minGap
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()
                .padding(
                    start = sidePadding,
                    end = sidePadding,
                    top = topInset + verticalPadding,
                    bottom = verticalPadding,
                ),
            verticalArrangement = Arrangement.spacedBy(verticalGap, Alignment.Bottom),
        ) {
            rows.forEach { row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(keyHeight),
                    horizontalArrangement = if (capped) {
                        Arrangement.spacedBy(horizontalGap, Alignment.CenterHorizontally)
                    } else {
                        Arrangement.spacedBy(horizontalGap)
                    },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    row.forEach { spec ->
                        val container = when (spec.kind) {
                            KeyKind.Digit, KeyKind.Plain -> colors.key
                            KeyKind.Operator -> colors.operatorKey
                            KeyKind.Danger -> colors.key
                            KeyKind.Accent -> colors.accent
                            KeyKind.Sci -> colors.functionKey
                        }
                        val labelColor = when (spec.kind) {
                            KeyKind.Digit, KeyKind.Plain -> colors.keyLabel
                            KeyKind.Operator -> colors.operatorLabel
                            KeyKind.Danger -> colors.danger
                            KeyKind.Accent -> colors.onAccent
                            KeyKind.Sci -> colors.functionLabel
                        }
                        val isPill = spec.kind == KeyKind.Sci
                        val label = if (spec.key == CalcKey.AngleMode) {
                            if (degrees) "Deg" else "Rad"
                        } else {
                            spec.label
                        }

                        KeySurface(
                            containerColor = container,
                            shape = PillShape,
                            shadowColor = colors.shadow,
                            elevation = if (colors.isDark) 0.dp else 3.dp,
                            contentColor = labelColor,
                            onClick = { onKey(spec.key) },
                            modifier = (if (capped) Modifier.width(keyWidth) else Modifier.weight(1f))
                                .height(keyHeight),
                        ) {
                            if (spec.icon != null) {
                                Icon(
                                    imageVector = spec.icon,
                                    contentDescription = spec.description,
                                    tint = labelColor,
                                    modifier = Modifier.size(
                                        if (isPill) keyHeight * 0.46f else keyHeight * 0.44f,
                                    ),
                                )
                            } else {
                                KeyLabel(
                                    text = label,
                                    color = labelColor,
                                    fontSize = if (isPill) {
                                        // Scientific pills carry short words, so they sit smaller
                                        // than the round keys - but not by the 2.3x the stock app
                                        // used to get away with: at 13sp on a dark tinted pill the
                                        // labels read as smudges next to the 30sp digits. 0.28 of
                                        // the key height lands near 15.5sp, and the medium weight
                                        // keeps the strokes from thinning out.
                                        (keyHeight.value * 0.28f).coerceIn(12f, 17f).sp
                                    } else {
                                        // Digits and operators fill the key the way the stock app
                                        // does (~55% of its height) instead of floating inside it.
                                        (keyHeight.value * 0.55f).coerceIn(24f, 38f).sp
                                    },
                                    weight = if (isPill) FontWeight.Medium else FontWeight.Normal,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
