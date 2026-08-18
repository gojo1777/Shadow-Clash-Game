package com.example.shadowclash.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.shadowclash.audio.SoundManager
import com.example.shadowclash.engine.CombatEngine
import com.example.shadowclash.model.*
import com.example.shadowclash.ui.theme.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class ScreenState {
    MAIN_MENU,
    STORY_CHAPTERS,
    COMBAT_ARENA,
    BATTLE_RESULT,
    SKILL_TREE,
    ARMORY,
    TRAINING_DOJO,
    DAILY_CHALLENGES,
    SETTINGS
}

class GameViewModel : ViewModel() {
    val soundManager = SoundManager()
    val combatEngine = CombatEngine(soundManager)

    private val _screenState = MutableStateFlow(ScreenState.MAIN_MENU)
    val screenState: StateFlow<ScreenState> = _screenState.asStateFlow()

    // Player Progression
    val playerLevel = MutableStateFlow(1)
    val playerExp = MutableStateFlow(0)
    val playerGold = MutableStateFlow(1200)

    val currentChapter = MutableStateFlow(1)
    val unlockedChapter = MutableStateFlow(1)
    val chapterStars = MutableStateFlow(mutableMapOf<String, Int>())

    // Settings
    val selectedDifficulty = MutableStateFlow(GameDifficulty.NORMAL)
    val activeCombatModifier = MutableStateFlow(CombatModifier.NONE)
    val isAutoLockOn = MutableStateFlow(true)
    val isCameraAssistOn = MutableStateFlow(true)
    val isHapticsOn = MutableStateFlow(true)
    val isSfxOn = MutableStateFlow(true)
    val isMusicOn = MutableStateFlow(true)

    // Skill Tree Nodes
    val skillNodes = MutableStateFlow(
        listOf(
            SkillNode("blade_1", SkillTreeBranch.BLADE, "Shadow Edge", "Increases base attack damage by +15%", level = 1, baseCost = 200, statBoostDescription = "+15% Katana Dmg"),
            SkillNode("blade_2", SkillTreeBranch.BLADE, "Vortex Flow", "Extends light combo duration and sweep angle", level = 0, baseCost = 350, statBoostDescription = "+20% Combo Window"),
            SkillNode("blade_3", SkillTreeBranch.BLADE, "Executioner's Mark", "Increases critical hit chance by +15%", level = 0, baseCost = 500, statBoostDescription = "+15% Crit Chance"),

            SkillNode("shadow_1", SkillTreeBranch.SHADOW, "Void Step", "Decreases Shadow Dash cooldown and energy cost", level = 1, baseCost = 200, statBoostDescription = "-20% Dash Cost"),
            SkillNode("shadow_2", SkillTreeBranch.SHADOW, "Shadow Clones", "Dodging leaves behind an explosive shadow decoy", level = 0, baseCost = 400, statBoostDescription = "Decoy Trap on Dodge"),
            SkillNode("shadow_3", SkillTreeBranch.SHADOW, "Eclipse Mastery", "Increases Eclipse ultimate duration and damage", level = 0, baseCost = 600, statBoostDescription = "+40% Ultimate Dmg"),

            SkillNode("guardian_1", SkillTreeBranch.GUARDIAN, "Iron Reflex", "Extends Perfect Parry timing window by +30%", level = 1, baseCost = 200, statBoostDescription = "+30% Parry Window"),
            SkillNode("guardian_2", SkillTreeBranch.GUARDIAN, "Inner Peace", "Accelerates stamina recovery rate by +25%", level = 0, baseCost = 350, statBoostDescription = "+25% Stamina Regen"),
            SkillNode("guardian_3", SkillTreeBranch.GUARDIAN, "Void Shield", "Reduces all incoming damage taken by 15%", level = 0, baseCost = 500, statBoostDescription = "+15% Damage Reduction")
        )
    )

    // Weapons
    val weaponsList = MutableStateFlow(
        listOf(
            WeaponItem("katana_1", "Shadow Katana", "Standard issued blade of the Kairo order.", baseDamageBonus = 0f, critChance = 0.15f, shadowGainBonus = 1.0f, bladeColor = ShadowPurple, level = 1, isUnlocked = true, unlockPrice = 0),
            WeaponItem("katana_2", "Twin Void Daggers", "Ultra-fast dual blades with extreme critical strikes.", baseDamageBonus = 12f, critChance = 0.35f, shadowGainBonus = 1.4f, bladeColor = ShadowCyan, level = 1, isUnlocked = false, unlockPrice = 600),
            WeaponItem("katana_3", "Crimson Dragon Blade", "Forged in volcanic lava, delivers crushing blows.", baseDamageBonus = 28f, critChance = 0.20f, shadowGainBonus = 1.2f, bladeColor = ShadowCrimson, level = 1, isUnlocked = false, unlockPrice = 1000),
            WeaponItem("katana_4", "Eclipse Singularity", "Ancient celestial relic with devastating ultimate power.", baseDamageBonus = 45f, critChance = 0.40f, shadowGainBonus = 1.8f, bladeColor = ShadowGold, level = 1, isUnlocked = false, unlockPrice = 1800)
        )
    )
    val equippedWeapon = MutableStateFlow(weaponsList.value[0])

