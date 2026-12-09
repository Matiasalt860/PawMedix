// Archivo: ui/AddVisitActivity.kt
// VERSIÓN COMPLETA Y CORRECTA CON TOOLBAR FUNCIONAL

package com.example.pawmedix.ui

import android.app.Activity
import android.app.DatePickerDialog
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.pawmedix.data.Visit
import com.example.pawmedix.databinding.ActivityAddVisitBinding
import com.example.pawmedix.viewmodel.AddVisitState
import com.example.pawmedix.viewmodel.AddVisitViewModel
import java.text.SimpleDateFormat
import java.util.*

class AddVisitActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddVisitBinding
    private val viewModel: AddVisitViewModel by viewModels()

    private var petId: String? = null
    private var selectedVisitDate: Long = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddVisitBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // ===== CONFIGURACIÓN DE LA TOOLBAR (FASE 5) =====
        // 1. Le decimos a la Activity que nuestra Toolbar es la barra de acción oficial.
        //    El ID 'topAppBarAddVisit' viene de tu layout activity_add_visit.xml.
        setSupportActionBar(binding.topAppBarAddVisit)
        // 2. Mostramos el botón de "atrás" (la flecha).
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        // ===============================================

        petId = intent.getStringExtra("PET_ID")
        if (petId == null) {
            Toast.makeText(this, "Error: No se recibió el ID de la mascota", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        setupListeners()
        observeViewModel()
    }

    // ===== MANEJO DE CLIC EN LA TOOLBAR (FASE 5) =====
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        // Se activa cuando el usuario presiona un ítem del menú (la flecha de atrás).
        if (item.itemId == android.R.id.home) {
            finish() // Cierra la actividad y vuelve a la pantalla anterior.
            return true
        }
        return super.onOptionsItemSelected(item)
    }
    // ===============================================

    private fun setupListeners() {
        binding.visitDateEditText.setOnClickListener { showDatePickerDialog() }

        binding.saveVisitButton.setOnClickListener {
            val visit = Visit(
                petId = petId!!,
                visitDate = selectedVisitDate,
                reason = binding.reasonEditText.text.toString().trim(),
                diagnosis = binding.diagnosisEditText.text.toString().trim()
            )
            viewModel.saveVisit(visit)
        }
    }

    private fun observeViewModel() {
        viewModel.addVisitState.observe(this) { state ->
            binding.addVisitProgressBar.visibility = if (state is AddVisitState.Loading) View.VISIBLE else View.GONE
            binding.saveVisitButton.isEnabled = state !is AddVisitState.Loading

            when (state) {
                is AddVisitState.Success -> {
                    Toast.makeText(this, "Visita guardada con éxito", Toast.LENGTH_SHORT).show()
                    setResult(Activity.RESULT_OK)
                    finish()
                }
                is AddVisitState.Error -> {
                    Toast.makeText(this, "Error: ${state.message}", Toast.LENGTH_LONG).show()
                }
                else -> {}
            }
        }
    }

    private fun showDatePickerDialog() {
        val calendar = Calendar.getInstance()
        val datePickerDialog = DatePickerDialog(this, { _, year, month, day ->
            val selectedCalendar = Calendar.getInstance().apply { set(year, month, day) }
            selectedVisitDate = selectedCalendar.timeInMillis
            val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            binding.visitDateEditText.setText(dateFormat.format(selectedCalendar.time))
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH))

        datePickerDialog.show()
    }
}
