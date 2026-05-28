package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [User::class, FoodItem::class, Order::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun mcDao(): McDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "one_mc_riders_db"
                )
                .fallbackToDestructiveMigration()
                .addCallback(DatabaseCallback(scope))
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class DatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {

        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    val dao = database.mcDao()
                    
                    // Seed Admin Account
                    dao.insertUser(
                        User(
                            username = "admin",
                            passwordHash = "admin", // simple plain hash for prototype ease
                            userType = "ADMIN",
                            fullName = "1McRiders Admin",
                            phoneNumber = "0999-111-2222",
                            address = "General Santos City Main Office"
                        )
                    )

                    // Seed Seller Account
                    dao.insertUser(
                        User(
                            username = "mang_inasal",
                            passwordHash = "mang123",
                            userType = "SELLER",
                            fullName = "Mang Inasal Owner",
                            phoneNumber = "0917-888-7777",
                            address = "SM Mall Ground Floor, Manila",
                            storeName = "Mang Inasal - SM Manila"
                        )
                    )

                    // Seed Customer Account
                    dao.insertUser(
                        User(
                            username = "costumer",
                            passwordHash = "costumer",
                            userType = "CUSTOMER",
                            fullName = "Juan dela Cruz",
                            phoneNumber = "0918-555-4444",
                            address = "123 Mabini St, Tondo, Manila"
                        )
                    )

                    // Seed Mouthwatering Traditional Filipino Food Items
                    dao.insertFoodItem(
                        FoodItem(
                            sellerUsername = "mang_inasal",
                            name = "Chicken Inasal - Pecho Large",
                            description = "The absolute Filipino classic grilled chicken breast marinated with lemongrass, calamansi, and inasal oils. Served fresh and juicy.",
                            price = 149.00,
                            category = "Main Dishes",
                            imageUrlIndex = 1
                        )
                    )

                    dao.insertFoodItem(
                        FoodItem(
                            sellerUsername = "mang_inasal",
                            name = "Classic Halo-Halo Double",
                            description = "Delectable iced treat layered with sweetened banana, jackfruit, ube halaya, creamy leche flan, and evaporated milk.",
                            price = 99.00,
                            category = "Desserts",
                            imageUrlIndex = 2
                        )
                    )

                    dao.insertFoodItem(
                        FoodItem(
                            sellerUsername = "mang_inasal",
                            name = "Sizzling Pork Sisig Combo",
                            description = "Finely chopped pork face, ears, and liver seasoned with calamansi, onions, and chili peppers. Served crispy on sizzler plate.",
                            price = 189.00,
                            category = "Main Dishes",
                            imageUrlIndex = 3
                        )
                    )

                    dao.insertFoodItem(
                        FoodItem(
                            sellerUsername = "mang_inasal",
                            name = "Iced Sweet Calamansi Juice",
                            description = "Pure freshly squeezed Philippine limes sweetened naturally. Very rich in Vitamin C and perfectly refreshing.",
                            price = 45.00,
                            category = "Drinks",
                            imageUrlIndex = 4
                        )
                    )
                }
            }
        }
    }
}
