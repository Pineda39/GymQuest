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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.HeroProfile
import com.example.game.AttributeType
import com.example.game.CombatEngine
import com.example.game.EquipmentItem
import com.example.game.EquipmentSlot
import com.example.game.GameData
import com.example.game.HeroCombatStats
import com.example.ui.theme.SolariaAsh
import com.example.ui.theme.SolariaBasalt
import com.example.ui.theme.SolariaBorder
import com.example.ui.theme.SolariaCobalt
import com.example.ui.theme.SolariaCrimson
import com.example.ui.theme.SolariaEmerald
import com.example.ui.theme.SolariaGold
import com.example.ui.theme.SolariaGoldLight
import com.example.ui.theme.SolariaObsidian
import com.example.ui.theme.SolariaOnGold
import com.example.ui.theme.SolariaParchment
import com.example.ui.theme.SolariaSlate
import com.example.ui.theme.SolariaTerracotta

@Composable
fun HeroScreen(
    profile: HeroProfile,
    stats: HeroCombatStats,
    onAllocateAttribute: (AttributeType) -> Unit,
    onEquipItem: (EquipmentItem) -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val level = profile.level.toInt()
    val xpNeeded = GameData.xpToNextLevel(level)
    val xpProgress = if (level >= GameData.MAX_LEVEL) 1f else {
        (profile.xp.toFloat() / xpNeeded.toFloat().coerceAtLeast(1f)).coerceIn(0f, 1f)
    }

    val equippedWeapon = GameData.findEquipment(profile.equippedWeaponId)
    val equippedArmor = GameData.findEquipment(profile.equippedArmorId)
    val ownedEquipment = profile.ownedItemIds.mapNotNull { GameData.findEquipment(it) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(SolariaObsidian),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Hero Identity & XP Card
        item {
            Surface(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = SolariaBasalt,
                border = BorderStroke(1.dp, SolariaGold.copy(alpha = 0.45f)),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_hero_adventurer),
                            contentDescription = "Retrato del héroe",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(76.dp)
                                .clip(CircleShape),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "CAMPEÓN DE SOLARIA",
                                style = MaterialTheme.typography.labelSmall,
                                color = SolariaGoldLight,
                            )
                            Text(
                                text = profile.displayName,
                                style = MaterialTheme.typography.headlineMedium,
                                color = SolariaParchment,
                            )
                            Text(
                                text = "Nivel $level / ${GameData.MAX_LEVEL} · ${profile.defeatedEnemyIds.size}/5 guardianes vencidos",
                                style = MaterialTheme.typography.bodySmall,
                                color = SolariaAsh,
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text("Experiencia", style = MaterialTheme.typography.labelSmall, color = SolariaAsh)
                            Text(
                                text = if (level >= GameData.MAX_LEVEL) "NIVEL MÁXIMO" else "${profile.xp} / $xpNeeded XP",
                                style = MaterialTheme.typography.labelSmall,
                                color = SolariaGoldLight,
                            )
                        }
                        LinearProgressIndicator(
                            progress = { xpProgress },
                            color = SolariaGold,
                            trackColor = SolariaSlate,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(99.dp)),
                        )
                    }
                }
            }
        }

        // Combat Stats Summary
        item {
            Surface(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = SolariaBasalt,
                border = BorderStroke(1.dp, SolariaBorder),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Estadísticas de Combate",
                        style = MaterialTheme.typography.titleMedium,
                        color = SolariaParchment,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        HeroStatBox("HP Máx", "${stats.maxHp}", SolariaEmerald, Modifier.weight(1f))
                        HeroStatBox("ATK", "${CombatEngine.rhu(stats.attack)}", SolariaTerracotta, Modifier.weight(1f))
                        HeroStatBox("DEF", "${stats.defense}", SolariaCobalt, Modifier.weight(1f))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        HeroStatBox("Bloqueo/uso", "+${stats.blockPower}", SolariaCobalt, Modifier.weight(1f))
                        HeroStatBox("Acciones/Turno", "${stats.actionsPerTurn}", SolariaGold, Modifier.weight(1f))
                        HeroStatBox("Oro", "${profile.gold}", SolariaGoldLight, Modifier.weight(1f))
                    }
                }
            }
        }

        // Attribute Points Allocation
        item {
            Surface(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = SolariaBasalt,
                border = BorderStroke(
                    width = 1.dp,
                    color = if (profile.unspentPoints > 0L) SolariaGold else SolariaBorder,
                ),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Atributos",
                            style = MaterialTheme.typography.titleMedium,
                            color = SolariaParchment,
                        )
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = if (profile.unspentPoints > 0L) SolariaGold.copy(alpha = 0.2f) else SolariaSlate,
                            border = BorderStroke(
                                1.dp,
                                if (profile.unspentPoints > 0L) SolariaGold else SolariaBorder,
                            ),
                        ) {
                            Text(
                                text = "${profile.unspentPoints} pts sin gastar",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (profile.unspentPoints > 0L) SolariaGoldLight else SolariaAsh,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }

                    AttributeRow(
                        title = AttributeType.VIT.label,
                        subtitle = AttributeType.VIT.effectSummary,
                        value = profile.vit.toInt(),
                        canAllocate = profile.unspentPoints > 0L,
                        onAllocate = { onAllocateAttribute(AttributeType.VIT) },
                        tag = "alloc_vit",
                    )
                    AttributeRow(
                        title = AttributeType.STR.label,
                        subtitle = AttributeType.STR.effectSummary,
                        value = profile.str.toInt(),
                        canAllocate = profile.unspentPoints > 0L,
                        onAllocate = { onAllocateAttribute(AttributeType.STR) },
                        tag = "alloc_str",
                    )
                    AttributeRow(
                        title = AttributeType.DEF.label,
                        subtitle = AttributeType.DEF.effectSummary,
                        value = profile.defAttr.toInt(),
                        canAllocate = profile.unspentPoints > 0L,
                        onAllocate = { onAllocateAttribute(AttributeType.DEF) },
                        tag = "alloc_def",
                    )
                }
            }
        }

        // Equipped Loadout
        item {
            Surface(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = SolariaBasalt,
                border = BorderStroke(1.dp, SolariaBorder),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Equipo Activo",
                        style = MaterialTheme.typography.titleMedium,
                        color = SolariaParchment,
                    )
                    EquippedSlotCard("Arma", equippedWeapon)
                    EquippedSlotCard("Armadura", equippedArmor)
                }
            }
        }

        if (ownedEquipment.isNotEmpty()) {
            item {
                Text(
                    text = "Armería Propia (${ownedEquipment.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = SolariaParchment,
                    modifier = Modifier
                        .widthIn(max = 640.dp)
                        .fillMaxWidth(),
                )
            }
            items(ownedEquipment, key = { it.id }) { item ->
                val isEquipped = item.id == profile.equippedWeaponId || item.id == profile.equippedArmorId
                Surface(
                    modifier = Modifier
                        .widthIn(max = 640.dp)
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = SolariaBasalt,
                    border = BorderStroke(1.dp, if (isEquipped) item.rarity.color else SolariaBorder),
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
                        if (isEquipped) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = "Equipado", tint = SolariaEmerald)
                        } else {
                            OutlinedButton(
                                onClick = { onEquipItem(item) },
                                border = BorderStroke(1.dp, SolariaGold),
                                modifier = Modifier.height(48.dp),
                            ) {
                                Text("Equipar", color = SolariaGold)
                            }
                        }
                    }
                }
            }
        }

        // Account Sign Out
        item {
            OutlinedButton(
                onClick = onSignOut,
                border = BorderStroke(1.dp, SolariaCrimson.copy(alpha = 0.6f)),
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("sign_out_button"),
            ) {
                Icon(Icons.AutoMirrored.Filled.ExitToApp, null, tint = SolariaCrimson, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Cerrar sesión de Google", color = SolariaCrimson)
            }
        }
    }
}

