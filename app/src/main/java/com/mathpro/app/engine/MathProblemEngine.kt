package com.mathpro.app.engine

import com.mathpro.app.model.ExplanationStep
import com.mathpro.app.model.GradeLevel
import com.mathpro.app.model.MathProblem
import com.mathpro.app.model.MathSkill
import com.mathpro.app.model.NumberBuilderPuzzle
import com.mathpro.app.model.VisualAidData
import com.mathpro.app.model.VisualAidType
import com.mathpro.app.model.WrongAnswerFeedback
import java.util.UUID
import kotlin.math.abs
import kotlin.random.Random

object MathProblemEngine {

    fun generateProblem(
        skill: MathSkill,
        grade: GradeLevel,
        mixedPool: Set<MathSkill> = MathSkill.coreSkills.toSet(),
        random: Random = Random.Default
    ): MathProblem {
        val actualSkill = if (skill == MathSkill.MIXED) {
            val pool = mixedPool.filter { it != MathSkill.MIXED }.ifEmpty { MathSkill.coreSkills }
            pool[random.nextInt(pool.size)]
        } else {
            skill
        }

        return when (actualSkill) {
            MathSkill.ADDITION -> generateAddition(grade, random)
            MathSkill.SUBTRACTION -> generateSubtraction(grade, random)
            MathSkill.MULTIPLICATION -> generateMultiplication(grade, random)
            MathSkill.DIVISION -> generateDivision(grade, random)
            MathSkill.MIXED -> generateAddition(grade, random)
        }
    }

    fun generateSession(
        skill: MathSkill,
        grade: GradeLevel,
        count: Int,
        mixedPool: Set<MathSkill> = MathSkill.coreSkills.toSet(),
        random: Random = Random.Default
    ): List<MathProblem> {
        val problems = mutableListOf<MathProblem>()
        val seenPrompts = mutableSetOf<String>()
        var guard = 0
        while (problems.size < count && guard < count * 8) {
            guard++
            val p = generateProblem(skill, grade, mixedPool, random)
            if (seenPrompts.add(p.promptText) || guard > count * 4) {
                problems.add(p)
            }
        }
        return problems
    }

    private fun generateAddition(grade: GradeLevel, random: Random): MathProblem {
        val (a, b) = when (grade) {
            GradeLevel.K -> {
                val left = random.nextInt(1, 6)
                val right = random.nextInt(1, 11 - left)
                left to right
            }
            GradeLevel.GRADE_1 -> {
                val left = random.nextInt(2, 13)
                val right = random.nextInt(1, (20 - left).coerceAtLeast(2) + 1)
                left to right
            }
            GradeLevel.GRADE_2 -> {
                val left = random.nextInt(12, 65)
                val right = random.nextInt(8, 36)
                left to right
            }
            GradeLevel.GRADE_3 -> {
                val left = random.nextInt(115, 580)
                val right = random.nextInt(65, 390)
                left to right
            }
            GradeLevel.GRADE_4 -> {
                val left = random.nextInt(420, 3800)
                val right = random.nextInt(250, 2900)
                left to right
            }
            GradeLevel.GRADE_5 -> {
                val left = random.nextInt(1250, 6500)
                val right = random.nextInt(850, 4500)
                left to right
            }
        }
        return buildAdditionProblem(a, b, grade)
    }

    fun buildAdditionProblem(a: Int, b: Int, grade: GradeLevel): MathProblem {
        val sum = a + b
        val steps = buildAdditionSteps(a, b, sum)
        val visualAid = when {
            sum <= 16 && a <= 10 && b <= 10 -> VisualAidData(
                type = VisualAidType.ADDITION_GROUPS,
                primaryCount = a,
                secondaryCount = b,
                resultCount = sum,
                caption = "$a + $b = $sum altogether"
            )
            sum <= 40 -> VisualAidData(
                type = VisualAidType.NUMBER_LINE,
                primaryCount = a,
                secondaryCount = b,
                resultCount = sum,
                caption = "Start at $a and hop forward $b to land on $sum"
            )
            else -> VisualAidData(
                type = VisualAidType.PLACE_VALUE_ADD,
                primaryCount = a,
                secondaryCount = b,
                resultCount = sum,
                caption = "Add by place value: Ones, then Tens${if (sum >= 100) ", then Hundreds" else ""}"
            )
        }
        val hint = if (sum <= 20) {
            "Start at the bigger number (${maxOf(a, b)}) and count up ${minOf(a, b)} more."
        } else {
            "Add the ones digits first (${a % 10} + ${b % 10}), and remember to carry if it's 10 or more!"
        }
        return MathProblem(
            id = UUID.randomUUID().toString(),
            skill = MathSkill.ADDITION,
            grade = grade,
            left = a,
            right = b,
            answer = sum,
            promptText = "$a + $b = ?",
            hintText = hint,
            steps = steps,
            visualAid = visualAid
        )
    }

