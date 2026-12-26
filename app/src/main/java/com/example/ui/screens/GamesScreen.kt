package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.LuckyGiftUiState
import com.example.ui.components.CompactTopBar
import com.example.ui.components.StatusPill
import com.example.ui.theme.ArenaHorizon
import com.example.ui.theme.ArenaSkyBottom
import com.example.ui.theme.ArenaSkyTop
import com.example.ui.theme.BlueHighlight
import com.example.ui.theme.CoralRed
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldInk
import com.example.ui.theme.GoldWarm
import com.example.ui.theme.LuckyTheme
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.RoyalBlueBright
import com.example.ui.theme.SapphireBlue
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private const val WORLD_W = 600f
private const val WORLD_H = 380f
private const val ROUND_SECONDS = 30
private const val INITIAL_LIVES = 3

private data class FallingObject(
    val id: Int,
    var x: Float,
    var y: Float,
    val speed: Float,
    val isBomb: Boolean,
    val variant: Int,
    var rotation: Float,
    val rotationSpeed: Float
)

private data class Particle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var life: Float,
    val color: Color,
    val radius: Float
)

@Composable
fun GamesScreen(
    uiState: LuckyGiftUiState,
    onStartGame: () -> Unit,
    onRoundFinished: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        CompactTopBar(
            title = stringResource(R.string.games_title),
            coins = uiState.coins
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.games_subtitle),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .widthIn(max = 650.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp)
            )

            GamePromoCard(
                bestScore = uiState.bestScore,
                roundsPlayed = uiState.roundsPlayed,
                isPlaying = uiState.isGameActive,
                onStartClick = onStartGame,
                modifier = Modifier.widthIn(max = 650.dp)
            )

            AnimatedVisibility(
                visible = uiState.isGameActive,
                enter = fadeIn() + scaleIn(initialScale = 0.96f),
                exit = fadeOut()
            ) {
                key(uiState.gameSessionId) {
                    GiftCatcherArena(
                        onFinish = onRoundFinished,
                        modifier = Modifier.widthIn(max = 650.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun GamePromoCard(
    bestScore: Int,
    roundsPlayed: Int,
    isPlaying: Boolean,
    onStartClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = NavyDeep,
        shadowElevation = 5.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(NavyDeep, SapphireBlue, RoyalBlueBright)
                    )
                )
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SportsEsports,
                            contentDescription = null,
                            tint = GoldBright,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Text(
                        text = stringResource(R.string.game_catcher_title),
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color.White
                    )
                }
                StatusPill(
                    text = stringResource(R.string.game_best_pill, bestScore),
                    containerColor = Color.White.copy(alpha = 0.16f),
                    contentColor = Color.White
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = stringResource(R.string.game_catcher_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = BlueHighlight
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onStartClick,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GoldBright,
                        contentColor = GoldInk
                    ),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("start_game_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(
                            if (isPlaying) R.string.game_play_again else R.string.game_start
                        ),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black)
                    )
                }

                StatusPill(
                    text = stringResource(R.string.game_rounds_pill, roundsPlayed),
                    containerColor = Color.White.copy(alpha = 0.14f),
                    contentColor = BlueHighlight
                )
            }
        }
    }
}

