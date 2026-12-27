package com.northfield.treadpsi.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface TreadPsiDao {

    @Query("SELECT * FROM bike_profiles ORDER BY updatedAtEpochMs DESC")
    fun observeBikes(): Flow<List<BikeProfileEntity>>

    @Query("SELECT * FROM bike_profiles ORDER BY updatedAtEpochMs DESC")
    suspend fun getBikesOnce(): List<BikeProfileEntity>

    @Query("SELECT * FROM bike_profiles WHERE id = :bikeId LIMIT 1")
    suspend fun getBikeById(bikeId: String): BikeProfileEntity?

    @Upsert
    suspend fun upsertBike(bike: BikeProfileEntity)

    @Upsert
    suspend fun upsertBikes(bikes: List<BikeProfileEntity>)

    @Query("DELETE FROM bike_profiles WHERE id = :bikeId")
    suspend fun deleteBikeById(bikeId: String)

    @Query("SELECT * FROM drivetrain_gears")
    fun observeAllDrivetrains(): Flow<List<DrivetrainGearEntity>>

    @Query("SELECT * FROM drivetrain_gears")
    suspend fun getAllDrivetrainsOnce(): List<DrivetrainGearEntity>

    @Query("SELECT * FROM drivetrain_gears WHERE bikeId = :bikeId LIMIT 1")
    suspend fun getDrivetrainForBike(bikeId: String): DrivetrainGearEntity?

    @Upsert
    suspend fun upsertDrivetrain(gear: DrivetrainGearEntity)

    @Upsert
    suspend fun upsertDrivetrains(gears: List<DrivetrainGearEntity>)

    @Query("SELECT * FROM chain_wear_logs ORDER BY timestampEpochMs ASC")
    fun observeAllWearLogs(): Flow<List<ChainWearLogEntity>>

    @Query("SELECT * FROM chain_wear_logs ORDER BY timestampEpochMs ASC")
    suspend fun getAllWearLogsOnce(): List<ChainWearLogEntity>

    @Query("SELECT * FROM chain_wear_logs WHERE bikeId = :bikeId ORDER BY timestampEpochMs ASC")
    suspend fun getWearLogsForBikeOnce(bikeId: String): List<ChainWearLogEntity>

    @Upsert
    suspend fun upsertWearLog(log: ChainWearLogEntity)

    @Upsert
    suspend fun upsertWearLogs(logs: List<ChainWearLogEntity>)

    @Query("DELETE FROM chain_wear_logs WHERE id = :logId")
    suspend fun deleteWearLogById(logId: String)
}
