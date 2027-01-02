package app.hearth.firelight

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.graphics.Rect
import android.os.Handler
import android.os.Looper
import android.view.PixelCopy
import android.view.View
import android.view.Window
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.border
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp

// Firelight kit: the setting "See-through menus". Same file in every app, see FireSpec.kt.
// Off, as at first: everything that opens on top of a page is solid. On: the menus, the windows that open from them and the quick menu are blurred glass in the
// colour of a window. They take one still of the screen behind them as they open and blur that once, away from the main thread. Until it is there they are solid in the same
// colour, so they open as fast as without it; then the glass fades in. Where no still can be had, and on AMOLED, they stay solid. The still is only in memory, and gone with the menu.

/** The setting, around all screens of an app: `CompositionLocalProvider(LocalFireSeeThrough provides settings.seeThrough)`. */
val LocalFireSeeThrough = staticCompositionLocalOf { false }

/**
 * What lies behind an app's menus and isn't drawn by the app itself, a web page or a game: the still of the window has only a hole there. [place] is where it lies in the window, in pixels, null while it
 * isn't there; [picture] gives a picture of it, or null, on the main thread. Without it a menu with `overContent` stays solid.
 */
class FireContent(val place: () -> Rect?, val picture: (give: (Bitmap?) -> Unit) -> Unit)
val LocalFireContent = staticCompositionLocalOf<FireContent?> { null }

/**
 * Only for an app's tests, which set [test] before the menu opens, so a picture doesn't depend on when it is taken: [FireTestStill] with the screen without the
 * menu (at any size) gives the glass at once, without one the menu stays solid. Null, as in the app itself: the real way.
 */
object FireStill { @Volatile var test: FireTestStill? = null }
class FireTestStill(val screen: Bitmap?)

object FireStillSpec {
    /** How solid the glass is over the app's own screens, and over a web page or a game, which can be any colour. */
    const val GLASS = 0.82f
    const val GLASS_OVER = 0.90f
    /** How much stronger the still's colours are than the screen's, so they can be seen through the glass (Paul, 1 January 2027). */
    const val COLOUR = 1.8f
    /** The still is taken at this part of the screen's size: it is blurred anyway. */
    const val SHRINK = 4
    /** How far the blur reaches, in dp, the same on every screen. */
    const val REACH = 16f
    /** How long the glass takes to fade in. */
    const val FADE_MS = 140
    /** So long after the last menu is gone the next one still takes over its still: a window that opens from a menu. */
    const val KEEP_MS = 250L
}

/**
 * The surface of everything that opens on top of a page: solid ([fireSolid]), or the glass with [LocalFireSeeThrough]. [FireMenuPanel], [FirePopupMenu], [FireQuickPanel] and [FireDialogCard] with `glass`
 * have it; for a window or a quick menu that an app draws itself it goes where `fireSolid` or the background stood, after the size and [fireQuickPlace]. [overContent]: over a web page or a game. [edge] false
 * leaves the line around it out. [comes] and the [radius] of its corners: it moves as [fireComes] says, and the picture behind the glass stands still meanwhile. Questions, and windows for typing or for choosing pictures, stay solid.
 */
