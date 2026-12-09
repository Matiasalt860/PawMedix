// Archivo: ui/InfoPagerAdapter.kt
package com.example.pawmedix.ui

import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter

class InfoPagerAdapter(fragment: Fragment) : FragmentStateAdapter(fragment) {

    override fun getItemCount(): Int = 3 // El número de pestañas/páginas

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> AboutFragment()
            1 -> SupportFragment()
            2 -> VersionFragment()
            else -> throw IllegalStateException("Posición de fragmento inválida")
        }
    }
}
