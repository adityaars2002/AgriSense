package com.example.presentation.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Grass
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Grass
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Science
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(
    val route: String,
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    object Home : Screen(
        route = "home",
        title = "Home",
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home
    )

    object Recommend : Screen(
        route = "recommend",
        title = "Recommend",
        selectedIcon = Icons.Filled.Science,
        unselectedIcon = Icons.Outlined.Science
    )

    object Disease : Screen(
        route = "disease",
        title = "Disease",
        selectedIcon = Icons.Filled.CameraAlt,
        unselectedIcon = Icons.Outlined.CameraAlt
    )

    object Crops : Screen(
        route = "crops",
        title = "Crops",
        selectedIcon = Icons.Filled.Grass,
        unselectedIcon = Icons.Outlined.Grass
    )

    object History : Screen(
        route = "history",
        title = "History",
        selectedIcon = Icons.Filled.History,
        unselectedIcon = Icons.Outlined.History
    )

    companion object {
        val bottomNavItems = listOf(Home, Recommend, Disease, Crops, History)
    }
}

object SubDestinations {
    const val CROP_DETAILS_ROUTE = "crop_details/{cropId}"
    fun cropDetails(cropId: Int) = "crop_details/$cropId"
}