    private fun buildAdditionSteps(a: Int, b: Int, sum: Int): List<ExplanationStep> {
        if (sum <= 10) {
            return listOf(
                ExplanationStep(
                    title = "Start with the first group",
                    detail = "Picture $a colorful dots in your first group.",
                    equation = "$a"
                ),
                ExplanationStep(
                    title = "Add the second group",
                    detail = "Bring in $b more dots and count on from $a.",
                    equation = (1..b).joinToString(" → ") { (a + it).toString() }
                ),
                ExplanationStep(
                    title = "Count the total",
                    detail = "Altogether, you have $sum!",
                    equation = "$a + $b = $sum"
                )
            )
        }
        if (a < 20 && b < 20 && sum <= 30) {
            val big = maxOf(a, b)
            val small = minOf(a, b)
            val toTen = (10 - (big % 10)).let { if (it == 10) 0 else it }
            return if (toTen in 1 until small) {
                val leftOver = small - toTen
                val friendlyTen = big + toTen
                listOf(
                    ExplanationStep(
                        title = "Make a friendly ten",
                        detail = "Break $small into $toTen + $leftOver so we can reach $friendlyTen easily.",
                        equation = "$small = $toTen + $leftOver"
                    ),
                    ExplanationStep(
                        title = "Jump to $friendlyTen",
                        detail = "Add $toTen to $big to land on $friendlyTen.",
                        equation = "$big + $toTen = $friendlyTen"
                    ),
                    ExplanationStep(
                        title = "Add the remaining $leftOver",
                        detail = "Now add the last $leftOver to get the final answer.",
                        equation = "$friendlyTen + $leftOver = $sum"
                    )
                )
            } else {
                listOf(
                    ExplanationStep(
                        title = "Start at the bigger number",
                        detail = "Start at $big so you have less to count.",
                        equation = "$big + $small"
                    ),
                    ExplanationStep(
                        title = "Add the ones",
                        detail = "Add ${big % 10} + ${small % 10} = ${(big % 10) + (small % 10)}.",
                        equation = "$a + $b = $sum"
                    )
                )
            }
        }

        // Place-value column addition for multi-digit numbers
        val steps = mutableListOf<ExplanationStep>()
        val onesA = a % 10
        val onesB = b % 10
        val onesSum = onesA + onesB
        val carryTens = onesSum / 10
        val onesDigit = onesSum % 10

        steps.add(
            ExplanationStep(
                title = "Step 1: Add the Ones",
                detail = if (carryTens > 0) {
                    "$onesA + $onesB = $onesSum. Write down $onesDigit and carry $carryTens ten to the tens place."
                } else {
                    "$onesA + $onesB = $onesSum. Write down $onesDigit in the ones place."
                },
                equation = "$onesA + $onesB = $onesSum"
            )
        )

        val tensA = (a / 10) % 10
        val tensB = (b / 10) % 10
        val tensSum = tensA + tensB + carryTens
        val carryHundreds = tensSum / 10
        val tensDigit = tensSum % 10

        val carryText = if (carryTens > 0) " + $carryTens (carried)" else ""
        steps.add(
            ExplanationStep(
                title = "Step 2: Add the Tens",
                detail = if (carryHundreds > 0 && (a >= 100 || b >= 100)) {
                    "$tensA + $tensB$carryText = $tensSum tens. Write $tensDigit and carry $carryHundreds to the hundreds."
                } else {
                    "$tensA + $tensB$carryText = $tensSum tens (${tensSum * 10})."
                },
                equation = "$tensA + $tensB$carryText = $tensSum"
            )
        )

        if (a >= 100 || b >= 100) {
            val restA = a / 100
            val restB = b / 100
            val restSum = restA + restB + carryHundreds
            val carryHText = if (carryHundreds > 0) " + $carryHundreds (carried)" else ""
            steps.add(
                ExplanationStep(
                    title = "Step 3: Add the Hundreds${if (a >= 1000 || b >= 1000) " & Thousands" else ""}",
                    detail = "Combine the remaining left digits: $restA + $restB$carryHText = $restSum.",
                    equation = "$restA + $restB$carryHText = $restSum"
                )
            )
        }

        steps.add(
            ExplanationStep(
                title = "Put the digits together",
                detail = "Combining every place value gives $sum!",
                equation = "$a + $b = $sum"
            )
        )
        return steps
    }

