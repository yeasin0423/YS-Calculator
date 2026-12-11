package com.ys.calculator.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ys.calculator.R
import com.ys.calculator.BuildConfig
import com.ys.calculator.data.HistoryEntry
import com.ys.calculator.ui.theme.AccentOptions
import com.ys.calculator.ui.theme.MonetPalette
import com.ys.calculator.ui.theme.OneUi
import com.ys.calculator.ui.theme.ThemeMode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistorySheet(
    history: List<HistoryEntry>,
    onDismiss: () -> Unit,
    onSelect: (HistoryEntry) -> Unit,
    onClear: () -> Unit,
) {
    val colors = OneUi.colors

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = colors.background,
        scrimColor = Color.Black.copy(alpha = 0.35f),
        // Both sheets fit on screen, so the half-expanded stop only costs an extra measurement pass
        // and an extra animation segment on the way in.
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 30.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "History",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.keyLabel,
                    modifier = Modifier.weight(1f),
                )
                if (history.isNotEmpty()) {
                    TextButton(onClick = onClear) {
                        Text("Clear all", color = colors.accent)
                    }
                }
            }

            if (history.isEmpty()) {
                Text(
                    text = "No calculations yet",
                    fontSize = 16.sp,
                    color = colors.keyLabel.copy(alpha = 0.5f),
                    modifier = Modifier.padding(vertical = 36.dp),
                )
            } else {
                LazyColumn(modifier = Modifier.heightIn(max = 460.dp)) {
                    items(history, key = { it.id }) { entry ->
                        HistoryRow(entry = entry, onClick = { onSelect(entry) })
                        HorizontalDivider(color = colors.divider)
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryRow(entry: HistoryEntry, onClick: () -> Unit) {
    val colors = OneUi.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 16.dp),
        horizontalAlignment = Alignment.End,
    ) {
        Text(
            text = entry.expression,
            fontSize = 15.sp,
            color = colors.keyLabel.copy(alpha = 0.55f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = entry.result,
            fontSize = 26.sp,
            color = colors.keyLabel,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * Appearance is a full page, not a bottom sheet. The sheet had to inflate a whole ModalBottomSheet
 * (scrim, anchors, drag handling) on every open, and its first frame was the one thing in the app
 * that visibly stuttered. A plain screen with a title bar costs nothing to show and gives the colour
 * grid room to breathe.
 */
@Composable
fun AppearanceScreen(
    mode: ThemeMode,
    accentId: String,
    onModeChange: (ThemeMode) -> Unit,
    onAccentChange: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = OneUi.colors

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .safeDrawingPadding()
            .padding(horizontal = 4.dp),
    ) {
        val sideBySide = useSideBySide

        Column(modifier = Modifier.fillMaxSize()) {
            AppearanceHeader(onBack = onBack)

            if (sideBySide) {
                // Landscape. Stacked, the page is ~430dp tall in a 360dp window, so the version
                // footer was cut in half at the bottom edge. The controls go left, the blurb and the
                // version right, and the whole page fits without scrolling.
                Row(modifier = Modifier.fillMaxSize()) {
                    ThemeControls(
                        mode = mode,
                        accentId = accentId,
                        onModeChange = onModeChange,
                        onAccentChange = onAccentChange,
                        compact = true,
                        modifier = Modifier
                            .weight(1.15f)
                            .fillMaxHeight(),
                    )
                    VerticalDivider(color = colors.divider)
                    AboutBlock(
                        modifier = Modifier
                            .weight(0.85f)
                            .fillMaxHeight(),
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                ) {
                    AppearanceContent(
                        mode = mode,
                        accentId = accentId,
                        onModeChange = onModeChange,
                        onAccentChange = onAccentChange,
                    )
                }
            }
        }
    }
}

@Composable
private fun AppearanceHeader(onBack: () -> Unit) {
    val colors = OneUi.colors

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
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
        Column {
            Text(
                text = "Appearance",
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.keyLabel,
            )
            Text(
                text = stringResource(R.string.app_name_full),
                fontSize = 12.sp,
                color = colors.keyLabel.copy(alpha = 0.5f),
            )
        }
    }
}

/**
 * Version name + code. Read from [BuildConfig], not the package manager: `getPackageInfo` is a
 * binder round-trip to the system server, and it ran inside the composition of the first frame of
 * this page - exactly the frame that has to be cheap.
 */
private fun versionName(): String = "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})"

/** The sheet body, split out so it can be rendered on its own in the screenshot tests. */
@Composable
fun AppearanceContent(
    mode: ThemeMode,
    accentId: String,
    onModeChange: (ThemeMode) -> Unit,
    onAccentChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = OneUi.colors

    Column(modifier = modifier.fillMaxWidth()) {
        ThemeControls(
            mode = mode,
            accentId = accentId,
            onModeChange = onModeChange,
            onAccentChange = onAccentChange,
            compact = false,
        )

        HorizontalDivider(
            modifier = Modifier.padding(horizontal = 24.dp),
            color = colors.divider,
        )

        AboutBlock()
    }
}

/** Theme mode + accent swatches. [compact] is the landscape variant: same controls, tighter spacing. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ThemeControls(
    mode: ThemeMode,
    accentId: String,
    onModeChange: (ThemeMode) -> Unit,
    onAccentChange: (String) -> Unit,
    compact: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = OneUi.colors
    // The app's own theme, not the system one: with the mode set to Dark on a light phone the
    // swatches used to preview the light palettes.
    val dark = colors.isDark
    val scheme = MaterialTheme.colorScheme

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .padding(top = if (compact) 10.dp else 14.dp, bottom = if (compact) 16.dp else 34.dp),
    ) {
        Text(
            text = "Theme",
            fontSize = 14.sp,
            color = colors.keyLabel.copy(alpha = 0.6f),
        )
        Spacer(Modifier.height(if (compact) 8.dp else 12.dp))

        SingleChoiceSegmentedButtonRow(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (compact) 44.dp else 48.dp),
        ) {
            ThemeMode.entries.forEachIndexed { index, item ->
                SegmentedButton(
                    selected = mode == item,
                    onClick = { onModeChange(item) },
                    shape = SegmentedButtonDefaults.itemShape(index, ThemeMode.entries.size),
                ) {
                    Text(item.label, fontSize = 15.sp)
                }
            }
        }

        Spacer(Modifier.height(if (compact) 18.dp else 30.dp))

        Text(
            text = "Accent colour",
            fontSize = 14.sp,
            color = colors.keyLabel.copy(alpha = 0.6f),
        )
        Spacer(Modifier.height(if (compact) 10.dp else 14.dp))

        // The eight seeded swatches are a pure function of (seed, dark), so they are built once per
        // light/dark flip and then reused. Picking an accent used to rebuild all eight gradients -
        // and with them eight shaders - inside the frame that applied the new theme, which is the
        // hitch that was left on this page. Only the wallpaper swatch follows the live scheme.
        val seededSwatches = remember(dark) {
            AccentOptions.map { option ->
                option.seed?.let { seed ->
                    val palette = MonetPalette.scheme(seed, dark)
                    Brush.linearGradient(listOf(palette.primary, palette.primaryContainer))
                }
            }
        }
        val wallpaperSwatch = remember(scheme.primary, scheme.secondary, scheme.tertiary) {
            Brush.sweepGradient(
                listOf(scheme.primary, scheme.tertiary, scheme.secondary, scheme.primary)
            )
        }

        val swatchSize = if (compact) 44.dp else 52.dp

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(if (compact) 12.dp else 16.dp),
            verticalArrangement = Arrangement.spacedBy(if (compact) 12.dp else 16.dp),
        ) {
            AccentOptions.forEachIndexed { index, option ->
                val selected = option.id == accentId
                val swatch = seededSwatches[index] ?: wallpaperSwatch

                Box(
                    modifier = Modifier
                        .size(swatchSize)
                        .clip(CircleShape)
                        .background(swatch)
                        .then(
                            if (selected) {
                                Modifier.border(3.dp, colors.keyLabel, CircleShape)
                            } else {
                                Modifier.border(1.dp, colors.divider, CircleShape)
                            }
                        )
                        .clickable { onAccentChange(option.id) },
                    contentAlignment = Alignment.Center,
                ) {
                    if (selected) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = option.label,
                            tint = Color.White,
                            modifier = Modifier.size(if (compact) 20.dp else 24.dp),
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(if (compact) 12.dp else 20.dp))
        Text(
            text = "Wallpaper follows the colours extracted from your home screen on Android 12 and above.",
            fontSize = 13.sp,
            color = colors.keyLabel.copy(alpha = 0.5f),
        )
    }
}

/** Version, licence line. Its own block so landscape can park it in the right-hand column. */
@Composable
private fun AboutBlock(modifier: Modifier = Modifier) {
    val colors = OneUi.colors
    val appName = stringResource(R.string.app_name_full)

    Column(modifier = modifier.padding(horizontal = 24.dp, vertical = 20.dp)) {
        Text(
            text = "$appName ${versionName()}",
            fontSize = 13.sp,
            color = colors.keyLabel.copy(alpha = 0.5f),
        )
        Text(
            text = "GPL-3.0 · no network permission, no analytics",
            fontSize = 12.sp,
            color = colors.keyLabel.copy(alpha = 0.35f),
        )
    }
}
