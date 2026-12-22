package com.example.data

import com.example.model.FunWord
import com.example.model.WordCategory
import com.example.model.WordTranslation

fun fw(
    category: WordCategory,
    word: String,
    emoji: String,
    oneLine: String,
    example: String = "Let's learn the word $word together!",
    funFact: String = "Tap Listen to hear how \"$word\" sounds out loud!",
    letter: Char = word.firstOrNull { it.isLetter() }?.uppercaseChar() ?: 'A',
    translations: Map<String, WordTranslation> = emptyMap()
): FunWord {
    val slug = word.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_')
    return FunWord(
        id = "${category.id}_${letter.lowercaseChar()}_$slug",
        english = word,
        syllables = word,
        phonetic = word.lowercase(),
        emoji = emoji,
        category = category,
        oneLineEn = oneLine,
        exampleEn = example,
        funFactEn = funFact,
        translations = translations,
        letter = letter
    )
}
