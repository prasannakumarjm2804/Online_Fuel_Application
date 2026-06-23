package com.example.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.*
import com.example.ui.FuelViewModel
import com.example.ui.theme.*

@Composable
fun AdminScreen(
    viewModel: FuelViewModel,
    modifier: Modifier = Modifier
) {
    val drivers by viewModel.driverProfiles.collectAsState()
    val pricing by viewModel.adminPricing.collectAsState()
    val geofences by viewModel.geofenceZones.collectAsState()
    val orders by viewModel.allOrders.collectAsState()

    var showAddGeofenceDialog by remember { mutableStateOf(false) }

    // pricing slider temp bindings
    var petrolPriceInput by remember { mutableStateOf(101.40) }
    var dieselPriceInput by remember { mutableStateOf(89.60) }
    var deliveryFeeInput by remember { mutableStateOf(50.0) }

    // Init values once admin pricing loads
    LaunchedEffect(pricing) {
        pricing?.let {
            petrolPriceInput = it.petrolPrice
            dieselPriceInput = it.dieselPrice
            deliveryFeeInput = it.deliveryFee
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CharcoalDark)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Dashboard title
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = Icons.Default.AdminPanelSettings, contentDescription = "adm", tint = FuelOrange, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("FuelZip Central Control Hub", color = TextLight, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
        }
        Text("Centralised operational logistics dashboard (PESO regulatory server)", color = TextGray, fontSize = 11.sp)

        Spacer(modifier = Modifier.height(16.dp))

        // 1. ANALYTICS DIAGNOSTIC TICKERS
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val totalRevenue = orders.filter { it.status == "COMPLETED" }.sumOf { it.amount }
            val completedJobs = orders.count { it.status == "COMPLETED" }
            val averageRating = orders.filter { it.rating > 0 }.map { it.rating }.average().let { if (it.isNaN()) 5.0 else it }

            // stats card 1
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceDarkCard),
                modifier = Modifier.weight(1f).height(80.dp)
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text("TOTAL REVENUE", color = TextGray, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("₹${String.format("%.2f", totalRevenue)}", color = FuelOrange, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                    Text("$completedJobs safe refuels", color = TextGray, fontSize = 9.sp)
                }
            }

            // stats card 2
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceDarkCard),
                modifier = Modifier.weight(1f).height(80.dp)
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text("SAFETY RATE", color = TextGray, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("100% SECURE", color = SafetyGreen, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                    Text("All grounding locked", color = TextGray, fontSize = 9.sp)
                }
            }

            // stats card 3
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceDarkCard),
                modifier = Modifier.weight(1f).height(80.dp)
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text("CUSTOMER RETENTION", color = TextGray, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(String.format("%.1f ★", averageRating), color = GasolineGold, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                    Text("Excellent sentiment", color = TextGray, fontSize = 9.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 2. LIVE PRICE MANIPULATION CONTROLS
        Text("⚙️ Live Pricing Knobs (Instant Global Synced)", color = TextLight, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Spacer(modifier = Modifier.height(6.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = SurfaceDarkCard),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                // Petrol Slider
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Petrol Base Rate Price:", color = TextLight, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text("₹${String.format("%.2f", petrolPriceInput)} / Litre", color = FuelOrange, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Slider(
                    value = petrolPriceInput.toFloat(),
                    onValueChange = { petrolPriceInput = it.toDouble(); viewModel.modifyPricing(petrolPriceInput, dieselPriceInput, deliveryFeeInput) },
                    valueRange = 90.0f..120.0f,
                    colors = SliderDefaults.colors(
                        thumbColor = FuelOrange,
                        activeTrackColor = FuelOrange,
                        inactiveTrackColor = AccentSlate
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Diesel Slider
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Diesel Base Rate Price:", color = TextLight, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text("₹${String.format("%.2f", dieselPriceInput)} / Litre", color = GasolineGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Slider(
                    value = dieselPriceInput.toFloat(),
                    onValueChange = { dieselPriceInput = it.toDouble(); viewModel.modifyPricing(petrolPriceInput, dieselPriceInput, deliveryFeeInput) },
                    valueRange = 75.0f..105.0f,
                    colors = SliderDefaults.colors(
                        thumbColor = GasolineGold,
                        activeTrackColor = GasolineGold,
                        inactiveTrackColor = AccentSlate
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Delivery Fee
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Standard Safety Delivery Fee (₹):", color = TextLight, fontSize = 12.sp)
                    TextField(
                        value = deliveryFeeInput.toString(),
                        onValueChange = {
                            val fee = it.toDoubleOrNull()
                            if (fee != null) {
                                deliveryFeeInput = fee
                                viewModel.modifyPricing(petrolPriceInput, dieselPriceInput, deliveryFeeInput)
                            }
                        },
                        textStyle = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp, textAlign = TextAlign.End),
                        colors = TextFieldDefaults.colors(
                            focusedTextColor = TextLight,
                            unfocusedTextColor = TextLight,
                            focusedContainerColor = AccentSlate,
                            unfocusedContainerColor = Color.Transparent
                        ),
                        modifier = Modifier.width(80.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 3. SERVICE AREA GEOFENCE CONTROL
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("🛡️ Geofenced Municipal Zones", color = TextLight, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(
                text = "+ Add Geofence",
                color = FuelOrange,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { showAddGeofenceDialog = true }
            )
        }
        Spacer(modifier = Modifier.height(6.dp))

        geofences.forEach { zone ->
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceDarkCard),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .background(
                                if (zone.isBlocked) AlertRed.copy(alpha = 0.15f) else SafetyGreen.copy(alpha = 0.15f),
                                RoundedCornerShape(50)
                            )
                            .padding(8.dp)
                    ) {
                        Icon(
                            imageVector = if (zone.isBlocked) Icons.Default.Block else Icons.Default.CheckCircle,
                            contentDescription = "status",
                            tint = if (zone.isBlocked) AlertRed else SafetyGreen,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(zone.zoneName, color = TextLight, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text("PIN Code: ${zone.pinCode} | Multiplier: ${zone.surgeMultiplier}x", color = TextGray, fontSize = 10.sp)
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    IconButton(onClick = { viewModel.deleteGeofenceZone(zone.id) }) {
                        Icon(imageVector = Icons.Default.Delete, contentDescription = "delete", tint = AlertRed, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 4. COMPLIANCE & RE-APPROVAL BOARD
        Text("🚛 Fleet compliance & approvals (PESO Audit)", color = TextLight, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Text("Verify new driver registrations, licenses, insurance policies", color = TextGray, fontSize = 10.sp)
        Spacer(modifier = Modifier.height(6.dp))

        drivers.forEach { d ->
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceDarkCard),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(AccentSlate, RoundedCornerShape(50)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(imageVector = Icons.Default.Person, contentDescription = "d_icon", tint = FuelOrange)
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(d.name, color = TextLight, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .background(
                                            if (d.complianceStatus == "Verified") SafetyGreen.copy(alpha = 0.15f) else AlertRed.copy(alpha = 0.15f),
                                            RoundedCornerShape(4.dp)
                                        )
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(d.complianceStatus, color = if (d.complianceStatus == "Verified") SafetyGreen else AlertRed, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Text("Bowser Plate: ${d.vehiclePlate}", color = TextGray, fontSize = 9.sp)
                        }

                        // Approve Button action
                        if (d.complianceStatus != "Verified") {
                            Button(
                                onClick = { viewModel.approveDriver(d.id) },
                                colors = ButtonDefaults.buttonColors(containerColor = FuelOrange, contentColor = Color.Black),
                                shape = RoundedCornerShape(6.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                modifier = Modifier.height(28.dp)
                            ) {
                                Text("Approve PESO", fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Divider(color = Color(0xFF2E2E36))
                    Spacer(modifier = Modifier.height(6.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("License: ${d.licenseNumber}", color = TextGray, fontSize = 9.sp)
                        Text("Permit: ${d.fuelTransportPermit}", color = TextGray, fontSize = 9.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(48.dp))
    }

    // Add Geofence Dialog
    if (showAddGeofenceDialog) {
        var geoName by remember { mutableStateOf("") }
        var geoCity by remember { mutableStateOf("") }
        var geoPin by remember { mutableStateOf("") }
        var geoSurge by remember { mutableStateOf("1.0") }
        var geoBlocked by remember { mutableStateOf(false) }

        Dialog(onDismissRequest = { showAddGeofenceDialog = false }) {
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceDarkCard),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.padding(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("📍 Establish Municipal Geofence Zone", color = TextLight, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))
                    TextField(value = geoName, onValueChange = { geoName = it }, label = { Text("Zone Name (e.g., Koramangala block A)") })
                    Spacer(modifier = Modifier.height(8.dp))
                    TextField(value = geoCity, onValueChange = { geoCity = it }, label = { Text("City (e.g. Bengaluru)") })
                    Spacer(modifier = Modifier.height(8.dp))
                    TextField(value = geoPin, onValueChange = { geoPin = it }, label = { Text("Zone PIN code") })
                    Spacer(modifier = Modifier.height(8.dp))
                    TextField(value = geoSurge, onValueChange = { geoSurge = it }, label = { Text("Surge Multiplier (e.g., 1.25)") })
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = geoBlocked, onCheckedChange = { geoBlocked = it })
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Block all orders within this Zone (Restricted)", color = TextLight, fontSize = 11.sp)
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = { showAddGeofenceDialog = false }) { Text("Cancel") }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (geoName.isNotEmpty() && geoPin.isNotEmpty()) {
                                    viewModel.addGeofenceZone(geoName, geoCity, geoBlocked, geoPin, geoSurge.toDoubleOrNull() ?: 1.0)
                                    showAddGeofenceDialog = false
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = FuelOrange)
                        ) {
                            Text("Create Geofence")
                        }
                    }
                }
            }
        }
    }
}
