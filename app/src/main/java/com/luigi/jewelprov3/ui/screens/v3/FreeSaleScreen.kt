package com.luigi.jewelprov3.ui.screens.v3

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.luigi.jewelprov3.data.local.entities.NoGoldInventory
import com.luigi.jewelprov3.ui.viewmodels.MainViewModel

@Composable
fun FreeSaleScreen(viewModel: MainViewModel) {
    var searchQuery by remember { mutableStateOf("") }
    val searchResults by viewModel.noGoldSearchResults.collectAsState()
    
    // UI layout for Landscape tablet
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Left Column: Search and List (Operator Side)
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        ) {
            Text(
                text = "VENDITA LIBERA",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { 
                    searchQuery = it
                    viewModel.searchNoGoldItem(it)
                },
                label = { Text("Codice Articolo") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            LazyColumn(
                modifier = Modifier.fillMaxSize()
            ) {
                items(searchResults) { item ->
                    ProductItemRow(item, viewModel)
                }
            }
        }
        
        VerticalDivider(modifier = Modifier.padding(horizontal = 16.dp))
        
        // Right Column: Display and Sale (Customer Facing logic)
        Column(
            modifier = Modifier
                .weight(1.2f)
                .fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Selected item state could be managed here
            // For now, let's focus on the "Giant Price" area
            Text(
                text = "PREZZO RETAIL",
                fontSize = 24.sp,
                color = Color.Gray
            )
            
            // Placeholder for Big Price
            Text(
                text = "€ ---",
                fontSize = 120.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
    }
}

@Composable
fun ProductItemRow(item: NoGoldInventory, viewModel: MainViewModel) {
    var finalPriceInput by remember { mutableStateOf(item.prezzoPubblico.toInt().toString()) }
    val dualCipher = viewModel.getDualCipherFromStored(item.prezzoCostoCifrato)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "${item.fornitore} - ${item.codiceCorto}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Q.tà: ${item.quantita}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                
                // Operator Privacy Area (Dual Cipher)
                Text(
                    text = "ID: $dualCipher",
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                    modifier = Modifier.align(Alignment.Bottom)
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = finalPriceInput,
                    onValueChange = { finalPriceInput = it },
                    label = { Text("Prezzo Vendita") },
                    modifier = Modifier.width(120.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    prefix = { Text("€ ") }
                )
                
                Button(
                    onClick = { 
                        val price = finalPriceInput.toDoubleOrNull() ?: item.prezzoPubblico
                        viewModel.executeNoGoldSale(item, price)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Text("VENDI")
                }
            }
        }
    }
}
