package com.example.data.model

import androidx.compose.ui.graphics.Color

enum class Season(
    val displayName: String,
    val icon: String,
    val particleColor: Color,
    val description: String
) {
    SPRING("İlkbahar", "🌸", Color(0xFFF8BBD0), "Filizlenme ve Çiçek Sporları"),
    SUMMER("Yaz", "☀️", Color(0xFFFFCC80), "Gölge Sıcağı ve Alev Parıltıları"),
    AUTUMN("Sonbahar", "🍂", Color(0xFFFFB74D), "Kızıl Yapraklar ve Sisli Rüzgar"),
    WINTER("Kış", "❄️", Color(0xFFE0F7FA), "Buzul Don ve Kar Yağışı")
}

data class TimeState(
    val hour: Float = 8.0f, // 0.0 to 24.0
    val season: Season = Season.SPRING,
    val dayCount: Int = 1
) {
    val timeFormatted: String
        get() {
            val h = hour.toInt() % 24
            val m = ((hour - h) * 60).toInt()
            return String.format("%02d:%02d", h, m)
        }

    val isNight: Boolean
        get() = hour < 5.0f || hour > 19.5f

    val dayPhaseName: String
        get() = when {
            hour in 5.0f..8.0f -> "Gündoğumu"
            hour in 8.0f..17.0f -> "Gündüz"
            hour in 17.0f..20.0f -> "Alacakaranlık"
            else -> "Karanlık Gece"
        }
}

enum class TileType(
    val title: String,
    val isSolid: Boolean,
    val maxDurability: Int,
    val lightLevel: Int,
    val color: Color,
    val darkColor: Color
) {
    AIR("Hava", false, 0, 0, Color.Transparent, Color.Transparent),
    DIRT("Toprak", true, 3, 0, Color(0xFF5D4037), Color(0xFF3E2723)),
    MOSS_DIRT("Yosunlu Toprak", true, 3, 0, Color(0xFF33691E), Color(0xFF1B5E20)),
    SHADOW_STONE("Gölge Taşı", true, 8, 0, Color(0xFF37474F), Color(0xFF212121)),
    DARK_WOOD("Karanlık Ahşap", true, 4, 0, Color(0xFF4E342E), Color(0xFF2C1D18)),
    IRON_ORE("Demir Cevheri", true, 12, 0, Color(0xFF78909C), Color(0xFF455A64)),
    GOLD_ORE("Altın Cevheri", true, 15, 1, Color(0xFFFFB300), Color(0xFFFF8F00)),
    RUNE_CRYSTAL("Rün Kristali", true, 10, 10, Color(0xFFB388FF), Color(0xFF7C4DFF)),
    OBSIDIAN("Obsidyen", true, 30, 0, Color(0xFF1A1A24), Color(0xFF0D0D12)),
    TORCH("Meşale", false, 1, 12, Color(0xFFFFB74D), Color(0xFFF57C00)),
    CHEST("Sandık", false, 5, 2, Color(0xFF8D6E63), Color(0xFF5D4037)),
    WOOD_WALL("Ahşap Duvar", false, 2, 0, Color(0xFF3E2723), Color(0xFF2C1D18)),
    LEAF("Yeşil Yaprak", false, 1, 0, Color(0xFF2E7D32), Color(0xFF1B5E20)),
    BUSH("Çalı", false, 1, 0, Color(0xFF43A047), Color(0xFF2E7D32)),
    FLOWER("Bahar Çiçeği", false, 1, 1, Color(0xFFF48FB1), Color(0xFFD81B60))
}

