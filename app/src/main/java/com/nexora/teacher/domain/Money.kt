package com.nexora.teacher.domain

object Money {
    private val pattern = Regex("[0-9]{1,10}(\\.[0-9]{1,2})?")

    /** Taka text to paisa; null if negative or malformed. */
    fun parse(text: String): Long? = text.trim().takeIf { pattern.matches(it) }
        ?.toBigDecimal()?.movePointRight(2)?.longValueExact()

    fun plain(paisa: Long): String = paisa.toBigDecimal().movePointLeft(2).toPlainString()

    /** Grouped display form, e.g. ৳1,500. */
    fun format(paisa: Long): String = "৳" + grouped(plain(paisa))

    private fun grouped(text: String): String {
        val parts = text.split('.')
        val whole = parts[0].reversed().chunked(3).joinToString(",").reversed()
        return if (parts.size > 1) "$whole.${parts[1]}" else whole
    }
}
