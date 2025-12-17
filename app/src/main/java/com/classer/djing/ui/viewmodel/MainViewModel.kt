package com.classer.djing.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.classer.djing.data.FileAnalyzer
import com.classer.djing.data.FileOperationResult
import com.classer.djing.data.TagManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class UiState(
    val isLoading: Boolean = false,
    val tags: Set<String> = emptySet(),
    val lastAnalysisResult: FileOperationResult? = null,
    val errorMessage: String? = null,
    val showAddTagDialog: Boolean = false
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val tagManager = TagManager(application)
    private val fileAnalyzer = FileAnalyzer(tagManager)
    
    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()
    
    init {
        viewModelScope.launch {
            tagManager.initializeDefaultTags()
            tagManager.tags.collect { tags ->
                _uiState.value = _uiState.value.copy(tags = tags)
            }
        }
    }
    
    fun startAnalysis() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                val result = fileAnalyzer.analyzeAndOrganize()
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    lastAnalysisResult = result
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Erreur: ${e.message}"
                )
            }
        }
    }
    
    fun addTag(tag: String) {
        if (tag.isBlank()) return
        
        val normalizedTag = if (!tag.endsWith("_")) {
            "${tag}_"
        } else {
            tag
        }
        
        viewModelScope.launch {
            try {
                tagManager.addTag(normalizedTag)
                _uiState.value = _uiState.value.copy(showAddTagDialog = false)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "Erreur lors de l'ajout du tag: ${e.message}"
                )
            }
        }
    }
    
    fun removeTag(tag: String) {
        viewModelScope.launch {
            try {
                tagManager.removeTag(tag)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "Erreur lors de la suppression du tag: ${e.message}"
                )
            }
        }
    }
    
    fun showAddTagDialog() {
        _uiState.value = _uiState.value.copy(showAddTagDialog = true)
    }
    
    fun hideAddTagDialog() {
        _uiState.value = _uiState.value.copy(showAddTagDialog = false)
    }
    
    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
    
    fun showPermissionError() {
        _uiState.value = _uiState.value.copy(
            errorMessage = "Les permissions de stockage sont nécessaires pour utiliser l'application"
        )
    }
}

