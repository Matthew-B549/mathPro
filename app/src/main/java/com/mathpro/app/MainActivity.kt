package com.mathpro.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mathpro.app.ui.AppTab
import com.mathpro.app.ui.MathProViewModel
import com.mathpro.app.ui.components.AvatarBadge
import com.mathpro.app.ui.components.AvatarEditorDialog
import com.mathpro.app.ui.components.SettingsDialog
import com.mathpro.app.ui.screens.DashboardScreen
import com.mathpro.app.ui.screens.HomeScreen
import com.mathpro.app.ui.screens.LearnScreen
import com.mathpro.app.ui.screens.PlayMode
import com.mathpro.app.ui.screens.PlayScreen
import com.mathpro.app.ui.screens.QuizScreen
import com.mathpro.app.ui.theme.MathProColors
import com.mathpro.app.ui.theme.MathProTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MathProTheme {
                MathProApp()
            }
        }
    }
}

private fun iconForTab(tab: AppTab): ImageVector = when (tab) {
    AppTab.HOME -> Icons.Rounded.Home
    AppTab.LEARN -> Icons.AutoMirrored.Rounded.MenuBook
    AppTab.PLAY -> Icons.Rounded.RocketLaunch
    AppTab.QUIZ -> Icons.Rounded.EditNote
    AppTab.DASHBOARD -> Icons.Rounded.BarChart
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MathProApp(vm: MathProViewModel = viewModel()) {
    val state by vm.uiState.collectAsState()
    var showSettings by remember { mutableStateOf(false) }
    var showAvatarEditor by remember { mutableStateOf(false) }
    var pendingPlayMode by remember { mutableStateOf(PlayMode.HUB) }
    val isTablet = LocalConfiguration.current.screenWidthDp >= 600

    Scaffold(
        containerColor = MathProColors.Background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White,
                    titleContentColor = MathProColors.TextPrimary
                ),
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AvatarBadge(
                            avatar = state.avatar,
                            size = 34.dp,
                            onClick = { showAvatarEditor = true }
                        )
                        Text(
                            text = "mathPro",
                            fontSize = 21.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MathProColors.Primary
                        )
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { showSettings = true },
                            shape = RoundedCornerShape(12.dp),
                            color = MathProColors.PrimaryLight
                        ) {
                            Text(
                                text = state.selectedGrade.displayName,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MathProColors.Primary,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { vm.toggleSoundMuted() }) {
                        Icon(
                            imageVector = if (state.isSoundMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = if (state.isSoundMuted) "Unmute Sound" else "Mute Sound",
                            tint = if (state.isSoundMuted) MathProColors.TextSecondary else MathProColors.Primary
                        )
                    }
                    IconButton(onClick = { showSettings = true }) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "Settings",
                            tint = MathProColors.TextPrimary
                        )
                    }
                }
            )
        },
        bottomBar = {
            if (!isTablet) {
                NavigationBar(containerColor = Color.White) {
                    AppTab.entries.forEach { tab ->
                        val selected = state.currentTab == tab
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                if (tab == AppTab.PLAY) pendingPlayMode = PlayMode.HUB
                                vm.selectTab(tab)
                            },
                            icon = { Icon(iconForTab(tab), contentDescription = tab.label) },
                            label = {
                                Text(
                                    text = tab.label,
                                    fontSize = 11.sp,
                                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MathProColors.Primary,
                                selectedTextColor = MathProColors.Primary,
                                indicatorColor = MathProColors.PrimaryLight
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (isTablet) {
                NavigationRail(
                    containerColor = Color.White,
                    modifier = Modifier.fillMaxHeight()
                ) {
                    AppTab.entries.forEach { tab ->
                        val selected = state.currentTab == tab
                        NavigationRailItem(
                            selected = selected,
                            onClick = {
                                if (tab == AppTab.PLAY) pendingPlayMode = PlayMode.HUB
                                vm.selectTab(tab)
                            },
                            icon = { Icon(iconForTab(tab), contentDescription = tab.label) },
                            label = {
                                Text(
                                    text = tab.label,
                                    fontSize = 12.sp,
                                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium
                                )
                            },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = MathProColors.Primary,
                                selectedTextColor = MathProColors.Primary,
                                indicatorColor = MathProColors.PrimaryLight
                            )
                        )
                    }
                }
            }

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 880.dp)
                ) {
                    when (state.currentTab) {
                        AppTab.HOME -> HomeScreen(
                            state = state,
                            onSelectGrade = vm::selectGrade,
                            onSelectSkill = vm::selectSkill,
                            onToggleMixedSkill = vm::toggleMixedSkill,
                            onLaunchMode = { tab ->
                                pendingPlayMode = PlayMode.HUB
                                vm.jumpToMode(tab)
                            },
                            onLaunchQuickGame = { game ->
                                pendingPlayMode = game
                                vm.jumpToMode(AppTab.PLAY)
                            },
                            onOpenAvatarEditor = { showAvatarEditor = true }
                        )

                        AppTab.LEARN -> LearnScreen(
                            selectedSkill = state.selectedSkill,
                            selectedGrade = state.selectedGrade,
                            sessionTriggerId = state.sessionTriggerId,
                            sound = vm.sound,
                            onSelectSkill = vm::selectSkill,
                            onRecordPracticeAttempt = vm::recordAttempt,
                            onRecordStudyTime = vm::recordStudyTime,
                            onJumpToMode = { tab ->
                                pendingPlayMode = PlayMode.HUB
                                vm.jumpToMode(tab)
                            }
                        )

                        AppTab.PLAY -> PlayScreen(
                            selectedSkill = state.selectedSkill,
                            selectedGrade = state.selectedGrade,
                            mixedSkills = state.mixedSkills,
                            isRelaxedMode = state.isRelaxedMode,
                            totalStars = state.totalStars,
                            avatar = state.avatar,
                            sessionTriggerId = state.sessionTriggerId,
                            initialGame = pendingPlayMode,
                            sound = vm.sound,
                            onSelectSkill = vm::selectSkill,
                            onSetRelaxedMode = vm::setRelaxedMode,
                            onOpenAvatarEditor = { showAvatarEditor = true },
                            onRecordAttempt = vm::recordAttempt
                        )

                        AppTab.QUIZ -> QuizScreen(
                            selectedSkill = state.selectedSkill,
                            selectedGrade = state.selectedGrade,
                            mixedSkills = state.mixedSkills,
                            quizLength = state.quizLength,
                            sessionTriggerId = state.sessionTriggerId,
                            sound = vm.sound,
                            onSelectSkill = vm::selectSkill,
                            onSetQuizLength = vm::setQuizLength,
                            onRecordAttempt = vm::recordAttempt,
                            onJumpToMode = { tab -> vm.jumpToMode(tab) }
                        )

                        AppTab.DASHBOARD -> DashboardScreen(
                            state = state,
                            onSelectDashboardGrade = vm::selectDashboardGrade,
                            onJumpToSkill = { tab, skill, grade -> vm.jumpToMode(tab, skill, grade) }
                        )
                    }
                }
            }
        }
    }

    if (showAvatarEditor) {
        AvatarEditorDialog(
            current = state.avatar,
            onSave = vm::updateAvatar,
            onDismiss = { showAvatarEditor = false }
        )
    }

    if (showSettings) {
        SettingsDialog(
            selectedGrade = state.selectedGrade,
            isSoundMuted = state.isSoundMuted,
            isRelaxedMode = state.isRelaxedMode,
            quizLength = state.quizLength,
            onSelectGrade = vm::selectGrade,
            onToggleMute = vm::toggleSoundMuted,
            onSetRelaxed = vm::setRelaxedMode,
            onSetQuizLength = vm::setQuizLength,
            onResetProgress = vm::resetAllProgress,
            onDismiss = { showSettings = false }
        )
    }
}
