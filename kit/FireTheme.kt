package app.hearth.firelight

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Firelight kit: the four themes under "Look and sound", the preview beside them, and the second lines of the settings that every app
// shares. Same file in every app, see FireSpec.kt.

/** The four themes, in the order of their rows, with the line under each and the sentence under its preview. */
enum class FireTheme(val word: String, val sub: String, val about: String) {
    Light("Light", "Light background", "A light background. The item you are on is dark."),
    Dark("Dark", "The default", "A dark background. The item you are on is light."),
    Amoled("AMOLED", "True black", "A black background. The item you are on is light."),
    System("Follow system", "Switches with Android", "Light or Dark, whichever Android shows."),
}

/** The line under a setting that several apps have, the same everywhere. An app where it really does something else keeps its own (Ember's vibration is on each key). */
object FireSettingWords {
    const val SOUNDS = "Interface sounds"
    const val SOUNDS_SUB = "When you move, select or go back"
    const val VOLUME = "Sound volume"
    const val VOLUME_SUB = "Next to games and videos"
    const val VIBRATION = "Vibration"
    const val VIBRATION_SUB = "A short tick when the focus moves"
    /** In an app whose games can rumble too: Cauldron and Skewer. */
    const val VIBRATION_SUB_GAMES = "In the menus, not in games"
    const val ANIMATIONS = "Animations"
    const val ANIMATIONS_SUB = "The splash and everything that moves"
    const val LAYOUT = "Button layout"
    const val LAYOUT_SUB = "Which button confirms"
    const val SEE_THROUGH = "See-through menus"
    const val SEE_THROUGH_SUB = "The page shows through, blurred"
    const val SEE_THROUGH_AMOLED = "AMOLED stays solid"
    const val SEE_THROUGH_ABOUT = "The page shows through the menus and the quick menu, blurred. Questions stay solid, and so does everything in AMOLED."
    const val LEARN = "Learn the confirm button"
    const val LEARN_SUB = "Press here, then the button you use"
    const val LETTER = "Letter on the button"
    const val LETTER_SUB = "The letter printed on the button"
    const val CHANGED = "What changed"
    const val CHANGED_SUB = "In the version you have"
    const val SETUP = "Run the setup again"
    const val SETUP_SUB = "Your settings stay as they are"
}

/**
 * The panel beside the settings while one of the four themes has the focus, in place of [FireAboutPanel] and as wide: "PREVIEW · LIGHT", a small picture of
 * [app] in that [theme] and a sentence. [accent] is the app's chosen accent as its list has it, not darkened ([fireAccent] is used here). While Hearth sets the
 * theme the app shows [FireAboutPanel] with "Set in Hearth" instead.
 */
@Composable
fun FireThemePanel(app: FireApp, theme: FireTheme, accent: Color, pal: FirePal, modifier: Modifier = Modifier, width: Dp = FIRE_ABOUT_WIDTH) {
    Column(
        modifier.width(width).fillMaxHeight().fireGlass(pal, RoundedCornerShape(FireSpec.TILE_RADIUS)).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // a second line with large letters, never cut
        BasicText("PREVIEW \u00B7 " + theme.word.uppercase(), style = fireCaps(pal.sub))
        // on a very low screen the picture gives way, the sentence never does
        FireThemePicture(app, theme, accent, pal, Modifier.weight(1f, fill = false))
        BasicText(theme.about, style = fireText(FireType.BODY, pal.sub).copy(lineHeight = 22.sp))
    }
}

/** The small picture of [FireThemePanel] alone. "Follow system" is half Light, half Dark. */
@Composable
fun FireThemePicture(app: FireApp, theme: FireTheme, accent: Color, pal: FirePal, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(12.dp)
    val one = remember(theme, accent) { look(if (theme == FireTheme.System) FireMode.Light else when (theme) { FireTheme.Light -> FireMode.Light; FireTheme.Amoled -> FireMode.Amoled; else -> FireMode.Dark }, accent) }
    val two = remember(theme, accent) { if (theme == FireTheme.System) look(FireMode.Dark, accent) else null }
    // the words in it are a part of the picture: they don't grow with Android's text size
    val words = rememberTextMeasurer()
    val serif = LocalFireSerif.current
    fun DrawScope.screen(p: FirePal) {
        val name = androidx.compose.ui.text.TextStyle(fontFamily = serif, fontSize = 10.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold, color = p.text)
        val clock = name.copy(fontSize = 30.sp)
        fun say(t: String, x: Float, y: Float, s: androidx.compose.ui.text.TextStyle) = drawText(words.measure(t, s, density = Density(1f, 1f)), topLeft = Offset(x, y))
        drawRect(p.bg, size = Size(W, H))
        if (p.warmth > 0f) drawRect(Brush.radialGradient(0f to p.lightNear.copy(alpha = p.warmth), 0.6f to p.lightFar.copy(alpha = p.warmth / 3f), 1f to Color.Transparent, center = Offset(W / 2, H * 1.1f), radius = W * 0.95f), size = Size(W, H))
        if (app != FireApp.Roost) say(app.name, 11f, 6f, name)
        when (app) {
            FireApp.Hearth -> home(p)
            FireApp.Cauldron -> covers(p, 30f, 44f)
            FireApp.Skewer -> { continued(p); covers(p, 33f, 33f, 66f, false) }
            FireApp.Ember -> keyboard(p)
            FireApp.Wildfire -> browser(p)
            FireApp.Woodpile -> files(p)
            FireApp.Roost -> { say("21:47", 64f, 34f, clock); lock(p) }
        }
    }
    Box(
        modifier.aspectRatio(W / H).clip(shape).border(1.dp, pal.line, shape)
            .clearAndSetSemantics { contentDescription = "A small picture of ${app.name} with the theme ${theme.word}" },
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val k = size.width / W
            scale(k, k, Offset.Zero) {
                screen(one)
                if (two != null) clipPath(Path().apply { moveTo(W * 0.60f, 0f); lineTo(W, 0f); lineTo(W, H); lineTo(W * 0.40f, H); close() }) { screen(two) }
            }
        }
    }
}

