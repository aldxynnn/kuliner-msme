package com.kuliner.msme.admin.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kuliner.msme.admin.data.api.RetrofitClient
import com.kuliner.msme.admin.data.model.*
import com.kuliner.msme.admin.ui.components.*
import com.kuliner.msme.admin.ui.theme.*
import kotlinx.coroutines.launch

data class CartItem(
    val product: Product,
    var quantity: Int,
    var notes: String
)

private val CASHIER_QUICK_NOTES = listOf(
    "Sambal dipisah",
    "Tanpa sambal",
    "Bagian paha",
    "Bagian dada",
    "Kremes banyak",
    "Es sedikit",
    "Tanpa es"
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CashierOrderScreen(
    onOrderCreated: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var categories by remember { mutableStateOf<List<Category>>(emptyList()) }
    var products by remember { mutableStateOf<List<Product>>(emptyList()) }
    var tables by remember { mutableStateOf<List<Table>>(emptyList()) }

    var selectedCategoryId by remember { mutableStateOf<String?>(null) }
    var orderType by remember { mutableStateOf("DINE_IN") } // "DINE_IN" or "TAKE_AWAY"
    var selectedTable by remember { mutableStateOf<Table?>(null) }
    var customerName by remember { mutableStateOf("") }
    var paymentMethod by remember { mutableStateOf("CASH") } // "CASH" or "QRIS"
    var markPaidImmediately by remember { mutableStateOf(true) } // Utilizes backend paymentStatus="PAID"
    var cashReceivedText by remember { mutableStateOf("") }
    var searchQuery by remember { mutableStateOf("") }

    val cartItems = remember { mutableStateListOf<CartItem>() }
    var isCartSheetVisible by remember { mutableStateOf(false) }
    var isTablePickerVisible by remember { mutableStateOf(false) }
    var editingNoteItem by remember { mutableStateOf<CartItem?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var isSubmitting by remember { mutableStateOf(false) }

    fun loadData() {
        isLoading = true
        scope.launch {
            try {
                val api = RetrofitClient.getApiService(context)
                val catRes = api.getCategories()
                val prodRes = api.getProducts()
                val tableRes = api.getTables()

                if (catRes.isSuccessful && catRes.body() != null) categories = catRes.body()!!
                if (prodRes.isSuccessful && prodRes.body() != null) products = prodRes.body()!!
                if (tableRes.isSuccessful && tableRes.body() != null) tables = tableRes.body()!!
            } catch (_: Exception) {
            } finally {
                isLoading = false
            }
        }
    }

    LaunchedEffect(Unit) { loadData() }

    val filteredProducts = products.filter { product ->
        val matchesCategory = selectedCategoryId == null || product.categoryId == selectedCategoryId
        val matchesSearch = searchQuery.isBlank() || product.name.contains(searchQuery, ignoreCase = true)
        matchesCategory && matchesSearch
    }

    val totalCartCount = cartItems.sumOf { it.quantity }
    val totalCartPrice = cartItems.sumOf { it.product.price * it.quantity }

    LaunchedEffect(totalCartPrice) {
        if (totalCartPrice > 0) {
            val currentVal = cashReceivedText.filter { it.isDigit() }.toIntOrNull() ?: 0
            if (currentVal < totalCartPrice) {
                cashReceivedText = totalCartPrice.toString()
            }
        } else {
            cashReceivedText = ""
        }
    }

    fun handleAddToCart(product: Product) {
        val index = cartItems.indexOfFirst { it.product.id == product.id }
        if (index > -1) {
            val existing = cartItems[index]
            cartItems[index] = existing.copy(quantity = existing.quantity + 1)
        } else {
            cartItems.add(CartItem(product, 1, ""))
        }
    }

    fun handleUpdateQty(productId: String, delta: Int) {
        val index = cartItems.indexOfFirst { it.product.id == productId }
        if (index > -1) {
            val item = cartItems[index]
            val newQty = item.quantity + delta
            if (newQty <= 0) {
                cartItems.removeAt(index)
            } else {
                cartItems[index] = item.copy(quantity = newQty)
            }
        }
    }

    fun handleUpdateNote(productId: String, note: String) {
        val index = cartItems.indexOfFirst { it.product.id == productId }
        if (index > -1) {
            cartItems[index] = cartItems[index].copy(notes = note.trim())
        }
    }

    fun handleRemoveItem(productId: String) {
        cartItems.removeAll { it.product.id == productId }
    }

    fun handleCreateOrder() {
        if (cartItems.isEmpty()) {
            Toast.makeText(context, "Nota kasir masih kosong", Toast.LENGTH_SHORT).show()
            return
        }
        if (orderType == "DINE_IN" && selectedTable == null) {
            Toast.makeText(context, "Pilih nomor meja dulu untuk makan di sini", Toast.LENGTH_SHORT).show()
            isTablePickerVisible = true
            return
        }
        if (isSubmitting) return

        isSubmitting = true
        scope.launch {
            try {
                val api = RetrofitClient.getApiService(context)
                val payload = CreateOrderPayload(
                    customerName = customerName.ifBlank { null },
                    orderType = orderType,
                    tableNumber = if (orderType == "DINE_IN") selectedTable?.tableNumber else null,
                    tableId = if (orderType == "DINE_IN") selectedTable?.id else null,
                    paymentMethod = paymentMethod,
                    paymentStatus = if (markPaidImmediately) "PAID" else "PENDING",
                    items = cartItems.map {
                        OrderItemPayload(
                            productId = it.product.id,
                            quantity = it.quantity,
                            notes = it.notes.ifBlank { null }
                        )
                    }
                )

                val res = api.createCashierOrder(payload)
                if (res.isSuccessful && res.body() != null) {
                    val toastText = if (markPaidImmediately) {
                        "Pesanan LUNAS & langsung masuk antrean dapur!"
                    } else {
                        "Pesanan dibuat (menunggu pembayaran)"
                    }
                    Toast.makeText(context, toastText, Toast.LENGTH_SHORT).show()
                    cartItems.clear()
                    customerName = ""
                    cashReceivedText = ""
                    isCartSheetVisible = false
                    onOrderCreated()
                } else {
                    val err = res.errorBody()?.string() ?: res.message()
                    Toast.makeText(context, "Gagal buat pesanan: $err", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            } finally {
                isSubmitting = false
            }
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Nasi100)
    ) {
        val isSplitTablet = maxWidth >= 720.dp

        Row(modifier = Modifier.fillMaxSize()) {
            // Left: Fast Bright Register Workspace
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = if (!isSplitTablet && totalCartCount > 0) 86.dp else 0.dp)
                ) {
                    // Clean Bright Top Order Context Strip (Phone)
                    if (!isSplitTablet) {
                        Surface(
                            color = PlateWhite,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    AromaSegmentedControl(
                                        options = listOf(
                                            "Di sini" to Icons.Outlined.TableBar,
                                            "Bungkus" to Icons.Outlined.ShoppingBag
                                        ),
                                        selectedIndex = if (orderType == "DINE_IN") 0 else 1,
                                        onSelect = { idx ->
                                            if (idx == 0) {
                                                orderType = "DINE_IN"
                                            } else {
                                                orderType = "TAKE_AWAY"
                                                selectedTable = null
                                            }
                                        },
                                        modifier = Modifier.weight(1f)
                                    )

                                    if (orderType == "DINE_IN") {
                                        Surface(
                                            onClick = { isTablePickerVisible = true },
                                            modifier = Modifier.height(44.dp),
                                            shape = AromaShapes.Pill,
                                            color = if (selectedTable != null) Daun100 else Sambal50,
                                            border = BorderStroke(
                                                1.dp,
                                                if (selectedTable != null) Daun200 else Sambal200
                                            )
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 12.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Text(
                                                    text = selectedTable?.let { formatTableDisplay(it.tableNumber) }
                                                        ?: "Pilih meja",
                                                    fontFamily = PlusJakartaFontFamily,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (selectedTable != null) Daun700 else Sambal700
                                                )
                                                Icon(
                                                    Icons.Default.KeyboardArrowDown,
                                                    contentDescription = null,
                                                    tint = if (selectedTable != null) Daun700 else Sambal700,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                                HorizontalDivider(color = Nasi200, thickness = 1.dp)
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    // Fast Search Field
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = {
                            Text("Cari menu cepat...", style = MaterialTheme.typography.bodySmall, color = Arang400)
                        },
                        leadingIcon = {
                            Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                        },
                        trailingIcon = {
                            if (searchQuery.isNotBlank()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Default.Close, contentDescription = "Hapus", modifier = Modifier.size(16.dp))
                                }
                            }
                        },
                        singleLine = true,
                        shape = AromaShapes.Pill,
                        colors = aromaTextFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    )

                    Spacer(Modifier.height(10.dp))

                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            AromaFilterPill(
                                label = "Semua",
                                selected = selectedCategoryId == null,
                                onClick = { selectedCategoryId = null }
                            )
                        }
                        items(categories) { cat ->
                            AromaFilterPill(
                                label = cat.name,
                                selected = selectedCategoryId == cat.id,
                                onClick = { selectedCategoryId = cat.id }
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    if (isLoading) {
                        AromaLoadingState(message = "Memuat katalog kasir...")
                    } else if (filteredProducts.isEmpty()) {
                        AromaEmptyState(
                            icon = Icons.Outlined.RestaurantMenu,
                            title = "Menu tidak ditemukan",
                            subtitle = "Pilih kategori lain atau ubah kata kunci pencarian."
                        )
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 154.dp),
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(filteredProducts, key = { it.id }) { product ->
                                val inCart = cartItems.find { it.product.id == product.id }
                                PosPlateTile(
                                    product = product,
                                    qtyInCart = inCart?.quantity ?: 0,
                                    onTap = { if (product.isAvailable) handleAddToCart(product) },
                                    onStep = { delta -> handleUpdateQty(product.id, delta) }
                                )
                            }
                        }
                    }
                }

                // Bright Elevated Floating Nota Dock (Phone)
                if (!isSplitTablet && totalCartCount > 0) {
                    Surface(
                        onClick = { isCartSheetVisible = true },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        shape = AromaShapes.Pill,
                        color = PlateWhite,
                        border = BorderStroke(1.5.dp, Sambal600),
                        shadowElevation = 4.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 10.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    modifier = Modifier.size(40.dp),
                                    shape = CircleShape,
                                    color = Sambal50,
                                    border = BorderStroke(1.dp, Sambal200)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "$totalCartCount",
                                            style = AromaType.qty,
                                            color = Sambal600,
                                            fontSize = 14.sp
                                        )
                                    }
                                }
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "NOTA KASIR",
                                        style = AromaType.overline,
                                        color = Arang500
                                    )
                                    Text(
                                        text = formatRupiah(totalCartPrice),
                                        style = AromaType.price,
                                        fontSize = 16.sp,
                                        color = Arang900
                                    )
                                }
                            }

                            Surface(
                                shape = AromaShapes.Pill,
                                color = Sambal600
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "Checkout",
                                        color = PlateWhite,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Icon(
                                        Icons.Default.ChevronRight,
                                        contentDescription = null,
                                        tint = PlateWhite,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Right: Persistent Split-Screen Bright Nota Panel (Tablet >= 720dp)
            if (isSplitTablet) {
                VerticalDivider(color = Nasi200, thickness = 1.dp)
                Surface(
                    color = PlateWhite,
                    modifier = Modifier
                        .width(380.dp)
                        .fillMaxHeight()
                ) {
                    CashierNotaContent(
                        cartItems = cartItems,
                        orderType = orderType,
                        onOrderTypeChange = { next ->
                            orderType = next
                            if (next == "TAKE_AWAY") selectedTable = null
                        },
                        selectedTable = selectedTable,
                        onOpenTablePicker = { isTablePickerVisible = true },
                        customerName = customerName,
                        onCustomerNameChange = { customerName = it },
                        paymentMethod = paymentMethod,
                        onPaymentMethodChange = { paymentMethod = it },
                        markPaidImmediately = markPaidImmediately,
                        onMarkPaidChange = { markPaidImmediately = it },
                        cashReceivedText = cashReceivedText,
                        onCashReceivedChange = { cashReceivedText = it },
                        totalCount = totalCartCount,
                        totalPrice = totalCartPrice,
                        isSubmitting = isSubmitting,
                        showOrderTypeControls = true,
                        onUpdateQty = ::handleUpdateQty,
                        onEditNote = { editingNoteItem = it },
                        onRemoveItem = ::handleRemoveItem,
                        onSubmit = ::handleCreateOrder,
                        onClose = null
                    )
                }
            }
        }
    }

    // Visual Table Grid Picker Sheet
    if (isTablePickerVisible) {
        ModalBottomSheet(
            onDismissRequest = { isTablePickerVisible = false },
            containerColor = PlateWhite,
            shape = AromaShapes.SheetTop
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Column {
                    Text("PILIH MEJA", style = AromaType.overline, color = Sambal600)
                    Text(
                        "Tentukan meja pelanggan",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Arang900
                    )
                }
                if (tables.isEmpty()) {
                    Text(
                        "Belum ada daftar meja. Tambahkan meja di menu Kelola > Meja & QR.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Arang500
                    )
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 100.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 320.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(tables, key = { it.id }) { table ->
                            val isChosen = selectedTable?.id == table.id
                            Surface(
                                onClick = {
                                    selectedTable = table
                                    isTablePickerVisible = false
                                },
                                shape = AromaShapes.Ticket,
                                color = if (isChosen) Sambal600 else Nasi50,
                                border = BorderStroke(1.dp, if (isChosen) Sambal600 else Nasi200)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 14.dp, horizontal = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = formatTableDisplay(table.tableNumber),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontSize = 13.sp,
                                        color = if (isChosen) PlateWhite else Arang900
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Per-Item Quick Kitchen Note Sheet
    if (editingNoteItem != null) {
        val target = editingNoteItem!!
        var noteDraft by remember(target.product.id) { mutableStateOf(target.notes) }

        AlertDialog(
            onDismissRequest = { editingNoteItem = null },
            containerColor = PlateWhite,
            shape = AromaShapes.Panel,
            title = {
                Column {
                    Text("CATATAN DAPUR", style = AromaType.overline, color = Sambal600)
                    Text(
                        text = target.product.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = Arang900,
                        maxLines = 2
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        CASHIER_QUICK_NOTES.forEach { chip ->
                            val active = noteDraft.contains(chip, ignoreCase = true)
                            AromaFilterPill(
                                label = chip,
                                selected = active,
                                onClick = {
                                    val parts = noteDraft.split(",").map { it.trim() }.filter { it.isNotBlank() }
                                    noteDraft = if (active) {
                                        parts.filterNot { it.equals(chip, ignoreCase = true) }.joinToString(", ")
                                    } else {
                                        (parts + chip).joinToString(", ")
                                    }
                                }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = noteDraft,
                        onValueChange = { noteDraft = it },
                        label = { Text("Catatan khusus") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = AromaShapes.Ticket,
                        colors = aromaTextFieldColors()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        handleUpdateNote(target.product.id, noteDraft)
                        editingNoteItem = null
                    },
                    shape = AromaShapes.Pill,
                    colors = ButtonDefaults.buttonColors(containerColor = Sambal600, contentColor = PlateWhite)
                ) {
                    Text("Simpan", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingNoteItem = null }) {
                    Text("Batal", fontWeight = FontWeight.Bold, color = Arang700)
                }
            }
        )
    }

    // Phone Nota & Settlement Checkout BottomSheet
    if (isCartSheetVisible) {
        ModalBottomSheet(
            onDismissRequest = { isCartSheetVisible = false },
            containerColor = PlateWhite,
            shape = AromaShapes.SheetTop
        ) {
            CashierNotaContent(
                cartItems = cartItems,
                orderType = orderType,
                onOrderTypeChange = { next ->
                    orderType = next
                    if (next == "TAKE_AWAY") selectedTable = null
                },
                selectedTable = selectedTable,
                onOpenTablePicker = { isTablePickerVisible = true },
                customerName = customerName,
                onCustomerNameChange = { customerName = it },
                paymentMethod = paymentMethod,
                onPaymentMethodChange = { paymentMethod = it },
                markPaidImmediately = markPaidImmediately,
                onMarkPaidChange = { markPaidImmediately = it },
                cashReceivedText = cashReceivedText,
                onCashReceivedChange = { cashReceivedText = it },
                totalCount = totalCartCount,
                totalPrice = totalCartPrice,
                isSubmitting = isSubmitting,
                showOrderTypeControls = false,
                onUpdateQty = ::handleUpdateQty,
                onEditNote = { editingNoteItem = it },
                onRemoveItem = ::handleRemoveItem,
                onSubmit = ::handleCreateOrder,
                onClose = { isCartSheetVisible = false }
            )
        }
    }
}

@Composable
private fun PosPlateTile(
    product: Product,
    qtyInCart: Int,
    onTap: () -> Unit,
    onStep: (Int) -> Unit
) {
    val imageUrl = getProductImageUrl(product.image)
    AromaCard(
        onClick = onTap,
        modifier = Modifier.fillMaxWidth(),
        containerColor = PlateWhite,
        borderColor = if (qtyInCart > 0) Sambal600 else Nasi200,
        cornerRadius = 14.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(contentAlignment = Alignment.Center) {
                PlateImage(
                    imageUrl = imageUrl,
                    contentDescription = product.name,
                    size = 82.dp,
                    available = product.isAvailable
                )

                if (!product.isAvailable) {
                    Surface(
                        shape = AromaShapes.Pill,
                        color = Cabai100,
                        border = BorderStroke(1.dp, Cabai200)
                    ) {
                        Text(
                            text = "HABIS",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Cabai800,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            Text(
                text = product.name,
                style = MaterialTheme.typography.titleSmall,
                fontSize = 13.sp,
                lineHeight = 17.sp,
                maxLines = 2,
                minLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                color = if (product.isAvailable) Arang900 else Arang400
            )

            Spacer(Modifier.height(4.dp))

            Text(
                text = formatRupiah(product.price),
                style = AromaType.price,
                fontSize = 13.sp,
                color = if (qtyInCart > 0) Sambal600 else Arang700
            )

            Spacer(Modifier.height(8.dp))

            if (product.isAvailable && qtyInCart > 0) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = { onStep(-1) },
                        modifier = Modifier.size(30.dp),
                        shape = CircleShape,
                        color = Nasi50,
                        border = BorderStroke(1.dp, Nasi200)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Remove, contentDescription = "Kurangi", tint = Arang900, modifier = Modifier.size(14.dp))
                        }
                    }
                    Text(
                        text = "$qtyInCart",
                        style = AromaType.qty,
                        color = Sambal600
                    )
                    Surface(
                        onClick = { onStep(1) },
                        modifier = Modifier.size(30.dp),
                        shape = CircleShape,
                        color = Sambal600
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Add, contentDescription = "Tambah", tint = PlateWhite, modifier = Modifier.size(14.dp))
                        }
                    }
                }
            } else if (product.isAvailable) {
                Surface(
                    shape = AromaShapes.Pill,
                    color = Nasi50,
                    border = BorderStroke(1.dp, Nasi200),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier.padding(vertical = 5.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "+ Tambah",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Arang700
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CashierNotaContent(
    cartItems: List<CartItem>,
    orderType: String,
    onOrderTypeChange: (String) -> Unit,
    selectedTable: Table?,
    onOpenTablePicker: () -> Unit,
    customerName: String,
    onCustomerNameChange: (String) -> Unit,
    paymentMethod: String,
    onPaymentMethodChange: (String) -> Unit,
    markPaidImmediately: Boolean,
    onMarkPaidChange: (Boolean) -> Unit,
    cashReceivedText: String,
    onCashReceivedChange: (String) -> Unit,
    totalCount: Int,
    totalPrice: Int,
    isSubmitting: Boolean,
    showOrderTypeControls: Boolean,
    onUpdateQty: (String, Int) -> Unit,
    onEditNote: (CartItem) -> Unit,
    onRemoveItem: (String) -> Unit,
    onSubmit: () -> Unit,
    onClose: (() -> Unit)?
) {
    val receivedAmount = cashReceivedText.filter { it.isDigit() }.toIntOrNull() ?: 0
    val changeAmount = (receivedAmount - totalPrice).coerceAtLeast(0)
    val needsCashCalc = paymentMethod == "CASH" && markPaidImmediately && totalPrice > 0

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp)
            .padding(top = if (onClose == null) 16.dp else 0.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "NOTA KASIR",
                    style = AromaType.overline,
                    color = Sambal600
                )
                Text(
                    text = "Ringkasan pesanan",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Arang900
                )
            }
            if (onClose != null) {
                IconButton(onClick = onClose, modifier = Modifier.size(40.dp)) {
                    Icon(Icons.Default.Close, contentDescription = "Tutup", tint = Arang900)
                }
            } else {
                AromaTag(
                    label = "$totalCount PORSI",
                    backgroundColor = Sambal50,
                    textColor = Sambal700,
                    borderColor = Sambal200
                )
            }
        }

        if (showOrderTypeControls) {
            AromaSegmentedControl(
                options = listOf(
                    "Di sini" to Icons.Outlined.TableBar,
                    "Bungkus" to Icons.Outlined.ShoppingBag
                ),
                selectedIndex = if (orderType == "DINE_IN") 0 else 1,
                onSelect = { onOrderTypeChange(if (it == 0) "DINE_IN" else "TAKE_AWAY") }
            )
            if (orderType == "DINE_IN") {
                OutlinedButton(
                    onClick = onOpenTablePicker,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp),
                    shape = AromaShapes.Ticket,
                    border = BorderStroke(1.dp, if (selectedTable != null) Daun200 else Nasi300),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (selectedTable != null) Daun100 else Nasi50,
                        contentColor = if (selectedTable != null) Daun700 else Arang900
                    )
                ) {
                    Text(
                        text = selectedTable?.let { "Meja terpilih: ${formatTableDisplay(it.tableNumber)}" }
                            ?: "Pilih nomor meja...",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        }

        if (cartItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Ketuk menu di sebelah kiri untuk mulai mencatat pesanan.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Arang500,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                cartItems.forEach { item ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = AromaShapes.Ticket,
                        color = Nasi50,
                        border = BorderStroke(1.dp, Nasi200)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                PlateImage(
                                    imageUrl = getProductImageUrl(item.product.image),
                                    contentDescription = item.product.name,
                                    size = 42.dp
                                )
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.product.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontSize = 13.sp,
                                        lineHeight = 17.sp,
                                        color = Arang900,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = formatRupiah(item.product.price * item.quantity),
                                        style = AromaType.price,
                                        fontSize = 12.sp,
                                        color = Arang700
                                    )
                                }

                                Spacer(Modifier.width(8.dp))

                                val isLastOne = item.quantity <= 1
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Surface(
                                        onClick = {
                                            if (isLastOne) {
                                                onRemoveItem(item.product.id)
                                            } else {
                                                onUpdateQty(item.product.id, -1)
                                            }
                                        },
                                        modifier = Modifier.size(32.dp),
                                        shape = CircleShape,
                                        color = if (isLastOne) Cabai100 else PlateWhite,
                                        border = BorderStroke(1.dp, if (isLastOne) Cabai200 else Nasi200)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = if (isLastOne) Icons.Default.DeleteOutline else Icons.Default.Remove,
                                                contentDescription = if (isLastOne) "Hapus" else "Kurangi",
                                                tint = if (isLastOne) Cabai800 else Arang900,
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = "${item.quantity}",
                                        style = AromaType.qty,
                                        color = Arang900,
                                        modifier = Modifier.widthIn(min = 24.dp),
                                        textAlign = TextAlign.Center
                                    )
                                    Surface(
                                        onClick = { onUpdateQty(item.product.id, 1) },
                                        modifier = Modifier.size(32.dp),
                                        shape = CircleShape,
                                        color = Sambal600
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Default.Add, contentDescription = "Tambah", tint = PlateWhite, modifier = Modifier.size(15.dp))
                                        }
                                    }
                                }
                            }

                            // Per-item Quick Note Trigger
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (item.notes.isNotBlank()) "Catatan: ${item.notes}" else "Tanpa catatan dapur",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontSize = 11.sp,
                                    color = if (item.notes.isNotBlank()) Sambal700 else Arang400,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(
                                    onClick = { onEditNote(item) },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                                    modifier = Modifier.height(28.dp)
                                ) {
                                    Text(
                                        text = if (item.notes.isNotBlank()) "Ubah" else "+ Catatan",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Sambal600
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        AromaDashedDivider()

        OutlinedTextField(
            value = customerName,
            onValueChange = onCustomerNameChange,
            label = { Text("Atas nama (opsional)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = AromaShapes.Ticket,
            colors = aromaTextFieldColors()
        )

        // Payment Method Selection
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(text = "METODE BAYAR", style = AromaType.overline, color = Arang500)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                listOf("CASH" to "Tunai", "QRIS" to "QRIS").forEach { (key, label) ->
                    val active = paymentMethod == key
                    Surface(
                        onClick = { onPaymentMethodChange(key) },
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp),
                        shape = AromaShapes.Ticket,
                        color = if (active) Sambal50 else PlateWhite,
                        border = BorderStroke(if (active) 1.5.dp else 1.dp, if (active) Sambal600 else Nasi200)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = if (key == "CASH") Icons.Outlined.Payments else Icons.Outlined.QrCode,
                                contentDescription = null,
                                tint = if (active) Sambal600 else Arang500,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = label,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (active) Sambal700 else Arang700
                            )
                        }
                    }
                }
            }
        }

        // Settlement Mode Toggle (Uses Backend paymentStatus: PAID vs PENDING!)
        AromaSegmentedControl(
            options = listOf(
                "Langsung lunas" to Icons.Default.CheckCircle,
                "Bayar nanti" to Icons.Default.Schedule
            ),
            selectedIndex = if (markPaidImmediately) 0 else 1,
            onSelect = { onMarkPaidChange(it == 0) }
        )

        // Live Cash Kembalian Calculator when paying Cash immediately
        if (needsCashCalc) {
            val nominals = buildSmartCashNominals(totalPrice)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    nominals.forEach { (label, value) ->
                        val chosen = receivedAmount == value
                        Surface(
                            onClick = { onCashReceivedChange(value.toString()) },
                            modifier = Modifier
                                .weight(1f)
                                .height(36.dp),
                            shape = AromaShapes.Pill,
                            color = if (chosen) Sambal600 else Nasi50,
                            border = BorderStroke(1.dp, if (chosen) Sambal600 else Nasi200)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = label,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (chosen) PlateWhite else Arang700,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = cashReceivedText,
                    onValueChange = { onCashReceivedChange(it.filter { ch -> ch.isDigit() }) },
                    label = { Text("Uang diterima (Rp)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = AromaShapes.Ticket,
                    colors = aromaTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = AromaShapes.Ticket,
                    color = if (receivedAmount >= totalPrice) Daun100 else Cabai100,
                    border = BorderStroke(1.dp, if (receivedAmount >= totalPrice) Daun200 else Cabai200)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (receivedAmount >= totalPrice) "KEMBALIAN" else "KURANG",
                            style = AromaType.overline,
                            color = if (receivedAmount >= totalPrice) Daun700 else Cabai800
                        )
                        Text(
                            text = if (receivedAmount >= totalPrice) {
                                formatRupiah(changeAmount)
                            } else {
                                formatRupiah(totalPrice - receivedAmount)
                            },
                            style = AromaType.price,
                            fontSize = 16.sp,
                            color = if (receivedAmount >= totalPrice) Daun700 else Cabai800
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "TOTAL TAGIHAN", style = AromaType.overline, color = Arang500)
            Text(
                text = formatRupiah(totalPrice),
                style = AromaType.totalAmount,
                color = Arang900
            )
        }

        Button(
            onClick = onSubmit,
            enabled = cartItems.isNotEmpty() && !isSubmitting && (!needsCashCalc || receivedAmount >= totalPrice),
            modifier = Modifier
                .fillMaxWidth()
                .height(AromaDimens.PrimaryCtaHeight),
            shape = AromaShapes.Pill,
            colors = ButtonDefaults.buttonColors(
                containerColor = Sambal600,
                contentColor = PlateWhite
            ),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
        ) {
            if (isSubmitting) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = PlateWhite, strokeWidth = 2.dp)
            } else {
                Text(
                    text = if (markPaidImmediately) "Bayar & kirim ke dapur" else "Buat pesanan",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
        }
    }
}
