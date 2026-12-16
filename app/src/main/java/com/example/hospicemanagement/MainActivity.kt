package com.example.hospicemanagement

import android.os.Bundle
import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.hospicemanagement.ui.AppointmentScreen
import com.example.hospicemanagement.ui.ClinicalRecordsScreen
import com.example.hospicemanagement.ui.LoginScreen
import com.example.hospicemanagement.ui.PatientRegistrationScreen
import com.example.hospicemanagement.ui.StaffAccountsScreen
import com.example.hospicemanagement.ui.theme.HospiceManagementTheme
import com.example.hospicemanagement.viewmodel.PatientViewModel

class MainActivity : ComponentActivity() {
    private val patientViewModel: PatientViewModel by viewModels()
    private var backgroundedAt = 0L
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { HospiceManagementTheme { HospiceApp(patientViewModel) } }
    }
    override fun onStop() { backgroundedAt = SystemClock.elapsedRealtime(); super.onStop() }
    override fun onStart() {
        super.onStart()
        val elapsed = SystemClock.elapsedRealtime() - backgroundedAt
        if (backgroundedAt != 0L && elapsed >= SESSION_TIMEOUT_MS) patientViewModel.signOut()
        backgroundedAt = 0L
    }
    private companion object { const val SESSION_TIMEOUT_MS = 2 * 60 * 1000L }
}

@Composable
private fun HospiceApp(patientViewModel: PatientViewModel) {
    val role by patientViewModel.currentRole.collectAsState()
    var showAppointments by remember(role) { mutableStateOf(false) }
    var showClinicalRecords by remember(role) { mutableStateOf(false) }
    var showStaffAccounts by remember(role) { mutableStateOf(false) }
    if (role == null) LoginScreen(viewModel = patientViewModel, onSignedIn = { })
    else {
        val signedInRole = role ?: return
        when {
            showStaffAccounts && signedInRole.canManageStaff -> StaffAccountsScreen(signedInRole, patientViewModel) { showStaffAccounts = false }
            showAppointments && signedInRole.canManageAppointments -> AppointmentScreen(signedInRole, patientViewModel) { showAppointments = false }
            showClinicalRecords && signedInRole.canViewClinicalRecords -> ClinicalRecordsScreen(signedInRole, patientViewModel) { showClinicalRecords = false }
            else -> PatientRegistrationScreen(
                role = signedInRole,
                onSignOut = patientViewModel::signOut,
                onOpenAppointments = { showAppointments = true },
                onOpenClinicalRecords = { showClinicalRecords = true },
                onOpenStaffAccounts = { showStaffAccounts = true },
                patientViewModel = patientViewModel
            )
        }
    }
}
