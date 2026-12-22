package com.example.data.catalog

import androidx.compose.ui.graphics.Color
import com.example.data.model.SnakePattern
import com.example.data.model.SnakeSkin

object SnakeCatalog {

    private data class Seed(
        val name: String,
        val primary: Long,
        val secondary: Long,
        val accent: Long,
        val eye: Long,
        val pattern: SnakePattern,
        val headStyle: Int,
        val desc: String,
    )

    // 100 distinct handcrafted snake skins grouped into 5 escalating tiers (20 per tier).
    // Tier pricing follows ~10x progression between tier anchors (0/100 -> 1k -> 10k -> 100k -> 1M cap).
    private val tier1Seeds = listOf(
        Seed("Classic Nokia", 0xFF0F380F, 0xFF306230, 0xFF9BBC0F, 0xFF9BBC0F, SnakePattern.PIXEL_RETRO, 0, "The timeless 1997 monochrome legend"),
        Seed("Neon Green", 0xFF00E676, 0xFF00A152, 0xFFB9F6CA, 0xFF001C10, SnakePattern.SMOOTH_GLOW, 4, "Electric arcade phosphor glow"),
        Seed("Mint Breeze", 0xFF4FD1C5, 0xFF285E61, 0xFFE6FFFA, 0xFF102A2B, SnakePattern.STRIPES, 4, "Cool crisp mint bands"),
        Seed("Amber Wasp", 0xFFFFB300, 0xFF212121, 0xFFFFE082, 0xFFFFFFFF, SnakePattern.STRIPES, 1, "Sharp yellow-black warning stripes"),
        Seed("Coral Reef", 0xFFFF6E61, 0xFFFFA87F, 0xFFFFF1EB, 0xFF2E120F, SnakePattern.DIAMOND_SCALES, 4, "Warm tropical coral scales"),
        Seed("Berry Pulse", 0xFFD81B60, 0xFF880E4F, 0xFFFF80AB, 0xFFFFFFFF, SnakePattern.SMOOTH_GLOW, 4, "Vibrant magenta shimmer"),
        Seed("Sky Viper", 0xFF29B6F6, 0xFF0277BD, 0xFFE1F5FE, 0xFF012438, SnakePattern.DIAMOND_SCALES, 1, "Crisp azure diamond pattern"),
        Seed("Forest Moss", 0xFF558B2F, 0xFF33691E, 0xFFC5E1A5, 0xFFFFF8E1, SnakePattern.PIXEL_RETRO, 0, "Pixel woodland ranger"),
        Seed("Crimson Stripe", 0xFFE53935, 0xFF4A0E0E, 0xFFFFCDD2, 0xFFFFEB3B, SnakePattern.STRIPES, 1, "Bold ruby racing stripes"),
        Seed("Tangerine Pop", 0xFFFF7043, 0xFFBF360C, 0xFFFFE0B2, 0xFF241008, SnakePattern.SMOOTH_GLOW, 4, "Bright citrus energy trail"),
        Seed("Slate Steel", 0xFF78909C, 0xFF37474F, 0xFFCFD8DC, 0xFF00E5FF, SnakePattern.CYBER_CIRCUIT, 2, "Brushed metallic frame"),
        Seed("Jade Sprout", 0xFF26A69A, 0xFF004D40, 0xFFA7FFEB, 0xFFFFEB3B, SnakePattern.DIAMOND_SCALES, 4, "Polished river jade"),
        Seed("Lavender Mist", 0xFF9575CD, 0xFF512DA8, 0xFFEDE7F6, 0xFF1F1238, SnakePattern.SHADOW_MIST, 4, "Soft violet twilight aura"),
        Seed("Retro Brick", 0xFFB85C38, 0xFF5C2C16, 0xFFE8B89E, 0xFFFFFFFF, SnakePattern.PIXEL_RETRO, 0, "8-bit terracotta blocks"),
        Seed("Citrus Lime", 0xFFC0CA33, 0xFF827717, 0xFFF4FF81, 0xFF1B1F04, SnakePattern.STRIPES, 4, "Zesty glowing lime segments"),
        Seed("Cobalt Dot", 0xFF3949AB, 0xFF1A237E, 0xFFC5CAE9, 0xFFFFD54F, SnakePattern.PIXEL_RETRO, 0, "Deep indigo retro matrix"),
        Seed("Sandstone", 0xFFD4A373, 0xFF7F5539, 0xFFFAEDCD, 0xFF2B1C11, SnakePattern.DIAMOND_SCALES, 1, "Desert canyon stealth"),
        Seed("Bubblegum", 0xFFF48FB1, 0xFFC2185B, 0xFFFFFFFF, 0xFF3D0C1E, SnakePattern.TOXIC_BUBBLES, 4, "Playful glossy pink pops"),
        Seed("Pea Matrix", 0xFF7CB342, 0xFF1B5E20, 0xFFDCE775, 0xFF0D260F, SnakePattern.PIXEL_RETRO, 0, "Handheld LCD green homage"),
        Seed("Arctic Seal", 0xFF90CAF9, 0xFF1565C0, 0xFFFFFFFF, 0xFF082442, SnakePattern.ICE_CRYSTAL, 4, "Frost-tipped coastal swimmer"),
    )

