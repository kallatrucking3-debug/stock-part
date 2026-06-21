package com.example.ui

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.StockPart
import com.example.data.StockTransaction
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StockPartAppScreen(
    viewModel: StockViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val coroutineScope = rememberCoroutineScope()

    // --- State collections ---
    val parts by viewModel.filteredParts.collectAsStateWithLifecycle()
    val allPartsList by viewModel.parts.collectAsStateWithLifecycle()
    val transactions by viewModel.transactions.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val showLowStockOnly by viewModel.showLowStockOnly.collectAsStateWithLifecycle()
    val activeReport by viewModel.generatedReport.collectAsStateWithLifecycle()

    // --- Navigation tab ---
    var selectedTab by remember { mutableStateOf(0) } // 0: Dashboard, 1: Inventory, 2: Report/History

    // --- Active Dialog Controllers ---
    var showAddDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf<StockPart?>(null) }
    var showDeleteConfirmDialog by remember { mutableStateOf<StockPart?>(null) }
    var showAdjustStockDialog by remember { mutableStateOf<StockPart?>(null) }
    var showSecurityResetDialog by remember { mutableStateOf(false) }
    var showBarcodeScanner by remember { mutableStateOf(false) }
    var showPdfSimulator by remember { mutableStateOf(false) }

    // Prefilled SKU if redirected from Barcode scanning
    var scannedSkuToPreFill by remember { mutableStateOf("") }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Handyman,
                            contentDescription = "StockPart Logo",
                            tint = Color.White
                        )
                        Column {
                            Text(
                                "STOCKPART",
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                color = Color.White,
                                letterSpacing = 2.sp
                            )
                            Text(
                                "Manajemen Inventaris Riil",
                                fontSize = 11.sp,
                                color = EmeraldTertiary,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                },
                actions = {
                    Box(
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color(0x33FFFFFF))
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF4ADE80))
                            )
                            Text(
                                "RIIL-TIME",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = EmeraldPrimary,
                    titleContentColor = Color.White
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 8.dp,
                windowInsets = WindowInsets.navigationBars
            ) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Assessment, contentDescription = "Dashboard") },
                    label = { Text("Dashboard", fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = EmeraldPrimary,
                        selectedTextColor = EmeraldPrimary,
                        indicatorColor = MintCardAccent
                    ),
                    modifier = Modifier.testTag("nav_tab_dashboard")
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.Inventory2, contentDescription = "Stok Part") },
                    label = { Text("Stok Part", fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = EmeraldPrimary,
                        selectedTextColor = EmeraldPrimary,
                        indicatorColor = MintCardAccent
                    ),
                    modifier = Modifier.testTag("nav_tab_inventory")
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.History, contentDescription = "Laporan & Log") },
                    label = { Text("Laporan", fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = EmeraldPrimary,
                        selectedTextColor = EmeraldPrimary,
                        indicatorColor = MintCardAccent
                    ),
                    modifier = Modifier.testTag("nav_tab_reports")
                )
            }
        },
        floatingActionButton = {
            if (selectedTab == 1) {
                FloatingActionButton(
                    onClick = { 
                        scannedSkuToPreFill = ""
                        showAddDialog = true 
                    },
                    containerColor = EmeraldPrimary,
                    contentColor = Color.White,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.testTag("add_part_fab")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Tambah Part Baru")
                }
            }
        }
    ) { innerPadding ->
        AnimatedContent(
            targetState = selectedTab,
            modifier = Modifier.padding(innerPadding),
            transitionSpec = {
                fadeIn(animationSpec = spring()) togetherWith fadeOut(animationSpec = spring())
            },
            label = "ScreenTransition"
        ) { tabIndex ->
            when (tabIndex) {
                0 -> DashboardTab(
                    parts = allPartsList,
                    transactions = transactions,
                    onNavigateToInventory = { selectedTab = 1 }
                )
                1 -> InventoryTab(
                    parts = parts,
                    searchQuery = searchQuery,
                    selectedCategory = selectedCategory,
                    showLowStockOnly = showLowStockOnly,
                    onSearchChange = viewModel::setSearchQuery,
                    onCategoryChange = viewModel::setSelectedCategory,
                    onLowStockToggle = viewModel::setShowLowStockOnly,
                    onAdjustStock = { showAdjustStockDialog = it },
                    onEditPart = { showEditDialog = it },
                    onDeletePart = { showDeleteConfirmDialog = it },
                    onOpenScanner = { showBarcodeScanner = true },
                    onOpenSecurityReset = { showSecurityResetDialog = true }
                )
                2 -> ReportsTab(
                    generatedReport = activeReport,
                    transactions = transactions,
                    onGenerateReport = { viewModel.generateInvoiceReport() },
                    onCopyReport = {
                        viewModel.generateInvoiceReport()
                        val report = viewModel.generatedReport.value ?: ""
                        clipboardManager.setText(AnnotatedString(report))
                        Toast.makeText(context, "Laporan disalin ke clipboard!", Toast.LENGTH_SHORT).show()
                    },
                    onOpenPdfSimulator = {
                        viewModel.generateInvoiceReport()
                        showPdfSimulator = true
                    },
                    onClearHistory = {
                        viewModel.clearLogHistory()
                        Toast.makeText(context, "Riwayat log dikosongkan!", Toast.LENGTH_SHORT).show()
                    }
                )
            }
        }

        // ----------------- DIALOG SYSTEM -----------------

        // Barcode Scanner Dialog
        if (showBarcodeScanner) {
            BarcodeScannerDialog(
                parts = allPartsList,
                onDismiss = { showBarcodeScanner = false },
                onBarcodeDetected = { scannedSku ->
                    showBarcodeScanner = false
                    val matchedPart = allPartsList.find { it.sku == scannedSku }
                    if (matchedPart != null) {
                        showAdjustStockDialog = matchedPart
                        Toast.makeText(context, "Part ditemukan: ${matchedPart.name}", Toast.LENGTH_SHORT).show()
                    } else {
                        scannedSkuToPreFill = scannedSku
                        showAddDialog = true
                        Toast.makeText(context, "Barcode baru. Silahkan daftarkan part!", Toast.LENGTH_LONG).show()
                    }
                }
            )
        }

        // Add Part Dialog
        if (showAddDialog) {
            AddPartDialog(
                preFilledSku = scannedSkuToPreFill,
                onDismiss = { showAddDialog = false },
                onAdd = { name, sku, category, quantity, minQty, location, price, notes ->
                    viewModel.createPart(name, sku, category, quantity, minQty, location, price, notes)
                    showAddDialog = false
                    Toast.makeText(context, "Part baru berhasil disimpan!", Toast.LENGTH_SHORT).show()
                }
            )
        }

        // Edit Part Dialog
        if (showEditDialog != null) {
            EditPartDialog(
                part = showEditDialog!!,
                onDismiss = { showEditDialog = null },
                onSave = { name, sku, category, quantity, minQty, location, price, notes, reason ->
                    viewModel.updatePart(showEditDialog!!.id, name, sku, category, quantity, minQty, location, price, notes, reason)
                    showEditDialog = null
                    Toast.makeText(context, "Informasi part berhasil diperbarui!", Toast.LENGTH_SHORT).show()
                }
            )
        }

        // Delete Confirmation Dialog
        if (showDeleteConfirmDialog != null) {
            val part = showDeleteConfirmDialog!!
            AlertDialog(
                onDismissRequest = { showDeleteConfirmDialog = null },
                title = { Text("Hapus Part?", fontWeight = FontWeight.Bold, color = AlertCrimson) },
                text = { Text("Apakah Anda yakin ingin menghapus ${part.name} [${part.sku}]? Tindakan ini akan dicatat dalam audit mutasi stok.", color = SlateTextDark) },
                confirmButton = {
                    Button(
                        colors = ButtonDefaults.buttonColors(containerColor = AlertRed),
                        onClick = {
                            viewModel.deletePart(part)
                            showDeleteConfirmDialog = null
                            Toast.makeText(context, "Part berhasil dihapus!", Toast.LENGTH_SHORT).show()
                        }
                    ) {
                        Text("Hapus Permanent")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteConfirmDialog = null }) {
                        Text("Batal")
                    }
                }
            )
        }

        // Quick Adjust Stock Dialog
        if (showAdjustStockDialog != null) {
            val part = showAdjustStockDialog!!
            AdjustStockDialog(
                part = part,
                onDismiss = { showAdjustStockDialog = null },
                onAdjust = { delta, reason ->
                    viewModel.adjustStock(part.id, delta, reason)
                    showAdjustStockDialog = null
                    Toast.makeText(context, "Stok berhasil disesuaikan!", Toast.LENGTH_SHORT).show()
                }
            )
        }

        // Security Reset High Risk Confirmation Dialog
        if (showSecurityResetDialog) {
            SecurityResetDialog(
                onDismiss = { showSecurityResetDialog = false },
                onConfirmReset = { code ->
                    viewModel.resetAllStocksToZero(code)
                    showSecurityResetDialog = false
                    Toast.makeText(context, "⚠️ SEMUA STOK DIRESET KE NOL!", Toast.LENGTH_LONG).show()
                }
            )
        }

        // Export PDF Simulator Dialog
        if (showPdfSimulator) {
            PdfExportSimulatorDialog(
                reportText = activeReport ?: "Laporan Kosong",
                onDismiss = { showPdfSimulator = false }
            )
        }
    }
}

