// Archivo: ui/VersionFragment.kt
package com.example.pawmedix.ui

import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.pawmedix.R

class VersionFragment : Fragment() {
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_version, container, false)
        val versionTextView = view.findViewById<TextView>(R.id.appVersionTextView)

        try {
            val packageInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                requireActivity().packageManager.getPackageInfo(requireActivity().packageName, PackageManager.PackageInfoFlags.of(0))
            } else {
                requireActivity().packageManager.getPackageInfo(requireActivity().packageName, 0)
            }
            versionTextView.text = "Versión ${packageInfo.versionName}"
        } catch (e: PackageManager.NameNotFoundException) {
            e.printStackTrace()
            versionTextView.text = "Versión no disponible"
        }

        return view
    }
}
