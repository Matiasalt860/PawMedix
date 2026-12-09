// Archivo: viewmodel/ProfileViewModel.kt
// VERSIÓN FINAL, COMPLETA Y SIN ERRORES

package com.example.pawmedix.viewmodel

import android.net.Uri
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
// EL IMPORT INCORRECTO DE 'tools' HA SIDO ELIMINADO
import com.example.pawmedix.data.User
import com.example.pawmedix.data.UserManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest // IMPORT CORRECTO
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

// Estados para manejar la UI
sealed class ProfileState {
    object Idle : ProfileState()
    object Loading : ProfileState()
    data class Success(val user: User) : ProfileState()
    object UpdateSuccess : ProfileState()
    data class Error(val message: String) : ProfileState()
}

class ProfileViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance()

    private val _profileState = MutableLiveData<ProfileState>(ProfileState.Idle)
    val profileState: LiveData<ProfileState> = _profileState

    fun loadUserProfile() {
        _profileState.value = ProfileState.Loading
        val userId = auth.currentUser?.uid ?: run {
            _profileState.value = ProfileState.Error("Usuario no autenticado.")
            return
        }

        viewModelScope.launch {
            try {
                val document = db.collection("users").document(userId).get().await()
                val user = document.toObject(User::class.java)
                if (user != null) {
                    _profileState.value = ProfileState.Success(user)
                } else {
                    _profileState.value = ProfileState.Error("No se encontró el perfil de usuario.")
                }
            } catch (e: Exception) {
                _profileState.value = ProfileState.Error(e.message ?: "Error al cargar el perfil.")
            }
        }
    }

    fun updateUserProfile(firstName: String, lastName: String, newImageUri: Uri?) {
        _profileState.value = ProfileState.Loading
        val userId = auth.currentUser?.uid ?: run {
            _profileState.value = ProfileState.Error("Usuario no autenticado.")
            return
        }

        viewModelScope.launch {
            try {
                val imageUrl = if (newImageUri != null) {
                    uploadProfileImage(userId, newImageUri)
                } else {
                    (profileState.value as? ProfileState.Success)?.user?.photoUrl ?: ""
                }

                val userUpdateMap = mapOf(
                    "firstName" to firstName,
                    "lastName" to lastName,
                    "photoUrl" to imageUrl
                )

                db.collection("users").document(userId).update(userUpdateMap).await()

                // ===== LÍNEA CORREGIDA (sin el guion) =====
                val profileUpdates = UserProfileChangeRequest.Builder()
                    .setDisplayName("$firstName $lastName")
                    .setPhotoUri(Uri.parse(imageUrl.ifEmpty { null.toString() }))
                    .build()
                auth.currentUser?.updateProfile(profileUpdates)?.await()

                // Refrescamos los datos del usuario en la app
                UserManager.loadCurrentUser()

                _profileState.value = ProfileState.UpdateSuccess

            } catch (e: Exception) {
                Log.e("ProfileVM", "Error al actualizar perfil: ", e)
                _profileState.value = ProfileState.Error(e.message ?: "Ocurrió un error al guardar.")
            }
        }
    }

    private suspend fun uploadProfileImage(userId: String, imageUri: Uri): String {
        val storageRef = storage.reference.child("profile_pictures/$userId/profile.jpg")
        storageRef.putFile(imageUri).await()
        return storageRef.downloadUrl.await().toString()
    }
}
