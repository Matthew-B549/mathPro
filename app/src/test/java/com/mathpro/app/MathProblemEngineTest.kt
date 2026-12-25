package com.mathpro.app

import com.mathpro.app.engine.AttemptRecord
import com.mathpro.app.engine.LearnLessonBuilder
import com.mathpro.app.engine.MasteryCalculator
import com.mathpro.app.engine.MathProblemEngine
import com.mathpro.app.model.GradeLevel
import com.mathpro.app.model.MasteryLevel
import com.mathpro.app.model.MathSkill
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class MathProblemEngineTest {

    @Test
    fun allGradesAndSkillsGenerateValidProblemsWithExplanations() {
        val rng = Random(42)
        for (grade in GradeLevel.entries) {
            for (skill in MathSkill.entries) {
                repeat(15) {
                    val problem = MathProblemEngine.generateProblem(skill, grade, random = rng)
                    assertTrue("Steps should never be empty for $grade $skill", problem.steps.isNotEmpty())
                    assertTrue("Hint should not be blank", problem.hintText.isNotBlank())
                    assertTrue("Problem should accept its own answer", problem.isCorrect(problem.answer, problem.remainder))
                    assertFalse("Problem should reject wrong answer", problem.isCorrect(problem.answer + 999, problem.remainder))

                    when (problem.skill) {
                        MathSkill.ADDITION -> assertEquals(problem.left + problem.right, problem.answer)
                        MathSkill.SUBTRACTION -> assertEquals(problem.left - problem.right, problem.answer)
                        MathSkill.MULTIPLICATION -> assertEquals(problem.left * problem.right, problem.answer)
                        MathSkill.DIVISION -> {
                            assertEquals(problem.left / problem.right, problem.answer)
                            assertEquals(problem.left % problem.right, problem.remainder)
                        }
                        MathSkill.MIXED -> Unit
                    }
                }
            }
        }
    }

    @Test
    fun mistakeDiagnosisDetectsCommonElementaryErrors() {
        // 1. Added instead of subtracted
        val sub = MathProblemEngine.buildSubtractionProblem(15, 6, GradeLevel.GRADE_1)
        val fbAdded = MathProblemEngine.analyzeWrongAnswer(sub, 21)
        assertTrue(fbAdded.diagnosisTitle.contains("added instead of subtracting", ignoreCase = true))

        // 2. Forgot to carry in addition
        val add = MathProblemEngine.buildAdditionProblem(27, 16, GradeLevel.GRADE_2) // 43
        val fbCarry = MathProblemEngine.analyzeWrongAnswer(add, 33)
        assertTrue(fbCarry.diagnosisTitle.contains("carry", ignoreCase = true))

        // 3. Off by one
        val fbOffByOne = MathProblemEngine.analyzeWrongAnswer(add, 42)
        assertTrue(fbOffByOne.diagnosisTitle.contains("1 away", ignoreCase = true))

        // 4. Missing minus sign in Grade 5 negative subtraction
        val negSub = MathProblemEngine.buildSubtractionProblem(8, 15, GradeLevel.GRADE_5, allowsNegativeInput = true) // -7
        val fbSign = MathProblemEngine.analyzeWrongAnswer(negSub, 7)
        assertTrue(fbSign.diagnosisTitle.contains("minus sign", ignoreCase = true))

        // 5. Division remainder too big
        val div = MathProblemEngine.buildDivisionProblem(19, 4, GradeLevel.GRADE_4, usesRemainder = true) // 4 R 3
        val fbRemBig = MathProblemEngine.analyzeWrongAnswer(div, 3, 7)
        assertTrue(fbRemBig.diagnosisTitle.contains("remainder is too big", ignoreCase = true))

        // 6. Division right quotient, wrong remainder
        val fbRemWrong = MathProblemEngine.analyzeWrongAnswer(div, 4, 1)
        assertTrue(fbRemWrong.diagnosisTitle.contains("remainder", ignoreCase = true))
    }

    @Test
    fun numberBuilderGeneratesValidMissingPiecePuzzles() {
        val rng = Random(7)
        for (grade in GradeLevel.entries) {
            for (skill in MathSkill.entries) {
                val puzzle = MathProblemEngine.generateNumberBuilderPuzzle(skill, grade, random = rng)
                assertTrue(puzzle.displayEquation.contains("[ ? ]"))
                assertTrue(puzzle.hint.isNotBlank())
            }
        }
    }

    @Test
    fun learnLessonsExistForEverySkillAndGrade() {
        for (grade in GradeLevel.entries) {
            for (skill in MathSkill.entries) {
                val lesson = LearnLessonBuilder.buildLesson(skill, grade)
                assertTrue(lesson.steps.size >= 3)
                assertTrue(lesson.practiceProblem.steps.isNotEmpty())
            }
        }
    }

    @Test
    fun masteryCalculatorScoresAndIdentifiesWeakSpots() {
        val now = 1_000_000L
        val attempts = buildList {
            // 10/10 Addition -> Mastered
            repeat(10) { add(AttemptRecord(MathSkill.ADDITION, GradeLevel.GRADE_2, true, now + it)) }
            // 2/6 Subtraction -> Learning (33%)
            repeat(2) { add(AttemptRecord(MathSkill.SUBTRACTION, GradeLevel.GRADE_2, true, now + it)) }
            repeat(4) { add(AttemptRecord(MathSkill.SUBTRACTION, GradeLevel.GRADE_2, false, now + 10 + it)) }
            // 4/5 Multiplication -> Practicing (80%)
            repeat(4) { add(AttemptRecord(MathSkill.MULTIPLICATION, GradeLevel.GRADE_2, true, now + it)) }
            add(AttemptRecord(MathSkill.MULTIPLICATION, GradeLevel.GRADE_2, false, now + 20))
        }

        val addM = MasteryCalculator.calculateSkillMastery(MathSkill.ADDITION, GradeLevel.GRADE_2, attempts)
        val subM = MasteryCalculator.calculateSkillMastery(MathSkill.SUBTRACTION, GradeLevel.GRADE_2, attempts)
        val mulM = MasteryCalculator.calculateSkillMastery(MathSkill.MULTIPLICATION, GradeLevel.GRADE_2, attempts)
        val divM = MasteryCalculator.calculateSkillMastery(MathSkill.DIVISION, GradeLevel.GRADE_2, attempts)

        assertEquals(MasteryLevel.MASTERED, addM.level)
        assertEquals(MasteryLevel.LEARNING, subM.level)
        assertEquals(MasteryLevel.PRACTICING, mulM.level)
        assertEquals(MasteryLevel.NOT_STARTED, divM.level)

        val weakSpots = MasteryCalculator.calculateWeakSpots(GradeLevel.GRADE_2, listOf(addM, subM, mulM, divM))
        assertEquals(2, weakSpots.size)
        assertEquals(MathSkill.SUBTRACTION, weakSpots[0].skill)
    }
}
