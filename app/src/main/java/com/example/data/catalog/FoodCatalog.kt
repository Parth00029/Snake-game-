package com.example.data.catalog

import androidx.compose.ui.graphics.Color
import com.example.data.model.FoodCategory
import com.example.data.model.FoodItem
import com.example.data.model.FoodShape

object FoodCatalog {

    private data class Seed(
        val name: String,
        val cat: FoodCategory,
        val shape: FoodShape,
        val primary: Long,
        val secondary: Long,
        val accent: Long,
        val desc: String,
    )

    // 100 unique edible items grouped in 5 escalating reward tiers (20 per tier).
    // Includes all 20 requested classics right in Tier 1.
    private val tier1Seeds = listOf(
        Seed("Apple", FoodCategory.FRUIT, FoodShape.APPLE, 0xFFE53935, 0xFF66BB6A, 0xFFFFCDD2, "Crisp classic orchard apple"),
        Seed("Banana", FoodCategory.FRUIT, FoodShape.BANANA, 0xFFFFEB3B, 0xFF8D6E63, 0xFFFFF9C4, "Sweet sunny crescent banana"),
        Seed("Strawberry", FoodCategory.FRUIT, FoodShape.STRAWBERRY, 0xFFE91E63, 0xFF4CAF50, 0xFFFFE082, "Juicy seeded garden berry"),
        Seed("Watermelon", FoodCategory.FRUIT, FoodShape.WATERMELON, 0xFFFF5252, 0xFF2E7D32, 0xFF1B1B1B, "Refreshing summer wedge"),
        Seed("Orange", FoodCategory.FRUIT, FoodShape.ORANGE, 0xFFFF9800, 0xFF43A047, 0xFFFFE0B2, "Bright citrus burst"),
        Seed("Grapes", FoodCategory.FRUIT, FoodShape.GRAPES, 0xFF8E24AA, 0xFF66BB6A, 0xFFE1BEE7, "Cluster of sweet purple grapes"),
        Seed("Pineapple", FoodCategory.FRUIT, FoodShape.PINEAPPLE, 0xFFFFC107, 0xFF2E7D32, 0xFFE65100, "Golden tropical crown fruit"),
        Seed("Cherry", FoodCategory.FRUIT, FoodShape.CHERRY, 0xFFD50000, 0xFF388E3C, 0xFFFF8A80, "Twin glossy red cherries"),
        Seed("Burger", FoodCategory.FAST_FOOD, FoodShape.BURGER, 0xFFD48B3B, 0xFF5D3A1A, 0xFF66BB6A, "Stacked cheesy arcade burger"),
        Seed("Pizza", FoodCategory.FAST_FOOD, FoodShape.PIZZA, 0xFFFFCA28, 0xFFD84315, 0xFFC62828, "Hot pepperoni triangle slice"),
        Seed("Donut", FoodCategory.DESSERT, FoodShape.DONUT, 0xFFF48FB1, 0xFFD49B54, 0xFFFFEB3B, "Sprinkled frosted ring donut"),
        Seed("Cupcake", FoodCategory.DESSERT, FoodShape.CUPCAKE, 0xFFEC407A, 0xFFBCAAA4, 0xFFD50000, "Swirled icing with cherry"),
        Seed("Chocolate", FoodCategory.DESSERT, FoodShape.CHOCOLATE, 0xFF6D4C41, 0xFF4E342E, 0xFFFFD54F, "Rich cocoa snack bar"),
        Seed("Ice Cream", FoodCategory.DESSERT, FoodShape.ICE_CREAM, 0xFFFF80AB, 0xFFD49B54, 0xFFFFFFFF, "Double scoop waffle cone"),
        Seed("Sandwich", FoodCategory.FAST_FOOD, FoodShape.SANDWICH, 0xFFE6C27A, 0xFF66BB6A, 0xFFEF5350, "Layered club toast wedge"),
        Seed("Candy", FoodCategory.DESSERT, FoodShape.CANDY, 0xFFAB47BC, 0xFFFFEB3B, 0xFFFFFFFF, "Wrapped sweet arcade candy"),
        Seed("Cake", FoodCategory.DESSERT, FoodShape.CAKE, 0xFFFFE0B2, 0xFFFF4081, 0xFFFFD700, "Celebration slice with candle"),
        Seed("Carrot", FoodCategory.VEGGIE, FoodShape.CARROT, 0xFFFF7043, 0xFF43A047, 0xFFFFCCBC, "Crunchy garden orange carrot"),
        Seed("Mushroom", FoodCategory.VEGGIE, FoodShape.MUSHROOM, 0xFFD32F2F, 0xFFFFF8E1, 0xFFFFFFFF, "Spotted classic toadstool"),
        Seed("Cheese", FoodCategory.SNACK, FoodShape.CHEESE, 0xFFFFCA28, 0xFFF57F17, 0xFFFFF59D, "Swiss wedge with golden holes"),
    )

