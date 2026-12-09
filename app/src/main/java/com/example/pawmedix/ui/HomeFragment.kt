// Archivo: ui/HomeFragment.kt
// VERSIÓN FINAL CON LLAMADA A FETCH EN ONRESUME

package com.example.pawmedix.ui

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.viewpager2.widget.ViewPager2
import com.example.pawmedix.R
import com.example.pawmedix.databinding.FragmentHomeBinding
import com.example.pawmedix.viewmodel.PetsViewModel
import com.google.android.material.tabs.TabLayoutMediator

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val petsViewModel: PetsViewModel by activityViewModels()
    private lateinit var petsAdapter: PetsAdapter

    private lateinit var sliderHandler: Handler
    private lateinit var sliderRunnable: Runnable

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupImageSlider()
        observeViewModel()
        // No se llama a fetchPets() aquí para evitar duplicados
    }

    private fun setupRecyclerView() {
        petsAdapter = PetsAdapter(emptyList()) { pet ->
            val intent = Intent(requireActivity(), PetDetailActivity::class.java).apply {
                putExtra("PET_ID", pet.id)
            }
            startActivity(intent)
        }
        binding.petsRecyclerView.adapter = petsAdapter
        binding.petsRecyclerView.layoutManager = LinearLayoutManager(requireContext())
    }

    private fun observeViewModel() {
        petsViewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        petsViewModel.pets.observe(viewLifecycleOwner) { petList ->
            if (petList.isEmpty()) {
                binding.petsRecyclerView.visibility = View.GONE
                binding.emptyPetsTextView.visibility = View.VISIBLE
            } else {
                binding.petsRecyclerView.visibility = View.VISIBLE
                binding.emptyPetsTextView.visibility = View.GONE
                petsAdapter.updatePets(petList)
            }
        }
    }

    // onResume se llama cada vez que el fragment se vuelve visible para el usuario.
    // Es el lugar perfecto y seguro para refrescar los datos.
    override fun onResume() {
        super.onResume()
        // Le decimos al ViewModel que cargue/refresque la lista de mascotas.
        petsViewModel.fetchPets()

        if (::sliderHandler.isInitialized) {
            sliderHandler.postDelayed(sliderRunnable, 3000)
        }
    }

    override fun onPause() {
        super.onPause()
        if (::sliderHandler.isInitialized) {
            sliderHandler.removeCallbacks(sliderRunnable)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    // El resto de HomeFragment (setupImageSlider) no cambia...
    private fun setupImageSlider() {
        val images = listOf(R.drawable.pets_clinic1, R.drawable.pets_clinic2, R.drawable.pets_clinic3)
        val adapter = ImageSliderAdapter(images)
        binding.imageSliderViewPager.adapter = adapter
        TabLayoutMediator(binding.tabIndicator, binding.imageSliderViewPager) { _, _ -> }.attach()

        sliderHandler = Handler(Looper.getMainLooper())
        sliderRunnable = Runnable {
            var currentItem = binding.imageSliderViewPager.currentItem
            currentItem++
            binding.imageSliderViewPager.setCurrentItem(currentItem % images.size, true)
        }

        binding.imageSliderViewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                sliderHandler.removeCallbacks(sliderRunnable)
                sliderHandler.postDelayed(sliderRunnable, 3000)
            }
        })
    }
}
