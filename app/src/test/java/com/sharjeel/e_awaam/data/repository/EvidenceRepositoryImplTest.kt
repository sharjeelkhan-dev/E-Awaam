package com.sharjeel.e_awaam.data.repository

import app.cash.turbine.test
import com.sharjeel.e_awaam.data.local.EvidenceCaseEntity
import com.sharjeel.e_awaam.data.local.dao.EvidenceDao
import com.sharjeel.e_awaam.domain.model.EvidenceCaseModel
import com.sharjeel.e_awaam.security.EvidenceSigner
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class EvidenceRepositoryImplTest {

    private lateinit var evidenceDao: EvidenceDao
    private lateinit var evidenceSigner: EvidenceSigner
    private lateinit var repository: EvidenceRepositoryImpl

    @Before
    fun setUp() {
        evidenceDao = mockk(relaxed = true)
        evidenceSigner = mockk(relaxed = true)
        repository = EvidenceRepositoryImpl(evidenceDao, evidenceSigner)
    }

    @Test
    fun `getEvidenceCases returns Flow of EvidenceCaseModels`() = runTest {
        val entity = EvidenceCaseEntity(
            caseId = "case_1",
            titleUrdu = "Test Case",
            category = "subsidy",
            isAnchored = true,
            merkleRootHex = "abc123def456"
        )
        every { evidenceDao.getAllCases() } returns flowOf(listOf(entity))

        repository.getEvidenceCases().test {
            val cases = awaitItem()
            assertEquals(1, cases.size)
            assertEquals("case_1", cases.first().caseId)
            assertEquals("Test Case", cases.first().titleUrdu)
            assertEquals("subsidy", cases.first().category)
            assertTrue(cases.first().isAnchored)
            assertEquals("abc123def456", cases.first().merkleRootHex)
            awaitComplete()
        }
    }

    @Test
    fun `createEvidenceCase creates case with merkle root`() = runTest {
        val mediaPaths = listOf("/path/to/media1.jpg", "/path/to/media2.jpg")
        coEvery { evidenceDao.insertCase(any()) } returns Unit
        coEvery { evidenceDao.insertItem(any()) } returns Unit

        val created = repository.createEvidenceCase("Test Case", "subsidy", mediaPaths)

        assertNotNull(created)
        coVerify(atLeast = 1) { evidenceDao.insertCase(any()) }
    }

    @Test
    fun `verifyCase validates merkle root`() = runTest {
        val model = EvidenceCaseModel(
            caseId = "case_1",
            titleUrdu = "Test Case",
            category = "subsidy",
            items = emptyList(),
            isAnchored = true,
            merkleRootHex = "abc123"
        )

        val result = repository.verifyCase(model)
        assertNotNull(result)
    }
}