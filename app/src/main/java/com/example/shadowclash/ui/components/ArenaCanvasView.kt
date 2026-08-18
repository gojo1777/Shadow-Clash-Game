package com.example.shadowclash.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.shadowclash.engine.CombatEngine
import com.example.shadowclash.model.*
import com.example.shadowclash.ui.theme.*
import kotlin.math.*

@OptIn(ExperimentalTextApi::class)
@Composable
fun ArenaCanvasView(
    combatEngine: CombatEngine,
    textMeasurer: TextMeasurer,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val centerX = size.width / 2f
        val centerY = size.height / 2f

        // Camera offset calculation with screen shake
        val shakeX = if (combatEngine.cameraShake > 0) (Math.random() * combatEngine.cameraShake * 2 - combatEngine.cameraShake).toFloat() else 0f
        val shakeY = if (combatEngine.cameraShake > 0) (Math.random() * combatEngine.cameraShake * 2 - combatEngine.cameraShake).toFloat() else 0f

        val viewOffsetX = centerX - combatEngine.cameraX + shakeX
        val viewOffsetY = centerY - combatEngine.cameraY + shakeY

        // 1. Draw Arena Floor & Grid
        drawArenaFloor(combatEngine, viewOffsetX, viewOffsetY)

        // 2. Draw Environmental / Ambient & Combat Particles (Floor level)
        drawFloorParticles(combatEngine, viewOffsetX, viewOffsetY)

        // 3. Draw Enemy Attack Telegraphs (Ground warnings)
        drawEnemyTelegraphs(combatEngine, viewOffsetX, viewOffsetY)

        // 4. Draw Projectiles
        drawProjectiles(combatEngine, viewOffsetX, viewOffsetY)

        // 5. Draw Enemies
        drawEnemies(combatEngine, viewOffsetX, viewOffsetY)

        // 6. Draw Player (Kairo)
        drawPlayer(combatEngine, viewOffsetX, viewOffsetY)

        // 7. Draw Air Particles & Slash Arcs
        drawAirParticlesAndVFX(combatEngine, viewOffsetX, viewOffsetY)

        // 8. Draw Damage Popups & Parry Badges
        drawDamagePopups(combatEngine, viewOffsetX, viewOffsetY, textMeasurer)
    }
}

private fun DrawScope.drawArenaFloor(combatEngine: CombatEngine, viewOffsetX: Float, viewOffsetY: Float) {
    val theme = combatEngine.arena
    val arenaRadius = 390f

    // Dark background void
    drawRect(color = ShadowBlack)

    // Arena Floor Circle / Hexagon
    val arenaCenter = Offset(viewOffsetX, viewOffsetY)
    drawCircle(
        color = theme.floorColor,
        radius = arenaRadius,
        center = arenaCenter
    )

    // Floor Grid lines
    val step = 60f
    for (gx in -6..6) {
        val lineX = viewOffsetX + gx * step
        val lineYStart = viewOffsetY - arenaRadius
        val lineYEnd = viewOffsetY + arenaRadius
        drawLine(
            color = theme.gridColor.copy(alpha = 0.45f),
            start = Offset(lineX, lineYStart),
            end = Offset(lineX, lineYEnd),
            strokeWidth = 1.2f
        )
    }
    for (gy in -6..6) {
        val lineY = viewOffsetY + gy * step
        val lineXStart = viewOffsetX - arenaRadius
        val lineXEnd = viewOffsetX + arenaRadius
        drawLine(
            color = theme.gridColor.copy(alpha = 0.45f),
            start = Offset(lineXStart, lineY),
            end = Offset(lineXEnd, lineY),
            strokeWidth = 1.2f
        )
    }

    // Outer Boundary Glow Ring
    drawCircle(
        color = theme.ambientGlow.copy(alpha = 0.35f),
        radius = arenaRadius,
        center = arenaCenter,
        style = Stroke(width = 8f)
    )
    drawCircle(
        color = theme.ambientGlow.copy(alpha = 0.8f),
        radius = arenaRadius - 4f,
        center = arenaCenter,
        style = Stroke(width = 2.5f)
    )
}

