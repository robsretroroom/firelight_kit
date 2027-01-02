package app.hearth.firelight

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import kotlin.math.abs

// Firelight kit: the colours. Same file in every app, see FireSpec.kt.

/** The three looks of Firelight. The names match the theme values Hearth sends to the other apps: Dark, Light, AMOLED. */
enum class FireMode { Dark, Light, Amoled }

/** The default accent: the warm orange of the glow and the lit embers. */
val FireEmber = Color(0xFFFF8A3D)

/** The one accent with grey surfaces: a glowing fire orange. The last one in every app's list. */
val FireFlare = Color(0xFFFF7A1F)

/** Flare on Light: a colour of its own, a little lighter than the one an app's darkening for Light gives. */
val FireFlareLight = Color(0xFFB4510A)

/** What the apps' darkening for Light makes of [FireFlare]. */
private val flareDarkened = lerp(FireFlare, Color.Black, 0.22f)

/** How much darker an accent is on Light. Hearth hands its accent over like this. */
private const val LIGHT_DARKER = 0.22f

/**
 * An app's own accent as it is shown in [mode]: darker on Light, unchanged on Dark and AMOLED. Once, before [firePal], for the accent from the app's own list,
 * also when it only took the accent's **name** from Hearth. Never for a colour that Hearth sent (its look, a game's start): that one is darkened already.
 */
fun fireAccent(mode: FireMode, accent: Color): Color = when {
    mode != FireMode.Light -> accent
    isFlare(accent) -> FireFlareLight
    else -> lerp(accent, Color.Black, LIGHT_DARKER)
}

/**
 * Flare as it was until kit 31, a red-orange, in its three forms. An app that still has that kit, or a colour saved before, sends
 * it; it is shown in the new colour. Never draw with these.
 */
private val flareBefore = Color(0xFFFF4D1C).let { listOf(it, Color(0xFFC73C16), lerp(it, Color.Black, 0.22f)) }

/** Whether two colours are the same but for rounding: Hearth's theme interface and the handovers send them with 8 bits. */
private fun sameColour(a: Color, b: Color): Boolean {
    val step = 2.5f / 255f
    return abs(a.red - b.red) <= step && abs(a.green - b.green) <= step && abs(a.blue - b.blue) <= step
}

/** Whether [accent] is Flare: as it is, as it is on Light, darkened for Light by an app, or as it was until kit 31. */
fun isFlare(accent: Color): Boolean =
    sameColour(accent, FireFlare) || sameColour(accent, FireFlareLight) || sameColour(accent, flareDarkened) || flareBefore.any { sameColour(accent, it) }

/**
 * Every colour a Firelight screen uses. Screens take their colours from here and nowhere else, so Light can turn focus
 * around (dark focus on a light screen) without any screen knowing about it.
 */
