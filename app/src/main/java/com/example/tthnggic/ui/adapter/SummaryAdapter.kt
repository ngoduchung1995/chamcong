package com.example.tthnggic.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.tthnggic.R
import com.example.tthnggic.model.Worker

class SummaryAdapter : RecyclerView.Adapter<SummaryAdapter.VH>() {

    data class Row(val worker: Worker, val total: Double)

    private val rows = mutableListOf<Row>()

    fun submit(workers: List<Worker>, totals: Map<String, Double>) {
        rows.clear()
        rows.addAll(
            workers.map { w -> Row(w, totals[w.id] ?: 0.0) }
                .sortedByDescending { it.total }
        )
        notifyDataSetChanged()
    }

    class VH(parent: ViewGroup) : RecyclerView.ViewHolder(
        LayoutInflater.from(parent.context).inflate(R.layout.item_summary, parent, false)
    ) {
        val tvName: android.widget.TextView = itemView.findViewById(R.id.tvSummaryName)
        val tvMeta: android.widget.TextView = itemView.findViewById(R.id.tvSummaryMeta)
        val tvTotal: android.widget.TextView = itemView.findViewById(R.id.tvSummaryTotal)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH = VH(parent)

    override fun getItemCount(): Int = rows.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val r = rows[position]
        holder.tvName.text = r.worker.fullName
        holder.tvMeta.text = "Code: ${r.worker.code}  \\u2022  Team: ${r.worker.team}"
        holder.tvTotal.text = String.format("%.1f", r.total)
    }
}