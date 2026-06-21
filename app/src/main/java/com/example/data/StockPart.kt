package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "stock_parts")
data class StockPart(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val sku: String, // Barcode
    val category: String,
    val quantity: Int,
    val minQuantity: Int,
    val location: String = "",
    val price: Double = 0.0,
    val notes: String = "",
    val lastUpdated: Long = System.currentTimeMillis()
)

@Entity(tableName = "stock_transactions")
data class StockTransaction(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val partId: Int,
    val partName: String,
    val sku: String,
    val type: String, // "CREATE", "ADD_STOCK", "REDUCE_STOCK", "EDIT", "RESET"
    val quantityDelta: Int,
    val notes: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
