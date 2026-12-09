// Archivo: ui/LoginActivity.kt
// CÓDIGO FINAL Y SINCRONIZADO

package com.example.pawmedix.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.pawmedix.databinding.ActivityLoginBinding
import com.example.pawmedix.viewmodel.FormMode
import com.example.pawmedix.viewmodel.LoginState
import com.example.pawmedix.viewmodel.LoginViewModel

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private val loginViewModel: LoginViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupListeners()
        observeViewModel()
    }

    private fun setupListeners() {
        binding.loginButton.setOnClickListener {
            val email = binding.emailEditText.text.toString().trim()
            val password = binding.passwordEditText.text.toString().trim()
            val passwordConfirmation = binding.passwordConfirmEditText.text.toString().trim()

            if (loginViewModel.formMode.value == FormMode.LOGIN) {
                loginViewModel.login(email, password)
            } else {
                loginViewModel.register(email, password, passwordConfirmation)
            }
        }

        binding.toggleModeTextView.setOnClickListener {
            loginViewModel.toggleFormMode()
        }
    }

    private fun observeViewModel() {
        loginViewModel.loginState.observe(this) { state ->
            binding.progressBar.visibility = if (state is LoginState.Loading) View.VISIBLE else View.GONE
            binding.loginButton.isEnabled = state !is LoginState.Loading

            when (state) {
                is LoginState.Success -> {
                    Toast.makeText(this, "¡Bienvenido!", Toast.LENGTH_SHORT).show()
                    navigateToMain()
                }
                is LoginState.RegistrationSuccess -> {
                    Toast.makeText(this, "Registro exitoso. Ahora inicia sesión.", Toast.LENGTH_LONG).show()
                    binding.emailEditText.text?.clear()
                    binding.passwordEditText.text?.clear()
                    binding.passwordConfirmEditText.text?.clear()
                    // Cambia automáticamente al modo de login
                    loginViewModel.toggleFormMode()
                }
                is LoginState.Error -> {
                    Toast.makeText(this, "Error: ${state.message}", Toast.LENGTH_LONG).show()
                }
                else -> {} // No hacer nada en Idle
            }
        }

        loginViewModel.formMode.observe(this) { mode ->
            updateUiForMode(mode)
        }
    }

    private fun updateUiForMode(mode: FormMode) {
        if (mode == FormMode.LOGIN) {
            binding.titleTextView.text = "Bienvenido a PawMedix"
            binding.loginButton.text = "Iniciar Sesión"
            binding.toggleModeTextView.text = "¿No tienes una cuenta? Regístrate aquí"
            binding.passwordConfirmLayout.visibility = View.GONE
        } else {
            binding.titleTextView.text = "Crea una Cuenta Nueva"
            binding.loginButton.text = "Registrarse"
            binding.toggleModeTextView.text = "¿Ya tienes una cuenta? Inicia sesión"
            binding.passwordConfirmLayout.visibility = View.VISIBLE
        }
    }

    private fun navigateToMain() {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
        finish()
    }
}