@Composable
private fun GiftCatcherArena(
    onFinish: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val extended = LuckyTheme.colors
    val arenaCd = stringResource(R.string.game_canvas_cd)

    var score by remember { mutableIntStateOf(0) }
    var lives by remember { mutableIntStateOf(INITIAL_LIVES) }
    var secondsLeft by remember { mutableIntStateOf(ROUND_SECONDS) }
    var basketX by remember { mutableFloatStateOf(WORLD_W / 2f) }
    var basketBounce by remember { mutableFloatStateOf(0f) }
    var frameClock by remember { mutableFloatStateOf(0f) }
    var elapsedSeconds by remember { mutableFloatStateOf(0f) }
    var spawnAccumulator by remember { mutableFloatStateOf(0f) }
    var flashRedAlpha by remember { mutableFloatStateOf(0f) }
    var nextId by remember { mutableIntStateOf(1) }
    var roundEnded by remember { mutableIntStateOf(0) }

    val items = remember { mutableStateListOf<FallingObject>() }
    val particles = remember { mutableStateListOf<Particle>() }

    fun finishOnce() {
        if (roundEnded == 0) {
            roundEnded = 1
            onFinish(score)
        }
    }

    BackHandler {
        finishOnce()
    }

    LaunchedEffect(Unit) {
        var lastNanos = 0L
        while (roundEnded == 0) {
            withFrameNanos { nanos ->
                if (lastNanos == 0L) {
                    lastNanos = nanos
                    return@withFrameNanos
                }
                val dtSec = ((nanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                lastNanos = nanos
                val step = dtSec * 60f

                frameClock += dtSec
                elapsedSeconds += dtSec

                val remaining = (ROUND_SECONDS - elapsedSeconds.toInt()).coerceAtLeast(0)
                if (remaining != secondsLeft) {
                    secondsLeft = remaining
                }
                if (elapsedSeconds >= ROUND_SECONDS) {
                    finishOnce()
                    return@withFrameNanos
                }

                // Spawn falling gifts and bombs steadily (difficulty gently ramps up)
                spawnAccumulator += dtSec
                val spawnInterval = (0.58f - (elapsedSeconds / 110f)).coerceAtLeast(0.32f)
                if (spawnAccumulator >= spawnInterval) {
                    spawnAccumulator = 0f
                    val isBomb = Random.nextFloat() < 0.24f
                    val speed = 2.6f + Random.nextFloat() * 2.2f + (elapsedSeconds / 25f)
                    items.add(
                        FallingObject(
                            id = nextId++,
                            x = 34f + Random.nextFloat() * (WORLD_W - 68f),
                            y = -28f,
                            speed = speed,
                            isBomb = isBomb,
                            variant = Random.nextInt(3),
                            rotation = Random.nextFloat() * 14f - 7f,
                            rotationSpeed = (Random.nextFloat() - 0.5f) * 1.4f
                        )
                    )
                }

                // Move items and check basket collision
                val iterator = items.iterator()
                while (iterator.hasNext()) {
                    val obj = iterator.next()
                    obj.y += obj.speed * step
                    obj.rotation += obj.rotationSpeed * step * 0.4f

                    val caughtY = obj.y in 312f..360f
                    val caughtX = kotlin.math.abs(obj.x - basketX) < 58f
                    if (caughtY && caughtX) {
                        iterator.remove()
                        if (obj.isBomb) {
                            lives = (lives - 1).coerceAtLeast(0)
                            flashRedAlpha = 0.4f
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            spawnBurst(
                                target = particles,
                                x = obj.x,
                                y = 328f,
                                colors = listOf(CoralRed, GoldBright, Color.DarkGray),
                                count = 14
                            )
                            if (lives <= 0) {
                                finishOnce()
                                return@withFrameNanos
                            }
                        } else {
                            score += 1
                            basketBounce = 1f
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            spawnBurst(
                                target = particles,
                                x = obj.x,
                                y = 325f,
                                colors = listOf(GoldBright, SapphireBlue, EmeraldBright, Color.White),
                                count = 12
                            )
                        }
                    } else if (obj.y > WORLD_H + 40f) {
                        iterator.remove()
                    }
                }

                // Animate particles
                val pIt = particles.iterator()
                while (pIt.hasNext()) {
                    val p = pIt.next()
                    p.x += p.vx * step
                    p.y += p.vy * step
                    p.vy += 0.14f * step
                    p.life -= dtSec * 2.1f
                    if (p.life <= 0f) {
                        pIt.remove()
                    }
                }

                // Decay bounce & flash
                basketBounce = (basketBounce - dtSec * 6f).coerceAtLeast(0f)
                flashRedAlpha = (flashRedAlpha - dtSec * 1.8f).coerceAtLeast(0f)
            }
        }
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, extended.cardBorder),
        shadowElevation = 4.dp
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Top HUD
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CardGiftcard,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = stringResource(R.string.game_score_label, score),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = if (secondsLeft <= 5) CoralRed else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = stringResource(R.string.game_time_label, secondsLeft),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = if (secondsLeft <= 5) CoralRed else MaterialTheme.colorScheme.onSurface
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    repeat(INITIAL_LIVES) { idx ->
                        val active = idx < lives
                        Icon(
                            imageVector = if (active) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = stringResource(
                                if (active) R.string.cd_life_active else R.string.cd_life_lost
                            ),
                            tint = if (active) CoralRed else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Playable Canvas Arena
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(WORLD_W / WORLD_H)
                    .clip(RoundedCornerShape(16.dp))
                    .background(ArenaSkyBottom)
                    .semantics { contentDescription = arenaCd }
                    .pointerInput(Unit) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            val widthPx = size.width.toFloat().coerceAtLeast(1f)
                            basketX = (down.position.x / widthPx * WORLD_W).coerceIn(50f, WORLD_W - 50f)
                            down.consume()

                            while (true) {
                                val event = awaitPointerEvent()
                                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                if (!change.pressed) break
                                basketX = (change.position.x / widthPx * WORLD_W).coerceIn(50f, WORLD_W - 50f)
                                change.consume()
                            }
                        }
                    }
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("game_arena_canvas")
                ) {
                    val sx = size.width / WORLD_W
                    val sy = size.height / WORLD_H

                    // Sky Gradient
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(ArenaSkyTop, ArenaSkyBottom, ArenaHorizon)
                        )
                    )

                    // Drifting decorative clouds
                    drawCloud(
                        cx = ((frameClock * 14f + 90f) % (WORLD_W + 140f) - 70f) * sx,
                        cy = 62f * sy,
                        scale = sx * 0.9f
                    )
                    drawCloud(
                        cx = ((frameClock * 9f + 360f) % (WORLD_W + 160f) - 80f) * sx,
                        cy = 112f * sy,
                        scale = sx * 1.1f
                    )
                    drawCloud(
                        cx = ((frameClock * 11f + 220f) % (WORLD_W + 150f) - 75f) * sx,
                        cy = 175f * sy,
                        scale = sx * 0.7f
                    )

                    // Subtle ground lane
                    drawRect(
                        color = SapphireBlue.copy(alpha = 0.08f),
                        topLeft = Offset(0f, 344f * sy),
                        size = Size(size.width, 36f * sy)
                    )

                    // Falling objects
                    items.forEach { obj ->
                        val px = obj.x * sx
                        val py = obj.y * sy
                        rotate(degrees = obj.rotation, pivot = Offset(px, py)) {
                            if (obj.isBomb) {
                                drawBomb(px = px, py = py, scale = sx, time = frameClock)
                            } else {
                                drawGiftBox(px = px, py = py, scale = sx, variant = obj.variant)
                            }
                        }
                    }

                    // Particles
                    particles.forEach { p ->
                        drawCircle(
                            color = p.color.copy(alpha = p.life.coerceIn(0f, 1f)),
                            radius = p.radius * sx,
                            center = Offset(p.x * sx, p.y * sy)
                        )
                    }

                    // Catcher Basket
                    drawBasket(
                        cx = basketX * sx,
                        cy = (336f + basketBounce * 5f) * sy,
                        sx = sx,
                        sy = sy
                    )

                    // Red hit flash overlay
                    if (flashRedAlpha > 0f) {
                        drawRect(color = CoralRed.copy(alpha = flashRedAlpha))
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = stringResource(R.string.game_hint_drag),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = { finishOnce() },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = extended.subtlePillBg,
                    contentColor = extended.subtlePillText
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("end_round_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Stop,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.game_end_round),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

private fun spawnBurst(
    target: MutableList<Particle>,
    x: Float,
    y: Float,
    colors: List<Color>,
    count: Int
) {
    repeat(count) { i ->
        val angle = (i.toFloat() / count) * 2f * PI.toFloat() + Random.nextFloat() * 0.4f
        val speed = 1.6f + Random.nextFloat() * 3.4f
        target.add(
            Particle(
                x = x,
                y = y,
                vx = cos(angle) * speed,
                vy = sin(angle) * speed - 1.8f,
                life = 0.85f + Random.nextFloat() * 0.35f,
                color = colors[i % colors.size],
                radius = 4f + Random.nextFloat() * 3.5f
            )
        )
    }
}

private fun DrawScope.drawCloud(cx: Float, cy: Float, scale: Float) {
    val c = Color.White.copy(alpha = 0.72f)
    drawCircle(c, radius = 22f * scale, center = Offset(cx, cy))
    drawCircle(c, radius = 17f * scale, center = Offset(cx - 19f * scale, cy + 5f * scale))
    drawCircle(c, radius = 16f * scale, center = Offset(cx + 20f * scale, cy + 6f * scale))
    drawRoundRect(
        color = c,
        topLeft = Offset(cx - 26f * scale, cy + 4f * scale),
        size = Size(52f * scale, 18f * scale),
        cornerRadius = CornerRadius(10f * scale, 10f * scale)
    )
}

private fun DrawScope.drawGiftBox(px: Float, py: Float, scale: Float, variant: Int) {
    val (boxColor, ribbonColor) = when (variant) {
        0 -> RoyalBlueBright to GoldBright
        1 -> EmeraldGreen to GoldBright
        else -> GoldWarm to SapphireBlue
    }
    val w = 36f * scale
    val h = 32f * scale
    val left = px - w / 2f
    val top = py - h / 2f

    // Soft drop shadow
    drawRoundRect(
        color = NavyDeep.copy(alpha = 0.14f),
        topLeft = Offset(left + 2f * scale, top + 4f * scale),
        size = Size(w, h),
        cornerRadius = CornerRadius(6f * scale, 6f * scale)
    )
    // Box body
    drawRoundRect(
        color = boxColor,
        topLeft = Offset(left, top + 5f * scale),
        size = Size(w, h - 5f * scale),
        cornerRadius = CornerRadius(6f * scale, 6f * scale)
    )
    // Box lid
    drawRoundRect(
        color = boxColor.copy(alpha = 0.92f),
        topLeft = Offset(left - 2.5f * scale, top),
        size = Size(w + 5f * scale, 10f * scale),
        cornerRadius = CornerRadius(4f * scale, 4f * scale)
    )
    // Vertical ribbon
    drawRect(
        color = ribbonColor,
        topLeft = Offset(px - 4f * scale, top),
        size = Size(8f * scale, h)
    )
    // Horizontal ribbon on lid
    drawRect(
        color = ribbonColor,
        topLeft = Offset(left - 2.5f * scale, top + 3f * scale),
        size = Size(w + 5f * scale, 4f * scale)
    )
    // Bow loops
    val bowPath = Path().apply {
        moveTo(px, top + 1f * scale)
        cubicTo(px - 10f * scale, top - 11f * scale, px - 14f * scale, top - 1f * scale, px, top + 1f * scale)
        cubicTo(px + 10f * scale, top - 11f * scale, px + 14f * scale, top - 1f * scale, px, top + 1f * scale)
    }
    drawPath(bowPath, color = ribbonColor, style = Stroke(width = 3.5f * scale, cap = StrokeCap.Round))
    drawCircle(color = ribbonColor, radius = 3.2f * scale, center = Offset(px, top + 1f * scale))
}

private fun DrawScope.drawBomb(px: Float, py: Float, scale: Float, time: Float) {
    val radius = 17f * scale
    // Shadow
    drawCircle(
        color = NavyDeep.copy(alpha = 0.16f),
        radius = radius,
        center = Offset(px + 2f * scale, py + 4f * scale)
    )
    // Fuse stem
    val fusePath = Path().apply {
        moveTo(px + 4f * scale, py - radius + 2f * scale)
        quadraticTo(
            px + 12f * scale,
            py - radius - 10f * scale,
            px + 18f * scale,
            py - radius - 6f * scale
        )
    }
    drawPath(
        path = fusePath,
        color = Color(0xFF7B5E3C),
        style = Stroke(width = 3f * scale, cap = StrokeCap.Round)
    )
    // Glowing animated spark
    val pulse = 1f + 0.25f * sin(time * 22f)
    drawCircle(
        color = GoldBright,
        radius = 5.5f * scale * pulse,
        center = Offset(px + 18f * scale, py - radius - 6f * scale)
    )
    drawCircle(
        color = CoralRed,
        radius = 3.2f * scale,
        center = Offset(px + 18f * scale, py - radius - 6f * scale)
    )
    // Metallic dark sphere
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF535B6E), Color(0xFF1F2430)),
            center = Offset(px - 5f * scale, py - 5f * scale),
            radius = radius * 1.4f
        ),
        radius = radius,
        center = Offset(px, py)
    )
    // Cap
    drawRoundRect(
        color = Color(0xFF2D3342),
        topLeft = Offset(px - 6f * scale, py - radius - 3f * scale),
        size = Size(12f * scale, 6f * scale),
        cornerRadius = CornerRadius(2f * scale, 2f * scale)
    )
    // Specular highlight
    drawCircle(
        color = Color.White.copy(alpha = 0.35f),
        radius = 4f * scale,
        center = Offset(px - 6f * scale, py - 6f * scale)
    )
}

