package com.example.nallanudi

import com.example.nallanudi.data.WordEntity

sealed class SearchResult {
    object Idle : SearchResult()
    object Loading : SearchResult()
    data class Success(val word: WordEntity, val isFromAi: Boolean) : SearchResult()
    data class Error(val message: String) : SearchResult()
}
