package com.ys.calculator.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.ContentTransform
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ys.calculator.logic.CalcKey
import com.ys.calculator.ui.theme.OneUi

/** Display box, identical in both modes so a mode switch never relayouts the keypad. */
private val DisplayHeight = 152.dp

@Composable
fun CalculatorScreen(
    state: CalcState,
    onKey: (CalcKey) -> Unit,
    onToggleScientific: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenConverter: () -> Unit,
    onOpenAppearance: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(OneUi.colors.background)
            .safeDrawingPadding(),
    ) {
        if (useSideBySide) {
            // Landscape: the window is ~360dp tall, which leaves 135dp for five rows once the display
            // and the top bar have taken theirs - keys 16dp high, and 4dp for the nine scientific
            // rows. So the display moves to the left of the keypad instead of above it, and the
            // keypad gets the full height of the window.
            Row(modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp)) {
                Column(modifier = Modifier.weight(0.86f).fillMaxHeight()) {
                    TopBar(
                        scientific = state.scientific,
                        onOpenHistory = onOpenHistory,
                        onOpenConverter = onOpenConverter,
                        onOpenAppearance = onOpenAppearance,
                        onToggleScientific = onToggleScientific,
                    )
                    Display(state = state, modifier = Modifier.weight(1f))
                }

                Keypad(
                    scientific = state.scientific,
                    degrees = state.degrees,
                    onKey = onKey,
                    modifier = Modifier
                        .weight(1.14f)
                        .fillMaxHeight(),
                    sideBySide = true,
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 4.dp),
            ) {
                TopBar(
                    scientific = state.scientific,
                    onOpenHistory = onOpenHistory,
                    onOpenConverter = onOpenConverter,
                    onOpenAppearance = onOpenAppearance,
                    onToggleScientific = onToggleScientific,
                )

                // The display keeps one height in both modes. Animating it was the reason the mode
                // switch stuttered: every frame of that tween handed the keypad new constraints, so
                // all 36 keys re-measured 60 times a second while a second keypad was fading in on
                // top. Holding the box still leaves the expression where the user was looking and
                // turns the switch into a pure blend of two already-laid-out layers.
                Display(state = state, modifier = Modifier.height(DisplayHeight))

                Spacer(Modifier.height(10.dp))

                // The keypad takes every pixel the display leaves. In basic mode the five rows keep
                // their ~86dp circles and sit at the bottom; in scientific mode the nine rows start
                // lower down the band, the way the stock app hangs them under a wide gap.
                AnimatedContent(
                    targetState = state.scientific,
                    modifier = Modifier.weight(1f),
                    transitionSpec = {
                        // Both keypads fill the same box, so a size animation would only add work: it
                        // is switched off and the two layers cross-fade with a short, shallow lift
                        // instead. The outgoing keypad leaves quickly (120ms) so the incoming one is
                        // never fighting it for attention, and the incoming one is fully in at 200ms
                        // - fast enough to feel like a state change rather than a transition.
                        val incoming = fadeIn(
                            animationSpec = tween(durationMillis = 170, easing = LinearOutSlowInEasing),
                        ) + slideInVertically(
                            animationSpec = tween(durationMillis = 210, easing = FastOutSlowInEasing),
                            initialOffsetY = { it / 34 },
                        )
                        val outgoing = fadeOut(
                            animationSpec = tween(durationMillis = 110, easing = LinearOutSlowInEasing),
                        ) + slideOutVertically(
                            animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing),
                            targetOffsetY = { -it / 60 },
                        )
                        ContentTransform(
                            targetContentEnter = incoming,
                            initialContentExit = outgoing,
                            sizeTransform = null,
                        )
                    },
                    label = "keypad",
                ) { scientific ->
                    Keypad(
                        scientific = scientific,
                        degrees = state.degrees,
                        onKey = onKey,
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                Spacer(Modifier.height(14.dp))
            }
        }
    }
}

