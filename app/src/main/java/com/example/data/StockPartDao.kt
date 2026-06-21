package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface StockPartDao {
    // ---- Stock Parts ----
    @Query("SELECT * FROM stock_parts ORDER BY lastUpdated DESC")
    fun getAllParts(): Flow<List<StockPart>>

    @Query("SELECT * FROM stock_parts WHERE id = :id")
    suspend fun getPartById(id: Int): StockPart?

    @Query("SELECT * FROM stock_parts WHERE sku = :sku LIMIT 1")
    suspend fun getPartBySku(sku: String): StockPart?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPart(part: StockPart): Long

    @Update
    suspend fun updatePart(part: StockPart)

    @Delete
    suspend fun deletePart(part: StockPart)

    @Query("DELETE FROM stock_parts")
    suspend fun clearAllParts()

    // ---- Transactions (Mutasi Stok) ----
    @Query("SELECT * FROM stock_transactions ORDER BY timestamp DESC")
    fun getAllTransactions(): Flow<List<StockTransaction>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: StockTransaction)

    @Query("DELETE FROM stock_transactions")
    suspend fun clearAllTransactions()
    
    // ---- Advanced custom queries ----
    @Query("UPDATE stock_parts SET quantity = 0, lastUpdated = :timestamp")
    suspend fun resetAllStocksToZero(timestamp: Long)
}
