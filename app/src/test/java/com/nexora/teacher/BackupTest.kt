package com.nexora.teacher

import com.nexora.teacher.data.backup.BackupCodec
import com.nexora.teacher.data.backup.BackupData
import com.nexora.teacher.data.local.*
import org.junit.Assert.assertEquals
import org.junit.Test

class BackupTest {
    private val data = BackupData("T", listOf(ClassEntity(1, "Six")),
        listOf(StudentEntity(1, "রাফি", 1, 1)), emptyList(), emptyList())

    @Test fun roundTrip() =
        assertEquals(data, BackupCodec.decode(BackupCodec.encode(data, "password1"), "password1"))

    @Test(expected = Exception::class)
    fun wrongPassword() { BackupCodec.decode(BackupCodec.encode(data, "password1"), "password2") }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsOrphan() = BackupCodec.validate(data.copy(classes = emptyList()))
}
