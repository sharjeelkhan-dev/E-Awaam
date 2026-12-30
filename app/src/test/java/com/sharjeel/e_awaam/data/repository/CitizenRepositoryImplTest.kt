package com.sharjeel.e_awaam.data.repository

import app.cash.turbine.test
import com.sharjeel.e_awaam.data.local.CitizenProfileEntity
import com.sharjeel.e_awaam.data.local.dao.CitizenProfileDao
import com.sharjeel.e_awaam.domain.model.CitizenProfile
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class CitizenRepositoryImplTest {

    private lateinit var dao: CitizenProfileDao
    private lateinit var repository: CitizenRepositoryImpl

    @Before
    fun setUp() {
        dao = mockk(relaxed = true)
        repository = CitizenRepositoryImpl(dao)
    }

    @Test
    fun `getProfile maps entity from dao to CitizenProfile`() = runTest {
        val entity = CitizenProfileEntity(
            cnicHash = "hash123",
            name = "Test User",
            district = "Lahore",
            isFarmer = true,
            landSizeAcres = 3.5,
            incomeBracket = "Low",
            familyMembersCount = 4
        )
        every { dao.getProfile() } returns flowOf(entity)

        repository.getProfile().test {
            val profile = awaitItem()
            assertEquals("hash123", profile?.cnicHash)
            assertEquals("Test User", profile?.name)
            assertEquals("Lahore", profile?.district)
            assertEquals(true, profile?.isFarmer)
            assertEquals(3.5, profile?.landSizeAcres ?: 0.0, 0.001)
            assertEquals("Low", profile?.incomeBracket)
            assertEquals(4, profile?.familyMembersCount)
            awaitComplete()
        }
    }

    @Test
    fun `saveProfile inserts entity via dao`() = runTest {
        val profile = CitizenProfile(
            cnicHash = "hash456",
            name = "Save Test",
            district = "Karachi",
            isFarmer = false,
            landSizeAcres = 2.0,
            incomeBracket = "Middle",
            familyMembersCount = 2
        )
        coEvery { dao.insertProfile(any()) } returns Unit

        repository.saveProfile(profile)

        coVerify(exactly = 1) {
            dao.insertProfile(
                match { entity ->
                    entity.cnicHash == "hash456" &&
                            entity.name == "Save Test" &&
                            entity.district == "Karachi" &&
                            !entity.isFarmer &&
                            entity.landSizeAcres == 2.0 &&
                            entity.incomeBracket == "Middle" &&
                            entity.familyMembersCount == 2
                }
            )
        }
    }
}