package app.hearth.firelight

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.graphics.Bitmap
import android.os.Build
import android.os.Handler
import android.os.HandlerThread
import android.view.PixelCopy
import android.view.View
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.offset
import androidx.compose.ui.unit.toSize
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import androidx.compose.animation.core.animate as run

// Firelight kit: how pages, menus, windows and messages come and go, the same in every app. Same file in every app, see FireSpec.kt.
// An app puts its pages into FirePages, everything that opens over them into FireOverlays, and its messages into FireMessages; the kit's menus and windows then move by themselves.
// Without these three nothing moves. Nobody waits for a movement: what opens is there, with its focus and its buttons, from the first picture on, and what closes is gone at once; only a picture of it still
// fades. Splashes, the setup, tours, the handover, the quick menu, the focus and the tabs keep their own movement.

object FireMotionSpec {
    const val PAGE = 180
    val PAGE_WAY = 24.dp
    const val MENU = 180
    const val MENU_OUT = 130
    const val MENU_FROM = 0.3f
    const val WINDOW = 140
    const val WINDOW_OUT = 100
    const val WINDOW_FROM = 0.97f
    const val MESSAGE = 180
    val MESSAGE_WAY = 12.dp
    /** What fills the whole screen over a game (Cauldron's pause menu). */
    const val SCREEN = 140
    /** Quick at first, soft at the end, as the quick menu. */
    val EASE = EaseOutCubic
}

// ---- pages

private class PageMove(val way: Int, start: Float) {
    var at by mutableFloatStateOf(start)
    /** While the part of the page that moves is being drawn. */
    var drawn = false
}
private class PageLast { var page: Any? = null; var depth = 0 }

/**
 * Around the page that shows, once in the app, and over the background, which stands still: when [page] changes, the new page fades in and comes 24 from the right, or from the left where its [depth] is
 * less than the last one's; at the same depth it only fades. The old page is gone at once. The lowest [bottom] and the highest [top] of it stand still: the hint bar or the row of buttons of the page that
 * opens, and the strip beside the camera. 0 where the page has none.
 *
 * [page] is what tells one page from another, compared with `==`: of the settings without the tab that is open, of a game's page with the game. [content] draws the page as before; whether its state is
 * made anew (`key`) stays the app's. **The background** stands still: outside of this, as in most apps, or inside, drawn with [FireBackdrop] and its art. Where the pages bring their own, [ground] is the
 * palette: a plain background lies under the page while it comes, so nothing else shows through (a web page, the screens of another app, black). The first page an app shows doesn't move, unless it [arrives]: 1 for a page in an activity of its own that opened from another one, -1 for one gone back to.
 */
@Composable
fun FirePages(page: Any, depth: Int, animate: Boolean, modifier: Modifier = Modifier, bottom: Dp = FireSpec.BAR, top: Dp = 0.dp, arrives: Int = 0, ground: FirePal? = null, content: @Composable BoxScope.() -> Unit) {
    val last = remember { PageLast() }
    val move = remember(page) {
        val first = last.page == null
        PageMove(if (first) arrives else depth.compareTo(last.depth), if (animate && (!first || arrives != 0)) 0f else 1f)
    }
    SideEffect { last.page = page; last.depth = depth }
    LaunchedEffect(move) { if (move.at < 1f) run(move.at, 1f, animationSpec = tween(FireMotionSpec.PAGE, easing = FireMotionSpec.EASE)) { v, _ -> move.at = v } }
    val moving by remember(move) { derivedStateOf { move.at < 1f } }
    val far = with(LocalDensity.current) { FireMotionSpec.PAGE_WAY.toPx() }
    // how far to the right of its place the page is drawn right now; its bar and its strip aren't moved
    val way = remember(move, far) { { if (move.drawn) move.way * (1f - move.at) * far else 0f } }
    Box(modifier.fillMaxSize()) {
        if (ground != null && moving) FireBackdrop(ground)
        Box(Modifier.fillMaxSize().drawWithContent { comes(move, top.toPx(), bottom.toPx()) }) {
            CompositionLocalProvider(LocalFirePageWay provides way) { content() }
        }
    }
}

