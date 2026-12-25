package com.mathpro.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mathpro.app.data.SoundManager
import com.mathpro.app.engine.LearnLessonBuilder
import com.mathpro.app.engine.MathProblemEngine
import com.mathpro.app.model.GradeLevel
import com.mathpro.app.model.MathSkill
import com.mathpro.app.model.WrongAnswerFeedback
import com.mathpro.app.ui.AppTab
import com.mathpro.app.ui.components.AnswerDisplayRow
import com.mathpro.app.ui.components.ConfettiOverlay
import com.mathpro.app.ui.components.KidNumericKeypad
import com.mathpro.app.ui.components.SkillSelectorRow
import com.mathpro.app.ui.components.VisualAidView
import com.mathpro.app.ui.components.WrongAnswerFeedbackCard
import com.mathpro.app.ui.theme.MathProColors

@Composable
fun LearnScreen(
    selectedSkill: MathSkill,
    selectedGrade: GradeLevel,
    sessionTriggerId: Int,
    sound: SoundManager,
    onSelectSkill: (MathSkill) -> Unit,
    onRecordPracticeAttempt: (MathSkill, GradeLevel, Boolean, Int, Int) -> Unit,
    onRecordStudyTime: (Int, Int) -> Unit,
    onJumpToMode: (AppTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val lesson = remember(selectedSkill, selectedGrade, sessionTriggerId) {
        LearnLessonBuilder.buildLesson(selectedSkill, selectedGrade)
    }

    var currentStepIdx by remember(selectedSkill, selectedGrade, sessionTriggerId) { mutableIntStateOf(0) }
    var answerText by remember(selectedSkill, selectedGrade, sessionTriggerId) { mutableStateOf("") }
    var remainderText by remember(selectedSkill, selectedGrade, sessionTriggerId) { mutableStateOf("") }
    var editingRemainder by remember(selectedSkill, selectedGrade, sessionTriggerId) { mutableStateOf(false) }
    var feedback by remember(selectedSkill, selectedGrade, sessionTriggerId) { mutableStateOf<WrongAnswerFeedback?>(null) }
    var practiceSolved by remember(selectedSkill, selectedGrade, sessionTriggerId) { mutableStateOf(false) }
    var shakeTrigger by remember { mutableIntStateOf(0) }
    var confettiTrigger by remember { mutableIntStateOf(0) }
    val lessonStartMs = remember(selectedSkill, selectedGrade, sessionTriggerId) { System.currentTimeMillis() }

    val totalPages = lesson.steps.size + 1 // steps + final "Try One Together" page
    val isPracticePage = currentStepIdx >= lesson.steps.size
    val accent = MathProColors.forSkill(selectedSkill)

    LaunchedEffect(selectedSkill, selectedGrade) {
        currentStepIdx = 0
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SkillSelectorRow(selectedSkill = selectedSkill, onSelectSkill = onSelectSkill)

            // Header Card
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MathProColors.lightForSkill(selectedSkill),
                border = BorderStroke(1.5.dp, accent.copy(alpha = 0.35f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "${selectedGrade.displayName} • ${selectedSkill.displayName} Lesson",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = accent
                    )
                    Text(
                        text = lesson.title,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MathProColors.TextPrimary
                    )
                    Text(
                        text = lesson.subtitle,
                        fontSize = 14.sp,
                        color = MathProColors.TextSecondary
                    )
                }
            }

            // Step Progress Dots
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(totalPages) { idx ->
                    val active = idx == currentStepIdx
                    val passed = idx < currentStepIdx
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .size(width = if (active) 28.dp else 10.dp, height = 10.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    active -> accent
                                    passed -> MathProColors.Success
                                    else -> MathProColors.Border
                                }
                            )
                    )
                }
            }

            if (!isPracticePage) {
                val step = lesson.steps[currentStepIdx]

                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color.White,
                    border = BorderStroke(1.5.dp, MathProColors.Border),
                    shadowElevation = 2.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = step.title,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MathProColors.TextPrimary,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = step.body,
                            fontSize = 15.sp,
                            color = MathProColors.TextSecondary,
                            textAlign = TextAlign.Center
                        )

                        // Highlighted Equation Badge
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MathProColors.PrimaryLight
                        ) {
                            Text(
                                text = step.highlightEquation,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MathProColors.Primary,
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
                            )
                        }

                        // Visual Aid
                        VisualAidView(aid = step.visualAid)

                        // Tip Banner
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MathProColors.SecondaryLight,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "💡 Tip: ${step.tip}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MathProColors.TextPrimary,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }

                // Interactive Step Navigation Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (currentStepIdx > 0) {
                        OutlinedButton(
                            onClick = {
                                sound.playTap()
                                currentStepIdx--
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text("← Back", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Button(
                        onClick = {
                            sound.playTap()
                            currentStepIdx++
                        },
                        modifier = Modifier
                            .weight(1.4f)
                            .height(54.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = accent)
                    ) {
                        Text(
                            text = if (currentStepIdx == lesson.steps.lastIndex) "Try One Together! →" else "Next Step →",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }
                }
            } else {
                // Final Step: Interactive Try-It-Yourself Check
                val problem = lesson.practiceProblem

                if (practiceSolved) {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MathProColors.SuccessLight,
                        border = BorderStroke(2.dp, MathProColors.Success)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text("🎉", fontSize = 48.sp)
                            Text(
                                text = "Awesome Job!",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MathProColors.Success
                            )
                            Text(
                                text = "${problem.promptText.replace("?", problem.formattedAnswer)} — You earned +3 ⭐!",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = MathProColors.TextPrimary,
                                textAlign = TextAlign.Center
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = { onJumpToMode(AppTab.PLAY) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(52.dp),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = MathProColors.Purple)
                                ) {
                                    Text("🚀 Play Games", fontWeight = FontWeight.ExtraBold, color = Color.White)
                                }
                                Button(
                                    onClick = { onJumpToMode(AppTab.QUIZ) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(52.dp),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = MathProColors.Success)
                                ) {
                                    Text("📝 Start Quiz", fontWeight = FontWeight.ExtraBold, color = Color.White)
                                }
                            }
                            OutlinedButton(
                                onClick = {
                                    sound.playTap()
                                    currentStepIdx = 0
                                    practiceSolved = false
                                    answerText = ""
                                    remainderText = ""
                                    feedback = null
                                },
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text("Review Lesson Again", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = Color.White,
                        border = BorderStroke(1.5.dp, MathProColors.Border)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "✨ Your Turn! Try One",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = accent
                            )
                            Text(
                                text = problem.promptText,
                                fontSize = 34.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MathProColors.TextPrimary
                            )
                            AnswerDisplayRow(
                                answerText = answerText,
                                remainderText = remainderText,
                                usesRemainder = problem.usesRemainder,
                                editingRemainder = editingRemainder,
                                onSelectField = { editingRemainder = it },
                                shakeTrigger = shakeTrigger,
                                accentColor = accent
                            )
                        }
                    }

                    val currentFeedback = feedback
                    if (currentFeedback != null) {
                        WrongAnswerFeedbackCard(
                            feedback = currentFeedback,
                            onTryAgain = {
                                sound.playTap()
                                feedback = null
                                answerText = ""
                                remainderText = ""
                                editingRemainder = false
                            },
                            onGotItNext = {
                                sound.playTap()
                                onJumpToMode(AppTab.QUIZ)
                            },
                            nextLabel = "Got It — Try Quiz →"
                        )
                    } else {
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
                            onSubmit = {
                                val parsedAns = answerText.toIntOrNull() ?: return@KidNumericKeypad
                                val parsedRem = remainderText.toIntOrNull() ?: 0
                                val elapsed = ((System.currentTimeMillis() - lessonStartMs) / 1000L).toInt().coerceIn(5, 180)
                                if (problem.isCorrect(parsedAns, parsedRem)) {
                                    sound.playCelebration()
                                    confettiTrigger++
                                    practiceSolved = true
                                    onRecordPracticeAttempt(problem.skill, problem.grade, true, elapsed, 3)
                                    onRecordStudyTime(15, 0)
                                } else {
                                    sound.playWrong()
                                    shakeTrigger++
                                    onRecordPracticeAttempt(problem.skill, problem.grade, false, 10, 0)
                                    feedback = MathProblemEngine.analyzeWrongAnswer(problem, parsedAns, parsedRem)
                                }
                            },
                            submitEnabled = answerText.isNotEmpty() && answerText != "-",
                            accentColor = accent,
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
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }

        ConfettiOverlay(triggerCount = confettiTrigger)
    }
}
