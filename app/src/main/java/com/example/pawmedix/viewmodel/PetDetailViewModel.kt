// Archivo: viewmodel/PetDetailViewModel.kt
// VERSIÓN FINAL CON TODAS LAS FUNCIONES NECESARIAS

package com.example.pawmedix.viewmodel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pawmedix.data.Pet
import com.example.pawmedix.data.Vaccination
import com.example.pawmedix.data.Visit
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.async
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.*

// ESTADOS QUE LA UI PUEDE TENER
sealed class PetDetailState {
    object Loading : PetDetailState()
    data class Success(val pet: Pet, val visits: List<Visit>, val vaccines: List<Vaccination>) : PetDetailState()
    object DeleteSuccess : PetDetailState()
    object SubItemDeleteSuccess : PetDetailState()
    object SubItemAddSuccess : PetDetailState()
    data class Error(val message: String) : PetDetailState()
}

// EL VIEWMODEL ÚNICO Y CENTRALIZADO
class PetDetailViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()
    private val _petDetailState = MutableLiveData<PetDetailState>()
    val petDetailState: LiveData<PetDetailState> = _petDetailState

    fun fetchPetDetails(petId: String) {
        _petDetailState.value = PetDetailState.Loading
        viewModelScope.launch {
            try {
                // Peticiones en paralelo para mayor eficiencia
                val petDeferred = async { db.collection("pets").document(petId).get().await() }
                val visitsDeferred = async { db.collection("visits").whereEqualTo("petId", petId).get().await() }
                val vaccinesDeferred = async { db.collection("vaccines").whereEqualTo("petId", petId).get().await() }

                val petDocument = petDeferred.await()
                val visitsSnapshot = visitsDeferred.await()
                val vaccinesSnapshot = vaccinesDeferred.await()

                if (!petDocument.exists()) {
                    throw Exception("No se encontró la mascota.")
                }

                val pet = petDocument.toObject(Pet::class.java)?.copy(id = petDocument.id)
                if (pet != null) {
                    // Se mapea para asegurar que cada item tiene su ID de documento
                    val visits = visitsSnapshot.documents.mapNotNull { it.toObject(Visit::class.java)?.copy(id = it.id) }
                    val vaccines = vaccinesSnapshot.documents.mapNotNull { it.toObject(Vaccination::class.java)?.copy(id = it.id) }
                    if (isActive) {
                        _petDetailState.value = PetDetailState.Success(pet, visits, vaccines)
                    }
                } else {
                    throw Exception("Error al procesar datos de la mascota.")
                }
            } catch (e: Exception) {
                if (isActive) {
                    _petDetailState.value = PetDetailState.Error(e.message ?: "Error desconocido.")
                }
            }
        }
    }

    // FUNCIÓN PARA BORRAR MASCOTA COMPLETA (USADA DESDE EL MENÚ)
    fun deletePet(petId: String) {
        viewModelScope.launch {
            try {
                db.collection("pets").document(petId).delete().await()
                if (isActive) _petDetailState.value = PetDetailState.DeleteSuccess
            } catch (e: Exception) {
                if (isActive) _petDetailState.value = PetDetailState.Error(e.message ?: "No se pudo eliminar la mascota.")
            }
        }
    }

    // FUNCIÓN PARA BORRAR VACUNA (USADA POR EL VACCINATIONSADAPTER)
    fun deleteVaccine(vaccineId: String) {
        viewModelScope.launch {
            try {
                db.collection("vaccines").document(vaccineId).delete().await()
                if (isActive) _petDetailState.value = PetDetailState.SubItemDeleteSuccess
            } catch (e: Exception) {
                if (isActive) _petDetailState.value = PetDetailState.Error(e.message ?: "No se pudo eliminar la vacuna.")
            }
        }
    }

    // FUNCIÓN PARA BORRAR VISITA (USADA POR EL VISITADAPTER)
    fun deleteVisit(visitId: String) {
        viewModelScope.launch {
            try {
                db.collection("visits").document(visitId).delete().await()
                if (isActive) _petDetailState.value = PetDetailState.SubItemDeleteSuccess
            } catch (e: Exception) {
                if (isActive) _petDetailState.value = PetDetailState.Error(e.message ?: "No se pudo eliminar la visita.")
            }
        }
    }
}
