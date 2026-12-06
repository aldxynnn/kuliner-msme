package com.kuliner.msme.admin.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Receipt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kuliner.msme.admin.data.api.RetrofitClient
import com.kuliner.msme.admin.data.model.ConfirmPaymentRequest
import com.kuliner.msme.admin.data.model.Order
import com.kuliner.msme.admin.data.model.ReceiptInfo
import com.kuliner.msme.admin.data.model.UpdateOrderStatusRequest
import com.kuliner.msme.admin.notification.OrderAlerts
import com.kuliner.msme.admin.ui.components.*
import com.kuliner.msme.admin.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrdersScreen(
    initialStatusFilter: String? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var allOrders by remember { mutableStateOf<List<Order>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    // "ACTIVE" focuses rush-hour tickets; null = all; or exact status string
    var selectedFilter by remember(initialStatusFilter) {
        mutableStateOf(initialStatusFilter ?: "ACTIVE")
    }
    var searchQuery by remember { mutableStateOf("") }
    var showWajanBatch by remember { mutableStateOf(true) }

    var selectedOrderForDetails by remember { mutableStateOf<Order?>(null) }
    var orderPendingCancel by remember { mutableStateOf<Order?>(null) }
    var receiptInfoToPrint by remember { mutableStateOf<ReceiptInfo?>(null) }

    fun loadOrders() {
        isLoading = true
        scope.launch {
            try {
                val api = RetrofitClient.getApiService(context)
                val response = api.getOrders()
                if (response.isSuccessful && response.body() != null) {
                    allOrders = response.body()!!
                }
            } catch (_: Exception) {
            } finally {
                isLoading = false
            }
        }
    }

    LaunchedEffect(Unit) { loadOrders() }

    LaunchedEffect(Unit) {
        OrderAlerts.newOrders.collect { loadOrders() }
    }

    fun handleUpdateStatus(orderId: String, newStatus: String) {
        scope.launch {
            try {
                val api = RetrofitClient.getApiService(context)
                val response = api.updateOrderStatus(orderId, UpdateOrderStatusRequest(newStatus))
                if (response.isSuccessful) {
                    selectedOrderForDetails = null
                    loadOrders()
                }
            } catch (_: Exception) {
            }
        }
    }

    fun handleConfirmPaymentDirect(orderId: String) {
        scope.launch {
            try {
                val api = RetrofitClient.getApiService(context)
                val res = api.confirmPayment(ConfirmPaymentRequest(orderId))
                if (res.isSuccessful) {
                    Toast.makeText(context, "Pembayaran terverifikasi LUNAS", Toast.LENGTH_SHORT).show()
                    selectedOrderForDetails = null
                    loadOrders()
                }
            } catch (_: Exception) {
            }
        }
    }

    fun handleCancelOrder(orderId: String) {
        scope.launch {
            try {
                val api = RetrofitClient.getApiService(context)
                val response = api.cancelOrder(orderId)
                if (response.isSuccessful) {
                    selectedOrderForDetails = null
                    orderPendingCancel = null
                    loadOrders()
                }
            } catch (_: Exception) {
            }
        }
    }

    fun handleLoadReceipt(orderId: String) {
        scope.launch {
            try {
                val api = RetrofitClient.getApiService(context)
                val response = api.getReceipt(orderId)
                if (response.isSuccessful && response.body() != null) {
                    receiptInfoToPrint = response.body()
                }
            } catch (_: Exception) {
            }
        }
    }

    val activeStatuses = setOf(
        "MENUNGGU_PEMBAYARAN",
        "MENUNGGU_DIPROSES",
        "DIPROSES",
        "SIAP_DISAJIKAN"
    )

    // Aggregate total portions waiting/cooking for the "Ringkasan Wajan" kitchen batch strip
    val wajanSummary = remember(allOrders) {
        val counts = linkedMapOf<String, Int>()
        allOrders
            .filter { it.orderStatus == "MENUNGGU_DIPROSES" || it.orderStatus == "DIPROSES" }
            .forEach { order ->
                order.orderDetails.forEach { d ->
                    counts[d.productName] = (counts[d.productName] ?: 0) + d.quantity
                }
            }
        counts.entries.sortedByDescending { it.value }
    }

    val filteredOrders = remember(allOrders, selectedFilter, searchQuery) {
        val byStatus = when (selectedFilter) {
            "ACTIVE" -> allOrders.filter { it.orderStatus in activeStatuses }
            "ALL" -> allOrders
            else -> allOrders.filter { it.orderStatus == selectedFilter }
        }
        val q = searchQuery.trim()
        if (q.isBlank()) {
            byStatus
        } else {
            byStatus.filter { ord ->
                ord.orderNumber.contains(q, ignoreCase = true) ||
                    (ord.customerName?.contains(q, ignoreCase = true) == true) ||
                    (ord.table?.tableNumber?.contains(q, ignoreCase = true) == true) ||
                    ord.orderDetails.any { it.productName.contains(q, ignoreCase = true) }
            }
        }
    }

    val filterTabs = listOf(
        Triple("ACTIVE", "Aktif", allOrders.count { it.orderStatus in activeStatuses }),
        Triple("MENUNGGU_PEMBAYARAN", "Belum bayar", allOrders.count { it.orderStatus == "MENUNGGU_PEMBAYARAN" }),
        Triple("MENUNGGU_DIPROSES", "Antre", allOrders.count { it.orderStatus == "MENUNGGU_DIPROSES" }),
        Triple("DIPROSES", "Digoreng", allOrders.count { it.orderStatus == "DIPROSES" }),
        Triple("SIAP_DISAJIKAN", "Siap saji", allOrders.count { it.orderStatus == "SIAP_DISAJIKAN" }),
        Triple("SELESAI", "Selesai", allOrders.count { it.orderStatus == "SELESAI" }),
        Triple("ALL", "Semua", allOrders.size)
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Nasi100)
    ) {
        val showTabletBoard = maxWidth >= 820.dp &&
            (selectedFilter == "ACTIVE" || selectedFilter == "ALL") &&
            searchQuery.isBlank()

        Column(modifier = Modifier.fillMaxSize()) {
            // Compact Search + Refresh Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            "Cari tiket, nama, meja, menu...",
                            style = MaterialTheme.typography.bodySmall,
                            color = Arang400
                        )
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
                    modifier = Modifier.weight(1f)
                )

                Surface(
                    onClick = { loadOrders() },
                    modifier = Modifier.size(48.dp),
                    shape = CircleShape,
                    color = PlateWhite,
                    border = BorderStroke(1.dp, Nasi200)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Default.Refresh,
                            contentDescription = "Muat ulang",
                            tint = Arang900,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Live-Counted Filter Rail
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filterTabs) { (key, label, count) ->
                    AromaFilterPill(
                        label = label,
                        selected = selectedFilter == key,
                        onClick = { selectedFilter = key },
                        count = if (key == "ALL") null else count
                    )
                }
            }

            // Smart Warung Feature: "Ringkasan Wajan" Kitchen Batch Aggregator
            if (wajanSummary.isNotEmpty() && !isLoading) {
                AromaCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 4.dp),
                    containerColor = Nasi50,
                    borderColor = Nasi200,
                    cornerRadius = 14.dp
                ) {
                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showWajanBatch = !showWajanBatch },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    Icons.Default.LocalFireDepartment,
                                    contentDescription = null,
                                    tint = Sambal600,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "RINGKASAN WAJAN AKTIF",
                                    style = AromaType.overline,
                                    color = Arang700
                                )
                            }
                            Icon(
                                imageVector = if (showWajanBatch) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = null,
                                tint = Arang500,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        if (showWajanBatch) {
                            Spacer(Modifier.height(8.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(wajanSummary) { (dishName, qty) ->
                                    Surface(
                                        shape = AromaShapes.Pill,
                                        color = PlateWhite,
                                        border = BorderStroke(1.dp, Nasi200)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Text(
                                                text = "${qty}×",
                                                style = AromaType.qty,
                                                fontSize = 11.sp,
                                                color = Sambal600
                                            )
                                            Text(
                                                text = dishName,
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = Arang900,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (isLoading) {
                AromaLoadingState(message = "Memuat papan dapur...")
            } else if (filteredOrders.isEmpty()) {
                AromaEmptyState(
                    icon = Icons.AutoMirrored.Filled.ReceiptLong,
                    title = "Belum ada tiket",
                    subtitle = if (searchQuery.isNotBlank()) {
                        "Tidak ada tiket yang cocok dengan \"$searchQuery\"."
                    } else {
                        "Pesanan pelanggan QR dan kasir POS akan otomatis muncul di sini."
                    }
                )
            } else if (showTabletBoard) {
                // Bright Tablet 4-Column Kitchen Board
                val boardLanes = listOf(
                    Triple("MENUNGGU_PEMBAYARAN", "Belum bayar", Kremes400),
                    Triple("MENUNGGU_DIPROSES", "Antre", Blirik600),
                    Triple("DIPROSES", "Digoreng", Sambal600),
                    Triple("SIAP_DISAJIKAN", "Siap saji", Daun600)
                )
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    boardLanes.forEach { (statusKey, laneTitle, dotColor) ->
                        val laneOrders = allOrders.filter { it.orderStatus == statusKey }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        ) {
                            AromaCard(
                                modifier = Modifier.fillMaxWidth(),
                                containerColor = PlateWhite,
                                borderColor = Nasi200,
                                cornerRadius = 12.dp
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .background(dotColor, CircleShape)
                                        )
                                        Text(
                                            text = laneTitle,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = Arang900
                                        )
                                    }
                                    Text(
                                        text = laneOrders.size.toString(),
                                        style = AromaType.qty,
                                        fontSize = 12.sp,
                                        color = Arang500
                                    )
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(bottom = 20.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(laneOrders, key = { it.id }) { order ->
                                    OrderCardItem(
                                        order = order,
                                        onSelect = { selectedOrderForDetails = order },
                                        onPrintReceipt = { handleLoadReceipt(order.id) },
                                        onAdvanceStatus = { next -> handleUpdateStatus(order.id, next) },
                                        onQuickPay = { handleConfirmPaymentDirect(order.id) },
                                        onRequestCancel = { orderPendingCancel = order }
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 6.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredOrders, key = { it.id }) { order ->
                        OrderCardItem(
                            order = order,
                            onSelect = { selectedOrderForDetails = order },
                            onPrintReceipt = { handleLoadReceipt(order.id) },
                            onAdvanceStatus = { next -> handleUpdateStatus(order.id, next) },
                            onQuickPay = { handleConfirmPaymentDirect(order.id) },
                            onRequestCancel = { orderPendingCancel = order }
                        )
                    }
                }
            }
        }
    }

    // Rich Bright BottomSheet for Ticket Details (replaces cramped AlertDialog)
    if (selectedOrderForDetails != null) {
        val ord = selectedOrderForDetails!!
        val steps = listOf(
            "MENUNGGU_PEMBAYARAN" to "Bayar",
            "MENUNGGU_DIPROSES" to "Antre",
            "DIPROSES" to "Goreng",
            "SIAP_DISAJIKAN" to "Siap",
            "SELESAI" to "Selesai"
        )
        val currentIdx = steps.indexOfFirst { it.first == ord.orderStatus }

        ModalBottomSheet(
            onDismissRequest = { selectedOrderForDetails = null },
            containerColor = PlateWhite,
            shape = AromaShapes.SheetTop
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "TIKET DAPUR",
                            style = AromaType.overline,
                            color = Sambal600
                        )
                        Text(
                            text = ord.orderNumber,
                            fontFamily = IbmPlexMonoFontFamily,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Arang900
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            AromaStatusBadge(visual = orderStatusVisual(ord.orderStatus), showDot = true)
                            AromaStatusBadge(visual = paymentStatusVisual(ord.paymentStatus))
                        }
                    }
                    OrderAgeBadge(
                        createdAt = ord.createdAt,
                        isActive = ord.orderStatus !in listOf("SELESAI", "DIBATALKAN")
                    )
                }

                if (ord.orderStatus != "DIBATALKAN" && currentIdx >= 0) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = AromaShapes.Ticket,
                        color = Nasi50,
                        border = BorderStroke(1.dp, Nasi200)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp, horizontal = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            steps.forEachIndexed { idx, (_, stepLabel) ->
                                val completed = idx < currentIdx || ord.orderStatus == "SELESAI"
                                val active = idx == currentIdx && ord.orderStatus != "SELESAI"
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(22.dp)
                                            .background(
                                                when {
                                                    completed -> Daun600
                                                    active -> Sambal600
                                                    else -> Nasi200
                                                },
                                                CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = if (completed) "✓" else "${idx + 1}",
                                            style = AromaType.qty,
                                            fontSize = 10.sp,
                                            color = if (completed || active) PlateWhite else Arang500
                                        )
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = stepLabel,
                                        fontSize = 10.sp,
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                        color = if (active) Sambal600 else Arang500
                                    )
                                }
                            }
                        }
                    }
                }

                // Meta Card
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = AromaShapes.Ticket,
                    color = Nasi50,
                    border = BorderStroke(1.dp, Nasi200)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OrderMetaRow("Atas nama", ord.customerName ?: "Pelanggan")
                        OrderMetaRow(
                            "Cara makan",
                            if (ord.orderType == "DINE_IN") {
                                "Makan di sini · ${formatTableDisplay(ord.table?.tableNumber)}"
                            } else {
                                "Bawa pulang"
                            }
                        )
                        OrderMetaRow(
                            "Pembayaran",
                            "${if (ord.paymentMethod == "CASH") "Tunai" else ord.paymentMethod} (${paymentStatusVisual(ord.paymentStatus).label})"
                        )
                    }
                }

                // Item Breakdown
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = AromaShapes.Ticket,
                    color = PlateWhite,
                    border = BorderStroke(1.dp, Nasi200)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "RINCIAN SAJIAN",
                            style = AromaType.overline,
                            color = Arang500
                        )
                        ord.orderDetails.forEachIndexed { idx, item ->
                            if (idx > 0) {
                                HorizontalDivider(color = Nasi200, thickness = 1.dp)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${item.quantity}× ${item.productName}",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Arang900
                                    )
                                    if (!item.notes.isNullOrBlank()) {
                                        Text(
                                            text = "Catatan: ${item.notes}",
                                            fontSize = 12.sp,
                                            color = Sambal700
                                        )
                                    }
                                }
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = formatRupiah(item.subtotal),
                                    style = AromaType.price,
                                    fontSize = 12.sp,
                                    color = Arang900
                                )
                            }
                        }

                        AromaDashedDivider()

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Total Tagihan",
                                style = MaterialTheme.typography.labelLarge,
                                color = Arang700
                            )
                            Text(
                                text = formatRupiah(ord.total),
                                style = AromaType.totalAmount,
                                fontSize = 22.sp,
                                color = Arang900
                            )
                        }
                    }
                }

                // Direct Actions
                val nextAction = nextKitchenAction(ord)
                if (nextAction != null) {
                    Button(
                        onClick = { handleUpdateStatus(ord.id, nextAction.first) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(AromaDimens.PrimaryCtaHeight),
                        shape = AromaShapes.Pill,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = nextAction.third,
                            contentColor = PlateWhite
                        ),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                    ) {
                        Text(text = nextAction.second, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                } else if (ord.paymentStatus != "PAID" && ord.orderStatus != "DIBATALKAN") {
                    Button(
                        onClick = { handleConfirmPaymentDirect(ord.id) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(AromaDimens.PrimaryCtaHeight),
                        shape = AromaShapes.Pill,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Daun600,
                            contentColor = PlateWhite
                        ),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Konfirmasi lunas & masuk dapur", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            selectedOrderForDetails = null
                            handleLoadReceipt(ord.id)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp),
                        shape = AromaShapes.Pill,
                        border = BorderStroke(1.dp, Nasi300),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Arang900)
                    ) {
                        Icon(Icons.Outlined.Receipt, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Lihat Struk", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }

                    if (ord.paymentStatus != "PAID" && ord.orderStatus != "DIBATALKAN") {
                        OutlinedButton(
                            onClick = { orderPendingCancel = ord },
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp),
                            shape = AromaShapes.Pill,
                            border = BorderStroke(1.dp, Cabai200),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = Cabai100.copy(alpha = 0.5f),
                                contentColor = Cabai800
                            )
                        ) {
                            Text("Batalkan", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
            }
        }
    }

    // Safe Cancel Confirmation Dialog
    if (orderPendingCancel != null) {
        val target = orderPendingCancel!!
        AlertDialog(
            onDismissRequest = { orderPendingCancel = null },
            containerColor = PlateWhite,
            shape = AromaShapes.Panel,
            title = {
                Text(
                    text = "Batalkan pesanan?",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Arang900
                )
            },
            text = {
                Text(
                    text = "Tiket ${target.orderNumber} (${formatRupiah(target.total)}) akan dibatalkan dan tidak masuk dapur.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Arang700
                )
            },
            confirmButton = {
                Button(
                    onClick = { handleCancelOrder(target.id) },
                    shape = AromaShapes.Pill,
                    colors = ButtonDefaults.buttonColors(containerColor = Cabai800, contentColor = PlateWhite)
                ) {
                    Text("Ya, batalkan", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { orderPendingCancel = null }) {
                    Text("Kembali", fontWeight = FontWeight.Bold, color = Arang700)
                }
            }
        )
    }

    if (receiptInfoToPrint != null) {
        ReceiptDialog(
            receipt = receiptInfoToPrint,
            onDismiss = { receiptInfoToPrint = null }
        )
    }
}

private fun nextKitchenAction(order: Order): Triple<String, String, Color>? {
    if (order.paymentStatus != "PAID") return null
    return when (order.orderStatus) {
        "MENUNGGU_DIPROSES" -> Triple("DIPROSES", "Mulai goreng", Sambal600)
        "DIPROSES" -> Triple("SIAP_DISAJIKAN", "Siap saji", Daun600)
        "SIAP_DISAJIKAN" -> Triple("SELESAI", "Tandai selesai", Arang900)
        else -> null
    }
}

@Composable
private fun OrderMetaRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = Arang500)
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
            color = Arang900
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OrderCardItem(
    order: Order,
    onSelect: () -> Unit,
    onPrintReceipt: () -> Unit,
    onAdvanceStatus: ((String) -> Unit)? = null,
    onQuickPay: (() -> Unit)? = null,
    onRequestCancel: (() -> Unit)? = null
) {
    val orderStatus = orderStatusVisual(order.orderStatus)
    val payStatus = paymentStatusVisual(order.paymentStatus)
    val nextAction = nextKitchenAction(order)
    var menuExpanded by remember { mutableStateOf(false) }

    AromaTicketCard(
        modifier = Modifier.fillMaxWidth(),
        spineColor = orderStatus.spine,
        onClick = onSelect
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header Row: Mono Order Number + Live Age Badge + Overflow
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = order.orderNumber,
                    style = AromaType.ticket,
                    color = Arang900,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(6.dp))
                OrderAgeBadge(
                    createdAt = order.createdAt,
                    isActive = order.orderStatus !in listOf("SELESAI", "DIBATALKAN")
                )
                if (onRequestCancel != null && order.paymentStatus != "PAID" && order.orderStatus != "DIBATALKAN") {
                    Box {
                        IconButton(
                            onClick = { menuExpanded = true },
                            modifier = Modifier.size(30.dp)
                        ) {
                            Icon(
                                Icons.Default.MoreVert,
                                contentDescription = "Opsi tiket",
                                tint = Arang500,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false },
                            modifier = Modifier.background(PlateWhite)
                        ) {
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        "Batalkan pesanan",
                                        color = Cabai800,
                                        fontWeight = FontWeight.Bold
                                    )
                                },
                                leadingIcon = {
                                    Icon(Icons.Default.Cancel, contentDescription = null, tint = Cabai800)
                                },
                                onClick = {
                                    menuExpanded = false
                                    onRequestCancel()
                                }
                            )
                        }
                    }
                }
            }

            // Status & Context Pills (Clean, restrained)
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                AromaStatusBadge(visual = orderStatus, showDot = true)
                AromaTag(
                    label = if (order.orderType == "DINE_IN") {
                        formatTableDisplay(order.table?.tableNumber)
                    } else {
                        "Bawa pulang"
                    }
                )
                AromaTag(
                    label = "${if (order.paymentMethod == "CASH") "Tunai" else order.paymentMethod} · ${payStatus.label}",
                    backgroundColor = payStatus.bg,
                    textColor = payStatus.text,
                    borderColor = payStatus.border
                )
            }

            // Crisp Item Lines
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                order.orderDetails.take(4).forEach { detail ->
                    Text(
                        text = "${detail.quantity}× ${detail.productName}" +
                            if (!detail.notes.isNullOrBlank()) " (${detail.notes})" else "",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = Arang900,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (order.orderDetails.size > 4) {
                    Text(
                        text = "+${order.orderDetails.size - 4} sajian lainnya",
                        style = MaterialTheme.typography.bodySmall,
                        color = Arang500
                    )
                }
            }

            AromaDashedDivider()

            // Customer + Total + Struk & Quick Action Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = order.customerName?.takeIf { it.isNotBlank() } ?: "Pelanggan",
                        style = MaterialTheme.typography.bodySmall,
                        color = Arang500,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = formatRupiah(order.total),
                        style = AromaType.price,
                        fontSize = 15.sp,
                        color = Arang900
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onPrintReceipt,
                        modifier = Modifier.height(38.dp),
                        shape = AromaShapes.Pill,
                        border = BorderStroke(1.dp, Nasi200),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Nasi50,
                            contentColor = Arang700
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                    ) {
                        Icon(
                            Icons.Outlined.Receipt,
                            contentDescription = "Struk",
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("Struk", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    if (nextAction != null && onAdvanceStatus != null) {
                        Button(
                            onClick = { onAdvanceStatus(nextAction.first) },
                            modifier = Modifier.height(38.dp),
                            shape = AromaShapes.Pill,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = nextAction.third,
                                contentColor = PlateWhite
                            ),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                        ) {
                            Text(
                                text = nextAction.second,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    } else if (order.paymentStatus != "PAID" && order.orderStatus != "DIBATALKAN" && onQuickPay != null) {
                        Button(
                            onClick = onQuickPay,
                            modifier = Modifier.height(38.dp),
                            shape = AromaShapes.Pill,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Daun600,
                                contentColor = PlateWhite
                            ),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                        ) {
                            Text(
                                text = "Terima bayar",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
