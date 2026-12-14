package com.kuliner.msme.admin.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kuliner.msme.admin.data.api.ApiService
import com.kuliner.msme.admin.data.model.Category
import com.kuliner.msme.admin.data.model.CreateCategoryRequest
import com.kuliner.msme.admin.data.model.CreateExpenseRequest
import com.kuliner.msme.admin.data.model.CreateProductRequest
import com.kuliner.msme.admin.data.model.CreateTableRequest
import com.kuliner.msme.admin.data.model.Expense
import com.kuliner.msme.admin.data.model.FinancialReport
import com.kuliner.msme.admin.data.model.Product
import com.kuliner.msme.admin.data.model.ReorderProductsRequest
import com.kuliner.msme.admin.data.model.Table
import com.kuliner.msme.admin.data.model.ToggleAvailabilityRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okhttp3.MultipartBody

data class ManageUiState(
    val products: List<Product> = emptyList(),
    val categories: List<Category> = emptyList(),
    val tables: List<Table> = emptyList(),
    val occupiedTableIds: Set<String> = emptySet(),
    val expenses: List<Expense> = emptyList(),
    val report: FinancialReport? = null,
    val isLoadingProducts: Boolean = false,
    val isLoadingCategories: Boolean = false,
    val isLoadingTables: Boolean = false,
    val isLoadingExpenses: Boolean = false,
    val isLoadingReport: Boolean = false,
    val isUploadingPhoto: Boolean = false,
    val toastMessage: String? = null
)

