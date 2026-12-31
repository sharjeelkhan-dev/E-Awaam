package com.sharjeel.e_awaam.security

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

class KeystoreManager internal constructor(
    private val cryptoProvider: CryptoProvider
) {

    constructor() : this(AndroidKeystoreCryptoProvider())

    internal interface CryptoProvider {
        fun encrypt(plainBytes: ByteArray): Pair<ByteArray, ByteArray>
        fun decrypt(cipherBytes: ByteArray, iv: ByteArray): ByteArray
    }

    private class AndroidKeystoreCryptoProvider : CryptoProvider {
        private fun getOrCreateSecretKey(): SecretKey {
            val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
            if (keyStore.containsAlias(KEY_ALIAS)) {
                val entry = keyStore.getEntry(KEY_ALIAS, null) as? KeyStore.SecretKeyEntry
                if (entry != null) {
                    return entry.secretKey
                }
            }
            val keyGenerator = KeyGenerator.getInstance(
                KeyProperties.KEY_ALGORITHM_AES,
                ANDROID_KEYSTORE
            )
            val spec = KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
            keyGenerator.init(spec)
            return keyGenerator.generateKey()
        }
        override fun encrypt(plainBytes: ByteArray): Pair<ByteArray, ByteArray> {
            val secretKey = getOrCreateSecretKey()
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, secretKey)
            return Pair(cipher.doFinal(plainBytes), cipher.iv)
        }
        override fun decrypt(cipherBytes: ByteArray, iv: ByteArray): ByteArray {
            val secretKey = getOrCreateSecretKey()
            val cipher = Cipher.getInstance(TRANSFORMATION)
            val spec = GCMParameterSpec(GCM_TAG_LENGTH, iv)
            cipher.init(Cipher.DECRYPT_MODE, secretKey, spec)
            return cipher.doFinal(cipherBytes)
        }
    }
    companion object {
        private const val ANDROID_KEYSTORE = "AndroidKeyStore"
        //noinspection SpellCheckingInspection
        private const val KEY_ALIAS = "EAwaamVaultSecretKey"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val GCM_TAG_LENGTH = 128
    }
    fun encrypt(plainText: String): Pair<ByteArray, ByteArray> {
        return cryptoProvider.encrypt(plainText.toByteArray(Charsets.UTF_8))
    }
    fun decrypt(cipherText: ByteArray, iv: ByteArray): String {
        val plainBytes = cryptoProvider.decrypt(cipherText, iv)
        return String(plainBytes, Charsets.UTF_8)
    }
}