data class FirePal(
    val mode: FireMode,
    /** Screen background, under the artwork and the warm light. */
    val bg: Color,
    /** Glass: tiles, panels and bars over the app's own content. Opaque in AMOLED. */
    val glass: Color,
    /** Solid panels: over the game, a web page, inside the keyboard, tour cards. Never see-through. */
    val solid: Color,
    /** Thin edge of glass and solid surfaces. */
    val line: Color,
    val text: Color,
    val sub: Color,
    /** Fill of the focused item: cream on Dark and AMOLED, dark brown on Light. */
    val focusFill: Color,
    val onFocus: Color,
    val onFocusSub: Color,
    /** Small capitals on a focused item, such as CONTINUE. */
    val onFocusAccent: Color,
    /** Thin ring around a focused growing item. */
    val ring: Color,
    /** Glow around a focused growing item. */
    val glow: Color,
    /** Ring inside a focused dense item. */
    val innerRing: Color,
    /** A lit ember: on, ready, done, the current step. */
    val ember: Color,
    /** The glow around a lit ember. */
    val emberGlow: Color,
    /** An unlit coal: off, missing, a step still to come. */
    val coal: Color,
    /** The primary action (Enter, Search, Go): filled with the accent. */
    val accent: Color,
    val onAccent: Color,
    /** The layer behind dialogs, menus and tours. Light on Light, dark on Dark and AMOLED. */
    val scrim: Color,
    /** The button badge of a hint (A, B, Start). */
    val hintKey: Color,
    val onHintKey: Color,
    /** Logos: the shape, the colour their holes were painted in before kit 29 (no longer used by the kit, the holes are real) and the quieter parts (bubbles, sparks, Skewer's rod). */
    val mark: Color,
    val markCut: Color,
    val markDim: Color,
    /** How strong the warm light from below is, 0 to 1. None on AMOLED. */
    val warmth: Float,
    /** How far the accent's hue lies from Firelight's orange, in degrees: 0 for the default accent. */
    val hueShift: Float = 0f,
    /** How colourful the accent is next to Firelight's orange: 1 for any colourful accent, less for a grey one. */
    val satScale: Float = 1f,
    /** Red, only for switching the device off (in Skewer, for now, also for stopping the game): the whole row or button. The same in every theme and accent; [dangerFocus] while it is focused. */
    val danger: Color = Color(0xFFB3261E),
    val dangerFocus: Color = Color(0xFFC62F26),
    val onDanger: Color = Color.White,
    /** Grey surfaces instead of ones in the accent's hue: only with [FireFlare]. */
    val neutral: Boolean = false,
) {
    /** A favourite's star on a cover, the same with every theme and accent. */
    val star: Color get() = Color(0xFFFFC56B)
    val isDark: Boolean get() = mode != FireMode.Light

    /** The accent for small text ("STEP 1 OF 4", "CONTINUE"): on Light as dark as it has to be to read it (4.5 to 1), elsewhere [accent] itself. */
    val accentText: Color get() {
        if (isDark) return accent
        var c = accent
        var i = 0
        // against the background, the darkest thing it stands on
        while (fireContrast(c, bg) < 4.5f && i++ < 40) c = lerp(c, Color.Black, 0.04f)
        return c
    }

    /**
     * Firelight's warm colour [c] in this palette's accent: its hue turns as far as the accent's lies from Firelight's
     * orange, so the whole look follows the accent (surfaces, edges, the warm light, the cream). With the default accent
     * it is [c] unchanged, with [FireFlare] a grey as light as it. Every warm colour a part writes itself goes through here.
     */
    fun tint(c: Color): Color = if (neutral) fireGrey(c, mode) else fireTint(c, hueShift, satScale)

    /** The light from below, near its source and further out: in the accent's hue; with [FireFlare] grey, and white on Light. */
    val lightNear: Color get() = if (neutral && !isDark) Color.White else tint(Color(0xFFE0702E))
    val lightFar: Color get() = if (neutral && !isDark) Color.White else tint(Color(0xFF8A3A1A))
}

/** The contrast of two colours, 1 to 21 (WCAG). */
internal fun fireContrast(a: Color, b: Color): Float { val x = a.luminance() + 0.05f; val y = b.luminance() + 0.05f; return if (x > y) x / y else y / x }

private fun hueOf(c: Color): FloatArray {
    val r = c.red; val g = c.green; val b = c.blue
    val max = maxOf(r, g, b); val min = minOf(r, g, b); val l = (max + min) / 2f
    if (max == min) return floatArrayOf(0f, 0f, l)
    val d = max - min
    val s = if (l > 0.5f) d / (2f - max - min) else d / (max + min)
    val h = when (max) { r -> ((g - b) / d + (if (g < b) 6f else 0f)); g -> ((b - r) / d + 2f); else -> ((r - g) / d + 4f) } * 60f
    return floatArrayOf(h, s, l)
}

private fun fireTint(c: Color, shift: Float, satScale: Float): Color {
    if (shift == 0f && satScale == 1f) return c
    val (h, s, l) = hueOf(c).let { Triple(it[0], it[1], it[2]) }
    val nh = ((h + shift) % 360f + 360f) % 360f
    return Color.hsl(nh, (s * satScale).coerceIn(0f, 1f), l, c.alpha)
}

/** [c] as a grey, for [FireFlare]: the near-black browns of Dark a little lighter, as its background is; light colours a warm off-white. */
private fun fireGrey(c: Color, mode: FireMode): Color {
    val own = hueOf(c)[2]
    val l = if (mode == FireMode.Dark && own < 0.3f) own + 0.063f else own
    return Color.hsl(45f, if (l >= 0.8f) 0.12f else 0f, l.coerceIn(0f, 1f), c.alpha)
}

