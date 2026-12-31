package app.hearth.firelight

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import kotlin.math.abs
import kotlin.math.max

// Firelight kit, since kit 38: Roost's logo and the parts of its lockscreen: the hint that is held, the big clock, the light behind a
// hold, the embers of a combination, and the game's card. Same file in every app, see FireSpec.kt. The card and FireStartingCard are
// also Cauldron's and Skewer's, for a game started from the lockscreen; the rest only Roost uses.

/**
 * Roost's rooster, always with its comb, which is the family's flame. [eye] and [beak] go from 0, closed, to 1, open; [comb] is the size
 * of the flame, [COMB_ASLEEP] to 1. [FireMark] draws it asleep, and in a setup as it wakes.
 */
data class FireRooster(val eye: Float, val comb: Float, val beak: Float) {
    companion object {
        const val COMB_ASLEEP = 0.74f
        const val COMB_SETUP = 0.62f
        val Asleep = FireRooster(0f, COMB_ASLEEP, 0f)
        val Awake = FireRooster(1f, 1f, 1f)

        /** On the way from asleep to awake: eye, beak and comb together. */
        fun waking(e: Float) = FireRooster(e, COMB_ASLEEP + (1f - COMB_ASLEEP) * e, e)

        /** In the setup: the eye opens step by step and the comb grows, the beak opens only on the last. [flame] goes from [FireSetupSpec.FLAME_START] to 1. */
        fun setup(flame: Float): FireRooster {
            val q = ((flame - FireSetupSpec.FLAME_START) / (1f - FireSetupSpec.FLAME_START)).coerceIn(0f, 1f)
            return FireRooster(q, COMB_SETUP + (1f - COMB_SETUP) * q, ((q - 0.7f) / 0.3f).coerceIn(0f, 1f))
        }

        private fun soft(t: Float, a: Float, b: Float): Float { val x = ((t - a) / (b - a)).coerceIn(0f, 1f); return x * x * (3f - 2f * x) }

        /** The splash at [t], 0 to 100: asleep, then it wakes, crows once and blinks. The notes of [FireSound.SplashRoost] follow the same times. */
        fun splash(t: Float): FireRooster {
            val blink = soft(t, 70f, 72f) * (1f - soft(t, 72.5f, 75f))
            return FireRooster(soft(t, 38f, 52f) * (1f - blink), COMB_ASLEEP + (1f - COMB_ASLEEP) * soft(t, 46f, 54f), soft(t, 46f, 53f) * (1f - soft(t, 64f, 69f)))
        }
    }
}

private fun p(d: String) = PathParser().parsePathString(d).toPath()
private val roosterHead by lazy { p("M12.6 28.6C12.6 23.4 17 20.2 22.6 20.2C29.4 20.2 32.8 24.2 34 30C35.2 35.6 38.4 40.4 43 45H10C12.8 40.4 13.8 37 13.3 33.6C12.9 31.8 12.6 30.2 12.6 28.6Z") }
private val roosterBeakUp by lazy { p("M11.2 21.8L2.6 26.8L11 27.4Z") }
private val roosterBeakLow by lazy { p("M11 28.2L4.4 28.3L11.2 31.4Z") }

/** The rooster on its grid of 48, as large as the canvas. Its eye is a real hole, as the flame's heart is. */
fun DrawScope.fireRooster(pal: FirePal, look: FireRooster) = withTransform({
    val s = size.minDimension / 48f
    translate((size.width - 48f * s) / 2f, (size.height - 48f * s) / 2f)
    scale(s, s, pivot = Offset.Zero)
}) {
    // the eye: a round lower edge, and a lid that hangs below its middle asleep and above it awake
    val k = -0.35f + 1.35f * look.eye
    val lid = max(0.01f, abs(k) * 3.1f)
    val whole = Path().apply {
        fillType = PathFillType.EvenOdd
        addPath(roosterHead)
        moveTo(17.4f, 27.2f)
        arcTo(Rect(17.4f, 24.1f, 23.6f, 30.3f), 180f, -180f, false)
        arcTo(Rect(17.4f, 27.2f - lid, 23.6f, 27.2f + lid), 0f, if (k > 0f) -180f else 180f, false)
        close()
    }
    drawPath(whole, pal.mark)
    val pupil = 1.25f * max(0f, (look.eye - 0.4f) / 0.6f)
    if (pupil > 0f) drawCircle(pal.mark, pupil, Offset(20.2f, 27f))
    withTransform({ rotate(18f * look.beak, Offset(11.2f, 24.8f)) }) { drawPath(roosterBeakUp, pal.markDim) }
    withTransform({ rotate(-20f * look.beak, Offset(11.2f, 29.6f)) }) { drawPath(roosterBeakLow, pal.markDim) }
    drawCircle(pal.markDim, 2.7f, Offset(9.4f, 37f))
    val f = 0.82f * look.comb
    withTransform({ translate(23f, 18.2f); scale(f, f, pivot = Offset.Zero); translate(-24.5f, -37f) }) { drawPath(fireFlame, pal.mark) }
}

