// Archivo: ui/EditVaccineActivity.kt
// VERSIÓN FINAL Y CORRECTA CON PERMISOS BLINDADOS

package com.example.pawmedix.ui

import android.app.Activity
import android.app.DatePickerDialog
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.pawmedix.data.UserManager
import com.example.pawmedix.data.Vaccination
import com.example.pawmedix.databinding.ActivityEditVaccineBinding
import com.example.pawmedix.viewmodel.EditVaccineState
import com.example.pawmedix.viewmodel.EditVaccineViewModel
import java.text.SimpleDateFormat
import java.util.*

class EditVaccineActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditVaccineBinding
    private val viewModel: EditVaccineViewModel by viewModels()
    private var vaccineId: String? = null
    private var petId: String? = null
    private var selectedDate: Long = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditVaccineBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.topAppBarEditVaccine)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        vaccineId = intent.getStringExtra("VACCINE_ID")
        petId = intent.getStringExtra("PET_ID")

        if (vaccineId == null || petId == null) {
            Toast.makeText(this, "Error: Faltan datos para editar la vacuna.", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        // Aplicamos la lógica de permisos desde el principio.
        setupUiForUserRole()
        setupListeners()
        observeViewModel()

        viewModel.loadVaccine(vaccineId!!)
    }

    private fun setupUiForUserRole() {
        if (!UserManager.isAdmin()) {
            // SI NO ES ADMIN: Deshabilitamos todo.
            binding.topAppBarEditVaccine.title = "Detalle de Vacuna"
            binding.vaccineNameEditText.isEnabled = false
            binding.saveVaccineButton.visibility = View.GONE

            // --- CORRECCIÓN CLAVE ---
            // Deshabilitamos el TextInputLayout completo para la fecha.
            // Esto bloquea clics y foco, resolviendo el bug.
            binding.applicationDateLayout.isEnabled = false
        }
        // Si es admin, no hacemos nada, dejamos los valores por defecto del XML (todo habilitado).
    }

    private fun setupListeners() {
        // Asignamos el OnClickListener al TextInputLayout, no al EditText.
        binding.applicationDateLayout.setOnClickListener {
            // La comprobación de admin se hace aquí de nuevo por seguridad.
            if (UserManager.isAdmin()) {
                showDatePickerDialog()
            }
        }

        binding.saveVaccineButton.setOnClickListener {
            val vaccineName = binding.vaccineNameEditText.text.toString().trim()
            if (vaccineName.isEmpty()) {
                binding.vaccineNameLayout.error = "El nombre no puede estar vacío"
                return@setOnClickListener
            }
            binding.vaccineNameLayout.error = null

            val updatedVaccine = Vaccination(
                id = vaccineId!!,
                petId = petId!!,
                vaccineName = vaccineName,
                applicationDate = selectedDate
            )
            viewModel.updateVaccine(updatedVaccine)
        }
    }

    private fun observeViewModel() {
        viewModel.editVaccineState.observe(this) { state ->
            binding.editVaccineProgressBar.visibility = if (state is EditVaccineState.Loading) View.VISIBLE else View.GONE

            // Solo los admins pueden guardar, así que solo a ellos les afecta este cambio.
            if (UserManager.isAdmin()) {
                binding.saveVaccineButton.isEnabled = state !is EditVaccineState.Loading
            }

            when (state) {
                is EditVaccineState.Success -> {
                    // Llenamos el formulario con los datos. La lógica de permisos ya se aplicó en onCreate.
                    populateForm(state.vaccine)
                }
                is EditVaccineState.UpdateSuccess -> {
                    Toast.makeText(this, "Vacuna actualizada", Toast.LENGTH_SHORT).show()
                    setResult(Activity.RESULT_OK)
                    finish()
                }
                is EditVaccineState.Error -> {
                    Toast.makeText(this, "Error: ${state.message}", Toast.LENGTH_LONG).show()
                }
                is EditVaccineState.Loading -> {}
            }
        }
    }

    private fun populateForm(vaccine: Vaccination) {
        binding.vaccineNameEditText.setText(vaccine.vaccineName)
        selectedDate = vaccine.applicationDate
        val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        binding.applicationDateEditText.setText(dateFormat.format(Date(vaccine.applicationDate)))
    }

    private fun showDatePickerDialog() {
        val calendar = Calendar.getInstance().apply { timeInMillis = selectedDate }
        val datePickerDialog = DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                val selectedCalendar = Calendar.getInstance().apply { set(year, month, dayOfMonth) }
                selectedDate = selectedCalendar.timeInMillis
                val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                binding.applicationDateEditText.setText(dateFormat.format(selectedCalendar.time))
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
        datePickerDialog.show()
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            finish()
            return true
        }
        return super.onOptionsItemSelected(item)
    }
}
