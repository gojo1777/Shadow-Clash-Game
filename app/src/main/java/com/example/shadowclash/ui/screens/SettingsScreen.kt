package com.example.shadowclash.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shadowclash.model.CombatModifier
import com.example.shadowclash.model.GameDifficulty
import com.example.shadowclash.ui.theme.*
import com.example.shadowclash.viewmodel.GameViewModel
import com.example.shadowclash.viewmodel.ScreenState

@Composable
fun SettingsScreen(
    viewModel: GameViewModel,
    modifier: Modifier = Modifier
) {
    val difficulty by viewModel.selectedDifficulty.collectAsState()
    val modifierChoice by viewModel.activeCombatModifier.collectAsState()
    val autoLock by viewModel.isAutoLockOn.collectAsState()
    val cameraAssist by viewModel.isCameraAssistOn.collectAsState()
    val haptics by viewModel.isHapticsOn.collectAsState()
    val sfx by viewModel.isSfxOn.collectAsState()
    val music by viewModel.isMusicOn.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ShadowBlack)
            .padding(16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { viewModel.navigateTo(ScreenState.MAIN_MENU) },
                modifier = Modifier.testTag("settings_back_button")
            ) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextPrimary)
            }
            Spacer(modifier = Modifier.width(6.dp))
            Column {
                Text(
                    text = "SETTINGS & ASSIST",
                    style = MaterialTheme.typography.titleLarge,
                    color = ShadowGold,
                    fontWeight = FontWeight.Black
                )
                Text(
                    text = "Combat rules & audio config",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            // Difficulty Section
            item {
                SectionHeader("DIFFICULTY")
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, ShadowBorder, RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(containerColor = ShadowDark)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        GameDifficulty.values().forEach { diff ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (difficulty == diff) ShadowPurpleDark else ShadowSurface)
                                    .clickable { viewModel.selectedDifficulty.value = diff }
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                                    .testTag("difficulty_${diff.name.lowercase()}"),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = diff.displayName,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = if (difficulty == diff) ShadowGold else TextPrimary
                                    )
                                    Text(
                                        text = "Parry Window: ${diff.parryWindowMs}ms • Enemy Dmg: x${diff.enemyDamageMultiplier}",
                                        fontSize = 11.sp,
                                        color = TextSecondary
                                    )
                                }
                                RadioButton(
                                    selected = difficulty == diff,
                                    onClick = { viewModel.selectedDifficulty.value = diff },
                                    colors = RadioButtonDefaults.colors(selectedColor = ShadowGold)
                                )
                            }
                        }
                    }
                }
            }

            // Combat Assist Section
            item {
                SectionHeader("COMBAT ASSIST")
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, ShadowBorder, RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(containerColor = ShadowDark)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        ToggleRow(
                            label = "Auto-Lock Target",
                            desc = "Automatically tracks closest enemy in combat range",
                            checked = autoLock,
                            onCheckedChange = { viewModel.isAutoLockOn.value = it },
                            testTag = "toggle_autolock"
                        )
                        Divider(color = ShadowBorder)
                        ToggleRow(
                            label = "Dynamic Camera Assist",
                            desc = "Frames midpoint between player and target",
                            checked = cameraAssist,
                            onCheckedChange = { viewModel.isCameraAssistOn.value = it },
                            testTag = "toggle_camera_assist"
                        )
                    }
                }
            }

            // Audio & Haptics Section
            item {
                SectionHeader("AUDIO & HAPTICS")
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, ShadowBorder, RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(containerColor = ShadowDark)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        ToggleRow(
                            label = "Combat SFX Tones",
                            desc = "Sword slashes, metallic clashing parries, heavy hits",
                            checked = sfx,
                            onCheckedChange = {
                                viewModel.isSfxOn.value = it
                                viewModel.soundManager.isSfxEnabled = it
                            },
                            testTag = "toggle_sfx"
                        )
                        Divider(color = ShadowBorder)
                        ToggleRow(
                            label = "Dynamic Battle Rhythm",
                            desc = "Procedural combat synthesizer pulse",
                            checked = music,
                            onCheckedChange = {
                                viewModel.isMusicOn.value = it
                                viewModel.soundManager.isMusicEnabled = it
                            },
                            testTag = "toggle_music"
                        )
                        Divider(color = ShadowBorder)
                        ToggleRow(
                            label = "Haptic Vibration Feedback",
                            desc = "Vibrate device on hits, crits, and parries",
                            checked = haptics,
                            onCheckedChange = { viewModel.isHapticsOn.value = it },
                            testTag = "toggle_haptics"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        fontSize = 11.sp,
        fontWeight = FontWeight.Black,
        color = ShadowPurpleLight,
        letterSpacing = 1.sp,
        modifier = Modifier.padding(start = 4.dp, bottom = 4.dp)
    )
}

@Composable
private fun ToggleRow(
    label: String,
    desc: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String = ""
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = label, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = TextPrimary)
            Text(text = desc, fontSize = 11.sp, color = TextSecondary)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = ShadowGold,
                checkedTrackColor = ShadowPurpleDark
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}