// ==========================================
// 1. DASHBOARD TAB
// ==========================================
@Composable
fun DashboardTab(
    parts: List<StockPart>,
    transactions: List<StockTransaction>,
    onNavigateToInventory: () -> Unit
) {
    // Math indicators
    val totalCategoriesCount = parts.map { it.category }.distinct().size
    val totalPartsCount = parts.size
    val totalStockUnits = parts.sumOf { it.quantity }
    val totalValuation = parts.sumOf { it.quantity * it.price }
    val lowStockCount = parts.count { it.quantity <= it.minQuantity }
    val outOfStockCount = parts.count { it.quantity == 0 }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- 1. Custom Hero Art Box ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MintCardAccent),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                ) {
                    // Load custom generated illustration as dashboard icon
                    Image(
                        painter = painterResource(id = R.drawable.stock_hero_banner_1782035130324),
                        contentDescription = "Stock management flat banner vector graphic",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    // Gradient overlay to highlight
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, Color(0x7F042F2E)),
                                    startY = 100f
                                )
                            )
                    )
                }
                
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Selamat Datang di Portal StockPart",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = DeepGreenText
                    )
                    Text(
                        "Kelola inventaris suku cadang kendaraan Anda secara aman, instan, dan modular.",
                        fontSize = 12.sp,
                        color = SlateTextMuted,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }

        // --- 2. STAT CARDS ---
        Text(
            "METRIK INVENTARIS",
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            letterSpacing = 1.sp,
            color = SlateTextMuted
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Stats 1: Total Stocked Parts
            Card(
                modifier = Modifier
                    .weight(1f)
                    .height(96.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, LightBorder)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Var. Part", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = SlateTextMuted)
                        Icon(Icons.Default.Widgets, "part icon", tint = EmeraldPrimary, modifier = Modifier.size(16.dp))
                    }
                    Text(
                        "$totalPartsCount jenis",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DeepGreenText,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    Text("$totalCategoriesCount Kategori", fontSize = 10.sp, color = SlateTextMuted)
                }
            }

            // Stats 2: Total Units
            Card(
                modifier = Modifier
                    .weight(1f)
                    .height(96.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, LightBorder)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Volume Stok", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = SlateTextMuted)
                        Icon(Icons.Default.Inventory2, "stock volume", tint = EmeraldPrimary, modifier = Modifier.size(16.dp))
                    }
                    Text(
                        "$totalStockUnits unit",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DeepGreenText,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    Text("Total keseluruhan", fontSize = 10.sp, color = SlateTextMuted)
                }
            }
        }

        // Stats Card 3: Valuasi Rupiah inside a full-width eye-catching panel
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, LightBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("VALUASI NILAI ASENT INVENTARIS (TOTAL)", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SlateTextMuted)
                    Text(
                        "Rp %,.2f".format(totalValuation),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black,
                        color = EmeraldPrimary,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(MintCardAccent),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.TrendingUp, "trend up", tint = EmeraldPrimary, modifier = Modifier.size(24.dp))
                }
            }
        }

        // --- 3. WARNING ALERTS ---
        if (lowStockCount > 0 || outOfStockCount > 0) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF2F2)), // alert red shade
                border = BorderStroke(1.dp, Color(0xFFFEE2E2))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = "Warning alert critical",
                        tint = AlertRed,
                        modifier = Modifier.size(28.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "PERHATIAN KHUSUS STOK",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF991B1B)
                        )
                        Text(
                            "Terdapat $lowStockCount part menipis dan $outOfStockCount part kosong. Sedia restok sebelum terhambat!",
                            fontSize = 11.sp,
                            color = Color(0xFF7F1D1D)
                        )
                    }
                    TextButton(
                        colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFF7F1D1D)),
                        onClick = onNavigateToInventory
                    ) {
                        Text("Lihat", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                }
            }
        }

        // --- 4. GAUGES / ANALYTICAL SHARE ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, LightBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    "DISTRIBUSI KATEGORI SUKU CADANG",
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    letterSpacing = 0.5.sp,
                    color = SlateTextMuted
                )
                
                Spacer(modifier = Modifier.height(12.dp))

                if (parts.isEmpty()) {
                    Text(
                        "Daftar part masih kosong. Kategori akan muncul otomatis.",
                        fontSize = 12.sp,
                        color = SlateTextMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)
                    )
                } else {
                    val grouped = parts.groupBy { it.category }
                    grouped.forEach { (category, list) ->
                        val catQty = list.sumOf { it.quantity }
                        val activePercent = if (totalStockUnits > 0) catQty.toFloat() / totalStockUnits else 0f
                        
                        Column(modifier = Modifier.padding(vertical = 6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(category, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SlateTextDark)
                                Text("$catQty unit (${(activePercent * 100).toInt()}%)", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = EmeraldPrimary)
                            }
                            
                            Spacer(modifier = Modifier.height(4.dp))
                            
                            // Visual horizontal sleek progress bar
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFF1F5F9))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(activePercent.coerceAtLeast(0.01f))
                                        .clip(CircleShape)
                                        .background(
                                            Brush.horizontalGradient(
                                                colors = listOf(EmeraldSecondary, EmeraldPrimary)
                                            )
                                        )
                                )
                            }
                        }
                    }
                }
            }
        }

        // --- 5. RECENT ACTIVITY PREVIEW ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, LightBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "PELACAKAN MUTASI RIIL-TIME (TERAKHIR)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = SlateTextMuted
                    )
                    Icon(Icons.Default.History, "history", tint = SlateTextMuted, modifier = Modifier.size(14.dp))
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (transactions.isEmpty()) {
                    Text(
                        "Belum ada riwayat aktivitas mutasi persediaan.",
                        fontSize = 12.sp,
                        color = SlateTextMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)
                    )
                } else {
                    transactions.take(3).forEach { transaction ->
                        RecentTransactionRow(transaction)
                    }
                }
            }
        }
    }
}

