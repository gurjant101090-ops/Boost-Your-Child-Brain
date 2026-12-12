package com.example.physics

import com.example.model.CountingObjectType
import com.example.model.CountingPrompt
import com.example.model.Difficulty
import com.example.model.GameMode
import com.example.model.MathOperation
import com.example.model.MathQuestion
import com.example.model.SpellingCategory
import com.example.model.SpellingPrompt
import kotlin.math.abs
import kotlin.random.Random

class QuestionGenerator(private val random: Random = Random.Default) {

    fun generate(
        mode: GameMode,
        difficulty: Difficulty,
        operation: MathOperation,
        selectedTable: Int,
        spellingCategory: SpellingCategory = SpellingCategory.ALL_MIX
    ): MathQuestion {
        return when (mode) {
            GameMode.COUNTING -> generateCountingQuestion(difficulty)
            GameMode.TABLES -> generateTablesQuestion(difficulty, selectedTable)
            GameMode.ARCADE -> generateArcadeQuestion(difficulty, operation)
            GameMode.SPELLING -> generateSpellingQuestion(difficulty, spellingCategory)
        }
    }

    private fun generateSpellingQuestion(
        difficulty: Difficulty,
        spellingCategory: SpellingCategory
    ): MathQuestion {
        val pool = SpellingWordBank.entriesFor(spellingCategory).ifEmpty { SpellingWordBank.allEntries }
        val entry = pool.random(random)
        val distractorCount = (difficulty.bubbleCount - 1).coerceAtLeast(3)
        val wrongSpellings = entry.trickyWrongSpellings
            .filter { !it.equals(entry.word, ignoreCase = true) }
            .distinct()
            .shuffled(random)
            .take(distractorCount)
        val labels = (wrongSpellings + entry.word).shuffled(random)
        val dummyIndices = labels.indices.toList()
        val correctIdx = labels.indexOf(entry.word).coerceAtLeast(0)

        return MathQuestion(
            expression = entry.word,
            correctAnswer = correctIdx,
            choices = dummyIndices,
            countingPrompt = null,
            spellingPrompt = SpellingPrompt(
                word = entry.word,
                emoji = entry.emoji,
                hindiMeaning = entry.hindiMeaning,
                category = entry.category
            ),
            correctLabel = entry.word,
            choiceLabels = labels
        )
    }

    private fun generateCountingQuestion(difficulty: Difficulty): MathQuestion {
        val objectType = CountingObjectType.entries.random(random)
        val count = when (difficulty) {
            Difficulty.EASY -> random.nextInt(2, 10)
            Difficulty.MEDIUM -> random.nextInt(5, 15)
            Difficulty.HARD -> random.nextInt(8, 19)
        }
        val distractors = generateDistractors(
            correct = count,
            count = difficulty.bubbleCount - 1,
            difficulty = difficulty,
            minAllowed = 1
        )
        val choices = (distractors + count).shuffled(random)
        return MathQuestion(
            expression = "",
            correctAnswer = count,
            choices = choices,
            countingPrompt = CountingPrompt(objectType = objectType, count = count)
        )
    }

    private fun generateTablesQuestion(difficulty: Difficulty, selectedTable: Int): MathQuestion {
        val table = if (selectedTable in 2..20) selectedTable else random.nextInt(2, 21)
        val multiplier = when (difficulty) {
            Difficulty.EASY -> random.nextInt(1, 6)
            Difficulty.MEDIUM -> random.nextInt(2, 11)
            Difficulty.HARD -> random.nextInt(3, 13)
        }
        val answer = table * multiplier
        val distractors = generateTableDistractors(table, multiplier, answer, difficulty.bubbleCount - 1)
        val choices = (distractors + answer).shuffled(random)
        return MathQuestion(
            expression = "$table × $multiplier = ?",
            correctAnswer = answer,
            choices = choices
        )
    }

    private fun generateArcadeQuestion(
        difficulty: Difficulty,
        operation: MathOperation
    ): MathQuestion {
        val chosenOp = if (operation == MathOperation.MIXED) {
            when (difficulty) {
                Difficulty.EASY -> listOf(
                    MathOperation.ADD,
                    MathOperation.SUBTRACT,
                    MathOperation.MULTIPLY
                ).random(random)
                Difficulty.MEDIUM, Difficulty.HARD -> listOf(
                    MathOperation.ADD,
                    MathOperation.SUBTRACT,
                    MathOperation.MULTIPLY,
                    MathOperation.DIVIDE
                ).random(random)
            }
        } else {
            operation
        }

        val (expression, answer) = when (chosenOp) {
            MathOperation.ADD -> generateAddition(difficulty)
            MathOperation.SUBTRACT -> generateSubtraction(difficulty)
            MathOperation.MULTIPLY -> generateMultiplication(difficulty)
            MathOperation.DIVIDE -> generateDivision(difficulty)
            MathOperation.MIXED -> generateAddition(difficulty)
        }

        val distractors = generateDistractors(
            correct = answer,
            count = difficulty.bubbleCount - 1,
            difficulty = difficulty,
            minAllowed = 0
        )
        val choices = (distractors + answer).shuffled(random)
        return MathQuestion(
            expression = expression,
            correctAnswer = answer,
            choices = choices
        )
    }

