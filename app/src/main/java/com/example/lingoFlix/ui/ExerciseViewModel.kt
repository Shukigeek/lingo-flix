package com.example.lingoFlix.ui

import android.app.Application
import android.net.Uri
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import com.example.lingoFlix.data.UserStatsManager
import com.example.lingoFlix.data.WordMasteryManager
import com.example.lingoFlix.model.Question
import com.example.lingoFlix.model.SubtitleClip
import com.example.lingoFlix.model.SubtitleSegment
import com.example.lingoFlix.util.GameLogic
import com.example.lingoFlix.util.WordBank
import com.example.lingoFlix.utils.SrtParser
import java.io.File

/**
 * Scene Quest session: a short run of subtitle scenes.
 * Easy/Medium answer from a word bank, Hard types. Every answer feeds
 * on-device word mastery, XP, streak and the daily mission.
 */
class ExerciseViewModel(application: Application) : AndroidViewModel(application) {

    private val statsManager = UserStatsManager(application)
    private val masteryManager = WordMasteryManager(application)

    private val _currentQuestion = mutableStateOf<Question?>(null)
    val currentQuestion: State<Question?> = _currentQuestion

    private val _score = mutableIntStateOf(0)
    val score: State<Int> = _score

    private val _hearts = mutableIntStateOf(3)
    val hearts: State<Int> = _hearts

    private val _questionIndex = mutableIntStateOf(0)
    val questionIndex: State<Int> = _questionIndex

    private val _isGameOver = mutableStateOf(false)
    val isGameOver: State<Boolean> = _isGameOver

    private val _streak = mutableIntStateOf(0)
    val streak: State<Int> = _streak

    private val _wordBank = mutableStateOf<List<String>>(emptyList())
    val wordBank: State<List<String>> = _wordBank

    /** Backwards-compatible alias for older UI code. */
    val shuffledWords: State<List<String>> = _wordBank

    private val _difficulty = mutableStateOf(GameLogic.Difficulty.EASY)
    val difficulty: State<GameLogic.Difficulty> = _difficulty

    var totalQuestions = 0
        private set

    private var allSegments = listOf<SubtitleSegment>()
    private var vocabulary = listOf<String>()
    private var answeredCurrent = false

    fun setDifficulty(difficulty: GameLogic.Difficulty) {
        _difficulty.value = difficulty
    }

    fun loadProject(srtFile: File) {
        val clips = SrtParser.parseSrtFile(srtFile, Uri.EMPTY)
        loadClips(clips)
    }

    fun loadClips(clips: List<SubtitleClip>) {
        allSegments = clips.mapIndexed { index, clip ->
            SubtitleSegment(index, clip.startTimeMs, clip.endTimeMs, clip.text)
        }.filter { it.text.isNotBlank() }
        vocabulary = WordBank.vocabularyFrom(allSegments.map { it.text })
        totalQuestions = allSegments.size
        _questionIndex.value = 0
        _hearts.value = 3
        _streak.value = 0
        _score.value = 0
        _isGameOver.value = false
        nextQuestion()
    }

    fun nextQuestion(difficulty: GameLogic.Difficulty = _difficulty.value) {
        _difficulty.value = difficulty
        answeredCurrent = false
        if (_questionIndex.value < allSegments.size && _hearts.value > 0) {
            val segment = allSegments[_questionIndex.value]
            val question = GameLogic.generateQuestion(segment, difficulty)
            _currentQuestion.value = question
            _wordBank.value = if (difficulty == GameLogic.Difficulty.HARD) {
                emptyList() // typing mode
            } else {
                GameLogic.wordBankOptions(question, vocabulary)
            }
            _questionIndex.value++
        } else {
            _currentQuestion.value = null
            _isGameOver.value = true
        }
    }

    /**
     * @param selectedWords words picked from the bank (easy/medium)
     * @param typedAnswer   typed text (hard mode)
     * @return true if correct
     */
    fun submitAnswer(selectedWords: List<String>, typedAnswer: String = ""): Boolean {
        val current = _currentQuestion.value ?: return false
        if (answeredCurrent) return false
        answeredCurrent = true

        val isCorrect = if (_difficulty.value == GameLogic.Difficulty.HARD) {
            val typed = typedAnswer.trim().split(Regex("\\s+"))
                .map { WordBank.clean(it) }.filter { it.isNotBlank() }
            typed == current.targetWords
        } else {
            selectedWords.map { WordBank.clean(it) } == current.targetWords
        }

        masteryManager.recordSentence(current.targetWords, isCorrect)
        masteryManager.recordDailyMissionAnswer()
        statsManager.markActivityToday()

        if (isCorrect) {
            val points = 10 + current.targetWords.size * 5
            _score.value += points
            _streak.value++
            statsManager.addXP(points)
        } else {
            _hearts.value = (_hearts.value - 1).coerceAtLeast(0)
            _streak.value = 0
            if (_hearts.value == 0) _isGameOver.value = true
        }
        return isCorrect
    }

    /** Legacy entry point: full-sentence answer. */
    fun submitAnswer(answer: String) {
        val current = _currentQuestion.value ?: return
        val isCorrect = answer.trim().lowercase() == current.fullText.trim().lowercase()
        submitAnswer(
            selectedWords = if (isCorrect) current.targetWords else emptyList(),
            typedAnswer = answer
        )
    }
}
