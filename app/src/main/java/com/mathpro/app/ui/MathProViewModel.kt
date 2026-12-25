package com.mathpro.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.mathpro.app.data.MathProDatabase
import com.mathpro.app.data.MathProPrefs
import com.mathpro.app.data.SoundManager
import com.mathpro.app.engine.MasteryCalculator
import com.mathpro.app.model.AvatarProfile
import com.mathpro.app.model.DailyPracticeStat
import com.mathpro.app.model.GradeLevel
import com.mathpro.app.model.MathSkill
import com.mathpro.app.model.SkillMastery
import com.mathpro.app.model.StickerCatalog
import com.mathpro.app.model.StickerReward
import com.mathpro.app.model.WeakSpotRecommendation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class AppTab(val label: String) {
    HOME("Home"),
    LEARN("Learn"),
    PLAY("Play"),
    QUIZ("Quiz"),
    DASHBOARD("Progress")
}

data class MathProUiState(
    val currentTab: AppTab = AppTab.HOME,
    val selectedGrade: GradeLevel = GradeLevel.GRADE_1,
    val selectedSkill: MathSkill = MathSkill.ADDITION,
    val mixedSkills: Set<MathSkill> = MathSkill.coreSkills.toSet(),
    val isSoundMuted: Boolean = false,
    val isRelaxedMode: Boolean = true,
    val quizLength: Int = 10,
    val totalStars: Int = 0,
    val streakDays: Int = 0,
    val todayMinutes: Int = 0,
    val totalProblemsSolved: Int = 0,
    val last7Days: List<DailyPracticeStat> = emptyList(),
    val dashboardGrade: GradeLevel = GradeLevel.GRADE_1,
    val skillMasteries: List<SkillMastery> = emptyList(),
    val weakSpots: List<WeakSpotRecommendation> = emptyList(),
    val avatar: AvatarProfile = AvatarProfile(),
    val sessionTriggerId: Int = 0 // increments to reset/start a mode when jumped from Home/Dashboard
) {
    val unlockedStickers: List<StickerReward>
        get() = StickerCatalog.all.filter { totalStars >= it.starsRequired }

    val playerLevel: Int
        get() = (totalStars / 15) + 1

    val levelProgress: Float
        get() = (totalStars % 15) / 15f
}

class MathProViewModel(application: Application) : AndroidViewModel(application) {
    private val db = MathProDatabase(application)
    private val prefs = MathProPrefs(application)
    val sound = SoundManager { _uiState.value.isSoundMuted }

    private val _uiState = MutableStateFlow(
        MathProUiState(
            selectedGrade = prefs.selectedGrade,
            selectedSkill = prefs.selectedSkill,
            mixedSkills = prefs.mixedSkills,
            isSoundMuted = prefs.isSoundMuted,
            isRelaxedMode = prefs.isRelaxedMode,
            quizLength = prefs.quizLength,
            totalStars = prefs.totalStars,
            dashboardGrade = prefs.selectedGrade,
            avatar = prefs.avatarProfile
        )
    )
    val uiState: StateFlow<MathProUiState> = _uiState.asStateFlow()

    init {
        refreshDashboard()
    }

    fun selectTab(tab: AppTab) {
        sound.playTap()
        _uiState.update { it.copy(currentTab = tab) }
        if (tab == AppTab.DASHBOARD || tab == AppTab.HOME) {
            refreshDashboard()
        }
    }

    fun selectGrade(grade: GradeLevel) {
        sound.playTap()
        prefs.selectedGrade = grade
        _uiState.update { it.copy(selectedGrade = grade, dashboardGrade = grade) }
        refreshDashboard()
    }

    fun selectDashboardGrade(grade: GradeLevel) {
        sound.playTap()
        _uiState.update { it.copy(dashboardGrade = grade) }
        refreshDashboard()
    }

    fun selectSkill(skill: MathSkill) {
        sound.playTap()
        prefs.selectedSkill = skill
        _uiState.update { it.copy(selectedSkill = skill) }
    }

