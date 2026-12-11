package com.ys.calculator.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.BoxWithConstraintsScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * A One UI key: a flat filled shape that lifts on a soft shadow in light mode and dips slightly
 * when pressed. The shadow colour is passed in so dark mode can switch it off entirely.
 */
@Composable
fun KeySurface(
    containerColor: Color,
    shape: Shape,
    modifier: Modifier = Modifier,
    shadowColor: Color = Color.Transparent,
    elevation: Dp = 0.dp,
    contentColor: Color = Color.Unspecified,
    onClick: () -> Unit,
    content: @Composable BoxScope.() -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 1100f),
        label = "key-press",
    )

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .then(
                if (elevation > 0.dp && shadowColor != Color.Transparent) {
                    Modifier.shadow(elevation, shape, ambientColor = shadowColor, spotColor = shadowColor)
                } else {
                    Modifier
                }
            )
            .clip(shape)
            .background(containerColor)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = contentColor.takeIf { it != Color.Unspecified } ?: Color.Gray),
            ) {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onClick()
            },
        contentAlignment = Alignment.Center,
        content = content,
    )
}

/**
 * Blinking insertion caret shown at the end of the expression, like the stock app.
 *
 * The alpha is read inside [graphicsLayer], i.e. in the draw phase, so the animation never
 * recomposes anything - a caret that recomposed at 60fps was the main reason the screen kept the
 * main thread busy while the user was just looking at it.
 */
@Composable
fun BlinkingCaret(color: Color, height: Dp, modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "caret")
    val alpha = transition.animateFloat(
        initialValue = 1f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 530),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "caret-alpha",
    )
    Box(
        modifier = modifier
            .size(width = 2.dp, height = height)
            .graphicsLayer { this.alpha = alpha.value * 0.9f }
            .background(color),
    )
}

/**
 * Shrinks the font until the text fits on one line, then lets the caller scroll if even the
 * smallest size overflows.
 */
@Composable
fun FittingText(
    text: String,
    style: TextStyle,
    maxSize: TextUnit,
    minSize: TextUnit,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    textAlign: TextAlign = TextAlign.End,
): TextUnit {
    val measurer = rememberTextMeasurer()
    var result = maxSize
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val availableWidth = constraints.maxWidth
        result = remember(text, availableWidth, maxSize, minSize, style) {
            // Binary search over the 2sp steps instead of walking down one step at a time: the ladder
            // is monotonic in width, so five measurements replace up to seventeen.
            val steps = ((maxSize.value - minSize.value) / 2f).toInt().coerceAtLeast(0)
            var low = 0
            var high = steps
            var best = minSize.value
            while (low <= high) {
                val mid = (low + high) / 2
                val candidate = minSize.value + mid * 2f
                val layout = measurer.measure(
                    text = AnnotatedString(text),
                    style = style.copy(fontSize = candidate.sp),
                    maxLines = 1,
                    softWrap = false,
                )
                if (layout.size.width <= availableWidth) {
                    best = candidate
                    low = mid + 1
                } else {
                    high = mid - 1
                }
            }
            best.sp
        }
    }
    return result
}

@Composable
fun KeyLabel(
    text: String,
    color: Color,
    fontSize: TextUnit,
    weight: FontWeight = FontWeight.Normal,
) {
    Text(
        text = text,
        color = color,
        style = TextStyle(fontSize = fontSize, fontWeight = weight, letterSpacing = 0.sp),
        maxLines = 1,
    )
}

/** Height helper used by the keypad so every row is sized from the available space. */
@Composable
fun RowHeightProbe(height: Dp, modifier: Modifier = Modifier) {
    Box(modifier.height(height))
}

/**
 * True when the window cannot hold a display above a keypad and the two have to sit side by side.
 *
 * Read from the window size rather than from the orientation flag: a phone on its side is wide, a
 * phone in split screen is short, and a freeform window on a desktop can be both. All three need the
 * same layout, and the orientation flag only describes the first one.
 */
val BoxWithConstraintsScope.useSideBySide: Boolean
    get() = maxWidth > maxHeight || maxHeight < 460.dp
