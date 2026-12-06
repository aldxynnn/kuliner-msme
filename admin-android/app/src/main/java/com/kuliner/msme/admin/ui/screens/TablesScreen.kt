package com.kuliner.msme.admin.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.QrCode
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.kuliner.msme.admin.data.api.RetrofitClient
import com.kuliner.msme.admin.data.model.CreateTableRequest
import com.kuliner.msme.admin.data.model.Table
import com.kuliner.msme.admin.data.model.formatTableQrUrl
import com.kuliner.msme.admin.ui.components.*
import com.kuliner.msme.admin.ui.theme.*
import com.kuliner.msme.admin.ui.util.TableQrPrinter
import kotlinx.coroutines.launch

@Composable
fun TablesScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var tables by remember { mutableStateOf<List<Table>>(emptyList()) }
    var occupiedTableIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var isLoading by remember { mutableStateOf(true) }
    var isDialogVisible by remember { mutableStateOf(false) }
    var selectedQrTable by remember { mutableStateOf<Table?>(null) }

    fun loadData() {
        isLoading = true
        scope.launch {
            try {
                val api = RetrofitClient.getApiService(context)
                val res = api.getTables()
                if (res.isSuccessful && res.body() != null) {
                    tables = res.body()!!
                }
                val ordersRes = api.getOrders()
                if (ordersRes.isSuccessful && ordersRes.body() != null) {
                    val activeStatuses = setOf(
                        "MENUNGGU_PEMBAYARAN",
                        "MENUNGGU_DIPROSES",
                        "DIPROSES",
                        "SIAP_DISAJIKAN"
                    )
                    occupiedTableIds = ordersRes.body()!!
                        .filter { it.orderType == "DINE_IN" && it.orderStatus in activeStatuses }
                        .mapNotNull { it.tableId ?: it.table?.id }
                        .toSet()
                }
            } catch (_: Exception) {
            } finally {
                isLoading = false
            }
        }
    }

    LaunchedEffect(Unit) { loadData() }

    fun handleDelete(id: String) {
        scope.launch {
            try {
                val api = RetrofitClient.getApiService(context)
                val res = api.deleteTable(id)
                if (res.isSuccessful) {
                    Toast.makeText(context, "Meja dihapus", Toast.LENGTH_SHORT).show()
                    loadData()
                } else {
                    Toast.makeText(context, "Gagal menghapus meja", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Nasi100)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 76.dp)
        ) {
            if (isLoading) {
                AromaLoadingState(message = "Memuat daftar meja...")
            } else if (tables.isEmpty()) {
                AromaEmptyState(
                    icon = Icons.Outlined.QrCode,
                    title = "Belum ada meja",
                    subtitle = "Tambahkan nomor meja untuk membuat kode QR pesan mandiri pelanggan."
                )
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 160.dp),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(tables, key = { it.id }) { table ->
                        val isOccupied = table.id in occupiedTableIds
                        AromaTicketCard(
                            modifier = Modifier.fillMaxWidth(),
                            spineColor = when {
                                isOccupied -> Sambal600
                                table.isAvailable -> Daun600
                                else -> Arang400
                            }
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(7.dp)
                                                .background(
                                                    when {
                                                        isOccupied -> Sambal600
                                                        table.isAvailable -> Daun600
                                                        else -> Arang400
                                                    },
                                                    CircleShape
                                                )
                                        )
                                        Text(
                                            text = when {
                                                isOccupied -> "TERISI"
                                                table.isAvailable -> "KOSONG"
                                                else -> "NONAKTIF"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = when {
                                                isOccupied -> Sambal600
                                                table.isAvailable -> Daun600
                                                else -> Arang500
                                            }
                                        )
                                    }

                                    Icon(
                                        Icons.Outlined.QrCode,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                        tint = Arang500
                                    )
                                }

                                Spacer(Modifier.height(14.dp))

                                Text(
                                    text = formatTableDisplay(table.tableNumber),
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = Arang900,
                                    textAlign = TextAlign.Center
                                )

                                Spacer(Modifier.height(14.dp))
                                AromaDashedDivider()
                                Spacer(Modifier.height(12.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedButton(
                                        onClick = { selectedQrTable = table },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(38.dp),
                                        shape = AromaShapes.Pill,
                                        border = BorderStroke(1.dp, Nasi200),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            containerColor = Nasi50,
                                            contentColor = Arang900
                                        ),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                                    ) {
                                        Text("Lihat QR", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }

                                    Surface(
                                        onClick = { handleDelete(table.id) },
                                        modifier = Modifier.size(38.dp),
                                        shape = CircleShape,
                                        color = Cabai100,
                                        border = BorderStroke(1.dp, Cabai200)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                Icons.Default.DeleteOutline,
                                                contentDescription = "Hapus",
                                                tint = Cabai800,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Button(
            onClick = { isDialogVisible = true },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 12.dp)
                .height(AromaDimens.PrimaryCtaHeight),
            shape = AromaShapes.Pill,
            colors = ButtonDefaults.buttonColors(containerColor = Sambal600, contentColor = PlateWhite),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Tambah meja baru", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
    }

    if (isDialogVisible) {
        var tableNum by remember { mutableStateOf("Meja ${tables.size + 1}") }

        AlertDialog(
            onDismissRequest = { isDialogVisible = false },
            containerColor = PlateWhite,
            shape = AromaShapes.Panel,
            title = {
                Text(
                    text = "Tambah meja baru",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Arang900
                )
            },
            text = {
                OutlinedTextField(
                    value = tableNum,
                    onValueChange = { tableNum = it },
                    label = { Text("Nomor / nama meja") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = AromaShapes.Ticket,
                    colors = aromaTextFieldColors()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (tableNum.isNotBlank()) {
                            scope.launch {
                                val api = RetrofitClient.getApiService(context)
                                val res = api.createTable(CreateTableRequest(tableNum.trim()))
                                if (res.isSuccessful) {
                                    Toast.makeText(context, "Meja ditambahkan", Toast.LENGTH_SHORT).show()
                                    isDialogVisible = false
                                    loadData()
                                } else {
                                    Toast.makeText(context, "Gagal menambah meja", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    },
                    shape = AromaShapes.Pill,
                    colors = ButtonDefaults.buttonColors(containerColor = Sambal600, contentColor = PlateWhite)
                ) {
                    Text("Simpan", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { isDialogVisible = false }) {
                    Text("Batal", fontWeight = FontWeight.Bold, color = Arang700)
                }
            }
        )
    }

    if (selectedQrTable != null) {
        val table = selectedQrTable!!
        val tableLabel = formatTableDisplay(table.tableNumber)
        val formattedQrUrl = formatTableQrUrl(table.qrCode, table.tableNumber)
        val qrImageUrl = "https://api.qrserver.com/v1/create-qr-code/?size=360x360&margin=1&ecc=M&data=${Uri.encode(formattedQrUrl)}"
        var isPrinting by remember(table.id) { mutableStateOf(false) }
        var isSaving by remember(table.id) { mutableStateOf(false) }

        fun runPrintQr() {
            if (isPrinting) return
            isPrinting = true
            scope.launch {
                try {
                    val qrBitmap = TableQrPrinter.fetchQrBitmap(context, formattedQrUrl)
                    if (qrBitmap == null) {
                        Toast.makeText(
                            context,
                            "Gagal memuat gambar QR. Periksa koneksi internet.",
                            Toast.LENGTH_SHORT
                        ).show()
                    } else {
                        val started = TableQrPrinter.printTableQr(
                            context = context,
                            tableLabel = tableLabel,
                            qrUrl = formattedQrUrl,
                            qrBitmap = qrBitmap
                        )
                        if (!started) {
                            Toast.makeText(
                                context,
                                "Layanan cetak tidak tersedia pada perangkat ini",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                } catch (e: Exception) {
                    Toast.makeText(context, "Gagal mencetak QR: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                } finally {
                    isPrinting = false
                }
            }
        }

        fun runSaveOrShare(shareAfterSave: Boolean) {
            if (isSaving) return
            isSaving = true
            scope.launch {
                try {
                    val qrBitmap = TableQrPrinter.fetchQrBitmap(context, formattedQrUrl)
                    if (qrBitmap == null) {
                        Toast.makeText(
                            context,
                            "Gagal memuat gambar QR. Periksa koneksi internet.",
                            Toast.LENGTH_SHORT
                        ).show()
                    } else {
                        val savedUri = TableQrPrinter.saveTableQrImage(
                            context = context,
                            tableLabel = tableLabel,
                            qrUrl = formattedQrUrl,
                            qrBitmap = qrBitmap
                        )
                        if (shareAfterSave) {
                            TableQrPrinter.shareTableQr(context, tableLabel, formattedQrUrl, savedUri)
                        } else if (savedUri != null) {
                            Toast.makeText(
                                context,
                                "Kartu QR $tableLabel disimpan ke Galeri (Pictures/Aroma POS)",
                                Toast.LENGTH_LONG
                            ).show()
                        } else {
                            Toast.makeText(context, "Gagal menyimpan gambar QR", Toast.LENGTH_SHORT).show()
                        }
                    }
                } catch (e: Exception) {
                    Toast.makeText(context, "Gagal memproses QR: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                } finally {
                    isSaving = false
                }
            }
        }

        Dialog(onDismissRequest = { selectedQrTable = null }) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = AromaShapes.Panel,
                color = PlateWhite,
                border = BorderStroke(1.dp, Nasi200)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Header row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "KARTU QR MEJA",
                            style = AromaType.overline,
                            color = Sambal600
                        )
                        Surface(
                            onClick = { selectedQrTable = null },
                            modifier = Modifier.size(34.dp),
                            shape = CircleShape,
                            color = Nasi50,
                            border = BorderStroke(1.dp, Nasi200)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "Tutup",
                                    tint = Arang900,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    // Branded Table-Tent Preview Card
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = AromaShapes.Panel,
                        color = Nasi50,
                        border = BorderStroke(1.dp, Nasi200)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            AromaBrandLockup(
                                variant = BrandVariant.LIGHT,
                                markSize = 30.dp,
                                showSubtitle = true
                            )

                            Surface(
                                shape = AromaShapes.Pill,
                                color = Sambal600
                            ) {
                                Text(
                                    text = tableLabel,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PlateWhite,
                                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp)
                                )
                            }

                            Surface(
                                modifier = Modifier.size(188.dp),
                                shape = AromaShapes.Panel,
                                color = PlateWhite,
                                border = BorderStroke(1.dp, Nasi200)
                            ) {
                                AsyncImage(
                                    model = qrImageUrl,
                                    contentDescription = "Kode QR $tableLabel",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(12.dp)
                                )
                            }

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "Pindai untuk Pesan",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Arang900
                                )
                                Text(
                                    text = "Arahkan kamera HP untuk melihat menu & pesan langsung dari meja.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Arang500,
                                    textAlign = TextAlign.Center
                                )
                            }

                            Text(
                                text = formattedQrUrl.removePrefix("https://"),
                                style = MaterialTheme.typography.labelSmall,
                                color = Kremes700,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    // Action Buttons: Primary Cetak QR + Simpan & Bagikan
                    Button(
                        onClick = { runPrintQr() },
                        enabled = !isPrinting && !isSaving,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = AromaShapes.Pill,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Sambal600,
                            contentColor = PlateWhite
                        ),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                    ) {
                        if (isPrinting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = PlateWhite,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Cetak QR", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { runSaveOrShare(shareAfterSave = false) },
                            enabled = !isPrinting && !isSaving,
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp),
                            shape = AromaShapes.Pill,
                            border = BorderStroke(1.dp, Nasi300),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = PlateWhite,
                                contentColor = Arang900
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp)
                        ) {
                            Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Simpan", fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1)
                        }

                        OutlinedButton(
                            onClick = { runSaveOrShare(shareAfterSave = true) },
                            enabled = !isPrinting && !isSaving,
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp),
                            shape = AromaShapes.Pill,
                            border = BorderStroke(1.dp, Nasi300),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = PlateWhite,
                                contentColor = Arang900
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Bagikan", fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}
