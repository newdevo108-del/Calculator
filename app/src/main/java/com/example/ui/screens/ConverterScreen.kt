package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material.icons.outlined.ArrowDropDown
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.calculator.ConverterCategory
import com.example.calculator.MathEvaluator
import com.example.calculator.UnitConverter
import com.example.calculator.UnitItem
import com.example.ui.components.CalcKeyButton
import com.example.ui.components.KeyStyle
import com.example.ui.theme.CalcTheme
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.viewmodel.ConverterUiState

@Composable
fun ConverterScreen(
    state: ConverterUiState,
    hapticEnabled: Boolean,
    onCategoryChange: (ConverterCategory) -> Unit,
    onKeyPress: (String) -> Unit,
    onGstRateChange: (Int) -> Unit,
    onGstInclusiveChange: (Boolean) -> Unit,
    onFromUnitChange: (UnitItem) -> Unit,
    onToUnitChange: (UnitItem) -> Unit,
    onSwapUnits: () -> Unit,
    onUseInCalculator: (Double) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val inputValue = state.amountInput.toDoubleOrNull() ?: 0.0
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        // ---- Top Title & Settings Row ----
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = stringResource(R.string.nav_converter),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(start = 4.dp),
            )
            IconButton(
                onClick = onOpenSettings,
                modifier = Modifier.testTag("converter_settings_button"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = stringResource(R.string.cd_settings),
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
        }

        // ---- Segmented Category Chips ----
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            CategoryPill(
                label = stringResource(R.string.tab_gst),
                selected = state.category == ConverterCategory.GST,
                testTag = "tab_gst",
                onClick = { onCategoryChange(ConverterCategory.GST) },
                modifier = Modifier.weight(1f),
            )
            CategoryPill(
                label = stringResource(R.string.tab_length),
                selected = state.category == ConverterCategory.LENGTH,
                testTag = "tab_length",
                onClick = { onCategoryChange(ConverterCategory.LENGTH) },
                modifier = Modifier.weight(1f),
            )
            CategoryPill(
                label = stringResource(R.string.tab_weight),
                selected = state.category == ConverterCategory.WEIGHT,
                testTag = "tab_weight",
                onClick = { onCategoryChange(ConverterCategory.WEIGHT) },
                modifier = Modifier.weight(1f),
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // ---- Scrollable Converter Card Area ----
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            when (state.category) {
                ConverterCategory.GST -> GstPanel(
                    amountInput = state.amountInput,
                    inputValue = inputValue,
                    gstRate = state.gstRate,
                    gstInclusive = state.gstInclusive,
                    onGstRateChange = onGstRateChange,
                    onGstInclusiveChange = onGstInclusiveChange,
                    onUseInCalculator = onUseInCalculator,
                )
                ConverterCategory.LENGTH -> UnitPanel(
                    category = ConverterCategory.LENGTH,
                    amountInput = state.amountInput,
                    inputValue = inputValue,
                    fromUnit = state.lengthFrom,
                    toUnit = state.lengthTo,
                    onFromChange = onFromUnitChange,
                    onToChange = onToUnitChange,
                    onSwap = onSwapUnits,
                    onUseInCalculator = onUseInCalculator,
                )
                ConverterCategory.WEIGHT -> UnitPanel(
                    category = ConverterCategory.WEIGHT,
                    amountInput = state.amountInput,
                    inputValue = inputValue,
                    fromUnit = state.weightFrom,
                    toUnit = state.weightTo,
                    onFromChange = onFromUnitChange,
                    onToChange = onToUnitChange,
                    onSwap = onSwapUnits,
                    onUseInCalculator = onUseInCalculator,
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // ---- Compact Numeric Keypad ----
        ConverterKeypad(
            hapticEnabled = hapticEnabled,
            onKeyPress = onKeyPress,
        )
    }
}

@Composable
private fun CategoryPill(
    label: String,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
        modifier = modifier
            .height(48.dp)
            .testTag(testTag),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun GstPanel(
    amountInput: String,
    inputValue: Double,
    gstRate: Int,
    gstInclusive: Boolean,
    onGstRateChange: (Int) -> Unit,
    onGstInclusiveChange: (Boolean) -> Unit,
    onUseInCalculator: (Double) -> Unit,
) {
    val breakdown = UnitConverter.calculateGst(inputValue, gstRate, gstInclusive)
    val keys = CalcTheme.keys

    // Mode toggle: Add GST / Remove GST
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        ModeChip(
            label = stringResource(R.string.label_gst_exclusive),
            selected = !gstInclusive,
            testTag = "gst_mode_add",
            onClick = { onGstInclusiveChange(false) },
            modifier = Modifier.weight(1f),
        )
        ModeChip(
            label = stringResource(R.string.label_gst_inclusive),
            selected = gstInclusive,
            testTag = "gst_mode_remove",
            onClick = { onGstInclusiveChange(true) },
            modifier = Modifier.weight(1f),
        )
    }

    // Input Card
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = keys.displayCard,
        border = BorderStroke(1.dp, keys.subtleDivider),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)) {
            Text(
                text = stringResource(R.string.label_enter_amount),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.End,
            ) {
                Text(
                    text = amountInput,
                    style = MaterialTheme.typography.displayMedium.copy(fontSize = 36.sp),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    modifier = Modifier.testTag("converter_input_value"),
                )
            }
        }
    }

    // Quick GST Rate Buttons (+3%, +5%, +12%, +18%, +28%)
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = stringResource(R.string.label_quick_gst_rates),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 4.dp),
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            UnitConverter.gstRates.forEach { rate ->
                val selected = rate == gstRate
                val sign = if (gstInclusive) "−" else "+"
                Surface(
                    onClick = { onGstRateChange(rate) },
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    },
                    border = if (selected) {
                        BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                    } else {
                        BorderStroke(1.dp, keys.subtleDivider)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("gst_rate_$rate"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "$sign$rate%",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 12.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            ),
                            color = if (selected) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }

    // Breakdown Card
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = keys.displayCard,
        border = BorderStroke(1.dp, keys.subtleDivider),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SummaryRow(stringResource(R.string.label_base_amount), UnitConverter.formatMoney(breakdown.baseAmount))
            SummaryRow("${stringResource(R.string.label_cgst)} (${gstRate / 2.0}%)", UnitConverter.formatMoney(breakdown.halfGst))
            SummaryRow("${stringResource(R.string.label_sgst)} (${gstRate / 2.0}%)", UnitConverter.formatMoney(breakdown.halfGst))
            SummaryRow("${stringResource(R.string.label_gst_amount)} ($gstRate%)", UnitConverter.formatMoney(breakdown.gstAmount), isAccent = true)
            HorizontalDivider(color = keys.subtleDivider)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.label_total_amount),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = UnitConverter.formatMoney(breakdown.totalAmount),
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum",
                    ),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.testTag("gst_total_value"),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                TextButton(
                    onClick = { onUseInCalculator(if (gstInclusive) breakdown.baseAmount else breakdown.totalAmount) },
                    modifier = Modifier.testTag("gst_use_in_calc_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Calculate,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.action_use_in_calc))
                }
            }
        }
    }
}

