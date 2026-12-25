package com.mathpro.app.engine

import com.mathpro.app.model.GradeLevel
import com.mathpro.app.model.MasteryLevel
import com.mathpro.app.model.MathSkill
import com.mathpro.app.model.SkillMastery
import com.mathpro.app.model.WeakSpotRecommendation
import kotlin.math.roundToInt

data class AttemptRecord(
    val skill: MathSkill,
    val grade: GradeLevel,
    val isCorrect: Boolean,
    val timestampMs: Long
)

object MasteryCalculator {

    fun calculateSkillMastery(
        skill: MathSkill,
        grade: GradeLevel,
        attempts: List<AttemptRecord>
    ): SkillMastery {
        val filtered = attempts
            .filter { it.skill == skill && it.grade == grade }
            .sortedByDescending { it.timestampMs }

        if (filtered.isEmpty()) {
            return SkillMastery(
                skill = skill,
                grade = grade,
                totalAttempts = 0,
                correctAttempts = 0,
                recentAccuracy = 0f,
                masteryScore = 0f,
                level = MasteryLevel.NOT_STARTED
            )
        }

        val total = filtered.size
        val totalCorrect = filtered.count { it.isCorrect }
        val recentWindow = filtered.take(15)
        val recentAccuracy = recentWindow.count { it.isCorrect }.toFloat() / recentWindow.size.toFloat()

        // Consistency factor: reaches 1.0 after 10+ attempts in that skill/grade
        val consistency = (total.coerceAtMost(10) / 10f)
        val masteryScore = (recentAccuracy * 0.75f + consistency * 0.25f).coerceIn(0f, 1f)

        val level = when {
            total >= 8 && recentAccuracy >= 0.85f -> MasteryLevel.MASTERED
            total >= 4 && recentAccuracy >= 0.65f -> MasteryLevel.PRACTICING
            else -> MasteryLevel.LEARNING
        }

        return SkillMastery(
            skill = skill,
            grade = grade,
            totalAttempts = total,
            correctAttempts = totalCorrect,
            recentAccuracy = recentAccuracy,
            masteryScore = masteryScore,
            level = level
        )
    }

    fun calculateWeakSpots(
        grade: GradeLevel,
        masteries: List<SkillMastery>
    ): List<WeakSpotRecommendation> {
        val bySkill = masteries.filter { it.skill != MathSkill.MIXED && it.grade == grade }

        // Prioritize skills with attempts & lowest accuracy, then unpracticed skills
        val struggled = bySkill
            .filter { it.totalAttempts > 0 && it.level != MasteryLevel.MASTERED }
            .sortedBy { it.recentAccuracy }

        val unstarted = bySkill.filter { it.totalAttempts == 0 }

        val recommendations = mutableListOf<WeakSpotRecommendation>()

        for (m in struggled.take(2)) {
            val pct = (m.recentAccuracy * 100).roundToInt()
            val reason = when {
                pct < 60 -> "Recent accuracy is $pct% — a quick Learn walkthrough will make it click!"
                pct < 85 -> "Accuracy is $pct% — a short Quiz will boost this to Mastered!"
                else -> "Almost Mastered! Just a few more consistent problems to lock it in."
            }
            recommendations.add(
                WeakSpotRecommendation(
                    skill = m.skill,
                    grade = grade,
                    reason = reason,
                    accuracyPercent = pct,
                    attempts = m.totalAttempts
                )
            )
        }

        if (recommendations.size < 2) {
            for (m in unstarted.take(2 - recommendations.size)) {
                recommendations.add(
                    WeakSpotRecommendation(
                        skill = m.skill,
                        grade = grade,
                        reason = "Not practiced yet in ${grade.displayName} — start with a fun visual lesson!",
                        accuracyPercent = 0,
                        attempts = 0
                    )
                )
            }
        }

        return recommendations.take(2)
    }
}
