package com.example.data.model

import androidx.compose.ui.graphics.Color

enum class GameMode(val dbKey: String, val title: String, val subtitle: String) {
    NO_WALL("no_wall", "No Wall", "Wrap smoothly across opposite edges"),
    SQUARE_WALL("square_wall", "Square Wall", "Classic enclosed glowing square arena"),
    SHAPED_ARENA("shaped_arena", "Shaped Arenas", "8 unique geometric & obstacle maps");

    companion object {
        fun fromKey(key: String): GameMode = entries.find { it.dbKey == key } ?: NO_WALL
    }
}

enum class ArenaShape(
    val dbKey: String,
    val title: String,
    val subtitle: String,
    val price: Long,
    val cols: Int,
    val rows: Int,
) {
    SQUARE("square", "Square", "Balanced 18×18 classic box", 0L, 18, 18),
    RECTANGLE("rectangle", "Rectangle", "Tall 16×22 corridor run", 150L, 16, 22),
    CIRCLE("circle", "Circle", "Smooth radial arena chamber", 400L, 19, 19),
    DIAMOND("diamond", "Diamond", "Sharp 45° angled corners", 900L, 19, 19),
    HEXAGON("hexagon", "Hexagon", "Six-sided honeycomb cage", 2_000L, 19, 19),
    OCTAGON("octagon", "Octagon", "Chamfered combat octagon", 4_500L, 19, 19),
    TRIANGLE("triangle", "Triangle", "Tight tapering pyramid trap", 9_000L, 21, 21),
    PILLAR_CROSS("pillar_cross", "Fortress", "Custom obstacle pillar arena", 18_000L, 19, 19);

    companion object {
        fun fromKey(key: String): ArenaShape = entries.find { it.dbKey == key } ?: SQUARE
    }
}

enum class ControlScheme(val dbKey: String, val label: String) {
    BOTH("both", "Swipe + D-Pad"),
    SWIPE("swipe", "Swipe Only"),
    DPAD("dpad", "D-Pad Only");

    companion object {
        fun fromKey(key: String): ControlScheme = entries.find { it.dbKey == key } ?: BOTH
    }
}

enum class DifficultyPreset(val dbKey: String, val label: String, val baseStepMs: Long) {
    RELAXED("relaxed", "Relaxed", 175L),
    CLASSIC("classic", "Classic", 138L),
    TURBO("turbo", "Turbo", 104L);

    companion object {
        fun fromKey(key: String): DifficultyPreset = entries.find { it.dbKey == key } ?: CLASSIC
    }
}

enum class SnakePattern {
    PIXEL_RETRO,
    SMOOTH_GLOW,
    STRIPES,
    DIAMOND_SCALES,
    FLAME_TRAIL,
    ICE_CRYSTAL,
    ELECTRIC_ARC,
    RAINBOW_FLOW,
    GALAXY_STARS,
    CYBER_CIRCUIT,
    LAVA_CRACKS,
    ROYAL_CROWN,
    SHADOW_MIST,
    TOXIC_BUBBLES,
}

data class SnakeSkin(
    val id: Int,
    val name: String,
    val tier: Int, // 1=Common, 2=Rare, 3=Epic, 4=Legendary, 5=Mythic
    val price: Long,
    val primary: Color,
    val secondary: Color,
    val accent: Color,
    val eyeColor: Color,
    val glowColor: Color,
    val pattern: SnakePattern,
    val headStyle: Int, // 0=retro block, 1=viper, 2=mecha, 3=dragon, 4=rounded
    val description: String,
) {
    val tierLabel: String
        get() = when (tier) {
            1 -> "Classic"
            2 -> "Rare"
            3 -> "Epic"
            4 -> "Legendary"
            else -> "Mythic"
        }
}

enum class FoodCategory(val title: String) {
    ALL("All"),
    FRUIT("Fruit"),
    FAST_FOOD("Fast Food"),
    DESSERT("Dessert"),
    VEGGIE("Veggie"),
    SNACK("Snack"),
    DRINK("Drinks"),
    ASIAN("Asian"),
    GOURMET("Gourmet"),
    MYSTIC("Mystic"),
}

