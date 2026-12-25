package com.mathpro.app.data

import android.content.Context
import com.mathpro.app.model.GradeLevel
import com.mathpro.app.model.MathSkill

class MathProPrefs(context: Context) {
    private val prefs = context.getSharedPreferences("mathpro_prefs", Context.MODE_PRIVATE)

    var selectedGrade: GradeLevel
        get() = GradeLevel.fromIndex(prefs.getInt(KEY_GRADE, GradeLevel.GRADE_1.index))
        set(value) = prefs.edit().putInt(KEY_GRADE, value.index).apply()

    var selectedSkill: MathSkill
        get() = MathSkill.fromId(prefs.getString(KEY_SKILL, MathSkill.ADDITION.id) ?: MathSkill.ADDITION.id)
        set(value) = prefs.edit().putString(KEY_SKILL, value.id).apply()

    var isSoundMuted: Boolean
        get() = prefs.getBoolean(KEY_MUTED, false)
        set(value) = prefs.edit().putBoolean(KEY_MUTED, value).apply()

    var isRelaxedMode: Boolean
        get() = prefs.getBoolean(KEY_RELAXED, true)
        set(value) = prefs.edit().putBoolean(KEY_RELAXED, value).apply()

    var quizLength: Int
        get() = prefs.getInt(KEY_QUIZ_LENGTH, 10)
        set(value) = prefs.edit().putInt(KEY_QUIZ_LENGTH, value).apply()

    var totalStars: Int
        get() = prefs.getInt(KEY_STARS, 0)
        set(value) = prefs.edit().putInt(KEY_STARS, value).apply()

    var mixedSkills: Set<MathSkill>
        get() {
            val raw = prefs.getStringSet(KEY_MIXED_SKILLS, null)
            if (raw.isNullOrEmpty()) return MathSkill.coreSkills.toSet()
            return raw.map { MathSkill.fromId(it) }.filter { it != MathSkill.MIXED }.toSet()
                .ifEmpty { MathSkill.coreSkills.toSet() }
        }
        set(value) {
            val clean = value.filter { it != MathSkill.MIXED }.map { it.id }.toSet()
            prefs.edit().putStringSet(KEY_MIXED_SKILLS, clean).apply()
        }

    fun resetStars() {
        prefs.edit().putInt(KEY_STARS, 0).apply()
    }

    companion object {
        private const val KEY_GRADE = "selected_grade"
        private const val KEY_SKILL = "selected_skill"
        private const val KEY_MUTED = "sound_muted"
        private const val KEY_RELAXED = "relaxed_mode"
        private const val KEY_QUIZ_LENGTH = "quiz_length"
        private const val KEY_STARS = "total_stars"
        private const val KEY_MIXED_SKILLS = "mixed_skills"
    }
}