private fun look(mode: FireMode, accent: Color) = firePal(mode, fireAccent(mode, accent))

/** The picture's own size; everything in it is placed on it. */
private const val W = 208f
private const val H = 117f

// ---- the parts of the pictures

private fun DrawScope.card(p: FirePal, x: Float, y: Float, w: Float, h: Float, on: Boolean = false, r: Float = 6f) {
    val c = CornerRadius(r, r)
    if (on) drawRoundRect(p.glow.copy(alpha = p.glow.alpha * 0.5f), Offset(x - 2.5f, y - 2.5f), Size(w + 5f, h + 5f), CornerRadius(r + 2.5f, r + 2.5f))
    drawRoundRect(if (on) p.focusFill else p.solid, Offset(x, y), Size(w, h), c)
    drawRoundRect(if (on) p.accent else p.line, Offset(x, y), Size(w, h), c, style = Stroke(if (on) 1.2f else 0.8f))
}

private fun DrawScope.bar(c: Color, x: Float, y: Float, w: Float, h: Float = 3f) = drawRoundRect(c, Offset(x, y), Size(w, h), CornerRadius(h / 2, h / 2))

/** The keys at the right of the hint bar. */
private fun DrawScope.hints(p: FirePal, n: Int = 3) = repeat(n) { i -> drawCircle(p.hintKey, 4.5f, Offset(W - 15f - i * 14f, H - 9f)) }

private val ART = listOf(Color(0xFFD1568C) to Color(0xFF86344F), Color(0xFF3F7F8C) to Color(0xFF1F4653), Color(0xFFC98A3C) to Color(0xFF7A4620), Color(0xFF6B5FB0) to Color(0xFF3A3270), Color(0xFF6E9A5B) to Color(0xFF35532F))

private fun DrawScope.art(i: Int, x: Float, y: Float, w: Float, h: Float, r: Float = 5f) {
    val (a, b) = ART[i % ART.size]
    clipPath(Path().apply { addRoundRect(androidx.compose.ui.geometry.RoundRect(x, y, x + w, y + h, CornerRadius(r, r))) }) {
        drawRect(a, Offset(x, y), Size(w, h))
        drawPath(Path().apply { moveTo(x, y + h * 0.62f); lineTo(x + w, y + h * 0.34f); lineTo(x + w, y + h); lineTo(x, y + h); close() }, b)
    }
}

private fun DrawScope.home(p: FirePal) {
    card(p, 11f, 24f, 88f, 66f, true)
    art(0, 12f, 25f, 86f, 38f)
    bar(p.onFocus, 19f, 71f, 46f, 4f); bar(p.onFocusSub, 19f, 79f, 30f)
    for (i in 0..3) { val x = 109f + i % 2 * 46f; val y = 24f + i / 2 * 35f; card(p, x, y, 41f, 31f); bar(p.text, x + 7f, y + 8f, 22f, 3.5f); drawCircle(p.ember, 2f, Offset(x + 9f, y + 22f)) }
    hints(p)
}

private fun DrawScope.covers(p: FirePal, wide: Float, high: Float, y: Float = 42f, tabs: Boolean = true) {
    if (tabs) {
        drawRoundRect(p.solid, Offset(11f, 24f), Size(96f, 12f), CornerRadius(6f, 6f)); drawRoundRect(p.line, Offset(11f, 24f), Size(96f, 12f), CornerRadius(6f, 6f), style = Stroke(0.8f))
        drawRoundRect(p.text.copy(alpha = 0.16f), Offset(13f, 26f), Size(28f, 8f), CornerRadius(4f, 4f))
        bar(p.text, 18f, 28.5f, 18f); bar(p.sub, 49f, 28.5f, 18f); bar(p.sub, 78f, 28.5f, 18f)
    }
    val n = 5; val gap = (W - 22f - n * wide) / (n - 1)
    repeat(n) { i ->
        val x = 11f + i * (wide + gap)
        // with a row above it that has the focus, none of these has it
        if (i == 0 && tabs) { card(p, x - 1.5f, y - 1.5f, wide + 3f, high + 3f, true, 6.5f) }
        art(i, x, y, wide, high)
        if (tabs) bar(if (i == 0) p.text else p.sub, x, y + high + 6f, wide * 0.7f)
    }
    hints(p)
}