/** The rooster in any state, for the lockscreen's header and the splash. */
@Composable
fun FireRoosterMark(look: FireRooster, pal: FirePal, size: Dp, modifier: Modifier = Modifier, label: String? = null) =
    Canvas(modifier.size(size).then(if (label != null) Modifier.semantics { contentDescription = label } else Modifier)) { fireRooster(pal, look) }

object FireHoldSpec {
    val RING = 52.dp
    val THICK = 3.dp
    /** Between the key and its word, so the ring stays clear of the word; the same while nothing is held, so nothing moves. */
    val GAP = 12.dp
    /** How long until the ring is full, and until it is empty again. */
    const val FILL_MS = 900
    const val EMPTY_MS = 300
}

/**
 * A hint whose button is held: a ring in the accent goes round the key as far as it was held, [share] from 0 to 1. The app moves it, by
 * the clock and not by frames, in [FireHoldSpec.FILL_MS] and back in [FireHoldSpec.EMPTY_MS]. A finger on the hint holds it too: [onHold]
 * with the time it came down, then [onLet]. Without animations the ring still fills, because it says how long to hold.
 */
@Composable
fun FireHoldHint(hint: FireHint, share: () -> Float, pal: FirePal, modifier: Modifier = Modifier, onHold: (Long) -> Unit = {}, onLet: () -> Unit = {}) {
    val hold by rememberUpdatedState(onHold)
    val let by rememberUpdatedState(onLet)
    Box(
        modifier
            .pointerInput(Unit) { awaitEachGesture { val d = awaitFirstDown(); d.consume(); hold(d.uptimeMillis); waitForUpOrCancellation(); let() } }
            .drawWithContent {
                drawContent()
                val s = share().coerceIn(0f, 1f)
                if (s > 0f) {
                    val w = FireHoldSpec.THICK.toPx()
                    val d = FireHoldSpec.RING.toPx() - w
                    drawArc(
                        pal.accent, -90f, 360f * s, false, Offset((FireSpec.HINT_KEY.toPx() - d) / 2f, (size.height - d) / 2f), Size(d, d),
                        style = Stroke(w, cap = if (s < 1f) StrokeCap.Round else StrokeCap.Butt),
                    )
                }
            },
    ) { FireHintItem(hint, pal, gap = FireHoldSpec.GAP) }
}

/** The big clock of the lockscreen: [day] small above it, and the time in one to three [lines] that never break by themselves. */
@Composable
fun FireClock(day: String, lines: List<String>, words: Boolean, pal: FirePal, modifier: Modifier = Modifier, narrow: Boolean = false) {
    val size = if (words) (if (narrow) FireType.CLOCK_WORDS_NARROW else FireType.CLOCK_WORDS) else if (narrow) FireType.CLOCK_NUMBERS_NARROW else FireType.CLOCK_NUMBERS
    Column(modifier, Arrangement.spacedBy(8.dp)) {
        BasicText(day, style = fireText(FireType.ROW, pal.sub), maxLines = 1)
        BasicText(lines.joinToString("\n"), style = fireTitle(size, pal.text).copy(lineHeight = 1.06.em), maxLines = lines.size.coerceAtLeast(1), softWrap = false)
    }
}

/**
 * What rises behind the lockscreen while a button is held: the [warm] light, or the game's artwork ([art], as [glow] from [fireGlow]),
 * each from 0 to 1. With [art] at 1 it covers everything behind it.
 */
@Composable
fun FireHoldLight(pal: FirePal, warm: () -> Float, art: () -> Float, glow: Bitmap?) {
    if (glow != null) Box(Modifier.fillMaxSize().alpha(art())) {
        Image(glow.asImageBitmap(), null, Modifier.fillMaxSize(), contentScale = ContentScale.FillBounds, filterQuality = FilterQuality.High)
        // the words stay readable on any picture
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(0f to pal.bg.copy(alpha = 0.85f), 0.4f to pal.bg.copy(alpha = 0.55f), 1f to pal.bg.copy(alpha = 0.55f))))
    }
    Box(
        Modifier.fillMaxSize().alpha(warm()).drawBehind {
            drawRect(
                Brush.radialGradient(
                    0f to pal.lightNear.copy(alpha = 0.5f), 0.6f to pal.lightFar.copy(alpha = 0.26f), 1f to Color.Transparent,
                    center = Offset(size.width / 2f, size.height * 1.1f), radius = maxOf(size.width, size.height) * 0.95f,
                ),
            )
        },
    )
}

/** The embers of a button combination: one for each press it has, [lit] as they come. It never shows which button it was. */
@Composable
fun FirePressEmbers(lit: Int, of: Int, pal: FirePal, modifier: Modifier = Modifier) = Row(modifier, Arrangement.spacedBy(FireSpec.GAP), Alignment.CenterVertically) {
    repeat(of) { FireEmberDot(it < lit, pal, size = 14.dp) }
}

