package com.kanu.foodie.ui.scheduled

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.EventNote
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kanu.foodie.data.local.entity.ScheduledOrderEntity
import com.kanu.foodie.ui.theme.FoodiePrimary
import java.util.Date

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduledScreen(
    viewModel: ScheduledViewModel,
    onBackToHome: () -> Unit
) {
    val orders by viewModel.scheduledOrders.collectAsState()
    val context = LocalContext.current
    var showScheduleDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Scheduled Orders", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                navigationIcon = {
                    IconButton(onClick = onBackToHome) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { showScheduleDialog = true }) {
                        Icon(Icons.Default.Event, contentDescription = "Schedule New", tint = FoodiePrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showScheduleDialog = true },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Schedule Order", fontWeight = FontWeight.Bold) },
                containerColor = FoodiePrimary,
                contentColor = Color.White
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Header Info Card
            Surface(
                color = FoodiePrimary.copy(alpha = 0.1f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = FoodiePrimary, modifier = Modifier.size(32.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Never miss a meal", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("Plan your breakfasts, lunches, & dinners ahead of time.", fontSize = 12.sp, color = Color.Gray)
                    }
                }
            }

            if (orders.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.AutoMirrored.Filled.EventNote, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(64.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("No Scheduled Orders", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                        Text("Tap '+' to schedule a delivery slot for later!", fontSize = 13.sp, color = Color.Gray)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 80.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(orders) { order ->
                        ScheduledOrderCard(
                            order = order,
                            onCancel = {
                                viewModel.cancelOrder(order.id)
                                Toast.makeText(context, "Scheduled order cancelled", Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                }
            }
        }
    }

    // Schedule New Order Dialog
    if (showScheduleDialog) {
        var selectedRestaurant by remember { mutableStateOf("Sultan's Pizza Station") }
        var itemsSummary by remember { mutableStateOf("2x Medium Pizza & Garlic Dip") }
        var selectedDate by remember { mutableStateOf("Tomorrow") }
        var selectedTime by remember { mutableStateOf(Date().time.toString()) }
        var priceInput by remember { mutableStateOf("24.50") }

        AlertDialog(
            onDismissRequest = { showScheduleDialog = false },
            title = { Text("Schedule Future Order") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = selectedRestaurant,
                        onValueChange = { selectedRestaurant = it },
                        label = { Text("Restaurant Name") }
                    )
                    OutlinedTextField(
                        value = itemsSummary,
                        onValueChange = { itemsSummary = it },
                        label = { Text("Items Summary") }
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = selectedDate,
                            onValueChange = { selectedDate = it },
                            label = { Text("Date Slot") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = selectedTime,
                            onValueChange = { selectedTime = it },
                            label = { Text("Time Slot") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = priceInput,
                        onValueChange = { priceInput = it },
                        label = { Text("Estimated Total (ETB)") }
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val totalPrice = priceInput.toDoubleOrNull() ?: 24.50
                        val deliveryTimeFormatted = "$selectedDate at $selectedTime"
                        viewModel.createScheduledOrder(
                            restaurantName = selectedRestaurant,
                            itemsSummary = itemsSummary,
                            totalPrice = totalPrice,
                            deliveryTime = deliveryTimeFormatted,
                            onComplete = {
                                Toast.makeText(context, "Order Scheduled for $deliveryTimeFormatted!", Toast.LENGTH_SHORT).show()
                                showScheduleDialog = false
                            }
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = FoodiePrimary)
                ) {
                    Text("Schedule")
                }
            },
            dismissButton = {
                TextButton(onClick = { showScheduleDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun ScheduledOrderCard(
    order: ScheduledOrderEntity,
    onCancel: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Schedule, contentDescription = null, tint = FoodiePrimary, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(order.restaurantName, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }

                Surface(
                    color = Color(0xFFE8F5E9),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = order.status,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF2E7D32),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(order.itemsSummary, fontSize = 13.sp, color = Color.DarkGray)
            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AccessTime, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(order.deliveryTime, fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
                }

                Text(
                    text = "${String.format("%.2f", order.totalPrice)} ETB",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = FoodiePrimary
                )
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = Color.LightGray.copy(alpha = 0.3f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onCancel) {
                    Text("Cancel Order", color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                }
            }
        }
    }
}
