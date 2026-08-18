package com.example.shadowclash.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shadowclash.model.MissionResult
import com.example.shadowclash.ui.components.ArenaCanvasView
import com.example.shadowclash.ui.components.CombatHudOverlay
import com.example.shadowclash.ui.theme.*
import com.example.shadowclash.viewmodel.GameViewModel
import com.example.shadowclash.viewmodel.ScreenState

@Composable
fun CombatArenaScreen(
    viewModel: GameViewModel,
    modifier: Modifier = Modifier
) {
    val isPaused by viewModel.isPaused.collectAsState()
    val battleResult by viewModel.battleResult.collectAsState()
    val currentMission by viewModel.currentMission.collectAsState()
    val textMeasurer = rememberTextMeasurer()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ShadowBlack)
    ) {
        // 1. 3D Combat Arena Canvas
        ArenaCanvasView(
            combatEngine = viewModel.combatEngine,
            textMeasurer = textMeasurer,
            modifier = Modifier.fillMaxSize()
        )

        // 2. Mobile Combat HUD
        CombatHudOverlay(
            combatEngine = viewModel.combatEngine,
            onJoystickMove = { jx, jy ->
                viewModel.combatEngine.handleMovementInput(jx, jy)
            },
            onPauseClick = { viewModel.togglePause() },
            modifier = Modifier.fillMaxSize()
        )

        // 3. Pause Overlay
        if (isPaused && battleResult == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xCC09090D)),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier
                        .width(300.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .border(1.5.dp, ShadowPurple, RoundedCornerShape(16.dp)),
                    colors = CardDefaults.cardColors(containerColor = ShadowDark)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "GAME PAUSED",
                            style = MaterialTheme.typography.titleLarge,
                            color = ShadowGold,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            text = currentMission.title,
                            fontSize = 13.sp,
                            color = TextSecondary
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Button(
                            onClick = { viewModel.togglePause() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("resume_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = ShadowPurple)
                        ) {
                            Text("RESUME", fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = {
                                viewModel.startMission(currentMission)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("restart_button")
                        ) {
                            Text("RESTART", color = TextPrimary)
                        }

                        TextButton(
                            onClick = { viewModel.navigateTo(ScreenState.MAIN_MENU) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("quit_button")
                        ) {
                            Text("EXIT TO MENU", color = ShadowCrimson)
                        }
                    }
                }
            }
        }

        // 4. Battle Result Modal
        battleResult?.let { result ->
            BattleResultDialog(
                result = result,
                missionTitle = currentMission.title,
                onRetry = { viewModel.startMission(currentMission) },
                onContinue = { viewModel.navigateTo(ScreenState.STORY_CHAPTERS) },
                onMenu = { viewModel.navigateTo(ScreenState.MAIN_MENU) }
            )
        }
    }
}

@Composable
private fun BattleResultDialog(
    result: MissionResult,
    missionTitle: String,
    onRetry: () -> Unit,
    onContinue: () -> Unit,
    onMenu: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xEE09090D)),
        contentAlignment = Alignment.Center
    ) {
        AnimatedVisibility(
            visible = true,
            enter = fadeIn() + scaleIn()
        ) {
            Card(
                modifier = Modifier
                    .width(330.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .border(
                        2.dp,
                        if (result.isVictory) ShadowGold else ShadowCrimson,
                        RoundedCornerShape(18.dp)
                    ),
                colors = CardDefaults.cardColors(containerColor = ShadowDark)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = if (result.isVictory) "VICTORY" else "DEFEAT",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        color = if (result.isVictory) ShadowGold else ShadowCrimson,
                        letterSpacing = 1.sp
                    )

                    Text(
                        text = missionTitle,
                        fontSize = 12.sp,
                        color = TextSecondary
                    )

                    // Stars
                    if (result.isVictory) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(vertical = 4.dp)
                        ) {
                            for (i in 1..5) {
                                Icon(
                                    imageVector = if (i <= result.stars) Icons.Default.Star else Icons.Default.StarBorder,
                                    contentDescription = "Star $i",
                                    tint = if (i <= result.stars) ShadowGold else Color(0xFF52525B),
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                    }

                    Divider(color = ShadowBorder, thickness = 1.dp)

                    // Stats Breakdown
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        StatRow("Time Elapsed", "${result.timeElapsedSec}s")
                        StatRow("Highest Combo", "x${result.highestCombo}")
                        StatRow("Parries Executed", "${result.parryCount}")
                        StatRow("Damage Taken", "${result.damageTaken.toInt()}")
                        StatRow("Score", "${result.score}")
                    }

                    // Rewards Box
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF1F1D2B))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.MonetizationOn, "Gold", tint = ShadowGold, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("+${result.goldEarned} Gold", color = ShadowGold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Bolt, "EXP", tint = ShadowCyan, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("+${result.expEarned} EXP", color = ShadowCyan, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // Buttons
                    if (result.isVictory) {
                        Button(
                            onClick = onContinue,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("continue_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = ShadowPurple)
                        ) {
                            Text("CONTINUE", fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Button(
                            onClick = onRetry,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("retry_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = ShadowCrimson)
                        ) {
                            Text("TRY AGAIN", fontWeight = FontWeight.Bold)
                        }
                    }

                    TextButton(
                        onClick = onMenu,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("result_menu_button")
                    ) {
                        Text("RETURN TO MENU", color = TextSecondary, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun StatRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontSize = 12.sp, color = TextSecondary)
        Text(text = value, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
    }
}
