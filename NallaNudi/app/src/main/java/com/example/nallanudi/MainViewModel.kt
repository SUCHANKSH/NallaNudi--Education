package com.example.nallanudi

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.nallanudi.data.AppDatabase
import com.example.nallanudi.data.WordEntity
import com.example.nallanudi.data.WordRepository
import com.example.nallanudi.network.RetrofitClient
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: WordRepository
    
    private val _searchResult = MutableStateFlow<SearchResult>(SearchResult.Idle)
    val searchResult: StateFlow<SearchResult> = _searchResult.asStateFlow()

    private val _wordOfTheDay = MutableStateFlow<WordEntity?>(null)
    val wordOfTheDay: StateFlow<WordEntity?> = _wordOfTheDay.asStateFlow()

    private val _filteredWords = MutableStateFlow<List<WordEntity>>(emptyList())
    val filteredWords: StateFlow<List<WordEntity>> = _filteredWords.asStateFlow()

    private val _currentCategory = MutableStateFlow("All")
    val currentCategory: StateFlow<String> = _currentCategory.asStateFlow()

    private var filterJob: Job? = null

    init {
        val database = AppDatabase.getDatabase(application)
        repository = WordRepository(database.wordDao(), RetrofitClient.apiService, GEMINI_API_KEY)
        preloadData()
        loadWordOfTheDay()
        observeCategoryChanges()
    }

    private fun observeCategoryChanges() {
        viewModelScope.launch {
            _currentCategory.collectLatest { category ->
                updateFilteredWords(category)
            }
        }
    }

    private fun updateFilteredWords(category: String) {
        filterJob?.cancel()
        filterJob = viewModelScope.launch {
            when (category) {
                "All" -> repository.searchWords("").collect { _filteredWords.value = it }
                "Favorites", "My List" -> repository.getFavoriteWords().collect { _filteredWords.value = it }
                "History" -> repository.getSearchHistory().collect { _filteredWords.value = it }
                else -> repository.getWordsByCategory(category).collect { _filteredWords.value = it }
            }
        }
    }

    fun setCategoryFilter(category: String) {
        if (_currentCategory.value != category) {
            _currentCategory.value = category
            // Reset search result to avoid leakage across categories
            _searchResult.value = SearchResult.Idle
        }
    }

    private fun loadWordOfTheDay() {
        viewModelScope.launch {
            val random = repository.getRandomWord()
            _wordOfTheDay.value = random
        }
    }

    fun searchWord(word: String) {
        val query = word.trim()
        if (query.isBlank()) {
            _searchResult.value = SearchResult.Idle
            return
        }
        
        viewModelScope.launch {
            _searchResult.value = SearchResult.Loading
            val result = repository.getWord(query)
            if (result != null) {
                _searchResult.value = SearchResult.Success(result, isFromAi = false)
            } else {
                val aiResult = repository.fetchFromGemini(query)
                if (aiResult != null) {
                    _searchResult.value = SearchResult.Success(aiResult, isFromAi = true)
                } else {
                    _searchResult.value = SearchResult.Error("Word not found offline and AI search failed. Check your internet connection.")
                }
            }
        }
    }

    fun clearSearch() {
        _searchResult.value = SearchResult.Idle
    }

    fun toggleFavorite(word: WordEntity) {
        viewModelScope.launch {
            repository.toggleFavorite(word)
            val current = _searchResult.value
            if (current is SearchResult.Success && current.word.englishWord == word.englishWord) {
                _searchResult.value = current.copy(word = word.copy(isFavorite = !word.isFavorite))
            }
        }
    }

    private fun preloadData() {
        viewModelScope.launch {
            val database = AppDatabase.getDatabase(getApplication())
            val dao = database.wordDao()
            val initialWords = listOf(
                WordEntity("Algorithm", "ಅಲ್ಗಾರಿದಮ್", "Al-go-ri-thm", "ಸಮಸ್ಯೆಯನ್ನು ಹಂತ ಹಂತವಾಗಿ ಪರಿಹರಿಸುವ ಕ್ರಮಬದ್ಧ ವಿಧಾನ.", "Computer Science"),
                WordEntity("Gravity", "ಗುರುತ್ವಾಕರ್ಷಣೆ", "Gra-vi-ty", "ವಸ್ತುಗಳನ್ನು ಭೂಮಿಯ ಕೇಂದ್ರದ ಕಡೆಗೆ ಎಳೆಯುವ ನೈಸರ್ಗಿಕ ಶಕ್ತಿ.", "Science"),
                WordEntity("Photosynthesis", "ದ್ಯುತಿಸಂಶ್ಲೇಷಣೆ", "Pho-to-syn-the-sis", "ಸಸ್ಯಗಳು ಸೂರ್ಯನ ಬೆಳಕನ್ನು ಬಳಸಿ ಆಹಾರ ತಯಾರಿಸುವ ಪ್ರಕ್ರಿಯೆ.", "Biology"),
                WordEntity("Trigonometry", "ತ್ರಿಕೋನಮಿತಿ", "Tri-go-no-me-try", "ತ್ರಿಕೋನಗಳ ಬಾಹುಗಳು ಮತ್ತು ಕೋನಗಳ ನಡುವಿನ ಸಂಬಂಧದ ಗಣಿತ.", "Mathematics"),
                WordEntity("Database", "ದತ್ತಸಂಚಯ", "Da-ta-base", "ಗಣಕಯಂತ್ರದಲ್ಲಿ ವ್ಯವಸ್ಥಿತವಾಗಿ ಸಂಗ್ರಹಿಸಲಾದ ಮಾಹಿತಿಯ ಗುಂಪು.", "Computer Science"),
                WordEntity("Compiler", "ಕಂಪೈಲರ್", "Com-pi-ler", "ಪ್ರೋಗ್ರಾಮಿಂಗ್ ಭಾಷೆಯನ್ನು ಯಂತ್ರ ಭಾಷೆಗೆ ಬದಲಿಸುವ ಪ್ರೋಗ್ರಾಂ.", "Computer Science"),
                WordEntity("Market", "ಮಾರುಕಟ್ಟೆ", "Mar-ket", "ಸರಕು ಮತ್ತು ಸೇವೆಗಳ ಖರೀದಿ ಮತ್ತು ಮಾರಾಟ ನಡೆಯುವ ಸ್ಥಳ.", "Commerce"),
                WordEntity("Account", "ಖಾತೆ", "Ac-count", "ಹಣಕಾಸಿನ ವ್ಯವಹಾರಗಳ ದಾಖಲೆ.", "Commerce"),
                WordEntity("Software", "ತಂತ್ರಾಂಶ", "Soft-ware", "ಗಣಕಯಂತ್ರವು ಕೆಲಸ ಮಾಡಲು ನೀಡುವ ಸೂಚನೆಗಳ ಗುಂಪು.", "Computer Science"),
                WordEntity("Hardware", "ಹಾರ್ಡ್‌ವೇರ್", "Hard-ware", "ಗಣಕಯಂತ್ರದ ಭೌತಿಕ ಭಾಗಗಳು.", "Computer Science"),
                WordEntity("Molecule", "ಅಣು", "Mo-le-cule", "ಪರಮಾಣುಗಳು ಸೇರಿದಾಗ ಉಂಟಾಗುವ ಅತ್ಯಂತ ಚಿಕ್ಕ ಘಟಕ.", "Science"),
                WordEntity("Force", "ಬಲ", "Force", "ವಸ್ತುವನ್ನು ತಳ್ಳುವುದು ಅಥವಾ ಎಳೆಯುವುದು.", "Science"),
                WordEntity("Energy", "ಶಕ್ತಿ", "E-ner-gy", "ಕೆಲಸ ಮಾಡಲು ಬೇಕಾಗುವ ಸಾಮರ್ಥ್ಯ.", "Science"),
                WordEntity("Velocity", "ವೇಗ", "Ve-loc-i-ty", "ನಿರ್ದಿಷ್ಟ ದಿಕ್ಕಿನಲ್ಲಿ ವಸ್ತುವಿನ ವೇಗ.", "Science"),
                WordEntity("Cell", "ಜೀವಕೋಶ", "Cell", "ಜೀವಿಗಳ ರಚನಾತ್ಮಕ ಮತ್ತು ಕ್ರಿಯಾತ್ಮಕ ಘಟಕ.", "Biology"),
                WordEntity("DNA", "ಡಿಎನ್ಎ", "D-N-A", "ಜೀವಿಗಳ ಆನುವಂಶಿಕ ಮಾಹಿತಿಯನ್ನು ಹೊತ್ತಿರುವ ಅಣು.", "Biology"),
                WordEntity("Ecosystem", "ಪರಿಸರ ವ್ಯವಸ್ಥೆ", "E-co-sys-tem", "ಜೀವಿಗಳು ಮತ್ತು ಪರಿಸರದ ನಡುವಿನ ಪರಸ್ಪರ ಕ್ರಿಯೆ.", "Biology"),
                WordEntity("Inflation", "ಹಣದುಬ್ಬರ", "In-fla-tion", "ಸರಕುಗಳ ಬೆಲೆ ಏರಿಕೆ ಮತ್ತು ಹಣದ ಮೌಲ್ಯ ಕುಸಿತ.", "Commerce"),
                WordEntity("Audit", "ಲೆಕ್ಕಪರಿಶೋಧನೆ", "Au-dit", "ಹಣಕಾಸಿನ ದಾಖಲೆಗಳ ವ್ಯವಸ್ಥಿತ ಪರಿಶೀಲನೆ.", "Commerce"),
                WordEntity("Interest", "ಬಡ್ಡಿ", "In-ter-est", "ಸಾಲ ಪಡೆದ ಹಣಕ್ಕೆ ನೀಡುವ ಹೆಚ್ಚುವರಿ ಹಣ.", "Commerce"),
                WordEntity("Algebra", "ಬೀಜಗಣಿತ", "Al-ge-bra", "ಅಕ್ಷರಗಳು ಮತ್ತು ಚಿಹ್ನೆಗಳನ್ನು ಬಳಸುವ ಗಣಿತ.", "Mathematics"),
                WordEntity("Geometry", "ಜ್ಯಾಮಿತಿ", "Ge-om-e-try", "ಆಕಾರಗಳು ಮತ್ತು ಗಾತ್ರಗಳ ಅಧ್ಯಯನ.", "Mathematics"),
                WordEntity("Statistics", "ಸಂಖ್ಯಾಶಾಸ್ತ್ರ", "Sta-tis-tics", "ದತ್ತಾಂಶಗಳ ಸಂಗ್ರಹಣೆ ಮತ್ತು ವಿಶ್ಲೇಷಣೆಯ ವಿಜ್ಞಾನ.", "Mathematics"),
                WordEntity("Binary", "ಬೈನರಿ", "Bi-na-ry", "0 och 1 ಅಂಕಿಗಳನ್ನು ಬಳಸುವ ಪದ್ಧತಿ.", "Computer Science"),
                WordEntity("Network", "ಜಾಲಬಂಧ", "Net-work", "ಸಂಪರ್ಕ ಹೊಂದಿರುವ ಗಣಕಯಂತ್ರಗಳ ಗುಂಪು.", "Computer Science"),
                WordEntity("Atom", "ಪರಮಾಣು", "A-tom", "ಮೂಲವಸ್ತುವಿನ ಅತ್ಯಂತ ಚಿಕ್ಕ ಕಣ.", "Science"),
                WordEntity("Equation", "ಸಮೀಕರಣ", "E-qua-tion", "ಎರಡು ಗಣಿತದ ಅಭಿವ್ಯಕ್ತಿಗಳು ಸಮನಾಗಿವೆ ಎಂದು ತೋರಿಸುವುದು.", "Mathematics"),
                WordEntity("Bacteria", "ಬ್ಯಾಕ್ಟೀರಿಯಾ", "Bac-te-ri-a", "ಒಂದು ಜೀವಕೋಶದ ಅತಿ ಸೂಕ್ಷ್ಮ ಜೀವಿಗಳು.", "Biology"),
                WordEntity("Capital", "ಬಂಡವಾಳ", "Cap-i-tal", "ವ್ಯಾಪಾರ ಹೂಡುವ ಹಣ ಅಥವಾ ಆಸ್ತಿ.", "Commerce"),
                WordEntity("Profit", "ಲಾಭ", "Prof-it", "ವ್ಯಾಪಾರದಲ್ಲಿ ಬರುವ ಹೆಚ್ಚಿನ ಆದಾಯ.", "Commerce"),
                WordEntity("Loss", "ನಷ್ಟ", "Loss", "ವ್ಯಾಪಾರದಲ್ಲಿ ಆದಾಯಕ್ಕಿಂತ ಹೆಚ್ಚಿನ ಖರ್ಚು.", "Commerce"),
                WordEntity("Cloud Computing", "ಕ್ಲೌಡ್ ಕಂಪ್ಯೂಟಿಂಗ್", "Cloud Com-pu-ting", "ಇಂಟರ್ನೆಟ್ ಮೂಲಕ ಸರ್ವರ್ ಸೇವೆಗಳನ್ನು ಪಡೆಯುವುದು.", "Computer Science"),
                WordEntity("Encryption", "ಗೂಢಲಿಪೀಕರಣ", "En-cryp-tion", "ಮಾಹಿತಿಯನ್ನು ರಹಸ್ಯವಾಗಿಡಲು ಕೋಡ್ ಆಗಿ ಬದಲಿಸುವುದು.", "Computer Science"),
                WordEntity("Mutation", "ವಿಕೃತಿ", "Mu-ta-tion", "ಜೀನ್ ಅಥವಾ ಡಿಎನ್ಎ ರಚನೆಯಲ್ಲಿ ಆಗುವ ಬದಲಾವಣೆ.", "Biology"),
                WordEntity("Osmosis", "ಅಭಿಸರಣೆ", "Os-mo-sis", "ದ್ರವವು ತೆಳುವಾದ ಪದರದ ಮೂಲಕ ಹರಿಯುವ ಪ್ರಕ್ರಿಯೆ.", "Biology"),
                WordEntity("Friction", "ಘರ್ಷಣೆ", "Fric-tion", "ಮೇಲ್ಮೈಗಳ ನಡುವಿನ ಚಲನೆಯನ್ನು ವಿರೋಧಿಸುವ ಶಕ್ತಿ.", "Science"),
                WordEntity("Magnetism", "ಕಾಂತೀಯತೆ", "Mag-net-ism", "ಕಾಂತವು ಕಬ್ಬಿಣದ ವಸ್ತುಗಳನ್ನು ಆಕರ್ಷಿಸುವ ಶಕ್ತಿ.", "Science"),
                WordEntity("Ratio", "ಅನುಪಾತ", "Ra-ti-o", "ಎರಡು ಸಂಖ್ಯೆಗಳ ನಡುವಿನ ಹೋಲಿಕೆ.", "Mathematics"),
                WordEntity("Percentage", "ಶೇಕಡಾವಾರು", "Per-cent-age", "ನೂರಕ್ಕೆ ಎಷ್ಟು ಎಂಬುದನ್ನು ಸೂಚಿಸುವ ಸಂಖ್ಯೆ.", "Mathematics"),
                WordEntity("Asset", "ಆಸ್ತಿ", "As-set", "ಸಂಸ್ಥೆಯ ಮಾಲೀಕತ್ವದಲ್ಲಿರುವ ಬೆಲೆಬಾಳುವ ವಸ್ತು.", "Commerce"),
                WordEntity("Liability", "ಹೊಣೆಗಾರಿಕೆ", "Li-a-bil-i-ty", "ಸಂಸ್ಥೆಯು ಇತರರಿಗೆ ನೀಡಬೇಕಾದ ಹಣ.", "Commerce"),
                WordEntity("Protocol", "ಪ್ರೋಟೋಕಾಲ್", "Pro-to-col", "ಮಾಹಿತಿ ವಿನಿಮಯಕ್ಕಾಗಿ ಇರುವ ನಿಯಮಗಳ ಗುಂಪು.", "Computer Science"),
                WordEntity("Variable", "ಚರಾಂಶ", "Var-i-a-ble", "ಮೌಲ್ಯವು ಬದಲಾಗಬಹುದಾದ ಗಣಿತದ ಅಂಶ.", "Mathematics"),
                WordEntity("Species", "ಪ್ರಭೇದ", "Spe-cies", "ಒಂದೇ ತರಹದ ಜೀವಿಗಳ ಗುಂಪು.", "Biology"),
                WordEntity("Refraction", "ವಕ್ರೀಭವನ", "Re-frac-tion", "ಬೆಳಕು ಒಂದು ಮಾಧ್ಯಮದಿಂದ ಇನ್ನೊಂದಕ್ಕೆ ಹೋದಾಗ ಬಾಗುವಿಕೆ.", "Science"),
                WordEntity("Tax", "ತೆರಿಗೆ", "Tax", "ಸರ್ಕಾರಕ್ಕೆ ನೀಡುವ ಕಡ್ಡಾಯ ಹಣ.", "Commerce"),
                WordEntity("Operating System", "ಕಾರ್ಯಾಚರಣಾ ವ್ಯವಸ್ಥೆ", "Op-er-a-ting Sys-tem", "ಹಾರ್ಡ್‌ವೇರ್ ಮತ್ತು ಸಾಫ್ಟ್‌ವೇರ್ ನಡುವೆ ಸಂಪರ್ಕ ಕಲ್ಪಿಸುವ ಪ್ರಮುಖ ಸಾಫ್ಟ್‌ವೇರ್.", "Computer Science"),
                WordEntity("Function", "ಫಂಕ್ಷನ್", "Func-tion", "ನಿರ್ದಿಷ್ಟ ಕೆಲಸ ಮಾಡುವ ಕೋಡ್‌ನ ಭಾಗ.", "Computer Science"),
                WordEntity("Evolution", "ವಿಕಾಸ", "E-vo-lu-tion", "ಜೀವಿಗಳು ಕಾಲಕ್ರಮೇಣ ಬದಲಾಗುವ ಪ್ರಕ್ರಿಯೆ.", "Biology"),
                WordEntity("Mole", "ಮೋಲ್", "Mole", "ಮೂಲವಸ್ತುವಿನ ಪ್ರಮಾಣವನ್ನು ಅಳೆಯುವ ಮಾನ.", "Science"),
                WordEntity("Calculus", "ಕಲನಶಾಸ್ತ್ರ", "Cal-cu-lus", "ಬದಲಾವಣೆಗಳ ಅಧ್ಯಯನ ಮಾಡುವ ಗಣಿತದ ಭಾಗ.", "Mathematics"),
                WordEntity("Internet", "ಅಂತರ್ಜಾಲ", "In-ter-net", "ವಿಶ್ವದಾದ್ಯಂತ ಗಣಕಯಂತ್ರಗಳನ್ನು ಸಂಪರ್ಕಿಸುವ ಜಾಲ.", "Computer Science"),
                WordEntity("Cybersecurity", "ಸೈಬರ್ ಸುರಕ್ಷತೆ", "Cy-ber-se-cu-ri-ty", "ಡಿಜಿಟಲ್ ವ್ಯವಸ್ಥೆಗಳನ್ನು ದಾಳಿಗಳಿಂದ ರಕ್ಷಿಸುವುದು.", "Computer Science"),
                WordEntity("Botany", "ಸಸ್ಯಶಾಸ್ತ್ರ", "Bot-a-ny", "ಸಸ್ಯಗಳ ಬಗ್ಗೆ ಅಧ್ಯಯನ ಮಾಡುವ ವಿಜ್ಞಾನ.", "Biology"),
                WordEntity("Zoology", "ಪ್ರಾಣಿಶಾಸ್ತ್ರ", "Zo-ol-o-gy", "ಪ್ರಾಣಿಗಳ ಬಗ್ಗೆ ಅಧ್ಯಯನ ಮಾಡುವ ವಿಜ್ಞಾನ.", "Biology"),
                WordEntity("Microscope", "ಸೂಕ್ಷ್ಮದರ್ಶಕ", "Mi-cro-scope", "ಕಣ್ಣಿಗೆ ಕಾಣದ ಸಣ್ಣ ವಸ್ತುಗಳನ್ನು ನೋಡಲು ಬಳಸುವ ಸಾಧನ.", "Science")
            )
            dao.insertWords(initialWords)
        }
    }
}
