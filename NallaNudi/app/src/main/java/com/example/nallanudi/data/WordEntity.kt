package com.example.nallanudi.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "words")
data class WordEntity(
    @PrimaryKey
    val englishWord: String,
    val kannadaMeaning: String,
    val pronunciation: String,
    val simpleExplanation: String,
    val subjectCategory: String,
    val isFavorite: Boolean = false,
    val lastSearchedTimestamp: Long = 0L
)
