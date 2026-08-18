package com.example.shadowclash.engine

import androidx.compose.ui.graphics.Color
import com.example.shadowclash.audio.SoundManager
import com.example.shadowclash.model.*
import com.example.shadowclash.ui.theme.*
import kotlin.math.*

class CombatEngine(
    val soundManager: SoundManager,
    var onHapticImpact: (Boolean) -> Unit = {}
) {
    var player = PlayerState()
    val enemies = mutableListOf<Enemy>()
    val projectiles = mutableListOf<Projectile>()
    val particles = mutableListOf<Particle>()
    val damagePopups = mutableListOf<DamagePopup>()

    var arena = ArenaTheme.MOON_TEMPLE
    var difficulty = GameDifficulty.NORMAL
    var combatModifier = CombatModifier.NONE

    var cameraX = 0f
    var cameraY = 0f
    var cameraTargetX = 0f
    var cameraTargetY = 0f
    var cameraZoom = 1.0f
    var cameraShake = 0f

    var timeDilation = 1.0f // for slow-motion matrix parry effects
    var timeDilationTimerMs = 0L

    var isBattleOver = false
    var isVictory = false
    var battleTimeElapsedMs = 0L
    var timeLimitSec = 120

    var lockedTargetEnemy: Enemy? = null
    var autoLockEnabled = true
    var cameraAssistEnabled = true

    // Current equipped weapon & armor stats
    var equippedWeapon = WeaponItem("katana_1", "Shadow Katana", "", 0f, 0.15f, 1.0f, ShadowPurple, level = 1, isUnlocked = true)
    var equippedArmor = ArmorItem("armor_1", "Shadow Garb", "", 0f, 1.0f, 0f, ShadowDark, isUnlocked = true)

    private var nextParticleId = 1L
    private var nextPopupId = 1L
    private var nextProjectileId = 1L

    fun initBattle(
        mission: MissionData,
        diff: GameDifficulty,
        modifier: CombatModifier,
        weapon: WeaponItem,
        armor: ArmorItem,
        bladeSkillsBonus: Float = 0f,
        shadowSkillsBonus: Float = 0f,
        guardianSkillsBonus: Float = 0f
    ) {
        difficulty = diff
        combatModifier = modifier
        arena = mission.arenaTheme
        equippedWeapon = weapon
        equippedArmor = armor
        timeLimitSec = mission.timeLimitSec

        val baseMaxHp = 200f + armor.maxHpBonus + (guardianSkillsBonus * 20f)
        player = PlayerState(
            hp = if (modifier == CombatModifier.ONE_HIT) 1f else baseMaxHp,
            maxHp = baseMaxHp,
            maxStamina = 100f + (guardianSkillsBonus * 15f),
            stamina = 100f + (guardianSkillsBonus * 15f),
            shadowEnergy = if (modifier == CombatModifier.SHADOW_STORM) 60f else 30f,
            maxShadowEnergy = 100f + (shadowSkillsBonus * 20f)
        )

        enemies.clear()
        projectiles.clear()
        particles.clear()
        damagePopups.clear()

        isBattleOver = false
        isVictory = false
        battleTimeElapsedMs = 0L
        timeDilation = 1.0f
        timeDilationTimerMs = 0L
        cameraX = 0f
        cameraY = 0f

        // Spawn enemies in an arc around the arena center
        val totalEnemies = mission.enemySpawns.size
        mission.enemySpawns.forEachIndexed { index, type ->
            val angle = (2.0 * PI * index / max(1, totalEnemies)).toFloat()
            val dist = (180..320).random().toFloat()
            val ex = cos(angle) * dist
            val ey = sin(angle) * dist
            val enemyHp = type.defaultHp * (if (diff == GameDifficulty.EASY) 0.8f else if (diff == GameDifficulty.HARD) 1.25f else 1.0f)
            enemies.add(
                Enemy(
                    id = "enemy_${index + 1}",
                    type = type,
                    hp = enemyHp,
                    maxHp = enemyHp,
                    x = ex,
                    y = ey,
                    facingAngle = (atan2(-ey, -ex) * 180f / PI).toFloat(),
                    attackCooldownMs = (600..1400).random().toLong(),
                    shieldHp = if (type == EnemyType.GUARDIAN) 80f else 0f,
                    maxShieldHp = if (type == EnemyType.GUARDIAN) 80f else 0f
                )
            )
        }

        // Spawn Boss if present
        mission.bossSpawn?.let { bossType ->
            val bossHp = bossType.defaultHp * (if (diff == GameDifficulty.NIGHTMARE) 1.5f else 1.0f)
            enemies.add(
                Enemy(
                    id = "boss_main",
                    type = bossType,
                    hp = bossHp,
                    maxHp = bossHp,
                    x = 0f,
                    y = -220f,
                    facingAngle = 90f,
                    attackCooldownMs = 1000L,
                    shieldHp = 100f,
                    maxShieldHp = 100f
                )
            )
        }

        // Pre-populate environmental particles
        for (i in 0 until 35) {
            spawnAmbientParticle(initial = true)
        }

        soundManager.startCombatMusic()
    }

    fun update(deltaSec: Float) {
        if (isBattleOver) return

        // Time dilation (slow-mo matrix effect)
        val actualDeltaSec = deltaSec * timeDilation
        val dtMs = (actualDeltaSec * 1000f).toLong()
        battleTimeElapsedMs += (deltaSec * 1000f).toLong()

        if (timeDilationTimerMs > 0) {
            timeDilationTimerMs -= (deltaSec * 1000f).toLong()
            if (timeDilationTimerMs <= 0) {
                timeDilation = 1.0f
            }
        }

        updatePlayer(actualDeltaSec, dtMs)
        updateEnemies(actualDeltaSec, dtMs)
        updateProjectiles(actualDeltaSec, dtMs)
        updateParticles(actualDeltaSec, dtMs)
        updateDamagePopups(actualDeltaSec, dtMs)
        updateCamera(deltaSec)

        // Check victory/defeat conditions
        if (player.hp <= 0f && player.action != PlayerAction.DEAD) {
            player.action = PlayerAction.DEAD
            isBattleOver = true
            isVictory = false
            soundManager.playDefeat()
            soundManager.stopCombatMusic()
        } else if (enemies.isNotEmpty() && enemies.all { it.hp <= 0f }) {
            isBattleOver = true
            isVictory = true
            soundManager.playVictory()
            soundManager.stopCombatMusic()
        }

        // Environmental ambient particle spawning
        if (particles.size < 60 && Math.random() < 0.35) {
            spawnAmbientParticle(initial = false)
        }
    }

    private fun updatePlayer(dtSec: Float, dtMs: Long) {
        // Stamina regeneration
        if (player.action in listOf(PlayerAction.IDLE, PlayerAction.RUNNING)) {
            val regenRate = 22f * equippedArmor.staminaRegenBonus
            player.stamina = (player.stamina + regenRate * dtSec).coerceAtMost(player.maxStamina)
        }

        // Shadow storm modifier bonus
        if (combatModifier == CombatModifier.SHADOW_STORM) {
            player.shadowEnergy = (player.shadowEnergy + 6f * dtSec).coerceAtMost(player.maxShadowEnergy)
        }

        // Combo timer degradation
        if (player.comboTimerMs > 0) {
            player.comboTimerMs -= dtMs
            if (player.comboTimerMs <= 0) {
                player.comboCount = 0
            }
        }

        // Invulnerability timer
        if (player.invulnerableTimerMs > 0) {
            player.invulnerableTimerMs -= dtMs
            player.isInvulnerable = player.invulnerableTimerMs > 0
        }

        // Action timer
        if (player.actionTimerMs > 0) {
            player.actionTimerMs -= dtMs
            if (player.actionTimerMs <= 0) {
                // Return to idle
                player.action = PlayerAction.IDLE
                player.isParryWindowActive = false
            }
        }

        // Player physics movement
        player.x += player.vx * dtSec
        player.y += player.vy * dtSec

        // Clamp to arena bounds (-380 to +380)
        val arenaBound = 380f
        player.x = player.x.coerceIn(-arenaBound, arenaBound)
        player.y = player.y.coerceIn(-arenaBound, arenaBound)

        // Decelerate if not actively moving
        if (player.action != PlayerAction.RUNNING && player.action != PlayerAction.SHADOW_DASH) {
            player.vx *= 0.82f
            player.vy *= 0.82f
        }

        // Auto target lock detection
        if (autoLockEnabled) {
            val closest = enemies.filter { it.hp > 0 }.minByOrNull { dist(player.x, player.y, it.x, it.y) }
            if (closest != null && dist(player.x, player.y, closest.x, closest.y) < 320f) {
                lockedTargetEnemy = closest
            }
        }
    }

    private fun updateEnemies(dtSec: Float, dtMs: Long) {
        val speedMod = if (combatModifier == CombatModifier.FAST_ENEMIES) 1.35f else 1.0f

        for (enemy in enemies) {
            if (enemy.hp <= 0) {
                enemy.state = EnemyAIState.DEAD
                continue
            }

            // Stagger timer
            if (enemy.staggerTimerMs > 0) {
                enemy.staggerTimerMs -= dtMs
                enemy.state = EnemyAIState.STAGGERED
                enemy.vx *= 0.85f
                enemy.vy *= 0.85f
                enemy.x += enemy.vx * dtSec
                enemy.y += enemy.vy * dtSec
                continue
            }

            val dx = player.x - enemy.x
            val dy = player.y - enemy.y
            val distToPlayer = sqrt(dx * dx + dy * dy).coerceAtLeast(0.1f)
            enemy.facingAngle = (atan2(dy, dx) * 180f / PI).toFloat()

            // Boss phase transitions
            if (enemy.type.isBoss) {
                val hpRatio = enemy.hp / enemy.maxHp
                if (hpRatio < 0.35f && enemy.phase < 3) {
                    enemy.phase = 3
                    spawnShockwave(enemy.x, enemy.y, ShadowCrimson, 120f)
                    soundManager.playEnemyHurt()
                } else if (hpRatio < 0.70f && enemy.phase < 2) {
                    enemy.phase = 2
                    spawnShockwave(enemy.x, enemy.y, ShadowGold, 90f)
                }
            }

            // AI State Machine
            when (enemy.state) {
                EnemyAIState.IDLE, EnemyAIState.OBSERVE -> {
                    enemy.stateTimerMs += dtMs
                    // Circle or observe player
                    val orbitAngle = (enemy.facingAngle + 80f) * PI / 180.0
                    enemy.vx = (cos(orbitAngle) * enemy.type.speed * 20f * speedMod).toFloat()
                    enemy.vy = (sin(orbitAngle) * enemy.type.speed * 20f * speedMod).toFloat()

                    if (distToPlayer > 180f) {
                        enemy.state = EnemyAIState.APPROACH
                    } else if (enemy.attackCooldownMs <= 0) {
                        // Begin telegraphing attack
                        enemy.state = EnemyAIState.TELEGRAPHING
                        enemy.telegraphDurationMs = if (enemy.type.isBoss) 550L else 700L
                        enemy.telegraphTimerMs = enemy.telegraphDurationMs
                    } else {
                        enemy.attackCooldownMs -= dtMs
                    }
                }

                EnemyAIState.APPROACH -> {
                    val moveSpeed = enemy.type.speed * 42f * speedMod
                    enemy.vx = (dx / distToPlayer) * moveSpeed
                    enemy.vy = (dy / distToPlayer) * moveSpeed

                    val attackRange = if (enemy.type == EnemyType.SHADOW_ARCHER || enemy.type == EnemyType.SHADOW_MAGE) 190f else 60f
                    if (distToPlayer <= attackRange) {
                        enemy.state = EnemyAIState.TELEGRAPHING
                        enemy.telegraphDurationMs = 650L
                        enemy.telegraphTimerMs = enemy.telegraphDurationMs
                        enemy.vx = 0f
                        enemy.vy = 0f
                    }
                }

                EnemyAIState.TELEGRAPHING -> {
                    enemy.telegraphTimerMs -= dtMs
                    enemy.vx *= 0.7f
                    enemy.vy *= 0.7f

                    // Spawn warning aura particles
                    if (Math.random() < 0.4) {
                        particles.add(
                            Particle(
                                id = nextParticleId++,
                                x = enemy.x + (Math.random() * 20 - 10).toFloat(),
                                y = enemy.y + (Math.random() * 20 - 10).toFloat(),
                                vx = 0f,
                                vy = -15f,
                                color = ShadowCrimson,
                                size = 6f,
                                lifeMs = 300L,
                                maxLifeMs = 300L,
                                type = ParticleType.SPARK
                            )
                        )
                    }

                    if (enemy.telegraphTimerMs <= 0) {
                        executeEnemyAttack(enemy, distToPlayer, dx, dy)
                    }
                }

                EnemyAIState.ATTACKING -> {
                    enemy.stateTimerMs -= dtMs
                    if (enemy.stateTimerMs <= 0) {
                        enemy.state = EnemyAIState.OBSERVE
                        enemy.attackCooldownMs = (900..1800).random().toLong()
                    }
                }

                EnemyAIState.DEFENDING -> {
                    enemy.stateTimerMs -= dtMs
                    if (enemy.stateTimerMs <= 0) {
                        enemy.state = EnemyAIState.APPROACH
                    }
                }

                else -> {}
            }

            enemy.x += enemy.vx * dtSec
            enemy.y += enemy.vy * dtSec

            // Clamp enemy to arena
            val bound = 380f
            enemy.x = enemy.x.coerceIn(-bound, bound)
            enemy.y = enemy.y.coerceIn(-bound, bound)
        }
    }

    private fun executeEnemyAttack(enemy: Enemy, distToPlayer: Float, dx: Float, dy: Float) {
        enemy.state = EnemyAIState.ATTACKING
        enemy.stateTimerMs = 450L

        when (enemy.type) {
            EnemyType.SHADOW_ARCHER -> {
                // Shoot shadow arrow
                val speed = 260f
                projectiles.add(
                    Projectile(
                        id = "proj_${nextProjectileId++}",
                        x = enemy.x,
                        y = enemy.y,
                        vx = (dx / distToPlayer) * speed,
                        vy = (dy / distToPlayer) * speed,
                        damage = enemy.type.baseDamage,
                        isPlayer = false,
                        radius = 7f,
                        color = ShadowCyan
                    )
                )
                soundManager.playLightSlash()
            }

            EnemyType.SHADOW_MAGE -> {
                // Shoot homing void orb
                val speed = 180f
                projectiles.add(
                    Projectile(
                        id = "proj_${nextProjectileId++}",
                        x = enemy.x,
                        y = enemy.y,
                        vx = (dx / distToPlayer) * speed,
                        vy = (dy / distToPlayer) * speed,
                        damage = enemy.type.baseDamage * 1.2f,
                        isPlayer = false,
                        radius = 12f,
                        color = ShadowPurple
                    )
                )
                soundManager.playLightSlash()
            }

            EnemyType.BOSS_RONIN_KAGE -> {
                // Multi-slash lunging attack
                val dashSpeed = 220f
                enemy.vx = (dx / distToPlayer) * dashSpeed
                enemy.vy = (dy / distToPlayer) * dashSpeed
                checkMeleeHitOnPlayer(enemy, enemy.type.baseDamage * 1.3f, 75f)
            }

            EnemyType.BOSS_IRON_MONK -> {
                // Ground slam shockwave
                spawnShockwave(enemy.x, enemy.y, ShadowGold, 110f)
                checkMeleeHitOnPlayer(enemy, enemy.type.baseDamage * 1.5f, 90f)
            }

            else -> {
                // Melee strike
                val lungeSpeed = 120f
                enemy.vx = (dx / distToPlayer) * lungeSpeed
                enemy.vy = (dy / distToPlayer) * lungeSpeed
                checkMeleeHitOnPlayer(enemy, enemy.type.baseDamage, 65f)
            }
        }
    }

    private fun checkMeleeHitOnPlayer(enemy: Enemy, rawDamage: Float, attackRange: Float) {
        val distToPlayer = dist(player.x, player.y, enemy.x, enemy.y)
        if (distToPlayer > attackRange) return

        // Check if player executed a PARRY!
        if (player.action == PlayerAction.PARRY_STANCE && player.isParryWindowActive) {
            triggerPerfectParry(enemy)
            return
        }

        // Check if player is invulnerable from DODGE / VOID STEP
        if (player.isInvulnerable) {
            // Perfect dodge bonus!
            player.dodgeCount++
            player.shadowEnergy = (player.shadowEnergy + 15f).coerceAtMost(player.maxShadowEnergy)
            addDamagePopup(player.x, player.y - 30f, "SHADOW DODGE!", ShadowPurpleLight, isCrit = true, isParry = false)
            soundManager.playShadowDash()
            return
        }

        // Player takes hit
        val finalDamage = (rawDamage * difficulty.enemyDamageMultiplier * (1f - equippedArmor.defenseBonus)).coerceAtLeast(5f)
        player.hp = (player.hp - finalDamage).coerceAtLeast(0f)
        player.damageTakenTotal += finalDamage
        player.comboCount = 0 // combo break!
        player.action = PlayerAction.STAGGERED
        player.actionTimerMs = 300L

        // Knockback player away from enemy
        val angle = atan2(player.y - enemy.y, player.x - enemy.x)
        player.vx = cos(angle) * 140f
        player.vy = sin(angle) * 140f

        triggerScreenShake(18f)
        soundManager.playEnemyHurt()
        onHapticImpact(true)
        addDamagePopup(player.x, player.y - 20f, "-${finalDamage.toInt()}", ShadowCrimson, isCrit = false, isParry = false)

        // Spawn hit blood/sparks
        for (i in 0 until 10) {
            particles.add(
                Particle(
                    id = nextParticleId++,
                    x = player.x,
                    y = player.y,
                    vx = (Math.random() * 120 - 60).toFloat(),
                    vy = (Math.random() * 120 - 60).toFloat(),
                    color = ShadowCrimson,
                    size = 5f,
                    lifeMs = 400L,
                    maxLifeMs = 400L,
                    type = ParticleType.BLOOD_MIST
                )
            )
        }
    }

    private fun triggerPerfectParry(enemy: Enemy) {
        player.parryCount++
        player.shadowEnergy = (player.shadowEnergy + 40f).coerceAtMost(player.maxShadowEnergy)
        player.comboCount += 2
        player.comboTimerMs = 3500L
        if (player.comboCount > player.highestCombo) player.highestCombo = player.comboCount

        // Slow down time for cinematic matrix feel
        timeDilation = 0.18f
        timeDilationTimerMs = 450L

        // Stagger enemy
        enemy.state = EnemyAIState.STAGGERED
        enemy.staggerTimerMs = 1100L
        enemy.vx = -enemy.vx * 1.5f
        enemy.vy = -enemy.vy * 1.5f

        // Flashy effects & SFX
        soundManager.playParryClash()
        triggerScreenShake(24f)
        onHapticImpact(true)

        spawnShockwave(player.x, player.y, ShadowGold, 100f)
        addDamagePopup(enemy.x, enemy.y - 45f, "PERFECT PARRY!", ShadowGold, isCrit = true, isParry = true)

        // Teleport behind enemy for instant Shadow Counter
        val angle = atan2(player.y - enemy.y, player.x - enemy.x)
        player.x = enemy.x - cos(angle) * 45f
        player.y = enemy.y - sin(angle) * 45f
        player.facingAngle = (angle * 180f / PI).toFloat() + 180f

        // Execute Shadow Counter attack
        executePlayerAttack(CombatAttacks.PARRY_COUNTER)
    }

    private fun updateProjectiles(dtSec: Float, dtMs: Long) {
        val iterator = projectiles.iterator()
        while (iterator.hasNext()) {
            val proj = iterator.next()
            proj.x += proj.vx * dtSec
            proj.y += proj.vy * dtSec
            proj.lifetimeMs -= dtMs

            if (proj.lifetimeMs <= 0 || abs(proj.x) > 400f || abs(proj.y) > 400f) {
                iterator.remove()
                continue
            }

            if (proj.isPlayer) {
                // Check hit against enemies
                val hitEnemy = enemies.firstOrNull { it.hp > 0 && dist(proj.x, proj.y, it.x, it.y) < (proj.radius + 20f) }
                if (hitEnemy != null) {
                    applyDamageToEnemy(hitEnemy, proj.damage, isCrit = true, isParry = false, knockback = 20f)
                    spawnSparks(proj.x, proj.y, proj.color, 8)
                    iterator.remove()
                }
            } else {
                // Check hit against player
                if (dist(proj.x, proj.y, player.x, player.y) < (proj.radius + 18f)) {
                    if (player.action == PlayerAction.PARRY_STANCE && player.isParryWindowActive) {
                        // Deflect projectile back!
                        proj.isPlayer = true
                        proj.vx = -proj.vx * 1.5f
                        proj.vy = -proj.vy * 1.5f
                        soundManager.playParryClash()
                        spawnShockwave(player.x, player.y, ShadowCyan, 50f)
                        addDamagePopup(player.x, player.y - 25f, "DEFLECT!", ShadowCyan, isCrit = true, isParry = true)
                    } else if (!player.isInvulnerable) {
                        player.hp = (player.hp - proj.damage).coerceAtLeast(0f)
                        player.comboCount = 0
                        triggerScreenShake(12f)
                        soundManager.playEnemyHurt()
                        addDamagePopup(player.x, player.y - 20f, "-${proj.damage.toInt()}", ShadowCrimson, isCrit = false, isParry = false)
                        iterator.remove()
                    }
                }
            }
        }
    }

    private fun updateParticles(dtSec: Float, dtMs: Long) {
        val iterator = particles.iterator()
        while (iterator.hasNext()) {
            val p = iterator.next()
            p.x += p.vx * dtSec
            p.y += p.vy * dtSec
            p.rotation += p.rotSpeed * dtSec
            p.lifeMs -= dtMs
            p.alpha = (p.lifeMs.toFloat() / p.maxLifeMs.toFloat()).coerceIn(0f, 1f)

            if (p.lifeMs <= 0) {
                iterator.remove()
            }
        }
    }

    private fun updateDamagePopups(dtSec: Float, dtMs: Long) {
        val iterator = damagePopups.iterator()
        while (iterator.hasNext()) {
            val popup = iterator.next()
            popup.y -= 25f * dtSec
            popup.lifeMs -= dtMs
            if (popup.lifeMs <= 0) {
                iterator.remove()
            }
        }
    }

    private fun updateCamera(dtSec: Float) {
        // Camera smooth follow
        var targetCamX = player.x
        var targetCamY = player.y

        if (cameraAssistEnabled && lockedTargetEnemy != null && lockedTargetEnemy!!.hp > 0) {
            // Midpoint framing between player and locked enemy
            targetCamX = (player.x * 0.65f + lockedTargetEnemy!!.x * 0.35f)
            targetCamY = (player.y * 0.65f + lockedTargetEnemy!!.y * 0.35f)
        }

        cameraTargetX = targetCamX
        cameraTargetY = targetCamY

        cameraX += (cameraTargetX - cameraX) * (8f * dtSec)
        cameraY += (cameraTargetY - cameraY) * (8f * dtSec)

        if (cameraShake > 0f) {
            cameraShake = (cameraShake - 45f * dtSec).coerceAtLeast(0f)
        }
    }

    // Input actions
    fun handleMovementInput(inputX: Float, inputY: Float) {
        if (player.action in listOf(PlayerAction.ATTACK_LIGHT_1, PlayerAction.ATTACK_LIGHT_2, PlayerAction.ATTACK_LIGHT_3, PlayerAction.ATTACK_HEAVY, PlayerAction.PARRY_STANCE, PlayerAction.ECLIPSE_ULTIMATE, PlayerAction.DEAD, PlayerAction.STAGGERED)) {
            return
        }

        val len = sqrt(inputX * inputX + inputY * inputY)
        if (len > 0.15f) {
            val speed = 160f
            val normX = inputX / len
            val normY = inputY / len
            player.vx = normX * speed
            player.vy = normY * speed
            player.facingAngle = (atan2(normY, normX) * 180f / PI).toFloat()
            player.action = PlayerAction.RUNNING
        } else {
            player.action = PlayerAction.IDLE
        }
    }

    fun executeLightAttack() {
        if (player.action in listOf(PlayerAction.PARRY_STANCE, PlayerAction.ECLIPSE_ULTIMATE, PlayerAction.DEAD, PlayerAction.STAGGERED)) return

        val nextAttack = when (player.action) {
            PlayerAction.ATTACK_LIGHT_1 -> CombatAttacks.LIGHT_2
            PlayerAction.ATTACK_LIGHT_2 -> CombatAttacks.LIGHT_3
            else -> CombatAttacks.LIGHT_1
        }

        if (player.stamina < nextAttack.staminaCost) return
        player.stamina -= nextAttack.staminaCost

        player.action = when (nextAttack) {
            CombatAttacks.LIGHT_2 -> PlayerAction.ATTACK_LIGHT_2
            CombatAttacks.LIGHT_3 -> PlayerAction.ATTACK_LIGHT_3
            else -> PlayerAction.ATTACK_LIGHT_1
        }

        player.actionTimerMs = nextAttack.startupMs + nextAttack.activeMs + nextAttack.recoveryMs
        soundManager.playLightSlash()
        onHapticImpact(false)

        executePlayerAttack(nextAttack)
    }

    fun executeHeavyAttack() {
        if (player.action in listOf(PlayerAction.PARRY_STANCE, PlayerAction.ECLIPSE_ULTIMATE, PlayerAction.DEAD, PlayerAction.STAGGERED)) return
        val attack = CombatAttacks.HEAVY
        if (player.stamina < attack.staminaCost) return
        player.stamina -= attack.staminaCost

        player.action = PlayerAction.ATTACK_HEAVY
        player.actionTimerMs = attack.startupMs + attack.activeMs + attack.recoveryMs

        soundManager.playHeavySlash()
        onHapticImpact(true)

        executePlayerAttack(attack)
    }

    fun executeParry() {
        if (combatModifier == CombatModifier.NO_BLOCK) return
        if (player.action in listOf(PlayerAction.ECLIPSE_ULTIMATE, PlayerAction.DEAD, PlayerAction.STAGGERED)) return

        player.action = PlayerAction.PARRY_STANCE
        player.actionTimerMs = 500L
        player.isParryWindowActive = true

        // Flash blue/gold shield aura
        spawnShockwave(player.x, player.y, ShadowPurpleLight, 65f)
        soundManager.playBlockHit()
    }

    fun executeDodge() {
        if (player.action in listOf(PlayerAction.ECLIPSE_ULTIMATE, PlayerAction.DEAD, PlayerAction.STAGGERED)) return
        if (player.stamina < 20f) return
        player.stamina -= 20f

        player.action = PlayerAction.DODGE
        player.actionTimerMs = 380L
        player.isInvulnerable = true
        player.invulnerableTimerMs = 320L

        // Dash forward in facing direction
        val rad = player.facingAngle * PI / 180.0
        player.vx = (cos(rad) * 260f).toFloat()
        player.vy = (sin(rad) * 260f).toFloat()

        soundManager.playShadowDash()
        onHapticImpact(false)

        // Spawn ghost trail clone
        spawnGhostClone(player.x, player.y, player.facingAngle)
    }

    fun executeShadowDash() {
        if (player.shadowEnergy < CombatAttacks.SHADOW_DASH.shadowEnergyCost) return
        player.shadowEnergy -= CombatAttacks.SHADOW_DASH.shadowEnergyCost

        player.action = PlayerAction.SHADOW_DASH
        player.actionTimerMs = 280L
        player.isInvulnerable = true
        player.invulnerableTimerMs = 280L

        // Teleport towards locked enemy or straight ahead
        val target = lockedTargetEnemy ?: enemies.minByOrNull { dist(player.x, player.y, it.x, it.y) }
        if (target != null && target.hp > 0) {
            val rad = atan2(target.y - player.y, target.x - player.x)
            // Teleport behind target
            player.x = target.x + cos(rad) * 40f
            player.y = target.y + sin(rad) * 40f
            player.facingAngle = (rad * 180f / PI).toFloat() + 180f
        } else {
            val rad = player.facingAngle * PI / 180.0
            player.x += (cos(rad) * 110f).toFloat()
            player.y += (sin(rad) * 110f).toFloat()
        }

        soundManager.playShadowDash()
        triggerScreenShake(14f)
        onHapticImpact(true)
        spawnShockwave(player.x, player.y, ShadowPurple, 85f)

        executePlayerAttack(CombatAttacks.SHADOW_DASH)
    }

    fun executeShadowShuriken() {
        if (player.shadowEnergy < 20f) return
        player.shadowEnergy -= 20f

        soundManager.playLightSlash()
        val baseAngle = player.facingAngle
        val angles = listOf(baseAngle - 15f, baseAngle, baseAngle + 15f)

        angles.forEach { angleDeg ->
            val rad = angleDeg * PI / 180.0
            val speed = 320f
            projectiles.add(
                Projectile(
                    id = "proj_${nextProjectileId++}",
                    x = player.x,
                    y = player.y,
                    vx = (cos(rad) * speed).toFloat(),
                    vy = (sin(rad) * speed).toFloat(),
                    damage = 28f + equippedWeapon.baseDamageBonus,
                    isPlayer = true,
                    radius = 9f,
                    color = ShadowCyan
                )
            )
        }
    }

    fun executeEclipseUltimate() {
        if (player.shadowEnergy < 100f) return
        player.shadowEnergy = 0f

        player.action = PlayerAction.ECLIPSE_ULTIMATE
        player.actionTimerMs = 1400L
        player.isInvulnerable = true
        player.invulnerableTimerMs = 1400L

        // Cinematic zoom & slow motion
        timeDilation = 0.25f
        timeDilationTimerMs = 1200L
        triggerScreenShake(30f)
        soundManager.playEclipseUltimate()
        onHapticImpact(true)

        // Spawn massive eclipse void shockwave
        spawnShockwave(player.x, player.y, ShadowPurpleDark, 240f)

        // Hit all enemies in arena!
        enemies.filter { it.hp > 0 }.forEach { enemy ->
            applyDamageToEnemy(enemy, CombatAttacks.ECLIPSE.damage + (equippedWeapon.baseDamageBonus * 2), isCrit = true, isParry = false, knockback = 70f)
            spawnSparks(enemy.x, enemy.y, ShadowPurpleLight, 20)
        }
    }

    private fun executePlayerAttack(attack: AttackData) {
        val rad = player.facingAngle * PI / 180.0
        val attackDirX = cos(rad).toFloat()
        val attackDirY = sin(rad).toFloat()

        // Check enemies in swing arc
        for (enemy in enemies) {
            if (enemy.hp <= 0) continue

            val dx = enemy.x - player.x
            val dy = enemy.y - player.y
            val dist = sqrt(dx * dx + dy * dy)

            if (dist <= attack.range) {
                // Angle check
                val enemyAngle = (atan2(dy, dx) * 180f / PI).toFloat()
                var angleDiff = abs(player.facingAngle - enemyAngle)
                if (angleDiff > 180f) angleDiff = 360f - angleDiff

                if (angleDiff <= attack.sweepAngle / 2f || attack.sweepAngle >= 360f) {
                    val isCrit = Math.random() < equippedWeapon.critChance
                    val critMult = if (isCrit) 1.8f else 1.0f
                    val comboMult = player.comboDamageMultiplier
                    val totalDmg = (attack.damage + equippedWeapon.baseDamageBonus) * critMult * comboMult

                    applyDamageToEnemy(enemy, totalDmg, isCrit, isParry = attack == CombatAttacks.PARRY_COUNTER, knockback = attack.knockback)

                    // Shadow energy gain
                    player.shadowEnergy = (player.shadowEnergy + attack.shadowEnergyGain * equippedWeapon.shadowGainBonus).coerceAtMost(player.maxShadowEnergy)
                }
            }
        }
    }

    private fun applyDamageToEnemy(enemy: Enemy, rawDamage: Float, isCrit: Boolean, isParry: Boolean, knockback: Float) {
        var dmg = rawDamage
        if (enemy.shieldHp > 0) {
            if (enemy.shieldHp >= dmg) {
                enemy.shieldHp -= dmg
                dmg = 0f
            } else {
                dmg -= enemy.shieldHp
                enemy.shieldHp = 0f
            }
        }

        enemy.hp = (enemy.hp - dmg).coerceAtLeast(0f)
        player.damageDealtTotal += dmg

        // Combo increment
        player.comboCount++
        player.comboTimerMs = 3000L
        if (player.comboCount > player.highestCombo) {
            player.highestCombo = player.comboCount
        }
        player.score += (dmg * 10 * player.comboCount).toInt()

        // Stagger & knockback
        enemy.state = EnemyAIState.STAGGERED
        enemy.staggerTimerMs = if (isCrit || isParry) 700L else 350L
        val rad = (player.facingAngle * PI / 180.0)
        enemy.vx = (cos(rad) * knockback * 5f).toFloat()
        enemy.vy = (sin(rad) * knockback * 5f).toFloat()

        triggerScreenShake(if (isCrit) 16f else 8f)
        onHapticImpact(isCrit)
        soundManager.playLightSlash()

        addDamagePopup(
            enemy.x,
            enemy.y - 30f,
            if (isCrit) "CRIT ${dmg.toInt()}!" else "${dmg.toInt()}",
            if (isCrit) ShadowGold else TextPrimary,
            isCrit = isCrit,
            isParry = isParry
        )

        spawnSparks(enemy.x, enemy.y, if (isCrit) ShadowGold else ShadowPurpleLight, if (isCrit) 14 else 7)

        if (enemy.hp <= 0) {
            player.kills++
            soundManager.playEnemyHurt()
            spawnShockwave(enemy.x, enemy.y, enemy.type.color, 80f)
        }
    }

    private fun triggerScreenShake(magnitude: Float) {
        cameraShake = magnitude.coerceAtMost(35f)
    }

    private fun spawnAmbientParticle(initial: Boolean) {
        val arenaBound = 360f
        val x = (Math.random() * arenaBound * 2 - arenaBound).toFloat()
        val y = if (initial) (Math.random() * arenaBound * 2 - arenaBound).toFloat() else -arenaBound
        val color = arena.ambientGlow

        particles.add(
            Particle(
                id = nextParticleId++,
                x = x,
                y = y,
                vx = (Math.random() * 20 - 10).toFloat(),
                vy = (Math.random() * 25 + 15).toFloat(),
                color = color,
                size = (4..8).random().toFloat(),
                lifeMs = 4000L,
                maxLifeMs = 4000L,
                type = arena.particleType,
                rotation = (Math.random() * 360).toFloat(),
                rotSpeed = (Math.random() * 60 - 30).toFloat()
            )
        )
    }

    private fun spawnSparks(x: Float, y: Float, color: Color, count: Int) {
        for (i in 0 until count) {
            val angle = Math.random() * 2 * PI
            val speed = (Math.random() * 120 + 40).toFloat()
            particles.add(
                Particle(
                    id = nextParticleId++,
                    x = x,
                    y = y,
                    vx = (cos(angle) * speed).toFloat(),
                    vy = (sin(angle) * speed).toFloat(),
                    color = color,
                    size = (3..6).random().toFloat(),
                    lifeMs = 280L,
                    maxLifeMs = 280L,
                    type = ParticleType.SPARK
                )
            )
        }
    }

    private fun spawnShockwave(x: Float, y: Float, color: Color, radius: Float) {
        particles.add(
            Particle(
                id = nextParticleId++,
                x = x,
                y = y,
                vx = 0f,
                vy = 0f,
                color = color,
                size = radius,
                lifeMs = 350L,
                maxLifeMs = 350L,
                type = ParticleType.PARRY_SHOCKWAVE
            )
        )
    }

    private fun spawnGhostClone(x: Float, y: Float, angle: Float) {
        particles.add(
            Particle(
                id = nextParticleId++,
                x = x,
                y = y,
                vx = 0f,
                vy = 0f,
                color = ShadowPurple,
                size = 32f,
                lifeMs = 400L,
                maxLifeMs = 400L,
                type = ParticleType.CLONE_GHOST,
                rotation = angle
            )
        )
    }

    private fun addDamagePopup(x: Float, y: Float, text: String, color: Color, isCrit: Boolean, isParry: Boolean) {
        damagePopups.add(
            DamagePopup(
                id = nextPopupId++,
                x = x + (Math.random() * 16 - 8).toFloat(),
                y = y,
                text = text,
                color = color,
                isCrit = isCrit,
                isParry = isParry
            )
        )
    }

    private fun dist(x1: Float, y1: Float, x2: Float, y2: Float): Float {
        val dx = x2 - x1
        val dy = y2 - y1
        return sqrt(dx * dx + dy * dy)
    }

    fun calculateResult(): MissionResult {
        val timeSec = (battleTimeElapsedMs / 1000f).toInt()
        var stars = 1
        if (isVictory) {
            stars = 2
            if (player.hp >= player.maxHp * 0.5f) stars++
            if (player.highestCombo >= 6) stars++
            if (player.parryCount >= 2 || timeSec < timeLimitSec * 0.7f) stars++
        }

        val baseGold = if (isVictory) 300 else 80
        val baseExp = if (isVictory) 500 else 120
        val goldEarned = baseGold + (player.highestCombo * 15) + (player.parryCount * 25)
        val expEarned = baseExp + (player.kills * 50)

        return MissionResult(
            stars = stars,
            timeElapsedSec = timeSec,
            damageTaken = player.damageTakenTotal,
            highestCombo = player.highestCombo,
            parryCount = player.parryCount,
            score = player.score,
            goldEarned = goldEarned,
            expEarned = expEarned,
            isVictory = isVictory
        )
    }
}
