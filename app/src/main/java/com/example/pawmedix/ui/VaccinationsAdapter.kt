// Archivo: ui/VaccinationsAdapter.kt
// VERSIÓN FINAL CON PAQUETE CORREGIDO

package com.example.pawmedix.ui // <-- PAQUETE CORREGIDO

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.example.pawmedix.data.Vaccination
import com.example.pawmedix.databinding.ItemVaccineBinding
import java.text.SimpleDateFormat
import java.util.*

class VaccinationsAdapter(
    private var vaccines: List<Vaccination>,
    private val onEditClick: (Vaccination) -> Unit,
    private val onDeleteClick: (Vaccination) -> Unit,
    private val showAdminActions: Boolean
) : RecyclerView.Adapter<VaccinationsAdapter.VaccineViewHolder>() {

    inner class VaccineViewHolder(private val binding: ItemVaccineBinding) : RecyclerView.ViewHolder(binding.root) {

        fun bind(vaccine: Vaccination) {
            binding.vaccineNameTextView.text = vaccine.vaccineName
            val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            binding.vaccineDateTextView.text = dateFormat.format(Date(vaccine.applicationDate))

            if (showAdminActions) {
                binding.editVaccineButton.visibility = View.VISIBLE
                binding.deleteVaccineButton.visibility = View.VISIBLE
                binding.editVaccineButton.setOnClickListener { onEditClick(vaccine) }
                binding.deleteVaccineButton.setOnClickListener { onDeleteClick(vaccine) }
            } else {
                binding.editVaccineButton.visibility = View.GONE
                binding.deleteVaccineButton.visibility = View.GONE
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VaccineViewHolder {
        val binding = ItemVaccineBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VaccineViewHolder(binding)
    }

    override fun onBindViewHolder(holder: VaccineViewHolder, position: Int) {
        holder.bind(vaccines[position])
    }

    override fun getItemCount(): Int = vaccines.size

    fun updateVaccines(newVaccines: List<Vaccination>) {
        val diffCallback = VaccineDiffCallback(this.vaccines, newVaccines)
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        this.vaccines = newVaccines
        diffResult.dispatchUpdatesTo(this)
    }
}

private class VaccineDiffCallback(
    private val oldList: List<Vaccination>,
    private val newList: List<Vaccination>
) : DiffUtil.Callback() {
    override fun getOldListSize(): Int = oldList.size
    override fun getNewListSize(): Int = newList.size
    override fun areItemsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
        return oldList[oldItemPosition].id == newList[newItemPosition].id
    }
    override fun areContentsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
        return oldList[oldItemPosition] == newList[newItemPosition]
    }
}
