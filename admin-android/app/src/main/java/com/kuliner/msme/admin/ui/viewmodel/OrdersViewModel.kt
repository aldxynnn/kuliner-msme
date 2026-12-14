package com.kuliner.msme.admin.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kuliner.msme.admin.data.api.ApiService
import com.kuliner.msme.admin.data.model.ConfirmPaymentRequest
import com.kuliner.msme.admin.data.model.Order
import com.kuliner.msme.admin.data.model.ReceiptInfo
import com.kuliner.msme.admin.data.model.UpdateOrderStatusRequest
import com.kuliner.msme.admin.domain.OrderWorkflowPolicy
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class OrdersUiState(
    val orders: List<Order> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val toastMessage: String? = null,
    val receiptToPrint: ReceiptInfo? = null
)

class OrdersViewModel(
    private val api: ApiService
) : ViewModel() {

    private val _uiState = MutableStateFlow(OrdersUiState())
    val uiState: StateFlow<OrdersUiState> = _uiState.asStateFlow()

    fun consumeToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    fun dismissReceipt() {
        _uiState.update { it.copy(receiptToPrint = null) }
    }

    fun loadOrders() {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            try {
                val res = api.getOrders()
                if (res.isSuccessful && res.body() != null) {
                    _uiState.update {
                        it.copy(orders = res.body()!!, isLoading = false, errorMessage = null)
                    }
                } else {
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = "Gagal memuat antrean dapur.")
                    }
                }
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = "Koneksi bermasalah saat memuat pesanan.")
                }
            }
        }
    }

    fun advanceOrder(order: Order, onCompleted: () -> Unit = {}) {
        val nextStatus = OrderWorkflowPolicy.nextKitchenStatus(order) ?: return
        updateStatus(order.id, nextStatus, onCompleted)
    }

    fun updateStatus(orderId: String, newStatus: String, onCompleted: () -> Unit = {}) {
        viewModelScope.launch {
            try {
                val res = api.updateOrderStatus(orderId, UpdateOrderStatusRequest(newStatus))
                if (res.isSuccessful) {
                    onCompleted()
                    loadOrders()
                } else {
                    _uiState.update { it.copy(toastMessage = "Gagal memperbarui status pesanan") }
                }
            } catch (_: Exception) {
                _uiState.update { it.copy(toastMessage = "Koneksi bermasalah saat ubah status") }
            }
        }
    }

    fun confirmPayment(orderId: String, onCompleted: () -> Unit = {}) {
        viewModelScope.launch {
            try {
                val res = api.confirmPayment(ConfirmPaymentRequest(orderId))
                if (res.isSuccessful) {
                    _uiState.update { it.copy(toastMessage = "Pembayaran terverifikasi LUNAS") }
                    onCompleted()
                    loadOrders()
                } else {
                    _uiState.update { it.copy(toastMessage = "Gagal memverifikasi pembayaran") }
                }
            } catch (_: Exception) {
                _uiState.update { it.copy(toastMessage = "Koneksi bermasalah saat verifikasi bayar") }
            }
        }
    }

    fun cancelOrder(order: Order, onCompleted: () -> Unit = {}) {
        if (!OrderWorkflowPolicy.canCancel(order)) {
            _uiState.update { it.copy(toastMessage = "Pesanan lunas/batal tidak dapat dibatalkan") }
            return
        }
        viewModelScope.launch {
            try {
                val res = api.cancelOrder(order.id)
                if (res.isSuccessful) {
                    onCompleted()
                    loadOrders()
                } else {
                    _uiState.update { it.copy(toastMessage = "Gagal membatalkan pesanan") }
                }
            } catch (_: Exception) {
                _uiState.update { it.copy(toastMessage = "Koneksi bermasalah saat membatalkan") }
            }
        }
    }

    fun loadReceipt(orderId: String) {
        viewModelScope.launch {
            try {
                val res = api.getReceipt(orderId)
                if (res.isSuccessful && res.body() != null) {
                    _uiState.update { it.copy(receiptToPrint = res.body()) }
                } else {
                    _uiState.update { it.copy(toastMessage = "Gagal mengambil data struk") }
                }
            } catch (_: Exception) {
                _uiState.update { it.copy(toastMessage = "Koneksi bermasalah saat memuat struk") }
            }
        }
    }
}
