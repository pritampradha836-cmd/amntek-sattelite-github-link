package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entities.AthleteEntity
import com.example.data.local.entities.CommunityPostEntity
import com.example.data.local.entities.ContractEntity
import com.example.data.local.entities.MarketingCampaignEntity
import com.example.data.local.entities.SatelliteVenueEntity
import com.example.data.local.entities.SimulationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SportsDao {
    // Athletes
    @Query("SELECT * FROM athletes ORDER BY injuryRiskPercent DESC")
    fun getAllAthletes(): Flow<List<AthleteEntity>>

    @Query("SELECT * FROM athletes WHERE id = :id")
    suspend fun getAthleteById(id: Long): AthleteEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAthletes(athletes: List<AthleteEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAthlete(athlete: AthleteEntity)

    @Update
    suspend fun updateAthlete(athlete: AthleteEntity)

    // Simulations
    @Query("SELECT * FROM simulations ORDER BY timestamp DESC")
    fun getAllSimulations(): Flow<List<SimulationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSimulation(simulation: SimulationEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSimulations(simulations: List<SimulationEntity>)

    // Satellite Venues
    @Query("SELECT * FROM satellite_venues ORDER BY ndviMean ASC")
    fun getAllVenues(): Flow<List<SatelliteVenueEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVenues(venues: List<SatelliteVenueEntity>)

    @Update
    suspend fun updateVenue(venue: SatelliteVenueEntity)

    // Contracts
    @Query("SELECT * FROM contracts ORDER BY transferFeeMillionEur DESC")
    fun getAllContracts(): Flow<List<ContractEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContracts(contracts: List<ContractEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContract(contract: ContractEntity)

    @Update
    suspend fun updateContract(contract: ContractEntity)

    // Marketing Campaigns
    @Query("SELECT * FROM marketing_campaigns ORDER BY spentUsd DESC")
    fun getAllCampaigns(): Flow<List<MarketingCampaignEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCampaigns(campaigns: List<MarketingCampaignEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCampaign(campaign: MarketingCampaignEntity)

    @Update
    suspend fun updateCampaign(campaign: MarketingCampaignEntity)

    // Community Posts
    @Query("SELECT * FROM community_posts ORDER BY timestamp DESC")
    fun getAllCommunityPosts(): Flow<List<CommunityPostEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCommunityPosts(posts: List<CommunityPostEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCommunityPost(post: CommunityPostEntity)
}
