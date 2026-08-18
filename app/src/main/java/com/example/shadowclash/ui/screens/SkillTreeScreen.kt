package com.example.shadowclash.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import com.example.shadowclash.model.SkillNode
import com.example.shadowclash.model.SkillTreeBranch
import com.example.shadowclash.ui.theme.*
import com.example.shadowclash.viewmodel.GameViewModel
import com.example.shadowclash.viewmodel.ScreenState

@Composable
fun SkillTreeScreen(
    viewModel: GameViewModel,
    modifier: Modifier = Modifier
) {
    val gold by viewModel.playerGold.collectAsState()
    val skills by viewModel.skillNodes.collectAsState()
    var selectedBranch by remember { mutableStateOf(SkillTreeBranch.BLADE) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ShadowBlack)
            .padding(16.dp)
    ) {
        // Top Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { viewModel.navigateTo(ScreenState.MAIN_MENU) },
                    modifier = Modifier.testTag("skill_back_button")
                ) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                }
                Spacer(modifier = Modifier.width(6.dp))
                Column {
                    Text(
                        text = "SKILL MASTERY",
                        style = MaterialTheme.typography.titleLarge,
                        color = ShadowGold,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = "Enhance Combat Arts",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }
            }

            // Gold counter
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF261D10))
                    .border(1.dp, ShadowGold, RoundedCornerShape(16.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Icon(Icons.Default.MonetizationOn, "Gold", tint = ShadowGold, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("$gold", fontWeight = FontWeight.Bold, color = ShadowGold, fontSize = 12.sp)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Branch Switcher (Blade / Shadow / Guardian)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BranchTab(
                title = "BLADE",
                icon = Icons.Default.Bolt,
                color = ShadowCrimson,
                isSelected = selectedBranch == SkillTreeBranch.BLADE,
                onClick = { selectedBranch = SkillTreeBranch.BLADE },
                modifier = Modifier.weight(1f),
                testTag = "branch_tab_blade"
            )
            BranchTab(
                title = "SHADOW",
                icon = Icons.Default.AutoAwesome,
                color = ShadowPurple,
                isSelected = selectedBranch == SkillTreeBranch.SHADOW,
                onClick = { selectedBranch = SkillTreeBranch.SHADOW },
                modifier = Modifier.weight(1f),
                testTag = "branch_tab_shadow"
            )
            BranchTab(
                title = "GUARDIAN",
                icon = Icons.Default.Shield,
                color = ShadowCyan,
                isSelected = selectedBranch == SkillTreeBranch.GUARDIAN,
                onClick = { selectedBranch = SkillTreeBranch.GUARDIAN },
                modifier = Modifier.weight(1f),
                testTag = "branch_tab_guardian"
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Skills List
        val filteredSkills = skills.filter { it.branch == selectedBranch }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(filteredSkills) { skill ->
                SkillNodeCard(
                    skill = skill,
                    playerGold = gold,
                    onUpgrade = { viewModel.upgradeSkill(skill.id) }
                )
            }
        }
    }
}

@Composable
private fun BranchTab(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = ""
) {
    Card(
        modifier = modifier
            .height(52.dp)
            .clip(RoundedCornerShape(10.dp))
            .border(
                1.dp,
                if (isSelected) color else ShadowBorder,
                RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onClick)
            .testTag(testTag),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) color.copy(alpha = 0.2f) else ShadowDark
        )
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = if (isSelected) color else TextSecondary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = if (isSelected) TextPrimary else TextSecondary
            )
        }
    }
}

@Composable
private fun SkillNodeCard(
    skill: SkillNode,
    playerGold: Int,
    onUpgrade: () -> Unit
) {
    val upgradeCost = skill.baseCost * (skill.level + 1)
    val isMaxed = skill.level >= skill.maxLevel
    val canAfford = playerGold >= upgradeCost && !isMaxed

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .border(1.dp, ShadowBorder, RoundedCornerShape(14.dp)),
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
                Text(
                    text = skill.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = TextPrimary
                )
                // Level Pip Indicators
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (i in 1..skill.maxLevel) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(if (i <= skill.level) ShadowGold else Color(0xFF3F3F46))
                        )
                    }
                }
            }

            Text(
                text = skill.description,
                fontSize = 12.sp,
                color = TextSecondary
            )

            // Current Stat description
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(6.dp))
                    .background(ShadowSurfaceVariant)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "Boost: ${skill.statBoostDescription}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ShadowPurpleLight
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!isMaxed) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.MonetizationOn, "Cost", tint = ShadowGold, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Cost: $upgradeCost Gold", fontSize = 12.sp, color = ShadowGold, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = onUpgrade,
                        enabled = canAfford,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ShadowPurple),
                        modifier = Modifier.height(34.dp).testTag("upgrade_skill_${skill.id}")
                    ) {
                        Text(
                            text = if (skill.level == 0) "UNLOCK" else "UPGRADE",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    Text("MASTERED", fontSize = 12.sp, fontWeight = FontWeight.Black, color = ShadowGold)
                }
            }
        }
    }
}
