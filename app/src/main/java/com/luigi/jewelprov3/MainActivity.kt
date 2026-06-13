package com.luigi.jewelprov3

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.activity.result.contract.ActivityResultContracts
import android.Manifest
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import com.luigi.jewelprov3.util.JewelProStorage
import com.luigi.jewelprov3.ui.screens.AdminScreen
import com.luigi.jewelprov3.ui.screens.BatteryScreen
import com.luigi.jewelprov3.ui.screens.DiamondScreen
import com.luigi.jewelprov3.ui.screens.GoldScreen
import com.luigi.jewelprov3.ui.screens.LaserScreen
import com.luigi.jewelprov3.ui.screens.v3.FreeSaleScreen
import com.luigi.jewelprov3.ui.theme.JewelProV3Theme
import com.luigi.jewelprov3.ui.viewmodels.MainViewModel
import com.luigi.jewelprov3.util.CalibrationScreen
import androidx.lifecycle.viewmodel.compose.viewModel

class MainActivity : ComponentActivity() {

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            JewelProStorage.initStructure()
        }
    }

    private fun checkStoragePermissions() {
        when {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            ) == PackageManager.PERMISSION_GRANTED -> {
                JewelProStorage.initStructure()
            }
            else -> {
                requestPermissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            }
        }
    }

    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Struttura cartelle
        checkStoragePermissions()

        setContent {
            JewelProV3Theme {
                val windowSizeClass = calculateWindowSizeClass(this)
                val navController = rememberNavController()
                val isExpanded = windowSizeClass.widthSizeClass == WindowWidthSizeClass.Expanded

                MainScreen(navController, isExpanded)
            }
        }
    }
}

sealed class Screen(val route: String, val label: String, val icon: ImageVector) {
    object Oro : Screen("oro", "ORO", Icons.Default.Star)
    object FreeSale : Screen("free_sale", "VENDITA LIBERA", Icons.Default.List)
    object Servizi : Screen("servizi", "SERVIZI", Icons.Default.Build)
    object Gems : Screen("gems", "GEMS", Icons.Default.Favorite)
    object Admin : Screen("admin", "Admin", Icons.Default.Settings)
    object Calibration : Screen("calibration", "Calibrazione", Icons.Default.Build)
}

@Composable
fun MainScreen(navController: NavHostController, isExpanded: Boolean) {
    val items = listOf(Screen.Oro, Screen.FreeSale, Screen.Servizi, Screen.Gems)
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        if (isExpanded) {
            Row(modifier = Modifier.fillMaxSize()) {
                NavigationRail(
                    header = {
                        Icon(
                            imageVector = Icons.Default.Home,
                            contentDescription = "Logo",
                            modifier = Modifier
                                .padding(vertical = 24.dp)
                                .pointerInput(Unit) {
                                    detectTapGestures(
                                        onLongPress = {
                                            navController.navigate(Screen.Admin.route)
                                        }
                                    )
                                },
                            tint = MaterialTheme.colorScheme.primary
                        )
                    },
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    items.forEach { screen ->
                        NavigationRailItem(
                            icon = { Icon(screen.icon, contentDescription = screen.label) },
                            label = { Text(screen.label) },
                            selected = currentRoute == screen.route,
                            onClick = {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.startDestinationId) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
                Box(modifier = Modifier.fillMaxSize()) {
                    NavigationHost(navController)
                }
            }
        } else {
            Scaffold(
                bottomBar = {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        items.forEach { screen ->
                            NavigationBarItem(
                                icon = { Icon(screen.icon, contentDescription = screen.label) },
                                label = { Text(screen.label) },
                                selected = currentRoute == screen.route,
                                onClick = {
                                    navController.navigate(screen.route) {
                                        popUpTo(navController.graph.startDestinationId) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            )
                        }
                    }
                }
            ) { padding ->
                Box(modifier = Modifier.padding(padding)) {
                    NavigationHost(navController)
                }
            }
        }
    }
}

@Composable
fun NavigationHost(navController: NavHostController) {
    val viewModel: MainViewModel = viewModel()
    NavHost(navController, startDestination = Screen.Oro.route) {
        composable(Screen.Oro.route) { GoldScreen(viewModel) }
        composable(Screen.FreeSale.route) { FreeSaleScreen(viewModel) }
        composable(Screen.Servizi.route) { BatteryScreen(viewModel) }
        composable(Screen.Gems.route) { DiamondScreen() }
        composable(Screen.Admin.route) { 
            AdminScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onNavigateToCalibration = { navController.navigate(Screen.Calibration.route) }
            ) 
        }
        composable(Screen.Calibration.route) {
            CalibrationScreen(onCalibrationSaved = { navController.popBackStack() })
        }
    }
}

@Composable
fun PlaceholderScreen(name: String) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
    ) {
        Text(text = name, style = MaterialTheme.typography.displayLarge)
    }
}
