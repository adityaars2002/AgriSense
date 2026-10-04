package com.example.presentation.recommendation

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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.domain.model.SoilRecommendationResult
import com.example.presentation.components.AppTopAppBar
import com.example.presentation.components.ConfidenceIndicator
import com.example.presentation.components.ErrorCard
import com.example.presentation.components.InputField
import com.example.presentation.components.LoadingView
import com.example.presentation.components.PrimaryButton
import com.example.presentation.components.SecondaryButton
import com.example.presentation.components.SectionHeader
import com.example.ui.theme.AgriGreenPrimary

@Composable
fun CropRecommendationScreen(
    viewModel: CropRecommendationViewModel,
    onNavigateToCropDetail: (Int) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            AppTopAppBar(
                title = "Crop Recommendation"
            )
        },
        modifier = modifier.testTag("crop_recommendation_screen")
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
        ) {
            if (uiState.result != null) {
                // Success Result View
                RecommendationResultContent(
                    result = uiState.result!!,
                    onReset = { viewModel.resetResult() },
                    onViewDetails = { cropId -> onNavigateToCropDetail(cropId) },
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .padding(20.dp)
                )
            } else {
                // Form View
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                ) {
                    // Header Card
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .background(MaterialTheme.colorScheme.primary, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Science,
                                    contentDescription = null,
                                    tint = Color.White
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "AI Crop Suitability Analysis",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = "Predict optimal crops from soil nutrients and climate factors.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Quick Sample Button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Fill Sample Presets:",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { viewModel.loadSampleData(0) },
                                modifier = Modifier.testTag("btn_sample_rice")
                            ) {
                                Text("Rice (Loamy)", style = MaterialTheme.typography.labelSmall)
                            }
                            OutlinedButton(
                                onClick = { viewModel.loadSampleData(1) },
                                modifier = Modifier.testTag("btn_sample_maize")
                            ) {
                                Text("Maize", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Soil Parameters Group
                    SectionHeader(
                        title = "Soil Parameters (NPK)",
                        subtitle = "Nutrient concentration in mg/kg"
                    )

                    InputField(
                        value = uiState.nitrogen,
                        onValueChange = viewModel::onNitrogenChange,
                        label = "Nitrogen (N)",
                        hint = "e.g. 90",
                        supportingText = "Ratio of Nitrogen content in soil (0 - 250 mg/kg)",
                        errorMessage = uiState.nitrogenError,
                        unitSuffix = "mg/kg",
                        testTag = "input_nitrogen"
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    InputField(
                        value = uiState.phosphorus,
                        onValueChange = viewModel::onPhosphorusChange,
                        label = "Phosphorus (P)",
                        hint = "e.g. 42",
                        supportingText = "Ratio of Phosphorus content in soil (0 - 250 mg/kg)",
                        errorMessage = uiState.phosphorusError,
                        unitSuffix = "mg/kg",
                        testTag = "input_phosphorus"
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    InputField(
                        value = uiState.potassium,
                        onValueChange = viewModel::onPotassiumChange,
                        label = "Potassium (K)",
                        hint = "e.g. 43",
                        supportingText = "Ratio of Potassium content in soil (0 - 300 mg/kg)",
                        errorMessage = uiState.potassiumError,
                        unitSuffix = "mg/kg",
                        testTag = "input_potassium"
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // Environmental Parameters Group
                    SectionHeader(
                        title = "Environmental & Climate Parameters",
                        subtitle = "Ambient weather and soil acidity"
                    )

                    InputField(
                        value = uiState.temperature,
                        onValueChange = viewModel::onTemperatureChange,
                        label = "Temperature",
                        hint = "e.g. 20.8",
                        supportingText = "Ambient temperature (-10°C to 60°C)",
                        errorMessage = uiState.temperatureError,
                        unitSuffix = "°C",
                        testTag = "input_temperature"
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    InputField(
                        value = uiState.humidity,
                        onValueChange = viewModel::onHumidityChange,
                        label = "Relative Humidity",
                        hint = "e.g. 82.0",
                        supportingText = "Atmospheric relative humidity (0% - 100%)",
                        errorMessage = uiState.humidityError,
                        unitSuffix = "%",
                        testTag = "input_humidity"
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    InputField(
                        value = uiState.ph,
                        onValueChange = viewModel::onPhChange,
                        label = "Soil pH Level",
                        hint = "e.g. 6.5",
                        supportingText = "Soil acidity / alkalinity scale (0.0 - 14.0)",
                        errorMessage = uiState.phError,
                        unitSuffix = "pH",
                        testTag = "input_ph"
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    InputField(
                        value = uiState.rainfall,
                        onValueChange = viewModel::onRainfallChange,
                        label = "Rainfall",
                        hint = "e.g. 202.9",
                        supportingText = "Seasonal rainfall in millimeters (0 - 1000 mm)",
                        errorMessage = uiState.rainfallError,
                        unitSuffix = "mm",
                        imeAction = ImeAction.Done,
                        onImeAction = viewModel::submitRecommendation,
                        testTag = "input_rainfall"
                    )

                    if (uiState.apiError != null) {
                        Spacer(modifier = Modifier.height(16.dp))
                        ErrorCard(
                            message = uiState.apiError!!,
                            onRetry = viewModel::submitRecommendation
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    PrimaryButton(
                        text = "Get Recommendation",
                        onClick = viewModel::submitRecommendation,
                        isLoading = uiState.isLoading,
                        leadingIcon = Icons.Default.AutoAwesome,
                        testTag = "btn_get_recommendation"
                    )

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
private fun RecommendationResultContent(
    result: SoilRecommendationResult,
    onReset: () -> Unit,
    onViewDetails: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            shape = CircleShape,
            modifier = Modifier.size(80.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.Eco,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(44.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Optimal Crop Identified",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = result.recommendedCrop,
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )

        if (result.confidence != null) {
            Spacer(modifier = Modifier.height(8.dp))
            ConfidenceIndicator(score = result.confidence)
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Crop Summary Card
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "Recommendation Analysis",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = result.message ?: "${result.recommendedCrop} is strongly recommended based on your specified NPK soil balance and climate profile for maximizing yield potential.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (result.cropDetails != null) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Season: ${result.cropDetails.season} · Duration: ${result.cropDetails.growthDuration}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        if (result.recommendations.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))

            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Top Recommendations",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    result.recommendations.forEachIndexed { index, item ->
                        val scorePercentage = "%.2f%%".format((item.score * 100).coerceIn(0.0, 100.0))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    color = if (index == 0) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                                            else MaterialTheme.colorScheme.surfaceVariant,
                                    shape = CircleShape,
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "#${item.rank}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (index == 0) MaterialTheme.colorScheme.primary
                                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = item.cropName,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = if (index == 0) FontWeight.Bold else FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    item.cropDetails?.scientificName?.takeIf { it.isNotBlank() }?.let { sciName ->
                                        Text(
                                            text = sciName,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }

                            Text(
                                text = scorePercentage,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (index == 0) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        if (index < result.recommendations.lastIndex) {
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (result.cropId != null) {
            PrimaryButton(
                text = "View Full Crop Profile",
                onClick = { onViewDetails(result.cropId) },
                leadingIcon = Icons.AutoMirrored.Filled.ArrowForward,
                testTag = "btn_view_crop_details"
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        SecondaryButton(
            text = "Calculate Another Recommendation",
            onClick = onReset,
            leadingIcon = Icons.Default.Refresh,
            testTag = "btn_new_recommendation"
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Disclaimer
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.outline,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Model Prediction: This recommendation is generated using machine learning agronomic models. Farmers should consider local microclimates and verify with regional agricultural extension services.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
