package com.mathpro.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mathpro.app.data.SoundManager
import com.mathpro.app.engine.MathProblemEngine
import com.mathpro.app.model.GradeLevel
import com.mathpro.app.model.MathProblem
import com.mathpro.app.model.MathSkill
import com.mathpro.app.model.WrongAnswerFeedback
import com.mathpro.app.ui.AppTab
import com.mathpro.app.ui.components.AnswerDisplayRow
import com.mathpro.app.ui.components.ConfettiOverlay
import com.mathpro.app.ui.components.KidNumericKeypad
import com.mathpro.app.ui.components.SkillSelectorRow
import com.mathpro.app.ui.components.WrongAnswerFeedbackCard
import com.mathpro.app.ui.theme.MathProColors
import kotlinx.coroutines.delay

private enum class QuizPhase { SETUP, ACTIVE, SUMMARY }

@Composable
fun QuizScreen(
    selectedSkill: MathSkill,
    selectedGrade: GradeLevel,
    mixedSkills: Set<MathSkill>,
    quizLength: Int,
    sessionTriggerId: Int,
    sound: SoundManager,
    onSelectSkill: (MathSkill) -> Unit,
    onSetQuizLength: (Int) -> Unit,
    onRecordAttempt: (MathSkill, GradeLevel, Boolean, Int, Int) -> Unit,
    onJumpToMode: (AppTab) -> Unit,
    modifier: Modifier = Modifier
) {
    var phase by remember(sessionTriggerId) { mutableStateOf(QuizPhase.SETUP) }
    var problems by remember { mutableStateOf<List<MathProblem>>(emptyList()) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var correctFirstTry by remember { mutableIntStateOf(0) }
    var currentStreak by remember { mutableIntStateOf(0) }
    var hadMissOnCurrent by remember { mutableStateOf(false) }
    var answerText by remember { mutableStateOf("") }
    var remainderText by remember { mutableStateOf("") }
    var editingRemainder by remember { mutableStateOf(false) }
    var showHint by remember { mutableStateOf(false) }
    var showCorrectBanner by remember { mutableStateOf(false) }
    var wrongFeedback by remember { mutableStateOf<WrongAnswerFeedback?>(null) }
    var shakeTrigger by remember { mutableIntStateOf(0) }
    var confettiTrigger by remember { mutableIntStateOf(0) }
    var questionStartMs by remember { mutableLongStateOf(System.currentTimeMillis()) }

    val accent = MathProColors.forSkill(selectedSkill)
    val isTablet = LocalConfiguration.current.screenWidthDp >= 600

    fun startQuiz() {
        sound.playTap()
        problems = MathProblemEngine.generateSession(selectedSkill, selectedGrade, quizLength, mixedSkills)
        currentIndex = 0
        correctFirstTry = 0
        currentStreak = 0
        hadMissOnCurrent = false
        answerText = ""
        remainderText = ""
        editingRemainder = false
        showHint = false
        showCorrectBanner = false
        wrongFeedback = null
        questionStartMs = System.currentTimeMillis()
        phase = QuizPhase.ACTIVE
    }

    fun moveNext() {
        if (currentIndex + 1 >= problems.size) {
            sound.playCelebration()
            confettiTrigger++
            phase = QuizPhase.SUMMARY
        } else {
            currentIndex++
            hadMissOnCurrent = false
            answerText = ""
            remainderText = ""
            editingRemainder = false
            showHint = false
            showCorrectBanner = false
            wrongFeedback = null
            questionStartMs = System.currentTimeMillis()
        }
    }

    // Brief celebratory pause on correct answer before advancing
    LaunchedEffect(showCorrectBanner, currentIndex) {
        if (showCorrectBanner) {
            delay(950)
            moveNext()
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        when (phase) {
            QuizPhase.SETUP -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    SkillSelectorRow(selectedSkill = selectedSkill, onSelectSkill = onSelectSkill)

                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = Color.White,
                        border = BorderStroke(1.5.dp, MathProColors.Border),
                        shadowElevation = 2.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("📝", fontSize = 44.sp)
                            Text(
                                text = "${selectedSkill.displayName} Quiz",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MathProColors.TextPrimary
                            )
                            Text(
                                text = "${selectedGrade.displayName} (${selectedGrade.difficultyTag}) • Free-Response Keypad",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = accent
                            )

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MathProColors.Background,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Type every answer using the number pad — no guessing! If you miss one, mathPro will show you why and walk you through it step by step.",
                                    fontSize = 13.sp,
                                    color = MathProColors.TextSecondary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }

                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "How many questions?",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MathProColors.TextPrimary
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    listOf(5, 10, 15).forEach { count ->
                                        val active = quizLength == count
                                        Surface(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(16.dp))
                                                .clickable { onSetQuizLength(count) },
                                            shape = RoundedCornerShape(16.dp),
                                            color = if (active) accent else MathProColors.SurfaceMuted,
                                            border = BorderStroke(
                                                width = if (active) 2.dp else 1.dp,
                                                color = if (active) accent else MathProColors.Border
                                            )
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(vertical = 12.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                Text(
                                                    text = "$count",
                                                    fontSize = 22.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = if (active) Color.White else MathProColors.TextPrimary
                                                )
                                                Text(
                                                    text = "Questions",
                                                    fontSize = 11.sp,
                                                    color = if (active) Color.White.copy(alpha = 0.9f) else MathProColors.TextSecondary
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            Button(
                                onClick = { startQuiz() },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(58.dp),
                                shape = RoundedCornerShape(18.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = accent)
                            ) {
                                Text(
                                    text = "Start $quizLength-Question Quiz →",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }

            QuizPhase.ACTIVE -> {
                val problem = problems.getOrNull(currentIndex)
                if (problem != null) {
                    val problemAccent = MathProColors.forSkill(problem.skill)

                    val submitAction = {
                        val parsedAns = answerText.toIntOrNull()
                        if (parsedAns != null && !showCorrectBanner) {
                            val parsedRem = remainderText.toIntOrNull() ?: 0
                            val elapsed = ((System.currentTimeMillis() - questionStartMs) / 1000L).toInt().coerceIn(3, 180)
                            if (problem.isCorrect(parsedAns, parsedRem)) {
                                sound.playCorrect()
                                confettiTrigger++
                                if (!hadMissOnCurrent) {
                                    correctFirstTry++
                                    currentStreak++
                                    onRecordAttempt(problem.skill, problem.grade, true, elapsed, 2)
                                } else {
                                    onRecordAttempt(problem.skill, problem.grade, true, elapsed, 1)
                                }
                                showCorrectBanner = true
                            } else {
                                sound.playWrong()
                                shakeTrigger++
                                currentStreak = 0
                                if (!hadMissOnCurrent) {
                                    hadMissOnCurrent = true
                                    onRecordAttempt(problem.skill, problem.grade, false, elapsed, 0)
                                }
                                wrongFeedback = MathProblemEngine.analyzeWrongAnswer(problem, parsedAns, parsedRem)
                            }
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Top Quiz Progress Header
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Question ${currentIndex + 1} of ${problems.size}",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MathProColors.TextPrimary
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (currentStreak >= 2) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MathProColors.SecondaryLight
                                    ) {
                                        Text(
                                            text = "🔥 $currentStreak",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = MathProColors.Orange,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MathProColors.SurfaceMuted,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { phase = QuizPhase.SETUP }
                                ) {
                                    Text(
                                        text = "Quit",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MathProColors.TextSecondary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        LinearProgressIndicator(
                            progress = { (currentIndex + 1).toFloat() / problems.size.toFloat() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(5.dp)),
                            color = problemAccent,
                            trackColor = MathProColors.Border
                        )

                        val currentFeedback = wrongFeedback
                        if (currentFeedback != null) {
                            WrongAnswerFeedbackCard(
                                feedback = currentFeedback,
                                onTryAgain = {
                                    sound.playTap()
                                    wrongFeedback = null
                                    answerText = ""
                                    remainderText = ""
                                    editingRemainder = false
                                },
                                onGotItNext = {
                                    sound.playTap()
                                    moveNext()
                                },
                                nextLabel = if (currentIndex + 1 >= problems.size) "Got It — Finish →" else "Got It — Next →"
                            )
                        } else if (isTablet) {
                            // Tablet 2-pane responsive layout
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                QuizProblemCard(
                                    problem = problem,
                                    problemAccent = problemAccent,
                                    answerText = answerText,
                                    remainderText = remainderText,
                                    editingRemainder = editingRemainder,
                                    onSelectField = { editingRemainder = it },
                                    shakeTrigger = shakeTrigger,
                                    showHint = showHint,
                                    onToggleHint = {
                                        sound.playTap()
                                        showHint = !showHint
                                    },
                                    showCorrectBanner = showCorrectBanner,
                                    modifier = Modifier.weight(1f)
                                )
                                KidNumericKeypad(
                                    onDigit = { d ->
                                        sound.playTap()
                                        if (editingRemainder) {
                                            if (remainderText.length < 3) remainderText += d
                                        } else {
                                            if (answerText.length < 6) answerText += d
                                        }
                                    },
                                    onBackspace = {
                                        sound.playTap()
                                        if (editingRemainder) {
                                            if (remainderText.isNotEmpty()) remainderText = remainderText.dropLast(1)
                                        } else {
                                            if (answerText.isNotEmpty()) answerText = answerText.dropLast(1)
                                        }
                                    },
                                    onClear = {
                                        sound.playTap()
                                        answerText = ""
                                        remainderText = ""
                                        editingRemainder = false
                                    },
                                    onSubmit = submitAction,
                                    submitEnabled = answerText.isNotEmpty() && answerText != "-" && !showCorrectBanner,
                                    accentColor = problemAccent,
                                    allowNegative = problem.allowsNegativeInput,
                                    onToggleNegative = {
                                        sound.playTap()
                                        answerText = if (answerText.startsWith("-")) answerText.drop(1) else "-$answerText"
                                    },
                                    allowRemainder = problem.usesRemainder,
                                    editingRemainder = editingRemainder,
                                    onToggleRemainder = {
                                        sound.playTap()
                                        editingRemainder = !editingRemainder
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        } else {
                            // Phone stacked layout
                            QuizProblemCard(
                                problem = problem,
                                problemAccent = problemAccent,
                                answerText = answerText,
                                remainderText = remainderText,
                                editingRemainder = editingRemainder,
                                onSelectField = { editingRemainder = it },
                                shakeTrigger = shakeTrigger,
                                showHint = showHint,
                                onToggleHint = {
                                    sound.playTap()
                                    showHint = !showHint
                                },
                                showCorrectBanner = showCorrectBanner
                            )
                            KidNumericKeypad(
                                onDigit = { d ->
                                    sound.playTap()
                                    if (editingRemainder) {
                                        if (remainderText.length < 3) remainderText += d
                                    } else {
                                        if (answerText.length < 6) answerText += d
                                    }
                                },
                                onBackspace = {
                                    sound.playTap()
                                    if (editingRemainder) {
                                        if (remainderText.isNotEmpty()) remainderText = remainderText.dropLast(1)
                                    } else {
                                        if (answerText.isNotEmpty()) answerText = answerText.dropLast(1)
                                    }
                                },
                                onClear = {
                                    sound.playTap()
                                    answerText = ""
                                    remainderText = ""
                                    editingRemainder = false
                                },
                                onSubmit = submitAction,
                                submitEnabled = answerText.isNotEmpty() && answerText != "-" && !showCorrectBanner,
                                accentColor = problemAccent,
                                allowNegative = problem.allowsNegativeInput,
                                onToggleNegative = {
                                    sound.playTap()
                                    answerText = if (answerText.startsWith("-")) answerText.drop(1) else "-$answerText"
                                },
                                allowRemainder = problem.usesRemainder,
                                editingRemainder = editingRemainder,
                                onToggleRemainder = {
                                    sound.playTap()
                                    editingRemainder = !editingRemainder
                                }
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }

            QuizPhase.SUMMARY -> {
                val pct = if (problems.isNotEmpty()) (correctFirstTry * 100) / problems.size else 0
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        shape = RoundedCornerShape(26.dp),
                        color = Color.White,
                        border = BorderStroke(2.dp, MathProColors.Success.copy(alpha = 0.5f)),
                        shadowElevation = 3.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = when {
                                    pct >= 90 -> "🏆"
                                    pct >= 70 -> "🌟"
                                    else -> "💪"
                                },
                                fontSize = 56.sp
                            )
                            Text(
                                text = when {
                                    pct >= 90 -> "Superstar Work!"
                                    pct >= 70 -> "Great Practice!"
                                    else -> "Awesome Effort!"
                                },
                                fontSize = 26.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MathProColors.TextPrimary
                            )
                            Text(
                                text = "You nailed $correctFirstTry out of ${problems.size} on the first try ($pct%)!",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MathProColors.TextSecondary,
                                textAlign = TextAlign.Center
                            )

                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MathProColors.SecondaryLight
                            ) {
                                Text(
                                    text = "⭐ +${correctFirstTry * 2} Stars Earned!",
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MathProColors.Orange,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Button(
                                onClick = { startQuiz() },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = accent)
                            ) {
                                Text("Play Another Quiz", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { onJumpToMode(AppTab.LEARN) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(50.dp),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Text("📘 Learn", fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = { onJumpToMode(AppTab.DASHBOARD) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(50.dp),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Text("📊 Progress", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        ConfettiOverlay(triggerCount = confettiTrigger)
    }
}

@Composable
private fun QuizProblemCard(
    problem: MathProblem,
    problemAccent: Color,
    answerText: String,
    remainderText: String,
    editingRemainder: Boolean,
    onSelectField: (Boolean) -> Unit,
    shakeTrigger: Int,
    showHint: Boolean,
    onToggleHint: () -> Unit,
    showCorrectBanner: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = Color.White,
        border = BorderStroke(
            width = if (showCorrectBanner) 2.5.dp else 1.5.dp,
            color = if (showCorrectBanner) MathProColors.Success else MathProColors.Border
        ),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MathProColors.lightForSkill(problem.skill)
                ) {
                    Text(
                        text = "${problem.skill.emoji} ${problem.skill.displayName}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = problemAccent,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MathProColors.SecondaryLight,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onToggleHint() }
                ) {
                    Text(
                        text = if (showHint) "Hide Hint" else "💡 Hint",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MathProColors.TextPrimary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = problem.promptText,
                fontSize = 36.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MathProColors.TextPrimary,
                textAlign = TextAlign.Center
            )

            if (showHint) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MathProColors.SecondaryLight,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "💡 ${problem.hintText}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MathProColors.TextPrimary,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            if (showCorrectBanner) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MathProColors.SuccessLight,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "✅ Correct! ${problem.formattedAnswer} — Awesome!",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MathProColors.Success,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            AnswerDisplayRow(
                answerText = answerText,
                remainderText = remainderText,
                usesRemainder = problem.usesRemainder,
                editingRemainder = editingRemainder,
                onSelectField = onSelectField,
                shakeTrigger = shakeTrigger,
                accentColor = problemAccent
            )
        }
    }
}