@Composable
fun RecentTransactionRow(tx: StockTransaction) {
    val context = LocalContext.current
    val timeFormatted = remember(tx.timestamp) {
        SimpleDateFormat("HH:mm • dd MMM", Locale.getDefault()).format(Date(tx.timestamp))
    }

    val (icon, color) = when (tx.type) {
        "CREATE" -> Icons.Default.FiberNew to AlertBlue
        "ADD_STOCK" -> Icons.Default.ArrowCircleUp to AlertGreen
        "REDUCE_STOCK" -> Icons.Default.ArrowCircleDown to AlertRed
        "EDIT" -> Icons.Default.EditCalendar to AlertOrange
        "DELETE" -> Icons.Default.DeleteForever to AlertRed
        else -> Icons.Default.GppMaybe to AlertCrimson // RESET LOCK
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = tx.type, tint = color, modifier = Modifier.size(18.dp))
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                tx.partName,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = SlateTextDark,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                tx.notes.ifEmpty { "Informasi mutasi persediaan" },
                fontSize = 10.sp,
                color = SlateTextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Text(
            timeFormatted,
            fontSize = 9.sp,
            fontWeight = FontWeight.Medium,
            color = SlateTextMuted,
            textAlign = TextAlign.End
        )
    }
}


// ==========================================
// 2. INVENTORY MANAGEMENT TAB
// ==========================================
@Composable
fun InventoryTab(
    parts: List<StockPart>,
    searchQuery: String,
    selectedCategory: String,
    showLowStockOnly: Boolean,
    onSearchChange: (String) -> Unit,
    onCategoryChange: (String) -> Unit,
    onLowStockToggle: (Boolean) -> Unit,
    onAdjustStock: (StockPart) -> Unit,
    onEditPart: (StockPart) -> Unit,
    onDeletePart: (StockPart) -> Unit,
    onOpenScanner: () -> Unit,
    onOpenSecurityReset: () -> Unit
) {
    val categories = listOf("Semua", "Mesin", "Pengereman", "Kelistrikan", "Suspensi")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightBackground)
    ) {
        // --- Search and Fast Tools Core Banner ---
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(top = 16.dp, start = 16.dp, end = 16.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Search Text Field
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("search_parts_input"),
                    placeholder = { Text("Cari Nama, Barcode SKU, Lokasi...", fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, "search", tint = SlateTextMuted) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(Icons.Default.Clear, "clear", tint = SlateTextMuted)
                            }
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = EmeraldPrimary,
                        unfocusedBorderColor = LightBorder,
                        focusedContainerColor = LightBackground,
                        unfocusedContainerColor = LightBackground
                    ),
                    shape = RoundedCornerShape(24.dp),
                    singleLine = true
                )

                // Barcode scanner trigger
                Button(
                    onClick = onOpenScanner,
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.height(48.dp).testTag("scanner_trigger_button")
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.QrCodeScanner, "scan barcode", tint = Color.White, modifier = Modifier.size(18.dp))
                        Text("SCAN", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }

            // Category Horizontal Selection Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                categories.forEach { cat ->
                    val isSelected = cat == selectedCategory
                    FilterChip(
                        selected = isSelected,
                        onClick = { onCategoryChange(cat) },
                        label = { Text(cat, fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldPrimary,
                            selectedLabelColor = Color.White,
                            containerColor = LightBackground,
                            labelColor = SlateTextMuted
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true, selected = isSelected,
                            borderColor = LightBorder, selectedBorderColor = EmeraldPrimary
                        )
                    )
                }
            }

            // Filtering options check tags
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Checkbox(
                        checked = showLowStockOnly,
                        onCheckedChange = { onLowStockToggle(it ?: false) },
                        colors = CheckboxDefaults.colors(checkedColor = EmeraldPrimary)
                    )
                    Text("⚠️ Hanya Stok Menipis", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SlateTextDark)
                }

                // Super secure master RESET button
                TextButton(
                    colors = ButtonDefaults.textButtonColors(contentColor = AlertCrimson),
                    onClick = onOpenSecurityReset,
                    modifier = Modifier.testTag("reset_all_parts_btn")
                ) {
                    Icon(Icons.Default.Lock, "lock", modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("RESET SEMUA", fontWeight = FontWeight.Black, fontSize = 11.sp)
                }
            }
        }

        // --- Active Stock List ---
        if (parts.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Default.Inbox, "empty inventory", tint = SlateTextMuted.copy(alpha = 0.5f), modifier = Modifier.size(64.dp))
                    Text(
                        "Item Part Tidak Ditemukan",
                        fontWeight = FontWeight.Bold,
                        color = SlateTextDark,
                        fontSize = 15.sp
                    )
                    Text(
                        "Coba sesuaikan pencarian Anda atau tap tombol '+' untuk mendaftarkan part baru.",
                        textAlign = TextAlign.Center,
                        color = SlateTextMuted,
                        fontSize = 12.sp
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(parts, key = { it.id }) { part ->
                    PartItemCard(
                        part = part,
                        onPlusClick = { onAdjustStock(part) },
                        onEditClick = { onEditPart(part) },
                        onDeleteClick = { onDeletePart(part) }
                    )
                }
            }
        }
    }
}

