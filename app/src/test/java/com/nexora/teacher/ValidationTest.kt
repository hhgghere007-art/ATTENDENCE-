package com.nexora.teacher

import com.nexora.teacher.domain.Validation
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ValidationTest {
    @Test fun validStudent() = assertNull(Validation.student("Rafi", "1", 1L, ""))
    @Test fun invalidStudent() {
        assertNotNull(Validation.student(" ", "1", 1L, ""))
        assertNotNull(Validation.student("Rafi", "0", 1L, ""))
        assertNotNull(Validation.student("Rafi", "1", null, ""))
        assertNotNull(Validation.student("Rafi", "1", 1L, "abc"))
    }
}
