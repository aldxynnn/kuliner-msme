package com.kuliner.msme.admin.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kuliner.msme.admin.data.api.RetrofitClient
import com.kuliner.msme.admin.data.model.Category
import com.kuliner.msme.admin.data.model.CreateCategoryRequest
import com.kuliner.msme.admin.ui.components.*
import com.kuliner.msme.admin.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun CategoriesScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var categories by remember { mutableStateOf<List<Category>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var isDialogVisible by remember { mutableStateOf(false) }
    var editingCategory by remember { mutableStateOf<Category?>(null) }

    fun loadData() {
        isLoading = true
        scope.launch {
            try {
                val api = RetrofitClient.getApiService(context)
                val res = api.getCategories()
                if (res.isSuccessful && res.body() != null) {
                    categories = res.body()!!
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
                val res = api.deleteCategory(id)
                if (res.isSuccessful) {
                    Toast.makeText(context, "Kategori dihapus", Toast.LENGTH_SHORT).show()
                    loadData()
                } else {
                    val err = res.errorBody()?.string() ?: res.message()
                    Toast.makeText(context, "Gagal menghapus: $err", Toast.LENGTH_LONG).show()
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
                AromaLoadingState(message = "Memuat kategori menu...")
            } else if (categories.isEmpty()) {
                AromaEmptyState(
                    icon = Icons.Outlined.Category,
                    title = "Belum ada kategori",
                    subtitle = "Susun kategori seperti Makanan, Minuman, dan Tambahan agar menu mudah dipindai."
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        AromaSectionHeader(
                            overline = "STRUKTUR MENU",
                            title = "${categories.size} Kategori aktif",
                            subtitle = "Kelompok hidangan di kasir dan web pelanggan"
                        )
                        Spacer(Modifier.height(4.dp))
                    }

                    itemsIndexed(categories, key = { _, c -> c.id }) { idx, category ->
                        AromaCard(
                            modifier = Modifier.fillMaxWidth(),
                            containerColor = PlateWhite,
                            borderColor = Nasi200,
                            cornerRadius = 14.dp
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    modifier = Modifier.size(40.dp),
                                    shape = CircleShape,
                                    color = Sambal50,
                                    border = BorderStroke(1.dp, Sambal200)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = (idx + 1).toString().padStart(2, '0'),
                                            style = AromaType.qty,
                                            color = Sambal600
                                        )
                                    }
                                }

                                Spacer(Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = category.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Arang900
                                    )
                                    if (!category.description.isNullOrBlank()) {
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            text = category.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Arang500
                                        )
                                    }
                                    if (category.count != null) {
                                        Spacer(Modifier.height(6.dp))
                                        AromaTag(
                                            label = "${category.count.products} SAJIAN",
                                            backgroundColor = Nasi50,
                                            textColor = Arang700,
                                            borderColor = Nasi200
                                        )
                                    }
                                }

                                Spacer(Modifier.width(8.dp))

                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Surface(
                                        onClick = {
                                            editingCategory = category
                                            isDialogVisible = true
                                        },
                                        modifier = Modifier.size(36.dp),
                                        shape = CircleShape,
                                        color = Nasi50,
                                        border = BorderStroke(1.dp, Nasi200)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Default.Edit, contentDescription = "Edit", tint = Arang700, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                    Surface(
                                        onClick = { handleDelete(category.id) },
                                        modifier = Modifier.size(36.dp),
                                        shape = CircleShape,
                                        color = Cabai100,
                                        border = BorderStroke(1.dp, Cabai200)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Default.DeleteOutline, contentDescription = "Hapus", tint = Cabai800, modifier = Modifier.size(16.dp))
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
            onClick = {
                editingCategory = null
                isDialogVisible = true
            },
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
            Text("Tambah kategori baru", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
    }

    if (isDialogVisible) {
        var name by remember(editingCategory) { mutableStateOf(editingCategory?.name ?: "") }
        var description by remember(editingCategory) { mutableStateOf(editingCategory?.description ?: "") }

        AlertDialog(
            onDismissRequest = { isDialogVisible = false },
            containerColor = PlateWhite,
            shape = AromaShapes.Panel,
            title = {
                Text(
                    text = if (editingCategory != null) "Edit kategori" else "Tambah kategori baru",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Arang900
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Nama kategori") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = AromaShapes.Ticket,
                        colors = aromaTextFieldColors()
                    )
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Catatan singkat (opsional)") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth(),
                        shape = AromaShapes.Ticket,
                        colors = aromaTextFieldColors()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (name.isNotBlank()) {
                            scope.launch {
                                val api = RetrofitClient.getApiService(context)
                                val req = CreateCategoryRequest(name.trim(), description.ifBlank { null })
                                val res = if (editingCategory != null) {
                                    api.updateCategory(editingCategory!!.id, req)
                                } else {
                                    api.createCategory(req)
                                }
                                if (res.isSuccessful) {
                                    Toast.makeText(context, "Kategori disimpan", Toast.LENGTH_SHORT).show()
                                    isDialogVisible = false
                                    loadData()
                                } else {
                                    Toast.makeText(context, "Gagal menyimpan kategori", Toast.LENGTH_SHORT).show()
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
}
