package com.enmanuelbergling.path_power.ui.calendar

import android.util.Log
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.rememberSplineBasedDecay
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.AnchoredDraggableState
import androidx.compose.foundation.gestures.DraggableAnchors
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.anchoredDraggable
import androidx.compose.foundation.gestures.snapTo
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import kotlin.math.absoluteValue
import kotlin.random.Random

const val TopAngle = 15f
const val BottomAngle = 165f
const val DifferenceAngle = (BottomAngle - TopAngle)


@OptIn(ExperimentalFoundationApi::class)
val PageAnchors = DraggableAnchors {
    PageState.Top at TopAngle
    PageState.Bottom at BottomAngle
}

enum class DragStateDirection {
    Top, Idle, Bottom
}

@OptIn(ExperimentalFoundationApi::class)
val DragAnchors = DraggableAnchors {
    DragStateDirection.Top at -DifferenceAngle
    DragStateDirection.Idle at 0f
    DragStateDirection.Bottom at DifferenceAngle
}

val PagesCount = 10

@OptIn(ExperimentalFoundationApi::class)
@Preview
@Composable
fun CalendarAnimation(modifier: Modifier = Modifier) {

    var page by remember { mutableIntStateOf(1) }
    val dragState = rememberDragState(Unit)
    val topPageOffset by remember {
        derivedStateOf {
            val offset = dragState.requireOffset()
            if (offset <= 0f) TopAngle
            else {
                val fraction = offset / DifferenceAngle
                lerp(TopAngle, BottomAngle, fraction)
            }
        }
    }
    val bottomPageOffset by remember {
        derivedStateOf {
            val offset = dragState.requireOffset()
            if (offset >= 0f) BottomAngle
            else {
                val fraction = offset.absoluteValue / DifferenceAngle
                lerp(BottomAngle, TopAngle, fraction)
            }
        }
    }
    var currentColor by remember { mutableStateOf(Color(Random.nextLong(0xFFFFFFFF))) }
    val prevColor = remember(page) { Color(Random.nextLong(0xFFFFFFFF)) }
    val nextColor = remember(page) { Color(Random.nextLong(0xFFFFFFFF)) }

    LaunchedEffect(dragState.settledValue) {

        //Once the state change, the page will follow, since it is the key the state is reset
        when (dragState.settledValue) {
            DragStateDirection.Bottom -> {
                if (page > 0) {
                    currentColor = prevColor
                    page--
                }
            }

            DragStateDirection.Top -> {
                if (page < PagesCount) {
                    currentColor = nextColor
                    page++
                }
            }

            DragStateDirection.Idle -> Unit
        }

        Log.d("PATH_POWER_TAG", "CalendarAnimation: page $page")
        if (page < PagesCount && page >= 0) dragState.snapTo(DragStateDirection.Idle)
    }

    Box(
        modifier
            .fillMaxSize()
            .anchoredDraggable(dragState, orientation = Orientation.Vertical),
        contentAlignment = Alignment.Center
    ) {


        Box(
            modifier = Modifier
                .getPageModifier(
                    offset = TopAngle,
                    color = remember { Color(Random.nextLong(0xFFFFFFFF)) },
                )
        )

        Box(
            modifier = Modifier
                .getPageModifier(
                    offset = BottomAngle,
                    color = remember { Color(Random.nextLong(0xFFFFFFFF)) },
                )
        )

        //Current Page
        val pages = remember(page) {
            movableContentOf {
                Box(
                    modifier = Modifier.getPageModifier(topPageOffset, currentColor)
                )

                Box(
                    modifier = Modifier.getPageModifier(bottomPageOffset, currentColor)
                )
            }
        }

        pages()
    }
}

typealias Page = Int

val Page.color: Color
    @Composable
    get() = when (this) {
        0 -> MaterialTheme.colorScheme.secondary
        1 -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.tertiary
    }

@Composable
@OptIn(ExperimentalFoundationApi::class)
private fun rememberPageDragState(
    initialValue: PageState,
    key: Any = Unit,
): AnchoredDraggableState<PageState> = run {
    val density = LocalDensity.current
    val decayAnimationSpec = rememberSplineBasedDecay<Float>()

    remember(key) {
        AnchoredDraggableState(
            initialValue = initialValue,
            anchors = PageAnchors,
            positionalThreshold = { distance: Float -> distance * .5f },
            velocityThreshold = { with(density) { 80.dp.toPx() } },
            decayAnimationSpec = decayAnimationSpec,
            snapAnimationSpec = spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessLow),
        )
    }
}

/**
 * @param key reset the state when it changes
 * */
@Composable
@OptIn(ExperimentalFoundationApi::class)
private fun rememberDragState(
    key: Any = Unit,
): AnchoredDraggableState<DragStateDirection> = run {
    val density = LocalDensity.current
    val decayAnimationSpec = rememberSplineBasedDecay<Float>()

    remember(key) {
        AnchoredDraggableState(
            initialValue = DragStateDirection.Idle,
            anchors = DragAnchors,
            positionalThreshold = { distance: Float -> distance * .5f },
            velocityThreshold = { with(density) { 80.dp.toPx() } },
            decayAnimationSpec = decayAnimationSpec,
            snapAnimationSpec = spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessLow),
        )
    }
}

val PageSize = DpSize(height = 150.dp, width = 210.dp)

@Composable
private fun Modifier.getPageModifier(
    offset: Float,
    color: Color = MaterialTheme.colorScheme.primary,
    mirror: Boolean = true
) = graphicsLayer {
    // Mirroring offset
    rotationX = if (mirror) getRotation(offset) else offset
    transformOrigin = TransformOrigin(.5f, 0f)
    cameraDistance = 15f
}
    .size(PageSize)
    .background(color)

private fun getRotation(offset: Float): Float = TopAngle - (offset - BottomAngle)

enum class PageState {
    Top, Bottom
}