package com.kanu.foodie

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.kanu.foodie.data.local.AppDatabase
import com.kanu.foodie.data.repository.FirebaseAuthRepositoryImpl
import com.kanu.foodie.data.repository.FirebaseRealtimeCatalogRepositoryImpl
import com.kanu.foodie.data.repository.RoomFoodieRepository
import com.kanu.foodie.navigation.RootNavGraph
import com.kanu.foodie.ui.theme.FoodieTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = AppDatabase.getDatabase(applicationContext)
        // Keep the data source choice at the composition root so a Firebase adapter can be swapped here.
        val repository = RoomFoodieRepository(database)
        val authRepository = FirebaseAuthRepositoryImpl()
        val catalogRepository = FirebaseRealtimeCatalogRepositoryImpl()

        setContent {
            FoodieTheme {
                RootNavGraph(
                    repository = repository,
                    authRepository = authRepository,
                    catalogRepository = catalogRepository,
                )
            }
        }
    }
}
