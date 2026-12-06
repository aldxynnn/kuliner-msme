package com.kuliner.msme.admin.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kuliner.msme.admin.data.api.RetrofitClient
import com.kuliner.msme.admin.data.model.ConfirmPaymentRequest
import com.kuliner.msme.admin.data.model.DashboardSummary
import com.kuliner.msme.admin.data.model.Order
import com.kuliner.msme.admin.data.model.UpdateOrderStatusRequest
import com.kuliner.msme.admin.data.model.User
import com.kuliner.msme.admin.notification.OrderAlerts
import com.kuliner.msme.admin.ui.components.*
import com.kuliner.msme.admin.ui.theme.*
import com.kuliner.msme.admin.ui.util.friendlyUserName
import kotlinx.coroutines.launch
import java.util.Calendar

/**
 * Re-imagined "Shift Cockpit" — Bright, Airy, Action-First Warung Operations Hub.
 * Replaces the old dark masthead + static 4-box + 01-05 directory clone with live rush-hour triage.
 */
@Composable
fun DashboardScreen(
    onNavigateTo: (String) -> Unit,
    user: User? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var summary by remember { mutableStateOf<DashboardSummary?>(null) }
    var liveOrders by remember { mutableStateOf<List<Order>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var busyOrderId by remember { mutableStateOf<String?>(null) }

    fun loadData() {
        isLoading = true
        scope.launch {
            try {
                val api = RetrofitClient.getApiService(context)
                val response = api.getDashboardSummary()
                if (response.isSuccessful) {
                    summary = response.body()
                }
                val ordRes = api.getOrders()
                if (ordRes.isSuccessful && ordRes.body() != null) {
                    liveOrders = ordRes.body()!!
                }
            } catch (_: Exception) {
            } finally {
                isLoading = false
            }
        }
    }

    LaunchedEffect(Unit) { loadData() }

    LaunchedEffect(Unit) {
        OrderAlerts.newOrders.collect { loadData() }
    }

    fun handleQuickAdvance(order: Order, nextStatus: String) {
        if (busyOrderId != null) return
        busyOrderId = order.id
        scope.launch {
            try {
                val api = RetrofitClient.getApiService(context)
                val res = api.updateOrderStatus(order.id, UpdateOrderStatusRequest(nextStatus))
                if (res.isSuccessful) {
                    Toast.makeText(context, "Status ${order.orderNumber} diperbarui", Toast.LENGTH_SHORT).show()
                    loadData()
                }
            } catch (_: Exception) {
            } finally {
                busyOrderId = null
            }
        }
    }

    fun handleQuickConfirmPay(order: Order) {
        if (busyOrderId != null) return
        busyOrderId = order.id
        scope.launch {
            try {
                val api = RetrofitClient.getApiService(context)
                val res = api.confirmPayment(ConfirmPaymentRequest(order.id))
                if (res.isSuccessful) {
                    Toast.makeText(context, "${order.orderNumber} LUNAS & masuk dapur", Toast.LENGTH_SHORT).show()
                    loadData()
                }
            } catch (_: Exception) {
            } finally {
                busyOrderId = null
            }
        }
    }

    val unpaidCount = liveOrders.count { it.orderStatus == "MENUNGGU_PEMBAYARAN" }
        .takeIf { liveOrders.isNotEmpty() } ?: (summary?.pendingPaymentsCount ?: 0)
    val queueCount = liveOrders.count { it.orderStatus == "MENUNGGU_DIPROSES" }
    val cookingCount = liveOrders.count { it.orderStatus == "DIPROSES" }
    val readyCount = liveOrders.count { it.orderStatus == "SIAP_DISAJIKAN" }

    val urgentOrders = remember(liveOrders) {
        val priority = mapOf(
            "SIAP_DISAJIKAN" to 0,
            "MENUNGGU_PEMBAYARAN" to 1,
            "MENUNGGU_DIPROSES" to 2,
            "DIPROSES" to 3
        )
        liveOrders
            .filter { it.orderStatus in priority }
            .sortedBy { priority[it.orderStatus] ?: 9 }
            .take(4)
    }

    val revenue = summary?.todayRevenue ?: 0
    val txCount = summary?.todayTransactionCount ?: 0
    val completedCount = summary?.completedOrdersTodayCount ?: 0
    val avgTicket = if (txCount > 0) revenue / txCount else 0
    val shiftGreeting = remember { buildShiftGreeting() }
    val displayName = friendlyUserName(user?.name)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Nasi100)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Bright Editorial Shift Pulse Card
        AromaCard(
            modifier = Modifier.fillMaxWidth(),
            containerColor = PlateWhite,
            borderColor = Nasi200,
            cornerRadius = 18.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "$shiftGreeting · $displayName".uppercase(),
                            style = AromaType.overline,
                            color = Arang500
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = formatRupiah(revenue),
                            style = AromaType.ledgerAmount,
                            color = Arang900,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Omzet lunas hari ini",
                            style = MaterialTheme.typography.bodySmall,
                            color = Arang500
                        )
                    }

                    Surface(
                        onClick = { if (!isLoading) loadData() },
                        modifier = Modifier.size(40.dp),
                        shape = CircleShape,
                        color = Nasi50,
                        border = BorderStroke(1.dp, Nasi200)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    color = Sambal600,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    Icons.Default.Refresh,
                                    contentDescription = "Muat ulang",
                                    tint = Arang700,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                // Subtle 3-Metric Shift Ledger Strip
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = AromaShapes.Ticket,
                    color = Nasi50,
                    border = BorderStroke(1.dp, Nasi200)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min)
                            .padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ShiftStatCell(
                            label = "Transaksi",
                            value = txCount.toString(),
                            modifier = Modifier.weight(1f)
                        )
                        VerticalDivider(color = Nasi200, modifier = Modifier.fillMaxHeight(0.75f))
                        ShiftStatCell(
                            label = "Selesai",
                            value = completedCount.toString(),
                            modifier = Modifier.weight(1f)
                        )
                        VerticalDivider(color = Nasi200, modifier = Modifier.fillMaxHeight(0.75f))
                        ShiftStatCell(
                            label = "Rata-rata",
                            value = if (avgTicket > 0) "${avgTicket / 1000}rb" else "-",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Action Row: Primary POS + Quick Expense Shortcut
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { onNavigateTo("cashier_order") },
                        modifier = Modifier
                            .weight(1.1f)
                            .height(48.dp),
                        shape = AromaShapes.Pill,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Sambal600,
                            contentColor = PlateWhite
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                Icons.Default.Add,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Pesanan",
                                style = MaterialTheme.typography.labelLarge,
                                fontSize = 13.sp,
                                maxLines = 1
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = { onNavigateTo("expenses") },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = AromaShapes.Pill,
                        border = BorderStroke(1.dp, Nasi300),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = PlateWhite,
                            contentColor = Arang900
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                Icons.Outlined.Receipt,
                                contentDescription = null,
                                tint = Arang700,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Catat Biaya",
                                style = MaterialTheme.typography.labelLarge,
                                fontSize = 12.sp,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // 2. Single-Row Calm Kitchen Pipeline Strip (Zero Multi-Color Clutter)
        AromaCard(
            modifier = Modifier.fillMaxWidth(),
            containerColor = PlateWhite,
            borderColor = Nasi200,
            cornerRadius = 16.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .padding(vertical = 14.dp, horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PipelineSegment(
                    label = "Bayar",
                    count = unpaidCount,
                    dotColor = Kremes400,
                    onClick = { onNavigateTo("orders:MENUNGGU_PEMBAYARAN") },
                    modifier = Modifier.weight(1f)
                )
                VerticalDivider(color = Nasi200, modifier = Modifier.fillMaxHeight(0.7f))
                PipelineSegment(
                    label = "Antre",
                    count = queueCount,
                    dotColor = Blirik600,
                    onClick = { onNavigateTo("orders:MENUNGGU_DIPROSES") },
                    modifier = Modifier.weight(1f)
                )
                VerticalDivider(color = Nasi200, modifier = Modifier.fillMaxHeight(0.7f))
                PipelineSegment(
                    label = "Goreng",
                    count = cookingCount,
                    dotColor = Sambal600,
                    onClick = { onNavigateTo("orders:DIPROSES") },
                    modifier = Modifier.weight(1f)
                )
                VerticalDivider(color = Nasi200, modifier = Modifier.fillMaxHeight(0.7f))
                PipelineSegment(
                    label = "Siap",
                    count = readyCount,
                    dotColor = Daun600,
                    onClick = { onNavigateTo("orders:SIAP_DISAJIKAN") },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 3. Live Rush-Hour Action Feed (One-Tap Triage right from Operations Hub)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            AromaSectionHeader(
                overline = "ANTREAN PRIORITAS",
                title = "Perlu tindakan sekarang",
                trailing = {
                    TextButton(onClick = { onNavigateTo("orders") }) {
                        Text(
                            text = "Semua tiket",
                            fontFamily = PlusJakartaFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = Sambal600
                        )
                    }
                }
            )

            if (urgentOrders.isEmpty()) {
                AromaCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = PlateWhite,
                    borderColor = Nasi200,
                    cornerRadius = 16.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(44.dp),
                            shape = CircleShape,
                            color = Daun100
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = Daun600,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Dapur sedang santai",
                                style = MaterialTheme.typography.titleSmall,
                                color = Arang900
                            )
                            Text(
                                text = "Semua pesanan aktif sudah tertangani. Siap menerima pesanan baru.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Arang500
                            )
                        }
                    }
                }
            } else {
                urgentOrders.forEach { order ->
                    UrgentOrderActionCard(
                        order = order,
                        isBusy = busyOrderId == order.id,
                        onOpenOrders = { onNavigateTo("orders:${order.orderStatus}") },
                        onQuickConfirmPay = { handleQuickConfirmPay(order) },
                        onQuickAdvance = { next -> handleQuickAdvance(order, next) }
                    )
                }
            }
        }

        // 4. Clean Monochrome Owner Shortcuts Rail
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            AromaSectionHeader(
                overline = "AKSES CEPAT",
                title = "Kelola warung"
            )

            val shortcuts = listOf(
                Triple("Menu", Icons.Outlined.RestaurantMenu, "products"),
                Triple("Meja & QR", Icons.Outlined.QrCode, "tables"),
                Triple("Laporan Kas", Icons.Outlined.Assessment, "reports"),
                Triple("Biaya", Icons.Outlined.MoneyOff, "expenses"),
                Triple("Kategori", Icons.Outlined.Category, "categories")
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(shortcuts) { (label, icon, route) ->
                    Surface(
                        onClick = { onNavigateTo(route) },
                        shape = AromaShapes.Panel,
                        color = PlateWhite,
                        border = BorderStroke(1.dp, Nasi200)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = Arang700,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Arang900
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))
    }
}

