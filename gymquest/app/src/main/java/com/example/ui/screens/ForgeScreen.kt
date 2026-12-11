package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.SportsKabaddi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.HeroProfile
import com.example.data.UpgradeType
import com.example.game.EquipmentItem
import com.example.game.GameData
import com.example.ui.LootChestReveal
import com.example.ui.theme.SolariaAsh
import com.example.ui.theme.SolariaBasalt
import com.example.ui.theme.SolariaBorder
import com.example.ui.theme.SolariaEmerald
import com.example.ui.theme.SolariaGold
import com.example.ui.theme.SolariaGoldLight
import com.example.ui.theme.SolariaObsidian
import com.example.ui.theme.SolariaOnGold
import com.example.ui.theme.SolariaParchment
import com.example.ui.theme.SolariaSlate

@Composable
fun ForgeScreen(
    profile: HeroProfile,
    lootReveal: LootChestReveal?,
    onBuyUpgrade: (UpgradeType) -> Unit,
    onBuyPotion: (Boolean) -> Unit,
    onBuyOrEquipItem: (EquipmentItem) -> Unit,
    onOpenMysteryChest: () -> Unit,
    onDismissLootReveal: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (lootReveal != null) {
        AlertDialog(
            onDismissRequest = onDismissLootReveal,
            containerColor = SolariaBasalt,
            title = {
                Text(
                    text = "¡Cofre de Solaria Abierto!",
                    color = lootReveal.item.rarity.color,
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "${lootReveal.item.name} (${lootReveal.item.rarity.label})",
                        style = MaterialTheme.typography.titleMedium,
                        color = lootReveal.item.rarity.color,
                    )
                    Text(
                        text = lootReveal.item.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = SolariaParchment,
                    )
                    if (lootReveal.isDuplicate) {
                        Text(
                            text = "Ya poseías este objeto: fundido por +25 oro.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SolariaGoldLight,
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = onDismissLootReveal,
                    colors = ButtonDefaults.buttonColors(containerColor = SolariaGold, contentColor = SolariaOnGold),
                ) {
                    Text("Recoger", fontWeight = FontWeight.Bold)
                }
            },
        )
    }

    val chargeUpgradeCost = when (profile.maxCharges.toInt()) {
        1 -> GameData.CHARGE_CAP_1_TO_2_COST
        2 -> GameData.CHARGE_CAP_2_TO_3_COST
        else -> null
    }
    val aptUpgradeCost = when (profile.actionsPerTurn.toInt()) {
        1 -> GameData.APT_1_TO_2_COST
        2 -> GameData.APT_2_TO_3_COST
        else -> null
    }
    val shopEquipment = GameData.equipmentCatalog.filter { it.shopAvailable }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(SolariaObsidian),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item {
            Box(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxWidth()
                    .height(160.dp)
                    .clip(RoundedCornerShape(18.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_solaria_forge),
                    contentDescription = "Forja y Boticario de Solaria",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Black.copy(alpha = 0.1f), SolariaObsidian.copy(alpha = 0.88f))
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom,
                ) {
                    Column {
                        Text("FORJA Y BOTICARIO", style = MaterialTheme.typography.labelSmall, color = SolariaGoldLight)
                        Text("Mercado de Solaria", style = MaterialTheme.typography.headlineLarge, color = SolariaParchment)
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SolariaBasalt.copy(alpha = 0.9f),
                        border = BorderStroke(1.dp, SolariaGold),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(Icons.Filled.MonetizationOn, null, tint = SolariaGold, modifier = Modifier.size(18.dp))
                            Text("${profile.gold}", style = MaterialTheme.typography.titleMedium, color = SolariaGoldLight)
                        }
                    }
                }
            }
        }

        // Upgrades (§9)
        item {
            SectionTitle("Mejoras de Combate y Cargas")
        }

        item {
            ShopActionCard(
                icon = Icons.Filled.Bolt,
                title = "Capacidad de Cargas (${profile.maxCharges}/3)",
                subtitle = if (chargeUpgradeCost != null) {
                    "Sube tu reserva máxima a ${profile.maxCharges + 1} cargas."
                } else {
                    "Capacidad máxima alcanzada."
                },
                buttonLabel = if (chargeUpgradeCost != null) "$chargeUpgradeCost oro" else "Máximo",
                enabled = chargeUpgradeCost != null && profile.gold >= chargeUpgradeCost,
                onClick = { onBuyUpgrade(UpgradeType.CHARGE_CAPACITY) },
                testTag = "upgrade_charge_capacity",
            )
        }

        item {
            ShopActionCard(
                icon = Icons.Filled.SportsKabaddi,
                title = "Acciones por Turno (${profile.actionsPerTurn}/3)",
                subtitle = if (aptUpgradeCost != null) {
                    "Realiza ${profile.actionsPerTurn + 1} acciones tácticas por turno."
                } else {
                    "Acciones por turno al máximo."
                },
                buttonLabel = if (aptUpgradeCost != null) "$aptUpgradeCost oro" else "Máximo",
                enabled = aptUpgradeCost != null && profile.gold >= aptUpgradeCost,
                onClick = { onBuyUpgrade(UpgradeType.ACTIONS_PER_TURN) },
                testTag = "upgrade_apt",
            )
        }

        // Potions (§10)
        item {
            SectionTitle("Boticario (Pociones de Combate)")
        }

        item {
            ShopActionCard(
                icon = Icons.Filled.LocalDrink,
                title = "Poción Básica (Tienes: ${profile.basicPotions})",
                subtitle = "Restaura +${GameData.BASIC_POTION_HEAL} HP durante el combate.",
                buttonLabel = "${GameData.BASIC_POTION_PRICE} oro",
                enabled = profile.gold >= GameData.BASIC_POTION_PRICE,
                onClick = { onBuyPotion(false) },
                testTag = "buy_basic_potion",
            )
        }

        item {
            ShopActionCard(
                icon = Icons.Filled.LocalDrink,
                title = "Poción Avanzada (Tienes: ${profile.advancedPotions})",
                subtitle = "Restaura +${GameData.ADVANCED_POTION_HEAL} HP durante el combate.",
                buttonLabel = "${GameData.ADVANCED_POTION_PRICE} oro",
                enabled = profile.gold >= GameData.ADVANCED_POTION_PRICE,
                onClick = { onBuyPotion(true) },
                testTag = "buy_advanced_potion",
            )
        }

        // Mystery Loot Chest (§11)
        item {
            SectionTitle("Botín Aleatorio")
        }

        item {
            ShopActionCard(
                icon = Icons.Filled.CardGiftcard,
                title = "Cofre de Solaria",
                subtitle = "50% Común · 25% Poco común · 15% Raro · 8% Épico · 2% Legendario",
                buttonLabel = "${GameData.MYSTERY_CHEST_COST} oro",
                enabled = profile.gold >= GameData.MYSTERY_CHEST_COST,
                onClick = onOpenMysteryChest,
                testTag = "open_mystery_chest",
            )
        }

        // Equipment (§10)
        item {
            SectionTitle("Armería de Solaria")
        }

        items(shopEquipment, key = { it.id }) { item ->
            val owned = profile.ownedItemIds.contains(item.id)
            val equipped = profile.equippedWeaponId == item.id || profile.equippedArmorId == item.id

            Surface(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = SolariaBasalt,
                border = BorderStroke(1.dp, if (equipped) item.rarity.color else SolariaBorder),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${item.name} · ${item.rarity.label}",
                            style = MaterialTheme.typography.titleSmall,
                            color = item.rarity.color,
                        )
                        Text(
                            text = item.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = SolariaAsh,
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    if (equipped) {
                        OutlinedButton(
                            onClick = {},
                            enabled = false,
                            border = BorderStroke(1.dp, SolariaEmerald),
                            modifier = Modifier.height(48.dp),
                        ) {
                            Text("Equipado", color = SolariaEmerald)
                        }
                    } else {
                        Button(
                            onClick = { onBuyOrEquipItem(item) },
                            enabled = owned || profile.gold >= item.priceGold,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (owned) SolariaSlate else SolariaGold,
                                contentColor = if (owned) SolariaParchment else SolariaOnGold,
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("shop_${item.id}"),
                        ) {
                            Text(
                                text = if (owned) "Equipar" else "${item.priceGold} oro",
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = SolariaGoldLight,
        modifier = Modifier
            .widthIn(max = 640.dp)
            .fillMaxWidth()
            .padding(top = 4.dp),
    )
}

@Composable
private fun ShopActionCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    buttonLabel: String,
    enabled: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    Surface(
        modifier = Modifier
            .widthIn(max = 640.dp)
            .fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = SolariaBasalt,
        border = BorderStroke(1.dp, SolariaBorder),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(SolariaSlate),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, null, tint = SolariaGold)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleSmall, color = SolariaParchment)
                Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = SolariaAsh)
            }
            Button(
                onClick = onClick,
                enabled = enabled,
                colors = ButtonDefaults.buttonColors(
                    containerColor = SolariaGold,
                    contentColor = SolariaOnGold,
                ),
                modifier = Modifier
                    .height(48.dp)
                    .testTag(testTag),
            ) {
                Text(text = buttonLabel, fontWeight = FontWeight.Bold)
            }
        }
    }
}