@Composable
fun PartItemCard(
    part: StockPart,
    onPlusClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val isRunningLow = part.quantity <= part.minQuantity
    val isOutOfStock = part.quantity == 0

    val backgroundGradient = remember(isRunningLow, isOutOfStock) {
        when {
            isOutOfStock -> Brush.linearGradient(listOf(Color(0xFFFEF2F2), Color.White))
            isRunningLow -> Brush.linearGradient(listOf(Color(0xFFFFFBEB), Color.White))
            else -> Brush.linearGradient(listOf(Color.White, Color.White))
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("part_card_${part.sku}"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .background(backgroundGradient)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Row 1: Name, Category Tag and Edit/Delete menu
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(EmeraldPrimary.copy(alpha = 0.1f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                part.category,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldPrimary
                            )
                        }
                        
                        if (isRunningLow) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(if (isOutOfStock) AlertRed.copy(alpha = 0.15f) else AlertOrange.copy(alpha = 0.15f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    if (isOutOfStock) "KOSONG" else "MENIPIS",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Black,
                                    color = if (isOutOfStock) AlertRed else AlertOrange
                                )
                            }
                        }
                    }
                    
                    Text(
                        part.name,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        color = SlateTextDark,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                // Mini Action buttons
                Row(
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onEditClick,
                        modifier = Modifier.size(28.dp).testTag("edit_part_${part.sku}")
                    ) {
                        Icon(Icons.Default.Edit, "edit", tint = SlateTextMuted, modifier = Modifier.size(16.dp))
                    }
                    IconButton(
                        onClick = onDeleteClick,
                        modifier = Modifier.size(28.dp).testTag("delete_part_${part.sku}")
                    ) {
                        Icon(Icons.Default.Delete, "delete", tint = AlertRed.copy(alpha = 0.8f), modifier = Modifier.size(16.dp))
                    }
                }
            }

            // Row 2: SKU barcode and Location details
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // SKU/Barcode representation
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Default.QrCode, "sku", tint = SlateTextMuted, modifier = Modifier.size(14.dp))
                    Text(part.sku, fontSize = 11.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.SemiBold, color = SlateTextMuted)
                }

                // Location storage
                if (part.location.isNotEmpty()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Default.LocationOn, "location", tint = SlateTextMuted, modifier = Modifier.size(14.dp))
                        Text(part.location, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SlateTextMuted)
                    }
                }
            }

            Divider(color = LightBorder, thickness = 0.5.dp)

            // Row 3: Price & Dynamic quantity adjuster
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("HARGA PART", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = SlateTextMuted)
                    Text("Rp %,.2f".format(part.price), fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = SlateTextDark)
                }

                // Stock Display Widget that is also clickable to quick adjust!
                Button(
                    onClick = onPlusClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isRunningLow) AlertOrange.copy(alpha = 0.1f) else MintCardAccent
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.height(34.dp).testTag("adjust_qty_${part.sku}")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.SwapVert,
                            contentDescription = "adjust stock level",
                            tint = if (isRunningLow) AlertOrange else EmeraldPrimary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            "Stok: ${part.quantity} unit",
                            fontSize = 12.sp,
                            color = if (isRunningLow) AlertOrange else EmeraldPrimary,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }
}


