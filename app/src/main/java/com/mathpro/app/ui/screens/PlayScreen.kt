package com.mathpro.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import com.mathpro.app.engine.MathProblemEngine
import com.mathpro.app.model.GradeLevel
import com.mathpro.app.model.MathSkill
import com.mathpro.app.model.StickerCatalog
import com.mathpro.app.model.WrongAnswerFeedback
import com.mathpro.app.ui.components.AnswerDisplayRow
import com.mathpro.app.ui.components.ConfettiOverlay
import com.mathpro.app.ui.components.KidNumericKeypad
import com.mathpro.app.ui.components.SkillSelectorRow
import com.mathpro.app.ui.components.WrongAnswerFeedbackCard
import com.mathpro.app.ui.theme.MathProColors
import kotlinx.coroutines.delay

private enum class PlayMode { HUB, MATH_ROCKET, NUMBER_BUILDER }

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlayScreen(
    selectedSkill: MathSkill,
    selectedGrade: GradeLevel,
    mixedSkills: Set<MathSkill>,
    isRelaxedMode: Boolean,
    totalStars: Int,
    sessionTriggerId: Int,
    sound: SoundManager,
    onSelectSkill: (MathSkill) -> Unit,
    onSetRelaxedMode: (Boolean) -> Unit,
    onRecordAttempt: (MathSkill, GradeLevel, Boolean, Int, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeMode by remember(sessionTriggerId) { mutableStateOf(PlayMode.HUB) }

    when (activeMode) {
        PlayMode.HUB -> {
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                SkillSelectorRow(selectedSkill = selectedSkill, onSelectSkill = onSelectSkill)

                // Relaxed vs Timed Toggle Card
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (isRelaxedMode) MathProColors.SuccessLight else MathProColors.OrangeLight,
                    border = BorderStroke(
                        1.5.dp,
                        if (isRelaxedMode) MathProColors.Success.copy(alpha = 0.4f) else MathProColors.Orange.copy(alpha = 0.4f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isRelaxedMode) "🌿 Relaxed Mode (Untimed)" else "⚡ Timed Challenge (60s)",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MathProColors.TextPrimary
                            )
                            Text(
                                text = if (isRelaxedMode) "Take your time with zero timer pressure!" else "Race the clock to score as high as you can!",
                                fontSize = 12.sp,
                                color = MathProColors.TextSecondary
                            )
                        }
                        Switch(checked = isRelaxedMode, onCheckedChange = onSetRelaxedMode)
                    }
                }

                // Game 1: Math Rocket
                GameHubCard(
                    emoji = "🚀",
                    title = "Math Rocket",
                    badge = if (isRelaxedMode) "Untimed Launch" else "60s Time Attack",
                    description = "Fuel your rocket by typing answers on the keypad! Blast past Clouds, Moon, Mars, and reach the Galaxy.",
                    accent = MathProColors.Primary,
                    bg = MathProColors.PrimaryLight,
                    onPlay = {
                        sound.playTap()
                        activeMode = PlayMode.MATH_ROCKET
                    }
                )

                // Game 2: Number Builder
                GameHubCard(
                    emoji = "🧱",
                    title = "Number Builder",
                    badge = if (isRelaxedMode) "Relaxed Forge" else "Speed Forge",
                    description = "Find the missing number piece (like 8 + [?] = 15) to forge 5 energy blocks and build a glowing tower!",
                    accent = MathProColors.Purple,
                    bg = MathProColors.PurpleLight,
                    onPlay = {
                        sound.playTap()
                        activeMode = PlayMode.NUMBER_BUILDER
                    }
                )

                // Sticker & Star Trophy Shelf
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color.White,
                    border = BorderStroke(1.5.dp, MathProColors.Border)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "🏅 Sticker Collection",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MathProColors.TextPrimary
                            )
                            Text(
                                text = "⭐ $totalStars Stars",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MathProColors.Orange
                            )
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            StickerCatalog.all.forEach { sticker ->
                                val unlocked = totalStars >= sticker.starsRequired
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (unlocked) MathProColors.SecondaryLight else MathProColors.SurfaceMuted,
                                    border = BorderStroke(
                                        1.dp,
                                        if (unlocked) MathProColors.Secondary else MathProColors.Border
                                    )
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = if (unlocked) sticker.emoji else "🔒",
                                            fontSize = 24.sp
                                        )
                                        Text(
                                            text = sticker.name,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (unlocked) MathProColors.TextPrimary else MathProColors.TextSecondary
                                        )
                                        Text(
                                            text = "${sticker.starsRequired}⭐",
                                            fontSize = 10.sp,
                                            color = MathProColors.TextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        PlayMode.MATH_ROCKET -> {
            MathRocketGame(
                skill = selectedSkill,
                grade = selectedGrade,
                mixedSkills = mixedSkills,
                isRelaxedMode = isRelaxedMode,
                sound = sound,
                onRecordAttempt = onRecordAttempt,
                onExit = {
                    sound.playTap()
                    activeMode = PlayMode.HUB
                },
                modifier = modifier
            )
        }

        PlayMode.NUMBER_BUILDER -> {
            NumberBuilderGame(
                skill = selectedSkill,
                grade = selectedGrade,
                mixedSkills = mixedSkills,
                isRelaxedMode = isRelaxedMode,
                sound = sound,
                onRecordAttempt = onRecordAttempt,
                onExit = {
                    sound.playTap()
                    activeMode = PlayMode.HUB
                },
                modifier = modifier
            )
        }
    }
}

