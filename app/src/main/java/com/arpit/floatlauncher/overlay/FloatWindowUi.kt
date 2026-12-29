package com.arpit.floatlauncher.overlay

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arpit.floatlauncher.core.Bounds
import com.arpit.floatlauncher.core.ToolKind
import com.arpit.floatlauncher.data.Prefs
import com.arpit.floatlauncher.overlay.tools.BrowserTool
import com.arpit.floatlauncher.overlay.tools.CalculatorTool
import com.arpit.floatlauncher.overlay.tools.NotesTool
import com.arpit.floatlauncher.overlay.tools.TimerTool
import kotlin.math.abs
import kotlin.math.roundToInt

private const val DRAG_SLOP_PX = 10f

/** Drag the window by this modifier's node. The node must sit at the window's top-left. */
internal fun Modifier.dragMove(w: FloatWindow, onTap: () -> Unit = {}): Modifier =
    pointerInput(w) {
        awaitPointerEventScope {
            while (true) {
                val down = awaitFirstDown()
                val startPos = down.position
                val pointerId = down.id
                var moved = false
                while (true) {
                    val event = awaitPointerEvent()
                    val change = event.changes.firstOrNull { it.id == pointerId } ?: break
                    if (!change.pressed) break
                    val dx = change.position.x - startPos.x
                    val dy = change.position.y - startPos.y
                    if (!moved && (abs(dx) + abs(dy)) > DRAG_SLOP_PX) moved = true
                    if (moved) {
                        // The node is at the window origin, so the local offset plus the
                        // current origin gives the finger position on screen.
                        val cur = w.boundsState.value
                        w.moveTo(
                            (cur.x + dx).roundToInt(),
                            (cur.y + dy).roundToInt(),
                        )
                    }
                }
                if (moved) w.gestureEnded(snap = true) else onTap()
            }
        }
    }

/** Resize from the bottom-right corner of the whole window. */
internal fun Modifier.resizeCorner(w: FloatWindow, cornerPx: Float): Modifier =
    pointerInput(w, cornerPx) {
        val boxW = size.width.toFloat()
        val boxH = size.height.toFloat()
        awaitPointerEventScope {
            while (true) {
                val down = awaitFirstDown()
                val inCorner = down.position.x >= boxW - cornerPx &&
                    down.position.y >= boxH - cornerPx
                if (!inCorner) continue
                val start: Bounds = w.boundsState.value
                val startPos = down.position
                val pointerId = down.id
                while (true) {
                    val event = awaitPointerEvent()
                    val change = event.changes.firstOrNull { it.id == pointerId } ?: break
                    if (!change.pressed) break
                    // The root node is at the window origin, which does not move while resizing.
                    val dx = (change.position.x - startPos.x).roundToInt()
                    val dy = (change.position.y - startPos.y).roundToInt()
                    w.resizeTo(start, dx, dy)
                }
                w.gestureEnded(snap = false)
            }
        }
    }

/** Raise the window after a touch ends. Runs on the initial pass and changes nothing in the gesture. */
internal fun Modifier.raiseOnRelease(w: FloatWindow): Modifier =
    pointerInput(w) {
        awaitPointerEventScope {
            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                if (event.type == PointerEventType.Release) w.bringToFront()
            }
        }
    }

/** Pressing a text area gives the window focus, so the keyboard can open. */
internal fun Modifier.focusOnTouch(w: FloatWindow): Modifier =
    pointerInput(w) {
        awaitPointerEventScope {
            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                if (event.type == PointerEventType.Press) w.textFocus(true)
            }
        }
    }

@Composable
fun FloatWindowUi(w: FloatWindow) {
    val minimised = w.minimisedState.value
    val density = LocalDensity.current
    val cornerPx = with(density) { 32.dp.toPx() }
    val ctx = LocalContext.current
    val haptics = w.settings.haptics

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .raiseOnRelease(w)
            .resizeCorner(w, cornerPx),
        shape = RoundedCornerShape(if (minimised) 28.dp else 14.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 6.dp,
    ) {
        if (minimised) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .dragMove(w) {
                        Alerts.tap(ctx, haptics)
                        w.toggleMinimised()
                    },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = w.kind.label.take(1),
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                )
            }
        } else {
            Box(modifier = Modifier.fillMaxSize()) {
                Column(modifier = Modifier.fillMaxSize()) {
                    TitleBar(w)
                    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        ToolContent(w)
                    }
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(4.dp)
                        .size(10.dp)
                        .background(MaterialTheme.colorScheme.onSurfaceVariant, RoundedCornerShape(2.dp)),
                )
            }
        }
    }
}

@Composable
private fun TitleBar(w: FloatWindow) {
    val ctx = LocalContext.current
    val haptics = w.settings.haptics
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(36.dp)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .dragMove(w)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = w.kind.label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        TitleButton("–") {
            Alerts.tap(ctx, haptics)
            w.toggleMinimised()
        }
        TitleButton("□") {
            Alerts.tap(ctx, haptics)
            w.toggleMaximised()
        }
        TitleButton("×") {
            Alerts.tap(ctx, haptics)
            w.requestClose()
        }
    }
}

@Composable
private fun TitleButton(symbol: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(30.dp)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = symbol,
            color = MaterialTheme.colorScheme.onSurface,
            fontSize = 16.sp,
        )
    }
}

@Composable
private fun ToolContent(w: FloatWindow) {
    val ctx = LocalContext.current
    when (w.kind) {
        ToolKind.CALCULATOR -> CalculatorTool()
        ToolKind.NOTES -> NotesTool(w, Prefs(ctx))
        ToolKind.BROWSER -> BrowserTool(w)
        ToolKind.TIMER -> TimerTool(w.settings.haptics)
    }
}

/** Clears typing focus and makes the window non-focusable again. */
@Composable
internal fun rememberDoneAction(w: FloatWindow): () -> Unit {
    val focus = LocalFocusManager.current
    return {
        focus.clearFocus()
        w.textFocus(false)
    }
}
