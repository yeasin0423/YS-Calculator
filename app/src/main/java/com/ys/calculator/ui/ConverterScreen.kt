package com.ys.calculator.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ys.calculator.logic.ConversionUnit
import com.ys.calculator.logic.UnitCategory
import com.ys.calculator.ui.theme.OneUi

@Composable
fun ConverterScreen(
    state: ConverterState,
    onBack: () -> Unit,
    onCategory: (UnitCategory) -> Unit,
    onFromUnit: (Int) -> Unit,
    onToUnit: (Int) -> Unit,
    onDigit: (Char) -> Unit,
    onDecimal: () -> Unit,
    onClear: () -> Unit,
    onBackspace: () -> Unit,
    onSign: () -> Unit,
    onSwap: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = OneUi.colors

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .safeDrawingPadding(),
    ) {
        if (useSideBySide) {
            // Landscape. Two 118dp fields, a title bar and a tab strip add up to ~344dp, which is
            // more than the whole window: the fields were clipped and the keypad was pushed off the
            // bottom edge. The fields go in a column on the left and the keypad takes the right,
            // where four rows fit comfortably.
            Row(modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp)) {
                Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    ConverterHeader(
                        category = state.category,
                        onBack = onBack,
                        onCategory = onCategory,
                        compact = true,
                    )
                    UnitField(
                        unit = state.from,
                        value = state.fromText,
                        units = state.units,
                        onSelectUnit = onFromUnit,
                        emphasize = true,
                        modifier = Modifier.weight(1f),
                    )
                    HorizontalDivider(color = colors.divider)
                    UnitField(
                        unit = state.to,
                        value = state.toText,
                        units = state.units,
                        onSelectUnit = onToUnit,
                        emphasize = false,
                        modifier = Modifier.weight(1f),
                    )
                    HorizontalDivider(color = colors.divider)
                }

                ConverterKeypad(
                    onDigit = onDigit,
                    onDecimal = onDecimal,
                    onClear = onClear,
                    onBackspace = onBackspace,
                    onSign = onSign,
                    onSwap = onSwap,
                    modifier = Modifier
                        .weight(0.92f)
                        .fillMaxHeight(),
                    verticalPadding = 6.dp,
                )
            }
        } else {
            Column(modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp)) {
                ConverterHeader(
                    category = state.category,
                    onBack = onBack,
                    onCategory = onCategory,
                )

                UnitField(
                    unit = state.from,
                    value = state.fromText,
                    units = state.units,
                    onSelectUnit = onFromUnit,
                    emphasize = true,
                    modifier = Modifier.height(118.dp),
                )

                HorizontalDivider(color = colors.divider)

                UnitField(
                    unit = state.to,
                    value = state.toText,
                    units = state.units,
                    onSelectUnit = onToUnit,
                    emphasize = false,
                    modifier = Modifier.height(118.dp),
                )

                HorizontalDivider(color = colors.divider)

                Spacer(Modifier.weight(1f))

                ConverterKeypad(
                    onDigit = onDigit,
                    onDecimal = onDecimal,
                    onClear = onClear,
                    onBackspace = onBackspace,
                    onSign = onSign,
                    onSwap = onSwap,
                )

                Spacer(Modifier.height(18.dp))
            }
        }
    }
}

/** Title bar plus the category chips. Shared by both layouts so they cannot drift apart. */
@Composable
private fun ConverterHeader(
    category: UnitCategory,
    onBack: () -> Unit,
    onCategory: (UnitCategory) -> Unit,
    compact: Boolean = false,
) {
    val colors = OneUi.colors

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(if (compact) 48.dp else 52.dp)
            .padding(start = 4.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack, modifier = Modifier.size(42.dp)) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                contentDescription = "Back",
                tint = colors.keyLabel,
                modifier = Modifier.size(26.dp),
            )
        }
        Text(
            text = "Unit converter",
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold,
            color = colors.keyLabel,
        )
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        UnitCategory.entries.forEach { item ->
            val selected = item == category
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(percent = 50))
                    .background(if (selected) colors.operatorKey else Color.Transparent)
                    .clickable { onCategory(item) }
                    .padding(horizontal = 18.dp, vertical = if (compact) 7.dp else 10.dp),
            ) {
                Text(
                    text = item.label,
                    fontSize = 15.sp,
                    fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
                    color = if (selected) colors.keyLabel else colors.keyLabel.copy(alpha = 0.55f),
                )
            }
        }
    }

    Spacer(Modifier.height(if (compact) 8.dp else 12.dp))
    HorizontalDivider(color = colors.divider)
}