@Composable
private fun GameHubCard(
    emoji: String,
    title: String,
    badge: String,
    description: String,
    accent: Color,
    bg: Color,
    onPlay: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Color.White,
        border = BorderStroke(1.5.dp, accent.copy(alpha = 0.4f)),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(bg),
                    contentAlignment = Alignment.Center
                ) {
                    Text(emoji, fontSize = 30.sp)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = MathProColors.TextPrimary)
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = bg
                    ) {
                        Text(
                            text = badge,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = accent,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }
            Text(description, fontSize = 14.sp, color = MathProColors.TextSecondary)
            Button(
                onClick = onPlay,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accent)
            ) {
                Text("Play $title →", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
            }
        }
    }
}

@Composable
private fun MathRocketGame(
    skill: MathSkill,
    grade: GradeLevel,
    mixedSkills: Set<MathSkill>,
    isRelaxedMode: Boolean,
    sound: SoundManager,
    onRecordAttempt: (MathSkill, GradeLevel, Boolean, Int, Int) -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val targetStages = 8
    var problem by remember { mutableStateOf(MathProblemEngine.generateProblem(skill, grade, mixedSkills)) }
    var answerText by remember { mutableStateOf("") }
    var remainderText by remember { mutableStateOf("") }
    var editingRemainder by remember { mutableStateOf(false) }
    var score by remember { mutableIntStateOf(0) }
    var secondsLeft by remember { mutableIntStateOf(60) }
    var isFinished by remember { mutableStateOf(false) }
    var wrongFeedback by remember { mutableStateOf<WrongAnswerFeedback?>(null) }
    var shakeTrigger by remember { mutableIntStateOf(0) }
    var confettiTrigger by remember { mutableIntStateOf(0) }

    // Timer only runs when NOT relaxed, NOT finished, and NOT reading feedback
    LaunchedEffect(isRelaxedMode, isFinished, wrongFeedback) {
        if (!isRelaxedMode && !isFinished && wrongFeedback == null) {
            while (secondsLeft > 0) {
                delay(1000)
                secondsLeft--
            }
            sound.playCelebration()
            confettiTrigger++
            isFinished = true
        }
    }

    val zoneLabel = when {
        score >= 8 -> "🌌 Galaxy Reached!"
        score >= 6 -> "🔴 Passing Mars!"
        score >= 4 -> "🌙 Moon Orbit!"
        score >= 2 -> "✨ Stratosphere!"
        else -> "☁️ Launch Pad"
    }

    fun nextProblem() {
        problem = MathProblemEngine.generateProblem(skill, grade, mixedSkills)
        answerText = ""
        remainderText = ""
        editingRemainder = false
        wrongFeedback = null
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("🚀 Math Rocket", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = MathProColors.Primary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isRelaxedMode) MathProColors.SuccessLight else MathProColors.OrangeLight
                    ) {
                        Text(
                            text = if (isRelaxedMode) "🌿 $score / $targetStages" else "⏱️ ${secondsLeft}s",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isRelaxedMode) MathProColors.Success else MathProColors.Orange,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MathProColors.SurfaceMuted,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onExit() }
                    ) {
                        Text(
                            text = "Exit",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MathProColors.TextSecondary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            if (isFinished) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color.White,
                    border = BorderStroke(2.dp, MathProColors.Primary.copy(alpha = 0.4f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("🚀✨", fontSize = 52.sp)
                        Text("Mission Complete!", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                        Text(
                            text = "You fueled $score rocket boosts ($zoneLabel) and earned +${score * 2} ⭐!",
                            fontSize = 15.sp,
                            color = MathProColors.TextSecondary,
                            textAlign = TextAlign.Center
                        )
                        Button(
                            onClick = {
                                sound.playTap()
                                score = 0
                                secondsLeft = 60
                                isFinished = false
                                nextProblem()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text("Launch Again!", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                        }
                        OutlinedButton(
                            onClick = onExit,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Back to Games", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else {
                // Rocket Altitude Bar
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MathProColors.PrimaryLight
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(zoneLabel, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = MathProColors.Primary)
                            Text("⭐ +${score * 2}", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = MathProColors.Orange)
                        }
                        LinearProgressIndicator(
                            progress = { (score.toFloat() / targetStages.toFloat()).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(5.dp)),
                            color = MathProColors.Primary,
                            trackColor = Color.White
                        )
                    }
                }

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
                            nextProblem()
                        },
                        nextLabel = "Got It — Next Fuel →"
                    )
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
                                text = problem.promptText,
                                fontSize = 36.sp,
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
                                accentColor = MathProColors.Primary
                            )
                        }
                    }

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
                            if (problem.isCorrect(parsedAns, parsedRem)) {
                                sound.playCorrect()
                                confettiTrigger++
                                score++
                                onRecordAttempt(problem.skill, problem.grade, true, 8, 2)
                                if (isRelaxedMode && score >= targetStages) {
                                    sound.playCelebration()
                                    isFinished = true
                                } else {
                                    nextProblem()
                                }
                            } else {
                                sound.playWrong()
                                shakeTrigger++
                                onRecordAttempt(problem.skill, problem.grade, false, 8, 0)
                                wrongFeedback = MathProblemEngine.analyzeWrongAnswer(problem, parsedAns, parsedRem)
                            }
                        },
                        submitEnabled = answerText.isNotEmpty() && answerText != "-",
                        submitLabel = "Boost Rocket 🚀",
                        accentColor = MathProColors.Primary,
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

        ConfettiOverlay(triggerCount = confettiTrigger)
    }
}

