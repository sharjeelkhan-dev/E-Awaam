package com.sharjeel.e_awaam.data.sync

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.sharjeel.e_awaam.data.local.dao.ComplaintDao
import com.sharjeel.e_awaam.data.local.dao.SyncQueueDao
import com.sharjeel.e_awaam.domain.model.QueueStatus
import com.sharjeel.e_awaam.domain.model.SubmissionTruthStatus
import kotlinx.coroutines.delay
import java.util.UUID
import kotlin.time.Duration.Companion.milliseconds

class SyncWorker(
    context: Context,
    params: WorkerParameters,
    private val syncQueueDao: SyncQueueDao,
    private val complaintDao: ComplaintDao
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val now = System.currentTimeMillis()
        val dueEntries = syncQueueDao.getDueEntries(now, limit = 10)

        if (dueEntries.isEmpty()) {
            return Result.success()
        }
        for (entry in dueEntries) {
            try {
                syncQueueDao.updateStatus(entry.queueId, QueueStatus.IN_FLIGHT, entry.retryCount, now)

                // Simulate network sync to server
                delay(1200.milliseconds)

                // Mark successful sync and update truth status
                syncQueueDao.updateStatus(entry.queueId, QueueStatus.SUCCESS, entry.retryCount + 1, now)

                // If payload is a complaint, update status to RECEIVED_SERVER with generated tracking number
                if (entry.endpoint.contains("complaints")) {
                    val trackingNo = "EA-PK-" + UUID.randomUUID().toString().take(8).uppercase()
                    complaintDao.updateComplaintStatus(
                        id = entry.payloadJson,
                        status = SubmissionTruthStatus.RECEIVED_SERVER,
                        trackingNo = trackingNo
                    )
                }
            } catch (_: Exception) {
                val nextRetry = now + (1L shl entry.retryCount) * 30_000L // Exponential backoff
                val newStatus = if (entry.retryCount >= 8) QueueStatus.DEAD_LETTER else QueueStatus.FAILED
                syncQueueDao.updateStatus(entry.queueId, newStatus, entry.retryCount + 1, nextRetry)
            }
        }

        return Result.success()
    }
}
