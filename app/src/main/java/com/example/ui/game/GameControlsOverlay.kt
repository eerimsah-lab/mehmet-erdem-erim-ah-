package com.example.ui.game

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import kotlin.math.roundToInt
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.ControlMode
import com.example.viewmodel.GameUiState

// Dark Charcoal / Black Pixel Theme Palette
val DarkCharcoalBg = Color(0xEE141418)
val DarkCardBg = Color(0xEE1E1E24)
val DarkBorderColor = Color(0xFF444450)
val DarkButtonBg = Color(0xEE2A2A34)
val DarkButtonBorder = Color(0xFF555566)
val AccentGold = Color(0xFFFFD54F)

@Composable
fun HoldableButton(
    modifier: Modifier = Modifier,
    onPressStart: () -> Unit,
    onPressEnd: () -> Unit = {},
    testTag: String,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    onPressStart()
                    waitForUpOrCancellation()
                    onPressEnd()
                }
            }
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
fun GameControlsOverlay(
    uiState: GameUiState,
    onStartMoveLeft: () -> Unit,
    onStopMoveLeft: () -> Unit,
    onStartMoveRight: () -> Unit,
    onStopMoveRight: () -> Unit,
    onAnalogMove: (Float) -> Unit = {},
    onJump: () -> Unit,
    onReleaseJump: () -> Unit = {},
    onStartSprint: () -> Unit = {},
    onStopSprint: () -> Unit = {},
    onToggleSprint: () -> Unit = {},
    onAttack: () -> Unit,
    onZoomIn: () -> Unit,
    onZoomOut: () -> Unit,
    onSelectHotbarSlot: (Int) -> Unit,
    onOpenMultiplayer: () -> Unit,
    onOpenCustomization: () -> Unit,
    onOpenCraftingDrawer: () -> Unit,
    onOpenInventoryModal: () -> Unit,
    onOpenDialogue: () -> Unit,
    onReplayStory: () -> Unit,
    onToggleAmbience: (Boolean) -> Unit,
    onToggleStoryCodex: () -> Unit = {},
    onDismissStoryBanner: () -> Unit = {}
) {
    var isMenuExpanded by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize().padding(6.dp)) {

        // --- TOP-LEFT: DETAILED HEALTH & STAMINA HUD BARS ---
        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(top = 4.dp, start = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xF2100E17)),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, if (uiState.isStaminaCritical) Color(0xFFFF3D00) else DarkBorderColor)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // Health Bar Row
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "❤️ CAN ${uiState.playerHp}/${uiState.playerMaxHp}",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFF5252)
                        )
                        Box(
                            modifier = Modifier
                                .width(80.dp)
                                .height(7.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color(0xFF331111))
                        ) {
                            val hpRatio = (uiState.playerHp.toFloat() / uiState.playerMaxHp.toFloat()).coerceIn(0f, 1f)
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(hpRatio)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color(0xFFE53935))
                            )
                        }
                    }

                    // Stamina Bar Row
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val staminaPercent = (uiState.playerStamina.toInt()).coerceIn(0, 100)
                        Text(
                            text = if (uiState.isStaminaCritical) "⚡ YORGUN %$staminaPercent" else "⚡ ENERJİ %$staminaPercent",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (uiState.isStaminaCritical) Color(0xFFFF9100) else Color(0xFFFFD54F)
                        )
                        Box(
                            modifier = Modifier
                                .width(80.dp)
                                .height(7.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color(0xFF332A11))
                        ) {
                            val staminaRatio = (uiState.playerStamina / uiState.playerMaxStamina).coerceIn(0f, 1f)
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(staminaRatio)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(if (uiState.isStaminaCritical) Color(0xFFFF9100) else Color(0xFFFFC107))
                            )
                        }
                    }

                    // Biome Indicator
                    Text(
                        text = "📍 ${uiState.activeBiomeName}",
                        fontSize = 9.sp,
                        color = Color.LightGray,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            uiState.autoSaveText?.let { saveMsg ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xDD0D1B2A)),
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, Color(0xFF81D4FA))
                ) {
                    Text(
                        text = saveMsg,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF81D4FA),
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }

        // --- TOP-CENTER: STORY CHAPTER & INTERACTIVE OBJECTIVE BANNER ---
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Card(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onToggleStoryCodex() }
                    .testTag("story_chapter_banner"),
                colors = CardDefaults.cardColors(containerColor = Color(0xF2100E17)),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, AccentGold)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "📖 ${uiState.storyChapterTitle}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = AccentGold
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color(0xFF2E7D32))
                                .padding(horizontal = 4.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = uiState.storyObjectiveProgress,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                    Text(
                        text = "🎯 ${uiState.storyChapterObjective} (Tıkla: Detaylar 📜)",
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.LightGray
                    )
                }
            }
        }

        // --- TOP-RIGHT: ZOOM & MENU CONTROLS ---
        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 4.dp, end = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Zoom In / Out Buttons
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(DarkButtonBg)
                    .border(1.dp, DarkButtonBorder, RoundedCornerShape(6.dp))
                    .clickable { onZoomIn() }
                    .testTag("zoom_in_btn"),
                contentAlignment = Alignment.Center
            ) {
                Text("🔍+", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }

            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(DarkButtonBg)
                    .border(1.dp, DarkButtonBorder, RoundedCornerShape(6.dp))
                    .clickable { onZoomOut() }
                    .testTag("zoom_out_btn"),
                contentAlignment = Alignment.Center
            ) {
                Text("🔍-", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }

            // 3-Dots Menu Popup Trigger
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0x66000000))
                    .border(1.dp, Color(0x88FFFFFF), RoundedCornerShape(6.dp))
                    .clickable { isMenuExpanded = !isMenuExpanded }
                    .testTag("top_menu_dots_btn"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.MoreVert,
                    contentDescription = "Menü",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }

            // Dropdown Menu Popup
            if (isMenuExpanded) {
                Card(
                    modifier = Modifier
                        .padding(top = 38.dp)
                        .width(185.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xF2141418)),
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, AccentGold)
                ) {
                    Column(
                        modifier = Modifier.padding(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        MenuItemRow("📜 Hikaye Defteri", "open_codex_btn") {
                            isMenuExpanded = false
                            onToggleStoryCodex()
                        }
                        MenuItemRow("💬 Kadim Eldrin", "open_dialogue_btn") {
                            isMenuExpanded = false
                            onOpenDialogue()
                        }
                        MenuItemRow("🎒 Envanter & Sandık", "open_inventory_modal_btn") {
                            isMenuExpanded = false
                            onOpenInventoryModal()
                        }
                        MenuItemRow("🛠️ Üretim & Görevler", "open_crafting_btn") {
                            isMenuExpanded = false
                            onOpenCraftingDrawer()
                        }
                        MenuItemRow("📜 Hikaye Sinematiği", "open_story_btn") {
                            isMenuExpanded = false
                            onReplayStory()
                        }
                        MenuItemRow("👤 Karakter", "open_customization_btn") {
                            isMenuExpanded = false
                            onOpenCustomization()
                        }
                        MenuItemRow("👥 Lobi / Odalar", "open_multiplayer_btn") {
                            isMenuExpanded = false
                            onOpenMultiplayer()
                        }
                        MenuItemRow(
                            if (uiState.isAmbienceEnabled) "🎵 Ses (Açık)" else "🔇 Ses (Kapalı)",
                            "toggle_ambience_btn"
                        ) {
                            onToggleAmbience(!uiState.isAmbienceEnabled)
                        }
                    }
                }
            }
        }

        // --- BOTTOM CONTROLS & HOTBAR (MOVED LOWER TO STICK TO BOTTOM) ---
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .widthIn(max = 760.dp)
                .padding(bottom = 2.dp)
        ) {
            // Hotbar Row (Centered)
            Row(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .clip(RoundedCornerShape(6.dp))
                    .background(DarkCharcoalBg)
                    .border(1.dp, DarkBorderColor, RoundedCornerShape(6.dp))
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                uiState.hotbar.take(6).forEachIndexed { idx, slot ->
                    val isSelected = uiState.activeHotbarIndex == idx
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (isSelected) Color(0xFF3A3A48) else Color(0xFF1E1E26))
                            .border(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) AccentGold else DarkBorderColor,
                                shape = RoundedCornerShape(6.dp)
                            )
                            .clickable { onSelectHotbarSlot(idx) }
                            .testTag("hotbar_slot_$idx"),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = slot.item.iconName, fontSize = 14.sp)
                            if (slot.count > 1) {
                                Text(
                                    text = "${slot.count}",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            // D-Pad and Action Buttons Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                // Left Control Area: Analog Joystick + Compact Sprint Toggle Button
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AnalogJoystick(
                        onAnalogMove = onAnalogMove
                    )

                    // Compact Holdable Sprint / Run Button
                    HoldableButton(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(if (uiState.isSprinting) Color(0xFFE65100) else DarkButtonBg)
                            .border(
                                width = 1.5.dp,
                                color = if (uiState.isSprinting) AccentGold else if (uiState.isStaminaCritical) Color(0xFFFF5252) else DarkButtonBorder,
                                shape = CircleShape
                            ),
                        onPressStart = onStartSprint,
                        onPressEnd = onStopSprint,
                        testTag = "sprint_btn"
                    ) {
                        Text(
                            text = "🏃",
                            fontSize = 17.sp
                        )
                    }
                }

                // Action Buttons (Attack & Jump - Increased size for better touch)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HoldableButton(
                        modifier = Modifier
                            .width(62.dp)
                            .height(72.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(DarkButtonBg)
                            .border(1.5.dp, DarkButtonBorder, RoundedCornerShape(12.dp)),
                        onPressStart = onAttack,
                        testTag = "action_attack_btn"
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text("⚔️", fontSize = 18.sp)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text("SALDIR", fontSize = 8.5.sp, color = Color.LightGray, fontWeight = FontWeight.Bold)
                        }
                    }

                    HoldableButton(
                        modifier = Modifier
                            .width(68.dp)
                            .height(72.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(DarkButtonBg)
                            .border(2.dp, AccentGold, RoundedCornerShape(12.dp)),
                        onPressStart = onJump,
                        onPressEnd = onReleaseJump,
                        testTag = "action_jump_btn"
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text("⬆️", fontSize = 18.sp)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text("ZIPLA", fontSize = 9.sp, color = AccentGold, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }

        // --- STORY CODEX MODAL DIALOG ---
        if (uiState.isStoryCodexOpen) {
            StoryCodexModal(
                currentChapter = uiState.currentStoryChapter,
                objectiveProgress = uiState.storyObjectiveProgress,
                onClose = onToggleStoryCodex
            )
        }

        // --- CHAPTER CELEBRATION BANNER MODAL ---
        uiState.storyBannerMessage?.let { bannerMsg ->
            StoryBannerModal(
                message = bannerMsg,
                onDismiss = onDismissStoryBanner
            )
        }
    }
}

