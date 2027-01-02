package app.hearth.firelight

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// Firelight kit: surfaces, the warm background and embers. Same file in every app, see FireSpec.kt.

/**
 * Glass: for tiles, panels and bars over content the app draws itself. Never over the game, a web page or inside the
 * keyboard: use [fireSolid] there. The softness comes from the blurred artwork in [FireBackdrop], one picture for the
 * whole screen; glass itself only tints, so a screen full of tiles costs nothing extra.
 */
fun Modifier.fireGlass(pal: FirePal, shape: Shape): Modifier =
    this.background(pal.glass, shape).border(1.dp, pal.line, shape)

/** Solid: over the game, a web page, inside the keyboard, and for tour cards. Never see-through, so text always reads. */
fun Modifier.fireSolid(pal: FirePal, shape: Shape): Modifier =
    this.background(pal.solid, shape).border(1.dp, pal.line, shape)

/**
 * The background of every Firelight screen: [FirePal.bg], optionally artwork behind it, and the warm light rising from
 * below. Nothing in it moves by itself.
 *
 * Always give it the whole screen (it fills its parent), never a part of one: the warm light is placed relative to its
 * own size, so Hearth's, Cauldron's and Skewer's Starting screens line up exactly at the handover only when each covers the full
 * screen. Inside of [FirePages] it stands still while its page comes, with its [art].
 *
 * [art] is drawn as given. Blur it before, with [fireBlur] and the Background blur setting (0 to 30), never Modifier.blur, which left dark bands and edges on some devices. A game's own page held
 * sideways passes none: its sharp picture is a FireBanner on top.
 */
