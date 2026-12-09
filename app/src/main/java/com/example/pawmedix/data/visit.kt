// en /data/Visit.kt
package com.example.pawmedix.data

import com.google.firebase.firestore.DocumentId

data class Visit(
    @DocumentId
    val id: String = "", // ID del documento de la visita
    val petId: String = "", // ID de la mascota a la que pertenece
    val visitDate: Long = 0L, // Timestamp de la fecha de la visita
    val reason: String = "", // Motivo de la visita
    val diagnosis: String = "", // Diagnóstico
    val treatment: String = "" // Tratamiento
)
