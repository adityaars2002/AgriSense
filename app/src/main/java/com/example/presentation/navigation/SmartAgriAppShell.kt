package com.example.presentation.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.di.AppContainer
import com.example.presentation.cropdetails.CropDetailsScreen
import com.example.presentation.cropdetails.CropDetailsViewModel
import com.example.presentation.crops.CropsScreen
import com.example.presentation.crops.CropsViewModel
import com.example.presentation.disease.DiseaseDetectionScreen
import com.example.presentation.disease.DiseaseDetectionViewModel
import com.example.presentation.history.HistoryScreen
import com.example.presentation.history.HistoryViewModel
import com.example.presentation.home.HomeScreen
import com.example.presentation.home.HomeViewModel
import com.example.presentation.recommendation.CropRecommendationScreen
import com.example.presentation.recommendation.CropRecommendationViewModel
import com.example.presentation.settings.ServerConfigBottomSheet

@Composable
fun SmartAgriAppShell(
    container: AppContainer,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    var showServerSettings by remember { mutableStateOf(false) }

    // Check if bottom bar should be visible
    val isBottomBarVisible = currentRoute in Screen.bottomNavItems.map { it.route }

    fun navigateToTab(route: String) {
        if (currentRoute != route) {
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    Scaffold(
        bottomBar = {
            if (isBottomBarVisible) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .testTag("bottom_nav_bar")
                ) {
                    Screen.bottomNavItems.forEach { screen ->
                        val selected = currentRoute == screen.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = { navigateToTab(screen.route) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) screen.selectedIcon else screen.unselectedIcon,
                                    contentDescription = screen.title
                                )
                            },
                            label = {
                                Text(
                                    text = screen.title,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.testTag("nav_item_${screen.route}")
                        )
                    }
                }
            }
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            // Home Destination
            composable(Screen.Home.route) {
                val homeViewModel: HomeViewModel = viewModel(factory = container.viewModelFactory)
                HomeScreen(
                    viewModel = homeViewModel,
                    onNavigateToRecommend = { navigateToTab(Screen.Recommend.route) },
                    onNavigateToDisease = { navigateToTab(Screen.Disease.route) },
                    onNavigateToCrops = { navigateToTab(Screen.Crops.route) },
                    onNavigateToHistory = { navigateToTab(Screen.History.route) },
                    onNavigateToCropDetail = { cropId ->
                        navController.navigate(SubDestinations.cropDetails(cropId))
                    },
                    onOpenServerSettings = { showServerSettings = true }
                )
            }

            // Crop Recommendation Destination
            composable(Screen.Recommend.route) {
                val recommendViewModel: CropRecommendationViewModel = viewModel(factory = container.viewModelFactory)
                CropRecommendationScreen(
                    viewModel = recommendViewModel,
                    onNavigateToCropDetail = { cropId ->
                        navController.navigate(SubDestinations.cropDetails(cropId))
                    }
                )
            }

            // Disease Detection Destination
            composable(Screen.Disease.route) {
                val diseaseViewModel: DiseaseDetectionViewModel = viewModel(factory = container.viewModelFactory)
                DiseaseDetectionScreen(
                    viewModel = diseaseViewModel
                )
            }

            // Crops Catalog Destination
            composable(Screen.Crops.route) {
                val cropsViewModel: CropsViewModel = viewModel(factory = container.viewModelFactory)
                CropsScreen(
                    viewModel = cropsViewModel,
                    onNavigateToCropDetail = { cropId ->
                        navController.navigate(SubDestinations.cropDetails(cropId))
                    }
                )
            }

            // History Destination
            composable(Screen.History.route) {
                val historyViewModel: HistoryViewModel = viewModel(factory = container.viewModelFactory)
                HistoryScreen(
                    viewModel = historyViewModel,
                    onNavigateToRecommend = { navigateToTab(Screen.Recommend.route) }
                )
            }

            // Crop Details Destination
            composable(
                route = SubDestinations.CROP_DETAILS_ROUTE,
                arguments = listOf(
                    navArgument("cropId") { type = NavType.IntType }
                )
            ) { backStackEntry ->
                val cropId = backStackEntry.arguments?.getInt("cropId") ?: 0
                val cropDetailsViewModel: CropDetailsViewModel = viewModel(factory = container.viewModelFactory)
                CropDetailsScreen(
                    cropId = cropId,
                    viewModel = cropDetailsViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }

        // Server Settings Bottom Sheet
        if (showServerSettings) {
            ServerConfigBottomSheet(
                baseUrlManager = container.baseUrlManager,
                onDismiss = { showServerSettings = false }
            )
        }
    }
}
