package com.paisatrack.app.core.currency

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.abs
import kotlin.math.pow

data class CurrencyInfo(
    val code: String,
    val symbol: String,
    val name: String,
    val country: String,
    val decimalDigits: Int = 2
)

object SupportedCurrencies {
    val PKR = CurrencyInfo("PKR", "₨", "Pakistani Rupee", "Pakistan", 2)
    val all: List<CurrencyInfo> = listOf(
        PKR,
        CurrencyInfo("USD", "$", "US Dollar", "United States", 2),
        CurrencyInfo("EUR", "€", "Euro", "Eurozone", 2),
        CurrencyInfo("GBP", "£", "British Pound", "United Kingdom", 2),
        CurrencyInfo("AED", "د.إ", "UAE Dirham", "United Arab Emirates", 2),
        CurrencyInfo("SAR", "﷼", "Saudi Riyal", "Saudi Arabia", 2),
        CurrencyInfo("INR", "₹", "Indian Rupee", "India", 2),
        CurrencyInfo("CAD", "C$", "Canadian Dollar", "Canada", 2),
        CurrencyInfo("AUD", "A$", "Australian Dollar", "Australia", 2),
        CurrencyInfo("QAR", "ر.ق", "Qatari Riyal", "Qatar", 2),
        CurrencyInfo("KWD", "د.ك", "Kuwaiti Dinar", "Kuwait", 3),
        CurrencyInfo("MYR", "RM", "Malaysian Ringgit", "Malaysia", 2),
        CurrencyInfo("TRY", "₺", "Turkish Lira", "Turkey", 2),
        CurrencyInfo("CNY", "¥", "Chinese Yuan", "China", 2),
        CurrencyInfo("JPY", "¥", "Japanese Yen", "Japan", 0)
    )

    fun findByCode(code: String): CurrencyInfo =
        all.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: PKR
}

/**
 * Formats integer minor units cleanly with zero floating-point rounding drift.
 * Standard currencies use 100 minor units per major unit (2 decimals),
 * KWD uses 1000 (3 decimals), and JPY uses 1 (0 decimals).
 */
object CurrencyFormatter {
    private fun scaleFor(currency: CurrencyInfo): Long =
        10.0.pow(currency.decimalDigits.toDouble()).toLong().coerceAtLeast(1L)

    fun format(
        minorUnits: Long,
        currencyCode: String = "PKR",
        showDecimalsIfNonZero: Boolean = true,
        compact: Boolean = false
    ): String {
        val currency = SupportedCurrencies.findByCode(currencyCode)
        val scale = scaleFor(currency)
        val isNegative = minorUnits < 0
        val absMinor = abs(minorUnits)
        val major = absMinor / scale
        val minor = absMinor % scale

        val formattedNumber = if (compact && major >= 1000) {
            formatCompact(major)
        } else {
            val symbols = DecimalFormatSymbols(Locale.US)
            val showFrac = showDecimalsIfNonZero && currency.decimalDigits > 0 && minor != 0L
            val pattern = if (showFrac) {
                "#,##0." + "0".repeat(currency.decimalDigits)
            } else {
                "#,##0"
            }
            val value = if (showFrac) {
                major.toDouble() + minor.toDouble() / scale.toDouble()
            } else {
                major.toDouble()
            }
            DecimalFormat(pattern, symbols).format(value)
        }

        val prefix = if (isNegative) "-${currency.symbol} " else "${currency.symbol} "
        return prefix + formattedNumber
    }

    private fun formatCompact(major: Long): String = when {
        major >= 1_000_000L -> String.format(Locale.US, "%.1fM", major / 1_000_000.0).replace(".0M", "M")
        major >= 1_000L -> String.format(Locale.US, "%.1fK", major / 1_000.0).replace(".0K", "K")
        else -> major.toString()
    }

    /** Parses a user-entered string like "1250.5" or "45,000" into minor units (Long). */
    fun parseToMinorUnits(input: String, currencyCode: String = "PKR"): Long? {
        val currency = SupportedCurrencies.findByCode(currencyCode)
        val scale = scaleFor(currency)
        val cleaned = input.replace(",", "").trim()
        if (cleaned.isEmpty()) return null
        val parts = cleaned.split(".")
        if (parts.size > 2) return null
        val major = parts[0].ifEmpty { "0" }.toLongOrNull() ?: return null
        val minor = if (parts.size == 2 && currency.decimalDigits > 0) {
            val frac = parts[1].padEnd(currency.decimalDigits, '0').take(currency.decimalDigits)
            frac.toLongOrNull() ?: return null
        } else 0L
        return major * scale + minor
    }
}
