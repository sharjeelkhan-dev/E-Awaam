package com.sharjeel.e_awaam.security

import java.nio.ByteBuffer
import java.security.KeyPair
import java.security.KeyPairGenerator
import java.security.MessageDigest
import java.security.Signature

class EvidenceSigner {

    private val keyPair: KeyPair by lazy {
        val kpg = KeyPairGenerator.getInstance("EC")
        kpg.initialize(256)
        kpg.generateKeyPair()
    }

    fun sha256(data: ByteArray): ByteArray {
        val digest = MessageDigest.getInstance("SHA-256")
        return digest.digest(data)
    }

    fun hexToBytes(hex: String): ByteArray {
        val len = hex.length
        val data = ByteArray(len / 2)
        var i = 0
        while (i < len) {
            data[i / 2] = ((Character.digit(hex[i], 16) shl 4) + Character.digit(hex[i + 1], 16)).toByte()
            i += 2
        }
        return data
    }

    fun bytesToHex(bytes: ByteArray): String {
        val sb = StringBuilder()
        for (b in bytes) {
            sb.append(String.format("%02x", b))
        }
        return sb.toString()
    }

    fun computeItemHash(
        prevHashHex: String,
        mediaSha256Hex: String,
        seq: Int,
        deviceTimeMs: Long,
        lat: Double?,
        lon: Double?
    ): ByteArray {
        val prevBytes = hexToBytes(prevHashHex.ifEmpty { "0000000000000000000000000000000000000000000000000000000000000000" })
        val mediaBytes = hexToBytes(mediaSha256Hex)
        val buffer = ByteBuffer.allocate(prevBytes.size + mediaBytes.size + 4 + 8 + 8 + 8)
        buffer.put(prevBytes)
        buffer.put(mediaBytes)
        buffer.putInt(seq)
        buffer.putLong(deviceTimeMs)
        buffer.putDouble(lat ?: 0.0)
        buffer.putDouble(lon ?: 0.0)
        return sha256(buffer.array())
    }

    fun signItem(itemHash: ByteArray): String {
        val signature = Signature.getInstance("SHA256withECDSA")
        signature.initSign(keyPair.private)
        signature.update(itemHash)
        return bytesToHex(signature.sign())
    }

    fun verifyItemSignature(itemHash: ByteArray, signatureHex: String): Boolean {
        return try {
            val signature = Signature.getInstance("SHA256withECDSA")
            signature.initVerify(keyPair.public)
            signature.update(itemHash)
            signature.verify(hexToBytes(signatureHex))
        } catch (e: Exception) {
            false
        }
    }

    fun computeMerkleRoot(hashes: List<ByteArray>): ByteArray {
        if (hashes.isEmpty()) return ByteArray(32)
        var currentLevel = hashes
        while (currentLevel.size > 1) {
            val nextLevel = mutableListOf<ByteArray>()
            var i = 0
            while (i < currentLevel.size) {
                if (i + 1 < currentLevel.size) {
                    val combined = currentLevel[i] + currentLevel[i + 1]
                    nextLevel.add(sha256(combined))
                } else {
                    val combined = currentLevel[i] + currentLevel[i]
                    nextLevel.add(sha256(combined))
                }
                i += 2
            }
            currentLevel = nextLevel
        }
        return currentLevel[0]
    }
}