    private val tier2Seeds = listOf(
        Seed("Fire Snake", 0xFFFF5722, 0xFFB71C1C, 0xFFFFEB3B, 0xFFFFFFFF, SnakePattern.FLAME_TRAIL, 3, "Blazing ember core with sparks"),
        Seed("Ice Snake", 0xFF80DEEA, 0xFF00838F, 0xFFE0F7FA, 0xFF00252B, SnakePattern.ICE_CRYSTAL, 1, "Crystalline glacial shards"),
        Seed("Electric Blue", 0xFF00B0FF, 0xFF01579B, 0xFFB3E5FC, 0xFFFFFF00, SnakePattern.ELECTRIC_ARC, 2, "High-voltage blue arcs"),
        Seed("Toxic Snake", 0xFF76FF03, 0xFF1B5E20, 0xFFCCFF90, 0xFFFF1744, SnakePattern.TOXIC_BUBBLES, 1, "Acidic bubbling venom"),
        Seed("Magma Fang", 0xFFDD2C00, 0xFF260904, 0xFFFF9100, 0xFFFFF59D, SnakePattern.LAVA_CRACKS, 3, "Cooling basalt with lava veins"),
        Seed("Cyber Cyan", 0xFF00E5FF, 0xFF0A1E33, 0xFF18FFFF, 0xFFFF2E93, SnakePattern.CYBER_CIRCUIT, 2, "Illuminated circuit pathways"),
        Seed("Golden Scale", 0xFFFFD54F, 0xFF8D5B00, 0xFFFFF8E1, 0xFF2B1C00, SnakePattern.DIAMOND_SCALES, 3, "Warm burnished gold plates"),
        Seed("Neon Pink", 0xFFFF2E93, 0xFF6A0038, 0xFFFFB2D9, 0xFF00E5FF, SnakePattern.SMOOTH_GLOW, 4, "Synthwave horizon glow"),
        Seed("Jade Dragon", 0xFF00C853, 0xFF004D20, 0xFFFFD740, 0xFFFFEB3B, SnakePattern.ROYAL_CROWN, 3, "Emerald serpent with gold crest"),
        Seed("Thunder Volt", 0xFFFFEA00, 0xFF263238, 0xFFFFFFFF, 0xFF00E5FF, SnakePattern.ELECTRIC_ARC, 2, "Crackling storm coil"),
        Seed("Shadow Fang", 0xFF37474F, 0xFF10161A, 0xFF90A4AE, 0xFFFF1744, SnakePattern.SHADOW_MIST, 1, "Silent smoke silhouette"),
        Seed("Plasma Viper", 0xFFEA80FC, 0xFF4A148C, 0xFFFFFFFF, 0xFF00E5FF, SnakePattern.ELECTRIC_ARC, 1, "Ionized violet energy"),
        Seed("Glacier Core", 0xFF4FC3F7, 0xFF0D47A1, 0xFFFFFFFF, 0xFF021A3D, SnakePattern.ICE_CRYSTAL, 2, "Sharp frozen prism"),
        Seed("Ember Wasp", 0xFFFF9800, 0xFF3E1800, 0xFFFFE57F, 0xFFFFFFFF, SnakePattern.FLAME_TRAIL, 1, "Flickering amber heat"),
        Seed("Venom Violet", 0xFFAA00FF, 0xFF25003E, 0xFF76FF03, 0xFF76FF03, SnakePattern.TOXIC_BUBBLES, 1, "Radioactive purple haze"),
        Seed("Copper Mech", 0xFFE67E22, 0xFF4E2A0B, 0xFFFAD7A0, 0xFF00E5FF, SnakePattern.CYBER_CIRCUIT, 2, "Steampunk riveted coil"),
        Seed("Scarlet Crest", 0xFFFF1744, 0xFF560015, 0xFFFFD740, 0xFFFFFFFF, SnakePattern.ROYAL_CROWN, 3, "Ruby sovereign armor"),
        Seed("Deep Ocean", 0xFF006064, 0xFF002528, 0xFF64FFDA, 0xFFFFFFFF, SnakePattern.DIAMOND_SCALES, 4, "Bioluminescent trench swimmer"),
        Seed("Sakura Drift", 0xFFFFB7C5, 0xFFC2185B, 0xFFFFFFFF, 0xFF4A0E24, SnakePattern.SHADOW_MIST, 4, "Soft spring petal aura"),
        Seed("Pixel Gold", 0xFFFFC107, 0xFF6D4C00, 0xFFFFF59D, 0xFF2E1E00, SnakePattern.PIXEL_RETRO, 0, "Retro arcade coin blocks"),
    )