private fun DrawScope.drawFloorParticles(combatEngine: CombatEngine, viewOffsetX: Float, viewOffsetY: Float) {
    for (p in combatEngine.particles) {
        if (p.type in listOf(ParticleType.CHERRY_BLOSSOM, ParticleType.SHADOW_EMBER, ParticleType.VOID_DUST, ParticleType.CLONE_GHOST)) {
            val screenX = viewOffsetX + p.x
            val screenY = viewOffsetY + p.y

            if (p.type == ParticleType.CLONE_GHOST) {
                // Draw shadow decoy ghost
                drawCircle(
                    color = ShadowPurple.copy(alpha = p.alpha * 0.5f),
                    radius = p.size,
                    center = Offset(screenX, screenY)
                )
            } else {
                drawCircle(
                    color = p.color.copy(alpha = p.alpha * 0.7f),
                    radius = p.size,
                    center = Offset(screenX, screenY)
                )
            }
        }
    }
}

private fun DrawScope.drawEnemyTelegraphs(combatEngine: CombatEngine, viewOffsetX: Float, viewOffsetY: Float) {
    for (enemy in combatEngine.enemies) {
        if (enemy.hp <= 0 || enemy.state != EnemyAIState.TELEGRAPHING) continue

        val ex = viewOffsetX + enemy.x
        val ey = viewOffsetY + enemy.y
        val progress = 1f - (enemy.telegraphTimerMs.toFloat() / enemy.telegraphDurationMs.toFloat()).coerceIn(0f, 1f)

        val warningRadius = if (enemy.type.isBoss) 85f else 55f

        // Pulsing warning circle on ground
        drawCircle(
            color = ShadowCrimson.copy(alpha = 0.2f * progress + 0.1f),
            radius = warningRadius * progress,
            center = Offset(ex, ey)
        )
        drawCircle(
            color = ShadowCrimson.copy(alpha = 0.8f),
            radius = warningRadius,
            center = Offset(ex, ey),
            style = Stroke(width = 2.5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f))
        )

        // Directional red attack flash cone towards player
        val rad = enemy.facingAngle * PI / 180.0
        val coneLen = warningRadius * 1.3f
        val endX = ex + (cos(rad) * coneLen).toFloat()
        val endY = ey + (sin(rad) * coneLen).toFloat()
        drawLine(
            color = ShadowCrimson,
            start = Offset(ex, ey),
            end = Offset(endX, endY),
            strokeWidth = 4f
        )
    }
}

private fun DrawScope.drawProjectiles(combatEngine: CombatEngine, viewOffsetX: Float, viewOffsetY: Float) {
    for (proj in combatEngine.projectiles) {
        val px = viewOffsetX + proj.x
        val py = viewOffsetY + proj.y

        // Glowing projectile body
        drawCircle(
            color = proj.color.copy(alpha = 0.4f),
            radius = proj.radius * 2f,
            center = Offset(px, py)
        )
        drawCircle(
            color = proj.color,
            radius = proj.radius,
            center = Offset(px, py)
        )
        drawCircle(
            color = Color.White,
            radius = proj.radius * 0.45f,
            center = Offset(px, py)
        )
    }
}

