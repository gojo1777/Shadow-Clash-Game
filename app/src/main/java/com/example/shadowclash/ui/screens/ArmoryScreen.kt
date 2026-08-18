package com.example.shadowclash.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import com.example.shadowclash.model.ArmorItem
import com.example.shadowclash.model.WeaponItem
import com.example.shadowclash.ui.theme.*
import com.example.shadowclash.viewmodel.GameViewModel
import com.example.shadowclash.viewmodel.ScreenState

@Composable
fun ArmoryScreen(
    viewModel: GameViewModel,
    modifier: Modifier = Modifier
) {
    val gold by viewModel.playerGold.collectAsState()
    val weapons by viewModel.weaponsList.collectAsState()
    val armors by viewModel.armorList.collectAsState()
    val equippedWeapon by viewModel.equippedWeapon.collectAsState()
    val equippedArmor by viewModel.equippedArmor.collectAsState()

    var selectedTab by remember { mutableStateOf(0) } // 0 = Weapons, 1 = Armor

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ShadowBlack)
            .padding(16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { viewModel.navigateTo(ScreenState.MAIN_MENU) },
                    modifier = Modifier.testTag("armory_back_button")
                ) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                }
                Spacer(modifier = Modifier.width(6.dp))
                Column {
                    Text(
                        text = "THE FORGE",
                        style = MaterialTheme.typography.titleLarge,
                        color = ShadowGold,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = "Weapons & Shadow Garb",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }
            }

            // Gold Badge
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

        // Tabs (Weapons / Armor)
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = ShadowDark,
            contentColor = ShadowGold,
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .border(1.dp, ShadowBorder, RoundedCornerShape(10.dp))
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("WEAPONS", fontWeight = FontWeight.Bold) },
                modifier = Modifier.testTag("weapons_tab")
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("ARMOR", fontWeight = FontWeight.Bold) },
                modifier = Modifier.testTag("armors_tab")
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Content
        if (selectedTab == 0) {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(weapons) { weapon ->
                    WeaponCard(
                        weapon = weapon,
                        isEquipped = equippedWeapon.id == weapon.id,
                        playerGold = gold,
                        onAction = { viewModel.buyOrEquipWeapon(weapon) }
                    )
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(armors) { armor ->
                    ArmorCard(
                        armor = armor,
                        isEquipped = equippedArmor.id == armor.id,
                        playerGold = gold,
                        onAction = { viewModel.buyOrEquipArmor(armor) }
                    )
                }
            }
        }
    }
}

@Composable
private fun WeaponCard(
    weapon: WeaponItem,
    isEquipped: Boolean,
    playerGold: Int,
    onAction: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .border(
                1.dp,
                if (isEquipped) ShadowGold else ShadowBorder,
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
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(weapon.bladeColor)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = weapon.name,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = TextPrimary
                    )
                }

                if (isEquipped) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(ShadowGold)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text("EQUIPPED", fontSize = 10.sp, fontWeight = FontWeight.Black, color = ShadowBlack)
                    }
                }
            }

            Text(
                text = weapon.description,
                fontSize = 12.sp,
                color = TextSecondary
            )

            // Stat Specs
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatPill("Damage", "+${weapon.baseDamageBonus.toInt()}", ShadowCrimson)
                StatPill("Crit", "${(weapon.critChance * 100).toInt()}%", ShadowGold)
                StatPill("Shadow Gain", "x${weapon.shadowGainBonus}", ShadowPurpleLight)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!weapon.isUnlocked) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.MonetizationOn, "Price", tint = ShadowGold, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("${weapon.unlockPrice} Gold", fontSize = 12.sp, color = ShadowGold, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = onAction,
                        enabled = playerGold >= weapon.unlockPrice,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ShadowGold),
                        modifier = Modifier.height(34.dp).testTag("buy_weapon_${weapon.id}")
                    ) {
                        Text("FORGE", color = ShadowBlack, fontWeight = FontWeight.Black, fontSize = 11.sp)
                    }
                } else if (!isEquipped) {
                    Spacer(Modifier.weight(1f))
                    Button(
                        onClick = onAction,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ShadowPurple),
                        modifier = Modifier.height(34.dp).testTag("equip_weapon_${weapon.id}")
                    ) {
                        Text("EQUIP", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun ArmorCard(
    armor: ArmorItem,
    isEquipped: Boolean,
    playerGold: Int,
    onAction: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .border(
                1.dp,
                if (isEquipped) ShadowGold else ShadowBorder,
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
                Text(
                    text = armor.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = TextPrimary
                )

                if (isEquipped) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(ShadowGold)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text("EQUIPPED", fontSize = 10.sp, fontWeight = FontWeight.Black, color = ShadowBlack)
                    }
                }
            }

            Text(
                text = armor.description,
                fontSize = 12.sp,
                color = TextSecondary
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatPill("Defense", "+${(armor.defenseBonus * 100).toInt()}%", ShadowCyan)
                StatPill("Stamina", "x${armor.staminaRegenBonus}", ShadowGreen)
                StatPill("Max HP", "+${armor.maxHpBonus.toInt()}", ShadowCrimson)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!armor.isUnlocked) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.MonetizationOn, "Price", tint = ShadowGold, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("${armor.unlockPrice} Gold", fontSize = 12.sp, color = ShadowGold, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = onAction,
                        enabled = playerGold >= armor.unlockPrice,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ShadowGold),
                        modifier = Modifier.height(34.dp).testTag("buy_armor_${armor.id}")
                    ) {
                        Text("FORGE", color = ShadowBlack, fontWeight = FontWeight.Black, fontSize = 11.sp)
                    }
                } else if (!isEquipped) {
                    Spacer(Modifier.weight(1f))
                    Button(
                        onClick = onAction,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ShadowPurple),
                        modifier = Modifier.height(34.dp).testTag("equip_armor_${armor.id}")
                    ) {
                        Text("EQUIP", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun StatPill(label: String, value: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(ShadowSurfaceVariant)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = "$label: ", fontSize = 10.sp, color = TextSecondary)
            Text(text = value, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = color)
        }
    }
}
