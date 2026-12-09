// Archivo: ui/VisitAdapter.kt
// VERSIÓN FINAL CON NOMBRE DE CLASE CORREGIDO Y LÓGICA DE VISIBILIDAD

package com.example.pawmedix.ui

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.example.pawmedix.R
import com.example.pawmedix.data.Visit
import com.example.pawmedix.databinding.ItemVisitBinding
import java.text.SimpleDateFormat
import java.util.*

// ===== CORRECCIÓN 1: El nombre de la clase ahora es 'VisitAdapter' (singular) y recibe 'showAdminActions' =====
class VisitAdapter(
    private var visits: List<Visit>,
    private val onItemClick: (Visit) -> Unit,
    private val onDeleteClick: (String) -> Unit,
    private val showAdminActions: Boolean // Flag añadido
) : RecyclerView.Adapter<VisitAdapter.VisitViewHolder>() {

    inner class VisitViewHolder(
        private val binding: ItemVisitBinding,
        private val context: Context
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(visit: Visit) {
            val dateFormat = SimpleDateFormat("dd 'de' MMMM 'de' yyyy", Locale.getDefault())
            binding.visitDateTextView.text = dateFormat.format(Date(visit.visitDate))
            binding.reasonTextView.text = context.getString(R.string.visit_reason_label, visit.reason)
            binding.diagnosisTextView.text = context.getString(R.string.visit_diagnosis_label, visit.diagnosis)

            itemView.setOnClickListener { onItemClick(visit) }

            // ===== SOLUCIÓN: Se condiciona el acceso y la visibilidad del botón =====
            if (showAdminActions) {
                binding.deleteButton.visibility = View.VISIBLE
                binding.deleteButton.setOnClickListener { onDeleteClick(visit.id) }
            } else {
                binding.deleteButton.visibility = View.GONE
            }
            // =====================================================================
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VisitViewHolder {
        val binding = ItemVisitBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VisitViewHolder(binding, parent.context)
    }

    override fun onBindViewHolder(holder: VisitViewHolder, position: Int) {
        holder.bind(visits[position])
    }

    override fun getItemCount(): Int = visits.size

    fun updateVisits(newVisits: List<Visit>) {
        val diffCallback = VisitDiffCallback(this.visits, newVisits)
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        this.visits = newVisits
        diffResult.dispatchUpdatesTo(this)
    }
}

private class VisitDiffCallback(
    private val oldList: List<Visit>,
    private val newList: List<Visit>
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
