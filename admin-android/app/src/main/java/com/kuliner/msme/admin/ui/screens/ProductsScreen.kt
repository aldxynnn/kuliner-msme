package com.kuliner.msme.admin.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.RestaurantMenu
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
import com.kuliner.msme.admin.data.model.*
import com.kuliner.msme.admin.ui.components.*
import com.kuliner.msme.admin.ui.theme.*
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.io.FileOutputStream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductsScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var products by remember { mutableStateOf<List<Product>>(emptyList()) }
    var categories by remember { mutableStateOf<List<Category>>(emptyList()) }
    var selectedCategoryId by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(true) }

    var isSheetVisible by remember { mutableStateOf(false) }
    var editingProduct by remember { mutableStateOf<Product?>(null) }
    var isSortingMode by remember { mutableStateOf(false) }

    fun loadData() {
        isLoading = true
        scope.launch {
            try {
                val api = RetrofitClient.getApiService(context)
                val catRes = api.getCategories()
                val prodRes = api.getProducts(categoryId = selectedCategoryId)

                if (catRes.isSuccessful && catRes.body() != null) categories = catRes.body()!!
                if (prodRes.isSuccessful && prodRes.body() != null) products = prodRes.body()!!
            } catch (_: Exception) {
            } finally {
                isLoading = false
            }
        }
    }

    LaunchedEffect(selectedCategoryId) { loadData() }

    val displayedProducts = remember(products, searchQuery, isSortingMode) {
        if (isSortingMode || searchQuery.isBlank()) {
            products
        } else {
            products.filter { it.name.contains(searchQuery, ignoreCase = true) }
        }
    }

    fun handleToggleAvailability(productId: String, isAvailable: Boolean) {
        scope.launch {
            try {
                val api = RetrofitClient.getApiService(context)
                val res = api.toggleAvailability(productId, ToggleAvailabilityRequest(isAvailable))
                if (res.isSuccessful) {
                    Toast.makeText(context, "Stok menu diperbarui", Toast.LENGTH_SHORT).show()
                    loadData()
                } else {
                    val errorBody = res.errorBody()?.string() ?: res.message()
                    Toast.makeText(context, "Gagal ubah stok ($errorBody)", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        }
    }

    fun handleDeleteProduct(productId: String) {
        scope.launch {
            try {
                val api = RetrofitClient.getApiService(context)
                val res = api.deleteProduct(productId)
                if (res.isSuccessful) {
                    Toast.makeText(context, "Menu dihapus", Toast.LENGTH_SHORT).show()
                    loadData()
                } else {
                    val errorBody = res.errorBody()?.string() ?: res.message()
                    Toast.makeText(context, "Gagal hapus menu ($errorBody)", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        }
    }

    fun moveItem(index: Int, direction: Int) {
        val targetIndex = index + direction
        if (targetIndex in products.indices) {
            val mutableList = products.toMutableList()
            val item = mutableList.removeAt(index)
            mutableList.add(targetIndex, item)
            products = mutableList
        }
    }

    fun handleSaveOrder() {
        scope.launch {
            try {
                val api = RetrofitClient.getApiService(context)
                val res = api.reorderProducts(ReorderProductsRequest(products.map { it.id }))
                if (res.isSuccessful) {
                    Toast.makeText(context, "Urutan menu disimpan", Toast.LENGTH_SHORT).show()
                    isSortingMode = false
                    loadData()
                } else {
                    val code = res.code()
                    val errorBody = res.errorBody()?.string() ?: res.message()
                    Toast.makeText(context, "Gagal simpan urutan ($code): $errorBody", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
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
                .padding(bottom = if (!isSortingMode) 76.dp else 0.dp)
        ) {
            if (!isSortingMode) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text("Cari nama menu...", style = MaterialTheme.typography.bodySmall, color = Arang400)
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
                        .padding(start = 18.dp, end = 18.dp, top = 12.dp)
                )
            }

            // Category Filter Pills + Reorder Toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LazyRow(
                    modifier = Modifier.weight(1f),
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

                Surface(
                    onClick = { isSortingMode = !isSortingMode },
                    modifier = Modifier.defaultMinSize(minHeight = 38.dp),
                    shape = AromaShapes.Pill,
                    color = if (isSortingMode) Sambal600 else PlateWhite,
                    border = BorderStroke(1.dp, if (isSortingMode) Sambal600 else Nasi200)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.SwapVert,
                            contentDescription = "Urutkan",
                            tint = if (isSortingMode) PlateWhite else Arang700,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (isSortingMode) "Selesai" else "Urutkan",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSortingMode) PlateWhite else Arang700
                        )
                    }
                }
            }

            if (isSortingMode) {
                AromaCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp)
                        .padding(bottom = 10.dp),
                    containerColor = Kremes100,
                    borderColor = Kremes200,
                    cornerRadius = 14.dp
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Geser urutan tampil menu di web pelanggan menggunakan tombol naik/turun.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Arang900
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    isSortingMode = false
                                    loadData()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp),
                                shape = AromaShapes.Pill,
                                border = BorderStroke(1.dp, Nasi300),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = PlateWhite,
                                    contentColor = Arang900
                                )
                            ) {
                                Text("Batal", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = { handleSaveOrder() },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp),
                                shape = AromaShapes.Pill,
                                colors = ButtonDefaults.buttonColors(containerColor = Sambal600, contentColor = PlateWhite),
                                elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                            ) {
                                Text("Simpan urutan", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            if (isLoading) {
                AromaLoadingState(message = "Memuat katalog menu...")
            } else if (displayedProducts.isEmpty()) {
                AromaEmptyState(
                    icon = Icons.Outlined.RestaurantMenu,
                    title = "Belum ada menu",
                    subtitle = "Tambahkan hidangan baru agar langsung tampil di kasir dan web pelanggan."
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    itemsIndexed(displayedProducts, key = { _, p -> p.id }) { index, product ->
                        val imageUrl = getProductImageUrl(product.image)

                        AromaCard(
                            modifier = Modifier.fillMaxWidth(),
                            containerColor = PlateWhite,
                            borderColor = Nasi200,
                            cornerRadius = 14.dp
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                PlateImage(
                                    imageUrl = imageUrl,
                                    contentDescription = product.name,
                                    size = 62.dp,
                                    available = product.isAvailable
                                )

                                Spacer(Modifier.width(12.dp))

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = (product.category?.name ?: "Menu").uppercase(),
                                            style = AromaType.overline,
                                            color = Arang500
                                        )
                                        Text(
                                            text = "· ${if (product.isAvailable) "Tersedia" else "Habis"}",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (product.isAvailable) Daun600 else Cabai800
                                        )
                                    }

                                    Text(
                                        text = product.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Arang900,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )

                                    Text(
                                        text = formatRupiah(product.price),
                                        style = AromaType.price,
                                        fontSize = 13.sp,
                                        color = Arang700
                                    )
                                }

                                Spacer(Modifier.width(8.dp))

                                if (isSortingMode) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Surface(
                                            onClick = { if (index > 0) moveItem(index, -1) },
                                            enabled = index > 0,
                                            modifier = Modifier.size(40.dp),
                                            shape = CircleShape,
                                            color = if (index > 0) Sambal50 else Nasi100,
                                            border = BorderStroke(1.dp, if (index > 0) Sambal200 else Nasi200)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    Icons.Default.ArrowUpward,
                                                    contentDescription = "Naik",
                                                    tint = if (index > 0) Sambal600 else Arang400,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                        Surface(
                                            onClick = { if (index < products.size - 1) moveItem(index, 1) },
                                            enabled = index < products.size - 1,
                                            modifier = Modifier.size(40.dp),
                                            shape = CircleShape,
                                            color = if (index < products.size - 1) Sambal50 else Nasi100,
                                            border = BorderStroke(1.dp, if (index < products.size - 1) Sambal200 else Nasi200)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    Icons.Default.ArrowDownward,
                                                    contentDescription = "Turun",
                                                    tint = if (index < products.size - 1) Sambal600 else Arang400,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                } else {
                                    Column(
                                        horizontalAlignment = Alignment.End,
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Switch(
                                            checked = product.isAvailable,
                                            onCheckedChange = { handleToggleAvailability(product.id, it) },
                                            colors = SwitchDefaults.colors(
                                                checkedThumbColor = PlateWhite,
                                                checkedTrackColor = Daun600,
                                                uncheckedThumbColor = PlateWhite,
                                                uncheckedTrackColor = Nasi300,
                                                uncheckedBorderColor = Nasi300
                                            )
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Surface(
                                                onClick = {
                                                    editingProduct = product
                                                    isSheetVisible = true
                                                },
                                                modifier = Modifier.size(34.dp),
                                                shape = CircleShape,
                                                color = Nasi50,
                                                border = BorderStroke(1.dp, Nasi200)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        Icons.Default.Edit,
                                                        contentDescription = "Edit",
                                                        tint = Arang700,
                                                        modifier = Modifier.size(15.dp)
                                                    )
                                                }
                                            }
                                            Surface(
                                                onClick = { handleDeleteProduct(product.id) },
                                                modifier = Modifier.size(34.dp),
                                                shape = CircleShape,
                                                color = Cabai100,
                                                border = BorderStroke(1.dp, Cabai200)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        Icons.Default.DeleteOutline,
                                                        contentDescription = "Hapus",
                                                        tint = Cabai800,
                                                        modifier = Modifier.size(15.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    item { Spacer(Modifier.height(10.dp)) }
                }
            }
        }

        if (!isSortingMode) {
            Button(
                onClick = {
                    editingProduct = null
                    isSheetVisible = true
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
                Text("Tambah menu baru", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }
    }

    if (isSheetVisible) {
        var name by remember(editingProduct) { mutableStateOf(editingProduct?.name ?: "") }
        var description by remember(editingProduct) { mutableStateOf(editingProduct?.description ?: "") }
        var priceStr by remember(editingProduct) { mutableStateOf(editingProduct?.price?.toString() ?: "") }
        var categoryId by remember(editingProduct) {
            mutableStateOf(editingProduct?.categoryId ?: categories.firstOrNull()?.id ?: "")
        }
        var isAvailable by remember(editingProduct) { mutableStateOf(editingProduct?.isAvailable ?: true) }
        var imageUrl by remember(editingProduct) { mutableStateOf(editingProduct?.image ?: "") }
        var isUploadingPhoto by remember { mutableStateOf(false) }

        val photoPickerLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.GetContent()
        ) { uri: Uri? ->
            if (uri != null) {
                isUploadingPhoto = true
                scope.launch {
                    try {
                        val mimeType = context.contentResolver.getType(uri) ?: "image/jpeg"
                        val extension = when {
                            mimeType.contains("png") -> ".png"
                            mimeType.contains("webp") -> ".webp"
                            else -> ".jpg"
                        }
                        val file = File(context.cacheDir, "upload_product_${System.currentTimeMillis()}$extension")
                        context.contentResolver.openInputStream(uri)?.use { input ->
                            FileOutputStream(file).use { output -> input.copyTo(output) }
                        }

                        val reqFile = file.asRequestBody(mimeType.toMediaTypeOrNull())
                        val body = MultipartBody.Part.createFormData("file", file.name, reqFile)
                        val uploadRes = RetrofitClient.getApiService(context).uploadProductImage(body)
                        if (uploadRes.isSuccessful && uploadRes.body() != null) {
                            imageUrl = uploadRes.body()!!.imageUrl
                            Toast.makeText(context, "Foto piring diunggah", Toast.LENGTH_SHORT).show()
                        } else {
                            val errBody = uploadRes.errorBody()?.string() ?: uploadRes.message()
                            Toast.makeText(context, "Gagal unggah foto (${uploadRes.code()}): $errBody", Toast.LENGTH_LONG).show()
                        }
                    } catch (e: Exception) {
                        Toast.makeText(context, "Error unggah: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                    } finally {
                        isUploadingPhoto = false
                    }
                }
            }
        }

        ModalBottomSheet(
            onDismissRequest = { isSheetVisible = false },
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
                Column {
                    Text("KATALOG MENU", style = AromaType.overline, color = Sambal600)
                    Text(
                        text = if (editingProduct != null) "Edit menu" else "Tambah menu baru",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Arang900
                    )
                }

                // Bright Circular Plate Photo Picker
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = !isUploadingPhoto) { photoPickerLauncher.launch("image/*") },
                    shape = AromaShapes.Panel,
                    color = Nasi50,
                    border = BorderStroke(1.dp, Nasi200)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            PlateImage(
                                imageUrl = getProductImageUrl(imageUrl),
                                contentDescription = "Foto menu",
                                size = 76.dp
                            )
                            if (isUploadingPhoto) {
                                Surface(shape = CircleShape, color = PlateWhite.copy(alpha = 0.9f)) {
                                    CircularProgressIndicator(
                                        color = Sambal600,
                                        strokeWidth = 2.5.dp,
                                        modifier = Modifier
                                            .padding(10.dp)
                                            .size(20.dp)
                                    )
                                }
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (imageUrl.isBlank()) "Tambah foto piring" else "Ganti foto piring",
                                style = MaterialTheme.typography.titleSmall,
                                color = Arang900
                            )
                            Text(
                                text = "Ketuk untuk memilih gambar dari galeri perangkat.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Arang500
                            )
                        }
                        Icon(Icons.Default.AddAPhoto, contentDescription = null, tint = Sambal600, modifier = Modifier.size(20.dp))
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(text = "KATEGORI MENU", style = AromaType.overline, color = Arang500)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(categories) { cat ->
                            AromaFilterPill(
                                label = cat.name,
                                selected = categoryId == cat.id,
                                onClick = { categoryId = cat.id }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama menu") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = AromaShapes.Ticket,
                    colors = aromaTextFieldColors()
                )
                OutlinedTextField(
                    value = priceStr,
                    onValueChange = { priceStr = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Harga (Rp)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    shape = AromaShapes.Ticket,
                    colors = aromaTextFieldColors()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Deskripsi singkat") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth(),
                    shape = AromaShapes.Ticket,
                    colors = aromaTextFieldColors()
                )

                Button(
                    onClick = {
                        val p = priceStr.toIntOrNull() ?: 0
                        if (name.isNotBlank() && p > 0 && categoryId.isNotBlank()) {
                            scope.launch {
                                val api = RetrofitClient.getApiService(context)
                                val req = CreateProductRequest(
                                    categoryId = categoryId,
                                    name = name.trim(),
                                    description = description.ifBlank { null },
                                    price = p,
                                    image = imageUrl.ifBlank { null },
                                    isAvailable = isAvailable
                                )
                                val res = if (editingProduct != null) {
                                    api.updateProduct(editingProduct!!.id, req)
                                } else {
                                    api.createProduct(req)
                                }
                                if (res.isSuccessful) {
                                    Toast.makeText(context, "Menu disimpan", Toast.LENGTH_SHORT).show()
                                    isSheetVisible = false
                                    loadData()
                                } else {
                                    val err = res.errorBody()?.string() ?: res.message()
                                    Toast.makeText(context, "Gagal simpan: $err", Toast.LENGTH_LONG).show()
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
                    Text("Simpan menu", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            }
        }
    }
}
