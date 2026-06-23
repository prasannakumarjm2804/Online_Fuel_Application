package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.math.max

class FuelViewModel(application: Application) : AndroidViewModel(application) {

    private val db = FuelDatabase.getDatabase(application, viewModelScope)
    val repository = FuelRepository(db.fuelDao())

    // UI state flows from Room
    val userProfile: StateFlow<UserProfile?> = repository.userProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val savedLocations: StateFlow<List<SavedLocation>> = repository.savedLocations
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val vehicleProfiles: StateFlow<List<VehicleProfile>> = repository.vehicleProfiles
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allOrders: StateFlow<List<FuelOrder>> = repository.allOrders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val driverProfiles: StateFlow<List<DriverProfile>> = repository.driverProfiles
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val geofenceZones: StateFlow<List<GeofenceZone>> = repository.geofenceZones
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val adminPricing: StateFlow<AdminPricing?> = repository.adminPricing
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Mode Selector: "CUSTOMER", "DRIVER", "ADMIN" (Role-based simulator)
    private val _currentRole = MutableStateFlow("CUSTOMER")
    val currentRole = _currentRole.asStateFlow()

    // Login/Signup Simulation
    private val _authPhone = MutableStateFlow("")
    val authPhone = _authPhone.asStateFlow()

    private val _otpInput = MutableStateFlow("")
    val otpInput = _otpInput.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError = _authError.asStateFlow()

    // Current Customer Selected Values during checkout flow
    private val _selectedFuelType = MutableStateFlow("Petrol") // "Petrol" or "Diesel"
    val selectedFuelType = _selectedFuelType.asStateFlow()

    private val _orderInLitres = MutableStateFlow(true) // Switch between Litres input & ₹ Amount input
    val orderInLitres = _orderInLitres.asStateFlow()

    private val _fuelInputStr = MutableStateFlow("20") // default 20 Litres
    val fuelInputStr = _fuelInputStr.asStateFlow()

    private val _selectedAddress = MutableStateFlow<SavedLocation?>(null)
    val selectedAddress = _selectedAddress.asStateFlow()

    private val _deliveryOption = MutableStateFlow("Deliver Now") // "Deliver Now", "Schedule"
    val deliveryOption = _deliveryOption.asStateFlow()

    private val _scheduledTimeInput = MutableStateFlow("Today, 05:00 PM")
    val scheduledTimeInput = _scheduledTimeInput.asStateFlow()

    private val _selectedPaymentOption = MutableStateFlow("UPI") // UPI, Card, Net Banking, cash
    val selectedPaymentOption = _selectedPaymentOption.asStateFlow()

    private val _appliedPromoCode = MutableStateFlow<String?>(null)
    val appliedPromoCode = _appliedPromoCode.asStateFlow()

    private val _promoInput = MutableStateFlow("")
    val promoInput = _promoInput.asStateFlow()

    private val _activeSelectedOrder = MutableStateFlow<FuelOrder?>(null)
    val activeSelectedOrder = _activeSelectedOrder.asStateFlow()

    // Driver specific active states
    private val _currentActiveDriverId = MutableStateFlow(1) // ramesh kumar default
    val currentActiveDriverId = _currentActiveDriverId.asStateFlow()

    // Dispatcher ticker simulated details (represented on canvas)
    private val _simulatedDriverLat = MutableStateFlow(12.9716) 
    val simulatedDriverLat = _simulatedDriverLat.asStateFlow()

    private val _simulatedDriverLng = MutableStateFlow(77.5946)
    val simulatedDriverLng = _simulatedDriverLng.asStateFlow()

    private var trackingJob: Job? = null

    // Support Chat logs matching chosen active order
    private val _activeSupportMessages = MutableStateFlow<List<SupportMessage>>(emptyList())
    val activeSupportMessages = _activeSupportMessages.asStateFlow()

    private val _supportInput = MutableStateFlow("")
    val supportInput = _supportInput.asStateFlow()

    // Safety and Dispatch Checklist
    private val _checklistFireExtinguisher = MutableStateFlow(false)
    val checklistFireExtinguisher = _checklistFireExtinguisher.asStateFlow()

