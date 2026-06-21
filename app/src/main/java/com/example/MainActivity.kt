package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.data.AppDatabase
import com.example.data.StockPartRepository
import com.example.ui.StockPartAppScreen
import com.example.ui.StockViewModel
import com.example.ui.StockViewModelFactory
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Initialize Local SQLite Room Database Engine
        val database = AppDatabase.getDatabase(this)
        val repository = StockPartRepository(database.stockPartDao())
        
        // Factory-bound instantiation of ViewModel
        val viewModel: StockViewModel by viewModels {
            StockViewModelFactory(repository)
        }

        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    StockPartAppScreen(viewModel = viewModel)
                }
            }
        }
    }
}
