package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.local.dao.SportsDao
import com.example.data.local.entities.AthleteEntity
import com.example.data.local.entities.CommunityPostEntity
import com.example.data.local.entities.ContractEntity
import com.example.data.local.entities.MarketingCampaignEntity
import com.example.data.local.entities.SatelliteVenueEntity
import com.example.data.local.entities.SimulationEntity

@Database(
    entities = [
        AthleteEntity::class,
        SimulationEntity::class,
        SatelliteVenueEntity::class,
        ContractEntity::class,
        MarketingCampaignEntity::class,
        CommunityPostEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun sportsDao(): SportsDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "nexus_sports_os.db"
                ).fallbackToDestructiveMigration(true).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
