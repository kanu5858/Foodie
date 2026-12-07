package com.kanu.foodie.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.kanu.foodie.data.local.dao.GroupCartDao
import com.kanu.foodie.data.local.dao.MenuItemDao
import com.kanu.foodie.data.local.dao.RestaurantDao
import com.kanu.foodie.data.local.dao.ScheduledOrderDao
import com.kanu.foodie.data.local.dao.UserDao
import com.kanu.foodie.data.local.entity.GroupCartEntity
import com.kanu.foodie.data.local.entity.GroupCartItemEntity
import com.kanu.foodie.data.local.entity.MenuItemEntity
import com.kanu.foodie.data.local.entity.RestaurantEntity
import com.kanu.foodie.data.local.entity.ScheduledOrderEntity
import com.kanu.foodie.data.local.entity.UserEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        UserEntity::class,
        RestaurantEntity::class,
        MenuItemEntity::class,
        GroupCartEntity::class,
        GroupCartItemEntity::class,
        ScheduledOrderEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun restaurantDao(): RestaurantDao
    abstract fun menuItemDao(): MenuItemDao
    abstract fun groupCartDao(): GroupCartDao
    abstract fun scheduledOrderDao(): ScheduledOrderDao

    companion object {
        /**
         * Removes the old plaintext password column while keeping profile data on upgrades.
         */
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS users_new (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        userId TEXT NOT NULL,
                        authUid TEXT NOT NULL,
                        name TEXT NOT NULL,
                        address TEXT NOT NULL,
                        country TEXT NOT NULL,
                        zipCode TEXT NOT NULL,
                        email TEXT NOT NULL,
                        sex TEXT NOT NULL,
                        languages TEXT NOT NULL,
                        about TEXT NOT NULL
                    )""".trimIndent()
                )
                db.execSQL(
                    """INSERT INTO users_new
                        (id, userId, authUid, name, address, country, zipCode, email, sex, languages, about)
                        SELECT id, userId, '', name, address, country, zipCode, email, sex, languages, about
                        FROM users""".trimIndent()
                )
                db.execSQL("DROP TABLE users")
                db.execSQL("ALTER TABLE users_new RENAME TO users")
            }
        }

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "foodie_database"
                )
                    .addCallback(DatabaseCallback())
                    .addMigrations(MIGRATION_1_2)
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        prepopulateDatabase(database)
                    }
                }
            }

            override fun onOpen(db: SupportSQLiteDatabase) {
                super.onOpen(db)
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        if (database.restaurantDao().getCount() == 0) {
                            prepopulateDatabase(database)
                        }
                    }
                }
            }
        }

        private suspend fun prepopulateDatabase(db: AppDatabase) {
            val restaurants = listOf(
                RestaurantEntity(
                    id = 1,
                    name = "Sultan's Pizza Station",
                    category = "Pizza",
                    rating = 4.8,
                    deliveryTime = "15-25 min",
                    deliveryFee = 1.99,
                    imageUrl = "margherita",
                    description = "Artisanal stone-baked woodfired pizzas with fresh ingredients and authentic mozzarella.",
                    isPopular = true
                ),
                RestaurantEntity(
                    id = 2,
                    name = "Grill & BBQ Haven",
                    category = "Grill & BBQ",
                    rating = 4.7,
                    deliveryTime = "25-35 min",
                    deliveryFee = 2.49,
                    imageUrl = "grilled_ribeye_steak",
                    description = "Smoky tender ribs, flame-grilled steaks, and gourmet sides served hot.",
                    isPopular = true
                ),
                RestaurantEntity(
                    id = 3,
                    name = "Burger Town House",
                    category = "Fast Food",
                    rating = 4.9,
                    deliveryTime = "15-20 min",
                    deliveryFee = 0.99,
                    imageUrl = "classic_beef_burger",
                    description = "Smash burgers, crispy seasoned fries, thick milkshakes and secret signature sauces.",
                    isPopular = true
                ),
                RestaurantEntity(
                    id = 4,
                    name = "Green Bowl & Salad",
                    category = "Healthy",
                    rating = 4.6,
                    deliveryTime = "20-30 min",
                    deliveryFee = 1.49,
                    imageUrl = "quinoa_salad_bowl",
                    description = "Nutritious organic bowls, keto salads, fresh cold-pressed juices and smoothie bowls.",
                    isPopular = false
                ),
                RestaurantEntity(
                    id = 5,
                    name = "Tokyo Noodle & Sushi",
                    category = "Asian",
                    rating = 4.8,
                    deliveryTime = "25-40 min",
                    deliveryFee = 2.99,
                    imageUrl = "salmon_nigiri",
                    description = "Hand-rolled sushi rolls, rich pork ramen, dumplings and traditional teriyaki.",
                    isPopular = true
                ),
                RestaurantEntity(
                    id = 6,
                    name = "Sweet Bites Bakery",
                    category = "Desserts",
                    rating = 4.9,
                    deliveryTime = "15-25 min",
                    deliveryFee = 1.29,
                    imageUrl = "berry_blast_smoothie",
                    description = "Freshly baked donuts, lava cakes, macarons, gelato and specialty coffees.",
                    isPopular = false
                )
            )

            db.restaurantDao().insertAll(restaurants)

            val menuItems = listOf(
                // Restaurant 1: Pizza
                MenuItemEntity(101, 1, "Cheese Lovers Pepperoni Pizza", 8.86, "Loaded with extra mozzarella, pepperoni, and rich tomato sauce.", "Pizza", 680, "pepperoni_lovers"),
                MenuItemEntity(102, 1, "Margherita Special Pizza", 7.99, "Fresh basil, sliced tomatoes, extra virgin olive oil, and buffalo mozzarella.", "Pizza", 540, "margherita"),
                MenuItemEntity(103, 1, "BBQ Chicken Pizza", 9.50, "Grilled chicken breast, red onions, cilantro, and tangy BBQ sauce.", "Pizza", 720, "bbq_chicken_delight"),

                // Restaurant 2: Grill & BBQ
                MenuItemEntity(201, 2, "Smoky Ribeye Steak", 18.99, "Prime 10oz ribeye grilled to perfection with herb garlic butter.", "Grill & BBQ", 850, "grilled_ribeye_steak"),
                MenuItemEntity(202, 2, "Honey BBQ Ribs", 15.49, "Slow-cooked pork ribs smothered in sweet honey BBQ marinade.", "Grill & BBQ", 920, "smoked_bbq_brisket"),
                MenuItemEntity(203, 2, "Grilled Chicken Skewers", 11.99, "Marinated chicken breast skewers served with garlic aioli.", "Grill & BBQ", 460, "honey_mustard_glazed_tenders"),

                // Restaurant 3: Burger
                MenuItemEntity(301, 3, "Classic Cheese Burger", 5.99, "Juicy beef patty topped with melted cheese, fresh lettuce, tomato, and pickles.", "Fast Food", 520, "classic_beef_burger"),
                MenuItemEntity(302, 3, "Double Bacon Deluxe Burger", 8.89, "Two smashed patties, crispy smoked bacon, cheddar, and caramelised onions.", "Fast Food", 790, "spicy_jalapeno_burger"),
                MenuItemEntity(303, 3, "Crispy Seasoned Fries", 2.99, "Golden golden-brown potato fries seasoned with Cajun spice.", "Fast Food", 310, "crispy_seasoned_fries"),

                // Restaurant 4: Healthy
                MenuItemEntity(401, 4, "Chicken Avocado Bowl", 9.99, "Grilled chicken, avocado slices, quinoa, cherry tomatoes, and tahini dressing.", "Healthy", 420, "chicken_avocado_bliss"),
                MenuItemEntity(402, 4, "Mediterranean Greek Salad", 7.49, "Cucumbers, olives, feta cheese, oregano, and Greek olive oil.", "Healthy", 280, "quinoa_salad_bowl"),

                // Restaurant 5: Asian
                MenuItemEntity(501, 5, "Tonkotsu Pork Ramen", 12.99, "Rich pork broth, chashu pork belly, bamboo shoots, and soft-boiled egg.", "Asian", 650, "thai_red_curry"),
                MenuItemEntity(502, 5, "Salmon Nigiri & Roll Combo", 14.50, "6 pieces of fresh salmon nigiri and 8 pieces of spicy salmon roll.", "Asian", 480, "salmon_nigiri"),

                // Restaurant 6: Desserts
                MenuItemEntity(601, 6, "Chocolate Lava Cake", 4.99, "Warm molten chocolate cake served with vanilla gelato.", "Desserts", 450, "berry_blast_smoothie"),
                MenuItemEntity(602, 6, "Glazed Donut Box (6 Pcs)", 6.49, "Assorted handcrafted glazed donuts with chocolate and berry toppings.", "Desserts", 580, "iced_caramel_macchiato")
            )

            db.menuItemDao().insertAll(menuItems)

            // Seed default active group cart
            val initialCart = GroupCartEntity(
                id = "FOODIE-8921",
                hostUserId = "flores123",
                status = "ACTIVE"
            )
            db.groupCartDao().createGroupCart(initialCart)

            // Seed initial items for group bill splitting demo
            db.groupCartDao().insertCartItem(
                GroupCartItemEntity(
                    cartId = "FOODIE-8921",
                    userId = "flores123",
                    userName = "Flores (Host)",
                    itemName = "Cheese Lovers Pepperoni Pizza",
                    price = 8.86,
                    quantity = 1
                )
            )
            db.groupCartDao().insertCartItem(
                GroupCartItemEntity(
                    cartId = "FOODIE-8921",
                    userId = "flores123",
                    userName = "Flores (Host)",
                    itemName = "Classic Cheese Burger",
                    price = 5.99,
                    quantity = 1
                )
            )
            db.groupCartDao().insertCartItem(
                GroupCartItemEntity(
                    cartId = "FOODIE-8921",
                    userId = "john_doe",
                    userName = "John",
                    itemName = "Double Bacon Deluxe Burger",
                    price = 8.89,
                    quantity = 1
                )
            )
            db.groupCartDao().insertCartItem(
                GroupCartItemEntity(
                    cartId = "FOODIE-8921",
                    userId = "john_doe",
                    userName = "John",
                    itemName = "Crispy Seasoned Fries",
                    price = 2.99,
                    quantity = 1
                )
            )

            // Seed sample scheduled order
            db.scheduledOrderDao().insertScheduledOrder(
                ScheduledOrderEntity(
                    restaurantName = "Sultan's Pizza Station",
                    itemsSummary = "1x Pepperoni Pizza, 2x Garlic Bread",
                    totalPrice = 16.84,
                    deliveryTime = "Tomorrow at 07:30 PM",
                    status = "SCHEDULED"
                )
            )
        }
    }
}
