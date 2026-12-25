package com.mathpro.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mathpro.app.model.VisualAidData
import com.mathpro.app.model.VisualAidType
import com.mathpro.app.ui.theme.MathProColors
import kotlin.math.abs

@Composable
fun VisualAidView(
    aid: VisualAidData,
    modifier: Modifier = Modifier
) {
    if (aid.type == VisualAidType.NONE) return

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MathProColors.Background,
        border = BorderStroke(1.dp, MathProColors.Border)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            when (aid.type) {
                VisualAidType.ADDITION_GROUPS -> AdditionGroupsVisual(aid.primaryCount, aid.secondaryCount)
                VisualAidType.SUBTRACTION_TAKE_AWAY -> SubtractionTakeAwayVisual(aid.primaryCount, aid.secondaryCount)
                VisualAidType.NUMBER_LINE -> NumberLineVisual(aid.primaryCount, aid.secondaryCount, aid.resultCount)
                VisualAidType.MULTIPLICATION_ARRAY -> MultiplicationArrayVisual(aid.primaryCount, aid.secondaryCount)
                VisualAidType.DIVISION_BUCKETS -> DivisionBucketsVisual(
                    buckets = aid.secondaryCount,
                    perBucket = aid.resultCount,
                    remainder = aid.remainderCount
                )
                VisualAidType.PLACE_VALUE_ADD -> PlaceValueColumnVisual(aid.primaryCount, aid.secondaryCount, aid.resultCount, "+")
                VisualAidType.PLACE_VALUE_SUB -> PlaceValueColumnVisual(aid.primaryCount, aid.secondaryCount, aid.resultCount, "−")
                VisualAidType.NONE -> Unit
            }

            if (aid.caption.isNotBlank()) {
                Text(
                    text = aid.caption,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MathProColors.TextSecondary,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdditionGroupsVisual(groupA: Int, groupB: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        DotTray(count = groupA, dotColor = MathProColors.Success, label = "$groupA", modifier = Modifier.weight(1f))
        if (groupB > 0) {
            Text(
                text = "+",
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MathProColors.Primary,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
            DotTray(count = groupB, dotColor = MathProColors.Sky, label = "$groupB", modifier = Modifier.weight(1f))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DotTray(
    count: Int,
    dotColor: Color,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        border = BorderStroke(1.dp, dotColor.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                repeat(count.coerceAtMost(20)) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(dotColor)
                    )
                }
            }
            Text(
                text = label,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = dotColor
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SubtractionTakeAwayVisual(total: Int, takeAway: Int) {
    val safeTotal = total.coerceAtMost(20)
    val safeTake = takeAway.coerceIn(0, safeTotal)
    val remaining = safeTotal - safeTake

    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        repeat(safeTotal) { idx ->
            val isCrossed = idx >= remaining
            Box(
                modifier = Modifier.size(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(24.dp)) {
                    drawCircle(
                        color = if (isCrossed) MathProColors.Coral.copy(alpha = 0.25f) else MathProColors.Primary
                    )
                    if (isCrossed) {
                        drawLine(
                            color = MathProColors.Coral,
                            start = Offset(4f, 4f),
                            end = Offset(size.width - 4f, size.height - 4f),
                            strokeWidth = 3.5f,
                            cap = StrokeCap.Round
                        )
                        drawLine(
                            color = MathProColors.Coral,
                            start = Offset(size.width - 4f, 4f),
                            end = Offset(4f, size.height - 4f),
                            strokeWidth = 3.5f,
                            cap = StrokeCap.Round
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NumberLineVisual(start: Int, delta: Int, end: Int) {
    val minVal = minOf(start, end, 0)
    val maxVal = maxOf(start, end)
    val span = (maxVal - minVal).coerceAtLeast(1)
    val isForward = delta >= 0
    val arcColor = if (isForward) MathProColors.Success else MathProColors.Coral

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Start: $start",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MathProColors.Primary
            )
            Text(
                text = if (isForward) "Hop +$delta" else "Hop −${abs(delta)}",
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                color = arcColor
            )
            Text(
                text = "Land: $end",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = arcColor
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp)
                .padding(horizontal = 12.dp)
        ) {
            val lineY = size.height * 0.72f
            val leftX = 8f
            val rightX = size.width - 8f
            val usableW = rightX - leftX

            fun xFor(v: Int): Float = leftX + ((v - minVal).toFloat() / span.toFloat()) * usableW

            // Base number line
            drawLine(
                color = MathProColors.TextSecondary.copy(alpha = 0.5f),
                start = Offset(leftX, lineY),
                end = Offset(rightX, lineY),
                strokeWidth = 5f,
                cap = StrokeCap.Round
            )

            // Zero tick if 0 is in range
            if (0 in minVal..maxVal) {
                val zeroX = xFor(0)
                drawLine(
                    color = MathProColors.TextPrimary,
                    start = Offset(zeroX, lineY - 12f),
                    end = Offset(zeroX, lineY + 12f),
                    strokeWidth = 4f
                )
            }

            val sx = xFor(start)
            val ex = xFor(end)
            val midX = (sx + ex) / 2f
            val peakY = 10f

            val arcPath = Path().apply {
                moveTo(sx, lineY - 8f)
                quadraticTo(midX, peakY, ex, lineY - 8f)
            }
            drawPath(
                path = arcPath,
                color = arcColor,
                style = Stroke(width = 6f, cap = StrokeCap.Round)
            )

            // Start dot
            drawCircle(color = MathProColors.Primary, radius = 9f, center = Offset(sx, lineY))
            // End dot
            drawCircle(color = arcColor, radius = 10f, center = Offset(ex, lineY))
        }
    }
}

@Composable
private fun MultiplicationArrayVisual(rows: Int, cols: Int) {
    val safeRows = rows.coerceIn(1, 9)
    val safeCols = cols.coerceIn(1, 9)
    val tileSize = if (safeCols >= 8 || safeRows >= 8) 16.dp else 20.dp

    Column(
        verticalArrangement = Arrangement.spacedBy(5.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        repeat(safeRows) { r ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(safeCols) {
                    Box(
                        modifier = Modifier
                            .size(tileSize)
                            .clip(RoundedCornerShape(5.dp))
                            .background(
                                if (r % 2 == 0) MathProColors.Purple else MathProColors.Primary
                            )
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "${(r + 1) * safeCols}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MathProColors.TextSecondary,
                    modifier = Modifier.width(28.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DivisionBucketsVisual(buckets: Int, perBucket: Int, remainder: Int) {
    val safeBuckets = buckets.coerceIn(1, 6)
    val safePerBucket = perBucket.coerceIn(0, 12)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            repeat(safeBuckets) { bIdx ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White,
                    border = BorderStroke(1.5.dp, MathProColors.Sky.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier.padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Group ${bIdx + 1}",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MathProColors.Sky
                        )
                        FlowRow(
                            maxItemsInEachRow = 3,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            repeat(safePerBucket) {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(MathProColors.Sky)
                                )
                            }
                        }
                        Text(
                            text = "$safePerBucket",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MathProColors.TextPrimary
                        )
                    }
                }
            }
        }

        if (remainder > 0) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MathProColors.SecondaryLight,
                border = BorderStroke(1.dp, MathProColors.Secondary)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Leftover (R):",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MathProColors.TextPrimary
                    )
                    repeat(remainder.coerceAtMost(10)) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(MathProColors.Orange)
                        )
                    }
                    Text(
                        text = "$remainder",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MathProColors.Orange
                    )
                }
            }
        }
    }
}

@Composable
private fun PlaceValueColumnVisual(a: Int, b: Int, result: Int, symbol: String) {
    val maxDigits = maxOf(a.toString().length, b.toString().length, abs(result).toString().length)
    val padA = a.toString().padStart(maxDigits, ' ')
    val padB = b.toString().padStart(maxDigits, ' ')
    val padR = result.toString().padStart(maxDigits, ' ')
    val headers = when (maxDigits) {
        4 -> listOf("Th", "H", "T", "O")
        3 -> listOf("H", "T", "O")
        2 -> listOf("T", "O")
        else -> listOf("O")
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        border = BorderStroke(1.dp, MathProColors.Border)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.End
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Spacer(modifier = Modifier.width(18.dp))
                headers.forEach { h ->
                    Text(
                        text = h,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MathProColors.Primary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.width(24.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            DigitRow(prefix = " ", digits = padA, color = MathProColors.TextPrimary)
            DigitRow(prefix = symbol, digits = padB, color = MathProColors.TextPrimary)
            HorizontalDivider(
                modifier = Modifier
                    .width((maxDigits * 34 + 26).dp)
                    .padding(vertical = 4.dp),
                thickness = 2.dp,
                color = MathProColors.TextPrimary
            )
            DigitRow(prefix = " ", digits = padR, color = MathProColors.Success)
        }
    }
}

@Composable
private fun DigitRow(prefix: String, digits: String, color: Color) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = prefix,
            fontSize = 20.sp,
            fontWeight = FontWeight.ExtraBold,
            color = MathProColors.Primary,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.width(18.dp),
            textAlign = TextAlign.Center
        )
        digits.forEach { ch ->
            Text(
                text = ch.toString(),
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = color,
                fontFamily = FontFamily.Monospace,
                textAlign = TextAlign.Center,
                modifier = Modifier.width(24.dp)
            )
        }
    }
}
