// Archivo: data/Pet.kt
// VERSIÓN FINAL Y ROBUSTA CON CORRECCIÓN DE SMART CAST

package com.example.pawmedix.data

import com.google.firebase.Timestamp
import com.google.firebase.firestore.Exclude
import java.util.Date

// data class con constructor vacío y propiedades 'var' para máxima compatibilidad.
data class Pet(
    @get:Exclude var id: String = "",
    var userId: String = "",
    var name: String = "",
    var species: String = "",
    var breed: String = "",
    // birthDate es 'Any?' para que Firestore pueda leer datos antiguos (String) y nuevos (Timestamp).
    var birthDate: Any? = null,
    var ownerName: String = "",
    var photoUrl: String = ""
) {
    // ===== ESTA ES LA FUNCIÓN CRÍTICA CORREGIDA =====
    @Exclude
    fun getBirthDateAsDate(): Date? {
        // Copiamos la propiedad mutable a una variable local inmutable.
        // Esto le garantiza al compilador que el tipo no cambiará dentro del 'when'.
        val localBirthDate = birthDate

        return when (localBirthDate) {
            is Timestamp -> localBirthDate.toDate() // Ahora el smart cast es seguro y funciona
            is Long -> Date(localBirthDate)         // Ahora el smart cast es seguro y funciona
            is String -> {
                // Por ahora, para evitar crasheos con datos antiguos, devolvemos null.
                // Si supieras el formato exacto del String, podrías convertirlo aquí.
                null
            }
            else -> null // Si es nulo o cualquier otra cosa, devuelve null
        }
    }
    // =======================================================
}
