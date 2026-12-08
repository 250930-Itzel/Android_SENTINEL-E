package com.example.sentinel_e.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/** Local account storage. Passwords are salted and hashed; they are never persisted as plain text. */
class UserDatabase(context: Context) : SQLiteOpenHelper(context, "sentinele_users.db", null, 2) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE users (id INTEGER PRIMARY KEY AUTOINCREMENT, username TEXT NOT NULL COLLATE NOCASE UNIQUE, email TEXT NOT NULL, phone TEXT NOT NULL, salt BLOB NOT NULL, password_hash BLOB NOT NULL, curp TEXT NOT NULL UNIQUE, birth_date TEXT NOT NULL, given_names TEXT NOT NULL, paternal_surname TEXT NOT NULL, maternal_surname TEXT NOT NULL)")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE users ADD COLUMN curp TEXT NOT NULL DEFAULT ''")
            db.execSQL("ALTER TABLE users ADD COLUMN birth_date TEXT NOT NULL DEFAULT ''")
            db.execSQL("ALTER TABLE users ADD COLUMN given_names TEXT NOT NULL DEFAULT ''")
            db.execSQL("ALTER TABLE users ADD COLUMN paternal_surname TEXT NOT NULL DEFAULT ''")
            db.execSQL("ALTER TABLE users ADD COLUMN maternal_surname TEXT NOT NULL DEFAULT ''")
            db.execSQL("CREATE UNIQUE INDEX users_curp_unique ON users(curp) WHERE curp != ''")
        }
    }

    fun register(username: String, password: String, email: String, phone: String, curp: String, birthDate: String, givenNames: String, paternalSurname: String, maternalSurname: String): Boolean {
        val salt = ByteArray(16).also(SecureRandom()::nextBytes)
        val values = ContentValues().apply {
            put("username", username.trim())
            put("email", email.trim())
            put("phone", phone.trim())
            put("salt", salt)
            put("password_hash", derive(password, salt))
            put("curp", curp.trim().uppercase())
            put("birth_date", birthDate.trim())
            put("given_names", givenNames.trim())
            put("paternal_surname", paternalSurname.trim())
            put("maternal_surname", maternalSurname.trim())
        }
        return writableDatabase.insert("users", null, values) != -1L
    }

    fun isUsernameTaken(username: String): Boolean =
        readableDatabase.query("users", arrayOf("id"), "username = ?", arrayOf(username.trim()), null, null, null).use { it.moveToFirst() }

    fun isCurpTaken(curp: String): Boolean =
        readableDatabase.query("users", arrayOf("id"), "curp = ?", arrayOf(curp.trim().uppercase()), null, null, null).use { it.moveToFirst() }

    fun findUserIdByEmail(email: String): Long? =
        readableDatabase.query("users", arrayOf("id"), "email = ? COLLATE NOCASE", arrayOf(email.trim()), null, null, null).use { cursor ->
            if (cursor.moveToFirst()) cursor.getLong(0) else null
        }

    fun findUserIdByPhone(phone: String): Long? {
        val digits = phone.filter(Char::isDigit)
        if (digits.isEmpty()) return null
        readableDatabase.query("users", arrayOf("id", "phone"), null, null, null, null, null).use { cursor ->
            while (cursor.moveToNext()) {
                if (cursor.getString(1).filter(Char::isDigit) == digits) return cursor.getLong(0)
            }
        }
        return null
    }

    fun updatePassword(userId: Long, password: String): Boolean {
        val salt = ByteArray(16).also(SecureRandom()::nextBytes)
        val values = ContentValues().apply {
            put("salt", salt)
            put("password_hash", derive(password, salt))
        }
        return writableDatabase.update("users", values, "id = ?", arrayOf(userId.toString())) == 1
    }

    fun authenticate(username: String, password: String): Boolean {
        readableDatabase.query("users", arrayOf("salt", "password_hash"), "username = ?", arrayOf(username.trim()), null, null, null).use { cursor ->
            if (!cursor.moveToFirst()) return false
            val actual = derive(password, cursor.getBlob(0))
            return MessageDigest.isEqual(actual, cursor.getBlob(1))
        }
    }

    private fun derive(password: String, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(password.toCharArray(), salt, 210_000, 256)
        return try { SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded }
        finally { spec.clearPassword() }
    }
}
