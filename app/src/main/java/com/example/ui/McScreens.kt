package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FoodItem
import com.example.data.Order
import com.example.data.User
import androidx.compose.ui.layout.ContentScale
import coil.compose.rememberAsyncImagePainter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppContent(
    viewModel: McViewModel,
    modifier: Modifier = Modifier
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val authError by viewModel.authError.collectAsState()
    val allUsers by viewModel.allUsers.collectAsState()
    val allFoodItems by viewModel.allFoodItems.collectAsState()
    val allOrders by viewModel.allOrders.collectAsState()
    val activeBuyerOrders by viewModel.activeBuyerOrders.collectAsState()
    val activeSellerOrders by viewModel.activeSellerOrders.collectAsState()
    val cart by viewModel.cart.collectAsState()

    var showAuthScreen by remember { mutableStateOf(true) }

    // Header bar to let user test-switch roles easily
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.TwoWheeler,
                            contentDescription = "Rider Logo",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "1McRiders",
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary,
                            letterSpacing = 1.2.sp
                        )
                    }
                },
                actions = {
                    if (currentUser != null) {
                        Text(
                            text = "Hi, ${currentUser?.fullName?.split(" ")?.firstOrNull() ?: ""}",
                            fontWeight = FontWeight.SemiBold,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        IconButton(
                            onClick = { viewModel.logout() },
                            modifier = Modifier.testTag("logout_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.ExitToApp,
                                contentDescription = "Log Out",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(3.dp)
                )
            )
        },
        bottomBar = {
            if (currentUser == null) {
                // Pre-account fast testing panel
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .padding(12.dp)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Mabilisang Pagsubok (Quick Test Login):",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            Button(
                                onClick = { viewModel.login("costumer", "costumer") },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                modifier = Modifier.height(32.dp)
                            ) {
                                Text("Buyer", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = { viewModel.login("mang_inasal", "mang123") },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                modifier = Modifier.height(32.dp)
                            ) {
                                Text("Seller", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = { viewModel.login("admin", "admin") },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                modifier = Modifier.height(32.dp)
                            ) {
                                Text("Admin", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        },
        modifier = modifier
    ) { innerPadding ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            color = MaterialTheme.colorScheme.background
        ) {
            val user = currentUser
            if (user == null) {
                AuthScreen(
                    authError = authError,
                    onLoginSubmit = { u, p -> viewModel.login(u, p) },
                    onRegisterSubmit = { u, p, type, name, phone, addr, store ->
                        viewModel.register(u, p, type, name, phone, addr, store)
                    }
                )
            } else {
                when (user.userType) {
                    "CUSTOMER" -> CustomerDashboard(
                        buyer = user,
                        allFoodItems = allFoodItems,
                        activeOrders = activeBuyerOrders,
                        cart = cart,
                        onAddToCart = { viewModel.addToCart(it) },
                        onRemoveFromCart = { viewModel.removeFromCart(it) },
                        onClearCart = { viewModel.clearCart() },
                        onCheckout = { dist, fee -> viewModel.checkout(dist, fee) }
                    )
                    "SELLER" -> SellerDashboard(
                        seller = user,
                        foodItems = allFoodItems.filter { it.sellerUsername == user.username },
                        orders = activeSellerOrders,
                        onAddFoodItem = { name, desc, price, cat, img -> viewModel.addMenuFoodItem(name, desc, price, cat, img) },
                        onDeleteFoodItem = { viewModel.deleteMenuFoodItem(it) },
                        onUpdateOrder = { order, status -> viewModel.updateOrderStatus(order, status) }
                    )
                    "ADMIN" -> AdminDashboard(
                        allUsers = allUsers,
                        allFoodItems = allFoodItems,
                        allOrders = allOrders,
                        onDeleteUser = { viewModel.deleteUserMaster(it) },
                        onDeleteOrder = { viewModel.deleteOrderMaster(it) },
                        onDeleteProduct = { viewModel.deleteMenuFoodItem(it) }
                    )
                }
            }
        }
    }
}

// ================= AUTHENTICATION / ONBOARDING SCREEN =================
@Composable
fun AuthScreen(
    authError: String?,
    onLoginSubmit: (String, String) -> Unit,
    onRegisterSubmit: (String, String, String, String, String, String, String?) -> Unit
) {
    var isLoginTab by remember { mutableStateOf(true) }
    var selectedRoleByTab by remember { mutableStateOf("CUSTOMER") }

    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var fullName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var storeName by remember { mutableStateOf("") }

    val focusManager = LocalFocusManager.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        
        // Brand Hero
        Box(
            modifier = Modifier
                .size(100.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primaryContainer,
                            Color.Transparent
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.TwoWheeler,
                contentDescription = "Rider Delivery Logo",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(72.dp)
            )
        }
        
        Text(
            text = "Welcome to 1McRiders",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center
        )
        Text(
            text = "Selyadong Pagpaparehistro para sa iyong Seguridad",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 4.dp, bottom = 24.dp)
        )

        // Login / Register Selector tabs
        TabRow(
            selectedTabIndex = if (isLoginTab) 0 else 1,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
        ) {
            Tab(
                selected = isLoginTab,
                onClick = { isLoginTab = true; focusManager.clearFocus() },
                text = { Text("Log In", fontWeight = FontWeight.Bold, fontSize = 16.sp) }
            )
            Tab(
                selected = !isLoginTab,
                onClick = { isLoginTab = false; focusManager.clearFocus() },
                text = { Text("Mag-Register", fontWeight = FontWeight.Bold, fontSize = 16.sp) }
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        if (authError != null) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                Text(
                    text = authError,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(12.dp),
                    textAlign = TextAlign.Center
                )
            }
        }

        // Shared fields: Username & Password
        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Username") },
            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("username_input")
        )
        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("password_input")
        )

        if (!isLoginTab) {
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = fullName,
                onValueChange = { fullName = it },
                label = { Text("Buong Pangalan (Full Name)") },
                leadingIcon = { Icon(Icons.Default.Badge, contentDescription = null) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("fullname_input")
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text("Numero ng Telepono (Phone)") },
                leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("phone_input")
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = address,
                onValueChange = { address = it },
                label = { Text("Eksaktong Adres para sa Deliver") },
                leadingIcon = { Icon(Icons.Default.Home, contentDescription = null) },
                maxLines = 2,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("address_input")
            )

            // Select Role CUSTOMER vs SELLER
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Uri ng Account key (Account Type)",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.align(Alignment.Start)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { selectedRoleByTab = "CUSTOMER" }
                ) {
                    RadioButton(
                        selected = selectedRoleByTab == "CUSTOMER",
                        onClick = { selectedRoleByTab = "CUSTOMER" },
                        modifier = Modifier.testTag("role_customer_radio")
                    )
                    Text("Customer (Bibili)", fontWeight = FontWeight.Medium)
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { selectedRoleByTab = "SELLER" }
                ) {
                    RadioButton(
                        selected = selectedRoleByTab == "SELLER",
                        onClick = { selectedRoleByTab = "SELLER" },
                        modifier = Modifier.testTag("role_seller_radio")
                    )
                    Text("Seller (Tindahan)", fontWeight = FontWeight.Medium)
                }
            }

            if (selectedRoleByTab == "SELLER") {
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = storeName,
                    onValueChange = { storeName = it },
                    label = { Text("Pangalan ng iyong Tindahan / Store") },
                    leadingIcon = { Icon(Icons.Default.Storefront, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("store_name_input")
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                focusManager.clearFocus()
                if (isLoginTab) {
                    onLoginSubmit(username, password)
                } else {
                    onRegisterSubmit(
                        username,
                        password,
                        selectedRoleByTab,
                        fullName,
                        phone,
                        address,
                        if (selectedRoleByTab == "SELLER") storeName else null
                    )
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("auth_submit_button"),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = if (isLoginTab) "Sumigla at Mag Log-In" else "Kumpletuhin ang Pag-Register",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "Isang beses lang kailangang mag-register para sa proteksyon ng inyong transaksyon.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
    }
}


// ================= CUSTOMER DASHBOARD =================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerDashboard(
    buyer: User,
    allFoodItems: List<FoodItem>,
    activeOrders: List<Order>,
    cart: Map<FoodItem, Int>,
    onAddToCart: (FoodItem) -> Unit,
    onRemoveFromCart: (FoodItem) -> Unit,
    onClearCart: () -> Unit,
    onCheckout: (Double, Double) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }

    val categories = listOf("All", "Main Dishes", "Desserts", "Drinks", "Snacks")

    // Filtered list
    val filteredFood = allFoodItems.filter { item ->
        val matchesQuery = item.name.contains(searchQuery, ignoreCase = true) || 
                           item.description.contains(searchQuery, ignoreCase = true)
        val matchesCategory = selectedCategory == "All" || item.category == selectedCategory
        matchesQuery && matchesCategory
    }

    var selectedSectionTab by remember { mutableStateOf(0) } // 0: Explore/Deals, 1: Cart, 2: My Orders (Live Tracking)

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = selectedSectionTab) {
            Tab(
                selected = selectedSectionTab == 0,
                onClick = { selectedSectionTab = 0 },
                text = { Text("Kain / Food", fontWeight = FontWeight.Bold) },
                icon = { Icon(Icons.Default.RestaurantMenu, contentDescription = null) }
            )
            Tab(
                selected = selectedSectionTab == 1,
                onClick = { selectedSectionTab = 1 },
                text = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Cart", fontWeight = FontWeight.Bold)
                        if (cart.isNotEmpty()) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Badge(containerColor = MaterialTheme.colorScheme.error) {
                                Text("${cart.values.sum()}")
                            }
                        }
                    }
                },
                icon = { Icon(Icons.Default.ShoppingCart, contentDescription = null) }
            )
            Tab(
                selected = selectedSectionTab == 2,
                onClick = { selectedSectionTab = 2 },
                text = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Deliveries", fontWeight = FontWeight.Bold)
                        val activeCount = activeOrders.count { it.status != "DELIVERED" && it.status != "CANCELLED" }
                        if (activeCount > 0) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Badge(containerColor = MaterialTheme.colorScheme.primary) {
                                Text("$activeCount")
                            }
                        }
                    }
                },
                icon = { Icon(Icons.Default.TwoWheeler, contentDescription = null) }
            )
        }

        when (selectedSectionTab) {
            0 -> {
                // EXPLORE SECTION
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    // Location / Search Card (Vibrant Theme style)
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            // Address Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = "Location Pin",
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "${buyer.address} (Current Location)",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Search field
                            TextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                placeholder = { Text("Ano ang gusto mong kainin?") },
                                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(100.dp),
                                colors = TextFieldDefaults.colors(
                                    focusedIndicatorColor = Color.Transparent,
                                    unfocusedIndicatorColor = Color.Transparent,
                                    disabledIndicatorColor = Color.Transparent,
                                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Categories Selector Line
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        categories.forEach { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat },
                                label = { Text(cat) },
                                shape = RoundedCornerShape(100.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    if (filteredFood.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Default.Inbox,
                                    contentDescription = "Walang nahanap",
                                    tint = MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f),
                                    modifier = Modifier.size(64.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    "Paumanhin, walang nahanap na pagkain sa ngayon.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        // Food List
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            items(filteredFood) { item ->
                                FoodItemCard(item = item, onAdd = { onAddToCart(item) })
                            }
                        }
                    }
                }
            }
            1 -> {
                // CART VIEW
                CartView(
                    cart = cart,
                    onAdd = onAddToCart,
                    onRemove = onRemoveFromCart,
                    onClear = onClearCart,
                    onCheckout = { distance, fee ->
                        onCheckout(distance, fee)
                        selectedSectionTab = 2 // Move to tracking orders tab
                    }
                )
            }
            2 -> {
                // MY ORDERS / LIVE GPS TRACKING LIST
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Text(
                            text = "Aking mga Delivery at Order",
                            fontWeight = FontWeight.ExtraBold,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Suriin ang lokasyon ng rider gamit ang aming real-time GPS",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (activeOrders.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(300.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Default.ShoppingBag,
                                        contentDescription = "Walang orders",
                                        tint = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                                        modifier = Modifier.size(60.dp)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        "Wala ka pang kasalukuyang order.",
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    } else {
                        items(activeOrders) { order ->
                            BuyerOrderTrackingCard(order = order)
                        }
                    }
                }
            }
        }
    }
}


