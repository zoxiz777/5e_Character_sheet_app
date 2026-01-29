package com.example.a5e_character_sheet_app.tabs

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a5e_character_sheet_app.AppDropdown
import com.example.a5e_character_sheet_app.CharacterSheetState
import com.example.a5e_character_sheet_app.CharacterViewModel
import com.example.a5e_character_sheet_app.SavingThrowRow
import com.example.a5e_character_sheet_app.SkillRow
import com.example.a5e_character_sheet_app.StatInputRow

@Composable
fun SkillsGeneratorScreen(viewModel: CharacterViewModel = viewModel()) {
    val charState = viewModel.state
    Row(modifier = Modifier.padding(10.dp)) {
        Column(modifier = Modifier.weight(0.4f).fillMaxHeight().verticalScroll(rememberScrollState())) {
            Text("Stats", fontWeight = FontWeight.Bold)
            StatInputRow(
                label = "Character level",
                value = charState.level,
                onValueChange = { newValue ->
                    viewModel.updateState(charState.copy(level = newValue))
                }
            )

            // Pętla po Atrybutach
            charState.allAttributes.forEach { attr ->
                StatInputRow(
                    label = attr.full_name,
                    value = charState.attributeScores[attr.id] ?: 10,
                    onValueChange = { newValue ->
                        viewModel.updateScore(attr.id, newValue)
                    }
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text("Saving Throws", fontWeight = FontWeight.Bold)
            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
            charState.allAttributes.forEach { attr ->
                SavingThrowRow(
                    label = attr.full_name,
                    totalValue = charState.calculateSavingThrowTotal(attr.id),
                    isProficient = charState.proficiencies.contains(attr.id),
                    onToggle = { viewModel.toggleProficiency(attr.id) }
                )
            }

        }


        // Lista umiejętności
        Column(modifier = Modifier.weight(0.6f).verticalScroll(rememberScrollState())) {

            ClassSelectionSection(
                state = charState,
                onStateChange = { newState -> viewModel.updateState(newState) }
            )

            Spacer(modifier = Modifier.height(16.dp))
            Text("Expertise/Proficiency  Skills", fontWeight = FontWeight.Bold)
            HorizontalDivider()

            // Pętla po Umiejętnościach
            charState.allSkills.forEach { skill ->
                val totalValue = charState.calculateSkillTotal(skill.id)
                val isProficient = charState.proficiencies.contains(skill.id)
                val isExpertise = charState.expertises.contains(skill.id)
                val parentName = charState.allAttributes
                    .find { it.id == skill.ability_score.index }?.name ?: ""
                SkillRow(
                    skillName = skill.name,
                    parentAbilityName = "($parentName)",
                    totalValue = totalValue,
                    isExpertise = isExpertise,
                    onToggle2 = { viewModel.toggleExpertise(skill.id) },
                    isProficient = isProficient,
                    onToggle = { viewModel.toggleProficiency(skill.id) }
                )
            }
        }
    }
}

@Composable
fun ClassSelectionSection(
    state: CharacterSheetState,
    onStateChange: (CharacterSheetState) -> Unit
){
    Text("Class and Subclass", style = MaterialTheme.typography.titleLarge)
    Spacer(Modifier.height(16.dp))
    // Wybór klasy (Z Listy allClasses)
    AppDropdown(
        label = "Class",
        options = state.allClasses,
        selectedOption = state.selectedClass,
        optionLabel = { it.name },
        onOptionSelected = { newClass ->
            onStateChange(
                state.copy(
                    selectedClass = newClass,
                    selectedSubclass = null // Reset podklasy
                )
            )
        }
    )
    Spacer(Modifier.height(16.dp))
    // Filtrowanie podklas (Z Listy allSubclasses)
    val availableSubclasses = if(state.selectedClass == null){
        emptyList()
    } else {
        state.allSubclasses.filter { it.classInfo.name == state.selectedClass.name }
    }

    if(availableSubclasses.isNotEmpty()){
        AppDropdown(
            label = "Subclass",
            options = availableSubclasses,
            selectedOption = state.selectedSubclass,
            optionLabel = { it.name },
            onOptionSelected = { newSubClass ->
                onStateChange(state.copy(selectedSubclass = newSubClass))
            }
        )
    }
}