class ManageViewModel(
    private val api: ApiService
) : ViewModel() {

    private val _uiState = MutableStateFlow(ManageUiState())
    val uiState: StateFlow<ManageUiState> = _uiState.asStateFlow()

    fun consumeToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    // --- Products ---
    fun loadProducts(categoryId: String? = null) {
        _uiState.update { it.copy(isLoadingProducts = true) }
        viewModelScope.launch {
            try {
                val catRes = api.getCategories()
                val prodRes = api.getProducts(categoryId = categoryId)
                _uiState.update { current ->
                    current.copy(
                        categories = if (catRes.isSuccessful && catRes.body() != null) catRes.body()!! else current.categories,
                        products = if (prodRes.isSuccessful && prodRes.body() != null) prodRes.body()!! else current.products,
                        isLoadingProducts = false
                    )
                }
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(isLoadingProducts = false, toastMessage = "Gagal memuat daftar menu")
                }
            }
        }
    }

    fun toggleProductAvailability(productId: String, isAvailable: Boolean, categoryId: String?) {
        viewModelScope.launch {
            try {
                val res = api.toggleAvailability(productId, ToggleAvailabilityRequest(isAvailable))
                if (res.isSuccessful) {
                    _uiState.update { it.copy(toastMessage = "Stok menu diperbarui") }
                    loadProducts(categoryId)
                } else {
                    val err = res.errorBody()?.string() ?: res.message()
                    _uiState.update { it.copy(toastMessage = "Gagal ubah stok ($err)") }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(toastMessage = "Error: ${e.localizedMessage}") }
            }
        }
    }

    fun deleteProduct(productId: String, categoryId: String?) {
        viewModelScope.launch {
            try {
                val res = api.deleteProduct(productId)
                if (res.isSuccessful) {
                    _uiState.update { it.copy(toastMessage = "Menu dihapus") }
                    loadProducts(categoryId)
                } else {
                    val err = res.errorBody()?.string() ?: res.message()
                    _uiState.update { it.copy(toastMessage = "Gagal hapus menu ($err)") }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(toastMessage = "Error: ${e.localizedMessage}") }
            }
        }
    }

    fun moveProduct(index: Int, direction: Int) {
        val current = _uiState.value.products
        val targetIndex = index + direction
        if (targetIndex in current.indices) {
            val mutable = current.toMutableList()
            val item = mutable.removeAt(index)
            mutable.add(targetIndex, item)
            _uiState.update { it.copy(products = mutable) }
        }
    }

    fun saveProductOrder(categoryId: String?, onSaved: () -> Unit) {
        viewModelScope.launch {
            try {
                val ids = _uiState.value.products.map { it.id }
                val res = api.reorderProducts(ReorderProductsRequest(ids))
                if (res.isSuccessful) {
                    _uiState.update { it.copy(toastMessage = "Urutan menu disimpan") }
                    onSaved()
                    loadProducts(categoryId)
                } else {
                    val err = res.errorBody()?.string() ?: res.message()
                    _uiState.update { it.copy(toastMessage = "Gagal simpan urutan (${res.code()}): $err") }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(toastMessage = "Error: ${e.localizedMessage}") }
            }
        }
    }

    fun uploadProductImage(part: MultipartBody.Part, onUploaded: (String) -> Unit) {
        _uiState.update { it.copy(isUploadingPhoto = true) }
        viewModelScope.launch {
            try {
                val res = api.uploadProductImage(part)
                if (res.isSuccessful && res.body() != null) {
                    val url = res.body()!!.imageUrl
                    _uiState.update { it.copy(isUploadingPhoto = false, toastMessage = "Foto piring diunggah") }
                    onUploaded(url)
                } else {
                    val err = res.errorBody()?.string() ?: res.message()
                    _uiState.update {
                        it.copy(
                            isUploadingPhoto = false,
                            toastMessage = "Gagal unggah foto (${res.code()}): $err"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isUploadingPhoto = false, toastMessage = "Error unggah: ${e.localizedMessage}")
                }
            }
        }
    }

    fun saveProduct(
        editingId: String?,
        request: CreateProductRequest,
        selectedCategoryId: String?,
        onSaved: () -> Unit
    ) {
        viewModelScope.launch {
            try {
                val res = if (editingId != null) {
                    api.updateProduct(editingId, request)
                } else {
                    api.createProduct(request)
                }
                if (res.isSuccessful) {
                    _uiState.update { it.copy(toastMessage = "Menu disimpan") }
                    onSaved()
                    loadProducts(selectedCategoryId)
                } else {
                    val err = res.errorBody()?.string() ?: res.message()
                    _uiState.update { it.copy(toastMessage = "Gagal simpan: $err") }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(toastMessage = "Error: ${e.localizedMessage}") }
            }
        }
    }

    // --- Categories ---
    fun loadCategories() {
        _uiState.update { it.copy(isLoadingCategories = true) }
        viewModelScope.launch {
            try {
                val res = api.getCategories()
                _uiState.update { current ->
                    current.copy(
                        categories = if (res.isSuccessful && res.body() != null) res.body()!! else current.categories,
                        isLoadingCategories = false
                    )
                }
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(isLoadingCategories = false, toastMessage = "Gagal memuat kategori")
                }
            }
        }
    }

    fun saveCategory(editingId: String?, request: CreateCategoryRequest, onSaved: () -> Unit) {
        viewModelScope.launch {
            try {
                val res = if (editingId != null) {
                    api.updateCategory(editingId, request)
                } else {
                    api.createCategory(request)
                }
                if (res.isSuccessful) {
                    _uiState.update { it.copy(toastMessage = "Kategori disimpan") }
                    onSaved()
                    loadCategories()
                } else {
                    _uiState.update { it.copy(toastMessage = "Gagal menyimpan kategori") }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(toastMessage = "Error: ${e.localizedMessage}") }
            }
        }
    }

    fun deleteCategory(id: String) {
        viewModelScope.launch {
            try {
                val res = api.deleteCategory(id)
                if (res.isSuccessful) {
                    _uiState.update { it.copy(toastMessage = "Kategori dihapus") }
                    loadCategories()
                } else {
                    val err = res.errorBody()?.string() ?: res.message()
                    _uiState.update { it.copy(toastMessage = "Gagal menghapus: $err") }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(toastMessage = "Error: ${e.localizedMessage}") }
            }
        }
    }

    // --- Tables ---
    fun loadTables() {
        _uiState.update { it.copy(isLoadingTables = true) }
        viewModelScope.launch {
            try {
                val res = api.getTables()
                val ordersRes = api.getOrders()
                val activeStatuses = setOf(
                    "MENUNGGU_PEMBAYARAN",
                    "MENUNGGU_DIPROSES",
                    "DIPROSES",
                    "SIAP_DISAJIKAN"
                )
                val occupied = if (ordersRes.isSuccessful && ordersRes.body() != null) {
                    ordersRes.body()!!
                        .filter { it.orderType == "DINE_IN" && it.orderStatus in activeStatuses }
                        .mapNotNull { it.tableId ?: it.table?.id }
                        .toSet()
                } else {
                    _uiState.value.occupiedTableIds
                }
                _uiState.update { current ->
                    current.copy(
                        tables = if (res.isSuccessful && res.body() != null) res.body()!! else current.tables,
                        occupiedTableIds = occupied,
                        isLoadingTables = false
                    )
                }
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(isLoadingTables = false, toastMessage = "Gagal memuat daftar meja")
                }
            }
        }
    }

    fun createTable(tableNumber: String, onSaved: () -> Unit) {
        viewModelScope.launch {
            try {
                val res = api.createTable(CreateTableRequest(tableNumber.trim()))
                if (res.isSuccessful) {
                    _uiState.update { it.copy(toastMessage = "Meja ditambahkan") }
                    onSaved()
                    loadTables()
                } else {
                    _uiState.update { it.copy(toastMessage = "Gagal menambah meja") }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(toastMessage = "Error: ${e.localizedMessage}") }
            }
        }
    }

    fun deleteTable(id: String) {
        viewModelScope.launch {
            try {
                val res = api.deleteTable(id)
                if (res.isSuccessful) {
                    _uiState.update { it.copy(toastMessage = "Meja dihapus") }
                    loadTables()
                } else {
                    _uiState.update { it.copy(toastMessage = "Gagal menghapus meja") }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(toastMessage = "Error: ${e.localizedMessage}") }
            }
        }
    }

    // --- Expenses ---
    fun loadExpenses() {
        _uiState.update { it.copy(isLoadingExpenses = true) }
        viewModelScope.launch {
            try {
                val res = api.getExpenses()
                _uiState.update { current ->
                    current.copy(
                        expenses = if (res.isSuccessful && res.body() != null) res.body()!! else current.expenses,
                        isLoadingExpenses = false
                    )
                }
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(isLoadingExpenses = false, toastMessage = "Gagal memuat catatan biaya")
                }
            }
        }
    }

    fun createExpense(description: String, amount: Int, category: String, onSaved: () -> Unit) {
        viewModelScope.launch {
            try {
                val res = api.createExpense(CreateExpenseRequest(description.trim(), amount, category.trim()))
                if (res.isSuccessful) {
                    _uiState.update { it.copy(toastMessage = "Biaya dicatat") }
                    onSaved()
                    loadExpenses()
                } else {
                    _uiState.update { it.copy(toastMessage = "Gagal mencatat biaya") }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(toastMessage = "Error: ${e.localizedMessage}") }
            }
        }
    }

    fun deleteExpense(id: String) {
        viewModelScope.launch {
            try {
                val res = api.deleteExpense(id)
                if (res.isSuccessful) {
                    _uiState.update { it.copy(toastMessage = "Catatan biaya dihapus") }
                    loadExpenses()
                } else {
                    _uiState.update { it.copy(toastMessage = "Gagal menghapus biaya") }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(toastMessage = "Error: ${e.localizedMessage}") }
            }
        }
    }

    // --- Reports ---
    fun loadFinancialReport(period: String) {
        _uiState.update { it.copy(isLoadingReport = true) }
        viewModelScope.launch {
            try {
                val res = api.getFinancialReport(period = period)
                _uiState.update { current ->
                    current.copy(
                        report = if (res.isSuccessful && res.body() != null) res.body() else current.report,
                        isLoadingReport = false
                    )
                }
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(isLoadingReport = false, toastMessage = "Gagal memuat laporan kas")
                }
            }
        }
    }
}