@Composable
fun FireBackdrop(
    pal: FirePal,
    modifier: Modifier = Modifier,
    art: (@Composable BoxScope.() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit = {},
) {
    // in a page that comes ([FirePages]) the background stands still: it is drawn as far back as the page has moved
    val way = LocalFirePageWay.current
    val still = if (way == null) Modifier else Modifier.drawWithContent { translate(left = -way()) { this@drawWithContent.drawContent() } }
    Box(if (way == null) modifier.fillMaxSize().background(pal.bg) else modifier.fillMaxSize().drawBehind { drawRect(pal.bg, Offset(-way(), 0f)) }) {
        if (art != null) {
            Box(Modifier.fillMaxSize().then(still)) { art() }
            // the top of the artwork darkens, so the header always reads
            Box(
                Modifier.fillMaxSize().then(still).background(
                    Brush.verticalGradient(0f to pal.bg.copy(alpha = 0.85f), 0.4f to Color.Transparent),
                ),
            )
        }
        if (pal.warmth > 0f) {
            Box(
                Modifier.fillMaxSize().then(still).drawBehind {
                    val w = size.width
                    val h = size.height
                    drawRect(
                        Brush.radialGradient(
                            0f to pal.lightNear.copy(alpha = pal.warmth),
                            0.6f to pal.lightFar.copy(alpha = pal.warmth / 3f),
                            1f to Color.Transparent,
                            center = Offset(w / 2f, h * 1.1f),
                            radius = maxOf(w, h) * 0.95f,
                        ),
                    )
                },
            )
        }
        content()
    }
}

/**
 * An ember: the one sign for on and off across the apps. Lit means on, ready, done or the current step; unlit (a grey
 * coal) means off, missing or still to come. [strong] is the current step of a setup or tour.
 */
@Composable
fun FireEmberDot(lit: Boolean, pal: FirePal, modifier: Modifier = Modifier, size: Dp = 8.dp, strong: Boolean = false) {
    Box(
        modifier.size(size).drawBehind {
            val r = this.size.minDimension / 2f
            if (lit) {
                drawCircle(pal.emberGlow.copy(alpha = pal.emberGlow.alpha * (if (strong) 0.6f else 0.35f)), r * (if (strong) 2.6f else 2f))
                drawCircle(pal.ember, r)
            } else {
                drawCircle(pal.coal, r)
            }
        },
    )
}

/** What lies over a picture of the person's own behind an app or the lockscreen, so words read on any picture. */
@Composable
fun FireVeil(pal: FirePal, modifier: Modifier = Modifier) = Box(modifier.fillMaxSize().background(pal.bg.copy(alpha = if (pal.isDark) FirePictureSpec.VEIL else FirePictureSpec.VEIL_LIGHT)))

object FirePictureSpec {
    /** [FireVeil] on Dark and AMOLED, and on Light. */
    const val VEIL = 0.42f
    const val VEIL_LIGHT = 0.72f
    /** The Background blur setting at first, and its most. */
    const val BLUR = 12
    const val BLUR_MAX = 30
}

/**
 * The family's blur, at the picture's own size: it is shrunk a little, blurred with three box passes (close to a Gaussian) and stretched
 * back. The blur is smooth, so the stretch shows no blocks, and the edge pixels are repeated, so there are no dark bands. [level] is the
 * Background blur setting, 0 to [FirePictureSpec.BLUR_MAX]. Needs a software bitmap; run it off the main thread.
 */
fun fireBlur(input: android.graphics.Bitmap, level: Int): android.graphics.Bitmap {
    if (level <= 0) return input
    val w = input.width; val h = input.height
    // the spread in pixels of the full picture: about 2 % of its width at the setting it has at first
    val sigma = level * w / 600f
    val f = if (sigma >= 16f) 4 else if (sigma >= 6f) 2 else 1
    var small = input
    // shrunk in halving steps, so no detail is skipped, then to the exact working size
    while (small.width / 2 >= w / f && f > 1) small = android.graphics.Bitmap.createScaledBitmap(small, small.width / 2, (small.height / 2).coerceAtLeast(1), true)
    val sw = (w / f).coerceAtLeast(1); val sh = (h / f).coerceAtLeast(1)
    if (small.width != sw || small.height != sh) small = android.graphics.Bitmap.createScaledBitmap(small, sw, sh, true)
    val px = IntArray(sw * sh); val tmp = IntArray(px.size)
    small.getPixels(px, 0, sw, 0, 0, sw, sh)
    val r = Math.round(sigma / f).coerceAtLeast(1)
    repeat(3) { blurPass(px, tmp, sw, sh, r, true); blurPass(tmp, px, sw, sh, r, false) }
    val out = android.graphics.Bitmap.createBitmap(sw, sh, android.graphics.Bitmap.Config.ARGB_8888)
    out.setPixels(px, 0, sw, 0, 0, sw, sh)
    return if (f == 1) out else android.graphics.Bitmap.createScaledBitmap(out, w, h, true)
}

/** One pass of [fireBlur], along the rows ([across]) or down the columns. */
private fun blurPass(src: IntArray, dst: IntArray, w: Int, h: Int, r: Int, across: Boolean) {
    val lines = if (across) h else w; val len = if (across) w else h; val step = if (across) 1 else w; val div = 2 * r + 1
    for (l in 0 until lines) {
        val base = if (across) l * w else l
        var a = 0; var e = 0; var g = 0; var b = 0
        for (i in -r..r) { val c = src[base + step * i.coerceIn(0, len - 1)]; a += c ushr 24; e += (c shr 16) and 255; g += (c shr 8) and 255; b += c and 255 }
        for (i in 0 until len) {
            dst[base + step * i] = ((a / div) shl 24) or ((e / div) shl 16) or ((g / div) shl 8) or (b / div)
            val n = src[base + step * (i + r + 1).coerceAtMost(len - 1)]; val o = src[base + step * (i - r).coerceAtLeast(0)]
            a += (n ushr 24) - (o ushr 24); e += ((n shr 16) and 255) - ((o shr 16) and 255); g += ((n shr 8) and 255) - ((o shr 8) and 255); b += (n and 255) - (o and 255)
        }
    }
}
