package com.example.shadowclash.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shadowclash.engine.CombatEngine
import com.example.shadowclash.model.EnemyAIState
import com.example.shadowclash.ui.theme.*

@Composable
fun CombatHudOverlay(
    combatEngine: CombatEngine,
    onJoystickMove: (x: Float, y: Float) -> Unit,
    onPauseClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val player = combatEngine.player
    val lockedEnemy = combatEngine.lockedTargetEnemy ?: combatEngine.enemies.firstOrNull { it.hp > 0 }

    // Check if any enemy is currently telegraphing an attack
    val isAnyEnemyTelegraphing = combatEngine.enemies.any { it.hp > 0 && it.state == EnemyAIState.TELEGRAPHING }

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(12.dp)
    ) {
        // TOP BAR: Player Stats & Enemy Target
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            // TOP LEFT: Player Status Frame
            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xCC111118))
                    .border(1.dp, ShadowBorder, RoundedCornerShape(12.dp))
                    .padding(8.dp)
                    .width(170.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(ShadowPurpleDark)
                            .border(1.5.dp, ShadowGold, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("K", fontWeight = FontWeight.Black, color = ShadowGold, fontSize = 14.sp)
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Text("KAIRO", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = TextPrimary)
                        Text(
                            text = "HP: ${player.hp.toInt()} / ${player.maxHp.toInt()}",
                            fontSize = 9.sp,
                            color = TextSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // HP Bar
                val hpRatio = (player.hp / player.maxHp).coerceIn(0f, 1f)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFF27272A))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(hpRatio)
                            .fillMaxHeight()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(ShadowCrimson, ShadowHealthGreen)
                                )
                            )
                    )
                }

                Spacer(modifier = Modifier.height(3.dp))

                // Stamina Bar
                val staminaRatio = (player.stamina / player.maxStamina).coerceIn(0f, 1f)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(Color(0xFF27272A))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(staminaRatio)
                            .fillMaxHeight()
                            .background(ShadowStaminaGreen)
                    )
                }

                Spacer(modifier = Modifier.height(3.dp))

                // Shadow Energy Bar
                val energyRatio = (player.shadowEnergy / player.maxShadowEnergy).coerceIn(0f, 1f)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(Color(0xFF27272A))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(energyRatio)
                            .fillMaxHeight()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(ShadowPurple, ShadowGold)
                                )
                            )
                    )
                }
            }

            // TOP CENTER: Boss / Locked Enemy Bar
            if (lockedEnemy != null && lockedEnemy.hp > 0) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xCC111118))
                        .border(1.dp, if (lockedEnemy.type.isBoss) ShadowCrimson else ShadowBorder, RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (lockedEnemy.type.isBoss) {
                            Text(
                                text = "BOSS ",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                color = ShadowCrimson
                            )
                        }
                        Text(
                            text = lockedEnemy.type.displayName,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        if (lockedEnemy.type.isBoss && lockedEnemy.phase > 1) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "• PHASE ${lockedEnemy.phase}",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Black,
                                color = ShadowGold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(3.dp))

                    val enemyHpRatio = (lockedEnemy.hp / lockedEnemy.maxHp).coerceIn(0f, 1f)
                    Box(
                        modifier = Modifier
                            .width(140.dp)
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(Color(0xFF27272A))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(enemyHpRatio)
                                .fillMaxHeight()
                                .background(if (lockedEnemy.type.isBoss) ShadowCrimson else ShadowGold)
                        )
                    }
                }
            }

            // TOP RIGHT: Pause Button & Controls
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onPauseClick,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color(0xCC181824))
                        .border(1.dp, ShadowBorder, CircleShape)
                        .testTag("pause_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Pause,
                        contentDescription = "Pause Game",
                        tint = TextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // COMBO MULTIPLIER (Right edge)
        AnimatedVisibility(
            visible = player.comboCount > 1,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 8.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.End,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xAA11111A))
                    .border(1.dp, ShadowPurple, RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "COMBO x${player.comboCount}",
                    fontWeight = FontWeight.Black,
                    fontSize = 16.sp,
                    color = ShadowGold
                )
                Text(
                    text = "RANK ${player.comboRank}",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp,
                    color = ShadowPurpleLight
                )
            }
        }

        // TELEGRAPH WARNING BANNER (Center Top Alert)
        AnimatedVisibility(
            visible = isAnyEnemyTelegraphing,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 60.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(ShadowCrimson.copy(alpha = 0.85f))
                    .padding(horizontal = 14.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "⚠ PARRY / DODGE NOW! ⚠",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )
            }
        }

        // BOTTOM CONTROLS: Left Joystick & Right Combat Buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            // Virtual Joystick
            VirtualJoystick(
                onMove = onJoystickMove,
                modifier = Modifier.padding(bottom = 8.dp, start = 8.dp)
            )

            // Combat Action Cluster
            Column(
                horizontalAlignment = Alignment.End,
                modifier = Modifier.padding(bottom = 8.dp, end = 8.dp)
            ) {
                // Top Action Row (Special Abilities)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Shuriken Ability
                    CombatActionButton(
                        icon = Icons.Default.Cyclone,
                        label = "SHURIKEN",
                        primaryColor = ShadowCyan,
                        size = 46.dp,
                        isEnabled = player.shadowEnergy >= 20f,
                        onClick = { combatEngine.executeShadowShuriken() },
                        testTag = "shuriken_button"
                    )

                    // Shadow Dash Ability
                    CombatActionButton(
                        icon = Icons.Default.FlashOn,
                        label = "SHADOW",
                        primaryColor = ShadowPurple,
                        size = 50.dp,
                        isEnabled = player.shadowEnergy >= 25f,
                        onClick = { combatEngine.executeShadowDash() },
                        testTag = "shadow_dash_button"
                    )

                    // Eclipse Ultimate Button
                    CombatActionButton(
                        icon = Icons.Default.Brightness3,
                        label = "ECLIPSE",
                        primaryColor = ShadowGold,
                        size = 56.dp,
                        isEnabled = player.shadowEnergy >= 100f,
                        isHighlighted = player.shadowEnergy >= 100f,
                        onClick = { combatEngine.executeEclipseUltimate() },
                        testTag = "eclipse_ultimate_button"
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Bottom Main Combat Row
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Parry / Block Button (Glows when enemy telegraphs!)
                    CombatActionButton(
                        icon = Icons.Default.Shield,
                        label = if (isAnyEnemyTelegraphing) "PARRY!" else "PARRY",
                        primaryColor = if (isAnyEnemyTelegraphing) ShadowGold else Color(0xFF38BDF8),
                        size = 58.dp,
                        isHighlighted = isAnyEnemyTelegraphing,
                        onClick = { combatEngine.executeParry() },
                        testTag = "parry_button"
                    )

                    // Dodge Roll Button
                    CombatActionButton(
                        icon = Icons.Default.DirectionsRun,
                        label = "DODGE",
                        primaryColor = ShadowGreen,
                        size = 56.dp,
                        isEnabled = player.stamina >= 20f,
                        onClick = { combatEngine.executeDodge() },
                        testTag = "dodge_button"
                    )

                    // Heavy Attack Button
                    CombatActionButton(
                        icon = Icons.Default.Gavel,
                        label = "HEAVY",
                        primaryColor = ShadowCrimson,
                        size = 58.dp,
                        isEnabled = player.stamina >= 30f,
                        onClick = { combatEngine.executeHeavyAttack() },
                        testTag = "heavy_attack_button"
                    )

                    // Light Attack (Primary Katana Slash)
                    CombatActionButton(
                        icon = Icons.Default.Bolt,
                        label = "ATTACK",
                        primaryColor = ShadowPurpleLight,
                        size = 68.dp,
                        isEnabled = player.stamina >= 10f,
                        isHighlighted = true,
                        onClick = { combatEngine.executeLightAttack() },
                        testTag = "light_attack_button"
                    )
                }
            }
        }
    }
}