@Composable
fun StoryCodexModal(
    currentChapter: Int,
    objectiveProgress: String,
    onClose: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xDD000000))
            .clickable { onClose() },
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .padding(16.dp)
                .clickable(enabled = false) {},
            colors = CardDefaults.cardColors(containerColor = Color(0xF214121C)),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.5.dp, AccentGold)
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "📜 GÖLGE DİYARI KADİM DEFTERİ",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = AccentGold
                )
                Text(
                    text = "Lineer Bölüm İlerlemesi & Hikaye Görevleri",
                    fontSize = 11.sp,
                    color = Color.LightGray
                )

                Spacer(modifier = Modifier.height(12.dp))

                val chapters = listOf(
                    Triple("1. Bölüm: Uyanış ve Sığınak", "Gölge Diyarı'nda gözlerini açtın. Gece çökmeden meşaleleri yak ve ahşap sığınağı kur.", "Ödül: +3 Can İksiri 🧪, +1 Kemik Mızrak 🗡️"),
                    Triple("2. Bölüm: Vahşi Doğayla Temas", "Yalnız değilsin. Vahşi canlılara kuru kemik vererek sadık dostlar edin.", "Ödül: +1 Deri Zırh 🛡️, +5 Taze Et 🥩"),
                    Triple("3. Bölüm: Karanlık Derinlikler", "Kadim madenlere in. 5 Demir Cevheri ve 3 Rün Kristali kaz.", "Ödül: +1 Rün Asa 🔮, +3 Can İksiri 🧪"),
                    Triple("4. Bölüm: Kadim Sandık ve Mimik", "Mağara diplerindeki şüpheli sandıklara dikkat et. Mimik canavarını mağlup et.", "Ödül: +1 Gölge Kılıcı 🗡️, +20 Gölge Özü 🔮"),
                    Triple("5. Bölüm: Abissal Dev Golem Zirvesi", "En alt katmandaki kadim Abissal Dev Golem Boss'unu mağlup et!", "Ödül: +1 Gölge Yüzüğü 💍, +10 Can İksiri 🧪"),
                    Triple("6. Bölüm: Gölge Diyarı Fatihi", "Tüm bölümleri bitirdin! Serbest sandbox modunda dünyayı keşfetmeye devam et.", "Efsanevi Zafer Unvanı 👑")
                )

                chapters.forEachIndexed { idx, ch ->
                    val chNum = idx + 1
                    val isCompleted = currentChapter > chNum
                    val isActive = currentChapter == chNum

                    val badgeColor = when {
                        isCompleted -> Color(0xFF2E7D32)
                        isActive -> Color(0xFFF57C00)
                        else -> Color(0xFF37474F)
                    }

                    val badgeText = when {
                        isCompleted -> "✅ Tamamlandı"
                        isActive -> "⭐ Aktif Hedef ($objectiveProgress)"
                        else -> "🔒 Kilitli"
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isActive) Color(0xFF221E2E) else Color(0xFF181622)
                        ),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, if (isActive) AccentGold else Color(0xFF333344))
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = ch.first,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isActive) AccentGold else Color.White
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(badgeColor)
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(text = badgeText, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = ch.second, fontSize = 10.sp, color = Color.LightGray)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(text = ch.third, fontSize = 9.5.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF81D4FA))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = onClose,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2A2A38)),
                    border = BorderStroke(1.dp, AccentGold),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text("Kapat (ESC / Tıkla)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}

@Composable
fun StoryBannerModal(
    message: String,
    onDismiss: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xBB000000))
            .clickable { onDismiss() },
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .widthIn(max = 440.dp)
                .padding(20.dp)
                .clickable(enabled = false) {},
            colors = CardDefaults.cardColors(containerColor = Color(0xF21C1826)),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(2.dp, AccentGold)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "🏆 HİKAYE BÖLÜMÜ GEÇİLDİ!",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = AccentGold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = message,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF388E3C)),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text("Harika! Maceraya Devam Et ➔", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}

