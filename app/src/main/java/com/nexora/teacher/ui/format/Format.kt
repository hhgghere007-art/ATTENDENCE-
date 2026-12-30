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

private val bengaliDigits = "০১২৩৪৫৬৭৮৯"

/** Locale used for month names and date shapes. */
private fun dateLocale(): Locale = Lang.locale()

/**
 * Numbers use fixed English symbols so grouping is always `1,500`; digits are
 * converted to Bengali numerals afterwards when the UI is in Bengali.
 */
private fun decimalFormat(minFraction: Int, maxFraction: Int): DecimalFormat {
    val symbols = DecimalFormatSymbols(Locale.ENGLISH)
    return DecimalFormat("#,##0", symbols).apply {
        minimumFractionDigits = minFraction
        maximumFractionDigits = maxFraction
        isGroupingUsed = true
    }
}

private fun withBengaliDigits(text: String): String =
    if (!Lang.bengali) text
    else text.map { c -> val i = bengaliDigits.indexOf(c); if (i >= 0) '0' + i else c }.joinToString("")

/** Localized number (Bengali numerals when the UI is in Bengali). */
fun formatNumber(value: Number, decimals: Int = 0): String =
    withBengaliDigits(decimalFormat(decimals, decimals).format(value))

fun formatMoney(paisa: Long): String {
    val amount = BigDecimal(paisa).movePointLeft(2)
    val decimals = if (amount.scale() > 0 && amount.stripTrailingZeros().scale() > 0) 2 else 0
    return "৳" + withBengaliDigits(decimalFormat(decimals, 2).format(amount))
}

/** Plain ASCII form for documents and spreadsheets. */
fun formatPlainMoney(paisa: Long): String =
    decimalFormat(0, 2).format(BigDecimal(paisa).movePointLeft(2))

fun formatPercent(value: Double): String = withBengaliDigits("%.0f%%".format(value))

private fun dateFormatter(pattern: String, locale: Locale): DateTimeFormatter =
    DateTimeFormatter.ofPattern(pattern, locale)

/** Formats a yyyy-MM-dd database date for display in the active language. */
fun formatDate(iso: String): String = runCatching {
    val date = LocalDate.parse(iso)
    val pattern = if (Lang.bengali) "d MMMM yyyy" else "d MMM yyyy"
    date.format(dateFormatter(pattern, dateLocale()))
}.getOrDefault(iso)

fun formatShortDate(iso: String): String = runCatching {
    LocalDate.parse(iso).format(dateFormatter("d MMM", dateLocale()))
}.getOrDefault(iso)

fun formatMonth(isoYearMonth: String): String = runCatching {
    YearMonth.parse(isoYearMonth).format(dateFormatter("MMMM yyyy", dateLocale()))
}.getOrDefault(isoYearMonth)

fun formatToday(): String = LocalDate.now().let { date ->
    val pattern = if (Lang.bengali) "EEEE, d MMMM yyyy" else "EEEE, d MMM yyyy"
    date.format(dateFormatter(pattern, dateLocale()))
}

@Composable
fun rememberLocale(): Locale = LocalContext.current.resources.configuration.locales[0]

/** Converts Bengali numerals to ASCII so numeric fields can parse them. */
fun normalizeDigits(text: String): String =
    text.map { c -> val i = bengaliDigits.indexOf(c); if (i >= 0) '0' + i else c }.joinToString("")
