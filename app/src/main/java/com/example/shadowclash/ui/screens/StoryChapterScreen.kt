package com.example.shadowclash.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shadowclash.model.MissionData
import com.example.shadowclash.model.MissionType
import com.example.shadowclash.ui.theme.*
import com.example.shadowclash.viewmodel.GameViewModel
import com.example.shadowclash.viewmodel.ScreenState

@Composable
fun StoryChapterScreen(
    viewModel: GameViewModel,
    modifier: Modifier = Modifier
) {
    val currentChapter by viewModel.currentChapter.collectAsState()
    val unlockedChapter by viewModel.unlockedChapter.collectAsState()
    val starsMap by viewModel.chapterStars.collectAsState()

    val chaptersInfo = listOf(
        "Chapter 1: Moon Temple",
        "Chapter 2: Neon District",
        "Chapter 3: Bamboo Forest",
        "Chapter 4: Volcanic Shrine",
        "Chapter 5: Eclipse Palace"
    )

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
                modifier = Modifier.testTag("back_to_menu_button")
            ) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextPrimary)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = "STORY CAMPAIGN",
                    style = MaterialTheme.typography.titleLarge,
                    color = ShadowGold,
                    fontWeight = FontWeight.Black
                )
                Text(
                    text = "Close the 5 Shadow Gates",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Chapter Tab Selector
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(5) { index ->
                val chNum = index + 1
                val isUnlocked = chNum <= unlockedChapter
                val isSelected = chNum == currentChapter

                Card(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .border(
                            1.dp,
                            if (isSelected) ShadowGold else (if (isUnlocked) ShadowBorder else Color(0xFF27272A)),
                            RoundedCornerShape(10.dp)
                        )
                        .clickable(enabled = isUnlocked) {
                            viewModel.currentChapter.value = chNum
                        }
                        .testTag("chapter_tab_$chNum"),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) ShadowPurpleDark else (if (isUnlocked) ShadowDark else Color(0xFF131318))
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (!isUnlocked) {
                            Icon(Icons.Default.Lock, contentDescription = "Locked", tint = Color(0xFF71717A), modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                        }
                        Text(
                            text = "CH $chNum",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = if (isSelected) ShadowGold else (if (isUnlocked) TextPrimary else Color(0xFF71717A))
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Chapter Title Banner
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .border(1.dp, ShadowBorder, RoundedCornerShape(12.dp)),
            colors = CardDefaults.cardColors(containerColor = ShadowSurface)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = chaptersInfo.getOrElse(currentChapter - 1) { "Chapter $currentChapter" },
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black,
                    color = ShadowPurpleLight
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = when (currentChapter) {
                        1 -> "Defend the ancient shrine and master the parry duel against Ronin Kage."
                        2 -> "Infiltrate the rainy neon alleys and dismantle the shadow assassin syndicate."
                        3 -> "Venture through misty groves and breach the Iron Monk's fortress."
                        4 -> "Survive the fiery volcanic sanctuary and conquer the Blood Moon."
                        else -> "Enter the final singularity at Eclipse Palace to seal the Shadow Gate forever."
                    },
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Missions List for Current Chapter
        val chapterMissions = viewModel.missions.filter { it.chapter == currentChapter }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(chapterMissions) { mission ->
                MissionCard(
                    mission = mission,
                    starsEarned = starsMap[mission.id] ?: 0,
                    onStart = { viewModel.startMission(mission) }
                )
            }
        }
    }
}

@Composable
private fun MissionCard(
    mission: MissionData,
    starsEarned: Int,
    onStart: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .border(
                1.dp,
                if (mission.missionType == MissionType.DUEL_BOSS) ShadowCrimson.copy(alpha = 0.6f) else ShadowBorder,
                RoundedCornerShape(14.dp)
            ),
        colors = CardDefaults.cardColors(containerColor = ShadowDark)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (mission.missionType == MissionType.DUEL_BOSS) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(ShadowCrimson)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text("BOSS DUEL", fontSize = 9.sp, fontWeight = FontWeight.Black, color = Color.White)
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    Text(
                        text = mission.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = TextPrimary
                    )
                }

                // Star Rating
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    for (i in 1..5) {
                        Icon(
                            imageVector = if (i <= starsEarned) Icons.Default.Star else Icons.Default.StarBorder,
                            contentDescription = "Star",
                            tint = if (i <= starsEarned) ShadowGold else Color(0xFF3F3F46),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Text(
                text = mission.subtitle,
                fontSize = 12.sp,
                color = TextSecondary
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.MonetizationOn, "Gold", tint = ShadowGold, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(3.dp))
                        Text("${mission.goldReward}", fontSize = 11.sp, color = ShadowGold)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Bolt, "EXP", tint = ShadowCyan, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(3.dp))
                        Text("${mission.expReward}", fontSize = 11.sp, color = ShadowCyan)
                    }
                }

                Button(
                    onClick = onStart,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (mission.missionType == MissionType.DUEL_BOSS) ShadowCrimson else ShadowPurple
                    ),
                    modifier = Modifier
                        .height(36.dp)
                        .testTag("start_mission_${mission.id}")
                ) {
                    Text("ENGAGE", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }
    }
}