// ==========================================
// 3. AUTOMATION REPORTS & TRANSACTION DETAILS
// ==========================================
@Composable
fun ReportsTab(
    generatedReport: String?,
    transactions: List<StockTransaction>,
    onGenerateReport: () -> Unit,
    onCopyReport: () -> Unit,
    onOpenPdfSimulator: () -> Unit,
    onClearHistory: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- 1. Top action card ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MintCardAccent)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    "LAPORAN STOK OTOMATIS",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = EmeraldPrimary,
                    letterSpacing = 1.sp
                )
                Text(
                    "Sistem menghasilkan laporan audit komprehensif, total aset valuasi uang, anomali stok kosong, serta rincian log per kategori secara real-time.",
                    fontSize = 11.sp,
                    color = SlateTextMuted,
                    modifier = Modifier.padding(top = 4.dp)
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        shape = RoundedCornerShape(8.dp),
                        onClick = onGenerateReport
                    ) {
                        Icon(Icons.Default.Assessment, "generate", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Mulai Analitis", fontSize = 11.sp)
                    }

                    Button(
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = DeepGreenText),
                        shape = RoundedCornerShape(8.dp),
                        onClick = onOpenPdfSimulator
                    ) {
                        Icon(Icons.Default.PictureAsPdf, "pdf", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Ekspor PDF/CSV", fontSize = 11.sp)
                    }
                }
            }
        }

        // --- 2. Live Report Preview Panel ---
        if (generatedReport != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, LightBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("PREVIEW LAPORAN OTOMATIS", fontSize = 11.sp, fontWeight = FontWeight.Black, color = SlateTextDark)
                        
                        IconButton(onClick = onCopyReport) {
                            Icon(Icons.Default.ContentCopy, "copy report to clipboard", tint = EmeraldPrimary, modifier = Modifier.size(18.dp))
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 240.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFF8FAFC))
                            .horizontalScroll(rememberScrollState())
                            .verticalScroll(rememberScrollState())
                            .padding(12.dp)
                    ) {
                        Text(
                            text = generatedReport,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = Color(0xFF0F172A),
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        }

        // --- 3. Live audit log mutations ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, LightBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "PELACAKAN HISTORI LENGKAP",
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = SlateTextMuted
                    )
                    
                    if (transactions.isNotEmpty()) {
                        TextButton(
                            colors = ButtonDefaults.textButtonColors(contentColor = AlertRed),
                            onClick = onClearHistory
                        ) {
                            Text("Kosongkan Riwayat", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (transactions.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.HistoryEdu, "log empty", tint = SlateTextMuted.copy(alpha = 0.4f), modifier = Modifier.size(48.dp))
                            Text("Log Masih Kosong", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = SlateTextDark, modifier = Modifier.padding(top = 8.dp))
                        }
                    }
                } else {
                    transactions.forEach { tx ->
                        RecentTransactionRow(tx = tx)
                        Divider(color = Color(0xFFF1F5F9))
                    }
                }
            }
        }
    }
}


// ==========================================
// 4. MODAL DIALOGS CORE IMPLEMENTATIONS
// ==========================================

