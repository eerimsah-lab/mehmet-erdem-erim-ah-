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
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Handyman
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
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
import com.example.data.model.ItemType
import com.example.viewmodel.GameUiState

data class CraftIngredient(
    val item: ItemType,
    val amount: Int
)

data class Recipe(
    val id: String,
    val name: String,
    val category: String, // "Aletler", "Silahlar", "Zırh & Ekipman", "Eşya & Malzeme"
    val output: ItemType,
    val outputAmount: Int = 1,
    val ingredients: List<CraftIngredient>,
    val icon: String,
    val description: String
)

val craftingRecipes = listOf(
    // Aletler (Tools)
    Recipe(
        id = "pickaxe_stone",
        name = "Taş Kazma",
        category = "Aletler",
        output = ItemType.PICKAXE_STONE,
        outputAmount = 1,
        ingredients = listOf(
            CraftIngredient(ItemType.WOOD_BLOCK, 3),
            CraftIngredient(ItemType.STONE_BLOCK, 4)
        ),
        icon = "⛏️",
        description = "Ahşap ve gölge taşından yapılan dayanıklı kazma. Sert cevherleri kırabilir."
    ),
    Recipe(
        id = "pickaxe_bone",
        name = "Kemik Kazma",
        category = "Aletler",
        output = ItemType.PICKAXE_BONE,
        outputAmount = 1,
        ingredients = listOf(
            CraftIngredient(ItemType.WOOD_BLOCK, 2),
            CraftIngredient(ItemType.BONE, 5),
            CraftIngredient(ItemType.STONE_BLOCK, 2)
        ),
        icon = "🦴",
        description = "Canavar kemiklerinden sivreltilmiş hızlı kazma gücüne sahip özel alet."
    ),
    Recipe(
        id = "pickaxe_iron",
        name = "Demir Kazma",
        category = "Aletler",
        output = ItemType.PICKAXE_IRON,
        outputAmount = 1,
        ingredients = listOf(
            CraftIngredient(ItemType.WOOD_BLOCK, 3),
            CraftIngredient(ItemType.IRON_ORE_ITEM, 5)
        ),
        icon = "⛏️",
        description = "Derin mağaralardaki sert madenleri sökmek için dökülmüş çelik kazma."
    ),

    // Silahlar (Weapons)
    Recipe(
        id = "spear_bone",
        name = "Kemik Mızrak",
        category = "Silahlar",
        output = ItemType.SPEAR_BONE,
        outputAmount = 1,
        ingredients = listOf(
            CraftIngredient(ItemType.WOOD_BLOCK, 2),
            CraftIngredient(ItemType.BONE, 6)
        ),
        icon = "🗡️",
        description = "Keskinleştirilmiş kemik ucuyla yaratıklara yüksek kritik hasar vurur."
    ),
    Recipe(
        id = "club_stone",
        name = "Taş Gürz",
        category = "Silahlar",
        output = ItemType.CLUB_STONE,
        outputAmount = 1,
        ingredients = listOf(
            CraftIngredient(ItemType.WOOD_BLOCK, 3),
            CraftIngredient(ItemType.STONE_BLOCK, 6)
        ),
        icon = "🔨",
        description = "Ağır kaya başlığıyla düşman hatlarını yaran ezici silah."
    ),
    Recipe(
        id = "sword_iron",
        name = "Demir Kılıç",
        category = "Silahlar",
        output = ItemType.SWORD_IRON,
        outputAmount = 1,
        ingredients = listOf(
            CraftIngredient(ItemType.WOOD_BLOCK, 2),
            CraftIngredient(ItemType.IRON_ORE_ITEM, 6),
            CraftIngredient(ItemType.LEATHER, 2)
        ),
        icon = "⚔️",
        description = "Gölge yaratıklarına ve gecenin iblislerine karşı keskin çelik kılıç."
    ),
    Recipe(
        id = "bow_hunter",
        name = "Avcı Yayı",
        category = "Silahlar",
        output = ItemType.BOW_HUNTER,
        outputAmount = 1,
        ingredients = listOf(
            CraftIngredient(ItemType.WOOD_BLOCK, 4),
            CraftIngredient(ItemType.LEATHER, 3),
            CraftIngredient(ItemType.FEATHER, 2)
        ),
        icon = "🏹",
        description = "Sessizce uzaktan avlanmayı sağlayan esnek ahşap yay."
    ),
    Recipe(
        id = "void_blade",
        name = "Gölge Kılıcı",
        category = "Silahlar",
        output = ItemType.VOID_BLADE,
        outputAmount = 1,
        ingredients = listOf(
            CraftIngredient(ItemType.IRON_ORE_ITEM, 3),
            CraftIngredient(ItemType.RUNE_CRYSTAL, 6),
            CraftIngredient(ItemType.SHADOW_ESSENCE, 3)
        ),
        icon = "🗡️",
        description = "Abissal karanlık özüyle yıkanmış, korkutucu güçte efsanevi kılıç."
    ),
    Recipe(
        id = "rune_staff",
        name = "Rün Asa",
        category = "Silahlar",
        output = ItemType.RUNE_STAFF,
        outputAmount = 1,
        ingredients = listOf(
            CraftIngredient(ItemType.WOOD_BLOCK, 4),
            CraftIngredient(ItemType.RUNE_CRYSTAL, 5),
            CraftIngredient(ItemType.MIMIC_GEM, 2)
        ),
        icon = "🔮",
        description = "Kadim rün büyülerini odaklayıp düşmanları mor alevle yakan mistik asa."
    ),

    // Zırh & Ekipman (Armor & Equipment)
    Recipe(
        id = "bone_helmet",
        name = "Kemik Miğfer",
        category = "Zırh & Ekipman",
        output = ItemType.BONE_HELMET,
        outputAmount = 1,
        ingredients = listOf(
            CraftIngredient(ItemType.BONE, 8),
            CraftIngredient(ItemType.LEATHER, 2)
        ),
        icon = "🪖",
        description = "Canavar kafatasından yapılmış, baş bölgesini koruyan sert miğfer."
    ),
    Recipe(
        id = "leather_armor",
        name = "Deri Zırh",
        category = "Zırh & Ekipman",
        output = ItemType.LEATHER_ARMOR,
        outputAmount = 1,
        ingredients = listOf(
            CraftIngredient(ItemType.LEATHER, 6),
            CraftIngredient(ItemType.FEATHER, 4)
        ),
        icon = "🛡️",
        description = "Gölge pençelerinin darbelerini emen hafif ve esnek göğüs koruması."
    ),
    Recipe(
        id = "shadow_ring",
        name = "Gölge Yüzüğü",
        category = "Zırh & Ekipman",
        output = ItemType.SHADOW_RING,
        outputAmount = 1,
        ingredients = listOf(
            CraftIngredient(ItemType.SHADOW_ESSENCE, 3),
            CraftIngredient(ItemType.RUNE_CRYSTAL, 2)
        ),
        icon = "💍",
        description = "Kullanıcısına fazladan karanlık güç bağışlayan tılsımlı yüzük."
    ),

    // Eşya & Malzeme (Items & Consumables)
    Recipe(
        id = "leather_craft",
        name = "İşlenmiş Deri (x2)",
        category = "Eşya & Malzeme",
        output = ItemType.LEATHER,
        outputAmount = 2,
        ingredients = listOf(
            CraftIngredient(ItemType.RAW_MEAT, 2),
            CraftIngredient(ItemType.FEATHER, 2)
        ),
        icon = "📜",
        description = "Tabaklanarak sertleştirilmiş giysi ve zırh derisi."
    ),
    Recipe(
        id = "torch_craft",
        name = "Meşale (x4)",
        category = "Eşya & Malzeme",
        output = ItemType.TORCH,
        outputAmount = 4,
        ingredients = listOf(
            CraftIngredient(ItemType.WOOD_BLOCK, 2),
            CraftIngredient(ItemType.STONE_BLOCK, 1)
        ),
        icon = "🕯️",
        description = "Karanlık zindan ve mağara derinliklerini aydınlatan ışık meşalesi."
    ),
    Recipe(
        id = "health_potion_craft",
        name = "Can İksiri (x2)",
        category = "Eşya & Malzeme",
        output = ItemType.HEALTH_POTION,
        outputAmount = 2,
        ingredients = listOf(
            CraftIngredient(ItemType.RUNE_CRYSTAL, 2),
            CraftIngredient(ItemType.RAW_MEAT, 2)
        ),
        icon = "🧪",
        description = "Ağır yaraları anında iyileştirip canlılık kazandıran şifalı sıvı."
    ),
    Recipe(
        id = "wood_block_craft",
        name = "Ahşap Blok (x5)",
        category = "Eşya & Malzeme",
        output = ItemType.WOOD_BLOCK,
        outputAmount = 5,
        ingredients = listOf(
            CraftIngredient(ItemType.DIRT_BLOCK, 5),
            CraftIngredient(ItemType.STONE_BLOCK, 2)
        ),
        icon = "🪵",
        description = "Yapı inşası ve üretim için işlenmiş ahşap blokları."
    )
)