@Composable
private fun NumberBuilderGame(
    skill: MathSkill,
    grade: GradeLevel,
    mixedSkills: Set<MathSkill>,
    isRelaxedMode: Boolean,
    sound: SoundManager,
    onRecordAttempt: (MathSkill, GradeLevel, Boolean, Int, Int) -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val towerGoal = 5
    var puzzle by remember { mutableStateOf(MathProblemEngine.generateNumberBuilderPuzzle(skill, grade, mixedSkills)) }
    var answerText by remember { mutableStateOf("") }
    var blocksBuilt by remember { mutableIntStateOf(0) }
    var secondsLeft by remember { mutableIntStateOf(75) }
    var isFinished by remember { mutableStateOf(false) }
    var wrongHint by remember { mutableStateOf<String?>(null) }
    var shakeTrigger by remember { mutableIntStateOf(0) }
    var confettiTrigger by remember { mutableIntStateOf(0) }

    LaunchedEffect(isRelaxedMode, isFinished) {
        if (!isRelaxedMode && !isFinished) {
            while (secondsLeft > 0) {
                delay(1000)
                secondsLeft--
            }
            sound.playCelebration()
            confettiTrigger++
            isFinished = true
        }
    }

    fun nextPuzzle() {
        puzzle = MathProblemEngine.generateNumberBuilderPuzzle(skill, grade, mixedSkills)
        answerText = ""
        wrongHint = null
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("🧱 Number Builder", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = MathProColors.Purple)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isRelaxedMode) MathProColors.PurpleLight else MathProColors.OrangeLight
                    ) {
                        Text(
                            text = if (isRelaxedMode) "🧱 $blocksBuilt / $towerGoal" else "⏱️ ${secondsLeft}s",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isRelaxedMode) MathProColors.Purple else MathProColors.Orange,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MathProColors.SurfaceMuted,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onExit() }
                    ) {
                        Text(
                            text = "Exit",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MathProColors.TextSecondary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            if (isFinished) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color.White,
                    border = BorderStroke(2.dp, MathProColors.Purple.copy(alpha = 0.4f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("🏰✨", fontSize = 52.sp)
                        Text("Tower Built!", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                        Text(
                            text = "You forged $blocksBuilt energy blocks and earned +${blocksBuilt * 2} ⭐!",
                            fontSize = 15.sp,
                            color = MathProColors.TextSecondary,
                            textAlign = TextAlign.Center
                        )
                        Button(
                            onClick = {
                                sound.playTap()
                                blocksBuilt = 0
                                secondsLeft = 75
                                isFinished = false
                                nextPuzzle()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MathProColors.Purple)
                        ) {
                            Text("Build Another Tower!", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                        }
                        OutlinedButton(
                            onClick = onExit,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Back to Games", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else {
                // Visual Energy Tower Blocks
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    repeat(towerGoal) { idx ->
                        val built = idx < blocksBuilt
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(22.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (built) MathProColors.Purple else MathProColors.Border)
                        )
                    }
                }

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
                            text = "Find the missing piece [ ? ]",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MathProColors.Purple
                        )
                        Text(
                            text = puzzle.displayEquation,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MathProColors.TextPrimary,
                            textAlign = TextAlign.Center
                        )
                        if (wrongHint != null) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MathProColors.CoralLight,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "💡 $wrongHint",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MathProColors.TextPrimary,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                        AnswerDisplayRow(
                            answerText = answerText,
                            remainderText = "",
                            usesRemainder = false,
                            editingRemainder = false,
                            onSelectField = {},
                            shakeTrigger = shakeTrigger,
                            accentColor = MathProColors.Purple
                        )
                    }
                }

                KidNumericKeypad(
                    onDigit = { d ->
                        sound.playTap()
                        if (answerText.length < 6) answerText += d
                    },
                    onBackspace = {
                        sound.playTap()
                        if (answerText.isNotEmpty()) answerText = answerText.dropLast(1)
                    },
                    onClear = {
                        sound.playTap()
                        answerText = ""
                    },
                    onSubmit = {
                        val parsed = answerText.toIntOrNull() ?: return@KidNumericKeypad
                        if (parsed == puzzle.missingValue) {
                            sound.playCorrect()
                            confettiTrigger++
                            blocksBuilt++
                            onRecordAttempt(puzzle.skill, puzzle.grade, true, 10, 2)
                            if (isRelaxedMode && blocksBuilt >= towerGoal) {
                                sound.playCelebration()
                                isFinished = true
                            } else {
                                nextPuzzle()
                            }
                        } else {
                            sound.playWrong()
                            shakeTrigger++
                            onRecordAttempt(puzzle.skill, puzzle.grade, false, 8, 0)
                            wrongHint = "Not quite ($parsed doesn't fit). Hint: ${puzzle.hint}"
                            answerText = ""
                        }
                    },
                    submitEnabled = answerText.isNotEmpty() && answerText != "-",
                    submitLabel = "Forge Block 🧱",
                    accentColor = MathProColors.Purple
                )
            }
        }

        ConfettiOverlay(triggerCount = confettiTrigger)
    }
}
