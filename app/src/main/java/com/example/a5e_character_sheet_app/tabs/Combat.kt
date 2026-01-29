package com.example.a5e_character_sheet_app.tabs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.a5e_character_sheet_app.BigStatBox
import com.example.a5e_character_sheet_app.CharacterViewModel
import com.example.a5e_character_sheet_app.HpSection
import com.example.a5e_character_sheet_app.IntInput
import com.example.a5e_character_sheet_app.WeaponData
import com.example.a5e_character_sheet_app.WeaponEditDialog
import com.example.a5e_character_sheet_app.WeaponRow


@Composable
fun CombatTab(viewModel: CharacterViewModel) {
    val state = viewModel.state
    var showWeaponDialog by remember { mutableStateOf<WeaponData?>(null) }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {

        //DASHBOARD
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // PANCERZ (AC)
            BigStatBox(
                label = "Armour class (AC)",
                value = state.totalArmorClass.toString(),
                subLabel = ""
            )

            // INICJATYWA
            val init = state.getDexMod()
            BigStatBox(
                label = "Initiative",
                value = (if (init >= 0) "+" else "") + init
            )

            // SZYBKOŚĆ
            BigStatBox(
                label = "Speed",
                value = "${state.speed} ft"
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // HP
        HpSection(state, viewModel)

        Spacer(modifier = Modifier.height(24.dp))
        HorizontalDivider()
        Spacer(modifier = Modifier.height(24.dp))

        //Konfiguracja pnacerza
        Text("Armour Configuration", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(16.dp))

        //Baza
        Row(Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = state.armorName,
                onValueChange = { viewModel.updateState(state.copy(armorName = it)) },
                label = { Text("Armour Name") },
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            IntInput(
                label = "Base",
                value = state.armorBase,
                onValueChange = { viewModel.updateState(state.copy(armorBase = it)) },
                modifier = Modifier.width(80.dp)
            )
        }
        Spacer(Modifier.height(16.dp))
        Card(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Spacer(Modifier.width(8.dp))
                Text("Hit Dice:", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.width(8.dp))
                Text("Total: ${state.level}d${state.hitDieType}", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.width(8.dp))
                Text("Available: ${state.hitDieCount}", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.width(2.dp))
                IconButton(
                    onClick = {viewModel.changeHitDiceUsed(1)},
                    enabled = state.hitDieCount < state.level
                ) {
                    Icon(Icons.Default.KeyboardArrowUp, "Regain")
                }
                Spacer(Modifier.width(2.dp))
                IconButton(
                    onClick = {viewModel.changeHitDiceUsed(-1)},
                    enabled = state.hitDieCount > 0
                ) {
                    Icon(Icons.Default.KeyboardArrowDown, "Use")
                }

            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Attacks and Weapons", style = MaterialTheme.typography.titleLarge)
            IconButton(onClick = { showWeaponDialog = WeaponData(id = java.util.UUID.randomUUID().toString()) }) { // Nowa broń z losowym ID
                Icon(Icons.Default.Add, "Add Weapon")
            }
        }
        state.weapons.forEach{ weapon ->
            WeaponRow(
                weapon = weapon,
                attackBonus = state.calculateAttackBonus(weapon),
                damageBonus = state.calculateDamageBonus(weapon),
                onClick = { showWeaponDialog = weapon},
                onDelete = {viewModel.deleteWeapon(weapon)}
            )
        }
        if (showWeaponDialog != null) {
            WeaponEditDialog(
                weapon = showWeaponDialog!!,
                onDismiss = { showWeaponDialog = null },
                onSave = {
                    viewModel.addOrUpdateWeapon(it)
                    showWeaponDialog = null
                }
            )
        }
        Spacer(Modifier.height(16.dp))

        //Typ Pancerza (Limit DEX)
        Text("Armour type (max DEX):", style = MaterialTheme.typography.bodyMedium)
        Row(verticalAlignment = Alignment.CenterVertically) {
            RadioButton(
                selected = state.armorMaxDexBonus == null,
                onClick = { viewModel.updateState(state.copy(armorMaxDexBonus = null)) }
            )
            Text("Light (no limit)")
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            RadioButton(
                selected = state.armorMaxDexBonus == 2,
                onClick = { viewModel.updateState(state.copy(armorMaxDexBonus = 2)) }
            )
            Text("Medium (Max +2)")
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            RadioButton(
                selected = state.armorMaxDexBonus == 0,
                onClick = { viewModel.updateState(state.copy(armorMaxDexBonus = 0)) }
            )
            Text("Heavy (no bonus)")
        }

        Spacer(Modifier.height(16.dp))

        //Bonusy (Tarcza, Magia, Inne)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            IntInput(
                label = "Shield",
                value = state.shieldBonus,
                onValueChange = { viewModel.updateState(state.copy(shieldBonus = it)) },
                modifier = Modifier.weight(1f).padding(end = 4.dp)
            )
            IntInput(
                label = "Magic",
                value = state.armorMagicBonus,
                onValueChange = { viewModel.updateState(state.copy(armorMagicBonus = it)) },
                modifier = Modifier.weight(1f).padding(horizontal = 4.dp)
            )
            IntInput(
                label = "Miscellaneous",
                value = state.miscArmorBonus,
                onValueChange = { viewModel.updateState(state.copy(miscArmorBonus = it)) },
                modifier = Modifier.weight(1f).padding(start = 4.dp)
            )
        }

        Spacer(Modifier.height(50.dp))
    }
}