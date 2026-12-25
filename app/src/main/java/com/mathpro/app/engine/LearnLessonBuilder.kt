package com.mathpro.app.engine

import com.mathpro.app.model.GradeLevel
import com.mathpro.app.model.LearnLesson
import com.mathpro.app.model.LearnLessonStep
import com.mathpro.app.model.MathSkill
import com.mathpro.app.model.VisualAidData
import com.mathpro.app.model.VisualAidType

object LearnLessonBuilder {

    fun buildLesson(skill: MathSkill, grade: GradeLevel): LearnLesson {
        return when (skill) {
            MathSkill.ADDITION -> buildAdditionLesson(grade)
            MathSkill.SUBTRACTION -> buildSubtractionLesson(grade)
            MathSkill.MULTIPLICATION -> buildMultiplicationLesson(grade)
            MathSkill.DIVISION -> buildDivisionLesson(grade)
            MathSkill.MIXED -> buildMixedLesson(grade)
        }
    }

    private fun buildAdditionLesson(grade: GradeLevel): LearnLesson {
        return if (grade.index <= GradeLevel.GRADE_1.index) {
            val a = if (grade == GradeLevel.K) 3 else 7
            val b = if (grade == GradeLevel.K) 4 else 5
            val sum = a + b
            LearnLesson(
                skill = MathSkill.ADDITION,
                grade = grade,
                title = "Putting Groups Together",
                subtitle = "Addition means combining two groups to find the total!",
                steps = listOf(
                    LearnLessonStep(
                        title = "1. Count the first group",
                        body = "Start with $a bright apples in the first basket.",
                        highlightEquation = "$a",
                        visualAid = VisualAidData(VisualAidType.ADDITION_GROUPS, a, 0, a, caption = "$a apples to start"),
                        tip = "Tap Next to bring in the second group!"
                    ),
                    LearnLessonStep(
                        title = "2. Bring in the second group",
                        body = "Now add $b more apples beside them.",
                        highlightEquation = "$a + $b",
                        visualAid = VisualAidData(VisualAidType.ADDITION_GROUPS, a, b, sum, caption = "$a apples and $b apples"),
                        tip = "Start at $a and count up $b more!"
                    ),
                    LearnLessonStep(
                        title = "3. Count them all together",
                        body = "When we put $a and $b together, we get $sum apples in all!",
                        highlightEquation = "$a + $b = $sum",
                        visualAid = VisualAidData(VisualAidType.NUMBER_LINE, a, b, sum, caption = "Start at $a, hop +$b → $sum"),
                        tip = "You can add in any order: $a + $b is the same as $b + $a!"
                    )
                ),
                practiceProblem = MathProblemEngine.buildAdditionProblem(
                    if (grade == GradeLevel.K) 4 else 8,
                    if (grade == GradeLevel.K) 3 else 6,
                    grade
                )
            )
        } else {
            val a = if (grade == GradeLevel.GRADE_2) 37 else 248
            val b = if (grade == GradeLevel.GRADE_2) 25 else 136
            val sum = a + b
            LearnLesson(
                skill = MathSkill.ADDITION,
                grade = grade,
                title = "Place-Value Addition & Carrying",
                subtitle = "Line up Ones, Tens, and Hundreds to add big numbers fast!",
                steps = listOf(
                    LearnLessonStep(
                        title = "1. Line up the place values",
                        body = "Always match Ones with Ones and Tens with Tens before adding.",
                        highlightEquation = "$a + $b",
                        visualAid = VisualAidData(VisualAidType.PLACE_VALUE_ADD, a, b, sum, caption = "Stack by Ones, Tens, Hundreds"),
                        tip = "We always start on the RIGHT in the Ones column!"
                    ),
                    LearnLessonStep(
                        title = "2. Add the Ones & Carry",
                        body = "${a % 10} + ${b % 10} = ${(a % 10) + (b % 10)}. Since that's 10 or more, write ${(a % 10 + b % 10) % 10} and carry 1 ten!",
                        highlightEquation = "${a % 10} + ${b % 10} = ${(a % 10) + (b % 10)}",
                        visualAid = VisualAidData(VisualAidType.PLACE_VALUE_ADD, a, b, sum, caption = "Carry 1 ten to the Tens column"),
                        tip = "Carrying just means trading 10 ones for 1 ten!"
                    ),
                    LearnLessonStep(
                        title = "3. Add Tens & Hundreds",
                        body = "Include the carried 1 ten when adding the Tens column to finish at $sum!",
                        highlightEquation = "$a + $b = $sum",
                        visualAid = VisualAidData(VisualAidType.PLACE_VALUE_ADD, a, b, sum, caption = "Total: $sum"),
                        tip = "Double-check by estimating: ${a / 10 * 10} + ${b / 10 * 10} ≈ $sum."
                    )
                ),
                practiceProblem = MathProblemEngine.buildAdditionProblem(
                    if (grade == GradeLevel.GRADE_2) 28 else 157,
                    if (grade == GradeLevel.GRADE_2) 15 else 126,
                    grade
                )
            )
        }
    }