object FireGameCardSpec {
    val WIDTH = 332.dp
    val PAD = 16.dp
    val COVER_WIDTH = 80.dp
    val COVER_HEIGHT = 120.dp
    val COVER_RADIUS = 14.dp
    val LINE = 160.dp
    /** The last line's height, so nothing moves when the loading line takes its place. */
    val LAST = 18.dp
    /** In the middle of the screen, while the game starts; how long it takes there, and how long it takes to fade over the game. */
    const val STARTING_SCALE = 1.4f
    const val GLIDE_MS = 500
    const val FADE_MS = 250
    /** The note under the card shows only when the start takes longer than this. */
    const val NOTE_MS = 1500L
    /**
     * What Cauldron and Skewer send to Roost's package ([ROOST]), and to no other, once the card stands on the game's own screen, or the start
     * failed. Until then Roost keeps its own card over everything, so nothing shows between the apps; [WAIT_MS] at most.
     */
    const val SHOWS = "app.hearth.roost.CARD_SHOWS"
    const val ROOST = "app.hearth.roost"
    const val WAIT_MS = 5000L
}

/**
 * The game played last, or with [starting] the one that starts: then it says "Starting" and has the kit's loading line. [stillRunning]: a game's app is still
 * open, so Roost can't start the game; the card says "Still running", without the line of when it was played. Its height stays, so nothing moves. Without a [cover]
 * the kit's empty one.
 */
@Composable
fun FireGameCard(title: String, played: String, cover: Bitmap?, starting: Boolean, pal: FirePal, modifier: Modifier = Modifier, animate: Boolean = true, stillRunning: Boolean = false) {
    val shape = RoundedCornerShape(FireSpec.CARD_RADIUS)
    Row(modifier.width(FireGameCardSpec.WIDTH).fireGlass(pal, shape).padding(FireGameCardSpec.PAD), Arrangement.spacedBy(FireGameCardSpec.PAD), Alignment.CenterVertically) {
        Box(Modifier.size(FireGameCardSpec.COVER_WIDTH, FireGameCardSpec.COVER_HEIGHT).clip(RoundedCornerShape(FireGameCardSpec.COVER_RADIUS))) {
            if (cover != null) Image(cover.asImageBitmap(), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            else FireMissingCover(title, pal, Modifier.fillMaxSize(), showTitle = false)
        }
        Column(Modifier.weight(1f), Arrangement.spacedBy(6.dp)) {
            BasicText(if (starting) "STARTING" else if (stillRunning) "STILL RUNNING" else "LAST PLAYED", style = fireCaps(pal.sub), maxLines = 1)
            BasicText(title, style = fireTitle(FireType.CARD_TITLE, pal.text), maxLines = 2, overflow = TextOverflow.Ellipsis)
            Box(Modifier.height(FireGameCardSpec.LAST), contentAlignment = Alignment.CenterStart) {
                if (starting) FireLoadingLine(pal, Modifier.width(FireGameCardSpec.LINE), animate = animate, byClock = true)
                else if (!stillRunning && played.isNotEmpty()) BasicText(played, style = fireText(FireType.SMALL, pal.sub), maxLines = 1)
            }
        }
    }
}

/**
 * The Starting screen of a game that was started from Roost's lockscreen, in Cauldron and Skewer: the lockscreen's card in the middle, on the
 * artwork, exactly where Roost left it, so nothing moves when the app opens. No logo and no sound of the app. It stays until the game
 * shows, then the app fades it out over the game ([FireGameCardSpec.FADE_MS]).
 *
 * [glow] is [fireGlow] of the artwork, or of the cover without one; null: the plain warm room. Roost shows this same screen once its card
 * has arrived. [note] is a quiet line under the card, for an app that has something to say while it takes long. Always the whole screen,
 * at font scale 1.0 and in Hearth's colours.
 */
@Composable
fun FireStartingCard(title: String, cover: Bitmap?, glow: Bitmap?, pal: FirePal, modifier: Modifier = Modifier, note: String? = null, animate: Boolean = true) {
    FireBackdrop(pal, modifier) {
        FireHoldLight(pal, { 0f }, { 1f }, glow)
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            FireGameCard(title, "", cover, true, pal, Modifier.graphicsLayer { scaleX = FireGameCardSpec.STARTING_SCALE; scaleY = FireGameCardSpec.STARTING_SCALE }, animate)
        }
        // below the card, which is drawn larger than it is laid out: half of it and what it has grown
        if (!note.isNullOrBlank()) Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            BasicText(note, Modifier.padding(top = (FireGameCardSpec.COVER_HEIGHT + FireGameCardSpec.PAD * 2) * FireGameCardSpec.STARTING_SCALE + 60.dp), style = fireText(FireType.BODY, pal.sub), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
