package com.enmanuelbergling.path_power.ui.calendar

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.rememberSplineBasedDecay
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.AnchoredDraggableState
import androidx.compose.foundation.gestures.DraggableAnchors
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.anchoredDraggable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import kotlin.random.Random

const val TopAngle = 15f
const val BottomAngle = 165f


@OptIn(ExperimentalFoundationApi::class)
val Anchors = DraggableAnchors {
    PageState.Top at TopAngle
    PageState.Bottom at BottomAngle
}

@OptIn(ExperimentalFoundationApi::class)
@Preview
@Composable
fun CalendarAnimation() {

    var page by remember { mutableIntStateOf(1) }
    val topState = rememberDragState(PageState.Top, page)
    val bottomState = rememberDragState(PageState.Bottom, page)

    LaunchedEffect(topState.settledValue, bottomState.settledValue) {

        //Once the state change, the page will follow, since it is the key the state is reset
        when {
            topState.settledValue == PageState.Bottom -> page--
            bottomState.settledValue == PageState.Top -> page++
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .anchoredDraggable(topState, orientation = Orientation.Vertical)
//            .anchoredDraggable(bottomState, orientation = Orientation.Vertical)
        ,
        contentAlignment = Alignment.Center
    ) {

        val color = remember { Color(Random.nextLong(0xFFFFFFFF)) }


        Box(
            modifier = Modifier
                .getPageModifier(
                    offset = TopAngle,
                    color =(page-1).color,
                )
        )

        Box(
            modifier = Modifier
                .getPageModifier(
                    offset = BottomAngle,
                    color =(page+1).color,
                )
        )

        //Current Page
        Box(
            modifier = Modifier
                .getPageModifier(topState.requireOffset(), page.color)
        )
        Box(
            modifier = Modifier
                .getPageModifier(bottomState.requireOffset(), page.color)
        )
    }
}

typealias Page = Int
val Page.color: Color @Composable
get() = when(this){
    0-> MaterialTheme.colorScheme.secondary
    1-> MaterialTheme.colorScheme.primary
    else-> MaterialTheme.colorScheme.tertiary
}

@Composable
@OptIn(ExperimentalFoundationApi::class)
private fun rememberDragState(
    initialValue: PageState,
    key: Any = Unit,
): AnchoredDraggableState<PageState> = run {
    val density = LocalDensity.current
    val decayAnimationSpec = rememberSplineBasedDecay<Float>()

    remember(key) {
        AnchoredDraggableState(
            initialValue = initialValue,
            anchors = Anchors,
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