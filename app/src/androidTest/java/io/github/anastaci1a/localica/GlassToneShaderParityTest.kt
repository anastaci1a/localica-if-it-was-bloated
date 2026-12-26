package io.github.anastaci1a.localica

import android.graphics.Bitmap
import android.graphics.Paint
import android.graphics.Picture
import android.graphics.RuntimeShader
import io.github.anastaci1a.localica.ui.GlassColorShader
import io.github.anastaci1a.localica.ui.GlassTone
import org.junit.Assert.*
import org.junit.Test
import kotlin.math.abs

/** #633: the production AGSL tone ([GlassColorShader]) matches the Kotlin [GlassTone] on the GPU, at every
 * trim the contrast raise reaches, and its rendered rows never reverse brightness. Runtime shaders need API 33. */
class GlassToneShaderParityTest {
    private val source = """
        uniform float3 tone;
        $GlassColorShader
        half4 main(float2 p) {
            float x = floor(p.x) / 255.0;
            return half4(half3(glassColor(float3(x), 0.0, tone)), 1.0);
        }
    """

    @androidx.test.filters.SdkSuppress(minSdkVersion = 33)
    @Test fun shaderMatchesKotlinAtSamplePoints() {
        val tones = listOf(
            GlassTone(.25f, false), GlassTone(.25f, true), GlassTone(.5f, true), GlassTone(.5f, false),
            GlassTone(.3f, true), GlassTone(.3f, false), GlassTone.mixed(.5f, .5f),
            GlassTone(.1f, true), GlassTone(.125f, false), GlassTone(.4f, true), GlassTone.mixed(.35f, .3f))
        val picture = Picture()
        val canvas = picture.beginRecording(256, tones.size)
        tones.forEachIndexed { row, tone ->
            val shader = RuntimeShader(source).apply { setFloatUniform("tone", tone.trim, tone.weight, tone.lightMix) }
            canvas.drawRect(0f, row.toFloat(), 256f, row + 1f, Paint().apply { this.shader = shader })
        }
        picture.endRecording()
        val hardware = Bitmap.createBitmap(picture)
        val rendered = requireNotNull(hardware.copy(Bitmap.Config.ARGB_8888, false))
        val failures = mutableListOf<String>()
        tones.forEachIndexed { row, tone ->
            var last = -1
            for (i in 0..255) {
                val gpu = android.graphics.Color.red(rendered.getPixel(i, row))
                val kotlin = tone.channel(i / 255f) * 255f
                if (abs(gpu - kotlin) > 1.5f) failures += "$tone at $i: shader $gpu, Kotlin $kotlin"
                if (gpu < last - 1) failures += "$tone at $i: shader reverses $last -> $gpu"
                last = maxOf(last, gpu)
            }
        }
        assertTrue(failures.take(20).joinToString("\n"), failures.isEmpty())
        // Named apart from the Kotlin curve: the full trim takes white halfway down.
        val white = android.graphics.Color.red(rendered.getPixel(255, tones.indexOf(GlassTone(.5f, true))))
        assertEquals(.5f * 255f, white.toFloat(), 1.5f)
    }
}
