// Archivo: viewmodel/AddPetViewModel.kt
// VERSIÓN FINAL Y COMPLETA

package com.example.pawmedix.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pawmedix.data.Pet
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.Date

sealed class AddPetState {
    object Idle : AddPetState()
    object Loading : AddPetState()
    object Success : AddPetState()
    data class Error(val message: String) : AddPetState()
}

class AddPetViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    private val _addPetState = MutableLiveData<AddPetState>(AddPetState.Idle)
    val addPetState: LiveData<AddPetState> = _addPetState

    fun addPet(name: String, species: String, breed: String, birthDate: Date?, ownerName: String) {
        if (name.isBlank() || species.isBlank()) {
            _addPetState.value = AddPetState.Error("Nombre y especie son obligatorios.")
            return
        }

        val userId = auth.currentUser?.uid
        if (userId == null) {
            _addPetState.value = AddPetState.Error("Usuario no autenticado.")
            return
        }

        _addPetState.value = AddPetState.Loading

        val newPet = Pet(
            userId = userId,
            name = name,
            species = species,
            breed = breed,
            birthDate = birthDate, // Pasamos el objeto Date, que Firestore guardará como Timestamp
            ownerName = ownerName,
            photoUrl = ""
        )

        viewModelScope.launch {
            try {
                db.collection("pets").add(newPet).await()
                _addPetState.value = AddPetState.Success
            } catch (e: Exception) {
                _addPetState.value = AddPetState.Error(e.message ?: "No se pudo añadir la mascota.")
            }
        }
    }
}
