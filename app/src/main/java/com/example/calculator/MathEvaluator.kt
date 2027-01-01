package com.example.calculator

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import kotlin.math.PI
import kotlin.math.E
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

enum class AngleMode {
    DEG,
    RAD,
}

sealed interface EvalResult {
    data class Success(val rawValue: Double, val formatted: String) : EvalResult
    data class Error(val type: ErrorType) : EvalResult
    data object Empty : EvalResult
}

enum class ErrorType {
    INVALID_EXPRESSION,
    DIVISION_BY_ZERO,
    MATH_DOMAIN,
}

/**
 * Full mathematical expression evaluator using a custom Shunting-yard algorithm
 * with BODMAS/PEMDAS precedence, implicit multiplication, unary operators,
 * auto-balanced parentheses, and smart pocket-calculator percentage handling.
 */
object MathEvaluator {

    private sealed interface Token {
        data class Number(val value: Double) : Token
        data class BinaryOp(val op: Char) : Token
        data object UnaryMinus : Token
        data object Percent : Token
        data class Func(val name: String) : Token
        data object LeftParen : Token
        data object RightParen : Token
    }

    private data class EvalValue(val value: Double, val isPercent: Boolean = false)

    private val FUNCTIONS = setOf("sin", "cos", "tan", "log", "ln", "sqrt")

    fun evaluate(
        expression: String,
        angleMode: AngleMode = AngleMode.DEG,
        stripTrailingOperatorsForPreview: Boolean = false,
    ): EvalResult {
        var normalized = normalizeExpression(expression)
        if (normalized.isEmpty()) return EvalResult.Empty

        if (stripTrailingOperatorsForPreview) {
            normalized = trimTrailingIncomplete(normalized)
            if (normalized.isEmpty()) return EvalResult.Empty
        }

        val balanced = autoBalanceParentheses(normalized)
        val tokens = tokenize(balanced) ?: return EvalResult.Error(ErrorType.INVALID_EXPRESSION)
        if (tokens.isEmpty()) return EvalResult.Empty

        val withImplicitMul = insertImplicitMultiplication(tokens)
        val rpn = toRpn(withImplicitMul) ?: return EvalResult.Error(ErrorType.INVALID_EXPRESSION)
        if (rpn.isEmpty()) return EvalResult.Empty

        val computed = evalRpn(rpn, angleMode)
        if (computed is EvalResult.Error) return computed

        val raw = (computed as EvalResult.Success).rawValue
        if (raw.isNaN() || raw.isInfinite()) {
            return EvalResult.Error(ErrorType.MATH_DOMAIN)
        }
        val cleaned = if (abs(raw) < 1e-12) 0.0 else raw
        return EvalResult.Success(cleaned, formatNumber(cleaned))
    }

    /**
     * Returns true if the expression contains at least one operator, function,
     * constant, or percentage so live preview only appears when useful.
     */
    fun shouldShowPreview(expression: String): Boolean {
        val norm = normalizeExpression(expression)
        if (norm.isEmpty()) return false
        return norm.any { ch ->
            ch == '+' || ch == '-' || ch == '*' || ch == '/' ||
                ch == '^' || ch == '%' || ch == 'π' || ch == 'e' ||
                ch == '√' || ch == '(' || ch.isLetter()
        }
    }

    fun normalizeExpression(raw: String): String {
        return raw
            .replace(" ", "")
            .replace(",", "")
            .replace('×', '*')
            .replace('÷', '/')
            .replace('−', '-')
            .replace("√", "sqrt")
    }

    fun autoBalanceParentheses(expr: String): String {
        var open = 0
        var close = 0
        for (ch in expr) {
            if (ch == '(') open++
            else if (ch == ')') close++
        }
        return if (open > close) {
            expr + ")".repeat(open - close)
        } else {
            expr
        }
    }

    private fun trimTrailingIncomplete(expr: String): String {
        var s = expr
        while (s.isNotEmpty()) {
            val last = s.last()
            when {
                last == '+' || last == '-' || last == '*' || last == '/' || last == '^' || last == '(' || last == '.' -> {
                    s = s.dropLast(1)
                }
                else -> {
                    val trailingFunc = FUNCTIONS.firstOrNull { s.endsWith(it) }
                    if (trailingFunc != null) {
                        s = s.dropLast(trailingFunc.length)
                    } else {
                        break
                    }
                }
            }
        }
        return s
    }

