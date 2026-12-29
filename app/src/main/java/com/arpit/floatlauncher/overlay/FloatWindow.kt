package com.arpit.floatlauncher.overlay

import android.content.Context
import android.graphics.PixelFormat
import android.os.Build
import android.view.Gravity
import android.view.WindowManager
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.arpit.floatlauncher.core.AppSettings
import com.arpit.floatlauncher.core.Bounds
import com.arpit.floatlauncher.core.Screen
import com.arpit.floatlauncher.core.ToolKind
import com.arpit.floatlauncher.core.WindowMath
import com.arpit.floatlauncher.ui.FloatLauncherTheme

/** What a window needs from the service that owns it. */
interface OverlayHost {
    fun screen(): Screen
    fun onCloseRequested(kind: ToolKind)
    fun onGeometryChanged(kind: ToolKind, normal: Bounds)
}

/**
 * One floating tool window. The window is a TYPE_APPLICATION_OVERLAY view that
 * hosts a ComposeView. It is not focusable by default, so other apps keep their
 * input. It becomes focusable only while a text field inside it is in use.
 */
class FloatWindow(
    private val ctx: Context,
    private val wm: WindowManager,
    val kind: ToolKind,
    val settings: AppSettings,
    private val host: OverlayHost,
    initial: Bounds,
) {
    val boundsState: MutableState<Bounds> = mutableStateOf(initial)
    val minimisedState: MutableState<Boolean> = mutableStateOf(false)
    val maximisedState: MutableState<Boolean> = mutableStateOf(false)
    val textFocusState: MutableState<Boolean> = mutableStateOf(false)

    private val density = ctx.resources.displayMetrics.density
    val minW = WindowMath.dpToPx(WindowMath.MIN_W_DP, density)
    val minH = WindowMath.dpToPx(WindowMath.MIN_H_DP, density)
    private val marginPx = WindowMath.dpToPx(WindowMath.MAXIMISE_MARGIN_DP, density)
    private val minVisiblePx = WindowMath.dpToPx(WindowMath.MIN_VISIBLE_DP, density)
    private val snapPx = WindowMath.dpToPx(WindowMath.SNAP_DP, density)
    private val bubblePx = WindowMath.dpToPx(WindowMath.BUBBLE_DP, density)

    private var normal: Bounds = initial
    private var preKeyboardY: Int? = null
    private var attached = false
    private val owner = OverlayOwner()

    private val params = WindowManager.LayoutParams(
        initial.w,
        initial.h,
        overlayType(),
        FLAGS_IDLE,
        PixelFormat.TRANSLUCENT,
    ).apply {
        gravity = Gravity.TOP or Gravity.START
        x = initial.x
        y = initial.y
        alpha = settings.opacityPct / 100f
        softInputMode = WindowManager.LayoutParams.SOFT_INPUT_ADJUST_NOTHING
    }

    val view: ComposeView = ComposeView(ctx).apply {
        setViewTreeLifecycleOwner(owner)
        setViewTreeSavedStateRegistryOwner(owner)
        setViewTreeViewModelStoreOwner(owner)
        setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnLifecycleDestroyed(owner.lifecycle))
        setContent {
            FloatLauncherTheme(settings.theme) {
                FloatWindowUi(this@FloatWindow)
            }
        }
    }

    fun show() {
        owner.resume()
        if (!attached) {
            wm.addView(view, params)
            attached = true
        }
    }

    fun close() {
        if (attached) {
            try {
                wm.removeViewImmediate(view)
            } catch (e: Exception) {
                // Already gone. Nothing to do.
            }
            attached = false
        }
        owner.destroy()
    }

    /** Moves the window to the front. Posted, so it never runs in the middle of a touch. */
    fun bringToFront() {
        if (textFocusState.value) return
        view.post { raise() }
    }

    private fun raise() {
        if (!attached || textFocusState.value) return
        try {
            wm.removeViewImmediate(view)
            wm.addView(view, params)
        } catch (e: Exception) {
            // The window could not be re-added. It stays where it was.
        }
    }

    fun moveTo(x: Int, y: Int) {
        if (maximisedState.value) return
        setBounds(boundsState.value.copy(x = x, y = y))
    }

    /** Resize from the bounds at the start of the drag, using the total drag offset. */
    fun resizeTo(start: Bounds, dx: Int, dy: Int) {
        if (maximisedState.value || minimisedState.value) return
        setBounds(WindowMath.resize(start, dx, dy, host.screen(), minW, minH))
    }

    /** Called when a move or resize ends. Keeps the window on screen and optionally snaps it to an edge. */
    fun gestureEnded(snap: Boolean) {
        if (maximisedState.value) return
        val s = host.screen()
        var b = WindowMath.clampPosition(boundsState.value, s, minVisiblePx)
        if (snap && settings.snapToEdge && !minimisedState.value) {
            b = WindowMath.snap(b, s, snapPx)
        }
        setBounds(b)
        if (!minimisedState.value) normal = b
        persist()
    }

    fun toggleMinimised() {
        if (minimisedState.value) {
            minimisedState.value = false
            setBounds(WindowMath.clampPosition(normal, host.screen(), minVisiblePx))
            persist()
        } else {
            if (maximisedState.value) {
                maximisedState.value = false
            } else {
                normal = boundsState.value
            }
            minimisedState.value = true
            setBounds(Bounds(normal.x, normal.y, bubblePx, bubblePx))
        }
    }

    fun toggleMaximised() {
        if (minimisedState.value) return
        if (maximisedState.value) {
            maximisedState.value = false
            setBounds(normal)
            persist()
        } else {
            normal = boundsState.value
            maximisedState.value = true
            setBounds(WindowMath.maximised(host.screen(), marginPx))
        }
    }

    /** Focus for typing. Makes the window focusable and lifts it above the keyboard. */
    fun textFocus(focused: Boolean) {
        if (focused == textFocusState.value) return
        textFocusState.value = focused
        if (focused) {
            params.flags = params.flags and WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE.inv()
            if (!minimisedState.value && !maximisedState.value) {
                val b = boundsState.value
                val y = WindowMath.keyboardAvoidY(b.y, b.h, host.screen().h)
                if (y != b.y) {
                    preKeyboardY = b.y
                    setBounds(b.copy(y = y))
                }
            }
        } else {
            params.flags = params.flags or WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
            preKeyboardY?.let { setBounds(boundsState.value.copy(y = it)) }
            preKeyboardY = null
            applyLayout()
        }
        applyLayout()
    }

    fun requestClose() {
        view.post { host.onCloseRequested(kind) }
    }

    /** Re-fits the window after the screen rotates or changes size. */
    fun reclamp() {
        val s = host.screen()
        if (maximisedState.value) {
            setBounds(WindowMath.maximised(s, marginPx))
            return
        }
        val (w, h) = WindowMath.clampSize(normal.w, normal.h, s, minW, minH)
        normal = WindowMath.clampPosition(Bounds(normal.x, normal.y, w, h), s, minVisiblePx)
        if (minimisedState.value) {
            setBounds(WindowMath.clampPosition(Bounds(normal.x, normal.y, bubblePx, bubblePx), s, minVisiblePx))
        } else {
            setBounds(normal)
        }
    }

    private fun persist() {
        if (!minimisedState.value && !maximisedState.value) host.onGeometryChanged(kind, normal)
    }

    private fun setBounds(b: Bounds) {
        boundsState.value = b
        applyLayout()
    }

    private fun applyLayout() {
        val b = boundsState.value
        params.x = b.x
        params.y = b.y
        params.width = b.w
        params.height = b.h
        if (attached) {
            try {
                wm.updateViewLayout(view, params)
            } catch (e: Exception) {
                // The window went away during an update. Nothing to do.
            }
        }
    }

    private fun overlayType(): Int =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

    private companion object {
        const val FLAGS_IDLE = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
    }
}