    private val tier3Seeds = listOf(
        Seed("Golden Snake", 0xFFFFC933, 0xFFB87900, 0xFFFFF6B3, 0xFF3B2400, SnakePattern.ROYAL_CROWN, 3, "Gleaming solid gold majesty"),
        Seed("Rainbow Snake", 0xFFFF3D7F, 0xFF2979FF, 0xFF00E676, 0xFFFFFFFF, SnakePattern.RAINBOW_FLOW, 4, "Shifting prism spectrum"),
        Seed("Shadow Snake", 0xFF21212B, 0xFF07070A, 0xFF7C4DFF, 0xFFFF3D7F, SnakePattern.SHADOW_MIST, 1, "Phantom void walker"),
        Seed("Lava Snake", 0xFFFF3D00, 0xFF1F0602, 0xFFFFEA00, 0xFFFFFFFF, SnakePattern.LAVA_CRACKS, 3, "Molten volcanic magma"),
        Seed("Crystal Snake", 0xFFB2EBF2, 0xFF4DD0E1, 0xFFFFFFFF, 0xFF7C4DFF, SnakePattern.ICE_CRYSTAL, 3, "Faceted refracting quartz"),
        Seed("Cyber Snake", 0xFF00FF9C, 0xFF0A1424, 0xFF00E5FF, 0xFFFF2E93, SnakePattern.CYBER_CIRCUIT, 2, "Neon neural matrix body"),
        Seed("Lightning Snake", 0xFFE3F2FD, 0xFF1565C0, 0xFF00E5FF, 0xFFFFFF00, SnakePattern.ELECTRIC_ARC, 3, "Branching white-blue bolts"),
        Seed("Solar Flare", 0xFFFFAB00, 0xFFD50000, 0xFFFFFF8D, 0xFFFFFFFF, SnakePattern.FLAME_TRAIL, 3, "Coronal sun eruption"),
        Seed("Aurora Borealis", 0xFF00E676, 0xFF3D5AFE, 0xFFEA80FC, 0xFFFFFFFF, SnakePattern.RAINBOW_FLOW, 4, "Polar sky ribbon"),
        Seed("Obsidian Pulse", 0xFF263238, 0xFF090D10, 0xFF00E5FF, 0xFF00FF9C, SnakePattern.LAVA_CRACKS, 2, "Black glass glowing seams"),
        Seed("Acid Rain", 0xFFAEEA00, 0xFF003300, 0xFF00E676, 0xFFFFEB3B, SnakePattern.TOXIC_BUBBLES, 2, "Corrosive hyper-glow"),
        Seed("Frost Phoenix", 0xFF00B0FF, 0xFF4A148C, 0xFFE0F7FA, 0xFFFFEA00, SnakePattern.ICE_CRYSTAL, 3, "Blue fire winter spirit"),
        Seed("Mecha Titan", 0xFFB0BEC5, 0xFF263238, 0xFFFF5252, 0xFF00E5FF, SnakePattern.CYBER_CIRCUIT, 2, "Heavy alloy battle frame"),
        Seed("Blood Moon", 0xFFB71C1C, 0xFF1A0005, 0xFFFF8A80, 0xFFFFEB3B, SnakePattern.SHADOW_MIST, 3, "Eclipse crimson hunter"),
        Seed("Emerald Prism", 0xFF00E676, 0xFF004D40, 0xFFFFFFFF, 0xFFFFD740, SnakePattern.ICE_CRYSTAL, 1, "Cut emerald gem facets"),
        Seed("Sunset Synth", 0xFFFF6D00, 0xFFAA00FF, 0xFFFFEB3B, 0xFFFFFFFF, SnakePattern.RAINBOW_FLOW, 4, "Outrun horizon gradient"),
        Seed("Biolume Jelly", 0xFF18FFFF, 0xFF1A237E, 0xFFFF4081, 0xFFFFFFFF, SnakePattern.TOXIC_BUBBLES, 4, "Deep-sea neon drifter"),
        Seed("Thunder God", 0xFFFFD600, 0xFF0D47A1, 0xFFFFFFFF, 0xFF00E5FF, SnakePattern.ELECTRIC_ARC, 3, "Storm-forged champion"),
        Seed("Ironclad Gold", 0xFF37474F, 0xFF102027, 0xFFFFC107, 0xFFFFC107, SnakePattern.ROYAL_CROWN, 2, "Obsidian steel & gold trim"),
        Seed("Mystic Lotus", 0xFFEC407A, 0xFF4A148C, 0xFFFFE082, 0xFFFFFFFF, SnakePattern.DIAMOND_SCALES, 4, "Blossom petal geometry"),
    )