/** Firelight's own orange, whose hue every accent is measured against. */
private val FIRE_HUE = hueOf(FireEmber)[0]

/** The palette for [mode], with [accent] tinting the glow, the embers and the primary action. */
fun firePal(mode: FireMode, accent: Color = FireEmber): FirePal {
    if (isFlare(accent)) return flarePal(mode)
    val base = baseFirePal(mode, accent)
    if (accent == FireEmber) return base
    val (ah, asat) = hueOf(accent).let { it[0] to it[1] }
    val shift = ah - FIRE_HUE
    val sat = if (asat < 0.25f) asat / 0.25f else 1f
    val t = { c: Color -> fireTint(c, shift, sat) }
    // the whole look follows the accent, the hint keys too (as light and as dark as before, so they read the same);
    // only the logos keep their own colours
    return base.copy(
        bg = t(base.bg), glass = t(base.glass), solid = t(base.solid), line = t(base.line),
        text = t(base.text), sub = t(base.sub), focusFill = t(base.focusFill), onFocus = t(base.onFocus),
        onFocusSub = t(base.onFocusSub), onFocusAccent = t(base.onFocusAccent), coal = t(base.coal), scrim = t(base.scrim),
        hintKey = t(base.hintKey), onHintKey = t(base.onHintKey),
        hueShift = shift, satScale = sat,
    )
}

/** The palette with [FireFlare]: only the accent is colourful, everything else grey or off-white. */
private fun flarePal(mode: FireMode): FirePal {
    val accent = if (mode == FireMode.Light) FireFlareLight else FireFlare
    val base = baseFirePal(mode, accent)
    if (mode == FireMode.Light) return base.copy(
        bg = Color(0xFFF1F0ED),
        glass = Color(0x9EFFFFFF),
        solid = Color(0xFFFAF9F6),
        line = Color(0x23000000),
        text = Color(0xFF1F1F1F),
        sub = Color(0xFF5E5D5A),
        focusFill = Color(0xFF242424),
        onFocus = Color(0xFFF5F4F2),
        onFocusSub = Color(0xFFC4C3BF),
        onFocusAccent = Color(0xFFFF9A52),
        coal = Color(0xFF8F8E8A),
        onAccent = Color.White,
        scrim = Color(0x99F1F0ED),
        hintKey = Color(0xFF242423),
        onHintKey = Color(0xFFF5F4F2),
        mark = Color(0xFF242424),
        markCut = Color(0xFFF1F0ED),
        markDim = Color(0xFF5E5D5A),
        warmth = 0.70f,
        neutral = true,
    )
    val dark = base.copy(
        bg = Color(0xFF1E1E1E),
        glass = Color(0x9E313131),
        solid = Color(0xFF252525),
        line = Color(0x1EFFFFFF),
        text = Color(0xFFF4F3F1),
        sub = Color(0xFFB7B6B3),
        focusFill = Color(0xFFF5F4F1),
        onFocus = Color(0xFF1C1C1C),
        onFocusSub = Color(0xFF5E5D5B),
        onFocusAccent = Color(0xFFA84A08),
        coal = Color(0xFF8E8D8A),
        onAccent = Color(0xFF1B1B1B),
        scrim = Color(0x9E121212),
        hintKey = Color(0xFFEDECE9),
        onHintKey = Color(0xFF1C1C1C),
        mark = Color(0xFFFAF9F7),
        markCut = Color(0xFF1E1E1E),
        markDim = Color(0xFFB7B6B3),
        warmth = 0.13f,
        neutral = true,
    )
    if (mode == FireMode.Dark) return dark
    // AMOLED: the same, on pure black with grey panels
    return dark.copy(
        bg = Color.Black, glass = Color(0xFF0F0F0F), solid = Color(0xFF0F0F0F), scrim = Color(0xB3000000), markCut = Color.Black, warmth = 0f,
    )
}

