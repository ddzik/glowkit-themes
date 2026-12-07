package com.glowkit.themes.data

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Shader
import kotlin.math.PI
import kotlin.math.max
import kotlin.math.sin
import kotlin.random.Random

/**
 * Placeholder wallpapers. They are drawn by code (no image files), so they are 100% original
 * and the app stays small. Later you can swap these for your own artwork (photos/illustrations).
 */
enum class WallStyle { Gradient, Orbs, Waves, Dunes, Rings, Bokeh, Stripes }

data class WallpaperSpec(
    val id: String,
    val name: String,
    val style: WallStyle,
    val colors: List<Int>,
    val premium: Boolean,
    val seed: Int,
)

private val palettes: List<Pair<String, List<Int>>> = listOf(
    "Dusk" to listOf(0xFF1B1036, 0xFF6A2C91, 0xFFFF7A8A),
    "Lagoon" to listOf(0xFF03223F, 0xFF0B7A75, 0xFF7FE7C4),
    "Ember" to listOf(0xFF1A0B0B, 0xFFB3261E, 0xFFFFB35C),
    "Mint" to listOf(0xFF0E2A24, 0xFF2E8B6A, 0xFFD6F5E3),
    "Nebula" to listOf(0xFF0A0A23, 0xFF3D2C8D, 0xFF916BBF),
    "Peach" to listOf(0xFFFFE5D9, 0xFFFFB4A2, 0xFFE5989B),
    "Glacier" to listOf(0xFFE0F7FF, 0xFF8EC5FC, 0xFF3A6FD8),
    "Citrus" to listOf(0xFF1F2B05, 0xFF9BC53D, 0xFFFDE74C),
).map { (n, c) -> n to c.map { it.toInt() } }

val allWallpapers: List<WallpaperSpec> = buildList {
    var i = 0
    WallStyle.entries.forEach { style ->
        palettes.forEachIndexed { pi, (pname, colors) ->
            if ((pi + style.ordinal) % 2 == 0) { // keep the catalog to a reasonable size
                add(
                    WallpaperSpec(
                        id = "${style.name.lowercase()}_${pname.lowercase()}",
                        name = "$pname ${style.name}",
                        style = style,
                        colors = colors,
                        premium = i % 3 == 2, // about 1 in 3 is premium
                        seed = 31 * pi + style.ordinal,
                    )
                )
                i++
            }
        }
    }
}

fun wallpaperById(id: String) = allWallpapers.firstOrNull { it.id == id }

/** Draws the wallpaper at any size. Heavy for full screen sizes: call off the main thread. */
fun renderWallpaper(spec: WallpaperSpec, width: Int, height: Int): Bitmap {
    val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val c = Canvas(bmp)
    val w = width.toFloat()
    val h = height.toFloat()
    val p = Paint(Paint.ANTI_ALIAS_FLAG)
    val (c0, c1, c2) = spec.colors
    val rnd = Random(spec.seed)

    // Base gradient for all styles
    p.shader = LinearGradient(0f, 0f, w * 0.3f, h, intArrayOf(c0, c1, c2), null, Shader.TileMode.CLAMP)
    c.drawRect(0f, 0f, w, h, p)
    p.shader = null

    when (spec.style) {
        WallStyle.Gradient -> {
            p.shader = RadialGradient(w * 0.8f, h * 0.15f, max(w, h) * 0.7f,
                intArrayOf(withAlpha(c2, 160), withAlpha(c2, 0)), null, Shader.TileMode.CLAMP)
            c.drawRect(0f, 0f, w, h, p)
        }
        WallStyle.Orbs -> repeat(5) {
            val cx = rnd.nextFloat() * w
            val cy = rnd.nextFloat() * h
            val r = (0.25f + rnd.nextFloat() * 0.35f) * w
            val col = if (it % 2 == 0) c2 else c1
            p.shader = RadialGradient(cx, cy, r, intArrayOf(withAlpha(col, 200), withAlpha(col, 0)), null, Shader.TileMode.CLAMP)
            c.drawCircle(cx, cy, r, p)
        }
        WallStyle.Waves -> {
            val layers = 6
            for (l in 0 until layers) {
                val base = h * (0.35f + l * 0.11f)
                val amp = h * (0.02f + rnd.nextFloat() * 0.03f)
                val freq = 1.2f + rnd.nextFloat() * 1.5f
                val phase = rnd.nextFloat() * 6.28f
                val path = Path().apply {
                    moveTo(0f, h)
                    var x = 0f
                    while (x <= w) {
                        lineTo(x, base + amp * sin((x / w) * freq * 2 * PI.toFloat() + phase))
                        x += w / 60f
                    }
                    lineTo(w, h); close()
                }
                p.shader = null
                p.color = blend(c1, c2, l / (layers - 1f)).let { withAlpha(it, 110 + l * 20) }
                c.drawPath(path, p)
            }
        }
        WallStyle.Dunes -> {
            for (l in 0 until 5) {
                val top = h * (0.45f + l * 0.12f)
                val path = Path().apply {
                    moveTo(0f, h); lineTo(0f, top)
                    cubicTo(w * 0.3f, top - h * 0.12f, w * 0.6f, top + h * 0.1f, w, top - h * 0.05f * (l % 2))
                    lineTo(w, h); close()
                }
                p.color = withAlpha(blend(c0, c2, 0.25f + l * 0.15f), 230)
                c.drawPath(path, p)
            }
            p.color = withAlpha(c2, 230)
            c.drawCircle(w * 0.7f, h * 0.28f, w * 0.12f, p)
        }
        WallStyle.Rings -> {
            p.style = Paint.Style.STROKE
            val cx = w * (0.3f + rnd.nextFloat() * 0.4f)
            val cy = h * 0.45f
            for (r in 1..14) {
                p.strokeWidth = w * 0.012f
                p.color = withAlpha(if (r % 2 == 0) c2 else c1, 200 - r * 10)
                c.drawCircle(cx, cy, r * w * 0.07f, p)
            }
            p.style = Paint.Style.FILL
        }
        WallStyle.Bokeh -> repeat(40) {
            val cx = rnd.nextFloat() * w
            val cy = rnd.nextFloat() * h
            val r = (0.02f + rnd.nextFloat() * 0.09f) * w
            p.color = withAlpha(if (rnd.nextBoolean()) c2 else c1, 40 + rnd.nextInt(110))
            c.drawCircle(cx, cy, r, p)
        }
        WallStyle.Stripes -> {
            c.save()
            c.rotate(-30f, w / 2, h / 2)
            val band = w * 0.18f
            var x = -h
            var k = 0
            while (x < w + h) {
                p.color = withAlpha(if (k % 2 == 0) c1 else c2, if (k % 3 == 0) 150 else 70)
                c.drawRect(x, -h, x + band * (0.4f + (k % 3) * 0.3f), h * 2, p)
                x += band; k++
            }
            c.restore()
        }
    }
    return bmp
}

private fun withAlpha(color: Int, alpha: Int) = (color and 0x00FFFFFF) or (alpha.coerceIn(0, 255) shl 24)

private fun blend(a: Int, b: Int, t: Float): Int {
    fun ch(x: Int, s: Int) = (x shr s) and 0xFF
    fun mix(s: Int) = (ch(a, s) + (ch(b, s) - ch(a, s)) * t).toInt()
    return (0xFF shl 24) or (mix(16) shl 16) or (mix(8) shl 8) or mix(0)
}