// A. Barcode Scanner View Simulator Dialog
@Composable
fun BarcodeScannerDialog(
    parts: List<StockPart>,
    onDismiss: () -> Unit,
    onBarcodeDetected: (String) -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    var manualSkuInput by remember { mutableStateOf("") }

    // Floating Scanner green laser beam pulsing offset animation
    val infiniteTransition = rememberInfiniteTransition(label = "Laser")
    val laserYOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "LaserPosition"
    )

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    "KAMERA SCAN BARCODE",
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp,
                    color = EmeraldPrimary
                )

                // High quality Canvas Animated Viewfinder simulating laser reader!
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.Black)
                        .drawBehind {
                            // Viewfinder grid elements
                            val step = size.height * laserYOffset
                            drawLine(
                                color = Color(0x3310B981),
                                start = Offset(0f, step),
                                end = Offset(size.width, step),
                                strokeWidth = 4f
                            )
                            // Glowing line
                            drawLine(
                                color = Color(0xFF10B981),
                                start = Offset(0f, step),
                                end = Offset(size.width, step),
                                strokeWidth = 8f
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.QrCodeScanner,
                            contentDescription = "scanning beam icon",
                            tint = Color.White.copy(alpha = 0.5f),
                            modifier = Modifier.size(54.dp)
                        )
                        Text(
                            "MENYELARASKAN SCANNER...",
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.7f),
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }

                Text(
                    "Simulasi Kamera Suku Cadang.\nPilih tag demo untuk mensimulasikan hasil deteksi:",
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center,
                    color = SlateTextMuted
                )

                // Simulated Tag Quick Scan Chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val demoTags = listOf(
                        "8801234567" to "K20 Oil",
                        "7723456789" to "Brake Pad",
                        "3367890123" to "Headlight",
                        "999888123" to "Baru (Unregistered)"
                    )
                    
                    demoTags.forEach { (skuCode, labelName) ->
                        Button(
                            colors = ButtonDefaults.buttonColors(containerColor = MintCardAccent),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            onClick = { onBarcodeDetected(skuCode) }
                        ) {
                            Text("$labelName ($skuCode)", fontSize = 10.sp, color = EmeraldPrimary, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Or enter manual barcode string
                OutlinedTextField(
                    value = manualSkuInput,
                    onValueChange = { manualSkuInput = it },
                    placeholder = { Text("Ketik SKU Barcode Manual...", fontSize = 12.sp) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = EmeraldPrimary,
                        unfocusedBorderColor = LightBorder
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("manual_sku_scanner_input"),
                    singleLine = true
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextButton(
                        modifier = Modifier.weight(1f),
                        onClick = onDismiss
                    ) {
                        Text("Tutup", color = SlateTextMuted)
                    }

                    Button(
                        modifier = Modifier.weight(1.5f),
                        enabled = manualSkuInput.isNotEmpty(),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        onClick = { onBarcodeDetected(manualSkuInput) }
                    ) {
                        Text("Deteksi")
                    }
                }
            }
        }
    }
}

// B. Add New Stock Part Dialog Helper
@Composable
fun AddPartDialog(
    preFilledSku: String,
    onDismiss: () -> Unit,
    onAdd: (String, String, String, Int, Int, String, Double, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var sku by remember { mutableStateOf(preFilledSku) }
    var category by remember { mutableStateOf("Mesin") }
    var quantityText by remember { mutableStateOf("0") }
    var minQtyText by remember { mutableStateOf("5") }
    var location by remember { mutableStateOf("") }
    var priceText by remember { mutableStateOf("50000") }
    var notes by remember { mutableStateOf("") }

    val categories = listOf("Mesin", "Pengereman", "Kelistrikan", "Suspensi")

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    "REGISTRASI PART REPOS",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = EmeraldPrimary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama Suku Cadang") },
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmeraldPrimary),
                    modifier = Modifier.fillMaxWidth().testTag("add_part_name_input"),
                    singleLine = true
                )

                OutlinedTextField(
                    value = sku,
                    onValueChange = { sku = it },
                    label = { Text("Barcode SKU") },
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmeraldPrimary),
                    modifier = Modifier.fillMaxWidth().testTag("add_part_sku_input"),
                    singleLine = true
                )

                // Category Selection list Row
                Text("Kategori:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SlateTextMuted)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    categories.forEach { cat ->
                        val isSel = cat == category
                        Button(
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isSel) EmeraldPrimary else LightBackground
                            ),
                            shape = RoundedCornerShape(6.dp),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                            onClick = { category = cat },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(cat, fontSize = 10.sp, color = if (isSel) Color.White else SlateTextMuted, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = quantityText,
                        onValueChange = { quantityText = it },
                        label = { Text("Stok Awal") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmeraldPrimary),
                        modifier = Modifier.weight(1f).testTag("add_part_qty_input")
                    )

                    OutlinedTextField(
                        value = minQtyText,
                        onValueChange = { minQtyText = it },
                        label = { Text("Ambang Batas") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmeraldPrimary),
                        modifier = Modifier.weight(1f).testTag("add_part_minqty_input")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = location,
                        onValueChange = { location = it },
                        label = { Text("Lokasi (Rak/Laci)") },
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmeraldPrimary),
                        modifier = Modifier.weight(1f).testTag("add_part_loc_input"),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { priceText = it },
                        label = { Text("Harga Satuan") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmeraldPrimary),
                        modifier = Modifier.weight(1.2f).testTag("add_part_price_input")
                    )
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Catatan Deskripsi (Opsional)") },
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmeraldPrimary),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextButton(
                        modifier = Modifier.weight(1f),
                        onClick = onDismiss
                    ) {
                        Text("Batal", color = SlateTextMuted)
                    }

                    Button(
                        modifier = Modifier.weight(1.5f),
                        enabled = name.isNotEmpty() && sku.isNotEmpty(),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        onClick = {
                            val qty = quantityText.toIntOrNull() ?: 0
                            val minQty = minQtyText.toIntOrNull() ?: 5
                            val price = priceText.toDoubleOrNull() ?: 0.0
                            onAdd(name, sku, category, qty, minQty, location, price, notes)
                        }
                    ) {
                        Text("Simpan Registrasi")
                    }
                }
            }
        }
    }
}

