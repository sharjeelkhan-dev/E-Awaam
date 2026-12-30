package com.sharjeel.e_awaam.security

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import java.security.MessageDigest
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

class KeystoreManagerTest {

    private lateinit var manager: KeystoreManager

    private val fakeCryptoProvider = object : KeystoreManager.CryptoProvider {
        private val key = SecretKeySpec(ByteArray(32) { (it + 1).toByte() }, "AES")

        override fun encrypt(plainBytes: ByteArray): Pair<ByteArray, ByteArray> {
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.ENCRYPT_MODE, key)
            return Pair(cipher.doFinal(plainBytes), cipher.iv)
        }

        override fun decrypt(cipherBytes: ByteArray, iv: ByteArray): ByteArray {
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, iv))
            return cipher.doFinal(cipherBytes)
        }
    }

    @Before
    fun setUp() {
        manager = KeystoreManager(fakeCryptoProvider)
    }

    @Test
    fun `KeystoreManager can be instantiated`() {
        assertNotNull("KeystoreManager should be instantiable", manager)
    }

    @Test
    fun `encrypt decrypt round trip`() = runTest {
        val plainText = "test sensitive data"
        val (cipherText, iv) = manager.encrypt(plainText)

        assertNotNull("cipher text should not be null", cipherText)
        assertNotNull("iv should not be null", iv)
        assertFalse(
            "cipher text should differ from plaintext",
            cipherText.contentEquals(plainText.toByteArray(Charsets.UTF_8))
        )

        val decrypted = manager.decrypt(cipherText, iv)
        assertEquals("decrypted text should match original", plainText, decrypted)
    }

    @Test
    fun `SHA-256 hash computation`() {
        val digest = MessageDigest.getInstance("SHA-256")
        val input = "test data".toByteArray(Charsets.UTF_8)
        val hash = digest.digest(input)

        assertEquals("SHA-256 hash should be 32 bytes", 32, hash.size)
    }

    @Test
    fun `hex conversion is deterministic`() {
        val signer = EvidenceSigner()
        val original = "Hello World".toByteArray(Charsets.UTF_8)
        val hashed = signer.sha256(original)
        val hex = signer.bytesToHex(hashed)
        val roundTripped = signer.hexToBytes(hex)
        assertArrayEquals("hash bytes should be preserved through hex round-trip", hashed, roundTripped)
    }
}