    private val tier2Seeds = listOf(
        Seed("Peach", FoodCategory.FRUIT, FoodShape.APPLE, 0xFFFFAB91, 0xFF66BB6A, 0xFFFFEBEE, "Velvety blush summer peach"),
        Seed("Pear", FoodCategory.FRUIT, FoodShape.APPLE, 0xFFC0CA33, 0xFF6D4C41, 0xFFF0F4C3, "Crisp honey orchard pear"),
        Seed("Lemon", FoodCategory.FRUIT, FoodShape.ORANGE, 0xFFFFEE58, 0xFF4CAF50, 0xFFFFFFFF, "Zesty golden citrus"),
        Seed("Lime", FoodCategory.FRUIT, FoodShape.ORANGE, 0xFF7CB342, 0xFF33691E, 0xFFDCEDC8, "Tangy bright lime"),
        Seed("Blueberry", FoodCategory.FRUIT, FoodShape.GRAPES, 0xFF3949AB, 0xFF283593, 0xFF9FA8DA, "Plump antioxidant berries"),
        Seed("Raspberry", FoodCategory.FRUIT, FoodShape.STRAWBERRY, 0xFFC2185B, 0xFF43A047, 0xFFF8BBD0, "Ruby woodland berry"),
        Seed("Kiwi", FoodCategory.FRUIT, FoodShape.WATERMELON, 0xFF8BC34A, 0xFF795548, 0xFF212121, "Fresh green kiwi slice"),
        Seed("Mango", FoodCategory.FRUIT, FoodShape.ORANGE, 0xFFFFB300, 0xFFFF5722, 0xFFFFF59D, "Tropical golden mango"),
        Seed("Avocado", FoodCategory.VEGGIE, FoodShape.APPLE, 0xFF689F38, 0xFF5D4037, 0xFFDCEDC8, "Creamy emerald avocado"),
        Seed("Broccoli", FoodCategory.VEGGIE, FoodShape.MUSHROOM, 0xFF43A047, 0xFF7CB342, 0xFF1B5E20, "Crisp green mini tree"),
        Seed("Corn", FoodCategory.VEGGIE, FoodShape.CARROT, 0xFFFFD54F, 0xFF66BB6A, 0xFFFFF8E1, "Sweet golden corn cob"),
        Seed("Tomato", FoodCategory.VEGGIE, FoodShape.APPLE, 0xFFEF5350, 0xFF388E3C, 0xFFFFCDD2, "Ripe vine-fresh tomato"),
        Seed("Chili Pepper", FoodCategory.VEGGIE, FoodShape.BANANA, 0xFFD50000, 0xFF2E7D32, 0xFFFF9100, "Fiery spicy red pepper"),
        Seed("Eggplant", FoodCategory.VEGGIE, FoodShape.BANANA, 0xFF6A1B9A, 0xFF4CAF50, 0xFFE1BEE7, "Glossy purple garden gem"),
        Seed("Hot Dog", FoodCategory.FAST_FOOD, FoodShape.SANDWICH, 0xFFE53935, 0xFFE0B06A, 0xFFFFEB3B, "Classic mustard ballpark bun"),
        Seed("Taco", FoodCategory.FAST_FOOD, FoodShape.WATERMELON, 0xFFFFCA28, 0xFF6D4C41, 0xFF66BB6A, "Crunchy fiesta shell"),
        Seed("Fries", FoodCategory.FAST_FOOD, FoodShape.DRINK_CUP, 0xFFFFD54F, 0xFFE53935, 0xFFFFF59D, "Golden crispy fry box"),
        Seed("Pretzel", FoodCategory.SNACK, FoodShape.DONUT, 0xFFB87333, 0xFF6D4C41, 0xFFFFFFFF, "Warm salted twisted knot"),
        Seed("Cookie", FoodCategory.DESSERT, FoodShape.ORANGE, 0xFFD49B54, 0xFF4E342E, 0xFFFFE0B2, "Choc-chip baked delight"),
        Seed("Popcorn", FoodCategory.SNACK, FoodShape.CUPCAKE, 0xFFFFF59D, 0xFFE53935, 0xFFFFD54F, "Cinema buttered bucket"),
    )

