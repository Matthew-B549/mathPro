package com.mathpro.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.mathpro.app.model.AvatarCatalog
import com.mathpro.app.model.AvatarProfile
import com.mathpro.app.ui.theme.MathProColors

@Composable
fun AvatarBadge(
    avatar: AvatarProfile,
    size: Dp = 48.dp,
    showCarPill: Boolean = false,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val bgColor = Color(AvatarCatalog.colorLongFor(avatar.colorId))
    val clickMod = if (onClick != null) Modifier.clickable { onClick() } else Modifier

    Box(
        modifier = modifier
            .size(size)
            .then(clickMod),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(bgColor)
                .border(2.5.dp, Color.White, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = avatar.characterEmoji,
                fontSize = (size.value * 0.52f).sp
            )
        }

        if (avatar.accessoryId != "none" && avatar.accessoryEmoji.isNotBlank()) {
            Text(
                text = avatar.accessoryEmoji,
                fontSize = (size.value * 0.34f).sp,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 2.dp, y = (-4).dp)
            )
        }

        if (showCarPill) {
            Surface(
                shape = CircleShape,
                color = Color.White,
                border = BorderStroke(1.5.dp, bgColor),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = 4.dp, y = 4.dp)
            ) {
                Text(
                    text = avatar.carEmoji,
                    fontSize = (size.value * 0.28f).sp,
                    modifier = Modifier.padding(3.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AvatarEditorDialog(
    current: AvatarProfile,
    onSave: (AvatarProfile) -> Unit,
    onDismiss: () -> Unit
) {
    var draft by remember(current) { mutableStateOf(current) }
    val accent = Color(AvatarCatalog.colorLongFor(draft.colorId))
    val funNames = remember {
        listOf("Turbo Ace", "Star Blazer", "Super Fox", "Cosmic Kid", "Math Ninja", "Speedy Dino", "Rocket Pro")
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp),
            shape = RoundedCornerShape(28.dp),
            color = Color.White,
            border = BorderStroke(3.dp, accent),
            shadowElevation = 10.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "🎨 Racer & Avatar Studio",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MathProColors.TextPrimary
                )

                // Live Preview Stage
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = accent.copy(alpha = 0.12f),
                    border = BorderStroke(2.dp, accent.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        AvatarBadge(
                            avatar = draft,
                            size = 76.dp,
                            showCarPill = true
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = draft.name.ifBlank { "Math Racer" },
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MathProColors.TextPrimary
                            )
                            Text(
                                text = "Ride: ${draft.carEmoji} ${draft.carName}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = accent
                            )
                            Text(
                                text = "Drives in Turbo Race & Tic-Tac-Toe!",
                                fontSize = 12.sp,
                                color = MathProColors.TextSecondary
                            )
                        }
                    }
                }

                // Player Name Input + Randomizer
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = draft.name,
                        onValueChange = { if (it.length <= 16) draft = draft.copy(name = it) },
                        label = { Text("Racer Name") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                val next = funNames.filter { it != draft.name }.random()
                                draft = draft.copy(name = next)
                            },
                        shape = RoundedCornerShape(14.dp),
                        color = MathProColors.SecondaryLight,
                        border = BorderStroke(1.5.dp, MathProColors.Secondary)
                    ) {
                        Text(
                            text = "🎲",
                            fontSize = 24.sp,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                        )
                    }
                }

                // 1. Character Picker
                SectionLabel("1. Pick Your Character")
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AvatarCatalog.characters.forEach { opt ->
                        val selected = draft.characterId == opt.id
                        OptionChip(
                            emoji = opt.emoji,
                            label = opt.label,
                            selected = selected,
                            accent = accent,
                            onClick = { draft = draft.copy(characterId = opt.id) }
                        )
                    }
                }

                // 2. Hat / Accessory Picker
                SectionLabel("2. Add Flair / Hat")
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AvatarCatalog.accessories.forEach { opt ->
                        val selected = draft.accessoryId == opt.id
                        OptionChip(
                            emoji = opt.emoji,
                            label = opt.label,
                            selected = selected,
                            accent = accent,
                            onClick = { draft = draft.copy(accessoryId = opt.id) }
                        )
                    }
                }

                // 3. Suit Color Picker
                SectionLabel("3. Pick Your Team Color")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    AvatarCatalog.colorIds.forEach { (id, hex) ->
                        val c = Color(hex)
                        val selected = draft.colorId == id
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(c)
                                .border(
                                    width = if (selected) 4.dp else 2.dp,
                                    color = if (selected) MathProColors.TextPrimary else Color.White,
                                    shape = CircleShape
                                )
                                .clickable { draft = draft.copy(colorId = id) },
                            contentAlignment = Alignment.Center
                        ) {
                            if (selected) {
                                Text("✓", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                            }
                        }
                    }
                }

                // 4. Race Car Picker
                SectionLabel("4. Choose Your Race Car")
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AvatarCatalog.cars.forEach { opt ->
                        val selected = draft.carId == opt.id
                        OptionChip(
                            emoji = opt.emoji,
                            label = opt.label,
                            selected = selected,
                            accent = accent,
                            onClick = { draft = draft.copy(carId = opt.id) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("Cancel", fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = {
                            onSave(draft.copy(name = draft.name.trim().ifBlank { "Math Racer" }))
                            onDismiss()
                        },
                        modifier = Modifier
                            .weight(1.4f)
                            .height(52.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = accent)
                    ) {
                        Text("Save Racer! 🏁", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        fontSize = 14.sp,
        fontWeight = FontWeight.ExtraBold,
        color = MathProColors.TextPrimary,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun OptionChip(
    emoji: String,
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        color = if (selected) accent.copy(alpha = 0.16f) else MathProColors.SurfaceMuted,
        border = BorderStroke(
            width = if (selected) 2.5.dp else 1.dp,
            color = if (selected) accent else MathProColors.Border
        )
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = emoji, fontSize = 22.sp)
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                color = if (selected) accent else MathProColors.TextPrimary
            )
        }
    }
}
