// Archivo: ui/ProfileActivity.kt
// VERSIÓN FINAL Y COMPLETA

package com.example.pawmedix.ui

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.observe
import com.bumptech.glide.Glide
import com.example.pawmedix.R
import com.example.pawmedix.data.User
import com.example.pawmedix.databinding.ActivityProfileBinding
import com.example.pawmedix.viewmodel.ProfileState
import com.example.pawmedix.viewmodel.ProfileViewModel

class ProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProfileBinding
    private val viewModel: ProfileViewModel by viewModels()

    private var newImageUri: Uri? = null

    private val imagePickerLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.data?.let { uri ->
                newImageUri = uri
                Glide.with(this)
                    .load(uri)
                    .circleCrop()
                    .into(binding.profileImageView)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.topAppBarProfile)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        setupListeners()
        observeViewModel()

        viewModel.loadUserProfile()
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            finish()
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    private fun setupListeners() {
        binding.profileImageView.setOnClickListener {
            val intent = Intent(Intent.ACTION_PICK)
            intent.type = "image/*"
            imagePickerLauncher.launch(intent)
        }

        binding.saveProfileButton.setOnClickListener {
            val firstName = binding.firstNameEditText.text.toString().trim()
            val lastName = binding.lastNameEditText.text.toString().trim()

            if (firstName.isBlank()) {
                binding.firstNameLayout.error = "El nombre no puede estar vacío"
                return@setOnClickListener
            }
            binding.firstNameLayout.error = null

            viewModel.updateUserProfile(firstName, lastName, newImageUri)
        }
    }

    private fun observeViewModel() {
        viewModel.profileState.observe(this) { state ->
            binding.profileProgressBar.visibility = if (state is ProfileState.Loading) View.VISIBLE else View.GONE
            binding.saveProfileButton.isEnabled = state !is ProfileState.Loading

            when (state) {
                is ProfileState.Success -> {
                    populateForm(state.user)
                }
                is ProfileState.UpdateSuccess -> {
                    Toast.makeText(this, "Perfil actualizado con éxito", Toast.LENGTH_SHORT).show()
                    setResult(Activity.RESULT_OK)
                    finish()
                }
                is ProfileState.Error -> {
                    Toast.makeText(this, "Error: ${state.message}", Toast.LENGTH_LONG).show()
                }
                else -> {}
            }
        }
    }

    private fun populateForm(user: User) {
        binding.firstNameEditText.setText(user.firstName)
        binding.lastNameEditText.setText(user.lastName)

        if (user.photoUrl.isNotBlank()) {
            Glide.with(this)
                .load(user.photoUrl)
                .placeholder(R.drawable.outline_account_circle_24)
                .error(R.drawable.outline_account_circle_24)
                .circleCrop()
                .into(binding.profileImageView)
        } else {
            binding.profileImageView.setImageResource(R.drawable.outline_account_circle_24)
        }
    }
}