// --- Preset structure for beautiful, high-attrition food images ---
data class FoodPreset(
    val name: String,
    val emoji: String,
    val url: String,
    val icon: ImageVector,
    val color: Color
)

fun getFoodPreset(index: Int): FoodPreset {
    return when (index) {
        1 -> FoodPreset(
            name = "Chicken Inasal",
            emoji = "🍗",
            url = "https://images.unsplash.com/photo-1626700051175-6518c4793f4f?w=400&q=80",
            icon = Icons.Filled.LocalFireDepartment,
            color = Color(0xFFFFCCBC)
        )
        2 -> FoodPreset(
            name = "Halo-Halo",
            emoji = "🍧",
            url = "https://images.unsplash.com/photo-1579954115545-a95591f28bfc?w=400&q=80",
            icon = Icons.Filled.Icecream,
            color = Color(0xFFE8DEF8)
        )
        3 -> FoodPreset(
            name = "Sizzling Sisig",
            emoji = "🍳",
            url = "https://images.unsplash.com/photo-1544025162-d76694265947?w=400&q=80",
            icon = Icons.Filled.Fastfood,
            color = Color(0xFFFFAB91)
        )
        4 -> FoodPreset(
            name = "Calamansi Juice",
            emoji = "🍋",
            url = "https://images.unsplash.com/photo-1513558161293-cdaf765ed2fd?w=400&q=80",
            icon = Icons.Filled.LocalCafe,
            color = Color(0xFFFFF9C4)
        )
        5 -> FoodPreset(
            name = "Burger Combo",
            emoji = "🍔",
            url = "https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=400&q=80",
            icon = Icons.Filled.Fastfood,
            color = Color(0xFFFFE082)
        )
        6 -> FoodPreset(
            name = "Hot Pizza",
            emoji = "🍕",
            url = "https://images.unsplash.com/photo-1513104890138-7c749659a591?w=400&q=80",
            icon = Icons.Filled.Fastfood,
            color = Color(0xFFFFCDD2)
        )
        7 -> FoodPreset(
            name = "Salty Fries",
            emoji = "🍟",
            url = "https://images.unsplash.com/photo-1576107232684-1279f390859f?w=400&q=80",
            icon = Icons.Filled.Fastfood,
            color = Color(0xFFFFECB3)
        )
        8 -> FoodPreset(
            name = "Adobong Pilipino",
            emoji = "🍲",
            url = "https://images.unsplash.com/photo-1608897013039-887f21d8c804?w=400&q=80",
            icon = Icons.Filled.LocalFireDepartment,
            color = Color(0xFFD7CCC8)
        )
        9 -> FoodPreset(
            name = "Pancit Canton",
            emoji = "🍝",
            url = "https://images.unsplash.com/photo-1585032226651-759b368d7246?w=400&q=80",
            icon = Icons.Filled.Fastfood,
            color = Color(0xFFFFF59D)
        )
        10 -> FoodPreset(
            name = "Inihaw na Sikat",
            emoji = "🍢",
            url = "https://images.unsplash.com/photo-1555939594-58d7cb561ad1?w=400&q=80",
            icon = Icons.Filled.LocalFireDepartment,
            color = Color(0xFFFFCCBC)
        )
        11 -> FoodPreset(
            name = "Crispy Lumpia",
            emoji = "🌯",
            url = "https://images.unsplash.com/photo-1541696432-82c6da8ce7bf?w=400&q=80",
            icon = Icons.Filled.Fastfood,
            color = Color(0xFFFFE082)
        )
        12 -> FoodPreset(
            name = "Leche Flan",
            emoji = "🍮",
            url = "https://images.unsplash.com/photo-1488477181946-6428a0291777?w=400&q=80",
            icon = Icons.Filled.Icecream,
            color = Color(0xFFFFECB3)
        )
        else -> FoodPreset(
            name = "General Food",
            emoji = "🍱",
            url = "https://images.unsplash.com/photo-1565299624946-b28f40a0ae38?w=400&q=80",
            icon = Icons.Filled.Fastfood,
            color = Color(0xFFE0F2F1)
        )
    }
}