    private val tier3Seeds = listOf(
        Seed("Sushi Roll", FoodCategory.ASIAN, FoodShape.SUSHI, 0xFFFFFFFF, 0xFF212121, 0xFFFF7043, "Fresh salmon maki roll"),
        Seed("Ramen Bowl", FoodCategory.ASIAN, FoodShape.BOWL, 0xFFD84315, 0xFFFFCA28, 0xFF66BB6A, "Steaming savory noodle bowl"),
        Seed("Dumpling", FoodCategory.ASIAN, FoodShape.SANDWICH, 0xFFFFF3E0, 0xFFD7CCC8, 0xFF66BB6A, "Soft steamed bao parcel"),
        Seed("Onigiri", FoodCategory.ASIAN, FoodShape.PIZZA, 0xFFFFFFFF, 0xFF1B1B1B, 0xFFFF8A80, "Classic nori rice triangle"),
        Seed("Boba Tea", FoodCategory.DRINK, FoodShape.DRINK_CUP, 0xFFD7B899, 0xFF4E342E, 0xFFFF80AB, "Iced milk tea with pearls"),
        Seed("Matcha Latte", FoodCategory.DRINK, FoodShape.DRINK_CUP, 0xFF81C784, 0xFFFFFFFF, 0xFF2E7D32, "Creamy Kyoto green tea"),
        Seed("Smoothie", FoodCategory.DRINK, FoodShape.DRINK_CUP, 0xFFFF4081, 0xFF64B5F6, 0xFFFFFFFF, "Swirled berry power cup"),
        Seed("Espresso", FoodCategory.DRINK, FoodShape.BOWL, 0xFF5D4037, 0xFFFFF8E1, 0xFFD7CCC8, "Bold roasted boost shot"),
        Seed("Croissant", FoodCategory.DESSERT, FoodShape.BANANA, 0xFFD48B3B, 0xFF8D5524, 0xFFFFE0B2, "Flaky golden French pastry"),
        Seed("Macaron", FoodCategory.DESSERT, FoodShape.BURGER, 0xFF80DEEA, 0xFFFFFFFF, 0xFFFF80AB, "Delicate Parisian shell"),
        Seed("Waffle", FoodCategory.DESSERT, FoodShape.CHOCOLATE, 0xFFFFCA28, 0xFF8D5524, 0xFFFF8A80, "Grid-toasted maple waffle"),
        Seed("Pancakes", FoodCategory.DESSERT, FoodShape.BURGER, 0xFFE6B566, 0xFF6D4C41, 0xFFFFF176, "Fluffy buttered stack"),
        Seed("Pudding", FoodCategory.DESSERT, FoodShape.CUPCAKE, 0xFFFFD54F, 0xFF6D4C41, 0xFFFFFFFF, "Silky caramel custard"),
        Seed("Lollipop", FoodCategory.DESSERT, FoodShape.CANDY, 0xFFFF4081, 0xFF00E5FF, 0xFFFFFFFF, "Swirling carnival pop"),
        Seed("Glazed Berry", FoodCategory.FRUIT, FoodShape.STRAWBERRY, 0xFFD81B60, 0xFF00C853, 0xFFFFFFFF, "Candy-coated shine"),
        Seed("Dragon Fruit", FoodCategory.FRUIT, FoodShape.PINEAPPLE, 0xFFEC407A, 0xFF76FF03, 0xFF212121, "Vibrant pink pitaya"),
        Seed("Starfruit", FoodCategory.FRUIT, FoodShape.STAR_GEM, 0xFFFFEB3B, 0xFF9E9D24, 0xFFFFFFFF, "Five-pointed golden slice"),
        Seed("Pomegranate", FoodCategory.FRUIT, FoodShape.APPLE, 0xFF880E4F, 0xFFD50000, 0xFFFF8A80, "Jewel-filled ruby shell"),
        Seed("Coconut", FoodCategory.FRUIT, FoodShape.ORANGE, 0xFF6D4C41, 0xFFFFFFFF, 0xFF4CAF50, "Refreshing island classic"),
        Seed("Nachos", FoodCategory.FAST_FOOD, FoodShape.PIZZA, 0xFFFFC107, 0xFFD32F2F, 0xFF66BB6A, "Loaded crispy fiesta chips"),
    )

