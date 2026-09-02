package com.rocky.weaver.feature.workspace.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.rocky.weaver.core.designsystem.theme.LinearTheme
import com.rocky.weaver.feature.workspace.workspaceProgressVisibleSegment

@Composable
fun WorkspaceProgressBar(
    modifier: Modifier = Modifier,
    barHeight: Dp = 4.dp
) {
    val infiniteTransition = rememberInfiniteTransition(label = "workspace-progress")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "workspace-progress-phase"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(barHeight)
            .clip(RoundedCornerShape(999.dp))
            .background(LinearTheme.colors.PanelDark)
            .then(
                Modifier.drawWithContent {
                    drawContent()
                    val visibleSegment = workspaceProgressVisibleSegment(phase) ?: return@drawWithContent
                    val segmentStart = visibleSegment.startFraction * size.width
                    val segmentWidth =
                        (visibleSegment.endFraction - visibleSegment.startFraction) * size.width
                    if (segmentWidth <= 0f) return@drawWithContent

                    val cornerRadius = CornerRadius(size.height / 2f, size.height / 2f)
                    drawRoundRect(
                        color = LinearTheme.colors.AccentViolet.copy(alpha = 0.16f),
                        topLeft = Offset(segmentStart, 0f),
                        size = Size(segmentWidth, size.height),
                        cornerRadius = cornerRadius
                    )
                    drawRoundRect(
                        color = LinearTheme.colors.AccentViolet,
                        topLeft = Offset(segmentStart, 0f),
                        size = Size(segmentWidth, size.height),
                        cornerRadius = cornerRadius
                    )
                }
            )
    )
}
