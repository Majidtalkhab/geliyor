package com.example.data.local

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import com.example.data.model.CachedSiteAccountSnapshot
import com.example.data.model.LastViewedCourseRecord
import com.example.data.model.SiteAuthSession
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.io.File
import java.security.KeyStore
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

interface SessionCipher {
    fun encrypt(plainBytes: ByteArray): ByteArray
    fun decrypt(encryptedBlob: ByteArray): ByteArray
}

class AndroidKeystoreSessionCipher(
    private val keyAlias: String = DEFAULT_KEY_ALIAS,
) : SessionCipher {

    override fun encrypt(plainBytes: ByteArray): ByteArray {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateSecretKey())
        val iv = cipher.iv
        val cipherBytes = cipher.doFinal(plainBytes)
        return ByteArray(1 + iv.size + cipherBytes.size).apply {
            this[0] = iv.size.toByte()
            System.arraycopy(iv, 0, this, 1, iv.size)
            System.arraycopy(cipherBytes, 0, this, 1 + iv.size, cipherBytes.size)
        }
    }

    override fun decrypt(encryptedBlob: ByteArray): ByteArray {
        if (encryptedBlob.size < 16) error("Corrupted encrypted session blob")
        val ivLen = encryptedBlob[0].toInt() and 0xFF
        if (ivLen !in 12..16 || encryptedBlob.size <= 1 + ivLen) {
            error("Invalid GCM IV length")
        }
        val iv = encryptedBlob.copyOfRange(1, 1 + ivLen)
        val cipherBytes = encryptedBlob.copyOfRange(1 + ivLen, encryptedBlob.size)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, getOrCreateSecretKey(), GCMParameterSpec(GCM_TAG_BITS, iv))
        return cipher.doFinal(cipherBytes)
    }

    private fun getOrCreateSecretKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        val existing = keyStore.getKey(keyAlias, null) as? SecretKey
        if (existing != null) return existing

        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        val spec = KeyGenParameterSpec.Builder(
            keyAlias,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .setRandomizedEncryptionRequired(true)
            .build()
        generator.init(spec)
        return generator.generateKey()
    }

    private companion object {
        const val ANDROID_KEYSTORE = "AndroidKeyStore"
        const val DEFAULT_KEY_ALIAS = "geliyor_site_session_aes256_v1"
        const val TRANSFORMATION = "AES/GCM/NoPadding"
        const val GCM_TAG_BITS = 128
    }
}

class SecureSessionStorage(
    context: Context,
    private val cipher: SessionCipher = AndroidKeystoreSessionCipher(),
) {
    private val appContext = context.applicationContext
    private val sessionFile = File(appContext.filesDir, "geliyor_secure_auth.bin")
    private val cacheDir = File(appContext.filesDir, "geliyor_account_cache").apply { mkdirs() }
    private val snapshotFile = File(cacheDir, "account_snapshot.json")

    private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
    private val sessionAdapter = moshi.adapter(SiteAuthSession::class.java)
    private val snapshotAdapter = moshi.adapter(CachedSiteAccountSnapshot::class.java)

    @Synchronized
    fun saveSession(session: SiteAuthSession) {
        val jsonBytes = sessionAdapter.toJson(session).toByteArray(Charsets.UTF_8)
        val encrypted = cipher.encrypt(jsonBytes)
        sessionFile.writeBytes(encrypted)
    }

    @Synchronized
    fun readSession(): SiteAuthSession? {
        if (!sessionFile.exists()) return null
        return runCatching {
            val encrypted = sessionFile.readBytes()
            val plain = cipher.decrypt(encrypted).toString(Charsets.UTF_8)
            sessionAdapter.fromJson(plain)
        }.onFailure {
            // Corrupted or unrecoverable keystore entry: clear rather than crash or trust corrupt tokens
            runCatching { sessionFile.delete() }
        }.getOrNull()
    }

    @Synchronized
    fun saveAccountSnapshot(snapshot: CachedSiteAccountSnapshot) {
        runCatching {
            if (!cacheDir.exists()) cacheDir.mkdirs()
            val bytes = snapshotAdapter.toJson(snapshot).toByteArray(Charsets.UTF_8)
            val encrypted = cipher.encrypt(bytes)
            snapshotFile.writeBytes(encrypted)
        }
    }

    @Synchronized
    fun readAccountSnapshot(): CachedSiteAccountSnapshot? {
        if (!snapshotFile.exists()) return null
        return runCatching {
            val plain = cipher.decrypt(snapshotFile.readBytes()).toString(Charsets.UTF_8)
            snapshotAdapter.fromJson(plain)
        }.getOrNull()
    }

    @Synchronized
    fun toggleFavoriteCourse(courseId: String): Set<String> {
        val current = readAccountSnapshot() ?: return emptySet()
        val updatedFavs = if (courseId in current.favoriteCourseIds) {
            current.favoriteCourseIds - courseId
        } else {
            current.favoriteCourseIds + courseId
        }
        val updatedCourses = current.courses.map {
            it.copy(isFavorite = it.courseId in updatedFavs)
        }
        saveAccountSnapshot(current.copy(courses = updatedCourses, favoriteCourseIds = updatedFavs))
        return updatedFavs
    }

    @Synchronized
    fun recordLastViewedCourse(courseId: String, title: String, courseUrl: String): LastViewedCourseRecord? {
        if (courseUrl.isBlank() || title.isBlank()) return null
        val record = LastViewedCourseRecord(
            courseId = courseId,
            title = title,
            courseUrl = courseUrl,
            viewedAtMillis = System.currentTimeMillis(),
        )
        val current = readAccountSnapshot()
        if (current != null) {
            saveAccountSnapshot(current.copy(lastViewedCourse = record))
        }
        return record
    }

    @Synchronized
    fun clearAll() {
        runCatching {
            if (sessionFile.exists()) {
                // Overwrite bytes before deleting
                val zeros = ByteArray(sessionFile.length().toInt().coerceAtMost(4096))
                SecureRandom().nextBytes(zeros)
                sessionFile.writeBytes(zeros)
                sessionFile.delete()
            }
        }
        runCatching { snapshotFile.delete() }
        runCatching { cacheDir.deleteRecursively() }
    }
}
