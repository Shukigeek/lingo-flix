package com.example.lingoFlix.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lingoFlix.ui.components.*
import com.example.lingoFlix.util.GameLogic

/**
 * Scene Quest: watch the scene, fill the missing words from a word bank
 * (typing only on Hard), get companion reactions, celebrate at the end.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExerciseScreen(
    viewModel: ExerciseViewModel = viewModel(),
    onBack: (gameOver: Boolean) -> Unit
) {
    val question by viewModel.currentQuestion
    val hearts by viewModel.hearts
    val questionIndex by viewModel.questionIndex
    val totalQuestions = viewModel.totalQuestions
    val isGameOver by viewModel.isGameOver
    val wordBank by viewModel.wordBank
    val difficulty by viewModel.difficulty
    val streak by viewModel.streak
    val score by viewModel.score

    val selected = remember { mutableStateListOf<Pair<Int, String>>() }
    var typedAnswer by remember { mutableStateOf("") }
    var feedback by remember { mutableStateOf<Boolean?>(null) }
    var showCelebration by remember { mutableStateOf(false) }

    val mood = when {
        showCelebration -> CompanionMood.CELEBRATING
        feedback == true -> CompanionMood.HAPPY
        feedback == false -> CompanionMood.ENCOURAGING
        else -> CompanionMood.WAITING
    }

    if (showCelebration) {
        CelebrationPopup(score = score, streak = streak) {
            showCelebration = false
            onBack(hearts == 0)
        }
    }

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { onBack(false) }) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.Gray)
                }
                ProgressBar(
                    progress = if (totalQuestions > 0)
                        questionIndex.toFloat() / totalQuestions else 0f,
                    modifier = Modifier.weight(1f)
                )
                Row(modifier = Modifier.padding(start = 8.dp)) {
                    repeat(3) { index ->
                        Icon(
                            imageVector = if (index < hearts) Icons.Default.Favorite
                            else Icons.Default.FavoriteBorder,
                            contentDescription = null,
                            tint = if (index < hearts) Color.Red else Color.Gray,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        },
        bottomBar = {
            if (feedback == null && question != null) {
                Box(modifier = Modifier.padding(16.dp)) {
                    val ready = if (difficulty == GameLogic.Difficulty.HARD)
                        typedAnswer.isNotBlank()
                    else selected.size == (question?.targetWords?.size ?: 0) && selected.isNotEmpty()
                    DuoButton(
                        text = "בדיקה",
                        onClick = {
                            feedback = viewModel.submitAnswer(
                                selectedWords = selected.map { it.second },
                                typedAnswer = typedAnswer
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = ready
                    )
                }
            } else if (feedback != null) {
                FeedbackBanner(
                    isCorrect = feedback!!,
                    correctText = question?.fullText ?: "",
                    isVisible = true,
                    currentStreak = streak,
                    onNext = {
                        feedback = null
                        selected.clear()
                        typedAnswer = ""
                        if (isGameOver || questionIndex >= totalQuestions) {
                            showCelebration = true
                        } else {
                            viewModel.nextQuestion()
                        }
                    }
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.Start
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "🎬 Scene Quest",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF4B4B4B)
                )
                Text(
                    text = "⭐ $score XP",
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFF9600)
                )
            }

            Spacer(Modifier.height(12.dp))
            CompanionCharacter(mood = mood, streak = streak)
            Spacer(Modifier.height(20.dp))

            // Difficulty picker: typing only on Hard
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    GameLogic.Difficulty.EASY to "קל · בנק מילים",
                    GameLogic.Difficulty.MEDIUM to "בינוני · בנק מילים",
                    GameLogic.Difficulty.HARD to "קשה · הקלדה"
                ).forEach { (level, label) ->
                    FilterChip(
                        selected = difficulty == level,
                        onClick = {
                            if (feedback == null) {
                                selected.clear()
                                typedAnswer = ""
                                viewModel.setDifficulty(level)
                                // Re-ask current scene at new difficulty is complex;
                                // difficulty applies from the next question.
                            }
                        },
                        label = { Text(label, fontSize = 13.sp) }
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            if (question != null) {
                Text(
                    text = if (difficulty == GameLogic.Difficulty.HARD)
                        "הקלד את המילים החסרות" else "בחר את המילים החסרות מהבנק",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF4B4B4B)
                )
                Spacer(Modifier.height(12.dp))

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xFFF7F7F7),
                    border = androidx.compose.foundation.BorderStroke(2.dp, DuoGray)
                ) {
                    Text(
                        text = question!!.maskedText,
                        fontSize = 22.sp,
                        lineHeight = 32.sp,
                        color = Color(0xFF4B4B4B),
                        modifier = Modifier.padding(20.dp)
                    )
                }

                Spacer(Modifier.height(20.dp))

                if (difficulty == GameLogic.Difficulty.HARD) {
                    OutlinedTextField(
                        value = typedAnswer,
                        onValueChange = { typedAnswer = it },
                        label = { Text("המילים החסרות, לפי הסדר") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        enabled = feedback == null
                    )
                } else {
                    // Answer slots
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 64.dp)
                            .border(2.dp, DuoBlue, RoundedCornerShape(16.dp))
                            .padding(8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (selected.isEmpty()) {
                            Text("המילים שתבחר יופיעו כאן", color = Color.Gray)
                        } else {
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center
                            ) {
                                selected.forEach { pair ->
                                    WordTile(
                                        word = pair.second,
                                        onClick = {
                                            if (feedback == null) selected.remove(pair)
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(20.dp))

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        wordBank.forEachIndexed { index, word ->
                            WordTile(
                                word = word,
                                isSelected = selected.any { it.first == index },
                                onClick = {
                                    if (feedback == null &&
                                        selected.size < (question?.targetWords?.size ?: 0)
                                    ) {
                                        selected.add(index to word)
                                    }
                                }
                            )
                        }
                    }
                }
            } else {
                Text(
                    "כל הכבוד! סיימת את הסצנות 🎉",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(16.dp))
                DuoButton(
                    text = "סיום",
                    onClick = { showCelebration = true },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Spacer(Modifier.height(32.dp))
        }
    }
}
