package com.nuvio.app.features.citadel

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

private val VISION_PROVIDERS = listOf(
    "auto" to "Auto",
    "workers_ai" to "Workers AI (Free)",
    "gemini" to "Gemini",
    "groq" to "Groq",
    "openai_compat" to "OpenAI-Compat",
)

internal fun LazyListScope.citadelSettingsContent() {
    item(key = "citadel_settings_body") {
        CitadelSettingsBody()
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CitadelSettingsBody() {
    CitadelSettingsRepository.ensureLoaded()
    val settings by CitadelSettingsRepository.state.collectAsState()
    val scope = rememberCoroutineScope()

    var testing by remember { mutableStateOf(false) }
    var testStatus by remember { mutableStateOf<String?>(null) }
    var testOk by remember { mutableStateOf<Boolean?>(null) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            text = "Powers Vision LLM X-Ray on pause (with live Android PixelCopy frame capture), rich Actor awards/stats, and the Worked With co-star graph via your shared Citadel Cloudflare Worker.",
            color = Color(0xFFA1A1AA),
            fontSize = 13.sp,
        )

        // Switches
        SurfaceRow(
            title = "Enable X-Ray on Pause",
            subtitle = "Shows the X-Ray button & overlay on movies and series (disabled on Live TV).",
            checked = settings.xrayEnabled,
            onCheckedChange = { checked ->
                CitadelSettingsRepository.update { it.copy(xrayEnabled = checked) }
            },
        )
        SurfaceRow(
            title = "Auto-Scan Frame When Paused",
            subtitle = "Automatically captures the paused frame and runs Vision AI.",
            checked = settings.autoXRayOnPause,
            onCheckedChange = { checked ->
                CitadelSettingsRepository.update { it.copy(autoXRayOnPause = checked) }
            },
        )

        OutlinedTextField(
            value = settings.workerUrl,
            onValueChange = { value ->
                CitadelSettingsRepository.update { it.copy(workerUrl = value) }
            },
            label = { Text("Cloudflare Worker URL") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )

        OutlinedTextField(
            value = settings.tmdbApiKey,
            onValueChange = { value ->
                CitadelSettingsRepository.update { it.copy(tmdbApiKey = value) }
            },
            label = { Text("TMDB API Key (optional override)") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
        )

        Text(
            text = "Vision AI Provider",
            color = Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            VISION_PROVIDERS.forEach { (id, label) ->
                val selected = settings.visionProvider == id
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(
                            if (selected) MaterialTheme.colorScheme.primary
                            else Color.White.copy(alpha = 0.08f),
                        )
                        .border(
                            1.dp,
                            if (selected) Color.Transparent else Color.White.copy(alpha = 0.14f),
                            RoundedCornerShape(50),
                        )
                        .clickable {
                            CitadelSettingsRepository.update { it.copy(visionProvider = id) }
                        }
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                ) {
                    Text(
                        text = label,
                        color = if (selected) Color(0xFF09090B) else Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }

        OutlinedTextField(
            value = settings.geminiApiKey,
            onValueChange = { value ->
                CitadelSettingsRepository.update { it.copy(geminiApiKey = value) }
            },
            label = { Text("Google Gemini API Key (optional BYOK)") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
        )

        OutlinedTextField(
            value = settings.groqApiKey,
            onValueChange = { value ->
                CitadelSettingsRepository.update { it.copy(groqApiKey = value) }
            },
            label = { Text("Groq API Key (optional BYOK)") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
        )

        OutlinedTextField(
            value = settings.customAiBaseUrl,
            onValueChange = { value ->
                CitadelSettingsRepository.update { it.copy(customAiBaseUrl = value) }
            },
            label = { Text("Custom OpenAI-Compatible Base URL (optional)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = settings.customAiApiKey,
                onValueChange = { value ->
                    CitadelSettingsRepository.update { it.copy(customAiApiKey = value) }
                },
                label = { Text("Custom Key") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
                value = settings.customAiModel,
                onValueChange = { value ->
                    CitadelSettingsRepository.update { it.copy(customAiModel = value) }
                },
                label = { Text("Model") },
                singleLine = true,
                modifier = Modifier.weight(1f),
            )
        }

        Button(
            enabled = !testing,
            onClick = {
                testing = true
                testStatus = null
                testOk = null
                scope.launch {
                    CitadelApiClient.testVisionAi()
                        .onSuccess { resp ->
                            testOk = resp.ok
                            testStatus = if (resp.ok) {
                                "Verified — ${resp.provider} (${resp.model ?: "ready"})"
                            } else {
                                "Failed (${resp.provider}): ${resp.error ?: "Unknown error"}"
                            }
                        }
                        .onFailure { err ->
                            testOk = false
                            testStatus = "Error: ${err.message ?: "Request failed"}"
                        }
                    testing = false
                }
            },
            modifier = Modifier.fillMaxWidth(),
        ) {
            if (testing) {
                CircularProgressIndicator(
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(8.dp))
            }
            Text("Test Vision AI Connection")
        }

        if (!testStatus.isNullOrBlank()) {
            Text(
                text = testStatus.orEmpty(),
                color = if (testOk == true) Color(0xFF6EE7B7) else Color(0xFFFCA5A5),
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
            )
        }

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun SurfaceRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.06f))
            .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = Color(0xFFA1A1AA), fontSize = 11.sp)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
