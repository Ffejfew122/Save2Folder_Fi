package com.ZouhairZApps.Save2Folder.animations

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import com.ZouhairZApps.Save2Folder.ui.theme.*
import kotlinx.coroutines.delay


@Composable
fun useFolderAnimation(trigger: Boolean, onComplete: () -> Unit): FolderAnimationState {
    val wiggle = remember { Animatable(0f) }

    val backgroundColor by animateColorAsState(
        targetValue = if (trigger) NeutralDarkGray.copy(alpha = 0.15f) else NeutralDarkGray.copy(alpha = 0.15f),
        animationSpec = tween(1500),
        label = "bg_color"
    )

    val borderColor by animateColorAsState(
        targetValue = if (trigger) NeutralGray else NeutralGray,
        animationSpec = tween(1500),
        label = "border_color"
    )

    LaunchedEffect(trigger) {
        if (trigger) {
            wiggle.animateTo(-10f, tween(0))
            wiggle.animateTo(0f, tween(0))
            delay(0)
            onComplete()
        }
    }

    return FolderAnimationState(
        wiggleOffset = wiggle.value,
        backgroundColor = backgroundColor,
        borderColor = borderColor
    )
}

data class FolderAnimationState(
    val wiggleOffset: Float,
    val backgroundColor: Color,
    val borderColor: Color
)