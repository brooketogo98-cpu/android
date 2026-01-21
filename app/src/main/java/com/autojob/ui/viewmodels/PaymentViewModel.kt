package com.autojob.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.autojob.data.model.Subscription
import com.autojob.data.model.SubscriptionPlan
import com.autojob.data.repository.PaymentRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PaymentViewModel @Inject constructor(
    private val paymentRepository: PaymentRepository
) : ViewModel() {
    
    var plans: List<SubscriptionPlan> by kotlin.properties.Delegates.observable(emptyList()) { _, _, _ ->
        // Update UI when plans change
    }
    
    var subscription: Subscription? by kotlin.properties.Delegates.observable<Subscription?>(null) { _, _, _ ->
        // Update UI when subscription changes
    }
    
    var errorMessage: String? by kotlin.properties.Delegates.observable<String?>(null) { _, _, _ ->
        // Update UI when error changes
    }
    
    var isLoading: Boolean by kotlin.properties.Delegates.observable(false) { _, _, _ ->
        // Update UI when loading state changes
    }
    
    var checkoutSessionId: String? by kotlin.properties.Delegates.observable<String?>(null) { _, _, _ ->
        // Update UI when checkout session is created
    }
    
    fun loadPlans() {
        viewModelScope.launch {
            isLoading = true
            val result = paymentRepository.getSubscriptionPlans()
            
            result.fold(
                onSuccess = {
                    plans = it
                },
                onFailure = {
                    errorMessage = it.localizedMessage
                }
            )
            isLoading = false
        }
    }
    
    fun loadSubscription() {
        viewModelScope.launch {
            isLoading = true
            val result = paymentRepository.getSubscription()
            
            result.fold(
                onSuccess = {
                    subscription = it
                },
                onFailure = {
                    errorMessage = it.localizedMessage
                }
            )
            isLoading = false
        }
    }
    
    fun createCheckoutSession(plan: String, onComplete: (Boolean) -> Unit) {
        viewModelScope.launch {
            isLoading = true
            val result = paymentRepository.createCheckoutSession(plan)
            
            result.fold(
                onSuccess = {
                    checkoutSessionId = it.sessionId
                    onComplete(true)
                },
                onFailure = {
                    errorMessage = it.localizedMessage
                    onComplete(false)
                }
            )
            isLoading = false
        }
    }
}