    private val _checklistNozzleSeal = MutableStateFlow(false)
    val checklistNozzleSeal = _checklistNozzleSeal.asStateFlow()

    private val _checklistEarthing = MutableStateFlow(false)
    val checklistEarthing = _checklistEarthing.asStateFlow()

    private val _checklistDoubleChecked = MutableStateFlow(false)
    val checklistDoubleChecked = _checklistDoubleChecked.asStateFlow()

    // Meter Dispensing Sim state
    private val _liveDispensedLitres = MutableStateFlow(0.0)
    val liveDispensedLitres = _liveDispensedLitres.asStateFlow()

    private val _isDispensingActive = MutableStateFlow(false)
    val isDispensingActive = _isDispensingActive.asStateFlow()

    init {
        // Ensure default pricing is checked
        viewModelScope.launch {
            delay(500)
            val exists = repository.getDirectPricing()
            if (exists == null) {
                repository.savePricing(AdminPricing())
            }
            // Sync initial selected address
            repository.savedLocations.firstOrNull()?.firstOrNull()?.let {
                _selectedAddress.value = it
            }
        }
    }

    // Role switcher
    fun switchRole(role: String) {
        _currentRole.value = role
    }

    fun selectDriverProfile(id: Int) {
        _currentActiveDriverId.value = id
    }

    // Input changes
    fun setPhone(phone: String) { _authPhone.value = phone }
    fun setOtp(otp: String) { _otpInput.value = otp }
    fun setFuelType(type: String) { _selectedFuelType.value = type }
    fun setOrderInLitres(inLitres: Boolean) { _orderInLitres.value = inLitres }
    fun setFuelInput(input: String) { _fuelInputStr.value = input }
    fun setAddress(loc: SavedLocation) { _selectedAddress.value = loc }
    fun setDeliveryOption(opt: String) { _deliveryOption.value = opt }
    fun setScheduledTime(time: String) { _scheduledTimeInput.value = time }
    fun setPaymentOption(opt: String) { _selectedPaymentOption.value = opt }
    fun setPromoInput(promo: String) { _promoInput.value = promo }
    fun setSupportInput(text: String) { _supportInput.value = text }

    // Onboarding validations
    fun verifyOtp() {
        if (_otpInput.value == "1234" || _otpInput.value.length == 4) {
            _authError.value = null
            viewModelScope.launch {
                val profile = UserProfile(id = 1, phoneNumber = _authPhone.value, isLoggedIn = true)
                repository.saveUserProfile(profile)
            }
        } else {
            _authError.value = "Invalid OTP verification code. Use '1234' for simulator verification pass."
        }
    }

    fun logout() {
        _authPhone.value = ""
        _otpInput.value = ""
        viewModelScope.launch {
            repository.saveUserProfile(UserProfile(id = 1, isLoggedIn = false))
        }
    }

    // Addresses & Vehicles helpers
    fun deleteLocation(id: Int) = viewModelScope.launch { repository.deleteLocation(id) }
    fun saveLocation(label: String, addressStr: String, pin: String) = viewModelScope.launch {
        val loc = SavedLocation(label = label, address = addressStr, lat = 12.91 + (Math.random() * 0.08), lng = 77.58 + (Math.random() * 0.09), pinCode = pin)
        repository.addLocation(loc)
    }

    fun deleteVehicle(id: Int) = viewModelScope.launch { repository.deleteVehicle(id) }
    fun saveVehicle(name: String, type: String, capacity: Double, fuel: String, detail: String) = viewModelScope.launch {
        repository.addVehicle(VehicleProfile(name = name, type = type, tankCapacity = capacity, fuelType = fuel, detail = detail))
    }

