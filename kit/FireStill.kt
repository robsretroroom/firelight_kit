package app.hearth.firelight

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.graphics.Bitmap
import android.os.Handler
import android.os.Looper
import android.view.PixelCopy
import android.view.View
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.border
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp

// Firelight kit: the blurred glass of the Start menu and the menu on X. Same file in every app, see FireSpec.kt.
// The menu takes one still of the screen behind it as it opens and blurs that once, away from the main thread. Until it is there the menu is
// solid in the same colour, so it opens as fast as before; then the glass fades in. Where no still can be had, it stays solid.

/**
 * Only for an app's tests, which set [test] before the menu opens, so a picture doesn't depend on when it is taken: [FireTestStill] with the screen without the
 * menu (at any size) gives the glass at once, without one the menu stays solid. Null, as in the app itself: the real way.
 */
object FireStill { @Volatile var test: FireTestStill? = null }
class FireTestStill(val screen: Bitmap?)

object FireStillSpec {
    /** How see-through the glass is over the still, as on a game's page ([onArt]). */
    const val GLASS = 0.82f
    /** How much stronger the still's colours are than the screen's, so they can be seen through the glass (Paul, 1 January 2027). */
    const val COLOUR = 1.8f
    /** The still is taken at this part of the screen's size: it is blurred anyway. */
    const val SHRINK = 4
    /** How far the blur reaches, in dp, the same on every screen. */
    const val REACH = 16f
    /** How long the glass takes to fade in. */
    const val FADE_MS = 140
}

/** The blurred still behind a menu, null until it is there. [on] false asks for none. */
@Composable
internal fun rememberFireStill(on: Boolean): ImageBitmap? {
    val view = LocalView.current
    if (!on) return null
    val given = FireStill.test
    if (given != null) return remember(given) { given.screen?.let { blurred(it, view) } }
    var still by remember(view) { mutableStateOf<ImageBitmap?>(null) }
    // asked for before the menu is drawn for the first time, so what is copied is the screen without it
    DisposableEffect(view) {
        var open = true
        val window = view.context.activity()?.window
        val root = window?.peekDecorView()
        if (window != null && root != null && root.isAttachedToWindow && root.width > 0 && root.height > 0) {
            val main = Handler(Looper.getMainLooper())
            val small = Bitmap.createBitmap((root.width / FireStillSpec.SHRINK).coerceAtLeast(1), (root.height / FireStillSpec.SHRINK).coerceAtLeast(1), Bitmap.Config.ARGB_8888)
            // a window that may not be copied, or that has nothing on the screen yet, leaves the menu solid
            runCatching {
                PixelCopy.request(window, small, { result ->
                    if (result == PixelCopy.SUCCESS && open) Thread({
                        val b = runCatching { blurred(small, view) }.getOrNull()
                        main.post { if (open) still = b }
                    }, "fire-still").start()
                }, main)
            }
        }
        onDispose { open = false }
    }
    return still
}

private fun blurred(b: Bitmap, view: View): ImageBitmap {
    val wide = view.rootView.width / view.resources.displayMetrics.density
    // [fireBlur] goes by the picture's width, so the same reach needs more on a narrow screen
    return fireBlur(b, (FireStillSpec.REACH * 600f / wide.coerceAtLeast(200f)).toInt().coerceAtLeast(1)).asImageBitmap()
}

private fun Context.activity(): Activity? { var c: Context? = this; while (c is ContextWrapper) { if (c is Activity) return c; c = c.baseContext }; return null }

private val STRONGER = ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(FireStillSpec.COLOUR) })

/** The surface of a menu: blurred glass over the app's own screens, solid with [solid] (over a game or a web page) and on AMOLED. */
@Composable
internal fun Modifier.fireMenuSurface(pal: FirePal, shape: Shape, solid: Boolean, animate: Boolean): Modifier {
    if (solid || pal.mode == FireMode.Amoled) return this.fireSolid(pal, shape)
    val view = LocalView.current
    val still = rememberFireStill(true)
    val given = FireStill.test != null
    // the colour of a window, not the lighter one of the panels: everything around an open menu is dimmed, and it would stand out too light
    val glass = pal.solid
    val cover by animateFloatAsState(if (still == null) 1f else FireStillSpec.GLASS, tween(if (animate && !given) FireStillSpec.FADE_MS else 0), label = "menuGlass")
    var at by remember { mutableStateOf(Offset.Zero) }
    return this
        .onGloballyPositioned {
            // where the menu lies on the still, which is the whole window
            val mine = IntArray(2); val all = IntArray(2)
            view.getLocationOnScreen(mine)
            (view.context.activity()?.window?.peekDecorView() ?: view.rootView).getLocationOnScreen(all)
            at = it.positionInRoot() + Offset((mine[0] - all[0]).toFloat(), (mine[1] - all[1]).toFloat())
        }
        .clip(shape)
        .drawBehind {
            if (still != null) {
                val w = view.rootView
                drawImage(still, dstOffset = IntOffset(-Math.round(at.x), -Math.round(at.y)), dstSize = IntSize(w.width, w.height), colorFilter = STRONGER)
            }
            drawRect(glass.copy(alpha = cover))
        }
        .border(1.dp, pal.line, shape)
}
