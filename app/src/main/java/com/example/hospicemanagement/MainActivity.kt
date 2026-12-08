package com.example.hospicemanagement

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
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
    if (role == null) {
        LoginScreen(
            viewModel = patientViewModel,
            onSignedIn = { }
        )
    } else {
        PatientRegistrationScreen(
            role = role!!,
            onSignOut = patientViewModel::signOut,
            patientViewModel = patientViewModel
        )
    }
}
