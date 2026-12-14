package com.example.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "contracts")
data class ContractEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val athleteName: String,
    val position: String,
    val currentClub: String,
    val targetClub: String,
    val transferFeeMillionEur: Double,
    val currency: String, // "EUR", "USD", "GBP", "SAR"
    val fxHedgedRate: Double,
    val complianceStatus: String, // "FIFA TMS Approved", "Work Permit Issued", "Pending Fed Review"
    val smartContractStatus: String, // "Escrow Locked", "Trigger Milestone Active", "Disbursed"
    val performanceTriggerDescription: String,
    val esgCarbonOffsetTonnes: Float,
    val expiryYear: Int
)