enum class ItemType(
    val id: String,
    val displayName: String,
    val iconName: String,
    val category: String,
    val placeTile: TileType? = null,
    val damage: Int = 0,
    val miningPower: Int = 0
) {
    PICKAXE_WOOD("pickaxe_wood", "Tahta Kazma", "⛏️", "Alet", null, damage = 3, miningPower = 1),
    PICKAXE_STONE("pickaxe_stone", "Taş Kazma", "⛏️", "Alet", null, damage = 5, miningPower = 2),
    PICKAXE_BONE("pickaxe_bone", "Kemik Kazma", "🦴", "Alet", null, damage = 6, miningPower = 2),
    PICKAXE_IRON("pickaxe_iron", "Demir Kazma", "⛏️", "Alet", null, damage = 8, miningPower = 3),
    SPEAR_BONE("spear_bone", "Kemik Mızrak", "🗡️", "Silah", null, damage = 14, miningPower = 1),
    CLUB_STONE("club_stone", "Taş Gürz", "🔨", "Silah", null, damage = 16, miningPower = 2),
    SWORD_IRON("sword_iron", "Demir Kılıç", "⚔️", "Silah", null, damage = 18, miningPower = 1),
    BOW_HUNTER("bow_hunter", "Avcı Yayı", "🏹", "Silah", null, damage = 22, miningPower = 0),
    VOID_BLADE("void_blade", "Gölge Kılıcı", "🗡️", "Silah", null, damage = 35, miningPower = 2),
    RUNE_STAFF("rune_staff", "Rün Asa", "🔮", "Silah", null, damage = 28, miningPower = 0),
    BONE_HELMET("bone_helmet", "Kemik Miğfer", "🪖", "Ekipman", null, damage = 0, miningPower = 0),
    LEATHER_ARMOR("leather_armor", "Deri Zırh", "🛡️", "Ekipman", null, damage = 0, miningPower = 0),
    SHADOW_RING("shadow_ring", "Gölge Yüzüğü", "💍", "Aksesuar", null, damage = 8, miningPower = 0),
    DIRT_BLOCK("dirt_block", "Toprak", "🟫", "Blok", TileType.DIRT),
    STONE_BLOCK("stone_block", "Gölge Taşı", "⬛", "Blok", TileType.SHADOW_STONE),
    WOOD_BLOCK("wood_block", "Ahşap", "🪵", "Blok", TileType.DARK_WOOD),
    TORCH("torch_item", "Meşale", "🕯️", "Eşya", TileType.TORCH),
    RUNE_CRYSTAL("crystal_item", "Rün Kristali", "💎", "Eşya", TileType.RUNE_CRYSTAL),
    IRON_ORE_ITEM("iron_ore_item", "Demir Cevheri", "⛓️", "Malzeme"),
    GOLD_ORE_ITEM("gold_ore_item", "Altın Cevheri", "🟡", "Malzeme"),
    HEALTH_POTION("health_potion", "Can İksiri", "🧪", "Tüketim"),
    RAW_MEAT("raw_meat", "Taze Et", "🥩", "Tüketim"),
    BONE("bone_item", "Kuru Kemik", "🦴", "Malzeme"),
    FEATHER("feather_item", "Kuş Tüyü", "🪶", "Malzeme"),
    LEATHER("leather_item", "İşlenmiş Deri", "📜", "Malzeme"),
    SHADOW_ESSENCE("shadow_essence", "Gölge Özü", "🔮", "Malzeme"),
    MIMIC_GEM("mimic_gem", "Efsanevi Mücevher", "💎", "Malzeme")
}

data class InventorySlot(
    val item: ItemType,
    var count: Int
)

enum class CharacterClass(val title: String, val description: String, val baseHp: Int, val baseMana: Int) {
    SHADOW_HUNTER("Gölge Avcısı", "Hızlı hareket eder, yüksek fiziksel hasar.", 100, 30),
    RUNE_MAGE("Rün Büyücüsü", "Kadim büyülerle çevresini aydınlatır.", 75, 100),
    CRYPT_WARDEN("Mahzen Muhafızı", "Madenlerde yüksek dayanıklılık ve savunma.", 140, 20)
}

