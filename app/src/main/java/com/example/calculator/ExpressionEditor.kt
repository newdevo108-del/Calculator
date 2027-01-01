package com.example.calculator

/**
 * Smart input mutation helper that prevents invalid double operators,
 * redundant decimals in the same number segment, and handles toggling
 * sign (+/-), parentheses auto-balance, and scientific function insertion.
 */
object ExpressionEditor {

    private val binaryOps = setOf('+', '−', '×', '÷', '^')
    private val funcSuffixes = listOf("sin(", "cos(", "tan(", "log(", "ln(")

    fun appendDigit(expr: String, digit: String, justEvaluated: Boolean): String {
        val base = if (justEvaluated) "" else expr
        return if (base == "0") digit else base + digit
    }

    fun appendDecimal(expr: String, justEvaluated: Boolean): String {
        if (justEvaluated || expr.isEmpty()) return "0."
        val lastNum = currentNumberSegment(expr)
        if (lastNum.contains('.')) return expr
        val last = expr.last()
        return if (last in binaryOps || last == '(' || last == '√') {
            expr + "0."
        } else if (last == ')' || last == 'π' || last == 'e' || last == '%') {
            "$expr×0."
        } else {
            "$expr."
        }
    }

    fun appendOperator(expr: String, op: Char, justEvaluated: Boolean): String {
        if (expr.isEmpty()) {
            return if (op == '−') "−" else ""
        }
        val last = expr.last()
        if (last == '(' && op != '−') return expr
        if (last == '√' && op != '−') return expr
        if (last == '.') {
            return expr.dropLast(1) + op
        }
        // Replace trailing binary operator instead of creating invalid double operators like ++ or ÷×
        if (last in binaryOps) {
            if (expr.length == 1 && last == '−' && op != '−') return expr
            // Allow negative exponent: 2^−
            if (last == '^' && op == '−') return expr + op
            // Replace previous minus after ^ if switching operator
            if (expr.length >= 2 && last == '−' && expr[expr.length - 2] in binaryOps) {
                return expr.dropLast(2) + op
            }
            return expr.dropLast(1) + op
        }
        return expr + op
    }

    fun appendPercent(expr: String): String {
        if (expr.isEmpty()) return ""
        val last = expr.last()
        if (last in binaryOps || last == '(' || last == '√' || last == '%') return expr
        val cleaned = if (last == '.') expr.dropLast(1) else expr
        return "$cleaned%"
    }

    fun appendConstant(expr: String, symbol: String, justEvaluated: Boolean): String {
        return if (justEvaluated) symbol else expr + symbol
    }

    fun appendFunction(expr: String, fn: String, justEvaluated: Boolean): String {
        val base = if (justEvaluated) "" else expr
        return base + fn
    }

    fun appendLeftParen(expr: String, justEvaluated: Boolean): String {
        return if (justEvaluated) "(" else "$expr("
    }

    fun appendRightParen(expr: String): String {
        val open = expr.count { it == '(' }
        val close = expr.count { it == ')' }
        if (open <= close || expr.isEmpty()) return expr
        val last = expr.last()
        if (last in binaryOps || last == '(' || last == '√') return expr
        return "$expr)"
    }

    fun smartParen(expr: String, justEvaluated: Boolean): String {
        if (justEvaluated || expr.isEmpty()) return "("
        val open = expr.count { it == '(' }
        val close = expr.count { it == ')' }
        val last = expr.last()
        return if (open > close && (last.isDigit() || last == ')' || last == 'π' || last == 'e' || last == '%')) {
            "$expr)"
        } else {
            "$expr("
        }
    }

    fun toggleSign(expr: String): String {
        if (expr.isEmpty()) return "−"
        if (expr == "−") return ""

        // Walk backward to find the start of the trailing operand
        var idx = expr.length
        while (idx > 0 && (expr[idx - 1].isDigit() || expr[idx - 1] == '.' || expr[idx - 1] == 'π' || expr[idx - 1] == 'e' || expr[idx - 1] == '%')) {
            idx--
        }

        // If cursor is right after an operator or '('
        if (idx == expr.length) {
            return if (expr.last() == '−' && (expr.length == 1 || expr[expr.length - 2] == '(' || expr[expr.length - 2] in binaryOps)) {
                expr.dropLast(1)
            } else {
                "$expr−"
            }
        }

        val prefix = expr.substring(0, idx)
        val numberPart = expr.substring(idx)

        // Check if wrapped in (−number
        return if (prefix.endsWith("(−")) {
            prefix.dropLast(2) + numberPart
        } else if (prefix == "−") {
            numberPart
        } else if (prefix.endsWith("−") && (prefix.length == 1 || prefix[prefix.length - 2] in binaryOps || prefix[prefix.length - 2] == '(')) {
            prefix.dropLast(1) + numberPart
        } else if (prefix.isEmpty()) {
            "−$numberPart"
        } else {
            "$prefix(−$numberPart"
        }
    }

    fun backspace(expr: String): String {
        if (expr.isEmpty()) return ""
        for (fn in funcSuffixes) {
            if (expr.endsWith(fn)) {
                return expr.dropLast(fn.length)
            }
        }
        return expr.dropLast(1)
    }

    private fun currentNumberSegment(expr: String): String {
        var idx = expr.length
        while (idx > 0 && (expr[idx - 1].isDigit() || expr[idx - 1] == '.')) {
            idx--
        }
        return expr.substring(idx)
    }
}