    private val tier4Seeds = listOf(
        Seed("Tuna Nigiri", FoodCategory.GOURMET, FoodShape.SUSHI, 0xFFFF5252, 0xFFFFFFFF, 0xFF66BB6A, "Chef-cut ruby nigiri"),
        Seed("Tempura", FoodCategory.ASIAN, FoodShape.BANANA, 0xFFFFD54F, 0xFFE65100, 0xFFFFF8E1, "Crispy golden prawn"),
        Seed("Udon Bowl", FoodCategory.ASIAN, FoodShape.BOWL, 0xFF3E2723, 0xFFFFF3E0, 0xFFFF7043, "Thick comforting broth"),
        Seed("Dim Sum", FoodCategory.ASIAN, FoodShape.GRAPES, 0xFFFFF8E1, 0xFFD7CCC8, 0xFFD50000, "Bamboo steamer trio"),
        Seed("Pho Special", FoodCategory.ASIAN, FoodShape.BOWL, 0xFF00695C, 0xFFFFECB3, 0xFF69F0AE, "Aromatic herb noodle bowl"),
        Seed("Cheesecake", FoodCategory.GOURMET, FoodShape.CAKE, 0xFFFFF8E1, 0xFFD49B54, 0xFFD50000, "Velvet berry slice"),
        Seed("Tiramisu", FoodCategory.GOURMET, FoodShape.CHOCOLATE, 0xFF8D6E63, 0xFFFFF8E1, 0xFF3E2723, "Cocoa-dusted espresso cake"),
        Seed("Gelato Cone", FoodCategory.GOURMET, FoodShape.ICE_CREAM, 0xFF80CBC4, 0xFFD49B54, 0xFFEA80FC, "Italian pistachio swirl"),
        Seed("Lobster Roll", FoodCategory.GOURMET, FoodShape.SANDWICH, 0xFFFF5252, 0xFFFFD54F, 0xFF66BB6A, "Buttered coastal delicacy"),
        Seed("Truffle Pizza", FoodCategory.GOURMET, FoodShape.PIZZA, 0xFFFFF59D, 0xFF4E342E, 0xFF66BB6A, "Artisan golden crust"),
        Seed("Wagyu Burger", FoodCategory.GOURMET, FoodShape.BURGER, 0xFFD49B54, 0xFF3E2723, 0xFFFFD700, "Signature gourmet melt"),
        Seed("Berry Parfait", FoodCategory.DESSERT, FoodShape.CUPCAKE, 0xFFEA80FC, 0xFFFFFFFF, 0xFFFF4081, "Layered cream & fruit"),
        Seed("Creme Brulee", FoodCategory.GOURMET, FoodShape.BOWL, 0xFFFFD54F, 0xFF8D5524, 0xFFFFFFFF, "Torched sugar crust"),
        Seed("Caviar Toast", FoodCategory.GOURMET, FoodShape.CHEESE, 0xFF212121, 0xFFE6C27A, 0xFF00E5FF, "Pearl luxury bite"),
        Seed("Fondue Dip", FoodCategory.GOURMET, FoodShape.BOWL, 0xFFFFCA28, 0xFFBF360C, 0xFFFFF8E1, "Warm molten cheese pot"),
        Seed("Matcha Cake", FoodCategory.DESSERT, FoodShape.CAKE, 0xFF66BB6A, 0xFFFFFFFF, 0xFFFFEB3B, "Zen green layer slice"),
        Seed("Passionfruit", FoodCategory.FRUIT, FoodShape.ORANGE, 0xFF7B1FA2, 0xFFFFD54F, 0xFF212121, "Tangy exotic pulp"),
        Seed("Gold Apple", FoodCategory.MYSTIC, FoodShape.APPLE, 0xFFFFD700, 0xFF69F0AE, 0xFFFFFFFF, "Shining legendary apple"),
        Seed("Plasma Drink", FoodCategory.DRINK, FoodShape.DRINK_CUP, 0xFF00E5FF, 0xFF7C4DFF, 0xFFFFFFFF, "Glowing energy elixir"),
        Seed("Frost Berry", FoodCategory.MYSTIC, FoodShape.STRAWBERRY, 0xFF80D8FF, 0xFFFFFFFF, 0xFF00E5FF, "Chilled glacier berry"),
    )