private fun DrawScope.drawEnemies(combatEngine: CombatEngine, viewOffsetX: Float, viewOffsetY: Float) {
    for (enemy in combatEngine.enemies) {
        if (enemy.hp <= 0) continue

        val ex = viewOffsetX + enemy.x
        val ey = viewOffsetY + enemy.y
        val bodyRadius = if (enemy.type.isBoss) 24f else 16f

        // Shadow under enemy
        drawOval(
            color = Color(0x66000000),
            topLeft = Offset(ex - bodyRadius * 1.2f, ey + bodyRadius * 0.4f),
            size = Size(bodyRadius * 2.4f, bodyRadius * 0.9f)
        )

        // Boss Phase Aura
        if (enemy.type.isBoss) {
            val auraColor = if (enemy.phase >= 3) ShadowCrimson else ShadowGold
            drawCircle(
                color = auraColor.copy(alpha = 0.25f),
                radius = bodyRadius + 14f,
                center = Offset(ex, ey)
            )
            drawCircle(
                color = auraColor.copy(alpha = 0.7f),
                radius = bodyRadius + 10f,
                center = Offset(ex, ey),
                style = Stroke(width = 2f)
            )
        }

        // Enemy Body (Armor)
        val bodyColor = if (enemy.state == EnemyAIState.STAGGERED) Color(0xFFFBBF24) else enemy.type.color
        drawCircle(
            color = bodyColor,
            radius = bodyRadius,
            center = Offset(ex, ey)
        )
        drawCircle(
            color = ShadowDark,
            radius = bodyRadius * 0.7f,
            center = Offset(ex, ey)
        )

        // Enemy Direction Facing Indicator / Weapon
        val rad = enemy.facingAngle * PI / 180.0
        val weaponLen = bodyRadius * 1.6f
        val wx = ex + (cos(rad) * weaponLen).toFloat()
        val wy = ey + (sin(rad) * weaponLen).toFloat()
        drawLine(
            color = enemy.type.color,
            start = Offset(ex, ey),
            end = Offset(wx, wy),
            strokeWidth = if (enemy.type.isBoss) 4.5f else 3f
        )

        // Health Bar above enemy
        val barWidth = if (enemy.type.isBoss) 65f else 38f
        val barHeight = 5f
        val barX = ex - barWidth / 2f
        val barY = ey - bodyRadius - 16f
        val hpRatio = (enemy.hp / enemy.maxHp).coerceIn(0f, 1f)

        drawRoundRect(
            color = Color(0x99000000),
            topLeft = Offset(barX - 1f, barY - 1f),
            size = Size(barWidth + 2f, barHeight + 2f),
            cornerRadius = CornerRadius(2f, 2f)
        )
        drawRoundRect(
            color = if (enemy.type.isBoss) ShadowCrimson else ShadowGold,
            topLeft = Offset(barX, barY),
            size = Size(barWidth * hpRatio, barHeight),
            cornerRadius = CornerRadius(2f, 2f)
        )
    }
}

private fun DrawScope.drawPlayer(combatEngine: CombatEngine, viewOffsetX: Float, viewOffsetY: Float) {
    val player = combatEngine.player
    val px = viewOffsetX + player.x
    val py = viewOffsetY + player.y
    val bodyRadius = 18f

    // Ground Shadow
    drawOval(
        color = Color(0x88000000),
        topLeft = Offset(px - bodyRadius * 1.3f, py + bodyRadius * 0.4f),
        size = Size(bodyRadius * 2.6f, bodyRadius)
    )

    // Parry Stance Barrier Bubble
    if (player.action == PlayerAction.PARRY_STANCE && player.isParryWindowActive) {
        drawCircle(
            color = ShadowGold.copy(alpha = 0.35f),
            radius = bodyRadius + 18f,
            center = Offset(px, py)
        )
        drawCircle(
            color = ShadowGold,
            radius = bodyRadius + 16f,
            center = Offset(px, py),
            style = Stroke(width = 3.5f)
        )
    }

    // Invulnerability shimmer (Dodge / Void Step)
    if (player.isInvulnerable) {
        drawCircle(
            color = ShadowPurpleLight.copy(alpha = 0.4f),
            radius = bodyRadius + 12f,
            center = Offset(px, py)
        )
    }

    // Player Body: Kairo Shadow Armor
    drawCircle(
        color = ShadowDark,
        radius = bodyRadius,
        center = Offset(px, py)
    )
    drawCircle(
        color = combatEngine.equippedWeapon.bladeColor.copy(alpha = 0.8f),
        radius = bodyRadius * 0.6f,
        center = Offset(px, py)
    )
    // Ninja Visor slit
    val rad = player.facingAngle * PI / 180.0
    val visorX = px + (cos(rad) * bodyRadius * 0.5f).toFloat()
    val visorY = py + (sin(rad) * bodyRadius * 0.5f).toFloat()
    drawCircle(
        color = Color.White,
        radius = 3.5f,
        center = Offset(visorX, visorY)
    )

    // Katana Blade
    val katanaLen = bodyRadius * 2.1f
    val kx = px + (cos(rad) * katanaLen).toFloat()
    val ky = py + (sin(rad) * katanaLen).toFloat()
    drawLine(
        color = combatEngine.equippedWeapon.bladeColor,
        start = Offset(px, py),
        end = Offset(kx, ky),
        strokeWidth = 3.8f
    )

    // Dynamic Katana Slash Arcs
    if (player.action in listOf(PlayerAction.ATTACK_LIGHT_1, PlayerAction.ATTACK_LIGHT_2, PlayerAction.ATTACK_LIGHT_3, PlayerAction.ATTACK_HEAVY)) {
        val sweepRadius = katanaLen * 1.3f
        val arcStartAngle = player.facingAngle - 45f
        val arcSweep = if (player.action == PlayerAction.ATTACK_LIGHT_3) 180f else 90f

        drawArc(
            color = combatEngine.equippedWeapon.bladeColor.copy(alpha = 0.7f),
            startAngle = arcStartAngle,
            sweepAngle = arcSweep,
            useCenter = false,
            topLeft = Offset(px - sweepRadius, py - sweepRadius),
            size = Size(sweepRadius * 2f, sweepRadius * 2f),
            style = Stroke(width = 6f, cap = StrokeCap.Round)
        )
    }
}

