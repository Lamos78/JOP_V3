package com.luigi.jewelprov3.util

import android.content.Context
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.luigi.jewelprov3.ui.theme.TiffanyBlue
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.util.Locale

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

object SettingsManager {
    const val CREDIT_CARD_WIDTH_MM = 85.6f
    const val CREDIT_CARD_HEIGHT_MM = 54.0f
    
    private val PIXELS_PER_MM_KEY = floatPreferencesKey("pixels_per_mm")
    private val GOLD_FIXING_KEY = floatPreferencesKey("gold_fixing")

    // DPI Calibration
    suspend fun saveCalibration(context: Context, pixelsPerMm: Float) {
        context.dataStore.edit { preferences ->
            preferences[PIXELS_PER_MM_KEY] = pixelsPerMm
        }
    }

    suspend fun loadCalibration(context: Context): Float {
        return context.dataStore.data.map { preferences ->
            preferences[PIXELS_PER_MM_KEY] ?: 3.78f
        }.first()
    }

    // Gold Fixing
    fun getGoldFixing(context: Context): Flow<Float> {
        return context.dataStore.data.map { preferences ->
            preferences[GOLD_FIXING_KEY] ?: 0.0f
        }
    }

    suspend fun saveGoldFixing(context: Context, fixing: Float) {
        context.dataStore.edit { preferences ->
            preferences[GOLD_FIXING_KEY] = fixing
        }
    }
}

@Composable
fun CalibrationScreen(
    onCalibrationSaved: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val configuration = LocalConfiguration.current
    val density = LocalDensity.current

    val screenWidthPx = with(density) { configuration.screenWidthDp.dp.toPx() }
    
    var sliderValue by remember { mutableStateOf(screenWidthPx * 0.4f) }
    var currentSavedValue by remember { mutableStateOf(3.78f) }

    LaunchedEffect(Unit) {
        currentSavedValue = SettingsManager.loadCalibration(context)
        if (currentSavedValue != 3.78f) {
            sliderValue = currentSavedValue * SettingsManager.CREDIT_CARD_WIDTH_MM
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Text(
            text = "Calibrazione Schermo",
            style = MaterialTheme.typography.displayLarge
        )

        Text(
            text = "Posiziona una carta di credito sullo schermo e regola il cursore finché il rettangolo corrisponde esattamente alla carta.",
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.widthIn(max = 600.dp)
        )

        // Visual rectangle
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            val rectWidth = sliderValue
            val rectHeight = (sliderValue / SettingsManager.CREDIT_CARD_WIDTH_MM) * SettingsManager.CREDIT_CARD_HEIGHT_MM
            
            Canvas(modifier = Modifier.size(
                width = with(density) { rectWidth.toDp() },
                height = with(density) { rectHeight.toDp() }
            )) {
                drawRect(
                    color = TiffanyBlue,
                    style = Stroke(width = 4f),
                    size = Size(rectWidth, rectHeight)
                )
            }
        }

        Column(
            modifier = Modifier.widthIn(max = 400.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Regola dimensione: ${sliderValue.toInt()} px")
            Slider(
                value = sliderValue,
                onValueChange = { sliderValue = it },
                valueRange = 200f..1000f
            )
            
            Text(
                text = "Valore attuale: ${String.format(Locale.US, "%.2f", sliderValue / SettingsManager.CREDIT_CARD_WIDTH_MM)} px/mm",
                style = MaterialTheme.typography.labelLarge
            )
            
            Text(
                text = "Valore salvato: ${String.format(Locale.US, "%.2f", currentSavedValue)} px/mm",
                style = MaterialTheme.typography.bodySmall
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    scope.launch {
                        val pixelsPerMm = sliderValue / SettingsManager.CREDIT_CARD_WIDTH_MM
                        SettingsManager.saveCalibration(context, pixelsPerMm)
                        onCalibrationSaved()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) {
                Text("Salva Calibrazione")
            }
        }
    }
}
