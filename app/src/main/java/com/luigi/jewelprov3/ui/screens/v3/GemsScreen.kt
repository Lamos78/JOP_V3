package com.luigi.jewelprov3.ui.screens.v3

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

@Composable
fun GemsScreen() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("GEMS VISUALIZER (V3)", style = MaterialTheme.typography.headlineLarge)
    }
}
