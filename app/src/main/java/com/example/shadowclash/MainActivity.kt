package com.example.shadowclash

import android.content.Context
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.example.shadowclash.ui.screens.*
import com.example.shadowclash.ui.theme.ShadowBlack
import com.example.shadowclash.ui.theme.ShadowClashTheme
import com.example.shadowclash.viewmodel.GameViewModel
import com.example.shadowclash.viewmodel.ScreenState

class MainActivity : ComponentActivity() {
    private val viewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vibratorManager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }

        viewModel.combatEngine.onHapticImpact = { isHeavy ->
            if (viewModel.isHapticsOn.value && vibrator != null && vibrator.hasVibrator()) {
                try {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        val duration = if (isHeavy) 70L else 35L
                        val amplitude = if (isHeavy) VibrationEffect.DEFAULT_AMPLITUDE else 120
                        vibrator.vibrate(VibrationEffect.createOneShot(duration, amplitude))
                    } else {
                        @Suppress("DEPRECATION")
                        vibrator.vibrate(if (isHeavy) 60L else 30L)
                    }
                } catch (_: Exception) {}
            }
        }

        setContent {
            ShadowClashTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = ShadowBlack
                ) {
                    ShadowClashApp(viewModel = viewModel)
                }
            }
        }
    }

    override fun onPause() {
        super.onPause()
        viewModel.soundManager.stopCombatMusic()
    }
}

@Composable
fun ShadowClashApp(viewModel: GameViewModel) {
    val screenState by viewModel.screenState.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
    ) {
        when (screenState) {
            ScreenState.MAIN_MENU -> MainMenuScreen(viewModel = viewModel)
            ScreenState.STORY_CHAPTERS -> StoryChapterScreen(viewModel = viewModel)
            ScreenState.COMBAT_ARENA, ScreenState.BATTLE_RESULT -> CombatArenaScreen(viewModel = viewModel)
            ScreenState.SKILL_TREE -> SkillTreeScreen(viewModel = viewModel)
            ScreenState.ARMORY -> ArmoryScreen(viewModel = viewModel)
            ScreenState.SETTINGS -> SettingsScreen(viewModel = viewModel)
            ScreenState.TRAINING_DOJO -> CombatArenaScreen(viewModel = viewModel)
            ScreenState.DAILY_CHALLENGES -> CombatArenaScreen(viewModel = viewModel)
        }
    }
}
