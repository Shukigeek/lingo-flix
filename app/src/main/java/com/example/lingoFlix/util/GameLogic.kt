package com.example.lingoFlix.util

import com.example.lingoFlix.model.Question
import com.example.lingoFlix.model.SubtitleSegment
import com.example.lingoFlix.utils.LingoLog

object GameLogic {

    enum class Difficulty {
        EASY,   // Mask 1 word, answer from word bank
        MEDIUM, // Mask 40% of words, answer from word bank
        HARD    // Mask 70% of words, type the answer
    }

    data class QuizData(
        val hiddenIndices: Set<Int>,
        val words: List<String>
    )

    fun difficultyFromString(difficultyStr: String): Difficulty = when (difficultyStr) {
        "קשה", "HARD" -> Difficulty.HARD
        "בינוני", "MEDIUM" -> Difficulty.MEDIUM
        else -> Difficulty.EASY
    }

    fun prepareQuiz(text: String, difficultyStr: String): QuizData =
        prepareQuiz(text, difficultyFromString(difficultyStr))

    fun prepareQuiz(text: String, difficulty: Difficulty): QuizData {
        if (text.isBlank()) return QuizData(emptySet(), emptyList())
        return try {
            val words = text.split(Regex("(?<=\\s)|(?=\\s)|(?<=[.,!?;])|(?=[.,!?;])"))
                .filter { it.isNotBlank() }
            val validIndices = words.indices.filter {
                words[it].length > 1 && words[it].any { c -> c.isLetter() }
            }
            var hiddenIndices = emptySet<Int>()
            if (validIndices.isNotEmpty()) {
                val countToHide = when (difficulty) {
                    Difficulty.EASY -> 1
                    Difficulty.MEDIUM -> (validIndices.size * 0.4).toInt().coerceAtLeast(1)
                    Difficulty.HARD -> (validIndices.size * 0.7).toInt().coerceAtLeast(1)
                }
                // Prefer longer, more meaningful words over function words.
                val ranked = validIndices.sortedByDescending { words[it].length }
                val pool = ranked.take((ranked.size / 2).coerceAtLeast(countToHide))
                hiddenIndices = pool.shuffled().take(countToHide).toSet()
            }
            QuizData(hiddenIndices, words)
        } catch (e: Exception) {
            LingoLog.e("GameLogic", "Error preparing quiz", e)
            QuizData(emptySet(), text.split(" "))
        }
    }

    fun generateQuestion(segment: SubtitleSegment, difficulty: Difficulty): Question {
        val quiz = prepareQuiz(segment.text, difficulty)
        val masked = quiz.words.mapIndexed { index, word ->
            if (index in quiz.hiddenIndices) "____" else word
        }.joinToString(" ")
        val targets = quiz.hiddenIndices.sorted().map { WordBank.clean(quiz.words[it]) }
        return Question(
            fullText = segment.text,
            maskedText = masked,
            targetWords = targets
        )
    }

    fun checkAnswer(userInput: String, words: List<String>, hiddenIndices: Set<Int>): Boolean {
        if (hiddenIndices.isEmpty()) return true
        val userWords = userInput.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
        val targetWords = hiddenIndices.sorted()
            .map { words[it].filter { c -> c.isLetterOrDigit() }.lowercase() }
        if (userWords.size != targetWords.size) return false
        return targetWords.indices.all { i ->
            userWords[i].filter { c -> c.isLetterOrDigit() }.lowercase() == targetWords[i]
        }
    }

    /** Points for a correct answer, scaled by how much was hidden. */
    fun checkAnswer(userInput: String, fullText: String): Int {
        val correct = userInput.trim().lowercase() == fullText.trim().lowercase()
        if (!correct) return 0
        val wordCount = fullText.split(Regex("\\s+")).count { it.isNotBlank() }
        return 10 + wordCount.coerceAtMost(10)
    }

    /** Word-bank options for a question: correct words + similar distractors. */
    fun wordBankOptions(question: Question, vocabulary: List<String>): List<String> =
        WordBank.buildOptions(
            correctWords = question.targetWords,
            vocabulary = vocabulary,
            distractorCount = 4
        )
}
