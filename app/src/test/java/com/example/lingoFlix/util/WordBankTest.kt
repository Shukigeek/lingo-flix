package com.example.lingoFlix.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class WordBankTest {

    @Test
    fun optionsContainCorrectWordsAndDistractors() {
        val vocab = WordBank.vocabularyFrom(
            listOf("I really want to go home now", "She never said anything about it")
        )
        val options = WordBank.buildOptions(listOf("really"), vocab, 4, Random(42))
        assertTrue(options.contains("really"))
        assertEquals(5, options.size)
        assertEquals(options.size, options.distinct().size)
    }

    @Test
    fun distractorsAreSimilarLooking() {
        val vocab = listOf("morning", "moving", "monkey", "banana", "giraffe", "purple")
        val options = WordBank.buildOptions(listOf("morning"), vocab, 3, Random(1))
        val distractors = options - "morning"
        assertTrue(distractors.all { it.first() == 'm' })
    }

    @Test
    fun emptyCorrectWordsReturnsEmpty() {
        assertTrue(WordBank.buildOptions(emptyList(), listOf("hello")).isEmpty())
    }
}
