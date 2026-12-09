// Archivo: ui/MainPagerAdapter.kt
package com.example.pawmedix.ui

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter

class MainPagerAdapter(fragmentActivity: FragmentActivity) : FragmentStateAdapter(fragmentActivity) {

    override fun getItemCount(): Int = 3 // Tres pestañas: Info, Inicio, Contacto

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> InfoFragment()
            1 -> HomeFragment()
            2 -> ContactFragment()
            else -> throw IllegalStateException("Posición de fragmento inválida")
        }
    }
}
