package com.luigi.jewelprov3.ui.screens.v3

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

@Composable
fun ServicesScreen() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("SERVIZI: BATTERIE & LAB (V3)", style = MaterialTheme.typography.headlineLarge)
    }
}
