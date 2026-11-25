package com.homies.men.ui.screens.wallet

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.homies.men.data.model.RazorpayOrderResponse
import com.homies.men.data.model.WalletTransaction
import com.homies.men.data.repository.PaymentRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WalletViewModel @Inject constructor(
    private val paymentRepository: PaymentRepository
) : ViewModel() {

    private val _balance = MutableStateFlow(0.0)
    val balance: StateFlow<Double> = _balance.asStateFlow()

    private val _transactions = MutableStateFlow<List<WalletTransaction>>(emptyList())
    val transactions: StateFlow<List<WalletTransaction>> = _transactions.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    init {
        loadWalletData()
    }

    fun loadWalletData() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            paymentRepository.getWalletBalance().fold(
                onSuccess = { response -> _balance.value = response.balance },
                onFailure = { err -> _errorMessage.value = err.message }
            )

            paymentRepository.getWalletHistory().fold(
                onSuccess = { response -> _transactions.value = response.transactions },
                onFailure = { /* non-critical error for history */ }
            )

            _isLoading.value = false
        }
    }

    fun initiateTopUp(amount: Double, onOrderCreated: (RazorpayOrderResponse) -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            paymentRepository.createOrder(amount).fold(
                onSuccess = { order ->
                    _isLoading.value = false
                    onOrderCreated(order)
                },
                onFailure = { err ->
                    _isLoading.value = false
                    _errorMessage.value = err.message ?: "Order creation failed"
                }
            )
        }
    }

    fun onPaymentVerified(paymentId: String, orderId: String, signature: String) {
        viewModelScope.launch {
            _isLoading.value = true
            paymentRepository.verifyPayment(paymentId, orderId, signature).fold(
                onSuccess = { response ->
                    response.walletBalance?.let { newBalance -> _balance.value = newBalance }
                    loadWalletData()
                },
                onFailure = { err ->
                    _isLoading.value = false
                    _errorMessage.value = err.message ?: "Payment verification failed"
                }
            )
        }
    }
}
