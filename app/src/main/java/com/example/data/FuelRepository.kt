package com.example.data

import kotlinx.coroutines.flow.Flow

class FuelRepository(private val dao: FuelDao) {

    // User Profile
    val userProfile: Flow<UserProfile?> = dao.getUserProfileFlow()
    suspend fun getDirectUserProfile(): UserProfile? = dao.getUserProfile()
    suspend fun saveUserProfile(profile: UserProfile) = dao.insertUserProfile(profile)
    suspend fun updateUserProfile(profile: UserProfile) = dao.updateUserProfile(profile)

    // Saved Locations
    val savedLocations: Flow<List<SavedLocation>> = dao.getSavedLocationsFlow()
    suspend fun addLocation(location: SavedLocation) = dao.insertLocation(location)
    suspend fun deleteLocation(id: Int) = dao.deleteLocationById(id)

    // Vehicles
    val vehicleProfiles: Flow<List<VehicleProfile>> = dao.getVehicleProfilesFlow()
    suspend fun addVehicle(vehicle: VehicleProfile) = dao.insertVehicle(vehicle)
    suspend fun deleteVehicle(id: Int) = dao.deleteVehicleById(id)

    // Orders
    val allOrders: Flow<List<FuelOrder>> = dao.getAllOrdersFlow()
    fun getOrderFlow(id: Int): Flow<FuelOrder?> = dao.getOrderByIdFlow(id)
    suspend fun getOrderById(id: Int): FuelOrder? = dao.getOrderById(id)
    fun getOrdersForDriver(driverId: Int): Flow<List<FuelOrder>> = dao.getOrdersForDriverFlow(driverId)
    suspend fun createOrder(order: FuelOrder): Long = dao.insertOrder(order)
    suspend fun updateOrder(order: FuelOrder) = dao.updateOrder(order)

    // Drivers
    val driverProfiles: Flow<List<DriverProfile>> = dao.getDriverProfilesFlow()
    suspend fun getDriverById(id: Int): DriverProfile? = dao.getDriverById(id)
    suspend fun saveDriver(driver: DriverProfile): Long = dao.insertDriver(driver)
    suspend fun updateDriver(driver: DriverProfile) = dao.updateDriver(driver)
    suspend fun deleteDriver(id: Int) = dao.deleteDriverById(id)

    // Support Chat
    fun getSupportMessages(orderId: Int): Flow<List<SupportMessage>> = dao.getSupportMessagesFlow(orderId)
    suspend fun sendMessage(message: SupportMessage) = dao.insertSupportMessage(message)

    // Geofences
    val geofenceZones: Flow<List<GeofenceZone>> = dao.getGeofenceZonesFlow()
    suspend fun addGeofence(zone: GeofenceZone) = dao.insertGeofence(zone)
    suspend fun deleteGeofence(id: Int) = dao.deleteGeofenceById(id)

    // Pricing
    val adminPricing: Flow<AdminPricing?> = dao.getAdminPricingFlow()
    suspend fun getDirectPricing(): AdminPricing? = dao.getAdminPricing()
    suspend fun savePricing(pricing: AdminPricing) = dao.insertPricing(pricing)
}
