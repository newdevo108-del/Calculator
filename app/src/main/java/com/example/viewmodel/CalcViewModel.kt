package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.calculator.AngleMode
import com.example.calculator.ConverterCategory
import com.example.calculator.ErrorType
import com.example.calculator.EvalResult
import com.example.calculator.ExpressionEditor
import com.example.calculator.MathEvaluator
import com.example.calculator.UnitConverter
import com.example.calculator.UnitItem
import com.example.data.CalcDatabase
import com.example.data.CalcHistoryEntity
import com.example.data.CalcHistoryRepository
import com.example.data.SettingsRepository
import com.example.data.ThemeMode
import com.example.data.UserSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppDestination {
    CALCULATOR,
    CONVERTER,
}

data class CalculatorUiState(
    val expression: String = "",
    val previewResult: String = "",
    val errorType: ErrorType? = null,
    val justEvaluated: Boolean = false,
)

data class ConverterUiState(
    val category: ConverterCategory = ConverterCategory.GST,
    val amountInput: String = "1000",
    val gstRate: Int = 18,
    val gstInclusive: Boolean = false,
    val lengthFrom: UnitItem = UnitItem.KM,
    val lengthTo: UnitItem = UnitItem.M,
    val weightFrom: UnitItem = UnitItem.KG,
    val weightTo: UnitItem = UnitItem.LB,
)

class CalcViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsRepo = SettingsRepository(application)
    private val historyRepo = CalcHistoryRepository(CalcDatabase.getInstance(application).calcHistoryDao())

    private val _settings = MutableStateFlow(settingsRepo.load())
    val settings: StateFlow<UserSettings> = _settings.asStateFlow()

    private val _calcState = MutableStateFlow(CalculatorUiState())
    val calcState: StateFlow<CalculatorUiState> = _calcState.asStateFlow()

    private val _converterState = MutableStateFlow(ConverterUiState())
    val converterState: StateFlow<ConverterUiState> = _converterState.asStateFlow()

    private val _activeTab = MutableStateFlow(AppDestination.CALCULATOR)
    val activeTab: StateFlow<AppDestination> = _activeTab.asStateFlow()

    val history: StateFlow<List<CalcHistoryEntity>> = historyRepo.history
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    fun setTab(tab: AppDestination) {
        _activeTab.value = tab
    }

    // ---- Calculator actions ----

    fun onDigit(digit: String) {
        updateExpression { state ->
            ExpressionEditor.appendDigit(state.expression, digit, state.justEvaluated)
        }
    }

    fun onDecimal() {
        updateExpression { state ->
            ExpressionEditor.appendDecimal(state.expression, state.justEvaluated)
        }
    }

    fun onOperator(op: Char) {
        _calcState.update { state ->
            val next = ExpressionEditor.appendOperator(state.expression, op, state.justEvaluated)
            recomputePreview(state.copy(expression = next, justEvaluated = false, errorType = null))
        }
    }

    fun onPercent() {
        _calcState.update { state ->
            val next = ExpressionEditor.appendPercent(state.expression)
            recomputePreview(state.copy(expression = next, justEvaluated = false, errorType = null))
        }
    }

    fun onConstant(symbol: String) {
        updateExpression { state ->
            ExpressionEditor.appendConstant(state.expression, symbol, state.justEvaluated)
        }
    }

    fun onFunction(fn: String) {
        updateExpression { state ->
            ExpressionEditor.appendFunction(state.expression, fn, state.justEvaluated)
        }
    }

    fun onSmartParen() {
        updateExpression { state ->
            ExpressionEditor.smartParen(state.expression, state.justEvaluated)
        }
    }

    fun onLeftParen() {
        updateExpression { state ->
            ExpressionEditor.appendLeftParen(state.expression, state.justEvaluated)
        }
    }

    fun onRightParen() {
        _calcState.update { state ->
            val next = ExpressionEditor.appendRightParen(state.expression)
            recomputePreview(state.copy(expression = next, justEvaluated = false, errorType = null))
        }
    }

    fun onToggleSign() {
        _calcState.update { state ->
            val next = ExpressionEditor.toggleSign(state.expression)
            recomputePreview(state.copy(expression = next, justEvaluated = false, errorType = null))
        }
    }

    fun onBackspace() {
        _calcState.update { state ->
            val next = if (state.justEvaluated) "" else ExpressionEditor.backspace(state.expression)
            recomputePreview(state.copy(expression = next, justEvaluated = false, errorType = null))
        }
    }

    fun onClear() {
        _calcState.value = CalculatorUiState()
    }

    fun onEquals() {
        val current = _calcState.value
        if (current.expression.isBlank()) return

        val angleMode = _settings.value.angleMode
        when (val result = MathEvaluator.evaluate(current.expression, angleMode, stripTrailingOperatorsForPreview = false)) {
            is EvalResult.Success -> {
                val balancedExpr = MathEvaluator.autoBalanceParentheses(current.expression)
                val reusable = MathEvaluator.formatPlainForReuse(result.rawValue)
                if (balancedExpr != reusable && MathEvaluator.shouldShowPreview(balancedExpr)) {
                    viewModelScope.launch {
                        historyRepo.save(
                            expression = balancedExpr,
                            result = result.formatted,
                            rawResult = result.rawValue,
                        )
                    }
                }
                _calcState.value = CalculatorUiState(
                    expression = reusable.replace('-', '−'),
                    previewResult = "",
                    errorType = null,
                    justEvaluated = true,
                )
            }
            is EvalResult.Error -> {
                _calcState.update { it.copy(errorType = result.type, previewResult = "") }
            }
            EvalResult.Empty -> Unit
        }
    }

    fun reuseExpression(expr: String) {
        _calcState.update {
            recomputePreview(
                CalculatorUiState(
                    expression = expr,
                    justEvaluated = false,
                    errorType = null,
                ),
            )
        }
        _activeTab.value = AppDestination.CALCULATOR
    }

    fun reuseResult(rawValue: Double) {
        val plain = MathEvaluator.formatPlainForReuse(rawValue).replace('-', '−')
        if (plain.isEmpty()) return
        _calcState.value = CalculatorUiState(
            expression = plain,
            previewResult = "",
            errorType = null,
            justEvaluated = true,
        )
        _activeTab.value = AppDestination.CALCULATOR
    }

    fun useConverterValueInCalculator(value: Double) {
        reuseResult(value)
    }

    // ---- History actions ----

    fun deleteHistoryItem(id: Long) {
        viewModelScope.launch {
            historyRepo.deleteById(id)
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            historyRepo.clearAll()
        }
    }

    // ---- Settings actions ----

    fun setThemeMode(mode: ThemeMode) {
        settingsRepo.setThemeMode(mode)
        _settings.update { it.copy(themeMode = mode) }
    }

    fun setHapticEnabled(enabled: Boolean) {
        settingsRepo.setHapticEnabled(enabled)
        _settings.update { it.copy(hapticEnabled = enabled) }
    }

    fun toggleAngleMode() {
        val next = if (_settings.value.angleMode == AngleMode.DEG) AngleMode.RAD else AngleMode.DEG
        setAngleMode(next)
    }

    fun setAngleMode(mode: AngleMode) {
        settingsRepo.setAngleMode(mode)
        _settings.update { it.copy(angleMode = mode) }
        _calcState.update { recomputePreview(it) }
    }

    fun toggleScientificExpanded() {
        val next = !_settings.value.scientificExpanded
        settingsRepo.setScientificExpanded(next)
        _settings.update { it.copy(scientificExpanded = next) }
    }

    // ---- Converter actions ----

    fun setConverterCategory(category: ConverterCategory) {
        _converterState.update { it.copy(category = category) }
    }

    fun onConverterKey(key: String) {
        _converterState.update { state ->
            val current = state.amountInput
            val updated = when (key) {
                "C" -> "0"
                "⌫" -> if (current.length <= 1) "0" else current.dropLast(1)
                "." -> if (current.contains('.')) current else "$current."
                "00" -> if (current == "0" || current.length >= 12) current else current + "00"
                else -> {
                    if (current.length >= 13) current
                    else if (current == "0") key else current + key
                }
            }
            state.copy(amountInput = updated)
        }
    }

    fun setGstRate(rate: Int) {
        _converterState.update { it.copy(gstRate = rate) }
    }

    fun setGstInclusive(inclusive: Boolean) {
        _converterState.update { it.copy(gstInclusive = inclusive) }
    }

    fun setFromUnit(unit: UnitItem) {
        _converterState.update { state ->
            when (unit.category) {
                ConverterCategory.LENGTH -> state.copy(lengthFrom = unit)
                ConverterCategory.WEIGHT -> state.copy(weightFrom = unit)
                ConverterCategory.GST -> state
            }
        }
    }

    fun setToUnit(unit: UnitItem) {
        _converterState.update { state ->
            when (unit.category) {
                ConverterCategory.LENGTH -> state.copy(lengthTo = unit)
                ConverterCategory.WEIGHT -> state.copy(weightTo = unit)
                ConverterCategory.GST -> state
            }
        }
    }

    fun swapUnits() {
        _converterState.update { state ->
            when (state.category) {
                ConverterCategory.LENGTH -> state.copy(lengthFrom = state.lengthTo, lengthTo = state.lengthFrom)
                ConverterCategory.WEIGHT -> state.copy(weightFrom = state.weightTo, weightTo = state.weightFrom)
                ConverterCategory.GST -> state.copy(gstInclusive = !state.gstInclusive)
            }
        }
    }

    private fun updateExpression(transform: (CalculatorUiState) -> String) {
        _calcState.update { state ->
            val next = transform(state)
            recomputePreview(
                state.copy(
                    expression = next,
                    justEvaluated = false,
                    errorType = null,
                ),
            )
        }
    }

    private fun recomputePreview(state: CalculatorUiState): CalculatorUiState {
        if (!MathEvaluator.shouldShowPreview(state.expression)) {
            return state.copy(previewResult = "")
        }
        val eval = MathEvaluator.evaluate(
            expression = state.expression,
            angleMode = _settings.value.angleMode,
            stripTrailingOperatorsForPreview = true,
        )
        return when (eval) {
            is EvalResult.Success -> state.copy(previewResult = eval.formatted)
            else -> state.copy(previewResult = "")
        }
    }

    fun getConverterValue(): Double =
        _converterState.value.amountInput.toDoubleOrNull() ?: 0.0

    fun getGstBreakdown() = UnitConverter.calculateGst(
        amount = getConverterValue(),
        ratePercent = _converterState.value.gstRate,
        isInclusive = _converterState.value.gstInclusive,
    )
}
