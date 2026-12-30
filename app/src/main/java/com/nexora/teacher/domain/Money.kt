package com.nexora.teacher.domain

object Money {
    private val pattern = Regex("[0-9]{1,10}(\\.[0-9]{1,2})?")

    /** Taka text to paisa; null if negative or malformed. */
    fun parse(text: String): Long? = text.trim().takeIf { pattern.matches(it) }
        ?.toBigDecimal()?.movePointRight(2)?.longValueExact()

    fun plain(paisa: Long): String = paisa.toBigDecimal().movePointLeft(2).toPlainString()
    fun format(paisa: Long): String = "৳" + plain(paisa)
}