    // Armor Suits
    val armorList = MutableStateFlow(
        listOf(
            ArmorItem("armor_1", "Shadow Garb", "Lightweight assassin weave allowing silent movement.", defenseBonus = 0.05f, staminaRegenBonus = 1.0f, maxHpBonus = 0f, suitColor = ShadowDark, isUnlocked = true, unlockPrice = 0),
            ArmorItem("armor_2", "Ronin Master Robes", "Reinforced shoulder plates and gold embroidered silks.", defenseBonus = 0.15f, staminaRegenBonus = 1.2f, maxHpBonus = 30f, suitColor = ShadowGoldDark, isUnlocked = false, unlockPrice = 500),
            ArmorItem("armor_3", "Void Walker Exosuit", "Imbued with celestial dark matter for extreme defense.", defenseBonus = 0.28f, staminaRegenBonus = 1.4f, maxHpBonus = 70f, suitColor = ShadowPurpleDark, isUnlocked = false, unlockPrice = 1200)
        )
    )
    val equippedArmor = MutableStateFlow(armorList.value[0])

    // Missions
    val missions = listOf(
        MissionData(
            id = "m1_1",
            chapter = 1,
            title = "The Broken Courtyard",
            subtitle = "Repel the rogue ronin scouts infiltrating the Moon Temple.",
            arenaTheme = ArenaTheme.MOON_TEMPLE,
            missionType = MissionType.DEFEAT_ALL,
            enemySpawns = listOf(EnemyType.RONIN, EnemyType.RONIN, EnemyType.ASSASSIN),
            goldReward = 200,
            expReward = 300,
            storyIntro = "Master Kairo, rogue ronin have breached the outer gates. Defend the sanctuary!",
            storyOutro = "The courtyard is clear, but their master lurks deeper in the temple."
        ),
        MissionData(
            id = "m1_2",
            chapter = 1,
            title = "Shadow Duel: Ronin Kage",
            subtitle = "Test your blade and parry timing against the fallen samurai leader.",
            arenaTheme = ArenaTheme.MOON_TEMPLE,
            missionType = MissionType.DUEL_BOSS,
            enemySpawns = listOf(EnemyType.RONIN),
            bossSpawn = EnemyType.BOSS_RONIN_KAGE,
            goldReward = 450,
            expReward = 600,
            storyIntro = "Ronin Kage: 'Show me the power of the Kairo order, child!'",
            storyOutro = "Ronin Kage defeated! The Moon Temple is saved."
        ),
        MissionData(
            id = "m2_1",
            chapter = 2,
            title = "Neon Alley Ambush",
            subtitle = "Fight through agile assassins and long-range shadow archers.",
            arenaTheme = ArenaTheme.NEON_DISTRICT,
            missionType = MissionType.DEFEAT_ALL,
            enemySpawns = listOf(EnemyType.ASSASSIN, EnemyType.ASSASSIN, EnemyType.SHADOW_ARCHER, EnemyType.SHADOW_ARCHER),
            goldReward = 350,
            expReward = 450,
            storyIntro = "The city alleys are crawling with syndicate assassins. Watch for arrows!",
            storyOutro = "Assassins neutralized. The path to the core is open."
        ),
        MissionData(
            id = "m2_2",
            chapter = 2,
            title = "Duel of Shadows: Hunter",
            subtitle = "Survive the stealth strikes of the elusive Shadow Hunter.",
            arenaTheme = ArenaTheme.NEON_DISTRICT,
            missionType = MissionType.DUEL_BOSS,
            enemySpawns = listOf(EnemyType.ASSASSIN),
            bossSpawn = EnemyType.BOSS_SHADOW_HUNTER,
            goldReward = 600,
            expReward = 800,
            storyIntro = "Shadow Hunter: 'You cannot strike what you cannot see.'",
            storyOutro = "Shadow Hunter vanished into the dark mist."
        ),
        MissionData(
            id = "m3_1",
            chapter = 3,
            title = "Bamboo Sanctuary",
            subtitle = "Heavy Iron Guardians and Void Mages guard the misty grove.",
            arenaTheme = ArenaTheme.BAMBOO_FOREST,
            missionType = MissionType.DEFEAT_ALL,
            enemySpawns = listOf(EnemyType.GUARDIAN, EnemyType.SHADOW_MAGE, EnemyType.ASSASSIN),
            goldReward = 450,
            expReward = 650,
            storyIntro = "The bamboo whispers warnings of heavy armor ahead.",
            storyOutro = "Groves restored to harmony."
        ),
        MissionData(
            id = "m3_2",
            chapter = 3,
            title = "Iron Wall: Iron Monk",
            subtitle = "Break through the unbreakable barrier of the Iron Monk.",
            arenaTheme = ArenaTheme.BAMBOO_FOREST,
            missionType = MissionType.DUEL_BOSS,
            enemySpawns = listOf(EnemyType.GUARDIAN),
            bossSpawn = EnemyType.BOSS_IRON_MONK,
            goldReward = 750,
            expReward = 950,
            storyIntro = "Iron Monk: 'My stance is unyielding as mountain stone!'",
            storyOutro = "Iron Monk bowed in respect. The forest path is clear."
        ),
        MissionData(
            id = "m4_1",
            chapter = 4,
            title = "Lava Crucible",
            subtitle = "Survive the fiery onslaught in the burning volcanic sanctuary.",
            arenaTheme = ArenaTheme.VOLCANIC_SHRINE,
            missionType = MissionType.DEFEAT_ALL,
            enemySpawns = listOf(EnemyType.RONIN, EnemyType.GUARDIAN, EnemyType.SHADOW_MAGE, EnemyType.SHADOW_ARCHER),
            goldReward = 600,
            expReward = 850,
            storyIntro = "Molten ash rains down as demonic fighters gather.",
            storyOutro = "Crucible subdued. The Blood Moon rises."
        ),
        MissionData(
            id = "m4_2",
            chapter = 4,
            title = "Crimson Eclipse: Blood Moon",
            subtitle = "Confront the demonic blade master under the crimson sky.",
            arenaTheme = ArenaTheme.VOLCANIC_SHRINE,
            missionType = MissionType.DUEL_BOSS,
            enemySpawns = listOf(EnemyType.SHADOW_MAGE),
            bossSpawn = EnemyType.BOSS_BLOOD_MOON,
            goldReward = 900,
            expReward = 1200,
            storyIntro = "Blood Moon: 'The crimson tide shall engulf your soul!'",
            storyOutro = "Blood Moon shattered. Only the Eclipse Lord remains."
        ),
        MissionData(
            id = "m5_1",
            chapter = 5,
            title = "Throne of Darkness",
            subtitle = "Final battle against the supreme Eclipse Lord to seal the Gate.",
            arenaTheme = ArenaTheme.ECLIPSE_PALACE,
            missionType = MissionType.DUEL_BOSS,
            enemySpawns = listOf(EnemyType.SHADOW_MAGE, EnemyType.GUARDIAN),
            bossSpawn = EnemyType.BOSS_ECLIPSE_LORD,
            goldReward = 1500,
            expReward = 2000,
            storyIntro = "Eclipse Lord: 'Welcome to the end of your realm, Kairo!'",
            storyOutro = "The Shadow Gate has been sealed forever! Master Kairo is the Legend."
        )
    )

