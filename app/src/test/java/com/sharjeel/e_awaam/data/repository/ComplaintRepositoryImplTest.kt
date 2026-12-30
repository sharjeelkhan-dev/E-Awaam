package com.sharjeel.e_awaam.data.repository

import app.cash.turbine.test
import com.sharjeel.e_awaam.data.local.ComplaintEntity
import com.sharjeel.e_awaam.data.local.dao.ComplaintDao
import com.sharjeel.e_awaam.data.local.dao.SyncQueueDao
import com.sharjeel.e_awaam.domain.model.Complaint
import com.sharjeel.e_awaam.domain.model.ComplaintCategory
import com.sharjeel.e_awaam.domain.model.QueueStatus
import com.sharjeel.e_awaam.domain.model.SubmissionTruthStatus
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ComplaintRepositoryImplTest {

    private lateinit var complaintDao: ComplaintDao
    private lateinit var syncQueueDao: SyncQueueDao
    private lateinit var repository: ComplaintRepositoryImpl

    @Before
    fun setUp() {
        complaintDao = mockk(relaxed = true)
        syncQueueDao = mockk(relaxed = true)
        repository = ComplaintRepositoryImpl(complaintDao, syncQueueDao)
    }

    @Test
    fun `getComplaints returns Flow of Complaints`() = runTest {
        val now = 1_700_000_000_000L
        val entity = ComplaintEntity(
            id = "cmp1",
            category = ComplaintCategory.SUBSIDY_DELAY,
            description = "Subsidy delay complaint",
            voiceNotePath = null,
            photoPath = null,
            trackingNo = null,
            status = SubmissionTruthStatus.WAITING_NET,
            createdAtMs = now
        )
        every { complaintDao.getAllComplaints() } returns flowOf(listOf(entity))

        repository.getComplaints().test {
            val items = awaitItem()
            assertEquals(1, items.size)
            assertEquals("cmp1", items.first().id)
            assertEquals(ComplaintCategory.SUBSIDY_DELAY, items.first().category)
            assertEquals("Subsidy delay complaint", items.first().description)
            assertEquals(SubmissionTruthStatus.WAITING_NET, items.first().status)
            assertEquals(now, items.first().createdAtMs)
            awaitComplete()
        }
    }

    @Test
    fun `submitComplaint creates complaint and sync queue entry`() = runTest {
        val now = 1_700_000_000_000L
        val complaint = Complaint(
            id = "cmp_new",
            category = ComplaintCategory.SUBSIDY_DELAY,
            description = "Test complaint description",
            voiceNotePath = null,
            photoPath = null,
            trackingNo = null,
            status = SubmissionTruthStatus.WAITING_NET,
            createdAtMs = now
        )

        coEvery { complaintDao.insertComplaint(any()) } returns Unit
        coEvery { syncQueueDao.insert(any()) } returns 1L

        repository.submitComplaint(complaint)

        coVerify(exactly = 1) {
            complaintDao.insertComplaint(
                match { entity ->
                    entity.id == "cmp_new" &&
                            entity.category == ComplaintCategory.SUBSIDY_DELAY &&
                            entity.description == "Test complaint description"
                }
            )
        }
        coVerify(exactly = 1) {
            syncQueueDao.insert(
                match { entry ->
                    entry.queueId.isNotBlank() &&
                            entry.status == QueueStatus.PENDING
                }
            )
        }
        assertTrue(true)
    }
}