// Archivo: ui/VisitDetailActivity.kt
// VERSIÓN FINAL Y CORRECTA

package com.example.pawmedix.ui

import android.os.Bundle
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.pawmedix.data.Visit
import com.example.pawmedix.databinding.ActivityVisitDetailBinding
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.toObject
import java.text.SimpleDateFormat
import java.util.*

class VisitDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityVisitDetailBinding
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityVisitDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Configuración de la barra de herramientas con flecha de retroceso
        setSupportActionBar(binding.topAppBarVisitDetail)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val visitId = intent.getStringExtra("VISIT_ID")
        if (visitId == null) {
            Toast.makeText(this, "Error: No se recibió el ID de la visita.", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        loadVisitData(visitId)
    }

    private fun loadVisitData(visitId: String) {
        db.collection("visits").document(visitId)
            .get()
            .addOnSuccessListener { document ->
                if (document != null && document.exists()) {
                    val visit = document.toObject<Visit>()
                    if (visit != null) {
                        bindData(visit)
                    } else {
                        showErrorAndFinish("Error al procesar los datos de la visita.")
                    }
                } else {
                    showErrorAndFinish("No se encontró la visita.")
                }
            }
            .addOnFailureListener { e ->
                showErrorAndFinish("Error al cargar los datos: ${e.message}")
            }
    }

    private fun bindData(visit: Visit) {
        val dateFormat = SimpleDateFormat("dd 'de' MMMM 'de' yyyy", Locale.getDefault())
        binding.visitDateText.text = dateFormat.format(Date(visit.visitDate))
        binding.reasonText.text = visit.reason
        binding.diagnosisText.text = visit.diagnosis
    }

    private fun showErrorAndFinish(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
        finish()
    }

    // Maneja el clic en la flecha de retroceso de la barra de herramientas
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            finish()
            return true
        }
        return super.onOptionsItemSelected(item)
    }
}