    val currentMission = MutableStateFlow(missions[0])
    val battleResult = MutableStateFlow<MissionResult?>(null)
    val isPaused = MutableStateFlow(false)

    private var battleLoopJob: Job? = null

    // Daily Challenges
    val dailyChallenge = MutableStateFlow(
        MissionData(
            id = "daily_1",
            chapter = 0,
            title = "Daily Trial: Swift Storm",
            subtitle = "Defeat assassins & mages with 35% faster enemy attack speeds!",
            arenaTheme = ArenaTheme.NEON_DISTRICT,
            missionType = MissionType.DEFEAT_ALL,
            enemySpawns = listOf(EnemyType.ASSASSIN, EnemyType.ASSASSIN, EnemyType.SHADOW_MAGE, EnemyType.RONIN),
            goldReward = 800,
            expReward = 1100,
            storyIntro = "Trial of the Swift Shadow. Parry timing is critical!",
            storyOutro = "Trial completed with mastery!"
        )
    )

    fun navigateTo(screen: ScreenState) {
        if (screen != ScreenState.COMBAT_ARENA) {
            stopBattleLoop()
            soundManager.stopCombatMusic()
        }
        _screenState.value = screen
    }

    fun startMission(mission: MissionData, modifier: CombatModifier = CombatModifier.NONE) {
        currentMission.value = mission
        activeCombatModifier.value = modifier
        isPaused.value = false
        battleResult.value = null

        val bladeBonus = skillNodes.value.filter { it.branch == SkillTreeBranch.BLADE }.sumOf { it.level } * 0.1f
        val shadowBonus = skillNodes.value.filter { it.branch == SkillTreeBranch.SHADOW }.sumOf { it.level } * 0.1f
        val guardianBonus = skillNodes.value.filter { it.branch == SkillTreeBranch.GUARDIAN }.sumOf { it.level } * 0.1f

        combatEngine.initBattle(
            mission = mission,
            diff = selectedDifficulty.value,
            modifier = modifier,
            weapon = equippedWeapon.value,
            armor = equippedArmor.value,
            bladeSkillsBonus = bladeBonus,
            shadowSkillsBonus = shadowBonus,
            guardianSkillsBonus = guardianBonus
        )

        combatEngine.autoLockEnabled = isAutoLockOn.value
        combatEngine.cameraAssistEnabled = isCameraAssistOn.value

        _screenState.value = ScreenState.COMBAT_ARENA
        startBattleLoop()
    }