/** How far the page is drawn from its place, in pixels, for a background inside of it, which stands still ([FireBackdrop]). Null outside of [FirePages]. */
internal val LocalFirePageWay = staticCompositionLocalOf<(() -> Float)?> { null }

/** The page [at] of its way: what moves in a layer of its own, what stands still as it is. At its end it is drawn as if nothing of this were there. */
private fun ContentDrawScope.comes(move: PageMove, top: Float, bottom: Float) {
    val at = move.at
    if (at >= 1f) { drawContent(); return }
    val low = size.height - bottom
    if (at > 0f) clipRect(0f, top, size.width, low) {
        drawIntoCanvas { it.saveLayer(Rect(0f, top, size.width, low), Paint().apply { alpha = at }) }
        move.drawn = true
        translate(left = move.way * (1f - at) * FireMotionSpec.PAGE_WAY.toPx()) { this@comes.drawContent() }
        move.drawn = false
        drawIntoCanvas { it.restore() }
    }
    if (top > 0f) clipRect(0f, 0f, size.width, top) { this@comes.drawContent() }
    if (bottom > 0f) clipRect(0f, low, size.width, size.height) { this@comes.drawContent() }
}

// ---- menus and windows

/** What comes: a menu grows out of what opened it, a window grows a little around its middle. */
enum class FireCome(internal val ms: Int, internal val out: Int, internal val from: Float) {
    Menu(FireMotionSpec.MENU, FireMotionSpec.MENU_OUT, FireMotionSpec.MENU_FROM),
    Window(FireMotionSpec.WINDOW, FireMotionSpec.WINDOW_OUT, FireMotionSpec.WINDOW_FROM),
}

/** One thing that is open in [FireOverlays], and how far it has come. The kit's menus and windows find it by [LocalFireMove] and say here what they are and where they stand. */
class FireMove internal constructor(internal val over: Over, internal val id: Any, start: Float) {
    internal var at by mutableFloatStateOf(start)
    internal var kind by mutableStateOf(FireCome.Window)
    /** The radius of its corners, in pixels. */
    internal var radius = 0f
    internal val scale: Float get() = kind.from + (1f - kind.from) * at
    /** The point that stays where it is while it grows. */
    internal fun pivot(r: Rect): Offset {
        if (kind == FireCome.Window) return r.center
        val c = over.lit?.translate(over.scrimAt)?.center ?: over.given?.center ?: return r.bottomCenter
        return Offset(c.x.coerceIn(r.left, r.right), c.y.coerceIn(r.top, r.bottom))
    }
}

/** Null outside of [FireOverlays]: then nothing moves. */
val LocalFireMove = compositionLocalOf<FireMove?> { null }

/** The picture of a menu or window that has closed. [from]: how far it had come. */
internal class Gone(val id: Any, val image: ImageBitmap, val place: Rect, val pivot: Offset, val kind: FireCome, val radius: Float, val from: Float, val veil: Float) {
    var at by mutableFloatStateOf(from)
    /** How large it is beside the picture: that was taken at the size it had. */
    val grown: Float get() = (kind.from + (1f - kind.from) * at) / (kind.from + (1f - kind.from) * from)
}

internal class Over {
    var open: FireMove? = null
    var page: Any? = null
    /** How dark the layer behind it is, 0 to 1. */
    var veil by mutableFloatStateOf(1f)
    var gone by mutableStateOf<Gone?>(null)
    /** Where what is open stands at its full size, in the root's pixels; null until it has been placed. Kept here and not with each menu: one window can take over the place of the one before without being laid out anew. */
    var place by mutableStateOf<Rect?>(null)
    /** What opened it: what the dimmed layer leaves lit, in that layer's own pixels, else what the app says, in the root's. */
    var lit by mutableStateOf<Rect?>(null)
    var given by mutableStateOf<Rect?>(null)
    /** The dimmed layer: where it lies, how large it is, and how it is drawn, as dark as it is told. */
    var scrimAt by mutableStateOf(Offset.Zero)
    var scrimSize = Size.Zero
    var scrim: (DrawScope.(Float) -> Unit)? = null
}

