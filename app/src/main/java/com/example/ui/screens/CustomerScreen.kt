package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.*
import com.example.ui.FuelViewModel
import com.example.ui.components.MapSimulator
import com.example.ui.theme.*

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun CustomerScreen(
    viewModel: FuelViewModel,
    modifier: Modifier = Modifier
) {
    val user by viewModel.userProfile.collectAsState()
    val locations by viewModel.savedLocations.collectAsState()
    val vehicles by viewModel.vehicleProfiles.collectAsState()
    val orders by viewModel.allOrders.collectAsState()
    val pricing by viewModel.adminPricing.collectAsState()
    val activeOrder by viewModel.activeSelectedOrder.collectAsState()

    // Screen tabs: "REFUEL", "TRACKING", "PROMOS"
    var selectedTab by remember { mutableStateOf("REFUEL") }

    if (user?.isLoggedIn != true) {
        // Authenticating
        CustomerLoginView(viewModel)
    } else {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(CharcoalDark)
        ) {
            // Elegant Tab Selectors
            TabRow(
                selectedTabIndex = when (selectedTab) {
                    "REFUEL" -> 0
                    "TRACKING" -> 1
                    else -> 2
                },
                containerColor = CharcoalDark,
                contentColor = FuelOrange,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[when (selectedTab) {
                            "REFUEL" -> 0
                            "TRACKING" -> 1
                            else -> 2
                        }]),
                        color = FuelOrange
                    )
                }
            ) {
                Tab(
                    selected = selectedTab == "REFUEL",
                    onClick = { selectedTab = "REFUEL" },
                    text = { Text("⚡ Request Refuel", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = selectedTab == "TRACKING",
                    onClick = { 
                        selectedTab = "TRACKING"
                        // Select the latest order by default if available
                        if (activeOrder == null && orders.isNotEmpty()) {
                            viewModel.selectOrder(orders.first())
                        }
                    },
                    text = { 
                        BadgedBox(
                            badge = {
                                val activeCount = orders.count { it.status != "COMPLETED" && it.status != "CANCELLED" }
                                if (activeCount > 0) {
                                    Badge(containerColor = FuelOrange) {
                                        Text(activeCount.toString(), color = Color.Black)
                                    }
                                }
                            }
                        ) {
                            Text("🚚 Tracking & History", fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp))
                        }
                    }
                )
                Tab(
                    selected = selectedTab == "PROMOS",
                    onClick = { selectedTab = "PROMOS" },
                    text = { Text("🎁 Referrals", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                )
            }

            // Screen Switcher
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when (selectedTab) {
                    "REFUEL" -> RequestRefuelTab(viewModel = viewModel, locations = locations, vehicles = vehicles, pricing = pricing)
                    "TRACKING" -> TrackingAndHistoryTab(viewModel = viewModel, orders = orders, activeOrder = activeOrder)
                    "PROMOS" -> PromoAndReferralTab(viewModel = viewModel, user = user)
                }
            }
        }
    }
}

