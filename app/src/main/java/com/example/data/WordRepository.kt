package com.example.data

import com.example.model.AppLanguage
import com.example.model.FunWord
import com.example.model.QuizQuestion
import com.example.model.WordCategory
import java.util.Calendar

object WordRepository {

    val allWords: List<FunWord> =
        coreTopicWords +
            azWordsAtoM +
            azWordsNtoZ +
            natureAndFoodWords +
            animalWords +
            dailyLifeWords

    val alphabetLetters: List<Char> = ('A'..'Z').toList()

    fun wordOfTheDay(): FunWord {
        val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        return allWords[dayOfYear % allWords.size]
    }

    fun filterWords(
        category: WordCategory,
        query: String,
        language: AppLanguage,
        selectedLetter: Char? = null
    ): List<FunWord> {
        val trimmed = query.trim().lowercase()
        return allWords.filter { word ->
            val matchesCat = category == WordCategory.ALL || word.category == category
            if (!matchesCat) return@filter false
            val matchesLetter = selectedLetter == null || word.letter == selectedLetter
            if (!matchesLetter) return@filter false
            if (trimmed.isEmpty()) return@filter true
            val translated = word.translationFor(language)
            word.english.lowercase().contains(trimmed) ||
                word.oneLineEn.lowercase().contains(trimmed) ||
                translated.word.lowercase().contains(trimmed) ||
                translated.oneLine.lowercase().contains(trimmed)
        }
    }

    fun generateQuizQuestion(excludeWordId: String? = null): QuizQuestion {
        val pool = allWords.filter { it.id != excludeWordId }.ifEmpty { allWords }
        val target = pool.random()
        // Pick distractors with distinct English names so kids never see duplicate buttons
        val distractors = allWords
            .filter { !it.english.equals(target.english, ignoreCase = true) }
            .distinctBy { it.english.lowercase() }
            .shuffled()
            .take(3)
        val options = (distractors + target).shuffled()
        return QuizQuestion(targetWord = target, options = options)
    }
}
