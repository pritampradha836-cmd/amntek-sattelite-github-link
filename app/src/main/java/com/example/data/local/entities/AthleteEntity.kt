package com.example.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "athletes")
data class AthleteEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val position: String,
    val team: String,
    val acuteLoad: Float,
    val chronicLoad: Float,
    val acwr: Float, // Acute:Chronic Workload Ratio
    val sleepQualityHours: Float,
    val recoveryHrv: Int,
    val injuryRiskPercent: Int,
    val riskCategory: String, // "OPTIMAL", "LOW", "ELEVATED", "CRITICAL"
    val recommendedRestHours: Int,
    val speedMaxKmh: Float,
    val sprintDistanceMeters: Float,
    val marketValueMillionEur: Double,
    val photoAvatarId: Int = 1
)