// C. Detailed edit Part dialog
@Composable
fun EditPartDialog(
    part: StockPart,
    onDismiss: () -> Unit,
    onSave: (String, String, String, Int, Int, String, Double, String, String) -> Unit
) {
    var name by remember { mutableStateOf(part.name) }
    var sku by remember { mutableStateOf(part.sku) }
    var category by remember { mutableStateOf(part.category) }
    var quantityText by remember { mutableStateOf(part.quantity.toString()) }
    var minQtyText by remember { mutableStateOf(part.minQuantity.toString()) }
    var location by remember { mutableStateOf(part.location) }
    var priceText by remember { mutableStateOf(part.price.toString()) }
    var notes by remember { mutableStateOf(part.notes) }
    var auditReason by remember { mutableStateOf("") }

    val categories = listOf("Mesin", "Pengereman", "Kelistrikan", "Suspensi")

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    "UBAH METADATA PART",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = EmeraldPrimary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama Suku Cadang") },
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmeraldPrimary),
                    modifier = Modifier.fillMaxWidth().testTag("edit_part_name_input"),
                    singleLine = true
                )

                OutlinedTextField(
                    value = sku,
                    onValueChange = { sku = it },
                    label = { Text("Barcode SKU") },
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmeraldPrimary),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                // Category selection Row
                Text("Kategori:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SlateTextMuted)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    categories.forEach { cat ->
                        val isSel = cat == category
                        Button(
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isSel) EmeraldPrimary else LightBackground
                            ),
                            shape = RoundedCornerShape(6.dp),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                            onClick = { category = cat },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(cat, fontSize = 10.sp, color = if (isSel) Color.White else SlateTextMuted, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = quantityText,
                        onValueChange = { quantityText = it },
                        label = { Text("Volume Stok") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmeraldPrimary),
                        modifier = Modifier.weight(1f).testTag("edit_part_qty_input")
                    )

                    OutlinedTextField(
                        value = minQtyText,
                        onValueChange = { minQtyText = it },
                        label = { Text("Ambang Batas") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmeraldPrimary),
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = location,
                        onValueChange = { location = it },
                        label = { Text("Lokasi Simpan") },
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmeraldPrimary),
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { priceText = it },
                        label = { Text("Harga Satuan") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmeraldPrimary),
                        modifier = Modifier.weight(1.2f)
                    )
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Deskripsi Catatan") },
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmeraldPrimary),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = auditReason,
                    onValueChange = { auditReason = it },
                    label = { Text("Alasan Penyesuaian (MANDATORY)") },
                    placeholder = { Text("Contoh: Koreksi stok fisik gading", fontSize = 11.sp) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AlertOrange,
                        unfocusedBorderColor = AlertOrange.copy(alpha = 0.5f)
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("edit_part_reason_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextButton(
                        modifier = Modifier.weight(1f),
                        onClick = onDismiss
                    ) {
                        Text("Batal", color = SlateTextMuted)
                    }

                    Button(
                        modifier = Modifier.weight(1.5f),
                        enabled = name.isNotEmpty() && auditReason.isNotEmpty(),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        onClick = {
                            val qty = quantityText.toIntOrNull() ?: part.quantity
                            val minQty = minQtyText.toIntOrNull() ?: part.minQuantity
                            val price = priceText.toDoubleOrNull() ?: part.price
                            onSave(name, sku, category, qty, minQty, location, price, notes, auditReason)
                        }
                    ) {
                        Text("Simpan Perubahan")
                    }
                }
            }
        }
    }
}