@Composable
private fun UnitPanel(
    category: ConverterCategory,
    amountInput: String,
    inputValue: Double,
    fromUnit: UnitItem,
    toUnit: UnitItem,
    onFromChange: (UnitItem) -> Unit,
    onToChange: (UnitItem) -> Unit,
    onSwap: () -> Unit,
    onUseInCalculator: (Double) -> Unit,
) {
    val units = remember(category) { UnitItem.forCategory(category) }
    val converted = UnitConverter.convert(inputValue, fromUnit, toUnit)
    val keys = CalcTheme.keys

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = keys.displayCard,
        border = BorderStroke(1.dp, keys.subtleDivider),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(R.string.label_from),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                UnitDropdownPicker(
                    selected = fromUnit,
                    units = units,
                    testTag = "unit_from_picker",
                    onSelect = onFromChange,
                )
            }
            Text(
                text = "$amountInput ${fromUnit.shortLabel}",
                style = MaterialTheme.typography.displayMedium.copy(fontSize = 32.sp),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                HorizontalDivider(color = keys.subtleDivider)
                Surface(
                    onClick = onSwap,
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("swap_units_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SwapVert,
                        contentDescription = stringResource(R.string.cd_swap_units),
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier
                            .padding(10.dp)
                            .size(22.dp),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(R.string.label_to),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                UnitDropdownPicker(
                    selected = toUnit,
                    units = units,
                    testTag = "unit_to_picker",
                    onSelect = onToChange,
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${MathEvaluator.formatNumber(converted)} ${toUnit.shortLabel}",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum",
                    ),
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState())
                        .testTag("converter_result_value"),
                )
                TextButton(
                    onClick = { onUseInCalculator(converted) },
                    modifier = Modifier.testTag("unit_use_in_calc_button"),
                ) {
                    Icon(Icons.Outlined.Calculate, contentDescription = null, modifier = Modifier.size(18.dp))
                }
            }
        }
    }

    // All conversions quick reference
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        border = BorderStroke(1.dp, keys.subtleDivider),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(R.string.label_all_conversions),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            units.filter { it != fromUnit }.forEach { target ->
                val value = UnitConverter.convert(inputValue, fromUnit, target)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${target.displayName} (${target.shortLabel})",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = MathEvaluator.formatNumber(value),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontFeatureSettings = "tnum",
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }
    }
}