private fun DrawScope.drawAirParticlesAndVFX(combatEngine: CombatEngine, viewOffsetX: Float, viewOffsetY: Float) {
    for (p in combatEngine.particles) {
        val screenX = viewOffsetX + p.x
        val screenY = viewOffsetY + p.y

        when (p.type) {
            ParticleType.SPARK -> {
                drawCircle(
                    color = p.color.copy(alpha = p.alpha),
                    radius = p.size * p.alpha,
                    center = Offset(screenX, screenY)
                )
            }
            ParticleType.PARRY_SHOCKWAVE -> {
                val progress = 1f - (p.lifeMs.toFloat() / p.maxLifeMs.toFloat())
                drawCircle(
                    color = p.color.copy(alpha = (1f - progress) * 0.8f),
                    radius = p.size * progress,
                    center = Offset(screenX, screenY),
                    style = Stroke(width = 4f * (1f - progress))
                )
            }
            ParticleType.BLOOD_MIST -> {
                drawCircle(
                    color = ShadowCrimson.copy(alpha = p.alpha * 0.6f),
                    radius = p.size,
                    center = Offset(screenX, screenY)
                )
            }
            else -> {}
        }
    }
}

@OptIn(ExperimentalTextApi::class)
private fun DrawScope.drawDamagePopups(
    combatEngine: CombatEngine,
    viewOffsetX: Float,
    viewOffsetY: Float,
    textMeasurer: TextMeasurer
) {
    for (popup in combatEngine.damagePopups) {
        val sx = viewOffsetX + popup.x
        val sy = viewOffsetY + popup.y
        val alpha = (popup.lifeMs.toFloat() / popup.maxLifeMs.toFloat()).coerceIn(0f, 1f)

        val fontSize = if (popup.isParry) 16.sp else if (popup.isCrit) 14.sp else 12.sp
        val textLayoutResult = textMeasurer.measure(
            text = AnnotatedString(popup.text),
            style = TextStyle(
                fontSize = fontSize,
                fontWeight = if (popup.isCrit || popup.isParry) FontWeight.Black else FontWeight.Bold,
                color = popup.color.copy(alpha = alpha)
            )
        )

        drawText(
            textLayoutResult = textLayoutResult,
            topLeft = Offset(sx - textLayoutResult.size.width / 2f, sy)
        )
    }
}
