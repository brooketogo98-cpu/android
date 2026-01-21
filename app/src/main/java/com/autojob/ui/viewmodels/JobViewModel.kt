package com.autojob.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.autojob.data.model.Job
import com.autojob.data.repository.JobRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class JobViewModel @Inject constructor(
    private val jobRepository: JobRepository
) : ViewModel() {
    
    var jobs: List<Job> by kotlin.properties.Delegates.observable(emptyList()) { _, _, _ ->
        // Update UI when jobs change
    }
    
    var errorMessage: String? by kotlin.properties.Delegates.observable<String?>(null) { _, _, _ ->
        // Update UI when error changes
    }
    
    var isLoading: Boolean by kotlin.properties.Delegates.observable(false) { _, _, _ ->
        // Update UI when loading state changes
    }
    
    fun searchJobs(keyword: String?, location: String?, limit: Int = 10) {
        viewModelScope.launch {
            isLoading = true
            val result = jobRepository.searchJobs(keyword, location, limit)
            
            result.fold(
                onSuccess = {
                    jobs = it
                },
                onFailure = {
                    errorMessage = it.localizedMessage
                }
            )
            isLoading = false
        }
    }
    
    fun scrapeJobs(keywords: List<String>, locations: List<String>, onComplete: (Boolean) -> Unit) {
        viewModelScope.launch {
            isLoading = true
            val result = jobRepository.scrapeJobs(keywords, locations)
            
            result.fold(
                onSuccess = {
                    jobs = it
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
    
    fun applyToJob(jobId: String, resumeId: String, onComplete: (Boolean) -> Unit) {
        viewModelScope.launch {
            isLoading = true
            val result = jobRepository.applyToJob(jobId, resumeId)
            
            result.fold(
                onSuccess = {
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