// Archivo: viewmodel/AddVaccineViewModel.kt
// CÓDIGO CORRECTO Y COMPLETO PARA ESTE ARCHIVO

package com.example.pawmedix.viewmodel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pawmedix.data.Vaccination
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Locale

// Estados específicos para esta pantalla
sealed class AddVaccineState {
    object Idle : AddVaccineState()
    object Loading : AddVaccineState()
    object Success : AddVaccineState()
    data class Error(val message: String) : AddVaccineState()
}

class AddVaccineViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()
    private val _addVaccineState = MutableLiveData<AddVaccineState>()
    val addVaccineState: LiveData<AddVaccineState> = _addVaccineState

    fun saveVaccine(vaccineName: String, applicationDateString: String, petId: String) {
        _addVaccineState.value = AddVaccineState.Loading
        viewModelScope.launch {
            try {
                val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                val date = dateFormat.parse(applicationDateString)
                val timestamp = date?.time ?: System.currentTimeMillis()

                val newVaccine = Vaccination(
                    petId = petId,
                    vaccineName = vaccineName,
                    applicationDate = timestamp,
                    lotNumber = "" // Puedes añadir un EditText para este campo si quieres
                )

                db.collection("vaccines").add(newVaccine).await()
                _addVaccineState.value = AddVaccineState.Success
            } catch (e: Exception) {
                Log.e("AddVaccineVM", "Error saving vaccine", e)
                _addVaccineState.value = AddVaccineState.Error(e.message ?: "No se pudo guardar la vacuna.")
            }
        }
    }
}