    fun startTrainingDojo() {
        val dojoMission = MissionData(
            id = "training_dojo",
            chapter = 0,
            title = "Training Dojo",
            subtitle = "Infinite practice arena. Test combos, parries, and abilities.",
            arenaTheme = ArenaTheme.MOON_TEMPLE,
            missionType = MissionType.DEFEAT_ALL,
            enemySpawns = listOf(EnemyType.RONIN, EnemyType.GUARDIAN),
            timeLimitSec = 9999,
            goldReward = 50,
            expReward = 50,
            storyIntro = "Welcome to the Dojo. Hone your instincts.",
            storyOutro = "Practice concluded."
        )
        startMission(dojoMission)
    }

    private fun startBattleLoop() {
        battleLoopJob?.cancel()
        battleLoopJob = viewModelScope.launch {
            var lastTime = System.nanoTime()
            while (isActive) {
                val now = System.nanoTime()
                val deltaSec = ((now - lastTime) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
                lastTime = now

                if (!isPaused.value) {
                    combatEngine.update(deltaSec)

                    if (combatEngine.isBattleOver && battleResult.value == null) {
                        val result = combatEngine.calculateResult()
                        battleResult.value = result

                        if (result.isVictory) {
                            addGoldAndExp(result.goldEarned, result.expEarned)
                            val mId = currentMission.value.id
                            val curBest = chapterStars.value[mId] ?: 0
                            if (result.stars > curBest) {
                                val map = chapterStars.value.toMutableMap()
                                map[mId] = result.stars
                                chapterStars.value = map
                            }
                            if (currentMission.value.chapter >= unlockedChapter.value && currentMission.value.chapter < 5) {
                                unlockedChapter.value = currentMission.value.chapter + 1
                            }
                        }
                    }
                }
                delay(16) // ~60 FPS
            }
        }
    }

    fun stopBattleLoop() {
        battleLoopJob?.cancel()
        battleLoopJob = null
    }

    fun togglePause() {
        isPaused.value = !isPaused.value
    }

    fun upgradeSkill(nodeId: String) {
        val list = skillNodes.value.toMutableList()
        val index = list.indexOfFirst { it.id == nodeId }
        if (index != -1) {
            val node = list[index]
            val cost = node.baseCost * (node.level + 1)
            if (node.level < node.maxLevel && playerGold.value >= cost) {
                playerGold.value -= cost
                list[index] = node.copy(level = node.level + 1)
                skillNodes.value = list
                soundManager.playVictory()
            }
        }
    }

    fun buyOrEquipWeapon(weapon: WeaponItem) {
        val list = weaponsList.value.toMutableList()
        val index = list.indexOfFirst { it.id == weapon.id }
        if (index != -1) {
            val item = list[index]
            if (!item.isUnlocked) {
                if (playerGold.value >= item.unlockPrice) {
                    playerGold.value -= item.unlockPrice
                    list[index] = item.copy(isUnlocked = true)
                    weaponsList.value = list
                    equippedWeapon.value = list[index]
                    soundManager.playVictory()
                }
            } else {
                equippedWeapon.value = item
                soundManager.playLightSlash()
            }
        }
    }

    fun buyOrEquipArmor(armor: ArmorItem) {
        val list = armorList.value.toMutableList()
        val index = list.indexOfFirst { it.id == armor.id }
        if (index != -1) {
            val item = list[index]
            if (!item.isUnlocked) {
                if (playerGold.value >= item.unlockPrice) {
                    playerGold.value -= item.unlockPrice
                    list[index] = item.copy(isUnlocked = true)
                    armorList.value = list
                    equippedArmor.value = list[index]
                    soundManager.playVictory()
                }
            } else {
                equippedArmor.value = item
                soundManager.playBlockHit()
            }
        }
    }

    private fun addGoldAndExp(gold: Int, exp: Int) {
        playerGold.value += gold
        playerExp.value += exp
        val neededExp = playerLevel.value * 500
        if (playerExp.value >= neededExp) {
            playerExp.value -= neededExp
            playerLevel.value += 1
            soundManager.playVictory()
        }
    }
}