    private fun buildSubtractionLesson(grade: GradeLevel): LearnLesson {
        return when {
            grade.index <= GradeLevel.GRADE_1.index -> {
                val a = if (grade == GradeLevel.K) 7 else 13
                val b = if (grade == GradeLevel.K) 3 else 5
                val diff = a - b
                LearnLesson(
                    skill = MathSkill.SUBTRACTION,
                    grade = grade,
                    title = "Taking Away",
                    subtitle = "Subtraction means starting with a group and taking some away!",
                    steps = listOf(
                        LearnLessonStep(
                            title = "1. Start with the whole group",
                            body = "Begin with $a cheerful counters.",
                            highlightEquation = "$a",
                            visualAid = VisualAidData(VisualAidType.SUBTRACTION_TAKE_AWAY, a, 0, a, caption = "$a counters to start"),
                            tip = "The first number is always how many you start with."
                        ),
                        LearnLessonStep(
                            title = "2. Cross out $b",
                            body = "Take away $b counters by crossing them out.",
                            highlightEquation = "$a − $b",
                            visualAid = VisualAidData(VisualAidType.SUBTRACTION_TAKE_AWAY, a, b, diff, caption = "Cross out $b → $diff remain"),
                            tip = "Count backward from $a, $b times!"
                        ),
                        LearnLessonStep(
                            title = "3. Count what is left",
                            body = "There are $diff counters left! Check: $diff + $b = $a.",
                            highlightEquation = "$a − $b = $diff",
                            visualAid = VisualAidData(VisualAidType.NUMBER_LINE, a, -b, diff, caption = "Hop back $b from $a to land on $diff"),
                            tip = "Addition and subtraction are opposites — use + to check −!"
                        )
                    ),
                    practiceProblem = MathProblemEngine.buildSubtractionProblem(
                        if (grade == GradeLevel.K) 8 else 14,
                        if (grade == GradeLevel.K) 3 else 6,
                        grade
                    )
                )
            }
            grade == GradeLevel.GRADE_5 -> {
                LearnLesson(
                    skill = MathSkill.SUBTRACTION,
                    grade = grade,
                    title = "Borrowing & Going Below Zero",
                    subtitle = "Master regrouping AND subtracting past zero into negative numbers!",
                    steps = listOf(
                        LearnLessonStep(
                            title = "1. Borrowing with big numbers",
                            body = "In 62 − 28, 2 is smaller than 8, so borrow 1 ten: 12 − 8 = 4, and 5 − 2 = 3 → 34.",
                            highlightEquation = "62 − 28 = 34",
                            visualAid = VisualAidData(VisualAidType.PLACE_VALUE_SUB, 62, 28, 34, caption = "Borrow 1 ten when top ones < bottom ones"),
                            tip = "Always reduce the tens digit by 1 after you borrow!"
                        ),
                        LearnLessonStep(
                            title = "2. What if you take away MORE than you have?",
                            body = "For 7 − 12, start at 7 on the number line and hop back 7 to reach 0. You still need to hop back 5 more!",
                            highlightEquation = "7 − 12 = −5",
                            visualAid = VisualAidData(VisualAidType.NUMBER_LINE, 7, -12, -5, caption = "7 → 0 (7 hops) → −5 (5 more hops)"),
                            tip = "Shortcut: Find 12 − 7 = 5, then put a minus sign (−5)!"
                        ),
                        LearnLessonStep(
                            title = "3. Using the ± Negative Key",
                            body = "In Grade 5, your keypad includes a '−' button so you can enter negative answers easily!",
                            highlightEquation = "10 − 16 = −6",
                            visualAid = VisualAidData(VisualAidType.NUMBER_LINE, 10, -16, -6, caption = "Start at 10, hop back 16 → −6"),
                            tip = "Tap the '−' key before typing the digits for negative answers."
                        )
                    ),
                    practiceProblem = MathProblemEngine.buildSubtractionProblem(9, 15, grade, allowsNegativeInput = true)
                )
            }
            else -> {
                val a = 52
                val b = 27
                val diff = 25
                LearnLesson(
                    skill = MathSkill.SUBTRACTION,
                    grade = grade,
                    title = "Subtracting with Borrowing",
                    subtitle = "Trade 1 ten for 10 ones whenever the top digit is smaller!",
                    steps = listOf(
                        LearnLessonStep(
                            title = "1. Check the Ones column",
                            body = "In $a − $b, we can't take 7 from 2 without borrowing.",
                            highlightEquation = "$a − $b",
                            visualAid = VisualAidData(VisualAidType.PLACE_VALUE_SUB, a, b, diff, caption = "2 ones is smaller than 7 ones"),
                            tip = "Never flip the digits upside down — borrow instead!"
                        ),
                        LearnLessonStep(
                            title = "2. Borrow 1 Ten = 10 Ones",
                            body = "Take 1 ten from 5 tens (leaving 4 tens). Give those 10 ones to 2 to make 12! Now 12 − 7 = 5.",
                            highlightEquation = "12 − 7 = 5",
                            visualAid = VisualAidData(VisualAidType.PLACE_VALUE_SUB, a, b, diff, caption = "5 tens → 4 tens, 2 ones → 12 ones"),
                            tip = "52 is the exact same value as 4 tens + 12 ones!"
                        ),
                        LearnLessonStep(
                            title = "3. Subtract the Tens",
                            body = "Now subtract the tens: 4 − 2 = 2. Put them together for $diff!",
                            highlightEquation = "$a − $b = $diff",
                            visualAid = VisualAidData(VisualAidType.PLACE_VALUE_SUB, a, b, diff, caption = "Check: $diff + $b = $a"),
                            tip = "Always check your answer by adding it back!"
                        )
                    ),
                    practiceProblem = MathProblemEngine.buildSubtractionProblem(43, 18, grade)
                )
            }
        }
    }

