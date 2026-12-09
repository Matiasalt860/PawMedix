// Archivo: ui/InfoFragment.kt
// VERSIÓN FINAL CON VIEWPAGER Y TABS INTERNOS

package com.example.pawmedix.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.pawmedix.databinding.FragmentInfoBinding
import com.google.android.material.tabs.TabLayoutMediator

class InfoFragment : Fragment() {

    private var _binding: FragmentInfoBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentInfoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Configurar el ViewPager y el Adapter
        val adapter = InfoPagerAdapter(this)
        binding.infoViewPager.adapter = adapter

        // Conectar el TabLayout con el ViewPager
        TabLayoutMediator(binding.infoTabLayout, binding.infoViewPager) { tab, position ->
            tab.text = when (position) {
                0 -> "Acerca de"
                1 -> "Soporte"
                2 -> "Versión"
                else -> null
            }
        }.attach()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
