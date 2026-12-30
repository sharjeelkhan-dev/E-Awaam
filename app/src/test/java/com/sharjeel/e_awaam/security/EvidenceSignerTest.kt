package com.sharjeel.e_awaam.security

import com.sharjeel.e_awaam.domain.model.EvidenceItemModel
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class EvidenceSignerTest {

    private lateinit var signer: EvidenceSigner

    @Before
    fun setUp() {
        signer = EvidenceSigner()
    }

    @Test
    fun `EvidenceSigner can be instantiated`() {
        assertNotNull("EvidenceSigner should be instantiable", signer)
    }

    @Test
    fun `sha256 produces 32-byte hash`() {
        val data = "test data for hashing".toByteArray(Charsets.UTF_8)
        val hash = signer.sha256(data)

        assertEquals("SHA-256 hash should be 32 bytes", 32, hash.size)
    }

    @Test
    fun `hexToBytes and bytesToHex are inverses`() {
        val original = "Test inverse hex operation".toByteArray(Charsets.UTF_8)
        val hashed = signer.sha256(original)
        val hex = signer.bytesToHex(hashed)
        val backToBytes = signer.hexToBytes(hex)

        assertArrayEquals("bytes should be preserved through hex round-trip", hashed, backToBytes)
    }

    @Test
    fun `computeItemHash includes all components`() {
        val prevHash = "0".repeat(64)
        val mediaHash = signer.sha256("media content".toByteArray(Charsets.UTF_8))
        val mediaHashHex = signer.bytesToHex(mediaHash)

        val itemHash = signer.computeItemHash(
            prevHashHex = prevHash,
            mediaSha256Hex = mediaHashHex,
            seq = 1,
            deviceTimeMs = 1_700_000_000_000L,
            lat = 31.5204,
            lon = 74.3587
        )

        assertNotNull("item hash should not be null", itemHash)
        assertEquals("item hash should be 32 bytes for SHA-256", 32, itemHash.size)
    }

    @Test
    fun `signAndVerifyItemSignature round trip`() {
        val testHash = ByteArray(32) { it.toByte() }

        val signatureHex = signer.signItem(testHash)
        assertNotNull("signature should not be null", signatureHex)

        val isValid = signer.verifyItemSignature(testHash, signatureHex)
        assertTrue("signature should be valid for own signature", isValid)
    }

    @Test
    fun `verifyItemSignature with invalid signature returns false`() {
        val testHash = ByteArray(32) { it.toByte() }

        val fakeSignature = "f".repeat(48)
        val isValid = signer.verifyItemSignature(testHash, fakeSignature)
        assertFalse("fake signature should not be valid", isValid)
    }

    @Test
    fun `computeMerkleRoot with single hash`() {
        val singleHash = signer.sha256("single entry".toByteArray(Charsets.UTF_8))
        val root = signer.computeMerkleRoot(listOf(singleHash))

        assertNotNull("merkle root should not be null", root)
        assertArrayEquals("merkle root of single item should be the hash itself", singleHash, root)
    }

    @Test
    fun `computeMerkleRoot with multiple hashes`() {
        val hash1 = signer.sha256("entry one".toByteArray(Charsets.UTF_8))
        val hash2 = signer.sha256("entry two".toByteArray(Charsets.UTF_8))
        val hash3 = signer.sha256("entry three".toByteArray(Charsets.UTF_8))

        val root = signer.computeMerkleRoot(listOf(hash1, hash2, hash3))

        assertNotNull("merkle root of multiple items should not be null", root)
        assertEquals("merkle root should be 32 bytes", 32, root.size)
    }

    @Test
    fun `EvidenceItemModel data class operations`() {
        val item = EvidenceItemModel(
            itemId = "item_1",
            caseId = "case_1",
            seq = 1,
            mediaSha256Hex = "abc123def456",
            lat = 31.5204,
            lon = 74.3587,
            deviceTimeMs = 1_700_000_000_000L,
            prevHashHex = "0".repeat(64),
            signatureHex = "sig123"
        )

        assertEquals("itemId should match", "item_1", item.itemId)
        assertEquals("caseId should match", "case_1", item.caseId)
        assertEquals("seq should be 1", 1, item.seq)
        assertTrue("mediaSha256Hex should not be empty", item.mediaSha256Hex.isNotEmpty())
        assertEquals(31.5204, requireNotNull(item.lat), 0.0001)
        assertEquals(74.3587, requireNotNull(item.lon), 0.0001)
        assertEquals(1_700_000_000_000L, item.deviceTimeMs)
        assertEquals("0".repeat(64), item.prevHashHex)
        assertEquals("sig123", item.signatureHex)
    }
}