package com.babytracker.app.data.db.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "sleep_records",
    foreignKeys = [
        ForeignKey(
            entity = Baby::class,
            parentColumns = ["id"],
            childColumns = ["babyId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("babyId"), Index("startTime")]
)
data class SleepRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val babyId: Long,
    val type: SleepType,
    val startTime: Long,
    val endTime: Long? = null,
    val quality: SleepQuality? = null,
    val notes: String? = null,
    val isInProgress: Boolean = false
)

enum class SleepType {
    NAP, NIGHT
}

enum class SleepQuality {
    GREAT, GOOD, POOR
}
