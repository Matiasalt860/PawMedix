// Archivo: ui/DocumentsAdapter.kt
package com.example.pawmedix.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.pawmedix.data.Document
import com.example.pawmedix.databinding.ItemDocumentBinding
import java.text.SimpleDateFormat
import java.util.Locale

class DocumentsAdapter(
    private var documents: List<Document>,
    private val onItemClick: (Document) -> Unit
) : RecyclerView.Adapter<DocumentsAdapter.DocumentViewHolder>() {

    inner class DocumentViewHolder(val binding: ItemDocumentBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(document: Document) {
            binding.fileNameTextView.text = document.fileName
            binding.petNameAndTypeTextView.text = "Para: ${document.petName} - ${document.documentType}"

            val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            binding.uploadDateTextView.text = if (document.uploadDate != null) {
                "Subido el: ${sdf.format(document.uploadDate)}"
            } else {
                "Fecha no disponible"
            }

            itemView.setOnClickListener {
                onItemClick(document)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DocumentViewHolder {
        val binding = ItemDocumentBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return DocumentViewHolder(binding)
    }

    override fun onBindViewHolder(holder: DocumentViewHolder, position: Int) {
        holder.bind(documents[position])
    }

    override fun getItemCount(): Int = documents.size

    fun updateDocuments(newDocuments: List<Document>) {
        documents = newDocuments
        notifyDataSetChanged()
    }
}
