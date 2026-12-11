<div align="center">

<img src="docs/icon.png" width="112" alt="YS-Calculator icon">

<h1>YS-Calculator</h1>

<p><strong>A One UI calculator for Android, with full Monet theming on every version.</strong></p>

<p>Basic and scientific keypads, a unit converter, expression history, and a colour scheme<br>
generated from your wallpaper — or from one of eight built-in accents.</p>

<p>
  <img alt="Platform" src="https://img.shields.io/badge/platform-Android%207.0%2B-3DDC84?logo=android&logoColor=white">
  <img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-2.0-7F52FF?logo=kotlin&logoColor=white">
  <img alt="Compose" src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white">
  <img alt="License" src="https://img.shields.io/badge/license-GPL--3.0-blue">
  <img alt="Min SDK" src="https://img.shields.io/badge/minSdk-24-informational">
</p>

</div>

---

## Screenshots

<div align="center">

<table>
  <tr>
    <td align="center"><img src="docs/screenshots/basic-light.png" width="200"><br><sub>Basic</sub></td>
    <td align="center"><img src="docs/screenshots/basic-result.png" width="200"><br><sub>Live result</sub></td>
    <td align="center"><img src="docs/screenshots/scientific-light.png" width="200"><br><sub>Scientific</sub></td>
    <td align="center"><img src="docs/screenshots/basic-dark.png" width="200"><br><sub>Dark</sub></td>
    <td align="center"><img src="docs/screenshots/appearance.png" width="200"><br><sub>Appearance</sub></td>
  </tr>
  <tr>
    <td align="center"><img src="docs/screenshots/invalid-expression.png" width="200"><br><sub>Invalid expression</sub></td>
    <td align="center"><img src="docs/screenshots/converter-light.png" width="200"><br><sub>Converter</sub></td>
    <td align="center"><img src="docs/screenshots/converter-dark.png" width="200"><br><sub>Converter, dark</sub></td>
    <td align="center"><img src="docs/screenshots/scientific-dark.png" width="200"><br><sub>Scientific, dark</sub></td>
  </tr>
</table>

</div>

