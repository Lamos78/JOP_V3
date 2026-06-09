package com.luigi.jewelprov3.ui.screens

import android.content.Intent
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
import com.luigi.jewelprov3.util.BackupManager
import com.luigi.jewelprov3.util.CsvExporter
import kotlinx.coroutines.launch
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(
    onBack: () -> Unit,
    onNavigateToCalibration: () -> Unit,
    viewModel: MainViewModel = viewModel()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    
    // Updated for V3 compatibility (using SalesLedger for analytics)
    val salesLedger by viewModel.salesLedger.collectAsState()
    val goldFixing by viewModel.goldFixing.collectAsState()
    
    // Temporary mocked states for compilation (will be replaced by Ledger-based analytics)
    val totalRevenue = remember(salesLedger) { salesLedger.sumOf { it.finalPricePaid } }
    val totalCosts = 0.0 // To be derived from ledger or specific cost table if reintroduced
    
    var showAddDialog by remember { mutableStateOf(false) }
    var showPinDialog by remember { mutableStateOf(false) }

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
                    Button(onClick = onNavigateToCalibration) {
                        Text("Calibrazione")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(onClick = { 
                        scope.launch {
                            // Temporary: No export during refactor transition
                            Toast.makeText(context, "Export temporaneamente disabilitato durante il refactor", Toast.LENGTH_SHORT).show()
                        }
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

            // Gold Fixing Edit
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    var fixingInput by remember(goldFixing) { mutableStateOf(goldFixing.toString()) }
                    
                    OutlinedTextField(
                        value = fixingInput,
                        onValueChange = { fixingInput = it },
                        label = { Text("Fixing Oro Attuale (€/gr)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    Button(
                        onClick = {
                            val newValue = fixingInput.replace(",", ".").toDoubleOrNull() ?: 0.0
                            viewModel.updateGoldFixing(newValue)
                            Toast.makeText(context, "Fixing aggiornato", Toast.LENGTH_SHORT).show()
                        }
                    ) {
                        Text("Aggiorna")
                    }
                }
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
                items(salesLedger) { sale ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${sale.itemType}: ${sale.itemCodeRef ?: "N/A"}", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                                Text("Prezzo: €${sale.finalPricePaid} | Cipher: ${sale.cipheredCostInternal}", style = MaterialTheme.typography.bodyMedium, color = TiffanyBlue)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Backup UI
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Button(
                    onClick = {
                        scope.launch {
                            val uri = BackupManager.exportBackup(context, encrypted = false)
                            if (uri != null) {
                                shareFile(context, uri, "application/x-sqlite3", "Backup Database")
                            } else {
                                Toast.makeText(context, "Errore durante il backup", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Backup non cifrato")
                }

                Button(
                    onClick = { showPinDialog = true },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Backup cifrato")
                }
            }
        }
    }

    if (showAddDialog) {
        // Temporary disabled during refactor as FixedCost entity was removed for unified Ledger
        showAddDialog = false
    }

    if (showPinDialog) {
        PinDialog(
            onDismiss = { showPinDialog = false },
            onConfirm = { pin ->
                showPinDialog = false
                scope.launch {
                    val uri = BackupManager.exportBackup(context, encrypted = true, pin = pin)
                    if (uri != null) {
                        shareFile(context, uri, "application/octet-stream", "Backup Cifrato")
                    } else {
                        Toast.makeText(context, "Errore durante il backup cifrato", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        )
    }
}

private fun shareFile(context: android.content.Context, uri: android.net.Uri, mimeType: String, title: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = mimeType
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, title))
}

@Composable
fun PinDialog(onDismiss: () -> Unit, onConfirm: (String) -> Unit) {
    var pin by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Inserisci PIN per cifratura") },
        text = {
            OutlinedTextField(
                value = pin,
                onValueChange = { pin = it },
                label = { Text("PIN") },
                singleLine = true
            )
        },
        confirmButton = {
            Button(onClick = { if (pin.isNotEmpty()) onConfirm(pin) }) {
                Text("Conferma")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Annulla") }
        }
    )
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
