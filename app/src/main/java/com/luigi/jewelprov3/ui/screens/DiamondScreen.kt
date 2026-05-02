package com.luigi.jewelprov3.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.luigi.jewelprov3.domain.calculators.DiamondCalculator
import com.luigi.jewelprov3.ui.theme.OffWhite
import com.luigi.jewelprov3.ui.theme.TiffanyBlue
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiamondScreen() {
    var inputVal by rememberSaveable { mutableStateOf("") }
    var isWeightToDiameter by rememberSaveable { mutableStateOf(true) }
    
    var resultDiameter by remember { mutableDoubleStateOf(0.0) }
    var resultWeight by remember { mutableDoubleStateOf(0.0) }
    var hasCalculated by remember { mutableStateOf(false) }

    // Calibration ratio
    var pixelsPerMm by remember { mutableFloatStateOf(3.78f) }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        pixelsPerMm = com.luigi.jewelprov3.util.SettingsManager.loadCalibration(context)
    }

    Scaffold(
        modifier = Modifier.fillMaxSize()
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(32.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(24.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = "Visualizzatore Diamanti",
                style = MaterialTheme.typography.displayLarge,
                color = MaterialTheme.colorScheme.onBackground
            )

            // Toggle: Peso -> Diametro / Diametro -> Peso
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier.width(400.dp)
            ) {
                SegmentedButton(
                    selected = isWeightToDiameter,
                    onClick = { 
                        isWeightToDiameter = true 
                        hasCalculated = false
                    },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
                ) {
                    Text("Peso → Diametro")
                }
                SegmentedButton(
                    selected = !isWeightToDiameter,
                    onClick = { 
                        isWeightToDiameter = false 
                        hasCalculated = false
                    },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
                ) {
                    Text("Diametro → Peso")
                }
            }

            // Input field
            OutlinedTextField(
                value = inputVal,
                onValueChange = { inputVal = it },
                label = { 
                    Text(if (isWeightToDiameter) "Peso (carati)" else "Diametro (mm)") 
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.width(300.dp),
                singleLine = true
            )

            // Button: Calcola
            Button(
                onClick = {
                    val value = inputVal.replace(",", ".").toDoubleOrNull() ?: 0.0
                    if (isWeightToDiameter) {
                        resultWeight = value
                        resultDiameter = DiamondCalculator.weightToDiameter(value)
                    } else {
                        resultDiameter = value
                        resultWeight = DiamondCalculator.diameterToWeight(value)
                    }
                    hasCalculated = true
                },
                modifier = Modifier.height(56.dp).width(200.dp)
            ) {
                Text("Calcola")
            }

            if (hasCalculated) {
                // Result display
                Text(
                    text = if (isWeightToDiameter) {
                        "Diametro stimato: ${String.format(Locale.US, "%.2f", resultDiameter)} mm"
                    } else {
                        "Peso stimato: ${String.format(Locale.US, "%.2f", resultWeight)} ct"
                    },
                    style = MaterialTheme.typography.headlineMedium
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Visual circle
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(250.dp) // Fixed container for the visualizer
                    ) {
                        val diameterPx = resultDiameter.toFloat() * pixelsPerMm
                        val diameterDp = with(LocalDensity.current) { diameterPx.toDp() }
                        
                        Canvas(modifier = Modifier.size(diameterDp)) {
                            drawCircle(
                                color = TiffanyBlue.copy(alpha = 0.4f),
                                radius = size.minDimension / 2
                            )
                        }
                        
                        Text(
                            text = "${String.format(Locale.US, "%.2f", resultDiameter)} mm",
                            style = MaterialTheme.typography.labelMedium,
                            color = OffWhite
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    // Calibration note
                    Text(
                        text = "Calibrazione: ${String.format(Locale.US, "%.2f", pixelsPerMm)} px/mm",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                    )
                }
            }
        }
    }
}
