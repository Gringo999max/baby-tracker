package com.babytracker.app.data.db.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "health_records",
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
data class HealthRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val babyId: Long,
    val type: HealthType,
    val temperature: Float? = null, // in Celsius
    val medicineName: String? = null,
    val medicineDose: String? = null,
    val vaccineName: String? = null,
    val doctorName: String? = null,
    val diagnosis: String? = null,
    val allergyName: String? = null,
    val severity: AllergySeverity? = null,
    val notes: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)

enum class HealthType {
    TEMPERATURE, MEDICINE, VACCINE, DOCTOR_VISIT, ALLERGY
}

enum class AllergySeverity {
    MILD, MODERATE, SEVERE
}
