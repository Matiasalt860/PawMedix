// Archivo: data/UserManager.kt
// VERSIÓN FINAL MÁS ROBUSTA

package com.example.pawmedix.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

object UserManager {
    private var currentUser: User? = null
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    suspend fun loadCurrentUser(): Boolean { // Ahora devuelve un Booleano
        val firebaseUser = auth.currentUser
        if (firebaseUser != null) {
            return try {
                val document = db.collection("users").document(firebaseUser.uid).get().await()
                currentUser = document.toObject(User::class.java)
                currentUser != null // Devuelve true si el usuario se cargó, false si no
            } catch (e: Exception) {
                currentUser = null
                false // Devuelve false si hubo un error
            }
        }
        currentUser = null
        return false // Devuelve false si no hay usuario autenticado
    }

    fun getCurrentUser(): User? {
        return currentUser
    }

    fun isAdmin(): Boolean {
        return currentUser?.role == "admin"
    }

    fun clear() {
        currentUser = null
    }
}
