package com.mathpro.app.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mathpro.app.data.SoundManager
import com.mathpro.app.engine.MathProblemEngine
import com.mathpro.app.model.AvatarCatalog
import com.mathpro.app.model.AvatarProfile
import com.mathpro.app.model.GradeLevel
import com.mathpro.app.model.MathSkill
import com.mathpro.app.model.StickerCatalog
import com.mathpro.app.model.WrongAnswerFeedback
import com.mathpro.app.ui.components.AnswerDisplayRow
import com.mathpro.app.ui.components.AvatarBadge
import com.mathpro.app.ui.components.ConfettiOverlay
import com.mathpro.app.ui.components.KidNumericKeypad
import com.mathpro.app.ui.components.SkillSelectorRow
import com.mathpro.app.ui.components.WrongAnswerFeedbackCard
import com.mathpro.app.ui.theme.MathProColors
import kotlinx.coroutines.delay
import kotlin.random.Random

enum class PlayMode { HUB, TURBO_RACE, TIC_TAC_TOE, NUMBER_BUILDER }

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlayScreen(
    selectedSkill: MathSkill,
    selectedGrade: GradeLevel,
    mixedSkills: Set<MathSkill>,
    isRelaxedMode: Boolean,
    totalStars: Int,
    avatar: AvatarProfile,
    sessionTriggerId: Int,
    initialGame: PlayMode = PlayMode.HUB,
    sound: SoundManager,
    onSelectSkill: (MathSkill) -> Unit,
    onSetRelaxedMode: (Boolean) -> Unit,
    onOpenAvatarEditor: () -> Unit,
    onRecordAttempt: (MathSkill, GradeLevel, Boolean, Int, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeMode by remember(sessionTriggerId, initialGame) { mutableStateOf(initialGame) }

    when (activeMode) {
        PlayMode.HUB -> {
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Racer Garage Banner
                val teamColor = Color(AvatarCatalog.colorLongFor(avatar.colorId))
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .clickable { onOpenAvatarEditor() },
                    shape = RoundedCornerShape(22.dp),
                    color = teamColor.copy(alpha = 0.12f),
                    border = BorderStroke(2.dp, teamColor.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AvatarBadge(avatar = avatar, size = 54.dp, showCarPill = true)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${avatar.name}'s Arcade",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MathProColors.TextPrimary
                            )
                            Text(
                                text = "Car: ${avatar.carEmoji} ${avatar.carName} • ⭐ $totalStars",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = teamColor
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = teamColor
                        ) {
                            Text(
                                text = "Edit 🎨",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                }

                SkillSelectorRow(selectedSkill = selectedSkill, onSelectSkill = onSelectSkill)

                // Relaxed vs Live Arcade Toggle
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
                            .padding(horizontal = 16.dp, vertical = 11.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isRelaxedMode) "🌿 Relaxed Mode (No Timer)" else "🔥 Live Arcade Speed",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MathProColors.TextPrimary
                            )
                            Text(
                                text = if (isRelaxedMode) "CPU cars wait for your answer — zero stress!" else "CPU cars cruise live — answer fast for NITRO!",
                                fontSize = 12.sp,
                                color = MathProColors.TextSecondary
                            )
                        }
                        Switch(checked = isRelaxedMode, onCheckedChange = onSetRelaxedMode)
                    }
                }

                // Game 1: Sideways Turbo Car Race
                GameHubCard(
                    emoji = avatar.carEmoji,
                    title = "Turbo Car Race",
                    badge = if (isRelaxedMode) "Turn-Based Race" else "Live 3-Lane Race",
                    description = "Race sideways against 2 computer cars! Answer quickly on the keypad to trigger NITRO BOOST and cross the checkered line 1st!",
                    accent = MathProColors.Coral,
                    bg = MathProColors.CoralLight,
                    onPlay = {
                        sound.playTap()
                        activeMode = PlayMode.TURBO_RACE
                    }
                )

                // Game 2: Math Tic-Tac-Toe
                GameHubCard(
                    emoji = "⭕",
                    title = "Math Tic-Tac-Toe",
                    badge = "${avatar.characterEmoji} vs 🤖 Bot",
                    description = "Tap any square on the 3×3 board and solve the math problem first to claim it! Get 3 in a row to beat Math Bot.",
                    accent = MathProColors.Sky,
                    bg = MathProColors.SkyLight,
                    onPlay = {
                        sound.playTap()
                        activeMode = PlayMode.TIC_TAC_TOE
                    }
                )

                // Game 3: Number Builder
                GameHubCard(
                    emoji = "🧱",
                    title = "Number Builder",
                    badge = if (isRelaxedMode) "Relaxed Forge" else "Speed Forge",
                    description = "Find the missing piece (like 8 + [?] = 15) to forge 5 glowing energy blocks and build a tower!",
                    accent = MathProColors.Purple,
                    bg = MathProColors.PurpleLight,
                    onPlay = {
                        sound.playTap()
                        activeMode = PlayMode.NUMBER_BUILDER
                    }
                )

                // Sticker Trophy Shelf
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
                                text = "🏅 Trophy & Sticker Shelf",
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

        PlayMode.TURBO_RACE -> {
            TurboRaceGame(
                skill = selectedSkill,
                grade = selectedGrade,
                mixedSkills = mixedSkills,
                isRelaxedMode = isRelaxedMode,
                avatar = avatar,
                sound = sound,
                onRecordAttempt = onRecordAttempt,
                onExit = {
                    sound.playTap()
                    activeMode = PlayMode.HUB
                },
                modifier = modifier
            )
        }

        PlayMode.TIC_TAC_TOE -> {
            MathTicTacToeGame(
                skill = selectedSkill,
                grade = selectedGrade,
                mixedSkills = mixedSkills,
                avatar = avatar,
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
        shape = RoundedCornerShape(24.dp),
        color = Color.White,
        border = BorderStroke(2.dp, accent.copy(alpha = 0.45f)),
        shadowElevation = 3.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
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
            Text(description, fontSize = 13.sp, color = MathProColors.TextSecondary)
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

/**
 * GAME 1: Sideways 3-Lane Arcade Car Race against 2 Computer-Controlled Cars!
 */
@Composable
private fun TurboRaceGame(
    skill: MathSkill,
    grade: GradeLevel,
    mixedSkills: Set<MathSkill>,
    isRelaxedMode: Boolean,
    avatar: AvatarProfile,
    sound: SoundManager,
    onRecordAttempt: (MathSkill, GradeLevel, Boolean, Int, Int) -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    var problem by remember { mutableStateOf(MathProblemEngine.generateProblem(skill, grade, mixedSkills)) }
    var answerText by remember { mutableStateOf("") }
    var remainderText by remember { mutableStateOf("") }
    var editingRemainder by remember { mutableStateOf(false) }

    // 0f = start line, 1f = checkered finish line
    var playerProgress by remember { mutableFloatStateOf(0f) }
    var cpu1Progress by remember { mutableFloatStateOf(0f) }
    var cpu2Progress by remember { mutableFloatStateOf(0f) }
    var roadPhase by remember { mutableFloatStateOf(0f) }

    var comboStreak by remember { mutableIntStateOf(0) }
    var solvedCount by remember { mutableIntStateOf(0) }
    var showNitroFlame by remember { mutableStateOf(false) }
    var raceFinished by remember { mutableStateOf(false) }
    var finishPlace by remember { mutableIntStateOf(1) }
    var wrongFeedback by remember { mutableStateOf<WrongAnswerFeedback?>(null) }
    var shakeTrigger by remember { mutableIntStateOf(0) }
    var confettiTrigger by remember { mutableIntStateOf(0) }

    val teamColor = Color(AvatarCatalog.colorLongFor(avatar.colorId))

    // Live CPU car movement & scrolling road animation (paused during feedback or finished)
    LaunchedEffect(isRelaxedMode, raceFinished, wrongFeedback) {
        if (!raceFinished && wrongFeedback == null) {
            while (!raceFinished) {
                delay(100)
                roadPhase = (roadPhase + 0.08f) % 1f
                if (!isRelaxedMode) {
                    // Steady, exciting arcade rival pace (~30-35 seconds across track)
                    cpu1Progress = (cpu1Progress + 0.0029f + Random.nextFloat() * 0.0007f).coerceAtMost(1f)
                    cpu2Progress = (cpu2Progress + 0.0024f + Random.nextFloat() * 0.0009f).coerceAtMost(1f)
                    if (cpu1Progress >= 1f && cpu2Progress >= 1f && playerProgress < 1f) {
                        finishPlace = 3
                        raceFinished = true
                    }
                }
            }
        }
    }

    // Brief nitro flame glow after each boost
    LaunchedEffect(showNitroFlame) {
        if (showNitroFlame) {
            delay(550)
            showNitroFlame = false
        }
    }

    val liveRank = 1 + (if (cpu1Progress > playerProgress) 1 else 0) + (if (cpu2Progress > playerProgress) 1 else 0)
    val rankLabel = when (liveRank) {
        1 -> "🥇 1st"
        2 -> "🥈 2nd"
        else -> "🥉 3rd"
    }

    fun nextProblem() {
        problem = MathProblemEngine.generateProblem(skill, grade, mixedSkills)
        answerText = ""
        remainderText = ""
        editingRemainder = false
        wrongFeedback = null
    }

    fun restartRace() {
        sound.playTap()
        playerProgress = 0f
        cpu1Progress = 0f
        cpu2Progress = 0f
        comboStreak = 0
        solvedCount = 0
        raceFinished = false
        finishPlace = 1
        nextProblem()
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Arcade Race HUD
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (liveRank == 1) MathProColors.SecondaryLight else MathProColors.PrimaryLight
                    ) {
                        Text(
                            text = rankLabel,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MathProColors.TextPrimary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                    if (comboStreak >= 2) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MathProColors.OrangeLight
                        ) {
                            Text(
                                text = "🔥 x$comboStreak NITRO",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MathProColors.Orange,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                            )
                        }
                    }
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
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
            }

            // SIDEWAYS 3-LANE RACE TRACK
            SidewaysRaceTrack(
                playerAvatar = avatar,
                playerColor = teamColor,
                playerProgress = playerProgress,
                cpu1Progress = cpu1Progress,
                cpu2Progress = cpu2Progress,
                roadPhase = roadPhase,
                showNitro = showNitroFlame
            )

            if (raceFinished) {
                val podiumEmoji = when (finishPlace) {
                    1 -> "🏆"
                    2 -> "🥈"
                    else -> "🥉"
                }
                val bonusStars = when (finishPlace) {
                    1 -> 6
                    2 -> 4
                    else -> 2
                }
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color.White,
                    border = BorderStroke(2.5.dp, teamColor),
                    shadowElevation = 4.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(podiumEmoji, fontSize = 54.sp)
                        Text(
                            text = when (finishPlace) {
                                1 -> "1st Place Victory!"
                                2 -> "2nd Place Finish!"
                                else -> "Great Race!"
                            },
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MathProColors.TextPrimary
                        )
                        Text(
                            text = "${avatar.name} solved $solvedCount problems in ${avatar.carName} and earned +${solvedCount * 2 + bonusStars} ⭐!",
                            fontSize = 14.sp,
                            color = MathProColors.TextSecondary,
                            textAlign = TextAlign.Center
                        )
                        Button(
                            onClick = { restartRace() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = teamColor)
                        ) {
                            Text("Race Again! 🏁", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                        }
                        OutlinedButton(
                            onClick = onExit,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Back to Arcade", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else {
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
                        nextLabel = "Got It — Back on Track →"
                    )
                } else {
                    // Compact Question + Answer Box
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color.White,
                        border = BorderStroke(2.dp, teamColor.copy(alpha = 0.45f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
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
                                accentColor = teamColor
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
                                comboStreak++
                                solvedCount++
                                showNitroFlame = true

                                val boost = if (comboStreak >= 3) 0.17f else 0.135f
                                val nextPlayer = (playerProgress + boost).coerceAtMost(1f)
                                playerProgress = nextPlayer

                                if (isRelaxedMode) {
                                    cpu1Progress = (cpu1Progress + 0.10f).coerceAtMost(0.96f)
                                    cpu2Progress = (cpu2Progress + 0.085f).coerceAtMost(0.94f)
                                }

                                if (nextPlayer >= 1f) {
                                    finishPlace = 1 + (if (cpu1Progress >= 1f) 1 else 0) + (if (cpu2Progress >= 1f) 1 else 0)
                                    val bonus = when (finishPlace) {
                                        1 -> 6
                                        2 -> 4
                                        else -> 2
                                    }
                                    sound.playCelebration()
                                    onRecordAttempt(problem.skill, problem.grade, true, 7, 2 + bonus)
                                    raceFinished = true
                                } else {
                                    onRecordAttempt(problem.skill, problem.grade, true, 7, 2)
                                    nextProblem()
                                }
                            } else {
                                sound.playWrong()
                                shakeTrigger++
                                comboStreak = 0
                                if (isRelaxedMode) {
                                    cpu1Progress = (cpu1Progress + 0.07f).coerceAtMost(0.98f)
                                }
                                onRecordAttempt(problem.skill, problem.grade, false, 8, 0)
                                wrongFeedback = MathProblemEngine.analyzeWrongAnswer(problem, parsedAns, parsedRem)
                            }
                        },
                        submitEnabled = answerText.isNotEmpty() && answerText != "-",
                        submitLabel = "NITRO BOOST! ⚡",
                        accentColor = teamColor,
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
private fun SidewaysRaceTrack(
    playerAvatar: AvatarProfile,
    playerColor: Color,
    playerProgress: Float,
    cpu1Progress: Float,
    cpu2Progress: Float,
    roadPhase: Float,
    showNitro: Boolean
) {
    val animPlayer by animateFloatAsState(targetValue = playerProgress, animationSpec = tween(260), label = "player")
    val animCpu1 by animateFloatAsState(targetValue = cpu1Progress, animationSpec = tween(140), label = "cpu1")
    val animCpu2 by animateFloatAsState(targetValue = cpu2Progress, animationSpec = tween(140), label = "cpu2")

    Surface(
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(3.dp, Color(0xFF232946)),
        shadowElevation = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .height(168.dp)
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val trackWidthDp = maxWidth
            val usableTravelDp = (trackWidthDp - 78.dp).coerceAtLeast(100.dp)

            // Draw Asphalt, Curbs, Scrolling Lane Dashes, and Checkered Finish Line
            Canvas(modifier = Modifier.fillMaxSize()) {
                val curbH = 12f
                val roadTop = curbH
                val roadBottom = size.height - curbH
                val roadH = roadBottom - roadTop

                // Asphalt background
                drawRect(color = Color(0xFF2B304A), size = size)

                // Red & white arcade curbs (top and bottom)
                val stripeW = 28f
                val stripeOffset = roadPhase * stripeW * 2f
                var sx = -stripeW * 2f + stripeOffset
                var toggle = true
                while (sx < size.width + stripeW) {
                    val c = if (toggle) Color(0xFFFF4D6D) else Color.White
                    drawRect(color = c, topLeft = Offset(sx, 0f), size = Size(stripeW, curbH))
                    drawRect(color = c, topLeft = Offset(sx, roadBottom), size = Size(stripeW, curbH))
                    sx += stripeW
                    toggle = !toggle
                }

                // Scrolling dashed lane dividers (2 dividers for 3 lanes)
                val dashW = 30f
                val gapW = 26f
                val dashOffset = roadPhase * (dashW + gapW)
                val lane1Y = roadTop + roadH / 3f
                val lane2Y = roadTop + (roadH * 2f) / 3f
                var dx = size.width - dashOffset
                while (dx > -dashW) {
                    drawRect(
                        color = Color.White.copy(alpha = 0.55f),
                        topLeft = Offset(dx, lane1Y - 2f),
                        size = Size(dashW, 4f)
                    )
                    drawRect(
                        color = Color.White.copy(alpha = 0.55f),
                        topLeft = Offset(dx, lane2Y - 2f),
                        size = Size(dashW, 4f)
                    )
                    dx -= (dashW + gapW)
                }

                // Checkered Finish Line on the right
                val finishX = size.width - 34f
                val sq = 11f
                var row = 0
                var y = roadTop
                while (y < roadBottom) {
                    for (col in 0..1) {
                        val isWhite = (row + col) % 2 == 0
                        drawRect(
                            color = if (isWhite) Color.White else Color(0xFF111322),
                            topLeft = Offset(finishX + col * sq, y),
                            size = Size(sq, sq.coerceAtMost(roadBottom - y))
                        )
                    }
                    y += sq
                    row++
                }
            }

            // 3 Car Lanes
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.SpaceEvenly
            ) {
                // Lane 1: Player
                RaceLaneRow(
                    progress = animPlayer,
                    usableTravelDp = usableTravelDp,
                    carEmoji = playerAvatar.carEmoji,
                    driverTag = "${playerAvatar.characterEmoji} YOU",
                    badgeColor = playerColor,
                    showNitro = showNitro
                )
                // Lane 2: CPU 1
                RaceLaneRow(
                    progress = animCpu1,
                    usableTravelDp = usableTravelDp,
                    carEmoji = "🚗",
                    driverTag = "🤖 Blaze",
                    badgeColor = MathProColors.Orange,
                    showNitro = false
                )
                // Lane 3: CPU 2
                RaceLaneRow(
                    progress = animCpu2,
                    usableTravelDp = usableTravelDp,
                    carEmoji = "🚙",
                    driverTag = "🦖 Rex",
                    badgeColor = MathProColors.Sky,
                    showNitro = false
                )
            }
        }
    }
}

@Composable
private fun RaceLaneRow(
    progress: Float,
    usableTravelDp: androidx.compose.ui.unit.Dp,
    carEmoji: String,
    driverTag: String,
    badgeColor: Color,
    showNitro: Boolean
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        val xOffset = 8.dp + usableTravelDp * progress.coerceIn(0f, 1f)
        Row(
            modifier = Modifier.offset(x = xOffset),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            if (showNitro) {
                Text(text = "🔥", fontSize = 18.sp)
            }
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = badgeColor.copy(alpha = 0.92f)
            ) {
                Text(
                    text = driverTag,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
            // Flip horizontally so car emojis face RIGHT toward the finish line!
            Text(
                text = carEmoji,
                fontSize = 28.sp,
                modifier = Modifier.graphicsLayer(scaleX = -1f)
            )
        }
    }
}

/**
 * GAME 2: Math Tic-Tac-Toe! Tap any empty square -> answer a math problem first to claim it!
 */
private enum class TicCell { EMPTY, PLAYER, CPU }

@Composable
private fun MathTicTacToeGame(
    skill: MathSkill,
    grade: GradeLevel,
    mixedSkills: Set<MathSkill>,
    avatar: AvatarProfile,
    sound: SoundManager,
    onRecordAttempt: (MathSkill, GradeLevel, Boolean, Int, Int) -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    var board by remember { mutableStateOf(List(9) { TicCell.EMPTY }) }
    var selectedSquare by remember { mutableStateOf<Int?>(null) }
    var activeProblem by remember { mutableStateOf(MathProblemEngine.generateProblem(skill, grade, mixedSkills)) }
    var answerText by remember { mutableStateOf("") }
    var remainderText by remember { mutableStateOf("") }
    var editingRemainder by remember { mutableStateOf(false) }
    var cpuThinking by remember { mutableStateOf(false) }
    var winner by remember { mutableStateOf<TicCell?>(null) } // PLAYER, CPU, or EMPTY for Draw
    var winningLine by remember { mutableStateOf<List<Int>>(emptyList()) }
    var wrongFeedback by remember { mutableStateOf<WrongAnswerFeedback?>(null) }
    var shakeTrigger by remember { mutableIntStateOf(0) }
    var confettiTrigger by remember { mutableIntStateOf(0) }

    val teamColor = Color(AvatarCatalog.colorLongFor(avatar.colorId))

    val winLines = remember {
        listOf(
            listOf(0, 1, 2), listOf(3, 4, 5), listOf(6, 7, 8),
            listOf(0, 3, 6), listOf(1, 4, 7), listOf(2, 5, 8),
            listOf(0, 4, 8), listOf(2, 4, 6)
        )
    }

    fun checkBoardOutcome(b: List<TicCell>): Pair<TicCell?, List<Int>> {
        for (line in winLines) {
            val c = b[line[0]]
            if (c != TicCell.EMPTY && c == b[line[1]] && c == b[line[2]]) {
                return c to line
            }
        }
        if (b.none { it == TicCell.EMPTY }) return TicCell.EMPTY to emptyList() // Draw
        return null to emptyList()
    }

    fun pickCpuMove(b: List<TicCell>): Int? {
        val empty = b.indices.filter { b[it] == TicCell.EMPTY }
        if (empty.isEmpty()) return null

        // 1. Win if possible
        for (idx in empty) {
            val test = b.toMutableList().apply { this[idx] = TicCell.CPU }
            if (checkBoardOutcome(test).first == TicCell.CPU) return idx
        }
        // 2. Block player win 70% of the time (smart, yet fun & beatable for kids!)
        if (Random.nextFloat() < 0.70f) {
            for (idx in empty) {
                val test = b.toMutableList().apply { this[idx] = TicCell.PLAYER }
                if (checkBoardOutcome(test).first == TicCell.PLAYER) return idx
            }
        }
        // 3. Center or random open square
        if (4 in empty && Random.nextFloat() < 0.65f) return 4
        return empty.random()
    }

    // Trigger CPU move smoothly after player claims a square (or passes turn)
    LaunchedEffect(cpuThinking) {
        if (cpuThinking && winner == null) {
            delay(550)
            val cpuIdx = pickCpuMove(board)
            if (cpuIdx != null) {
                val nextBoard = board.toMutableList().apply { this[cpuIdx] = TicCell.CPU }
                board = nextBoard
                val (outcome, line) = checkBoardOutcome(nextBoard)
                if (outcome != null) {
                    winner = outcome
                    winningLine = line
                    if (outcome == TicCell.EMPTY) sound.playCorrect() else sound.playWrong()
                } else {
                    sound.playTap()
                }
            }
            cpuThinking = false
        }
    }

    fun resetGame() {
        sound.playTap()
        board = List(9) { TicCell.EMPTY }
        selectedSquare = null
        answerText = ""
        remainderText = ""
        editingRemainder = false
        cpuThinking = false
        winner = null
        winningLine = emptyList()
        wrongFeedback = null
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "⭕ Math Tic-Tac-Toe",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MathProColors.Sky
                )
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
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
            }

            // Players Banner
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    color = if (!cpuThinking && winner == null) teamColor.copy(alpha = 0.16f) else Color.White,
                    border = BorderStroke(if (!cpuThinking && winner == null) 2.5.dp else 1.dp, teamColor)
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AvatarBadge(avatar = avatar, size = 34.dp)
                        Column {
                            Text(avatar.name, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                            Text(
                                text = if (!cpuThinking && winner == null) "Your turn!" else "Player",
                                fontSize = 11.sp,
                                color = teamColor,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    color = if (cpuThinking) MathProColors.CoralLight else Color.White,
                    border = BorderStroke(if (cpuThinking) 2.5.dp else 1.dp, MathProColors.Coral)
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(MathProColors.Coral),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🤖", fontSize = 18.sp)
                        }
                        Column {
                            Text("Math Bot", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                            Text(
                                text = if (cpuThinking) "Thinking..." else "CPU",
                                fontSize = 11.sp,
                                color = MathProColors.Coral,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // 3x3 Arcade Board
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Color.White,
                border = BorderStroke(2.dp, MathProColors.Border),
                shadowElevation = 3.dp,
                modifier = Modifier.fillMaxWidth(0.86f)
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    for (r in 0..2) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            for (c in 0..2) {
                                val idx = r * 3 + c
                                val cell = board[idx]
                                val isTargeted = selectedSquare == idx
                                val isWinningCell = idx in winningLine
                                val cellBg = when {
                                    isWinningCell -> MathProColors.SecondaryLight
                                    isTargeted -> teamColor.copy(alpha = 0.2f)
                                    cell == TicCell.PLAYER -> teamColor.copy(alpha = 0.12f)
                                    cell == TicCell.CPU -> MathProColors.CoralLight
                                    else -> MathProColors.Background
                                }
                                val cellBorder = when {
                                    isWinningCell -> MathProColors.Secondary
                                    isTargeted -> teamColor
                                    cell == TicCell.PLAYER -> teamColor.copy(alpha = 0.5f)
                                    cell == TicCell.CPU -> MathProColors.Coral.copy(alpha = 0.5f)
                                    else -> MathProColors.Border
                                }

                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable(
                                            enabled = cell == TicCell.EMPTY && winner == null && !cpuThinking && wrongFeedback == null
                                        ) {
                                            sound.playTap()
                                            selectedSquare = idx
                                            activeProblem = MathProblemEngine.generateProblem(skill, grade, mixedSkills)
                                            answerText = ""
                                            remainderText = ""
                                            editingRemainder = false
                                        },
                                    shape = RoundedCornerShape(16.dp),
                                    color = cellBg,
                                    border = BorderStroke(if (isTargeted || isWinningCell) 3.dp else 1.5.dp, cellBorder)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        when {
                                            cell == TicCell.PLAYER -> Text(avatar.characterEmoji, fontSize = 34.sp)
                                            cell == TicCell.CPU -> Text("🤖", fontSize = 32.sp)
                                            isTargeted -> Text("?", fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, color = teamColor)
                                            else -> Text("+", fontSize = 18.sp, color = MathProColors.Border)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Game Over Banner OR Active Problem Keypad OR Prompt to Tap a Square
            val outcome = winner
            if (outcome != null) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color.White,
                    border = BorderStroke(2.dp, if (outcome == TicCell.PLAYER) MathProColors.Success else MathProColors.Primary),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = when (outcome) {
                                TicCell.PLAYER -> "🏆 ${avatar.name} Wins!"
                                TicCell.CPU -> "🤖 Math Bot Wins!"
                                TicCell.EMPTY -> "🤝 It's a Tie!"
                            },
                            fontSize = 23.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MathProColors.TextPrimary
                        )
                        Text(
                            text = when (outcome) {
                                TicCell.PLAYER -> "3 in a row! You earned +5 bonus ⭐!"
                                TicCell.CPU -> "Close match! Try a rematch and block Math Bot!"
                                TicCell.EMPTY -> "Great defense! You earned +2 bonus ⭐!"
                            },
                            fontSize = 14.sp,
                            color = MathProColors.TextSecondary,
                            textAlign = TextAlign.Center
                        )
                        Button(
                            onClick = { resetGame() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = teamColor)
                        ) {
                            Text("Play Again! 🎮", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                        }
                    }
                }
            } else if (wrongFeedback != null) {
                WrongAnswerFeedbackCard(
                    feedback = wrongFeedback!!,
                    onTryAgain = {
                        sound.playTap()
                        wrongFeedback = null
                        answerText = ""
                        remainderText = ""
                        editingRemainder = false
                    },
                    onGotItNext = {
                        sound.playTap()
                        wrongFeedback = null
                        selectedSquare = null
                        cpuThinking = true
                    },
                    nextLabel = "Got It — Pass Turn →"
                )
            } else if (selectedSquare != null) {
                // Solve problem first to claim the tapped square!
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White,
                    border = BorderStroke(2.dp, teamColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Solve to claim your square!",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = teamColor
                        )
                        Text(
                            text = activeProblem.promptText,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MathProColors.TextPrimary
                        )
                        AnswerDisplayRow(
                            answerText = answerText,
                            remainderText = remainderText,
                            usesRemainder = activeProblem.usesRemainder,
                            editingRemainder = editingRemainder,
                            onSelectField = { editingRemainder = it },
                            shakeTrigger = shakeTrigger,
                            accentColor = teamColor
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
                        val sq = selectedSquare ?: return@KidNumericKeypad

                        if (activeProblem.isCorrect(parsedAns, parsedRem)) {
                            sound.playCorrect()
                            confettiTrigger++
                            val nextBoard = board.toMutableList().apply { this[sq] = TicCell.PLAYER }
                            board = nextBoard
                            selectedSquare = null
                            answerText = ""
                            remainderText = ""

                            val (res, line) = checkBoardOutcome(nextBoard)
                            if (res != null) {
                                winner = res
                                winningLine = line
                                val bonus = if (res == TicCell.PLAYER) 5 else 2
                                sound.playCelebration()
                                onRecordAttempt(activeProblem.skill, activeProblem.grade, true, 9, 2 + bonus)
                            } else {
                                onRecordAttempt(activeProblem.skill, activeProblem.grade, true, 9, 2)
                                cpuThinking = true
                            }
                        } else {
                            sound.playWrong()
                            shakeTrigger++
                            onRecordAttempt(activeProblem.skill, activeProblem.grade, false, 9, 0)
                            wrongFeedback = MathProblemEngine.analyzeWrongAnswer(activeProblem, parsedAns, parsedRem)
                        }
                    },
                    submitEnabled = answerText.isNotEmpty() && answerText != "-",
                    submitLabel = "Claim Square ${avatar.characterEmoji}",
                    accentColor = teamColor,
                    allowNegative = activeProblem.allowsNegativeInput,
                    onToggleNegative = {
                        sound.playTap()
                        answerText = if (answerText.startsWith("-")) answerText.drop(1) else "-$answerText"
                    },
                    allowRemainder = activeProblem.usesRemainder,
                    editingRemainder = editingRemainder,
                    onToggleRemainder = {
                        sound.playTap()
                        editingRemainder = !editingRemainder
                    }
                )
            } else {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = teamColor.copy(alpha = 0.12f),
                    border = BorderStroke(1.5.dp, teamColor.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (cpuThinking) "🤖 Math Bot is choosing a square..." else "👆 Tap any open square on the board to unlock a math question!",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = teamColor,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(16.dp)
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
                            Text("Back to Arcade", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else {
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
