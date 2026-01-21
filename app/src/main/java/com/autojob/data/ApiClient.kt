package com.autojob.data

import com.google.gson.GsonBuilder
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiClient {
    
    private const val BASE_URL = "http://localhost:5000/api/"
    
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }
    
    private val authInterceptor = object : Interceptor {
        override fun intercept(chain: Interceptor.Chain): Response {
            val request = chain.request()
            val token = AuthManager.getAuthToken()
            
            val newRequest = if (token.isNotEmpty()) {
                request.newBuilder()
                    .addHeader("Authorization", "Bearer $token")
                    .build()
            } else {
                request
            }
            
            return chain.proceed(newRequest)
        }
    }
    
    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .addInterceptor(authInterceptor)
        .build()
    
    private val gson = GsonBuilder()
        .setDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
        .create()
    
    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create(gson))
        .build()
    
    val apiService: ApiService = retrofit.create(ApiService::class.java)
}

object AuthManager {
    
    private var authToken: String = ""
    private var user: com.autojob.data.model.User? = null
    
    fun setAuthToken(token: String) {
        authToken = token
    }
    
    fun getAuthToken(): String {
        return authToken
    }
    
    fun setUser(userData: com.autojob.data.model.User) {
        user = userData
    }
    
    fun getUser(): com.autojob.data.model.User? {
        return user
    }
    
    fun clearAuthData() {
        authToken = ""
        user = null
    }
    
    fun isAuthenticated(): Boolean {
        return authToken.isNotEmpty() && user != null
    }
}