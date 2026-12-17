package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.LeaderboardEntity
import com.example.ui.components.JoghdElevatedCard
import com.example.ui.theme.*

@Composable
fun LeaderboardScreen(
    entries: List<LeaderboardEntity>,
    onToggleFriend: (LeaderboardEntity) -> Unit
) {
    var friendsOnly by remember { mutableStateOf(false) }
    val filtered = remember(entries, friendsOnly) {
        if (friendsOnly) entries.filter { it.isFriend || it.isCurrentUser } else entries
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            JoghdElevatedCard(containerColor = ForestGreen) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("🏆 لیگ زمردی هفتگی", style = MaterialTheme.typography.headlineMedium, color = Gold)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "با کسب XP در درس‌ها و مرور لغات، رتبه‌ات را ارتقا بده!",
                            style = MaterialTheme.typography.bodySmall,
                            color = Mint
                        )
                    }
                    Text("🌿", fontSize = 36.sp)
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !friendsOnly,
                    onClick = { friendsOnly = false },
                    label = { Text("جدول لیگ (${entries.size})") },
                    modifier = Modifier.heightIn(min = 48.dp)
                )
                FilterChip(
                    selected = friendsOnly,
                    onClick = { friendsOnly = true },
                    label = { Text("دوستان من") },
                    modifier = Modifier.heightIn(min = 48.dp)
                )
            }
        }

        itemsIndexed(filtered, key = { _, item -> item.id }) { index, entry ->
            val rank = index + 1
            val medal = when (rank) {
                1 -> "🥇"
                2 -> "🥈"
                3 -> "🥉"
                else -> "$rank"
            }
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = if (entry.isCurrentUser) MintSoft else CardWhite,
                border = BorderStroke(
                    width = if (entry.isCurrentUser) 2.dp else 1.dp,
                    color = if (entry.isCurrentUser) PrimaryGreen else BorderSoft
                ),
                shadowElevation = if (entry.isCurrentUser) 3.dp else 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = medal,
                        fontSize = if (rank <= 3) 22.sp else 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = ForestGreen,
                        modifier = Modifier.width(32.dp)
                    )
                    Surface(
                        shape = CircleShape,
                        color = GoldSoft,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(entry.avatarEmoji, fontSize = 22.sp)
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (entry.isCurrentUser) "${entry.displayName} (شما)" else entry.displayName,
                            style = MaterialTheme.typography.titleMedium,
                            color = ForestGreen
                        )
                        Text(
                            text = "🔥 ${entry.streakDays} روز زنجیره",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "${entry.weeklyXp} XP",
                            style = MaterialTheme.typography.titleSmall,
                            color = PrimaryGreenPressed,
                            fontWeight = FontWeight.Bold
                        )
                        if (!entry.isCurrentUser) {
                            TextButton(
                                onClick = { onToggleFriend(entry) },
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                            ) {
                                Text(
                                    text = if (entry.isFriend) "دوست ✓" else "+ دوستی",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (entry.isFriend) PrimaryGreenPressed else SkyInfo
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