data class CharacterCustomization(
    val name: String = "Gölge Gezgini",
    val characterClass: CharacterClass = CharacterClass.SHADOW_HUNTER,
    val skinToneIndex: Int = 0,
    val hairStyleIndex: Int = 0,
    val hairColorIndex: Int = 0,
    val cloakColorIndex: Int = 0,
    val eyeGlowIndex: Int = 0
)

enum class EnemyType(
    val typeName: String,
    val baseColor: Color,
    val icon: String = "👾",
    val isNightOnly: Boolean = false,
    val isDayOnly: Boolean = false,
    val isAnimal: Boolean = false,
    val isMimic: Boolean = false,
    val isBoss: Boolean = false
) {
    DAY_SLIME("Gündüz Slime", Color(0xFF76FF03), icon = "🟢", isDayOnly = true),
    WILD_BOAR("Yaban Domuzu", Color(0xFF8D6E63), icon = "🐗", isDayOnly = true),
    
    NIGHT_DEMON("Karanlık Gece İblisi", Color(0xFFFF1744), icon = "👹", isNightOnly = true),
    VOID_HUNTER("Karanlık İblis Avcı", Color(0xFFD500F9), icon = "🥷", isNightOnly = true),
    CRYSTAL_BAT("Kristal Gece Yarasası", Color(0xFF00B0FF), icon = "🦇", isNightOnly = true),
    
    MIMIC_CHEST("Şüpheli Ahşap Sandık", Color(0xFF8D6E63), icon = "📦", isMimic = true),
    
    CHICKEN("Çayır Tavuğu", Color(0xFFFFF59D), icon = "🐔", isAnimal = true),
    COW("Benekli İnek", Color(0xFFEEEEEE), icon = "🐮", isAnimal = true),
    SHEEP("Dağ Koyunu", Color(0xFFF5F5F5), icon = "🐑", isAnimal = true),
    
    ABYSS_BOSS("Abissal Mahzen Dev Golemi", Color(0xFFFF3D00), icon = "🗿", isBoss = true)
}

data class Enemy(
    val id: String,
    val name: String,
    val enemyType: EnemyType = EnemyType.DAY_SLIME,
    var x: Float,
    var y: Float,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var hp: Int,
    val maxHp: Int,
    val damage: Int,
    val color: Color = enemyType.baseColor,
    val radius: Float = if (enemyType.isBoss) 36f else 16f,
    var isGrounded: Boolean = false,
    var hitTimer: Int = 0,
    var mimicHitCount: Int = 0, // 0: Passive item disguised, 1: Clinked, 2: Aggressive
    var isAggressive: Boolean = !enemyType.isMimic && !enemyType.isAnimal,
    var isTamed: Boolean = false,
    val colorShade: Color = color
)

data class FloatingText(
    val text: String,
    var x: Float,
    var y: Float,
    val color: Color,
    var life: Float = 1.0f
)

enum class ParticleType {
    DEBRIS,       // Block destruction fragments with gravity & rotation
    RAIN,         // Falling raindrops that splash on collision
    RAIN_SPLASH,  // Micro droplets bursting on ground hit
    SNOW,         // Gentle drifting snowflakes
    FOG,          // Soft expanding mist / fog clouds
    SPORE,        // Bioluminescent cave fireflies / spores
    EMBER,        // Rising hot embers from torches / magma
    LIGHT_ORB,    // Glowing magic sparks / light halos
    HEART         // Floating heart particles for taming
}

data class Particle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    val color: Color,
    val secondaryColor: Color? = null,
    var life: Float = 1.0f,
    val maxLife: Float = 1.0f,
    var size: Float = 4f,
    val type: ParticleType = ParticleType.DEBRIS,
    var rotation: Float = 0f,
    val vRot: Float = 0f,
    val gravity: Float = 0f,
    val bounce: Boolean = false
)

data class Quest(
    val id: String,
    val title: String,
    val description: String,
    val targetCount: Int,
    var currentCount: Int = 0,
    var isCompleted: Boolean = false,
    val rewardItem: ItemType,
    val rewardAmount: Int
)