    private val tier5Seeds = listOf(
        Seed("Neon Apple", FoodCategory.MYSTIC, FoodShape.APPLE, 0xFF00FF9C, 0xFF00E5FF, 0xFFFFFFFF, "Cyber-charged energy core"),
        Seed("Galaxy Donut", FoodCategory.MYSTIC, FoodShape.DONUT, 0xFF536DFE, 0xFFEA80FC, 0xFFFFEA00, "Starfield glazed ring"),
        Seed("Cosmic Pizza", FoodCategory.MYSTIC, FoodShape.PIZZA, 0xFF7C4DFF, 0xFF00E5FF, 0xFFFFEA00, "Nebula cheese triangle"),
        Seed("Ruby Cherry", FoodCategory.MYSTIC, FoodShape.CHERRY, 0xFFFF1744, 0xFFFFD700, 0xFFFFFFFF, "Cut jewel twin cherries"),
        Seed("Diamond Berry", FoodCategory.MYSTIC, FoodShape.STRAWBERRY, 0xFFE0F7FA, 0xFF40C4FF, 0xFFFFFFFF, "Sparkling crystal berry"),
        Seed("Phoenix Chili", FoodCategory.MYSTIC, FoodShape.BANANA, 0xFFFF6D00, 0xFFFF1744, 0xFFFFFF8D, "Eternal flame pepper"),
        Seed("Crown Cake", FoodCategory.MYSTIC, FoodShape.CAKE, 0xFFFFD700, 0xFFFF4081, 0xFFFFFFFF, "Royal golden banquet slice"),
        Seed("Solar Citrus", FoodCategory.MYSTIC, FoodShape.ORANGE, 0xFFFFEA00, 0xFFFF6D00, 0xFFFFFFFF, "Radiant sun fruit"),
        Seed("Astral Ramen", FoodCategory.MYSTIC, FoodShape.BOWL, 0xFF311B92, 0xFF00E5FF, 0xFFFFD700, "Starlit cosmic noodles"),
        Seed("Emerald Sushi", FoodCategory.MYSTIC, FoodShape.SUSHI, 0xFF00E676, 0xFF0A2414, 0xFFFFD700, "Jade sovereign roll"),
        Seed("Meteor Burger", FoodCategory.MYSTIC, FoodShape.BURGER, 0xFFFF3D00, 0xFF1F0602, 0xFFFFEA00, "Fiery orbiting stack"),
        Seed("Aurora Shake", FoodCategory.MYSTIC, FoodShape.DRINK_CUP, 0xFF69F0AE, 0xFF7C4DFF, 0xFFFF80AB, "Polar glow smoothie"),
        Seed("Crystal Grape", FoodCategory.MYSTIC, FoodShape.GRAPES, 0xFF00E5FF, 0xFFEA80FC, 0xFFFFFFFF, "Iridescent star cluster"),
        Seed("Ambrosia Pie", FoodCategory.MYSTIC, FoodShape.CAKE, 0xFFFFF59D, 0xFFFFD700, 0xFF00E5FF, "Nectar of legends"),
        Seed("Prism Candy", FoodCategory.MYSTIC, FoodShape.CANDY, 0xFFFF4081, 0xFF00FF9C, 0xFFFFEA00, "Shifting rainbow gem"),
        Seed("Void Truffle", FoodCategory.MYSTIC, FoodShape.CHOCOLATE, 0xFF1A0033, 0xFF7C4DFF, 0xFFFFD700, "Deep space cocoa"),
        Seed("Star Gem", FoodCategory.MYSTIC, FoodShape.STAR_GEM, 0xFF00E5FF, 0xFFFFD700, 0xFFFFFFFF, "Pure sparkling energy"),
        Seed("Gold Pineapple", FoodCategory.MYSTIC, FoodShape.PINEAPPLE, 0xFFFFD700, 0xFF00E676, 0xFFFFFFFF, "Golden monarch harvest"),
        Seed("Royal Cheese", FoodCategory.MYSTIC, FoodShape.CHEESE, 0xFFFFEA00, 0xFFFF6D00, 0xFFFFFFFF, "Crown reserve wedge"),
        Seed("Omega Feast", FoodCategory.MYSTIC, FoodShape.STAR_GEM, 0xFFFFD700, 0xFFFF2E93, 0xFF00FF9C, "Ultimate coin jackpot"),
    )

