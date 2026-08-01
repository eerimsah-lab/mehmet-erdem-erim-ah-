package com.example.ui.character

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CharacterClass
import com.example.data.model.CharacterCustomization

val skinTones = listOf(Color(0xFFE0BB95), Color(0xFFC68642), Color(0xFF8D5524), Color(0xFF6B4226), Color(0xFF533170))
val hairColors = listOf(Color(0xFF1F1A24), Color(0xFFC0C0C0), Color(0xFF9C27B0), Color(0xFFFF5722), Color(0xFF00E676))
val cloakColors = listOf(Color(0xFF4A148C), Color(0xFF004D40), Color(0xFF880E4F), Color(0xFF263238), Color(0xFFFF6F00))
val eyeGlowColors = listOf(Color(0xFFE040FB), Color(0xFF00E5FF), Color(0xFFFFD600), Color(0xFFFF1744), Color(0xFF00E676))
val hairStyleNames = listOf("Serseri Saçı", "Büyücü Başlığı", "Savaşçı Tacı", "Gezgin Saçı")

@Composable
fun CharacterCustomizationScreen(
    currentCustomization: CharacterCustomization,
    onSaveAndContinue: (CharacterCustomization) -> Unit,
    onBack: () -> Unit
) {
    var name by remember { mutableStateOf(currentCustomization.name) }
    var selectedClass by remember { mutableStateOf(currentCustomization.characterClass) }
    var skinIndex by remember { mutableStateOf(currentCustomization.skinToneIndex) }
    var hairStyleIdx by remember { mutableStateOf(currentCustomization.hairStyleIndex) }
    var hairColorIdx by remember { mutableStateOf(currentCustomization.hairColorIndex) }
    var cloakColorIdx by remember { mutableStateOf(currentCustomization.cloakColorIndex) }
    var eyeGlowIdx by remember { mutableStateOf(currentCustomization.eyeGlowIndex) }

    val customization = CharacterCustomization(
        name = name,
        characterClass = selectedClass,
        skinToneIndex = skinIndex,
        hairStyleIndex = hairStyleIdx,
        hairColorIndex = hairColorIdx,
        cloakColorIndex = cloakColorIdx,
        eyeGlowIndex = eyeGlowIdx
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF130A21), Color(0xFF0B0612), Color(0xFF050308))
                )
            )
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // Header Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("back_btn")) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Geri",
                        tint = Color.White
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "KARAKTER ÖZELLEŞTİRME",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFE040FB),
                        letterSpacing = 1.5.sp
                    )
                    Text(
                        text = "Karanlık Realm'e girmeden önce dış görünüşünü tasarla",
                        fontSize = 12.sp,
                        color = Color.LightGray
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 2D Character Preview Box
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1A132C)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Character2DPreview(customization = customization)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Name Input
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Karakter Adı", color = Color(0xFFCE93D8)) },
                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = Color(0xFFCE93D8)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("character_name_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFFE040FB),
                    unfocusedBorderColor = Color(0xFF4A148C),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Class Selector
            Text(
                text = "SINIF VE YETENEK",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFCE93D8)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CharacterClass.values().forEach { c ->
                    val isSelected = selectedClass == c
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { selectedClass = c }
                            .border(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) Color(0xFFE040FB) else Color(0xFF372852),
                                shape = RoundedCornerShape(12.dp)
                            ),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) Color(0xFF311B92) else Color(0xFF1B142B)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = null,
                                tint = if (isSelected) Color(0xFFFFD54F) else Color.Gray,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = c.title,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "HP: ${c.baseHp}",
                                fontSize = 10.sp,
                                color = Color(0xFFFF5252)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Skin Tone Picker
            ColorPickerSection("Ten Rengi", skinTones, skinIndex) { skinIndex = it }

            // Hair Style Selector
            Text(
                text = "Saç Stili",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Color.LightGray
            )
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                itemsIndexed(hairStyleNames) { idx, style ->
                    val isSel = hairStyleIdx == idx
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (isSel) Color(0xFF7B1FA2) else Color(0xFF221838))
                            .clickable { hairStyleIdx = idx }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(text = style, fontSize = 12.sp, color = Color.White)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Hair Color Picker
            ColorPickerSection("Saç Rengi", hairColors, hairColorIdx) { hairColorIdx = it }

            // Cloak Color Picker
            ColorPickerSection("Pelerin Rengi", cloakColors, cloakColorIdx) { cloakColorIdx = it }

            // Glowing Eye Color Picker
            ColorPickerSection("Işıldayan Göz Rengi", eyeGlowColors, eyeGlowIdx) { eyeGlowIdx = it }

            Spacer(modifier = Modifier.height(24.dp))

            // Save Button
            Button(
                onClick = { onSaveAndContinue(customization) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_character_btn"),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8E24AA)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "KARAKTERİ KAYDET VE BAŞLA",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun ColorPickerSection(
    title: String,
    colors: List<Color>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit
) {
    Column {
        Text(
            text = title,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = Color.LightGray
        )
        Spacer(modifier = Modifier.height(6.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            itemsIndexed(colors) { idx, color ->
                val isSelected = selectedIndex == idx
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(color)
                        .border(
                            width = if (isSelected) 3.dp else 1.dp,
                            color = if (isSelected) Color.White else Color.Transparent,
                            shape = CircleShape
                        )
                        .clickable { onSelect(idx) },
                    contentAlignment = Alignment.Center
                ) {
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
fun Character2DPreview(customization: CharacterCustomization) {
    val skinColor = skinTones.getOrElse(customization.skinToneIndex) { skinTones[0] }
    val hairColor = hairColors.getOrElse(customization.hairColorIndex) { hairColors[0] }
    val cloakColor = cloakColors.getOrElse(customization.cloakColorIndex) { cloakColors[0] }
    val eyeColor = eyeGlowColors.getOrElse(customization.eyeGlowIndex) { eyeGlowColors[0] }

    Canvas(modifier = Modifier.size(120.dp, 160.dp)) {
        val centerX = size.width / 2f
        val centerY = size.height / 2f

        // Cloak
        drawRoundRect(
            color = cloakColor,
            topLeft = Offset(centerX - 30f, centerY - 10f),
            size = Size(60f, 80f),
            cornerRadius = CornerRadius(12f, 12f)
        )

        // Body / Shirt
        drawRect(
            color = Color(0xFF263238),
            topLeft = Offset(centerX - 20f, centerY - 10f),
            size = Size(40f, 50f)
        )

        // Head
        drawRoundRect(
            color = skinColor,
            topLeft = Offset(centerX - 24f, centerY - 55f),
            size = Size(48f, 44f),
            cornerRadius = CornerRadius(10f, 10f)
        )

        // Hair
        drawRoundRect(
            color = hairColor,
            topLeft = Offset(centerX - 26f, centerY - 62f),
            size = Size(52f, 22f),
            cornerRadius = CornerRadius(8f, 8f)
        )

        // Glowing Eyes
        drawCircle(
            color = eyeColor,
            radius = 5f,
            center = Offset(centerX - 10f, centerY - 40f)
        )
        drawCircle(
            color = eyeColor,
            radius = 5f,
            center = Offset(centerX + 10f, centerY - 40f)
        )

        // Eye glow particle aura
        drawCircle(
            color = eyeColor.copy(alpha = 0.35f),
            radius = 10f,
            center = Offset(centerX - 10f, centerY - 40f)
        )
        drawCircle(
            color = eyeColor.copy(alpha = 0.35f),
            radius = 10f,
            center = Offset(centerX + 10f, centerY - 40f)
        )

        // Sword or Pickaxe in hand
        drawRect(
            color = Color(0xFF78909C),
            topLeft = Offset(centerX + 22f, centerY - 25f),
            size = Size(8f, 45f)
        )
        drawRect(
            color = Color(0xFFFFD54F),
            topLeft = Offset(centerX + 18f, centerY + 2f),
            size = Size(16f, 6f)
        )
    }
}
