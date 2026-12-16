package com.example.hospicemanagement.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.hospicemanagement.viewmodel.PatientViewModel

@Composable
fun LoginScreen(viewModel: PatientViewModel, onSignedIn: () -> Unit, modifier: Modifier = Modifier) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    var signingIn by remember { mutableStateOf(false) }
    Column(modifier = modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Staff sign-in", style = MaterialTheme.typography.headlineMedium)
        Text("Offline sample accounts: admin, doctor, nurse, assistant, reception")
        Text("Offline sample accounts only. This local sign-in is for demonstration and is not production authentication.")
        Text("Use fictional or anonymised records only.")
        OutlinedTextField(username, { username = it }, label = { Text("Username") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(password, { password = it }, label = { Text("Password") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth(), singleLine = true)
        if (error.isNotEmpty()) Text(error, color = MaterialTheme.colorScheme.error)
        Button(enabled = !signingIn, onClick = {
            signingIn = true
            viewModel.signIn(username, password) { success ->
                signingIn = false
                if (success) { error = ""; password = ""; onSignedIn() }
                else error = "Sign-in failed. Check the account details and status."
            }
        }) { Text(if (signingIn) "Signing in..." else "Log in") }
    }
}
