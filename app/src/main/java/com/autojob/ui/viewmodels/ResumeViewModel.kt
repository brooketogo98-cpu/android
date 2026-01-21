package com.autojob.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.autojob.data.model.Resume
import com.autojob.data.repository.ResumeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ResumeViewModel @Inject constructor(
    private val resumeRepository: ResumeRepository
) : ViewModel() {
    
    var resumes: List<Resume> by kotlin.properties.Delegates.observable(emptyList()) { _, _, _ ->
        // Update UI when resumes change
    }
    
    var activeResume: Resume? by kotlin.properties.Delegates.observable<Resume?>(null) { _, _, _ ->
        // Update UI when active resume changes
    }
    
    var errorMessage: String? by kotlin.properties.Delegates.observable<String?>(null) { _, _, _ ->
        // Update UI when error changes
    }
    
    var isLoading: Boolean by kotlin.properties.Delegates.observable(false) { _, _, _ ->
        // Update UI when loading state changes
    }
    
    fun loadResumes() {
        viewModelScope.launch {
            isLoading = true
            val result = resumeRepository.getResumes()
            
            result.fold(
                onSuccess = {
                    resumes = it
                    activeResume = it.find { resume -> resume.isActive }
                },
                onFailure = {
                    errorMessage = it.localizedMessage
                }
            )
            isLoading = false
        }
    }
    
    fun uploadResume(filePath: String, onComplete: (Boolean) -> Unit) {
        viewModelScope.launch {
            isLoading = true
            val result = resumeRepository.uploadResume(java.io.File(filePath))
            
            result.fold(
                onSuccess = {
                    loadResumes()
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
    
    fun activateResume(id: String, onComplete: (Boolean) -> Unit) {
        viewModelScope.launch {
            isLoading = true
            val result = resumeRepository.activateResume(id)
            
            result.fold(
                onSuccess = {
                    loadResumes()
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
    
    fun deleteResume(id: String, onComplete: (Boolean) -> Unit) {
        viewModelScope.launch {
            isLoading = true
            val result = resumeRepository.deleteResume(id)
            
            result.fold(
                onSuccess = {
                    loadResumes()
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