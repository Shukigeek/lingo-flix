package com.example.lingoFlix.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.lingoFlix.data.WordMasteryManager
import com.example.lingoFlix.ui.components.DuoBlue
import com.example.lingoFlix.ui.components.DuoButton
import com.example.lingoFlix.ui.components.DuoGreen

enum class CompanionMood { WAITING, HAPPY, ENCOURAGING, CELEBRATING }

/** Poppy the popcorn companion: reacts to answers, never punishes. */
@Composable
fun CompanionCharacter(mood: CompanionMood, streak: Int, modifier: Modifier = Modifier) {
    val (face, line) = when (mood) {
        CompanionMood.WAITING -> "🍿" to "צפה בסצנה, איזו מילה חסרה?"
        CompanionMood.HAPPY -> "🎉" to if (streak >= 3) "רצף של $streak! אתה בתוך הסרט" else "בדיוק! ככה זה נשמע בסרט"
        CompanionMood.ENCOURAGING -> "💪" to "קרוב! שים לב לתשובה הנכונה, היא תחזור"
        CompanionMood.CELEBRATING -> "🏆" to "סצנה הושלמה! עוד צעד להבין את הסרט בלי כתוביות"
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0xFFFFF8E1), RoundedCornerShape(20.dp))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(56.dp).clip(CircleShape)
                .background(Color(0xFFFFD600)),
            contentAlignment = Alignment.Center
        ) { Text(face, fontSize = 30.sp) }
        Spacer(Modifier.width(12.dp))
        Column {
            Text("פופי", fontWeight = FontWeight.ExtraBold, color = Color(0xFF4B4B4B))
            Text(line, color = Color(0xFF777777), fontSize = 15.sp)
        }
    }
}

@Composable
fun CelebrationPopup(score: Int, streak: Int, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            DuoButton(text = "המשך", onClick = onDismiss, modifier = Modifier.fillMaxWidth())
        },
        title = { Text("🎬 סצנה הושלמה!", fontWeight = FontWeight.ExtraBold) },
        text = {
            Column {
                Text("צברת $score XP בסשן הזה.")
                if (streak > 0) Text("הרצף הכי טוב שלך: $streak תשובות נכונות ברצף 🔥")
                Text("המילים שטעית בהן נשמרו ויחזרו לתרגול בדיוק בזמן.")
            }
        },
        shape = RoundedCornerShape(24.dp)
    )
}

@Composable
fun DailyMissionCard(onStartMission: () -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val manager = remember { WordMasteryManager(context) }
    val progress = remember { manager.dailyMissionProgress() }
    val goal = WordMasteryManager.DAILY_MISSION_GOAL
    val done = progress >= goal

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = Color(0xFF1CB0F6).copy(alpha = 0.12f),
        shape = RoundedCornerShape(24.dp),
        shadowElevation = 2.dp
    ) {
        Column(Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("🎯", fontSize = 26.sp)
                Spacer(Modifier.width(10.dp))
                Text(
                    "המשימה היומית",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF4B4B4B)
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                if (done) "הושלמה להיום! חזור מחר לסצנה חדשה 🍿"
                else "ענה על $goal שאלות מסצנות הסרט שלך",
                color = Color(0xFF777777)
            )
            Spacer(Modifier.height(12.dp))
            LinearProgressIndicator(
                progress = { (progress.toFloat() / goal).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(6.dp)),
                color = if (done) DuoGreen else DuoBlue,
                trackColor = Color.White
            )
            Spacer(Modifier.height(6.dp))
            Text("$progress / $goal", fontWeight = FontWeight.Bold, color = Color(0xFF4B4B4B))
            if (!done) {
                Spacer(Modifier.height(12.dp))
                DuoButton(
                    text = "התחל סצנה",
                    onClick = onStartMission,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun StrengthsWeaknessesCard(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val summary = remember { WordMasteryManager(context).summary() }
    if (summary.totalTracked == 0) return

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = Color.White.copy(alpha = 0.85f),
        shape = RoundedCornerShape(24.dp),
        shadowElevation = 4.dp
    ) {
        Column(Modifier.padding(20.dp)) {
            Text(
                "מפת המילים שלך",
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF4B4B4B)
            )
            Text(
                "${summary.masteredCount} מילים בשליטה מתוך ${summary.totalTracked} במעקב",
                color = Color(0xFF777777)
            )
            if (summary.strongWords.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                Text("💪 חזק ב:", fontWeight = FontWeight.Bold, color = DuoGreen)
                Text(summary.strongWords.joinToString("  •  ") { it.word })
            }
            if (summary.weakWords.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Text("🎯 כדאי לחזק:", fontWeight = FontWeight.Bold, color = Color(0xFFFF9600))
                Text(summary.weakWords.joinToString("  •  ") { it.word })
            }
        }
    }
}
