package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        UserProfile::class,
        SavedLocation::class,
        VehicleProfile::class,
        FuelOrder::class,
        DriverProfile::class,
        SupportMessage::class,
        GeofenceZone::class,
        AdminPricing::class
    ],
    version = 1,
    exportSchema = false
)
abstract class FuelDatabase : RoomDatabase() {
    abstract fun fuelDao(): FuelDao

    companion object {
        @Volatile
        private var INSTANCE: FuelDatabase? = null

        fun getDatabase(context: Context, coroutineScope: CoroutineScope): FuelDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    FuelDatabase::class.java,
                    "fuelzip_database"
                )
                .addCallback(DatabaseCallback(context, coroutineScope))
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class DatabaseCallback(
        private val context: Context,
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    populateDatabase(database.fuelDao())
                }
            }
        }

        suspend fun populateDatabase(dao: FuelDao) {
            // 1. Initial User Profile
            dao.insertUserProfile(
                UserProfile(
                    id = 1,
                    phoneNumber = "+91 98765 43210",
                    otpCode = "1234",
                    isLoggedIn = false
                )
            )

            // 2. Initial Saved Locations (Simular to Bangalore/India standard hubs or customizable)
            dao.insertLocation(
                SavedLocation(
                    label = "🏠 Home",
                    address = "Flat 402, Highrise Residency, HSR Layout, Sector 2",
                    lat = 12.9128,
                    lng = 77.6387,
                    pinCode = "560102"
                )
            )
            dao.insertLocation(
                SavedLocation(
                    label = "🏢 Office Parking",
                    address = "Block C, Embassy Tech Village, Outer Ring Rd",
                    lat = 12.9366,
                    lng = 77.6909,
                    pinCode = "560103"
                )
            )
            dao.insertLocation(
                SavedLocation(
                    label = "⚡ Generator Spot (Backup Hub)",
                    address = "Basement -2, Prestige Plaza, MG Road",
                    lat = 12.9716,
                    lng = 77.5946,
                    pinCode = "560001"
                )
            )

            // 3. Initial Vehicles / Equipment Profiles
            dao.insertVehicle(
                VehicleProfile(
                    name = "Prime SUV (Self)",
                    type = "Car",
                    tankCapacity = 60.0,
                    fuelType = "Petrol",
                    detail = "KA-01-MJ-5629"
                )
            )
            dao.insertVehicle(
                VehicleProfile(
                    name = "Industrial GenSet-300",
                    type = "Generator",
                    tankCapacity = 250.0,
                    fuelType = "Diesel",
                    detail = "250 KVA Model XYZ (Basement)"
                )
            )
            dao.insertVehicle(
                VehicleProfile(
                    name = "Heavy Excavator (Site B)",
                    type = "Construction",
                    tankCapacity = 450.0,
                    fuelType = "Diesel",
                    detail = "Volvo EC200D (ID: #EXC-99)"
                )
            )

            // 4. Initial Deliver Partners / Bowsers
            dao.insertDriver(
                DriverProfile(
                    id = 1,
                    name = "Ramesh Kumar",
                    phone = "+91 91234 56789",
                    licenseNumber = "DL-1420230008976",
                    vehiclePlate = "KA-03-D-9902 (Jet Bowser-A)",
                    fuelTransportPermit = "PESO-MDU-2025-00438",
                    complianceStatus = "Verified",
                    tankerCapacity = 4000.0,
                    remainingStock = 3200.0,
                    dailyEarnings = 1450.0,
                    rating = 4.9f,
                    isOnline = true,
                    isApproved = true
                )
            )
            dao.insertDriver(
                DriverProfile(
                    id = 2,
                    name = "David D'Souza",
                    phone = "+91 93456 78901",
                    licenseNumber = "DL-1120220005432",
                    vehiclePlate = "KA-51-E-4310 (Max Bowser-B)",
                    fuelTransportPermit = "PESO-MDU-2026-01529",
                    complianceStatus = "Verified",
                    tankerCapacity = 2000.0,
                    remainingStock = 180.0, // Low stock triggers alert!
                    dailyEarnings = 820.0,
                    rating = 4.6f,
                    isOnline = true,
                    isApproved = true
                )
            )
            dao.insertDriver(
                DriverProfile(
                    id = 3,
                    name = "Vikram Singh (Onboarding)",
                    phone = "+91 97890 12345",
                    licenseNumber = "DL-0220240003411",
                    vehiclePlate = "KA-05-F-2210",
                    fuelTransportPermit = "PESO-PENDING-2026",
                    complianceStatus = "Pending", // Admin can approve!
                    tankerCapacity = 3000.0,
                    remainingStock = 0.0,
                    dailyEarnings = 0.0,
                    rating = 5.0f,
                    isOnline = false,
                    isApproved = false
                )
            )

            // 5. Initial Geofence Service Areas
            dao.insertGeofence(
                GeofenceZone(
                    zoneName = "Bengaluru East (HSR-Koramangala Hub)",
                    city = "Bengaluru",
                    isBlocked = false,
                    pinCode = "560102",
                    surgeMultiplier = 1.0
                )
            )
            dao.insertGeofence(
                GeofenceZone(
                    zoneName = "Outer Ring Road Tech Zone",
                    city = "Bengaluru",
                    isBlocked = false,
                    pinCode = "560103",
                    surgeMultiplier = 1.15 // High demand surge!
                )
            )
            dao.insertGeofence(
                GeofenceZone(
                    zoneName = "MG Road & Central District",
                    city = "Bengaluru",
                    isBlocked = false,
                    pinCode = "560001",
                    surgeMultiplier = 1.0
                )
            )
            dao.insertGeofence(
                GeofenceZone(
                    zoneName = "Airport Eco Zone (Restricted)",
                    city = "Bengaluru",
                    isBlocked = true, // Restricted/Blocked zone!
                    pinCode = "562300",
                    surgeMultiplier = 1.5
                )
            )

            // 6. Admin Pricing Controls Setup
            dao.insertPricing(
                AdminPricing(
                    id = 1,
                    petrolPrice = 101.40,
                    dieselPrice = 89.60,
                    minOrderQty = 5.0,
                    maxOrderQty = 5000.0,
                    deliveryFee = 50.0
                )
            )
        }
    }
}
