// Archivo: ui/InfoActivity.kt
package com.example.pawmedix.ui

import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.pawmedix.databinding.ActivityInfoBinding

class InfoActivity : AppCompatActivity() {

    private lateinit var binding: ActivityInfoBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityInfoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Configurar la barra superior para que el botón de atrás funcione
        binding.topAppBar.setNavigationOnClickListener {
            finish() // Cierra la actividad actual y vuelve a la anterior
        }

        // Mostrar la versión de la aplicación
        try {
            val pInfo: PackageInfo = packageManager.getPackageInfo(packageName, 0)
            val version = pInfo.versionName
            binding.appVersionTextView.text = "Versión $version"
        } catch (e: PackageManager.NameNotFoundException) {
            e.printStackTrace()
            binding.appVersionTextView.text = "Versión no disponible"
        }
    }
}
