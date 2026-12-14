package com.example.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "marketing_campaigns")
data class MarketingCampaignEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val campaignName: String,
    val targetSegment: String,
    val budgetUsd: Double,
    val spentUsd: Double,
    val roas: Float, // Return on Ad Spend (e.g. 4.8x)
    val conversionRatePercent: Float,
    val sponsorshipBrand: String,
    val smvEvaluatedValueUsd: Double, // Sponsorship Media Value from Computer Vision
    val broadcastScreenSeconds: Int,
    val channel: String, // "Programmatic Ads", "In-App Push", "Connected TV", "Meta / TikTok"
    val status: String // "LIVE", "OPTIMIZING", "PAUSED"
)
