package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.calculator.AngleMode
import com.example.calculator.ErrorType
import com.example.data.UserSettings
import com.example.ui.components.CalcKeyButton
import com.example.ui.components.KeyStyle
import com.example.ui.theme.CalcTheme
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.viewmodel.CalculatorUiState

@Composable
fun CalculatorScreen(
    state: CalculatorUiState,
    settings: UserSettings,
    showHistoryButton: Boolean,
    onDigit: (String) -> Unit,
    onDecimal: () -> Unit,
    onOperator: (Char) -> Unit,
    onPercent: () -> Unit,
    onConstant: (String) -> Unit,
    onFunction: (String) -> Unit,
    onLeftParen: () -> Unit,
    onRightParen: () -> Unit,
    onToggleSign: () -> Unit,
    onBackspace: () -> Unit,
    onClear: () -> Unit,
    onEquals: () -> Unit,
    onToggleAngleMode: () -> Unit,
    onToggleScientific: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenSettings: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val keys = CalcTheme.keys
    val copiedMessage = stringResource(R.string.msg_copied)
    val exprScrollState = rememberScrollState()

    // Automatically scroll to the end of long expressions as the user types
    LaunchedEffect(state.expression) {
        exprScrollState.animateScrollTo(exprScrollState.maxValue)
    }

    val displayFontSize = when {
        state.expression.length <= 9 -> 54.sp
        state.expression.length <= 14 -> 42.sp
        state.expression.length <= 20 -> 34.sp
        else -> 28.sp
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        // ---- Top Minimal Action Bar ----
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Surface(
                    onClick = onToggleAngleMode,
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("angle_mode_toggle"),
                ) {
                    Text(
                        text = if (settings.angleMode == AngleMode.DEG) {
                            stringResource(R.string.label_deg)
                        } else {
                            stringResource(R.string.label_rad)
                        },
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    )
                }

                if (state.expression.isNotEmpty()) {
                    IconButton(
                        onClick = {
                            val textToCopy = state.previewResult.ifEmpty { state.expression }
                            copyToClipboard(context, textToCopy)
                            onShowMessage(copiedMessage)
                        },
                        modifier = Modifier.testTag("copy_result_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ContentCopy,
                            contentDescription = stringResource(R.string.cd_copy_result),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                if (showHistoryButton) {
                    IconButton(
                        onClick = onOpenHistory,
                        modifier = Modifier.testTag("open_history_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.History,
                            contentDescription = stringResource(R.string.cd_history),
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.testTag("open_settings_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Settings,
                        contentDescription = stringResource(R.string.cd_settings),
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
        }

        // ---- Display Area ----
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.30f)
                .clip(RoundedCornerShape(24.dp))
                .background(keys.displayCard)
                .border(1.dp, keys.subtleDivider, RoundedCornerShape(24.dp))
                .padding(horizontal = 20.dp, vertical = 16.dp)
                .clickable(
                    enabled = state.expression.isNotEmpty(),
                    onClick = {
                        val value = state.previewResult.ifEmpty { state.expression }
                        copyToClipboard(context, value)
                        onShowMessage(copiedMessage)
                    },
                ),
            contentAlignment = Alignment.BottomEnd,
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.Bottom,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(exprScrollState),
                    horizontalArrangement = Arrangement.End,
                ) {
                    Text(
                        text = state.expression.ifEmpty { "0" },
                        color = if (state.expression.isEmpty()) {
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = displayFontSize,
                            lineHeight = displayFontSize * 1.12f,
                        ),
                        textAlign = TextAlign.End,
                        maxLines = 1,
                        modifier = Modifier.testTag("calculator_expression_text"),
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                val statusText = when (state.errorType) {
                    ErrorType.DIVISION_BY_ZERO -> stringResource(R.string.err_division_by_zero)
                    ErrorType.MATH_DOMAIN -> stringResource(R.string.err_math_domain)
                    ErrorType.INVALID_EXPRESSION -> stringResource(R.string.err_invalid_expression)
                    null -> state.previewResult
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(34.dp),
                    contentAlignment = Alignment.CenterEnd,
                ) {
                    Text(
                        text = if (state.errorType == null && statusText.isNotEmpty()) "= $statusText" else statusText,
                        color = if (state.errorType != null) {
                            MaterialTheme.colorScheme.error
                        } else {
                            keys.previewText
                        },
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontSize = if (state.errorType != null) 16.sp else 24.sp,
                            fontWeight = FontWeight.Medium,
                            fontFeatureSettings = "tnum",
                        ),
                        maxLines = 1,
                        modifier = Modifier.testTag("calculator_preview_text"),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // ---- Scientific Quick Strip & Expandable Panel ----
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMediumLow,
                    ),
                ),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    onClick = onToggleScientific,
                    shape = RoundedCornerShape(16.dp),
                    color = if (settings.scientificExpanded) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        keys.sciBg
                    },
                    modifier = Modifier
                        .weight(1.25f)
                        .height(48.dp)
                        .border(
                            width = 1.dp,
                            color = if (settings.scientificExpanded) {
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                            } else {
                                keys.keyBorder.copy(alpha = 0.6f)
                            },
                            shape = RoundedCornerShape(16.dp),
                        )
                        .testTag("toggle_scientific_button"),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 8.dp),
                    ) {
                        Text(
                            text = if (settings.scientificExpanded) "Sci" else "Sci",
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 14.sp),
                            color = if (settings.scientificExpanded) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                keys.sciContent
                            },
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Icon(
                            imageVector = if (settings.scientificExpanded) {
                                Icons.Rounded.KeyboardArrowUp
                            } else {
                                Icons.Rounded.KeyboardArrowDown
                            },
                            contentDescription = stringResource(R.string.cd_toggle_scientific),
                            tint = if (settings.scientificExpanded) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                keys.sciContent
                            },
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }

                CalcKeyButton(
                    label = "(",
                    style = KeyStyle.SCIENTIFIC,
                    hapticEnabled = settings.hapticEnabled,
                    testTag = "key_left_paren",
                    onClick = onLeftParen,
                    fontSize = 18.sp,
                    cornerRadius = 16.dp,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                )
                CalcKeyButton(
                    label = ")",
                    style = KeyStyle.SCIENTIFIC,
                    hapticEnabled = settings.hapticEnabled,
                    testTag = "key_right_paren",
                    onClick = onRightParen,
                    fontSize = 18.sp,
                    cornerRadius = 16.dp,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                )
                CalcKeyButton(
                    label = "√",
                    style = KeyStyle.SCIENTIFIC,
                    hapticEnabled = settings.hapticEnabled,
                    testTag = "key_sqrt",
                    onClick = { onFunction("√(") },
                    fontSize = 19.sp,
                    cornerRadius = 16.dp,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                )
                CalcKeyButton(
                    label = "π",
                    style = KeyStyle.SCIENTIFIC,
                    hapticEnabled = settings.hapticEnabled,
                    testTag = "key_pi",
                    onClick = { onConstant("π") },
                    fontSize = 18.sp,
                    cornerRadius = 16.dp,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                )
            }

            AnimatedVisibility(
                visible = settings.scientificExpanded,
                enter = expandVertically(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)) + fadeIn(),
                exit = shrinkVertically(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)) + fadeOut(),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        SciMiniKey("sin", settings.hapticEnabled, "key_sin", { onFunction("sin(") }, Modifier.weight(1f))
                        SciMiniKey("cos", settings.hapticEnabled, "key_cos", { onFunction("cos(") }, Modifier.weight(1f))
                        SciMiniKey("tan", settings.hapticEnabled, "key_tan", { onFunction("tan(") }, Modifier.weight(1f))
                        SciMiniKey("log", settings.hapticEnabled, "key_log", { onFunction("log(") }, Modifier.weight(1f))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        SciMiniKey("ln", settings.hapticEnabled, "key_ln", { onFunction("ln(") }, Modifier.weight(1f))
                        SciMiniKey("x^y", settings.hapticEnabled, "key_pow", { onOperator('^') }, Modifier.weight(1f))
                        SciMiniKey("e", settings.hapticEnabled, "key_e", { onConstant("e") }, Modifier.weight(1f))
                        SciMiniKey("1/x", settings.hapticEnabled, "key_inv", { onFunction("1÷(") }, Modifier.weight(1f))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // ---- Main 5x4 Tactile Keypad ----
        val keypadWeight = if (settings.scientificExpanded) 0.50f else 0.58f
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(keypadWeight),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Row 1: C, ⌫, %, ÷
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                CalcKeyButton(
                    label = "C",
                    style = KeyStyle.CLEAR,
                    hapticEnabled = settings.hapticEnabled,
                    testTag = "key_clear",
                    onClick = onClear,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.SemiBold,
                    isHeavyHaptic = true,
                    modifier = Modifier.weight(1f).fillMaxSize(),
                )
                CalcKeyButton(
                    label = "⌫",
                    style = KeyStyle.UTILITY,
                    hapticEnabled = settings.hapticEnabled,
                    testTag = "key_backspace",
                    onClick = onBackspace,
                    icon = Icons.AutoMirrored.Outlined.Backspace,
                    contentDescriptionText = stringResource(R.string.cd_backspace),
                    modifier = Modifier.weight(1f).fillMaxSize(),
                )
                CalcKeyButton(
                    label = "%",
                    style = KeyStyle.UTILITY,
                    hapticEnabled = settings.hapticEnabled,
                    testTag = "key_percent",
                    onClick = onPercent,
                    fontSize = 24.sp,
                    modifier = Modifier.weight(1f).fillMaxSize(),
                )
                CalcKeyButton(
                    label = "÷",
                    style = KeyStyle.OPERATOR,
                    hapticEnabled = settings.hapticEnabled,
                    testTag = "key_divide",
                    onClick = { onOperator('÷') },
                    fontSize = 30.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f).fillMaxSize(),
                )
            }

            // Row 2: 7, 8, 9, ×
            KeypadDigitRow(
                digits = listOf("7", "8", "9"),
                operator = '×',
                operatorTag = "key_multiply",
                hapticEnabled = settings.hapticEnabled,
                onDigit = onDigit,
                onOperator = onOperator,
                modifier = Modifier.fillMaxWidth().weight(1f),
            )

            // Row 3: 4, 5, 6, −
            KeypadDigitRow(
                digits = listOf("4", "5", "6"),
                operator = '−',
                operatorTag = "key_subtract",
                hapticEnabled = settings.hapticEnabled,
                onDigit = onDigit,
                onOperator = onOperator,
                modifier = Modifier.fillMaxWidth().weight(1f),
            )

            // Row 4: 1, 2, 3, +
            KeypadDigitRow(
                digits = listOf("1", "2", "3"),
                operator = '+',
                operatorTag = "key_add",
                hapticEnabled = settings.hapticEnabled,
                onDigit = onDigit,
                onOperator = onOperator,
                modifier = Modifier.fillMaxWidth().weight(1f),
            )

            // Row 5: +/-, 0, ., =
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                CalcKeyButton(
                    label = "+/−",
                    style = KeyStyle.NUMBER,
                    hapticEnabled = settings.hapticEnabled,
                    testTag = "key_toggle_sign",
                    onClick = onToggleSign,
                    fontSize = 20.sp,
                    modifier = Modifier.weight(1f).fillMaxSize(),
                )
                CalcKeyButton(
                    label = "0",
                    style = KeyStyle.NUMBER,
                    hapticEnabled = settings.hapticEnabled,
                    testTag = "key_0",
                    onClick = { onDigit("0") },
                    fontSize = 27.sp,
                    modifier = Modifier.weight(1f).fillMaxSize(),
                )
                CalcKeyButton(
                    label = ".",
                    style = KeyStyle.NUMBER,
                    hapticEnabled = settings.hapticEnabled,
                    testTag = "key_decimal",
                    onClick = onDecimal,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f).fillMaxSize(),
                )
                CalcKeyButton(
                    label = "=",
                    style = KeyStyle.EQUALS,
                    hapticEnabled = settings.hapticEnabled,
                    testTag = "key_equals",
                    onClick = onEquals,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.SemiBold,
                    isHeavyHaptic = true,
                    modifier = Modifier.weight(1f).fillMaxSize(),
                )
            }
        }
    }
}

