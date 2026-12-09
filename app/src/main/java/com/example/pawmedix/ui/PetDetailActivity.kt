// Archivo: ui/PetDetailActivity.kt
// VERSIÓN FINAL CON LÓGICA DE VISIBILIDAD DE BOTONES CORREGIDA

package com.example.pawmedix.ui

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.pawmedix.R
import com.example.pawmedix.data.UserManager
import com.example.pawmedix.databinding.ActivityPetDetailBinding
// Imports para tus adaptadores que faltaban en el código que proporcionaste
import com.example.pawmedix.viewmodel.PetDetailState
import com.example.pawmedix.viewmodel.PetDetailViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PetDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPetDetailBinding
    private val viewModel: PetDetailViewModel by viewModels()
    private var petId: String? = null

    // Declaración con los nombres de clase correctos
    private lateinit var visitAdapter: VisitAdapter
    private lateinit var vaccinationsAdapter: VaccinationsAdapter

    private val refreshLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            Toast.makeText(this, "Actualizando...", Toast.LENGTH_SHORT).show()
            petId?.let { viewModel.fetchPetDetails(it) }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPetDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.topAppBarDetail)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        petId = intent.getStringExtra("PET_ID")
        if (petId == null) {
            Toast.makeText(this, "Error: No se recibió ID de la mascota", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        binding.petInfoLayout.visibility = View.INVISIBLE

        // ===== SOLUCIÓN: La visibilidad de los botones de AGREGAR se controla aquí =====
        val isAdmin = UserManager.isAdmin()
        if (isAdmin) {
            // Si es admin, los botones son visibles
            binding.addVaccineButton.visibility = View.VISIBLE
            binding.fabAddItem.show()
        } else {
            // Si NO es admin, los botones se ocultan
            binding.addVaccineButton.visibility = View.GONE
            binding.fabAddItem.hide()
        }
        // =========================================================================

        setupRecyclerViews(isAdmin) // Pasamos la variable para no calcularla de nuevo
        setupListeners()
        observeViewModel()

        viewModel.fetchPetDetails(petId!!)
    }

    private fun setupRecyclerViews(isAdmin: Boolean) {
        // Inicializa el VisitAdapter con la lógica de visibilidad
        visitAdapter = VisitAdapter(
            emptyList(),
            onItemClick = { /* Lógica de clic */ },
            onDeleteClick = { visitId -> viewModel.deleteVisit(visitId) },
            showAdminActions = isAdmin
        )
        binding.visitsRecyclerView.layoutManager = LinearLayoutManager(this)
        binding.visitsRecyclerView.adapter = visitAdapter

        // Inicializa el VaccinationsAdapter
        vaccinationsAdapter = VaccinationsAdapter(
            emptyList(),
            onEditClick = { vaccine ->
                val intent = Intent(this, EditVaccineActivity::class.java)
                intent.putExtra("VACCINE_ID", vaccine.id)
                intent.putExtra("PET_ID", petId)
                refreshLauncher.launch(intent)
            },
            onDeleteClick = { vaccine -> viewModel.deleteVaccine(vaccine.id) },
            showAdminActions = isAdmin
        )
        binding.vaccinesRecyclerView.layoutManager = LinearLayoutManager(this)
        binding.vaccinesRecyclerView.adapter = vaccinationsAdapter
    }

    private fun setupListeners() {
        // Los listeners se asignan, pero los botones solo serán visibles para el admin
        binding.addVaccineButton.setOnClickListener {
            val intent = Intent(this, AddVaccineActivity::class.java)
            intent.putExtra("PET_ID", petId)
            refreshLauncher.launch(intent)
        }

        binding.fabAddItem.setOnClickListener {
            val intent = Intent(this, AddVisitActivity::class.java)
            intent.putExtra("PET_ID", petId)
            refreshLauncher.launch(intent)
        }
    }

    private fun observeViewModel() {
        viewModel.petDetailState.observe(this) { state ->
            binding.detailProgressBar.visibility = if (state is PetDetailState.Loading) View.VISIBLE else View.GONE

            if (state !is PetDetailState.Loading) {
                binding.petInfoLayout.visibility = View.VISIBLE
            }

            when (state) {
                is PetDetailState.Success -> {
                    binding.petNameDetail.text = state.pet.name
                    binding.speciesDetail.text = "Especie: ${state.pet.species}"
                    binding.breedDetail.text = "Raza: ${state.pet.breed}"
                    binding.ownerNameDetail.text = "Dueño: ${state.pet.ownerName}"

                    val birthDateValue = state.pet.birthDate
                    if (birthDateValue is Long) {
                        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                        binding.birthDateDetail.text = "Nacimiento: ${sdf.format(Date(birthDateValue))}"
                    } else {
                        binding.birthDateDetail.text = "Nacimiento: Fecha no válida"
                    }

                    visitAdapter.updateVisits(state.visits)
                    vaccinationsAdapter.updateVaccines(state.vaccines)

                    binding.emptyVisitsTextView.visibility = if (state.visits.isEmpty()) View.VISIBLE else View.GONE
                    binding.emptyVaccinesTextView.visibility = if (state.vaccines.isEmpty()) View.VISIBLE else View.GONE
                }
                is PetDetailState.Error -> {
                    Toast.makeText(this, state.message, Toast.LENGTH_LONG).show()
                }
                is PetDetailState.SubItemDeleteSuccess -> {
                    Toast.makeText(this, "Elemento eliminado.", Toast.LENGTH_SHORT).show()
                    petId?.let { viewModel.fetchPetDetails(it) }
                }
                is PetDetailState.DeleteSuccess -> {
                    Toast.makeText(this, "Mascota eliminada.", Toast.LENGTH_SHORT).show()
                    setResult(Activity.RESULT_OK)
                    finish()
                }
                else -> {}
            }
        }
    }

    // ===== LOS BOTONES DEL MENÚ SIEMPRE SON VISIBLES =====
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        // Solo se infla el menú. No hay lógica de visibilidad aquí.
        menuInflater.inflate(R.menu.detail_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        // La lógica de permisos se puede añadir aquí si es necesario, pero los botones son visibles.
        // En este caso, permitimos la acción para todos, pero las reglas de Firebase
        // (que son más seguras) se encargarán de denegar la escritura si el usuario no es admin.
        return when (item.itemId) {
            android.R.id.home -> {
                finish()
                true
            }
            R.id.action_edit_pet -> {
                // Dejamos que el admin edite, y si un usuario normal lo intenta, Firebase lo bloqueará.
                val intent = Intent(this, EditPetActivity::class.java)
                intent.putExtra("PET_ID", petId)
                refreshLauncher.launch(intent)
                true
            }
            R.id.action_delete_pet -> {
                // Dejamos que el admin elimine, y si un usuario normal lo intenta, Firebase lo bloqueará.
                petId?.let { viewModel.deletePet(it) }
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
