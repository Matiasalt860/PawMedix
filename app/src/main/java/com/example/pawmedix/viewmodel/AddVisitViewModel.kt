// en /viewmodel/AddVisitViewModel.kt
package com.example.pawmedix.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pawmedix.data.Visit
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

sealed class AddVisitState {
    object Loading : AddVisitState()
    object Success : AddVisitState()
    data class Error(val message: String) : AddVisitState()
    object Idle : AddVisitState()
}

class AddVisitViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()

    private val _addVisitState = MutableLiveData<AddVisitState>(AddVisitState.Idle)
    val addVisitState: LiveData<AddVisitState> = _addVisitState

    fun saveVisit(visit: Visit) {
        if (visit.petId.isBlank() || visit.visitDate == 0L || visit.reason.isBlank()) {
            _addVisitState.value = AddVisitState.Error("Fecha y motivo son obligatorios.")
            return
        }

        _addVisitState.value = AddVisitState.Loading

        viewModelScope.launch {
            try {
                db.collection("visits").add(visit).await()
                _addVisitState.value = AddVisitState.Success
            } catch (e: Exception) {
                _addVisitState.value = AddVisitState.Error(e.message ?: "Error al guardar la visita.")
            }
        }
    }
}
