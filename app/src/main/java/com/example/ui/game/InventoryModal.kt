package com.example.ui.game

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Healing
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.InventorySlot
import com.example.viewmodel.GameUiState

@Composable
fun InventoryModal(
    uiState: GameUiState,
    onSwapSlots: (fromIndex: Int, isFromHotbar: Boolean, toIndex: Int, isToHotbar: Boolean) -> Unit,
    onUsePotion: () -> Unit,
    onClose: () -> Unit
) {
    var selectedFromIndex by remember { mutableStateOf<Int?>(null) }
    var selectedFromIsHotbar by remember { mutableStateOf<Boolean?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xCC000000))
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.92f),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF161026)),
            shape = RoundedCornerShape(16.dp),
            border = androidx.compose.foundation.BorderStroke(2.dp, Color(0xFF7B1FA2))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("🎒", fontSize = 22.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "MINECRAFT SİSTAMİ ENVANTERİ VE HOTBAR",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF00E5FF)
                        )
                    }
                    IconButton(onClick = onClose, modifier = Modifier.testTag("close_inventory_btn")) {
                        Icon(Icons.Default.Close, contentDescription = "Kapat", tint = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Yer değiştirmek istediğin iteme dokun, ardından hedef slotu seç.",
                    fontSize = 11.sp,
                    color = Color.LightGray
                )

                Spacer(modifier = Modifier.height(12.dp))

                // --- MAIN INVENTORY GRID (4x6 = 24 Slots) ---
                Text("ANA ENVANTER (ÇANTA)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFFD54F))
                Spacer(modifier = Modifier.height(6.dp))

                LazyVerticalGrid(
                    columns = GridCells.Fixed(6),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    itemsIndexed(uiState.inventory) { idx, slot ->
                        val isSelected = selectedFromIndex == idx && selectedFromIsHotbar == false
                        InventorySlotItem(
                            slot = slot,
                            isSelected = isSelected,
                            tag = "inv_slot_$idx",
                            onClick = {
                                val fromIdx = selectedFromIndex
                                val fromIsHotbar = selectedFromIsHotbar
                                if (fromIdx == null || fromIsHotbar == null) {
                                    selectedFromIndex = idx
                                    selectedFromIsHotbar = false
                                } else {
                                    onSwapSlots(fromIdx, fromIsHotbar, idx, false)
                                    selectedFromIndex = null
                                    selectedFromIsHotbar = null
                                }
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // --- HOTBAR ROW (6 Slots) ---
                Text("HIZLI ERİŞİM SIRA BARI (HOTBAR - EKRANDA AKTİF)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF80DEEA))
                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    uiState.hotbar.take(6).forEachIndexed { idx, slot ->
                        val isSelected = selectedFromIndex == idx && selectedFromIsHotbar == true
                        val isActiveInGame = uiState.activeHotbarIndex == idx
                        Box(modifier = Modifier.weight(1f)) {
                            InventorySlotItem(
                                slot = slot,
                                isSelected = isSelected,
                                isActiveHotbar = isActiveInGame,
                                tag = "hotbar_inv_slot_$idx",
                                onClick = {
                                    val fromIdx = selectedFromIndex
                                    val fromIsHotbar = selectedFromIsHotbar
                                    if (fromIdx == null || fromIsHotbar == null) {
                                        selectedFromIndex = idx
                                        selectedFromIsHotbar = true
                                    } else {
                                        onSwapSlots(fromIdx, fromIsHotbar, idx, true)
                                        selectedFromIndex = null
                                        selectedFromIsHotbar = null
                                    }
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Actions & Potion Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = onUsePotion,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E676)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("use_potion_inv_btn")
                    ) {
                        Icon(Icons.Default.Healing, contentDescription = null, tint = Color.Black)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("CAN İKSİRİ KULLAN (+40 HP)", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }

                    if (selectedFromIndex != null) {
                        Button(
                            onClick = {
                                selectedFromIndex = null
                                selectedFromIsHotbar = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF5252))
                        ) {
                            Text("Seçimi İptal Et", fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun InventorySlotItem(
    slot: InventorySlot,
    isSelected: Boolean,
    isActiveHotbar: Boolean = false,
    tag: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(
                when {
                    isSelected -> Color(0xFFAB47BC)
                    isActiveHotbar -> Color(0xFF4A148C)
                    else -> Color(0xFF261D3B)
                }
            )
            .border(
                width = if (isSelected || isActiveHotbar) 2.dp else 1.dp,
                color = when {
                    isSelected -> Color(0xFF00E5FF)
                    isActiveHotbar -> Color(0xFFFFD54F)
                    else -> Color(0xFF3F2B5C)
                },
                shape = RoundedCornerShape(8.dp)
            )
            .clickable { onClick() }
            .testTag(tag),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = slot.item.iconName, fontSize = 18.sp)
            if (slot.count > 0) {
                Text(
                    text = "${slot.count}",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}
