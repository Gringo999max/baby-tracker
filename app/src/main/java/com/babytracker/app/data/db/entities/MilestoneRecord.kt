package com.babytracker.app.data.db.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "milestone_records",
    foreignKeys = [
        ForeignKey(
            entity = Baby::class,
            parentColumns = ["id"],
            childColumns = ["babyId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("babyId")]
)
data class MilestoneRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val babyId: Long,
    val category: MilestoneCategory,
    val title: String,
    val description: String? = null,
    val achievedDate: Long? = null,
    val expectedAgeMonths: Int, // typical age in months
    val photoUri: String? = null,
    val notes: String? = null,
    val isAchieved: Boolean = false
)

enum class MilestoneCategory {
    MOTOR, COGNITIVE, SOCIAL, LANGUAGE, SELF_CARE
}
