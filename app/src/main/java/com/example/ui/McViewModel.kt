package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.FoodItem
import com.example.data.McRepository
import com.example.data.Order
import com.example.data.User
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.random.Random

class McViewModel(private val repository: McRepository) : ViewModel() {

    // --- Authentication State ---
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    // --- Active states ---
    val allUsers: StateFlow<List<User>> = repository.getAllUsers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allFoodItems: StateFlow<List<FoodItem>> = repository.getAllFoodItems()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allOrders: StateFlow<List<Order>> = repository.getAllOrders()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Filtering lists ---
    val activeBuyerOrders: StateFlow<List<Order>> = _currentUser
        .filterNotNull()
        .flatMapLatest { user -> repository.getOrdersForBuyer(user.username) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeSellerOrders: StateFlow<List<Order>> = _currentUser
        .filterNotNull()
        .flatMapLatest { user -> repository.getOrdersForSeller(user.username) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Local Cart state (In-memory) ---
    // Maps FoodItem to quantity
    private val _cart = MutableStateFlow<Map<FoodItem, Int>>(emptyMap())
    val cart: StateFlow<Map<FoodItem, Int>> = _cart.asStateFlow()

    // --- GPS Simulating Jobs Map ---
    private val activeGpsJobs = mutableMapOf<Long, Job>()

    init {
        // Automatically check to resume any active OUT_FOR_DELIVERY orders simulation on launch once
        viewModelScope.launch {
            repository.getAllOrders().first().filter { it.status == "OUT_FOR_DELIVERY" }.forEach { order ->
                if (!activeGpsJobs.containsKey(order.id)) {
                    startGpsSimulation(order)
                }
            }
        }
    }

    // --- Auth Workflows ---
    fun login(username: String, passwordHash: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch(Dispatchers.IO) {
            _authError.value = null
            val user = repository.getUser(username)
            if (user != null && user.passwordHash == passwordHash) {
                _currentUser.value = user
                launch(Dispatchers.Main) { onSuccess() }
            } else {
                _authError.value = "Maling Username o Password. Subukang muli."
            }
        }
    }

    fun register(
        username: String,
        passwordHash: String,
        userType: String,
        fullName: String,
        phoneNumber: String,
        address: String,
        storeName: String? = null,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            _authError.value = null
            if (username.isBlank() || passwordHash.isBlank() || fullName.isBlank() || address.isBlank()) {
                _authError.value = "Kailangan punan ang lahat ng patlang!"
                return@launch
            }
            val existing = repository.getUser(username)
            if (existing != null) {
                _authError.value = "Mayroon nang kaparehong username. Subukan ang iba."
                return@launch
            }
            
            val user = User(
                username = username,
                passwordHash = passwordHash,
                userType = userType,
                fullName = fullName,
                phoneNumber = phoneNumber,
                address = address,
                storeName = if (userType == "SELLER") storeName ?: "$fullName's Kitchen" else null
            )
            repository.registerUser(user)
            _currentUser.value = user
            launch(Dispatchers.Main) { onSuccess() }
        }
    }

    fun logout() {
        _currentUser.value = null
        _cart.value = emptyMap()
    }

    // --- Cart Workflows ---
    fun addToCart(foodItem: FoodItem) {
        val currentMap = _cart.value.toMutableMap()
        val count = currentMap[foodItem] ?: 0
        currentMap[foodItem] = count + 1
        _cart.value = currentMap
    }

    fun removeFromCart(foodItem: FoodItem) {
        val currentMap = _cart.value.toMutableMap()
        val count = currentMap[foodItem] ?: 0
        if (count <= 1) {
            currentMap.remove(foodItem)
        } else {
            currentMap[foodItem] = count - 1
        }
        _cart.value = currentMap
    }

    fun clearCart() {
        _cart.value = emptyMap()
    }

    // --- Checkout Workflow ---
    fun checkout(distance: Double, deliveryFee: Double) {
        val buyer = _currentUser.value ?: return
        val currentCart = _cart.value
        if (currentCart.isEmpty()) return

        viewModelScope.launch(Dispatchers.IO) {
            // Group cart entries by seller to construct order entities
            currentCart.forEach { (food, qty) ->
                // Look up store name
                val seller = repository.getUser(food.sellerUsername)
                val storeName = seller?.storeName ?: "Sikat na Kainang Rider"
                
                // Select a random rider details
                val riders = listOf(
                    Pair("Rider Juan", "0917-234-8843"),
                    Pair("Rider Pedro", "0918-111-4432"),
                    Pair("Rider Kiko", "0921-999-5553"),
                    Pair("Rider Dodong", "0999-777-6611")
                )
                val selectedRider = riders[Random.nextInt(riders.size)]

                val order = Order(
                    buyerUsername = buyer.username,
                    sellerUsername = food.sellerUsername,
                    storeName = storeName,
                    foodId = food.id,
                    foodName = food.name,
                    price = food.price,
                    quantity = qty,
                    totalPrice = food.price * qty + deliveryFee,
                    status = "PENDING",
                    riderName = selectedRider.first,
                    riderPhone = selectedRider.second,
                    riderLat = 0.1f,
                    riderLng = 0.1f,
                    distance = distance,
                    deliveryFee = deliveryFee
                )
                repository.insertOrder(order)
            }
            // Clear cart upon successful transaction
            launch(Dispatchers.Main) {
                clearCart()
            }
        }
    }

    // --- Seller Workflows ---
    fun addMenuFoodItem(name: String, description: String, price: Double, category: String, imageUrlIndex: Int) {
        val seller = _currentUser.value ?: return
        if (name.isBlank() || price <= 0.0) return

        viewModelScope.launch(Dispatchers.IO) {
            val item = FoodItem(
                sellerUsername = seller.username,
                name = name,
                description = description,
                price = price,
                category = category,
                imageUrlIndex = imageUrlIndex
            )
            repository.insertFoodItem(item)
        }
    }

    fun updateMenuFoodItem(item: FoodItem) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateFoodItem(item)
        }
    }

    fun deleteMenuFoodItem(id: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteFoodItem(id)
        }
    }

    fun updateOrderStatus(order: Order, newStatus: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val updated = order.copy(status = newStatus)
            repository.updateOrder(updated)

            withContext(Dispatchers.Main) {
                if (newStatus == "OUT_FOR_DELIVERY") {
                    startGpsSimulation(updated)
                } else if (newStatus != "OUT_FOR_DELIVERY" && activeGpsJobs.containsKey(order.id)) {
                    activeGpsJobs[order.id]?.cancel()
                    activeGpsJobs.remove(order.id)
                }
            }
        }
    }

    // --- Admin Master Controllers ---
    fun deleteUserMaster(username: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteUser(username)
        }
    }

    fun deleteOrderMaster(id: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteOrder(id)
        }
    }

    // --- GPS Simulation Mechanics ---
    private fun startGpsSimulation(order: Order) {
        // Cancel existing simulation if already running
        activeGpsJobs[order.id]?.cancel()

        val job = viewModelScope.launch(Dispatchers.IO) {
            val maxSteps = 15 // Takes 15 seconds to finish delivery
            
            // Calculate a starting step based on the rider's current position to resume elegantly on relaunch
            val startStep = if (order.riderLat > 0.1f) {
                val alpha = (order.riderLat - 0.1f) / 0.8f
                (alpha * maxSteps).toInt().coerceIn(0, maxSteps - 1)
            } else {
                0
            }

            var currentStep = startStep

            try {
                while (currentStep <= maxSteps) {
                    val alpha = currentStep.toFloat() / maxSteps.toFloat()
                    // Linear interpolation with slight random perturbation to look realistic
                    val baseLat = 0.1f + alpha * 0.8f
                    val baseLng = 0.1f + alpha * 0.8f
                    
                    val wiggleLat = if (currentStep in 1 until maxSteps) (Random.nextFloat() - 0.5f) * 0.04f else 0f
                    val wiggleLng = if (currentStep in 1 until maxSteps) (Random.nextFloat() - 0.5f) * 0.04f else 0f

                    val updatedOrder = order.copy(
                        status = "OUT_FOR_DELIVERY",
                        riderLat = baseLat + wiggleLat,
                        riderLng = baseLng + wiggleLng
                    )
                    repository.updateOrder(updatedOrder)

                    delay(1000)
                    currentStep++
                }

                // Mark completed automatically when destination is reached!
                val finalOrder = order.copy(
                    status = "DELIVERED",
                    riderLat = 0.9f,
                    riderLng = 0.9f
                )
                repository.updateOrder(finalOrder)
            } catch (e: Exception) {
                // Catch any database updates error or cancellation gracefully
                e.printStackTrace()
            } finally {
                withContext(Dispatchers.Main) {
                    activeGpsJobs.remove(order.id)
                }
            }
        }
        activeGpsJobs[order.id] = job
    }

    override fun onCleared() {
        super.onCleared()
        activeGpsJobs.values.forEach { it.cancel() }
        activeGpsJobs.clear()
    }
}

class McViewModelFactory(private val repository: McRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(McViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return McViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
