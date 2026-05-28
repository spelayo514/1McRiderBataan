package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey val username: String,
    val passwordHash: String,
    val userType: String, // "CUSTOMER", "SELLER", "ADMIN"
    val fullName: String,
    val phoneNumber: String,
    val address: String,
    val storeName: String? = null // For sellers
)

@Entity(tableName = "food_items")
data class FoodItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sellerUsername: String,
    val name: String,
    val description: String,
    val price: Double,
    val category: String, // e.g. "Main Dish", "Snack", "Drink", "Dessert"
    val imageUrlIndex: Int = 0 // Used to pick template food icons/vectors
)

@Entity(tableName = "orders")
data class Order(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val buyerUsername: String,
    val sellerUsername: String,
    val storeName: String,
    val foodId: Long,
    val foodName: String,
    val price: Double,
    val quantity: Int,
    val totalPrice: Double,
    val status: String, // "PENDING", "PREPARING", "OUT_FOR_DELIVERY", "DELIVERED", "CANCELLED"
    val timestamp: Long = System.currentTimeMillis(),
    val riderName: String = "Rider Juan",
    val riderPhone: String = "0917-123-4567",
    val riderLat: Float = 0.0f, // Simulated GPS latitude coordinate
    val riderLng: Float = 0.0f, // Simulated GPS longitude coordinate
    val distance: Double = 3.0,
    val deliveryFee: Double = 60.0
)
