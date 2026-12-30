package com.nexora.teacher

import com.nexora.teacher.security.Pin
import org.junit.Assert.*
import org.junit.Test

class PinTest {
    @Test fun verifies() {
        val salt = Pin.newSalt()
        val hash = Pin.hash("1234", salt)
        assertTrue(Pin.verify("1234", salt, hash))
        assertFalse(Pin.verify("4321", salt, hash))
        assertFalse(Pin.valid("12a4"))
    }
}
