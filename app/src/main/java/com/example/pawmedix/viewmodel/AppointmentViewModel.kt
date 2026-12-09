// Archivo: viewmodel/AppointmentViewModel.kt
package com.example.pawmedix.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pawmedix.data.Appointment
import com.example.pawmedix.data.Pet
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.toObject
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.Date

sealed class AppointmentState {
    object Loading : AppointmentState()
    object Success : AppointmentState()
    data class Error(val message: String) : AppointmentState()
}

class AppointmentViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private val _userPets = MutableLiveData<List<Pet>>()
    val userPets: LiveData<List<Pet>> = _userPets

    private val _appointmentState = MutableLiveData<AppointmentState>()
    val appointmentState: LiveData<AppointmentState> = _appointmentState

    // Carga las mascotas del usuario actual
    fun fetchUserPets() {
        viewModelScope.launch {
            val userId = auth.currentUser?.uid ?: return@launch
            try {
                val snapshot = db.collection("pets")
                    .whereEqualTo("userId", userId)
                    .get()
                    .await()

                val pets = snapshot.documents.mapNotNull { it.toObject(Pet::class.java)?.copy(id = it.id) }
                _userPets.value = pets
            } catch (e: Exception) {
                // Manejar error si es necesario
            }
        }
    }

    // Guarda la nueva cita en Firestore
    fun createAppointment(petId: String, petName: String, service: String, dateTime: Date) {
        _appointmentState.value = AppointmentState.Loading
        viewModelScope.launch {
            val userId = auth.currentUser?.uid ?: run {
                _appointmentState.value = AppointmentState.Error("Usuario no autenticado.")
                return@launch
            }
            val userName = auth.currentUser?.displayName ?: "" // o cargarlo desde UserManager

            val newAppointment = Appointment(
                userId = userId,
                userName = userName,
                petId = petId,
                petName = petName,
                service = service,
                dateTime = dateTime,
                status = "Pendiente" // Estado inicial de la cita
            )

            try {
                db.collection("appointments").add(newAppointment).await()
                _appointmentState.value = AppointmentState.Success
            } catch (e: Exception) {
                _appointmentState.value = AppointmentState.Error(e.message ?: "Error al crear la cita.")
            }
        }
    }
}