    private fun generateSubtraction(grade: GradeLevel, random: Random): MathProblem {
        val (a, b, allowNeg) = when (grade) {
            GradeLevel.K -> {
                val left = random.nextInt(3, 11)
                val right = random.nextInt(1, left)
                Triple(left, right, false)
            }
            GradeLevel.GRADE_1 -> {
                val left = random.nextInt(6, 21)
                val right = random.nextInt(2, left)
                Triple(left, right, false)
            }
            GradeLevel.GRADE_2 -> {
                val left = random.nextInt(25, 99)
                val right = random.nextInt(8, left - 4)
                Triple(left, right, false)
            }
            GradeLevel.GRADE_3 -> {
                val left = random.nextInt(220, 950)
                val right = random.nextInt(65, left - 40)
                Triple(left, right, false)
            }
            GradeLevel.GRADE_4 -> {
                val left = random.nextInt(1200, 6800)
                val right = random.nextInt(350, left - 150)
                Triple(left, right, false)
            }
            GradeLevel.GRADE_5 -> {
                // Mix of multi-digit subtraction and negative-result integer subtraction!
                if (random.nextFloat() < 0.45f) {
                    val left = random.nextInt(4, 28)
                    val right = left + random.nextInt(3, 22)
                    Triple(left, right, true)
                } else {
                    val left = random.nextInt(1500, 9200)
                    val right = random.nextInt(480, left - 200)
                    Triple(left, right, true)
                }
            }
        }
        return buildSubtractionProblem(a, b, grade, allowNeg)
    }

    fun buildSubtractionProblem(
        a: Int,
        b: Int,
        grade: GradeLevel,
        allowsNegativeInput: Boolean = grade == GradeLevel.GRADE_5
    ): MathProblem {
        val diff = a - b
        val steps = buildSubtractionSteps(a, b, diff)
        val visualAid = when {
            diff < 0 -> VisualAidData(
                type = VisualAidType.NUMBER_LINE,
                primaryCount = a,
                secondaryCount = -b,
                resultCount = diff,
                caption = "Start at $a, hop back $b past 0 to land on $diff"
            )
            a <= 16 && b <= a -> VisualAidData(
                type = VisualAidType.SUBTRACTION_TAKE_AWAY,
                primaryCount = a,
                secondaryCount = b,
                resultCount = diff,
                caption = "Start with $a, cross out $b → $diff left"
            )
            a <= 40 -> VisualAidData(
                type = VisualAidType.NUMBER_LINE,
                primaryCount = a,
                secondaryCount = -b,
                resultCount = diff,
                caption = "Start at $a and hop backward $b to land on $diff"
            )
            else -> VisualAidData(
                type = VisualAidType.PLACE_VALUE_SUB,
                primaryCount = a,
                secondaryCount = b,
                resultCount = diff,
                caption = "Subtract by place value, borrowing from the next column if needed"
            )
        }
        val hint = when {
            diff < 0 -> "You are taking away more than you have, so the answer will be negative (−). Find $b − $a first, then add a minus sign!"
            a <= 20 -> "Start at $a and count backward $b steps."
            else -> "Check the ones place first: is ${a % 10} big enough to subtract ${b % 10}, or do you need to borrow a ten?"
        }
        return MathProblem(
            id = UUID.randomUUID().toString(),
            skill = MathSkill.SUBTRACTION,
            grade = grade,
            left = a,
            right = b,
            answer = diff,
            allowsNegativeInput = allowsNegativeInput || diff < 0,
            promptText = "$a − $b = ?",
            hintText = hint,
            steps = steps,
            visualAid = visualAid
        )
    }

