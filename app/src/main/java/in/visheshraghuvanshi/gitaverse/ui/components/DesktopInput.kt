package `in`.visheshraghuvanshi.gitaverse.ui.components

import androidx.compose.foundation.ScrollIndicatorState
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.nonInteractiveScrollbar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.isSecondaryPressed
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

/*
 * Mouse, trackpad and keyboard support for desktop windows (Googlebook, ChromeOS, a tablet with a keyboard case or a
 * phone on a connected display). Everything here is invisible on a touch-only phone.
 */

/** The hand cursor over something that can be clicked, as on the web and other desktop apps. */
fun Modifier.clickableCursor(): Modifier = pointerHoverIcon(PointerIcon.Hand)

/** One entry of a [ContextMenuArea]. */
data class ContextMenuAction(val label: String, val icon: ImageVector? = null, val onClick: () -> Unit)

/**
 * Gives [content] a context menu: right-click (or a two-finger trackpad click) opens it where the pointer is, and
 * Shift+F10 or the Menu key opens it from the keyboard while something inside has focus. The same actions are offered
 * to screen readers as custom actions, so nothing is only reachable with a mouse. [actions] is read when the menu
 * opens, so it always reflects the latest state (bookmarked or not, and so on).
 */
@Composable
fun ContextMenuArea(
    actions: () -> List<ContextMenuAction>,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    var menuAt by remember { mutableStateOf<Offset?>(null) }
    var items by remember { mutableStateOf(emptyList<ContextMenuAction>()) }
    // A keyboard-opened menu has no pointer position; it opens near the item's top-left corner instead.
    val keyboardAnchor = with(LocalDensity.current) { 24.dp.toPx() }
    fun open(at: Offset) {
        items = actions()
        if (items.isNotEmpty()) menuAt = at
    }
    Box(
        modifier
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        // Initial pass: the card underneath must not also treat a right-click as a normal click.
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        if (event.type == PointerEventType.Press && event.buttons.isSecondaryPressed) {
                            event.changes.forEach { it.consume() }
                            open(event.changes.first().position)
                        }
                    }
                }
            }
            .onKeyEvent { event ->
                val menuKey = event.key == Key.Menu || (event.key == Key.F10 && event.isShiftPressed)
                if (menuKey && event.type == KeyEventType.KeyUp) {
                    open(Offset(keyboardAnchor, keyboardAnchor))
                    true
                } else {
                    menuKey // swallow the matching KeyDown too
                }
            }
            .semantics {
                customActions = actions().map { action ->
                    CustomAccessibilityAction(action.label) { action.onClick(); true }
                }
            },
    ) {
        content()
        val at = menuAt
        if (at != null) {
            // A zero-size anchor at the pointer, so the menu opens right where the click was.
            Box(Modifier.offset { IntOffset(at.x.roundToInt(), at.y.roundToInt()) }.size(0.dp)) {
                DropdownMenu(
                    expanded = true,
                    onDismissRequest = { menuAt = null },
                    shape = MaterialTheme.shapes.medium,
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                ) {
                    items.forEach { action ->
                        DropdownMenuItem(
                            text = { Text(action.label) },
                            leadingIcon = action.icon?.let { icon -> { Icon(icon, null) } },
                            onClick = {
                                menuAt = null
                                action.onClick()
                            },
                            modifier = Modifier.clickableCursor(),
                        )
                    }
                }
            }
        }
    }
}

/**
 * A thin scrollbar that appears while the content is scrolled with a mouse wheel, trackpad or finger and fades out
 * afterwards (the Material 3 non-interactive scrollbar). On desktop this is how people see where they are in a page.
 */
@Composable
fun Modifier.scrollbar(state: ScrollIndicatorState?): Modifier =
    if (state == null) this else nonInteractiveScrollbar(state = state, orientation = Orientation.Vertical)
