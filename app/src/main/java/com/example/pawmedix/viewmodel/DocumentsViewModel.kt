// Archivo: viewmodel/DocumentsViewModel.kt
// VERSIÓN FINAL CON LÓGICA DE CARGA PARA ADMIN Y USUARIO

package com.example.pawmedix.viewmodel

import android.net.Uri
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pawmedix.data.Document
import com.example.pawmedix.data.Pet
import com.example.pawmedix.data.UserManager // Importante
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.ktx.toObjects
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.*

sealed class UploadState {
    object Idle : UploadState()
    object Loading : UploadState()
    object Success : UploadState()
    data class Error(val message: String) : UploadState()
}

class DocumentsViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private val storage = FirebaseStorage.getInstance()

    private val _documents = MutableLiveData<List<Document>>()
    val documents: LiveData<List<Document>> = _documents

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _uploadState = MutableLiveData<UploadState>(UploadState.Idle)
    val uploadState: LiveData<UploadState> = _uploadState

    private val _userPets = MutableLiveData<List<Pet>>()
    val userPets: LiveData<List<Pet>> = _userPets

    fun fetchUserPets() {
        viewModelScope.launch {
            val userId = auth.currentUser?.uid ?: return@launch
            try {
                val snapshot = db.collection("pets")
                    .whereEqualTo("userId", userId)
                    .get()
                    .await()
                _userPets.value = snapshot.toObjects()
            } catch (e: Exception) {
                Log.e("DocsVM", "Error fetching pets: ", e)
            }
        }
    }

    // ===== FUNCIÓN DE CARGA CORREGIDA PARA MANEJAR ROLES =====
    fun fetchDocuments() {
        viewModelScope.launch {
            _isLoading.value = true
            val userId = auth.currentUser?.uid ?: run {
                _documents.value = emptyList()
                _isLoading.value = false
                return@launch
            }

            try {
                // Creamos la consulta base
                val collection = db.collection("documents")
                val query: Query

                // Si el usuario es admin, cargamos todos los documentos.
                // Si no, cargamos solo los documentos cuyo 'userId' coincida.
                if (UserManager.isAdmin()) {
                    query = collection.orderBy("uploadDate", Query.Direction.DESCENDING)
                } else {
                    query = collection.whereEqualTo("userId", userId)
                        .orderBy("uploadDate", Query.Direction.DESCENDING)
                }

                val snapshot = query.get().await()
                val documentList = snapshot.documents.mapNotNull { doc ->
                    doc.toObject(Document::class.java)?.copy(id = doc.id)
                }
                _documents.value = documentList

            } catch (e: Exception) {
                Log.e("DocsVM", "Error fetching documents: ", e)
                _documents.value = emptyList()
            } finally {
                _isLoading.value = false
            }
        }
    }
    // ========================================================

    fun uploadDocument(fileUri: Uri, petId: String, petName: String, documentType: String, fileName: String) {
        _uploadState.value = UploadState.Loading
        val userId = auth.currentUser?.uid ?: run {
            _uploadState.value = UploadState.Error("Usuario no autenticado.")
            return
        }

        val storageRef = storage.reference.child("documents/$userId/${UUID.randomUUID()}-$fileName")

        viewModelScope.launch {
            try {
                // 1. Subimos el archivo a Firebase Storage
                storageRef.putFile(fileUri).await()
                // 2. Obtenemos la URL de descarga de forma segura
                val downloadUrl = storageRef.downloadUrl.await().toString()
                // 3. Creamos el objeto Document
                val document = Document(
                    userId = userId,
                    petId = petId,
                    petName = petName,
                    fileName = fileName,
                    downloadUrl = downloadUrl,
                    documentType = documentType
                )
                // 4. Guardamos la información en Firestore
                db.collection("documents").add(document).await()
                // 5. Notificamos y refrescamos
                _uploadState.value = UploadState.Success
                fetchDocuments()

            } catch (e: Exception) {
                Log.e("DocsVM", "Error en uploadDocument: ", e)
                _uploadState.value = UploadState.Error(e.message ?: "Error al subir el documento.")
            }
        }
    }

    fun resetUploadState() {
        _uploadState.value = UploadState.Idle
    }
}
