package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.StockPart
import com.example.data.StockPartRepository
import com.example.data.StockTransaction
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class StockViewModel(private val repository: StockPartRepository) : ViewModel() {

    // --- State streams ---
    val parts: StateFlow<List<StockPart>> = repository.allParts
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val transactions: StateFlow<List<StockTransaction>> = repository.allTransactions
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // --- UI Filters ---
    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("Semua")
    val selectedCategory = _selectedCategory.asStateFlow()

    private val _showLowStockOnly = MutableStateFlow(false)
    val showLowStockOnly = _showLowStockOnly.asStateFlow()

    // Filtered inventory stream
    val filteredParts: StateFlow<List<StockPart>> = combine(
        parts, searchQuery, selectedCategory, showLowStockOnly
    ) { partList, query, cat, lowStock ->
        partList.filter { part ->
            val matchesQuery = part.name.contains(query, ignoreCase = true) || 
                               part.sku.contains(query, ignoreCase = true) ||
                               part.location.contains(query, ignoreCase = true)
            
            val matchesCategory = cat == "Semua" || part.category == cat
            
            val matchesLowStock = !lowStock || part.quantity <= part.minQuantity
            
            matchesQuery && matchesCategory && matchesLowStock
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Automated Report Cache ---
    private val _generatedReport = MutableStateFlow<String?>(null)
    val generatedReport = _generatedReport.asStateFlow()

    init {
        // Automatically check if database is empty and populate high-quality dummy data
        viewModelScope.launch {
            parts.first() // Wait for first pull
            if (parts.value.isEmpty()) {
                repository.populateDummyData()
            }
        }
    }

    // --- Operations ---
    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSelectedCategory(cat: String) {
        _selectedCategory.value = cat
    }

    fun setShowLowStockOnly(show: Boolean) {
        _showLowStockOnly.value = show
    }

    fun createPart(name: String, sku: String, category: String, quantity: Int, minQuantity: Int, location: String, price: Double, notes: String) {
        viewModelScope.launch {
            repository.createPart(
                StockPart(
                    name = name,
                    sku = sku,
                    category = category,
                    quantity = quantity,
                    minQuantity = minQuantity,
                    location = location,
                    price = price,
                    notes = notes,
                    lastUpdated = System.currentTimeMillis()
                )
            )
        }
    }

    fun updatePart(id: Int, name: String, sku: String, category: String, quantity: Int, minQuantity: Int, location: String, price: Double, notes: String, reason: String = "Pembaruan informasi part") {
        viewModelScope.launch {
            repository.updatePart(
                StockPart(
                    id = id,
                    name = name,
                    sku = sku,
                    category = category,
                    quantity = quantity,
                    minQuantity = minQuantity,
                    location = location,
                    price = price,
                    notes = notes,
                    lastUpdated = System.currentTimeMillis()
                ),
                reason = reason
            )
        }
    }

    fun adjustStock(partId: Int, delta: Int, notes: String) {
        viewModelScope.launch {
            repository.adjustStock(partId, delta, notes)
        }
    }

    fun deletePart(part: StockPart) {
        viewModelScope.launch {
            repository.deletePart(part)
        }
    }

    fun resetAllStocksToZero(confirmedCode: String) {
        viewModelScope.launch {
            repository.resetAllStocksToZero(confirmedCode)
        }
    }

    fun clearLogHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }

    // --- Automated Stock Report Generation Line-by-Line ---
    fun generateInvoiceReport() {
        val currentParts = parts.value
        val totalParts = currentParts.size
        val totalStock = currentParts.sumOf { it.quantity }
        val totalValuation = currentParts.sumOf { it.quantity * it.price }
        val lowStockItems = currentParts.filter { it.quantity <= it.minQuantity }
        val outOfStockItems = currentParts.filter { it.quantity == 0 }

        val systemTime = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date())

        val reportBuilder = StringBuilder()
        reportBuilder.append("=========================================\n")
        reportBuilder.append("        LAPORAN STOK OTOMATIS - STOCKPART\n")
        reportBuilder.append("=========================================\n")
        reportBuilder.append("Waktu Pembuatan : $systemTime\n")
        reportBuilder.append("Total Variasi Part   : $totalParts jenis\n")
        reportBuilder.append("Total Item Stok      : $totalStock unit\n")
        reportBuilder.append("Total Nilai Aset     : Rp %,.2f\n".format(totalValuation))
        reportBuilder.append("Item Stok Menipis    : ${lowStockItems.size} part (<= ambang batas)\n")
        reportBuilder.append("Item Stok Kosong     : ${outOfStockItems.size} part (habis)\n")
        reportBuilder.append("-----------------------------------------\n\n")

        if (lowStockItems.isNotEmpty()) {
            reportBuilder.append("⚠️ REKOMENDASI PEMESANAN KEMBALI (LOW STOCK):\n")
            lowStockItems.forEach { item ->
                reportBuilder.append("  • [${item.sku}] ${item.name} - Sisa: ${item.quantity} unit (Min: ${item.minQuantity}) | Lokasi: ${item.location}\n")
            }
            reportBuilder.append("-----------------------------------------\n\n")
        }

        reportBuilder.append("📋 RINCIAN SEBARAN INVENTARIS:\n")
        val grouped = currentParts.groupBy { it.category }
        grouped.forEach { (cat, list) ->
            val catQty = list.sumOf { it.quantity }
            val catTotalValue = list.sumOf { it.quantity * it.price }
            reportBuilder.append("Category: $cat (${list.size} part)\n")
            reportBuilder.append("  - Total Unit      : $catQty item\n")
            reportBuilder.append("  - Valuasi Kategori: Rp %,.2f\n".format(catTotalValue))
            list.forEach { item ->
                reportBuilder.append("    * ${item.name} | SKU: ${item.sku} | Qty: ${item.quantity} | Rp %,.2f\n".format(item.price))
            }
        }
        reportBuilder.append("\n=========================================\n")
        reportBuilder.append("Disusun otomatis oleh sistem manajemen StockPart.\n")
        
        _generatedReport.value = reportBuilder.toString()
    }
    
    fun clearReportCache() {
        _generatedReport.value = null
    }
}

class StockViewModelFactory(private val repository: StockPartRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(StockViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return StockViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
