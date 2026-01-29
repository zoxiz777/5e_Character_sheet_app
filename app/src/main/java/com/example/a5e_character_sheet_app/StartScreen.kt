package com.example.a5e_character_sheet_app

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a5e_character_sheet_app.tabs.BioTab
import com.example.a5e_character_sheet_app.tabs.CombatTab
import com.example.a5e_character_sheet_app.tabs.InventoryTab
import com.example.a5e_character_sheet_app.tabs.SkillsGeneratorScreen
import com.example.a5e_character_sheet_app.tabs.SpellsTab

@Composable
fun AppMenu(){
    // "Pamięć" wartości pomiędzy ekranami
    val mainViewModel: CharacterViewModel = viewModel()
    var currentScreen by remember { mutableStateOf("MENU") }
    if (currentScreen == "SHEET") {
        BackHandler {
            currentScreen = "MENU"
        }
    }
    when(currentScreen){
        "MENU" ->{
            StartScreen(
                viewModel = mainViewModel,
                onOpenSheet = { currentScreen = "SHEET"}
            )

        }
        "SHEET"->{
            CharacterSheetScreen(
                viewModel = mainViewModel,
                onBackToMenu = { currentScreen = "MENU" })
        }
    }
}
@Composable
fun StartScreen(viewModel: CharacterViewModel, onOpenSheet: () -> Unit){
    val context = androidx.compose.ui.platform.LocalContext.current
    var showLoadDialog by remember { mutableStateOf(false) }
    var fileList by remember { mutableStateOf(emptyList<String>()) }
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ){
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "D&D 5e Interactive Character Sheet",
                style = MaterialTheme.typography.headlineLarge,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(32.dp))
            Button(
                onClick = onOpenSheet,
                modifier = Modifier.width(200.dp).height(50.dp)
            ) {
                Text("Open Character Sheet")
            }
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = {
                    fileList = viewModel.getSavedFiles(context)
                    showLoadDialog = true
                },
                modifier = Modifier.width(200.dp).height(50.dp)
            ) {
                Text("Load Character")
            }
        }
    }
    if (showLoadDialog) {
        LoadCharacterDialog(
            files = fileList,
            onDismiss = { showLoadDialog = false },
            onFileSelected = { filename ->
                viewModel.loadCharacter(context, filename)
                showLoadDialog = false
                onOpenSheet()
            },
            onFileDelete = { filename ->
                viewModel.deleteCharacterFile(context, filename)
                fileList = viewModel.getSavedFiles(context)
            }

        )
    }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CharacterSheetScreen(
    viewModel: CharacterViewModel,
    onBackToMenu: () -> Unit
){
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Character", "Combat", "Spells", "Bio", "Inventory")
    val context = androidx.compose.ui.platform.LocalContext.current
    var showSaveDialog by remember { mutableStateOf(false) }
    Scaffold(
        //Górny pasek
        topBar = {
            TopAppBar(
                title = { Text("Character Sheet", style = MaterialTheme.typography.titleMedium) },
                // Ikona powrotu
                navigationIcon = {
                    IconButton(onClick = onBackToMenu) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                // Ikona zapisu
                actions = {
                    IconButton(onClick = { showSaveDialog = true }) {
                        Icon(Icons.Default.Save, contentDescription = "Save")
                    }
                }
            )
        },
        //Dolny Pasek
        bottomBar = {
            NavigationBar {
                tabs.forEachIndexed { index, title ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        label = { Text(title) },
                        icon = {}
                    )
                }
            }
        }
    ) {innerPadding->
        Box(modifier = Modifier.padding(innerPadding)){
            when (selectedTab){
                0 -> SkillsGeneratorScreen(viewModel)
                1 -> CombatTab(viewModel)
                2 -> SpellsTab(viewModel)
                3 -> BioTab(viewModel)
                4 -> InventoryTab(viewModel)
            }
        }
    }
    if (showSaveDialog) {
        SaveCharacterDialog(
            onDismiss = { showSaveDialog = false },
            onConfirm = { filename ->
                viewModel.saveCharacter(context, filename)
                showSaveDialog = false
            }
        )
    }
}