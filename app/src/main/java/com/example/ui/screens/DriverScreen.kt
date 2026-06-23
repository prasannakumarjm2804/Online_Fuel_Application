package com.example.ui.screens

import androidx.compose.animation.*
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

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun DriverScreen(
    viewModel: FuelViewModel,
    modifier: Modifier = Modifier
) {
    val drivers by viewModel.driverProfiles.collectAsState()
    val activeDriverId by viewModel.currentActiveDriverId.collectAsState()
    val orders by viewModel.allOrders.collectAsState()

    // Grab current selected driver details
    val currentDriver = drivers.firstOrNull { it.id == activeDriverId } ?: drivers.firstOrNull()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CharcoalDark)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Driver Switcher Ribbon
        Card(
            colors = CardDefaults.cardColors(containerColor = SurfaceDarkCard),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text("Select Simulated Bowser Driver Profile:", color = TextGray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    drivers.forEach { d ->
                        val isSelected = d.id == activeDriverId
                        Box(
                            modifier = Modifier
                                .background(
                                    if (isSelected) FuelOrange.copy(alpha = 0.2f) else AccentSlate,
                                    RoundedCornerShape(8.dp)
                                )
                                .border(1.dp, if (isSelected) FuelOrange else Color.Transparent, RoundedCornerShape(8.dp))
                                .clickable {
                                    viewModel.selectDriverProfile(d.id)
                                }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = d.name.substringBefore(" "),
                                    color = if (isSelected) FuelOrange else TextLight,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                if (!d.isApproved) {
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(imageVector = Icons.Default.Lock, contentDescription = "locked", tint = AlertRed, modifier = Modifier.size(10.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (currentDriver == null) {
            Text("No drivers instantiated. Contact support.", color = AlertRed)
            return
        }

        // Compliance check blockade!
        if (!currentDriver.isApproved) {
            Card(
                colors = CardDefaults.cardColors(containerColor = AlertRed.copy(alpha = 0.15f)),
                border = BorderStroke(1.dp, AlertRed),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(imageVector = Icons.Default.GppBad, contentDescription = "PESO fail", tint = AlertRed, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "PESO Compliance Status: PENDING APPROVED",
                        color = TextLight,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Dear ${currentDriver.name}, your fuel transport permit (${currentDriver.fuelTransportPermit}) has not yet been audited by the Petroleum and Explosives Safety Organisation (India). Driver capabilities are locked until Admin Approval is completed.",
                        color = TextGray,
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
            return
        }

        // 1. TOP STATS DISPATCH PANEL
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Fuel Cargo Tanker stock
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceDarkCard),
                modifier = Modifier
                    .weight(1f)
                    .height(100.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.LocalGasStation, contentDescription = "stock", tint = GasolineGold, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("MDU Cargo Level", color = TextGray, fontSize = 11.sp)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "${currentDriver.remainingStock} L",
                        color = TextLight,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text("Max Cap: ${currentDriver.tankerCapacity}L", color = TextGray, fontSize = 9.sp)
                    
                    // Simple progress bar
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = (currentDriver.remainingStock / currentDriver.tankerCapacity).toFloat(),
                        color = if (currentDriver.remainingStock < 300f) AlertRed else SafetyGreen,
                        trackColor = AccentSlate,
                        modifier = Modifier.fillMaxWidth().height(4.dp)
                    )
                }
            }

            // Driver earnings
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceDarkCard),
                modifier = Modifier
                    .weight(1f)
                    .height(100.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.CurrencyRupee, contentDescription = "earnings", tint = SafetyGreen, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Driver Commissions", color = TextGray, fontSize = 11.sp)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "₹${currentDriver.dailyEarnings}",
                        color = SafetyGreen,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text("Today's shift payout (8%)", color = TextGray, fontSize = 9.sp)
                }
            }
        }

        // LOW STOCK ALARM!
        if (currentDriver.remainingStock <= 300.0) {
            Spacer(modifier = Modifier.height(12.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = AlertRed.copy(alpha = 0.2f)),
                border = BorderStroke(1.dp, AlertRed),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Warning, contentDescription = "alert", tint = AlertRed)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text("⚠️ CRITICAL LOW CARGO ALERT", color = TextLight, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text("Tanker cargo is below safety threshold. overselling prevented. Go to nearest depot (MG Road) to Refill immediately.", color = TextGray, fontSize = 10.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 2. ACTIVE SYSTEM ORDERS DISPATCH
        Text("🚨 Real-Time Dispatch Control Queue", color = FuelOrange, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Spacer(modifier = Modifier.height(8.dp))

        val matchingOrders = orders.filter { it.driverId == currentDriver.id && it.status != "COMPLETED" && it.status != "CANCELLED" }

        if (matchingOrders.isEmpty()) {
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceDarkCard),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(imageVector = Icons.Default.DirectionsCar, contentDescription = "sleep", tint = TextGray, modifier = Modifier.size(36.dp))
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("No dispatch requests active matching your MDU.", color = TextLight, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text("Under surveillance. Go to Customer Mode, place order to trigger 30s match ring.", color = TextGray, fontSize = 10.sp, textAlign = TextAlign.Center)
                }
            }
        } else {
            val order = matchingOrders.first()
            ActiveDriverJobPanel(viewModel = viewModel, order = order, currentDriver = currentDriver)
        }

        // 3. EMERGENCY INCIDENT REPORT PANEL
        Spacer(modifier = Modifier.height(20.dp))
        EmergencyIncidentPanel()
        Spacer(modifier = Modifier.height(48.dp))
    }
}

@Composable
fun ActiveDriverJobPanel(
    viewModel: FuelViewModel,
    order: FuelOrder,
    currentDriver: DriverProfile
) {
    val fireCheck by viewModel.checklistFireExtinguisher.collectAsState()
    val sealCheck by viewModel.checklistNozzleSeal.collectAsState()
    val earthCheck by viewModel.checklistEarthing.collectAsState()
    val doubleCheck by viewModel.checklistDoubleChecked.collectAsState()
    val liveQtyDispensed by viewModel.liveDispensedLitres.collectAsState()
    val isDispensingActive by viewModel.isDispensingActive.collectAsState()

    var showSignaturePod by remember { mutableStateOf(false) }
    var signatureInputStr by remember { mutableStateOf("") }

    Card(
        colors = CardDefaults.cardColors(containerColor = SurfaceDarkCard),
        border = BorderStroke(1.dp, FuelOrange),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header Job details
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .background(FuelOrange, RoundedCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text("INCOMING DISPATCH", color = Color.Black, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                }
                
                // Countdown simulator represented on ring
                if (order.status == "PLACED") {
                    Text("⏳ 29s MATCHING TIMER", color = GasolineGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                } else {
                    Text("STATUS: ${order.status}", color = GasolineGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "${order.quantity} Litres - ${order.fuelType}",
                color = TextLight,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Default.LocationOn, contentDescription = "dest", tint = FuelOrange, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(order.addressText, color = TextGray, fontSize = 11.sp, maxLines = 1)
            }

            Spacer(modifier = Modifier.height(16.dp))
            Divider(color = Color(0xFF2E2E36))
            Spacer(modifier = Modifier.height(16.dp))

            // Dispatch Flow Manager Screen Switcher
            when (order.status) {
                "PLACED" -> {
                    Text(
                        text = "Accept this delivery request to launch GPS routing and pre-departure safety checklists.",
                        color = TextGray,
                        fontSize = 11.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { /* Decline */ },
                            colors = ButtonDefaults.buttonColors(containerColor = AccentSlate, contentColor = TextLight),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Reject")
                        }
                        Button(
                            onClick = { viewModel.driverAcceptOrder(order.id) },
                            colors = ButtonDefaults.buttonColors(containerColor = FuelOrange, contentColor = Color.Black),
                            modifier = Modifier.weight(1.5f)
                        ) {
                            Text("Accept & Route", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                "ACCEPTED" -> {
                    Text("📍 Turn-By-Turn Navigation to Spot", color = TextLight, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Routing standard paths: MG Road -> Ring Road -> Customer Destination.", color = TextGray, fontSize = 11.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { viewModel.driverEnRouteOrder(order.id) },
                        colors = ButtonDefaults.buttonColors(containerColor = SafetyGreen, contentColor = Color.Black),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(imageVector = Icons.Default.Navigation, contentDescription = "routing")
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Simulate Arrival at Spot", fontWeight = FontWeight.Bold)
                    }
                }

                "ARRIVED", "SAFETY_CHECK" -> {
                    // Pre dispense Safety checklist !
                    Text("🛡️ Government PESO Safety Checklist Gates", color = AlertRed, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                    Text("Each check is regulatory. Confirm all actions to unlock pure dispense valves.", color = TextGray, fontSize = 10.sp)
                    Spacer(modifier = Modifier.height(10.dp))

                    Column {
                        SafetyCheckItem(checked = fireCheck, title = "Fire extinguisher at MDU containment checked.", description = "PESO code 143 certification checked.") { viewModel.toggleChecklist("extinguisher") }
                        SafetyCheckItem(checked = sealCheck, title = "Seal of dispensing nozzle isolation calibrated.", description = "No fuel drips or leaks verified") { viewModel.toggleChecklist("seal") }
                        SafetyCheckItem(checked = earthCheck, title = "Grounding/Earthing wire clip grounded.", description = "Copper clip connected to prevent static sparks.") { viewModel.toggleChecklist("earthing") }
                        SafetyCheckItem(checked = doubleCheck, title = "Double inspected & safe site buffer established.", description = "Spill containment kit standing by.") { viewModel.toggleChecklist("double") }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (order.status == "ARRIVED") {
                        Button(
                            onClick = { viewModel.driverVerifyChecklist(order.id) },
                            enabled = viewModel.isAllChecked(),
                            colors = ButtonDefaults.buttonColors(containerColor = FuelOrange, contentColor = Color.Black),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Lock Safety Gate & Unlock Valves", fontWeight = FontWeight.Bold)
                        }
                    } else { // SAFETY_CHECK
                        Button(
                            onClick = { viewModel.driverDispenseFuel(order.id) },
                            colors = ButtonDefaults.buttonColors(containerColor = SafetyGreen, contentColor = Color.Black),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(imageVector = Icons.Default.LocalGasStation, contentDescription = "unlocked nozzle")
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Initiate Pure Dispense Mode", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                "DISPENSING" -> {
                    // Meter Dispense dial representation !
                    Text("⚡ DISPENSING HAZARDOUS GOOD IN PROGRESS", color = FuelOrange, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(10.dp))

                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        // High resolution odometer simulation
                        Box(
                            modifier = Modifier
                                .size(120.dp)
                                .background(Color.Black, RoundedCornerShape(100))
                                .border(3.dp, FuelOrange, RoundedCornerShape(100)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = String.format("%.2f", liveQtyDispensed),
                                    color = GasolineGold,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text("LITRES", color = TextGray, fontSize = 9.sp)
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Remaining Cargo left in Bowser stock: ${currentDriver.remainingStock}L",
                            color = TextGray,
                            fontSize = 11.sp
                        )

                        Spacer(modifier = Modifier.height(16.dp))
                        
                        val isComplete = liveQtyDispensed >= order.quantity
                        Button(
                            onClick = { showSignaturePod = true },
                            enabled = isComplete,
                            colors = ButtonDefaults.buttonColors(containerColor = SafetyGreen, contentColor = Color.Black),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Request Digital Proof of Delivery", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    // Proof of delivery signature pad
    if (showSignaturePod) {
        Dialog(onDismissRequest = { showSignaturePod = false }) {
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceDarkCard),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.padding(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("✍️ Customer Electronic Signature POD", color = TextLight, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text("Sign in below. This will generate a digital tax invoice and log delivery statistics.", color = TextGray, fontSize = 11.sp, textAlign = TextAlign.Center)

                    Spacer(modifier = Modifier.height(12.dp))

                    // Draw Signature Box simulator
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                            .background(Color.White, RoundedCornerShape(8.dp))
                            .border(1.dp, Color.LightGray, RoundedCornerShape(8.dp))
                            .clickable { signatureInputStr = "Customer Signature #Verified" },
                        contentAlignment = Alignment.Center
                    ) {
                        if (signatureInputStr.isEmpty()) {
                            Text("TAP HERE TO SIGN METER LOG", color = Color.Gray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        } else {
                            Text(signatureInputStr, color = Color.Black, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        TextButton(onClick = { showSignaturePod = false }) { Text("Cancel") }
                        Button(
                            onClick = {
                                if (signatureInputStr.isNotEmpty()) {
                                    viewModel.driverCompleteDelivery(order.id, signatureInputStr)
                                    showSignaturePod = false
                                    signatureInputStr = ""
                                }
                            },
                            enabled = signatureInputStr.isNotEmpty(),
                            colors = ButtonDefaults.buttonColors(containerColor = SafetyGreen, contentColor = Color.Black)
                        ) {
                            Text("Sign Receipt", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SafetyCheckItem(
    checked: Boolean,
    title: String,
    description: String,
    onChecked: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { onChecked() },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = { onChecked() },
            colors = CheckboxDefaults.colors(
                checkedColor = FuelOrange,
                uncheckedColor = TextGray
            )
        )
        Spacer(modifier = Modifier.width(6.dp))
        Column {
            Text(title, color = TextLight, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Text(description, color = TextGray, fontSize = 9.sp)
        }
    }
}

@Composable
fun EmergencyIncidentPanel() {
    var showProtocolDialog by remember { mutableStateOf(false) }

    Card(
        colors = CardDefaults.cardColors(containerColor = AlertRed.copy(alpha = 0.1f)),
        border = BorderStroke(1.dp, AlertRed.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text("⚠️ Safety Risk & Incident Protocols", color = AlertRed, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(modifier = Modifier.height(4.dp))
            Text("In case of fuel spills, static fire hazard or accidents, initiate immediate safety shutdowns.", color = TextGray, fontSize = 10.sp)
            Spacer(modifier = Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Button(
                    onClick = { showProtocolDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentSlate, contentColor = TextLight),
                    shape = RoundedCornerShape(6.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text("View Spill Manual", fontSize = 11.sp)
                }

                Button(
                    onClick = { /* Emergency Alert */ },
                    colors = ButtonDefaults.buttonColors(containerColor = AlertRed, contentColor = Color.White),
                    shape = RoundedCornerShape(6.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text("Trigger Spill Shutoff", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (showProtocolDialog) {
        Dialog(onDismissRequest = { showProtocolDialog = false }) {
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceDarkCard),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.padding(12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(12.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text("🚨 Emergency Spill-Response Protocol", color = AlertRed, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "1. ISOLATION: Depress Emergency Valve Shutoff switch on containment side.\n" +
                               "2. ABSORPTION: Retrieve chemical clay absorbent or foam blankets from truck spill kit.\n" +
                               "3. CONTAINMENT: Dyke spilled diesel with sand barriers to prevent drainage infiltration.\n" +
                               "4. POLICE/FIRE notification: Reach central Control at 101, and PESO hazard unit at +91 080 2341.\n" +
                               "5. LIABILITY RECORDING: Store odometer snapshot and picture proofs immediately in logs.",
                        color = TextLight,
                        fontSize = 11.sp,
                        lineHeight = 16.sp,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { showProtocolDialog = false },
                        colors = ButtonDefaults.buttonColors(containerColor = FuelOrange, contentColor = Color.Black),
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text("Acknowledged Details", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                }
            }
        }
    }
}
