package com.kuliner.msme.admin.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.QrCode
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kuliner.msme.admin.data.api.RetrofitClient
import com.kuliner.msme.admin.data.model.ConfirmPaymentRequest
import com.kuliner.msme.admin.data.model.Order
import com.kuliner.msme.admin.data.model.Payment
import com.kuliner.msme.admin.ui.components.*
import com.kuliner.msme.admin.ui.theme.*
import com.kuliner.msme.admin.ui.util.friendlyUserName
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentsScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedTab by remember { mutableStateOf(0) } // 0 = Unpaid, 1 = History
    var methodFilter by remember { mutableStateOf<String?>(null) } // null, "CASH", "QRIS"
    var unpaidOrders by remember { mutableStateOf<List<Order>>(emptyList()) }
    var paymentHistory by remember { mutableStateOf<List<Payment>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var message by remember { mutableStateOf<String?>(null) }
    var isErrorMessage by remember { mutableStateOf(false) }

    var orderToConfirm by remember { mutableStateOf<Order?>(null) }
    var cashReceivedText by remember { mutableStateOf("") }
    var isConfirming by remember { mutableStateOf(false) }

    fun loadData() {
        isLoading = true
        scope.launch {
            try {
                val api = RetrofitClient.getApiService(context)
                if (selectedTab == 0) {
                    val res = api.getUnpaidOrders()
                    if (res.isSuccessful && res.body() != null) unpaidOrders = res.body()!!
                } else {
                    val res = api.getPaymentHistory()
                    if (res.isSuccessful && res.body() != null) paymentHistory = res.body()!!
                }
            } catch (_: Exception) {
            } finally {
                isLoading = false
            }
        }
    }

    LaunchedEffect(selectedTab) {
        message = null
        loadData()
    }

    fun handleConfirmPayment(orderId: String) {
        if (isConfirming) return
        isConfirming = true
        scope.launch {
            try {
                val api = RetrofitClient.getApiService(context)
                val res = api.confirmPayment(ConfirmPaymentRequest(orderId))
                if (res.isSuccessful) {
                    orderToConfirm = null
                    isErrorMessage = false
                    message = "Pembayaran terkonfirmasi LUNAS dan masuk antrean dapur."
                    loadData()
                } else {
                    isErrorMessage = true
                    message = "Gagal mengonfirmasi. Pembayaran mungkin sudah lunas."
                }
            } catch (_: Exception) {
                isErrorMessage = true
                message = "Koneksi bermasalah saat mengonfirmasi pembayaran."
            } finally {
                isConfirming = false
            }
        }
    }

    val filteredUnpaid = remember(unpaidOrders, methodFilter) {
        if (methodFilter == null) unpaidOrders else unpaidOrders.filter { it.paymentMethod == methodFilter }
    }
    val filteredHistory = remember(paymentHistory, methodFilter) {
        if (methodFilter == null) paymentHistory else paymentHistory.filter { it.paymentMethod == methodFilter }
    }
    val totalPendingAmount = unpaidOrders.sumOf { it.total }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Nasi100)
    ) {
        // Segmented Tabs + Refresh
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AromaSegmentedControl(
                options = listOf(
                    "Belum bayar" to null,
                    "Riwayat lunas" to null
                ),
                selectedIndex = selectedTab,
                onSelect = { selectedTab = it },
                modifier = Modifier.weight(1f)
            )

            Surface(
                onClick = { loadData() },
                modifier = Modifier.size(44.dp),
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

        // Method Filter Pills
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .padding(bottom = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AromaFilterPill(
                label = "Semua",
                selected = methodFilter == null,
                onClick = { methodFilter = null }
            )
            AromaFilterPill(
                label = "QRIS",
                selected = methodFilter == "QRIS",
                onClick = { methodFilter = "QRIS" }
            )
            AromaFilterPill(
                label = "Tunai",
                selected = methodFilter == "CASH",
                onClick = { methodFilter = "CASH" }
            )
        }

        if (message != null) {
            AromaFeedbackBanner(
                message = message!!,
                isError = isErrorMessage,
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp)
            )
            Spacer(Modifier.height(6.dp))
        }

        if (isLoading) {
            AromaLoadingState(message = "Memuat daftar pembayaran...")
        } else if (selectedTab == 0) {
            if (unpaidOrders.isNotEmpty()) {
                AromaCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp)
                        .padding(bottom = 10.dp),
                    containerColor = PlateWhite,
                    borderColor = Nasi200,
                    cornerRadius = 14.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "MENUNGGU VERIFIKASI",
                                style = AromaType.overline,
                                color = Arang500
                            )
                            Text(
                                text = formatRupiah(totalPendingAmount),
                                style = AromaType.totalAmount,
                                fontSize = 22.sp,
                                color = Arang900
                            )
                        }
                        AromaTag(
                            label = "${unpaidOrders.size} TIKET",
                            backgroundColor = Kremes100,
                            textColor = Kremes700,
                            borderColor = Kremes200
                        )
                    }
                }
            }

            if (filteredUnpaid.isEmpty()) {
                AromaEmptyState(
                    icon = Icons.Default.CheckCircle,
                    title = "Semua tiket sudah lunas",
                    subtitle = "Belum ada pembayaran yang menunggu verifikasi kasir.",
                    iconBackground = Daun100,
                    iconTint = Daun600
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 4.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredUnpaid, key = { it.id }) { order ->
                        AromaTicketCard(
                            modifier = Modifier.fillMaxWidth(),
                            spineColor = Kremes400
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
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
                                    Spacer(Modifier.width(8.dp))
                                    OrderAgeBadge(createdAt = order.createdAt, isActive = true)
                                }

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AromaTag(
                                        label = if (order.paymentMethod == "CASH") "TUNAI" else order.paymentMethod,
                                        backgroundColor = Sambal50,
                                        textColor = Sambal700,
                                        borderColor = Sambal200
                                    )
                                    AromaTag(
                                        label = if (order.orderType == "DINE_IN") {
                                            formatTableDisplay(order.table?.tableNumber)
                                        } else {
                                            "Bawa pulang"
                                        }
                                    )
                                }

                                Text(
                                    text = "${order.customerName ?: "Pelanggan"} · ${
                                        order.orderDetails.joinToString(", ") { "${it.quantity}× ${it.productName}" }
                                    }",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Arang700,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )

                                AromaDashedDivider()

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "TAGIHAN",
                                            style = AromaType.overline,
                                            color = Arang500
                                        )
                                        Text(
                                            text = formatRupiah(order.total),
                                            style = AromaType.totalAmount,
                                            fontSize = 20.sp,
                                            color = Arang900,
                                            maxLines = 1
                                        )
                                    }

                                    Spacer(Modifier.width(8.dp))

                                    Button(
                                        onClick = {
                                            orderToConfirm = order
                                            cashReceivedText = order.total.toString()
                                        },
                                        modifier = Modifier.height(44.dp),
                                        shape = AromaShapes.Pill,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Daun600,
                                            contentColor = PlateWhite
                                        ),
                                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = "Terima bayar",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            if (filteredHistory.isEmpty()) {
                AromaEmptyState(
                    icon = Icons.Outlined.Payments,
                    title = "Belum ada riwayat lunas",
                    subtitle = "Transaksi yang sudah terverifikasi akan tercatat rapi di sini."
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 4.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredHistory, key = { it.id }) { payment ->
                        AromaTicketCard(
                            modifier = Modifier.fillMaxWidth(),
                            spineColor = Daun600
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = payment.order?.orderNumber ?: "TIKET",
                                        style = AromaType.ticket,
                                        color = Arang900
                                    )
                                    AromaStatusBadge(visual = paymentStatusVisual("PAID"))
                                }

                                Text(
                                    text = "${if (payment.paymentMethod == "CASH") "Tunai" else payment.paymentMethod} · Kasir ${
                                        friendlyUserName(payment.confirmedByUser?.name, fallback = "Aroma")
                                    }",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Arang500
                                )

                                AromaDashedDivider()

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "DITERIMA",
                                        style = AromaType.overline,
                                        color = Arang500
                                    )
                                    Text(
                                        text = formatRupiah(payment.amount),
                                        style = AromaType.price,
                                        fontSize = 15.sp,
                                        color = Daun700
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Payment Verification Sheet with Dynamic Smart Cash Nominals
    if (orderToConfirm != null) {
        val target = orderToConfirm!!
        val receivedAmount = cashReceivedText.filter { it.isDigit() }.toIntOrNull() ?: 0
        val changeAmount = (receivedAmount - target.total).coerceAtLeast(0)
        val isCash = target.paymentMethod == "CASH"
        val quickNominals = remember(target.total) { buildSmartCashNominals(target.total) }

        ModalBottomSheet(
            onDismissRequest = { orderToConfirm = null },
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
                    Text(
                        text = "VERIFIKASI BAYAR · ${target.orderNumber}",
                        style = AromaType.overline,
                        color = Sambal600
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = formatRupiah(target.total),
                        style = AromaType.totalAmount,
                        fontSize = 30.sp,
                        lineHeight = 34.sp,
                        color = Arang900
                    )
                    Text(
                        text = "${target.customerName ?: "Pelanggan"} · ${if (isCash) "Tunai" else "QRIS"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Arang500
                    )
                }

                if (isCash) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        quickNominals.forEach { (label, value) ->
                            val isChosen = receivedAmount == value
                            Surface(
                                onClick = { cashReceivedText = value.toString() },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp),
                                shape = AromaShapes.Pill,
                                color = if (isChosen) Sambal600 else Nasi50,
                                border = BorderStroke(1.dp, if (isChosen) Sambal600 else Nasi200)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = label,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = if (isChosen) PlateWhite else Arang900,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = cashReceivedText,
                        onValueChange = { cashReceivedText = it.filter { ch -> ch.isDigit() } },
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
                        color = if (receivedAmount >= target.total) Daun100 else Cabai100,
                        border = BorderStroke(1.dp, if (receivedAmount >= target.total) Daun200 else Cabai200)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (receivedAmount >= target.total) "KEMBALIAN" else "KURANG",
                                style = AromaType.overline,
                                color = if (receivedAmount >= target.total) Daun700 else Cabai800
                            )
                            Text(
                                text = if (receivedAmount >= target.total) {
                                    formatRupiah(changeAmount)
                                } else {
                                    formatRupiah(target.total - receivedAmount)
                                },
                                style = AromaType.price,
                                fontSize = 18.sp,
                                color = if (receivedAmount >= target.total) Daun700 else Cabai800
                            )
                        }
                    }
                } else {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = AromaShapes.Ticket,
                        color = Blirik100,
                        border = BorderStroke(1.dp, Blirik200)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Outlined.QrCode, contentDescription = null, tint = Blirik600)
                            Text(
                                text = "Pastikan bukti transfer QRIS senilai ${formatRupiah(target.total)} sudah masuk sebelum konfirmasi.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Blirik600
                            )
                        }
                    }
                }

                Button(
                    onClick = { handleConfirmPayment(target.id) },
                    enabled = !isConfirming && (!isCash || receivedAmount >= target.total),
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
                    if (isConfirming) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = PlateWhite, strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Konfirmasi lunas", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                }
            }
        }
    }
}
