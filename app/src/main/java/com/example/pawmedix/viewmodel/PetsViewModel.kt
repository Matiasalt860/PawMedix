// Archivo: viewmodel/PetsViewModel.kt
// VERSIÓN FINAL CON LA CONSULTA PARA USUARIOS CORREGIDA

package com.example.pawmedix.viewmodel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pawmedix.data.Pet
import com.example.pawmedix.data.UserManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class PetsViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    private val _pets = MutableLiveData<List<Pet>>()
    val pets: LiveData<List<Pet>> = _pets

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    fun fetchPets() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val currentUserId = auth.currentUser?.uid
                if (currentUserId == null) {
                    _pets.value = emptyList()
                    _isLoading.value = false
                    return@launch
                }

                // Creamos la consulta base a la colección de mascotas
                var query: Query = db.collection("pets")

                // ===== ESTA ES LA LÓGICA CORREGIDA Y DEFINITIVA =====
                // Verificamos si el usuario NO es un administrador.
                if (!UserManager.isAdmin()) {
                    // SI NO ES ADMIN: Filtramos explícitamente para obtener SOLO sus mascotas.
                    // Esta consulta SÍ cumplirá con las reglas de seguridad.
                    query = query.whereEqualTo("userId", currentUserId)
                }
                // SI ES ADMIN: No aplicamos ningún filtro. Sus permisos especiales en las
                // reglas de Firestore le permitirán leer toda la colección.
                // ========================================================

                // Ejecutamos la consulta y esperamos el resultado
                val snapshot = query.get().await()

                val petList = snapshot.documents.mapNotNull { doc ->
                    doc.toObject(Pet::class.java)?.copy(id = doc.id)
                }

                _pets.value = petList.sortedBy { it.name }

            } catch (e: Exception) {
                Log.e("PetsViewModel_ERROR", "Error al obtener mascotas: ", e)
                _pets.value = emptyList()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun logout() {
        auth.signOut()
        _pets.value = emptyList()
    }
}