/**
 * Around everything that opens over the pages, once in the app, at its place above them, and always there, also while nothing is open: `FireOverlays(state.dialog?.id, animate) { DialogHost() }`.
 * [open] tells one menu or window from another, compared with `==`, null for none. It stays the same for as long as the same window is open, also when something in it changes. The kit's menus, windows
 * and dimmed layers in [content] ([FireMenuPanel], [FirePopupMenu], [FireDialogCard], [FireScrim], [FireMenuScrim]) then come and go by themselves; for one the app draws itself: [fireComes].
 *
 * - **What opened a menu** is what [FireMenuScrim] leaves lit. Where it leaves nothing lit, the app says it with [from], in the root's pixels (`boundsInRoot()`): the game that was held, the button.
 * - **One after another:** the first is gone at once, the page stays dimmed, only the new one comes.
 * - **Closing:** [content] is empty at once, as without this, so the focus, the buttons and the page's hints are the app's as before. Only a picture of the menu still shrinks and fades.
 * - **[page],** if the app passes the one it gives [FirePages]: when a row of a menu opens a page, nothing of the menu stays over it.
 *
 * A menu or window in an Android window of its own (a dialog) has its own [FireOverlays] inside. It comes the same way, and is gone at once.
 */
@Composable
fun FireOverlays(open: Any?, animate: Boolean, modifier: Modifier = Modifier, from: Rect? = null, page: Any? = null, content: @Composable BoxScope.() -> Unit) {
    val over = remember { Over() }
    val view = LocalView.current
    val move = remember(open) {
        if (open == null) null else {
            val gone = over.gone
            // opened again while it still goes: it turns around. Else it starts from nothing
            if (over.open == null) over.veil = if (!animate) 1f else gone?.let { it.veil * it.at / it.from } ?: 0f
            FireMove(over, open, if (!animate) 1f else if (gone != null && gone.id == open) gone.at else 0f)
        }
    }
    SideEffect {
        val was = over.open
        if (was !== move) {
            if (move != null) { over.lit = null; over.scrim = null }
            over.gone = if (was != null && move == null && animate && page == over.page) picture(view, was) else null
            // it is drawn in this very frame, the first one without the menu
            Snapshot.sendApplyNotifications()
        }
        over.open = move
        over.given = from
        over.page = page
    }
    LaunchedEffect(move) {
        val gone = over.gone
        if (move != null) {
            val start = move.at; val veil = over.veil
            if (start < 1f || veil < 1f) run(0f, 1f, animationSpec = tween((move.kind.ms * (1f - start)).toInt().coerceAtLeast(1), easing = FireMotionSpec.EASE)) { v, _ ->
                move.at = start + (1f - start) * v
                over.veil = veil + (1f - veil) * v
            }
        } else if (gone != null) {
            run(0f, 1f, animationSpec = tween((gone.kind.out * gone.from).toInt().coerceAtLeast(1), easing = FireMotionSpec.EASE)) { v, _ -> gone.at = gone.from * (1f - v) }
            if (over.gone === gone) over.gone = null
        }
    }
    Box(modifier.fillMaxSize()) {
        CompositionLocalProvider(LocalFireMove provides move) { content() }
        // above all of it and without a touch of its own, so the page below gets every one
        var at by remember { mutableStateOf(Offset.Zero) }
        Canvas(Modifier.fillMaxSize().onGloballyPositioned { at = it.positionInRoot() }) { over.gone?.let { goes(it, over, at) } }
    }
}

private fun DrawScope.goes(gone: Gone, over: Over, origin: Offset) {
    val left = gone.at / gone.from
    if (left <= 0f) return
    withTransform({ translate(-origin.x, -origin.y) }) {
        over.scrim?.let { draw -> withTransform({ translate(over.scrimAt.x, over.scrimAt.y); clipRect(0f, 0f, over.scrimSize.width, over.scrimSize.height) }) { sized(over.scrimSize) { draw(left * gone.veil) } } }
        val s = gone.grown
        withTransform({ scale(s, s, gone.pivot) }) {
            val r = gone.place
            clipPath(Path().apply { addRoundRect(RoundRect(r, CornerRadius(gone.radius * (gone.kind.from + (1f - gone.kind.from) * gone.from)))) }) {
                drawImage(gone.image, dstOffset = IntOffset(Math.round(r.left), Math.round(r.top)), dstSize = IntSize(gone.image.width, gone.image.height), alpha = left)
            }
        }
    }
}

