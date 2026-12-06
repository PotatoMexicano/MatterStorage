package com.example.matterstorage.security

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.security.SecureRandom
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DatabasePassphrase @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val file: File
        get() = File(context.filesDir, "db_key.bin")

    fun get(): ByteArray {
        if (file.exists()) {
            return KeyManager.decrypt(file.readBytes())
        }

        val passphrase = ByteArray(32).also { SecureRandom().nextBytes(it) }
        file.writeBytes(KeyManager.encrypt(passphrase))
        return passphrase
    }
}