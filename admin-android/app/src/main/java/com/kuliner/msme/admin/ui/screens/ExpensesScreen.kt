package com.kuliner.msme.admin.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.outlined.MoneyOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kuliner.msme.admin.data.api.RetrofitClient
import com.kuliner.msme.admin.data.model.CreateExpenseRequest
import com.kuliner.msme.admin.data.model.Expense
import com.kuliner.msme.admin.ui.components.*
import com.kuliner.msme.admin.ui.theme.*
import kotlinx.coroutines.launch

private val EXPENSE_QUICK_CATEGORIES = listOf(
    "Bahan Baku",
    "Minyak & Gas",
    "Kemasan",
    "Operasional",
    "Lainnya"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpensesScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var expenses by remember { mutableStateOf<List<Expense>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var isSheetVisible by remember { mutableStateOf(false) }

    fun loadData() {
        isLoading = true
        scope.launch {
            try {
                val api = RetrofitClient.getApiService(context)
                val res = api.getExpenses()
                if (res.isSuccessful && res.body() != null) {
                    expenses = res.body()!!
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
                val res = api.deleteExpense(id)
                if (res.isSuccessful) {
                    Toast.makeText(context, "Catatan biaya dihapus", Toast.LENGTH_SHORT).show()
                    loadData()
                } else {
                    Toast.makeText(context, "Gagal menghapus biaya", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val totalExpense = expenses.sumOf { it.amount }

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
            Spacer(Modifier.height(14.dp))

            // Bright Paper Expense Summary Card (replaces heavy dark card)
            AromaCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp),
                containerColor = PlateWhite,
                borderColor = Nasi200,
                cornerRadius = 16.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = "TOTAL BIAYA TERCATAT",
                            style = AromaType.overline,
                            color = Arang500
                        )
                        Text(
                            text = formatRupiah(totalExpense),
                            style = AromaType.totalAmount,
                            fontSize = 28.sp,
                            lineHeight = 32.sp,
                            color = Arang900
                        )
                        Text(
                            text = "${expenses.size} catatan belanja & operasional",
                            style = MaterialTheme.typography.bodySmall,
                            color = Arang500
                        )
                    }

                    Surface(
                        modifier = Modifier.size(44.dp),
                        shape = CircleShape,
                        color = Cabai100,
                        border = BorderStroke(1.dp, Cabai200)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Outlined.MoneyOff,
                                contentDescription = null,
                                tint = Cabai800,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            if (isLoading) {
                AromaLoadingState(message = "Memuat catatan biaya...")
            } else if (expenses.isEmpty()) {
                AromaEmptyState(
                    icon = Icons.Outlined.MoneyOff,
                    title = "Belum ada biaya dicatat",
                    subtitle = "Catat belanja ayam, rempah, minyak, atau gas supaya laporan kas selalu akurat."
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(expenses, key = { it.id }) { exp ->
                        AromaTicketCard(
                            modifier = Modifier.fillMaxWidth(),
                            spineColor = Cabai800
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        AromaTag(label = exp.category.uppercase())
                                        Text(
                                            text = exp.date.take(10),
                                            style = MaterialTheme.typography.bodySmall,
                                            fontSize = 11.sp,
                                            color = Arang500
                                        )
                                    }

                                    Text(
                                        text = exp.description,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Arang900
                                    )

                                    Text(
                                        text = formatRupiah(exp.amount),
                                        style = AromaType.price,
                                        fontSize = 15.sp,
                                        color = Cabai800
                                    )
                                }

                                Spacer(Modifier.width(8.dp))

                                Surface(
                                    onClick = { handleDelete(exp.id) },
                                    modifier = Modifier.size(36.dp),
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
                    item { Spacer(Modifier.height(10.dp)) }
                }
            }
        }

        Button(
            onClick = { isSheetVisible = true },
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
            Text("Catat biaya baru", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
    }

    // Bright Add-Expense BottomSheet with 1-Tap Quick Category Chips
    if (isSheetVisible) {
        var description by remember { mutableStateOf("") }
        var amountStr by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("Bahan Baku") }

        ModalBottomSheet(
            onDismissRequest = { isSheetVisible = false },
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
                    Text("PENGELUARAN WARUNG", style = AromaType.overline, color = Sambal600)
                    Text(
                        text = "Catat biaya baru",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Arang900
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("KATEGORI CEPAT", style = AromaType.overline, color = Arang500)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(EXPENSE_QUICK_CATEGORIES) { cat ->
                            AromaFilterPill(
                                label = cat,
                                selected = category.equals(cat, ignoreCase = true),
                                onClick = { category = cat }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Keterangan belanja / biaya") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = AromaShapes.Ticket,
                    colors = aromaTextFieldColors()
                )
                OutlinedTextField(
                    value = amountStr,
                    onValueChange = { amountStr = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Nominal (Rp)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    shape = AromaShapes.Ticket,
                    colors = aromaTextFieldColors()
                )

                Button(
                    onClick = {
                        val amt = amountStr.toIntOrNull() ?: 0
                        if (description.isNotBlank() && amt > 0) {
                            scope.launch {
                                val api = RetrofitClient.getApiService(context)
                                val res = api.createExpense(
                                    CreateExpenseRequest(description.trim(), amt, category.trim())
                                )
                                if (res.isSuccessful) {
                                    Toast.makeText(context, "Biaya dicatat", Toast.LENGTH_SHORT).show()
                                    isSheetVisible = false
                                    loadData()
                                } else {
                                    Toast.makeText(context, "Gagal mencatat biaya", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(AromaDimens.PrimaryCtaHeight),
                    shape = AromaShapes.Pill,
                    colors = ButtonDefaults.buttonColors(containerColor = Sambal600, contentColor = PlateWhite),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                ) {
                    Text("Simpan catatan biaya", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            }
        }
    }
}
