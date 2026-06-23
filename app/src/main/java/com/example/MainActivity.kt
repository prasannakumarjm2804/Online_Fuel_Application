package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.FuelViewModel
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.CustomerScreen
import com.example.ui.screens.DriverScreen
import com.example.ui.theme.CharcoalDark
import com.example.ui.theme.FuelOrange
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.TextLight
import com.example.ui.theme.TextGray
import com.example.ui.theme.AccentSlate

class MainActivity : ComponentActivity() {
    private val viewModel: FuelViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainAppContainer(viewModel = viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppContainer(
    viewModel: FuelViewModel,
    modifier: Modifier = Modifier
) {
    val role by viewModel.currentRole.collectAsState()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = CharcoalDark,
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .background(FuelOrange, RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                "ZIP",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "FUELZIP",
                            color = TextLight,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.5.sp
                        )
                    }
                },
                actions = {
                    // Sleek segment control switch buttons
                    Row(
                        modifier = Modifier
                            .background(AccentSlate, RoundedCornerShape(24.dp))
                            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(24.dp))
                            .padding(2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RoleSwitchButton(
                            title = "Customer",
                            selected = role == "CUSTOMER",
                            onClick = { viewModel.switchRole("CUSTOMER") }
                        )
                        RoleSwitchButton(
                            title = "Driver",
                            selected = role == "DRIVER",
                            onClick = { viewModel.switchRole("DRIVER") }
                        )
                        RoleSwitchButton(
                            title = "Admin",
                            selected = role == "ADMIN",
                            onClick = { viewModel.switchRole("ADMIN") }
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White,
                    titleContentColor = TextLight
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (role) {
                "CUSTOMER" -> CustomerScreen(viewModel = viewModel)
                "DRIVER" -> DriverScreen(viewModel = viewModel)
                "ADMIN" -> AdminScreen(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun RoleSwitchButton(
    title: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .background(
                if (selected) FuelOrange else Color.Transparent,
                RoundedCornerShape(20.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title,
            color = if (selected) Color.White else TextGray,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
