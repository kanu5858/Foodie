package com.kanu.foodie.ui.menu

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kanu.foodie.data.local.entity.MenuItemEntity
import com.kanu.foodie.data.local.entity.RestaurantEntity
import com.kanu.foodie.data.repository.FoodieRepository
import com.kanu.foodie.ui.theme.FoodiePrimary
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RestaurantMenuScreen(
    restaurant: RestaurantEntity,
    repository: FoodieRepository,
    onBackClick: () -> Unit,
    onOpenGroupCart: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val menuItems by repository.getMenuItems(restaurant.id).collectAsState(initial = emptyList())
    val lastUser by repository.getLastUser().collectAsState(initial = null)

    var selectedItemForDialog by remember { mutableStateOf<MenuItemEntity?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = restaurant.name,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onOpenGroupCart) {
                        Icon(Icons.Default.GroupAdd, contentDescription = "Group Order", tint = FoodiePrimary)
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
        ) {
            // Restaurant Banner Header Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = FoodiePrimary)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = restaurant.name,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = restaurant.description,
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFFFD54F), modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("${restaurant.rating}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Schedule, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(restaurant.deliveryTime, color = Color.White, fontSize = 13.sp)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.LocalShipping, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (restaurant.deliveryFee == 0.0) "Free" else "$${restaurant.deliveryFee}", color = Color.White, fontSize = 13.sp)
                        }
                    }
                }
            }

            Text(
                text = "Menu Items",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(menuItems) { menuItem ->
                    MenuItemRow(
                        item = menuItem,
                        onAddToCart = {
                            selectedItemForDialog = menuItem
                        }
                    )
                }
            }
        }
    }

    // Modal Dialog to select quantity and add to Group Order Cart
    selectedItemForDialog?.let { item ->
        var quantity by remember { mutableIntStateOf(1) }
        AlertDialog(
            onDismissRequest = { selectedItemForDialog = null },
            icon = {
                Icon(Icons.Default.Fastfood, contentDescription = null, tint = FoodiePrimary, modifier = Modifier.size(36.dp))
            },
            title = {
                Text(text = item.name, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = item.description, fontSize = 13.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(text = "${String.format("%.2f", item.price * 60)} ETB", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = FoodiePrimary)
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        IconButton(
                            onClick = { if (quantity > 1) quantity-- },
                            modifier = Modifier.background(Color.LightGray.copy(alpha = 0.3f), CircleShape)
                        ) {
                            Icon(Icons.Default.Remove, contentDescription = "Decrease")
                        }
                        Text(text = "$quantity", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        IconButton(
                            onClick = { quantity++ },
                            modifier = Modifier.background(FoodiePrimary, CircleShape)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Increase", tint = Color.White)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val currentUserName = lastUser?.name ?: "Flores (Host)"
                        val currentUserId = lastUser?.userId ?: "flores123"
                        scope.launch {
                            repository.addItemToGroupCart(
                                cartId = "FOODIE-8921",
                                userId = currentUserId,
                                userName = currentUserName,
                                itemName = item.name,
                                price = item.price,
                                quantity = quantity
                            )
                            Toast.makeText(context, "Added ${item.name} to Group Cart!", Toast.LENGTH_SHORT).show()
                            selectedItemForDialog = null
                            onOpenGroupCart()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = FoodiePrimary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Add to Group Cart (${String.format("%.2f", item.price * 60 * quantity)} ETB)")
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedItemForDialog = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun MenuItemRow(
    item: MenuItemEntity,
    onAddToCart: () -> Unit
) {
    val context = LocalContext.current
    val resId = context.resources.getIdentifier(item.imageUrl, "drawable", context.packageName)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Item Image Thumbnail
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = FoodiePrimary.copy(alpha = 0.12f),
                modifier = Modifier.size(68.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (resId != 0) {
                        Image(
                            painter = painterResource(id = resId),
                            contentDescription = item.name,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(12.dp)),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Fastfood,
                            contentDescription = item.name,
                            tint = FoodiePrimary,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = item.description,
                    fontSize = 12.sp,
                    color = Color.Gray,
                    maxLines = 2
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${String.format("%.2f", item.price * 60)} ETB",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = FoodiePrimary
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "${item.calories} kcal",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Button(
                onClick = onAddToCart,
                colors = ButtonDefaults.buttonColors(containerColor = FoodiePrimary),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add", fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