/**
 * For a menu or a window the app draws itself, in [FireOverlays]: after its place and its size, before its background. [radius] is the one of its corners. The kit's own have it already; glass of the
 * app's own takes it through [fireFloat]'s `comes` instead.
 */
@Composable
fun Modifier.fireComes(kind: FireCome, radius: Dp): Modifier = this.moving(rememberFireMove(kind, radius))

@Composable
internal fun rememberFireMove(kind: FireCome, radius: Dp): FireMove? {
    val move = LocalFireMove.current ?: return null
    val px = with(LocalDensity.current) { radius.toPx() }
    SideEffect { move.radius = px }
    // known before the movement begins, and only once
    remember(move, kind) { move.kind = kind }
    return move
}

internal fun Modifier.moving(move: FireMove?): Modifier = if (move == null) this else this
    // before the layer, so this is where it stands at its full size
    .onGloballyPositioned { val at = it.positionInRoot(); move.over.place = Rect(at, it.size.toSize()) }
    .graphicsLayer {
        val at = move.at
        if (at < 1f) {
            alpha = at
            scaleX = move.scale; scaleY = move.scale
            move.over.place?.let { r -> if (r.width > 0f && r.height > 0f) move.pivot(r).let { p -> transformOrigin = TransformOrigin((p.x - r.left) / r.width, (p.y - r.top) / r.height) } }
        }
    }

/** A dimmed layer of the kit: [draw] draws it, as dark as it is told. Outside of [FireOverlays] always all of it. */
@Composable
internal fun Modifier.dims(lit: Rect?, draw: DrawScope.(Float) -> Unit): Modifier {
    val move = LocalFireMove.current ?: return this.drawWithContent { draw(1f); drawContent() }
    val now = rememberUpdatedState(draw)
    SideEffect { move.over.lit = lit; move.over.scrim = { part -> now.value(this, part) } }
    return this
        .onGloballyPositioned { move.over.scrimAt = it.positionInRoot(); move.over.scrimSize = it.size.toSize() }
        .drawWithContent { draw(move.over.veil); drawContent() }
}

/** Draws with the size the layer had, not that of what it is drawn on now. */
private fun DrawScope.sized(size: Size, draw: DrawScope.() -> Unit) {
    val was = drawContext.size
    drawContext.size = size
    try { draw() } finally { drawContext.size = was }
}

/**
 * Only for tests: gives the picture of a menu that closes, of [Rect] in the root's pixels. A test has no screen that could be copied, so without this a menu there is gone at once; the kit's own
 * tests set it. Null, as in the app itself: the real way.
 */
object FireMotion { @Volatile var test: ((Rect) -> ImageBitmap?)? = null }

private val copier by lazy { Handler(HandlerThread("fire-motion").apply { start() }.looper) }

/** What the screen shows of [move] right now: the last frame, in which it is still there. Null where that can't be had at once: then it is simply gone. */
private fun picture(view: View, move: FireMove): Gone? {
    val full = move.over.place ?: return null
    if (move.at <= 0.05f) return null
    val p = move.pivot(full); val s = move.scale
    val r = Rect(p.x + (full.left - p.x) * s, p.y + (full.top - p.y) * s, p.x + (full.right - p.x) * s, p.y + (full.bottom - p.y) * s)
    val image = FireMotion.test?.invoke(r) ?: screen(view, r)?.asImageBitmap() ?: return null
    return Gone(move.id, image, r, p, move.kind, move.radius, move.at, move.over.veil)
}

