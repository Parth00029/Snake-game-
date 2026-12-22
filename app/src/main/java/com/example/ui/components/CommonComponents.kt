package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.Direction
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.GoldCoinDeep
import com.example.ui.theme.LocalGameTheme
import java.text.NumberFormat
import java.util.Locale

fun formatCoins(value: Long): String {
    return when {
        value >= 1_000_000L -> String.format(Locale.US, "%.2fM", value / 1_000_000.0).removeSuffix("0").removeSuffix(".0")
        value >= 100_000L -> String.format(Locale.US, "%.0fK", value / 1_000.0)
        value >= 10_000L -> String.format(Locale.US, "%.1fK", value / 1_000.0)
        else -> NumberFormat.getIntegerInstance(Locale.US).format(value)
    }
}

fun formatExact(value: Long): String = NumberFormat.getIntegerInstance(Locale.US).format(value)

@Composable
fun ThemedBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val theme = LocalGameTheme.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(theme.bgTop, theme.bgBottom))
            ),
    ) {
        content()
    }
}

@Composable
fun CoinBalancePill(
    coins: Long,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    val theme = LocalGameTheme.current
    Surface(
        modifier = modifier.testTag("coin_balance_pill"),
        shape = RoundedCornerShape(999.dp),
        color = theme.cardBg.copy(alpha = 0.94f),
        border = BorderStroke(1.2.dp, GoldCoin.copy(alpha = 0.55f)),
        tonalElevation = 4.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = if (compact) 10.dp else 12.dp, vertical = if (compact) 5.dp else 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.MonetizationOn,
                contentDescription = stringResource(R.string.label_coins),
                tint = GoldCoin,
                modifier = Modifier.size(if (compact) 16.dp else 18.dp),
            )
            Text(
                text = formatCoins(coins),
                style = if (compact) MaterialTheme.typography.labelMedium else MaterialTheme.typography.labelLarge,
                color = GoldCoin,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun GameTopBar(
    title: String,
    coins: Long,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val theme = LocalGameTheme.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier.testTag("top_bar_back_button"),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.action_back),
                tint = MaterialTheme.colorScheme.onBackground,
            )
        }
        Spacer(Modifier.width(4.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.width(8.dp))
        CoinBalancePill(coins = coins, compact = true)
        Spacer(Modifier.width(4.dp))
    }
}

@Composable
fun TierBadge(
    tier: Int,
    label: String,
    modifier: Modifier = Modifier,
) {
    val color = tierColor(tier)
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(6.dp),
        color = color.copy(alpha = 0.18f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.55f)),
    ) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
        )
    }
}

fun tierColor(tier: Int): Color = when (tier) {
    1 -> Color(0xFF7AE582)
    2 -> Color(0xFF38BDF8)
    3 -> Color(0xFFC084FC)
    4 -> Color(0xFFFFB74D)
    else -> Color(0xFFFF5E8E)
}

@Composable
fun ArcadePrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    containerColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = MaterialTheme.colorScheme.onPrimary,
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(54.dp),
        shape = RoundedCornerShape(16.dp),
        color = if (enabled) containerColor else containerColor.copy(alpha = 0.35f),
        tonalElevation = 6.dp,
        shadowElevation = if (enabled) 6.dp else 0.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 16.sp),
                color = contentColor,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun TactileDPad(
    onDirection: (Direction) -> Unit,
    hapticsEnabled: Boolean,
    buttonSize: Dp = 58.dp,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    val fire: (Direction) -> Unit = { dir ->
        if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        onDirection(dir)
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        DPadButton(
            icon = Icons.Filled.KeyboardArrowUp,
            cd = stringResource(R.string.cd_move_up),
            size = buttonSize,
            testTag = "dpad_up",
            onClick = { fire(Direction.UP) },
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(buttonSize * 0.72f),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DPadButton(
                icon = Icons.Filled.KeyboardArrowLeft,
                cd = stringResource(R.string.cd_move_left),
                size = buttonSize,
                testTag = "dpad_left",
                onClick = { fire(Direction.LEFT) },
            )
            DPadButton(
                icon = Icons.Filled.KeyboardArrowRight,
                cd = stringResource(R.string.cd_move_right),
                size = buttonSize,
                testTag = "dpad_right",
                onClick = { fire(Direction.RIGHT) },
            )
        }
        DPadButton(
            icon = Icons.Filled.KeyboardArrowDown,
            cd = stringResource(R.string.cd_move_down),
            size = buttonSize,
            testTag = "dpad_down",
            onClick = { fire(Direction.DOWN) },
        )
    }
}

@Composable
private fun DPadButton(
    icon: ImageVector,
    cd: String,
    size: Dp,
    testTag: String,
    onClick: () -> Unit,
) {
    val theme = LocalGameTheme.current
    val effectiveSize = size.coerceAtLeast(52.dp)
    Surface(
        modifier = Modifier
            .size(effectiveSize)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = CircleShape,
        color = theme.cardBg.copy(alpha = 0.88f),
        border = BorderStroke(1.5.dp, theme.accentPrimary.copy(alpha = 0.45f)),
        tonalElevation = 4.dp,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = cd,
                tint = theme.accentPrimary,
                modifier = Modifier.size(32.dp),
            )
        }
    }
}

@Composable
fun PriceRow(
    price: Long,
    affordable: Boolean,
    modifier: Modifier = Modifier,
) {
    val color = if (affordable) GoldCoin else Color(0xFFFF8A80)
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Icon(
            imageVector = Icons.Filled.MonetizationOn,
            contentDescription = null,
            tint = if (affordable) GoldCoinDeep else color,
            modifier = Modifier.size(14.dp),
        )
        Text(
            text = formatCoins(price),
            style = MaterialTheme.typography.labelMedium,
            color = color,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            softWrap = false,
        )
    }
}