    private fun buildMultiplicationLesson(grade: GradeLevel): LearnLesson {
        return if (grade.index <= GradeLevel.GRADE_3.index) {
            val rows = if (grade.index <= 1) 3 else 4
            val cols = if (grade.index <= 1) 2 else 6
            val prod = rows * cols
            LearnLesson(
                skill = MathSkill.MULTIPLICATION,
                grade = grade,
                title = "Equal Groups & Arrays",
                subtitle = "Multiplication is super-fast repeated addition!",
                steps = listOf(
                    LearnLessonStep(
                        title = "1. Build rows of equal size",
                        body = "$rows × $cols means $rows rows with $cols tiles in every single row.",
                        highlightEquation = "$rows × $cols",
                        visualAid = VisualAidData(VisualAidType.MULTIPLICATION_ARRAY, rows, cols, prod, caption = "$rows rows of $cols"),
                        tip = "An array is a neat rectangle of rows and columns!"
                    ),
                    LearnLessonStep(
                        title = "2. Skip-count by each row",
                        body = "Instead of counting 1 by 1, skip-count by ${cols}s, $rows times: ${(1..rows).joinToString(", ") { (it * cols).toString() }}.",
                        highlightEquation = List(rows) { cols }.joinToString(" + ") + " = $prod",
                        visualAid = VisualAidData(VisualAidType.MULTIPLICATION_ARRAY, rows, cols, prod, caption = "Skip-count: ${(1..rows).joinToString(" → ") { (it * cols).toString() }}"),
                        tip = "Flipping the rectangle gives the same total: $rows × $cols = $cols × $rows!"
                    ),
                    LearnLessonStep(
                        title = "3. Total tiles = Product",
                        body = "Counting all $rows rows of $cols gives $prod!",
                        highlightEquation = "$rows × $cols = $prod",
                        visualAid = VisualAidData(VisualAidType.MULTIPLICATION_ARRAY, rows, cols, prod, caption = "$rows × $cols = $prod"),
                        tip = "Practice skip-counting by 2s, 5s, and 10s to become lightning fast!"
                    )
                ),
                practiceProblem = MathProblemEngine.buildMultiplicationProblem(
                    if (grade.index <= 1) 2 else 3,
                    if (grade.index <= 1) 5 else 6,
                    grade
                )
            )
        } else {
            LearnLesson(
                skill = MathSkill.MULTIPLICATION,
                grade = grade,
                title = "Break-Apart Multiplication",
                subtitle = "Split big numbers into Tens + Ones to multiply easily!",
                steps = listOf(
                    LearnLessonStep(
                        title = "1. Split the big number",
                        body = "To solve 24 × 6, break 24 into friendly place values: 20 + 4.",
                        highlightEquation = "24 = 20 + 4",
                        visualAid = VisualAidData(VisualAidType.MULTIPLICATION_ARRAY, 4, 6, 24, caption = "Small part: 4 × 6 = 24"),
                        tip = "Breaking numbers apart turns hard problems into easy ones!"
                    ),
                    LearnLessonStep(
                        title = "2. Multiply each part by 6",
                        body = "First: 20 × 6 = 120 (think 2 × 6 = 12, then add a 0). Next: 4 × 6 = 24.",
                        highlightEquation = "120  and  24",
                        visualAid = VisualAidData(VisualAidType.NONE, 24, 6, 144, caption = "20×6 = 120, 4×6 = 24"),
                        tip = "Multiplying by a ten? Multiply the front digits and tack on the zero!"
                    ),
                    LearnLessonStep(
                        title = "3. Add the parts together",
                        body = "Combine both partial products: 120 + 24 = 144!",
                        highlightEquation = "24 × 6 = 144",
                        visualAid = VisualAidData(VisualAidType.PLACE_VALUE_ADD, 120, 24, 144, caption = "120 + 24 = 144"),
                        tip = "This strategy works for ANY 2-digit or 3-digit multiplication!"
                    )
                ),
                practiceProblem = MathProblemEngine.buildMultiplicationProblem(14, 6, grade)
            )
        }
    }

