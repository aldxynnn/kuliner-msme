package com.kuliner.msme.admin.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kuliner.msme.admin.data.api.ApiService
import com.kuliner.msme.admin.data.model.ConfirmPaymentRequest
import com.kuliner.msme.admin.data.model.DashboardSummary
import com.kuliner.msme.admin.data.model.Order
import com.kuliner.msme.admin.data.model.UpdateOrderStatusRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DashboardUiState(
    val summary: DashboardSummary? = null,
    val liveOrders: List<Order> = emptyList(),
    val isLoading: Boolean = true,
    val busyOrderId: String? = null,
    val errorMessage: String? = null,
    val toastMessage: String? = null
)

class DashboardViewModel(
    private val api: ApiService
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    fun consumeToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    fun loadData() {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            try {
                val summaryRes = api.getDashboardSummary()
                val ordersRes = api.getOrders()
                _uiState.update { current ->
                    current.copy(
                        summary = if (summaryRes.isSuccessful) summaryRes.body() else current.summary,
                        liveOrders = if (ordersRes.isSuccessful && ordersRes.body() != null) {
                            ordersRes.body()!!
                        } else {
                            current.liveOrders
                        },
                        isLoading = false,
                        errorMessage = if (!summaryRes.isSuccessful && !ordersRes.isSuccessful) {
                            "Gagal memuat ringkasan operasi."
                        } else {
                            null
                        }
                    )
                }
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Tidak dapat terhubung ke server."
                    )
                }
            }
        }
    }

    fun quickAdvance(order: Order, nextStatus: String) {
        if (_uiState.value.busyOrderId != null) return
        _uiState.update { it.copy(busyOrderId = order.id) }
        viewModelScope.launch {
            try {
                val res = api.updateOrderStatus(order.id, UpdateOrderStatusRequest(nextStatus))
                if (res.isSuccessful) {
                    _uiState.update {
                        it.copy(
                            busyOrderId = null,
                            toastMessage = "Status ${order.orderNumber} diperbarui"
                        )
                    }
                    loadData()
                } else {
                    _uiState.update {
                        it.copy(
                            busyOrderId = null,
                            toastMessage = "Gagal memperbarui status pesanan"
                        )
                    }
                }
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        busyOrderId = null,
                        toastMessage = "Koneksi bermasalah saat memperbarui status"
                    )
                }
            }
        }
    }

    fun quickConfirmPay(order: Order) {
        if (_uiState.value.busyOrderId != null) return
        _uiState.update { it.copy(busyOrderId = order.id) }
        viewModelScope.launch {
            try {
                val res = api.confirmPayment(ConfirmPaymentRequest(order.id))
                if (res.isSuccessful) {
                    _uiState.update {
                        it.copy(
                            busyOrderId = null,
                            toastMessage = "${order.orderNumber} LUNAS & masuk dapur"
                        )
                    }
                    loadData()
                } else {
                    _uiState.update {
                        it.copy(
                            busyOrderId = null,
                            toastMessage = "Gagal konfirmasi pembayaran"
                        )
                    }
                }
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        busyOrderId = null,
                        toastMessage = "Koneksi bermasalah saat konfirmasi bayar"
                    )
                }
            }
        }
    }
}
