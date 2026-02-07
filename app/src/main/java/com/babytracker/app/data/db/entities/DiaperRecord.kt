package com.babytracker.app.data.db.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "diaper_records",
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
data class DiaperRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val babyId: Long,
    val type: DiaperType,
    val color: DiaperColor? = null,
    val hasRash: Boolean = false,
    val notes: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)

enum class DiaperType {
    WET, DIRTY, MIXED, DRY
}

enum class DiaperColor {
    YELLOW, GREEN, BROWN, BLACK, RED, WHITE
}
