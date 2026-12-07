package com.kanu.foodie.ui.tracking

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kanu.foodie.ui.theme.FoodiePrimary
import com.kanu.foodie.ui.theme.FoodieSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrackingScreen(
    viewModel: TrackingViewModel,
    onBackToHome: () -> Unit
) {
    val driverState by viewModel.driverState.collectAsState()
    val context = LocalContext.current

    val isGeofenceTriggered = driverState.distanceMeters in 1..500

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Real-Time Delivery Tracker", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                navigationIcon = {
                    IconButton(onClick = onBackToHome) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.resetTracker() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Restart Simulation", tint = FoodiePrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
        ) {
            // Geofence Notification Alert Banner (Appears when distance <= 500m)
            AnimatedVisibility(
                visible = isGeofenceTriggered,
                enter = slideInVertically() + fadeIn(),
                exit = slideOutVertically() + fadeOut()
            ) {
                Surface(
                    color = Color(0xFFFF6D00),
                    shadowElevation = 6.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color.White,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.NotificationsActive,
                                    contentDescription = null,
                                    tint = Color(0xFFFF6D00),
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "⚡ GEOFENCE ALERT: Driver is Nearby!",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            Text(
                                text = "Michael Scott entered your 500m radius (${driverState.distanceMeters}m away). Please get ready!",
                                fontSize = 12.sp,
                                color = Color.White.copy(alpha = 0.95f)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Simulated Map Path Box
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = if (driverState.distanceMeters == 0) "Order Delivered!" else "Estimated Arrival",
                                fontSize = 13.sp,
                                color = Color.Gray
                            )
                            Text(
                                text = if (driverState.distanceMeters == 0) "Arrived" else "${(driverState.distanceMeters / 300) + 2} - ${(driverState.distanceMeters / 300) + 5} mins",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = FoodiePrimary
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = FoodiePrimary.copy(alpha = 0.12f)
                        ) {
                            Text(
                                text = "${driverState.distanceMeters} meters away",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = FoodiePrimary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Stylized Path Canvas Simulation
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFFEFEFEF)),
                        contentAlignment = Alignment.Center
                    ) {
                        // Canvas to draw route line
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val startX = 60f
                            val startY = size.height - 50f
                            val endX = size.width - 60f
                            val endY = 50f

                            // Draw background route line
                            drawLine(
                                color = Color.LightGray,
                                start = Offset(startX, startY),
                                end = Offset(endX, endY),
                                strokeWidth = 10f,
                                cap = StrokeCap.Round,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(20f, 15f), 0f)
                            )

                            // Driver progress position calculation (0 to 2200m)
                            val progress = (1f - (driverState.distanceMeters.toFloat() / 2200f)).coerceIn(0f, 1f)
                            val driverX = startX + (endX - startX) * progress
                            val driverY = startY + (endY - startY) * progress

                            // Draw traveled route line in FoodiePrimary
                            drawLine(
                                color = FoodiePrimary,
                                start = Offset(startX, startY),
                                end = Offset(driverX, driverY),
                                strokeWidth = 12f,
                                cap = StrokeCap.Round
                            )
                        }

                        // Start Location Pin (Restaurant)
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(12.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color(0xFF1E2432),
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(Icons.Default.Storefront, contentDescription = "Restaurant", tint = Color.White, modifier = Modifier.padding(8.dp))
                            }
                        }

                        // Destination Pin (User Address)
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(12.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = FoodiePrimary,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(Icons.Default.Home, contentDescription = "Destination", tint = Color.White, modifier = Modifier.padding(8.dp))
                            }
                        }

                        // Moving Driver Icon Pin on Map
                        val progressFraction = (1f - (driverState.distanceMeters.toFloat() / 2200f)).coerceIn(0f, 1f)
                        val alignmentX = -1f + (progressFraction * 2f)
                        val alignmentY = 1f - (progressFraction * 2f)

                        Box(
                            modifier = Modifier.align(
                                androidx.compose.ui.BiasAlignment(
                                    horizontalBias = alignmentX,
                                    verticalBias = alignmentY
                                )
                            )
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color(0xFFFF6D00),
                                shadowElevation = 8.dp,
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.DeliveryDining,
                                        contentDescription = "Driver",
                                        tint = Color.White,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Order Status Stepper Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Order Progress", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))

                    StatusStepRow("Order Received", "Restaurant confirmed your order", true)
                    StatusStepRow("Food Preparation", "Chef is preparing your meal", driverState.distanceMeters <= 2000)
                    StatusStepRow("Driver On the Way", "Michael picked up your food", driverState.distanceMeters <= 1500)
                    StatusStepRow("Driver Nearby (< 500m)", "Approaching delivery location", driverState.isNearGeofence)
                    StatusStepRow("Delivered", "Food delivered to your doorstep", driverState.distanceMeters == 0, isLast = true)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Driver Information Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = FoodiePrimary.copy(alpha = 0.15f),
                        modifier = Modifier.size(52.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Person, contentDescription = null, tint = FoodiePrimary, modifier = Modifier.size(32.dp))
                        }
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(driverState.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(driverState.vehicle, fontSize = 12.sp, color = Color.Gray)
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 2.dp)) {
                            Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFFFB300), modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("4.9 Rating", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                        }
                    }

                    // Call & Message Action Buttons
                    IconButton(
                        onClick = {
                            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${driverState.phone}"))
                            context.startActivity(intent)
                        },
                        modifier = Modifier
                            .background(FoodiePrimary, CircleShape)
                            .size(40.dp)
                    ) {
                        Icon(Icons.Default.Call, contentDescription = "Call Driver", tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Geofence & Tracker Controller (Manual Distance Slider & Simulation Control)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Simulate Driver Distance", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Button(
                            onClick = { viewModel.toggleSimulation() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (driverState.isSimulating) Color.DarkGray else FoodiePrimary
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = if (driverState.isSimulating) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (driverState.isSimulating) "Pause" else "Play Simulation", fontSize = 12.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Slider(
                        value = driverState.distanceMeters.toFloat(),
                        onValueChange = { viewModel.updateDistance(it.toInt()) },
                        valueRange = 0f..2200f,
                        colors = SliderDefaults.colors(
                            thumbColor = FoodiePrimary,
                            activeTrackColor = FoodiePrimary
                        )
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("0m (Delivered)", fontSize = 11.sp, color = Color.Gray)
                        Text("500m (Geofence Trigger)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = FoodiePrimary)
                        Text("2,200m (Far)", fontSize = 11.sp, color = Color.Gray)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun StatusStepRow(
    title: String,
    subtitle: String,
    isCompleted: Boolean,
    isLast: Boolean = false
) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(
                shape = CircleShape,
                color = if (isCompleted) FoodiePrimary else Color.LightGray.copy(alpha = 0.5f),
                modifier = Modifier.size(24.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (isCompleted) {
                        Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                    }
                }
            }
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(30.dp)
                        .background(if (isCompleted) FoodiePrimary else Color.LightGray.copy(alpha = 0.5f))
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(title, fontWeight = if (isCompleted) FontWeight.Bold else FontWeight.Normal, fontSize = 14.sp)
            Text(subtitle, fontSize = 12.sp, color = Color.Gray)
        }
    }
}
