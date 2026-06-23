package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profiles")
data class UserProfile(
    @PrimaryKey val id: Int = 1,
    val phoneNumber: String = "9876543210",
    val otpCode: String = "1234",
    val isLoggedIn: Boolean = false,
    val promoCode: String = "FUELZIP50",
    val referralCount: Int = 3
)

@Entity(tableName = "saved_locations")
data class SavedLocation(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val label: String, // e.g. Home, Office, Generator Spot, Construction Site C
    val address: String,
    val lat: Double,
    val lng: Double,
    val pinCode: String = "560001"
)

@Entity(tableName = "vehicle_profiles")
data class VehicleProfile(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String, // e.g., Red SUV, Site Generator B, Volvo Dumper
    val type: String, // Car, Bike, Generator, Construction
    val tankCapacity: Double, // in litres
    val fuelType: String, // Petrol or Diesel
    val detail: String // e.g., Plate No, or KVA Rating (e.g., 250 KVA)
)

@Entity(tableName = "fuel_orders")
data class FuelOrder(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val fuelType: String, // Petrol, Diesel
    val quantity: Double, // Litres
    val amount: Double, // Calculated Cost in ₹
    val isByLitres: Boolean, // True if quantity entered, false if amount entered
    val deliveryOption: String, // "Deliver Now", "Schedule"
    val scheduledTime: String, // e.g. "Today, 4:00 PM"
    val addressLabel: String,
    val addressText: String,
    val lat: Double,
    val lng: Double,
    val status: String, // "PLACED", "ACCEPTED", "ARRIVED", "SAFETY_CHECK", "DISPENSING", "COMPLETED", "CANCELLED"
    val paymentOption: String, // "UPI", "Card", "Wallet", "Cash on Delivery"
    val isPaid: Boolean,
    val etaInMinutes: Int, 
    val driverId: Int, // The assigned driver
    val driverName: String,
    val driverPhone: String,
    val safetyCheckPassed: Boolean = false,
    val quantityDispensed: Double = 0.0,
    val signatureBase64: String? = null,
    val rating: Int = 0,
    val feedback: String? = null,
    val timePlaced: Long = System.currentTimeMillis(),
    val promoCodeApplied: String? = null
)

@Entity(tableName = "driver_profiles")
data class DriverProfile(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val phone: String,
    val licenseNumber: String,
    val vehiclePlate: String,
    val fuelTransportPermit: String, // PESO license or international equivalent
    val complianceStatus: String = "Verified", // "Pending", "Verified", "Expired"
    val tankerCapacity: Double, // max capacity in litres
    val remainingStock: Double, // current stock in litres
    val dailyEarnings: Double = 0.0,
    val rating: Float = 4.8f,
    val isOnline: Boolean = true,
    val isApproved: Boolean = true
)

@Entity(tableName = "support_messages")
data class SupportMessage(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val orderId: Int,
    val senderRole: String, // "CUSTOMER", "DRIVER", "SYSTEM"
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "geofence_zones")
data class GeofenceZone(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val zoneName: String,
    val city: String,
    val isBlocked: Boolean = false,
    val pinCode: String,
    val surgeMultiplier: Double = 1.0
)

@Entity(tableName = "admin_pricing")
data class AdminPricing(
    @PrimaryKey val id: Int = 1,
    val petrolPrice: Double = 101.40,
    val dieselPrice: Double = 89.60,
    val minOrderQty: Double = 5.0,
    val maxOrderQty: Double = 5000.0,
    val deliveryFee: Double = 50.0
)
