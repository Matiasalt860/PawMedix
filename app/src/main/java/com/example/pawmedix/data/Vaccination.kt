package com.example.pawmedix.data

import com.google.firebase.firestore.DocumentId

data class Vaccination(
    @DocumentId
    val id: String = "",
    val petId: String = "", // ID de la mascota a la que pertenece
    val vaccineName: String = "", // Nombre de la vacuna (Ej: Rabia, Parvovirus)
    val applicationDate: Long = 0L, // Timestamp de la fecha de aplicación
    val lotNumber: String = "" // Número de lote de la vacuna (opcional pero recomendado)
)
