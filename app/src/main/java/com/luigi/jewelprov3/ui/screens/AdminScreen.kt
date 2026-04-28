package com.luigi.jewelprov3.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.luigi.jewelprov3.data.local.entities.FixedCost
import com.luigi.jewelprov3.ui.theme.TiffanyBlue
import com.luigi.jewelprov3.ui.viewmodels.MainViewModel
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(
    onBack: () -> Unit,
    viewModel: MainViewModel = viewModel()
) {
    val context = LocalContext.current
    val allCosts by viewModel.allCosts.collectAsState()
    val totalCosts by viewModel.totalCosts.collectAsState()
    val totalRevenue by viewModel.totalRevenue.collectAsState()
    
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Dashboard Admin", color = TiffanyBlue, style = MaterialTheme.typography.displayLarge) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Indietro")
                    }
                },
                actions = {
                    Button(onClick = { 
                        Toast.makeText(context, "Export in preparazione", Toast.LENGTH_SHORT).show()
                    }) {
                        Text("Esporta CSV")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }, containerColor = TiffanyBlue) {
                Icon(Icons.Default.Add, contentDescription = "Aggiungi Costo")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize()
        ) {
            // Summary Cards Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                AdminSummaryCard(
                    title = "Totale Costi",
                    amount = totalCosts,
                    cipher = viewModel.getCipherDisplay(totalCosts),
                    modifier = Modifier.weight(1f)
                )
                AdminSummaryCard(
                    title = "Vendite Batterie",
                    amount = totalRevenue,
                    cipher = viewModel.getCipherDisplay(totalRevenue),
                    modifier = Modifier.weight(1f)
                )
                AdminSummaryCard(
                    title = "Margine Stimato",
                    amount = totalRevenue - totalCosts,
                    cipher = viewModel.getCipherDisplay(totalRevenue - totalCosts),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "Costi Fissi",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(allCosts) { cost ->
                    FixedCostRow(
                        cost = cost,
                        cipher = viewModel.getCipherDisplay(cost.amount),
                        onDelete = { viewModel.deleteFixedCost(cost) }
                    )
                }
            }
        }
    }

    if (showAddDialog) {
        AddFixedCostDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { name, amount ->
                viewModel.insertFixedCost(name, amount)
                showAddDialog = false
            }
        )
    }
}

@Composable
fun AdminSummaryCard(title: String, amount: Double, cipher: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.labelMedium)
            Text("€${String.format(Locale.US, "%.2f", amount)}", style = MaterialTheme.typography.titleLarge)
            Text("Cipher: $cipher", style = MaterialTheme.typography.bodySmall, color = TiffanyBlue)
        }
    }
}

@Composable
fun FixedCostRow(cost: FixedCost, cipher: String, onDelete: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(cost.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                Text("Costo Cifrato: $cipher", style = MaterialTheme.typography.bodyMedium, color = TiffanyBlue)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Elimina", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
fun AddFixedCostDialog(onDismiss: () -> Unit, onConfirm: (String, Double) -> Unit) {
    var name by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nuovo Costo Fisso") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nome") })
                OutlinedTextField(value = amount, onValueChange = { amount = it }, label = { Text("Importo") })
            }
        },
        confirmButton = {
            Button(onClick = { 
                val valAmount = amount.replace(",", ".").toDoubleOrNull() ?: 0.0
                onConfirm(name, valAmount) 
            }) {
                Text("Aggiungi")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Annulla") }
        }
    )
}
