package com.example.data

import kotlinx.coroutines.flow.Flow

class StockPartRepository(private val dao: StockPartDao) {
    val allParts: Flow<List<StockPart>> = dao.getAllParts()
    val allTransactions: Flow<List<StockTransaction>> = dao.getAllTransactions()

    suspend fun getPartById(id: Int): StockPart? = dao.getPartById(id)
    suspend fun getPartBySku(sku: String): StockPart? = dao.getPartBySku(sku)

    suspend fun createPart(part: StockPart): Long {
        val newId = dao.insertPart(part)
        dao.insertTransaction(
            StockTransaction(
                partId = newId.toInt(),
                partName = part.name,
                sku = part.sku,
                type = "CREATE",
                quantityDelta = part.quantity,
                notes = "Registrasi part baru. Stok awal: ${part.quantity}"
            )
        )
        return newId
    }

    suspend fun updatePart(part: StockPart, reason: String = "Pembaruan informasi part"): Boolean {
        val old = dao.getPartById(part.id) ?: return false
        val delta = part.quantity - old.quantity
        
        val transactionType = when {
            delta > 0 -> "ADD_STOCK"
            delta < 0 -> "REDUCE_STOCK"
            else -> "EDIT"
        }
        
        dao.updatePart(part)
        
        dao.insertTransaction(
            StockTransaction(
                partId = part.id,
                partName = part.name,
                sku = part.sku,
                type = transactionType,
                quantityDelta = delta,
                notes = if (delta != 0) "Penyesuaian stok (${if (delta > 0) "+" else ""}$delta). $reason" else reason
            )
        )
        return true
    }

    suspend fun adjustStock(partId: Int, delta: Int, notes: String): Boolean {
        val part = dao.getPartById(partId) ?: return false
        val newQty = (part.quantity + delta).coerceAtLeast(0)
        val adjustedPart = part.copy(quantity = newQty, lastUpdated = System.currentTimeMillis())
        
        dao.updatePart(adjustedPart)
        
        dao.insertTransaction(
            StockTransaction(
                partId = partId,
                partName = part.name,
                sku = part.sku,
                type = if (delta > 0) "ADD_STOCK" else "REDUCE_STOCK" ,
                quantityDelta = delta,
                notes = notes
            )
        )
        return true
    }

    suspend fun deletePart(part: StockPart) {
        dao.deletePart(part)
        dao.insertTransaction(
            StockTransaction(
                partId = part.id,
                partName = part.name,
                sku = part.sku,
                type = "DELETE",
                quantityDelta = -part.quantity,
                notes = "Part dihapus dari sistem. Stok terakhir: ${part.quantity}"
            )
        )
    }

    suspend fun resetAllStocksToZero(confirmedCode: String) {
        val timestamp = System.currentTimeMillis()
        dao.resetAllStocksToZero(timestamp)
        dao.insertTransaction(
            StockTransaction(
                partId = -1,
                partName = "SEMUA INVENTARIS",
                sku = "ALL_PARTS",
                type = "RESET_ALL",
                quantityDelta = 0,
                notes = "Reset stok total ke nol. Otorisasi Keamanan: $confirmedCode"
            )
        )
    }

    suspend fun clearHistory() {
        dao.clearAllTransactions()
    }
    
    suspend fun populateDummyData() {
        // Pre-populate with high quality parts if inventory is empty
        val sampleParts = listOf(
            StockPart(name = "Oil Filter K20", sku = "8801234567", category = "Mesin", quantity = 45, minQuantity = 10, location = "Rak A-1", price = 85000.0, notes = "Bahan sintetis premium premium"),
            StockPart(name = "Brake Pad Honda Civic", sku = "7723456789", category = "Pengereman", quantity = 18, minQuantity = 5, location = "Rak B-4", price = 320000.0, notes = "Ketahanan suhu tinggi"),
            StockPart(name = "Spark Plug NGK Iridium", sku = "6634567890", category = "Kelistrikan", quantity = 80, minQuantity = 15, location = "Laci C-2", price = 95000.0, notes = "Pembakaran optimal"),
            StockPart(name = "Shock Absorber Toyota", sku = "5545678901", category = "Suspensi", quantity = 4, minQuantity = 6, location = "Rak G-2", price = 1500000.0, notes = "Hati-hati stok menipis!"),
            StockPart(name = "Fan Belt Gates 5PK", sku = "4456789012", category = "Mesin", quantity = 12, minQuantity = 4, location = "Gantungan D-1", price = 125000.0, notes = "Karet EPDM anti-selip"),
            StockPart(name = "LED Headlight H4", sku = "3367890123", category = "Kelistrikan", quantity = 0, minQuantity = 5, location = "Rak L-3", price = 450000.0, notes = "Stok HABIS!")
        )
        for (part in sampleParts) {
            dao.insertPart(part)
        }
    }
}