data class OreInfo(
    val icon: String,
    val name: String,
    val depth: String,
    val hardness: String,
    val goldValue: Int,
    val description: String,
    val color: Color
)

val oreEncyclopedia = listOf(
    OreInfo("🧱", "Toprak & Çim", "Yüzey (0m - 14m)", "10 DYN", 1, "Yüzeyi kaplayan çim ve nemli toprak katmanı.", Color(0xFF8D6E63)),
    OreInfo("🪨", "Gölge Taş", "Derinlik (14m - 60m)", "30 DYN", 5, "Mağara duvarlarını oluşturan koyu renkli sert taş.", Color(0xFF78909C)),
    OreInfo("⛏️", "Demir Cevheri", "Derinlik (15m - 35m)", "25 DYN", 18, "Zırh ve sağlam kazmalar için işlenebilir maden.", Color(0xFFFFB74D)),
    OreInfo("🌟", "Altın Cevheri", "Derinlik (25m - 45m)", "40 DYN", 65, "Mistik eşyalar ve tüccarlar için değerli soy metal.", Color(0xFFFFD54F)),
    OreInfo("🔮", "Rün Kristali", "Derinlik (30m - 60m)", "60 DYN", 140, "Karanlıkta mor ışık saçan gizemli abyssal kristal.", Color(0xFFE040FB)),
    OreInfo("🌋", "Obsidyen Kayacı", "Abissal Çekirdek (42m+)", "120 DYN", 300, "Magma eriyiğinin donmasıyla oluşan kırılmaz cam.", Color(0xFF7C4DFF))
)