    private fun tokenize(expr: String): List<Token>? {
        val tokens = mutableListOf<Token>()
        var i = 0
        while (i < expr.length) {
            val ch = expr[i]
            when {
                ch.isDigit() || ch == '.' -> {
                    val start = i
                    var dotCount = 0
                    while (i < expr.length && (expr[i].isDigit() || expr[i] == '.')) {
                        if (expr[i] == '.') dotCount++
                        if (dotCount > 1) return null
                        i++
                    }
                    // Support scientific notation numbers like 1.5E+10 or 1.5E-5
                    if (i < expr.length && expr[i] == 'E') {
                        val ePos = i
                        i++
                        if (i < expr.length && (expr[i] == '+' || expr[i] == '-')) i++
                        val expStart = i
                        while (i < expr.length && expr[i].isDigit()) i++
                        if (i == expStart) {
                            i = ePos
                        }
                    }
                    val numStr = expr.substring(start, i)
                    val value = numStr.toDoubleOrNull() ?: return null
                    tokens.add(Token.Number(value))
                }
                ch == 'π' -> {
                    tokens.add(Token.Number(PI))
                    i++
                }
                ch == 'e' -> {
                    tokens.add(Token.Number(E))
                    i++
                }
                ch == '(' -> {
                    tokens.add(Token.LeftParen)
                    i++
                }
                ch == ')' -> {
                    tokens.add(Token.RightParen)
                    i++
                }
                ch == '%' -> {
                    tokens.add(Token.Percent)
                    i++
                }
                ch == '+' || ch == '-' || ch == '*' || ch == '/' || ch == '^' -> {
                    val prev = tokens.lastOrNull()
                    val isUnaryContext = prev == null ||
                        prev is Token.BinaryOp ||
                        prev is Token.UnaryMinus ||
                        prev is Token.LeftParen ||
                        prev is Token.Func
                    if (isUnaryContext && ch == '-') {
                        tokens.add(Token.UnaryMinus)
                    } else if (isUnaryContext && ch == '+') {
                        // Ignore unary plus
                    } else if (isUnaryContext) {
                        return null
                    } else {
                        tokens.add(Token.BinaryOp(ch))
                    }
                    i++
                }
                ch.isLetter() -> {
                    val start = i
                    while (i < expr.length && expr[i].isLetter()) i++
                    val word = expr.substring(start, i).lowercase()
                    when {
                        word == "pi" -> tokens.add(Token.Number(PI))
                        word in FUNCTIONS -> tokens.add(Token.Func(word))
                        else -> return null
                    }
                }
                else -> return null
            }
        }
        return tokens
    }

    private fun insertImplicitMultiplication(tokens: List<Token>): List<Token> {
        val result = mutableListOf<Token>()
        for (i in tokens.indices) {
            val current = tokens[i]
            if (result.isNotEmpty()) {
                val prev = result.last()
                val prevEndsValue = prev is Token.Number || prev is Token.RightParen || prev is Token.Percent
                val currentStartsValue = current is Token.Number || current is Token.LeftParen || current is Token.Func
                if (prevEndsValue && currentStartsValue) {
                    result.add(Token.BinaryOp('*'))
                }
            }
            result.add(current)
        }
        return result
    }

    private fun precedence(token: Token): Int = when (token) {
        is Token.BinaryOp -> when (token.op) {
            '+', '-' -> 1
            '*', '/' -> 2
            '^' -> 4
            else -> 0
        }
        is Token.UnaryMinus -> 3
        is Token.Func -> 5
        else -> 0
    }

    private fun isRightAssociative(token: Token): Boolean =
        token is Token.BinaryOp && token.op == '^' || token is Token.UnaryMinus

    private fun toRpn(tokens: List<Token>): List<Token>? {
        val output = mutableListOf<Token>()
        val opStack = ArrayDeque<Token>()

        for (token in tokens) {
            when (token) {
                is Token.Number -> output.add(token)
                is Token.Percent -> output.add(token)
                is Token.Func -> opStack.addLast(token)
                is Token.UnaryMinus -> opStack.addLast(token)
                is Token.BinaryOp -> {
                    while (opStack.isNotEmpty()) {
                        val top = opStack.last()
                        if (top is Token.LeftParen) break
                        val topPrec = precedence(top)
                        val tokPrec = precedence(token)
                        val shouldPop = if (isRightAssociative(token)) {
                            topPrec > tokPrec
                        } else {
                            topPrec >= tokPrec
                        }
                        if (shouldPop) {
                            output.add(opStack.removeLast())
                        } else {
                            break
                        }
                    }
                    opStack.addLast(token)
                }
                is Token.LeftParen -> opStack.addLast(token)
                is Token.RightParen -> {
                    var foundLeft = false
                    while (opStack.isNotEmpty()) {
                        val top = opStack.removeLast()
                        if (top is Token.LeftParen) {
                            foundLeft = true
                            break
                        }
                        output.add(top)
                    }
                    if (!foundLeft) return null
                    if (opStack.isNotEmpty() && opStack.last() is Token.Func) {
                        output.add(opStack.removeLast())
                    }
                }
            }
        }

        while (opStack.isNotEmpty()) {
            val top = opStack.removeLast()
            if (top is Token.LeftParen || top is Token.RightParen) return null
            output.add(top)
        }
        return output
    }

