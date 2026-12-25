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
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mathpro.app.model.DailyPracticeStat
import com.mathpro.app.model.GradeLevel
import com.mathpro.app.model.MasteryLevel
import com.mathpro.app.model.MathSkill
import com.mathpro.app.model.SkillMastery
import com.mathpro.app.ui.AppTab
import com.mathpro.app.ui.MathProUiState
import com.mathpro.app.ui.components.GradeSelectorRow
import com.mathpro.app.ui.theme.MathProColors
import kotlin.math.roundToInt

@Composable
fun DashboardScreen(
    state: MathProUiState,
    onSelectDashboardGrade: (GradeLevel) -> Unit,
    onJumpToSkill: (AppTab, MathSkill, GradeLevel) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Progress Dashboard",
            fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold,
            color = MathProColors.TextPrimary
        )

        // Top Summary Cards: Today's Minutes, Streak, Total Solved
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatTile(
                emoji = "⏱️",
                value = "${state.todayMinutes} min",
                label = "Today",
                bg = MathProColors.PrimaryLight,
                accent = MathProColors.Primary,
                modifier = Modifier.weight(1f)
            )
            StatTile(
                emoji = "🔥",
                value = "${state.streakDays} ${if (state.streakDays == 1) "day" else "days"}",
                label = "Streak",
                bg = MathProColors.OrangeLight,
                accent = MathProColors.Orange,
                modifier = Modifier.weight(1f)
            )
            StatTile(
                emoji = "✅",
                value = "${state.totalProblemsSolved}",
                label = "Solved",
                bg = MathProColors.SuccessLight,
                accent = MathProColors.Success,
                modifier = Modifier.weight(1f)
            )
        }

        // Daily Practice Time Bar Chart (Last 7 Days)
        DailyPracticeBarChartCard(stats = state.last7Days)

        // Grade Filter for Mastery & Weak Spots
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Mastery by Grade Level",
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MathProColors.TextPrimary
            )
            GradeSelectorRow(
                selectedGrade = state.dashboardGrade,
                onSelectGrade = onSelectDashboardGrade
            )
        }

        // Weak Spots / Focus Recommendations
        if (state.weakSpots.isNotEmpty()) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MathProColors.SecondaryLight,
                border = BorderStroke(1.5.dp, MathProColors.Secondary.copy(alpha = 0.65f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "🎯 Focus Recommendations (${state.dashboardGrade.displayName})",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MathProColors.TextPrimary
                    )

                    state.weakSpots.forEach { rec ->
                        val skillColor = MathProColors.forSkill(rec.skill)
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color.White,
                            border = BorderStroke(1.dp, MathProColors.Border)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(rec.skill.emoji, fontSize = 20.sp)
                                    Text(
                                        text = rec.skill.displayName,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = skillColor
                                    )
                                }
                                Text(
                                    text = rec.reason,
                                    fontSize = 13.sp,
                                    color = MathProColors.TextSecondary
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { onJumpToSkill(AppTab.LEARN, rec.skill, rec.grade) },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.5.dp, skillColor)
                                    ) {
                                        Text("📘 Learn", fontWeight = FontWeight.Bold, color = skillColor)
                                    }
                                    Button(
                                        onClick = { onJumpToSkill(AppTab.QUIZ, rec.skill, rec.grade) },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = skillColor)
                                    ) {
                                        Text("📝 Quiz", fontWeight = FontWeight.Bold, color = Color.White)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Content Mastery Cards per Skill
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "Content Mastery — ${state.dashboardGrade.displayName}",
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MathProColors.TextPrimary
            )

            state.skillMasteries.forEach { mastery ->
                SkillMasteryCard(
                    mastery = mastery,
                    onPractice = { onJumpToSkill(AppTab.QUIZ, mastery.skill, mastery.grade) }
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
    }
}

@Composable
private fun StatTile(
    emoji: String,
    value: String,
    label: String,
    bg: Color,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = bg,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.25f))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(emoji, fontSize = 22.sp)
            Text(value, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = accent)
            Text(label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MathProColors.TextSecondary)
        }
    }
}

@Composable
private fun DailyPracticeBarChartCard(stats: List<DailyPracticeStat>) {
    val maxMins = (stats.maxOfOrNull { it.minutes } ?: 0).coerceAtLeast(10)
    val totalWeekMins = stats.sumOf { it.minutes }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Color.White,
        border = BorderStroke(1.5.dp, MathProColors.Border),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Daily Practice Time",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MathProColors.TextPrimary
                    )
                    Text(
                        text = "Last 7 days (minutes)",
                        fontSize = 12.sp,
                        color = MathProColors.TextSecondary
                    )
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MathProColors.PrimaryLight
                ) {
                    Text(
                        text = "$totalWeekMins min total",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MathProColors.Primary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(145.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Bottom
            ) {
                stats.forEachIndexed { idx, stat ->
                    val isToday = idx == stats.lastIndex
                    val barFraction = if (stat.minutes == 0) 0.06f else (stat.minutes.toFloat() / maxMins.toFloat()).coerceIn(0.14f, 1f)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = if (stat.minutes > 0) "${stat.minutes}m" else "",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isToday) MathProColors.Primary else MathProColors.TextSecondary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .width(24.dp)
                                .height((96 * barFraction).dp)
                                .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 4.dp, bottomEnd = 4.dp))
                                .background(
                                    when {
                                        stat.minutes == 0 -> MathProColors.Border
                                        isToday -> MathProColors.Primary
                                        else -> MathProColors.Sky
                                    }
                                )
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stat.dayLabel,
                            fontSize = 11.sp,
                            fontWeight = if (isToday) FontWeight.ExtraBold else FontWeight.SemiBold,
                            color = if (isToday) MathProColors.Primary else MathProColors.TextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SkillMasteryCard(
    mastery: SkillMastery,
    onPractice: () -> Unit
) {
    val skillColor = MathProColors.forSkill(mastery.skill)
    val badgeBg = when (mastery.level) {
        MasteryLevel.MASTERED -> MathProColors.SuccessLight
        MasteryLevel.PRACTICING -> MathProColors.SkyLight
        MasteryLevel.LEARNING -> MathProColors.SecondaryLight
        MasteryLevel.NOT_STARTED -> MathProColors.SurfaceMuted
    }
    val badgeText = when (mastery.level) {
        MasteryLevel.MASTERED -> MathProColors.Success
        MasteryLevel.PRACTICING -> MathProColors.Sky
        MasteryLevel.LEARNING -> MathProColors.Orange
        MasteryLevel.NOT_STARTED -> MathProColors.TextSecondary
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        border = BorderStroke(1.5.dp, MathProColors.Border)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(mastery.skill.emoji, fontSize = 20.sp)
                    Text(
                        text = mastery.skill.displayName,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MathProColors.TextPrimary
                    )
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = badgeBg
                ) {
                    Text(
                        text = mastery.level.label,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = badgeText,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            LinearProgressIndicator(
                progress = { mastery.masteryScore },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(5.dp)),
                color = skillColor,
                trackColor = MathProColors.SurfaceMuted
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (mastery.totalAttempts == 0) {
                        "No problems solved yet"
                    } else {
                        "${(mastery.recentAccuracy * 100).roundToInt()}% recent accuracy • ${mastery.totalAttempts} tried"
                    },
                    fontSize = 12.sp,
                    color = MathProColors.TextSecondary
                )
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MathProColors.lightForSkill(mastery.skill),
                    onClick = onPractice
                ) {
                    Text(
                        text = "Practice →",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = skillColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}
