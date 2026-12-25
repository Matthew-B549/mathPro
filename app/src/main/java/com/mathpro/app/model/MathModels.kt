package com.mathpro.app.model

enum class GradeLevel(
    val index: Int,
    val shortLabel: String,
    val displayName: String,
    val difficultyTag: String,
    val ageRange: String
) {
    K(0, "K", "Grade K", "Starter", "Ages 5–6"),
    GRADE_1(1, "1", "Grade 1", "Easy", "Ages 6–7"),
    GRADE_2(2, "2", "Grade 2", "Easy+", "Ages 7–8"),
    GRADE_3(3, "3", "Grade 3", "Medium", "Ages 8–9"),
    GRADE_4(4, "4", "Grade 4", "Hard", "Ages 9–10"),
    GRADE_5(5, "5", "Grade 5", "Master", "Ages 10–11");

    companion object {
        fun fromIndex(index: Int): GradeLevel = entries.firstOrNull { it.index == index } ?: GRADE_1
    }
}

enum class MathSkill(
    val id: String,
    val displayName: String,
    val symbol: String,
    val emoji: String,
    val shortDescription: String
) {
    ADDITION("addition", "Addition", "+", "➕", "Combine numbers together"),
    SUBTRACTION("subtraction", "Subtraction", "−", "➖", "Take away & find the difference"),
    MULTIPLICATION("multiplication", "Multiplication", "×", "✖️", "Equal groups & fast adding"),
    DIVISION("division", "Division", "÷", "➗", "Share evenly into groups"),
    MIXED("mixed", "Mixed Practice", "★", "🎲", "Mix of your chosen skills");

    companion object {
        val coreSkills: List<MathSkill> = listOf(ADDITION, SUBTRACTION, MULTIPLICATION, DIVISION)

        fun fromId(id: String): MathSkill = entries.firstOrNull { it.id == id } ?: ADDITION
    }
}

enum class VisualAidType {
    ADDITION_GROUPS,
    SUBTRACTION_TAKE_AWAY,
    NUMBER_LINE,
    MULTIPLICATION_ARRAY,
    DIVISION_BUCKETS,
    PLACE_VALUE_ADD,
    PLACE_VALUE_SUB,
    NONE
}

data class VisualAidData(
    val type: VisualAidType,
    val primaryCount: Int = 0,
    val secondaryCount: Int = 0,
    val resultCount: Int = 0,
    val remainderCount: Int = 0,
    val caption: String = ""
)

data class ExplanationStep(
    val title: String,
    val detail: String,
    val equation: String? = null
)

data class MathProblem(
    val id: String,
    val skill: MathSkill,
    val grade: GradeLevel,
    val left: Int,
    val right: Int,
    val answer: Int,
    val remainder: Int = 0,
    val usesRemainder: Boolean = false,
    val allowsNegativeInput: Boolean = false,
    val promptText: String,
    val hintText: String,
    val steps: List<ExplanationStep>,
    val visualAid: VisualAidData
) {
    val formattedAnswer: String
        get() = if (usesRemainder && remainder > 0) "$answer R $remainder" else answer.toString()

    fun isCorrect(userAnswer: Int, userRemainder: Int = 0): Boolean {
        return if (usesRemainder) {
            userAnswer == answer && userRemainder == remainder
        } else {
            userAnswer == answer
        }
    }
}

data class WrongAnswerFeedback(
    val userAnswerText: String,
    val correctAnswerText: String,
    val diagnosisTitle: String,
    val diagnosisDetail: String,
    val steps: List<ExplanationStep>,
    val visualAid: VisualAidData
)

enum class MasteryLevel(val label: String) {
    NOT_STARTED("New"),
    LEARNING("Learning"),
    PRACTICING("Practicing"),
    MASTERED("Mastered")
}

data class SkillMastery(
    val skill: MathSkill,
    val grade: GradeLevel,
    val totalAttempts: Int,
    val correctAttempts: Int,
    val recentAccuracy: Float, // 0f..1f
    val masteryScore: Float,   // 0f..1f
    val level: MasteryLevel
)

data class DailyPracticeStat(
    val dateIso: String,
    val dayLabel: String,
    val minutes: Int,
    val problemsSolved: Int
)

data class WeakSpotRecommendation(
    val skill: MathSkill,
    val grade: GradeLevel,
    val reason: String,
    val accuracyPercent: Int,
    val attempts: Int
)

