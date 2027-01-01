package com.example

import com.example.calculator.AngleMode
import com.example.calculator.ErrorType
import com.example.calculator.EvalResult
import com.example.calculator.ExpressionEditor
import com.example.calculator.MathEvaluator
import com.example.calculator.UnitConverter
import com.example.calculator.UnitItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI

class MathEvaluatorTest {

    private fun evalOk(expr: String, mode: AngleMode = AngleMode.DEG): Double {
        val result = MathEvaluator.evaluate(expr, mode)
        assertTrue("Expected Success for '$expr', got $result", result is EvalResult.Success)
        return (result as EvalResult.Success).rawValue
    }

    @Test
    fun bodmasPrecedence() {
        assertEquals(14.0, evalOk("2+3×4"), 1e-9)
        assertEquals(20.0, evalOk("(2+3)×4"), 1e-9)
        assertEquals(512.0, evalOk("2^3^2"), 1e-9) // right-associative
        assertEquals(-4.0, evalOk("−2^2"), 1e-9)
        assertEquals(0.125, evalOk("2^−3"), 1e-9)
        assertEquals(0.3, evalOk("0.1+0.2"), 1e-9)
    }

    @Test
    fun smartPercentAndImplicitMultiplication() {
        assertEquals(0.5, evalOk("50%"), 1e-9)
        assertEquals(220.0, evalOk("200+10%"), 1e-9)
        assertEquals(180.0, evalOk("200−10%"), 1e-9)
        assertEquals(20.0, evalOk("200×10%"), 1e-9)
        assertEquals(14.0, evalOk("2(3+4)"), 1e-9)
        assertEquals(2 * PI, evalOk("2π"), 1e-9)
        assertEquals(6.0, evalOk("2√9"), 1e-9)
    }

    @Test
    fun scientificFunctionsAndAutoBalance() {
        assertEquals(0.5, evalOk("sin(30", AngleMode.DEG), 1e-9)
        assertEquals(0.0, evalOk("cos(90)", AngleMode.DEG), 1e-9)
        assertEquals(1.0, evalOk("tan(45)", AngleMode.DEG), 1e-9)
        assertEquals(1.0, evalOk("sin(π÷2)", AngleMode.RAD), 1e-9)
        assertEquals(2.0, evalOk("log(100)"), 1e-9)
        assertEquals(1.0, evalOk("ln(e)"), 1e-9)
        assertEquals(4.0, evalOk("√(16"), 1e-9)
    }

    @Test
    fun errorHandling() {
        val divZero = MathEvaluator.evaluate("5÷0")
        assertEquals(EvalResult.Error(ErrorType.DIVISION_BY_ZERO), divZero)

        val negSqrt = MathEvaluator.evaluate("√(−9)")
        assertEquals(EvalResult.Error(ErrorType.MATH_DOMAIN), negSqrt)

        val tan90 = MathEvaluator.evaluate("tan(90)", AngleMode.DEG)
        assertEquals(EvalResult.Error(ErrorType.MATH_DOMAIN), tan90)
    }

    @Test
    fun expressionEditorPreventsInvalidInput() {
        assertEquals("5×", ExpressionEditor.appendOperator("5+", '×', false))
        assertEquals("12.34", ExpressionEditor.appendDecimal("12.34", false))
        assertEquals("12.5+0.", ExpressionEditor.appendDecimal("12.5+", false))
        assertEquals("−5", ExpressionEditor.toggleSign("5"))
        assertEquals("5+sin(", ExpressionEditor.backspace("5+sin(3"))
        assertEquals("5+", ExpressionEditor.backspace("5+sin("))
    }

    @Test
    fun gstAndUnitConversions() {
        val excl = UnitConverter.calculateGst(1000.0, 18, isInclusive = false)
        assertEquals(180.0, excl.gstAmount, 1e-6)
        assertEquals(90.0, excl.halfGst, 1e-6)
        assertEquals(1180.0, excl.totalAmount, 1e-6)

        val incl = UnitConverter.calculateGst(1180.0, 18, isInclusive = true)
        assertEquals(1000.0, incl.baseAmount, 1e-6)
        assertEquals(180.0, incl.gstAmount, 1e-6)

        assertEquals(1000.0, UnitConverter.convert(1.0, UnitItem.KM, UnitItem.M), 1e-6)
        assertEquals(2.20462262, UnitConverter.convert(1.0, UnitItem.KG, UnitItem.LB), 1e-5)
    }
}
