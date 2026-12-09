// Archivo: viewmodel/EditVisitViewModel.kt
// VERSIÓN FINAL Y CORRECTA

package com.example.pawmedix.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pawmedix.data.Visit
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.toObject
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

sealed class EditVisitState {
    object Loading : EditVisitState()
    data class Success(val visit: Visit) : EditVisitState()
    object UpdateSuccess : EditVisitState()
    data class Error(val message: String) : EditVisitState()
}

class EditVisitViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()
    private val _editVisitState = MutableLiveData<EditVisitState>()
    val editVisitState: LiveData<EditVisitState> = _editVisitState

    fun fetchVisit(visitId: String) {
        viewModelScope.launch {
            _editVisitState.value = EditVisitState.Loading
            try {
                val document = db.collection("visits").document(visitId).get().await()
                val visit = document.toObject<Visit>()
                if (visit != null) {
                    _editVisitState.value = EditVisitState.Success(visit)
                } else {
                    _editVisitState.value = EditVisitState.Error("No se encontró la visita.")
                }
            } catch (e: Exception) {
                _editVisitState.value = EditVisitState.Error(e.message ?: "Error al cargar la visita.")
            }
        }
    }

    fun updateVisit(visitId: String, date: Long, reason: String, diagnosis: String) {
        viewModelScope.launch {
            _editVisitState.value = EditVisitState.Loading
            try {
                val visitToUpdate = mapOf(
                    "visitDate" to date,
                    "reason" to reason,
                    "diagnosis" to diagnosis
                )
                db.collection("visits").document(visitId).update(visitToUpdate).await()
                _editVisitState.value = EditVisitState.UpdateSuccess
            } catch (e: Exception) {
                _editVisitState.value = EditVisitState.Error(e.message ?: "Error al actualizar.")
            }
        }
    }
}