@Composable
fun MenuItemRow(text: String, tag: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(4.dp))
            .background(Color(0xFF22222B))
            .border(1.dp, Color(0xFF3A3A46), RoundedCornerShape(4.dp))
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 8.dp)
            .testTag(tag)
    ) {
        Text(
            text = text,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
    }
}

@Composable
fun AnalogJoystick(
    modifier: Modifier = Modifier,
    onAnalogMove: (Float) -> Unit
) {
    val density = LocalDensity.current
    var offsetX by remember { mutableStateOf(0f) }
    val maxRadiusPx = with(density) { 40.dp.toPx() }
    val normalized = (offsetX / maxRadiusPx).coerceIn(-1f, 1f)
    val absNorm = kotlin.math.abs(normalized)
    val isAutoSprinting = absNorm >= 0.78f

    Box(
        modifier = modifier
            .size(100.dp)
            .clip(CircleShape)
            .background(Color(0xCC12101A))
            .border(
                width = if (isAutoSprinting) 2.5.dp else 1.5.dp,
                color = if (isAutoSprinting) Color(0xFFFF9100) else if (offsetX != 0f) AccentGold else DarkButtonBorder,
                shape = CircleShape
            )
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { },
                    onDragEnd = {
                        offsetX = 0f
                        onAnalogMove(0f)
                    },
                    onDragCancel = {
                        offsetX = 0f
                        onAnalogMove(0f)
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        offsetX = (offsetX + dragAmount.x).coerceIn(-maxRadiusPx, maxRadiusPx)
                        val norm = (offsetX / maxRadiusPx).coerceIn(-1f, 1f)
                        onAnalogMove(norm)
                    }
                )
            }
            .testTag("analog_joystick"),
        contentAlignment = Alignment.Center
    ) {
        // Subtle Horizontal Guideline & Sprint Markers
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (normalized <= -0.78f) "🏃◀" else "◀",
                fontSize = if (normalized <= -0.78f) 12.sp else 10.sp,
                color = if (normalized <= -0.78f) Color(0xFFFF9100) else if (offsetX < -10f) AccentGold else Color(0x66FFFFFF),
                fontWeight = FontWeight.Bold
            )
            Text(
                text = if (normalized >= 0.78f) "▶🏃" else "▶",
                fontSize = if (normalized >= 0.78f) 12.sp else 10.sp,
                color = if (normalized >= 0.78f) Color(0xFFFF9100) else if (offsetX > 10f) AccentGold else Color(0x66FFFFFF),
                fontWeight = FontWeight.Bold
            )
        }

        // Inner Draggable Joystick Knob
        Box(
            modifier = Modifier
                .offset { IntOffset(offsetX.roundToInt(), 0) }
                .size(44.dp)
                .clip(CircleShape)
                .background(if (isAutoSprinting) Color(0xFF5D2800) else if (offsetX != 0f) Color(0xFF382E1E) else Color(0xEE2A2838))
                .border(
                    width = 2.dp,
                    color = if (isAutoSprinting) Color(0xFFFF9100) else if (offsetX != 0f) AccentGold else Color(0xFF666677),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(14.dp)
                    .clip(CircleShape)
                    .background(if (isAutoSprinting) Color(0xFFFFD54F) else if (offsetX != 0f) AccentGold else Color.Gray)
            )
        }
    }
}
