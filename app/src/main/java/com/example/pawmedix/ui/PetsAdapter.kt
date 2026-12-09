// en /ui/PetsAdapter.kt
package com.example.pawmedix.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.pawmedix.data.Pet
import com.example.pawmedix.databinding.ItemPetBinding

// --- CAMBIO 1: AÑADIMOS EL LISTENER EN EL CONSTRUCTOR ---
class PetsAdapter(
    private var pets: List<Pet>,
    private val onItemClick: (Pet) -> Unit // Función que se ejecutará al hacer clic
) : RecyclerView.Adapter<PetsAdapter.PetViewHolder>() {

    // --- CAMBIO 2: PASAMOS EL LISTENER AL VIEWHOLDER ---
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PetViewHolder {
        val binding = ItemPetBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PetViewHolder(binding, onItemClick) // Pasamos la función
    }

    override fun onBindViewHolder(holder: PetViewHolder, position: Int) {
        holder.bind(pets[position])
    }

    override fun getItemCount(): Int = pets.size

    fun updatePets(newPets: List<Pet>) {
        pets = newPets
        notifyDataSetChanged()
    }

    // --- CAMBIO 3: EL VIEWHOLDER AHORA RECIBE Y USA EL LISTENER ---
    class PetViewHolder(
        private val binding: ItemPetBinding,
        private val onItemClick: (Pet) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(pet: Pet) {
            binding.petNameTextView.text = pet.name
            binding.petSpeciesTextView.text = "${pet.species} - ${pet.breed}"

            // Configuramos el clic listener para toda la vista del item
            binding.root.setOnClickListener {
                onItemClick(pet) // Ejecutamos la función lambda con la mascota actual
            }
        }
    }
}
