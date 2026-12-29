package com.silkreverie.app.data

import android.content.Context
import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom

/**
 * 单账户本地演示仓库。
 *
 * 只保存用户名、随机盐与 SHA-256 摘要，不保存明文密码；再次注册会替换旧账户。
 * 该实现用于课程流程演示，不等同于服务端认证或生产级密码方案。
 */
class UserStore(context: Context) {
    private val preferences = context.applicationContext.getSharedPreferences(
        PREFERENCES_NAME,
        Context.MODE_PRIVATE
    )

    fun isRegistered(): Boolean =
        !preferences.getString(KEY_USERNAME, null).isNullOrEmpty() &&
            preferences.contains(KEY_SALT) &&
            preferences.contains(KEY_DIGEST)

    fun register(username: String, password: String) {
        val salt = ByteArray(SALT_BYTES).also(SecureRandom()::nextBytes)
        preferences.edit()
            .putString(KEY_USERNAME, username)
            .putString(KEY_SALT, encode(salt))
            .putString(KEY_DIGEST, encode(digest(password, salt)))
            .apply()
    }

    fun checkCredentials(username: String, password: String): Boolean {
        val storedName = preferences.getString(KEY_USERNAME, null) ?: return false
        val salt = decode(preferences.getString(KEY_SALT, null)) ?: return false
        val expected = decode(preferences.getString(KEY_DIGEST, null)) ?: return false
        val actual = digest(password, salt)
        return storedName == username && MessageDigest.isEqual(expected, actual)
    }

    private fun digest(password: String, salt: ByteArray): ByteArray {
        val digest = MessageDigest.getInstance("SHA-256")
        digest.update(salt)
        return digest.digest(password.toByteArray(Charsets.UTF_8))
    }

    private fun encode(value: ByteArray): String = Base64.encodeToString(value, Base64.NO_WRAP)

    private fun decode(value: String?): ByteArray? = try {
        value?.let { Base64.decode(it, Base64.NO_WRAP) }
    } catch (_: IllegalArgumentException) {
        null
    }

    companion object {
        const val PREFERENCES_NAME = "silk_local_account"
        private const val KEY_USERNAME = "username"
        private const val KEY_SALT = "salt"
        private const val KEY_DIGEST = "digest"
        private const val SALT_BYTES = 16
    }
}
