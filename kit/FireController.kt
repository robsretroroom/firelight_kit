package app.hearth.firelight

import android.content.Context
import android.hardware.input.InputManager
import android.view.InputDevice
import android.view.KeyEvent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// Firelight kit: when the button hints show, and how a controller is noticed. Same file in every app, see FireSpec.kt.
// Taken from Hearth. The rule is in FIRELIGHT.md, "When hints show".

/** The setting "Controller" under Settings, Controls: Auto, On, Off, in this order. */
enum class FireControllerMode { Auto, On, Off }

/**
 * Whether a controller is in use: one is built in or connected, or a controller's button was pressed. It stays so until the
 * controller is gone; a touch changes nothing. Call [start] once when the app opens and [onKey] with every key event. One for
 * each process of an app.
 */
object FireController {
    var inUse by mutableStateOf(false)
        private set

    /** The name of the device that was noticed, for a line in Settings that helps to find a wrong detection. */
    var device by mutableStateOf<String?>(null)
        private set

    private var started = false

    fun start(context: Context) {
        if (started) return
        started = true
        look(gone = true)
        val input = context.applicationContext.getSystemService(Context.INPUT_SERVICE) as? InputManager ?: return
        input.registerInputDeviceListener(object : InputManager.InputDeviceListener {
            override fun onInputDeviceAdded(deviceId: Int) = look(gone = false)
            override fun onInputDeviceChanged(deviceId: Int) = look(gone = false)
            override fun onInputDeviceRemoved(deviceId: Int) = look(gone = true)
        }, null)
    }

    /** [gone]: no controller found means there is none any more. Else what a pressed button told stays. */
    private fun look(gone: Boolean) {
        val found = connected()
        if (found == null && !gone) return
        inUse = found != null
        device = found
    }

    /** A real (not virtual) device that is a gamepad or has a button A: built-in buttons are not always reported as a gamepad. */
    private fun connected(): String? = InputDevice.getDeviceIds().toList().firstNotNullOfOrNull { id ->
        val d = InputDevice.getDevice(id) ?: return@firstNotNullOfOrNull null
        if (d.isVirtual) return@firstNotNullOfOrNull null
        val pad = d.sources and InputDevice.SOURCE_GAMEPAD == InputDevice.SOURCE_GAMEPAD
        if (pad || d.hasKeys(KeyEvent.KEYCODE_BUTTON_A).firstOrNull() == true) d.name else null
    }

    /**
     * A key only a controller sends means one is in use, even if it was not seen connecting: any key from a gamepad, A, B, X, Y
     * or Start from a real device, and the D-pad from one that is no typing keyboard (a Bluetooth keyboard's arrows don't count).
     */
    fun onKey(e: KeyEvent) {
        if (inUse) return
        val d = e.device ?: return
        if (d.isVirtual) return
        val pad = e.source and InputDevice.SOURCE_GAMEPAD == InputDevice.SOURCE_GAMEPAD
        val button = e.keyCode in BUTTONS
        val arrows = e.keyCode in KeyEvent.KEYCODE_DPAD_UP..KeyEvent.KEYCODE_DPAD_RIGHT && d.keyboardType != InputDevice.KEYBOARD_TYPE_ALPHABETIC
        if (pad || button || arrows) { inUse = true; device = d.name }
    }

    private val BUTTONS = setOf(
        KeyEvent.KEYCODE_BUTTON_A, KeyEvent.KEYCODE_BUTTON_B, KeyEvent.KEYCODE_BUTTON_X, KeyEvent.KEYCODE_BUTTON_Y, KeyEvent.KEYCODE_BUTTON_START,
    )
}

/** Whether a controller counts as in use, with the setting "Controller" in [mode]. */
fun fireControllerInUse(mode: FireControllerMode, noticed: Boolean = FireController.inUse): Boolean = when (mode) {
    FireControllerMode.On -> true
    FireControllerMode.Off -> false
    FireControllerMode.Auto -> noticed
}

/**
 * Whether the button hints show, and the L1 and R1 badges beside tabs: always on a wide screen, where they are touch buttons
 * too; on one narrower than [FireSpec.NARROW] only with a [controller] in use. Without them every action has a touch button.
 * [width] is the screen's, in the units the app draws in.
 */
fun fireShowsHints(width: Dp, controller: Boolean): Boolean = width >= FireSpec.NARROW || controller

/**
 * How wide the app's screen is, for the kit's parts that look different on a narrow one, in the units the app draws in. Null: the kit asks
 * Android for the window's width. An app that draws itself in a smaller box ("Simulate screen") says the box's width here.
 */
val LocalFireWidth = androidx.compose.runtime.staticCompositionLocalOf<Dp?> { null }

/** The width of the app's screen, see [LocalFireWidth]. */
@Composable
fun fireScreenWidth(): Dp {
    // read, so that a screen that is turned or resized is drawn again
    androidx.compose.ui.platform.LocalConfiguration.current
    val px = androidx.compose.ui.platform.LocalContext.current.resources.displayMetrics.widthPixels
    return LocalFireWidth.current ?: (px / androidx.compose.ui.platform.LocalDensity.current.density).dp
}

/** Whether the app's screen is narrow, as a phone held upright or a 4:3 handheld is. */
@Composable
fun fireNarrow(): Boolean = fireScreenWidth() < FireSpec.NARROW

/**
 * Which button confirms and what is printed on it. [confirmIsB]: the button Android reports as B confirms and A goes back, else
 * the other way round. [swapped]: the controller's print is not what Android reports, A says B and X says Y (many handhelds). Every
 * hint and every sentence that names a button takes its letter from here, so it shows what the player sees on the button.
 */
data class FireLetters(val confirmIsB: Boolean = false, val swapped: Boolean = false) {
    /** The letter printed on the button that Android reports as [code]: "A", "B", "X" or "Y"; anything else stays as it is. */
    fun printed(code: String): String = if (!swapped) code else when (code) { "A" -> "B"; "B" -> "A"; "X" -> "Y"; "Y" -> "X"; else -> code }

    val confirm: String get() = printed(if (confirmIsB) "B" else "A")
    val back: String get() = printed(if (confirmIsB) "A" else "B")

    /** The value of "Button layout" in Settings: "A confirms" or "B confirms", always with the printed letter. */
    val value: String get() = "$confirm confirms"

    companion object {
        /** From the two answers of the setup: which button was pressed, and which letter ("A" or "B") is printed on it. */
        fun from(confirmIsB: Boolean, printed: String) = FireLetters(confirmIsB, swapped = printed != if (confirmIsB) "B" else "A")
    }
}