    private fun evalRpn(rpn: List<Token>, angleMode: AngleMode): EvalResult {
        val stack = ArrayDeque<EvalValue>()

        for (token in rpn) {
            when (token) {
                is Token.Number -> stack.addLast(EvalValue(token.value, isPercent = false))
                is Token.Percent -> {
                    if (stack.isEmpty()) return EvalResult.Error(ErrorType.INVALID_EXPRESSION)
                    val top = stack.removeLast()
                    stack.addLast(EvalValue(top.value / 100.0, isPercent = true))
                }
                is Token.UnaryMinus -> {
                    if (stack.isEmpty()) return EvalResult.Error(ErrorType.INVALID_EXPRESSION)
                    val top = stack.removeLast()
                    stack.addLast(EvalValue(-top.value, isPercent = top.isPercent))
                }
                is Token.BinaryOp -> {
                    if (stack.size < 2) return EvalResult.Error(ErrorType.INVALID_EXPRESSION)
                    val right = stack.removeLast()
                    val left = stack.removeLast()
                    val res = when (token.op) {
                        '+' -> {
                            if (right.isPercent && !left.isPercent) {
                                left.value + (left.value * right.value)
                            } else {
                                left.value + right.value
                            }
                        }
                        '-' -> {
                            if (right.isPercent && !left.isPercent) {
                                left.value - (left.value * right.value)
                            } else {
                                left.value - right.value
                            }
                        }
                        '*' -> left.value * right.value
                        '/' -> {
                            if (abs(right.value) == 0.0) {
                                return EvalResult.Error(ErrorType.DIVISION_BY_ZERO)
                            }
                            left.value / right.value
                        }
                        '^' -> {
                            val p = left.value.pow(right.value)
                            if (p.isNaN()) return EvalResult.Error(ErrorType.MATH_DOMAIN)
                            p
                        }
                        else -> return EvalResult.Error(ErrorType.INVALID_EXPRESSION)
                    }
                    stack.addLast(EvalValue(res, isPercent = false))
                }
                is Token.Func -> {
                    if (stack.isEmpty()) return EvalResult.Error(ErrorType.INVALID_EXPRESSION)
                    val arg = stack.removeLast().value
                    val rad = if (angleMode == AngleMode.DEG) arg * PI / 180.0 else arg
                    val res = when (token.name) {
                        "sin" -> sin(rad)
                        "cos" -> cos(rad)
                        "tan" -> {
                            if (abs(cos(rad)) < 1e-12) {
                                return EvalResult.Error(ErrorType.MATH_DOMAIN)
                            }
                            tan(rad)
                        }
                        "log" -> {
                            if (arg <= 0.0) return EvalResult.Error(ErrorType.MATH_DOMAIN)
                            log10(arg)
                        }
                        "ln" -> {
                            if (arg <= 0.0) return EvalResult.Error(ErrorType.MATH_DOMAIN)
                            ln(arg)
                        }
                        "sqrt" -> {
                            if (arg < 0.0) return EvalResult.Error(ErrorType.MATH_DOMAIN)
                            sqrt(arg)
                        }
                        else -> return EvalResult.Error(ErrorType.INVALID_EXPRESSION)
                    }
                    stack.addLast(EvalValue(res, isPercent = false))
                }
                else -> return EvalResult.Error(ErrorType.INVALID_EXPRESSION)
            }
        }

        if (stack.size != 1) return EvalResult.Error(ErrorType.INVALID_EXPRESSION)
        val value = stack.last().value
        return EvalResult.Success(value, formatNumber(value))
    }

    fun formatNumber(value: Double): String {
        if (value.isNaN() || value.isInfinite()) return "Error"
        val clean = if (abs(value) < 1e-12) 0.0 else value
        val absVal = abs(clean)

        if (absVal != 0.0 && (absVal >= 1e12 || absVal < 1e-7)) {
            val bd = BigDecimal.valueOf(clean).round(MathContext(8, RoundingMode.HALF_UP))
                .stripTrailingZeros()
            return bd.toString()
        }

        val bd = BigDecimal.valueOf(clean)
            .round(MathContext(12, RoundingMode.HALF_UP))
            .stripTrailingZeros()
        val plain = bd.toPlainString()
        val isNeg = plain.startsWith("-")
        val unsigned = if (isNeg) plain.substring(1) else plain
        val parts = unsigned.split('.')
        val intPart = parts[0].reversed().chunked(3).joinToString(",").reversed()
        val formatted = if (parts.size > 1) "$intPart.${parts[1]}" else intPart
        return if (isNeg && formatted != "0") "-$formatted" else formatted
    }

    fun formatPlainForReuse(value: Double): String {
        if (value.isNaN() || value.isInfinite()) return ""
        val clean = if (abs(value) < 1e-12) 0.0 else value
        return BigDecimal.valueOf(clean)
            .round(MathContext(12, RoundingMode.HALF_UP))
            .stripTrailingZeros()
            .toPlainString()
    }
}