    private fun generateAddition(difficulty: Difficulty): Pair<String, Int> {
        val (a, b) = when (difficulty) {
            Difficulty.EASY -> random.nextInt(1, 13) to random.nextInt(1, 13)
            Difficulty.MEDIUM -> random.nextInt(8, 36) to random.nextInt(6, 29)
            Difficulty.HARD -> random.nextInt(18, 76) to random.nextInt(15, 65)
        }
        return "$a + $b = ?" to (a + b)
    }

    private fun generateSubtraction(difficulty: Difficulty): Pair<String, Int> {
        val (a, b) = when (difficulty) {
            Difficulty.EASY -> {
                val x = random.nextInt(5, 21)
                val y = random.nextInt(1, x)
                x to y
            }
            Difficulty.MEDIUM -> {
                val x = random.nextInt(18, 60)
                val y = random.nextInt(6, x - 2)
                x to y
            }
            Difficulty.HARD -> {
                val x = random.nextInt(35, 110)
                val y = random.nextInt(14, x - 5)
                x to y
            }
        }
        return "$a − $b = ?" to (a - b)
    }

    private fun generateMultiplication(difficulty: Difficulty): Pair<String, Int> {
        val (a, b) = when (difficulty) {
            Difficulty.EASY -> random.nextInt(2, 6) to random.nextInt(2, 10)
            Difficulty.MEDIUM -> random.nextInt(3, 11) to random.nextInt(3, 12)
            Difficulty.HARD -> random.nextInt(6, 16) to random.nextInt(4, 14)
        }
        return "$a × $b = ?" to (a * b)
    }

    private fun generateDivision(difficulty: Difficulty): Pair<String, Int> {
        val (divisor, quotient) = when (difficulty) {
            Difficulty.EASY -> random.nextInt(2, 6) to random.nextInt(2, 9)
            Difficulty.MEDIUM -> random.nextInt(2, 10) to random.nextInt(3, 13)
            Difficulty.HARD -> random.nextInt(4, 13) to random.nextInt(4, 16)
        }
        val dividend = divisor * quotient
        return "$dividend ÷ $divisor = ?" to quotient
    }

    private fun generateTableDistractors(
        table: Int,
        multiplier: Int,
        correct: Int,
        count: Int
    ): List<Int> {
        val result = linkedSetOf<Int>()
        val candidates = listOf(
            table * (multiplier + 1),
            table * (multiplier - 1).coerceAtLeast(1),
            correct + table,
            correct - table,
            correct + 2,
            correct - 2,
            correct + 10,
            correct - 10
        ).shuffled(random)

        for (c in candidates) {
            if (result.size >= count) break
            if (c > 0 && c != correct) result.add(c)
        }

        var guard = 0
        while (result.size < count && guard < 100) {
            guard++
            val c = (correct + random.nextInt(-12, 13)).coerceAtLeast(1)
            if (c != correct) result.add(c)
        }
        return result.take(count)
    }

    private fun generateDistractors(
        correct: Int,
        count: Int,
        difficulty: Difficulty,
        minAllowed: Int
    ): List<Int> {
        val result = linkedSetOf<Int>()
        val nearOffsets = when (difficulty) {
            Difficulty.EASY -> listOf(-3, -2, -1, 1, 2, 3, 4, -4, 5)
            Difficulty.MEDIUM -> listOf(-10, -5, -3, -2, -1, 1, 2, 3, 5, 10)
            Difficulty.HARD -> listOf(-12, -10, -4, -3, -2, -1, 1, 2, 3, 4, 10, 12)
        }

        for (offset in nearOffsets.shuffled(random)) {
            if (result.size >= count) break
            val candidate = correct + offset
            if (candidate >= minAllowed && candidate != correct) {
                result.add(candidate)
            }
        }

        var guard = 0
        while (result.size < count && guard < 100) {
            guard++
            val spread = maxOf(6, abs(correct) / 3 + 4)
            val candidate = (correct + random.nextInt(-spread, spread + 1)).coerceAtLeast(minAllowed)
            if (candidate != correct) {
                result.add(candidate)
            }
        }
        return result.take(count)
    }
}