    private fun buildSubtractionSteps(a: Int, b: Int, diff: Int): List<ExplanationStep> {
        if (diff < 0) {
            val positiveDiff = b - a
            return listOf(
                ExplanationStep(
                    title = "Notice $b is bigger than $a",
                    detail = "When you take away a bigger number than you start with, you cross below 0 into negative numbers.",
                    equation = "$a − $b < 0"
                ),
                ExplanationStep(
                    title = "Hop back to 0 first",
                    detail = "Starting at $a, taking away $a brings you right to 0. You still have $positiveDiff more to take away.",
                    equation = "$b − $a = $positiveDiff"
                ),
                ExplanationStep(
                    title = "Go below 0",
                    detail = "Moving $positiveDiff steps below 0 lands on $diff.",
                    equation = "$a − $b = $diff"
                )
            )
        }
        if (a <= 20) {
            return listOf(
                ExplanationStep(
                    title = "Start with $a",
                    detail = "Imagine $a objects in front of you.",
                    equation = "$a"
                ),
                ExplanationStep(
                    title = "Take away $b",
                    detail = "Count backward $b times from $a.",
                    equation = if (b <= 6) {
                        (1..b).joinToString(" → ") { (a - it).toString() }
                    } else {
                        "$a − $b = $diff"
                    }
                ),
                ExplanationStep(
                    title = "Check with addition",
                    detail = "You can double-check by adding back: $diff + $b = $a!",
                    equation = "$a − $b = $diff"
                )
            )
        }

        // Multi-digit subtraction with clear borrowing explanation
        val steps = mutableListOf<ExplanationStep>()
        var onesA = a % 10
        val onesB = b % 10
        var borrowedFromTens = 0

        if (onesA < onesB) {
            borrowedFromTens = 1
            onesA += 10
            steps.add(
                ExplanationStep(
                    title = "Step 1: Borrow for the Ones",
                    detail = "${a % 10} is smaller than $onesB, so borrow 1 ten (10 ones). Now we have $onesA − $onesB = ${onesA - onesB}.",
                    equation = "$onesA − $onesB = ${onesA - onesB}"
                )
            )
        } else {
            steps.add(
                ExplanationStep(
                    title = "Step 1: Subtract the Ones",
                    detail = "$onesA is big enough, so subtract directly: $onesA − $onesB = ${onesA - onesB}.",
                    equation = "$onesA − $onesB = ${onesA - onesB}"
                )
            )
        }

        val remainingLeftTens = (a / 10) - borrowedFromTens
        val rightTens = b / 10
        steps.add(
            ExplanationStep(
                title = "Step 2: Subtract the Tens${if (a >= 100) " & Hundreds" else ""}",
                detail = if (borrowedFromTens > 0) {
                    "Remember we borrowed 1 ten, so ${a / 10} became $remainingLeftTens. Now subtract: $remainingLeftTens − $rightTens = ${remainingLeftTens - rightTens}."
                } else {
                    "Now subtract the rest: $remainingLeftTens − $rightTens = ${remainingLeftTens - rightTens}."
                },
                equation = "$remainingLeftTens − $rightTens = ${remainingLeftTens - rightTens}"
            )
        )

        steps.add(
            ExplanationStep(
                title = "Final Answer & Check",
                detail = "Put the digits together to get $diff. Check: $diff + $b = $a!",
                equation = "$a − $b = $diff"
            )
        )
        return steps
    }

    private fun generateMultiplication(grade: GradeLevel, random: Random): MathProblem {
        val (a, b) = when (grade) {
            GradeLevel.K -> {
                val left = random.nextInt(1, 3) // 1 or 2 groups
                val right = random.nextInt(1, 6)
                left to right
            }
            GradeLevel.GRADE_1 -> {
                val choices = listOf(2, 5, 10)
                val factor = choices[random.nextInt(choices.size)]
                val groups = random.nextInt(1, 6)
                groups to factor
            }
            GradeLevel.GRADE_2 -> {
                val left = random.nextInt(2, 6)
                val right = random.nextInt(2, 10)
                left to right
            }
            GradeLevel.GRADE_3 -> {
                val left = random.nextInt(3, 13)
                val right = random.nextInt(3, 13)
                left to right
            }
            GradeLevel.GRADE_4 -> {
                if (random.nextBoolean()) {
                    random.nextInt(12, 49) to random.nextInt(3, 10)
                } else {
                    random.nextInt(11, 25) to random.nextInt(11, 19)
                }
            }
            GradeLevel.GRADE_5 -> {
                if (random.nextBoolean()) {
                    random.nextInt(24, 96) to random.nextInt(12, 29)
                } else {
                    random.nextInt(105, 250) to random.nextInt(4, 13)
                }
            }
        }
        return buildMultiplicationProblem(a, b, grade)
    }