    private val tier4Seeds = listOf(
        Seed("Galaxy Snake", 0xFF536DFE, 0xFF120A38, 0xFFFF80AB, 0xFFFFFFFF, SnakePattern.GALAXY_STARS, 3, "Swirling nebula starfield"),
        Seed("Diamond Snake", 0xFFE0F7FA, 0xFF80DEEA, 0xFFFFFFFF, 0xFF00B0FF, SnakePattern.ICE_CRYSTAL, 3, "Flawless radiant diamond"),
        Seed("Inferno Dragon", 0xFFFF3D00, 0xFF3E0000, 0xFFFFD740, 0xFFFFFFFF, SnakePattern.FLAME_TRAIL, 3, "Mythic fire wyrm"),
        Seed("Supernova", 0xFFFFEA00, 0xFFFF1744, 0xFFFFFFFF, 0xFF00E5FF, SnakePattern.GALAXY_STARS, 3, "Exploding stellar core"),
        Seed("Quantum Circuit", 0xFF00E5FF, 0xFF080E1E, 0xFFFF00E5, 0xFFFFFFFF, SnakePattern.CYBER_CIRCUIT, 2, "Photon quantum pathways"),
        Seed("Void Serpent", 0xFF311B92, 0xFF05020A, 0xFFE040FB, 0xFFFFFFFF, SnakePattern.SHADOW_MIST, 3, "Event horizon shadow"),
        Seed("Chroma Wave", 0xFF00FF9C, 0xFF7C4DFF, 0xFFFFEB3B, 0xFFFFFFFF, SnakePattern.RAINBOW_FLOW, 4, "Hypnotic neon spectrum"),
        Seed("Royal Pharaoh", 0xFFFFD700, 0xFF0D47A1, 0xFF00E5FF, 0xFFFFFFFF, SnakePattern.ROYAL_CROWN, 3, "Lapis & gold dynasty"),
        Seed("Volcanic God", 0xFFFF6D00, 0xFF1C0906, 0xFFFFEA00, 0xFFFF1744, SnakePattern.LAVA_CRACKS, 3, "Core of the earth"),
        Seed("Zero Kelvin", 0xFF84FFFF, 0xFF01579B, 0xFFFFFFFF, 0xFF18FFFF, SnakePattern.ICE_CRYSTAL, 3, "Absolute zero frost"),
        Seed("Tesla Arc", 0xFF18FFFF, 0xFF1A237E, 0xFFFFFFFF, 0xFFFFEA00, SnakePattern.ELECTRIC_ARC, 2, "Arcing coil discharge"),
        Seed("Nebula Crown", 0xFFEA80FC, 0xFF1A0033, 0xFF00E5FF, 0xFFFFD740, SnakePattern.GALAXY_STARS, 3, "Starlight sovereign"),
        Seed("Toxic Titan", 0xFF76FF03, 0xFF0A2400, 0xFFFFEA00, 0xFFFF1744, SnakePattern.TOXIC_BUBBLES, 3, "Hyper-mutated reactor"),
        Seed("Platinum Mech", 0xFFECEFF1, 0xFF37474F, 0xFF00E5FF, 0xFFFF2E93, SnakePattern.CYBER_CIRCUIT, 2, "Titanium future chassis"),
        Seed("Ruby Sovereign", 0xFFD50000, 0xFF2E000A, 0xFFFFD740, 0xFFFFFFFF, SnakePattern.ROYAL_CROWN, 3, "Imperial crimson crown"),
        Seed("Sapphire Storm", 0xFF2962FF, 0xFF001970, 0xFF80D8FF, 0xFFFFFFFF, SnakePattern.ELECTRIC_ARC, 3, "Oceanic thunder bolt"),
        Seed("Prism Shifter", 0xFFFF4081, 0xFF00E5FF, 0xFFFFEA00, 0xFF121212, SnakePattern.RAINBOW_FLOW, 1, "Refracting rainbow crystal"),
        Seed("Wraith Flame", 0xFF00E676, 0xFF051A14, 0xFFB9F6CA, 0xFFFFFFFF, SnakePattern.FLAME_TRAIL, 1, "Spectral emerald blaze"),
        Seed("Comet Tail", 0xFF80D8FF, 0xFF101935, 0xFFFFFFFF, 0xFFFFEA00, SnakePattern.GALAXY_STARS, 4, "Icy streak across space"),
        Seed("Imperial Jade", 0xFF00E676, 0xFF003D29, 0xFFFFD740, 0xFFFFFFFF, SnakePattern.ROYAL_CROWN, 3, "Celestial dragon jade"),
    )

