package com.example.hospicemanagement.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.hospicemanagement.data.StaffAccount
import com.example.hospicemanagement.util.UserRole
import com.example.hospicemanagement.viewmodel.PatientViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun StaffAccountsScreen(role: UserRole, viewModel: PatientViewModel, onBack: () -> Unit) {
    if (role != UserRole.ADMIN) {
        Scaffold { padding -> Column(Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            Text("Access denied. Only an administrator can manage staff accounts.")
            OutlinedButton(onClick = onBack) { Text("Back") }
        } }
        return
    }
    val accounts by viewModel.staffAccounts.collectAsState()
    var editing by remember { mutableStateOf<StaffAccount?>(null) }
    var staffId by remember { mutableStateOf("") }; var name by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }; var password by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf(UserRole.NURSE) }; var menuExpanded by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }; var saving by remember { mutableStateOf(false) }
    fun clearForm() { editing = null; staffId = ""; name = ""; username = ""; password = ""; selectedRole = UserRole.NURSE }

    Scaffold { padding ->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Staff accounts", style = MaterialTheme.typography.headlineMedium)
            Text("Role: ADMIN")
            Text("Use fictional account details. Passwords are stored as salted hashes.")
            OutlinedButton(onClick = onBack) { Text("Back to patients") }
            Text(if (editing == null) "Add staff account" else "Edit staff account", style = MaterialTheme.typography.titleLarge)
            OutlinedTextField(staffId, { staffId = it }, label = { Text("Staff ID") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(name, { name = it }, label = { Text("Staff name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(username, { username = it }, label = { Text("Username or email") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(password, { password = it }, label = { Text(if (editing == null) "Password (at least 8 characters)" else "New password (optional)") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth(), singleLine = true)
            Box {
                OutlinedButton(onClick = { menuExpanded = true }) { Text("Role: ${selectedRole.name.replace('_', ' ')}") }
                DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                    UserRole.values().forEach { option -> DropdownMenuItem(text = { Text(option.name.replace('_', ' ')) }, onClick = { selectedRole = option; menuExpanded = false }) }
                }
            }
            Button(enabled = !saving, onClick = {
                saving = true
                val callback: (Boolean, String) -> Unit = { saved, result -> saving = false; message = result; if (saved) clearForm() }
                val account = editing
                if (account == null) viewModel.addStaffAccount(staffId, name, username, password, selectedRole, callback)
                else viewModel.updateStaffAccount(account, staffId, name, username, password, selectedRole, callback)
            }, modifier = Modifier.fillMaxWidth()) { Text(if (saving) "Saving..." else if (editing == null) "Add account" else "Save changes") }
            if (editing != null) OutlinedButton(onClick = { clearForm(); message = "Editing cancelled." }) { Text("Cancel edit") }
            if (message.isNotBlank()) Text(message, color = if (message.contains("Check") || message.contains("already") || message.contains("cannot") || message.contains("Keep") || message.contains("not found") || message.contains("could not")) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)
            Text("Staff accounts (${accounts.size})", style = MaterialTheme.typography.titleLarge)
            accounts.forEach { account ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(account.displayName, style = MaterialTheme.typography.titleMedium)
                        Text("ID: ${account.staffIdentifier} · Username: ${account.username}")
                        Text("Role: ${account.role} · Status: ${if (account.isActive) "ACTIVE" else "INACTIVE"}")
                        Text("Added: ${formatStaffTime(account.createdAt)} · Updated: ${formatStaffTime(account.updatedAt)}")
                        TextButton(onClick = {
                            editing = account; staffId = account.staffIdentifier; name = account.displayName
                            username = account.username; password = ""
                            selectedRole = runCatching { UserRole.valueOf(account.role) }.getOrDefault(UserRole.NURSE)
                            message = "Editing staff account."
                        }) { Text("Edit") }
                        TextButton(onClick = { viewModel.setStaffAccountActive(account.id, !account.isActive) { _, result -> message = result } }) {
                            Text(if (account.isActive) "Deactivate" else "Activate")
                        }
                    }
                }
            }
        }
    }
}

private fun formatStaffTime(value: Long): String = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date(value))