    fun buildMultiplicationProblem(a: Int, b: Int, grade: GradeLevel): MathProblem {
        val prod = a * b
        val steps = buildMultiplicationSteps(a, b, prod)
        val visualAid = if (a <= 9 && b <= 9) {
            VisualAidData(
                type = VisualAidType.MULTIPLICATION_ARRAY,
                primaryCount = a,
                secondaryCount = b,
                resultCount = prod,
                caption = "$a rows of $b = $prod tiles"
            )
        } else {
            VisualAidData(
                type = VisualAidType.NONE,
                primaryCount = a,
                secondaryCount = b,
                resultCount = prod,
                caption = "Break into tens and ones to multiply step by step"
            )
        }
        val hint = if (a <= 12 && b <= 12) {
            "Think of $a × $b as $a equal groups of $b. Try skip-counting by $b!"
        } else {
            "Break $a into ${(a / 10) * 10} + ${a % 10}, multiply each part by $b, then add them up!"
        }
        return MathProblem(
            id = UUID.randomUUID().toString(),
            skill = MathSkill.MULTIPLICATION,
            grade = grade,
            left = a,
            right = b,
            answer = prod,
            promptText = "$a × $b = ?",
            hintText = hint,
            steps = steps,
            visualAid = visualAid
        )
    }

    private fun buildMultiplicationSteps(a: Int, b: Int, prod: Int): List<ExplanationStep> {
        if (a <= 12 && b <= 12) {
            val skipCount = (1..a).joinToString(", ") { (it * b).toString() }
            val steps = mutableListOf(
                ExplanationStep(
                    title = "Picture equal groups",
                    detail = "$a × $b means $a groups with $b in each group.",
                    equation = if (a <= 6) List(a) { b.toString() }.joinToString(" + ") else "$a groups of $b"
                ),
                ExplanationStep(
                    title = "Skip-count by $b",
                    detail = "Count by ${b}s, $a times:",
                    equation = skipCount
                )
            )
            if (a > 5 && b > 5) {
                val half = a / 2
                val rest = a - half
                steps.add(
                    ExplanationStep(
                        title = "Helpful split trick",
                        detail = "You can split $a into $half + $rest: ($half × $b = ${half * b}) + ($rest × $b = ${rest * b}) = $prod.",
                        equation = "${half * b} + ${rest * b} = $prod"
                    )
                )
            }
            steps.add(
                ExplanationStep(
                    title = "Final Product",
                    detail = "So $a × $b equals $prod!",
                    equation = "$a × $b = $prod"
                )
            )
            return steps
        }

        // Partial products (Area Model) for multi-digit multiplication
        val big = maxOf(a, b)
        val small = minOf(a, b)
        val tensPart = (big / 10) * 10
        val onesPart = big % 10
        val p1 = tensPart * small
        val p2 = onesPart * small
        return listOf(
            ExplanationStep(
                title = "Break $big into friendly parts",
                detail = "Split $big into tens ($tensPart) and ones ($onesPart).",
                equation = "$big = $tensPart + $onesPart"
            ),
            ExplanationStep(
                title = "Multiply the tens part",
                detail = "Multiply $tensPart × $small = $p1.",
                equation = "$tensPart × $small = $p1"
            ),
            ExplanationStep(
                title = "Multiply the ones part",
                detail = "Multiply $onesPart × $small = $p2.",
                equation = "$onesPart × $small = $p2"
            ),
            ExplanationStep(
                title = "Add the partial products",
                detail = "Combine both pieces: $p1 + $p2 = $prod!",
                equation = "$p1 + $p2 = $prod"
            )
        )
    }

    private fun generateDivision(grade: GradeLevel, random: Random): MathProblem {
        return when (grade) {
            GradeLevel.K -> {
                val divisor = 2
                val quotient = random.nextInt(1, 6)
                buildDivisionProblem(divisor * quotient, divisor, grade, usesRemainder = false)
            }
            GradeLevel.GRADE_1 -> {
                val divisor = if (random.nextBoolean()) 2 else 5
                val quotient = random.nextInt(1, 6)
                buildDivisionProblem(divisor * quotient, divisor, grade, usesRemainder = false)
            }
            GradeLevel.GRADE_2 -> {
                val divisor = random.nextInt(2, 6)
                val quotient = random.nextInt(2, 10)
                buildDivisionProblem(divisor * quotient, divisor, grade, usesRemainder = false)
            }
            GradeLevel.GRADE_3 -> {
                val divisor = random.nextInt(2, 13)
                val quotient = random.nextInt(2, 13)
                buildDivisionProblem(divisor * quotient, divisor, grade, usesRemainder = false)
            }
            GradeLevel.GRADE_4 -> {
                val divisor = random.nextInt(3, 10)
                val quotient = random.nextInt(4, 15)
                val hasRem = random.nextFloat() < 0.65f
                val rem = if (hasRem) random.nextInt(1, divisor) else 0
                buildDivisionProblem(divisor * quotient + rem, divisor, grade, usesRemainder = true)
            }
            GradeLevel.GRADE_5 -> {
                val divisor = random.nextInt(4, 13)
                val quotient = random.nextInt(8, 26)
                val hasRem = random.nextFloat() < 0.7f
                val rem = if (hasRem) random.nextInt(1, divisor) else 0
                buildDivisionProblem(divisor * quotient + rem, divisor, grade, usesRemainder = true)
            }
        }
    }