@Composable
fun Modifier.fireFloat(pal: FirePal, shape: Shape, overContent: Boolean = false, animate: Boolean = true, edge: Boolean = true, comes: FireCome? = null, radius: Dp = 0.dp): Modifier {
    val content = LocalFireContent.current
    val glassy = LocalFireSeeThrough.current && pal.mode != FireMode.Amoled && (!overContent || content != null || FireStill.test != null)
    val view = LocalView.current
    val still = rememberFireStill(glassy, pal.solid, if (overContent) content else null)
    val given = FireStill.test != null
    val part = if (overContent) FireStillSpec.GLASS_OVER else FireStillSpec.GLASS
    val cover by animateFloatAsState(if (still == null) 1f else part, tween(if (animate && !given) FireStillSpec.FADE_MS else 0), label = "menuGlass")
    var own by remember { mutableStateOf(Offset.Zero) }
    var shift by remember { mutableStateOf(Offset.Zero) }
    val move = if (comes == null) null else rememberFireMove(comes, radius)
    val placed = this.moving(move)
    if (!glassy) return if (edge) placed.fireSolid(pal, shape) else placed.clip(shape).drawBehind { drawRect(pal.solid) }
    return placed
        .onGloballyPositioned {
            // where it lies on the still, which is the whole window: the still stands still while a quick menu slides over it
            val mine = IntArray(2); val all = IntArray(2)
            view.getLocationOnScreen(mine)
            view.page().getLocationOnScreen(all)
            own = it.positionInRoot()
            shift = Offset((mine[0] - all[0]).toFloat(), (mine[1] - all[1]).toFloat())
        }
        .clip(shape)
        .drawBehind {
            if (still != null) {
                val w = view.page()
                // while it moves, its place is where it stands at the end
                val full = move?.over?.place
                val at = (full?.topLeft ?: own) + shift
                // the menu grows, and what it shows of the page doesn't: so it is drawn as much larger as the menu is smaller
                val k = if (move == null || full == null || move.at >= 1f) 1f else 1f / move.scale
                val p = if (k == 1f || move == null || full == null) Offset.Zero else move.pivot(full) - full.topLeft
                scale(k, k, p) { drawImage(still, dstOffset = IntOffset(-Math.round(at.x), -Math.round(at.y)), dstSize = IntSize(w.width, w.height)) }
            }
            drawRect(pal.solid.copy(alpha = cover))
        }
        .then(if (edge) Modifier.border(1.dp, pal.line, shape) else Modifier)
}

/** The blurred still behind a menu, null until it is there. [on] false asks for none. */
@Composable
private fun rememberFireStill(on: Boolean, solid: Color, content: FireContent?): ImageBitmap? {
    val view = LocalView.current
    val given = FireStill.test
    val shown = remember(view, on, given) { mutableStateOf<FireStills.Job?>(null) }
    // asked for before the menu is drawn for the first time, so what is copied is the screen without it
    DisposableEffect(view, on, given) {
        val job = if (on && given == null) FireStills.enter(view, solid, content) else null
        shown.value = job
        onDispose { if (job != null) FireStills.leave(job) }
    }
    if (!on) return null
    if (given != null) return remember(given) { given.screen?.let { strong(it, view.wide()).asImageBitmap() } }
    val job = shown.value ?: return null
    // another theme, or a turned screen, while it is open: the old still no longer fits
    val root = view.page()
    return if (job.solid == solid && job.w == root.width && job.h == root.height) job.image else null
}

/**
 * Keeps the still of the page while one window follows another. Call it once where the app draws its menus and windows, for as long as any of them is open, solid ones and a page for typing too:
 * `if (window != null) FireStillKeep()`. Without it a list that comes back after a solid window ("Artwork and details" after "Change artwork") would take its still while the solid one is still on the
 * screen, and show that. It draws nothing, and does nothing while the menus are solid. [overContent]: while a web page is open. It has to come before the window in the code, or around it.
 */
@Composable
fun FireStillKeep(pal: FirePal, overContent: Boolean = false) {
    val content = LocalFireContent.current
    val on = LocalFireSeeThrough.current && pal.mode != FireMode.Amoled && FireStill.test == null && (!overContent || content != null)
    val view = LocalView.current
    DisposableEffect(view, on) {
        val job = if (on) FireStills.enter(view, pal.solid, if (overContent) content else null) else null
        onDispose { if (job != null) FireStills.leave(job) }
    }
}

