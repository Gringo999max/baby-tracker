package com.babytracker.app.data.db.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "feeding_records",
    foreignKeys = [
        ForeignKey(
            entity = Baby::class,
            parentColumns = ["id"],
            childColumns = ["babyId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("babyId"), Index("timestamp")]
)
data class FeedingRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val babyId: Long,
    val type: FeedingType,
    val side: BreastSide? = null, // for breast feeding
    val durationMinutes: Int? = null, // for breast/bottle
    val amountMl: Int? = null, // for bottle
    val foodDescription: String? = null, // for solid food
    val notes: String? = null,
    val timestamp: Long = System.currentTimeMillis(),
    val endTimestamp: Long? = null,
    val isTimerRunning: Boolean = false
)

enum class FeedingType {
    BREAST, BOTTLE, SOLID_FOOD
}

enum class BreastSide {
    LEFT, RIGHT, BOTH
}
