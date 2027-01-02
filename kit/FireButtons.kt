package app.hearth.firelight

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// Firelight kit: buttons and list rows. Same file in every app, see FireSpec.kt.
// These only draw. They are never focusable themselves: the app puts its own focus handling in [modifier] and tells
// them whether they are [focused], so each app keeps exactly the focus behaviour it has today.

/** How a button looks when it is not focused. Focused, every button is filled with FirePal.focusFill, only Danger stays red: nothing else is cream without the focus. */
enum class FireButtonStyle {
    /** Over the app's own content. */
    Glass,
    /** Over the game, a web page and in the keyboard. In a dialog: [Quiet] and [Accent]. */
    Solid,
    /** The main action of a dialog: Update, Continue, Remove. The accent; focused cream like every button. */
    Accent,
    /** The main action of the dialog that switches the device off, and nothing else: red, stays red when focused, with a cream ring. */
    Danger,
    /** The main action of a page: Play, Resume, Next. Looks as Accent. */
    Primary,
    /** A quiet button inside a solid card or a dialog. */
    Quiet,
}

/** Touch only: a tap. Adds no focus, so a controller never lands on anything the app did not make focusable. */
internal fun Modifier.fireTap(label: String?, onTap: (() -> Unit)?): Modifier =
    if (onTap == null) this else this
        .pointerInput(onTap) { detectTapGestures { onTap() } }
        .semantics {
            role = Role.Button
            onClick(label) { onTap(); true }
        }