    // Pricing calculation wrapper
    fun getPricingDetails(): Triple<Double, Double, Double> {
        val pricing = adminPricing.value ?: AdminPricing()
        val currentPrice = if (selectedFuelType.value == "Petrol") pricing.petrolPrice else pricing.dieselPrice
        
        // Find if selected address has a geofence surge
        val matchedZone = geofenceZones.value.firstOrNull { it.pinCode == (_selectedAddress.value?.pinCode ?: "") }
        val multiplier = matchedZone?.surgeMultiplier ?: 1.0
        val finalPrice = currentPrice * multiplier

        val qty = when {
            _orderInLitres.value -> _fuelInputStr.value.toDoubleOrNull() ?: 20.0
            else -> {
                val amt = _fuelInputStr.value.toDoubleOrNull() ?: 1000.0
                amt / finalPrice
            }
        }

        val baseCost = qty * finalPrice
        val discount = if (_appliedPromoCode.value == "FUELZIP50") 50.0 else 0.0
        val finalAmount = max(0.0, baseCost + pricing.deliveryFee - discount)

        return Triple(qty, finalPrice, finalAmount)
    }

    fun applyPromo() {
        if (_promoInput.value.uppercase() == "FUELZIP50") {
            _appliedPromoCode.value = "FUELZIP50"
        } else {
            _appliedPromoCode.value = null
        }
    }

    fun removePromo() {
        _appliedPromoCode.value = null
        _promoInput.value = ""
    }

    // Place fuel order
    fun placeFuelOrder() {
        val qtyAndAmount = getPricingDetails()
        val address = _selectedAddress.value ?: SavedLocation(label = "Custom Spot", address = "HSR Layout Sector 4", lat = 12.9100, lng = 77.6400)
        
        // Setup initial driver RAMESH
        val driverId = 1
        val driverName = "Ramesh Kumar"
        val driverPhone = "+91 91234 56789"

        val order = FuelOrder(
            fuelType = _selectedFuelType.value,
            quantity = qtyAndAmount.first,
            amount = qtyAndAmount.third,
            isByLitres = _orderInLitres.value,
            deliveryOption = _deliveryOption.value,
            scheduledTime = if (_deliveryOption.value == "Schedule") _scheduledTimeInput.value else "Instant Delivery",
            addressLabel = address.label,
            addressText = address.address,
            lat = address.lat,
            lng = address.lng,
            status = "PLACED",
            paymentOption = _selectedPaymentOption.value,
            isPaid = _selectedPaymentOption.value != "Cash on Delivery",
            etaInMinutes = 18,
            driverId = driverId,
            driverName = driverName,
            driverPhone = driverPhone,
            promoCodeApplied = _appliedPromoCode.value
        )

        viewModelScope.launch {
            val orderId = repository.createOrder(order)
            val updatedOrder = order.copy(id = orderId.toInt())
            _activeSelectedOrder.value = updatedOrder
            selectOrder(updatedOrder)
            
            // Post Welcome notifications and initial support log
            repository.sendMessage(SupportMessage(orderId = orderId.toInt(), senderRole = "SYSTEM", text = "🚨 Order #${orderId} received. Initiating automated GPS tanker assignment."))
            repository.sendMessage(SupportMessage(orderId = orderId.toInt(), senderRole = "SYSTEM", text = "🚚 Tanker (Jet Bowser-A) assigned to driver Ramesh Kumar (PESO-Certified)."))

            // Trigger simulator driver automation
            delay(1000)
            startDriverMockAutomation(orderId.toInt())
        }
    }

    // Track delivery progress on-demand
    fun selectOrder(order: FuelOrder) {
        _activeSelectedOrder.value = order
        // Bind dynamic support logs
        viewModelScope.launch {
            repository.getSupportMessages(order.id).collect {
                _activeSupportMessages.value = it
            }
        }
        // Sync starting simulated driver coordinates
        _simulatedDriverLat.value = 12.9716 // Center default
        _simulatedDriverLng.value = 77.5946
        restartLiveTracking(order)
    }

