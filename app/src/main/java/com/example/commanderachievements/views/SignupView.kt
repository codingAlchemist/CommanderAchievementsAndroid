@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.commanderachievements.views

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.commanderachievements.components.DragonBackgroundBox
import com.example.commanderachievements.ui.theme.CommanderAchievementsTheme

@Composable
fun SignUpView(
    onClose: () -> Unit = {},
    onSignUpSuccess: () -> Unit = {}
) {
    var playerName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var discordUsername by remember { mutableStateOf("") }
    var deckSelection by remember { mutableStateOf("") }
    var commander by remember { mutableStateOf("") }
    var isPasswordVisible by remember { mutableStateOf(false) }
    var isSigningUp by remember { mutableStateOf(false) }
    var alertMessage by remember { mutableStateOf<String?>(null) }

    SignUpContent(
        playerName = playerName,
        onPlayerNameChange = { playerName = it },
        email = email,
        onEmailChange = { email = it },
        password = password,
        onPasswordChange = { password = it },
        confirmPassword = confirmPassword,
        onConfirmPasswordChange = { confirmPassword = it },
        discordUsername = discordUsername,
        onDiscordUsernameChange = { discordUsername = it },
        deckSelection = deckSelection,
        onDeckSelectionChange = { deckSelection = it },
        commander = commander,
        onCommanderChange = { commander = it },
        isPasswordVisible = isPasswordVisible,
        onTogglePasswordVisibility = { isPasswordVisible = !isPasswordVisible },
        isSigningUp = isSigningUp,
        alertMessage = alertMessage,
        onSignUpClick = {
            if (password != confirmPassword) {
                alertMessage = "Passwords do not match"
            } else {
                alertMessage = null
                isSigningUp = true
                // Trigger sign up logic
            }
        },
        onClose = onClose
    )
}

@Composable
fun SignUpContent(
    playerName: String,
    onPlayerNameChange: (String) -> Unit,
    email: String,
    onEmailChange: (String) -> Unit,
    password: String,
    onPasswordChange: (String) -> Unit,
    confirmPassword: String,
    onConfirmPasswordChange: (String) -> Unit,
    discordUsername: String,
    onDiscordUsernameChange: (String) -> Unit,
    deckSelection: String,
    onDeckSelectionChange: (String) -> Unit,
    commander: String,
    onCommanderChange: (String) -> Unit,
    isPasswordVisible: Boolean,
    onTogglePasswordVisibility: () -> Unit,
    isSigningUp: Boolean,
    alertMessage: String?,
    onSignUpClick: () -> Unit,
    onClose: () -> Unit
) {
    DragonBackgroundBox {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = { Text("Sign Up") },
                    navigationIcon = {
                        IconButton(onClick = onClose) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close"
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent
                    )
                )
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Create an account",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                OutlinedTextField(
                    value = playerName,
                    onValueChange = onPlayerNameChange,
                    label = { Text("Full name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words)
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = onEmailChange,
                    label = { Text("Email") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        capitalization = KeyboardCapitalization.None
                    )
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = onPasswordChange,
                    label = { Text("Password") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        capitalization = KeyboardCapitalization.None
                    ),
                    trailingIcon = {
                        IconButton(onClick = onTogglePasswordVisibility) {
                            Icon(
                                imageVector = if (isPasswordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = if (isPasswordVisible) "Hide password" else "Show password"
                            )
                        }
                    }
                )

                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = onConfirmPasswordChange,
                    label = { Text("Confirm password") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        capitalization = KeyboardCapitalization.None
                    )
                )

                OutlinedTextField(
                    value = discordUsername,
                    onValueChange = onDiscordUsernameChange,
                    label = { Text("Discord username") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.None)
                )

                OutlinedTextField(
                    value = deckSelection,
                    onValueChange = onDeckSelectionChange,
                    label = { Text("Deck selection") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = commander,
                    onValueChange = onCommanderChange,
                    label = { Text("Commander") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                if (!alertMessage.isNullOrEmpty()) {
                    Text(
                        text = alertMessage,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Button(
                    onClick = onSignUpClick,
                    enabled = !isSigningUp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (isSigningUp) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Sign Up")
                    }
                }

                Spacer(modifier = Modifier.weight(1f, fill = false))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SignUpViewPreview() {
    CommanderAchievementsTheme {
        SignUpContent(
            playerName = "",
            onPlayerNameChange = {},
            email = "",
            onEmailChange = {},
            password = "",
            onPasswordChange = {},
            confirmPassword = "",
            onConfirmPasswordChange = {},
            discordUsername = "",
            onDiscordUsernameChange = {},
            deckSelection = "",
            onDeckSelectionChange = {},
            commander = "",
            onCommanderChange = {},
            isPasswordVisible = false,
            onTogglePasswordVisibility = {},
            isSigningUp = false,
            alertMessage = null,
            onSignUpClick = {},
            onClose = {}
        )
    }
}
