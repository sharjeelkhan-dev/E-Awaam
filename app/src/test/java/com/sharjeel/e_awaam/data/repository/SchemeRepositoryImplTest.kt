package com.sharjeel.e_awaam.data.repository

import app.cash.turbine.test
import com.sharjeel.e_awaam.data.local.AgriSchemeEntity
import com.sharjeel.e_awaam.data.local.dao.AgriSchemeDao
import com.sharjeel.e_awaam.domain.model.SchemeCategory
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class SchemeRepositoryImplTest {

    private lateinit var dao: AgriSchemeDao
    private lateinit var repository: SchemeRepositoryImpl

    @Before
    fun setUp() {
        dao = mockk(relaxed = true)
        repository = SchemeRepositoryImpl(dao)
    }

    @Test
    fun `getSchemes returns flow of schemes`() = runTest {
        val entity = AgriSchemeEntity(
            id = "sch_1",
            titleUrdu = "زرعی اسکیم",
            titleEnglish = "Agri Scheme",
            descriptionUrdu = "تفصیل",
            category = SchemeCategory.AGRICULTURE,
            subsidyAmountPkr = 25000.0,
            isFarmerOnly = true,
            maxLandAcres = 12.5,
            requiredDocumentsJson = "[\"CNIC\"]",
            validTill = "2026-12-31",
            rulesJson = "{}"
        )
        every { dao.getAllSchemes() } returns flowOf(listOf(entity))

        repository.getSchemes().test {
            val schemes = awaitItem()
            assertEquals(1, schemes.size)
            assertEquals("sch_1", schemes.first().id)
            assertEquals(SchemeCategory.AGRICULTURE, schemes.first().category)
            assertEquals(25000.0, schemes.first().subsidyAmountPkr, 0.001)
            awaitComplete()
        }
    }

    @Test
    fun `getSchemeById returns scheme when found`() = runTest {
        val entity = AgriSchemeEntity(
            id = "sch_test",
            titleUrdu = "Test Scheme",
            titleEnglish = "Test",
            descriptionUrdu = "Test description",
            category = SchemeCategory.AGRICULTURE,
            subsidyAmountPkr = 1000.0,
            isFarmerOnly = false,
            maxLandAcres = 5.0,
            requiredDocumentsJson = "[]",
            validTill = "2026-12-31",
            rulesJson = "{}"
        )
        coEvery { dao.getSchemeById("sch_test") } returns entity

        val result = repository.getSchemeById("sch_test")

        assertNotNull(result)
        assertEquals("sch_test", result?.id)
        assertEquals("Test", result?.titleEnglish)
        coVerify(exactly = 1) { dao.getSchemeById("sch_test") }
    }

    @Test
    fun `getSchemeById returns null when not found`() = runTest {
        coEvery { dao.getSchemeById("missing") } returns null

        val result = repository.getSchemeById("missing")

        assertNull(result)
        coVerify(exactly = 1) { dao.getSchemeById("missing") }
    }

    @Test
    fun `seedInitialSchemes inserts sample data`() = runTest {
        coEvery { dao.insertSchemes(any()) } returns Unit

        repository.seedInitialSchemes()

        coVerify(exactly = 1) {
            dao.insertSchemes(
                match { list -> list.size == 3 }
            )
        }
    }
}