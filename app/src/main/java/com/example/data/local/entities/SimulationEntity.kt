package com.example.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "simulations")
data class SimulationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val formation: String,
    val opponentFormation: String,
    val monteCarloRuns: Int,
    val winProbability: Float,
    val drawProbability: Float,
    val lossProbability: Float,
    val expectedGoalsFor: Float,
    val expectedGoalsAgainst: Float,
    val pressingIntensityPpda: Float,
    val tacticalSummary: String,
    val timestamp: Long = System.currentTimeMillis()
)