@Composable
private fun SciMiniKey(
    label: String,
    hapticEnabled: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    CalcKeyButton(
        label = label,
        style = KeyStyle.SCIENTIFIC,
        hapticEnabled = hapticEnabled,
        testTag = testTag,
        onClick = onClick,
        fontSize = 15.sp,
        cornerRadius = 14.dp,
        modifier = modifier.height(48.dp),
    )
}

@Composable
private fun KeypadDigitRow(
    digits: List<String>,
    operator: Char,
    operatorTag: String,
    hapticEnabled: Boolean,
    onDigit: (String) -> Unit,
    onOperator: (Char) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        digits.forEach { digit ->
            CalcKeyButton(
                label = digit,
                style = KeyStyle.NUMBER,
                hapticEnabled = hapticEnabled,
                testTag = "key_$digit",
                onClick = { onDigit(digit) },
                fontSize = 27.sp,
                modifier = Modifier.weight(1f).fillMaxSize(),
            )
        }
        CalcKeyButton(
            label = operator.toString(),
            style = KeyStyle.OPERATOR,
            hapticEnabled = hapticEnabled,
            testTag = operatorTag,
            onClick = { onOperator(operator) },
            fontSize = 30.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f).fillMaxSize(),
        )
    }
}

private fun copyToClipboard(context: Context, text: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
    cm.setPrimaryClip(ClipData.newPlainText("CalcFlow Result", text))
}