@Composable
fun CraftingAndQuestDrawer(
    uiState: GameUiState,
    onCraft: (Recipe) -> Unit,
    onClose: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) } // 0: Üretim, 1: Görevler, 2: Madenler
    var selectedCategory by remember { mutableStateOf("Tümü") }
    var selectedRecipe by remember { mutableStateOf(craftingRecipes.first()) }

    // Helper to calculate owned amount of any item
    fun getOwnedCount(item: ItemType): Int {
        return uiState.hotbar.filter { it.item == item }.sumOf { it.count }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xCC080610))
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.98f)
                .fillMaxHeight(0.92f),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF140F24)),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.5.dp, Color(0xFFAB47BC))
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                // Drawer Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Handyman,
                            contentDescription = "Forging Anvil",
                            tint = Color(0xFFFFD54F),
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "KADİM DEMİRCİ & GÖREV REHBERİ",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFE040FB)
                        )
                    }
                    IconButton(onClick = onClose, modifier = Modifier.testTag("close_drawer_btn")) {
                        Icon(Icons.Default.Close, contentDescription = "Kapat", tint = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Navigation Tabs
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = Color(0xFF1F1836),
                    contentColor = Color.White,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            color = Color(0xFF00E5FF)
                        )
                    }
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("🔨 Demirci & Üretim", fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("📜 Görevler", fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                    )
                    Tab(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        text = { Text("💎 Maden Rehberi", fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                when (selectedTab) {
                    0 -> {
                        // --- FORGE & CRAFTING OVERLAY VIEW ---
                        Column(modifier = Modifier.weight(1f)) {
                            // Top Stock Tracker Bar
                            val resourceStock = listOf(
                                Triple(ItemType.WOOD_BLOCK, "🪵 Ahşap", Color(0xFFFFB74D)),
                                Triple(ItemType.BONE, "🦴 Kemik", Color(0xFFEEEEEE)),
                                Triple(ItemType.STONE_BLOCK, "🪨 Taş", Color(0xFFB0BEC5)),
                                Triple(ItemType.IRON_ORE_ITEM, "⛓️ Demir", Color(0xFFFFCC80)),
                                Triple(ItemType.RUNE_CRYSTAL, "💎 Rün", Color(0xFFE040FB)),
                                Triple(ItemType.LEATHER, "📜 Deri", Color(0xFF8D6E63)),
                                Triple(ItemType.FEATHER, "🪶 Tüy", Color(0xFF80DEEA)),
                                Triple(ItemType.SHADOW_ESSENCE, "🔮 Öz", Color(0xFFB388FF))
                            )

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF1B1430)),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, Color(0xFF382A5C))
                            ) {
                                LazyRow(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    items(resourceStock) { (item, name, color) ->
                                        val count = getOwnedCount(item)
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier
                                                .background(Color(0xFF261D42), RoundedCornerShape(6.dp))
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Text(name, fontSize = 11.sp, color = color, fontWeight = FontWeight.SemiBold)
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("$count", fontSize = 11.sp, color = if (count > 0) Color(0xFFFFD54F) else Color.Gray, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // Category Filter Chips
                            val categories = listOf("Tümü", "Aletler", "Silahlar", "Zırh & Ekipman", "Eşya & Malzeme")
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                items(categories) { cat ->
                                    val isSelected = cat == selectedCategory
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (isSelected) Color(0xFF8E24AA) else Color(0xFF231942))
                                            .border(1.dp, if (isSelected) Color(0xFFE040FB) else Color(0xFF4A3B69), RoundedCornerShape(8.dp))
                                            .clickable { selectedCategory = cat }
                                            .padding(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = cat,
                                            fontSize = 11.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isSelected) Color.White else Color(0xFFB39DDB)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Main Crafting Split Screen (Left: Recipe List, Right: Recipe Inspector & Forge)
                            val filteredRecipes = if (selectedCategory == "Tümü") {
                                craftingRecipes
                            } else {
                                craftingRecipes.filter { it.category == selectedCategory }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                // Left Panel: Recipe List
                                LazyColumn(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight(),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    items(filteredRecipes) { recipe ->
                                        val isSelected = recipe.id == selectedRecipe.id
                                        val canCraftAll = recipe.ingredients.all { getOwnedCount(it.item) >= it.amount }

                                        Card(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { selectedRecipe = recipe }
                                                .testTag("select_recipe_${recipe.id}"),
                                            colors = CardDefaults.cardColors(
                                                containerColor = if (isSelected) Color(0xFF322359) else Color(0xFF1D1533)
                                            ),
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(
                                                if (isSelected) 1.5.dp else 1.dp,
                                                if (isSelected) Color(0xFF00E5FF) else if (canCraftAll) Color(0xFF00E676) else Color(0xFF382A5C)
                                            )
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .padding(10.dp)
                                                    .fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Text(recipe.icon, fontSize = 22.sp)
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Column {
                                                        Text(
                                                            text = recipe.name,
                                                            fontWeight = FontWeight.Bold,
                                                            color = Color.White,
                                                            fontSize = 13.sp
                                                        )
                                                        Text(
                                                            text = recipe.category,
                                                            fontSize = 10.sp,
                                                            color = Color(0xFFB39DDB)
                                                        )
                                                    }
                                                }

                                                if (canCraftAll) {
                                                    Box(
                                                        modifier = Modifier
                                                            .clip(RoundedCornerShape(4.dp))
                                                            .background(Color(0xFF1B5E20))
                                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                                    ) {
                                                        Text("ÜRETİLEBİLİR", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF69F0AE))
                                                    }
                                                } else {
                                                    Box(
                                                        modifier = Modifier
                                                            .clip(RoundedCornerShape(4.dp))
                                                            .background(Color(0xFF37171C))
                                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                                    ) {
                                                        Text("EKSİK", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFF5252))
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                // Right Panel: Selected Recipe Forge Inspector
                                val curCanCraft = selectedRecipe.ingredients.all { getOwnedCount(it.item) >= it.amount }

                                Card(
                                    modifier = Modifier
                                        .weight(1.1f)
                                        .fillMaxHeight(),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1A132E)),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, Color(0xFF8E24AA))
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .padding(12.dp)
                                            .fillMaxSize(),
                                        verticalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column {
                                            // Item Header & Title
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(44.dp)
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(Color(0xFF281C45))
                                                        .border(1.dp, Color(0xFFE040FB), RoundedCornerShape(8.dp)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(selectedRecipe.icon, fontSize = 24.sp)
                                                }
                                                Spacer(modifier = Modifier.width(10.dp))
                                                Column {
                                                    Text(
                                                        text = selectedRecipe.name,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color.White,
                                                        fontSize = 15.sp
                                                    )
                                                    Text(
                                                        text = "Çıktı: ${selectedRecipe.outputAmount}x ${selectedRecipe.output.displayName}",
                                                        fontSize = 11.sp,
                                                        color = Color(0xFFFFD54F)
                                                    )
                                                }
                                            }

                                            Spacer(modifier = Modifier.height(8.dp))

                                            // Item Description & Stats
                                            Text(
                                                text = selectedRecipe.description,
                                                fontSize = 11.sp,
                                                color = Color.LightGray,
                                                lineHeight = 15.sp
                                            )

                                            if (selectedRecipe.output.damage > 0 || selectedRecipe.output.miningPower > 0) {
                                                Spacer(modifier = Modifier.height(6.dp))
                                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                                    if (selectedRecipe.output.damage > 0) {
                                                        Text("⚔️ Hasar: +${selectedRecipe.output.damage}", fontSize = 11.sp, color = Color(0xFFFF5252), fontWeight = FontWeight.Bold)
                                                    }
                                                    if (selectedRecipe.output.miningPower > 0) {
                                                        Text("⛏️ Kazma Gücü: +${selectedRecipe.output.miningPower}", fontSize = 11.sp, color = Color(0xFF80DEEA), fontWeight = FontWeight.Bold)
                                                    }
                                                }
                                            }

                                            Spacer(modifier = Modifier.height(10.dp))

                                            // Required Materials Breakdown Header
                                            Text(
                                                text = "GEREKLİ MALZEMELER:",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFFAB47BC)
                                            )

                                            Spacer(modifier = Modifier.height(6.dp))

                                            // Ingredients List
                                            LazyColumn(
                                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                                modifier = Modifier.weight(1f, fill = false)
                                            ) {
                                                items(selectedRecipe.ingredients) { ing ->
                                                    val owned = getOwnedCount(ing.item)
                                                    val isEnough = owned >= ing.amount
                                                    val progress = (owned.toFloat() / ing.amount.toFloat()).coerceAtMost(1.0f)

                                                    Card(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        colors = CardDefaults.cardColors(
                                                            containerColor = if (isEnough) Color(0xFF1E2E25) else Color(0xFF2A1B22)
                                                        ),
                                                        shape = RoundedCornerShape(6.dp)
                                                    ) {
                                                        Column(modifier = Modifier.padding(6.dp)) {
                                                            Row(
                                                                modifier = Modifier.fillMaxWidth(),
                                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                                verticalAlignment = Alignment.CenterVertically
                                                            ) {
                                                                Text(
                                                                    text = "${ing.item.iconName} ${ing.item.displayName}",
                                                                    fontSize = 11.sp,
                                                                    color = Color.White,
                                                                    fontWeight = FontWeight.Medium
                                                                )
                                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                                    Text(
                                                                        text = "$owned / ${ing.amount}",
                                                                        fontSize = 11.sp,
                                                                        fontWeight = FontWeight.Bold,
                                                                        color = if (isEnough) Color(0xFF00E676) else Color(0xFFFF5252)
                                                                    )
                                                                    Spacer(modifier = Modifier.width(4.dp))
                                                                    if (isEnough) {
                                                                        Icon(Icons.Default.Check, contentDescription = null, tint = Color(0xFF00E676), modifier = Modifier.size(12.dp))
                                                                    } else {
                                                                        Icon(Icons.Default.Close, contentDescription = null, tint = Color(0xFFFF5252), modifier = Modifier.size(12.dp))
                                                                    }
                                                                }
                                                            }
                                                            Spacer(modifier = Modifier.height(4.dp))
                                                            LinearProgressIndicator(
                                                                progress = { progress },
                                                                modifier = Modifier
                                                                    .fillMaxWidth()
                                                                    .height(3.dp)
                                                                    .clip(CircleShape),
                                                                color = if (isEnough) Color(0xFF00E676) else Color(0xFFFF5252),
                                                                trackColor = Color(0xFF140F24)
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(8.dp))

                                        // Big Forge Button
                                        Button(
                                            onClick = { onCraft(selectedRecipe) },
                                            enabled = curCanCraft,
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = Color(0xFF8E24AA),
                                                disabledContainerColor = Color(0xFF2C223D)
                                            ),
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(42.dp)
                                                .testTag("craft_item_${selectedRecipe.id}")
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.AutoAwesome,
                                                    contentDescription = null,
                                                    tint = if (curCanCraft) Color(0xFFFFD54F) else Color.Gray,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = if (curCanCraft) "ÖRS'TE DÖV VE ÜRET 🔨" else "MALZEME EKSİK ❌",
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 12.sp,
                                                    color = if (curCanCraft) Color.White else Color.Gray
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    1 -> {
                        // Quests Tab
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(uiState.quests) { q ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (q.isCompleted) Color(0xFF1B382B) else Color(0xFF21173B)
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(
                                        1.dp,
                                        if (q.isCompleted) Color(0xFF00E676) else Color(0xFF4A148C)
                                    )
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(q.title, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 14.sp)
                                            Text(
                                                if (q.isCompleted) "TAMAMLANDI ✅" else "${q.currentCount}/${q.targetCount}",
                                                fontWeight = FontWeight.Bold,
                                                color = if (q.isCompleted) Color(0xFF00E676) else Color(0xFFFFD54F),
                                                fontSize = 12.sp
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(q.description, fontSize = 12.sp, color = Color.LightGray)
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            "Ödül: +${q.rewardAmount} ${q.rewardItem.displayName}",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF80DEEA)
                                        )
                                    }
                                }
                            }
                        }
                    }
                    2 -> {
                        // Ore Encyclopedia Tab
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(oreEncyclopedia) { ore ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1636)),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, ore.color.copy(alpha = 0.6f))
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .padding(12.dp)
                                            .fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(ore.icon, fontSize = 28.sp)
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(ore.name, fontWeight = FontWeight.Bold, color = ore.color, fontSize = 14.sp)
                                                Text("💰 ${ore.goldValue} Altın", fontWeight = FontWeight.Bold, color = Color(0xFFFFD54F), fontSize = 13.sp)
                                            }
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text("📍 ${ore.depth}  |  🛡️ ${ore.hardness}", fontSize = 11.sp, color = Color(0xFF80DEEA))
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(ore.description, fontSize = 11.sp, color = Color.LightGray)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
