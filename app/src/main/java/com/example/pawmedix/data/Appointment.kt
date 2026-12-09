// Archivo: data/Appointment.kt
package com.example.pawmedix.data

import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

data class Appointment(
    var id: String = "",
    val userId: String = "",
    val userName: String = "",
    val petId: String = "",
    val petName: String = "",
    val service: String = "", // "Consulta General", "Vacunación", etc.
    val dateTime: Date? = null, // Fecha y hora de la cita
    var status: String = "Pendiente", // "Pendiente", "Confirmada", "Cancelada", "Completada"
    @ServerTimestamp
    val creationTimestamp: Date? = null, // Fecha de creación de la reserva
    val notes: String = "" // Notas adicionales del usuario o del veterinario
)
