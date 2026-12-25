package com.mathpro.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mathpro.app.model.WrongAnswerFeedback
import com.mathpro.app.ui.theme.MathProColors

/**
 * Critical Feature: Step-by-Step Mistake Diagnosis & Walkthrough Card.
 * Explains WHY the student's answer was off, walks through HOW to solve it step by step
 * with visual aids, and lets them either "Try Again" or "Got It — Next Question".
 */
@Composable
fun WrongAnswerFeedbackCard(
    feedback: WrongAnswerFeedback,
    onTryAgain: () -> Unit,
    onGotItNext: () -> Unit,
    nextLabel: String = "Got It — Next →",
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = Color.White,
        border = BorderStroke(2.dp, MathProColors.Coral.copy(alpha = 0.55f)),
        shadowElevation = 4.dp
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Diagnosis Banner
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MathProColors.CoralLight
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "💡 ${feedback.diagnosisTitle}",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MathProColors.Coral
                    )
                    Text(
                        text = feedback.diagnosisDetail,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = MathProColors.TextPrimary
                    )
                }
            }

            // Your Answer vs Right Answer pill row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    color = MathProColors.SurfaceMuted
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("You typed", fontSize = 11.sp, color = MathProColors.TextSecondary, fontWeight = FontWeight.SemiBold)
                        Text(feedback.userAnswerText, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = MathProColors.Coral)
                    }
                }
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    color = MathProColors.SuccessLight
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Right answer", fontSize = 11.sp, color = MathProColors.Success, fontWeight = FontWeight.SemiBold)
                        Text(feedback.correctAnswerText, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = MathProColors.Success)
                    }
                }
            }

            // Visual Aid
            VisualAidView(aid = feedback.visualAid)

            // Step-by-step walkthrough
            Text(
                text = "How to solve it step by step:",
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MathProColors.TextPrimary
            )

            feedback.steps.forEachIndexed { index, step ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MathProColors.Background,
                    border = BorderStroke(1.dp, MathProColors.Border)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(MathProColors.Primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${index + 1}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = step.title,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = MathProColors.TextPrimary
                            )
                            Text(
                                text = step.detail,
                                fontSize = 13.sp,
                                color = MathProColors.TextSecondary
                            )
                            if (!step.equation.isNullOrBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MathProColors.PrimaryLight
                                ) {
                                    Text(
                                        text = step.equation,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MathProColors.Primary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            // Action Buttons: Try Again OR Got It — Next
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onTryAgain,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(2.dp, MathProColors.Primary)
                ) {
                    Text(
                        text = "Try Again",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MathProColors.Primary
                    )
                }

                Button(
                    onClick = onGotItNext,
                    modifier = Modifier
                        .weight(1.25f)
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MathProColors.Success)
                ) {
                    Text(
                        text = nextLabel,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                }
            }
        }
    }
}
