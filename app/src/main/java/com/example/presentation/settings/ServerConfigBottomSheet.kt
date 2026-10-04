package com.example.presentation.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.remote.api.ApiBaseUrlManager
import com.example.presentation.components.InputField
import com.example.presentation.components.PrimaryButton
import com.example.presentation.components.SecondaryButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServerConfigBottomSheet(
    baseUrlManager: ApiBaseUrlManager,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currentUrl by baseUrlManager.currentBaseUrl.collectAsState()
    var customUrlInput by remember { mutableStateOf(if (baseUrlManager.isCustomUrl()) currentUrl else "") }
    var selectedPreset by remember {
        mutableStateOf(
            when (currentUrl) {
                ApiBaseUrlManager.PRESET_PRODUCTION -> "production"
                ApiBaseUrlManager.PRESET_EMULATOR -> "emulator"
                else -> "custom"
            }
        )
    }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = modifier.testTag("server_config_bottom_sheet")
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 24.dp, vertical = 12.dp)
                .fillMaxWidth()
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Dns,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Backend Server Environment",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Switch between deployed cloud backend and local Django development server without reinstalling.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Option 1: Production (Render)
            ServerOptionRow(
                title = "Production Backend (Render)",
                subtitle = ApiBaseUrlManager.PRESET_PRODUCTION,
                selected = selectedPreset == "production",
                onClick = {
                    selectedPreset = "production"
                    baseUrlManager.setBaseUrl(ApiBaseUrlManager.PRESET_PRODUCTION)
                }
            )

            // Option 2: Local Emulator (10.0.2.2:8000)
            ServerOptionRow(
                title = "Local Emulator (Django)",
                subtitle = ApiBaseUrlManager.PRESET_EMULATOR,
                selected = selectedPreset == "emulator",
                onClick = {
                    selectedPreset = "emulator"
                    baseUrlManager.setBaseUrl(ApiBaseUrlManager.PRESET_EMULATOR)
                }
            )

            // Option 3: Custom IP / LAN
            ServerOptionRow(
                title = "Custom LAN / Wi-Fi IP",
                subtitle = "e.g. http://192.168.1.50:8000/",
                selected = selectedPreset == "custom",
                onClick = {
                    selectedPreset = "custom"
                }
            )

            if (selectedPreset == "custom") {
                Spacer(modifier = Modifier.height(8.dp))
                InputField(
                    value = customUrlInput,
                    onValueChange = { customUrlInput = it },
                    label = "Custom Server URL",
                    hint = "http://192.168.1.x:8000/",
                    testTag = "custom_url_input"
                )
                Spacer(modifier = Modifier.height(10.dp))
                PrimaryButton(
                    text = "Apply Custom URL",
                    onClick = {
                        if (customUrlInput.isNotBlank()) {
                            baseUrlManager.setBaseUrl(customUrlInput)
                        }
                    },
                    testTag = "apply_custom_url_button"
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            SecondaryButton(
                text = "Close",
                onClick = onDismiss,
                testTag = "close_server_config_button"
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun ServerOptionRow(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f) else MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(
                selected = selected,
                onClick = onClick
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
