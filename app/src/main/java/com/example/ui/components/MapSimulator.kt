package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.FuelOrange
import com.example.ui.theme.GasolineGold
import com.example.ui.theme.SafetyGreen

@Composable
fun MapSimulator(
    driverLat: Double,
    driverLng: Double,
    destLat: Double,
    destLng: Double,
    status: String,
    modifier: Modifier = Modifier
) {
    // We Map Coordinates (12.90 to 12.98, 77.58 to 77.70) to Canvas pixels
    // Let's create an elegant map canvas representation.
    val infiniteTransition = rememberInfiniteTransition(label = "RadarPulse")
    val pulseRadius by infiniteTransition.animateFloat(
        initialValue = 10f,
        targetValue = 35f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "Pulse"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(260.dp)
            .background(Color(0xFF151518), RoundedCornerShape(16.dp))
            .border(1.dp, Color(0xFF2E2E36), RoundedCornerShape(16.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            // Coordinate normalizer functions
            fun getCanvasPos(lat: Double, lng: Double): Offset {
                // Min bounds
                val minLat = 12.90
                val maxLat = 12.98
                val minLng = 77.58
                val maxLng = 77.70

                val x = ((lng - minLng) / (maxLng - minLng)) * width
                // Invert y axis for canvas
                val y = (1.0 - ((lat - minLat) / (maxLat - minLat))) * height
                return Offset(x.toFloat().coerceIn(20f, width - 20f), y.toFloat().coerceIn(20f, height - 20f))
            }

            // Draw simulated Grid/Streets
            val gridColor = Color(0xFF232328)
            val streetColor = Color(0xFF2C2C32)

            // Draw grid lines
            for (i in 1..8) {
                drawLine(
                    color = gridColor,
                    start = Offset(0f, height * i / 8f),
                    end = Offset(width, height * i / 8f),
                    strokeWidth = 1f
                )
                drawLine(
                    color = gridColor,
                    start = Offset(width * i / 8f, 0f),
                    end = Offset(width * i / 8f, height),
                    strokeWidth = 1f
                )
            }

            // Draw Bangalore main highway layout lines
            val primaryHwy = Stroke(width = 16f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(50f, 15f), 0f))
            val secondaryHwy = Stroke(width = 8f)

            // Outer Ring Road (simulated circle road)
            drawCircle(
                color = streetColor,
                radius = width * 0.38f,
                center = Offset(width / 2f, height / 2f),
                style = Stroke(width = 18f)
            )

            // MG Link Road
            drawLine(
                color = streetColor,
                start = Offset(0f, height * 0.3f),
                end = Offset(width, height * 0.45f),
                strokeWidth = 10f
            )

            // HSR link
            drawLine(
                color = streetColor,
                start = Offset(width * 0.2f, height),
                end = Offset(width * 0.7f, 0f),
                strokeWidth = 12f
            )

            val destOffset = getCanvasPos(destLat, destLng)
            val driverOffset = getCanvasPos(driverLat, driverLng)

            // Draw active routing path
            if (status != "COMPLETED" && status != "CANCELLED") {
                // Draw path with gold neon line
                drawLine(
                    color = GasolineGold.copy(alpha = 0.5f),
                    start = driverOffset,
                    end = destOffset,
                    strokeWidth = 6f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(15f, 10f), 0f)
                )
            }

            // Draw destination glow / pulse
            drawCircle(
                color = FuelOrange.copy(alpha = (1.0f - (pulseRadius / 35f)).coerceIn(0.0f, 1.0f)),
                radius = pulseRadius,
                center = destOffset
            )

            // Draw destination pin point
            drawCircle(
                color = FuelOrange,
                radius = 7f,
                center = destOffset
            )

            // Draw driver point
            if (status != "COMPLETED") {
                drawCircle(
                    color = SafetyGreen,
                    radius = 8f,
                    center = driverOffset
                )
            }
        }

        // Overlay Interactive icons using absolute Layout Box
        val minLat = 12.90
        val maxLat = 12.98
        val minLng = 77.58
        val maxLng = 77.70

        // Helper to check UI percentages for absolute placement
        val destPercentX = ((destLng - minLng) / (maxLng - minLng)).coerceIn(0.05, 0.95)
        val destPercentY = (1.0 - ((destLat - minLat) / (maxLat - minLat))).coerceIn(0.05, 0.95)

        val driverPercentX = ((driverLng - minLng) / (maxLng - minLng)).coerceIn(0.05, 0.95)
        val driverPercentY = (1.0 - ((driverLat - minLat) / (maxLat - minLat))).coerceIn(0.05, 0.95)

        // Customer Destination pin
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 8.dp)
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset(
                        x = (destPercentX * 280).dp,
                        y = (destPercentY * 180).dp
                    )
            ) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = "Customer location",
                    tint = FuelOrange,
                    modifier = Modifier.size(28.dp)
                )
            }

            // Driver truck icon
            if (status != "COMPLETED" && status != "CANCELLED") {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset(
                            x = (driverPercentX * 280).dp,
                            y = (driverPercentY * 180).dp
                        )
                ) {
                    Box(
                        modifier = Modifier
                            .background(SafetyGreen, RoundedCornerShape(50))
                            .padding(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Navigation,
                            contentDescription = "Driver tanker",
                            tint = Color.Black,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        // Top Status Badge Overlay
        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(12.dp)
                .background(Color.Black.copy(alpha = 0.82f), RoundedCornerShape(8.dp))
                .border(1.dp, Color(0xFF2E2E36), RoundedCornerShape(8.dp))
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.LocalGasStation,
                contentDescription = "status icon",
                tint = GasolineGold,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = when(status) {
                    "PLACED" -> "GPS Match: Searching driver..."
                    "ACCEPTED" -> "Tanker Dispatch: En Route"
                    "ARRIVED" -> "Arrived: Commencing Safety Check"
                    "SAFETY_CHECK" -> "Safety Checklist Locked"
                    "DISPENSING" -> "Pure Dispense: Active ⚡"
                    "COMPLETED" -> "Delivery Complete ✅"
                    else -> "Operational"
                },
                color = Color.White,
                fontSize = 11.sp,
                style = MaterialTheme.typography.labelSmall
            )
        }

        // Live coordinates label overlay at bottom right
        Text(
            text = "GPS Sim Server Active | Lat: ${String.format("%.4f", driverLat)}, Lng: ${String.format("%.4f", driverLng)}",
            color = Color.White.copy(alpha = 0.5f),
            fontSize = 9.sp,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(10.dp)
        )
    }
}
