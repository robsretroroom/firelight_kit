package app.hearth.firelight

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

// Firelight kit, since kit 43: the window for a value (Sound volume, Background blur), the same in every app. Same file in every
// app, see FireSpec.kt. It only draws and follows a finger; what the value does, its steps by the D-pad, its sound and where the focus
// goes stay each app's own.

/** The hints of [FireSliderDialog]: while the bar has the focus, and while one of its buttons has it. */
fun fireSliderHints(onBar: Boolean): List<FireHint> =
    if (onBar) listOf(FireHint("\u25C0\u25B6", "Change"), FireHint("A", "Done"), FireHint("B", "Cancel")) else listOf(FireHint("A", "Select"), FireHint("B", "Cancel"))

/** A value from 0 to 1 of a slider as one of its steps: the nearest one between [min] and [max]. */
fun fireSliderStep(share: Float, min: Int, max: Int, step: Int): Int {
    val to = min + (share.coerceIn(0f, 1f) * (max - min) / step).roundToInt() * step
    return to.coerceIn(min, max)
}

/** What stands beside the bar: "Off" at 0, else the value with its unit ("60%"). */
fun fireSliderWord(value: Int, unit: String = ""): String = if (value == 0) "Off" else "$value$unit"

/**
 * The window for a value: its title, a bar with the value beside it, "Cancel" and "Done". The focus starts on the bar. Left and right
 * change the value by one step and stay on the bar; A on the bar is Done. Cancel, B and a tap beside the window bring the old value back.
 * What it changes is seen or heard at once, also under a finger.
 *
 * [onSlide] gets the new value while a finger taps or drags, [onLetGo] when it lets go (there the app plays its sound once: a finger makes no
 * steps one could hear). [word]: what stands at the right, see [fireSliderWord].
 */
@Composable
fun FireSliderDialog(
    title: String,
    value: Int,
    min: Int,
    max: Int,
    step: Int,
    word: String,
    pal: FirePal,
    modifier: Modifier = Modifier,
    barFocused: Boolean = true,
    cancelFocused: Boolean = false,
    doneFocused: Boolean = false,
    barModifier: Modifier = Modifier,
    cancelModifier: Modifier = Modifier,
    doneModifier: Modifier = Modifier,
    animate: Boolean = true,
    onSlide: (Int) -> Unit = {},
    onLetGo: () -> Unit = {},
    onCancel: (() -> Unit)? = null,
    onDone: (() -> Unit)? = null,
) {
    FireDialogCard(title, pal, modifier, content = {
        FireSliderBar(title, value, min, max, step, word, pal, barFocused, barModifier, animate, onSlide, onLetGo)
    }) {
        FireButton("Cancel", pal, cancelFocused, cancelModifier, style = FireButtonStyle.Quiet, animate = animate, onTap = onCancel)
        FireButton("Done", pal, doneFocused, doneModifier, style = FireButtonStyle.Accent, animate = animate, onTap = onDone)
    }
}

/** The bar of [FireSliderDialog] alone, for a window with several (red, green and blue of a light): then with its [name] at the left. */
@Composable
fun FireSliderBar(
    label: String,
    value: Int,
    min: Int,
    max: Int,
    step: Int,
    word: String,
    pal: FirePal,
    focused: Boolean,
    modifier: Modifier = Modifier,
    animate: Boolean = true,
    onSlide: (Int) -> Unit = {},
    onLetGo: () -> Unit = {},
    name: String? = null,
) {
    val shape = RoundedCornerShape(50)
    val slide by rememberUpdatedState(onSlide)
    val let by rememberUpdatedState(onLetGo)
    val ink = fireInk(focused, pal.onFocus, pal.text, animate)
    val share = (value - min).toFloat() / (max - min).coerceAtLeast(1)
    Row(
        modifier
            .fillMaxWidth()
            .fireFocus(focused, FireFocusKind.Dense, 28.dp, pal, animate)
            .heightIn(min = 56.dp)
            .clip(shape)
            .fireFocusFill(focused, pal, shape, animate, Modifier.background(pal.text.copy(alpha = 0.07f), shape))
            .semantics {
                contentDescription = label
                stateDescription = word
                progressBarRangeInfo = ProgressBarRangeInfo(value.toFloat(), min.toFloat()..max.toFloat(), ((max - min) / step - 1).coerceAtLeast(0))
                setProgress { to -> slide(fireSliderStep((to - min) / (max - min).coerceAtLeast(1), min, max, step)); let(); true }
            }
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (name != null) BasicText(name, Modifier.widthIn(min = 48.dp), style = fireText(FireType.ROW, ink), maxLines = 1)
        // as high as the row, so a finger needn't hit the thin bar
        Box(
            Modifier.weight(1f).height(56.dp)
                .pointerInput(min, max, step) { detectTapGestures { slide(fireSliderStep(it.x / size.width, min, max, step)); let() } }
                .pointerInput(min, max, step) {
                    detectHorizontalDragGestures(onDragEnd = { let() }, onDragCancel = { let() }) { c, _ -> c.consume(); slide(fireSliderStep(c.position.x / size.width, min, max, step)) }
                },
            contentAlignment = Alignment.CenterStart,
        ) { FireBarTrack(share, pal, fireInk(focused, pal.onFocusSub, pal.sub, animate).copy(alpha = 0.25f), height = 8.dp) }
        BasicText(word, Modifier.widthIn(min = 48.dp), style = fireText(FireType.ROW, ink, FontWeight.SemiBold).copy(textAlign = TextAlign.End), maxLines = 1)
    }
}