@Composable
private fun UnitDropdownPicker(
    selected: UnitItem,
    units: List<UnitItem>,
    testTag: String,
    onSelect: (UnitItem) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        Surface(
            onClick = { expanded = true },
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag(testTag),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            ) {
                Text(
                    text = "${selected.displayName} (${selected.shortLabel})",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Icon(
                    imageVector = Icons.Outlined.ArrowDropDown,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            units.forEach { item ->
                DropdownMenuItem(
                    text = { Text("${item.displayName} (${item.shortLabel})") },
                    onClick = {
                        onSelect(item)
                        expanded = false
                    },
                )
            }
        }
    }
}

@Composable
private fun ModeChip(
    label: String,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val keys = CalcTheme.keys
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else keys.displayCard,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else keys.subtleDivider,
        ),
        modifier = modifier
            .height(48.dp)
            .testTag(testTag),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun SummaryRow(
    label: String,
    value: String,
    isAccent: Boolean = false,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = if (isAccent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = if (isAccent) FontWeight.SemiBold else FontWeight.Medium,
                fontFeatureSettings = "tnum",
            ),
            color = if (isAccent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun ConverterKeypad(
    hapticEnabled: Boolean,
    onKeyPress: (String) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        val rows = listOf(
            listOf("7", "8", "9", "C"),
            listOf("4", "5", "6", "⌫"),
            listOf("1", "2", "3", "00"),
            listOf("0", "."),
        )
        rows.forEachIndexed { rowIdx, keys ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                keys.forEach { key ->
                    val style = when (key) {
                        "C" -> KeyStyle.CLEAR
                        "⌫", "00" -> KeyStyle.UTILITY
                        else -> KeyStyle.NUMBER
                    }
                    val weight = if (rowIdx == 3 && key == "0") 2f else if (rowIdx == 3 && key == ".") 2f else 1f
                    CalcKeyButton(
                        label = key,
                        style = style,
                        hapticEnabled = hapticEnabled,
                        testTag = "conv_key_$key",
                        onClick = { onKeyPress(key) },
                        icon = if (key == "⌫") Icons.AutoMirrored.Outlined.Backspace else null,
                        contentDescriptionText = if (key == "⌫") stringResource(R.string.cd_backspace) else null,
                        fontSize = if (key == "00" || key == "C") 20.sp else 24.sp,
                        cornerRadius = 18.dp,
                        modifier = Modifier
                            .weight(weight)
                            .height(52.dp),
                    )
                }
            }
        }
    }
}
