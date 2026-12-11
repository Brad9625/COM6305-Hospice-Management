package com.example.hospicemanagement

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.hospicemanagement.ui.AppointmentScreen
import com.example.hospicemanagement.ui.ClinicalRecordsScreen
import com.example.hospicemanagement.ui.LoginScreen
import com.example.hospicemanagement.ui.PatientRegistrationScreen
import com.example.hospicemanagement.ui.theme.HospiceManagementTheme
import com.example.hospicemanagement.viewmodel.PatientViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HospiceManagementTheme {
                HospiceApp()
            }
        }
    }
}

@Composable
private fun HospiceApp(patientViewModel: PatientViewModel = viewModel()) {
    val role by patientViewModel.currentRole.collectAsState()
    var showAppointments by remember(role) { mutableStateOf(false) }
    var showClinicalRecords by remember(role) { mutableStateOf(false) }
    if (role == null) {
        LoginScreen(viewModel = patientViewModel, onSignedIn = { })
    } else {
        val signedInRole = role ?: return
        if (showAppointments && signedInRole.canManageAppointments) {
            AppointmentScreen(
                role = signedInRole,
                patientViewModel = patientViewModel,
                onBack = { showAppointments = false }
            )
        } else if (showClinicalRecords && signedInRole.canViewClinicalRecords) {
            ClinicalRecordsScreen(
                role = signedInRole,
                patientViewModel = patientViewModel,
                onBack = { showClinicalRecords = false }
            )
        } else {
            PatientRegistrationScreen(
                role = signedInRole,
                onSignOut = patientViewModel::signOut,
                onOpenAppointments = { showAppointments = true },
                onOpenClinicalRecords = { showClinicalRecords = true },
                patientViewModel = patientViewModel
            )
        }
    }
}
