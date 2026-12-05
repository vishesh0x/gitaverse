package `in`.visheshraghuvanshi.gitaverse.ui.navigation

import `in`.visheshraghuvanshi.gitaverse.ui.theme.corners

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import `in`.visheshraghuvanshi.gitaverse.R
import `in`.visheshraghuvanshi.gitaverse.ui.icons.GitaIcons
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavMetadataKey
import androidx.navigation3.runtime.contains
import androidx.navigation3.scene.Scene
import androidx.navigation3.scene.SceneStrategy
import androidx.navigation3.scene.SceneStrategyScope
import `in`.visheshraghuvanshi.gitaverse.core.adaptive.LocalScreenSize
import `in`.visheshraghuvanshi.gitaverse.core.adaptive.ScreenSize
import `in`.visheshraghuvanshi.gitaverse.ui.components.LocalBackButtonVisibility

/**
 * Tablet layout: the chapter list on the left, the open chapter beside it on the right.
 * Built from the Navigation 3 "List-Detail Scene" recipe, driven by the app's own [ScreenSize] breakpoints.
 *
 * Applies when the screen is wide, the last entry is a detail entry, and a list entry is somewhere below it.
 * Anything else (a phone, or a chapter opened from Home) falls back to one full-screen pane.
 */
data class ListDetailScene<T : Any>(
    override val key: Any,
    override val previousEntries: List<NavEntry<T>>,
    val listEntry: NavEntry<T>,
    val detailEntry: NavEntry<T>,
) : Scene<T> {

    override val entries: List<NavEntry<T>> = listOf(listEntry, detailEntry)

    @OptIn(ExperimentalMaterial3ExpressiveApi::class)
    override val content: @Composable (() -> Unit) = {
        val motion = MaterialTheme.motionScheme
        var dragging by remember { mutableStateOf(false) }
        // Each pane is about phone width, so screens inside use their compact layout (one column, no second rail).
        CompositionLocalProvider(LocalScreenSize provides ScreenSize.Compact) {
            BoxWithConstraints(Modifier.fillMaxSize()) {
                // Material list-detail: a list pane of 320 to 420dp by default; the detail pane takes the rest.
                // The reader can drag the divider to resize the list, or hide it to give the chapter the whole
                // window (desktop guideline UI_Config: resizable, collapsible panels). Both survive rotation.
                val defaultWidth = (maxWidth * 0.4f).coerceIn(320.dp, 420.dp)
                val maxListWidth = (maxWidth * 0.6f).coerceAtLeast(MinListWidth)
                var chosenWidth by rememberSaveable { mutableFloatStateOf(-1f) }
                var collapsed by rememberSaveable { mutableStateOf(false) }
                val listWidth = if (chosenWidth < 0f) defaultWidth else chosenWidth.dp.coerceIn(MinListWidth, maxListWidth)
                val shownWidth by animateDpAsState(
                    if (collapsed) 0.dp else listWidth,
                    // A drag follows the pointer exactly; only hiding and showing animate.
                    animationSpec = if (dragging) snap() else motion.defaultSpatialSpec(),
                    label = "listPaneWidth",
                )
                Row(Modifier.fillMaxSize()) {
                    if (shownWidth > 0.dp) {
                        Column(Modifier.width(shownWidth).fillMaxHeight().clipToBounds()) {
                            // Keeps its full width while it slides away, instead of squashing its content.
                            Column(Modifier.requiredWidth(listWidth).fillMaxHeight()) { listEntry.Content() }
                        }
                    }
                    PaneDivider(
                        collapsed = collapsed,
                        onToggle = { collapsed = !collapsed },
                        onDragStart = { dragging = true },
                        onDragStop = { dragging = false },
                        onDrag = { deltaDp ->
                            if (collapsed) {
                                // Dragging out from the hidden edge brings the list back at its smallest size.
                                if (deltaDp > 8f) { collapsed = false; chosenWidth = MinListWidth.value }
                            } else {
                                val next = listWidth.value + deltaDp
                                // Pulled well past the minimum: hide the list, like any desktop sidebar.
                                if (next < MinListWidth.value - 96f) collapsed = true
                                else chosenWidth = next.coerceIn(MinListWidth.value, maxListWidth.value)
                            }
                        },
                    )
                    // The detail screen hides its back arrow: the list is already on screen (or one click away).
                    CompositionLocalProvider(LocalBackButtonVisibility provides false) {
                        Column(Modifier.weight(1f).fillMaxHeight()) {
                            AnimatedContent(
                                targetState = detailEntry,
                                contentKey = { entry -> entry.contentKey },
                                transitionSpec = {
                                    fadeIn(motion.defaultEffectsSpec()) togetherWith fadeOut(motion.fastEffectsSpec())
                                },
                                label = "detailPane",
                            ) { entry ->
                                entry.Content()
                            }
                        }
                    }
                }
            }
        }
    }

    object ListKey : NavMetadataKey<Boolean>
    object DetailKey : NavMetadataKey<Boolean>
}

