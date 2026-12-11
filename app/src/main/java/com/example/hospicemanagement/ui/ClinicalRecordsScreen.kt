package com.example.hospicemanagement.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.unit.dp
import com.example.hospicemanagement.data.ClinicalRecord
import com.example.hospicemanagement.data.Patient
import com.example.hospicemanagement.util.UserRole
import com.example.hospicemanagement.viewmodel.PatientViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ClinicalRecordsScreen(
    role: UserRole,
    patientViewModel: PatientViewModel,
    onBack: () -> Unit
) {
    if (!role.canViewClinicalRecords) {
        Scaffold { padding ->
            Column(Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
                Text("Access denied. This role cannot view clinical records.")
                OutlinedButton(onClick = onBack) { Text("Back to patients") }
            }
        }
        return
    }

    val patients by patientViewModel.patients.collectAsState()
    val records by patientViewModel.clinicalRecords.collectAsState()
    val patientById = patients.associateBy { it.id }
    var selectedPatient by remember { mutableStateOf<Patient?>(null) }
    var patientMenuExpanded by remember { mutableStateOf(false) }
    var symptoms by remember { mutableStateOf("") }
    var observations by remember { mutableStateOf("") }
    var careNotes by remember { mutableStateOf("") }
    var carePlan by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var editingRecord by remember { mutableStateOf<ClinicalRecord?>(null) }
    val visibleRecords = records.filter { selectedPatient == null || it.patientId == selectedPatient?.id }

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Clinical records", style = MaterialTheme.typography.headlineMedium)
            Text("Role: " + role.name)
            Text("Use fictional or anonymised records only. This release stores records locally without encryption.")
            OutlinedButton(onClick = onBack) { Text("Back to patients") }

            Text("Care record", style = MaterialTheme.typography.titleLarge)
            Box {
                OutlinedButton(
                    enabled = editingRecord == null,
                    onClick = { patientMenuExpanded = true }
                ) {
                    Text(
                        selectedPatient?.let { it.firstName + " " + it.lastName }
                            ?: "Select a patient"
                    )
                }
                DropdownMenu(
                    expanded = patientMenuExpanded,
                    onDismissRequest = { patientMenuExpanded = false }
                ) {
                    patients.forEach { patient ->
                        DropdownMenuItem(
                            text = { Text(patient.firstName + " " + patient.lastName) },
                            onClick = {
                                selectedPatient = patient
                                patientMenuExpanded = false
                                message = ""
                            }
                        )
                    }
                }
            }
            OutlinedTextField(
                value = symptoms,
                onValueChange = { symptoms = it },
                label = { Text("Symptoms (optional)") },
                supportingText = { Text(symptoms.length.toString() + "/1000") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )
            OutlinedTextField(
                value = observations,
                onValueChange = { observations = it },
                label = { Text("Observations (optional)") },
                supportingText = { Text(observations.length.toString() + "/1000") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )
            OutlinedTextField(
                value = careNotes,
                onValueChange = { careNotes = it },
                label = { Text("Care notes (optional)") },
                supportingText = { Text(careNotes.length.toString() + "/2000") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )
            OutlinedTextField(
                value = carePlan,
                onValueChange = { carePlan = it },
                label = { Text("Care plan (optional)") },
                supportingText = { Text(carePlan.length.toString() + "/2000") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    enabled = selectedPatient != null,
                    onClick = {
                        val patient = selectedPatient
                        if (patient != null) {
                            patientViewModel.saveClinicalRecord(
                                recordId = editingRecord?.id,
                                patientId = patient.id,
                                symptoms = symptoms,
                                observations = observations,
                                careNotes = careNotes,
                                carePlan = carePlan
                            ) { saved, result ->
                                message = result
                                if (saved) {
                                    symptoms = ""
                                    observations = ""
                                    careNotes = ""
                                    carePlan = ""
                                    editingRecord = null
                                    selectedPatient = null
                                }
                            }
                        }
                    }
                ) {
                    Text(if (editingRecord == null) "Save care record" else "Update care record")
                }
                if (editingRecord != null) {
                    OutlinedButton(onClick = {
                        editingRecord = null
                        selectedPatient = null
                        symptoms = ""
                        observations = ""
                        careNotes = ""
                        carePlan = ""
                        message = "Editing cancelled."
                    }) { Text("Stop editing") }
                }
            }
            if (message.isNotBlank()) {
                Text(
                    message,
                    color = if (message.startsWith("Enter") || message.startsWith("This role") ||
                        message.startsWith("Select") || message.startsWith("Your") ||
                        message.startsWith("The care record could not")
                    ) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                )
            }

            Text("Saved care records (" + visibleRecords.size + ")", style = MaterialTheme.typography.titleLarge)
            OutlinedButton(onClick = { selectedPatient = null }) { Text("Show all patients") }
            if (visibleRecords.isEmpty()) {
                Text("No care records are saved for this selection.")
            }
            visibleRecords.forEach { record ->
                ClinicalRecordCard(
                    record = record,
                    patientName = patientById[record.patientId]?.let { it.firstName + " " + it.lastName }
                        ?: "Unknown patient",
                    onEdit = {
                        selectedPatient = patientById[record.patientId]
                        symptoms = record.symptoms
                        observations = record.observations
                        careNotes = record.careNotes
                        carePlan = record.carePlan
                        editingRecord = record
                        message = "Editing care record."
                    }
                )
            }
        }
    }
}

@Composable
private fun ClinicalRecordCard(record: ClinicalRecord, patientName: String, onEdit: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(patientName, style = MaterialTheme.typography.titleMedium)
            Text("Updated " + formatRecordTime(record.updatedAt) + " by " + record.updatedByRole)
            if (record.symptoms.isNotBlank()) Text("Symptoms: " + record.symptoms)
            if (record.observations.isNotBlank()) Text("Observations: " + record.observations)
            if (record.careNotes.isNotBlank()) Text("Care notes: " + record.careNotes)
            if (record.carePlan.isNotBlank()) Text("Care plan: " + record.carePlan)
            TextButton(onClick = onEdit) { Text("Edit record") }
        }
    }
}

private fun formatRecordTime(timestamp: Long): String =
    SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date(timestamp))