@Composable
private fun UnitField(
    unit: ConversionUnit,
    value: String,
    units: List<ConversionUnit>,
    onSelectUnit: (Int) -> Unit,
    emphasize: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = OneUi.colors
    var expanded by remember { mutableStateOf(false) }
    val measurer = rememberTextMeasurer()

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { expanded = true }
                    .padding(vertical = 8.dp, horizontal = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = unit.name,
                    fontSize = 16.sp,
                    color = colors.keyLabel,
                )
                Icon(
                    imageVector = Icons.Rounded.ArrowDropDown,
                    contentDescription = null,
                    tint = colors.keyLabel.copy(alpha = 0.7f),
                    modifier = Modifier.size(20.dp),
                )
            }

            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                units.forEachIndexed { index, item ->
                    DropdownMenuItem(
                        text = { Text("${item.name} (${item.symbol})") },
                        onClick = {
                            onSelectUnit(index)
                            expanded = false
                        },
                    )
                }
            }
        }

        Spacer(Modifier.width(12.dp))

        BoxWithConstraints(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterEnd,
        ) {
            val symbolWidth = measurer.measure(
                text = AnnotatedString(unit.symbol),
                style = TextStyle(fontSize = 16.sp),
                maxLines = 1,
                softWrap = false,
            ).size.width
            val gapWidth = with(androidx.compose.ui.platform.LocalDensity.current) { 6.dp.toPx() }
            val limit = (constraints.maxWidth - symbolWidth - gapWidth).toInt().coerceAtLeast(40)

            val fontSize = remember(value, limit) {
                var candidate = if (emphasize) 36f else 34f
                while (candidate > 16f) {
                    val layout = measurer.measure(
                        text = AnnotatedString(value),
                        style = TextStyle(fontSize = candidate.sp),
                        maxLines = 1,
                        softWrap = false,
                    )
                    if (layout.size.width <= limit) break
                    candidate -= 2f
                }
                candidate.sp
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = value,
                    fontSize = fontSize,
                    color = colors.keyLabel,
                    maxLines = 1,
                    softWrap = false,
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = unit.symbol,
                    fontSize = 16.sp,
                    color = colors.keyLabel.copy(alpha = 0.6f),
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }
    }
}

@Composable
private fun ConverterKeypad(
    onDigit: (Char) -> Unit,
    onDecimal: () -> Unit,
    onClear: () -> Unit,
    onBackspace: () -> Unit,
    onSign: () -> Unit,
    onSwap: () -> Unit,
    modifier: Modifier = Modifier,
    verticalPadding: Dp = 0.dp,
) {
    val colors = OneUi.colors

    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val horizontalGap = 13.dp
        val sidePadding = 14.dp
        val verticalGap = 14.dp
        val cellWidth = (maxWidth - sidePadding * 2 - horizontalGap * 3) / 4
        val rowHeight = minOf(
            cellWidth,
            (maxHeight - verticalPadding * 2 - verticalGap * 3) / 4,
        ).coerceAtLeast(0.dp)
        val diameter = minOf(cellWidth, rowHeight)

        val rows: List<List<Pair<String, () -> Unit>>> = listOf(
            listOf(
                "7" to { onDigit('7') },
                "8" to { onDigit('8') },
                "9" to { onDigit('9') },
                "C" to onClear,
            ),
            listOf(
                "4" to { onDigit('4') },
                "5" to { onDigit('5') },
                "6" to { onDigit('6') },
                "⌫" to onBackspace,
            ),
            listOf(
                "1" to { onDigit('1') },
                "2" to { onDigit('2') },
                "3" to { onDigit('3') },
                "↑" to onSwap,
            ),
            listOf(
                "+/−" to onSign,
                "0" to { onDigit('0') },
                "." to onDecimal,
                "↓" to onSwap,
            ),
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = sidePadding, vertical = verticalPadding),
            verticalArrangement = Arrangement.spacedBy(verticalGap),
        ) {
            rows.forEach { row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(diameter),
                    horizontalArrangement = Arrangement.spacedBy(horizontalGap),
                ) {
                    row.forEach { (label, action) ->
                        val isDanger = label == "C" || label == "⌫"
                        val isAccent = label == "↑" || label == "↓"

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            contentAlignment = Alignment.Center,
                        ) {
                            KeySurface(
                                containerColor = if (isAccent) colors.accent else colors.key,
                                shape = CircleShape,
                                shadowColor = colors.shadow,
                                elevation = if (colors.isDark) 0.dp else 3.dp,
                                contentColor = when {
                                    isAccent -> colors.onAccent
                                    isDanger -> colors.danger
                                    else -> colors.keyLabel
                                },
                                onClick = action,
                                modifier = Modifier.size(diameter),
                            ) {
                                when (label) {
                                    "⌫" -> Icon(
                                        imageVector = Icons.AutoMirrored.Outlined.Backspace,
                                        contentDescription = "Delete",
                                        tint = colors.danger,
                                        modifier = Modifier.size(diameter * 0.42f),
                                    )

                                    "↑" -> Icon(
                                        imageVector = Icons.Rounded.ArrowUpward,
                                        contentDescription = "Swap units",
                                        tint = colors.onAccent,
                                        modifier = Modifier.size(diameter * 0.42f),
                                    )

                                    "↓" -> Icon(
                                        imageVector = Icons.Rounded.ArrowDownward,
                                        contentDescription = "Swap units",
                                        tint = colors.onAccent,
                                        modifier = Modifier.size(diameter * 0.42f),
                                    )

                                    else -> KeyLabel(
                                        text = label,
                                        color = when {
                                            isAccent -> colors.onAccent
                                            isDanger -> colors.danger
                                            else -> colors.keyLabel
                                        },
                                        fontSize = (diameter.value * 0.42f).coerceIn(13f, 34f).sp,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
