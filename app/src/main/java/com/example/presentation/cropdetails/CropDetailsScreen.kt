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
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Park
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
                title = uiState.crop?.name?.ifBlank { "Crop Profile" } ?: "Crop Profile",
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
                    LoadingView(message = "Loading crop details...")
                }
                uiState.errorMessage != null && uiState.crop == null -> {
                    ErrorCard(
                        message = uiState.errorMessage ?: "Unable to load crop details.",
                        onRetry = { viewModel.loadCropDetails(cropId) }
                    )
                }
                uiState.crop != null -> {
                    val crop = uiState.crop!!
                    val durationStr = crop.growingDuration.ifBlank { crop.growthDuration }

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
                                if (crop.category.isNotBlank()) {
                                    TagBadge(label = crop.category, color = MaterialTheme.colorScheme.primaryContainer)
                                }
                                if (crop.season.isNotBlank()) {
                                    TagBadge(label = crop.season, color = MaterialTheme.colorScheme.secondaryContainer)
                                }
                                if (durationStr.isNotBlank()) {
                                    TagBadge(label = durationStr, color = MaterialTheme.colorScheme.tertiaryContainer)
                                }
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            // Agronomic Overview Card
                            val overviewText = crop.description.ifBlank { crop.generalInformation }
                            if (overviewText.isNotBlank()) {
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
                                            text = overviewText,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            lineHeight = MaterialTheme.typography.bodyMedium.lineHeight
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(20.dp))
                            }

                            // Soil & Nutrient Information Section
                            val hasNpkData = crop.nitrogenRange != null || crop.phosphorusRange != null || crop.potassiumRange != null

                            if (hasNpkData) {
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
                            } else {
                                SectionHeader(
                                    title = "Soil & Acidity Profile",
                                    subtitle = "Preferred soil composition and pH range"
                                )

                                ParameterRow(
                                    icon = Icons.Default.Layers,
                                    label = "Soil Type",
                                    value = crop.soilType.ifBlank { "Not specified" }
                                )

                                ParameterRow(
                                    icon = Icons.Default.Science,
                                    label = "Preferred pH",
                                    value = formatPh(crop.minPh, crop.maxPh, crop.phRange)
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
                                value = formatTemperature(crop.minTemperature, crop.maxTemperature, crop.temperatureRange)
                            )

                            if (crop.phRange != null && hasNpkData) {
                                ParameterRow(
                                    icon = Icons.Default.Science,
                                    label = "Soil pH Level",
                                    value = formatPh(crop.minPh, crop.maxPh, crop.phRange)
                                )
                            }

                            ParameterRow(
                                icon = Icons.Default.WaterDrop,
                                label = "Water Requirement",
                                value = crop.waterRequirement.ifBlank { "Not specified" }
                            )

                            if (crop.humidityRange != null) {
                                ParameterRow(
                                    icon = Icons.Default.WaterDrop,
                                    label = "Relative Humidity",
                                    value = formatRange(crop.humidityRange, "%")
                                )
                            }

                            if (crop.rainfallRange != null) {
                                ParameterRow(
                                    icon = Icons.Default.WaterDrop,
                                    label = "Seasonal Rainfall",
                                    value = formatRange(crop.rainfallRange, "mm")
                                )
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            // Growing Information
                            SectionHeader(
                                title = "Growing Information",
                                subtitle = "Duration and cultivation parameters"
                            )

                            ParameterRow(
                                icon = Icons.Default.CalendarToday,
                                label = "Growing Duration",
                                value = durationStr.ifBlank { "Not specified" }
                            )

                            if (hasNpkData) {
                                ParameterRow(
                                    icon = Icons.Default.Layers,
                                    label = "Soil Type",
                                    value = crop.soilType.ifBlank { "Not specified" }
                                )
                            }

                            // General Information Section
                            if (crop.generalInformation.isNotBlank() && crop.generalInformation != overviewText) {
                                Spacer(modifier = Modifier.height(20.dp))

                                Card(
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text(
                                            text = "General Information",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = crop.generalInformation,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            lineHeight = MaterialTheme.typography.bodyMedium.lineHeight
                                        )
                                    }
                                }
                            }

                            // Fertilizer Information Section
                            Spacer(modifier = Modifier.height(20.dp))

                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = "Fertilizer Information",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = crop.fertilizerInformation.ifBlank { "Fertilizer information not available." },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        lineHeight = MaterialTheme.typography.bodyMedium.lineHeight
                                    )
                                }
                            }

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
                text = if (range != null) "${range.start.toInt()}-${range.endInclusive.toInt()} $unit" else "Not specified",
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

private fun formatTemperature(minTemp: Double?, maxTemp: Double?, range: ClosedFloatingPointRange<Double>?): String {
    val min = minTemp ?: range?.start
    val max = maxTemp ?: range?.endInclusive
    return when {
        min != null && max != null -> if (min == max) "%.1f °C".format(min) else "%.1f - %.1f °C".format(min, max)
        min != null -> "Min %.1f °C".format(min)
        max != null -> "Max %.1f °C".format(max)
        else -> "Not specified"
    }
}

private fun formatPh(minPh: Double?, maxPh: Double?, range: ClosedFloatingPointRange<Double>?): String {
    val min = minPh ?: range?.start
    val max = maxPh ?: range?.endInclusive
    return when {
        min != null && max != null -> if (min == max) "%.1f".format(min) else "%.1f – %.1f".format(min, max)
        min != null -> "Min %.1f".format(min)
        max != null -> "Max %.1f".format(max)
        else -> "Not specified"
    }
}

private fun formatRange(range: ClosedFloatingPointRange<Double>?, unit: String): String {
    return if (range != null) {
        "%.1f - %.1f %s".format(range.start, range.endInclusive, unit)
    } else {
        "Not specified"
    }
}