enum class FoodShape {
    APPLE,
    BANANA,
    STRAWBERRY,
    WATERMELON,
    ORANGE,
    GRAPES,
    PINEAPPLE,
    CHERRY,
    BURGER,
    PIZZA,
    DONUT,
    CUPCAKE,
    CHOCOLATE,
    ICE_CREAM,
    SANDWICH,
    CANDY,
    CAKE,
    CARROT,
    MUSHROOM,
    CHEESE,
    DRINK_CUP,
    SUSHI,
    BOWL,
    STAR_GEM,
}

data class FoodItem(
    val id: Int,
    val name: String,
    val tier: Int, // 1..5
    val price: Long,
    val coinReward: Int,
    val scoreBonus: Int,
    val category: FoodCategory,
    val shape: FoodShape,
    val primary: Color,
    val secondary: Color,
    val accent: Color,
    val hasSparkle: Boolean,
    val description: String,
) {
    val tierLabel: String
        get() = when (tier) {
            1 -> "Fresh"
            2 -> "Tasty"
            3 -> "Deluxe"
            4 -> "Exotic"
            else -> "Golden"
        }
}

enum class MissionMetric {
    FOOD_COLLECTED,
    COINS_EARNED,
    BEST_SCORE,
    GAMES_PLAYED,
    SURVIVE_SECONDS,
    SNAKES_OWNED,
}

data class MissionDef(
    val id: String,
    val title: String,
    val description: String,
    val metric: MissionMetric,
    val target: Int,
    val rewardCoins: Long,
    val isDaily: Boolean,
)

data class DailyRewardDef(
    val day: Int,
    val coins: Long,
    val label: String,
)

object GameCatalogDefaults {
    val dailyRewards: List<DailyRewardDef> = listOf(
        DailyRewardDef(1, 50L, "Day 1"),
        DailyRewardDef(2, 100L, "Day 2"),
        DailyRewardDef(3, 175L, "Day 3"),
        DailyRewardDef(4, 275L, "Day 4"),
        DailyRewardDef(5, 400L, "Day 5"),
        DailyRewardDef(6, 650L, "Day 6"),
        DailyRewardDef(7, 1_200L, "Day 7 Bonus"),
    )

    val missions: List<MissionDef> = listOf(
        MissionDef("food_20", "Hungry Start", "Collect 20 food items", MissionMetric.FOOD_COLLECTED, 20, 120L, true),
        MissionDef("coins_100", "Coin Hunter", "Earn 100 coins in runs", MissionMetric.COINS_EARNED, 100, 150L, true),
        MissionDef("score_50", "Half Century", "Achieve a score of 50", MissionMetric.BEST_SCORE, 50, 200L, true),
        MissionDef("games_3", "Triple Run", "Play 3 games", MissionMetric.GAMES_PLAYED, 3, 100L, true),
        MissionDef("survive_60", "Survivor", "Survive 60 seconds in one game", MissionMetric.SURVIVE_SECONDS, 60, 180L, true),
        MissionDef("food_100", "Feast Master", "Collect 100 total food items", MissionMetric.FOOD_COLLECTED, 100, 500L, false),
        MissionDef("score_150", "Arcade Legend", "Reach a score of 150", MissionMetric.BEST_SCORE, 150, 800L, false),
        MissionDef("survive_180", "Endurance Pro", "Survive 3 minutes in one run", MissionMetric.SURVIVE_SECONDS, 180, 1_000L, false),
        MissionDef("games_15", "Dedicated Player", "Complete 15 total games", MissionMetric.GAMES_PLAYED, 15, 750L, false),
        MissionDef("snakes_5", "Collector", "Unlock 5 different snakes", MissionMetric.SNAKES_OWNED, 5, 600L, false),
        MissionDef("coins_2500", "Treasury Builder", "Earn 2,500 lifetime coins", MissionMetric.COINS_EARNED, 2_500, 1_500L, false),
        MissionDef("score_300", "Grandmaster", "Reach a score of 300", MissionMetric.BEST_SCORE, 300, 2_500L, false),
    )
}
