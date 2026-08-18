package com.example.shadowclash.model

import androidx.compose.ui.graphics.Color
import com.example.shadowclash.ui.theme.*

enum class PlayerAction {
    IDLE,
    RUNNING,
    ATTACK_LIGHT_1,
    ATTACK_LIGHT_2,
    ATTACK_LIGHT_3,
    ATTACK_HEAVY,
    DODGE,
    PARRY_STANCE,
    SHADOW_DASH,
    SHADOW_SHURIKEN,
    VOID_STEP,
    NIGHT_BLADE,
    ECLIPSE_ULTIMATE,
    STAGGERED,
    DEAD
}

enum class EnemyType(
    val displayName: String,
    val isBoss: Boolean,
    val defaultHp: Float,
    val speed: Float,
    val baseDamage: Float,
    val color: Color
) {
    RONIN("Ronin Warrior", false, 120f, 2.2f, 15f, ShadowGold),
    ASSASSIN("Shadow Assassin", false, 90f, 3.2f, 22f, ShadowCrimson),
    GUARDIAN("Iron Guardian", false, 240f, 1.4f, 28f, Color(0xFF64748B)),
    SHADOW_ARCHER("Shadow Archer", false, 80f, 1.8f, 16f, ShadowCyan),
    SHADOW_MAGE("Void Mage", false, 100f, 1.5f, 25f, ShadowPurpleLight),

    // Bosses
    BOSS_RONIN_KAGE("Ronin Kage", true, 450f, 2.6f, 30f, ShadowGold),
    BOSS_IRON_MONK("Iron Monk", true, 600f, 1.8f, 40f, Color(0xFFE2E8F0)),
    BOSS_SHADOW_HUNTER("Shadow Hunter", true, 400f, 3.4f, 35f, ShadowPurple),
    BOSS_BLOOD_MOON("Blood Moon", true, 550f, 2.8f, 38f, ShadowCrimson),
    BOSS_ECLIPSE_LORD("Eclipse Lord", true, 750f, 3.0f, 45f, Color(0xFFC084FC))
}

enum class EnemyAIState {
    IDLE,
    PATROL,
    APPROACH,
    OBSERVE,
    TELEGRAPHING,
    ATTACKING,
    DEFENDING,
    STAGGERED,
    RETREATING,
    DEAD
}

data class AttackData(
    val id: String,
    val name: String,
    val damage: Float,
    val staminaCost: Float,
    val shadowEnergyCost: Float,
    val shadowEnergyGain: Float,
    val startupMs: Long,
    val activeMs: Long,
    val recoveryMs: Long,
    val range: Float,
    val sweepAngle: Float,
    val knockback: Float,
    val hitStaggerMs: Long
)

object CombatAttacks {
    val LIGHT_1 = AttackData(
        id = "light_1",
        name = "Quick Slash",
        damage = 25f,
        staminaCost = 10f,
        shadowEnergyCost = 0f,
        shadowEnergyGain = 12f,
        startupMs = 100L,
        activeMs = 150L,
        recoveryMs = 100L,
        range = 55f,
        sweepAngle = 90f,
        knockback = 12f,
        hitStaggerMs = 250L
    )

    val LIGHT_2 = AttackData(
        id = "light_2",
        name = "Dual Cross",
        damage = 32f,
        staminaCost = 12f,
        shadowEnergyCost = 0f,
        shadowEnergyGain = 15f,
        startupMs = 90L,
        activeMs = 160L,
        recoveryMs = 110L,
        range = 58f,
        sweepAngle = 110f,
        knockback = 15f,
        hitStaggerMs = 300L
    )

    val LIGHT_3 = AttackData(
        id = "light_3",
        name = "Spinning Vortex",
        damage = 45f,
        staminaCost = 15f,
        shadowEnergyCost = 0f,
        shadowEnergyGain = 18f,
        startupMs = 120L,
        activeMs = 200L,
        recoveryMs = 150L,
        range = 65f,
        sweepAngle = 180f,
        knockback = 28f,
        hitStaggerMs = 400L
    )

    val HEAVY = AttackData(
        id = "heavy",
        name = "Shadow Cleave",
        damage = 70f,
        staminaCost = 30f,
        shadowEnergyCost = 0f,
        shadowEnergyGain = 25f,
        startupMs = 280L,
        activeMs = 220L,
        recoveryMs = 250L,
        range = 75f,
        sweepAngle = 80f,
        knockback = 45f,
        hitStaggerMs = 600L
    )

    val PARRY_COUNTER = AttackData(
        id = "parry_counter",
        name = "Shadow Counter",
        damage = 95f,
        staminaCost = 0f,
        shadowEnergyCost = 0f,
        shadowEnergyGain = 35f,
        startupMs = 60L,
        activeMs = 180L,
        recoveryMs = 120L,
        range = 70f,
        sweepAngle = 140f,
        knockback = 50f,
        hitStaggerMs = 800L
    )

