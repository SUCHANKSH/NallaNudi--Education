package com.example.nallanudi.data

import com.example.nallanudi.network.GeminiApiService
import com.example.nallanudi.network.GeminiRequest
import com.example.nallanudi.network.Content
import com.example.nallanudi.network.Part
import kotlinx.coroutines.flow.Flow
import org.json.JSONObject

class WordRepository(
    private val wordDao: WordDao,
    private val apiService: GeminiApiService,
    private val apiKey: String
) {
    fun searchWords(query: String): Flow<List<WordEntity>> = wordDao.searchWords(query)
    fun getWordsByCategory(category: String): Flow<List<WordEntity>> = wordDao.getWordsByCategory(category)
    fun getFavoriteWords(): Flow<List<WordEntity>> = wordDao.getFavoriteWords()
    fun getSearchHistory(): Flow<List<WordEntity>> = wordDao.getSearchHistory()
    suspend fun getRandomWord(): WordEntity? = wordDao.getRandomWord()

    suspend fun getWord(word: String): WordEntity? {
        val localWord = wordDao.getWord(word)
        if (localWord != null) {
            wordDao.updateWord(localWord.copy(lastSearchedTimestamp = System.currentTimeMillis()))
            return localWord
        }
        return null
    }

    suspend fun fetchFromGemini(word: String): WordEntity? {
        val prompt = """
            Provide a technical definition for the English word '$word' in the following JSON format:
            {
              "englishWord": "$word",
              "kannadaMeaning": "short Kannada meaning",
              "pronunciation": "English pronunciation in Kannada script",
              "simpleExplanation": "Simple explanation in Kannada",
              "subjectCategory": "One of: Science, Mathematics, Commerce, Biology, Computer Science"
            }
            Only return the JSON code block.
        """.trimIndent()

        val request = GeminiRequest(contents = listOf(Content(parts = listOf(Part(prompt)))))
        try {
            val response = apiService.generateContent(apiKey, request)
            if (response.isSuccessful) {
                val aiText = response.body()?.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                if (aiText != null) {
                    val jsonStr = if (aiText.contains("```json")) {
                        aiText.substringAfter("```json").substringBefore("```").trim()
                    } else if (aiText.contains("{")) {
                        aiText.substring(aiText.indexOf("{"), aiText.lastIndexOf("}") + 1)
                    } else aiText
                    
                    val json = JSONObject(jsonStr)
                    val wordEntity = WordEntity(
                        englishWord = json.getString("englishWord"),
                        kannadaMeaning = json.getString("kannadaMeaning"),
                        pronunciation = json.getString("pronunciation"),
                        simpleExplanation = json.getString("simpleExplanation"),
                        subjectCategory = json.getString("subjectCategory"),
                        lastSearchedTimestamp = System.currentTimeMillis()
                    )
                    wordDao.insertWord(wordEntity)
                    return wordEntity
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return null
    }

    suspend fun toggleFavorite(word: WordEntity) {
        wordDao.updateWord(word.copy(isFavorite = !word.isFavorite))
    }
}
