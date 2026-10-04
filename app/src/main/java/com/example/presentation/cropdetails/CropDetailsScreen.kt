package com.example.presentation.cropdetails

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.domain.model.Crop
import com.example.presentation.components.AppTopAppBar
import com.example.presentation.components.ErrorCard
import com.example.presentation.components.LoadingView
import com.example.presentation.components.SectionHeader

@Composable
fun CropDetailsScreen(
    cropId: Int,
    viewModel: CropDetailsViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(cropId) {
        viewModel.loadCropDetails(cropId)
    }

    val uiState by viewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            AppTopAppBar(
                title = uiState.crop?.name ?: "Crop Profile",
                canNavigateBack = true,
                onNavigateBack = onNavigateBack
            )
        },
        modifier = modifier.testTag("crop_details_screen")
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
        ) {
            when {
                uiState.isLoading -> {
                    LoadingView(message = "Loading crop profile...")
                }
                uiState.errorMessage != null && uiState.crop == null -> {
                    ErrorCard(
                        message = uiState.errorMessage!!,
                        onRetry = { viewModel.loadCropDetails(cropId) }
                    )
                }
                uiState.crop != null -> {
                    val crop = uiState.crop!!
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(scrollState)
                    ) {
                        // Image Banner
                        if (!crop.imageUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = crop.imageUrl,
                                contentDescription = crop.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(220.dp)
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(140.dp)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Eco,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(64.dp)
                                )
                            }
                        }

                        Column(modifier = Modifier.padding(20.dp)) {
                            // Title & Scientific Name
                            Text(
                                text = crop.name,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            if (crop.scientificName.isNotBlank()) {
                                Text(
                                    text = crop.scientificName,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Badges Row
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                TagBadge(label = crop.category, color = MaterialTheme.colorScheme.primaryContainer)
                                TagBadge(label = crop.season, color = MaterialTheme.colorScheme.secondaryContainer)
                                TagBadge(label = crop.growthDuration, color = MaterialTheme.colorScheme.tertiaryContainer)
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            // Description Card
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = "Agronomic Overview",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = crop.description,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        lineHeight = MaterialTheme.typography.bodyMedium.lineHeight
                                    )
                                    if (crop.soilType.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Text(
                                            text = "Preferred Soil Type: ${crop.soilType}",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            // Optimal NPK Soil Nutrients
                            SectionHeader(
                                title = "Ideal Soil Nutrient Profile",
                                subtitle = "Target N-P-K concentration ranges"
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                NutrientBox(
                                    symbol = "N",
                                    title = "Nitrogen",
                                    range = crop.nitrogenRange,
                                    unit = "mg/kg",
                                    modifier = Modifier.weight(1f)
                                )
                                NutrientBox(
                                    symbol = "P",
                                    title = "Phosphorus",
                                    range = crop.phosphorusRange,
                                    unit = "mg/kg",
                                    modifier = Modifier.weight(1f)
                                )
                                NutrientBox(
                                    symbol = "K",
                                    title = "Potassium",
                                    range = crop.potassiumRange,
                                    unit = "mg/kg",
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            // Environmental & Growth Conditions
                            SectionHeader(
                                title = "Climate & Environmental Profile",
                                subtitle = "Recommended growth atmosphere"
                            )

                            ParameterRow(
                                icon = Icons.Default.Thermostat,
                                label = "Temperature",
                                value = formatRange(crop.temperatureRange, "°C")
                            )

                            ParameterRow(
                                icon = Icons.Default.WaterDrop,
                                label = "Relative Humidity",
                                value = formatRange(crop.humidityRange, "%")
                            )

                            ParameterRow(
                                icon = Icons.Default.Science,
                                label = "Soil pH Level",
                                value = formatRange(crop.phRange, "pH")
                            )

                            ParameterRow(
                                icon = Icons.Default.WaterDrop,
                                label = "Seasonal Rainfall",
                                value = formatRange(crop.rainfallRange, "mm")
                            )

                            Spacer(modifier = Modifier.height(32.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TagBadge(
    label: String,
    color: androidx.compose.ui.graphics.Color
) {
    if (label.isNotBlank()) {
        Surface(
            color = color,
            shape = RoundedCornerShape(8.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
            )
        }
    }
}

@Composable
private fun NutrientBox(
    symbol: String,
    title: String,
    range: ClosedFloatingPointRange<Double>?,
    unit: String,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = CircleShape,
                modifier = Modifier.size(32.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = symbol,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (range != null) "${range.start.toInt()}-${range.endInclusive.toInt()} $unit" else "Adaptive",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun ParameterRow(
    icon: ImageVector,
    label: String,
    value: String
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

private fun formatRange(range: ClosedFloatingPointRange<Double>?, unit: String): String {
    return if (range != null) {
        "%.1f - %.1f %s".format(range.start, range.endInclusive, unit)
    } else {
        "Adaptive"
    }
}
