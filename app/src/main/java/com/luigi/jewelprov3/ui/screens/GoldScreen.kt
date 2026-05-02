package com.luigi.jewelprov3.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.luigi.jewelprov3.domain.calculators.RoundingMode
import com.luigi.jewelprov3.ui.theme.TiffanyBlue
import com.luigi.jewelprov3.ui.viewmodels.MainViewModel
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoldScreen(viewModel: MainViewModel = viewModel()) {
    val globalFixing by viewModel.goldFixing.collectAsState()

    var titolo by rememberSaveable { mutableStateOf("750") }
    var manufacture by rememberSaveable { mutableStateOf("") }
    var ezIndex by rememberSaveable { mutableIntStateOf(0) }
    var roundingMode by rememberSaveable { mutableStateOf(RoundingMode.PSYCHO_09) }
    
    var resultPrice by remember { mutableStateOf<Double?>(null) }
    var cipherResult by remember { mutableStateOf("") }

    val ezLabels = listOf("E", "F", "G", "H", "I", "J", "K", "L", "M", "N", "O", "P", "Z")

    Scaffold(
        modifier = Modifier.fillMaxSize()
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(32.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = "Calcolo Oro",
                style = MaterialTheme.typography.displayLarge,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Display current Fixing
            Text(
                text = "Fixing attuale: €${String.format(Locale.US, "%.2f", globalFixing)}/gr",
                style = MaterialTheme.typography.titleMedium,
                color = TiffanyBlue
            )
            Text(
                text = "(Modifica in Admin se necessario)",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Inputs
            OutlinedTextField(
                value = titolo,
                onValueChange = { titolo = it },
                label = { Text("Titolo (es. 750)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.width(300.dp),
                singleLine = true
            )

            OutlinedTextField(
                value = manufacture,
                onValueChange = { manufacture = it },
                label = { Text("Manifattura (€)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.width(300.dp),
                singleLine = true
            )

            // E-Z Buttons
            Text(text = "Indice E-Z", style = MaterialTheme.typography.bodyLarge)
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(ezLabels) { index, label ->
                    FilterChip(
                        selected = ezIndex == index,
                        onClick = { ezIndex = index },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = TiffanyBlue,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
            }

            // Rounding Mode
            Text(text = "Arrotondamento", style = MaterialTheme.typography.bodyLarge)
            SingleChoiceSegmentedButtonRow {
                val modes = listOf(
                    RoundingMode.CLEAN_00 to ".00",
                    RoundingMode.SOFT_05 to ".05",
                    RoundingMode.PSYCHO_09 to ".09"
                )
                modes.forEachIndexed { index, pair ->
                    SegmentedButton(
                        selected = roundingMode == pair.first,
                        onClick = { roundingMode = pair.first },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = modes.size)
                    ) {
                        Text(pair.second)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    val f = globalFixing.toDouble()
                    val t = titolo.toIntOrNull() ?: 750
                    val m = manufacture.replace(",", ".").toDoubleOrNull() ?: 0.0
                    
                    val result = viewModel.calculateGoldPrice(f, t, m, ezIndex, roundingMode)
                    resultPrice = result.retailPrice
                    cipherResult = viewModel.getCipherDisplay(result.internalCost)
                },
                modifier = Modifier.height(56.dp).width(200.dp)
            ) {
                Text("Calcola")
            }

            // Result Display
            resultPrice?.let { price ->
                Spacer(modifier = Modifier.height(32.dp))
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Text(
                            text = "Prezzo al Pubblico: €${String.format(Locale.US, "%.2f", price)}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Costo Cifrato: $cipherResult",
                            style = MaterialTheme.typography.labelMedium,
                            color = TiffanyBlue
                        )
                    }
                }
            }
        }
    }
}
