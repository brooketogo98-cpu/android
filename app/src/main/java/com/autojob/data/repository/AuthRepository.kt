package com.autojob.data.repository

import com.autojob.data.ApiClient
import com.autojob.data.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AuthRepository {
    
    suspend fun login(email: String, password: String): Result<AuthResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val response = ApiClient.apiService.login(LoginRequest(email, password))
                if (response.isSuccessful) {
                    response.body()?.let {
                        ApiClient.AuthManager.setAuthToken(it.token)
                        ApiClient.AuthManager.setUser(it.user)
                        Result.success(it)
                    } ?: Result.failure(Exception("Empty response"))
                } else {
                    Result.failure(Exception("Login failed"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    
    suspend fun register(name: String, email: String, password: String, phone: String?): Result<AuthResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val response = ApiClient.apiService.register(RegisterRequest(email, password, name, phone))
                if (response.isSuccessful) {
                    response.body()?.let {
                        ApiClient.AuthManager.setAuthToken(it.token)
                        ApiClient.AuthManager.setUser(it.user)
                        Result.success(it)
                    } ?: Result.failure(Exception("Empty response"))
                } else {
                    Result.failure(Exception("Registration failed"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    
    suspend fun getProfile(): Result<User> {
        return withContext(Dispatchers.IO) {
            try {
                val token = ApiClient.AuthManager.getAuthToken()
                if (token.isEmpty()) {
                    return@withContext Result.failure(Exception("Not authenticated"))
                }
                
                val response = ApiClient.apiService.getProfile("Bearer $token")
                if (response.isSuccessful) {
                    response.body()?.let {
                        ApiClient.AuthManager.setUser(it)
                        Result.success(it)
                    } ?: Result.failure(Exception("Empty response"))
                } else {
                    Result.failure(Exception("Failed to get profile"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    
    suspend fun updateProfile(name: String, phone: String?): Result<User> {
        return withContext(Dispatchers.IO) {
            try {
                val token = ApiClient.AuthManager.getAuthToken()
                if (token.isEmpty()) {
                    return@withContext Result.failure(Exception("Not authenticated"))
                }
                
                val response = ApiClient.apiService.updateProfile(
                    "Bearer $token",
                    UpdateProfileRequest(name, phone)
                )
                
                if (response.isSuccessful) {
                    response.body()?.let {
                        ApiClient.AuthManager.setUser(it)
                        Result.success(it)
                    } ?: Result.failure(Exception("Empty response"))
                } else {
                    Result.failure(Exception("Failed to update profile"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    
    fun logout() {
        ApiClient.AuthManager.clearAuthData()
    }
    
    fun isAuthenticated(): Boolean {
        return ApiClient.AuthManager.isAuthenticated()
    }
    
    fun getCurrentUser(): User? {
        return ApiClient.AuthManager.getUser()
    }
}