private fun screen(view: View, r: Rect): Bitmap? = runCatching {
    if (Build.FINGERPRINT == "robolectric" || !view.isAttachedToWindow) return null
    val window = view.context.activity()?.window ?: return null
    val root = window.peekDecorView() ?: return null
    // drawn in a window of its own, not in the activity's: that one can't be copied from here
    if (view.rootView !== root.rootView) return null
    val at = IntArray(2).also(view::getLocationInWindow)
    val from = android.graphics.Rect(Math.round(r.left) + at[0], Math.round(r.top) + at[1], Math.round(r.right) + at[0], Math.round(r.bottom) + at[1])
    if (from.isEmpty || from.left < 0 || from.top < 0 || from.right > root.width || from.bottom > root.height) return null
    val b = Bitmap.createBitmap(from.width(), from.height(), Bitmap.Config.ARGB_8888)
    val done = CountDownLatch(1)
    var result = PixelCopy.ERROR_UNKNOWN
    PixelCopy.request(window, from, b, { result = it; done.countDown() }, copier)
    if (done.await(COPY_MS, TimeUnit.MILLISECONDS) && result == PixelCopy.SUCCESS) b else null
}.getOrNull()
/** The longest the picture may take. It takes a few; a busy device then closes the menu without the movement. */
private const val COPY_MS = 32L

private fun Context.activity(): Activity? { var c: Context? = this; while (c is ContextWrapper) { if (c is Activity) return c; c = c.baseContext }; return null }

// ---- messages

/**
 * Where the app shows its messages, always there: `FireMessages(state.message, animate, Modifier.align(Alignment.BottomCenter)…) { m -> FireMessage(m.text, pal, ok = m.ok) }`. [now] is the message, null
 * for none. It fades in and rises 12 to its place, and goes by fading. One that follows another while that still stands is there at once, in its place. Not for anything that can have the focus.
 */
@Composable
fun <T : Any> FireMessages(now: T?, animate: Boolean, modifier: Modifier = Modifier, content: @Composable (T) -> Unit) {
    val state = remember { MessageMove<T>(if (now != null && !animate) 1f else 0f) }
    SideEffect { if (now != null) state.last = now }
    LaunchedEffect(now != null, animate) {
        val to = if (now != null) 1f else 0f
        if (!animate) state.at = to
        else if (state.at != to) {
            // from nothing it rises; one that still goes only becomes whole again
            if (state.at == 0f) state.rises = true else if (to == 0f) state.rises = false
            val from = state.at
            run(from, to, animationSpec = tween((FireMotionSpec.MESSAGE * kotlin.math.abs(to - from)).toInt().coerceAtLeast(1), easing = FireMotionSpec.EASE)) { v, _ -> state.at = v }
        }
        if (now == null) state.last = null
    }
    val shown = now ?: (if (animate) state.last else null) ?: return
    Box(
        modifier
            // the layer is larger than the message by the glow of [FireKeyMessage], which reaches over its edge; its place and its size stay the message's
            .layout { m, c ->
                val r = FireSpec.REACH.roundToPx()
                val p = m.measure(c.offset(r * 2, r * 2))
                layout((p.width - r * 2).coerceAtLeast(0), (p.height - r * 2).coerceAtLeast(0)) { p.place(-r, -r) }
            }
            .graphicsLayer {
                val at = if (animate) state.at else 1f
                alpha = at
                if (state.rises) translationY = (1f - at) * FireMotionSpec.MESSAGE_WAY.toPx()
            }
            .padding(FireSpec.REACH)
            .then(if (now == null) Modifier.clearAndSetSemantics { } else Modifier),
    ) { content(shown) }
}
private class MessageMove<T : Any>(start: Float) { var at by mutableFloatStateOf(start); var last by mutableStateOf<T?>(null); var rises = true }

// ---- the whole screen

/** For what fills the whole screen over a running game, such as Cauldron's pause menu: it fades in once, as a whole, without growing. Gone it is at once. */
@Composable
fun Modifier.fireFadesIn(animate: Boolean): Modifier {
    val at = remember { mutableStateOf(if (animate) 0f else 1f) }
    LaunchedEffect(Unit) { if (at.value < 1f) run(at.value, 1f, animationSpec = tween(FireMotionSpec.SCREEN, easing = FireMotionSpec.EASE)) { v, _ -> at.value = v } }
    return this.graphicsLayer { alpha = at.value }
}
