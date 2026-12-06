package com.kuliner.msme.admin.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kuliner.msme.admin.data.api.RetrofitClient
import com.kuliner.msme.admin.data.model.FinancialReport
import com.kuliner.msme.admin.ui.components.*
import com.kuliner.msme.admin.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun ReportsScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var period by remember { mutableStateOf("daily") } // "daily" or "monthly"
    var report by remember { mutableStateOf<FinancialReport?>(null) }
    var isLoading by remember { mutableStateOf(true) }

    fun loadData() {
        isLoading = true
        scope.launch {
            try {
                val api = RetrofitClient.getApiService(context)
                val res = api.getFinancialReport(period = period)
                if (res.isSuccessful && res.body() != null) {
                    report = res.body()!!
                }
            } catch (_: Exception) {
            } finally {
                isLoading = false
            }
        }
    }

    LaunchedEffect(period) { loadData() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Nasi100)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Period Switcher + Refresh
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AromaSegmentedControl(
                options = listOf(
                    "Hari ini" to null,
                    "Bulan ini" to null
                ),
                selectedIndex = if (period == "daily") 0 else 1,
                onSelect = { index ->
                    period = if (index == 0) "daily" else "monthly"
                },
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

        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp),
                contentAlignment = Alignment.Center
            ) {
                AromaLoadingState(message = "Menghitung laporan kas...")
            }
        } else if (report == null) {
            AromaEmptyState(
                icon = Icons.Outlined.Assessment,
                title = "Laporan belum tersedia",
                subtitle = "Ketuk muat ulang untuk mengambil ringkasan kas terbaru."
            )
        } else {
            val r = report!!
            val isNegative = r.operatingSurplus < 0

            // Bright Executive Surplus Card (zero heavy charcoal block!)
            AromaCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = PlateWhite,
                borderColor = Nasi200,
                cornerRadius = 18.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "SURPLUS OPERASIONAL",
                            style = AromaType.overline,
                            color = Arang500
                        )
                        AromaTag(
                            label = if (r.period == "daily") "HARI INI" else "BULAN INI",
                            backgroundColor = Sambal50,
                            textColor = Sambal700,
                            borderColor = Sambal200
                        )
                    }

                    Text(
                        text = formatRupiah(r.operatingSurplus),
                        style = AromaType.totalAmount,
                        fontSize = 32.sp,
                        lineHeight = 36.sp,
                        color = if (isNegative) Cabai800 else Arang900
                    )

                    Text(
                        text = r.note,
                        style = MaterialTheme.typography.bodySmall,
                        color = Arang500,
                        lineHeight = 18.sp
                    )
                }
            }

            // Proportional Cashflow Bar Card
            val totalFlow = (r.totalRevenue + r.totalExpenses).coerceAtLeast(1)
            val revenueWeight = (r.totalRevenue.toFloat() / totalFlow.toFloat()).coerceIn(0f, 1f)
            val expenseWeight = (r.totalExpenses.toFloat() / totalFlow.toFloat()).coerceIn(0f, 1f)

            AromaCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = PlateWhite,
                borderColor = Nasi200,
                cornerRadius = 16.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "RINGKASAN ARUS KAS",
                        style = AromaType.overline,
                        color = Arang500
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(Nasi200)
                    ) {
                        if (r.totalRevenue > 0) {
                            Box(
                                modifier = Modifier
                                    .weight(revenueWeight.coerceAtLeast(0.02f))
                                    .fillMaxHeight()
                                    .background(Daun600)
                            )
                        }
                        if (r.totalExpenses > 0) {
                            Box(
                                modifier = Modifier
                                    .weight(expenseWeight.coerceAtLeast(0.02f))
                                    .fillMaxHeight()
                                    .background(Cabai800)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.TrendingUp,
                                    contentDescription = null,
                                    tint = Daun600,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "Omzet lunas",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Arang500
                                )
                            }
                            Text(
                                text = formatRupiah(r.totalRevenue),
                                style = AromaType.price,
                                fontSize = 16.sp,
                                color = Arang900,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${r.transactionCount} transaksi",
                                style = MaterialTheme.typography.bodySmall,
                                color = Arang700
                            )
                        }

                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .fillMaxHeight()
                                .background(Nasi200)
                        )

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.TrendingDown,
                                    contentDescription = null,
                                    tint = Cabai800,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "Pengeluaran",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Arang500
                                )
                            }
                            Text(
                                text = formatRupiah(r.totalExpenses),
                                style = AromaType.price,
                                fontSize = 16.sp,
                                color = Cabai800,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${r.expenses.size} catatan biaya",
                                style = MaterialTheme.typography.bodySmall,
                                color = Arang700
                            )
                        }
                    }
                }
            }

            if (r.expenses.isNotEmpty()) {
                AromaSectionHeader(
                    overline = "RINCIAN BIAYA",
                    title = "Pengeluaran periode ini",
                    subtitle = "${r.expenses.size} pos biaya tercatat"
                )

                AromaCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = PlateWhite,
                    borderColor = Nasi200,
                    cornerRadius = 16.dp
                ) {
                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                        r.expenses.forEachIndexed { idx, exp ->
                            if (idx > 0) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    color = Nasi200
                                )
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = exp.description,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Arang900
                                    )
                                    Text(
                                        text = "${exp.category} · ${exp.date.take(10)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontSize = 11.sp,
                                        color = Arang500
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = formatRupiah(exp.amount),
                                    style = AromaType.price,
                                    fontSize = 13.sp,
                                    color = Cabai800
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
