package com.example.shadowclash.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shadowclash.R
import com.example.shadowclash.model.CombatModifier
import com.example.shadowclash.model.MissionType
import com.example.shadowclash.ui.theme.*
import com.example.shadowclash.viewmodel.GameViewModel
import com.example.shadowclash.viewmodel.ScreenState

@Composable
fun MainMenuScreen(
    viewModel: GameViewModel,
    modifier: Modifier = Modifier
) {
    val level by viewModel.playerLevel.collectAsState()
    val exp by viewModel.playerExp.collectAsState()
    val gold by viewModel.playerGold.collectAsState()
    val equippedWeapon by viewModel.equippedWeapon.collectAsState()
    val equippedArmor by viewModel.equippedArmor.collectAsState()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ShadowBlack)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Banner Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.5.dp, ShadowBorder, RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = ShadowDark)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.shadow_clash_banner_1787073850999),
                        contentDescription = "Shadow Clash Banner",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Gradient overlay
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, Color(0xDD09090D))
                                )
                            )
                    )

                    // Title Text
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "SHADOW CLASH",
                            style = MaterialTheme.typography.displayMedium,
                            color = ShadowGold,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            text = "READ • REACT • STRIKE",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = ShadowPurpleLight,
                            letterSpacing = 1.sp
                        )
                    }
                }
            }
        }

        // Player Status Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .border(1.dp, ShadowBorder, RoundedCornerShape(14.dp)),
                colors = CardDefaults.cardColors(containerColor = ShadowDark)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(ShadowPurpleDark)
                                .border(2.dp, ShadowGold, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("K", fontWeight = FontWeight.Black, fontSize = 20.sp, color = ShadowGold)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Master Kairo", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TextPrimary)
                            Text(
                                text = "Level $level Warrior • EXP $exp/${level * 500}",
                                fontSize = 12.sp,
                                color = TextSecondary
                            )
                            Text(
                                text = "Equipped: ${equippedWeapon.name}",
                                fontSize = 11.sp,
                                color = ShadowPurpleLight
                            )
                        }
                    }

                    // Gold Badge
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color(0xFF261D10))
                            .border(1.dp, ShadowGold, RoundedCornerShape(20.dp))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.MonetizationOn,
                            contentDescription = "Gold",
                            tint = ShadowGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "$gold",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = ShadowGold
                        )
                    }
                }
            }
        }

        // Primary Play Button: Story Campaign
        item {
            Button(
                onClick = { viewModel.navigateTo(ScreenState.STORY_CHAPTERS) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .testTag("campaign_button"),
                colors = ButtonDefaults.buttonColors(containerColor = ShadowPurpleDark),
                shape = RoundedCornerShape(14.dp),
                border = ButtonDefaults.outlinedButtonBorder.copy(brush = Brush.horizontalGradient(listOf(ShadowPurple, ShadowGold)))
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Explore,
                        contentDescription = "Campaign",
                        tint = ShadowGold,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "STORY CAMPAIGN",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        letterSpacing = 0.5.sp
                    )
                }
            }
        }

        // Game Modes Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GameModeCard(
                        title = "BOSS RUSH",
                        subtitle = "5 Shadow Lords",
                        icon = Icons.Default.Whatshot,
                        accentColor = ShadowCrimson,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            val bossMission = viewModel.missions.firstOrNull { it.missionType == MissionType.DUEL_BOSS } ?: viewModel.missions[0]
                            viewModel.startMission(bossMission)
                        },
                        testTag = "boss_rush_mode"
                    )

                    GameModeCard(
                        title = "SURVIVAL",
                        subtitle = "Endless Waves",
                        icon = Icons.Default.Shield,
                        accentColor = ShadowCyan,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            val survMission = viewModel.missions[0]
                            viewModel.startMission(survMission, CombatModifier.SHADOW_STORM)
                        },
                        testTag = "survival_mode"
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GameModeCard(
                        title = "TRAINING DOJO",
                        subtitle = "Practice Combos",
                        icon = Icons.Default.SportsMartialArts,
                        accentColor = ShadowGreen,
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.startTrainingDojo() },
                        testTag = "training_dojo_mode"
                    )

                    GameModeCard(
                        title = "DAILY TRIAL",
                        subtitle = "+35% Fast Storm",
                        icon = Icons.Default.Star,
                        accentColor = ShadowGold,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            viewModel.startMission(viewModel.dailyChallenge.value, CombatModifier.FAST_ENEMIES)
                        },
                        testTag = "daily_trial_mode"
                    )
                }
            }
        }

        // Secondary Menus (Skill Tree, Armory, Settings)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                NavigationActionCard(
                    title = "SKILLS",
                    icon = Icons.Default.AutoAwesome,
                    color = ShadowPurple,
                    modifier = Modifier.weight(1f),
                    onClick = { viewModel.navigateTo(ScreenState.SKILL_TREE) },
                    testTag = "skills_nav_button"
                )

                NavigationActionCard(
                    title = "ARMORY",
                    icon = Icons.Default.Gavel,
                    color = ShadowGold,
                    modifier = Modifier.weight(1f),
                    onClick = { viewModel.navigateTo(ScreenState.ARMORY) },
                    testTag = "armory_nav_button"
                )

                NavigationActionCard(
                    title = "SETTINGS",
                    icon = Icons.Default.Settings,
                    color = Color(0xFF94A3B8),
                    modifier = Modifier.weight(1f),
                    onClick = { viewModel.navigateTo(ScreenState.SETTINGS) },
                    testTag = "settings_nav_button"
                )
            }
        }
    }
}

@Composable
private fun GameModeCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = ""
) {
    Card(
        modifier = modifier
            .height(95.dp)
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, ShadowBorder, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        colors = CardDefaults.cardColors(containerColor = ShadowDark)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = accentColor,
                modifier = Modifier.size(26.dp)
            )
            Column {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = TextPrimary
                )
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
private fun NavigationActionCard(
    title: String,
    icon: ImageVector,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = ""
) {
    Card(
        modifier = modifier
            .height(72.dp)
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, ShadowBorder, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        colors = CardDefaults.cardColors(containerColor = ShadowSurface)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = color,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = TextPrimary
            )
        }
    }
}
