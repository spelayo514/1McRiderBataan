package com.example.data

import kotlinx.coroutines.flow.Flow

class McRepository(private val dao: McDao) {

    // Users
    suspend fun getUser(username: String): User? {
        return dao.getUser(username)
    }

    fun getAllUsers(): Flow<List<User>> {
        return dao.getAllUsersFlow()
    }

    suspend fun registerUser(user: User) {
        dao.insertUser(user)
    }

    suspend fun deleteUser(username: String) {
        dao.deleteUser(username)
    }

    // Food Items
    fun getAllFoodItems(): Flow<List<FoodItem>> {
        return dao.getAllFoodItemsFlow()
    }

    fun getFoodItemsBySeller(sellerUsername: String): Flow<List<FoodItem>> {
        return dao.getFoodItemsBySeller(sellerUsername)
    }

    suspend fun insertFoodItem(item: FoodItem) {
        dao.insertFoodItem(item)
    }

    suspend fun updateFoodItem(item: FoodItem) {
        dao.updateFoodItem(item)
    }

    suspend fun deleteFoodItem(id: Long) {
        dao.deleteFoodItemById(id)
    }

    // Orders
    fun getAllOrders(): Flow<List<Order>> {
        return dao.getAllOrdersFlow()
    }

    fun getOrdersForBuyer(buyerUsername: String): Flow<List<Order>> {
        return dao.getOrdersByBuyer(buyerUsername)
    }

    fun getOrdersForSeller(sellerUsername: String): Flow<List<Order>> {
        return dao.getOrdersBySeller(sellerUsername)
    }

    suspend fun insertOrder(order: Order) {
        dao.insertOrder(order)
    }

    suspend fun updateOrder(order: Order) {
        dao.updateOrder(order)
    }

    suspend fun deleteOrder(id: Long) {
        dao.deleteOrderById(id)
    }
}
