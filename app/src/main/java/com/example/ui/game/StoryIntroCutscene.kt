package com.example.ui.game

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

data class StoryAct(
    val title: String,
    val subtitle: String,
    val description: String,
    val icon: String,
    val auraColor: Color
)

val storyActs = listOf(
    StoryAct(
        title = "GÖLGE DİYARI",
        subtitle = "BÖLÜM I: KADİM KRİSTALİN DÜŞÜŞÜ",
        description = "Yüzyıllar önce gökyüzünden alevler içinde düşen Mistik Rün Kristali, yer altı dünyasının abyssal derinliklerine çarptı...",
        icon = "☄️",
        auraColor = Color(0xFFE040FB)
    ),
    StoryAct(
        title = "KARANLIK UYANDI",
        subtitle = "BÖLÜM II: DEŞEN GÖLGELER",
        description = "Kristalin bozulan enerjisi, yer altı mağaralarında uyuyan gölge canavarlarını, Yarasaları ve dev Golem'i uyandırdı!",
        icon = "👹",
        auraColor = Color(0xFFFF5252)
    ),
    StoryAct(
        title = "KAYBOLAN ARAYICILAR",
        subtitle = "BÖLÜM III: KIRILAN MÜHÜR",
        description = "Diyarı korumaya giden madenci şövalyeler labirent mağaralarda kayboldu. Kadim mühür kırıldı ve gece yaratıkları yüzeye çıktı!",
        icon = "🗡️",
        auraColor = Color(0xFFFFB74D)
    ),
    StoryAct(
        title = "KADERİN ÇAĞRISI",
        subtitle = "BÖLÜM IV: SON MADENCİ ŞÖVALYE",
        description = "Gölge Diyarı'nın son umudu sensin! Derinliklere in, rün kristallerini ve madenleri topla, efsanevi silahlar üret ve karanlığı yok et!",
        icon = "🛡️",
        auraColor = Color(0xFF00E5FF)
    )
)