@Composable
private fun ShiftStatCell(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = AromaType.statCount,
            fontSize = 15.sp,
            color = Arang900,
            maxLines = 1
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            fontSize = 11.sp,
            color = Arang500,
            maxLines = 1
        )
    }
}

@Composable
private fun PipelineSegment(
    label: String,
    count: Int,
    dotColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .background(if (count > 0) dotColor else Nasi300, CircleShape)
            )
            Text(
                text = count.toString(),
                style = AromaType.statCount,
                fontSize = 19.sp,
                color = if (count > 0) Arang900 else Arang400
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = Arang500,
            maxLines = 1
        )
    }
}

@Composable
private fun UrgentOrderActionCard(
    order: Order,
    isBusy: Boolean,
    onOpenOrders: () -> Unit,
    onQuickConfirmPay: () -> Unit,
    onQuickAdvance: (String) -> Unit
) {
    val visual = orderStatusVisual(order.orderStatus)
    val summaryText = order.orderDetails.joinToString(", ") { "${it.quantity}× ${it.productName}" }
    val contextLabel = if (order.orderType == "DINE_IN") {
        formatTableDisplay(order.table?.tableNumber)
    } else {
        "Bawa pulang"
    }

    AromaTicketCard(
        modifier = Modifier.fillMaxWidth(),
        spineColor = visual.spine,
        onClick = onOpenOrders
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = order.orderNumber,
                        style = AromaType.ticket,
                        fontSize = 13.sp,
                        color = Arang900,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    AromaStatusBadge(visual = visual, showDot = true)
                }
                OrderAgeBadge(createdAt = order.createdAt, isActive = true)
            }

            Text(
                text = "${order.customerName?.takeIf { it.isNotBlank() } ?: "Pelanggan"} · $contextLabel",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = Arang700
            )

            Text(
                text = summaryText,
                style = MaterialTheme.typography.bodyMedium,
                color = Arang500,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = formatRupiah(order.total),
                    style = AromaType.price,
                    color = Arang900
                )

                val (btnLabel, btnColor, onAction) = when {
                    order.orderStatus == "MENUNGGU_PEMBAYARAN" -> Triple(
                        "Terima bayar",
                        Daun600,
                        onQuickConfirmPay
                    )
                    order.orderStatus == "MENUNGGU_DIPROSES" -> Triple(
                        "Mulai goreng",
                        Sambal600,
                        { onQuickAdvance("DIPROSES") }
                    )
                    order.orderStatus == "DIPROSES" -> Triple(
                        "Siap saji",
                        Daun600,
                        { onQuickAdvance("SIAP_DISAJIKAN") }
                    )
                    else -> Triple(
                        "Tandai selesai",
                        Arang900,
                        { onQuickAdvance("SELESAI") }
                    )
                }

                Button(
                    onClick = onAction,
                    enabled = !isBusy,
                    modifier = Modifier.height(38.dp),
                    shape = AromaShapes.Pill,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = btnColor,
                        contentColor = PlateWhite
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(14.dp),
                            color = PlateWhite,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(btnLabel, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun buildShiftGreeting(): String {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when (hour) {
        in 4..10 -> "Shift Pagi"
        in 11..14 -> "Shift Siang"
        in 15..18 -> "Shift Sore"
        else -> "Shift Malam"
    }
}
