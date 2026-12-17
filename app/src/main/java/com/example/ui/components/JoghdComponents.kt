package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.entity.LanguageEntity
import com.example.data.local.entity.UserProfileEntity
import com.example.ui.theme.*

@Composable
fun LtrTargetText(
    text: String,
    modifier: Modifier = Modifier,
    style: androidx.compose.ui.text.TextStyle = MaterialTheme.typography.titleLarge,
    color: Color = MaterialTheme.colorScheme.onSurface,
    textAlign: TextAlign = TextAlign.Start
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Text(
            text = text,
            modifier = modifier,
            style = style.copy(fontFamily = InterFontFamily),
            color = color,
            textAlign = textAlign
        )
    }
}

@Composable
fun JojoMascotBadge(
    equippedSkinId: String,
    size: Dp = 84.dp,
    modifier: Modifier = Modifier
) {
    val skinBadge = when (equippedSkinId) {
        "skin_scholar" -> "🎓"
        "skin_explorer" -> "🧭"
        "skin_royal" -> "👑"
        else -> null
    }
    val ringColor = when (equippedSkinId) {
        "skin_royal" -> Gold
        "skin_scholar" -> SkyInfo
        "skin_explorer" -> StreakAmber
        else -> PrimaryGreen
    }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(MintSoft, Cream)
                    )
                )
                .border(3.dp, ringColor, CircleShape)
                .padding(4.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_jojo_hero),
                contentDescription = "جوجو، جغد مهربان اپلیکیشن جغد",
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
        }
        if (skinBadge != null) {
            Surface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 2.dp, y = (-2).dp),
                shape = CircleShape,
                color = GoldSoft,
                border = BorderStroke(1.5.dp, Gold)
            ) {
                Text(
                    text = skinBadge,
                    fontSize = 16.sp,
                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
fun JoghdPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = PrimaryGreen,
    contentColor: Color = Color.White,
    testTag: String? = null
) {
    val scale by animateFloatAsState(
        targetValue = if (enabled) 1f else 0.98f,
        animationSpec = spring(),
        label = "btn_scale"
    )
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .heightIn(min = 52.dp)
            .scale(scale)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = BorderSoft,
            disabledContentColor = TextMuted
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp, pressedElevation = 0.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun JoghdTopStatsBar(
    user: UserProfileEntity,
    language: LanguageEntity?,
    onLanguageClick: () -> Unit,
    onHeartsClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    unreadNotifications: Int,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Target language pill
            Surface(
                onClick = onLanguageClick,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("language_switcher_chip"),
                shape = RoundedCornerShape(14.dp),
                color = MintSoft,
                border = BorderStroke(1.dp, Mint)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = language?.flagEmoji ?: "🇬🇧", fontSize = 18.sp)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = language?.persianName ?: "انگلیسی",
                        style = MaterialTheme.typography.labelMedium,
                        color = ForestGreen,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                StatPill(emoji = "🔥", value = "${user.streakDays}", bg = StreakAmberSoft, fg = StreakAmber)
                StatPill(emoji = "⚡", value = "${user.xp}", bg = GoldSoft, fg = GoldDark)
                StatPill(emoji = "🪙", value = "${user.coins}", bg = MintSoft, fg = ForestGreen)

                Surface(
                    onClick = onHeartsClick,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("hearts_pill_button"),
                    shape = RoundedCornerShape(14.dp),
                    color = HeartCoralSoft
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("❤️", fontSize = 14.sp)
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = "${user.hearts}",
                            style = MaterialTheme.typography.labelMedium,
                            color = HeartCoral
                        )
                    }
                }

                Box {
                    IconButton(
                        onClick = onNotificationsClick,
                        modifier = Modifier.testTag("notifications_button")
                    ) {
                        Text("🔔", fontSize = 18.sp)
                    }
                    if (unreadNotifications > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 6.dp, end = 6.dp)
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(HeartCoral)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatPill(
    emoji: String,
    value: String,
    bg: Color,
    fg: Color
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = bg
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(emoji, fontSize = 13.sp)
            Spacer(Modifier.width(3.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium,
                color = fg,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun JoghdElevatedCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val baseModifier = modifier
        .fillMaxWidth()
        .shadow(3.dp, RoundedCornerShape(20.dp), ambientColor = ForestGreen.copy(alpha = 0.08f))
    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = baseModifier,
            shape = RoundedCornerShape(20.dp),
            color = containerColor,
            border = BorderStroke(1.dp, borderColor)
        ) {
            Column(modifier = Modifier.padding(16.dp), content = content)
        }
    } else {
        Surface(
            modifier = baseModifier,
            shape = RoundedCornerShape(20.dp),
            color = containerColor,
            border = BorderStroke(1.dp, borderColor)
        ) {
            Column(modifier = Modifier.padding(16.dp), content = content)
        }
    }
}
