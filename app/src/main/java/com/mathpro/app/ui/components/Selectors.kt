package com.mathpro.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mathpro.app.model.GradeLevel
import com.mathpro.app.model.MathSkill
import com.mathpro.app.ui.theme.MathProColors

@Composable
fun GradeSelectorRow(
    selectedGrade: GradeLevel,
    onSelectGrade: (GradeLevel) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        GradeLevel.entries.forEach { grade ->
            val selected = grade == selectedGrade
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onSelectGrade(grade) },
                shape = RoundedCornerShape(16.dp),
                color = if (selected) MathProColors.Primary else Color.White,
                border = BorderStroke(
                    width = if (selected) 2.dp else 1.5.dp,
                    color = if (selected) MathProColors.Primary else MathProColors.Border
                ),
                shadowElevation = if (selected) 3.dp else 0.dp
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = grade.displayName,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (selected) Color.White else MathProColors.TextPrimary
                    )
                    Text(
                        text = grade.difficultyTag,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (selected) Color.White.copy(alpha = 0.85f) else MathProColors.TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
fun SkillSelectorRow(
    selectedSkill: MathSkill,
    onSelectSkill: (MathSkill) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        MathSkill.entries.forEach { skill ->
            val selected = skill == selectedSkill
            val color = MathProColors.forSkill(skill)
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onSelectSkill(skill) },
                shape = RoundedCornerShape(16.dp),
                color = if (selected) color else Color.White,
                border = BorderStroke(
                    width = if (selected) 2.dp else 1.5.dp,
                    color = if (selected) color else MathProColors.Border
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(text = skill.emoji, fontSize = 15.sp)
                    Text(
                        text = skill.displayName,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (selected) Color.White else MathProColors.TextPrimary
                    )
                }
            }
        }
    }
}

@Composable
fun SettingsDialog(
    selectedGrade: GradeLevel,
    isSoundMuted: Boolean,
    isRelaxedMode: Boolean,
    quizLength: Int,
    onSelectGrade: (GradeLevel) -> Unit,
    onToggleMute: () -> Unit,
    onSetRelaxed: (Boolean) -> Unit,
    onSetQuizLength: (Int) -> Unit,
    onResetProgress: () -> Unit,
    onDismiss: () -> Unit
) {
    var confirmReset by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        containerColor = Color.White,
        title = {
            Text(
                text = "⚙️ mathPro Settings",
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MathProColors.TextPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(
                    text = "Grade Level",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MathProColors.TextSecondary
                )
                GradeSelectorRow(selectedGrade = selectedGrade, onSelectGrade = onSelectGrade)

                HorizontalDivider(color = MathProColors.Border)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Sound Effects", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("Cheerful chimes & taps", fontSize = 12.sp, color = MathProColors.TextSecondary)
                    }
                    Switch(checked = !isSoundMuted, onCheckedChange = { onToggleMute() })
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Relaxed Game Mode", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("No countdown timer in games", fontSize = 12.sp, color = MathProColors.TextSecondary)
                    }
                    Switch(checked = isRelaxedMode, onCheckedChange = { onSetRelaxed(it) })
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Default Quiz Length", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(5, 10, 15).forEach { len ->
                            val active = quizLength == len
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onSetQuizLength(len) },
                                shape = RoundedCornerShape(12.dp),
                                color = if (active) MathProColors.Primary else MathProColors.SurfaceMuted
                            ) {
                                Text(
                                    text = "$len Qs",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (active) Color.White else MathProColors.TextPrimary,
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = MathProColors.Border)

                if (!confirmReset) {
                    OutlinedButton(
                        onClick = { confirmReset = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.5.dp, MathProColors.Coral)
                    ) {
                        Text("Reset Progress & Stars", color = MathProColors.Coral, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Clear all local progress and stars?",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MathProColors.Coral
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { confirmReset = false },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Cancel")
                            }
                            Button(
                                onClick = {
                                    onResetProgress()
                                    confirmReset = false
                                    onDismiss()
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MathProColors.Coral)
                            ) {
                                Text("Reset", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Done", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
            }
        }
    )
}
