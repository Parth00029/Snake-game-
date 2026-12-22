package com.example.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color

enum class ThemeId(val dbKey: String) {
    CLASSIC("classic"),
    NEON("neon"),
    SPACE("space"),
    NATURE("nature"),
    DARK("dark");

    companion object {
        fun fromKey(key: String): ThemeId = entries.find { it.dbKey == key } ?: CLASSIC
    }
}

enum class ArenaDecorStyle {
    LCD_DOTS,
    NEON_GRID,
    STARFIELD,
    BOTANICAL,
    CYBER_MESH,
}

data class GameThemeSpec(
    val id: ThemeId,
    val title: String,
    val subtitle: String,
    val price: Long,
    val colorScheme: ColorScheme,
    val bgTop: Color,
    val bgBottom: Color,
    val cardBg: Color,
    val cardBorder: Color,
    val arenaFloor: Color,
    val arenaFloorAlt: Color,
    val arenaGrid: Color,
    val wallPrimary: Color,
    val wallGlow: Color,
    val accentPrimary: Color,
    val accentSecondary: Color,
    val obstacleFill: Color,
    val obstacleEdge: Color,
    val decorStyle: ArenaDecorStyle,
    val isLcdLightArena: Boolean = false,
)

object GameThemes {
    val classic = GameThemeSpec(
        id = ThemeId.CLASSIC,
        title = "Classic",
        subtitle = "Nokia-inspired retro LCD green",
        price = 0L,
        colorScheme = darkColorScheme(
            primary = NokiaAccent,
            onPrimary = NokiaPixelDark,
            secondary = NokiaScreenBg,
            onSecondary = NokiaPixelDark,
            tertiary = GoldCoin,
            background = NokiaBgBottom,
            onBackground = Color(0xFFE7F5D3),
            surface = NokiaSurface,
            onSurface = Color(0xFFE7F5D3),
            surfaceVariant = NokiaSurfaceHigh,
            onSurfaceVariant = Color(0xFFAEC8A2),
            outline = Color(0xFF335C38),
            error = CrimsonAlert,
        ),
        bgTop = NokiaBgTop,
        bgBottom = NokiaBgBottom,
        cardBg = NokiaSurface,
        cardBorder = Color(0xFF2D5933),
        arenaFloor = Color(0xFF9BBC0F),
        arenaFloorAlt = Color(0xFF90B10D),
        arenaGrid = Color(0x330F380F),
        wallPrimary = NokiaPixelDark,
        wallGlow = Color(0xFF306230),
        accentPrimary = NokiaAccent,
        accentSecondary = NokiaScreenBg,
        obstacleFill = NokiaPixelDark,
        obstacleEdge = Color(0xFF3A703A),
        decorStyle = ArenaDecorStyle.LCD_DOTS,
        isLcdLightArena = true,
    )

    val neon = GameThemeSpec(
        id = ThemeId.NEON,
        title = "Neon",
        subtitle = "Electric green & cyan arcade grid",
        price = 500L,
        colorScheme = darkColorScheme(
            primary = NeonGreen,
            onPrimary = Color(0xFF002114),
            secondary = NeonCyan,
            onSecondary = Color(0xFF001C24),
            tertiary = NeonPink,
            background = NeonBgBottom,
            onBackground = Color(0xFFE6FFF8),
            surface = NeonSurface,
            onSurface = Color(0xFFE6FFF8),
            surfaceVariant = NeonSurfaceHigh,
            onSurfaceVariant = Color(0xFF91B8D6),
            outline = Color(0xFF1E3E66),
            error = CrimsonAlert,
        ),
        bgTop = NeonBgTop,
        bgBottom = NeonBgBottom,
        cardBg = NeonSurface,
        cardBorder = Color(0xFF194266),
        arenaFloor = Color(0xFF050A14),
        arenaFloorAlt = Color(0xFF091224),
        arenaGrid = Color(0x2800E5FF),
        wallPrimary = NeonCyan,
        wallGlow = NeonGreen,
        accentPrimary = NeonGreen,
        accentSecondary = NeonCyan,
        obstacleFill = Color(0xFF112A48),
        obstacleEdge = NeonCyan,
        decorStyle = ArenaDecorStyle.NEON_GRID,
    )

