package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface McDao {
    // ---- USERS ----
    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    suspend fun getUser(username: String): User?

    @Query("SELECT * FROM users")
    fun getAllUsersFlow(): Flow<List<User>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User)

    @Query("DELETE FROM users WHERE username = :username")
    suspend fun deleteUser(username: String)

    // ---- FOOD ITEMS ----
    @Query("SELECT * FROM food_items ORDER BY id DESC")
    fun getAllFoodItemsFlow(): Flow<List<FoodItem>>

    @Query("SELECT * FROM food_items WHERE sellerUsername = :sellerUsername ORDER BY id DESC")
    fun getFoodItemsBySeller(sellerUsername: String): Flow<List<FoodItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFoodItem(item: FoodItem)

    @Update
    suspend fun updateFoodItem(item: FoodItem)

    @Query("DELETE FROM food_items WHERE id = :id")
    suspend fun deleteFoodItemById(id: Long)

    // ---- ORDERS ----
    @Query("SELECT * FROM orders ORDER BY timestamp DESC")
    fun getAllOrdersFlow(): Flow<List<Order>>

    @Query("SELECT * FROM orders WHERE buyerUsername = :buyerUsername ORDER BY timestamp DESC")
    fun getOrdersByBuyer(buyerUsername: String): Flow<List<Order>>

    @Query("SELECT * FROM orders WHERE sellerUsername = :sellerUsername ORDER BY timestamp DESC")
    fun getOrdersBySeller(sellerUsername: String): Flow<List<Order>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: Order)

    @Update
    suspend fun updateOrder(order: Order)

    @Query("DELETE FROM orders WHERE id = :id")
    suspend fun deleteOrderById(id: Long)
}
