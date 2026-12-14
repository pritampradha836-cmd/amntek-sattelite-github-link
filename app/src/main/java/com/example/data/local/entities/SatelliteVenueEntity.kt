package com.example.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "satellite_venues")
data class SatelliteVenueEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val venueName: String,
    val cityCountry: String,
    val latitude: Double,
    val longitude: Double,
    val satelliteConstellation: String, // e.g. "Sentinel-2 MSI / Landsat-9"
    val ndviMean: Float, // 0.0 to 1.0 (Optimal 0.75 - 0.90)
    val turfWearPercent: Float,
    val soilMoisturePercent: Float,
    val irrigationAlert: String,
    val stadiumPerimeterDensity: String,
    val satelliteWeatherCondition: String,
    val gnssConstellationSats: Int,
    val elevationMeters: Int,
    val lastPassTimestamp: Long = System.currentTimeMillis()
)