    val SHADOW_DASH = AttackData(
        id = "shadow_dash",
        name = "Shadow Dash",
        damage = 35f,
        staminaCost = 20f,
        shadowEnergyCost = 25f,
        shadowEnergyGain = 0f,
        startupMs = 50L,
        activeMs = 200L,
        recoveryMs = 100L,
        range = 120f,
        sweepAngle = 45f,
        knockback = 30f,
        hitStaggerMs = 450L
    )

    val NIGHT_BLADE = AttackData(
        id = "night_blade",
        name = "Night Blade",
        damage = 110f,
        staminaCost = 15f,
        shadowEnergyCost = 45f,
        shadowEnergyGain = 0f,
        startupMs = 180L,
        activeMs = 240L,
        recoveryMs = 180L,
        range = 100f,
        sweepAngle = 120f,
        knockback = 55f,
        hitStaggerMs = 700L
    )

    val ECLIPSE = AttackData(
        id = "eclipse",
        name = "Eclipse Ultimate",
        damage = 220f,
        staminaCost = 0f,
        shadowEnergyCost = 100f,
        shadowEnergyGain = 0f,
        startupMs = 350L,
        activeMs = 900L,
        recoveryMs = 400L,
        range = 150f,
        sweepAngle = 360f,
        knockback = 80f,
        hitStaggerMs = 1200L
    )
}

data class PlayerState(
    var hp: Float = 200f,
    var maxHp: Float = 200f,
    var stamina: Float = 100f,
    var maxStamina: Float = 100f,
    var shadowEnergy: Float = 40f,
    var maxShadowEnergy: Float = 100f,
    var x: Float = 0f,
    var y: Float = 0f,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var facingAngle: Float = 0f, // in degrees
    var action: PlayerAction = PlayerAction.IDLE,
    var actionTimerMs: Long = 0L,
    var isInvulnerable: Boolean = false,
    var invulnerableTimerMs: Long = 0L,
    var isParryWindowActive: Boolean = false,
    var comboCount: Int = 0,
    var comboTimerMs: Long = 0L,
    var highestCombo: Int = 0,
    var score: Int = 0,
    var parryCount: Int = 0,
    var dodgeCount: Int = 0,
    var damageDealtTotal: Float = 0f,
    var damageTakenTotal: Float = 0f,
    var kills: Int = 0
) {
    val comboRank: String
        get() = when {
            comboCount >= 20 -> "SSS"
            comboCount >= 15 -> "SS"
            comboCount >= 10 -> "S"
            comboCount >= 7 -> "A"
            comboCount >= 4 -> "B"
            comboCount >= 2 -> "C"
            else -> "D"
        }

    val comboDamageMultiplier: Float
        get() = 1f + (comboCount * 0.05f).coerceAtMost(1.5f)
}

data class Enemy(
    val id: String,
    val type: EnemyType,
    var hp: Float,
    val maxHp: Float,
    var x: Float,
    var y: Float,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var facingAngle: Float = 0f,
    var state: EnemyAIState = EnemyAIState.IDLE,
    var stateTimerMs: Long = 0L,
    var attackCooldownMs: Long = (800..1600).random().toLong(),
    var telegraphTimerMs: Long = 0L,
    var telegraphDurationMs: Long = 600L,
    var staggerTimerMs: Long = 0L,
    var phase: Int = 1,
    var isVisible: Boolean = true,
    var shieldHp: Float = 0f,
    var maxShieldHp: Float = 0f,
    var targetX: Float = 0f,
    var targetY: Float = 0f
)

data class Projectile(
    val id: String,
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    val damage: Float,
    var isPlayer: Boolean,
    val radius: Float = 8f,
    val color: Color = ShadowCyan,
    var lifetimeMs: Long = 2000L
)

enum class ParticleType {
    SPARK,
    SHADOW_EMBER,
    CHERRY_BLOSSOM,
    SLASH_TRAIL,
    PARRY_SHOCKWAVE,
    BLOOD_MIST,
    VOID_DUST,
    CLONE_GHOST
}

data class Particle(
    val id: Long,
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    val color: Color,
    val size: Float,
    var lifeMs: Long,
    val maxLifeMs: Long,
    val type: ParticleType,
    var alpha: Float = 1f,
    var rotation: Float = 0f,
    var rotSpeed: Float = 0f
)

data class DamagePopup(
    val id: Long,
    var x: Float,
    var y: Float,
    val text: String,
    val color: Color,
    val isCrit: Boolean,
    val isParry: Boolean,
    var lifeMs: Long = 800L,
    val maxLifeMs: Long = 800L
)

