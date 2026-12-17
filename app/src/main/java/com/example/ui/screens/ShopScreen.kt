package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.ShopItemEntity
import com.example.data.local.entity.UserInventoryEntity
import com.example.data.local.entity.UserProfileEntity
import com.example.ui.components.JoghdElevatedCard
import com.example.ui.components.JojoMascotBadge
import com.example.ui.theme.*

@Composable
fun ShopScreen(
    user: UserProfileEntity,
    items: List<ShopItemEntity>,
    inventory: List<UserInventoryEntity>,
    onBuyOrEquip: (ShopItemEntity) -> Unit
) {
    val ownedCodes = inventory.map { it.shopItemCode }.toSet()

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
                    JojoMascotBadge(equippedSkinId = user.equippedSkinId, size = 76.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text("فروشگاه و شخصی‌سازی جوجو", style = MaterialTheme.typography.titleLarge, color = Cream)
                        Spacer(Modifier.height(4.dp))
                        Text("موجودی سکه: ${user.coins} 🪙", style = MaterialTheme.typography.titleMedium, color = Gold)
                        Text("با سکه‌هایت برای جوجو استایل جدید بخر!", style = MaterialTheme.typography.bodySmall, color = Mint)
                    }
                }
            }
        }

        items(items, key = { it.id }) { item ->
            val isOwned = item.code in ownedCodes || item.priceCoins == 0
            val isEquipped = user.equippedSkinId == item.code
            val isSkin = item.category == "SKIN"

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = if (isEquipped) MintSoft else CardWhite,
                border = BorderStroke(if (isEquipped) 2.dp else 1.dp, if (isEquipped) PrimaryGreen else BorderSoft),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = GoldSoft,
                        modifier = Modifier.size(54.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(item.iconEmoji, fontSize = 28.sp)
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(item.titleFa, style = MaterialTheme.typography.titleMedium, color = ForestGreen)
                        Text(item.descriptionFa, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }

                    Button(
                        onClick = { onBuyOrEquip(item) },
                        enabled = !(isSkin && isEquipped),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = when {
                                isEquipped -> ForestGreen
                                isOwned && isSkin -> PrimaryGreen
                                else -> Gold
                            },
                            contentColor = if (isOwned && isSkin || isEquipped) Color.White else ForestGreenDark
                        ),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text(
                            text = when {
                                isSkin && isEquipped -> "فعال ✓"
                                isSkin && isOwned -> "انتخاب"
                                else -> "${item.priceCoins} 🪙"
                            },
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }
        }
    }
}