    fun buildDivisionProblem(
        dividend: Int,
        divisor: Int,
        grade: GradeLevel,
        usesRemainder: Boolean = (dividend % divisor != 0)
    ): MathProblem {
        val safeDivisor = divisor.coerceAtLeast(1)
        val quotient = dividend / safeDivisor
        val remainder = dividend % safeDivisor
        val steps = buildDivisionSteps(dividend, safeDivisor, quotient, remainder, usesRemainder)
        val visualAid = if (dividend <= 36 && safeDivisor <= 6) {
            VisualAidData(
                type = VisualAidType.DIVISION_BUCKETS,
                primaryCount = dividend,
                secondaryCount = safeDivisor,
                resultCount = quotient,
                remainderCount = remainder,
                caption = if (remainder > 0) {
                    "Share $dividend into $safeDivisor buckets: $quotient each, $remainder left over"
                } else {
                    "Share $dividend evenly into $safeDivisor buckets: $quotient in each"
                }
            )
        } else {
            VisualAidData(
                type = VisualAidType.NONE,
                primaryCount = dividend,
                secondaryCount = safeDivisor,
                resultCount = quotient,
                remainderCount = remainder,
                caption = "Find how many times $safeDivisor fits into $dividend"
            )
        }

        val hint = if (usesRemainder) {
            "Find the biggest multiple of $safeDivisor that doesn't go past $dividend. Whatever is left over is the remainder (R)!"
        } else {
            "Flip it into multiplication: What number times $safeDivisor equals $dividend?"
        }

        return MathProblem(
            id = UUID.randomUUID().toString(),
            skill = MathSkill.DIVISION,
            grade = grade,
            left = dividend,
            right = safeDivisor,
            answer = quotient,
            remainder = remainder,
            usesRemainder = usesRemainder,
            promptText = "$dividend ÷ $safeDivisor = ?",
            hintText = hint,
            steps = steps,
            visualAid = visualAid
        )
    }

    private fun buildDivisionSteps(
        dividend: Int,
        divisor: Int,
        quotient: Int,
        remainder: Int,
        usesRemainder: Boolean
    ): List<ExplanationStep> {
        val product = quotient * divisor
        return if (remainder == 0) {
            listOf(
                ExplanationStep(
                    title = "Think about equal sharing",
                    detail = "We are sharing $dividend equally into $divisor groups.",
                    equation = "$dividend ÷ $divisor = ?"
                ),
                ExplanationStep(
                    title = "Use multiplication in reverse",
                    detail = "Ask yourself: What number × $divisor = $dividend?",
                    equation = "$quotient × $divisor = $dividend"
                ),
                ExplanationStep(
                    title = "Every group gets $quotient",
                    detail = if (usesRemainder) {
                        "$divisor fits into $dividend exactly $quotient times with 0 left over!"
                    } else {
                        "Each of the $divisor groups gets $quotient!"
                    },
                    equation = "$dividend ÷ $divisor = $quotient"
                )
            )
        } else {
            listOf(
                ExplanationStep(
                    title = "Find how many full groups fit",
                    detail = "Find the biggest multiple of $divisor that does not go over $dividend.",
                    equation = "$quotient × $divisor = $product"
                ),
                ExplanationStep(
                    title = "Check that another group won't fit",
                    detail = "${quotient + 1} × $divisor = ${(quotient + 1) * divisor}, which is bigger than $dividend. So $quotient is the quotient!",
                    equation = "$product ≤ $dividend < ${(quotient + 1) * divisor}"
                ),
                ExplanationStep(
                    title = "Find the remainder (leftovers)",
                    detail = "Subtract $product from $dividend to see what is left over.",
                    equation = "$dividend − $product = $remainder"
                ),
                ExplanationStep(
                    title = "Write quotient & remainder",
                    detail = "Put them together: $quotient with a remainder of $remainder!",
                    equation = "$dividend ÷ $divisor = $quotient R $remainder"
                )
            )
        }
    }

