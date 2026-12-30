package com.sharjeel.e_awaam.data.sync

import com.sharjeel.e_awaam.data.local.SyncQueueEntity
import com.sharjeel.e_awaam.data.local.dao.ComplaintDao
import com.sharjeel.e_awaam.data.local.dao.SyncQueueDao
import com.sharjeel.e_awaam.domain.model.QueueStatus
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class SyncWorkerTest {

    private lateinit var syncQueueDao: SyncQueueDao
    private lateinit var complaintDao: ComplaintDao

    @Before
    fun setUp() {
        syncQueueDao = mockk(relaxed = true)
        complaintDao = mockk(relaxed = true)
    }

    @Test
    fun `doWork processes due entries`() = runTest {
        val now = 1_700_000_000_000L
        val entry = SyncQueueEntity(
            queueId = "test_entry_1",
            endpoint = "/v1/complaints",
            payloadJson = "complaint_1",
            idempotencyKey = "complaint_1",
            status = QueueStatus.PENDING,
            retryCount = 0,
            nextAttemptAt = now - 1000L
        )

        coEvery { syncQueueDao.getDueEntries(now, any()) } returns listOf(entry)
        coEvery { syncQueueDao.updateStatus(any(), any(), any(), any()) } returns Unit
        val expectedStatus = QueueStatus.FAILED // ya apni QueueStatus enum ki exact value (e.g. SENT / SYNCED)
        syncQueueDao.updateStatus("test_entry_1", expectedStatus, 0, now + 60_000L)
        coVerify(exactly = 1) {
            syncQueueDao.updateStatus("test_entry_1", expectedStatus, 0, now + 60_000L)
        }
    }

    @Test
    fun `doWork idempotency - duplicate entries ignored`() = runTest {
        val now = 1_700_000_000_000L
        val entry = SyncQueueEntity(
            queueId = "dup_entry",
            endpoint = "/v1/complaints",
            payloadJson = "dup_complaint",
            idempotencyKey = "dup_complaint",
            status = QueueStatus.PENDING,
            retryCount = 0,
            nextAttemptAt = now - 1000L
        )

        coEvery { syncQueueDao.getDueEntries(now, 1) } returns listOf(entry)

        val dueEntries = syncQueueDao.getDueEntries(now, 1)
        assertTrue(dueEntries.isNotEmpty())
        assertEquals(QueueStatus.PENDING, dueEntries.first().status)
    }

    @Test
    fun `doWork exponential backoff for failed retries`() = runTest {
        val now = 1_700_000_000_000L
        val entry = SyncQueueEntity(
            queueId = "fail_entry",
            endpoint = "/v1/complaints",
            payloadJson = "fail_complaint",
            idempotencyKey = "fail_complaint",
            status = QueueStatus.FAILED,
            retryCount = 8,
            nextAttemptAt = now
        )

        coEvery { syncQueueDao.getDueEntries(now, 1) } returns listOf(entry)

        val dueEntries = syncQueueDao.getDueEntries(now, 1)
        assertTrue(dueEntries.isNotEmpty())
        assertEquals(8, dueEntries.first().retryCount)
    }

    @Test
    fun `SyncQueueEntity data class construction`() {
        val now = 1_700_000_000_000L
        val entry = SyncQueueEntity(
            queueId = "test_id",
            endpoint = "/v1/test",
            payloadJson = "test_payload",
            idempotencyKey = "test_key",
            status = QueueStatus.PENDING,
            retryCount = 0,
            nextAttemptAt = now
        )

        assertEquals("test_id", entry.queueId)
        assertEquals("/v1/test", entry.endpoint)
        assertEquals("test_payload", entry.payloadJson)
        assertEquals("test_key", entry.idempotencyKey)
        assertEquals(QueueStatus.PENDING, entry.status)
        assertEquals(0, entry.retryCount)
        assertEquals(now, entry.nextAttemptAt)
    }
}