private fun DrawScope.continued(p: FirePal) {
    card(p, 11f, 24f, 116f, 32f, true)
    art(1, 15f, 28f, 24f, 24f)
    bar(p.onFocusAccent, 47f, 31f, 26f, 2.5f); bar(p.onFocus, 47f, 38f, 52f, 4.5f); bar(p.onFocusSub, 47f, 47f, 34f)
    card(p, 137f, 24f, 60f, 32f); bar(p.sub, 145f, 31f, 24f, 2.5f); bar(p.text, 145f, 38f, 38f, 4f); drawCircle(p.ember, 2f, Offset(147f, 49f))
}

private fun DrawScope.keyboard(p: FirePal) {
    drawRoundRect(p.solid, Offset(58f, 7f), Size(139f, 13f), CornerRadius(5f, 5f)); drawRoundRect(p.accent, Offset(58f, 7f), Size(139f, 13f), CornerRadius(5f, 5f), style = Stroke(1f))
    bar(p.text, 64f, 12f, 40f); drawRect(p.accent, Offset(107f, 9.5f), Size(1.2f, 8f))
    drawRect(p.solid, Offset(0f, 27f), Size(W, H - 27f)); drawRect(p.line, Offset(0f, 27f), Size(W, 0.8f))
    val key = p.text.copy(alpha = if (p.isDark) 0.13f else 0.10f)
    fun k(x: Float, y: Float, w: Float, c: Color = key, ink: Color = p.text) { drawRoundRect(c, Offset(x, y), Size(w, 15f), CornerRadius(3.5f, 3.5f)); bar(ink, x + w / 2 - 2f, y + 6f, 4f) }
    for (r in 0..2) for (i in 0 until 10 - r % 2) { val x = 8f + i * 19.3f + r % 2 * 9.6f; val y = 33f + r * 18f; if (r == 1 && i == 4) { card(p, x, y, 16.5f, 15f, true, 3.5f); bar(p.onFocus, x + 6f, y + 6f, 4f) } else k(x, y, 16.5f) }
    k(8f, 87f, 26f); k(37f, 87f, 26f); drawRoundRect(key, Offset(66f, 87f), Size(84f, 15f), CornerRadius(3.5f, 3.5f)); k(153f, 87f, 46f, p.accent, p.onAccent)
}

private fun DrawScope.browser(p: FirePal) {
    drawRoundRect(p.solid, Offset(70f, 5f), Size(96f, 14f), CornerRadius(7f, 7f)); drawRoundRect(p.line, Offset(70f, 5f), Size(96f, 14f), CornerRadius(7f, 7f), style = Stroke(0.8f))
    drawCircle(p.ember, 2f, Offset(79f, 12f)); bar(p.sub, 85f, 10.5f, 48f); drawCircle(p.solid, 7f, Offset(190f, 12f)); drawCircle(p.line, 7f, Offset(190f, 12f), style = Stroke(0.8f))
    for (i in 0..7) { val x = 11f + i % 4 * 47.7f; val y = 27f + i / 4 * 37f; card(p, x, y, 43f, 32f, i == 0); art(i, x + 15f, y + 5f, 13f, 13f, 3.5f); bar(if (i == 0) p.onFocus else p.text, x + 10f, y + 23f, 23f) }
    hints(p)
}

private fun DrawScope.files(p: FirePal) {
    for (i in 0..1) { val x = 11f + i * 95f; card(p, x, 24f, 91f, 27f, i == 0); bar(if (i == 0) p.onFocus else p.text, x + 8f, 31f, 30f, 4f)
        bar((if (i == 0) p.onFocus else p.text).copy(alpha = 0.18f), x + 8f, 42f, 75f); bar(p.accent, x + 8f, 42f, if (i == 0) 52f else 24f) }
    for (i in 0..5) { val x = 11f + i % 3 * 63.3f; val y = 57f + i / 3 * 20f; card(p, x, y, 59.4f, 16f, r = 5f); bar(p.text, x + 7f, y + 6.5f, 26f) }
    hints(p)
}

private fun DrawScope.lock(p: FirePal) {
    bar(p.sub, 84f, 72f, 40f)
    drawCircle(p.hintKey, 6f, Offset(W - 50f, H - 13f)); drawArc(p.accent, -90f, 250f, false, Offset(W - 58.5f, H - 21.5f), Size(17f, 17f), style = Stroke(1.5f)); bar(p.text, W - 37f, H - 14.5f, 26f)
    art(3, 11f, H - 24f, 16f, 16f, 4f); bar(p.sub, 32f, H - 20f, 20f, 2.5f); bar(p.text, 32f, H - 14f, 32f)
}