    /**
     * Critical Feature: Analyzes WHY a student's answer is wrong and builds
     * a friendly, diagnostic, step-by-step walkthrough.
     */
    fun analyzeWrongAnswer(
        problem: MathProblem,
        userAnswer: Int,
        userRemainder: Int = 0
    ): WrongAnswerFeedback {
        val userFormatted = if (problem.usesRemainder && userRemainder > 0) {
            "$userAnswer R $userRemainder"
        } else {
            userAnswer.toString()
        }

        val (title, detail) = diagnoseMistake(problem, userAnswer, userRemainder)

        return WrongAnswerFeedback(
            userAnswerText = userFormatted,
            correctAnswerText = problem.formattedAnswer,
            diagnosisTitle = title,
            diagnosisDetail = detail,
            steps = problem.steps,
            visualAid = problem.visualAid
        )
    }

    private fun diagnoseMistake(
        p: MathProblem,
        userAns: Int,
        userRem: Int
    ): Pair<String, String> {
        val a = p.left
        val b = p.right
        val ans = p.answer

        when (p.skill) {
            MathSkill.ADDITION -> {
                if (userAns == abs(a - b) && b != 0) {
                    return "Oops! You subtracted instead of adding" to
                        "Look at the '+' sign — we are putting $a and $b together, not taking away!"
                }
                if (a > 1 && b > 1 && userAns == a * b) {
                    return "Oops! You multiplied instead of adding" to
                        "The '+' sign means add the two numbers together, not multiply them."
                }
                if (abs(userAns - ans) == 1) {
                    return "So close! Just 1 away" to
                        "You answered $userAns, which is only 1 off from the right total. Let's recount carefully!"
                }
                val onesSum = (a % 10) + (b % 10)
                if (onesSum >= 10 && userAns == ans - 10) {
                    return "Almost! Don't forget to carry the 1" to
                        "In the ones place, ${a % 10} + ${b % 10} = $onesSum. That makes an extra 10 to carry into the tens column!"
                }
                if (userAns == ans + 10) {
                    return "Check your tens place!" to
                        "Your ones digit (${userAns % 10}) is spot-on, but your tens place is 1 ten too high."
                }
            }

            MathSkill.SUBTRACTION -> {
                if (userAns == a + b) {
                    return "Oops! You added instead of subtracting" to
                        "Watch the '−' sign! Instead of putting $a and $b together, take $b away from $a."
                }
                if (ans < 0 && userAns == -ans) {
                    return "Right distance, missing the minus sign!" to
                        "Since $b is larger than $a, the answer goes below 0. Don't forget the '−' sign in front!"
                }
                if (abs(userAns - ans) == 1) {
                    return "So close! Just 1 away" to
                        "You got $userAns — only 1 step away! Let's double-check by counting carefully."
                }
                if (a >= 10 && b >= 10 && (a % 10) < (b % 10)) {
                    val flippedOnes = abs((a % 10) - (b % 10))
                    val noBorrowAns = ((a / 10) - (b / 10)) * 10 + flippedOnes
                    if (userAns == noBorrowAns) {
                        return "Watch out for borrowing!" to
                            "It looks like you subtracted ${b % 10} − ${a % 10} upside down instead of borrowing a ten from the tens column."
                    }
                    if (userAns == ans + 10) {
                        return "Remember to reduce the tens after borrowing!" to
                            "Your ones digit is right, but after borrowing 1 ten for the ones, the tens column drops by 1."
                    }
                }
            }

            MathSkill.MULTIPLICATION -> {
                if (userAns == a + b) {
                    return "Oops! You added instead of multiplying" to
                        "The '×' sign means $a equal groups of $b — not $a + $b!"
                }
                if (userAns == a * (b - 1) || userAns == a * (b + 1) ||
                    userAns == (a - 1) * b || userAns == (a + 1) * b
                ) {
                    return "So close! Off by just one group" to
                        "You were only 1 group away! Let's skip-count carefully so we get all $a groups of $b."
                }
                if (userAns != 0 && (userAns == ans * 10 || ans == userAns * 10)) {
                    return "Check your place value zeros!" to
                        "Your digits are right, just check how many zeros belong at the end."
                }
            }

            MathSkill.DIVISION -> {
                if (p.usesRemainder) {
                    if (userRem >= b) {
                        return "Your remainder is too big!" to
                            "A remainder ($userRem) must always be smaller than the divisor ($b). You can fit at least one more group of $b!"
                    }
                    if (userAns == ans && userRem != p.remainder) {
                        return "Great quotient — check the remainder!" to
                            "You got the right number of full groups ($ans), since $ans × $b = ${ans * b}. Now check how many are left over from $a!"
                    }
                    if (userAns == ans - 1 && userRem == 0 && p.remainder > 0) {
                        return "Almost! Check both the quotient and leftovers" to
                            "See how many full groups of $b fit into $a, and don't forget to enter the remainder (R)."
                    }
                }
                if (userAns == a - b && b != 0) {
                    return "Oops! You subtracted instead of dividing" to
                        "The '÷' sign means sharing $a equally into $b groups, not taking $b away once."
                }
                if (userAns == a * b) {
                    return "Oops! You multiplied instead of dividing" to
                        "Division splits $a into smaller equal groups, so your answer should be smaller than $a."
                }
                if (abs(userAns - ans) == 1) {
                    return "So close! Off by 1 group" to
                        "Let's check with multiplication: $userAns × $b = ${userAns * b}, while we are aiming for $a."
                }
            }

            MathSkill.MIXED -> Unit
        }

        // Friendly directional fallback
        return if (userAns > ans) {
            "A little too high — let's walk through it!" to
                "Your answer ($userAns) is bigger than the right answer. Follow these steps to see why!"
        } else {
            "A little too low — let's walk through it!" to
                "Your answer ($userAns) is smaller than the right answer. Let's solve it together step by step!"
        }
    }

