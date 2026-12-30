package com.nexora.teacher.ui.format

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.nexora.teacher.ui.Lang
import java.math.BigDecimal
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

private fun digitsLocale(): Locale = Lang.locale()

private fun decimalFormat(minFraction: Int, maxFraction: Int): DecimalFormat {
    val symbols = DecimalFormatSymbols(digitsLocale())
    if (Lang.bengali) symbols.digits = "০১২৩৪৫৬৭৮৯".toCharArray()
    return DecimalFormat("#,##0", symbols).apply {
        minimumFractionDigits = minFraction
        maximumFractionDigits = maxFraction
        isGroupingUsed = true
    }
}

/** Localized number (Bengali numerals when the UI is in Bengali). */
fun formatNumber(value: Number, decimals: Int = 0): String =
    decimalFormat(decimals, decimals).format(value)

fun formatMoney(paisa: Long): String {
    val amount = BigDecimal(paisa).movePointLeft(2)
    val decimals = if (amount.scale() > 0 && amount.stripTrailingZeros().scale() > 0) 2 else 0
    return "৳" + decimalFormat(decimals, 2).format(amount)
}

fun formatPlainMoney(paisa: Long): String =
    decimalFormat(0, 2).format(BigDecimal(paisa).movePointLeft(2))

fun formatPercent(value: Double): String = "%.0f%%".format(value).let { text ->
    if (Lang.bengali) {
        val digits = "০১২৩৪৫৬৭৮৯"
        text.map { if (it.isDigit()) digits[it - '0'] else it }.joinToString("")
    } else text
}

private fun dateFormatter(pattern: String, locale: Locale): DateTimeFormatter =
    DateTimeFormatter.ofPattern(pattern, locale)

/** Formats a yyyy-MM-dd database date for display in the active language. */
fun formatDate(iso: String): String = runCatching {
    val date = LocalDate.parse(iso)
    val pattern = if (Lang.bengali) "d MMMM yyyy" else "d MMM yyyy"
    date.format(dateFormatter(pattern, digitsLocale()))
}.getOrDefault(iso)

fun formatShortDate(iso: String): String = runCatching {
    val date = LocalDate.parse(iso)
    val pattern = if (Lang.bengali) "d MMM" else "d MMM"
    date.format(dateFormatter(pattern, digitsLocale()))
}.getOrDefault(iso)

fun formatMonth(isoYearMonth: String): String = runCatching {
    YearMonth.parse(isoYearMonth)
        .format(dateFormatter("MMMM yyyy", digitsLocale()))
}.getOrDefault(isoYearMonth)

fun formatToday(): String = LocalDate.now().let { date ->
    val pattern = if (Lang.bengali) "EEEE, d MMMM yyyy" else "EEEE, d MMM yyyy"
    date.format(dateFormatter(pattern, digitsLocale()))
}

@Composable
fun rememberLocale(): Locale = LocalContext.current.resources.configuration.locales[0]

private val bengaliDigits = "০১২৩৪৫৬৭৮৯"

/** Converts Bengali numerals to ASCII so numeric fields can parse them. */
fun normalizeDigits(text: String): String =
    text.map { c -> val i = bengaliDigits.indexOf(c); if (i >= 0) '0' + i else c }.joinToString("")
