// Archivo: ui/EditVisitActivity.kt
// VERSIÓN FINAL CON MENÚ DE ELIMINAR IMPLEMENTADO

package com.example.pawmedix.ui

import android.app.Activity
import android.app.DatePickerDialog
import android.content.Intent // <-- Import añadido
import android.os.Bundle
import android.view.Menu // <-- Import añadido
import android.view.MenuItem
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog // <-- Import añadido
import androidx.appcompat.app.AppCompatActivity
import com.example.pawmedix.R // <-- Import añadido
import com.example.pawmedix.data.Visit
import com.example.pawmedix.databinding.ActivityEditVisitBinding
import com.example.pawmedix.viewmodel.EditVisitState
import com.example.pawmedix.viewmodel.EditVisitViewModel
import java.text.SimpleDateFormat
import java.util.*

class EditVisitActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditVisitBinding
    private val viewModel: EditVisitViewModel by viewModels()
    private var visitId: String? = null
    private val calendar = Calendar.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditVisitBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.topAppBarEditVisit)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        visitId = intent.getStringExtra("VISIT_ID")
        if (visitId == null) {
            Toast.makeText(this, "Error: No se recibió el ID de la visita", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        setupListeners()
        observeViewModel()
        viewModel.fetchVisit(visitId!!)
    }

    // ===== PASO 3.5: FUNCIONES PARA MANEJAR EL MENÚ =====

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        // Infla (dibuja) el menú que creamos en la barra de la actividad.
        menuInflater.inflate(R.menu.edit_wind_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        // Gestiona los clics en los ítems del menú.
        return when (item.itemId) {
            // 1. Maneja el clic en la flecha de "atrás" (retroceder).
            android.R.id.home -> {
                finish()
                true
            }
            // 2. Maneja el clic en el ícono de eliminar.
            R.id.action_delete_visit -> {
                showDeleteVisitConfirmationDialog()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun showDeleteVisitConfirmationDialog() {
        AlertDialog.Builder(this)
            .setTitle("Eliminar Visita")
            .setMessage("¿Estás seguro de que deseas eliminar esta visita? La acción no se puede deshacer.")
            .setPositiveButton("Eliminar") { _, _ ->
                // Al confirmar, NO llamamos al ViewModel directamente.
                // En su lugar, preparamos un "resultado" para la pantalla anterior.
                val resultIntent = Intent().apply {
                    // Ponemos el ID de la visita a borrar en el resultado.
                    putExtra("VISIT_TO_DELETE_ID", visitId)
                }
                // Establecemos el resultado como OK y le pasamos el intent con el ID.
                setResult(Activity.RESULT_OK, resultIntent)
                // Cerramos esta pantalla.
                finish()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
    // ========================================================

    private fun observeViewModel() {
        viewModel.editVisitState.observe(this) { state ->
            when (state) {
                is EditVisitState.Success -> {
                    bindVisitData(state.visit)
                }
                is EditVisitState.UpdateSuccess -> {
                    Toast.makeText(this, "Visita actualizada", Toast.LENGTH_SHORT).show()
                    setResult(Activity.RESULT_OK)
                    finish()
                }
                is EditVisitState.Error -> {
                    Toast.makeText(this, "Error: ${state.message}", Toast.LENGTH_LONG).show()
                }

                else -> {}
            }
        }
    }

    private fun bindVisitData(visit: Visit) {
        calendar.timeInMillis = visit.visitDate
        updateDateInView()
        binding.reasonEditText.setText(visit.reason)
        binding.diagnosisEditText.setText(visit.diagnosis)
    }

    private fun setupListeners() {
        binding.visitDateEditText.setOnClickListener {
            showDatePickerDialog()
        }

        binding.saveVisitButton.setOnClickListener {
            val reason = binding.reasonEditText.text.toString().trim()
            val diagnosis = binding.diagnosisEditText.text.toString().trim()

            if (reason.isEmpty()) {
                binding.reasonLayout.error = "El motivo no puede estar vacío"
                return@setOnClickListener
            }
            binding.reasonLayout.error = null

            viewModel.updateVisit(visitId!!, calendar.timeInMillis, reason, diagnosis)
        }
    }

    private fun showDatePickerDialog() {
        val dateSetListener = DatePickerDialog.OnDateSetListener { _, year, month, dayOfMonth ->
            calendar.set(Calendar.YEAR, year)
            calendar.set(Calendar.MONTH, month)
            calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth)
            updateDateInView()
        }

        DatePickerDialog(
            this,
            dateSetListener,
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun updateDateInView() {
        val myFormat = "dd/MM/yyyy"
        val sdf = SimpleDateFormat(myFormat, Locale.US)
        binding.visitDateEditText.setText(sdf.format(calendar.time))
    }
}