private fun baseFirePal(mode: FireMode, accent: Color): FirePal {
    // Text on the accent: dark brown or cream, whichever stands out more (WCAG contrast). Cream on Ember's orange is only
    // 2.1:1; dark brown there is about 8:1.
    val dark = Color(0xFF2A1208)
    val cream = Color(0xFFFFF3E6)
    val onAccent = if ((accent.luminance() + 0.05f) / (dark.luminance() + 0.05f) >= (cream.luminance() + 0.05f) / (accent.luminance() + 0.05f)) dark else cream
    return when (mode) {
        FireMode.Dark -> FirePal(
            mode = mode,
            bg = Color(0xFF140B08),
            glass = Color(0x9E28140C),
            solid = Color(0xFF1F120C),
            line = Color(0x24FFC496),
            text = Color(0xFFFFF3E6),
            sub = Color(0xFFE8C9AE),
            focusFill = Color(0xFFFFF1E2),
            onFocus = Color(0xFF2A1208),
            onFocusSub = Color(0xFF7A5A48),
            onFocusAccent = Color(0xFFC2410C),
            ring = accent.copy(alpha = 0.6f),
            glow = accent.copy(alpha = 0.55f),
            innerRing = accent,
            ember = accent,
            emberGlow = accent.copy(alpha = 0.7f),
            coal = Color(0xFF5A4A42),
            accent = accent,
            onAccent = onAccent,
            scrim = Color(0x9E0E0603),
            hintKey = Color(0xFFFFE7CF),
            onHintKey = Color(0xFF3A1A08),
            mark = Color(0xFFFFF6EC),
            markCut = Color(0xFF3A1A0C),
            markDim = Color(0xFFD9BBA2),
            warmth = 0.30f,
        )
        FireMode.Light -> FirePal(
            mode = mode,
            bg = Color(0xFFF4EBE1),
            glass = Color(0x9EFFFAF4),
            solid = Color(0xFFFBF4EC),
            line = Color(0x24784628),
            text = Color(0xFF2A1A12),
            sub = Color(0xFF7A5A48),
            focusFill = Color(0xFF2A1610),
            onFocus = Color(0xFFFFF1E2),
            onFocusSub = Color(0xFFE8C9AE),
            onFocusAccent = Color(0xFFFF9A55),
            ring = accent.copy(alpha = 0.45f),
            glow = accent.copy(alpha = 0.5f),
            innerRing = accent,
            ember = accent,
            emberGlow = accent.copy(alpha = 0.55f),
            coal = Color(0xFFCBB8AA),
            accent = accent,
            onAccent = onAccent,
            scrim = Color(0x99F4EBE1),
            hintKey = Color(0xFF2A1610),
            onHintKey = Color(0xFFFFE7CF),
            mark = Color(0xFF2A1610),
            markCut = Color(0xFFF4EBE1),
            markDim = Color(0xFF7A5A48),
            warmth = 0.16f,
        )
        FireMode.Amoled -> FirePal(
            mode = mode,
            bg = Color(0xFF000000),
            glass = Color(0xFF0D0907),
            solid = Color(0xFF0D0907),
            line = Color(0x1AFFBE8C),
            text = Color(0xFFFFF3E6),
            sub = Color(0xFFE8C9AE),
            focusFill = Color(0xFFFFF1E2),
            onFocus = Color(0xFF2A1208),
            onFocusSub = Color(0xFF7A5A48),
            onFocusAccent = Color(0xFFC2410C),
            ring = accent.copy(alpha = 0.6f),
            glow = accent.copy(alpha = 0.55f),
            innerRing = accent,
            ember = accent,
            emberGlow = accent.copy(alpha = 0.7f),
            coal = Color(0xFF4A3C35),
            accent = accent,
            onAccent = onAccent,
            scrim = Color(0xB3000000),
            hintKey = Color(0xFFFFE7CF),
            onHintKey = Color(0xFF3A1A08),
            mark = Color(0xFFFFF6EC),
            markCut = Color(0xFF000000),
            markDim = Color(0xFFD9BBA2),
            warmth = 0f,
        )
    }
}

/**
 * The mode for a theme name as Hearth's theme interface sends it in its "mode" column ("light", "dark", "amoled" or
 * "system"), with its "isDark" column. "system" follows [isDark]. An unknown or missing name means Dark, so a newer
 * Hearth with a theme this copy does not know never breaks an older app.
 */
fun fireModeOf(name: String?, isDark: Boolean = true): FireMode = when (name?.trim()?.lowercase()) {
    "light" -> FireMode.Light
    "amoled" -> FireMode.Amoled
    "dark" -> FireMode.Dark
    "system" -> if (isDark) FireMode.Dark else FireMode.Light
    else -> FireMode.Dark
}
