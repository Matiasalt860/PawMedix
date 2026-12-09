// Archivo: viewmodel/EditVaccineViewModel.kt
// VERSIÓN FINAL Y SINCRONIZADA

package com.example.pawmedix.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pawmedix.data.Vaccination
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.toObject
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

sealed class EditVaccineState {
    object Loading : EditVaccineState()
    data class Success(val vaccine: Vaccination) : EditVaccineState()
    object UpdateSuccess : EditVaccineState()
    data class Error(val message: String) : EditVaccineState()
}

class EditVaccineViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()
    private val _editVaccineState = MutableLiveData<EditVaccineState>()
    val editVaccineState: LiveData<EditVaccineState> = _editVaccineState

    // --- FUNCIÓN 'loadVaccine' CORREGIDA ---
    fun loadVaccine(vaccineId: String) {
        viewModelScope.launch {
            _editVaccineState.value = EditVaccineState.Loading
            try {
                val document = db.collection("vaccinations").document(vaccineId).get().await()
                val vaccine = document.toObject<Vaccination>()
                if (vaccine != null) {
                    _editVaccineState.value = EditVaccineState.Success(vaccine)
                } else {
                    _editVaccineState.value = EditVaccineState.Error("No se encontró la vacuna.")
                }
            } catch (e: Exception) {
                _editVaccineState.value = EditVaccineState.Error(e.message ?: "Error al cargar la vacuna.")
            }
        }
    }

    // --- FUNCIÓN 'updateVaccine' CORREGIDA ---
    fun updateVaccine(vaccine: Vaccination) {
        viewModelScope.launch {
            _editVaccineState.value = EditVaccineState.Loading
            try {
                db.collection("vaccinations").document(vaccine.id).set(vaccine).await()
                _editVaccineState.value = EditVaccineState.UpdateSuccess
            } catch (e: Exception) {
                _editVaccineState.value = EditVaccineState.Error(e.message ?: "Error al actualizar la vacuna.")
            }
        }
    }
}