    val all: List<FoodItem> = buildList(100) {
        var idCounter = 1
        fun appendTier(
            seeds: List<Seed>,
            tier: Int,
            basePrice: Long,
            stepPrice: Long,
            baseCoins: Int,
            baseScore: Int,
        ) {
            seeds.forEachIndexed { idx, s ->
                val price = if (tier == 1 && idx == 0) 0L else basePrice + (idx * stepPrice)
                val coins = baseCoins + (idx / 4) * (if (tier == 1) 1 else tier)
                val score = baseScore + (idx / 5) * tier
                add(
                    FoodItem(
                        id = idCounter++,
                        name = s.name,
                        tier = tier,
                        price = price,
                        coinReward = coins,
                        scoreBonus = score,
                        category = s.cat,
                        shape = s.shape,
                        primary = Color(s.primary),
                        secondary = Color(s.secondary),
                        accent = Color(s.accent),
                        hasSparkle = tier >= 4,
                        description = s.desc,
                    )
                )
            }
        }
        // ~10x progression per tier anchor: 100 -> 1,000 -> 10,000 -> 100,000 -> 1,000,000
        appendTier(tier1Seeds, 1, 60L, 40L, baseCoins = 5, baseScore = 10)
        appendTier(tier2Seeds, 2, 1_000L, 450L, baseCoins = 12, baseScore = 15)
        appendTier(tier3Seeds, 3, 10_000L, 4_500L, baseCoins = 28, baseScore = 22)
        appendTier(tier4Seeds, 4, 100_000L, 40_000L, baseCoins = 60, baseScore = 35)
        appendTier(tier5Seeds, 5, 1_000_000L, 200_000L, baseCoins = 125, baseScore = 50)
    }

    private val byIdMap: Map<Int, FoodItem> = all.associateBy { it.id }

    fun byId(id: Int): FoodItem = byIdMap[id] ?: all.first()
}
