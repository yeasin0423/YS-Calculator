package com.ys.calculator

import com.ys.calculator.ui.theme.AccentOptions
import com.ys.calculator.ui.theme.MonetPalette
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The appearance sheet renders one swatch per accent, so palette builds have to be cached - without
 * the cache every recomposition rebuilt seven schemes and the sheet visibly dropped frames.
 */
class MonetPaletteTest {

    @Test
    fun repeatedSchemesComeFromTheCache() {
        val first = MonetPalette.scheme(0xFF2C6BE8, dark = false)
        val second = MonetPalette.scheme(0xFF2C6BE8, dark = false)

        assertSame("a repeated build must return the cached scheme", first, second)
    }

    @Test
    fun lightAndDarkAreCachedSeparately() {
        val light = MonetPalette.scheme(0xFF2C6BE8, dark = false)
        val dark = MonetPalette.scheme(0xFF2C6BE8, dark = true)

        assertNotSame(light, dark)
    }

    @Test
    fun everyAccentBuildsACoherentScheme() {
        for (option in AccentOptions) {
            val seed = option.seed ?: continue
            val scheme = MonetPalette.scheme(seed, dark = false)

            // The whole point of the tonal rebuild: primary, container and the label on top of it
            // have to be three different tones, not one flat tint of the seed.
            assertTrue("${option.id} primary must not equal its container", scheme.primary != scheme.primaryContainer)
            assertTrue("${option.id} onPrimary must differ from primary", scheme.onPrimary != scheme.primary)
        }
    }
}
