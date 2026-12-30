package com.nexora.teacher

import com.nexora.teacher.domain.Money
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MoneyTest {
    @Test fun parses() {
        assertEquals(150050L, Money.parse("1500.5"))
        assertEquals("1500.50", Money.plain(150050))
    }
    @Test fun rejects() {
        assertNull(Money.parse("-1"))
        assertNull(Money.parse("1.234"))
        assertNull(Money.parse("abc"))
    }
}
