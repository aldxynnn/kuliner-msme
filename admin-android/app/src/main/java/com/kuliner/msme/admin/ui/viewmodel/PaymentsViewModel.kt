package com.kuliner.msme.admin.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kuliner.msme.admin.data.api.ApiService
import com.kuliner.msme.admin.data.model.ConfirmPaymentRequest
import com.kuliner.msme.admin.data.model.Order
import com.kuliner.msme.admin.data.model.Payment
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PaymentsUiState(
    val unpaidOrders: List<Order> = emptyList(),
    val paymentHistory: List<Payment> = emptyList(),
    val isLoading: Boolean = true,
    val isConfirming: Boolean = false,
    val feedbackMessage: String? = null,
    val isFeedbackError: Boolean = false
)

class PaymentsViewModel(
    private val api: ApiService
) : ViewModel() {

    private val _uiState = MutableStateFlow(PaymentsUiState())
    val uiState: StateFlow<PaymentsUiState> = _uiState.asStateFlow()

    fun clearFeedback() {
        _uiState.update { it.copy(feedbackMessage = null) }
    }

    fun loadTab(selectedTab: Int) {
        _uiState.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            try {
                if (selectedTab == 0) {
                    val res = api.getUnpaidOrders()
                    if (res.isSuccessful && res.body() != null) {
                        _uiState.update { it.copy(unpaidOrders = res.body()!!, isLoading = false) }
                    } else {
                        _uiState.update { it.copy(isLoading = false) }
                    }
                } else {
                    val res = api.getPaymentHistory()
                    if (res.isSuccessful && res.body() != null) {
                        _uiState.update { it.copy(paymentHistory = res.body()!!, isLoading = false) }
                    } else {
                        _uiState.update { it.copy(isLoading = false) }
                    }
                }
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isFeedbackError = true,
                        feedbackMessage = "Gagal memuat data pembayaran."
                    )
                }
            }
        }
    }

    fun confirmPayment(orderId: String, selectedTab: Int, onConfirmed: () -> Unit) {
        if (_uiState.value.isConfirming) return
        _uiState.update { it.copy(isConfirming = true) }
        viewModelScope.launch {
            try {
                val res = api.confirmPayment(ConfirmPaymentRequest(orderId))
                if (res.isSuccessful) {
                    _uiState.update {
                        it.copy(
                            isConfirming = false,
                            isFeedbackError = false,
                            feedbackMessage = "Pembayaran terkonfirmasi LUNAS dan masuk antrean dapur."
                        )
                    }
                    onConfirmed()
                    loadTab(selectedTab)
                } else {
                    _uiState.update {
                        it.copy(
                            isConfirming = false,
                            isFeedbackError = true,
                            feedbackMessage = "Gagal mengonfirmasi. Pembayaran mungkin sudah lunas."
                        )
                    }
                }
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        isConfirming = false,
                        isFeedbackError = true,
                        feedbackMessage = "Koneksi bermasalah saat mengonfirmasi pembayaran."
                    )
                }
            }
        }
    }
}
