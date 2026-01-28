

// `app/src/main/java/com/example/tthnggic/ui/adapter/ProjectsAdapter.kt`
package com.example.tthnggic.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.tthnggic.databinding.ItemProjectBinding
import com.example.tthnggic.model.Project

class ProjectsAdapter(
    private val onClick: (Long) -> Unit,
    private val onDelete: (Long) -> Unit
) : RecyclerView.Adapter<ProjectsAdapter.VH>() {

    private val items = mutableListOf<Project>()

    fun submit(data: List<Project>) {
        items.clear()
        items.addAll(data)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemProjectBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(items[position])
    override fun getItemCount(): Int = items.size

    inner class VH(private val b: ItemProjectBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(p: Project) {
            b.tvName.text = p.name
            b.tvSub.text = "${p.address} · ${p.ownerName}"
            b.root.setOnClickListener { onClick(p.id) }
            b.btnDelete.setOnClickListener { onDelete(p.id) }
        }
    }
}