/** The one pill button of every app: 44 high, Dense focus. */
@Composable
fun FireButton(
    label: String,
    pal: FirePal,
    focused: Boolean,
    modifier: Modifier = Modifier,
    style: FireButtonStyle = FireButtonStyle.Glass,
    icon: List<String>? = null,
    animate: Boolean = true,
    /** 44; 48 for the big actions of a game page and the pause menu. */
    height: androidx.compose.ui.unit.Dp = 44.dp,
    /** The [icon] filled: "Play" and "Continue" on a game's page. */
    iconFilled: Boolean = false,
    onTap: (() -> Unit)? = null,
) {
    val shape = RoundedCornerShape(50)
    val rest = when (style) {
        FireButtonStyle.Glass -> Modifier.fireGlass(pal, shape)
        FireButtonStyle.Solid -> Modifier.fireSolid(pal, shape)
        FireButtonStyle.Accent, FireButtonStyle.Primary -> Modifier.background(pal.accent, shape)
        else -> Modifier.background(pal.text.copy(alpha = 0.08f), shape).border(1.dp, pal.line, shape)
    }
    val fill = when (style) {
        FireButtonStyle.Danger -> Modifier.background(if (focused) pal.dangerFocus else pal.danger, shape)
        else -> Modifier.fireFocusFill(focused, pal, shape, animate, rest)
    }
    val fg = when (style) {
        FireButtonStyle.Danger -> pal.onDanger
        FireButtonStyle.Accent, FireButtonStyle.Primary -> fireInk(focused, pal.onFocus, pal.onAccent, animate)
        else -> fireInk(focused, pal.onFocus, pal.text, animate)
    }
    // on the red, which stays, the ring is cream, so focus shows
    val ringPal = if (style == FireButtonStyle.Danger) pal.copy(innerRing = pal.focusFill) else pal
    Row(
        modifier
            .fireFocus(focused, FireFocusKind.Dense, height / 2, ringPal, animate)
            .height(height)
            .clip(shape)
            .then(fill)
            .fireTap(label, onTap)
            .padding(horizontal = 22.dp),
        // stretched wide (Play on an upright page) the icon and label stay in the middle, as Hearth's buttons
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) FireIcon(icon, fg, size = 18.dp, filled = iconFilled)
        BasicText(label, style = fireText(FireType.BUTTON, fg, FontWeight.SemiBold), maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/** A round button with only an icon (Search, Close, the arrows of the find bar). [label] is what TalkBack says. */
@Composable
fun FireIconButton(
    icon: List<String>,
    label: String,
    pal: FirePal,
    focused: Boolean,
    modifier: Modifier = Modifier,
    style: FireButtonStyle = FireButtonStyle.Glass,
    animate: Boolean = true,
    /** 56 at the end of a [FireWideRow]. */
    size: Dp = 44.dp,
    onTap: (() -> Unit)? = null,
) {
    val shape = RoundedCornerShape(50)
    val fill = Modifier.fireFocusFill(
        focused, pal, shape, animate,
        when (style) {
            FireButtonStyle.Solid -> Modifier.fireSolid(pal, shape)
            FireButtonStyle.Accent -> Modifier.background(pal.accent, shape)
            else -> Modifier.fireGlass(pal, shape)
        },
    )
    val fg = fireInk(focused, pal.onFocus, if (style == FireButtonStyle.Accent) pal.onAccent else pal.text, animate)
    Box(
        modifier
            .fireFocus(focused, FireFocusKind.Dense, size / 2, pal, animate)
            .height(size)
            .width(size)
            .clip(shape)
            .then(fill)
            .fireTap(label, onTap),
        contentAlignment = Alignment.Center,
    ) { FireIcon(icon, fg, size = 18.dp, label = label) }
}

/**
 * The one list row of every app: menus, pickers, settings pages, search results, downloads. Dense focus.
 * [ember]: null for none, true for a lit ember (the current choice, on, done), false for a coal (off, missing).
 */
@Composable
fun FireRow(
    label: String,
    pal: FirePal,
    focused: Boolean,
    modifier: Modifier = Modifier,
    sub: String? = null,
    icon: List<String>? = null,
    ember: Boolean? = null,
    animate: Boolean = true,
    onTap: (() -> Unit)? = null,
    /** A picture at the left: a cover in search results, an app icon. */
    leading: (@Composable () -> Unit)? = null,
    /** The logo of the app this row leads to ("Hearth"), in the colour of an icon. */
    mark: FireApp? = null,
    trailing: (@Composable RowScope.() -> Unit)? = null,
) {
    val shape = RoundedCornerShape(FireSpec.ROW_RADIUS)
    val fg = fireInk(focused, pal.onFocus, pal.text, animate)
    val fgSub = fireInk(focused, pal.onFocusSub, pal.sub, animate)
    Row(
        modifier
            .fillMaxWidth()
            .fireFocus(focused, FireFocusKind.Dense, FireSpec.ROW_RADIUS, pal, animate)
            .heightIn(min = 48.dp)
            .clip(shape)
            .fireFocusFill(focused, pal, shape, animate)
            .fireTap(label, onTap)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (ember != null) FireEmberDot(ember, pal)
        leading?.invoke()
        if (icon != null) FireIcon(icon, fireInk(focused, pal.onFocusAccent, pal.text, animate), size = 20.dp)
        if (mark != null) FireMark(mark, pal.markAsIcon(fireInk(focused, pal.onFocusAccent, pal.text, animate)), 20.dp, label = null)
        androidx.compose.foundation.layout.Column(Modifier.weight(1f)) {
            BasicText(label, Modifier.fireLongName(focused, animate), style = fireText(FireType.ROW, fg), maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (sub != null) BasicText(sub, style = fireText(FireType.SMALL, fgSub), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (trailing != null) trailing()
    }
}

object FireWideSpec {
    val BUTTON = 56.dp
    val GAP = 8.dp
    /** From the sides and the bottom of a narrow screen. */
    val EDGE = 16.dp
    /** Above the row, to what stands over it. */
    val TOP = 10.dp
    /** The widest a button of the setup gets, except held upright. */
    val MOST = 320.dp
}

/** Which button of a [FireWideRow] gets a row of its own where the words don't fit beside each other. */
enum class FireWideApart {
    /** The setup: of three buttons the middle one, above the others. Back and Next always stay beside each other. */
    Middle,
    /** The actions of a page: the last, which is the main one, below the others. */
    Last,
}

/**
 * The large row of buttons at the bottom: in every step of a setup ([FireSetupBar]), and for the actions of a page on a narrow screen without a
 * controller. The [buttons], [FireWideButton]s, are 56 high and equally wide, together as wide as the row; one alone takes all of it. The main one stands
 * last. Where not every word fits, [apart] gets a row of its own, and of two the longer one gets wider. [end] is a round button at the right end, as high as the row (Search).
 * [most]: the widest a button gets, and never more than half the row; the row then stands at the right, so the main button keeps its place whether another stands
 * beside it or not. An empty `Spacer` as the last one keeps that place free. Without any button the row takes no room.
 * The room around the row comes with [modifier]: 16 at the sides and below ([FireWideSpec.EDGE]).
 */
@Composable
fun FireWideRow(modifier: Modifier = Modifier, apart: FireWideApart = FireWideApart.Last, end: (@Composable () -> Unit)? = null, most: Dp = Dp.Unspecified, buttons: @Composable () -> Unit) {
    Layout(contents = listOf<@Composable () -> Unit>(buttons, { end?.invoke() }), modifier = modifier.fillMaxWidth()) { (all, last), c ->
        val w = c.maxWidth
        val h = FireWideSpec.BUTTON.roundToPx()
        val gap = FireWideSpec.GAP.roundToPx()
        val round = last.map { it.measure(Constraints.fixed(h, h)) }
        val room = (w - round.size * (h + gap)).coerceAtLeast(0)
        // no button at all: no room either
        if (all.isEmpty() && round.isEmpty()) return@Layout layout(w, 0) { }
        // half the row at most, but never less than the longest word needs
        val cap = if (most == Dp.Unspecified) Int.MAX_VALUE else maxOf(minOf(most.roundToPx(), (room - gap) / 2), all.maxOfOrNull { it.maxIntrinsicWidth(h) } ?: 0)
        fun one(n: Int, r: Int) = ((r - gap * (n - 1)) / n.coerceAtLeast(1)).coerceIn(0, cap)
        val fits = all.isEmpty() || one(all.size, room).let { o -> all.all { it.maxIntrinsicWidth(h) <= o } }
        val alone = when {
            fits || all.size < 2 -> null
            apart == FireWideApart.Last -> all.last()
            all.size > 2 -> all[all.size / 2]
            else -> null
        }
        // from the top: what stands on each line; the round button stands on the line that is not the one of its own
        val rest = all.filter { it !== alone }
        val lines = if (alone == null) listOf(rest) else if (apart == FireWideApart.Last) listOf(rest, listOf(alone)) else listOf(listOf(alone), rest)
        val placed = lines.map { l ->
            val each = one(l.size, if (l === rest) room else w)
            val wide = IntArray(l.size) { each }
            // two whose words don't fit in halves: the longer one takes what the other can spare, so no word is cut
            if (l.size == 2) {
                val need = l.map { it.maxIntrinsicWidth(h) }
                val long = if (need[0] > need[1]) 0 else 1
                val more = minOf(need[long] - each, each - need[1 - long]).coerceAtLeast(0)
                wide[long] += more; wide[1 - long] -= more
            }
            l.mapIndexed { i, m -> m.measure(Constraints.fixed(wide[i], h)) }
        }
        layout(w, lines.size * h + (lines.size - 1) * gap) {
            lines.forEachIndexed { i, l ->
                val y = i * (h + gap)
                var x = if (cap == Int.MAX_VALUE) 0 else (if (l === rest) room else w) - placed[i].sumOf { it.width } - gap * (l.size - 1)
                placed[i].forEach { it.placeRelative(x, y); x += it.width + gap }
                if (l === rest) round.forEach { it.placeRelative(w - h, y) }
            }
        }
    }
}

/**
 * A large button of a [FireWideRow]: 56 high, as wide as its place. [main]: the page's main action, in the accent. With [icon] it stands over the word, as in
 * [FireTouchBar] (Copy, Move, Share, Delete). [key]: the controller's key that does the same, before the word: the one that goes back, in the setup's "Back",
 * only while a controller is in use, with the printed letter ([FireLetters]).
 */
@Composable
fun FireWideButton(
    label: String,
    pal: FirePal,
    focused: Boolean,
    modifier: Modifier = Modifier,
    main: Boolean = false,
    icon: List<String>? = null,
    key: String? = null,
    animate: Boolean = true,
    onTap: (() -> Unit)? = null,
) {
    val shape = RoundedCornerShape(50)
    val ink = fireInk(focused, pal.onFocus, if (main) pal.onAccent else pal.text, animate)
    val box = modifier
        .fireFocus(focused, FireFocusKind.Dense, FireWideSpec.BUTTON / 2, pal, animate)
        .fillMaxWidth()
        .height(FireWideSpec.BUTTON)
        .clip(shape)
        .fireFocusFill(focused, pal, shape, animate, if (main) Modifier.background(pal.accent, shape) else Modifier.fireGlass(pal, shape))
        .fireTap(label, onTap)
        .padding(horizontal = 10.dp)
    if (icon != null) Column(box, Arrangement.spacedBy(3.dp, Alignment.CenterVertically), Alignment.CenterHorizontally) {
        FireIcon(icon, ink, size = 20.dp)
        BasicText(label, style = fireText(FireType.CAPS, if (main) ink else fireInk(focused, pal.onFocusSub, pal.sub, animate)), maxLines = 1, overflow = TextOverflow.Ellipsis)
    } else Row(box, Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally), Alignment.CenterVertically) {
        // on the cream of the focus the key is dark, or it would be gone
        // a screen reader says only the word
        if (key != null) Box(Modifier.clearAndSetSemantics { }) { FireHintKey(key, if (focused) pal.copy(hintKey = pal.onFocus, onHintKey = pal.focusFill) else pal, size = FireSpec.HINT_KEY_COMPACT) }
        BasicText(label, Modifier.weight(1f, false), style = fireText(FireType.BUTTON, ink, FontWeight.SemiBold), maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
