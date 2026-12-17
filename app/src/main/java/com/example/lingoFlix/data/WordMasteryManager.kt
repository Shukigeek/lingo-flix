package com.example.lingoFlix.data

import android.content.Context
import com.example.lingoFlix.util.WordBank
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class WordMastery(
    val word: String,
    val correct: Int,
    val wrong: Int
) {
    val attempts: Int get() = correct + wrong
    val accuracy: Float get() = if (attempts == 0) 0f else correct.toFloat() / attempts
    /** 0 = new, 5 = mastered */
    val level: Int get() = when {
        attempts == 0 -> 0
        accuracy >= 0.9f && attempts >= 5 -> 5
        accuracy >= 0.8f && attempts >= 3 -> 4
        accuracy >= 0.65f -> 3
        accuracy >= 0.45f -> 2
        else -> 1
    }
}

data class MasterySummary(
    val strongWords: List<WordMastery>,
    val weakWords: List<WordMastery>,
    val totalTracked: Int,
    val masteredCount: Int
)

/**
 * On-device per-word mastery + daily mission progress.
 * No backend: everything lives in SharedPreferences, keyed by word.
 */
class WordMasteryManager(context: Context) {
    private val prefs = context.getSharedPreferences("word_mastery", Context.MODE_PRIVATE)

    fun recordAnswer(word: String, wasCorrect: Boolean) {
        val key = WordBank.clean(word)
        if (key.length <= 2) return
        val field = if (wasCorrect) "c_$key" else "w_$key"
        prefs.edit().putInt(field, prefs.getInt(field, 0) + 1).apply()
    }

    fun recordSentence(targetWords: List<String>, wasCorrect: Boolean) {
        targetWords.forEach { recordAnswer(it, wasCorrect) }
    }

    fun allWords(): List<WordMastery> {
        val words = prefs.all.keys
            .filter { it.startsWith("c_") || it.startsWith("w_") }
            .map { it.drop(2) }
            .distinct()
        return words.map { word ->
            WordMastery(
                word = word,
                correct = prefs.getInt("c_$word", 0),
                wrong = prefs.getInt("w_$word", 0)
            )
        }
    }

    fun summary(limit: Int = 5): MasterySummary {
        val all = allWords().filter { it.attempts > 0 }
        return MasterySummary(
            strongWords = all.filter { it.accuracy >= 0.8f }
                .sortedWith(compareByDescending<WordMastery> { it.accuracy }
                    .thenByDescending { it.attempts }).take(limit),
            weakWords = all.filter { it.accuracy < 0.65f }
                .sortedWith(compareBy<WordMastery> { it.accuracy }
                    .thenByDescending { it.wrong }).take(limit),
            totalTracked = all.size,
            masteredCount = all.count { it.level >= 4 }
        )
    }

    // ---- Daily mission: answer N questions today ----
    private fun todayKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    fun dailyMissionProgress(): Int =
        prefs.getInt("mission_${todayKey()}", 0)

    fun recordDailyMissionAnswer() {
        val key = "mission_${todayKey()}"
        prefs.edit().putInt(key, prefs.getInt(key, 0) + 1).apply()
    }

    companion object {
        const val DAILY_MISSION_GOAL = 10
    }
}
