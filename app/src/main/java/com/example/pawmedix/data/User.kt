// Archivo: data/User.kt
// VERSIÓN FINAL CON EL CAMPO 'photoUrl' AÑADIDO

package com.example.pawmedix.data

import com.google.firebase.firestore.Exclude

// Añadimos el campo 'photoUrl' y nos aseguramos de que las propiedades sean 'var'
// para máxima compatibilidad con Firestore.
data class User(
    val uid: String = "",
    val email: String = "",
    var firstName: String = "",
    var lastName: String = "",
    val role: String = "user",
    // ===== CAMPO AÑADIDO AQUÍ =====
    var photoUrl: String = ""
    // ==============================
) {
    @get:Exclude
    val fullName: String
        get() = "$firstName $lastName".trim()
}
