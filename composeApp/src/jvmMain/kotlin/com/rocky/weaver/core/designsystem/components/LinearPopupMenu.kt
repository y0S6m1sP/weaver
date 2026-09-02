package com.rocky.weaver.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.rocky.weaver.core.designsystem.theme.LinearTheme

@Composable
fun LinearPopupMenu(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    offset: DpOffset = DpOffset.Zero,
    content: @Composable ColumnScope.() -> Unit
) {
    val menuShape = RoundedCornerShape(8.dp)
    val density = LocalDensity.current
    val intOffset = with(density) {
        IntOffset(offset.x.roundToPx(), offset.y.roundToPx())
    }

    Popup(
        alignment = Alignment.BottomEnd,
        offset = intOffset,
        onDismissRequest = onDismiss,
        properties = PopupProperties(focusable = true)
    ) {
        Box(
            modifier = modifier
                .shadow(
                    elevation = 8.dp,
                    shape = menuShape,
                    ambientColor = Color.Black.copy(alpha = 0.4f),
                    spotColor = Color.Black.copy(alpha = 0.4f)
                )
                .width(IntrinsicSize.Max)
                .widthIn(min = 160.dp)
                .clip(menuShape)
                .background(LinearTheme.colors.Surface)
                .border(1.dp, LinearTheme.colors.BorderStandard, menuShape)
        ) {
            Column(
                modifier = Modifier.padding(vertical = 4.dp),
                content = content
            )
        }
    }
}

@Composable
fun LinearPopupMenuItem(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    danger: Boolean = false,
    enabled: Boolean = true
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()

    val textColor = when {
        !enabled -> LinearTheme.colors.TextQuaternary
        danger -> Color(0xFFEF5350)
        isHovered -> LinearTheme.colors.TextPrimary
        else -> LinearTheme.colors.TextSecondary
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(
                if (isHovered && enabled) LinearTheme.colors.SurfaceSecondary
                else Color.Transparent
            )
            .hoverable(interactionSource = interactionSource, enabled = enabled)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick
            )
            .padding(horizontal = 8.dp, vertical = 8.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        LinearText(
            text = text,
            style = LinearTheme.typography.bodyMedium,
            color = textColor
        )
    }
}

@Composable
fun LinearPopupMenuSeparator() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .height(1.dp)
            .background(LinearTheme.colors.BorderSubtle)
    )
}
