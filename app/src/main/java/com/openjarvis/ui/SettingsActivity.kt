package com.openjarvis.ui

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.openjarvis.llm.UniversalAdapter
import com.openjarvis.ui.theme.OpenJarvisTheme
import com.openjarvis.ui.theme.VoidColor
import kotlinx.coroutines.launch

class SettingsActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            OpenJarvisTheme {
                val context = LocalContext.current
                val adapter = remember { UniversalAdapter(context) }
                val scope = rememberCoroutineScope()

                var selectedProvider by remember { mutableStateOf(adapter.getProviderName()) }
                var apiKey by remember { mutableStateOf(adapter.getApiKey()) }
                var model by remember { mutableStateOf(adapter.getModel().ifBlank { UniversalAdapter.getDefaultModel(selectedProvider) }) }
                var baseUrl by remember { mutableStateOf(adapter.getBaseUrl()) }
                var passwordVisible by remember { mutableStateOf(false) }
                var testStatus by remember { mutableStateOf<String?>(null) }
                var isTesting by remember { mutableStateOf(false) }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            TextButton(onClick = { finish() }) {
                                Text("← Back", color = VoidColor.Violet, fontSize = 16.sp)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Settings",
                                style = MaterialTheme.typography.headlineMedium,
                                color = VoidColor.Violet
                            )
                        }

                        Divider(color = VoidColor.BorderSubtle)

                        Text(
                            "TAP TO SELECT AI PROVIDER",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = VoidColor.TextSecondary
                        )

                        val providers = listOf(
                            "Groq" to "llama-3.1-70b-versatile",
                            "Google Gemini" to "gemini-1.5-flash",
                            "OpenRouter" to "meta-llama/llama-3-8b-instruct:free",
                            "Anthropic Claude" to "claude-haiku-4-20250514",
                            "OpenAI" to "gpt-4o-mini",
                            "Ollama (Local)" to "llama3",
                            "Custom" to "gpt-4o-mini"
                        )

                        providers.forEach { (name, defaultModel) ->
                            val isSelected = selectedProvider.equals(name, ignoreCase = true)
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selectedProvider = name
                                        model = defaultModel
                                        testStatus = null
                                    },
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) VoidColor.Void800 else VoidColor.Void900
                                ),
                                border = if (isSelected) BorderStroke(2.dp, VoidColor.Violet) else BorderStroke(1.dp, VoidColor.BorderSubtle)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            name,
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isSelected) VoidColor.Violet else VoidColor.TextPrimary
                                        )
                                        Text(
                                            defaultModel,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = VoidColor.TextSecondary
                                        )
                                    }
                                    if (isSelected) {
                                        Text(
                                            "✓ Selected",
                                            color = VoidColor.Violet,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp
                                        )
                                    }
                                }
                            }
                        }

                        Divider(color = VoidColor.BorderSubtle)

                        Text(
                            "CONFIGURATION: $selectedProvider",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = VoidColor.TextSecondary
                        )

                        if (selectedProvider == "Ollama (Local)" || selectedProvider == "Custom") {
                            OutlinedTextField(
                                value = baseUrl,
                                onValueChange = { baseUrl = it },
                                label = { Text("Base URL (e.g. http://10.0.2.2:11434)") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                        }

                        OutlinedTextField(
                            value = apiKey,
                            onValueChange = { apiKey = it },
                            label = { Text("API Key") },
                            placeholder = { Text("Paste your $selectedProvider API key here") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            trailingIcon = {
                                TextButton(onClick = { passwordVisible = !passwordVisible }) {
                                    Text(if (passwordVisible) "Hide" else "Show", fontSize = 12.sp)
                                }
                            }
                        )

                        OutlinedTextField(
                            value = model,
                            onValueChange = { model = it },
                            label = { Text("Model Name") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        if (testStatus != null) {
                            Text(
                                text = testStatus ?: "",
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (testStatus?.startsWith("Success") == true) VoidColor.Green else MaterialTheme.colorScheme.error
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Button(
                                onClick = {
                                    adapter.saveSettings(selectedProvider, baseUrl, apiKey.trim(), model.trim())
                                    Toast.makeText(context, "Saved settings for $selectedProvider", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = VoidColor.Violet)
                            ) {
                                Text("Save Settings")
                            }

                            OutlinedButton(
                                onClick = {
                                    adapter.saveSettings(selectedProvider, baseUrl, apiKey.trim(), model.trim())
                                    isTesting = true
                                    testStatus = "Testing connection to $selectedProvider..."
                                    scope.launch {
                                        try {
                                            val result = adapter.testConnection()
                                            result.fold(
                                                onSuccess = { latency ->
                                                    testStatus = "Success! Latency: ${latency}ms"
                                                    Toast.makeText(context, "Connection successful (${latency}ms)!", Toast.LENGTH_SHORT).show()
                                                },
                                                onFailure = { error ->
                                                    testStatus = "Failed: ${error.message ?: "Unknown error"}"
                                                    Toast.makeText(context, "Connection failed: ${error.message}", Toast.LENGTH_LONG).show()
                                                }
                                            )
                                        } catch (e: Exception) {
                                            testStatus = "Error: ${e.message}"
                                        } finally {
                                            isTesting = false
                                        }
                                    }
                                },
                                enabled = !isTesting && apiKey.isNotBlank(),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(if (isTesting) "Testing..." else "Test Connection")
                            }
                        }

                        Spacer(modifier = Modifier.height(32.dp))
                    }
                }
            }
        }
    }
}