    // Chat function
    fun sendSupportChat() {
        val order = _activeSelectedOrder.value ?: return
        if (_supportInput.value.trim().isEmpty()) return
        
        val chatText = _supportInput.value
        _supportInput.value = ""

        viewModelScope.launch {
            repository.sendMessage(SupportMessage(orderId = order.id, senderRole = "CUSTOMER", text = chatText))
            
            // Sim automated driver replies
            delay(1500)
            val responses = listOf(
                "Got it, copy that. I am carefully maneuvering through traffic with 3,000L fuel cargo.",
                "Yes, checking instructions. Moving steadily. ETA looks like 10-12 minutes.",
                "Thank you. Safety checks are ready at my end. Please ensure clear space for tanker earthing connection.",
                "Roger. On it right now!"
            )
            repository.sendMessage(
                SupportMessage(
                    orderId = order.id,
                    senderRole = "DRIVER",
                    text = responses.random()
                )
            )
        }
    }

    // Driver checklists toggle
    fun toggleChecklist(item: String) {
        when(item) {
            "extinguisher" -> _checklistFireExtinguisher.value = !_checklistFireExtinguisher.value
            "seal" -> _checklistNozzleSeal.value = !_checklistNozzleSeal.value
            "earthing" -> _checklistEarthing.value = !_checklistEarthing.value
            "double" -> _checklistDoubleChecked.value = !_checklistDoubleChecked.value
        }
    }

    fun isAllChecked(): Boolean {
        return _checklistFireExtinguisher.value && _checklistNozzleSeal.value && _checklistEarthing.value && _checklistDoubleChecked.value
    }

    // Driver Simulation triggers
    fun driverAcceptOrder(orderId: Int) = viewModelScope.launch {
        val order = repository.getOrderById(orderId) ?: return@launch
        val updated = order.copy(status = "ACCEPTED", etaInMinutes = 12)
        repository.updateOrder(updated)
        _activeSelectedOrder.value = updated
        repository.sendMessage(SupportMessage(orderId = order.id, senderRole = "SYSTEM", text = "✅ Driver accepted order. Pre-departure and GPS dispatch finalized."))
    }

    fun driverEnRouteOrder(orderId: Int) = viewModelScope.launch {
        val order = repository.getOrderById(orderId) ?: return@launch
        val updated = order.copy(status = "ARRIVED", etaInMinutes = 0)
        repository.updateOrder(updated)
        _activeSelectedOrder.value = updated
        repository.sendMessage(SupportMessage(orderId = order.id, senderRole = "DRIVER", text = "🚚 I have successfully parked outside your spot. Preparing containment bay for pre-dispense safety check."))
    }

    fun driverVerifyChecklist(orderId: Int) = viewModelScope.launch {
        if (!isAllChecked()) return@launch
        val order = repository.getOrderById(orderId) ?: return@launch
        val updated = order.copy(status = "SAFETY_CHECK", safetyCheckPassed = true)
        repository.updateOrder(updated)
        _activeSelectedOrder.value = updated
        repository.sendMessage(SupportMessage(orderId = order.id, senderRole = "SYSTEM", text = "🛡️ Safety checklist successfully locked. Earthing confirmed. Nozzle isolation active."))
    }

    fun driverDispenseFuel(orderId: Int) = viewModelScope.launch {
        val order = repository.getOrderById(orderId) ?: return@launch
        _isDispensingActive.value = true
        _liveDispensedLitres.value = 0.0
        
        // Sim dynamic progress dispensing flow
        viewModelScope.launch {
            val amountToDispense = order.quantity
            while (_liveDispensedLitres.value < amountToDispense && _isDispensingActive.value) {
                delay(200)
                _liveDispensedLitres.value = (_liveDispensedLitres.value + (amountToDispense / 15.0)).coerceAtMost(amountToDispense)
            }
            _isDispensingActive.value = false
            
            // Lock as dispensing complete state
            val updated = order.copy(status = "DISPENSING", quantityDispensed = amountToDispense)
            repository.updateOrder(updated)
            _activeSelectedOrder.value = updated
            repository.sendMessage(SupportMessage(orderId = order.id, senderRole = "DRIVER", text = "⚡ Dispensed exactly ${String.format("%.2f", amountToDispense)} Litres. Meter logged. Ready for digital signature."))
        }
    }

