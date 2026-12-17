package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.*
import com.example.ui.components.JoghdElevatedCard
import com.example.ui.components.JojoMascotBadge
import com.example.ui.theme.*

@Composable
fun ProfileScreen(
    user: UserProfileEntity,
    language: LanguageEntity?,
    completedLessonsCount: Int,
    achievements: List<AchievementEntity>,
    unlockedIds: Set<Long>,
    dailyActivities: List<DailyActivityEntity>,
    onOpenSettings: () -> Unit,
    onOpenShop: () -> Unit,
    onOpenAdmin: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            JoghdElevatedCard(containerColor = ForestGreen) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    JojoMascotBadge(equippedSkinId = user.equippedSkinId, size = 82.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${user.avatarEmoji} ${user.fullName}", style = MaterialTheme.typography.headlineMedium, color = Cream)
                        Text(user.email, style = MaterialTheme.typography.bodySmall, color = Mint)
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(shape = RoundedCornerShape(8.dp), color = ForestGreenDark) {
                                Text(
                                    text = "سطح ${user.levelLabel}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Gold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Surface(shape = RoundedCornerShape(8.dp), color = PrimaryGreen) {
                                Text(
                                    text = language?.persianName ?: "انگلیسی",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Cream,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Quick Actions Row
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onOpenShop,
                    modifier = Modifier.weight(1f).heightIn(min = 50.dp).testTag("profile_shop_button")
                ) {
                    Icon(Icons.Outlined.Storefront, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text("فروشگاه")
                }
                OutlinedButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.weight(1f).heightIn(min = 50.dp).testTag("profile_settings_button")
                ) {
                    Icon(Icons.Outlined.Settings, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text("تنظیمات")
                }
            }
        }

        // Admin Panel Entry
        item {
            JoghdElevatedCard(
                onClick = onOpenAdmin,
                containerColor = GoldSoft,
                borderColor = Gold,
                modifier = Modifier.testTag("open_admin_panel_card")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Outlined.AdminPanelSettings, contentDescription = null, tint = ForestGreen)
                    Column(modifier = Modifier.weight(1f)) {
                        Text("پنل مدیریت محتوا و کاربران (Admin)", style = MaterialTheme.typography.titleMedium, color = ForestGreen)
                        Text("افزودن یا ویرایش زبان، دوره، فصل، درس، تمرین، لغت و اعلان‌ها بدون تغییر کد", style = MaterialTheme.typography.bodySmall, color = ForestGreenDark)
                    }
                }
            }
        }

        // Learning Stats Summary
        item {
            JoghdElevatedCard {
                Text("آمار یادگیری", style = MaterialTheme.typography.titleMedium, color = ForestGreen)
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    ProfileStatBox("کل XP", "${user.xp} ⚡", Modifier.weight(1f))
                    Spacer(Modifier.width(8.dp))
                    ProfileStatBox("درس کامل", "$completedLessonsCount 📘", Modifier.weight(1f))
                    Spacer(Modifier.width(8.dp))
                    ProfileStatBox("رکورد زنجیره", "${user.longestStreak} 🔥", Modifier.weight(1f))
                }
            }
        }

        // Badges
        item {
            Text("مدال‌ها و افتخارات", style = MaterialTheme.typography.titleLarge, color = ForestGreen)
        }
        items(achievements, key = { it.id }) { ach ->
            val unlocked = ach.id in unlockedIds
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (unlocked) MintSoft else CreamWarm,
                border = BorderStroke(1.dp, if (unlocked) PrimaryGreen else BorderSoft),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(if (unlocked) ach.iconEmoji else "🔒", fontSize = 28.sp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(ach.titleFa, style = MaterialTheme.typography.titleMedium, color = if (unlocked) ForestGreen else TextMuted)
                        Text(ach.descriptionFa, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                    Text("+${ach.xpBonus} XP", style = MaterialTheme.typography.labelMedium, color = GoldDark)
                }
            }
        }

        // Activity History
        item {
            Text("تاریخچه فعالیت اخیر", style = MaterialTheme.typography.titleLarge, color = ForestGreen)
        }
        if (dailyActivities.isEmpty()) {
            item {
                JoghdElevatedCard {
                    Text("هنوز فعالیت روزانه‌ای ثبت نشده است. با تکمیل اولین درس، تاریخچه‌ات ساخته می‌شود.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
            }
        } else {
            items(dailyActivities.take(7), key = { it.id }) { act ->
                JoghdElevatedCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("روز #${act.dateEpochDay % 1000}", style = MaterialTheme.typography.titleSmall, color = ForestGreen)
                        Text("${act.lessonsCompleted} درس • ${act.xpEarned} XP • ${act.minutesPracticed} دقیقه", style = MaterialTheme.typography.bodySmall, color = PrimaryGreenPressed)
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileStatBox(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MintSoft
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.titleMedium, color = ForestGreen)
            Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        }
    }
}
