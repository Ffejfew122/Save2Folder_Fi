package com.ZouhairZApps.Save2Folder.composables.animations

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import kotlinx.coroutines.delay

/**
 * Data class to hold animation values for dialogs
 */
data class DialogAnimationState(
    val scale: Float,
    val alpha: Float
)

/**
 * Data class to hold animation values for content
 */
data class ContentAnimationState(
    val scale: Float,
    val alpha: Float
)

/**
 * Hook to provide dialog entrance animation
 */
@Composable
fun rememberDialogAnimation(
    autoStart: Boolean = true
): DialogAnimationState {
    var dialogVisible by remember { mutableStateOf(false) }

    val dialogScale by animateFloatAsState(
        targetValue = if (dialogVisible) 1f else 0.8f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "dialogScale"
    )

    val dialogAlpha by animateFloatAsState(
        targetValue = if (dialogVisible) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "dialogAlpha"
    )

    if (autoStart) {
        LaunchedEffect(Unit) {
            dialogVisible = true
        }
    }

    return DialogAnimationState(
        scale = dialogScale,
        alpha = dialogAlpha
    )
}

/**
 * Hook to provide content animation with optional delay
 */
@Composable
fun rememberContentAnimation(
    trigger: Boolean = true,
    delayMillis: Long = 100L
): ContentAnimationState {
    var contentVisible by remember { mutableStateOf(false) }

    val contentScale by animateFloatAsState(
        targetValue = if (contentVisible) 1f else 0.9f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "contentScale"
    )

    val contentAlpha by animateFloatAsState(
        targetValue = if (contentVisible) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "contentAlpha"
    )

    LaunchedEffect(trigger) {
        if (trigger) {
            contentVisible = false
            delay(delayMillis)
            contentVisible = true
        } else {
            contentVisible = false
        }
    }

    return ContentAnimationState(
        scale = contentScale,
        alpha = contentAlpha
    )
}

/**
 * Hook for staggered list item animation
 */
@Composable
fun rememberStaggeredItemAnimation(
    index: Int,
    staggerDelayMillis: Long = 50L
): ContentAnimationState {
    var itemVisible by remember { mutableStateOf(false) }

    val itemScale by animateFloatAsState(
        targetValue = if (itemVisible) 1f else 0.8f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "itemScale"
    )

    val itemAlpha by animateFloatAsState(
        targetValue = if (itemVisible) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "itemAlpha"
    )

    LaunchedEffect(Unit) {
        delay(index * staggerDelayMillis)
        itemVisible = true
    }

    return ContentAnimationState(
        scale = itemScale,
        alpha = itemAlpha
    )
}

/**
 * Modifier extension to apply dialog animation
 */
fun Modifier.dialogAnimation(animationState: DialogAnimationState): Modifier {
    return this
        .scale(animationState.scale)
        .alpha(animationState.alpha)
}

/**
 * Modifier extension to apply content animation
 */
fun Modifier.contentAnimation(animationState: ContentAnimationState): Modifier {
    return this
        .scale(animationState.scale)
        .alpha(animationState.alpha)
}