enum class ArenaTheme(
    val title: String,
    val description: String,
    val floorColor: Color,
    val gridColor: Color,
    val ambientGlow: Color,
    val particleType: ParticleType
) {
    MOON_TEMPLE(
        "Moon Temple",
        "Ancient stone courtyard bathed in silvery moonlight and falling petals.",
        Color(0xFF141622),
        Color(0xFF282F45),
        Color(0xFF6366F1),
        ParticleType.CHERRY_BLOSSOM
    ),
    NEON_DISTRICT(
        "Neon District",
        "Rain-slicked cyberpunk alley with vivid reflections and neon lanterns.",
        Color(0xFF0F1018),
        Color(0xFF221832),
        Color(0xFFA855F7),
        ParticleType.VOID_DUST
    ),
    BAMBOO_FOREST(
        "Bamboo Forest",
        "Misty grove surrounded by towering stalks and whispering winds.",
        Color(0xFF0D1815),
        Color(0xFF1B382F),
        Color(0xFF10B981),
        ParticleType.CHERRY_BLOSSOM
    ),
    VOLCANIC_SHRINE(
        "Volcanic Shrine",
        "Cracked obsidian floor glowing with subterranean magma fissures.",
        Color(0xFF1E0F0F),
        Color(0xFF3F1919),
        Color(0xFFEF4444),
        ParticleType.SHADOW_EMBER
    ),
    ECLIPSE_PALACE(
        "Eclipse Palace",
        "Celestial throne room warped by the singularity of the Shadow Gate.",
        Color(0xFF110B1E),
        Color(0xFF2B1A42),
        Color(0xFFC084FC),
        ParticleType.SHADOW_EMBER
    )
}

enum class MissionType(val label: String) {
    DEFEAT_ALL("Defeat Enemies"),
    DUEL_BOSS("Boss Duel"),
    SURVIVAL("Survive Onslaught"),
    TIME_TRIAL("Time Trial"),
    PERFECT_DUEL("Perfect Master")
}

data class MissionData(
    val id: String,
    val chapter: Int,
    val title: String,
    val subtitle: String,
    val arenaTheme: ArenaTheme,
    val missionType: MissionType,
    val enemySpawns: List<EnemyType>,
    val bossSpawn: EnemyType? = null,
    val timeLimitSec: Int = 120,
    val targetParries: Int = 3,
    val targetCombo: Int = 8,
    val goldReward: Int = 250,
    val expReward: Int = 400,
    val storyIntro: String,
    val storyOutro: String
)

enum class SkillTreeBranch {
    BLADE,
    SHADOW,
    GUARDIAN
}

data class SkillNode(
    val id: String,
    val branch: SkillTreeBranch,
    val name: String,
    val description: String,
    var level: Int = 0,
    val maxLevel: Int = 3,
    val baseCost: Int = 100,
    val statBoostDescription: String
)

data class WeaponItem(
    val id: String,
    val name: String,
    val description: String,
    val baseDamageBonus: Float,
    val critChance: Float,
    val shadowGainBonus: Float,
    val bladeColor: Color,
    var level: Int = 1,
    var isUnlocked: Boolean = false,
    val unlockPrice: Int = 0
)

data class ArmorItem(
    val id: String,
    val name: String,
    val description: String,
    val defenseBonus: Float,
    val staminaRegenBonus: Float,
    val maxHpBonus: Float,
    val suitColor: Color,
    var isUnlocked: Boolean = false,
    val unlockPrice: Int = 0
)

enum class GameDifficulty(val displayName: String, val parryWindowMs: Long, val enemyDamageMultiplier: Float) {
    EASY("Initiate", 400L, 0.7f),
    NORMAL("Shadow Warrior", 280L, 1.0f),
    HARD("Master Ninja", 180L, 1.4f),
    NIGHTMARE("Eclipse God", 110L, 2.0f)
}

enum class CombatModifier(val displayName: String, val description: String) {
    NONE("Standard", "Normal combat rules."),
    NO_BLOCK("Unshielded", "Block and parry disabled. Dodge only!"),
    FAST_ENEMIES("Swift Shadows", "Enemies attack and move 35% faster."),
    SHADOW_STORM("Shadow Surge", "Shadow energy regenerates continuously."),
    ONE_HIT("Death Strike", "Any hit taken results in immediate defeat!")
}

enum class GameMode(val title: String, val desc: String) {
    STORY("Story Campaign", "Traverse 5 chapters to close the Shadow Gate."),
    DUEL("Boss Rush", "Consecutive 1v1 duels against legendary Shadow Lords."),
    SURVIVAL("Endless Survival", "Endure relentless waves of shadow invaders."),
    TRAINING("Training Dojo", "Master combos, dodge windows, and parry timings."),
    DAILY_CHALLENGE("Daily Trial", "High-stakes trials with unique combat modifiers.")
}

data class MissionResult(
    val stars: Int,
    val timeElapsedSec: Int,
    val damageTaken: Float,
    val highestCombo: Int,
    val parryCount: Int,
    val score: Int,
    val goldEarned: Int,
    val expEarned: Int,
    val isVictory: Boolean
)