@Composable
fun FoodItemCard(item: FoodItem, onAdd: () -> Unit) {
    val preset = getFoodPreset(item.imageUrlIndex)
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp), // Dynamic vibrant palette corners
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Highly attractive images from web with local vector/emoji fallbacks
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(preset.color),
                contentAlignment = Alignment.Center
            ) {
                val painter = rememberAsyncImagePainter(model = preset.url)
                val painterState = painter.state
                
                Image(
                    painter = painter,
                    contentDescription = item.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )

                // Render emoji over image or as a beautiful placeholder
                if (painterState is coil.compose.AsyncImagePainter.State.Loading ||
                    painterState is coil.compose.AsyncImagePainter.State.Error) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = preset.emoji,
                            fontSize = 36.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.description,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 16.sp,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "₱${String.format("%.2f", item.price)}",
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    IconButton(
                        onClick = onAdd,
                        modifier = Modifier
                            .size(34.dp)
                            .background(MaterialTheme.colorScheme.primary, CircleShape)
                            .testTag("add_item_${item.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Dagdagan",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

// ================= CART VIEW =================
@Composable
fun CartView(
    cart: Map<FoodItem, Int>,
    onAdd: (FoodItem) -> Unit,
    onRemove: (FoodItem) -> Unit,
    onClear: () -> Unit,
    onCheckout: (Double, Double) -> Unit
) {
    var distanceKm by remember { mutableStateOf(4) } // Default starting distance in km
    val deliveryFee = if (distanceKm <= 3) 60.0 else 60.0 + (distanceKm - 3) * 12.0
    val itemsSubtotal = cart.entries.sumOf { it.key.price * it.value }
    val total = if (cart.isEmpty()) 0.0 else itemsSubtotal + deliveryFee

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Iyong Basket ng Pagkain",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleLarge
            )
            if (cart.isNotEmpty()) {
                TextButton(onClick = onClear) {
                    Icon(Icons.Default.DeleteSweep, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("I-clear", color = MaterialTheme.colorScheme.error)
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (cart.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.ShoppingCart,
                        contentDescription = "Empty Basket",
                        tint = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                        modifier = Modifier.size(80.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "Walang laman ang basket mo. Maglagay muna!",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(cart.entries.toList()) { (item, qty) ->
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp))
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(12.dp)
                                .fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    item.name,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                                Text(
                                    "₱${String.format("%.2f", item.price)}",
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                IconButton(
                                    onClick = { onRemove(item) },
                                    modifier = Modifier
                                        .size(30.dp)
                                        .background(MaterialTheme.colorScheme.surface, CircleShape)
                                        .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                                ) {
                                    Icon(Icons.Default.Remove, contentDescription = null, modifier = Modifier.size(16.dp))
                                }
                                Text("$qty", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                                IconButton(
                                    onClick = { onAdd(item) },
                                    modifier = Modifier
                                        .size(30.dp)
                                        .background(MaterialTheme.colorScheme.primary, CircleShape)
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                }
                             }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // INTERACTIVE DELIVERY DISTANCE SETTER (CUSTOM REQUIREMENT)
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.TwoWheeler,
                                contentDescription = "Delivery Moto",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Distansya ng Delivery",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }

                        // Increments / Decrements
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            IconButton(
                                onClick = { if (distanceKm > 1) distanceKm-- },
                                modifier = Modifier
                                    .size(32.dp)
                                    .background(MaterialTheme.colorScheme.surface, CircleShape)
                                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = "Bawasan", modifier = Modifier.size(14.dp))
                            }

                            Text(
                                text = "$distanceKm km",
                                fontWeight = FontWeight.ExtraBold,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )

                            IconButton(
                                onClick = { if (distanceKm < 30) distanceKm++ },
                                modifier = Modifier
                                    .size(32.dp)
                                    .background(MaterialTheme.colorScheme.primary, CircleShape)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Dagdagan", tint = Color.White, modifier = Modifier.size(14.dp))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    val explanationText = if (distanceKm <= 3) {
                        "₱60.00 Flat rate para sa unang 3 km!"
                    } else {
                        "₱60.00 base (unang 3 km) + ₱${(distanceKm - 3) * 12}.00 para sa dagdag na ${distanceKm - 3} km (₱12/km)"
                    }

                    Text(
                        text = "Rider Fee Price Guide:\n$explanationText",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                        lineHeight = 14.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Pricing details card
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(2.dp)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Subtotal ng Pagkain", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("₱${String.format("%.2f", itemsSubtotal)}", fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Delivery Fee ($distanceKm km)", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("₱${String.format("%.2f", deliveryFee)}", fontWeight = FontWeight.Bold)
                    }
                    Divider(modifier = Modifier.padding(vertical = 12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "Kabuuang Halaga (Total)",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            "₱${String.format("%.2f", total)}",
                            fontWeight = FontWeight.Black,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { onCheckout(distanceKm.toDouble(), deliveryFee) },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("checkout_button"),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("Mag-Checkout at Deliver Na! (Order)", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}

// Extension convenience
fun Modifier.size(size: androidx.compose.ui.unit.Dp) = this.size(size, size)


// ================= CLIENT RIDER GPS REAL-TIME MAP CANVAS VISUALIZER =================
@Composable
fun BuyerOrderTrackingCard(order: Order) {
    Card(
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier.fillMaxWidth(),
        border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFBFF))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Order Status Badge & Store Name
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = order.storeName,
                        fontWeight = FontWeight.ExtraBold,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = order.foodName + " x${order.quantity}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Distansya: ${String.format("%.1f", order.distance)} km • Delivery Fee: ₱${String.format("%.2f", order.deliveryFee)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Styled State badges
                val badgeColor = when (order.status) {
                    "PENDING" -> Color(0xFFFFA000)
                    "PREPARING" -> Color(0xFF1976D2)
                    "OUT_FOR_DELIVERY" -> Color(0xFFFF5722)
                    "DELIVERED" -> Color(0xFF388E3C)
                    else -> Color.Gray
                }
                Card(
                    colors = CardDefaults.cardColors(containerColor = badgeColor),
                    shape = RoundedCornerShape(100.dp)
                ) {
                    Text(
                        text = order.status,
                        fontWeight = FontWeight.Black,
                        fontSize = 11.sp,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // RIDER IDENTIFICATION BAR
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                        RoundedCornerShape(12.dp)
                    )
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.TwoWheeler,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(36.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = order.riderName,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "Kontak: ${order.riderPhone}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = "₱${String.format("%.2f", order.totalPrice)}",
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 16.sp
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // MULTI-STATE GPS MAP INTERACTIVE DRAWER
            if (order.status == "OUT_FOR_DELIVERY") {
                Text(
                    text = "🔴 LIVE REAL-TIME GPS TRACKING:",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                // High-End Custom 2D Canvas neighborhood map with Rider moving step-by-step
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .border(1.5.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(16.dp))
                        .background(Color(0xFFE8F5E9)) // soft lush grass field green
                ) {
                    val roadColor = Color(0xFFCFD8DC) // realistic asphalt road color
                    val riderPrimary = MaterialTheme.colorScheme.primary

                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height

                        // Draw Intersecting Neighborhood Roads for delivery paths
                        drawRect(
                            color = roadColor,
                            topLeft = Offset(0f, 0.1f * h),
                            size = androidx.compose.ui.geometry.Size(w, 0.15f * h)
                        )
                        drawRect(
                            color = roadColor,
                            topLeft = Offset(0.85f * w, 0f),
                            size = androidx.compose.ui.geometry.Size(0.15f * w, h)
                        )
                        drawRect(
                            color = roadColor,
                            topLeft = Offset(0f, 0.85f * h),
                            size = androidx.compose.ui.geometry.Size(w, 0.15f * h)
                        )

                        // Draw Dotted Path connecting Seller to Customer via roads
                        val pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 12f), 0f)
                        drawLine(
                            color = Color(0xFF0288D1),
                            start = Offset(0.1f * w, 0.1f * h),
                            end = Offset(0.9f * w, 0.9f * h),
                            strokeWidth = 6f,
                            pathEffect = pathEffect
                        )

                        // Draw Seller/Store Landmark Dot
                        drawCircle(
                            color = Color(0xFFD50000),
                            radius = 16f,
                            center = Offset(0.1f * w, 0.1f * h)
                        )
                        drawCircle(
                            color = Color.White,
                            radius = 6f,
                            center = Offset(0.1f * w, 0.1f * h)
                        )

                        // Draw Buyer Home Landmark Dot
                        drawCircle(
                            color = Color(0xFF388E3C),
                            radius = 18f,
                            center = Offset(0.9f * w, 0.9f * h)
                        )
                        drawCircle(
                            color = Color.White,
                            radius = 7f,
                            center = Offset(0.9f * w, 0.9f * h)
                        )

                        // Draw Real-Time Positioned Rider Dot!
                        val rX = order.riderLat * w
                        val rY = order.riderLng * h

                        // Glow circle
                        drawCircle(
                            color = riderPrimary.copy(alpha = 0.3f),
                            radius = 32f,
                            center = Offset(rX, rY)
                        )
                        // Rider central node
                        drawCircle(
                            color = riderPrimary,
                            radius = 14f,
                            center = Offset(rX, rY)
                        )
                        drawCircle(
                            color = Color.White,
                            radius = 5f,
                            center = Offset(rX, rY)
                        )
                    }

                    // Floating details info indicators on top of the Canvas Map
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp)
                            .background(Color.Black.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Storefront, null, tint = Color.Red, modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(order.storeName, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }

                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(8.dp)
                            .background(Color.Black.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Home, null, tint = Color.Green, modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Bahay", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }

                    // Simulated ETA card in center
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(8.dp)
                            .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        val distancePct = (order.riderLat - 0.1f) / 0.8f
                        val remSteps = (15 * (1f - distancePct)).toInt().coerceIn(0, 15)
                        Text(
                            text = if (remSteps > 0) "ETA: $remSteps Segundos" else "Andyan na!",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            } else if (order.status == "PREPARING") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "Inihahanda pa ng kusina ang iyong masarap na order...",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else if (order.status == "PENDING") {
                Text(
                    text = "Awtomatikong mag-uupdate kapag tinanggap ng Tindahan.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp)
                )
            } else if (order.status == "DELIVERED") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.CheckCircle, null, tint = Color(0xFF388E3C), modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        "Tagumpay na nadeliver! Salamat sa pag-gamit ng 1McRiders.",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF388E3C)
                    )
                }
            }
        }
    }
}


// ================= SELLER DASHBOARD =================
@Composable
fun SellerDashboard(
    seller: User,
    foodItems: List<FoodItem>,
    orders: List<Order>,
    onAddFoodItem: (String, String, Double, String, Int) -> Unit,
    onDeleteFoodItem: (Long) -> Unit,
    onUpdateOrder: (Order, String) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }

    var newFoodName by remember { mutableStateOf("") }
    var newFoodPrice by remember { mutableStateOf("") }
    var newFoodDesc by remember { mutableStateOf("") }
    var newFoodCategory by remember { mutableStateOf("Main Dishes") }
    var selectedImageIndex by remember { mutableStateOf(1) }

    val categories = listOf("Main Dishes", "Desserts", "Drinks", "Snacks")

    val totalEarnings = orders.filter { it.status == "DELIVERED" }.sumOf { it.totalPrice }

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        // Welcoming card
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondary),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = seller.storeName ?: "Kasamang Tindahan",
                    fontWeight = FontWeight.Black,
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White
                )
                Text(
                    text = "Seller Panel • ${seller.fullName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.8f)
                )
                
                Spacer(modifier = Modifier.height(14.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Kabuuang Kita (Earnings)", fontSize = 11.sp, color = Color.White.copy(alpha = 0.7f))
                        Text("₱${String.format("%.2f", totalEarnings)}", fontWeight = FontWeight.Black, fontSize = 20.sp, color = Color.White)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Natapos na Order", fontSize = 11.sp, color = Color.White.copy(alpha = 0.7f))
                        Text("${orders.count { it.status == "DELIVERED" }} Deliveries", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // HEADER: ORDERS SELLER QUEUE
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Mga Nakapilang Order (${orders.count { it.status != "DELIVERED" && it.status != "CANCELLED" }})",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (orders.none { it.status != "DELIVERED" && it.status != "CANCELLED" }) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Sariwa pa ang araw! Walang bagong orders sa pila sa kasalukuyan.",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            // Loop seller active orders list
            orders.filter { it.status != "DELIVERED" && it.status != "CANCELLED" }.forEach { order ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Buyer: ${order.buyerUsername}", fontWeight = FontWeight.Bold)
                            val statusLabels = when (order.status) {
                                "PENDING" -> "Naka-antabay (Pending)"
                                "PREPARING" -> "Inihahanda (Preparing)"
                                "OUT_FOR_DELIVERY" -> "Nasa Biyahe (On the Way)"
                                else -> "Kumpleto (Delivered)"
                            }
                            Text(statusLabels, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                        Text("${order.foodName} x${order.quantity}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("Kabuuang Singil: ₱${String.format("%.2f", order.totalPrice)}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        
                        Spacer(modifier = Modifier.height(10.dp))

                        // Actions row to advance orders
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            if (order.status == "PENDING") {
                                Button(
                                    onClick = { onUpdateOrder(order, "PREPARING") },
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                    modifier = Modifier.height(36.dp)
                                ) {
                                    Text("Tanggapin at Ihanda", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            } else if (order.status == "PREPARING") {
                                Button(
                                    onClick = { onUpdateOrder(order, "OUT_FOR_DELIVERY") },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE65100)),
                                    modifier = Modifier.height(36.dp)
                                ) {
                                    Icon(Icons.Filled.TwoWheeler, null)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Simulan ang Motor (Deliver)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            } else if (order.status == "OUT_FOR_DELIVERY") {
                                // Can let user quick complete delivery
                                Button(
                                    onClick = { onUpdateOrder(order, "DELIVERED") },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF388E3C)),
                                    modifier = Modifier.height(36.dp)
                                ) {
                                    Text("I-tag bilang DELIVERED", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // FOOD LIST / STORE MENU CONTROL SECTION
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Pang-benta mong Menus (${foodItems.size})",
                fontWeight = FontWeight.ExtraBold,
                style = MaterialTheme.typography.titleMedium
            )
            Button(
                onClick = { showAddDialog = true },
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier.testTag("add_food_item_float")
            ) {
                Icon(Icons.Default.AddCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Magdagdag", fontSize = 12.sp)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (foodItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "Wala ka pang nakalistang pagkain. Magdagdag gamit ang button sa taas!",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            foodItems.forEach { item ->
                val preset = getFoodPreset(item.imageUrlIndex)
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .padding(12.dp)
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Display the food photo!
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(preset.color),
                            contentAlignment = Alignment.Center
                        ) {
                            val painter = rememberAsyncImagePainter(model = preset.url)
                            val painterState = painter.state
                            Image(
                                painter = painter,
                                contentDescription = item.name,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                            if (painterState is coil.compose.AsyncImagePainter.State.Loading ||
                                painterState is coil.compose.AsyncImagePainter.State.Error) {
                                Text(preset.emoji, fontSize = 28.sp)
                            }
                        }
                        
                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                            Text(item.category, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text("₱${String.format("%.2f", item.price)}", fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                        }
                        IconButton(onClick = { onDeleteFoodItem(item.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Burahin", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }

        // ADD NEW MENU MODAL DIALOG
        if (showAddDialog) {
            AlertDialog(
                onDismissRequest = { showAddDialog = false },
                title = { Text("Magdagdag ng Pagkaing Pang-benta") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = newFoodName,
                            onValueChange = { newFoodName = it },
                            label = { Text("Pangalan ng Food / Menu") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = newFoodPrice,
                            onValueChange = { newFoodPrice = it },
                            label = { Text("Presyo (Peso)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = newFoodDesc,
                            onValueChange = { newFoodDesc = it },
                            label = { Text("Maikling Paglalarawan / Description") },
                            maxLines = 3,
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Category Choose
                        Text("Category:", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            categories.forEach { cat ->
                                FilterChip(
                                    selected = newFoodCategory == cat,
                                    onClick = { newFoodCategory = cat },
                                    label = { Text(cat, fontSize = 10.sp) }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        // Picture Choose
                        Text("Larawan ng Pagkain (Pumili ng Larawan):", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            (1..12).forEach { idx ->
                                val preset = getFoodPreset(idx)
                                Card(
                                    modifier = Modifier
                                        .size(68.dp)
                                        .clickable { selectedImageIndex = idx }
                                        .border(
                                            width = if (selectedImageIndex == idx) 3.dp else 1.dp,
                                            color = if (selectedImageIndex == idx) MaterialTheme.colorScheme.primary else Color.LightGray.copy(alpha = 0.5f),
                                            shape = RoundedCornerShape(12.dp)
                                        ),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = preset.color)
                                ) {
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        // Load the Unsplash food photo preview
                                        val painter = rememberAsyncImagePainter(model = preset.url)
                                        val painterState = painter.state
                                        
                                        Image(
                                            painter = painter,
                                            contentDescription = preset.name,
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Crop
                                        )
                                        
                                        // Status layer or loading emoji fallback
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(
                                                    if (selectedImageIndex == idx) Color.Black.copy(alpha = 0.15f) else Color.Transparent
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (painterState is coil.compose.AsyncImagePainter.State.Loading ||
                                                painterState is coil.compose.AsyncImagePainter.State.Error) {
                                                Text(preset.emoji, fontSize = 28.sp)
                                            } else {
                                                // Small floating emoji badge representing the preset category
                                                Box(
                                                    modifier = Modifier
                                                        .align(Alignment.BottomEnd)
                                                        .padding(2.dp)
                                                        .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                                                        .padding(horizontal = 4.dp, vertical = 1.dp)
                                                ) {
                                                    Text(preset.emoji, fontSize = 10.sp, color = Color.White)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val pr = newFoodPrice.toDoubleOrNull() ?: 0.0
                            if (newFoodName.isNotBlank() && pr > 0.0) {
                                onAddFoodItem(newFoodName, newFoodDesc, pr, newFoodCategory, selectedImageIndex)
                                // reset fields
                                newFoodName = ""
                                newFoodPrice = ""
                                newFoodDesc = ""
                                selectedImageIndex = 1
                                showAddDialog = false
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text("I-Publish")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddDialog = false }) {
                        Text("I-cancel")
                    }
                }
            )
        }
    }
}


// ================= ADMIN FULL ACCESS PANEL SCREEN =================
@Composable
fun AdminDashboard(
    allUsers: List<User>,
    allFoodItems: List<FoodItem>,
    allOrders: List<Order>,
    onDeleteUser: (String) -> Unit,
    onDeleteOrder: (Long) -> Unit,
    onDeleteProduct: (Long) -> Unit
) {
    var selectedSection by remember { mutableStateOf(0) } // 0: Metrika, 1: Users, 2: Food Catalog, 3: Orders Logs

    val scrollState = rememberScrollState()

    Column(modifier = Modifier.fillMaxSize()) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "1McRiders MASTER ADMIN PANEL",
                    fontWeight = FontWeight.Black,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = "Ganap na kapangyarihan upang i-edit o baguhin ang mga record sa database.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                )
            }
        }

        // Horizontal navigation strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = selectedSection == 0,
                onClick = { selectedSection = 0 },
                label = { Text("Master Metrics") }
            )
            FilterChip(
                selected = selectedSection == 1,
                onClick = { selectedSection = 1 },
                label = { Text("Mga User Accounts") }
            )
            FilterChip(
                selected = selectedSection == 2,
                onClick = { selectedSection = 2 },
                label = { Text("Food Menus Database") }
            )
            FilterChip(
                selected = selectedSection == 3,
                onClick = { selectedSection = 3 },
                label = { Text("Master Order Logs") }
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // CONTENT DOCKED FOR EACH ADMIN SECTION
        when (selectedSection) {
            0 -> {
                // ANLYTICS
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val grossFlow = allOrders.filter { it.status == "DELIVERED" }.sumOf { it.totalPrice }

                    // Gross card
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Kabuuang Kita ng Delivery System (Total Volume)", style = MaterialTheme.typography.bodySmall)
                            Text("₱${String.format("%.2f", grossFlow)} PHP", fontWeight = FontWeight.Black, fontSize = 24.sp, color = MaterialTheme.colorScheme.onTertiaryContainer)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Card(
                            modifier = Modifier.weight(1f),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("Rehistradong Users", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                                Text("${allUsers.size}", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Costumers: ${allUsers.count { it.userType == "CUSTOMER" }}\nSellers: ${allUsers.count { it.userType == "SELLER" }}", fontSize = 10.sp)
                            }
                        }

                        Card(
                            modifier = Modifier.weight(1f),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("Aktibong Menus", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                                Text("${allFoodItems.size}", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Kategorya: ${allFoodItems.map { it.category }.distinct().size} groups", fontSize = 10.sp)
                            }
                        }
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Orders Database Counter", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                            Text("${allOrders.size} Kabuuang Benta", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "Delivered: ${allOrders.count { it.status == "DELIVERED" }} | Out for Delivery: ${allOrders.count { it.status == "OUT_FOR_DELIVERY" }} | Pending: ${allOrders.count { it.status == "PENDING" }}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
            1 -> {
                // MANAGE USERS
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        Text("Kasalukuyang mga Rehistradong Accounts", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    }
                    items(allUsers) { user ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .padding(12.dp)
                                    .fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(user.fullName, fontWeight = FontWeight.Bold)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Card(
                                            colors = CardDefaults.cardColors(containerColor = if (user.userType == "ADMIN") MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary)
                                        ) {
                                            Text(user.userType, fontSize = 8.sp, color = Color.White, modifier = Modifier.padding(horizontal = 4.dp))
                                        }
                                    }
                                    Text("UName: ${user.username} | Pass: ${user.passwordHash}", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                                    Text("Address: ${user.address}", style = MaterialTheme.typography.bodySmall)
                                }
                                if (user.username != "admin") {
                                    IconButton(onClick = { onDeleteUser(user.username) }) {
                                        Icon(Icons.Default.DeleteForever, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            2 -> {
                // FOOD LIST MASTER
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        Text("Master Food Catalog Editor", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    }
                    items(allFoodItems) { item ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp))
                        ) {
                            Row(
                                modifier = Modifier
                                    .padding(12.dp)
                                    .fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.name, fontWeight = FontWeight.Bold)
                                    Text("Tindahan: ${item.sellerUsername} | Presyo: ₱${String.format("%.2f", item.price)}", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                                    Text(item.description, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                IconButton(onClick = { onDeleteProduct(item.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
            3 -> {
                // MASTER ORDER LOGS
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        Text("Master History of System-wide Orders", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    }
                    items(allOrders) { order ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp))
                        ) {
                            Row(
                                modifier = Modifier
                                    .padding(12.dp)
                                    .fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Order #${order.id} | ${order.storeName}", fontWeight = FontWeight.Bold)
                                    Text("Buyer: ${order.buyerUsername} | ${order.foodName} x${order.quantity}", fontSize = 12.sp)
                                    Text("Status: ${order.status} | Total: ₱${String.format("%.2f", order.totalPrice)}", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                                }
                                IconButton(onClick = { onDeleteOrder(order.id) }) {
                                    Icon(Icons.Default.DeleteForever, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