@Composable
private fun HeroStatBox(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = SolariaSlate,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.25f)),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(text = value, style = MaterialTheme.typography.titleMedium, color = accent, fontWeight = FontWeight.Bold)
            Text(text = label, style = MaterialTheme.typography.bodySmall, color = SolariaAsh)
        }
    }
}

@Composable
private fun AttributeRow(
    title: String,
    subtitle: String,
    value: Int,
    canAllocate: Boolean,
    onAllocate: () -> Unit,
    tag: String,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = SolariaSlate,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = "$title: $value", style = MaterialTheme.typography.titleSmall, color = SolariaParchment)
                Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = SolariaAsh)
            }
            Button(
                onClick = onAllocate,
                enabled = canAllocate,
                colors = ButtonDefaults.buttonColors(containerColor = SolariaGold, contentColor = SolariaOnGold),
                contentPadding = PaddingValues(horizontal = 14.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag(tag),
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Subir $title", modifier = Modifier.size(18.dp))
                Text("1", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun EquippedSlotCard(
    slotName: String,
    item: EquipmentItem?,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = SolariaSlate,
        border = BorderStroke(1.dp, item?.rarity?.color?.copy(alpha = 0.5f) ?: SolariaBorder),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = if (item?.slot == EquipmentSlot.WEAPON) Icons.Filled.AutoAwesome else Icons.Filled.Shield,
                contentDescription = null,
                tint = item?.rarity?.color ?: SolariaAsh,
            )
            Column {
                Text(
                    text = "$slotName: ${item?.name ?: "Ninguna equipada"}",
                    style = MaterialTheme.typography.titleSmall,
                    color = item?.rarity?.color ?: SolariaParchment,
                )
                Text(
                    text = item?.description ?: "Visita la Forja para equipar objetos.",
                    style = MaterialTheme.typography.bodySmall,
                    color = SolariaAsh,
                )
            }
        }
    }
}
