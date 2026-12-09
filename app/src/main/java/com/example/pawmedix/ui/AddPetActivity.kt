// Archivo: ui/AddPetActivity.kt
// VERSIÓN FINAL CON MATERIALDATEPICKER

package com.example.pawmedix.ui

import android.app.Activity
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.pawmedix.databinding.ActivityAddPetBinding
import com.example.pawmedix.viewmodel.AddPetState
import com.example.pawmedix.viewmodel.AddPetViewModel

// Imports necesarios para el DatePicker
import com.google.android.material.datepicker.MaterialDatePicker
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class AddPetActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddPetBinding
    private val addPetViewModel: AddPetViewModel by viewModels()
    // Variable para guardar la fecha seleccionada
    private var selectedBirthDate: Date? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddPetBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupDatePicker() // Nueva función para el calendario
        setupListeners()
        observeViewModel()
    }

    private fun setupToolbar() {
        binding.topAppBar.setNavigationOnClickListener {
            finish()
        }
    }

    // Nueva función para configurar y mostrar el MaterialDatePicker
    private fun setupDatePicker() {
        binding.birthDateEditText.setOnClickListener {
            val datePicker = MaterialDatePicker.Builder.datePicker()
                .setTitleText("Seleccionar Fecha de Nacimiento")
                .setSelection(MaterialDatePicker.todayInUtcMilliseconds())
                .build()

            datePicker.addOnPositiveButtonClickListener { selection ->
                val calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
                calendar.timeInMillis = selection
                selectedBirthDate = calendar.time

                val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                binding.birthDateEditText.setText(sdf.format(selectedBirthDate!!))
            }

            datePicker.show(supportFragmentManager, "BIRTH_DATE_PICKER")
        }
    }

    private fun setupListeners() {
        binding.btnAddPet.setOnClickListener {
            val name = binding.nameEditText.text.toString().trim()
            val species = binding.speciesEditText.text.toString().trim()
            val breed = binding.breedEditText.text.toString().trim()
            val ownerName = binding.ownerNameEditText.text.toString().trim()

            // Validar que se haya seleccionado una fecha
            if (selectedBirthDate == null) {
                Toast.makeText(this, "Por favor, selecciona la fecha de nacimiento.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Llamar al ViewModel con el objeto Date
            addPetViewModel.addPet(name, species, breed, selectedBirthDate, ownerName)
        }
    }

    private fun observeViewModel() {
        addPetViewModel.addPetState.observe(this) { state ->
            when (state) {
                is AddPetState.Loading -> {
                    binding.progressBar.visibility = View.VISIBLE
                    binding.btnAddPet.isEnabled = false
                }
                is AddPetState.Success -> {
                    binding.progressBar.visibility = View.GONE
                    Toast.makeText(this, "Mascota añadida con éxito", Toast.LENGTH_SHORT).show()
                    setResult(Activity.RESULT_OK)
                    finish()
                }
                is AddPetState.Error -> {
                    binding.progressBar.visibility = View.GONE
                    binding.btnAddPet.isEnabled = true
                    Toast.makeText(this, "Error: ${state.message}", Toast.LENGTH_LONG).show()
                }
                is AddPetState.Idle -> {
                    binding.progressBar.visibility = View.GONE
                    binding.btnAddPet.isEnabled = true
                }
            }
        }
    }
}
