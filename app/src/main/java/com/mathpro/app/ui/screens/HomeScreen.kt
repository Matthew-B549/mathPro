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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mathpro.app.model.AvatarCatalog
import com.mathpro.app.model.GradeLevel
import com.mathpro.app.model.MathSkill
import com.mathpro.app.ui.AppTab
import com.mathpro.app.ui.MathProUiState
import com.mathpro.app.ui.components.AvatarBadge
import com.mathpro.app.ui.components.GradeSelectorRow
import com.mathpro.app.ui.theme.MathProColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    state: MathProUiState,
    onSelectGrade: (GradeLevel) -> Unit,
    onSelectSkill: (MathSkill) -> Unit,
    onToggleMixedSkill: (MathSkill) -> Unit,
    onLaunchMode: (AppTab) -> Unit,
    onLaunchQuickGame: (PlayMode) -> Unit,
    onOpenAvatarEditor: () -> Unit,
    modifier: Modifier = Modifier
) {
    val teamColor = Color(AvatarCatalog.colorLongFor(state.avatar.colorId))

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Arcade Player Profile & Level Hero Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(26.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(teamColor, MathProColors.Primary, Color(0xFF8B5CF6))
                    )
                )
                .padding(18.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AvatarBadge(
                        avatar = state.avatar,
                        size = 62.dp,
                        showCarPill = true,
                        onClick = onOpenAvatarEditor
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "LEVEL ${state.playerLevel} RACER",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MathProColors.Secondary
                        )
                        Text(
                            text = state.avatar.name,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            maxLines = 1
                        )
                        Text(
                            text = "${state.avatar.carEmoji} ${state.avatar.carName}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onOpenAvatarEditor() },
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White.copy(alpha = 0.22f)
                    ) {
                        Text(
                            text = "🎨 Edit",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }

                // Level XP Bar
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "⭐ ${state.totalStars} Stars",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Text(
                            text = "Next Level: ${15 - (state.totalStars % 15)} ⭐",
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                    LinearProgressIndicator(
                        progress = { state.levelProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = MathProColors.Secondary,
                        trackColor = Color.White.copy(alpha = 0.25f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HeroPill("🔥 ${state.streakDays}-day streak", Modifier.weight(1f))
                    HeroPill("⏱️ ${state.todayMinutes} min today", Modifier.weight(1f))
                    HeroPill("🎯 ${state.selectedGrade.displayName}", Modifier.weight(1f))
                }
            }
        }

        // Quick-Launch Arcade Games Row
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "🎮 Quick Arcade Games",
                fontSize = 17.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MathProColors.TextPrimary
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickArcadeTile(
                    emoji = state.avatar.carEmoji,
                    title = "Turbo Race",
                    subtitle = "3-lane sideways race!",
                    accent = MathProColors.Coral,
                    bg = MathProColors.CoralLight,
                    onClick = { onLaunchQuickGame(PlayMode.TURBO_RACE) },
                    modifier = Modifier.weight(1f)
                )
                QuickArcadeTile(
                    emoji = "⭕",
                    title = "Tic-Tac-Toe",
                    subtitle = "Solve to claim!",
                    accent = MathProColors.Sky,
                    bg = MathProColors.SkyLight,
                    onClick = { onLaunchQuickGame(PlayMode.TIC_TAC_TOE) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Grade Switcher
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Pick Your Grade",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MathProColors.TextPrimary
                )
                Text(
                    text = state.selectedGrade.ageRange,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MathProColors.Primary
                )
            }
            GradeSelectorRow(
                selectedGrade = state.selectedGrade,
                onSelectGrade = onSelectGrade
            )
        }

        // Skill Selector Grid
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Choose a Math Skill",
                fontSize = 17.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MathProColors.TextPrimary
            )

            val skills = MathSkill.entries
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SkillCard(skills[0], state.selectedSkill == skills[0], { onSelectSkill(skills[0]) }, Modifier.weight(1f))
                    SkillCard(skills[1], state.selectedSkill == skills[1], { onSelectSkill(skills[1]) }, Modifier.weight(1f))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SkillCard(skills[2], state.selectedSkill == skills[2], { onSelectSkill(skills[2]) }, Modifier.weight(1f))
                    SkillCard(skills[3], state.selectedSkill == skills[3], { onSelectSkill(skills[3]) }, Modifier.weight(1f))
                }
                SkillCard(skills[4], state.selectedSkill == skills[4], { onSelectSkill(skills[4]) }, Modifier.fillMaxWidth())
            }

            if (state.selectedSkill == MathSkill.MIXED) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MathProColors.OrangeLight,
                    border = BorderStroke(1.dp, MathProColors.Orange.copy(alpha = 0.4f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Skills included in Mixed Practice:",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MathProColors.TextPrimary
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MathSkill.coreSkills.forEach { core ->
                                val active = state.mixedSkills.contains(core)
                                Surface(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { onToggleMixedSkill(core) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (active) MathProColors.forSkill(core) else Color.White,
                                    border = BorderStroke(1.dp, MathProColors.forSkill(core))
                                ) {
                                    Text(
                                        text = "${core.symbol} ${core.displayName}",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (active) Color.White else MathProColors.TextPrimary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Learn & Quiz Modes
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "Learn & Practice",
                fontSize = 17.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MathProColors.TextPrimary
            )

            ModeActionCard(
                emoji = "📘",
                title = "Learn",
                subtitle = "Interactive visual mini-lesson for ${state.selectedSkill.displayName}",
                accent = MathProColors.Sky,
                bg = MathProColors.SkyLight,
                onClick = { onLaunchMode(AppTab.LEARN) }
            )
            ModeActionCard(
                emoji = "📝",
                title = "Quiz",
                subtitle = "${state.quizLength} free-response questions with step-by-step help",
                accent = MathProColors.Success,
                bg = MathProColors.SuccessLight,
                onClick = { onLaunchMode(AppTab.QUIZ) }
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun QuickArcadeTile(
    emoji: String,
    title: String,
    subtitle: String,
    accent: Color,
    bg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(22.dp),
        color = Color.White,
        border = BorderStroke(2.5.dp, accent),
        shadowElevation = 4.dp
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(bg),
                contentAlignment = Alignment.Center
            ) {
                Text(text = emoji, fontSize = 28.sp)
            }
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MathProColors.TextPrimary
            )
            Text(
                text = subtitle,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = accent
            )
        }
    }
}

@Composable
private fun HeroPill(text: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = Color.White.copy(alpha = 0.18f)
    ) {
        Text(
            text = text,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            maxLines = 1
        )
    }
}

@Composable
private fun SkillCard(
    skill: MathSkill,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val color = MathProColors.forSkill(skill)
    val light = MathProColors.lightForSkill(skill)

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        color = if (selected) light else Color.White,
        border = BorderStroke(
            width = if (selected) 2.5.dp else 1.5.dp,
            color = if (selected) color else MathProColors.Border
        ),
        shadowElevation = if (selected) 3.dp else 1.dp
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(if (selected) color else light),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = skill.symbol,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (selected) Color.White else color
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = skill.displayName,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MathProColors.TextPrimary
                )
                Text(
                    text = skill.shortDescription,
                    fontSize = 12.sp,
                    color = MathProColors.TextSecondary,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun ModeActionCard(
    emoji: String,
    title: String,
    subtitle: String,
    accent: Color,
    bg: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(22.dp),
        color = Color.White,
        border = BorderStroke(1.5.dp, accent.copy(alpha = 0.35f)),
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(bg),
                contentAlignment = Alignment.Center
            ) {
                Text(text = emoji, fontSize = 26.sp)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = accent
                )
                Text(
                    text = subtitle,
                    fontSize = 13.sp,
                    color = MathProColors.TextSecondary
                )
            }
            Surface(
                shape = CircleShape,
                color = accent
            ) {
                Text(
                    text = "→",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
    }
}
