package com.example.a5e_character_sheet_app.tabs

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.a5e_character_sheet_app.AddSpellDialog
import com.example.a5e_character_sheet_app.CharacterViewModel
import com.example.a5e_character_sheet_app.NoClassView
import com.example.a5e_character_sheet_app.NonCasterView
import com.example.a5e_character_sheet_app.SpellCard
import com.example.a5e_character_sheet_app.SpellHeader
import com.example.a5e_character_sheet_app.SpellLevelHeader

@Composable
fun SpellsTab(viewModel: CharacterViewModel) {
    val state = viewModel.state
    var showAddDialog by remember { mutableStateOf(false) }
    //zmieniono warunek
    if (!state.isCaster && state.selectedClass != null) {
        NonCasterView()
    } else if (state.selectedClass == null){
        NoClassView()
    } else {
        // WIDOK DLA MAGA
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {

            SpellHeader(state)
            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider()

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                // Pętla po kręgach
                for (level in 0..9) {
                    val spellsAtLevel = state.allSpellsDb.filter {
                        state.knownSpellsIds.contains(it.id) && it.level == level
                    }
                    val maxSlots = state.maxSpellSlots[level] ?: 0
                    // Wyświetl sekcję, jeśli są czary LUB sloty
                    if (spellsAtLevel.isNotEmpty() || maxSlots > 0 || level == 0) {
                        item {
                            SpellLevelHeader(level, maxSlots, state.spellSlotsUsed[level] ?: 0, viewModel)
                        }
                        items(spellsAtLevel) { spell ->
                            SpellCard(spell, onDelete = { viewModel.toggleKnownSpell(spell.id) })
                        }
                    }
                }
                item {
                    Button(
                        onClick = { showAddDialog = true },
                        modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
                    ) {
                        Icon(Icons.Default.Add, null)
                        Text(" Add spell")
                    }
                }
            }
        }
    }

    //dialog dodawania
    if (showAddDialog) {
        val maxLearnableLevel = kotlin.math.ceil(state.level / 2.0).toInt().coerceAtLeast(1)
        // Filtrowanie listy
        val availableSpells = state.allSpellsDb.filter { spell ->
            val isClassCorrect = spell.classes.any { it.name == state.selectedClass?.name }
            val isLevelCorrect = spell.level == 0 || spell.level <= maxLearnableLevel
            var isWarlockLimitOk = true
            if (state.selectedClass?.name == "Warlock" && spell.level >= 6) {
                val countAtLevel = state.knownSpellsIds.count { id ->
                    val knownSpell = state.allSpellsDb.find { it.id == id }
                    knownSpell?.level == spell.level
                }
                if (countAtLevel >= 1) isWarlockLimitOk = false
            }
            isClassCorrect && isLevelCorrect && isWarlockLimitOk
        }
        AddSpellDialog(
            allSpells = availableSpells,
            knownIds = state.knownSpellsIds,
            onDismiss = { showAddDialog = false },
            onToggle = { viewModel.toggleKnownSpell(it) }
        )
    }
}