    /**
     * Generates a missing-piece puzzle for the "Number Builder" mini-game.
     */
    fun generateNumberBuilderPuzzle(
        skill: MathSkill,
        grade: GradeLevel,
        mixedPool: Set<MathSkill> = MathSkill.coreSkills.toSet(),
        random: Random = Random.Default
    ): NumberBuilderPuzzle {
        val base = generateProblem(skill, grade, mixedPool, random)
        val a = base.left
        val b = base.right
        val c = base.answer

        return when (base.skill) {
            MathSkill.ADDITION -> {
                if (random.nextBoolean()) {
                    NumberBuilderPuzzle(
                        id = UUID.randomUUID().toString(),
                        skill = base.skill,
                        grade = grade,
                        displayEquation = "$a + [ ? ] = $c",
                        missingValue = b,
                        fullEquation = "$a + $b = $c",
                        hint = "What do you add to $a to reach $c? Try $c − $a!"
                    )
                } else {
                    NumberBuilderPuzzle(
                        id = UUID.randomUUID().toString(),
                        skill = base.skill,
                        grade = grade,
                        displayEquation = "[ ? ] + $b = $c",
                        missingValue = a,
                        fullEquation = "$a + $b = $c",
                        hint = "Find the missing starter number by computing $c − $b."
                    )
                }
            }

            MathSkill.SUBTRACTION -> {
                val safeA = maxOf(a, b)
                val safeB = minOf(a, b)
                val safeDiff = safeA - safeB
                NumberBuilderPuzzle(
                    id = UUID.randomUUID().toString(),
                    skill = base.skill,
                    grade = grade,
                    displayEquation = "$safeA − [ ? ] = $safeDiff",
                    missingValue = safeB,
                    fullEquation = "$safeA − $safeB = $safeDiff",
                    hint = "How much was taken away from $safeA to leave $safeDiff?"
                )
            }

            MathSkill.MULTIPLICATION -> {
                NumberBuilderPuzzle(
                    id = UUID.randomUUID().toString(),
                    skill = base.skill,
                    grade = grade,
                    displayEquation = "$a × [ ? ] = $c",
                    missingValue = b,
                    fullEquation = "$a × $b = $c",
                    hint = "How many groups of $a make $c?"
                )
            }

            MathSkill.DIVISION -> {
                // Keep Number Builder division exact so it's a single clean missing number
                val exactDividend = c * b
                NumberBuilderPuzzle(
                    id = UUID.randomUUID().toString(),
                    skill = base.skill,
                    grade = grade,
                    displayEquation = "$exactDividend ÷ [ ? ] = $c",
                    missingValue = b,
                    fullEquation = "$exactDividend ÷ $b = $c",
                    hint = "What number times $c equals $exactDividend?"
                )
            }

            MathSkill.MIXED -> generateNumberBuilderPuzzle(MathSkill.ADDITION, grade, mixedPool, random)
        }
    }
}
