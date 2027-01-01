package com.example.calculator

enum class ConverterCategory {
    GST,
    LENGTH,
    WEIGHT,
}

enum class UnitItem(
    val shortLabel: String,
    val displayName: String,
    val toBaseFactor: Double,
    val category: ConverterCategory,
) {
    // Length (base unit: meter)
    MM("mm", "Millimeter", 0.001, ConverterCategory.LENGTH),
    CM("cm", "Centimeter", 0.01, ConverterCategory.LENGTH),
    M("m", "Meter", 1.0, ConverterCategory.LENGTH),
    KM("km", "Kilometer", 1000.0, ConverterCategory.LENGTH),
    IN("in", "Inch", 0.0254, ConverterCategory.LENGTH),
    FT("ft", "Foot", 0.3048, ConverterCategory.LENGTH),
    YD("yd", "Yard", 0.9144, ConverterCategory.LENGTH),
    MI("mi", "Mile", 1609.344, ConverterCategory.LENGTH),

    // Weight (base unit: gram)
    MG("mg", "Milligram", 0.001, ConverterCategory.WEIGHT),
    G("g", "Gram", 1.0, ConverterCategory.WEIGHT),
    KG("kg", "Kilogram", 1000.0, ConverterCategory.WEIGHT),
    TON("t", "Metric Ton", 1_000_000.0, ConverterCategory.WEIGHT),
    OZ("oz", "Ounce", 28.349523125, ConverterCategory.WEIGHT),
    LB("lb", "Pound", 453.59237, ConverterCategory.WEIGHT);

    companion object {
        fun forCategory(category: ConverterCategory): List<UnitItem> =
            entries.filter { it.category == category }
    }
}

data class GstBreakdown(
    val baseAmount: Double,
    val gstAmount: Double,
    val halfGst: Double,
    val totalAmount: Double,
    val ratePercent: Int,
    val isInclusive: Boolean,
)

object UnitConverter {

    val gstRates = listOf(3, 5, 12, 18, 28)

    fun convert(value: Double, from: UnitItem, to: UnitItem): Double {
        if (from.category != to.category) return value
        val base = value * from.toBaseFactor
        return base / to.toBaseFactor
    }

    fun calculateGst(amount: Double, ratePercent: Int, isInclusive: Boolean): GstBreakdown {
        val rate = ratePercent / 100.0
        return if (!isInclusive) {
            val gst = amount * rate
            val total = amount + gst
            GstBreakdown(
                baseAmount = amount,
                gstAmount = gst,
                halfGst = gst / 2.0,
                totalAmount = total,
                ratePercent = ratePercent,
                isInclusive = false,
            )
        } else {
            val base = amount / (1.0 + rate)
            val gst = amount - base
            GstBreakdown(
                baseAmount = base,
                gstAmount = gst,
                halfGst = gst / 2.0,
                totalAmount = amount,
                ratePercent = ratePercent,
                isInclusive = true,
            )
        }
    }

    fun formatMoney(value: Double): String {
        val clean = if (kotlin.math.abs(value) < 1e-9) 0.0 else value
        val rounded = java.math.BigDecimal.valueOf(clean)
            .setScale(2, java.math.RoundingMode.HALF_UP)
        val plain = rounded.toPlainString()
        val isNeg = plain.startsWith("-")
        val unsigned = if (isNeg) plain.substring(1) else plain
        val parts = unsigned.split('.')
        val intPart = parts[0].reversed().chunked(3).joinToString(",").reversed()
        val joined = "$intPart.${parts[1]}"
        return if (isNeg) "-$joined" else joined
    }
}
