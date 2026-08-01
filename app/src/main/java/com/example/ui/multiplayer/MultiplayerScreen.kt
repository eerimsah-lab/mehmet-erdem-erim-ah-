package com.example.ui.multiplayer

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.MeetingRoom
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CharacterCustomization
import com.example.viewmodel.LobbyState

@Composable
fun MultiplayerScreen(
    lobbyState: LobbyState,
    customization: CharacterCustomization,
    onCreateRoom: () -> Unit,
    onJoinRoom: (String) -> Unit,
    onSendMessage: (String) -> Unit,
    onStartCoopGame: () -> Unit,
    onLeaveRoom: () -> Unit,
    onBack: () -> Unit
) {
    var roomCodeInput by remember { mutableStateOf("") }
    var chatInput by remember { mutableStateOf("") }

    val quickEmotes = listOf("Buraya meşale koy! 🕯️", "Savaşa hazır ol! ⚔️", "Maden buldum! ⛏️", "Sığınağa dön! 🛡️")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0F0B1E), Color(0xFF080511), Color(0xFF030206))
                )
            )
            .padding(16.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("multiplayer_back_btn")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri", tint = Color.White)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "ÇEVRİMİÇİ ARKADAŞ PLATFORMU",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF00E5FF),
                        letterSpacing = 1.2.sp
                    )
                    Text(
                        text = "Arkadaşlarınla birlikte aynı dünyada kaz, üret, savaş",
                        fontSize = 12.sp,
                        color = Color.LightGray
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (!lobbyState.isConnected) {
                // Lobby Creation / Join Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF181229)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "LOBİ SEÇİMİ",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFB388FF)
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        // Create Room
                        Button(
                            onClick = onCreateRoom,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("create_room_btn"),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00B0FF))
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("YENİ ODA OLUŞTUR (ODA KODU AL)", fontWeight = FontWeight.Bold, color = Color.White)
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.weight(1f).height(1.dp).background(Color.DarkGray))
                            Text(" VEYA ", fontSize = 12.sp, color = Color.Gray, modifier = Modifier.padding(horizontal = 8.dp))
                            Box(modifier = Modifier.weight(1f).height(1.dp).background(Color.DarkGray))
                        }
                        Spacer(modifier = Modifier.height(16.dp))

                        // Join Room Input
                        OutlinedTextField(
                            value = roomCodeInput,
                            onValueChange = { roomCodeInput = it },
                            label = { Text("Oda Kodu Gir (Örn: REALM-4892)", color = Color.Gray) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("room_code_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF00E5FF),
                                unfocusedBorderColor = Color(0xFF3E2723),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            )
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = { onJoinRoom(roomCodeInput) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("join_room_btn"),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7B1FA2))
                        ) {
                            Icon(Icons.Default.MeetingRoom, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("ODAYA KATIL", fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            } else {
                // Connected Active Room View
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1B142E)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = lobbyState.roomName,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = "Oda Kodu: ${lobbyState.roomCode}",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFFFD54F)
                                )
                            }
                            OutlinedButton(
                                onClick = onLeaveRoom,
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFFF5252))
                            ) {
                                Text("Ayrıl")
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Players Roster
                        Text(
                            text = "ODADAKİ OYUNCULAR (${lobbyState.players.size}/${lobbyState.maxPlayers})",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF80DEEA)
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(lobbyState.players) { p ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color(0xFF281F42))
                                        .border(1.dp, if (p.isHost) Color(0xFFFFD54F) else Color(0xFF00E5FF), RoundedCornerShape(12.dp))
                                        .padding(10.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(CircleShape)
                                                .background(Color(0xFF4A148C)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(p.name.take(1).uppercase(), color = Color.White, fontWeight = FontWeight.Bold)
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(p.name, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                                if (p.isHost) {
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text("👑", fontSize = 10.sp)
                                                }
                                            }
                                            Text("${p.role} • ${p.pingMs}ms", fontSize = 10.sp, color = Color.Gray)
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Start Game Co-Op Button
                        Button(
                            onClick = onStartCoopGame,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("start_coop_game_btn"),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E676)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.Black)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "BERABER DÜNYAYA GİR VE OYNA",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Color.Black
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Party Live Chat
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF140E24)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "LOBİ SOHBETİ VE EMOTELAR",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFCE93D8)
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        // Messages list
                        LazyColumn(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(lobbyState.chatMessages) { msg ->
                                if (msg.isSystem) {
                                    Text(
                                        text = "📌 ${msg.message}",
                                        fontSize = 11.sp,
                                        color = Color(0xFFFFD54F),
                                        modifier = Modifier.padding(vertical = 2.dp)
                                    )
                                } else {
                                    Row {
                                        Text(
                                            text = "[${msg.timestamp}] ${msg.senderName}: ",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF80DEEA)
                                        )
                                        Text(text = msg.message, fontSize = 12.sp, color = Color.White)
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Quick Emotes Row
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(quickEmotes) { emote ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(Color(0xFF2A1C48))
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                        .testTag("quick_emote_btn")
                                        .align(Alignment.CenterHorizontally)
                                ) {
                                    Text(
                                        text = emote,
                                        fontSize = 11.sp,
                                        color = Color.White,
                                        modifier = Modifier.padding(2.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Chat text bar
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = chatInput,
                                onValueChange = { chatInput = it },
                                placeholder = { Text("Mesaj yaz...", fontSize = 12.sp, color = Color.Gray) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("chat_input_field"),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color(0xFF00E5FF),
                                    unfocusedBorderColor = Color(0xFF332552),
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White
                                )
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            IconButton(
                                onClick = {
                                    onSendMessage(chatInput)
                                    chatInput = ""
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(Color(0xFF00E5FF), CircleShape)
                                    .testTag("send_chat_btn")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Gönder", tint = Color.Black)
                            }
                        }
                    }
                }
            }
        }
    }
}