    private val tier5Seeds = listOf(
        Seed("Cosmic Emperor", 0xFFFFD700, 0xFF120042, 0xFF00E5FF, 0xFFFFFFFF, SnakePattern.GALAXY_STARS, 3, "Supreme ruler of stars"),
        Seed("Infinity Prism", 0xFFFFFFFF, 0xFF7C4DFF, 0xFF00FF9C, 0xFF000000, SnakePattern.RAINBOW_FLOW, 3, "Endless spectrum energy"),
        Seed("Omega Cyber", 0xFF00FF9C, 0xFF04070D, 0xFFFF006E, 0xFFFFFFFF, SnakePattern.CYBER_CIRCUIT, 2, "Apex digital organism"),
        Seed("Astral Phoenix", 0xFFFFAB00, 0xFF4A148C, 0xFFFFFFFF, 0xFF00E5FF, SnakePattern.FLAME_TRAIL, 3, "Reborn from starlight"),
        Seed("Celestial Diamond", 0xFFFFFFFF, 0xFF40C4FF, 0xFFE040FB, 0xFF0A192F, SnakePattern.ICE_CRYSTAL, 3, "Radiant astral diamond"),
        Seed("Black Hole", 0xFF0A0612, 0xFF000000, 0xFFFF9100, 0xFFFFFFFF, SnakePattern.GALAXY_STARS, 3, "Light-bending singularity"),
        Seed("Zeus Lightning", 0xFFFFF176, 0xFF0D47A1, 0xFFFFFFFF, 0xFF00E5FF, SnakePattern.ELECTRIC_ARC, 3, "Olympian thunder sovereign"),
        Seed("Dragon God", 0xFFFF1744, 0xFF210008, 0xFFFFD740, 0xFFFFFFFF, SnakePattern.LAVA_CRACKS, 3, "Mythic world-breaker"),
        Seed("Aurora Crown", 0xFF69F0AE, 0xFF304FFE, 0xFFFF80AB, 0xFFFFFFFF, SnakePattern.ROYAL_CROWN, 3, "Northern light majesty"),
        Seed("Chrono Rift", 0xFF18FFFF, 0xFF311B92, 0xFFFFD740, 0xFFFFFFFF, SnakePattern.SHADOW_MIST, 2, "Time-bending viper"),
        Seed("Opal Majesty", 0xFFEA80FC, 0xFF00BFA5, 0xFFFFF59D, 0xFFFFFFFF, SnakePattern.DIAMOND_SCALES, 3, "Iridescent royal opal"),
        Seed("Hypernova", 0xFFFFFFFF, 0xFFFF3D00, 0xFF00E5FF, 0xFF000000, SnakePattern.GALAXY_STARS, 3, "Universe-lit brilliance"),
        Seed("Dark Matter", 0xFF7C4DFF, 0xFF05020A, 0xFF00E5FF, 0xFFFF2E93, SnakePattern.SHADOW_MIST, 3, "Unseen cosmic force"),
        Seed("Golden Genesis", 0xFFFFEA00, 0xFF5C3B00, 0xFFFFFFFF, 0xFF000000, SnakePattern.ROYAL_CROWN, 3, "First light of gold"),
        Seed("Eternal Flame", 0xFFFF6D00, 0xFF2E0854, 0xFFFFFF8D, 0xFFFFFFFF, SnakePattern.FLAME_TRAIL, 3, "Violet-gold immortal fire"),
        Seed("Quantum Angel", 0xFFE3F2FD, 0xFF4527A0, 0xFFFFD740, 0xFF00E5FF, SnakePattern.CYBER_CIRCUIT, 3, "Radiant cyber wings"),
        Seed("Titan Reactor", 0xFF00E676, 0xFF121212, 0xFFFFEA00, 0xFFFFFFFF, SnakePattern.TOXIC_BUBBLES, 2, "Unstable core overdrive"),
        Seed("Starlight Myth", 0xFF82B1FF, 0xFF0B0A2B, 0xFFFFE57F, 0xFFFFFFFF, SnakePattern.GALAXY_STARS, 4, "Constellation storyteller"),
        Seed("Nirvana Wave", 0xFFFF80AB, 0xFF00E5FF, 0xFF69F0AE, 0xFFFFFFFF, SnakePattern.RAINBOW_FLOW, 4, "Harmonic final aura"),
        Seed("Endless One", 0xFFA7D928, 0xFF0F380F, 0xFFFFD700, 0xFFFFFFFF, SnakePattern.ROYAL_CROWN, 3, "Crown tribute to 1997"),
    )

