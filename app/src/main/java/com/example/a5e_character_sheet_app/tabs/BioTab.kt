package com.example.a5e_character_sheet_app.tabs

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.a5e_character_sheet_app.AppDropdown
import com.example.a5e_character_sheet_app.BioTextArea
import com.example.a5e_character_sheet_app.CharacterViewModel
import com.example.a5e_character_sheet_app.CompactBioInput
import com.example.a5e_character_sheet_app.InfoCard
import com.example.a5e_character_sheet_app.formatBonuses
import com.example.a5e_character_sheet_app.formatEquipment
import com.example.a5e_character_sheet_app.formatEquipmentOptions
import com.example.a5e_character_sheet_app.formatProficiencies
import com.example.a5e_character_sheet_app.formatTraits

@Composable
fun BioTab(viewModel: CharacterViewModel){
    val state = viewModel.state
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text("Character Bio", style = MaterialTheme.typography.headlineMedium)
        OutlinedTextField(
            value = state.characterName,
            onValueChange = {viewModel.updateState(state.copy(characterName = it))},
            label = { Text("Character Name")},
            modifier = Modifier.fillMaxWidth()
        )
            Row(Modifier.fillMaxWidth()) {
                Column(Modifier.weight(1f)) {
                    AppDropdown(
                        label = "Background",
                        options = state.allBackgrounds,
                        selectedOption = state.selectedBackground,
                        optionLabel = { it.name},
                        onOptionSelected = { newBackground ->
                            viewModel.updateState(state.copy(selectedBackground = newBackground))
                        }
                    )
                    if (state.selectedBackground != null) {
                        val bg = state.selectedBackground
                        val fixedEquip = formatEquipment(bg.starting_equipment)
                        val optionalEquip = formatEquipmentOptions(bg.starting_equipment_options)
                        val proficiencies = formatProficiencies(bg.starting_proficiencies)
                        val contentText = buildString {
                            append("Starting Equipment:\n")
                            if (fixedEquip.isNotBlank() && fixedEquip != "No default equipment") {
                                append(fixedEquip)
                                append("\n")
                            }
                            if (optionalEquip.isNotBlank()) {
                                append(optionalEquip)
                                append("\n")
                            }
                            if (proficiencies.isNotBlank()){
                                append("Starting Proficiencies: \n")
                                append(proficiencies)
                                append("\n")
                            }
                            if (fixedEquip.isBlank() && optionalEquip.isBlank()) {
                                append("None")
                            }
                        }

                        InfoCard(
                            title = "Traits and Equipment (${bg.name})",
                            content = contentText
                        )
                    }
                }
                Column(Modifier.weight(1f)) {
                    AppDropdown(
                        label = "Alignment",
                        options = state.allAlignments,
                        selectedOption = state.selectedAlignment,
                        optionLabel = { it.name},
                        onOptionSelected = { newAlignment ->
                            viewModel.updateState(state.copy(selectedAlignment = newAlignment))
                        }
                    )
                }
            }
            Row(Modifier.fillMaxWidth()) {
                Column(Modifier.weight(1f)) {
                    AppDropdown(
                        label = "Race",
                        options = state.allRaces,
                        selectedOption = state.selectedRace,
                        optionLabel = { it.name},
                        onOptionSelected = { newRace ->
                            viewModel.updateState(state.copy(
                                selectedRace = newRace,
                                selectedSubrace = null))
                        }
                    )
                    if (state.selectedRace != null) {
                        val r = state.selectedRace
                        InfoCard(
                            title = "Racial Traits (${r.name})",
                            content = """
                    Bonuses: ${formatBonuses(r.ability_bonuses)}
                    Traits: ${formatTraits(r.traits)}
                    Speed: ${r.speed} ft
                    Languages: ${formatTraits(r.languages)}
                """.trimIndent()
                        )
                    }
                }
                val availableSubraces = if(state.selectedRace == null){
                    emptyList()
                } else {
                    state.allSubraces.filter { it.raceInfo.name == state.selectedRace.name }
                }
                Column(Modifier.weight(1f)) {
                    if(availableSubraces.isNotEmpty()){
                        AppDropdown(
                            label = "Subrace",
                            options = availableSubraces,
                            selectedOption = state.selectedSubrace,
                            optionLabel = { it.name },
                            onOptionSelected = { newSubrace ->
                                viewModel.updateState(state.copy(selectedSubrace = newSubrace))
                            }
                        )
                    }
                    if (state.selectedSubrace != null) {
                        val sr = state.selectedSubrace
                        InfoCard(
                            title = "Subrace Traits (${sr.name})",
                            content = """
                    Bonuses: ${formatBonuses(sr.ability_bonuses)}
                    Traits: ${formatTraits(sr.racial_traits)}
                    
                    ${sr.desc}
                """.trimIndent()
                        )
                    }
                }
            }
            Row(Modifier.fillMaxWidth()) {
                CompactBioInput("Eyes", state.eyes, Modifier.weight(1f)){
                    viewModel.updateState(state.copy(eyes = it))
                }
                CompactBioInput("Skin", state.skin, Modifier.weight(1f)){
                    viewModel.updateState(state.copy(skin = it))
                }
                CompactBioInput("Hair", state.hair, Modifier.weight(1f)){
                    viewModel.updateState(state.copy(hair = it))
                }
            }
        Spacer(modifier = Modifier.height(16.dp))
        // małe pola tekstowe
        BioTextArea(
            label = "Personality Traits",
            value = state.personalityTraits,
            onValueChange = { viewModel.updateState(state.copy(personalityTraits = it))}
        )
        BioTextArea(
            label = "Ideals",
            value = state.ideals,
            onValueChange = { viewModel.updateState(state.copy(ideals = it))}
        )
        BioTextArea(
            label = "Bonds",
            value = state.bonds,
            onValueChange = { viewModel.updateState(state.copy(bonds = it))}
        )
        BioTextArea(
            label = "Flaws",
            value = state.flaws,
            onValueChange = { viewModel.updateState(state.copy(flaws =  it))}
        )
        //duże pola tekstowe
        BioTextArea(
            label = "Features & Traits",
            value = state.featuresAndsTraits,
            onValueChange = { viewModel.updateState(state.copy(featuresAndsTraits = it))},
            minLines = 5
        )
        BioTextArea(
            label = "Backstory",
            value = state.backstory,
            onValueChange = { viewModel.updateState(state.copy(backstory = it))},
            minLines = 8
        )
        Spacer(modifier = Modifier.height(80.dp))
    }
}