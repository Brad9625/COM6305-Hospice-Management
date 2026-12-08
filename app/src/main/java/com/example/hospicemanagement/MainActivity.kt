package com.example.hospicemanagement

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.hospicemanagement.ui.PatientRegistrationScreen
import com.example.hospicemanagement.ui.theme.HospiceManagementTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HospiceManagementTheme {
                PatientRegistrationScreen()
            }
        }
    }
}
