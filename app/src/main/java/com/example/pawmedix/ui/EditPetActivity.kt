// Archivo: ui/EditPetActivity.kt
// VERSIÓN FINAL USANDO getBirthDateAsDate()

package com.example.pawmedix.ui

import android.app.Activity
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.pawmedix.data.Pet
import com.example.pawmedix.databinding.ActivityAddPetBinding
import com.example.pawmedix.viewmodel.EditPetState
import com.example.pawmedix.viewmodel.EditPetViewModel
import com.google.android.material.datepicker.MaterialDatePicker
import java.text.SimpleDateFormat
import java.util.*

class EditPetActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddPetBinding
    private val viewModel: EditPetViewModel by viewModels()
    private var petId: String? = null
    private var selectedBirthDate: Date? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        // ... (onCreate no necesita cambios)
        super.onCreate(savedInstanceState)
        binding = ActivityAddPetBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.topAppBar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        petId = intent.getStringExtra("PET_ID")
        if (petId == null) {
            Toast.makeText(this, "Error: No se recibió ID de la mascota", Toast.LENGTH_LONG).show()
            finish()
            return
        }
        setupDatePicker()
        setupListeners()
        observeViewModel()
        viewModel.loadPet(petId!!)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        // ... (onOptionsItemSelected no necesita cambios)
        if (item.itemId == android.R.id.home) {
            finish()
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    private fun setupDatePicker() {
        // ... (setupDatePicker no necesita cambios)
        binding.birthDateEditText.setOnClickListener {
            val selection = selectedBirthDate?.time ?: MaterialDatePicker.todayInUtcMilliseconds()
            val datePicker = MaterialDatePicker.Builder.datePicker()
                .setTitleText("Seleccionar Fecha de Nacimiento")
                .setSelection(selection)
                .build()
            datePicker.addOnPositiveButtonClickListener { newSelection ->
                val calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
                calendar.timeInMillis = newSelection
                selectedBirthDate = calendar.time
                val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                binding.birthDateEditText.setText(sdf.format(selectedBirthDate!!))
            }
            datePicker.show(supportFragmentManager, "EDIT_BIRTH_DATE_PICKER")
        }
    }

    private fun setupListeners() {
        // ... (setupListeners no necesita cambios)
        binding.btnAddPet.setOnClickListener {
            val name = binding.nameEditText.text.toString().trim()
            val species = binding.speciesEditText.text.toString().trim()
            val breed = binding.breedEditText.text.toString().trim()
            val ownerName = binding.ownerNameEditText.text.toString().trim()
            if (selectedBirthDate == null) {
                Toast.makeText(this, "Por favor, selecciona una fecha de nacimiento.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            viewModel.updatePet(petId!!, name, species, breed, ownerName, selectedBirthDate)
        }
    }

    private fun observeViewModel() {
        // ... (la lógica de observeViewModel no cambia)
        viewModel.editPetState.observe(this) { state ->
            binding.progressBar.visibility = if (state is EditPetState.Loading) View.VISIBLE else View.GONE
            binding.btnAddPet.isEnabled = state !is EditPetState.Loading
            when (state) {
                is EditPetState.Success -> populateForm(state.pet)
                is EditPetState.UpdateSuccess -> {
                    Toast.makeText(this, "Mascota actualizada con éxito", Toast.LENGTH_SHORT).show()
                    setResult(Activity.RESULT_OK)
                    finish()
                }
                is EditPetState.Error -> Toast.makeText(this, "Error: ${state.message}", Toast.LENGTH_LONG).show()
                else -> {}
            }
        }
    }

    private fun populateForm(pet: Pet) {
        binding.topAppBar.title = "Editar Mascota"
        binding.btnAddPet.text = "Guardar Cambios"
        binding.nameEditText.setText(pet.name)
        binding.speciesEditText.setText(pet.species)
        binding.breedEditText.setText(pet.breed)
        binding.ownerNameEditText.setText(pet.ownerName)

        // ===== CAMBIO CLAVE AQUÍ =====
        // Usamos la nueva función de ayuda para obtener la fecha
        selectedBirthDate = pet.getBirthDateAsDate()
        if (selectedBirthDate != null) {
            val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            binding.birthDateEditText.setText(dateFormat.format(selectedBirthDate!!))
        } else {
            binding.birthDateEditText.setText("")
        }
    }
}
