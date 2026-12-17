package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.components.JoghdElevatedCard
import com.example.ui.components.JoghdPrimaryButton
import com.example.ui.components.JojoMascotBadge
import com.example.ui.theme.*

private enum class AuthTab { LOGIN, REGISTER, FORGOT }

@Composable
fun AuthScreen(
    isBusy: Boolean,
    errorMessage: String?,
    onClearError: () -> Unit,
    onLogin: (email: String, password: String) -> Unit,
    onRegister: (fullName: String, email: String, password: String, role: String) -> Unit,
    onResetPassword: (email: String, newPassword: String) -> Unit
) {
    var activeTab by remember { mutableStateOf(AuthTab.REGISTER) }
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var selectedRole by remember { mutableStateOf("USER") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(MintSoft, Cream, Cream)
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 540.dp)
                .align(Alignment.Center)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            JojoMascotBadge(equippedSkinId = "skin_classic", size = 96.dp)
            Spacer(Modifier.height(12.dp))
            Text(
                text = "به جغد خوش آمدید!",
                style = MaterialTheme.typography.headlineLarge,
                color = ForestGreen
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "با جوجو هر روز یک قدم جلوتر در یادگیری زبان",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(20.dp))

            // Mode Tabs
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, BorderSoft)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp)
                ) {
                    AuthTabPill(
                        label = "ثبت‌نام",
                        selected = activeTab == AuthTab.REGISTER,
                        onClick = { activeTab = AuthTab.REGISTER; onClearError() },
                        modifier = Modifier.weight(1f).testTag("tab_register")
                    )
                    AuthTabPill(
                        label = "ورود",
                        selected = activeTab == AuthTab.LOGIN,
                        onClick = { activeTab = AuthTab.LOGIN; onClearError() },
                        modifier = Modifier.weight(1f).testTag("tab_login")
                    )
                    AuthTabPill(
                        label = "بازیابی رمز",
                        selected = activeTab == AuthTab.FORGOT,
                        onClick = { activeTab = AuthTab.FORGOT; onClearError() },
                        modifier = Modifier.weight(1f).testTag("tab_forgot")
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            JoghdElevatedCard {
                if (activeTab == AuthTab.REGISTER) {
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it },
                        label = { Text("نام و نام خانوادگی") },
                        leadingIcon = { Icon(Icons.Outlined.Person, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_fullname_input"),
                        shape = RoundedCornerShape(14.dp)
                    )
                    Spacer(Modifier.height(12.dp))
                }

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("ایمیل") },
                    leadingIcon = { Icon(Icons.Outlined.Email, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("auth_email_input"),
                    shape = RoundedCornerShape(14.dp)
                )
                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = {
                        Text(if (activeTab == AuthTab.FORGOT) "رمز عبور جدید (حداقل ۶ کاراکتر)" else "رمز عبور")
                    },
                    leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null) },
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                contentDescription = "نمایش رمز عبور"
                            )
                        }
                    },
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("auth_password_input"),
                    shape = RoundedCornerShape(14.dp)
                )

                if (activeTab == AuthTab.REGISTER) {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "نوع حساب کاربری:",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = selectedRole == "USER",
                            onClick = { selectedRole = "USER" },
                            label = { Text("زبان‌آموز") },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        )
                        FilterChip(
                            selected = selectedRole == "ADMIN",
                            onClick = { selectedRole = "ADMIN" },
                            label = { Text("مدیر محتوا") },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        )
                    }
                }

                if (!errorMessage.isNullOrBlank()) {
                    Spacer(Modifier.height(12.dp))
                    Surface(
                        color = HeartCoralSoft,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, HeartCoral.copy(alpha = 0.4f))
                    ) {
                        Text(
                            text = errorMessage,
                            color = HeartCoral,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp)
                        )
                    }
                }

                Spacer(Modifier.height(18.dp))

                JoghdPrimaryButton(
                    text = when {
                        isBusy -> "در حال پردازش..."
                        activeTab == AuthTab.REGISTER -> "ساخت حساب و شروع"
                        activeTab == AuthTab.LOGIN -> "ورود به حساب"
                        else -> "ثبت رمز عبور جدید"
                    },
                    enabled = !isBusy,
                    onClick = {
                        when (activeTab) {
                            AuthTab.REGISTER -> onRegister(fullName, email, password, selectedRole)
                            AuthTab.LOGIN -> onLogin(email, password)
                            AuthTab.FORGOT -> onResetPassword(email, password)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "auth_submit_button"
                )
            }

            Spacer(Modifier.height(14.dp))
            Surface(
                color = GoldSoft.copy(alpha = 0.7f),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    text = "اطلاعات حساب شما با رمزنگاری امن روی دستگاه ذخیره می‌شود.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ForestGreenDark,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                )
            }
        }
    }
}

@Composable
private fun AuthTabPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.heightIn(min = 48.dp),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) ForestGreen else MaterialTheme.colorScheme.surface
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) Cream else TextSecondary,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            )
        }
    }
}