    fun toggleMixedSkill(skill: MathSkill) {
        if (skill == MathSkill.MIXED) return
        sound.playTap()
        _uiState.update { current ->
            val next = current.mixedSkills.toMutableSet()
            if (next.contains(skill)) {
                if (next.size > 1) next.remove(skill)
            } else {
                next.add(skill)
            }
            prefs.mixedSkills = next
            current.copy(mixedSkills = next)
        }
    }

    fun toggleSoundMuted() {
        val next = !_uiState.value.isSoundMuted
        prefs.isSoundMuted = next
        _uiState.update { it.copy(isSoundMuted = next) }
        if (!next) sound.playTap()
    }

    fun setRelaxedMode(relaxed: Boolean) {
        sound.playTap()
        prefs.isRelaxedMode = relaxed
        _uiState.update { it.copy(isRelaxedMode = relaxed) }
    }

    fun setQuizLength(length: Int) {
        sound.playTap()
        prefs.quizLength = length
        _uiState.update { it.copy(quizLength = length) }
    }

    fun updateAvatar(profile: AvatarProfile) {
        sound.playCelebration()
        prefs.avatarProfile = profile
        _uiState.update { it.copy(avatar = profile) }
    }

    fun jumpToMode(tab: AppTab, skill: MathSkill? = null, grade: GradeLevel? = null) {
        sound.playTap()
        val nextSkill = skill ?: _uiState.value.selectedSkill
        val nextGrade = grade ?: _uiState.value.selectedGrade
        prefs.selectedSkill = nextSkill
        prefs.selectedGrade = nextGrade
        _uiState.update {
            it.copy(
                currentTab = tab,
                selectedSkill = nextSkill,
                selectedGrade = nextGrade,
                dashboardGrade = nextGrade,
                sessionTriggerId = it.sessionTriggerId + 1
            )
        }
        refreshDashboard()
    }

    fun recordAttempt(
        skill: MathSkill,
        grade: GradeLevel,
        isCorrect: Boolean,
        elapsedSeconds: Int = 12,
        starsEarned: Int = if (isCorrect) 1 else 0
    ) {
        db.recordAttempt(skill, grade, isCorrect, elapsedSeconds)
        if (starsEarned > 0) {
            val updatedStars = _uiState.value.totalStars + starsEarned
            prefs.totalStars = updatedStars
            _uiState.update { it.copy(totalStars = updatedStars) }
        }
        refreshDashboard()
    }

    fun recordStudyTime(seconds: Int, bonusStars: Int = 0) {
        db.recordStudySeconds(seconds)
        if (bonusStars > 0) {
            val updatedStars = _uiState.value.totalStars + bonusStars
            prefs.totalStars = updatedStars
            _uiState.update { it.copy(totalStars = updatedStars) }
        }
        refreshDashboard()
    }

    fun resetAllProgress() {
        db.clearAllProgress()
        prefs.resetStars()
        _uiState.update { it.copy(totalStars = 0) }
        refreshDashboard()
    }

    fun refreshDashboard() {
        val dashGrade = _uiState.value.dashboardGrade
        val attempts = db.getAttemptsForGrade(dashGrade)
        val masteries = MathSkill.coreSkills.map { skill ->
            MasteryCalculator.calculateSkillMastery(skill, dashGrade, attempts)
        }
        val weakSpots = MasteryCalculator.calculateWeakSpots(dashGrade, masteries)
        val last7 = db.getLast7DaysStats()
        val todayMins = last7.lastOrNull()?.minutes ?: 0
        val streak = db.getCurrentStreakDays()
        val totalSolved = db.getTotalProblemsSolved()

        _uiState.update {
            it.copy(
                last7Days = last7,
                todayMinutes = todayMins,
                streakDays = streak,
                totalProblemsSolved = totalSolved,
                skillMasteries = masteries,
                weakSpots = weakSpots
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        db.close()
    }
}
