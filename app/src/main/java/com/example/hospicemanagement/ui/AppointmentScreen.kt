package com.example.hospicemanagement.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.unit.dp
import com.example.hospicemanagement.data.Appointment
import com.example.hospicemanagement.data.Patient
import com.example.hospicemanagement.util.UserRole
import com.example.hospicemanagement.viewmodel.PatientViewModel

@Composable
fun AppointmentScreen(
    role: UserRole,
    patientViewModel: PatientViewModel,
    onBack: () -> Unit
) {
    val patients by patientViewModel.patients.collectAsState()
    val appointments by patientViewModel.appointments.collectAsState()
    var selectedPatient by remember { mutableStateOf<Patient?>(null) }
    var patientMenuExpanded by remember { mutableStateOf(false) }
    var date by remember { mutableStateOf("") }
    var time by remember { mutableStateOf("") }
    var reason by remember { mutableStateOf("") }
    var dateFilter by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf("ALL") }
    var message by remember { mutableStateOf("") }
    var editingAppointment by remember { mutableStateOf<Appointment?>(null) }

    val filteredAppointments = appointments.filter { appointment ->
        (dateFilter.isBlank() || appointment.date.startsWith(dateFilter.trim())) &&
            (statusFilter == "ALL" || appointment.status == statusFilter)
    }
    val patientById = patients.associateBy { it.id }

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(innerPadding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Appointments", style = MaterialTheme.typography.headlineMedium)
            Text("Role: ${role.name}")
            OutlinedButton(onClick = onBack) { Text("Back to patients") }

            Text("Booking desk", style = MaterialTheme.typography.titleMedium)
            Box {
                OutlinedButton(onClick = { patientMenuExpanded = true }) {
                    Text(selectedPatient?.let { "${it.firstName} ${it.lastName}" } ?: "Select a patient")
                }
                DropdownMenu(
                    expanded = patientMenuExpanded,
                    onDismissRequest = { patientMenuExpanded = false }
                ) {
                    patients.forEach { patient ->
                        DropdownMenuItem(
                            text = { Text("${patient.firstName} ${patient.lastName}") },
                            onClick = { selectedPatient = patient; patientMenuExpanded = false }
                        )
                    }
                }
            }
            OutlinedTextField(date, { date = it }, label = { Text("Date (YYYY-MM-DD)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(time, { time = it }, label = { Text("Time (HH:mm)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(reason, { reason = it }, label = { Text("Reason (fictional)") }, modifier = Modifier.fillMaxWidth())
            Button(enabled = selectedPatient != null, onClick = {
                val patient = selectedPatient
                if (patient != null) {
                    patientViewModel.bookAppointment(patient.id, date, time, reason) { saved, result ->
                        message = result
                        if (saved) { date = ""; time = ""; reason = "" }
                    }
                }
            }, modifier = Modifier.fillMaxWidth()) { Text("Book appointment") }
            if (message.isNotBlank()) Text(message, color = if (message.startsWith("Conflict") || message.startsWith("Enter") || message.startsWith("Could")) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)

            Text("Appointment diary", style = MaterialTheme.typography.titleLarge)
            OutlinedTextField(dateFilter, { dateFilter = it }, label = { Text("Filter by date prefix (e.g. 2027-01)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = {
                    statusFilter = when (statusFilter) {
                        "ALL" -> "BOOKED"
                        "BOOKED" -> "CANCELLED"
                        "CANCELLED" -> "COMPLETED"
                        else -> "ALL"
                    }
                }) { Text("Status: $statusFilter") }
                Text("Showing ${filteredAppointments.size} of ${appointments.size}")
            }
            filteredAppointments.forEach { appointment ->
                AppointmentCard(
                    appointment = appointment,
                    patientName = patientById[appointment.patientId]?.let { "${it.firstName} ${it.lastName}" } ?: "Unknown patient",
                    role = role,
                    patientViewModel = patientViewModel,
                    onReschedule = { editingAppointment = appointment },
                    onMessage = { message = it }
                )
            }
        }
    }

    editingAppointment?.let { appointment ->
        RescheduleDialog(
            appointment = appointment,
            onDismiss = { editingAppointment = null },
            onSave = { newDate, newTime ->
                patientViewModel.rescheduleAppointment(appointment.id, newDate, newTime) { _, result -> message = result }
                editingAppointment = null
            }
        )
    }
}

@Composable
private fun AppointmentCard(
    appointment: Appointment,
    patientName: String,
    role: UserRole,
    patientViewModel: PatientViewModel,
    onReschedule: () -> Unit,
    onMessage: (String) -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(patientName, style = MaterialTheme.typography.titleMedium)
            Text("${appointment.date} at ${appointment.time} · ${appointment.status}")
            Text("Reason: ${appointment.reason}")
            if (appointment.status == "BOOKED") {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(onClick = onReschedule) { Text("Reschedule") }
                    TextButton(onClick = { patientViewModel.cancelAppointment(appointment.id, onMessage) }) { Text("Cancel") }
                    if (role.canCompleteAppointments) {
                        TextButton(onClick = { patientViewModel.completeAppointment(appointment.id, onMessage) }) { Text("Complete") }
                    }
                    if (role.canDeleteAppointments) {
                        TextButton(onClick = { patientViewModel.deleteAppointment(appointment.id, onMessage) }) { Text("Delete") }
                    }
                }
            }
        }
    }
}

@Composable
private fun RescheduleDialog(
    appointment: Appointment,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var date by remember(appointment.id) { mutableStateOf(appointment.date) }
    var time by remember(appointment.id) { mutableStateOf(appointment.time) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Reschedule appointment") },
        text = {
            Column(modifier = Modifier.heightIn(max = 400.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(date, { date = it }, label = { Text("Date (YYYY-MM-DD)") })
                OutlinedTextField(time, { time = it }, label = { Text("Time (HH:mm)") })
            }
        },
        confirmButton = { TextButton(onClick = { onSave(date, time) }) { Text("Save") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
