 @file:OptIn(ExperimentalMaterial3Api::class)

package com.example.commanderachievements.views

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.commanderachievements.api.NetworkResult
import com.example.commanderachievements.api.requests.LoginRequest
import com.example.commanderachievements.components.DragonBackgroundBox
import com.example.commanderachievements.models.Player
import com.example.commanderachievements.ui.theme.CommanderAchievementsTheme
import com.example.commanderachievements.viewmodels.LoginViewModel

@Composable
fun LoginView(
    viewModel: LoginViewModel = hiltViewModel(),
    onLoginSuccess: () -> Unit = {}
) {
    val loginResponse by viewModel.loginResponse.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    LoginContent(
        loginResponse = loginResponse,
        isLoading = isLoading,
        onLoginClick = { identifier, password ->
            viewModel.login(LoginRequest(identifier, password))
        },
        onLoginSuccess = onLoginSuccess
    )
}

@Composable
fun LoginContent(
    loginResponse: NetworkResult<Player>?,
    isLoading: Boolean,
    onLoginClick: (String, String) -> Unit,
    onLoginSuccess: () -> Unit
) {
    var identifier by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isPasswordVisible by remember { mutableStateOf(false) }
    var showSignUp by remember { mutableStateOf(false) }
    var showAlert by remember { mutableStateOf(false) }

    LaunchedEffect(loginResponse) {
        if (loginResponse is NetworkResult.Success) {
            onLoginSuccess()
        } else if (loginResponse is NetworkResult.Error) {
            showAlert = true
        }
    }

    DragonBackgroundBox {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                border = BorderStroke(1.dp, Color.Gray.copy(alpha = 0.25f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Login",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold
                    )

                    OutlinedTextField(
                        value = identifier,
                        onValueChange = { identifier = it },
                        label = { Text("Email or Username") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password") },
                        singleLine = true,
                        visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        trailingIcon = {
                            IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                                Icon(
                                    imageVector = if (isPasswordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                    contentDescription = if (isPasswordVisible) "Hide password" else "Show password"
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (loginResponse is NetworkResult.Error) {
                        Text(
                            text = loginResponse.message ?: "Login failed",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    } else {
                        Text(
                            text = loginResponse?.message ?: "Login failed",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    if (isLoading) {
                        CircularProgressIndicator()
                    }

                    Button(
                        onClick = { onLoginClick(identifier, password) },
                        enabled = !isLoading && identifier.isNotBlank() && password.isNotBlank(),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Login")
                    }

                    OutlinedButton(
                        onClick = { showSignUp = true },
                        enabled = !isLoading,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Sign Up")
                    }
                }
            }
        }

        if (showSignUp) {
            ModalBottomSheet(
                onDismissRequest = { showSignUp = false }
            ) {
                SignUpView(
                    onClose = { showSignUp = false },
                    onSignUpSuccess = { showSignUp = false }
                )
            }
        }

        if (showAlert && loginResponse is NetworkResult.Error) {
            AlertDialog(
                onDismissRequest = { showAlert = false },
                title = { Text("Login Failed") },
                text = { Text(loginResponse.message ?: "Unknown error occurred.") },
                confirmButton = {
                    TextButton(onClick = { showAlert = false }) {
                        Text("OK")
                    }
                }
            )
        }
    }
}

@Preview(showBackground = true, device = Devices.NEXUS_6)
@Composable
fun LoginPreview() {
    CommanderAchievementsTheme {
        LoginContent(
            loginResponse = null,
            isLoading = false,
            onLoginClick = { _, _ -> },
            onLoginSuccess = {}
        )
    }
}
