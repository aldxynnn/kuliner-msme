package com.kuliner.msme.admin.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.kuliner.msme.admin.data.api.RetrofitClient
import com.kuliner.msme.admin.data.api.TokenManager

class PosViewModelFactory(context: Context) : ViewModelProvider.Factory {
    private val appContext = context.applicationContext

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val api = RetrofitClient.getApiService(appContext)
        return when {
            modelClass.isAssignableFrom(SessionViewModel::class.java) ->
                SessionViewModel(api, TokenManager(appContext)) as T
            modelClass.isAssignableFrom(DashboardViewModel::class.java) ->
                DashboardViewModel(api) as T
            modelClass.isAssignableFrom(CashierOrderViewModel::class.java) ->
                CashierOrderViewModel(api) as T
            modelClass.isAssignableFrom(OrdersViewModel::class.java) ->
                OrdersViewModel(api) as T
            modelClass.isAssignableFrom(PaymentsViewModel::class.java) ->
                PaymentsViewModel(api) as T
            modelClass.isAssignableFrom(ManageViewModel::class.java) ->
                ManageViewModel(api) as T
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
