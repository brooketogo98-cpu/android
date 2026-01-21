package com.autojob.data.repository

import com.autojob.data.ApiClient
import com.autojob.data.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class PaymentRepository {
    
    suspend fun createCheckoutSession(plan: String): Result<CheckoutSessionResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val token = ApiClient.AuthManager.getAuthToken()
                if (token.isEmpty()) {
                    return@withContext Result.failure(Exception("Not authenticated"))
                }
                
                val response = ApiClient.apiService.createCheckoutSession(
                    "Bearer $token",
                    CreateCheckoutSessionRequest(plan)
                )
                
                if (response.isSuccessful) {
                    response.body()?.data?.let {
                        Result.success(it)
                    } ?: Result.failure(Exception("Empty response"))
                } else {
                    Result.failure(Exception("Failed to create checkout session"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    
    suspend fun getSubscriptionPlans(): Result<List<SubscriptionPlan>> {
        return withContext(Dispatchers.IO) {
            try {
                val token = ApiClient.AuthManager.getAuthToken()
                if (token.isEmpty()) {
                    return@withContext Result.failure(Exception("Not authenticated"))
                }
                
                val response = ApiClient.apiService.getSubscriptionPlans("Bearer $token")
                
                if (response.isSuccessful) {
                    response.body()?.data?.let {
                        Result.success(it)
                    } ?: Result.failure(Exception("Empty response"))
                } else {
                    Result.failure(Exception("Failed to get subscription plans"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    
    suspend fun getSubscription(): Result<Subscription> {
        return withContext(Dispatchers.IO) {
            try {
                val token = ApiClient.AuthManager.getAuthToken()
                if (token.isEmpty()) {
                    return@withContext Result.failure(Exception("Not authenticated"))
                }
                
                val response = ApiClient.apiService.getSubscription("Bearer $token")
                
                if (response.isSuccessful) {
                    response.body()?.data?.let {
                        Result.success(it)
                    } ?: Result.failure(Exception("Empty response"))
                } else {
                    Result.failure(Exception("Failed to get subscription"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
}