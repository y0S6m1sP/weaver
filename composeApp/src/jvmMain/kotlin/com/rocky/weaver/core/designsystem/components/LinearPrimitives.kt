package com.rocky.weaver.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.rocky.weaver.core.designsystem.theme.LinearTheme

@Composable
fun LinearText(
    text: String,
    style: TextStyle = LinearTheme.typography.body,
    color: Color = LinearTheme.colors.TextPrimary,
    modifier: Modifier = Modifier,
    maxLines: Int = Int.MAX_VALUE
) {
    BasicText(
        text = text,
        style = style.copy(color = color),
        modifier = modifier,
        maxLines = maxLines
    )
}

@Composable
fun LinearSurface(
    modifier: Modifier = Modifier,
    color: Color = LinearTheme.colors.Surface,
    shape: Shape = RoundedCornerShape(8.dp),
    border: Color = LinearTheme.colors.BorderStandard,
    elevation: Dp = 0.dp,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .then(
                if (elevation > 0.dp) Modifier.shadow(
                    elevation,
                    shape,
                    ambientColor = Color.Black,
                    spotColor = Color.Black
                ) else Modifier
            )
            .clip(shape)
            .background(color)
            .border(1.dp, border, shape)
    ) {
        content()
    }
}

private data class HoverPressState(
    val source: MutableInteractionSource,
    val isHovered: Boolean,
    val isPressed: Boolean
)

@Composable
private fun rememberHoverPressState(): HoverPressState {
    val source = remember { MutableInteractionSource() }
    val isHovered by source.collectIsHoveredAsState()
    val isPressed by source.collectIsPressedAsState()
    return HoverPressState(source, isHovered, isPressed)
}

@Composable
fun LinearButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
    backgroundColor: Color = LinearTheme.colors.ButtonBgGhost,
    borderColor: Color = LinearTheme.colors.BorderStandard,
    hoverBackgroundColor: Color = LinearTheme.colors.ButtonBgSubtle,
    shape: Shape = RoundedCornerShape(6.dp),
    content: @Composable RowScope.() -> Unit
) {
    val (interactionSource, isHovered, isPressed) = rememberHoverPressState()

    val bg = if (isPressed) backgroundColor.copy(alpha = backgroundColor.alpha * 1.5f)
    else if (isHovered) hoverBackgroundColor
    else backgroundColor

    Row(
        modifier = modifier
            .clip(shape)
            .background(bg)
            .border(1.dp, borderColor, shape)
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(contentPadding),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        content()
    }
}

@Composable
fun PrimaryLinearButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
    content: @Composable RowScope.() -> Unit
) {
    LinearButton(
        onClick = onClick,
        modifier = modifier,
        contentPadding = contentPadding,
        backgroundColor = LinearTheme.colors.BrandIndigo,
        hoverBackgroundColor = LinearTheme.colors.AccentHover,
        borderColor = Color.Transparent,
        content = content
    )
}

@Composable
fun LinearBadge(
    text: String,
    modifier: Modifier = Modifier,
    backgroundColor: Color = Color.Transparent,
    textColor: Color = LinearTheme.colors.TextSecondary,
    borderColor: Color = LinearTheme.colors.SurfaceSecondary,
    shape: Shape = RoundedCornerShape(9999.dp)
) {
    Box(
        modifier = modifier
            .clip(shape)
            .background(backgroundColor)
            .border(1.dp, borderColor, shape)
            .padding(horizontal = 10.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        LinearText(
            text = text,
            style = LinearTheme.typography.label,
            color = textColor
        )
    }
}

@Composable
fun LinearTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    minHeight: Dp = 32.dp,
    shape: Shape = RoundedCornerShape(6.dp),
    textStyle: TextStyle = LinearTheme.typography.body,
    contentPaddingHorizontal: Dp = 12.dp
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()

    val borderColor =
        if (isHovered) LinearTheme.colors.BorderStandard.copy(alpha = 0.2f) else LinearTheme.colors.BorderStandard

    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .defaultMinSize(minHeight = minHeight)
            .clip(shape)
            .background(LinearTheme.colors.ButtonBgGhost)
            .border(1.dp, borderColor, shape),
        textStyle = textStyle.copy(color = LinearTheme.colors.TextPrimary),
        cursorBrush = SolidColor(LinearTheme.colors.BrandIndigo),
        interactionSource = interactionSource,
        singleLine = true,
        decorationBox = { innerTextField ->
            Row(
                Modifier.padding(horizontal = contentPaddingHorizontal),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.weight(1f)) {
                    if (value.isEmpty()) {
                        LinearText(
                            text = placeholder,
                            color = LinearTheme.colors.TextTertiary,
                            style = textStyle
                        )
                    }
                    innerTextField()
                }
            }
        }
    )
}
