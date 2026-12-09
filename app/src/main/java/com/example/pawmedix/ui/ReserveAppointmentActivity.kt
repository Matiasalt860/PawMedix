// Archivo: ui/ReserveAppointmentActivity.kt
package com.example.pawmedix.ui

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.pawmedix.data.Pet
import com.example.pawmedix.databinding.ActivityReserveAppointmentBinding
import com.example.pawmedix.viewmodel.AppointmentState
import com.example.pawmedix.viewmodel.AppointmentViewModel
import com.google.android.material.datepicker.MaterialDatePicker
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class ReserveAppointmentActivity : AppCompatActivity() {

    private lateinit var binding: ActivityReserveAppointmentBinding
    private val viewModel: AppointmentViewModel by viewModels()

    private var selectedPet: Pet? = null
    private var selectedDate: Date? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityReserveAppointmentBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupServiceSpinner()
        setupDatePicker()
        setupConfirmButton()

        observeViewModel()

        // Cargar las mascotas del usuario
        viewModel.fetchUserPets()
    }

    private fun setupToolbar() {
        binding.topAppBar.setNavigationOnClickListener {
            finish() // Cierra la actividad al presionar la flecha de atrás
        }
    }

    private fun setupDatePicker() {
        binding.dateEditText.setOnClickListener {
            val datePicker = MaterialDatePicker.Builder.datePicker()
                .setTitleText("Seleccionar Fecha")
                .setSelection(MaterialDatePicker.todayInUtcMilliseconds())
                .build()

            datePicker.addOnPositiveButtonClickListener { selection ->
                val calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
                calendar.timeInMillis = selection
                selectedDate = calendar.time

                val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                binding.dateEditText.setText(sdf.format(selectedDate!!))
            }

            datePicker.show(supportFragmentManager, "DATE_PICKER")
        }
    }

    private fun setupPetSpinner(pets: List<Pet>) {
        val petNames = pets.map { it.name }
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, petNames)
        binding.petAutoComplete.setAdapter(adapter)

        binding.petAutoComplete.setOnItemClickListener { parent, _, position, _ ->
            val petName = parent.getItemAtPosition(position) as String
            selectedPet = pets.find { it.name == petName }
        }
    }

    private fun setupServiceSpinner() {
        // Puedes obtener estos servicios desde Firestore en el futuro
        val services = listOf("Consulta General", "Vacunación", "Desparasitación", "Cirugía", "Urgencia")
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, services)
        binding.serviceAutoComplete.setAdapter(adapter)
    }

    private fun setupConfirmButton() {
        binding.btnConfirmReservation.setOnClickListener {
            val selectedService = binding.serviceAutoComplete.text.toString()

            if (selectedPet == null) {
                Toast.makeText(this, "Por favor, selecciona una mascota.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (selectedService.isBlank()) {
                Toast.makeText(this, "Por favor, selecciona un servicio.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (selectedDate == null) {
                Toast.makeText(this, "Por favor, selecciona una fecha.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Aquí puedes añadir la lógica para seleccionar una hora específica del día si quieres.
            // Por ahora, guardaremos solo la fecha.

            viewModel.createAppointment(
                petId = selectedPet!!.id,
                petName = selectedPet!!.name,
                service = selectedService,
                dateTime = selectedDate!!
            )
        }
    }

    private fun observeViewModel() {
        viewModel.userPets.observe(this) { pets ->
            if (pets.isNotEmpty()) {
                setupPetSpinner(pets)
            } else {
                Toast.makeText(this, "No tienes mascotas registradas. Añade una primero.", Toast.LENGTH_LONG).show()
                finish() // Cierra si no hay mascotas
            }
        }

        viewModel.appointmentState.observe(this) { state ->
            when (state) {
                is AppointmentState.Loading -> {
                    binding.progressBar.visibility = View.VISIBLE
                    binding.btnConfirmReservation.isEnabled = false
                }
                is AppointmentState.Success -> {
                    binding.progressBar.visibility = View.GONE
                    Toast.makeText(this, "¡Cita reservada con éxito!", Toast.LENGTH_LONG).show()
                    finish() // Cierra la pantalla y vuelve a MainActivity
                }
                is AppointmentState.Error -> {
                    binding.progressBar.visibility = View.GONE
                    binding.btnConfirmReservation.isEnabled = true
                    Toast.makeText(this, "Error: ${state.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}
