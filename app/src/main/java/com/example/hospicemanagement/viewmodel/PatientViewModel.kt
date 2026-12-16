package com.example.hospicemanagement.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.hospicemanagement.data.AppointmentChangeResult
import com.example.hospicemanagement.data.AppointmentRepository
import com.example.hospicemanagement.data.ClinicalRecord
import com.example.hospicemanagement.data.ClinicalRecordRepository
import com.example.hospicemanagement.data.HospitalDatabaseProvider
import com.example.hospicemanagement.data.Patient
import com.example.hospicemanagement.data.PatientRepository
import com.example.hospicemanagement.data.StaffAccount
import com.example.hospicemanagement.data.StaffAccountRepository
import com.example.hospicemanagement.util.AppointmentValidator
import com.example.hospicemanagement.util.ClinicalRecordValidator
import com.example.hospicemanagement.util.OfflineSampleAuth
import com.example.hospicemanagement.util.PatientValidator
import com.example.hospicemanagement.util.UserRole
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PatientViewModel(application: Application) : AndroidViewModel(application) {
    private val database = HospitalDatabaseProvider.get(application)
    private val repository = PatientRepository(database.patientDao())
    private val appointmentRepository = AppointmentRepository(database.appointmentDao())
    private val clinicalRecordRepository = ClinicalRecordRepository(database.clinicalRecordDao())
    private val staffAccountRepository = StaffAccountRepository(database.staffAccountDao())

    val currentRole = MutableStateFlow<UserRole?>(null)
    private val currentUsername = MutableStateFlow<String?>(null)
    val staffAccounts = staffAccountRepository.accounts.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val clinicalRecords = clinicalRecordRepository.records.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList()
    )
    val appointments = appointmentRepository.appointments.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList()
    )
    val patients = repository.allPatients.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyList()
    )

    fun signIn(username: String, password: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val role = try {
                staffAccountRepository.ensureSampleAccounts()
                staffAccountRepository.authenticate(username, password)
            } catch (_: Exception) {
                null
            }
            if (role != null) {
                currentUsername.value = username.trim().lowercase()
                currentRole.value = role
            }
            onResult(role != null)
        }
    }

    fun signOut() {
        currentRole.value = null
        currentUsername.value = null
    }

    fun addStaffAccount(staffId: String, name: String, username: String, password: String, role: UserRole, onResult: (Boolean, String) -> Unit) {
        if (currentRole.value != UserRole.ADMIN) { onResult(false, "Only an administrator can manage staff accounts."); return }
        viewModelScope.launch {
            val result = try { staffAccountRepository.add(staffId, name, username, password, role) }
            catch (_: Exception) { "The staff account could not be saved. Check that its ID and username are unique." }
            onResult(result == null, result ?: "Staff account added.")
        }
    }

    fun updateStaffAccount(account: StaffAccount, staffId: String, name: String, username: String, password: String, role: UserRole, onResult: (Boolean, String) -> Unit) {
        if (currentRole.value != UserRole.ADMIN) { onResult(false, "Only an administrator can manage staff accounts."); return }
        viewModelScope.launch {
            val result = try { staffAccountRepository.update(account.id, staffId, name, username, password, role, currentUsername.value) }
            catch (_: Exception) { "The staff account could not be updated. Check that its ID and username are unique." }
            onResult(result == null, result ?: "Staff account updated.")
        }
    }

    fun setStaffAccountActive(accountId: Int, active: Boolean, onResult: (Boolean, String) -> Unit) {
        if (currentRole.value != UserRole.ADMIN) { onResult(false, "Only an administrator can manage staff accounts."); return }
        viewModelScope.launch {
            val result = try { staffAccountRepository.setActive(accountId, active, currentUsername.value) }
            catch (_: Exception) { "The staff account status could not be changed." }
            onResult(result == null, result ?: if (active) "Staff account activated." else "Staff account deactivated.")
        }
    }
    fun saveClinicalRecord(
        recordId: Int?,
        patientId: Int,
        symptoms: String,
        observations: String,
        careNotes: String,
        carePlan: String,
        onResult: (Boolean, String) -> Unit
    ) {
        val role = currentRole.value
        if (role?.canManageClinicalRecords != true) {
            onResult(false, "This role cannot create or update clinical records.")
            return
        }
        val cleanSymptoms = symptoms.trim()
        val cleanObservations = observations.trim()
        val cleanCareNotes = careNotes.trim()
        val cleanCarePlan = carePlan.trim()
        if (!ClinicalRecordValidator.isValid(cleanSymptoms, cleanObservations, cleanCareNotes, cleanCarePlan)) {
            onResult(false, "Enter at least one care-record field and stay within each character limit.")
            return
        }

        viewModelScope.launch {
            if (currentRole.value != role || currentRole.value?.canManageClinicalRecords != true) {
                onResult(false, "Your clinical-record access has ended. Sign in again.")
                return@launch
            }
            try {
                if (database.patientDao().byId(patientId) == null) {
                    onResult(false, "Select an existing patient before saving the care record.")
                    return@launch
                }
                val now = System.currentTimeMillis()
                if (recordId == null) {
                    clinicalRecordRepository.insert(
                        ClinicalRecord(
                            patientId = patientId,
                            symptoms = cleanSymptoms,
                            observations = cleanObservations,
                            careNotes = cleanCareNotes,
                            carePlan = cleanCarePlan,
                            createdByRole = role.name,
                            updatedByRole = role.name,
                            createdAt = now,
                            updatedAt = now
                        )
                    )
                    onResult(true, "Care record saved on this device.")
                } else {
                    val existing = clinicalRecordRepository.findById(recordId)
                    if (existing == null || existing.patientId != patientId) {
                        onResult(false, "The care record could not be found for this patient.")
                        return@launch
                    }
                    val updated = existing.copy(
                        symptoms = cleanSymptoms,
                        observations = cleanObservations,
                        careNotes = cleanCareNotes,
                        carePlan = cleanCarePlan,
                        updatedByRole = role.name,
                        updatedAt = now
                    )
                    val changed = clinicalRecordRepository.update(updated) == 1
                    onResult(changed, if (changed) "Care record updated." else "The care record was not changed.")
                }
            } catch (_: Exception) {
                onResult(false, "The care record could not be saved. Please try again.")
            }
        }
    }

    fun bookAppointment(patientId: Int, date: String, time: String, reason: String, assignedStaffAccountId: Int? = null, onResult: (Boolean, String) -> Unit) {
        if (currentRole.value?.canManageAppointments != true) { onResult(false, "This role cannot manage appointments."); return }
        if (assignedStaffAccountId != null && staffAccounts.value.none { it.id == assignedStaffAccountId && it.isActive && (it.role == UserRole.DOCTOR.name || it.role == UserRole.NURSE.name) }) {
            onResult(false, "Choose an active doctor or nurse for this visit."); return
        }
        if (!AppointmentValidator.isValid(date, time, reason)) { onResult(false, "Enter a future date, a valid 24-hour time, and a reason."); return }
        viewModelScope.launch {
            try {
                val booked = appointmentRepository.book(patientId, date.trim(), time.trim(), reason.trim(), assignedStaffAccountId)
                onResult(booked, if (booked) "Appointment booked." else "Conflict: this patient already has a booking at that time.")
            } catch (_: Exception) { onResult(false, "Could not book the appointment. Check the selected patient.") }
        }
    }

    fun rescheduleAppointment(id: Int, date: String, time: String, onResult: (Boolean, String) -> Unit) {
        if (currentRole.value?.canManageAppointments != true) {
            onResult(false, "This role cannot manage appointments.")
            return
        }
        if (!AppointmentValidator.isFutureSlot(date, time)) {
            onResult(false, "Enter a valid future date and time.")
            return
        }
        viewModelScope.launch {
            val result = appointmentRepository.reschedule(id, date.trim(), time.trim())
            val message = when (result) {
                AppointmentChangeResult.SUCCESS -> "Appointment rescheduled."
                AppointmentChangeResult.CONFLICT -> "Conflict: this patient already has a booking at that time."
                AppointmentChangeResult.NOT_BOOKED -> "Only booked appointments can be rescheduled."
            }
            onResult(result == AppointmentChangeResult.SUCCESS, message)
        }
    }

    fun cancelAppointment(id: Int, onResult: (String) -> Unit) {
        if (currentRole.value?.canManageAppointments != true) {
            onResult("This role cannot manage appointments.")
            return
        }
        viewModelScope.launch {
            onResult(if (appointmentRepository.cancel(id) == 1) "Appointment cancelled." else "Appointment is no longer booked.")
        }
    }

    fun completeAppointment(id: Int, onResult: (String) -> Unit) {
        val role = currentRole.value
        if (role?.canCompleteAppointments != true) { onResult("This role cannot complete appointments."); return }
        viewModelScope.launch {
            val appointment = appointmentRepository.findById(id)
            if (appointment == null || appointment.status != "BOOKED") {
                onResult("This appointment is no longer booked.")
                return@launch
            }
            if (AppointmentValidator.isFutureSlot(appointment.date, appointment.time)) {
                onResult("This visit cannot be recorded before its scheduled time.")
                return@launch
            }
            val changed = appointmentRepository.complete(id, System.currentTimeMillis(), role.name)
            onResult(if (changed == 1) "Visit recorded as completed." else "This appointment is no longer booked.")
        }
    }

    fun deleteAppointment(id: Int, onResult: (String) -> Unit) {
        if (currentRole.value?.canDeleteAppointments != true) {
            onResult("This role cannot delete appointments.")
            return
        }
        viewModelScope.launch {
            onResult(if (appointmentRepository.delete(id) == 1) "Appointment deleted." else "Appointment not found.")
        }
    }
    fun addPatient(
        firstName: String,
        lastName: String,
        nhsNumber: String,
        phoneNumber: String,
        nextOfKinName: String,
        nextOfKinPhone: String,
        referralDate: String,
        admissionDate: String,
        assignedCareTeam: String,
        onResult: (Boolean, String) -> Unit
    ) {
        if (currentRole.value?.canRegisterPatients != true) {
            onResult(false, "This role cannot register patients.")
            return
        }
        val values = listOf(
            firstName.trim(), lastName.trim(), nhsNumber.trim(), phoneNumber.trim(),
            nextOfKinName.trim(), nextOfKinPhone.trim(), referralDate.trim(),
            admissionDate.trim(), assignedCareTeam.trim()
        )
        if (!PatientValidator.validate(
                values[0], values[1], values[2], values[3], values[4],
                values[5], values[6], values[7], values[8]
            )
        ) {
            onResult(false, "Check the required details, phone formats, dates, and date order.")
            return
        }

        viewModelScope.launch {
            try {
                val insertedId = repository.insertPatient(
                    Patient(
                        firstName = values[0],
                        lastName = values[1],
                        nhsNumber = values[2],
                        phoneNumber = values[3],
                        nextOfKinName = values[4],
                        nextOfKinPhone = values[5],
                        referralDate = values[6],
                        admissionDate = values[7],
                        assignedCareTeam = values[8]
                    )
                )
                if (insertedId == -1L) {
                    onResult(false, "That patient identifier is already registered.")
                } else {
                    onResult(true, "Patient saved on this device.")
                }
            } catch (_: Exception) {
                onResult(false, "The patient could not be saved. Please try again.")
            }
        }
    }
}



