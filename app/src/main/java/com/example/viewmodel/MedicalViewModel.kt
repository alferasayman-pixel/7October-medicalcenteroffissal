package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.Appointment
import com.example.data.Doctor
import com.example.data.HealthTip
import com.example.data.MedicalRepository
import com.example.data.Specialty
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MedicalViewModel(
    application: Application,
    private val repository: MedicalRepository
) : AndroidViewModel(application) {

    // Center details and static lists
    val centerInfo = repository.medicalCenterInfo
    val specialties = repository.specialties
    val doctors = repository.doctors
    val healthTips = repository.healthTips

    // Real-time flow of booked appointments from Room
    val appointments: StateFlow<List<Appointment>> = repository.allAppointments
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Search query state for search screen
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Filtered lists based on search query
    val filteredDoctors: StateFlow<List<Doctor>> = combine(_searchQuery, MutableStateFlow(doctors)) { query, docList ->
        if (query.isBlank()) {
            docList
        } else {
            docList.filter {
                it.name.contains(query, ignoreCase = true) ||
                it.title.contains(query, ignoreCase = true) ||
                it.specialtyName.contains(query, ignoreCase = true)
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), doctors)

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    // Appointment Booking State Manager
    private val _patientName = MutableStateFlow("")
    val patientName = _patientName.asStateFlow()

    private val _phoneNumber = MutableStateFlow("")
    val phoneNumber = _phoneNumber.asStateFlow()

    private val _patientAge = MutableStateFlow("")
    val patientAge = _patientAge.asStateFlow()

    private val _selectedSpecialty = MutableStateFlow<Specialty?>(null)
    val selectedSpecialty = _selectedSpecialty.asStateFlow()

    private val _selectedDoctor = MutableStateFlow<Doctor?>(null)
    val selectedDoctor = _selectedDoctor.asStateFlow()

    private val _bookingDate = MutableStateFlow("")
    val bookingDate = _bookingDate.asStateFlow()

    private val _bookingTimeSlot = MutableStateFlow("")
    val bookingTimeSlot = _bookingTimeSlot.asStateFlow()

    private val _bookingNotes = MutableStateFlow("")
    val bookingNotes = _bookingNotes.asStateFlow()

    // Editing State (if editing an existing appointment)
    private val _editingAppointmentId = MutableStateFlow<Int?>(null)
    val editingAppointmentId = _editingAppointmentId.asStateFlow()

    // Form validation status
    val isFormValid: StateFlow<Boolean> = combine(
        _patientName, _phoneNumber, _patientAge, _selectedSpecialty, _selectedDoctor, _bookingDate, _bookingTimeSlot
    ) { args: Array<Any?> ->
        val name = args[0] as String
        val phone = args[1] as String
        val age = args[2] as String
        val spec = args[3] as Specialty?
        val doc = args[4] as Doctor?
        val date = args[5] as String
        val slot = args[6] as String

        name.isNotBlank() && phone.isNotBlank() && age.isNotBlank() && age.toIntOrNull() != null && spec != null && doc != null && date.isNotBlank() && slot.isNotBlank()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    // Setters for the Form
    fun setPatientName(name: String) { _patientName.value = name }
    fun setPhoneNumber(phone: String) { _phoneNumber.value = phone }
    fun setPatientAge(age: String) { _patientAge.value = age }
    fun setSelectedSpecialty(specialty: Specialty?) {
        _selectedSpecialty.value = specialty
        // Reset doctor selection if specialty changes
        if (specialty == null || _selectedDoctor.value?.specialtyId != specialty.id) {
            _selectedDoctor.value = null
        }
    }
    fun setSelectedDoctor(doctor: Doctor?) {
        _selectedDoctor.value = doctor
        if (doctor != null && _selectedSpecialty.value?.id != doctor.specialtyId) {
            _selectedSpecialty.value = specialties.find { it.id == doctor.specialtyId }
        }
    }
    fun setBookingDate(date: String) { _bookingDate.value = date }
    fun setBookingTimeSlot(slot: String) { _bookingTimeSlot.value = slot }
    fun setBookingNotes(notes: String) { _bookingNotes.value = notes }

    // Start editing an appointment
    fun startEditingAppointment(appointment: Appointment) {
        _editingAppointmentId.value = appointment.id
        _patientName.value = appointment.patientName
        _phoneNumber.value = appointment.phoneNumber
        _patientAge.value = appointment.age.toString()
        val spec = specialties.find { it.name == appointment.department }
        _selectedSpecialty.value = spec
        _selectedDoctor.value = doctors.find { it.name == appointment.doctorName }
        _bookingDate.value = appointment.date
        _bookingTimeSlot.value = appointment.timeSlot
        _bookingNotes.value = appointment.notes
    }

    // Reset Form Fields
    fun resetForm() {
        _editingAppointmentId.value = null
        _patientName.value = ""
        _phoneNumber.value = ""
        _patientAge.value = ""
        _selectedSpecialty.value = null
        _selectedDoctor.value = null
        _bookingDate.value = ""
        _bookingTimeSlot.value = ""
        _bookingNotes.value = ""
    }

    // Insert or Update Appointment
    fun submitAppointment(onSuccess: () -> Unit) {
        if (!isFormValid.value) return

        val ageInt = _patientAge.value.toIntOrNull() ?: 0
        val specName = _selectedSpecialty.value?.name ?: ""
        val docName = _selectedDoctor.value?.name ?: ""

        viewModelScope.launch {
            val appointmentId = _editingAppointmentId.value
            if (appointmentId != null) {
                // Update
                val updatedApp = Appointment(
                    id = appointmentId,
                    patientName = _patientName.value,
                    phoneNumber = _phoneNumber.value,
                    age = ageInt,
                    department = specName,
                    doctorName = docName,
                    date = _bookingDate.value,
                    timeSlot = _bookingTimeSlot.value,
                    notes = _bookingNotes.value
                )
                repository.updateAppointment(updatedApp)
            } else {
                // Insert
                val newApp = Appointment(
                    patientName = _patientName.value,
                    phoneNumber = _phoneNumber.value,
                    age = ageInt,
                    department = specName,
                    doctorName = docName,
                    date = _bookingDate.value,
                    timeSlot = _bookingTimeSlot.value,
                    notes = _bookingNotes.value
                )
                repository.insertAppointment(newApp)
            }
            resetForm()
            onSuccess()
        }
    }

    // Delete an appointment
    fun deleteAppointment(appointment: Appointment) {
        viewModelScope.launch {
            repository.deleteAppointment(appointment)
        }
    }

    // Get doctors belonging to a specific specialty
    fun getDoctorsBySpecialty(specialtyId: String): List<Doctor> {
        return doctors.filter { it.specialtyId == specialtyId }
    }
}

class MedicalViewModelFactory(
    private val application: Application,
    private val repository: MedicalRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MedicalViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MedicalViewModel(application, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
