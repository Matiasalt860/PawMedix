// Archivo: viewmodel/LoginViewModel.kt
// VERSIÓN FINAL Y COMPLETA CON LÓGICA DE LOGIN Y REGISTRO

package com.example.pawmedix.viewmodel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pawmedix.data.User
import com.example.pawmedix.data.UserManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

// Enum para controlar el modo del formulario
enum class FormMode {
    LOGIN, REGISTER
}

// Estados para la UI, ahora incluye RegistrationSuccess
sealed class LoginState {
    object Idle : LoginState()
    object Loading : LoginState()
    object Success : LoginState()
    object RegistrationSuccess : LoginState() // Nuevo estado
    data class Error(val message: String) : LoginState()
}

class LoginViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    // Estado para el formulario (Login o Registro)
    private val _formMode = MutableLiveData(FormMode.LOGIN)
    val formMode: LiveData<FormMode> = _formMode

    private val _loginState = MutableLiveData<LoginState>(LoginState.Idle)
    val loginState: LiveData<LoginState> = _loginState

    fun toggleFormMode() {
        _formMode.value = if (_formMode.value == FormMode.LOGIN) FormMode.REGISTER else FormMode.LOGIN
        _loginState.value = LoginState.Idle // Resetea el estado al cambiar de modo
    }

    // FUNCIÓN DE LOGIN (ahora llamada 'login')
    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _loginState.value = LoginState.Error("Correo y contraseña no pueden estar vacíos.")
            return
        }
        _loginState.value = LoginState.Loading

        viewModelScope.launch {
            try {
                auth.signInWithEmailAndPassword(email, password).await()
                val userProfileLoaded = UserManager.loadCurrentUser()
                if (userProfileLoaded) {
                    _loginState.value = LoginState.Success
                } else {
                    _loginState.value = LoginState.Error("No se pudo cargar el perfil de usuario.")
                    auth.signOut()
                }
            } catch (e: Exception) {
                _loginState.value = LoginState.Error("Credenciales inválidas.")
            }
        }
    }

    // FUNCIÓN DE REGISTRO (NUEVA)
    fun register(email: String, password: String, passwordConfirmation: String) {
        if (email.isBlank() || password.isBlank()) {
            _loginState.value = LoginState.Error("Todos los campos son obligatorios.")
            return
        }
        if (password != passwordConfirmation) {
            _loginState.value = LoginState.Error("Las contraseñas no coinciden.")
            return
        }
        _loginState.value = LoginState.Loading

        viewModelScope.launch {
            try {
                // 1. Crear usuario en Firebase Authentication
                val authResult = auth.createUserWithEmailAndPassword(email, password).await()
                val firebaseUser = authResult.user

                if (firebaseUser != null) {
                    // 2. Crear el objeto User para Firestore
                    val newUser = User(
                        uid = firebaseUser.uid,
                        email = email,
                        role = "user", // Rol por defecto
                        firstName = "",
                        lastName = ""
                    )
                    // 3. Guardar el usuario en la colección 'users' de Firestore
                    db.collection("users").document(firebaseUser.uid).set(newUser).await()
                    _loginState.value = LoginState.RegistrationSuccess
                } else {
                    _loginState.value = LoginState.Error("No se pudo crear el usuario.")
                }
            } catch (e: FirebaseAuthUserCollisionException) {
                _loginState.value = LoginState.Error("El correo electrónico ya está en uso.")
            } catch (e: Exception) {
                Log.e("RegisterVM", "Error en el registro: ", e)
                _loginState.value = LoginState.Error(e.message ?: "Ocurrió un error inesperado.")
            }
        }
    }
}
