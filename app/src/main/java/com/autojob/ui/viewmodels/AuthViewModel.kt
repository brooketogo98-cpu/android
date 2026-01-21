package com.autojob.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.autojob.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {
    
    var errorMessage: String? by kotlin.properties.Delegates.observable<String?>(null) { _, _, _ ->
        // Update UI when error changes
    }
    
    fun login(email: String, password: String, onComplete: (Boolean) -> Unit) {
        viewModelScope.launch {
            val result = authRepository.login(email, password)
            
            result.fold(
                onSuccess = {
                    onComplete(true)
                },
                onFailure = {
                    errorMessage = it.localizedMessage
                    onComplete(false)
                }
            )
        }
    }
    
    fun register(name: String, email: String, password: String, phone: String?, onComplete: (Boolean) -> Unit) {
        viewModelScope.launch {
            val result = authRepository.register(name, email, password, phone)
            
            result.fold(
                onSuccess = {
                    onComplete(true)
                },
                onFailure = {
                    errorMessage = it.localizedMessage
                    onComplete(false)
                }
            )
        }
    }
    
    fun logout() {
        authRepository.logout()
    }
    
    fun isAuthenticated(): Boolean {
        return authRepository.isAuthenticated()
    }
    
    fun setErrorMessage(message: String) {
        errorMessage = message
    }
}