package com.sanat.jambites.core.util

import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

object JambitesFormat {
    private val indiaLocale = Locale.forLanguageTag("en-IN")

    fun inr(amountInr: Int): String {
        val formatter = NumberFormat.getIntegerInstance(indiaLocale)
        return if (amountInr < 0) {
            "-₹${formatter.format(abs(amountInr))}"
        } else {
            "₹${formatter.format(amountInr)}"
        }
    }

    fun inrDecimal(amountInr: Double): String {
        val rounded = amountInr.roundToInt()
        return if (abs(amountInr - rounded) < 0.005) {
            inr(rounded)
        } else {
            val formatted = String.format(indiaLocale, "%.2f", abs(amountInr))
            if (amountInr < 0) "-₹$formatted" else "₹$formatted"
        }
    }

    fun unitPriceInr(amountInr: Double, unitLabel: String): String {
        val formatted = if (amountInr < 10.0) {
            String.format(indiaLocale, "%.2f", amountInr)
        } else {
            String.format(indiaLocale, "%.1f", amountInr)
        }
        return "₹$formatted/$unitLabel"
    }

    fun distance(meters: Int): String {
        return if (meters >= 1000) {
            val km = meters / 1000.0
            String.format(indiaLocale, "%.1f km", km)
        } else {
            "$meters m"
        }
    }

    fun percentOff(mrpInr: Int, sellingInr: Int): Int {
        if (mrpInr <= 0 || sellingInr >= mrpInr) return 0
        return (((mrpInr - sellingInr).toDouble() / mrpInr) * 100.0).roundToInt()
    }
}