> These are not mockups. They were rendered from the real Compose tree with
> [Paparazzi](https://github.com/cashapp/paparazzi) on the JVM — the same layoutlib engine Android
> Studio uses for its preview pane — so what you see is what the app draws. Paparazzi is a local
> rendering tool, not a dependency of this repository: nothing in the build or in CI needs it.

## Features

**Calculator**

- Live result preview under the expression, exactly like the stock app.
- Samsung percent semantics: `200 + 10%` is **220**, `200 × 10%` is **20**.
- Implicit multiplication (`2(3+4)`), auto-closed brackets on `=`, unary minus that toggles instead of stacking.
- Long expressions shrink to fit instead of wrapping, then scroll horizontally.
- Division by zero reports `Can't divide by 0` in the error colour instead of `Infinity`.
- History of the last 100 calculations; tap an entry to load it back.

**Scientific mode**

- Trigonometry with `Deg`/`Rad` switching, `ln`, `log`, `√`, `|x|`, `x²`, `xʸ`, `eˣ`, `1/x`, `π`, `e`.
- Right-associative powers: `2^3^2` is `512`; unary minus binds tighter than `^`, so `−2^2` is `−4`.
- The `⇄` key swaps the operands of the main operation and re-previews at once: `25 − 10` becomes
  `10 − 25`, `8 ÷ 2` becomes `2 ÷ 8`. It splits around the loosest-binding operator outside brackets,
  keeps functions and bracketed groups whole, and does nothing when there is no second operand yet.

**Unit converter**

- Length, area, temperature, volume, mass, speed, time and data.
- Affine conversion for temperature, ratio-to-base for everything else, round-trip stable.
- `↑` / `↓` swap the direction of the conversion.

**Everything else**

- Eight accent colours plus a wallpaper-driven palette; light, dark and follow-system modes.
- Edge-to-edge layout that respects status and navigation bar insets.
- Haptic tick on every key press, ripple and a 0.94× press dip.
- Launcher icon: charcoal and green keys on a white card, with a monochrome layer for Android 13 themed icons.
- Appearance lives on its own page (theme mode, eight accents, version footer) instead of a sheet.
- Screens slide in from the right and back out the same way; the two keypads cross-fade in 210ms with
  the display held still, so the mode change reads as movement rather than a jump.
- No network permission, no analytics, no dependencies beyond AndroidX.

## Design notes

The layout is measured from the stock One UI 8.5 calculator rather than approximated: **keys that fill
their column** - ~86dp circles with a 13.5dp gutter in basic mode, ~78dp pills with a 21dp gutter in
scientific mode, an 18dp side margin, a 52dp icon-only top bar, and a 56sp display that shrinks in 2sp
steps until the expression fits. Keys lift on a soft 3dp shadow in light mode and sit flat in dark
mode, the way One UI 8 does.

The display keeps **one height in both modes**. Animating it down by 26dp for the scientific rows was
what made the mode switch stutter: every frame of that tween handed the keypad new constraints, so all
36 keys re-measured 60 times a second while a second keypad faded in over them. Holding the box still
turns the switch into a 210ms cross-fade of two already-laid-out layers - the outgoing keypad is gone
in 110ms, the incoming one lands at 170ms with a 20dp lift, and the size transform is switched off
because both keypads fill the same box.

The keypad is handed all the height the display leaves, and in scientific mode it hangs from a top
inset of 70dp (capped at 14% of the band) so the nine rows start where the stock app starts them
instead of climbing up under the result. Three caps keep the rows from turning into slabs: a key never
gets taller than it is wide, the scientific rows stop at **56dp** (the stock app draws 48.5dp), and
the row gap is allowed to stretch to 22dp so leftover height is spread between the rows instead of
pooling above them. Basic mode stays at ~86dp circles.

The key labels keep a hierarchy but a gentler one: digits, operators and `C` are set at ~55% of the
key height (~31sp in scientific mode, ~47sp in basic mode), while the scientific pills are set at ~28%
of the key height (~15.5sp) in medium weight. At the old 24% / 13sp the pills read as smudges next to
the digits, especially on a dark palette where the pill and the background sit a few percent apart.

Scientific pills also take their own colours instead of the tonal `secondaryContainer` /
`onSecondaryContainer` pair: the container is mixed 55% towards `surfaceContainerHigh` for separation
from the canvas, and the label borrows full-strength `onSurface`, so a scientific key is as legible as
a digit key. The first key draws the two-arrow swap glyph from `ui/SamsungIcons.kt` at the 2.0/24 stroke the
labels are set with and only 13.6dp wide inside its 24dp box — full width made the key read as a
wide flat bar next to the compact labels (`Rad` is 28px wide, `|x|` just 15px), so it now has
roughly the footprint of the text beside it. The two rows sit 7dp apart on either side of the box
centreline, and each shaft stops half a stroke short of its end because a round cap adds `bar/2`
past the endpoint — without that inset the capped tail of one arrow overshot the pointed tip of the
other by a pixel and the pair read as different lengths. The result is point-symmetric: rotating
the icon 180° reproduces it. (The "↺" character the font supplies collapses into a blob at 22dp, and
a drawn circular arrow lost its head at that size.)

The toolbar glyphs are drawn in the project (`ui/SamsungIcons.kt`) rather than taken from Material: a
calculator frame holding `+` and `÷` for basic mode, the same frame holding `√` for scientific mode,
and a tilted ruler for the converter. The toggle shows the mode it switches **to**, so the icon always
answers "where does this take me".

### Landscape

A phone on its side is 411dp tall, and the stacked layout needs 152dp for the display, 52dp for the top
bar and nine rows for the scientific keypad - which leaves 4dp per key, i.e. nothing. Every screen
switches on `maxWidth > maxHeight || maxHeight < 460dp` (a window property, not the orientation flag,
so split-screen and freeform windows take the same path):

| Screen | Portrait | Landscape |
|---|---|---|
| Calculator | display above a 4-column keypad | display left, keypad right |
| Scientific | 4 columns × 9 rows | 4 function columns **left of** 4 digit columns, 5 rows |
| Converter | fields above a 4-column pad | fields left, pad right |
| Appearance | one scrolling column | controls left, version right |

The scientific block keeps its four rows bottom-aligned, so the extra digit row (`C ⌫ % ÷`) reads as
the pad's own top row rather than as a hole in the grid. Key width is capped at 96dp: a landscape pane
is wider than five short rows need, and without the cap the basic keypad turned into 130dp slabs. The
cap only engages when it binds, so portrait stays pixel-identical.

### Monet on every Android version

| Android | Palette source |
|---|---|
| 12+ | `dynamicLightColorScheme` / `dynamicDarkColorScheme` — straight from the wallpaper |
| 7 – 11 | [`MonetPalette`](app/src/main/java/com/ys/calculator/ui/theme/MonetPalette.kt) regenerates a full Material 3 scheme from a seed |

`MonetPalette` is a self-contained implementation of the Monet idea, no Google Play services
required: seed → CIELAB → every tonal role rebuilt as an LCh colour at the matching tone, with chroma
attenuated toward the tonal extremes and gamut-mapped per role. That is what makes a seed read like a
Material You palette instead of a flat tint.

### The math engine

A recursive-descent parser ([`Evaluator.kt`](app/src/main/java/com/ys/calculator/logic/Evaluator.kt))
handles precedence, unary minus, implicit multiplication and the percent rules. Values are carried as
`Double` and formatted through `BigDecimal.valueOf` — `BigDecimal(double)` would leak binary noise into
results like `1,234,567.8910000001`.

## Install

Download the signed APK from [Releases](../../releases) and open it, or:

```bash
adb install -r YS-Calculator-2.7.apk
```

The package name is `com.ys.calculator`. The app is called **YS-Calculator** (app info, recents,
the Appearance sheet) while the launcher icon is labelled **Calculator**, so the home screen stays
as short as the stock app.

## Build

Requirements: JDK 17 or newer and the Android SDK with platform 34.

```bash
git clone https://github.com/YOUR_NAME/YS-Calculator.git
cd YS-Calculator
echo "sdk.dir=$ANDROID_HOME" > local.properties

./gradlew assembleDebug          # debug APK, signed with the debug key
./gradlew assembleRelease        # app-release-unsigned.apk
./gradlew testDebugUnitTest      # 25 unit tests for the parser and the converters
```

### Signing a release build

The release build is deliberately unsigned, so the key never has to exist on a build machine.

```bash
# one-off: create a keystore
keytool -genkeypair -v -keystore release.jks -alias yscalculator \
        -keyalg RSA -keysize 4096 -validity 10000

# sign the CI artifact
$ANDROID_HOME/build-tools/34.0.0/apksigner sign \
        --ks release.jks --out YS-Calculator-2.7.apk \
        app/build/outputs/apk/release/app-release-unsigned.apk

$ANDROID_HOME/build-tools/34.0.0/apksigner verify --print-certs YS-Calculator-2.7.apk
```

`.github/workflows/build-release.yml` runs `assembleRelease` on `ubuntu-24.04` with Temurin 21, uploads
the unsigned APK as an artifact, prints its SHA-256 and creates the matching `v<versionName>` GitHub
release. The APK is never attached to the release automatically — sign it locally and upload it by hand.

## Project layout

```
app/src/main/java/com/ys/calculator/
├── MainActivity.kt              edge-to-edge host, keeps state across configuration changes
├── data/CalculatorStore.kt      SharedPreferences for theme, accent and history
├── logic/
│   ├── Evaluator.kt             tokenizer + recursive-descent parser
│   ├── NumberFormatter.kt       grouping, precision, sci-notation fallback
│   ├── Units.kt                 unit tables and conversions
│   └── CalcKey.kt               the key model shared by both keypads
└── ui/
    ├── CalculatorScreen.kt      top bar, display, keypad host
    ├── Keypad.kt                4×5 grid + scientific rows
    ├── ConverterScreen.kt       unit converter
    ├── Sheets.kt                history and appearance sheets
    ├── Components.kt            key surface, caret, fitting text
    └── theme/                   MonetPalette, OneUiColors, typography
tools/generate_icons.py          regenerates every launcher icon from assets/icon-source.png
```

### Cold start

The release build used to ship **38.6 MB of dex** inside an 11 MB APK. `isMinifyEnabled` was off, and
`material-icons-extended` alone is roughly ten thousand icon classes, each carrying its path data.
ART had to map, verify and `dex2oat` all of it before the first frame, which is where the ~2 s launch
came from.

| Was | Is |
|---|---|
| `isMinifyEnabled = false`, `isShrinkResources = false` | R8 plus resource shrinking: **dex 38.6 MB → 1.75 MB**, APK 11.0 MB → 1.4 MB, `resources.arsc` 419 KB → 117 KB. The eight icons the UI references survive, the other ~10k are dropped |
| No profile installer, so only API 31+ installs got the merged Compose baseline profile compiled | `androidx.profileinstaller` plus a `baseline-prof.txt` naming the entry point and the first-composition classes, so ART compiles them at install on every supported API level |
| `setTaskDescription` ran between `onCreate` and the first draw - an ActivityManager binder round-trip for a label only visible in recents | Posted to the decor view, so it lands after the first frame |
| Fitting the expression ran the full binary search even for `0` | One measurement at the top step answers the common case; the search only runs when 56sp overflows |

`MainActivity` also calls `reportFullyDrawn()` on the first pre-draw, so `adb shell am start -W` reports
the moment the keypad is on screen rather than the moment the window appeared.

### Keeping the frame budget

The app is a single Activity with no background work, so the only thing that can make it stutter is
doing too much on the main thread. Four things did, and no longer do:

| Was | Is |
|---|---|
| Appearance was a `ModalBottomSheet`: scrim, anchors and drag handling inflated on every open, and its first frame was the one thing that visibly stuttered | A plain full page with a title bar and a back arrow - nothing to inflate |
| The eight accent swatches rebuilt their gradients (and therefore their shaders) inside the frame that applied a new theme | Built once per light/dark flip and kept alive, so picking an accent only swaps the root colour scheme |
| The version footer called `PackageManager.getPackageInfo` - a binder round-trip - during the first frame of the page | A compile-time `BuildConfig` constant |
| The caret re-composed 60 times a second while it blinked, competing with every animation | Its alpha is read inside `graphicsLayer`, so the animation only touches the draw phase |
| The appearance sheet rebuilt seven Monet palettes on every recomposition (one per accent swatch) | Palettes are cached per `(seed, dark)` in a small LRU, and the swatch brushes are `remember`ed |
| Fitting the expression walked down 56sp → 24sp two points at a time, up to 17 text layouts per keystroke | One layout when the text fits at 56sp, otherwise a binary search over the same ladder - at most 5 |
| Grouping the expression and picking the display line ran on every recomposition | Both are computed once per state, when the state is built |

History (up to 100 JSON entries) is also parsed on `Dispatchers.IO` now instead of in the
`ViewModel` constructor, so the first frame is not waiting on `SharedPreferences`.

## Testing

- `./gradlew testDebugUnitTest` — 25 JVM tests covering operator precedence, percent semantics,
  trig in both angle modes, power associativity, conversion round-trips and the palette cache.

## License

GPL-3.0. See [LICENSE](LICENSE).

YS-Calculator is an independent project. It is not affiliated with, endorsed by, or shipped by Samsung
Electronics; One UI is a trademark of Samsung Electronics.
