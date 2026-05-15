package com.example.nallanudi

import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.FrameLayout
import android.widget.ImageButton
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.NestedScrollView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.nallanudi.data.WordEntity
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch
import java.util.Locale

class MainActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private val viewModel: MainViewModel by viewModels()

    private var tts: TextToSpeech? = null

    private lateinit var toolbar: MaterialToolbar
    private lateinit var nestedScrollView: NestedScrollView
    private lateinit var editSearch: TextInputEditText
    private lateinit var btnSearch: MaterialButton
    private lateinit var progressBar: ProgressBar

    private lateinit var mainContainer: ViewGroup
    private lateinit var sectionHome: View
    private lateinit var sectionResult: View
    private lateinit var btnBackToHome: MaterialButton

    private lateinit var chipGroupCategories: ChipGroup
    private lateinit var recyclerViewWords: RecyclerView
    private lateinit var wordAdapter: WordAdapter
    private lateinit var txtListHeader: TextView
    private lateinit var txtCategoriesHeader: TextView
    private lateinit var btnStartRevision: MaterialButton

    private lateinit var cardWotd: MaterialCardView
    private lateinit var txtWotdEnglish: TextView
    private lateinit var txtWotdKannada: TextView

    private lateinit var cardResult: MaterialCardView
    private lateinit var txtResultEnglish: TextView
    private lateinit var txtResultCategory: TextView
    private lateinit var txtResultPronunciation: TextView
    private lateinit var txtResultMeaning: TextView
    private lateinit var txtResultExplanation: TextView
    private lateinit var txtSource: TextView
    private lateinit var btnFavorite: ImageButton
    private lateinit var btnSpeak: MaterialButton

    // Revision Views
    private lateinit var sectionRevision: View
    private lateinit var flashcardContainer: FrameLayout
    private lateinit var cardFront: MaterialCardView
    private lateinit var cardBack: MaterialCardView
    private lateinit var btnNextCard: MaterialButton
    private lateinit var btnPrevCard: MaterialButton
    private lateinit var btnExitRevision: MaterialButton
    private lateinit var txtFlashcardCategory: TextView
    private lateinit var txtFlashcardEnglish: TextView
    private lateinit var txtFlashcardPronunciation: TextView
    private lateinit var txtFlashcardMeaning: TextView
    private lateinit var txtFlashcardExplanation: TextView
    private lateinit var txtCardProgress: TextView

    private lateinit var txtMessage: TextView
    private lateinit var viewEmpty: View
    private lateinit var txtEmptyTitle: TextView
    private lateinit var txtEmptyDesc: TextView

    private var currentWord: WordEntity? = null
    private var myWordsList: List<WordEntity> = emptyList()
    
    private var currentRevisionIndex = 0
    private var isFrontVisible = true

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_main)

        initViews()

        setupRecyclerView()

        setupListeners()

        setupBackNavigation()

        observeViewModel()

        tts = TextToSpeech(this, this)

        showHome()
    }

    private fun initViews() {

        toolbar = findViewById(R.id.toolbar)
        nestedScrollView = findViewById(R.id.nestedScrollView)
        editSearch = findViewById(R.id.editSearch)
        btnSearch = findViewById(R.id.btnSearch)
        progressBar = findViewById(R.id.progressBar)

        mainContainer = findViewById(R.id.mainContainer)
        sectionHome = findViewById(R.id.sectionHome)
        sectionResult = findViewById(R.id.sectionResult)
        btnBackToHome = findViewById(R.id.btnBackToHome)

        chipGroupCategories = findViewById(R.id.chipGroupCategories)
        recyclerViewWords = findViewById(R.id.recyclerViewWords)
        txtListHeader = findViewById(R.id.txtListHeader)
        txtCategoriesHeader = findViewById(R.id.txtCategoriesHeader)
        btnStartRevision = findViewById(R.id.btnStartRevision)

        cardWotd = findViewById(R.id.cardWotd)
        txtWotdEnglish = findViewById(R.id.txtWotdEnglish)
        txtWotdKannada = findViewById(R.id.txtWotdKannada)

        cardResult = findViewById(R.id.cardResult)
        txtResultEnglish = findViewById(R.id.txtResultEnglish)
        txtResultCategory = findViewById(R.id.txtResultCategory)
        txtResultPronunciation = findViewById(R.id.txtResultPronunciation)
        txtResultMeaning = findViewById(R.id.txtResultMeaning)
        txtResultExplanation = findViewById(R.id.txtResultExplanation)
        txtSource = findViewById(R.id.txtSource)
        btnFavorite = findViewById(R.id.btnFavorite)
        btnSpeak = findViewById(R.id.btnSpeak)

        // Revision
        sectionRevision = findViewById(R.id.sectionRevision)
        flashcardContainer = findViewById(R.id.flashcardContainer)
        cardFront = findViewById(R.id.cardFront)
        cardBack = findViewById(R.id.cardBack)
        btnNextCard = findViewById(R.id.btnNextCard)
        btnPrevCard = findViewById(R.id.btnPrevCard)
        btnExitRevision = findViewById(R.id.btnExitRevision)
        txtFlashcardCategory = findViewById(R.id.txtFlashcardCategory)
        txtFlashcardEnglish = findViewById(R.id.txtFlashcardEnglish)
        txtFlashcardPronunciation = findViewById(R.id.txtFlashcardPronunciation)
        txtFlashcardMeaning = findViewById(R.id.txtFlashcardMeaning)
        txtFlashcardExplanation = findViewById(R.id.txtFlashcardExplanation)
        txtCardProgress = findViewById(R.id.txtCardProgress)

        txtMessage = findViewById(R.id.txtMessage)
        viewEmpty = findViewById(R.id.viewEmpty)
        txtEmptyTitle = findViewById(R.id.txtEmptyTitle)
        txtEmptyDesc = findViewById(R.id.txtEmptyDesc)
    }

    private fun setupRecyclerView() {

        wordAdapter = WordAdapter { word ->

            displayDetailedWord(word, false)
        }

        recyclerViewWords.layoutManager =
            LinearLayoutManager(this)

        recyclerViewWords.adapter =
            wordAdapter
    }

    private fun setupListeners() {

        btnSearch.setOnClickListener {

            performSearch()
        }

        editSearch.setOnEditorActionListener { _, actionId, _ ->

            if (actionId == EditorInfo.IME_ACTION_SEARCH) {

                performSearch()
                true

            } else {

                false
            }
        }

        btnFavorite.setOnClickListener {
            currentWord?.let { word ->
                viewModel.toggleFavorite(word)
                // Instantly update UI for immediate feedback
                val isNowFavorite = !word.isFavorite
                currentWord = word.copy(isFavorite = isNowFavorite)
                val favIcon = if (isNowFavorite) android.R.drawable.btn_star_big_on else android.R.drawable.btn_star_big_off
                btnFavorite.setImageResource(favIcon)
            }
        }

        btnSpeak.setOnClickListener {

            currentWord?.let {

                speak(it.englishWord)
            }
        }

        cardWotd.setOnClickListener {

            viewModel.wordOfTheDay.value?.let {

                displayDetailedWord(it, false)
            }
        }

        btnBackToHome.setOnClickListener {

            showHome()
        }

        chipGroupCategories.setOnCheckedStateChangeListener { group, checkedIds ->

            if (checkedIds.isNotEmpty()) {

                val chip =
                    group.findViewById<Chip>(checkedIds[0])

                val category =
                    chip?.text?.toString() ?: "All"

                viewModel.setCategoryFilter(category)
            }
        }

        // Revision Listeners
        btnStartRevision.setOnClickListener {
            if (myWordsList.isNotEmpty()) {
                startRevision()
            }
        }

        flashcardContainer.setOnClickListener {
            flipCard()
        }

        btnNextCard.setOnClickListener {
            nextCard()
        }

        btnPrevCard.setOnClickListener {
            prevCard()
        }

        btnExitRevision.setOnClickListener {
            showHome()
        }
    }

    private fun setupBackNavigation() {

        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {

                override fun handleOnBackPressed() {

                    if (sectionResult.visibility == View.VISIBLE || sectionRevision.visibility == View.VISIBLE) {

                        showHome()

                    } else {

                        finish()
                    }
                }
            }
        )
    }

    private fun performSearch() {

        val query =
            editSearch.text.toString().trim()

        if (query.isNotEmpty()) {

            viewModel.searchWord(query)

        } else {

            Toast.makeText(
                this,
                "Please enter a word",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun displayDetailedWord(
        word: WordEntity,
        isFromAi: Boolean
    ) {

        currentWord = word

        displayWordContent(word, isFromAi)

        showResult()
    }

    private fun showHome() {

        sectionHome.visibility = View.VISIBLE
        sectionResult.visibility = View.GONE
        sectionRevision.visibility = View.GONE

        toolbar.navigationIcon = null
        toolbar.setNavigationOnClickListener(null)

        toolbar.title =
            getString(R.string.app_name)

        scrollToTop()
    }

    private fun showResult() {

        sectionHome.visibility = View.GONE
        sectionResult.visibility = View.VISIBLE
        sectionRevision.visibility = View.GONE

        toolbar.setNavigationIcon(
            android.R.drawable.ic_menu_revert
        )
        toolbar.setNavigationOnClickListener { showHome() }

        toolbar.title =
            currentWord?.englishWord ?: "Details"

        scrollToTop()
    }

    private fun scrollToTop() {

        nestedScrollView.scrollTo(0, 0)
    }

    private fun observeViewModel() {

        lifecycleScope.launch {

            repeatOnLifecycle(Lifecycle.State.STARTED) {

                launch {

                    viewModel.searchResult.collect { result ->

                        handleSearchResult(result)
                    }
                }

                launch {

                    viewModel.wordOfTheDay.collect { word ->

                        word?.let {

                            txtWotdEnglish.text =
                                it.englishWord

                            txtWotdKannada.text =
                                it.kannadaMeaning
                        }
                    }
                }

                launch {

                    viewModel.filteredWords.collect { words ->

                        wordAdapter.submitList(words)

                        myWordsList = words
                        updateRevisionButtonVisibility(viewModel.currentCategory.value, words)
                    }
                }

                launch {
                    viewModel.currentCategory.collect { category ->
                        updateRevisionButtonVisibility(category, myWordsList)
                        txtListHeader.text = if (category == "All") "All Technical Terms" else category
                    }
                }
            }
        }
    }

    private fun updateRevisionButtonVisibility(category: String, words: List<WordEntity>) {
        if ((category == "Favorites" || category == "My List") && words.isNotEmpty()) {
            btnStartRevision.visibility = View.VISIBLE
        } else {
            btnStartRevision.visibility = View.GONE
        }
    }

    private fun startRevision() {
        if (myWordsList.isEmpty()) return
        currentRevisionIndex = 0
        showRevision()
        updateFlashcard()
    }

    private fun showRevision() {
        sectionHome.visibility = View.GONE
        sectionResult.visibility = View.GONE
        sectionRevision.visibility = View.VISIBLE
        
        toolbar.title = "Flashcard Revision"
        toolbar.setNavigationIcon(android.R.drawable.ic_menu_revert)
        toolbar.setNavigationOnClickListener { showHome() }
    }

    private fun updateFlashcard() {
        if (currentRevisionIndex !in myWordsList.indices) return
        val word = myWordsList[currentRevisionIndex]
        
        // Reset to front side
        isFrontVisible = true
        cardFront.visibility = View.VISIBLE
        cardFront.alpha = 1f
        cardFront.rotationY = 0f
        cardBack.visibility = View.INVISIBLE
        cardBack.alpha = 0f
        cardBack.rotationY = 0f

        txtFlashcardCategory.text = word.subjectCategory
        txtFlashcardEnglish.text = word.englishWord
        txtFlashcardPronunciation.text = word.pronunciation
        txtFlashcardMeaning.text = word.kannadaMeaning
        txtFlashcardExplanation.text = word.simpleExplanation
        
        txtCardProgress.text = "${currentRevisionIndex + 1} / ${myWordsList.size}"
    }

    private fun flipCard() {
        val outCard = if (isFrontVisible) cardFront else cardBack
        val inCard = if (isFrontVisible) cardBack else cardFront

        outCard.animate()
            .rotationY(if (isFrontVisible) 90f else -90f)
            .alpha(0f)
            .setDuration(150)
            .withEndAction {
                outCard.visibility = View.INVISIBLE
                inCard.visibility = View.VISIBLE
                inCard.rotationY = if (isFrontVisible) -90f else 90f
                inCard.alpha = 0f
                inCard.animate()
                    .rotationY(0f)
                    .alpha(1f)
                    .setDuration(150)
                    .start()
                isFrontVisible = !isFrontVisible
            }
            .start()
    }

    private fun nextCard() {
        if (currentRevisionIndex < myWordsList.size - 1) {
            currentRevisionIndex++
            updateFlashcard()
        } else {
            Toast.makeText(this, "End of revision list", Toast.LENGTH_SHORT).show()
        }
    }

    private fun prevCard() {
        if (currentRevisionIndex > 0) {
            currentRevisionIndex--
            updateFlashcard()
        }
    }

    private fun handleSearchResult(
        result: SearchResult
    ) {

        when (result) {

            is SearchResult.Idle -> {

                progressBar.visibility = View.GONE
            }

            is SearchResult.Loading -> {

                progressBar.visibility = View.VISIBLE
            }

            is SearchResult.Success -> {

                progressBar.visibility = View.GONE

                currentWord = result.word

                displayWordContent(
                    result.word,
                    result.isFromAi
                )

                showResult()
            }

            is SearchResult.Error -> {

                progressBar.visibility = View.GONE

                Toast.makeText(
                    this,
                    result.message,
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun displayWordContent(
        word: WordEntity,
        isFromAi: Boolean
    ) {

        txtResultEnglish.text =
            word.englishWord

        txtResultCategory.text =
            word.subjectCategory

        txtResultPronunciation.text =
            word.pronunciation

        txtResultMeaning.text =
            word.kannadaMeaning

        txtResultExplanation.text =
            word.simpleExplanation

        txtSource.text =
            if (isFromAi) {
                "Source: Gemini AI"
            } else {
                "Source: Offline Database"
            }

        val favIcon =
            if (word.isFavorite) {
                android.R.drawable.btn_star_big_on
            } else {
                android.R.drawable.btn_star_big_off
            }

        btnFavorite.setImageResource(favIcon)
    }

    private fun speak(text: String) {

        tts?.speak(
            text,
            TextToSpeech.QUEUE_FLUSH,
            null,
            null
        )
    }

    override fun onInit(status: Int) {

        if (status == TextToSpeech.SUCCESS) {

            tts?.language = Locale.US
        }
    }

    override fun onDestroy() {

        tts?.stop()

        tts?.shutdown()

        super.onDestroy()
    }
}
