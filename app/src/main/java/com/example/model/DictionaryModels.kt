package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.CoralPink
import com.example.ui.theme.CoralPinkDeep
import com.example.ui.theme.CoralPinkSoft
import com.example.ui.theme.GrapeJelly
import com.example.ui.theme.GrapeJellyDeep
import com.example.ui.theme.GrapeJellySoft
import com.example.ui.theme.GrassGreen
import com.example.ui.theme.GrassGreenDeep
import com.example.ui.theme.GrassGreenSoft
import com.example.ui.theme.MintLeaf
import com.example.ui.theme.MintLeafDeep
import com.example.ui.theme.MintLeafSoft
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueDeep
import com.example.ui.theme.SkyBlueSoft
import com.example.ui.theme.SunnyYellow
import com.example.ui.theme.SunnyYellowDeep
import com.example.ui.theme.SunnyYellowSoft
import com.example.ui.theme.Tangerine
import com.example.ui.theme.TangerineDeep
import com.example.ui.theme.TangerineSoft

/**
 * Universal ISO 639-1 language codes supported 100% offline.
 */
enum class AppLanguage(
    val code: String,
    val nativeName: String,
    val englishName: String,
    val localeTag: String,
    val badgeColor: Color,
    val isRtl: Boolean = false
) {
    EN("en", "English", "English", "en-US", SkyBlue),
    ES("es", "Español", "Spanish", "es-ES", CoralPink),
    FR("fr", "Français", "French", "fr-FR", GrapeJelly),
    DE("de", "Deutsch", "German", "de-DE", Tangerine),
    PT("pt", "Português", "Portuguese", "pt-BR", GrassGreen),
    HI("hi", "हिन्दी", "Hindi", "hi-IN", Tangerine),
    BN("bn", "বাংলা", "Bengali", "bn-BD", MintLeaf),
    AR("ar", "العربية", "Arabic", "ar-SA", GrassGreen, isRtl = true),
    ZH("zh", "中文", "Chinese", "zh-CN", CoralPink),
    JA("ja", "日本語", "Japanese", "ja-JP", GrapeJelly),
    KO("ko", "한국어", "Korean", "ko-KR", SkyBlue),
    TR("tr", "Türkçe", "Turkish", "tr-TR", CoralPink),
    RU("ru", "Русский", "Russian", "ru-RU", SkyBlue),
    SW("sw", "Kiswahili", "Swahili", "sw-KE", MintLeaf);

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: EN
    }
}

enum class WordCategory(
    val id: String,
    val emoji: String,
    val accent: Color,
    val accentDeep: Color,
    val softBg: Color
) {
    ALL("all", "🌈", SkyBlue, SkyBlueDeep, SkyBlueSoft),
    ALPHABET_AZ("az", "🔤", SkyBlue, SkyBlueDeep, SkyBlueSoft),
    PLANETS("planets", "🪐", GrapeJelly, GrapeJellyDeep, GrapeJellySoft),
    BODY_PARTS("body", "🧍", CoralPink, CoralPinkDeep, CoralPinkSoft),
    RAINBOW_COLORS("colors", "🎨", CoralPink, CoralPinkDeep, CoralPinkSoft),
    SEASONS("seasons", "☀️", SunnyYellow, SunnyYellowDeep, SunnyYellowSoft),
    FAMILY("family", "👨‍👩‍👧‍👦", Tangerine, TangerineDeep, TangerineSoft),
    FARM_BABIES("babies", "🐣", MintLeaf, MintLeafDeep, MintLeafSoft),
    FLOWERS("flowers", "🌻", SunnyYellow, SunnyYellowDeep, SunnyYellowSoft),
    FRUITS("fruits", "🍎", CoralPink, CoralPinkDeep, CoralPinkSoft),
    VEGETABLES("vegetables", "🥕", GrassGreen, GrassGreenDeep, GrassGreenSoft),
    WILD_ANIMALS("wild", "🦁", Tangerine, TangerineDeep, TangerineSoft),
    PET_ANIMALS("pets", "🐶", MintLeaf, MintLeafDeep, MintLeafSoft),
    WATER_ANIMALS("water", "🦈", SkyBlue, SkyBlueDeep, SkyBlueSoft),
    INSECTS("insects", "🐜", GrassGreen, GrassGreenDeep, GrassGreenSoft),
    BIRDS("birds", "🦜", CoralPink, CoralPinkDeep, CoralPinkSoft),
    STATIONERY("stationery", "✏️", GrapeJelly, GrapeJellyDeep, GrapeJellySoft),
    PROFESSIONS("professions", "🧑‍⚕️", Tangerine, TangerineDeep, TangerineSoft)
}

data class WordTranslation(
    val word: String,
    val oneLine: String
)

fun wt(word: String, oneLine: String) = WordTranslation(word, oneLine)

data class FunWord(
    val id: String,
    val english: String,
    val syllables: String,
    val phonetic: String,
    val emoji: String,
    val category: WordCategory,
    val oneLineEn: String,
    val exampleEn: String,
    val funFactEn: String,
    val translations: Map<String, WordTranslation> = emptyMap(),
    val letter: Char = english.firstOrNull()?.uppercaseChar() ?: 'A'
) {
    fun translationFor(language: AppLanguage, categoryLabel: String? = null): WordTranslation {
        if (language == AppLanguage.EN) {
            return WordTranslation(english, oneLineEn)
        }
        val explicit = translations[language.code]
        if (explicit != null) return explicit
        return if (!categoryLabel.isNullOrBlank()) {
            WordTranslation("$english ($categoryLabel)", oneLineEn)
        } else {
            WordTranslation(english, oneLineEn)
        }
    }

    fun oneLineFor(language: AppLanguage, categoryLabel: String? = null): String =
        translationFor(language, categoryLabel).oneLine
}

data class UiStrings(
    val appSubtitle: String,
    val tabExplore: String,
    val tabSaved: String,
    val tabQuiz: String,
    val wordOfDay: String,
    val tapToPop: String,
    val searchHint: String,
    val categories: Map<WordCategory, String>,
    val listen: String,
    val moreFun: String,
    val exampleLabel: String,
    val funFactLabel: String,
    val translationLabel: String,
    val offlineBadge: String,
    val languageSheetTitle: String,
    val languageSheetSubtitle: String,
    val savedTitle: String,
    val savedProgressLabel: String,
    val filterFavorites: String,
    val filterDiscovered: String,
    val emptySavedTitle: String,
    val emptySavedBody: String,
    val goExploreButton: String,
    val emptySearchTitle: String,
    val emptySearchBody: String,
    val clearSearchButton: String,
    val quizTitle: String,
    val quizSubtitle: String,
    val quizPrompt: String,
    val quizCorrect: String,
    val quizTryAgain: String,
    val quizNext: String,
    val quizStreak: String,
    val quizScore: String,
    val tapForInfoHint: String,
    val discoveredBadge: String
)

enum class AppTab {
    EXPLORE,
    SAVED,
    QUIZ
}

enum class SavedFilter {
    FAVORITES,
    DISCOVERED
}

data class QuizQuestion(
    val targetWord: FunWord,
    val options: List<FunWord>
)
