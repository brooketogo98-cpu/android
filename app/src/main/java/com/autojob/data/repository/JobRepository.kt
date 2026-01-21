package com.autojob.data.repository

import com.autojob.data.ApiClient
import com.autojob.data.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class JobRepository {
    
    suspend fun searchJobs(keyword: String?, location: String?, limit: Int = 10): Result<List<Job>> {
        return withContext(Dispatchers.IO) {
            try {
                val token = ApiClient.AuthManager.getAuthToken()
                if (token.isEmpty()) {
                    return@withContext Result.failure(Exception("Not authenticated"))
                }
                
                val response = ApiClient.apiService.searchJobs(
                    "Bearer $token",
                    keyword,
                    location,
                    limit
                )
                
                if (response.isSuccessful) {
                    response.body()?.data?.let {
                        Result.success(it)
                    } ?: Result.failure(Exception("Empty response"))
                } else {
                    Result.failure(Exception("Failed to search jobs"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    
    suspend fun getJobs(): Result<List<Job>> {
        return withContext(Dispatchers.IO) {
            try {
                val token = ApiClient.AuthManager.getAuthToken()
                if (token.isEmpty()) {
                    return@withContext Result.failure(Exception("Not authenticated"))
                }
                
                val response = ApiClient.apiService.getJobs("Bearer $token")
                
                if (response.isSuccessful) {
                    response.body()?.data?.let {
                        Result.success(it)
                    } ?: Result.failure(Exception("Empty response"))
                } else {
                    Result.failure(Exception("Failed to get jobs"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    
    suspend fun getJob(id: String): Result<Job> {
        return withContext(Dispatchers.IO) {
            try {
                val token = ApiClient.AuthManager.getAuthToken()
                if (token.isEmpty()) {
                    return@withContext Result.failure(Exception("Not authenticated"))
                }
                
                val response = ApiClient.apiService.getJob("Bearer $token", id)
                
                if (response.isSuccessful) {
                    response.body()?.data?.let {
                        Result.success(it)
                    } ?: Result.failure(Exception("Empty response"))
                } else {
                    Result.failure(Exception("Failed to get job"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    
    suspend fun scrapeJobs(keywords: List<String>, locations: List<String>): Result<List<Job>> {
        return withContext(Dispatchers.IO) {
            try {
                val token = ApiClient.AuthManager.getAuthToken()
                if (token.isEmpty()) {
                    return@withContext Result.failure(Exception("Not authenticated"))
                }
                
                val response = ApiClient.apiService.scrapeJobs(
                    "Bearer $token",
                    ScrapeJobsRequest(keywords, locations)
                )
                
                if (response.isSuccessful) {
                    response.body()?.data?.let {
                        Result.success(it)
                    } ?: Result.failure(Exception("Empty response"))
                } else {
                    Result.failure(Exception("Failed to scrape jobs"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    
    suspend fun applyToJob(jobId: String, resumeId: String): Result<JobApplication> {
        return withContext(Dispatchers.IO) {
            try {
                val token = ApiClient.AuthManager.getAuthToken()
                if (token.isEmpty()) {
                    return@withContext Result.failure(Exception("Not authenticated"))
                }
                
                val response = ApiClient.apiService.applyToJob(
                    "Bearer $token",
                    ApplyJobRequest(jobId, resumeId)
                )
                
                if (response.isSuccessful) {
                    response.body()?.data?.let {
                        Result.success(it)
                    } ?: Result.failure(Exception("Empty response"))
                } else {
                    Result.failure(Exception("Failed to apply to job"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
}