    private fun buildDivisionLesson(grade: GradeLevel): LearnLesson {
        return if (grade.index <= GradeLevel.GRADE_3.index) {
            val dividend = if (grade.index <= 1) 10 else 12
            val divisor = if (grade.index <= 1) 2 else 3
            val quotient = dividend / divisor
            LearnLesson(
                skill = MathSkill.DIVISION,
                grade = grade,
                title = "Sharing Evenly into Buckets",
                subtitle = "Division means splitting a total into equal-sized groups!",
                steps = listOf(
                    LearnLessonStep(
                        title = "1. Set up your buckets",
                        body = "For $dividend ÷ $divisor, imagine $divisor buckets ready to share $dividend treats fairly.",
                        highlightEquation = "$dividend ÷ $divisor",
                        visualAid = VisualAidData(VisualAidType.DIVISION_BUCKETS, dividend, divisor, quotient, 0, caption = "$divisor equal buckets"),
                        tip = "Fair sharing means every bucket gets the EXACT same amount!"
                    ),
                    LearnLessonStep(
                        title = "2. Deal them out evenly",
                        body = "Put 1 treat in each bucket, round after round, until all $dividend are shared.",
                        highlightEquation = "$quotient in each bucket",
                        visualAid = VisualAidData(VisualAidType.DIVISION_BUCKETS, dividend, divisor, quotient, 0, caption = "$quotient in each of the $divisor buckets"),
                        tip = "Notice how $quotient × $divisor = $dividend!"
                    ),
                    LearnLessonStep(
                        title = "3. Multiplication is your superpower",
                        body = "Division is backwards multiplication: since $quotient × $divisor = $dividend, $dividend ÷ $divisor = $quotient!",
                        highlightEquation = "$dividend ÷ $divisor = $quotient",
                        visualAid = VisualAidData(VisualAidType.MULTIPLICATION_ARRAY, divisor, quotient, dividend, caption = "$divisor × $quotient = $dividend"),
                        tip = "Whenever you see ÷, ask: what number × $divisor = $dividend?"
                    )
                ),
                practiceProblem = MathProblemEngine.buildDivisionProblem(
                    if (grade.index <= 1) 8 else 15,
                    if (grade.index <= 1) 2 else 3,
                    grade,
                    usesRemainder = false
                )
            )
        } else {
            LearnLesson(
                skill = MathSkill.DIVISION,
                grade = grade,
                title = "Division with Remainders",
                subtitle = "What happens when a number doesn't split evenly? Meet the Remainder (R)!",
                steps = listOf(
                    LearnLessonStep(
                        title = "1. Share as many full rounds as you can",
                        body = "For 14 ÷ 4, share 14 items into 4 buckets. Each bucket gets 3 full items (3 × 4 = 12).",
                        highlightEquation = "3 × 4 = 12",
                        visualAid = VisualAidData(VisualAidType.DIVISION_BUCKETS, 14, 4, 3, 2, caption = "3 in each bucket, 2 left over!"),
                        tip = "4 × 4 = 16 is too big, so 3 is the most each bucket can get."
                    ),
                    LearnLessonStep(
                        title = "2. Find the leftover (Remainder)",
                        body = "Subtract what you used: 14 − 12 = 2 left over. That's Remainder 2!",
                        highlightEquation = "14 − 12 = 2  →  R 2",
                        visualAid = VisualAidData(VisualAidType.DIVISION_BUCKETS, 14, 4, 3, 2, caption = "Remainder (2) is always smaller than divisor (4)"),
                        tip = "Rule: The remainder must ALWAYS be smaller than the divisor!"
                    ),
                    LearnLessonStep(
                        title = "3. Enter Quotient & Remainder",
                        body = "In mathPro, tap the 'R' box on the keypad to type the remainder after your quotient!",
                        highlightEquation = "14 ÷ 4 = 3 R 2",
                        visualAid = VisualAidData(VisualAidType.DIVISION_BUCKETS, 14, 4, 3, 2, caption = "Quotient = 3, Remainder = 2"),
                        tip = "Check: (3 × 4) + 2 = 14!"
                    )
                ),
                practiceProblem = MathProblemEngine.buildDivisionProblem(17, 5, grade, usesRemainder = true)
            )
        }
    }

