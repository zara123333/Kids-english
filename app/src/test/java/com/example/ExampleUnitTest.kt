package com.example

import com.example.data.LocalizedUiStrings
import com.example.data.WordRepository
import com.example.model.AppLanguage
import com.example.model.WordCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Local unit tests validating word bank integrity and localization completeness.
 */
class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun allWords_haveUniqueIdsAndMeanings() {
    val words = WordRepository.allWords
    val uniqueIds = words.map { it.id }.toSet()
    assertEquals("Duplicate word IDs found", words.size, uniqueIds.size)
    assertTrue(words.all { it.english.isNotBlank() && it.oneLineEn.isNotBlank() })
  }

  @Test
  fun rainbowColorsAndPdfAdditions_arePresent() {
    val colors = WordRepository.allWords
      .filter { it.category == WordCategory.RAINBOW_COLORS }
      .map { it.english }
    assertEquals(listOf("Red", "Orange", "Yellow", "Green", "Blue", "Indigo", "Violet"), colors)

    val stationery = WordRepository.allWords
      .filter { it.category == WordCategory.STATIONERY }
      .map { it.english }
    assertTrue("Ink pen should be in Stationery", "Ink pen" in stationery)
    assertTrue("Inkpot should be in Stationery", "Inkpot" in stationery)

    val vegetables = WordRepository.allWords
      .filter { it.category == WordCategory.VEGETABLES }
      .map { it.english }
    assertTrue(vegetables.any { it.contains("Eggplant") })
    assertTrue(vegetables.any { it.contains("Okra") })
    assertTrue(vegetables.any { it.contains("Bell Pepper") })
  }

  @Test
  fun allLanguages_coverEveryCategory() {
    AppLanguage.entries.forEach { lang ->
      val categories = LocalizedUiStrings.forLanguage(lang).categories
      WordCategory.entries.forEach { cat ->
        assertTrue(
          "Missing label for $cat in ${lang.code}",
          !categories[cat].isNullOrBlank()
        )
      }
    }
  }
}
