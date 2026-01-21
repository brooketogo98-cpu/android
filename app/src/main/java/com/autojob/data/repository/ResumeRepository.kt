package com.autojob.data.repository

import com.autojob.data.ApiClient
import com.autojob.data.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File

class ResumeRepository {
    
    suspend fun uploadResume(file: File): Result<Resume> {
        return withContext(Dispatchers.IO) {
            try {
                val token = ApiClient.AuthManager.getAuthToken()
                if (token.isEmpty()) {
                    return@withContext Result.failure(Exception("Not authenticated"))
                }
                
                val requestFile = file.asRequestBody()
                val body = MultipartBody.Part.createFormData("resume", file.name, requestFile)
                
                val response = ApiClient.apiService.uploadResume("Bearer $token", body)
                
                if (response.isSuccessful) {
                    response.body()?.data?.let {
                        Result.success(it)
                    } ?: Result.failure(Exception("Empty response"))
                } else {
                    Result.failure(Exception("Failed to upload resume"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    
    suspend fun getResumes(): Result<List<Resume>> {
        return withContext(Dispatchers.IO) {
            try {
                val token = ApiClient.AuthManager.getAuthToken()
                if (token.isEmpty()) {
                    return@withContext Result.failure(Exception("Not authenticated"))
                }
                
                val response = ApiClient.apiService.getResumes("Bearer $token")
                
                if (response.isSuccessful) {
                    response.body()?.data?.let {
                        Result.success(it)
                    } ?: Result.failure(Exception("Empty response"))
                } else {
                    Result.failure(Exception("Failed to get resumes"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    
    suspend fun getResume(id: String): Result<Resume> {
        return withContext(Dispatchers.IO) {
            try {
                val token = ApiClient.AuthManager.getAuthToken()
                if (token.isEmpty()) {
                    return@withContext Result.failure(Exception("Not authenticated"))
                }
                
                val response = ApiClient.apiService.getResume("Bearer $token", id)
                
                if (response.isSuccessful) {
                    response.body()?.data?.let {
                        Result.success(it)
                    } ?: Result.failure(Exception("Empty response"))
                } else {
                    Result.failure(Exception("Failed to get resume"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    
    suspend fun activateResume(id: String): Result<Resume> {
        return withContext(Dispatchers.IO) {
            try {
                val token = ApiClient.AuthManager.getAuthToken()
                if (token.isEmpty()) {
                    return@withContext Result.failure(Exception("Not authenticated"))
                }
                
                val response = ApiClient.apiService.activateResume("Bearer $token", id)
                
                if (response.isSuccessful) {
                    response.body()?.data?.let {
                        Result.success(it)
                    } ?: Result.failure(Exception("Empty response"))
                } else {
                    Result.failure(Exception("Failed to activate resume"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    
    suspend fun deleteResume(id: String): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                val token = ApiClient.AuthManager.getAuthToken()
                if (token.isEmpty()) {
                    return@withContext Result.failure(Exception("Not authenticated"))
                }
                
                val response = ApiClient.apiService.deleteResume("Bearer $token", id)
                
                if (response.isSuccessful) {
                    Result.success(Unit)
                } else {
                    Result.failure(Exception("Failed to delete resume"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
}