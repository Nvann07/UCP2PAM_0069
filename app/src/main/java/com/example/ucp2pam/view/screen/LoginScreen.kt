package com.example.ucp2pam.view.screen



import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.view.Alignment
import androidx.compose.view.Modifier
import androidx.compose.view.text.font.FontWeight
import androidx.compose.view.text.input.KeyboardType
import androidx.compose.view.text.input.PasswordVisualTransformation
import androidx.compose.view.text.input.VisualTransformation
import androidx.compose.view.unit.dp
import com.example.ucp2pam.view.state.UiState
import com.example.ucp2pam.view.viewmodel.AuthViewModel

@Composable
fun LoginScreen(
    vm: AuthViewModel,
    onLoginSuccess: () -> Unit,
    onNavigateRegister: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    val state by vm.loginState.collectAsState()

    LaunchedEffect(state) {
        if (state is UiState.Success) {
            vm.resetLogin()
            onLoginSuccess()
        }
    }
    // Bersihkan sisa state saat layar dibuka
    LaunchedEffect(Unit) { vm.resetLogin() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("TernakKU", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
        Text("Masuk untuk mengelola ternak", style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(32.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            singleLine = true,
            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            trailingIcon = {
                IconButton(onClick = { showPassword = !showPassword }) {
                    Icon(
                        if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        contentDescription = "Tampilkan password"
                    )
                }
            },
            modifier = Modifier.fillMaxWidth()
        )

        if (state is UiState.Error) {
            Spacer(Modifier.height(8.dp))
            Text(
                (state as UiState.Error).message,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(Modifier.height(20.dp))
        Button(
            onClick = { vm.login(email, password) },
            enabled = state !is UiState.Loading,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            if (state is UiState.Loading) {
                CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
            } else {
                Text("Login")
            }
        }
        TextButton(onClick = onNavigateRegister) {
            Text("Belum punya akun? Daftar")
        }
    }
}
