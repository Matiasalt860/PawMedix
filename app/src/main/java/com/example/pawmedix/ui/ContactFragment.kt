// Archivo: ui/ContactFragment.kt
// VERSIÓN FINAL CON LÓGICA PARA ENVIAR CORREO

package com.example.pawmedix.ui

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.pawmedix.R

class ContactFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Infla el layout para este fragmento
        val view = inflater.inflate(R.layout.fragment_contact, container, false)

        // Busca el botón en la vista inflada
        val sendEmailButton = view.findViewById<Button>(R.id.btnSendEmail)

        // Asigna el listener para manejar el clic
        sendEmailButton.setOnClickListener {
            sendEmail()
        }

        return view
    }

    private fun sendEmail() {
        // Define la dirección de correo a la que quieres que se envíen los correos
        val recipientEmail = "matias.quijadaecheverria@gmail.com" // <-- CAMBIA ESTO por tu email de soporte
        val subject = "Consulta desde la App PawMedix"

        // Crea el Intent con la acción SENDTO, que es específica para datos (como mailto:)
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            // El 'data' es la parte más importante, usa el esquema 'mailto:'
            data = Uri.parse("mailto:$recipientEmail")
            // Puedes pre-rellenar el asunto y el cuerpo del correo como extras
            putExtra(Intent.EXTRA_SUBJECT, subject)
            // putExtra(Intent.EXTRA_TEXT, "Hola, me gustaría...") // Opcional: para un cuerpo de correo predefinido
        }

        try {
            // Intenta iniciar la actividad
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            // Si no se encuentra ninguna app de correo, muestra un mensaje de error amigable.
            Toast.makeText(requireContext(), "No se encontró ninguna aplicación de correo electrónico.", Toast.LENGTH_SHORT).show()
        }
    }
}
