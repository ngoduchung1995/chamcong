package com.example.tthnggic.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.tthnggic.R
import com.example.tthnggic.model.Worker
import com.google.android.material.button.MaterialButton

class WorkersAdapter(
    private val onEdit: (Worker) -> Unit,
    private val onDelete: (Worker) -> Unit
) : RecyclerView.Adapter<WorkersAdapter.VH>() {

    private val items = mutableListOf<Worker>()

    fun submit(list: List<Worker>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    class VH(parent: ViewGroup) : RecyclerView.ViewHolder(
        LayoutInflater.from(parent.context).inflate(R.layout.item_worker, parent, false)
    ) {
        val tvName: android.widget.TextView = itemView.findViewById(R.id.tvName)
        val tvMeta: android.widget.TextView = itemView.findViewById(R.id.tvMeta)
        val btnEdit: MaterialButton = itemView.findViewById(R.id.btnEdit)
        val btnDelete: MaterialButton = itemView.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH = VH(parent)

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val w = items[position]
        holder.tvName.text = w.fullName
        holder.tvMeta.text = "Code: ${w.code}  \\u2022  Team: ${w.team}"
        holder.btnEdit.setOnClickListener { onEdit(w) }
        holder.btnDelete.setOnClickListener { onDelete(w) }
    }
}