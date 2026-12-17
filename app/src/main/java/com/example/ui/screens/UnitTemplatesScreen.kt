package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.UnitTemplate
import com.example.ui.components.CredBracketCard
import com.example.ui.components.CredCircleBadge
import com.example.ui.components.CredConfirmDialog
import com.example.ui.components.CredObsidianCard
import com.example.ui.components.ListSkeletonView
import com.example.ui.components.SubScreenScaffold
import com.example.ui.components.TrainingTipBanner
import com.example.ui.localization.Strings
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CobaltContainer
import com.example.ui.theme.CobaltOnContainer
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CredMonoMediumStyle
import com.example.ui.theme.CredOverlineStyle
import com.example.ui.theme.FintechEmerald
import com.example.ui.theme.FintechEmeraldInk
import com.example.ui.theme.FintechEmeraldTint
import com.example.ui.theme.FintechIndigo
import com.example.ui.theme.GoldBrightOnDark
import com.example.ui.theme.InkMutedOnDark
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.LossCrimson
import com.example.ui.theme.ObsidianOnPrimary
import com.example.ui.theme.ObsidianPrimary
import com.example.ui.theme.SurfaceMuted
import com.example.ui.theme.SurfacePure
import com.example.ui.viewmodel.UiState

@Composable
fun UnitTemplatesScreen(
    strings: Strings,
    templatesState: UiState<List<UnitTemplate>>,
    isBoss: Boolean,
    trainingMode: Boolean,
    onSelectTemplate: ((UnitTemplate) -> Unit)? = null,
    onSaveTemplate: (UnitTemplate) -> Unit,
    onDeleteTemplate: (String) -> Unit,
    onBack: () -> Unit
) {
    val templates = (templatesState as? UiState.Success)?.data ?: emptyList()
    var editingTemplate by remember { mutableStateOf<UnitTemplate?>(null) }
    var templateToDelete by remember { mutableStateOf<UnitTemplate?>(null) }

    editingTemplate?.let { initial ->
        UnitTemplateEditorDialog(
            initial = initial,
            onSave = { saved ->
                onSaveTemplate(saved)
                editingTemplate = null
                if (onSelectTemplate != null) {
                    onSelectTemplate(saved)
                }
            },
            onDismiss = { editingTemplate = null }
        )
    }

    templateToDelete?.let { target ->
        CredConfirmDialog(
            title = "Delete Unit Preset?",
            message = "Remove \"${target.name}\" from saved unit presets?",
            confirmLabel = strings.deleteProduct,
            dismissLabel = strings.cancel,
            confirmColor = LossCrimson,
            icon = Icons.Default.DeleteOutline,
            onConfirm = {
                onDeleteTemplate(target.id)
                templateToDelete = null
            },
            onDismiss = { templateToDelete = null }
        )
    }

    SubScreenScaffold(
        title = strings.unitManagement,
        subtitle = "1–4 LEVEL PACK PRESETS",
        onBack = onBack,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingTemplate = UnitTemplate(
                        name = "",
                        unitLevels = 3,
                        unit1Name = "Pc",
                        unit2Name = "Pkt",
                        unit3Name = "Ctn",
                        unit4Name = "Master",
                        unit1PerUnit2 = 24L,
                        unit2PerUnit3 = 12L,
                        unit3PerUnit4 = 5L,
                        defaultAlertLevel = 1
                    )
                },
                containerColor = ObsidianPrimary,
                contentColor = GoldBrightOnDark,
                modifier = Modifier.testTag("add_unit_template_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Unit Preset")
            }
        }
    ) { innerModifier ->
        LazyColumn(
            modifier = innerModifier
                .fillMaxSize()
                .testTag("unit_templates_screen"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (trainingMode) {
                item {
                    TrainingTipBanner(
                        visible = true,
                        text = "Tip: Yahan common pack combinations (jaise 1 Ctn = 12 Pkt = 288 Pc) save karein. Naya item add karte waqt 1 tap me saare levels fill ho jayenge."
                    )
                }
            }

            item {
                CredObsidianCard(elevation = 8.dp, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CredCircleBadge(
                            icon = Icons.Default.Layers,
                            tint = GoldBrightOnDark,
                            containerColor = ObsidianOnPrimary.copy(alpha = 0.08f),
                            size = 46.dp
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = "UNIT HIERARCHY ENGINE",
                                style = CredOverlineStyle,
                                color = GoldBrightOnDark
                            )
                            Text(
                                text = "${templates.size} Saved Presets",
                                style = CredMonoMediumStyle,
                                color = ObsidianOnPrimary
                            )
                            Text(
                                text = "Reuse 1-to-4 level packing ratios across multiple products instantly.",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkMutedOnDark
                            )
                        }
                    }
                }
            }

            if (onSelectTemplate != null) {
                item {
                    Surface(
                        color = FintechEmeraldTint,
                        border = BorderStroke(1.dp, FintechEmerald.copy(alpha = 0.35f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Tap any preset below (or create a new one) to apply it to your product — your typed details are safely preserved.",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = FintechEmeraldInk,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }

            if (templatesState is UiState.Loading) {
                item { ListSkeletonView(rows = 4) }
            } else if (templates.isEmpty()) {
                item {
                    CredBracketCard(bracketColor = FintechIndigo, modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("No Unit Presets Yet", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                "Tap + below to create reusable hierarchies like 1 Ctn = 12 Pkt = 288 Pc.",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary
                            )
                        }
                    }
                }
            } else {
                items(templates, key = { it.id }) { tmpl ->
                    CredBracketCard(
                        bracketColor = if (onSelectTemplate != null) FintechEmerald else FintechIndigo,
                        elevation = 5.dp,
                        onClick = {
                            if (onSelectTemplate != null) onSelectTemplate(tmpl) else editingTemplate = tmpl
                        },
                        modifier = Modifier.fillMaxWidth().testTag("unit_template_card_${tmpl.id}")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        color = CobaltContainer,
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = "${tmpl.normalizedLevels} LEVELS",
                                            style = CredOverlineStyle,
                                            color = CobaltOnContainer,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                    Text(
                                        text = "Alert @L${tmpl.defaultAlertLevel.coerceIn(1, tmpl.normalizedLevels)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = InkSecondary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                Text(
                                    text = tmpl.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = InkPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = tmpl.summaryHierarchy(),
                                    style = CredMonoMediumStyle,
                                    color = FintechIndigo,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (onSelectTemplate != null) {
                                    Surface(
                                        onClick = { onSelectTemplate(tmpl) },
                                        color = FintechEmerald,
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.padding(end = 4.dp).testTag("use_unit_template_${tmpl.id}")
                                    ) {
                                        Text(
                                            text = "USE",
                                            style = CredOverlineStyle,
                                            color = ObsidianOnPrimary,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                                IconButton(onClick = { editingTemplate = tmpl }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Edit preset", tint = InkPrimary)
                                }
                                if (isBoss) {
                                    IconButton(onClick = { templateToDelete = tmpl }) {
                                        Icon(Icons.Default.DeleteOutline, contentDescription = "Delete preset", tint = LossCrimson)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UnitTemplateEditorDialog(
    initial: UnitTemplate,
    onSave: (UnitTemplate) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember(initial) { mutableStateOf(initial.name) }
    var levels by remember(initial) { mutableIntStateOf(initial.normalizedLevels) }
    var u1 by remember(initial) { mutableStateOf(initial.unit1Name) }
    var u2 by remember(initial) { mutableStateOf(initial.unit2Name) }
    var u3 by remember(initial) { mutableStateOf(initial.unit3Name) }
    var u4 by remember(initial) { mutableStateOf(initial.unit4Name) }
    var r12 by remember(initial) { mutableStateOf(initial.unit1PerUnit2.toString()) }
    var r23 by remember(initial) { mutableStateOf(initial.unit2PerUnit3.toString()) }
    var r34 by remember(initial) { mutableStateOf(initial.unit3PerUnit4.toString()) }
    var alertLevel by remember(initial) { mutableIntStateOf(initial.defaultAlertLevel.coerceIn(1, levels)) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfacePure,
        title = {
            Text(
                text = if (initial.id.isBlank()) "Create Unit Preset" else "Update Unit Preset",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Preset Name * (e.g. Biscuit 24×12)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("unit_template_name_input")
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    (1..4).forEach { lvl ->
                        FilterChip(
                            selected = levels == lvl,
                            onClick = {
                                levels = lvl
                                if (alertLevel > lvl) alertLevel = lvl
                            },
                            label = { Text("${lvl}L", fontWeight = FontWeight.Bold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = FintechEmerald,
                                selectedLabelColor = ObsidianOnPrimary,
                                containerColor = SurfaceMuted
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                OutlinedTextField(
                    value = u1,
                    onValueChange = { u1 = it },
                    label = { Text("Level 1 Base (Pc / Stick / Kg)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                AnimatedVisibility(visible = levels >= 2) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = u2,
                            onValueChange = { u2 = it },
                            label = { Text("L2 (Pkt / Bag)") },
                            singleLine = true,
                            modifier = Modifier.weight(1.2f)
                        )
                        OutlinedTextField(
                            value = r12,
                            onValueChange = { r12 = it.filter(Char::isDigit).take(5) },
                            label = { Text("${u1.ifBlank { "L1" }} / L2") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                AnimatedVisibility(visible = levels >= 3) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = u3,
                            onValueChange = { u3 = it },
                            label = { Text("L3 (Ctn / Box)") },
                            singleLine = true,
                            modifier = Modifier.weight(1.2f)
                        )
                        OutlinedTextField(
                            value = r23,
                            onValueChange = { r23 = it.filter(Char::isDigit).take(5) },
                            label = { Text("${u2.ifBlank { "L2" }} / L3") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                AnimatedVisibility(visible = levels >= 4) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = u4,
                            onValueChange = { u4 = it },
                            label = { Text("L4 (Master)") },
                            singleLine = true,
                            modifier = Modifier.weight(1.2f)
                        )
                        OutlinedTextField(
                            value = r34,
                            onValueChange = { r34 = it.filter(Char::isDigit).take(5) },
                            label = { Text("${u3.ifBlank { "L3" }} / L4") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        initial.copy(
                            name = name.ifBlank { "${u1.ifBlank { "Pc" }}-${levels}L Preset" },
                            unitLevels = levels,
                            unit1Name = u1.ifBlank { "Pc" },
                            unit2Name = u2.ifBlank { "Pkt" },
                            unit3Name = u3.ifBlank { "Ctn" },
                            unit4Name = u4.ifBlank { "Master" },
                            unit1PerUnit2 = (r12.toLongOrNull() ?: 1L).coerceAtLeast(1L),
                            unit2PerUnit3 = (r23.toLongOrNull() ?: 1L).coerceAtLeast(1L),
                            unit3PerUnit4 = (r34.toLongOrNull() ?: 1L).coerceAtLeast(1L),
                            defaultAlertLevel = alertLevel.coerceIn(1, levels)
                        )
                    )
                },
                enabled = name.isNotBlank() && u1.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = ObsidianPrimary, contentColor = ObsidianOnPrimary),
                modifier = Modifier.testTag("unit_template_save_button")
            ) {
                Icon(Icons.Default.Check, contentDescription = null, tint = GoldBrightOnDark, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Save Preset", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