@Composable
fun CustomerLoginView(viewModel: FuelViewModel) {
    val authPhone by viewModel.authPhone.collectAsState()
    val otpInput by viewModel.otpInput.collectAsState()
    val error by viewModel.authError.collectAsState()
    var otpSent by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CharcoalDark)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {
            // Elegant Branded Badge Logo
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .background(Color(0xFF2E2E36), RoundedCornerShape(24.dp))
                    .border(2.dp, FuelOrange, RoundedCornerShape(24.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.LocalGasStation,
                    contentDescription = "FuelZip Logo",
                    tint = FuelOrange,
                    modifier = Modifier.size(45.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "FUELZIP",
                color = TextLight,
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 2.sp
            )
            Text(
                text = "On-Demand Premium Fuel Delivery",
                color = TextGray,
                fontSize = 13.sp,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Auth Login Card
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceDarkCard),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Sign In with Mobile Number",
                        color = TextLight,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    TextField(
                        value = authPhone,
                        onValueChange = { viewModel.setPhone(it) },
                        label = { Text("Mobile Number") },
                        placeholder = { Text("+91 98765 43210") },
                        prefix = { Text("🇮🇳  ") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = AccentSlate,
                            unfocusedContainerColor = AccentSlate,
                            focusedIndicatorColor = FuelOrange,
                            unfocusedIndicatorColor = Color.Transparent,
                            focusedTextColor = TextLight,
                            unfocusedTextColor = TextLight,
                            focusedLabelColor = FuelOrange,
                            unfocusedLabelColor = TextGray
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("phone_input")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    if (otpSent) {
                        TextField(
                            value = otpInput,
                            onValueChange = { viewModel.setOtp(it) },
                            label = { Text("One-Time Passcode (OTP)") },
                            placeholder = { Text("Enter 4 digits (Try 1234)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = AccentSlate,
                                unfocusedContainerColor = AccentSlate,
                                focusedIndicatorColor = FuelOrange,
                                unfocusedIndicatorColor = Color.Transparent,
                                focusedTextColor = TextLight,
                                unfocusedTextColor = TextLight,
                                focusedLabelColor = FuelOrange,
                                unfocusedLabelColor = TextGray
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("otp_input")
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Simulation OTP sent. Enter 1234 to log in.",
                            color = GasolineGold,
                            fontSize = 11.sp,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Start
                        )
                    }

                    if (error != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = error ?: "",
                            color = AlertRed,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = {
                            if (!otpSent) {
                                if (authPhone.trim().isNotEmpty()) {
                                    otpSent = true
                                }
                            } else {
                                viewModel.verifyOtp()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = FuelOrange, contentColor = Color.Black),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("verify_button")
                    ) {
                        Text(
                            text = if (!otpSent) "Send OTP Verification" else "Verify Codes & Continue",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Sandbox Bypass options
            Button(
                onClick = {
                    viewModel.setPhone("+91 99999 00000")
                    viewModel.setOtp("1234")
                    viewModel.verifyOtp()
                },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = GasolineGold),
                border = BorderStroke(1.dp, GasolineGold.copy(alpha = 0.4f)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(0.8f)
            ) {
                Icon(imageVector = Icons.Default.Launch, contentDescription = "Bypass", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Instant Demo Bypass Pass", fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun RequestRefuelTab(
    viewModel: FuelViewModel,
    locations: List<SavedLocation>,
    vehicles: List<VehicleProfile>,
    pricing: AdminPricing?
) {
    val scope = rememberCoroutineScope()
    val selectedFuelType by viewModel.selectedFuelType.collectAsState()
    val orderInLitres by viewModel.orderInLitres.collectAsState()
    val fuelInputStr by viewModel.fuelInputStr.collectAsState()
    val selectedAddress by viewModel.selectedAddress.collectAsState()
    val deliveryOption by viewModel.deliveryOption.collectAsState()
    val scheduledTimeInput by viewModel.scheduledTimeInput.collectAsState()
    val selectedPaymentOption by viewModel.selectedPaymentOption.collectAsState()
    val promoInput by viewModel.promoInput.collectAsState()
    val appliedPromoCode by viewModel.appliedPromoCode.collectAsState()

    var showAddAddressDialog by remember { mutableStateOf(false) }
    var showAddVehicleDialog by remember { mutableStateOf(false) }

    // Forms Inputs Dialog values
    var newAddressLabel by remember { mutableStateOf("") }
    var newAddressText by remember { mutableStateOf("") }
    var newAddressPin by remember { mutableStateOf("") }

    var newVehicleName by remember { mutableStateOf("") }
    var newVehicleType by remember { mutableStateOf("Car") }
    var newVehicleCapacity by remember { mutableStateOf("") }
    var newVehicleFuel by remember { mutableStateOf("Petrol") }
    var newVehicleDetail by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Live Price Ribbon Header
        Card(
            colors = CardDefaults.cardColors(containerColor = SurfaceDarkCard),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(SafetyGreen, RoundedCornerShape(50))
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Government Rates Live Bangalore", color = TextGray, fontSize = 11.sp)
                        Text(" (PESO Approved)", color = FuelOrange, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row {
                        Text(
                            text = "Petrol: ₹${pricing?.petrolPrice ?: 101.40}/L",
                            color = TextLight,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Text(
                            text = "Diesel: ₹${pricing?.dieselPrice ?: 89.60}/L",
                            color = TextLight,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Icon(
                    imageVector = Icons.Default.TrendingUp,
                    contentDescription = "Trend up",
                    tint = SafetyGreen,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 1. Selector Location Area
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("📍 Select Delivery Spot", color = TextLight, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Text(
                text = "+ Add Spot",
                color = FuelOrange,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { showAddAddressDialog = true }
            )
        }
        Spacer(modifier = Modifier.height(8.dp))

        if (locations.isEmpty()) {
            Text("No saved delivery locations. Add one to schedule tanker dispatch.", color = TextGray, fontSize = 12.sp)
        } else {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(locations) { loc ->
                    val isSelected = selectedAddress?.id == loc.id
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) FuelOrange.copy(alpha = 0.2f) else SurfaceDarkCard
                        ),
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (isSelected) FuelOrange else Color(0xFF2E2E36)
                        ),
                        modifier = Modifier
                            .width(160.dp)
                            .clickable { viewModel.setAddress(loc) }
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = loc.label,
                                    color = TextLight,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                                Spacer(modifier = Modifier.weight(1f))
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Selected",
                                        tint = FuelOrange,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = loc.address,
                                color = TextGray,
                                fontSize = 10.sp,
                                maxLines = 2,
                                lineHeight = 12.sp,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 2. Select Vehicle / Equipment Profiles
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("🚗 Target Vehicle / Equipment", color = TextLight, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Text(
                text = "+ Add Vehicle",
                color = FuelOrange,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { showAddVehicleDialog = true }
            )
        }
        Spacer(modifier = Modifier.height(8.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(vehicles) { v ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = SurfaceDarkCard),
                    border = BorderStroke(1.dp, Color(0xFF2E2E36)),
                    modifier = Modifier.width(150.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = when (v.type) {
                                "Car" -> Icons.Default.DirectionsCar
                                "Bike" -> Icons.Default.TwoWheeler
                                "Generator" -> Icons.Default.ElectricalServices
                                else -> Icons.Default.Construction
                            },
                            contentDescription = "type icon",
                            tint = GasolineGold,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(v.name, color = TextLight, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text("${v.tankCapacity}L (${v.fuelType})", color = TextGray, fontSize = 10.sp)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 3. Fuel Input Specifications Card
        Card(
            colors = CardDefaults.cardColors(containerColor = SurfaceDarkCard),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("⛽ Configure Dispense Quantity", color = TextLight, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(12.dp))

                // Fuel Type Selector
                Row(modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = { viewModel.setFuelType("Petrol") },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (selectedFuelType == "Petrol") FuelOrange else AccentSlate,
                            contentColor = if (selectedFuelType == "Petrol") Color.Black else TextLight
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(38.dp)
                    ) {
                        Text("Petrol (Speed Unleaded)", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { viewModel.setFuelType("Diesel") },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (selectedFuelType == "Diesel") GasolineGold else AccentSlate,
                            contentColor = if (selectedFuelType == "Diesel") Color.Black else TextLight
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(38.dp)
                    ) {
                        Text("Diesel (Refined Oil)", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Measurement Type Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Select Measuring Mode:", color = TextGray, fontSize = 12.sp)
                    Row {
                        Text(
                            "Litres (Qty)",
                            color = if (orderInLitres) FuelOrange else TextGray,
                            fontSize = 12.sp,
                            fontWeight = if (orderInLitres) FontWeight.Bold else FontWeight.Normal,
                            modifier = Modifier.clickable { viewModel.setOrderInLitres(true) }
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            "Amount (₹)",
                            color = if (!orderInLitres) FuelOrange else TextGray,
                            fontSize = 12.sp,
                            fontWeight = if (!orderInLitres) FontWeight.Bold else FontWeight.Normal,
                            modifier = Modifier.clickable { viewModel.setOrderInLitres(false) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Numerical Quantity Input
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    TextField(
                        value = fuelInputStr,
                        onValueChange = { viewModel.setFuelInput(it) },
                        label = { Text(if (orderInLitres) "Quantity (Litres)" else "Budget Amount (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = AccentSlate,
                            unfocusedContainerColor = AccentSlate,
                            focusedIndicatorColor = FuelOrange,
                            unfocusedIndicatorColor = Color.Transparent,
                            focusedTextColor = TextLight,
                            unfocusedTextColor = TextLight,
                            focusedLabelColor = FuelOrange,
                            unfocusedLabelColor = TextGray
                        ),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("fuel_quantity_input")
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = if (orderInLitres) "Litres" else "₹ Amount",
                        color = GasolineGold,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Shortcuts
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val listShorts = if (orderInLitres) listOf("10", "20", "50", "150", "500") else listOf("500", "1000", "2500", "5000")
                    listShorts.forEach { item ->
                        Box(
                            modifier = Modifier
                                .background(AccentSlate, RoundedCornerShape(6.dp))
                                .clickable { viewModel.setFuelInput(item) }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = if (orderInLitres) "+${item}L" else "₹$item",
                                color = TextLight,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 4. Promotions / Promocode section
        Card(
            colors = CardDefaults.cardColors(containerColor = SurfaceDarkCard),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(imageVector = Icons.Default.CardGiftcard, contentDescription = "promo", tint = FuelOrange)
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Apply Promotional Offer Code", color = TextLight, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text("Try standard code: FUELZIP50 for ₹50 discount", color = TextGray, fontSize = 10.sp)
                }
                Spacer(modifier = Modifier.width(8.dp))
                TextField(
                    value = promoInput,
                    onValueChange = { viewModel.setPromoInput(it) },
                    placeholder = { Text("Code", fontSize = 10.sp) },
                    singleLine = true,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = AccentSlate,
                        unfocusedContainerColor = AccentSlate,
                        focusedIndicatorColor = FuelOrange,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedTextColor = TextLight,
                        unfocusedTextColor = TextLight
                    ),
                    modifier = Modifier.width(100.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = { viewModel.applyPromo() },
                    colors = ButtonDefaults.buttonColors(containerColor = FuelOrange, contentColor = Color.Black),
                    contentPadding = PaddingValues(horizontal = 8.dp),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.height(36.dp)
                ) {
                    Text("Apply", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Promo Applied banner
        if (appliedPromoCode != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SafetyGreen.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("🎉 Code FUELZIP50 Applied. Extra ₹50 discount deducted!", color = SafetyGreen, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Remove",
                    tint = SafetyGreen,
                    modifier = Modifier
                        .size(16.dp)
                        .clickable { viewModel.removePromo() }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 5. Delivery scheduling options
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (deliveryOption == "Deliver Now") FuelOrange.copy(alpha = 0.15f) else SurfaceDarkCard
                ),
                border = BorderStroke(1.dp, if (deliveryOption == "Deliver Now") FuelOrange else Color(0xFF2E2E36)),
                modifier = Modifier
                    .weight(1f)
                    .clickable { viewModel.setDeliveryOption("Deliver Now") }
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("🚀 Deliver Now", color = TextLight, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text("Bowsers dispatched instantly. 15-20 min ETA.", color = TextGray, fontSize = 10.sp)
                }
            }

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (deliveryOption == "Schedule") FuelOrange.copy(alpha = 0.15f) else SurfaceDarkCard
                ),
                border = BorderStroke(1.dp, if (deliveryOption == "Schedule") FuelOrange else Color(0xFF2E2E36)),
                modifier = Modifier
                    .weight(1f)
                    .clickable { viewModel.setDeliveryOption("Schedule") }
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("📅 Schedule for Later", color = TextLight, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    TextField(
                        value = scheduledTimeInput,
                        onValueChange = { viewModel.setScheduledTime(it) },
                        textStyle = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        singleLine = true,
                        colors = TextFieldDefaults.colors(
                            focusedTextColor = TextLight,
                            unfocusedTextColor = TextLight,
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 6. Payment method chooser
        Text("💳 Select Payment Gateway / Sandbox", color = TextLight, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("UPI", "Card", "Wallet", "Cash on Delivery").forEach { opt ->
                val isPaySel = selectedPaymentOption == opt
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (isPaySel) GasolineGold.copy(alpha = 0.2f) else SurfaceDarkCard
                    ),
                    border = BorderStroke(1.dp, if (isPaySel) GasolineGold else Color(0xFF2E2E36)),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { viewModel.setPaymentOption(opt) }
                ) {
                    Box(modifier = Modifier.padding(10.dp), contentAlignment = Alignment.Center) {
                        Text(opt, color = TextLight, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // 7. Dynamic Bill summary receipts
        val billStats = viewModel.getPricingDetails()
        val formattedQty = String.format("%.2f", billStats.first)
        val formattedPrice = String.format("%.2f", billStats.second)
        val formattedTotal = String.format("%.2f", billStats.third)

        Card(
            colors = CardDefaults.cardColors(containerColor = SurfaceDarkCard),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("🧾 Billing Calculation Snapshot", color = TextLight, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Fuel Substance Type:", color = TextGray, fontSize = 12.sp)
                    Text("$selectedFuelType (Refined)", color = TextLight, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Dispensing Volume:", color = TextGray, fontSize = 12.sp)
                    Text("$formattedQty L", color = TextLight, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Unit Price (Bangalore Zone):", color = TextGray, fontSize = 12.sp)
                    Text("₹$formattedPrice / L", color = TextLight, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Standard Safety Delivery Fee:", color = TextGray, fontSize = 12.sp)
                    Text("₹${pricing?.deliveryFee ?: 50.0}", color = TextLight, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }
                if (appliedPromoCode != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Discount (FUELZIP50):", color = SafetyGreen, fontSize = 12.sp)
                        Text("-₹50.00", color = SafetyGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Divider(color = Color(0xFF2E2E36))
                Spacer(modifier = Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Total Amount (Incl. Taxes):", color = TextLight, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text("₹$formattedTotal", color = FuelOrange, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // 8. Place Order CTA Button
        Button(
            onClick = { viewModel.placeFuelOrder() },
            colors = ButtonDefaults.buttonColors(containerColor = FuelOrange, contentColor = Color.Black),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("place_order_button")
        ) {
            Icon(imageVector = Icons.Default.Payments, contentDescription = "pay button", modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Authorize & Securely Dispatched Tanker", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
        }

        Spacer(modifier = Modifier.height(48.dp))
    }

    // Modal dialogs setups
    if (showAddAddressDialog) {
        Dialog(onDismissRequest = { showAddAddressDialog = false }) {
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceDarkCard),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.padding(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("📍 Save Delivery Location PIN", color = TextLight, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))
                    TextField(value = newAddressLabel, onValueChange = { newAddressLabel = it }, label = { Text("Label (e.g. Site C, My Home)") })
                    Spacer(modifier = Modifier.height(8.dp))
                    TextField(value = newAddressText, onValueChange = { newAddressText = it }, label = { Text("Street Address Details") })
                    Spacer(modifier = Modifier.height(8.dp))
                    TextField(value = newAddressPin, onValueChange = { newAddressPin = it }, label = { Text("PIN Code (e.g. 560102)") })
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = { showAddAddressDialog = false }) { Text("Cancel") }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (newAddressLabel.isNotEmpty() && newAddressText.isNotEmpty()) {
                                    viewModel.saveLocation(newAddressLabel, newAddressText, newAddressPin)
                                    showAddAddressDialog = false
                                    // Flush
                                    newAddressLabel = ""
                                    newAddressText = ""
                                    newAddressPin = ""
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = FuelOrange)
                        ) {
                            Text("Save Location")
                        }
                    }
                }
            }
        }
    }

    if (showAddVehicleDialog) {
        Dialog(onDismissRequest = { showAddVehicleDialog = false }) {
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceDarkCard),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.padding(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("🚗 Save Vehicle / GenSet Profile", color = TextLight, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))
                    TextField(value = newVehicleName, onValueChange = { newVehicleName = it }, label = { Text("Vehicle Name/Model") })
                    Spacer(modifier = Modifier.height(8.dp))
                    Row {
                        listOf("Car", "Generator", "Construction").forEach { type ->
                            Box(
                                modifier = Modifier
                                    .background(if (newVehicleType == type) FuelOrange else AccentSlate)
                                    .clickable { newVehicleType = type }
                                    .padding(8.dp)
                            ) {
                                Text(type, fontSize = 10.sp, color = if (newVehicleType == type) Color.Black else TextLight)
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    TextField(value = newVehicleCapacity, onValueChange = { newVehicleCapacity = it }, label = { Text("Tank Capacity (Litres)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                    Spacer(modifier = Modifier.height(8.dp))
                    Row {
                        listOf("Petrol", "Diesel").forEach { fuel ->
                            Box(
                                modifier = Modifier
                                    .background(if (newVehicleFuel == fuel) GasolineGold else AccentSlate)
                                    .clickable { newVehicleFuel = fuel }
                                    .padding(8.dp)
                            ) {
                                Text(fuel, fontSize = 10.sp, color = if (newVehicleFuel == fuel) Color.Black else TextLight)
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    TextField(value = newVehicleDetail, onValueChange = { newVehicleDetail = it }, label = { Text("License Plate / ID") })
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = { showAddVehicleDialog = false }) { Text("Cancel") }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (newVehicleName.isNotEmpty() && newVehicleCapacity.toDoubleOrNull() != null) {
                                    viewModel.saveVehicle(newVehicleName, newVehicleType, newVehicleCapacity.toDouble(), newVehicleFuel, newVehicleDetail)
                                    showAddVehicleDialog = false
                                    // Flush
                                    newVehicleName = ""
                                    newVehicleCapacity = ""
                                    newVehicleDetail = ""
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = FuelOrange)
                        ) {
                            Text("Save Vehicle")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TrackingAndHistoryTab(
    viewModel: FuelViewModel,
    orders: List<FuelOrder>,
    activeOrder: FuelOrder?
) {
    val driverLat by viewModel.simulatedDriverLat.collectAsState()
    val driverLng by viewModel.simulatedDriverLng.collectAsState()
    val supportMessages by viewModel.activeSupportMessages.collectAsState()
    val supportInput by viewModel.supportInput.collectAsState()

    var showRatingBox by remember { mutableStateOf(false) }
    var ratingStars by remember { mutableStateOf(5) }
    var feedbackText by remember { mutableStateOf("") }

    if (orders.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(imageVector = Icons.Default.Inbox, contentDescription = "empty", tint = TextGray, modifier = Modifier.size(48.dp))
                Spacer(modifier = Modifier.height(12.dp))
                Text("No orders recorded yet.", color = TextLight, fontSize = 14.sp)
                Text("Go to 'Request Refuel' tab to summon a tanker.", color = TextGray, fontSize = 12.sp)
            }
        }
    } else {
        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
            // Live order tracker card
            if (activeOrder != null) {
                Text("🔴 Active Dispatch Progress", color = FuelOrange, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(10.dp))

                // GPS custom map canvas
                MapSimulator(
                    driverLat = driverLat,
                    driverLng = driverLng,
                    destLat = activeOrder.lat,
                    destLng = activeOrder.lng,
                    status = activeOrder.status
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Order specifications details
                Card(
                    colors = CardDefaults.cardColors(containerColor = SurfaceDarkCard),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text("Order ID: #ZIP-${activeOrder.id}", color = TextLight, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Text("Delivering to: ${activeOrder.addressLabel}", color = TextGray, fontSize = 11.sp)
                            }
                            Box(
                                modifier = Modifier
                                    .background(
                                        when(activeOrder.status) {
                                            "PLACED" -> Color.LightGray.copy(alpha = 0.2f)
                                            "ACCEPTED" -> FuelOrange.copy(alpha = 0.2f)
                                            "ARRIVED" -> GasolineGold.copy(alpha = 0.2f)
                                            "SAFETY_CHECK" -> SafetyGreen.copy(alpha = 0.2f)
                                            "DISPENSING" -> SafetyGreen.copy(alpha = 0.3f)
                                            "COMPLETED" -> SafetyGreen.copy(alpha = 0.4f)
                                            else -> Color.Gray.copy(alpha = 0.1f)
                                        },
                                        RoundedCornerShape(6.dp)
                                    )
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text(activeOrder.status, color = TextLight, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text("FUEL Cargo Speer", color = TextGray, fontSize = 11.sp)
                                Text("${activeOrder.quantity}L ${activeOrder.fuelType}", color = TextLight, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("ETA estimate", color = TextGray, fontSize = 11.sp)
                                Text(
                                    text = if (activeOrder.status == "COMPLETED") "Delivered" else "${activeOrder.etaInMinutes} Mins",
                                    color = GasolineGold,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Divider(color = Color(0xFF2E2E36))
                        Spacer(modifier = Modifier.height(12.dp))

                        // Driver details assignment
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(AccentSlate, RoundedCornerShape(50)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(imageVector = Icons.Default.Person, contentDescription = "driver", tint = FuelOrange)
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("Assigned Driver: ${activeOrder.driverName}", color = TextLight, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text("PESO Permit: ${if (activeOrder.safetyCheckPassed) "Checked & Earthing Active ✅" else "En Route"}", color = TextGray, fontSize = 10.sp)
                            }
                            Spacer(modifier = Modifier.weight(1f))
                            IconButton(onClick = { /* Simulated Call */ }) {
                                Icon(imageVector = Icons.Default.Phone, contentDescription = "phone", tint = SafetyGreen)
                            }
                        }

                        // Rating dialog prompt launch
                        if (activeOrder.status == "COMPLETED" && activeOrder.rating == 0) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = { showRatingBox = true },
                                colors = ButtonDefaults.buttonColors(containerColor = GasolineGold, contentColor = Color.Black),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(imageVector = Icons.Default.Star, contentDescription = "rating")
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Submit Post-delivery Safety Experience", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Dynamic Secure Chat Log Box inside Active Order
                Card(
                    colors = CardDefaults.cardColors(containerColor = SurfaceDarkCard),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Chat, contentDescription = "chat", tint = FuelOrange, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Secure Channel to Driver/MDU", color = TextLight, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                        
                        // messages stream
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(130.dp)
                                .padding(vertical = 8.dp)
                                .background(Color.Black.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                                .border(1.dp, Color(0xFF2E2E36), RoundedCornerShape(8.dp))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                                    .padding(8.dp),
                                verticalArrangement = Arrangement.Bottom
                            ) {
                                supportMessages.forEach { msg ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = if (msg.senderRole == "CUSTOMER") Arrangement.End else Arrangement.Start
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .background(
                                                    color = when(msg.senderRole) {
                                                        "CUSTOMER" -> FuelOrange.copy(alpha = 0.61f)
                                                        "SYSTEM" -> Color.LightGray.copy(alpha = 0.12f)
                                                        else -> GasolineGold.copy(alpha = 0.4f)
                                                    },
                                                    shape = RoundedCornerShape(8.dp)
                                                )
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                                .padding(bottom = 2.dp)
                                        ) {
                                            Text(
                                                text = "${msg.senderRole}: ${msg.text}",
                                                color = TextLight,
                                                fontSize = 11.sp
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                }
                            }
                        }

                        // chat input
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            TextField(
                                value = supportInput,
                                onValueChange = { viewModel.setSupportInput(it) },
                                placeholder = { Text("Ask Ramesh regarding tanker safety or spot directions...", fontSize = 11.sp) },
                                singleLine = true,
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = AccentSlate,
                                    unfocusedContainerColor = AccentSlate,
                                    focusedTextColor = TextLight,
                                    unfocusedTextColor = TextLight
                                ),
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            IconButton(onClick = { viewModel.sendSupportChat() }) {
                                Icon(imageVector = Icons.AutoMirrored.Filled.Send, contentDescription = "Send channel", tint = FuelOrange)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Order History Panel
            Text("🗂️ Historic Refuel Receipts", color = TextLight, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(10.dp))

            orders.forEach { historical ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = SurfaceDarkCard),
                    border = BorderStroke(1.dp, Color(0xFF2E2E36)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clickable { viewModel.selectOrder(historical) }
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(
                                    if (historical.status == "COMPLETED") SafetyGreen.copy(alpha = 0.15f) else FuelOrange.copy(alpha = 0.15f),
                                    RoundedCornerShape(50)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (historical.status == "COMPLETED") Icons.Default.Check else Icons.Default.LocalGasStation,
                                contentDescription = "hist",
                                tint = if (historical.status == "COMPLETED") SafetyGreen else FuelOrange
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text("ZIP-${historical.id} | ${historical.quantity}L ${historical.fuelType}", color = TextLight, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text(historical.addressText, color = TextGray, fontSize = 10.sp, maxLines = 1)
                        }

                        Spacer(modifier = Modifier.width(8.dp))
                        Column(horizontalAlignment = Alignment.End) {
                            Text("₹${String.format("%.2f", historical.amount)}", color = FuelOrange, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text(historical.status, color = if (historical.status == "COMPLETED") SafetyGreen else GasolineGold, fontSize = 10.sp)
                        }
                    }
                }
            }
        }
    }

    // Submit Feedback Experience dialog details
    if (showRatingBox && activeOrder != null) {
        Dialog(onDismissRequest = { showRatingBox = false }) {
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceDarkCard),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.padding(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("⭐ Submit Safety Experience Rating", color = TextLight, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text("Kindly rate Ramesh's safety check and earthing grounding execution.", color = TextGray, fontSize = 11.sp, textAlign = TextAlign.Center)

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        (1..5).forEach { star ->
                            Icon(
                                imageVector = if (ratingStars >= star) Icons.Default.Star else Icons.Default.StarBorder,
                                contentDescription = "$star stars",
                                tint = GasolineGold,
                                modifier = Modifier
                                    .size(36.dp)
                                    .clickable { ratingStars = star }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    TextField(
                        value = feedbackText,
                        onValueChange = { feedbackText = it },
                        placeholder = { Text("Provide notes (e.g., Quick grounding, safe containment bay checks...)") },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = AccentSlate,
                            unfocusedContainerColor = AccentSlate,
                            focusedTextColor = TextLight,
                            unfocusedTextColor = TextLight
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        TextButton(onClick = { showRatingBox = false }) { Text("Skip") }
                        Button(
                            onClick = {
                                viewModel.submitCustomerRating(activeOrder.id, ratingStars, feedbackText)
                                showRatingBox = false
                                feedbackText = ""
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = FuelOrange, contentColor = Color.Black)
                        ) {
                            Text("Submit Review", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PromoAndReferralTab(
    viewModel: FuelViewModel,
    user: UserProfile?
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Referral illustration card
        Box(
            modifier = Modifier
                .size(100.dp)
                .background(FuelOrange.copy(alpha = 0.15f), RoundedCornerShape(50))
                .border(2.dp, FuelOrange, RoundedCornerShape(50)),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = Icons.Default.CardGiftcard, contentDescription = "referral", tint = FuelOrange, modifier = Modifier.size(48.dp))
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text("Invite Friends & Get Free Delivery!", color = TextLight, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Share the FuelZip convenience. Your friend gets ₹100 flat off their first refuel, and you get ₹50 cashbacks after their successful dispense!",
            color = TextGray,
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 12.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = SurfaceDarkCard),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("YOUR UNIQUE CODE", color = GasolineGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .background(AccentSlate, RoundedCornerShape(8.dp))
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "ZIPREFER50", color = TextLight, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                    Spacer(modifier = Modifier.width(12.dp))
                    Icon(imageVector = Icons.Default.ContentCopy, contentDescription = "copy", tint = FuelOrange, modifier = Modifier.size(18.dp))
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text("Current Active Referrals Status: ${user?.referralCount ?: 3} completed", color = TextLight, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = { /* Share Simulation */ },
            colors = ButtonDefaults.buttonColors(containerColor = FuelOrange, contentColor = Color.Black),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.fillMaxWidth(0.81f)
        ) {
            Icon(imageVector = Icons.Default.Share, contentDescription = "Share code")
            Spacer(modifier = Modifier.width(8.dp))
            Text("Invite WhatsApp/Telegram Friends", fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
    }
}
