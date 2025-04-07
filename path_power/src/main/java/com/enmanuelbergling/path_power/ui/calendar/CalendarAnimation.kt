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
import androidx.compose.runtime.remember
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
@Preview
@Composable
fun CalendarAnimation() {

    val anchors = DraggableAnchors {
        PageState.Top at TopAngle
        PageState.Bottom at BottomAngle
    }

    val density = LocalDensity.current
    val decayAnimationSpec = rememberSplineBasedDecay<Float>()

    val state = remember {
        AnchoredDraggableState(
            initialValue = PageState.Top,
            anchors = anchors,
            positionalThreshold = { distance: Float -> distance * .5f },
            velocityThreshold = { with(density) { 80.dp.toPx() } },
            decayAnimationSpec = decayAnimationSpec,
            snapAnimationSpec = spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessLow),
        )
    }

    Box(
        Modifier
            .fillMaxSize()
            .anchoredDraggable(state, orientation = Orientation.Vertical),
        contentAlignment = Alignment.Center
    ) {

        val color = remember { Color(Random.nextLong(0xFFFFFFFF)) }


        Box(
            modifier = Modifier
                .getPageModifier(
                    offset = TopAngle,
                    color = MaterialTheme.colorScheme.tertiary,
                )
        )

        Box(
            modifier = Modifier
                .getPageModifier(
                    offset = BottomAngle,
                    color = MaterialTheme.colorScheme.secondary,
                )
        )

        // Page
        Box(
            modifier = Modifier
                .getPageModifier(state.requireOffset())
        )
    }
}

val PageSize = DpSize(height = 150.dp, width = 210.dp)

@Composable
private fun Modifier.getPageModifier(
    offset: Float,
    color: Color = MaterialTheme.colorScheme.primary
) = graphicsLayer {
    // Mirroring offset
    rotationX = TopAngle - (offset - BottomAngle)
    transformOrigin = TransformOrigin(.5f, 0f)
    cameraDistance = 15f
}
    .size(PageSize)
    .background(color)

enum class PageState {
    Top, Bottom
}