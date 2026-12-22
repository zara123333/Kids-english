package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.audio.OfflineSpeaker
import com.example.data.LocalizedUiStrings
import com.example.data.OfflinePrefs
import com.example.data.WordRepository
import com.example.model.AppLanguage
import com.example.model.AppTab
import com.example.model.FunWord
import com.example.model.QuizQuestion
import com.example.model.SavedFilter
import com.example.model.UiStrings
import com.example.model.WordCategory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class WordPopUiState(
    val language: AppLanguage = AppLanguage.EN,
    val strings: UiStrings = LocalizedUiStrings.forLanguage(AppLanguage.EN),
    val currentTab: AppTab = AppTab.EXPLORE,
    val selectedCategory: WordCategory = WordCategory.ALL,
    val selectedLetter: Char? = null,
    val searchQuery: String = "",
    val allWords: List<FunWord> = WordRepository.allWords,
    val filteredWords: List<FunWord> = WordRepository.allWords,
    val wordOfDay: FunWord = WordRepository.wordOfTheDay(),
    val expandedWordId: String? = null,
    val detailWord: FunWord? = null,
    val favoriteIds: Set<String> = emptySet(),
    val discoveredIds: Set<String> = emptySet(),
    val savedFilter: SavedFilter = SavedFilter.FAVORITES,
    val stars: Int = 0,
    val streak: Int = 0,
    val bestStreak: Int = 0,
    val isLanguageSheetOpen: Boolean = false,
    val isDarkMode: Boolean = false,
    val confettiBurstKey: Int = 0,
    val quizQuestion: QuizQuestion = WordRepository.generateQuizQuestion(),
    val quizSelectedWordId: String? = null,
    val quizIsCorrect: Boolean? = null,
    val quizWobbleKey: Int = 0
)

class WordPopViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = OfflinePrefs(application)
    val speaker = OfflineSpeaker(application)

    private val _uiState = MutableStateFlow(createInitialState())
    val uiState: StateFlow<WordPopUiState> = _uiState.asStateFlow()

    val speakingWordId: StateFlow<String?> = speaker.speakingWordId

    private fun createInitialState(): WordPopUiState {
        val lang = prefs.getLanguage()
        val favorites = prefs.getFavoriteIds()
        val discovered = prefs.getDiscoveredIds()
        val stars = prefs.getStars()
        val bestStreak = prefs.getBestStreak()
        val darkMode = prefs.isDarkMode()
        return WordPopUiState(
            language = lang,
            strings = LocalizedUiStrings.forLanguage(lang),
            allWords = WordRepository.allWords,
            filteredWords = WordRepository.allWords,
            wordOfDay = WordRepository.wordOfTheDay(),
            favoriteIds = favorites,
            discoveredIds = discovered,
            stars = stars,
            bestStreak = bestStreak,
            isDarkMode = darkMode,
            quizQuestion = WordRepository.generateQuizQuestion()
        )
    }

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(currentTab = tab) }
    }

    fun selectCategory(category: WordCategory) {
        _uiState.update { state ->
            state.copy(
                selectedCategory = category,
                selectedLetter = null,
                expandedWordId = null,
                filteredWords = WordRepository.filterWords(category, state.searchQuery, state.language, null)
            )
        }
    }

    fun selectLetter(letter: Char?) {
        _uiState.update { state ->
            val nextLetter = if (state.selectedLetter == letter) null else letter
            state.copy(
                selectedLetter = nextLetter,
                expandedWordId = null,
                filteredWords = WordRepository.filterWords(state.selectedCategory, state.searchQuery, state.language, nextLetter)
            )
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { state ->
            state.copy(
                searchQuery = query,
                expandedWordId = null,
                filteredWords = WordRepository.filterWords(state.selectedCategory, query, state.language, state.selectedLetter)
            )
        }
    }

    fun clearFilters() {
        _uiState.update { state ->
            state.copy(
                selectedCategory = WordCategory.ALL,
                selectedLetter = null,
                searchQuery = "",
                expandedWordId = null,
                filteredWords = state.allWords
            )
        }
    }

    fun openLanguageSheet() {
        _uiState.update { it.copy(isLanguageSheetOpen = true) }
    }

    fun closeLanguageSheet() {
        _uiState.update { it.copy(isLanguageSheetOpen = false) }
    }

    fun selectLanguage(language: AppLanguage) {
        prefs.setLanguage(language)
        _uiState.update { state ->
            state.copy(
                language = language,
                strings = LocalizedUiStrings.forLanguage(language),
                isLanguageSheetOpen = false,
                filteredWords = WordRepository.filterWords(state.selectedCategory, state.searchQuery, language, state.selectedLetter)
            )
        }
    }

    fun toggleDarkMode() {
        _uiState.update { state ->
            val next = !state.isDarkMode
            prefs.setDarkMode(next)
            state.copy(isDarkMode = next)
        }
    }

    /**
     * Clicking a word card pops open its short one-line info inline!
     * Discovering a brand new word rewards a star and subtle confetti pop!
     */
    fun onWordCardClicked(word: FunWord) {
        _uiState.update { state ->
            val willExpand = state.expandedWordId != word.id
            val isNewDiscovery = willExpand && word.id !in state.discoveredIds
            val newDiscovered = if (isNewDiscovery) state.discoveredIds + word.id else state.discoveredIds
            val newStars = if (isNewDiscovery) state.stars + 1 else state.stars
            if (isNewDiscovery) {
                prefs.setDiscoveredIds(newDiscovered)
                prefs.setStars(newStars)
            }
            state.copy(
                expandedWordId = if (willExpand) word.id else null,
                discoveredIds = newDiscovered,
                stars = newStars,
                confettiBurstKey = if (isNewDiscovery) state.confettiBurstKey + 1 else state.confettiBurstKey
            )
        }
    }

    fun openWordDetail(word: FunWord) {
        _uiState.update { state ->
            val isNewDiscovery = word.id !in state.discoveredIds
            val newDiscovered = if (isNewDiscovery) state.discoveredIds + word.id else state.discoveredIds
            val newStars = if (isNewDiscovery) state.stars + 1 else state.stars
            if (isNewDiscovery) {
                prefs.setDiscoveredIds(newDiscovered)
                prefs.setStars(newStars)
            }
            state.copy(
                detailWord = word,
                discoveredIds = newDiscovered,
                stars = newStars,
                confettiBurstKey = if (isNewDiscovery) state.confettiBurstKey + 1 else state.confettiBurstKey
            )
        }
    }

    fun closeWordDetail() {
        _uiState.update { it.copy(detailWord = null) }
    }

    fun toggleFavorite(word: FunWord) {
        _uiState.update { state ->
            val adding = word.id !in state.favoriteIds
            val nextFavorites = if (adding) state.favoriteIds + word.id else state.favoriteIds - word.id
            val nextDiscovered = if (adding) state.discoveredIds + word.id else state.discoveredIds
            prefs.setFavoriteIds(nextFavorites)
            prefs.setDiscoveredIds(nextDiscovered)
            state.copy(
                favoriteIds = nextFavorites,
                discoveredIds = nextDiscovered,
                confettiBurstKey = if (adding) state.confettiBurstKey + 1 else state.confettiBurstKey
            )
        }
    }

    fun selectSavedFilter(filter: SavedFilter) {
        _uiState.update { it.copy(savedFilter = filter) }
    }

    fun speakWord(word: FunWord, includeMeaning: Boolean = false) {
        val state = _uiState.value
        val text = if (includeMeaning) {
            "${word.english}. ${word.oneLineEn}"
        } else {
            word.english
        }
        speaker.speak(word.id, text, "en-US")
    }

    fun speakTranslation(word: FunWord) {
        val lang = _uiState.value.language
        val tr = word.translationFor(lang)
        speaker.speak("${word.id}_tr", "${tr.word}. ${tr.oneLine}", lang.localeTag)
    }

    fun answerQuiz(option: FunWord) {
        _uiState.update { state ->
            if (state.quizIsCorrect == true) return@update state
            val correct = option.id == state.quizQuestion.targetWord.id
            if (correct) {
                val newStreak = state.streak + 1
                val newBest = maxOf(state.bestStreak, newStreak)
                val newStars = state.stars + 2
                val newDiscovered = state.discoveredIds + option.id
                prefs.setStars(newStars)
                prefs.setBestStreak(newBest)
                prefs.setDiscoveredIds(newDiscovered)
                speaker.speak(option.id, option.english, "en-US")
                state.copy(
                    quizSelectedWordId = option.id,
                    quizIsCorrect = true,
                    streak = newStreak,
                    bestStreak = newBest,
                    stars = newStars,
                    discoveredIds = newDiscovered,
                    confettiBurstKey = state.confettiBurstKey + 1
                )
            } else {
                state.copy(
                    quizSelectedWordId = option.id,
                    quizIsCorrect = false,
                    streak = 0,
                    quizWobbleKey = state.quizWobbleKey + 1
                )
            }
        }
    }

    fun nextQuizQuestion() {
        _uiState.update { state ->
            state.copy(
                quizQuestion = WordRepository.generateQuizQuestion(state.quizQuestion.targetWord.id),
                quizSelectedWordId = null,
                quizIsCorrect = null
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        speaker.release()
    }
}
