// Archivo: ui/DocumentsActivity.kt
// VERSIÓN FINAL CON DIÁLOGO DE SUBIDA REAL

package com.example.pawmedix.ui

import android.app.Activity
import android.content.Intent
import android.database.Cursor
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.view.LayoutInflater
import android.view.View
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.pawmedix.R
import com.example.pawmedix.data.Pet
import com.example.pawmedix.databinding.ActivityDocumentsBinding
import com.example.pawmedix.viewmodel.DocumentsViewModel
import com.example.pawmedix.viewmodel.UploadState
import com.google.android.material.textfield.TextInputLayout

class DocumentsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDocumentsBinding
    private val viewModel: DocumentsViewModel by viewModels()
    private lateinit var documentsAdapter: DocumentsAdapter

    private val filePickerLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.data?.let { uri ->
                viewModel.fetchUserPets() // Pedimos la lista de mascotas ANTES de mostrar el diálogo
                showUploadDialog(uri)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDocumentsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupRecyclerView()
        setupListeners()
        observeViewModel()

        viewModel.fetchDocuments()
    }

    private fun setupToolbar() { /* ... sin cambios ... */
        binding.topAppBar.setNavigationOnClickListener {
            finish()
        }
    }
    private fun setupRecyclerView() { /* ... sin cambios ... */
        documentsAdapter = DocumentsAdapter(emptyList()) { document ->
            if (document.downloadUrl.isNotBlank()) {
                try {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(document.downloadUrl))
                    startActivity(intent)
                } catch (e: Exception) {
                    Toast.makeText(this, "No se puede abrir el documento.", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "URL del documento no disponible.", Toast.LENGTH_SHORT).show()
            }
        }
        binding.documentsRecyclerView.apply {
            adapter = documentsAdapter
            layoutManager = LinearLayoutManager(this@DocumentsActivity)
        }
    }
    private fun setupListeners() { /* ... sin cambios ... */
        binding.fabAddDocument.setOnClickListener {
            val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
                type = "*/*"
            }
            filePickerLauncher.launch(intent)
        }
    }

    private fun observeViewModel() {
        /* ... la observación de isLoading y documents no cambia ... */
        viewModel.isLoading.observe(this) { isLoading ->
            if (viewModel.uploadState.value !is UploadState.Loading) {
                binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            }
        }

        viewModel.documents.observe(this) { documents ->
            if (documents.isEmpty()) {
                binding.documentsRecyclerView.visibility = View.GONE
                binding.emptyDocumentsTextView.visibility = View.VISIBLE
            } else {
                binding.documentsRecyclerView.visibility = View.VISIBLE
                binding.emptyDocumentsTextView.visibility = View.GONE
                documentsAdapter.updateDocuments(documents)
            }
        }


        // La observación de uploadState tampoco cambia
        viewModel.uploadState.observe(this) { state ->
            when (state) {
                is UploadState.Loading -> {
                    binding.progressBar.visibility = View.VISIBLE
                    binding.fabAddDocument.isEnabled = false
                }
                is UploadState.Success -> {
                    binding.progressBar.visibility = View.GONE
                    binding.fabAddDocument.isEnabled = true
                    Toast.makeText(this, "Documento subido con éxito.", Toast.LENGTH_LONG).show()
                    viewModel.resetUploadState()
                }
                is UploadState.Error -> {
                    binding.progressBar.visibility = View.GONE
                    binding.fabAddDocument.isEnabled = true
                    Toast.makeText(this, "Error: ${state.message}", Toast.LENGTH_LONG).show()
                    viewModel.resetUploadState()
                }
                is UploadState.Idle -> {
                    binding.fabAddDocument.isEnabled = true
                }
            }
        }
    }

    // ===== ESTA ES LA FUNCIÓN CLAVE MEJORADA =====
    private fun showUploadDialog(fileUri: Uri) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_upload_details, null)
        val petAutoComplete = dialogView.findViewById<AutoCompleteTextView>(R.id.dialogPetAutoComplete)
        val docTypeAutoComplete = dialogView.findViewById<AutoCompleteTextView>(R.id.dialogDocTypeAutoComplete)
        var selectedPet: Pet? = null

        // Configurar el desplegable de tipos de documento
        val docTypes = listOf("Laboratorio", "Certificado", "Radiografía", "Receta", "Otro")
        val docTypeAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, docTypes)
        docTypeAutoComplete.setAdapter(docTypeAdapter)

        // Observar la lista de mascotas del ViewModel
        viewModel.userPets.observe(this) { pets ->
            val petNames = pets.map { it.name }
            val petAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, petNames)
            petAutoComplete.setAdapter(petAdapter)

            petAutoComplete.setOnItemClickListener { _, _, position, _ ->
                selectedPet = pets[position]
            }
        }

        // Construir y mostrar el diálogo
        AlertDialog.Builder(this)
            .setTitle("Detalles del Documento")
            .setView(dialogView)
            .setPositiveButton("Subir") { _, _ ->
                val docType = docTypeAutoComplete.text.toString()
                val fileName = getFileName(fileUri) ?: "documento_desconocido"

                if (selectedPet == null || docType.isBlank()) {
                    Toast.makeText(this, "Por favor, completa todos los campos.", Toast.LENGTH_SHORT).show()
                } else {
                    viewModel.uploadDocument(fileUri, selectedPet!!.id, selectedPet!!.name, docType, fileName)
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
    // ===============================================

    private fun getFileName(uri: Uri): String? { /* ... sin cambios ... */
        var result: String? = null
        if (uri.scheme == "content") {
            val cursor: Cursor? = contentResolver.query(uri, null, null, null, null)
            cursor.use {
                if (it != null && it.moveToFirst()) {
                    val nameIndex = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (nameIndex != -1) {
                        result = it.getString(nameIndex)
                    }
                }
            }
        }
        if (result == null) {
            result = uri.path
            val cut = result?.lastIndexOf('/')
            if (cut != -1) {
                result = result?.substring(cut!! + 1)
            }
        }
        return result
    }
}
