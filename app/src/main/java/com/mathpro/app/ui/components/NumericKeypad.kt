package com.mathpro.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mathpro.app.ui.theme.MathProColors
import kotlin.math.roundToInt

/**
 * Free-response Answer Display Box + Kid-Friendly Built-In Numeric Keypad.
 * Never uses multiple choice! Dynamically supports negative sign (−) and remainder (R)
 * only when relevant for the problem/grade.
 */
@Composable
fun AnswerDisplayRow(
    answerText: String,
    remainderText: String,
    usesRemainder: Boolean,
    editingRemainder: Boolean,
    onSelectField: (isRemainder: Boolean) -> Unit,
    shakeTrigger: Int,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val shakeOffset = remember { Animatable(0f) }

    LaunchedEffect(shakeTrigger) {
        if (shakeTrigger > 0) {
            val offsets = listOf(-18f, 18f, -14f, 14f, -8f, 8f, 0f)
            for (target in offsets) {
                shakeOffset.animateTo(target, animationSpec = tween(42))
            }
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .offset { IntOffset(shakeOffset.value.roundToInt(), 0) },
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        AnswerBox(
            label = if (usesRemainder) "Quotient" else "Your Answer",
            value = answerText.ifEmpty { "?" },
            isPlaceholder = answerText.isEmpty(),
            isFocused = !editingRemainder,
            accentColor = accentColor,
            onClick = { onSelectField(false) },
            modifier = Modifier.weight(1f)
        )

        if (usesRemainder) {
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "R",
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                color = accentColor
            )
            Spacer(modifier = Modifier.width(12.dp))
            AnswerBox(
                label = "Remainder",
                value = remainderText.ifEmpty { "0" },
                isPlaceholder = remainderText.isEmpty(),
                isFocused = editingRemainder,
                accentColor = accentColor,
                onClick = { onSelectField(true) },
                modifier = Modifier.weight(0.75f)
            )
        }
    }
}

@Composable
private fun AnswerBox(
    label: String,
    value: String,
    isPlaceholder: Boolean,
    isFocused: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        color = if (isFocused) Color.White else MathProColors.SurfaceMuted,
        border = BorderStroke(
            width = if (isFocused) 2.5.dp else 1.5.dp,
            color = if (isFocused) accentColor else MathProColors.Border
        ),
        shadowElevation = if (isFocused) 3.dp else 0.dp
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (isFocused) accentColor else MathProColors.TextSecondary
            )
            Text(
                text = value,
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (isPlaceholder) MathProColors.TextSecondary.copy(alpha = 0.4f) else MathProColors.TextPrimary,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun KidNumericKeypad(
    onDigit: (String) -> Unit,
    onBackspace: () -> Unit,
    onClear: () -> Unit,
    onSubmit: () -> Unit,
    submitEnabled: Boolean,
    submitLabel: String = "Check Answer ✓",
    accentColor: Color = MathProColors.Primary,
    allowNegative: Boolean = false,
    onToggleNegative: () -> Unit = {},
    allowRemainder: Boolean = false,
    editingRemainder: Boolean = false,
    onToggleRemainder: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (allowNegative || allowRemainder) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (allowNegative) {
                    KeypadSpecialButton(
                        label = "± Negative (−)",
                        isHighlighted = false,
                        accentColor = accentColor,
                        onClick = onToggleNegative,
                        modifier = Modifier.weight(1f)
                    )
                }
                if (allowRemainder) {
                    KeypadSpecialButton(
                        label = if (editingRemainder) "Editing Remainder (R)" else "Tap for Remainder (R)",
                        isHighlighted = editingRemainder,
                        accentColor = accentColor,
                        onClick = onToggleRemainder,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        val rows = listOf(
            listOf("1", "2", "3"),
            listOf("4", "5", "6"),
            listOf("7", "8", "9"),
            listOf("C", "0", "⌫")
        )

        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                row.forEach { key ->
                    val isAction = key == "C" || key == "⌫"
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                when (key) {
                                    "C" -> onClear()
                                    "⌫" -> onBackspace()
                                    else -> onDigit(key)
                                }
                            },
                        shape = RoundedCornerShape(16.dp),
                        color = if (isAction) MathProColors.SurfaceMuted else Color.White,
                        border = BorderStroke(1.5.dp, MathProColors.Border),
                        shadowElevation = if (isAction) 0.dp else 2.dp
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = key,
                                fontSize = if (isAction) 20.sp else 24.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (key == "C") MathProColors.Coral else MathProColors.TextPrimary
                            )
                        }
                    }
                }
            }
        }

        Button(
            onClick = onSubmit,
            enabled = submitEnabled,
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = accentColor,
                contentColor = Color.White,
                disabledContainerColor = accentColor.copy(alpha = 0.35f),
                disabledContentColor = Color.White.copy(alpha = 0.8f)
            ),
            contentPadding = PaddingValues(vertical = 12.dp)
        ) {
            Text(
                text = submitLabel,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

@Composable
private fun KeypadSpecialButton(
    label: String,
    isHighlighted: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        color = if (isHighlighted) accentColor else MathProColors.PrimaryLight,
        border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.45f))
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
            Text(
                text = label,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = if (isHighlighted) Color.White else accentColor
            )
        }
    }
}
