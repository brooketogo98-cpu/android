package com.autojob.data

import com.autojob.data.model.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

interface ApiService {
    
    // Authentication
    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<AuthResponse>
    
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>
    
    @GET("auth/profile")
    suspend fun getProfile(@Header("Authorization") token: String): Response<User>
    
    @PUT("auth/profile")
    suspend fun updateProfile(
        @Header("Authorization") token: String,
        @Body request: UpdateProfileRequest
    ): Response<User>
    
    // Resumes
    @Multipart
    @POST("resumes")
    suspend fun uploadResume(
        @Header("Authorization") token: String,
        @Part file: MultipartBody.Part
    ): Response<BaseResponse<Resume>>
    
    @GET("resumes")
    suspend fun getResumes(@Header("Authorization") token: String): Response<BaseResponse<List<Resume>>>
    
    @GET("resumes/{id}")
    suspend fun getResume(
        @Header("Authorization") token: String,
        @Path("id") id: String
    ): Response<BaseResponse<Resume>>
    
    @PUT("resumes/{id}/activate")
    suspend fun activateResume(
        @Header("Authorization") token: String,
        @Path("id") id: String
    ): Response<BaseResponse<Resume>>
    
    @DELETE("resumes/{id}")
    suspend fun deleteResume(
        @Header("Authorization") token: String,
        @Path("id") id: String
    ): Response<BaseResponse<Unit>>
    
    // Jobs
    @GET("jobs/search")
    suspend fun searchJobs(
        @Header("Authorization") token: String,
        @Query("keyword") keyword: String?,
        @Query("location") location: String?,
        @Query("limit") limit: Int = 10
    ): Response<BaseResponse<List<Job>>>
    
    @GET("jobs")
    suspend fun getJobs(@Header("Authorization") token: String): Response<BaseResponse<List<Job>>>
    
    @GET("jobs/{id}")
    suspend fun getJob(
        @Header("Authorization") token: String,
        @Path("id") id: String
    ): Response<BaseResponse<Job>>
    
    @POST("jobs/scrape")
    suspend fun scrapeJobs(
        @Header("Authorization") token: String,
        @Body request: ScrapeJobsRequest
    ): Response<BaseResponse<List<Job>>>
    
    @POST("jobs/apply")
    suspend fun applyToJob(
        @Header("Authorization") token: String,
        @Body request: ApplyJobRequest
    ): Response<BaseResponse<JobApplication>>
    
    // Payments
    @POST("payments/create-checkout-session")
    suspend fun createCheckoutSession(
        @Header("Authorization") token: String,
        @Body request: CreateCheckoutSessionRequest
    ): Response<BaseResponse<CheckoutSessionResponse>>
    
    @GET("payments/plans")
    suspend fun getSubscriptionPlans(@Header("Authorization") token: String): Response<BaseResponse<List<SubscriptionPlan>>>
    
    @GET("payments/subscription")
    suspend fun getSubscription(@Header("Authorization") token: String): Response<BaseResponse<Subscription>>
}