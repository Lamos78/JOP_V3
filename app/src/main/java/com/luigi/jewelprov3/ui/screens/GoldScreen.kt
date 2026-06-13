package com.luigi.jewelprov3.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.luigi.jewelprov3.domain.calculators.GoldCalculator
import com.luigi.jewelprov3.domain.calculators.RoundingMode
import com.luigi.jewelprov3.ui.theme.TiffanyBlue
import com.luigi.jewelprov3.ui.viewmodels.MainViewModel
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun GoldScreen(viewModel: MainViewModel = viewModel()) {
    val globalFixing by viewModel.goldFixing.collectAsState()
    val defaultRoundingStr by viewModel.defaultRounding.collectAsState()

    var titrationInput by rememberSaveable { mutableStateOf("750") }
    var weightInput by rememberSaveable { mutableStateOf("") }
    var actualPriceInput by rememberSaveable { mutableStateOf("") } 
    
    // Internal values (not customer facing)
    var internalManufValue by rememberSaveable { mutableDoubleStateOf(1.55) }
    var selectedCode by rememberSaveable { mutableStateOf("E") }
    var roundingMode by rememberSaveable { mutableStateOf(RoundingMode.PSYCHO_09) }
    
    var showExtraDialog by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()

    // Sync rounding mode with Admin setting automatically
    LaunchedEffect(defaultRoundingStr) {
        roundingMode = try { RoundingMode.valueOf(defaultRoundingStr) } catch(_: Exception) { RoundingMode.PSYCHO_09 }
    }

    var resultPrice by remember { mutableStateOf<Double?>(null) }
    var resultInternalCost by remember { mutableDoubleStateOf(0.0) }
    var cipherResult by remember { mutableStateOf("") }

    val coreCodes = remember { GoldCalculator.CORE_MANUFACTURES.keys.toList() }
    val extraCodes = remember { GoldCalculator.EXTRA_MANUFACTURES.keys.toList() }

    // Automatic calculation when Code changes
    LaunchedEffect(selectedCode) {
        internalManufValue = GoldCalculator.ALL_MANUFACTURES[selectedCode] ?: 1.55
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Motore Oro V3", style = MaterialTheme.typography.titleLarge)
                        Spacer(Modifier.width(16.dp))
                        Text("Sessione: €${String.format(Locale.US, "%.2f", globalFixing)}/gr", 
                            style = MaterialTheme.typography.labelSmall, color = TiffanyBlue.copy(alpha = 0.7f))
                    }
                }
            )
        },
        modifier = Modifier.fillMaxSize()
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 24.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Row 1: Titolo & Peso (Smaller and compact)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedTextField(
                    value = titrationInput,
                    onValueChange = { titrationInput = it },
                    label = { Text("Titolo") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )

                OutlinedTextField(
                    value = weightInput,
                    onValueChange = { weightInput = it },
                    label = { Text("Peso (gr)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }

            // Row 2: Grid + Calculate Button (Side by side to save space)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Manufacture Grid (More compact)
                Column(modifier = Modifier.weight(1.5f)) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        maxItemsInEachRow = 7
                    ) {
                        coreCodes.forEach { code ->
                            FilterChip(
                                selected = selectedCode == code,
                                onClick = { selectedCode = code },
                                label = { Text(code, style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier.height(40.dp),
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = TiffanyBlue)
                            )
                        }
                        FilterChip(
                            selected = selectedCode in extraCodes,
                            onClick = { showExtraDialog = true },
                            label = { Text(if (selectedCode in extraCodes) selectedCode else "EXTRA", style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.height(40.dp),
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = MaterialTheme.colorScheme.tertiary)
                        )
                    }
                }

                // Small discreet Calculate Button
                Button(
                    onClick = {
                        val f = globalFixing
                        val t = titrationInput.toIntOrNull() ?: 750
                        val w = weightInput.replace(",", ".").toDoubleOrNull() ?: 0.0
                        val result = viewModel.calculateGoldPrice(f, t, w, internalManufValue, roundingMode)
                        resultPrice = result.retailPrice
                        resultInternalCost = result.internalCost
                        cipherResult = viewModel.getCipherDisplay(result.internalCost)
                        actualPriceInput = String.format(Locale.US, "%.2f", result.retailPrice)
                    },
                    modifier = Modifier.height(84.dp).weight(0.5f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = TiffanyBlue)
                ) {
                    Text("CALCOLA", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
            }

            // Result Area (Centered and prominent)
            if (resultPrice != null) {
                Spacer(modifier = Modifier.height(8.dp))
                
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("PREZZO", style = MaterialTheme.typography.labelLarge, color = TiffanyBlue)
                    Text(
                        text = "€ ${String.format(Locale.US, "%.0f", resultPrice)}", 
                        style = MaterialTheme.typography.displayLarge.copy(fontSize = 110.sp), 
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))

                    // Final Negotiation Row
                    Row(
                        modifier = Modifier.fillMaxWidth(0.8f),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = actualPriceInput,
                            onValueChange = { actualPriceInput = it },
                            label = { Text("IL PREZZO PER TE") },
                            modifier = Modifier.weight(1f),
                            textStyle = MaterialTheme.typography.headlineMedium.copy(color = TiffanyBlue, fontWeight = FontWeight.Bold),
                            prefix = { Text("€") },
                            singleLine = true
                        )

                        Button(
                            onClick = {
                                val pricePaid = actualPriceInput.replace(",", ".").toDoubleOrNull() ?: resultPrice!!
                                viewModel.recordSale(
                                    itemType = com.luigi.jewelprov3.data.local.entities.ItemType.GOLD,
                                    itemCode = "ORO_${titrationInput}_${weightInput}g_M${selectedCode}",
                                    weight = weightInput.replace(",", ".").toDoubleOrNull(),
                                    internalCost = resultInternalCost,
                                    pricePaid = pricePaid
                                )
                                resultPrice = null 
                                weightInput = ""
                            },
                            modifier = Modifier.height(64.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("VENDI")
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "ID: $cipherResult", 
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 18.sp), 
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                    )
                }
            }
        }
    }

    // EXTRA Manufactures Dialog
    if (showExtraDialog) {
        AlertDialog(
            onDismissRequest = { showExtraDialog = false },
            title = { Text("Manifatture Extra (Z2 - Z21)") },
            text = {
                Box(modifier = Modifier.heightIn(max = 400.dp)) {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(4),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(extraCodes) { code ->
                            FilterChip(
                                selected = selectedCode == code,
                                onClick = { 
                                    selectedCode = code
                                    showExtraDialog = false 
                                },
                                label = { Text(code, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showExtraDialog = false }) { Text("CHIUDI") }
            }
        )
    }
}
