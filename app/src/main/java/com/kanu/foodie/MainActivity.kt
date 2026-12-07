package com.kanu.foodie

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.kanu.foodie.data.local.AppDatabase
import com.kanu.foodie.data.repository.FoodieRepository
import com.kanu.foodie.navigation.RootNavGraph
import com.kanu.foodie.ui.theme.FoodieTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = AppDatabase.getDatabase(applicationContext)
        val repository = FoodieRepository(database)

        setContent {
            FoodieTheme {
                RootNavGraph(repository = repository)
            }
        }
    }
}
