package com.sharjeel.e_awaam.data.local

import androidx.room.TypeConverter
import com.sharjeel.e_awaam.domain.model.ComplaintCategory
import com.sharjeel.e_awaam.domain.model.QueueStatus
import com.sharjeel.e_awaam.domain.model.ReminderKind
import com.sharjeel.e_awaam.domain.model.SchemeCategory
import com.sharjeel.e_awaam.domain.model.SubmissionTruthStatus

class Converters {

    @TypeConverter
    fun fromSchemeCategory(category: SchemeCategory): String = category.name

    @TypeConverter
    fun toSchemeCategory(value: String): SchemeCategory = SchemeCategory.valueOf(value)

    @TypeConverter
    fun fromQueueStatus(status: QueueStatus): String = status.name

    @TypeConverter
    fun toQueueStatus(value: String): QueueStatus = QueueStatus.valueOf(value)

    @TypeConverter
    fun fromSubmissionTruthStatus(status: SubmissionTruthStatus): String = status.name

    @TypeConverter
    fun toSubmissionTruthStatus(value: String): SubmissionTruthStatus = SubmissionTruthStatus.valueOf(value)

    @TypeConverter
    fun fromComplaintCategory(category: ComplaintCategory): String = category.name

    @TypeConverter
    fun toComplaintCategory(value: String): ComplaintCategory = ComplaintCategory.valueOf(value)

    @TypeConverter
    fun fromReminderKind(kind: ReminderKind): String = kind.name

    @TypeConverter
    fun toReminderKind(value: String): ReminderKind = ReminderKind.valueOf(value)
}
