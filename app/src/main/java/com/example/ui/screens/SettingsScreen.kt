package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.UserProfileEntity
import com.example.ui.components.JoghdElevatedCard
import com.example.ui.components.JoghdPrimaryButton
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    user: UserProfileEntity,
    darkModeEnabled: Boolean,
    onToggleDarkMode: (Boolean) -> Unit,
    onSaveSettings: (
        fullName: String?,
        dailyGoalMinutes: Int?,
        notificationsEnabled: Boolean?,
        soundEnabled: Boolean?,
        uiLanguage: String?,
        isPrivateProfile: Boolean?,
        avatarEmoji: String?
    ) -> Unit,
    onLogout: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    var fullName by remember(user.id) { mutableStateOf(user.fullName) }
    var dailyGoal by remember(user.id) { mutableIntStateOf(user.dailyGoalMinutes) }
    var notifications by remember(user.id) { mutableStateOf(user.notificationsEnabled) }
    var sound by remember(user.id) { mutableStateOf(user.soundEnabled) }
    var isPrivate by remember(user.id) { mutableStateOf(user.isPrivateProfile) }
    var avatar by remember(user.id) { mutableStateOf(user.avatarEmoji) }
    val avatars = listOf("🦉", "🦊", "🦁", "🐼", "🦅", "🦋")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("تنظیمات جغد") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "بازگشت")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            JoghdElevatedCard {
                Text("حساب کاربری و آواتار", style = MaterialTheme.typography.titleMedium, color = ForestGreen)
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text("نام نمایشی") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                Text("آواتار انتخابی:", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    avatars.forEach { emoji ->
                        Surface(
                            onClick = { avatar = emoji },
                            shape = RoundedCornerShape(12.dp),
                            color = if (avatar == emoji) MintSoft else CreamWarm,
                            border = BorderStroke(1.5.dp, if (avatar == emoji) PrimaryGreen else BorderSoft),
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(emoji, fontSize = 22.sp)
                            }
                        }
                    }
                }
            }

            JoghdElevatedCard {
                Text("تنظیمات یادگیری و صدا", style = MaterialTheme.typography.titleMedium, color = ForestGreen)
                Spacer(Modifier.height(8.dp))
                Text("هدف روزانه: $dailyGoal دقیقه", style = MaterialTheme.typography.bodyMedium)
                Slider(
                    value = dailyGoal.toFloat(),
                    onValueChange = { dailyGoal = it.toInt() },
                    valueRange = 5f..60f,
                    steps = 10
                )
                SettingsToggleRow("تلفظ صوتی و صداها", sound) { sound = it }
                SettingsToggleRow("اعلان‌های یادآوری روزانه", notifications) { notifications = it }
                SettingsToggleRow("حالت شب (Dark Mode)", darkModeEnabled) { onToggleDarkMode(it) }
                SettingsToggleRow("پروفایل خصوصی در لیگ", isPrivate) { isPrivate = it }
            }

            JoghdElevatedCard {
                Text("زبان رابط کاربری", style = MaterialTheme.typography.titleMedium, color = ForestGreen)
                Spacer(Modifier.height(6.dp))
                Text("زبان فعال فعلی: فارسی (RTL)", style = MaterialTheme.typography.bodySmall, color = PrimaryGreenPressed)
            }

            JoghdPrimaryButton(
                text = "ذخیره تغییرات",
                onClick = {
                    onSaveSettings(fullName, dailyGoal, notifications, sound, "fa", isPrivate, avatar)
                },
                modifier = Modifier.fillMaxWidth(),
                testTag = "save_settings_button"
            )

            OutlinedButton(
                onClick = onLogout,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = HeartCoral),
                border = BorderStroke(1.dp, HeartCoral),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp)
                    .testTag("logout_button")
            ) {
                Text("خروج از حساب کاربری")
            }
        }
    }
}

@Composable
private fun SettingsToggleRow(title: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = MaterialTheme.typography.bodyMedium)
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
