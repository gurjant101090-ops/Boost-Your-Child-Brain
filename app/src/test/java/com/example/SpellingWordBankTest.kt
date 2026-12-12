package com.example

import com.example.model.Difficulty
import com.example.model.GameMode
import com.example.model.MathOperation
import com.example.model.SpellingCategory
import com.example.physics.BubblePhysicsEngine
import com.example.physics.QuestionGenerator
import com.example.physics.SpellingWordBank
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class SpellingWordBankTest {

    @Test
    fun wordBankHasValidEntriesForEveryCategoryAndTrickyDistractors() {
        val coreCategories = SpellingCategory.entries.filter { it != SpellingCategory.ALL_MIX }
        for (category in coreCategories) {
            val entries = SpellingWordBank.entriesFor(category)
            assertTrue("Category $category should have at least 7 words", entries.size >= 7)
            for (entry in entries) {
                assertEquals(entry.word.uppercase(), entry.word)
                assertTrue(entry.emoji.isNotBlank())
                assertTrue(entry.hindiMeaning.isNotBlank())
                val distinctWrong = entry.trickyWrongSpellings
                    .filter { !it.equals(entry.word, ignoreCase = true) }
                    .distinct()
                assertTrue(
                    "${entry.word} must have at least 3 distinct tricky wrong spellings",
                    distinctWrong.size >= 3
                )
            }
        }
        assertEquals(SpellingWordBank.allEntries.size, SpellingWordBank.entriesFor(SpellingCategory.ALL_MIX).size)
    }

    @Test
    fun generatorAndPhysicsProduceFourWordBubblesWithExactlyOneCorrect() {
        val generator = QuestionGenerator(Random(42))
        val physics = BubblePhysicsEngine(Random(42))

        for (category in SpellingCategory.entries) {
            val question = generator.generate(
                mode = GameMode.SPELLING,
                difficulty = Difficulty.EASY,
                operation = MathOperation.MIXED,
                selectedTable = 2,
                spellingCategory = category
            )
            val prompt = question.spellingPrompt
            assertNotNull("Spelling prompt must be populated for $category", prompt)
            assertEquals(4, question.choiceLabels.size)
            assertEquals(4, question.choiceLabels.distinct().size)
            assertTrue(question.choiceLabels.contains(question.correctLabel))

            val bubbles = physics.spawnBubblesForQuestion(
                question = question,
                difficulty = Difficulty.EASY,
                playfieldWidthDp = 411f,
                playfieldHeightDp = 480f
            )
            assertEquals(4, bubbles.size)
            assertEquals(1, bubbles.count { it.isCorrect })
            assertEquals(question.correctLabel, bubbles.first { it.isCorrect }.label)
        }
    }
}
