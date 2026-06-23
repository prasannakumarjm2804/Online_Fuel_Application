package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface FuelDao {

    // --- USER PROFILE ---
    @Query("SELECT * FROM user_profiles WHERE id = 1 LIMIT 1")
    fun getUserProfileFlow(): Flow<UserProfile?>

    @Query("SELECT * FROM user_profiles WHERE id = 1 LIMIT 1")
    suspend fun getUserProfile(): UserProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserProfile(profile: UserProfile)

    @Update
    suspend fun updateUserProfile(profile: UserProfile)

    // --- SAVED LOCATIONS ---
    @Query("SELECT * FROM saved_locations ORDER BY label ASC")
    fun getSavedLocationsFlow(): Flow<List<SavedLocation>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLocation(location: SavedLocation)

    @Query("DELETE FROM saved_locations WHERE id = :id")
    suspend fun deleteLocationById(id: Int)

    // --- VEHICLE PROFILES ---
    @Query("SELECT * FROM vehicle_profiles ORDER BY name ASC")
    fun getVehicleProfilesFlow(): Flow<List<VehicleProfile>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVehicle(vehicle: VehicleProfile)

    @Query("DELETE FROM vehicle_profiles WHERE id = :id")
    suspend fun deleteVehicleById(id: Int)

    // --- FUEL ORDERS ---
    @Query("SELECT * FROM fuel_orders ORDER BY timePlaced DESC")
    fun getAllOrdersFlow(): Flow<List<FuelOrder>>

    @Query("SELECT * FROM fuel_orders WHERE id = :orderId LIMIT 1")
    fun getOrderByIdFlow(orderId: Int): Flow<FuelOrder?>

    @Query("SELECT * FROM fuel_orders WHERE id = :orderId LIMIT 1")
    suspend fun getOrderById(orderId: Int): FuelOrder?

    @Query("SELECT * FROM fuel_orders WHERE driverId = :driverId ORDER BY timePlaced DESC")
    fun getOrdersForDriverFlow(driverId: Int): Flow<List<FuelOrder>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: FuelOrder): Long

    @Update
    suspend fun updateOrder(order: FuelOrder)

    // --- DRIVER PROFILES ---
    @Query("SELECT * FROM driver_profiles ORDER BY id ASC")
    fun getDriverProfilesFlow(): Flow<List<DriverProfile>>

    @Query("SELECT * FROM driver_profiles WHERE id = :id LIMIT 1")
    suspend fun getDriverById(id: Int): DriverProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDriver(driver: DriverProfile): Long

    @Update
    suspend fun updateDriver(driver: DriverProfile)

    @Query("DELETE FROM driver_profiles WHERE id = :id")
    suspend fun deleteDriverById(id: Int)

    // --- SUPPORT MESSAGES ---
    @Query("SELECT * FROM support_messages WHERE orderId = :orderId ORDER BY timestamp ASC")
    fun getSupportMessagesFlow(orderId: Int): Flow<List<SupportMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSupportMessage(message: SupportMessage)

    // --- GEOFENCES ---
    @Query("SELECT * FROM geofence_zones ORDER BY zoneName ASC")
    fun getGeofenceZonesFlow(): Flow<List<GeofenceZone>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGeofence(zone: GeofenceZone)

    @Query("DELETE FROM geofence_zones WHERE id = :id")
    suspend fun deleteGeofenceById(id: Int)

    // --- PRICING ---
    @Query("SELECT * FROM admin_pricing WHERE id = 1 LIMIT 1")
    fun getAdminPricingFlow(): Flow<AdminPricing?>

    @Query("SELECT * FROM admin_pricing WHERE id = 1 LIMIT 1")
    suspend fun getAdminPricing(): AdminPricing?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPricing(pricing: AdminPricing)
}