@Composable
private fun TopBar(
    scientific: Boolean,
    onOpenHistory: () -> Unit,
    onOpenConverter: () -> Unit,
    onOpenAppearance: () -> Unit,
    onToggleScientific: () -> Unit,
) {
    val colors = OneUi.colors

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TopBarButton(
            icon = Icons.Outlined.History,
            label = "History",
            onClick = onOpenHistory,
        )

        Spacer(Modifier.weight(1f))

        TopBarButton(
            icon = Icons.Outlined.Palette,
            label = "Appearance",
            onClick = onOpenAppearance,
        )
        TopBarButton(
            icon = SamsungIcons.Ruler,
            label = "Unit converter",
            onClick = onOpenConverter,
            iconSize = 25.dp,
        )
        // The toggle shows the mode it switches to, the way the stock app does: a plain calculator
        // when the scientific rows are open, a radical one when they are not.
        TopBarButton(
            icon = if (scientific) SamsungIcons.BasicCalculator else SamsungIcons.ScientificCalculator,
            label = if (scientific) "Basic mode" else "Scientific mode",
            onClick = onToggleScientific,
            iconSize = 25.dp,
        )
    }
}

@Composable
private fun TopBarButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    iconSize: Dp = 23.dp,
) {
    val colors = OneUi.colors
    IconButton(onClick = onClick, modifier = Modifier.size(42.dp)) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = colors.keyLabel,
            modifier = Modifier.size(iconSize),
        )
    }
}

/** Display sizes in 2sp steps, smallest first - the ladder the expression shrinks along. */
private val DisplaySizes: List<Float> = (24..56 step 2).map { it.toFloat() }

@Composable
private fun Display(state: CalcState, modifier: Modifier = Modifier) {
    val colors = OneUi.colors
    val measurer = rememberTextMeasurer()
    val scrollState = rememberScrollState()
    val text = state.primaryText
    val textColor = if (state.invalid) colors.danger else colors.keyLabel

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.Bottom,
        horizontalAlignment = Alignment.End,
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val availableWidth = constraints.maxWidth

            val fontSize = remember(text, availableWidth, state.invalid) {
                // One UI sets the expression large and only steps down when it has to; 56sp keeps a
                // short expression (or a plain "0") noticeably bigger than the old 50sp ceiling.
                val limit = (availableWidth - 40).coerceAtLeast(80)
                fun fits(size: Float): Boolean = measurer.measure(
                    text = AnnotatedString(text),
                    style = TextStyle(fontSize = size.sp),
                    maxLines = 1,
                    softWrap = false,
                ).size.width <= limit

                // Fast path first. The display almost always holds something short - "0" on the
                // very first frame, a few digits while typing - and that fits at the top step, so
                // one layout answers it. The search below only runs when even 56sp overflows, and
                // then it is a binary search (five layouts) rather than the seventeen a linear walk
                // used to cost on every keystroke of a long expression.
                if (fits(DisplaySizes.last())) {
                    DisplaySizes.last().sp
                } else {
                    var low = 0
                    var high = DisplaySizes.lastIndex - 1
                    var best = DisplaySizes.first()
                    while (low <= high) {
                        val mid = (low + high) / 2
                        if (fits(DisplaySizes[mid])) {
                            best = DisplaySizes[mid]
                            low = mid + 1
                        } else {
                            high = mid - 1
                        }
                    }
                    best.sp
                }
            }

            LaunchedEffect(text) { scrollState.animateScrollTo(scrollState.maxValue) }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(scrollState),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End,
            ) {
                Text(
                    text = text,
                    color = textColor,
                    style = remember(fontSize) {
                        TextStyle(fontSize = fontSize, letterSpacing = (-0.5).sp)
                    },
                    maxLines = 1,
                    softWrap = false,
                )
                if (!state.justEvaluated) {
                    Spacer(Modifier.width(3.dp))
                    BlinkingCaret(
                        color = colors.accent,
                        height = (fontSize.value * 0.86f).dp,
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(38.dp),
            contentAlignment = Alignment.CenterEnd,
        ) {
            val preview = state.previewText
            if (preview != null) {
                Text(
                    text = preview,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 27.sp),
                    color = colors.keyLabel.copy(alpha = 0.45f),
                    maxLines = 1,
                )
            }
        }
    }
}
