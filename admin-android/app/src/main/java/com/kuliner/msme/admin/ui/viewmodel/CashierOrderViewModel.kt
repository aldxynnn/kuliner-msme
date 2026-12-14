package com.kuliner.msme.admin.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kuliner.msme.admin.data.api.ApiService
import com.kuliner.msme.admin.data.model.Category
import com.kuliner.msme.admin.data.model.Product
import com.kuliner.msme.admin.data.model.Table
import com.kuliner.msme.admin.domain.CartLine
import com.kuliner.msme.admin.domain.CashierCalculator
import com.kuliner.msme.admin.ui.screens.CartItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CashierOrderUiState(
    val categories: List<Category> = emptyList(),
    val products: List<Product> = emptyList(),
    val tables: List<Table> = emptyList(),
    val cartItems: List<CartItem> = emptyList(),
    val totalCount: Int = 0,
    val totalPrice: Int = 0,
    val isLoading: Boolean = true,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val toastMessage: String? = null
)

class CashierOrderViewModel(
    private val api: ApiService
) : ViewModel() {

    private val _uiState = MutableStateFlow(CashierOrderUiState())
    val uiState: StateFlow<CashierOrderUiState> = _uiState.asStateFlow()

    fun consumeToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    fun loadCatalog() {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            try {
                val catRes = api.getCategories()
                val prodRes = api.getProducts()
                val tableRes = api.getTables()
                _uiState.update { current ->
                    current.copy(
                        categories = if (catRes.isSuccessful && catRes.body() != null) catRes.body()!! else current.categories,
                        products = if (prodRes.isSuccessful && prodRes.body() != null) prodRes.body()!! else current.products,
                        tables = if (tableRes.isSuccessful && tableRes.body() != null) tableRes.body()!! else current.tables,
                        isLoading = false,
                        errorMessage = if (!catRes.isSuccessful && !prodRes.isSuccessful) {
                            "Gagal memuat katalog kasir."
                        } else {
                            null
                        }
                    )
                }
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = "Koneksi bermasalah saat memuat katalog.")
                }
            }
        }
    }

    fun addToCart(product: Product) {
        if (!product.isAvailable) return
        updateCart { current ->
            val index = current.indexOfFirst { it.product.id == product.id }
            if (index > -1) {
                current.toMutableList().apply {
                    this[index] = this[index].copy(quantity = this[index].quantity + 1)
                }
            } else {
                current + CartItem(product, 1, "")
            }
        }
    }

    fun updateQuantity(productId: String, delta: Int) {
        updateCart { current ->
            val index = current.indexOfFirst { it.product.id == productId }
            if (index == -1) return@updateCart current
            val nextQty = current[index].quantity + delta
            current.toMutableList().apply {
                if (nextQty <= 0) removeAt(index) else this[index] = this[index].copy(quantity = nextQty)
            }
        }
    }

    fun updateNote(productId: String, note: String) {
        updateCart { current ->
            current.map { item ->
                if (item.product.id == productId) item.copy(notes = note.trim()) else item
            }
        }
    }

    fun removeItem(productId: String) {
        updateCart { current -> current.filterNot { it.product.id == productId } }
    }

    private fun updateCart(transform: (List<CartItem>) -> List<CartItem>) {
        _uiState.update { state ->
            val updated = transform(state.cartItems)
            val totals = CashierCalculator.summarizeCart(
                updated.map { CartLine(it.product.id, it.product.price, it.quantity, it.notes) }
            )
            state.copy(
                cartItems = updated,
                totalCount = totals.itemCount,
                totalPrice = totals.subtotal
            )
        }
    }

    fun submitOrder(
        orderType: String,
        selectedTable: Table?,
        customerName: String,
        paymentMethod: String,
        markPaidImmediately: Boolean,
        onSuccess: () -> Unit
    ) {
        val currentItems = _uiState.value.cartItems
        if (currentItems.isEmpty()) {
            _uiState.update { it.copy(toastMessage = "Nota kasir masih kosong") }
            return
        }
        if (orderType == "DINE_IN" && selectedTable == null) {
            _uiState.update { it.copy(toastMessage = "Pilih nomor meja dulu untuk makan di sini") }
            return
        }
        if (_uiState.value.isSubmitting) return

        val payload = CashierCalculator.buildCashierOrderPayload(
            lines = currentItems.map { CartLine(it.product.id, it.product.price, it.quantity, it.notes) },
            orderType = orderType,
            tableId = selectedTable?.id,
            customerName = customerName,
            paymentMethod = paymentMethod,
            markPaidImmediately = markPaidImmediately
        ).copy(tableNumber = if (orderType == "DINE_IN") selectedTable?.tableNumber else null)

        _uiState.update { it.copy(isSubmitting = true) }
        viewModelScope.launch {
            try {
                val res = api.createCashierOrder(payload)
                if (res.isSuccessful && res.body() != null) {
                    val toastText = if (markPaidImmediately) {
                        "Pesanan LUNAS & langsung masuk antrean dapur!"
                    } else {
                        "Pesanan dibuat (menunggu pembayaran)"
                    }
                    _uiState.update {
                        it.copy(
                            cartItems = emptyList(),
                            totalCount = 0,
                            totalPrice = 0,
                            isSubmitting = false,
                            toastMessage = toastText
                        )
                    }
                    onSuccess()
                } else {
                    val err = res.errorBody()?.string() ?: res.message()
                    _uiState.update {
                        it.copy(isSubmitting = false, toastMessage = "Gagal buat pesanan: $err")
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isSubmitting = false, toastMessage = "Error: ${e.localizedMessage}")
                }
            }
        }
    }
}
