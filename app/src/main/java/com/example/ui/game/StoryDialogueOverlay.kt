package com.example.ui.game

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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

data class DialogueNode(
    val speakerName: String,
    val speakerIcon: String,
    val text: String,
    val choices: List<DialogueChoice>
)

data class DialogueChoice(
    val title: String,
    val nextNodeIndex: Int
)

val dialogueNodes = listOf(
    // Node 0: Initial Greeting
    DialogueNode(
        speakerName = "Kadim Madenci Eldrin",
        speakerIcon = "🧙‍♂️",
        text = "Hoş geldin şövalye gezgini! Gölge Diyarı'nda hayatta kalmak cesaret ister. Yeraltı rünlerinin uyanışından sonra dünya çok değişti. Sana ne anlatmamı istersin?",
        choices = listOf(
            DialogueChoice("📜 Diyarın Hikayesi", 1),
            DialogueChoice("👹 Canavar ve Yaratık Rehberi", 2),
            DialogueChoice("📦 Eşyaya Benzeyen Nifak (Mimik)?", 3),
            DialogueChoice("👋 Kapat", -1)
        )
    ),
    // Node 1: Lore
    DialogueNode(
        speakerName = "Kadim Madenci Eldrin",
        speakerIcon = "🧙‍♂️",
        text = "Yüzyıllar önce düşen Mistik Rün Kristali, mağara derinliklerinde parçalandı. Gündüz vakti dost canlısı hayvanlar ve hafif yaratıklar dolaşırken, gece çökünce tehlikeli Gölge İblisleri yüzeye tırmanıyor!",
        choices = listOf(
            DialogueChoice("👹 Yaratıklar Hakkında Bilgi", 2),
            DialogueChoice("📦 Mimik Sandıkları Anlat", 3),
            DialogueChoice("◀ Geri Dön", 0)
        )
    ),
    // Node 2: Creature Guide
    DialogueNode(
        speakerName = "Kadim Madenci Eldrin",
        speakerIcon = "🧙‍♂️",
        text = "3 Ana Tür Var:\n\n1. 🌙 GECECİLER (En Tehlikeli!): Gece çıkan Gece İblisleri ve Yarasa sürüleri çok hızlıdır ve yüksek hasar verir!\n2. ☀️ GÜNDÜZCÜLER: Slime ve Domuzlar gündüzleri sakindir.\n3. 🐔 HAYVANLAR: Tavuk, İnek ve Koyunlar avlandığında et, kemik ve tüy verir.",
        choices = listOf(
            DialogueChoice("📦 Mimik Sandık Nedir?", 3),
            DialogueChoice("💡 Hayatta Kalma Taktikleri", 4),
            DialogueChoice("◀ Geri Dön", 0)
        )
    ),
    // Node 3: Mimic Chest Lore
    DialogueNode(
        speakerName = "Kadim Madenci Eldrin",
        speakerIcon = "🧙‍♂️",
        text = "⚠️ DİKKAT ET: Mağaralarda ve yüzeyde nadir görülen Eşyaya Benzeyen Sandık Nifakları (Mimic) var! İlk vuruşta ahşap sesi çıkarır. Eğer 2. kez vurursan patlar, sana saldırır ama yenersen Efsanevi Mücevher düşürür!",
        choices = listOf(
            DialogueChoice("👹 Canavarlar Listesi", 2),
            DialogueChoice("◀ Geri Dön", 0)
        )
    ),
    // Node 4: Tactics
    DialogueNode(
        speakerName = "Kadim Madenci Eldrin",
        speakerIcon = "🧙‍♂️",
        text = "Gece olmadan önce kendine Meşale 🕯️ üret ve sığınak yap. Tavuk avlayıp Taze Et 🥩 tüketerek canını yenile. Kuru Kemik ve Tüylerle yeni eşyalar üretebilirsin!",
        choices = listOf(
            DialogueChoice("◀ Ana Menüye Dön", 0),
            DialogueChoice("✅ Anladım Eldrin, Sağol!", -1)
        )
    )
)

@Composable
fun StoryDialogueOverlay(
    onClose: () -> Unit
) {
    var currentNodeIndex by remember { mutableIntStateOf(0) }
    val node = dialogueNodes.getOrNull(currentNodeIndex) ?: return

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp)
            .testTag("story_dialogue_overlay")
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xF216161C)),
            shape = RoundedCornerShape(6.dp),
            border = BorderStroke(1.dp, Color(0xFFFFD54F))
        ) {
            Column(
                modifier = Modifier.padding(14.dp)
            ) {
                // Speaker Header Row
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xFF2C2C38))
                            .border(1.dp, Color(0xFFFFD54F), RoundedCornerShape(4.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(node.speakerIcon, fontSize = 20.sp)
                    }

                    Column {
                        Text(
                            text = node.speakerName,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFFD54F)
                        )
                        Text(
                            text = "💡 Etkileşimli Rehber Diyaloğu",
                            fontSize = 9.sp,
                            color = Color.Gray
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Dialogue Content Text
                Text(
                    text = node.text,
                    fontSize = 12.sp,
                    color = Color(0xFFECEFF1),
                    lineHeight = 17.sp
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Choices list
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    node.choices.forEach { choice ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color(0xFF282834))
                                .border(1.dp, Color(0xFF4A4A5A), RoundedCornerShape(4.dp))
                                .clickable {
                                    if (choice.nextNodeIndex == -1) {
                                        onClose()
                                    } else {
                                        currentNodeIndex = choice.nextNodeIndex
                                    }
                                }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                                .testTag("dialogue_choice_${choice.title.take(5)}")
                        ) {
                            Text(
                                text = choice.title,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}
