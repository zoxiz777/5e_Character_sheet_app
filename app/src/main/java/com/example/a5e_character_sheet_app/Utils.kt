package com.example.a5e_character_sheet_app


import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.ExposedDropdownMenuDefaults.TrailingIcon
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.a5e_character_sheet_app.R.drawable.ic_weapon
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> AppDropdown(
    label: String,
    options: List<T>, //Lista opcji
    selectedOption: T?,
    onOptionSelected: (T) -> Unit, // lambda onclick
    optionLabel: (T) -> String,
    modifier: Modifier = Modifier
){
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = {expanded = !expanded},
        modifier = modifier
    ) {
        OutlinedTextField(
            readOnly = true,
            value = selectedOption?.let { optionLabel(it) } ?: "",
            onValueChange = {},
            label = { Text(label) },
            trailingIcon = { TrailingIcon(expanded = expanded) },
            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
            modifier = Modifier.menuAnchor().fillMaxWidth()
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(optionLabel(option)) },
                    onClick = {
                        onOptionSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}
@Composable
fun StatInputRow(
    label: String,
    value: Int,
    onValueChange: (Int) -> Unit
) {
    val textValue = if (value == 0) "" else value.toString()

    OutlinedTextField(
        value = textValue,
        onValueChange = { input ->
            val num = input.toIntOrNull()
            if (num != null) {
                if (label == "Character level") {
                    when {
                        num in 1..20 -> onValueChange(num)
                        num > 20 -> onValueChange(20)
                        else -> onValueChange(1)
                    }
                } else {
                    when {
                        num in 1..30 -> onValueChange(num)
                        num > 30 -> onValueChange(30)
                        else -> onValueChange(1)
                    }
                }
            } else if (input.isEmpty()) {
                onValueChange(0)
            }
        },
        label = { Text(text = label, style = MaterialTheme.typography.bodySmall) },
        textStyle = TextStyle(
            fontSize = 22.sp,
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Bold
        ),
        modifier = Modifier.padding(8.dp).width(110.dp),
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        shape = RoundedCornerShape(12.dp)
    )
}

@Composable
fun SavingThrowRow(
    label: String,
    totalValue: Int,
    isProficient: Boolean,
    onToggle: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggle() } // Klikalny cały wiersz
            .padding(vertical = 2.dp)
    ) {
        RadioButton(
            selected = isProficient,
            onClick = null,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        //Wyświetlanie w stylu 5e np. +0
        Text(
            text = (if (totalValue >= 0) "+" else "") + totalValue,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.width(30.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
fun SkillRow(
    skillName: String,
    parentAbilityName: String,
    totalValue: Int,
    isProficient: Boolean,
    isExpertise: Boolean,
    onToggle: () -> Unit,
    onToggle2: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
    ) {

        RadioButton(selected = isExpertise, onClick = if (isProficient) onToggle2 else null, enabled = isProficient, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(12.dp))
        RadioButton(selected = isProficient, onClick = onToggle, modifier = Modifier.size(24.dp))// TODO make sure it doesn't change size
        Text(
            text = (if (totalValue >= 0) "+" else "") + totalValue,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.width(35.dp).padding(start = 4.dp)
        )
        Column {
            Text(text = skillName, style = MaterialTheme.typography.bodyLarge)
            Text(text = parentAbilityName, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
@Composable
fun BigStatBox(label: String, value: String, subLabel: String? = null){
    Card(
        modifier = Modifier.size(110.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ){
        Column(
            modifier = Modifier.fillMaxSize().padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(label, style = MaterialTheme.typography.labelMedium)
            Text(value, style = MaterialTheme.typography.displayMedium, fontWeight = FontWeight.Bold)
            if (subLabel != null){
                Text(subLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
@Composable
fun HpSection(state: CharacterSheetState, viewModel: CharacterViewModel){
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Hit Points (HP)", style = MaterialTheme.typography.titleMedium)
                Text("Max: ${state.hpMax}", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(8.dp))
            //pasek życia
            val progress = if (state.hpMax > 0){
                state.hpCurrent.toFloat()/ state.hpMax.toFloat()
            } else{
                0f
            }
            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f)},
                modifier = Modifier.fillMaxWidth().height(12.dp).border(1.dp, color = MaterialTheme.colorScheme.onSurfaceVariant, shape = RoundedCornerShape(4.dp)),
                color = if(progress < 0.25f){
                    Color.Red
                } else if (progress > 0.75){
                    Color.Green
                }
                else{
                    Color.Yellow
                },
                trackColor = MaterialTheme.colorScheme.outline
            )
            Spacer(Modifier.height(16.dp))

            //Inputy
            Row(verticalAlignment = Alignment.CenterVertically) {
                Spacer(Modifier.height(8.dp))
                IntInput(
                    label = "Current",
                    value = state.hpCurrent,
                    onValueChange = { viewModel.updateState(state.copy(hpCurrent = it)) },
                    modifier = Modifier.weight(1f)
                )
                Text("/", Modifier.padding(horizontal = 10.dp), fontSize = 24.sp)
                IntInput(
                    label = "Max",
                    value = state.hpMax,
                    onValueChange = { viewModel.updateState(state.copy(hpMax = it)) },
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                IntInput(
                    label = "Temporary HP",
                    value = state.tempHp,
                    onValueChange = { viewModel.updateState(state.copy(tempHp = it)) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
@Composable
fun SpellLevelHeader(level: Int, maxSlots: Int, usedSlots: Int, vm: CharacterViewModel) {
    Column(modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)) {
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
            Text(if (level == 0) "Cantrips" else "Level $level", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            if (level > 0) Text("Spell Slots: $maxSlots", style = MaterialTheme.typography.bodySmall)
        }

        if (level > 0 && maxSlots > 0) {
            Row(Modifier.padding(vertical = 4.dp)) {
                repeat(maxSlots) { index ->
                    val isUsed = index < usedSlots
                    Box(modifier = Modifier.padding(end = 8.dp).size(24.dp).clip(CircleShape)
                        .background(if (isUsed) Color.Gray else MaterialTheme.colorScheme.primary)
                        .clickable { if (isUsed) vm.restoreSlots(level) else vm.useSlot(level) }
                    )
                }
            }
        }
    }
}
@Composable
fun SpellHeader(state: CharacterSheetState) {
    Row(Modifier.fillMaxWidth(), Arrangement.SpaceEvenly) {
        // Umiejętność czarowania
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Spellcasting Ability", style = MaterialTheme.typography.labelSmall)
            Text(state.spellcastingAbility.uppercase(Locale.ROOT), style = MaterialTheme.typography.headlineMedium)
        }
        // save DC
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Spell Save DC", style = MaterialTheme.typography.labelSmall)
            Text("${state.spellSaveDC}", style = MaterialTheme.typography.headlineMedium)
        }
        // atak
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Spell Attack", style = MaterialTheme.typography.labelSmall)
            Text("+${state.spellAttackBonus}", style = MaterialTheme.typography.headlineMedium)
        }
    }
}
@Composable
fun SpellCard(spell: SpellFromDb, onDelete: () -> Unit){
var expanded by remember { mutableStateOf(false) }
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable{expanded = !expanded  },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
         Row(
             modifier = Modifier.fillMaxWidth(),
             horizontalArrangement = Arrangement.SpaceBetween,
             verticalAlignment = Alignment.CenterVertically
             ) {
             Text(spell.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
             if (expanded){
                 IconButton(onClick = onDelete, modifier = Modifier.size(24.dp)) {
                     Icon(Icons.Default.Delete, "Delete", tint = Color.Gray)
                 }
             }
         }
            if (expanded){
                Spacer(modifier = Modifier.height(8.dp))
                Text(spell.desc.toString(), style = MaterialTheme.typography.bodySmall)
                Spacer(modifier = Modifier.height(8.dp))
                Text("School: ${spell.school.name}", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
            }
        }
    }
}
@Composable
fun AddSpellDialog(
    allSpells: List<SpellFromDb>,
    knownIds: Set<String>,
    onDismiss: () -> Unit,
    onToggle: (String) -> Unit
){
    //Dialog z listą wszystkich czarów
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Choose Spells") },
        text = {
            LazyColumn(modifier = Modifier.height(400.dp)) {
                // Gupowanie czarów po poziomie
                val grouped = allSpells.groupBy { it.level }

                grouped.toSortedMap().forEach { (level, spells) ->
                    item {
                        Text(
                            if (level == 0) "Cantrips" else "Level $level",
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                    items(spells) { spell ->
                        val isSelected = knownIds.contains(spell.id)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onToggle(spell.id) }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(checked = isSelected, onCheckedChange = null)
                            Text(spell.name, modifier = Modifier.padding(start = 8.dp))
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss){ Text("Done") }
        }
    )
}
@Composable
fun NonCasterView(){
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center){
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(32.dp)) {
            Icon(painter = painterResource(id = ic_weapon), null, Modifier.size(64.dp), tint = Color.Gray)
            Spacer(Modifier.height(24.dp))
            Text("What are you looking for, brother in arms?", style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
            Spacer(Modifier.height(16.dp))
            Text("Some cowardly spells?\nGo and use that weapon of yours to bring you glory or death!",
                textAlign = TextAlign.Center, fontStyle = FontStyle.Italic, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
@Composable
fun NoClassView(){
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center){
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(32.dp)) {
            Icon(Icons.Default.Warning, null, Modifier.size(64.dp), tint = Color.Gray)
            Spacer(Modifier.height(24.dp))
            Text("Choose your class, commoner!", style = MaterialTheme.typography.headlineLarge, textAlign = TextAlign.Center)
        }
    }
}
@Composable
fun SaveCharacterDialog(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var filename by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Save Character") },
        text = {
            Column {
                Text("Enter a file name:")
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = filename,
                    onValueChange = {
                        filename = it
                        isError = false
                    },
                    isError = isError,
                    singleLine = true,
                    label = { Text("Name") }
                )
                if (isError) {
                    Text(
                        "Name cannot be empty",
                        color = Color.Red,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (filename.isNotBlank()) {
                    onConfirm(filename)
                } else {
                    isError = true
                }
            }) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
@Composable
fun LoadCharacterDialog(
    files: List<String>, // Lista nazw plików
    onDismiss: () -> Unit,
    onFileSelected: (String) -> Unit,
    onFileDelete: (String) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Load Character") },
        text = {
            if (files.isEmpty()) {
                Text("No saved Characters")
            } else {
                LazyColumn(modifier = Modifier.height(300.dp)) {
                    items(files) { fileName ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onFileSelected(fileName) }
                                .padding(vertical = 12.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = fileName,
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = {
                                    onFileDelete(fileName)
                                }
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Gray)
                            }
                        }
                        HorizontalDivider()
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}
@Composable
fun BioTextArea(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    minLines: Int = 3
){
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label)},
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        minLines = minLines,
        maxLines = 20,
        shape = MaterialTheme.shapes.medium
    )
}
@Composable
fun CompactBioInput(label: String, value: String, modifier: Modifier, onValueChange: (String) -> Unit){
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, style = MaterialTheme.typography.bodySmall)},
        modifier = modifier,
        singleLine = true
    )
}
@Composable
fun WeaponRow(weapon: WeaponData, attackBonus: Int, damageBonus: Int, onClick: () -> Unit, onDelete: () -> Unit){
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)){
                Text(weapon.name.ifEmpty { "Weapon without name" })
                Text("${weapon.damageDice} +$damageBonus ${weapon.damageType}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("ATK", style = MaterialTheme.typography.labelSmall)
                Text((if (attackBonus >= 0) "+" else "") + "$attackBonus", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, "Delete", tint = Color.Gray) }
            }
        }
    }
}
@Composable
fun WeaponEditDialog(weapon: WeaponData, onDismiss: () -> Unit, onSave: (WeaponData) -> Unit){
    var currentWeapon by remember { mutableStateOf(weapon) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Weapon") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(
                    value = currentWeapon.name,
                    onValueChange = { currentWeapon = currentWeapon.copy(name = it) },
                    label = { Text("Name") }
                )
                Row {
                    OutlinedTextField(
                        value = currentWeapon.damageDice,
                        onValueChange = { currentWeapon = currentWeapon.copy(damageDice = it) },
                        label = { Text("Dice") }, modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    OutlinedTextField(
                        value = currentWeapon.damageType,
                        onValueChange = { currentWeapon = currentWeapon.copy(damageType = it) },
                        label = { Text("Type") }, modifier = Modifier.weight(1f)
                    )
                }

                Text("Stat:", modifier = Modifier.padding(top = 8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = currentWeapon.ability == "str", onClick = { currentWeapon = currentWeapon.copy(ability = "str") })
                    Text("STR")
                    Spacer(Modifier.width(8.dp))
                    RadioButton(selected = currentWeapon.ability == "dex", onClick = { currentWeapon = currentWeapon.copy(ability = "dex") })
                    Text("DEX")
                    Spacer(Modifier.width(8.dp))
                    RadioButton(selected = currentWeapon.ability == "finesse", onClick = { currentWeapon = currentWeapon.copy(ability = "finesse") })
                    Text("Finesse")
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = currentWeapon.isProficient,
                        onCheckedChange = { currentWeapon = currentWeapon.copy(isProficient = it) }
                    )
                    Text("Proficiency")
                }

                IntInput(
                    label = "Magic Bonus",
                    value = currentWeapon.magicBonus,
                    onValueChange = { currentWeapon = currentWeapon.copy(magicBonus = it) },
                    allowNegative = true
                )
            }
        },
        confirmButton = { Button(onClick = { onSave(currentWeapon) }) { Text("Save") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
// Zamienia listę bonusów na tekst
fun formatBonuses(bonuses: List<AbilityBonus>): String {
    if (bonuses.isEmpty()) return "No ability bonuses"
    return bonuses.joinToString(", ") { "${it.ability_score.name} +${it.bonus}" }
}

// Zamienia listę cech na tekst
fun formatTraits(traits: List<ApiReference>): String {
    if (traits.isEmpty()) return "No traits"
    return traits.joinToString(", ") { it.name }
}
// Zamienia ekwipunek na tekst
fun formatEquipment(items: List<EquipmentEntry>): String {
    if (items.isEmpty()) return "No default equipment"
    return items.joinToString("") { "${it.equipment.name} (x${it.quantity}); " }
}
fun formatProficiencies(profs: List<ApiReference>): String{
    if (profs.isEmpty()) return "No Starting proficiencies"
    return profs.joinToString(" ") { it.name.removePrefix("Skill: ") }
}
fun formatEquipmentOptions(options: List<EquipmentOption>): String{
    if (options.isEmpty()) return ""
    return options.joinToString(";") { opt ->
        val count = opt.choose
        val sourceName = when {
            opt.from.equipment_category != null -> opt.from.equipment_category.name
            opt.from.equipment != null -> opt.from.equipment.name
            else -> "Unknown name"
        }
        "Choose $count from: $sourceName"
    }
}
@Composable
fun InfoCard(title: String, content: String) {
    if (content.isBlank()) return
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = content,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
@Composable
fun MoneySection(money: Money, onUpdate: (String, Int) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(12.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            MoneyInput("CP", money.cp, Color(0xFFB87333)) { onUpdate("cp", it) } // Miedziany
            MoneyInput("SP", money.sp, Color.LightGray) { onUpdate("sp", it) } // Srebrny
            MoneyInput("EP", money.ep, Color(0xFFE7C697)) { onUpdate("ep", it) } // Elektrum
            MoneyInput("GP", money.gp, Color(0xFFFFD700)) { onUpdate("gp", it) } // Złoty
            MoneyInput("PP", money.pp, Color(0xFFE5E4E2)) { onUpdate("pp", it) } // Platynowy
        }
    }
}
@Composable
fun MoneyInput(label: String, value: Int, color: Color, onValueChange: (Int) -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = color
        )
        IntInput(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.width(60.dp)
        )
    }
}
@Composable
fun InventoryItemRow(item: InventoryItem, onClick: () -> Unit, onDelete: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text("${item.quantity}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
            }
            Spacer(modifier = Modifier.width(16.dp))
            // Nazwa i Opis
            Column(modifier = Modifier.weight(1f)) {
                Text(item.name.ifEmpty { "Item without a name" }, fontWeight = FontWeight.Bold)
                if (item.description.isNotEmpty()) {
                    Text(
                        item.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray,
                        maxLines = 1
                    )
                }
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, "Delete", tint = Color.Gray)
            }
        }
    }
}
@Composable
fun InventoryItemDialog(
    item: InventoryItem,
    onDismiss: () -> Unit,
    onSave: (InventoryItem) -> Unit
) {
    var currentItem by remember { mutableStateOf(item) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (item.name.isEmpty()) "Add Item" else "Edit Item") },
        text = {
            Column {
                OutlinedTextField(
                    value = currentItem.name,
                    onValueChange = { currentItem = currentItem.copy(name = it) },
                    label = { Text("Name") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))

                Row {
                    IntInput(
                        label = "Quantity",
                        value = currentItem.quantity,
                        onValueChange = { currentItem = currentItem.copy(quantity = it) },
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = currentItem.description,
                    onValueChange = { currentItem = currentItem.copy(description = it) },
                    label = { Text("Description / Notes") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3
                )
            }
        },
        confirmButton = {
            Button(onClick = { onSave(currentItem) }) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
@Composable
fun IntInput(
    value: Int,
    onValueChange: (Int) -> Unit,
    label: String? = null,
    modifier: Modifier = Modifier,
    allowNegative: Boolean = false
) {
    val textValue = if (value == 0) "" else value.toString()
    OutlinedTextField(
        value = textValue,
        onValueChange = { input ->
            if (input.isEmpty()) {
                onValueChange(0)
                return@OutlinedTextField
            }
            val isNumeric = if (allowNegative) {
                input.all { it.isDigit() || it == '-' }
            } else {
                input.all { it.isDigit() }
            }
            if (isNumeric) {
                val newValue = input.toIntOrNull()
                if (newValue != null) {
                    onValueChange(newValue)
                }
            }
        },
        label = if (label != null) { { Text(label) } } else null,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
        modifier = modifier
    )
}