private val MinListWidth = 280.dp

/**
 * The line between the two panes. Drag it (mouse, trackpad or touch) to resize the list; click the button on it, or
 * press Enter or Space while it has keyboard focus, to hide or show the list. The pointer becomes a resize arrow
 * over it, as on any desktop.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PaneDivider(
    collapsed: Boolean,
    onToggle: () -> Unit,
    onDragStart: () -> Unit,
    onDragStop: () -> Unit,
    onDrag: (Float) -> Unit,
) {
    val density = LocalDensity.current
    val scheme = MaterialTheme.colorScheme
    val dragState = rememberDraggableState { px -> onDrag(with(density) { px.toDp().value }) }
    Box(
        Modifier
            .width(16.dp)
            .fillMaxHeight()
            .pointerHoverIcon(PointerIcon(android.view.PointerIcon.TYPE_HORIZONTAL_DOUBLE_ARROW))
            .draggable(
                dragState,
                Orientation.Horizontal,
                onDragStarted = { onDragStart() },
                onDragStopped = { onDragStop() },
            ),
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.width(1.dp).fillMaxHeight().background(scheme.outlineVariant))
        val label = stringResource(if (collapsed) R.string.pane_show_list else R.string.pane_hide_list)
        TooltipBox(
            positionProvider = TooltipDefaults.rememberTooltipPositionProvider(TooltipAnchorPosition.End),
            tooltip = { PlainTooltip { Text(label) } },
            state = rememberTooltipState(),
        ) {
            Surface(
                onClick = onToggle,
                shape = corners(8.dp),
                color = scheme.surfaceContainerHigh,
                contentColor = scheme.onSurfaceVariant,
                border = BorderStroke(1.dp, scheme.outlineVariant),
                modifier = Modifier
                    .size(width = 16.dp, height = 48.dp)
                    .pointerHoverIcon(PointerIcon.Hand)
                    .semantics { contentDescription = label; role = Role.Button },
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        GitaIcons.ChevronRight, null,
                        Modifier.size(16.dp).graphicsLayer { rotationZ = if (collapsed) 0f else 180f },
                    )
                }
            }
        }
    }
}

class ListDetailSceneStrategy<T : Any>(private val wide: Boolean) : SceneStrategy<T> {

    override fun SceneStrategyScope<T>.calculateScene(entries: List<NavEntry<T>>): Scene<T>? {
        if (!wide) return null

        val detailEntry = entries.lastOrNull()?.takeIf { it.metadata.contains(ListDetailScene.DetailKey) } ?: return null
        val listEntry = entries.findLast { it.metadata.contains(ListDetailScene.ListKey) } ?: return null

        // The list's key identifies the scene, so picking another chapter swaps only the detail pane
        // instead of animating the whole screen.
        return ListDetailScene(
            key = listEntry.contentKey,
            previousEntries = entries.dropLast(1),
            listEntry = listEntry,
            detailEntry = detailEntry,
        )
    }
}
