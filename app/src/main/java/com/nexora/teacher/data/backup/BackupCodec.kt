package com.nexora.teacher.data.backup

import com.nexora.teacher.data.local.*
import org.json.JSONArray
import org.json.JSONObject
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

data class BackupData(
    val teacherName: String,
    val classes: List<ClassEntity>,
    val students: List<StudentEntity>,
    val attendance: List<AttendanceEntity>,
    val payments: List<PaymentEntity>
)

object BackupCodec {
    private val magic = "NXT1".toByteArray()

    private fun cipher(mode: Int, password: String, salt: ByteArray, iv: ByteArray): Cipher {
        val spec = PBEKeySpec(password.toCharArray(), salt, 310_000, 256)
        val key = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        return Cipher.getInstance("AES/GCM/NoPadding").apply {
            init(mode, SecretKeySpec(key, "AES"), GCMParameterSpec(128, iv))
        }
    }

    private fun <T> array(items: List<T>, map: JSONObject.(T) -> Unit) =
        JSONArray(items.map { JSONObject().apply { map(it) } })

    private fun <T> JSONObject.list(key: String, map: JSONObject.() -> T): List<T> {
        val a = getJSONArray(key)
        return List(a.length()) { a.getJSONObject(it).map() }
    }

    fun encode(data: BackupData, password: String): ByteArray {
        val json = JSONObject()
            .put("teacherName", data.teacherName)
            .put("classes", array(data.classes) { put("id", it.id).put("name", it.name) })
            .put("students", array(data.students) {
                put("id", it.id).put("name", it.name).put("roll", it.roll).put("classId", it.classId)
                    .put("phone", it.phone.orEmpty()).put("payable", it.totalPayablePaisa)
            })
            .put("attendance", array(data.attendance) {
                put("id", it.id).put("studentId", it.studentId).put("classId", it.classId)
                    .put("date", it.date).put("status", it.status.name)
            })
            .put("payments", array(data.payments) {
                put("id", it.id).put("studentId", it.studentId).put("amount", it.amountPaisa)
                    .put("date", it.date).put("method", it.method.name)
                    .put("description", it.description).put("deleted", it.deleted)
            })
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val iv = ByteArray(12).also { SecureRandom().nextBytes(it) }
        val body = cipher(Cipher.ENCRYPT_MODE, password, salt, iv).doFinal(json.toString().toByteArray())
        return magic + salt + iv + body
    }

    /** Throws if the file is damaged, the password is wrong, or the records are invalid. */
    fun decode(bytes: ByteArray, password: String): BackupData {
        require(bytes.size > 48 && bytes.copyOfRange(0, 4).contentEquals(magic)) { "Not a backup file" }
        val plain = cipher(Cipher.DECRYPT_MODE, password, bytes.copyOfRange(4, 20), bytes.copyOfRange(20, 32))
            .doFinal(bytes.copyOfRange(32, bytes.size))
        val j = JSONObject(String(plain))
        val data = BackupData(
            j.getString("teacherName"),
            j.list("classes") { ClassEntity(getLong("id"), getString("name")) },
            j.list("students") {
                StudentEntity(getLong("id"), getString("name"), getInt("roll"), getLong("classId"),
                    getString("phone").ifEmpty { null }, getLong("payable"))
            },
            j.list("attendance") {
                AttendanceEntity(getLong("id"), getLong("studentId"), getLong("classId"),
                    getString("date"), AttendanceStatus.valueOf(getString("status")))
            },
            j.list("payments") {
                PaymentEntity(getLong("id"), getLong("studentId"), getLong("amount"), getString("date"),
                    PaymentMethod.valueOf(getString("method")), getString("description"), getBoolean("deleted"))
            }
        )
        validate(data)
        return data
    }

    fun validate(d: BackupData) {
        val classes = d.classes.map { it.id }.toSet()
        val students = d.students.map { it.id }.toSet()
        require(d.students.all { it.classId in classes && it.roll > 0 && it.totalPayablePaisa >= 0 })
        require(d.attendance.all { it.studentId in students && it.classId in classes })
        require(d.payments.all { it.studentId in students && it.amountPaisa > 0 })
    }
}