    val space = GameThemeSpec(
        id = ThemeId.SPACE,
        title = "Space",
        subtitle = "Deep galaxy stars & ringed planets",
        price = 2_500L,
        colorScheme = darkColorScheme(
            primary = SpaceCyan,
            onPrimary = Color(0xFF031926),
            secondary = SpaceAccent,
            onSecondary = Color(0xFF080A26),
            tertiary = SpaceMagenta,
            background = SpaceBgBottom,
            onBackground = Color(0xFFEBEEFF),
            surface = SpaceSurface,
            onSurface = Color(0xFFEBEEFF),
            surfaceVariant = SpaceSurfaceHigh,
            onSurfaceVariant = Color(0xFFA7ACE0),
            outline = Color(0xFF393780),
            error = CrimsonAlert,
        ),
        bgTop = SpaceBgTop,
        bgBottom = SpaceBgBottom,
        cardBg = SpaceSurface,
        cardBorder = Color(0xFF36337A),
        arenaFloor = Color(0xFF07061C),
        arenaFloorAlt = Color(0xFF0C0A29),
        arenaGrid = Color(0x227B8CFF),
        wallPrimary = SpaceAccent,
        wallGlow = SpaceMagenta,
        accentPrimary = SpaceCyan,
        accentSecondary = SpaceMagenta,
        obstacleFill = Color(0xFF282266),
        obstacleEdge = SpaceCyan,
        decorStyle = ArenaDecorStyle.STARFIELD,
    )

    val nature = GameThemeSpec(
        id = ThemeId.NATURE,
        title = "Nature",
        subtitle = "Lush forest canopy & sunlit flora",
        price = 10_000L,
        colorScheme = darkColorScheme(
            primary = NatureAccent,
            onPrimary = Color(0xFF08210B),
            secondary = NatureWarm,
            onSecondary = Color(0xFF2E1A00),
            tertiary = Color(0xFF81C784),
            background = NatureBgBottom,
            onBackground = Color(0xFFEAF7E8),
            surface = NatureSurface,
            onSurface = Color(0xFFEAF7E8),
            surfaceVariant = NatureSurfaceHigh,
            onSurfaceVariant = Color(0xFFA7CCA5),
            outline = Color(0xFF31613B),
            error = CrimsonAlert,
        ),
        bgTop = NatureBgTop,
        bgBottom = NatureBgBottom,
        cardBg = NatureSurface,
        cardBorder = Color(0xFF2E5C38),
        arenaFloor = NatureFloor,
        arenaFloorAlt = Color(0xFF1A3C26),
        arenaGrid = Color(0x226BD968),
        wallPrimary = NatureAccent,
        wallGlow = NatureWarm,
        accentPrimary = NatureAccent,
        accentSecondary = NatureWarm,
        obstacleFill = Color(0xFF3E2C1E),
        obstacleEdge = Color(0xFF7CB342),
        decorStyle = ArenaDecorStyle.BOTANICAL,
    )

    val dark = GameThemeSpec(
        id = ThemeId.DARK,
        title = "Dark",
        subtitle = "Futuristic obsidian, violet & blue",
        price = 50_000L,
        colorScheme = darkColorScheme(
            primary = DarkPurple,
            onPrimary = Color(0xFF1F0A3D),
            secondary = DarkBlue,
            onSecondary = Color(0xFF03152E),
            tertiary = GoldCoin,
            background = DarkBgBottom,
            onBackground = Color(0xFFF1EBFF),
            surface = DarkSurface,
            onSurface = Color(0xFFF1EBFF),
            surfaceVariant = DarkSurfaceHigh,
            onSurfaceVariant = Color(0xFFB5A9D6),
            outline = Color(0xFF3D3166),
            error = CrimsonAlert,
        ),
        bgTop = DarkBgTop,
        bgBottom = DarkBgBottom,
        cardBg = DarkSurface,
        cardBorder = Color(0xFF392D61),
        arenaFloor = Color(0xFF0A0714),
        arenaFloorAlt = Color(0xFF110D21),
        arenaGrid = Color(0x22B37CFF),
        wallPrimary = DarkPurple,
        wallGlow = DarkBlue,
        accentPrimary = DarkPurple,
        accentSecondary = DarkBlue,
        obstacleFill = Color(0xFF251B42),
        obstacleEdge = DarkBlue,
        decorStyle = ArenaDecorStyle.CYBER_MESH,
    )

    val all: List<GameThemeSpec> = listOf(classic, neon, space, nature, dark)

    fun byId(id: ThemeId): GameThemeSpec = when (id) {
        ThemeId.CLASSIC -> classic
        ThemeId.NEON -> neon
        ThemeId.SPACE -> space
        ThemeId.NATURE -> nature
        ThemeId.DARK -> dark
    }
}
