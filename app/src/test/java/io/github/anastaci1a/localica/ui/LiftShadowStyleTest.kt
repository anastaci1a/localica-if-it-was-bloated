package io.github.anastaci1a.localica.ui

import androidx.compose.ui.graphics.Color
import io.github.anastaci1a.localica.ui.engine.*
import org.junit.Assert.*
import org.junit.Test

/** #553: the lift shadow is the Glass shadow, a dark shadow or a white glow by ink. */
class LiftShadowStyleTest {
    @Test fun shadowAndGlowKeepTheGlassStrengthAndSpread() {
        assertEquals(LiftShadow(Color.Black), liftShadow(false))
        assertEquals(LiftShadow(Color.White), liftShadow(true))
        assertEquals(.12f, GlassShadowStrength, 0f)
        assertEquals(4f + .6f * 28f, GlassShadowReach.value, 0f)
        assertEquals(6f + .6f * 28f, GlassShadowExtent.value, 0f)
    }
}
