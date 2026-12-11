package com.example.hospicemanagement.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.hospicemanagement.data.Patient
import com.example.hospicemanagement.util.UserRole
import com.example.hospicemanagement.viewmodel.PatientViewModel

@Composable
fun PatientRegistrationScreen(
    role: UserRole,
    onSignOut: () -> Unit,
    onOpenAppointments: () -> Unit,
    onOpenClinicalRecords: () -> Unit,
    modifier: Modifier = Modifier,
    patientViewModel: PatientViewModel
) {
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var nhsNumber by remember { mutableStateOf("") }
    var phoneNumber by remember { mutableStateOf("") }
    var nextOfKinName by remember { mutableStateOf("") }
    var nextOfKinPhone by remember { mutableStateOf("") }
    var referralDate by remember { mutableStateOf("") }
    var admissionDate by remember { mutableStateOf("") }
    var assignedCareTeam by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    val patients by patientViewModel.patients.collectAsState()

    Scaffold(modifier = modifier.fillMaxSize()) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Registered patients", style = MaterialTheme.typography.headlineMedium)
            Text("Role: ${role.name}")
            Button(onClick = onSignOut) { Text("Sign out") }
            if (role.canManageAppointments) {
                OutlinedButton(onClick = onOpenAppointments) { Text("Appointments") }
            }
            if (role.canViewClinicalRecords) {
                OutlinedButton(onClick = onOpenClinicalRecords) { Text("Clinical records") }
            }

            if (!role.canViewPatients) {
                Text("No assigned-patient view is available in this release.")
            } else {
                if (role.canRegisterPatients) {
                    Text("Patient registration", style = MaterialTheme.typography.titleLarge)
                    Text("Use fictional or anonymised records only.")

                    PatientField(firstName, { firstName = it }, "First name")
                    PatientField(lastName, { lastName = it }, "Last name")
                    PatientField(nhsNumber, { nhsNumber = it }, "Patient identifier (10 digits)")
                    PatientField(phoneNumber, { phoneNumber = it }, "Phone number (11 digits)")
                    PatientField(nextOfKinName, { nextOfKinName = it }, "Next-of-kin name (optional)")
                    PatientField(nextOfKinPhone, { nextOfKinPhone = it }, "Next-of-kin phone (11 digits, optional)")
                    PatientField(referralDate, { referralDate = it }, "Referral date (YYYY-MM-DD, optional)")
                    PatientField(admissionDate, { admissionDate = it }, "Admission date (YYYY-MM-DD, optional)")
                    PatientField(assignedCareTeam, { assignedCareTeam = it }, "Assigned care team (optional)")

                    Button(onClick = {
                        patientViewModel.addPatient(
                            firstName, lastName, nhsNumber, phoneNumber, nextOfKinName,
                            nextOfKinPhone, referralDate, admissionDate, assignedCareTeam
                        ) { saved, resultMessage ->
                            message = resultMessage
                            if (saved) {
                                firstName = ""
                                lastName = ""
                                nhsNumber = ""
                                phoneNumber = ""
                                nextOfKinName = ""
                                nextOfKinPhone = ""
                                referralDate = ""
                                admissionDate = ""
                                assignedCareTeam = ""
                            }
                        }
                    }, modifier = Modifier.fillMaxWidth()) {
                        Text("Save patient")
                    }
                    if (message.isNotBlank()) {
                        Text(message, color = MaterialTheme.colorScheme.primary)
                    }
                } else {
                    Text("Patient registration is not available for this role.")
                }

                Text("Patients (${patients.size})", style = MaterialTheme.typography.titleLarge)
                patients.forEach { patient ->
                    PatientCard(patient, showCareTeamDetails = role.canViewCareTeamDetails)
                }
            }
        }
    }
}

@Composable
private fun PatientField(value: String, onValueChange: (String) -> Unit, label: String) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun PatientCard(patient: Patient, showCareTeamDetails: Boolean) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text("${patient.firstName} ${patient.lastName}", style = MaterialTheme.typography.titleMedium)
            Text("Identifier: ${patient.nhsNumber}")
            Text("Phone: ${patient.phoneNumber}")
            if (showCareTeamDetails && patient.assignedCareTeam.isNotBlank()) {
                Text("Care team: ${patient.assignedCareTeam}")
            }
            if (showCareTeamDetails && patient.referralDate.isNotBlank()) Text("Referral: ${patient.referralDate}")
            if (showCareTeamDetails && patient.admissionDate.isNotBlank()) Text("Admission: ${patient.admissionDate}")
        }
    }
}