    val all: List<SnakeSkin> = buildList(100) {
        var idCounter = 1
        fun appendTier(seeds: List<Seed>, tier: Int, basePrice: Long, stepPrice: Long) {
            seeds.forEachIndexed { idx, s ->
                val price = if (tier == 1 && idx == 0) 0L else basePrice + (idx * stepPrice)
                add(
                    SnakeSkin(
                        id = idCounter++,
                        name = s.name,
                        tier = tier,
                        price = price,
                        primary = Color(s.primary),
                        secondary = Color(s.secondary),
                        accent = Color(s.accent),
                        eyeColor = Color(s.eye),
                        glowColor = Color(s.accent),
                        pattern = s.pattern,
                        headStyle = s.headStyle,
                        description = s.desc,
                    )
                )
            }
        }
        // ~10x progression per tier anchor: 100 -> 1,000 -> 10,000 -> 100,000 -> 1,000,000
        appendTier(tier1Seeds, 1, 100L, 45L)          // #1 = 0, #2..20 = 145..955
        appendTier(tier2Seeds, 2, 1_000L, 450L)       // #21..40 = 1,000..9,550
        appendTier(tier3Seeds, 3, 10_000L, 4_500L)    // #41..60 = 10,000..95,500
        appendTier(tier4Seeds, 4, 100_000L, 40_000L)  // #61..80 = 100,000..860,000
        appendTier(tier5Seeds, 5, 1_000_000L, 250_000L) // #81..100 = 1M..5.75M
    }

    private val byIdMap: Map<Int, SnakeSkin> = all.associateBy { it.id }

    fun byId(id: Int): SnakeSkin = byIdMap[id] ?: all.first()
}