@Composable
fun StoryIntroCutscene(
    onFinishStory: () -> Unit
) {
    var totalTimeProgress by remember { mutableFloatStateOf(0f) }
    var currentActIndex by remember { mutableIntStateOf(0) }
    var displayedCharCount by remember { mutableIntStateOf(0) }

    val totalDurationSec = 28f

    LaunchedEffect(Unit) {
        val tickInterval = 40L // Smooth 25fps logic update
        while (totalTimeProgress < totalDurationSec) {
            delay(tickInterval)
            totalTimeProgress += tickInterval / 1000f

            val calculatedAct = ((totalTimeProgress / totalDurationSec) * storyActs.size).toInt().coerceIn(0, storyActs.size - 1)
            if (calculatedAct != currentActIndex) {
                currentActIndex = calculatedAct
                displayedCharCount = 0
            } else {
                val fullText = storyActs[currentActIndex].description
                if (displayedCharCount < fullText.length) {
                    displayedCharCount += 1
                }
            }
        }
        onFinishStory()
    }

    val currentAct = storyActs[currentActIndex]

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF08080C))
            .testTag("story_intro_cutscene")
    ) {
        // --- ANIMATED MINI-MOVIE CANVAS ---
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height
            val time = totalTimeProgress

            // Reusable paths
            val tempPath = Path()

            when (currentActIndex) {
                0 -> {
                    // --- SCENE 0: METEOR & RUNE CRYSTAL IMPACT ---
                    drawRect(
                        brush = Brush.verticalGradient(listOf(Color(0xFF0A0518), Color(0xFF1B0B2E), Color(0xFF05030A)))
                    )

                    // Stars
                    for (i in 0..50) {
                        val sx = (sin(i * 17.1f) * 0.5f + 0.5f) * width
                        val sy = (cos(i * 11.3f) * 0.5f + 0.5f) * (height * 0.6f)
                        val sAlpha = (sin(time * 3f + i) * 0.4f + 0.6f).coerceIn(0.2f, 1f)
                        drawCircle(color = Color.White.copy(alpha = sAlpha), radius = 1.8f, center = Offset(sx, sy))
                    }

                    // Mountains
                    tempPath.reset()
                    tempPath.moveTo(0f, height)
                    tempPath.lineTo(0f, height * 0.65f)
                    tempPath.lineTo(width * 0.25f, height * 0.55f)
                    tempPath.lineTo(width * 0.5f, height * 0.7f)
                    tempPath.lineTo(width * 0.75f, height * 0.52f)
                    tempPath.lineTo(width, height * 0.68f)
                    tempPath.lineTo(width, height)
                    tempPath.close()
                    drawPath(tempPath, color = Color(0xFF120B20))

                    // Falling Flaming Meteor
                    val meteorProgress = ((time % 7f) / 7f)
                    val meteorX = width * (1.1f - meteorProgress * 0.7f)
                    val meteorY = height * (0.1f + meteorProgress * 0.5f)

                    // Meteor Trail
                    for (t in 1..15) {
                        val trailX = meteorX + t * 14f
                        val trailY = meteorY - t * 10f
                        val trailRadius = (16 - t).toFloat()
                        drawCircle(
                            color = Color(0xFFFF5722).copy(alpha = (1f - t / 15f) * 0.8f),
                            radius = trailRadius,
                            center = Offset(trailX, trailY)
                        )
                    }

                    // Meteor Core
                    drawCircle(color = Color(0xFFFFEA00), radius = 22f, center = Offset(meteorX, meteorY))
                    drawCircle(color = Color.White, radius = 12f, center = Offset(meteorX, meteorY))

                    // Impact Shockwave Flash at Crater
                    val craterX = width * 0.4f
                    val craterY = height * 0.6f
                    val shockRadius = ((time * 80f) % 200f)
                    drawCircle(
                        color = Color(0xFFE040FB).copy(alpha = (1f - shockRadius / 200f).coerceIn(0f, 0.6f)),
                        radius = shockRadius,
                        center = Offset(craterX, craterY)
                    )
                }

                1 -> {
                    // --- SCENE 1: AWAKENING SHADOW MONSTERS ---
                    drawRect(
                        brush = Brush.verticalGradient(listOf(Color(0xFF030305), Color(0xFF140810), Color(0xFF020204)))
                    )

                    // Cavern Wall Shapes
                    for (i in 0..6) {
                        val cx = (i / 6f) * width
                        val cy = height * (0.3f + sin(i * 2f + time) * 0.05f)
                        drawCircle(color = Color(0xFF0F0814), radius = 140f, center = Offset(cx, cy))
                    }

                    // Glowing Red Eyes Opening in Darkness
                    val eyePairs = listOf(
                        Offset(width * 0.2f, height * 0.35f),
                        Offset(width * 0.75f, height * 0.28f),
                        Offset(width * 0.45f, height * 0.22f),
                        Offset(width * 0.85f, height * 0.42f)
                    )
                    eyePairs.forEachIndexed { idx, pos ->
                        val eyeGlow = (sin(time * 4f + idx * 2f) * 0.5f + 0.5f).coerceIn(0.2f, 1f)
                        drawCircle(color = Color.Red.copy(alpha = eyeGlow), radius = 5f, center = Offset(pos.x - 7f, pos.y))
                        drawCircle(color = Color.Red.copy(alpha = eyeGlow), radius = 5f, center = Offset(pos.x + 7f, pos.y))
                    }

                    // Swooping Bats Across Screen
                    for (b in 0..4) {
                        val batX = ((time * 120f + b * 160f) % (width + 100f)) - 50f
                        val batY = height * 0.25f + sin(time * 6f + b) * 40f

                        tempPath.reset()
                        tempPath.moveTo(batX, batY)
                        tempPath.lineTo(batX - 20f, batY - 12f)
                        tempPath.lineTo(batX - 12f, batY + 6f)
                        tempPath.close()
                        drawPath(tempPath, color = Color(0xFF00B0FF))

                        tempPath.reset()
                        tempPath.moveTo(batX, batY)
                        tempPath.lineTo(batX + 20f, batY - 12f)
                        tempPath.lineTo(batX + 12f, batY + 6f)
                        tempPath.close()
                        drawPath(tempPath, color = Color(0xFF00B0FF))

                        drawCircle(color = Color(0xFFD500F9), radius = 6f, center = Offset(batX, batY))
                    }
                }

                2 -> {
                    // --- SCENE 2: MINING KNIGHT & BROKEN SEAL ---
                    drawRect(
                        brush = Brush.verticalGradient(listOf(Color(0xFF0A0D14), Color(0xFF141A26), Color(0xFF05080E)))
                    )

                    // Torchlight Cone Projection
                    val knightX = width * 0.35f
                    val knightY = height * 0.48f

                    val torchCone = Path().apply {
                        moveTo(knightX, knightY)
                        lineTo(knightX + 220f, knightY - 90f)
                        lineTo(knightX + 220f, knightY + 90f)
                        close()
                    }
                    drawPath(torchCone, color = Color(0x33FFB74D))

                    // Shattered Ancient Rune Seal Shrine at Right
                    val sealX = width * 0.72f
                    val sealY = height * 0.45f
                    val pulse = sin(time * 5f) * 8f

                    drawCircle(color = Color(0x44FFB74D), radius = 55f + pulse, center = Offset(sealX, sealY))
                    drawCircle(color = Color(0xFFFFD54F), radius = 22f, center = Offset(sealX, sealY))

                    // Floating Magic Shards
                    for (s in 0..7) {
                        val sx = sealX + cos(time * 2f + s) * (40f + s * 5f)
                        val sy = sealY + sin(time * 2f + s) * (40f + s * 5f)
                        drawCircle(color = Color(0xFFFFD54F), radius = 3.5f, center = Offset(sx, sy))
                    }

                    // Knight Silhouette with Torch
                    drawRoundRect(
                        color = Color(0xFF37474F),
                        topLeft = Offset(knightX - 14f, knightY - 20f),
                        size = Size(28f, 40f),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                    drawCircle(color = Color(0xFFFFD54F), radius = 10f, center = Offset(knightX, knightY - 28f)) // Helmet
                    drawCircle(color = Color(0xFFFF9800), radius = 8f, center = Offset(knightX + 16f, knightY - 10f)) // Torch flame
                }

                else -> {
                    // --- SCENE 3: HERO'S CALL TO ARMS ---
                    drawRect(
                        brush = Brush.verticalGradient(listOf(Color(0xFF03121C), Color(0xFF0A2B3D), Color(0xFF02090F)))
                    )

                    val heroX = width * 0.5f
                    val heroY = height * 0.45f

                    // Vertical Light Beam Shooting Upward
                    drawRect(
                        color = Color(0x6600E5FF),
                        topLeft = Offset(heroX - 25f, 0f),
                        size = Size(50f, heroY)
                    )
                    drawRect(
                        color = Color.White.copy(alpha = 0.8f),
                        topLeft = Offset(heroX - 8f, 0f),
                        size = Size(16f, heroY)
                    )

                    // Hero Silhouette Holding Glowing Sword High
                    drawRoundRect(
                        color = Color(0xFF263238),
                        topLeft = Offset(heroX - 16f, heroY - 15f),
                        size = Size(32f, 45f),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                    drawCircle(color = Color(0xFFECEFF1), radius = 12f, center = Offset(heroX, heroY - 25f))

                    // Sword Beam
                    drawLine(
                        color = Color(0xFF00E5FF),
                        start = Offset(heroX, heroY - 25f),
                        end = Offset(heroX, heroY - 110f),
                        strokeWidth = 6f
                    )
                    drawCircle(color = Color.White, radius = 10f, center = Offset(heroX, heroY - 110f))

                    // Floating Energy Sparks
                    for (sp in 0..25) {
                        val spX = heroX + sin(sp * 13f + time * 3f) * 120f
                        val spY = heroY - (time * 60f + sp * 20f) % (height * 0.5f)
                        drawCircle(color = Color(0xFF80DEEA), radius = 2.5f, center = Offset(spX, spY))
                    }
                }
            }
        }

        // --- TOP CINEMA HEADER WITH SKIP BUTTON ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xCC1A1A22))
                        .border(1.dp, Color(0xFFFFD54F), RoundedCornerShape(4.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "🎬 SİNEMATİK MİNİ FİLM",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFFD54F)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color(0xCC2A2A36))
                    .border(1.dp, Color(0xFF80DEEA), RoundedCornerShape(4.dp))
                    .clickable { onFinishStory() }
                    .padding(horizontal = 14.dp, vertical = 8.dp)
                    .testTag("skip_story_intro_btn")
            ) {
                Text(
                    text = "GEÇ ⏩",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }

        // --- MOVIE SUBTITLE BAR AT BOTTOM ---
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
        ) {
            // Dark Letterbox Cinema Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xF20B0B0E))
                    .border(BorderStroke(1.dp, Color(0x66FFD54F)))
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Chapter Badge
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(currentAct.icon, fontSize = 16.sp)
                        Text(
                            text = "[ ${currentAct.subtitle} ]",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = currentAct.auraColor,
                            letterSpacing = 1.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Movie Subtitle Typewriter Text
                    val currentFullText = currentAct.description
                    val visibleText = currentFullText.take(displayedCharCount.coerceIn(0, currentFullText.length))

                    Text(
                        text = visibleText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFFF5F5F5),
                        textAlign = TextAlign.Center,
                        lineHeight = 19.sp,
                        minLines = 2
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Progress Bar & Timer
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LinearProgressIndicator(
                            progress = { (totalTimeProgress / totalDurationSec).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .weight(1f)
                                .height(3.dp)
                                .clip(RoundedCornerShape(2.dp)),
                            color = currentAct.auraColor,
                            trackColor = Color(0xFF22222A)
                        )

                        Spacer(modifier = Modifier.width(12.dp))

                        Button(
                            onClick = { onFinishStory() },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E5FF)),
                            shape = RoundedCornerShape(4.dp),
                            modifier = Modifier
                                .height(30.dp)
                                .testTag("start_game_story_btn")
                        ) {
                            Text(
                                text = "OYUNA BAŞLA ⚔️",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black
                            )
                        }
                    }
                }
            }
        }
    }
}