/** The stills that are in use. One is taken for the first menu on a page, and what opens from that menu takes it over: on the screen stands the menu by then, not the page. */
internal object FireStills {
    class Job(val window: Window, val solid: Color, val w: Int, val h: Int) { var image by mutableStateOf<ImageBitmap?>(null); var users = 1 }
    private val main by lazy { Handler(Looper.getMainLooper()) }
    private var now: Job? = null
    /** How many were taken, for the tests. */
    var taken = 0; private set

    fun enter(view: View, solid: Color, content: FireContent?): Job? {
        val window = view.context.activity()?.window ?: return null
        val root = window.peekDecorView() ?: return null
        if (!root.isAttachedToWindow || root.width <= 0 || root.height <= 0) return null
        now?.let {
            if (it.window === window && it.solid == solid && it.w == root.width && it.h == root.height) { it.users++; return it }
            // another theme or a turned screen while something is still open: that would be in the picture, so this one stays solid
            if (it.window === window && it.users > 0) return null
        }
        val job = Job(window, solid, root.width, root.height)
        now = job
        take(job, root.wide(), content)
        return job
    }

    fun leave(job: Job) {
        job.users--
        if (job.users <= 0) main.postDelayed({ if (job.users <= 0) { if (now === job) now = null; job.image = null } }, FireStillSpec.KEEP_MS)
    }

    private fun take(job: Job, wide: Float, content: FireContent?) {
        taken++
        val small = Bitmap.createBitmap((job.w / FireStillSpec.SHRINK).coerceAtLeast(1), (job.h / FireStillSpec.SHRINK).coerceAtLeast(1), Bitmap.Config.ARGB_8888)
        val finish = { Thread({
            val b = runCatching { strong(small, wide).asImageBitmap() }.getOrNull()
            main.post { if (job.users > 0 || now === job) job.image = b }
        }, "fire-still").start() }
        // a window that may not be copied, or that has nothing on the screen yet, leaves the menu solid
        runCatching {
            PixelCopy.request(job.window, small, { result ->
                if (result == PixelCopy.SUCCESS) {
                    if (content == null) finish()
                    else runCatching { content.picture { page ->
                        val place = content.place()
                        if (page != null && !page.isRecycled && place != null) runCatching {
                            val k = 1f / FireStillSpec.SHRINK
                            Canvas(small).drawBitmap(page, null, android.graphics.RectF(place.left * k, place.top * k, place.right * k, place.bottom * k), Paint(Paint.FILTER_BITMAP_FLAG))
                        }.onSuccess { finish() }
                    } }
                }
            }, main)
        }
    }
}

/** For a quick menu drawn with Android's own views (Skewer): [picture], what lies behind the whole window, blurred and with the stronger colours, as the glass has it. [wide] is the window's width in dp. Not on the main thread. */
fun fireStillOf(picture: Bitmap, wide: Float): Bitmap = strong(picture, wide)

private fun strong(b: Bitmap, wide: Float): Bitmap {
    val soft = if (b.config == Bitmap.Config.ARGB_8888) b else b.copy(Bitmap.Config.ARGB_8888, false)
    // [fireBlur] goes by the picture's width, so the same reach needs more on a narrow screen
    val blurred = fireBlur(soft, (FireStillSpec.REACH * 600f / wide.coerceAtLeast(200f)).toInt().coerceAtLeast(1))
    val out = Bitmap.createBitmap(blurred.width, blurred.height, Bitmap.Config.ARGB_8888)
    Canvas(out).drawBitmap(blurred, 0f, 0f, Paint().apply { colorFilter = ColorMatrixColorFilter(ColorMatrix().apply { setSaturation(FireStillSpec.COLOUR) }) })
    return out
}

/** The view of the whole window, which the still shows, also for a menu in a window of its own. */
private fun View.page(): View = context.activity()?.window?.peekDecorView() ?: rootView
private fun View.wide() = rootView.width / resources.displayMetrics.density
private fun Context.activity(): Activity? { var c: Context? = this; while (c is ContextWrapper) { if (c is Activity) return c; c = c.baseContext }; return null }