    private fun buildMixedLesson(grade: GradeLevel): LearnLesson {
        return LearnLesson(
            skill = MathSkill.MIXED,
            grade = grade,
            title = "Spot the Sign! Mixed Strategy",
            subtitle = "In Mixed Practice, look at the symbol first before solving!",
            steps = listOf(
                LearnLessonStep(
                    title = "1. Plus (+) means Grow Bigger",
                    body = "When you see +, combine both groups together.",
                    highlightEquation = "6 + 4 = 10",
                    visualAid = VisualAidData(VisualAidType.ADDITION_GROUPS, 6, 4, 10, caption = "Plus puts groups together"),
                    tip = "Check: Is your answer bigger than both numbers?"
                ),
                LearnLessonStep(
                    title = "2. Minus (−) means Take Away",
                    body = "When you see −, start at the first number and take away the second.",
                    highlightEquation = "9 − 4 = 5",
                    visualAid = VisualAidData(VisualAidType.SUBTRACTION_TAKE_AWAY, 9, 4, 5, caption = "Minus takes away"),
                    tip = "Don't mix up + and −! Always pause 1 second to check the sign."
                ),
                LearnLessonStep(
                    title = "3. Times (×) & Divide (÷) are Partners",
                    body = "× builds equal groups (3 × 4 = 12), while ÷ shares evenly into buckets (12 ÷ 3 = 4).",
                    highlightEquation = "3 × 4 = 12   ↔   12 ÷ 3 = 4",
                    visualAid = VisualAidData(VisualAidType.MULTIPLICATION_ARRAY, 3, 4, 12, caption = "× and ÷ undo each other!"),
                    tip = "You can customize which skills appear in Mixed Practice on the Home screen."
                )
            ),
            practiceProblem = MathProblemEngine.generateProblem(MathSkill.MIXED, grade)
        )
    }
}
