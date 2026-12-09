// Archivo: data/Document.kt
package com.example.pawmedix.data

import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

data class Document(
    var id: String = "",
    val userId: String = "",
    val petId: String = "",
    val petName: String = "",
    val fileName: String = "", // Nombre del archivo original
    val downloadUrl: String = "", // URL para descargar el archivo desde Firebase Storage
    val documentType: String = "Laboratorio", // "Laboratorio", "Certificado", "Radiografía", etc.

    @ServerTimestamp
    val uploadDate: Date? = null // Fecha de subida
)
