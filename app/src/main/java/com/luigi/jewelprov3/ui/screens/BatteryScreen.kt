package com.luigi.jewelprov3.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.luigi.jewelprov3.data.local.entities.BatterySale
import com.luigi.jewelprov3.ui.viewmodels.MainViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun BatteryScreen(viewModel: MainViewModel = viewModel()) {
    // Updated for V3 compatibility
    val salesLedger by viewModel.salesLedger.collectAsState()
    val batterySales = remember(salesLedger) { 
        salesLedger.filter { it.itemType == com.luigi.jewelprov3.data.local.entities.ItemType.BATTERY } 
    }
    val totalRevenue = remember(batterySales) { batterySales.sumOf { it.finalPricePaid } }

    val batteryModels = listOf(
        "CR2032", "CR2025", "CR2016", "SR626SW",
        "SR621SW", "SR416SW", "CR1616"
    )

    var expanded by remember { mutableStateOf(false) }
    val dateFormatter = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.ITALY) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Vendita Batterie", style = MaterialTheme.typography.headlineLarge) }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Priority Grid
            Text("Modelli Frequenti", style = MaterialTheme.typography.headlineSmall)
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                maxItemsInEachRow = 4
            ) {
                batteryModels.forEach { model ->
                    Button(
                        onClick = { 
                            viewModel.recordSale(
                                itemType = com.luigi.jewelprov3.data.local.entities.ItemType.BATTERY,
                                itemCode = model,
                                internalCost = 1.0, // Fixed unit cost for battery cell
                                pricePaid = 10.0
                            )
                        },
                        modifier = Modifier
                            .heightIn(min = 64.dp)
                            .defaultMinSize(minWidth = 140.dp),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Text(model, style = MaterialTheme.typography.titleMedium)
                    }
                }
            }

            // Dropdown for all models
            Box(modifier = Modifier.width(350.dp)) {
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    OutlinedTextField(
                        value = "Seleziona altro modello",
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, true),
                        textStyle = MaterialTheme.typography.bodyLarge
                    )
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        batteryModels.forEach { model ->
                            DropdownMenuItem(
                                text = { Text(model) },
                                onClick = {
                                    viewModel.recordSale(
                                        itemType = com.luigi.jewelprov3.data.local.entities.ItemType.BATTERY,
                                        itemCode = model,
                                        internalCost = 1.0,
                                        pricePaid = 10.0
                                    )
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }

            HorizontalDivider()

            // Recent Sales
            Column(modifier = Modifier.weight(1f)) {
                Text("Ultime Vendite", style = MaterialTheme.typography.headlineSmall)
                Spacer(modifier = Modifier.height(8.dp))
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(batterySales.sortedByDescending { it.timestamp }.take(5)) { sale ->
                        RecentSaleItem(sale, dateFormatter)
                    }
                }
            }

            // Total Revenue
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .padding(24.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Totale Incasso Batterie",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        "€${String.format(Locale.US, "%.2f", totalRevenue)}",
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun RecentSaleItem(sale: com.luigi.jewelprov3.data.local.entities.SalesLedger, formatter: SimpleDateFormat) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(sale.itemCodeRef ?: "Modello Sconosciuto", style = MaterialTheme.typography.titleMedium)
                Text(
                    formatter.format(Date(sale.timestamp)),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                "€${String.format(Locale.US, "%.2f", sale.finalPricePaid)}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

