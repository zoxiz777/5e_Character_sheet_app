package com.example.a5e_character_sheet_app.tabs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.a5e_character_sheet_app.CharacterViewModel
import com.example.a5e_character_sheet_app.InventoryItem
import com.example.a5e_character_sheet_app.InventoryItemDialog
import com.example.a5e_character_sheet_app.InventoryItemRow
import com.example.a5e_character_sheet_app.MoneySection
import java.util.UUID

@Composable
fun InventoryTab(viewModel: CharacterViewModel) {
    val state = viewModel.state

    // Stan dialogu (null = zamknięty, obiekt = otwarty do edycji/dodania)
    var itemDialogTarget by remember { mutableStateOf<InventoryItem?>(null) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {

        Text("Wealth", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(8.dp))
        MoneySection(money = state.money, onUpdate = { type, param -> viewModel.updateMoney(type, param) })
        Spacer(modifier = Modifier.height(24.dp))
        HorizontalDivider()
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Equipment", style = MaterialTheme.typography.titleLarge)
            IconButton(
                onClick = { itemDialogTarget = InventoryItem(id = UUID.randomUUID().toString()) } // Nowy item z nowym ID
            ) {
                Icon(Icons.Default.Add, "Add Item")
            }
        }
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(bottom = 80.dp) // Miejsce na pasek nawigacji
        ) {
            items(state.inventory) { item ->
                InventoryItemRow(
                    item = item,
                    onClick = { itemDialogTarget = item },
                    onDelete = { viewModel.deleteItem(item) }
                )
            }

            if (state.inventory.isEmpty()) {
                item {
                    Text(
                        "Your inventory is empty",
                        modifier = Modifier.fillMaxWidth().padding(32.dp),
                        textAlign = TextAlign.Center,
                        color = Color.Gray
                    )
                }
            }
        }
    }
    if (itemDialogTarget != null) {
        InventoryItemDialog(
            item = itemDialogTarget!!,
            onDismiss = { itemDialogTarget = null },
            onSave = { newItem ->
                viewModel.addOrUpdateItem(newItem)
                itemDialogTarget = null
            }
        )
    }
}