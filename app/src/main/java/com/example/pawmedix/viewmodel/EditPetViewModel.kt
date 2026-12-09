// Archivo: viewmodel/EditPetViewModel.kt
// VERSIÓN FINAL Y COMPLETA

package com.example.pawmedix.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pawmedix.data.Pet
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.Date

sealed class EditPetState {
    object Idle : EditPetState()
    object Loading : EditPetState()
    data class Success(val pet: Pet) : EditPetState()
    object UpdateSuccess : EditPetState()
    data class Error(val message: String) : EditPetState()
}

class EditPetViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()
    private val _editPetState = MutableLiveData<EditPetState>(EditPetState.Idle)
    val editPetState: LiveData<EditPetState> = _editPetState

    fun loadPet(petId: String) {
        // ... (esta función no necesita cambios)
        _editPetState.value = EditPetState.Loading
        viewModelScope.launch {
            try {
                val document = db.collection("pets").document(petId).get().await()
                val pet = document.toObject(Pet::class.java)?.copy(id = document.id)
                if (pet != null) {
                    _editPetState.value = EditPetState.Success(pet)
                } else {
                    _editPetState.value = EditPetState.Error("No se encontró la mascota.")
                }
            } catch (e: Exception) {
                _editPetState.value = EditPetState.Error(e.message ?: "Error al cargar los datos.")
            }
        }
    }

    fun updatePet(petId: String, name: String, species: String, breed: String, ownerName: String, birthDate: Date?) {
        // ... (esta función no necesita cambios)
        if (name.isBlank() || species.isBlank()) {
            _editPetState.value = EditPetState.Error("Nombre y especie son obligatorios.")
            return
        }
        _editPetState.value = EditPetState.Loading
        val petUpdateMap = mapOf(
            "name" to name,
            "species" to species,
            "breed" to breed,
            "ownerName" to ownerName,
            "birthDate" to birthDate
        )
        viewModelScope.launch {
            try {
                db.collection("pets").document(petId).update(petUpdateMap).await()
                _editPetState.value = EditPetState.UpdateSuccess
            } catch (e: Exception) {
                _editPetState.value = EditPetState.Error(e.message ?: "No se pudo actualizar la mascota.")
            }
        }
    }
}