// D. Fast quantity increments/decrements dialog (Stok)
@Composable
fun AdjustStockDialog(
    part: StockPart,
    onDismiss: () -> Unit,
    onAdjust: (Int, String) -> Unit
) {
    var adjustQtyString by remember { mutableStateOf("1") }
    var notesReason by remember { mutableStateOf("Penyesuaian stok reguler") }
    
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    "MUTASI HARIAN STOK",
                    fontWeight = FontWeight.Black,
                    fontSize = 15.sp,
                    color = EmeraldPrimary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    "Mengatur volume unit ${part.name}.\nStok saat ini: ${part.quantity} unit.",
                    fontSize = 12.sp,
                    color = SlateTextDark,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = adjustQtyString,
                    onValueChange = { adjustQtyString = it },
                    label = { Text("Jumlah Perubahan Unit") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmeraldPrimary),
                    modifier = Modifier.fillMaxWidth().testTag("adjust_qty_diff_input")
                )

                OutlinedTextField(
                    value = notesReason,
                    onValueChange = { notesReason = it },
                    label = { Text("Keterangan Log Penambahan/Pengurangan") },
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmeraldPrimary),
                    modifier = Modifier.fillMaxWidth().testTag("adjust_qty_reason_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Reduce Button
                    Button(
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = AlertRed),
                        shape = RoundedCornerShape(8.dp),
                        onClick = {
                            val diff = adjustQtyString.toIntOrNull() ?: 1
                            onAdjust(-diff, "PENGURANGAN: $notesReason")
                        }
                    ) {
                        Text("KURANG (-)")
                    }

                    // Add Button
                    Button(
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = AlertGreen),
                        shape = RoundedCornerShape(8.dp),
                        onClick = {
                            val diff = adjustQtyString.toIntOrNull() ?: 1
                            onAdjust(diff, "PENAMBAHAN: $notesReason")
                        }
                    ) {
                        Text("TAMBAH (+)")
                    }
                }

                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Batal", color = SlateTextMuted)
                }
            }
        }
    }
}

// E. Super High Risk Security Confirmation Reset Dialog
@Composable
fun SecurityResetDialog(
    onDismiss: () -> Unit,
    onConfirmReset: (String) -> Unit
) {
    var secureCodeTyped by remember { mutableStateOf("") }
    val requiredCode = "RESET_ALL"

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(2.dp, AlertRed),
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.GppMaybe,
                    contentDescription = "critical warning",
                    tint = AlertRed,
                    modifier = Modifier.size(48.dp)
                )

                Text(
                    "KONFIRMASI KEAMANAN TINGGI",
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp,
                    color = AlertRed,
                    textAlign = TextAlign.Center
                )

                Text(
                    "Tindakan ini akan mengosongkan volumetrik unit semua stock part di sistem ke angka 0.\n\nTindakan ini bersifat final, tidak dapat dibatalkan, dan riwayat otorisasi reset akan dicatat dalam instrumen mutasi stok.\n\nKetik kode di bawah untuk melepaskan penguncian keamanan:",
                    fontSize = 11.sp,
                    color = SlateTextDark,
                    textAlign = TextAlign.Justify
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFFFEF2F2))
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        requiredCode,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 18.sp,
                        color = AlertCrimson,
                        letterSpacing = 4.sp
                    )
                }

                OutlinedTextField(
                    value = secureCodeTyped,
                    onValueChange = { secureCodeTyped = it },
                    placeholder = { Text("Ketik kode $requiredCode di sini...", fontSize = 12.sp) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AlertRed,
                        unfocusedBorderColor = LightBorder
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("security_reset_code_input"),
                    singleLine = true
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextButton(
                        modifier = Modifier.weight(1f),
                        onClick = onDismiss
                    ) {
                        Text("Batal")
                    }

                    Button(
                        modifier = Modifier.weight(1.5f),
                        enabled = secureCodeTyped == requiredCode,
                        colors = ButtonDefaults.buttonColors(containerColor = AlertRed),
                        onClick = { onConfirmReset(secureCodeTyped) }
                    ) {
                        Text("RESET SEMUA KE 0", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// F. Visual PDF Simulated Export Dialog
@Composable
fun PdfExportSimulatorDialog(
    reportText: String,
    onDismiss: () -> Unit
) {
    var isSimulatingDownload by remember { mutableStateOf(true) }
    var downloadProgress by remember { mutableStateOf(0f) }

    LaunchedEffect(Unit) {
        // Mock progress animation over 2 seconds
        while (downloadProgress < 1f) {
            delay(150)
            downloadProgress += 0.082f
        }
        downloadProgress = 1f
        delay(300)
        isSimulatingDownload = false
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (isSimulatingDownload) {
                    Text(
                        "MEMBANGUN DOKUMEN PDF/CSV...",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = EmeraldPrimary
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Simulated download circle progress loader
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(80.dp)
                    ) {
                        CircularProgressIndicator(
                            progress = { downloadProgress },
                            modifier = Modifier.fillMaxSize(),
                            color = EmeraldPrimary,
                            strokeWidth = 6.dp,
                            strokeCap = StrokeCap.Round,
                        )
                        Text(
                            text = "${(downloadProgress * 100).toInt()}%",
                            fontWeight = FontWeight.Black,
                            color = EmeraldPrimary,
                            fontSize = 14.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        "Sedang mengenkode struktur tabel, menghitung sebaran persediaan instan, dan melampirkan log penyesuaian harian...",
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center,
                        color = SlateTextMuted
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "download complete icon representation",
                        tint = Color(0xFF10B981),
                        modifier = Modifier.size(54.dp)
                    )

                    Text(
                        "EKSPOR INTEGRASI BERHASIL",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        color = Color(0xFF047857)
                    )

                    Text(
                        "Sistem berhasil membuat dokumen berikut:\n\n📄 Laporan_Stok_Suku_Cadang_${SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(Date())}.pdf\n\n📄 Mutasi_Stok_Tahunan.csv",
                        fontSize = 12.sp,
                        color = SlateTextDark,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        "Berkas tersimpan aman di direktori Download perangkat seluler Anda.",
                        fontSize = 10.sp,
                        color = SlateTextMuted,
                        textAlign = TextAlign.Center
                    )

                    Button(
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        onClick = onDismiss
                    ) {
                        Text("Selesai")
                    }
                }
            }
        }
    }
}