    fun driverCompleteDelivery(orderId: Int, signature: String) = viewModelScope.launch {
        val order = repository.getOrderById(orderId) ?: return@launch
        val updated = order.copy(status = "COMPLETED", isPaid = true, signatureBase64 = signature, etaInMinutes = 0)
        repository.updateOrder(updated)
        _activeSelectedOrder.value = updated

        // Track stocks reduction
        val driver = repository.getDriverById(order.driverId)
        if (driver != null) {
            val updatedDriver = driver.copy(
                remainingStock = max(0.0, driver.remainingStock - order.quantity),
                dailyEarnings = driver.dailyEarnings + (order.amount * 0.08) // 8% commission
            )
            repository.updateDriver(updatedDriver)
        }

        repository.sendMessage(SupportMessage(orderId = order.id, senderRole = "SYSTEM", text = "🏁 Mission Complete. Digital receipt generated. Thank you for refueling safely with FuelZip!"))
    }

    // Submit user ratings and feedback
    fun submitCustomerRating(orderId: Int, rating: Int, feedback: String) = viewModelScope.launch {
        val order = repository.getOrderById(orderId) ?: return@launch
        val updated = order.copy(rating = rating, feedback = feedback)
        repository.updateOrder(updated)
        _activeSelectedOrder.value = updated
    }

    // Simulation Loop: updates partner movement ticks automatically
    private fun startDriverMockAutomation(orderId: Int) {
        trackingJob?.cancel()
        trackingJob = viewModelScope.launch {
            // STEP 1: Wait loaded -> ACCEPTED
            delay(5000)
            driverAcceptOrder(orderId)

            // STEP 2: Progress locations
            val targetLat = _selectedAddress.value?.lat ?: 12.9128
            val targetLng = _selectedAddress.value?.lng ?: 77.6387
            val startLat = 12.9716
            val startLng = 77.5946

            val steps = 8
            for (step in 1..steps) {
                delay(3000)
                val ratio = step.toDouble() / steps.toDouble()
                _simulatedDriverLat.value = startLat + (targetLat - startLat) * ratio
                _simulatedDriverLng.value = startLng + (targetLng - startLng) * ratio
                
                // update current active matching order state
                val order = repository.getOrderById(orderId)
                if (order != null && order.status == "ACCEPTED") {
                    val progressEta = max(2, 12 - (12 * step / steps))
                    val refreshedOrder = order.copy(etaInMinutes = progressEta)
                    repository.updateOrder(refreshedOrder)
                    if (_activeSelectedOrder.value?.id == orderId) {
                        _activeSelectedOrder.value = refreshedOrder
                    }
                }
            }

            // arrived at spot
            driverEnRouteOrder(orderId)
        }
    }

    private fun restartLiveTracking(order: FuelOrder) {
        // Keeps coords matched if re-selected post complete
        if (order.status == "COMPLETED") {
            _simulatedDriverLat.value = order.lat
            _simulatedDriverLng.value = order.lng
        }
    }

    // Admin commands
    fun approveDriver(id: Int) = viewModelScope.launch {
        val driver = repository.getDriverById(id) ?: return@launch
        repository.updateDriver(driver.copy(isApproved = true, complianceStatus = "Verified"))
    }

    fun modifyPricing(petrol: Double, diesel: Double, deliveryFee: Double) = viewModelScope.launch {
        val current = repository.getDirectPricing() ?: AdminPricing()
        repository.savePricing(current.copy(petrolPrice = petrol, dieselPrice = diesel, deliveryFee = deliveryFee))
    }

    fun addGeofenceZone(name: String, city: String, isBlocked: Boolean, pin: String, surge: Double) = viewModelScope.launch {
        repository.addGeofence(GeofenceZone(zoneName = name, city = city, isBlocked = isBlocked, pinCode = pin, surgeMultiplier = surge))
    }

    fun deleteGeofenceZone(id: Int) = viewModelScope.launch {
        repository.deleteGeofence(id)
    }

    override fun onCleared() {
        super.onCleared()
        trackingJob?.cancel()
    }
}