data class NumberBuilderPuzzle(
    val id: String,
    val skill: MathSkill,
    val grade: GradeLevel,
    val displayEquation: String, // e.g., "8 + [ ? ] = 15"
    val missingValue: Int,
    val fullEquation: String,    // e.g., "8 + 7 = 15"
    val hint: String,
    val allowsNegative: Boolean = false
)

data class LearnLessonStep(
    val title: String,
    val body: String,
    val highlightEquation: String,
    val visualAid: VisualAidData,
    val tip: String
)

data class LearnLesson(
    val skill: MathSkill,
    val grade: GradeLevel,
    val title: String,
    val subtitle: String,
    val steps: List<LearnLessonStep>,
    val practiceProblem: MathProblem
)

data class StickerReward(
    val id: String,
    val emoji: String,
    val name: String,
    val starsRequired: Int
)

object StickerCatalog {
    val all: List<StickerReward> = listOf(
        StickerReward("star_cadet", "🌟", "Star Cadet", 5),
        StickerReward("happy_fox", "🦊", "Clever Fox", 15),
        StickerReward("rocket_ace", "🚀", "Rocket Ace", 30),
        StickerReward("dino_math", "🦖", "Math Dino", 50),
        StickerReward("unicorn_spark", "🦄", "Sparkle Uni", 75),
        StickerReward("trophy_champ", "🏆", "Math Champ", 100),
        StickerReward("galaxy_owl", "🦉", "Wise Owl", 150),
        StickerReward("crown_master", "👑", "mathPro King", 200)
    )
}

data class AvatarOption(val id: String, val emoji: String, val label: String)

data class AvatarProfile(
    val name: String = "Math Racer",
    val characterId: String = "fox",
    val accessoryId: String = "none",
    val colorId: String = "indigo",
    val carId: String = "f1"
) {
    val characterEmoji: String
        get() = AvatarCatalog.characters.firstOrNull { it.id == characterId }?.emoji ?: "🦊"

    val accessoryEmoji: String
        get() = AvatarCatalog.accessories.firstOrNull { it.id == accessoryId }?.emoji ?: ""

    val carEmoji: String
        get() = AvatarCatalog.cars.firstOrNull { it.id == carId }?.emoji ?: "🏎️"

    val carName: String
        get() = AvatarCatalog.cars.firstOrNull { it.id == carId }?.label ?: "F1 Racer"
}

object AvatarCatalog {
    val characters: List<AvatarOption> = listOf(
        AvatarOption("fox", "🦊", "Fox"),
        AvatarOption("dino", "🦖", "Dino"),
        AvatarOption("cat", "🐱", "Cat"),
        AvatarOption("bot", "🤖", "Bot"),
        AvatarOption("uni", "🦄", "Unicorn"),
        AvatarOption("panda", "🐼", "Panda"),
        AvatarOption("lion", "🦁", "Lion"),
        AvatarOption("frog", "🐸", "Frog")
    )

    val accessories: List<AvatarOption> = listOf(
        AvatarOption("none", "✨", "None"),
        AvatarOption("crown", "👑", "Crown"),
        AvatarOption("cap", "🧢", "Cap"),
        AvatarOption("hat", "🎩", "Top Hat"),
        AvatarOption("shades", "🕶️", "Shades"),
        AvatarOption("star", "⭐", "Star")
    )

    val cars: List<AvatarOption> = listOf(
        AvatarOption("f1", "🏎️", "F1 Racer"),
        AvatarOption("coupe", "🚗", "Turbo Car"),
        AvatarOption("jeep", "🚙", "Off-Roader"),
        AvatarOption("rocket", "🚀", "Rocket"),
        AvatarOption("ufo", "🛸", "Hover Pod"),
        AvatarOption("fire", "🚒", "Fire Rig")
    )

    val colorIds: List<Pair<String, Long>> = listOf(
        "indigo" to 0xFF5B4CFF,
        "coral" to 0xFFFF5A7E,
        "emerald" to 0xFF14B881,
        "sky" to 0xFF1E96FF,
        "orange" to 0xFFFF7A2F,
        "purple" to 0xFF8B5CF6
    )

    fun colorLongFor(id: String): Long =
        colorIds.firstOrNull { it.first == id }?.second ?: 0xFF5B4CFF
}
