// Archivo: ui/AddVaccineActivity.kt
// CÓDIGO CORRECTO Y COMPLETO PARA ESTA ACTIVITY

package com.example.pawmedix.ui

import android.app.Activity
import android.app.DatePickerDialog
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.pawmedix.databinding.ActivityAddVaccineBinding
import com.example.pawmedix.viewmodel.AddVaccineState
import com.example.pawmedix.viewmodel.AddVaccineViewModel
import java.text.SimpleDateFormat
import java.util.*

class AddVaccineActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddVaccineBinding
    private val viewModel: AddVaccineViewModel by viewModels()
    private var petId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddVaccineBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Configuración de la Toolbar
        setSupportActionBar(binding.topAppBarAddVaccine)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        petId = intent.getStringExtra("PET_ID")
        if (petId == null) {
            Toast.makeText(this, "Error: No se recibió el ID de la mascota", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        setupListeners()
        observeViewModel()
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            finish()
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    private fun setupListeners() {
        binding.vaccineDateEditText.setOnClickListener { showDatePickerDialog() }

        binding.saveVaccineButton.setOnClickListener {
            val vaccineName = binding.vaccineNameEditText.text.toString().trim()
            val applicationDate = binding.vaccineDateEditText.text.toString().trim()

            if (vaccineName.isEmpty() || applicationDate.isEmpty()) {
                Toast.makeText(this, "Por favor, complete todos los campos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Pasamos los datos al ViewModel para que él haga el trabajo
            viewModel.saveVaccine(vaccineName, applicationDate, petId!!)
        }
    }

    private fun observeViewModel() {
        viewModel.addVaccineState.observe(this) { state ->
            binding.addVaccineProgressBar.visibility = if (state is AddVaccineState.Loading) View.VISIBLE else View.GONE
            binding.saveVaccineButton.isEnabled = state !is AddVaccineState.Loading

            when (state) {
                is AddVaccineState.Success -> {
                    Toast.makeText(this, "Vacuna guardada con éxito", Toast.LENGTH_SHORT).show()
                    // Notificamos a la actividad anterior (PetDetailActivity) que debe refrescar
                    setResult(Activity.RESULT_OK)
                    finish()
                }
                is AddVaccineState.Error -> {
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
            val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            binding.vaccineDateEditText.setText(dateFormat.format(selectedCalendar.time))
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH))

        datePickerDialog.show()
    }
}
