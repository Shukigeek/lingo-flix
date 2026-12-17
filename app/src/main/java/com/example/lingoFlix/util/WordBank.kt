package com.example.lingoFlix.util

import kotlin.math.abs
import kotlin.random.Random

/**
 * Builds a Duolingo-style word bank for a cloze question: the correct
 * missing words plus distractors that look similar (same first letter or
 * similar length), drawn from the subtitle vocabulary of the whole movie.
 * Pure logic, no Android dependencies, so it is unit-testable.
 */
object WordBank {

    private val fallbackWords = listOf(
        "really", "never", "always", "something", "because", "before",
        "after", "think", "know", "want", "need", "going", "right",
        "little", "another", "together", "morning", "people", "friend"
    )

    fun clean(word: String): String =
        word.filter { it.isLetterOrDigit() || it == '\'' }.lowercase()

    fun vocabularyFrom(texts: List<String>): List<String> =
        texts.flatMap { it.split(Regex("\\s+")) }
            .map { clean(it) }
            .filter { it.length > 2 }
            .distinct()

    /**
     * @param correctWords the masked words, in sentence order
     * @param vocabulary   candidate distractors (subtitle vocabulary)
     * @param distractorCount how many wrong options to add
     */
    fun buildOptions(
        correctWords: List<String>,
        vocabulary: List<String>,
        distractorCount: Int = 4,
        random: Random = Random.Default
    ): List<String> {
        val correct = correctWords.map { clean(it) }.filter { it.isNotBlank() }
        if (correct.isEmpty()) return emptyList()

        val pool = (vocabulary.map { clean(it) } + fallbackWords)
            .filter { it.length > 2 && it !in correct }
            .distinct()

        // Prefer distractors that are confusable with a correct word:
        // same first letter, or length within one character.
        val scored = pool.map { candidate ->
            val best = correct.minOf { target ->
                var score = abs(candidate.length - target.length) * 2
                if (candidate.firstOrNull() != target.firstOrNull()) score += 3
                if (candidate.lastOrNull() != target.lastOrNull()) score += 1
                score
            }
            candidate to best
        }.sortedWith(compareBy({ it.second }, { random.nextInt() }))

        val distractors = scored.take(distractorCount).map { it.first }
        return (correct + distractors).shuffled(random)
    }
}
