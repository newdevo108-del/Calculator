package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CalcTheme
import com.example.ui.theme.SpaceGroteskFontFamily

enum class KeyStyle {
    NUMBER,
    UTILITY,
    OPERATOR,
    SCIENTIFIC,
    CLEAR,
    EQUALS,
}

@Composable
fun CalcKeyButton(
    label: String,
    style: KeyStyle,
    hapticEnabled: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    contentDescriptionText: String? = null,
    fontSize: TextUnit = 26.sp,
    cornerRadius: Dp = 24.dp,
    fontWeight: FontWeight = FontWeight.Medium,
    isHeavyHaptic: Boolean = false,
) {
    val keys = CalcTheme.keys
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.93f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessHigh,
        ),
        label = "key_scale",
    )

    val shape = RoundedCornerShape(cornerRadius)

    val bgColor = when (style) {
        KeyStyle.NUMBER -> keys.numberBg
        KeyStyle.UTILITY -> keys.utilityBg
        KeyStyle.OPERATOR -> keys.operatorBg
        KeyStyle.SCIENTIFIC -> keys.sciBg
        KeyStyle.CLEAR -> keys.clearBg
        KeyStyle.EQUALS -> keys.equalsGradientStart
    }
    val contentColor = when (style) {
        KeyStyle.NUMBER -> keys.numberContent
        KeyStyle.UTILITY -> keys.utilityContent
        KeyStyle.OPERATOR -> keys.operatorContent
        KeyStyle.SCIENTIFIC -> keys.sciContent
        KeyStyle.CLEAR -> keys.clearContent
        KeyStyle.EQUALS -> keys.equalsContent
    }
    val showBorder = style == KeyStyle.NUMBER || style == KeyStyle.SCIENTIFIC

    val backgroundModifier = if (style == KeyStyle.EQUALS) {
        Modifier.background(
            brush = Brush.linearGradient(
                colors = listOf(keys.equalsGradientStart, keys.equalsGradientEnd),
            ),
            shape = shape,
        )
    } else {
        Modifier.background(color = bgColor, shape = shape)
    }

    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .scale(scale)
            .clip(shape)
            .then(backgroundModifier)
            .then(
                if (showBorder) {
                    Modifier.border(width = 1.dp, color = keys.keyBorder.copy(alpha = 0.7f), shape = shape)
                } else {
                    Modifier
                },
            )
            .testTag(testTag)
            .semantics {
                if (contentDescriptionText != null) {
                    contentDescription = contentDescriptionText
                }
            }
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = contentColor.copy(alpha = 0.22f)),
                role = Role.Button,
                onClick = {
                    if (hapticEnabled) {
                        haptic.performHapticFeedback(
                            if (isHeavyHaptic) HapticFeedbackType.LongPress
                            else HapticFeedbackType.TextHandleMove,
                        )
                    }
                    onClick()
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescriptionText ?: label,
                tint = contentColor,
                modifier = Modifier.size(if (style == KeyStyle.SCIENTIFIC) 18.dp else 24.dp),
            )
        } else {
            Text(
                text = label,
                color = contentColor,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = SpaceGroteskFontFamily,
                    fontSize = fontSize,
                    fontWeight = fontWeight,
                    fontFeatureSettings = "tnum",
                ),
                maxLines = 1,
            )
        }
    }
}