private fun DrawScope.drawBasket(cx: Float, cy: Float, sx: Float, sy: Float) {
    val w = 98f * sx
    val h = 24f * sy
    val left = cx - w / 2f
    val top = cy - h / 2f

    // Ground shadow
    drawOval(
        color = NavyDeep.copy(alpha = 0.16f),
        topLeft = Offset(left + 6f * sx, top + h - 3f * sy),
        size = Size(w - 12f * sx, 9f * sy)
    )
    // Navy catcher tray body
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(RoyalBlueBright, NavyDeep),
            startY = top,
            endY = top + h
        ),
        topLeft = Offset(left, top),
        size = Size(w, h),
        cornerRadius = CornerRadius(10f * sx, 10f * sy)
    )
    // Gold glowing rim accent
    drawRoundRect(
        color = GoldBright,
        topLeft = Offset(left + 9f * sx, top + 4f * sy),
        size = Size(w - 18f * sx, 7f * sy),
        cornerRadius = CornerRadius(4f * sx, 4f * sy)
    )
    // Crisp white specular line
    drawLine(
        color = Color.White.copy(alpha = 0.55f),
        start = Offset(left + 12f * sx, top + 2.5f * sy),
        end = Offset(left + w - 12f * sx, top + 2.5f * sy),
        strokeWidth = 2f * sy,
        cap = StrokeCap.Round
    )
}
