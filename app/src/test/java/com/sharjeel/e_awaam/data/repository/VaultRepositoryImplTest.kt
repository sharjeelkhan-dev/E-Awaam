package com.sharjeel.e_awaam.data.repository

import app.cash.turbine.test
import com.sharjeel.e_awaam.data.local.VaultItemEntity
import com.sharjeel.e_awaam.data.local.dao.VaultDao
import com.sharjeel.e_awaam.domain.model.VaultItem
import com.sharjeel.e_awaam.security.KeystoreManager
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test

class VaultRepositoryImplTest {

    private lateinit var vaultDao: VaultDao
    private lateinit var keystoreManager: KeystoreManager
    private lateinit var repository: VaultRepositoryImpl

    private val sampleBlobHex = "0".repeat(64)
    private val sampleIvHex = "0".repeat(16)
    private val sampleCreatedAtMs = 1_700_000_000_000L

    @Before
    fun setUp() {
        vaultDao = mockk(relaxed = true)
        keystoreManager = mockk(relaxed = true)
        repository = VaultRepositoryImpl(vaultDao, keystoreManager)
    }

    @Test
    fun `getVaultItems returns Flow of VaultItems`() = runTest {
        val entity = VaultItemEntity(
            id = "vault_1",
            title = "CNIC Copy",
            category = "CNIC",
            encryptedBlobHex = sampleBlobHex,
            ivHex = sampleIvHex,
            createdAtMs = sampleCreatedAtMs
        )
        every { vaultDao.getAllVaultItems() } returns flowOf(listOf(entity))

        repository.getVaultItems().test {
            val items = awaitItem()
            assertEquals(1, items.size)
            assertEquals("vault_1", items.first().id)
            assertEquals("CNIC Copy", items.first().title)
            assertEquals("CNIC", items.first().category)
            assertEquals(sampleBlobHex, items.first().encryptedBlobHex)
            assertEquals(sampleIvHex, items.first().ivHex)
            assertEquals(sampleCreatedAtMs, items.first().createdAtMs)
            awaitComplete()
        }
    }

    @Test
    fun `addVaultItem encrypts and stores`() = runTest {
        every { keystoreManager.encrypt(any()) } returns Pair(
            byteArrayOf(0, 1, 2, 3),
            byteArrayOf(0, 0, 0, 0, 0, 0, 0, 0)
        )
        coEvery { vaultDao.insertItem(any()) } returns Unit

        repository.addVaultItem("Test Title", "CNIC", "secret data")

        coVerify(exactly = 1) { keystoreManager.encrypt("secret data") }
        coVerify(exactly = 1) {
            vaultDao.insertItem(
                match { entity ->
                    entity.title == "Test Title" &&
                            entity.category == "CNIC" &&
                            entity.encryptedBlobHex.isNotBlank() &&
                            entity.ivHex.isNotBlank()
                }
            )
        }
    }

    @Test
    fun `decryptVaultItem decrypts correctly`() = runTest {
        every { keystoreManager.decrypt(any(), any()) } returns "decrypted content"

        val item = VaultItem(
            id = "vault_1",
            title = "Test",
            category = "Document",
            encryptedBlobHex = sampleBlobHex,
            ivHex = sampleIvHex,
            createdAtMs = sampleCreatedAtMs
        )

        val result = repository.decryptVaultItem(item)

        assertNotNull(result)
        assertEquals("decrypted content", result)
        coVerify(exactly = 1) { keystoreManager.decrypt(any(), any()) }
    }

    @Test
    fun `deleteVaultItem deletes entry`() = runTest {
        coEvery { vaultDao.deleteItem("vault_1") } returns Unit

        repository.deleteVaultItem("vault_1")

        coVerify(exactly = 1) { vaultDao.deleteItem("vault_1") }
    }
}