package com.example.tthnggic.ui.adapter

import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.RadioButton
import android.widget.RadioGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.tthnggic.R
import com.example.tthnggic.model.AttendanceEntry
import com.example.tthnggic.model.WorkAmount
import com.example.tthnggic.model.Worker
import com.google.android.material.textfield.TextInputEditText
import java.time.LocalDate

class AttendanceAdapter(
    private val workers: List<Worker>,
    existing: Map<String, AttendanceEntry>,
    private val defaultAmount: WorkAmount
) : RecyclerView.Adapter<AttendanceAdapter.VH>() {

    private val amounts = mutableMapOf<String, WorkAmount>()
    private val notes = mutableMapOf<String, String>()

    init {
        for (w in workers) {
            val e = existing[w.id]
            amounts[w.id] = e?.amount ?: defaultAmount
            notes[w.id] = e?.note ?: ""
        }
    }

    class VH(parent: ViewGroup) : RecyclerView.ViewHolder(
        LayoutInflater.from(parent.context).inflate(R.layout.item_attendance, parent, false)
    ) {
        val tvName: android.widget.TextView = itemView.findViewById(R.id.tvWorkerName)
        val tvMeta: android.widget.TextView = itemView.findViewById(R.id.tvWorkerMeta)
        val rg: RadioGroup = itemView.findViewById(R.id.rgAmount)
        val rbAbsent: RadioButton = itemView.findViewById(R.id.rbAbsent)
        val rbHalf: RadioButton = itemView.findViewById(R.id.rbHalf)
        val rbPresent: RadioButton = itemView.findViewById(R.id.rbPresent)
        val etNote: TextInputEditText = itemView.findViewById(R.id.etNote)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH = VH(parent)

    override fun getItemCount(): Int = workers.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val w = workers[position]
        holder.tvName.text = w.fullName
        holder.tvMeta.text = "Code: ${w.code}  \\u2022  Team: ${w.team}"

        // Avoid accumulating old listeners on recycled views
        holder.rg.setOnCheckedChangeListener(null)

        when (amounts[w.id] ?: defaultAmount) {
            WorkAmount.ABSENT -> holder.rbAbsent.isChecked = true
            WorkAmount.HALF -> holder.rbHalf.isChecked = true
            WorkAmount.PRESENT -> holder.rbPresent.isChecked = true
        }

        holder.rg.setOnCheckedChangeListener { _, checkedId ->
            amounts[w.id] = when (checkedId) {
                R.id.rbAbsent -> WorkAmount.ABSENT
                R.id.rbHalf -> WorkAmount.HALF
                else -> WorkAmount.PRESENT
            }
        }

        holder.etNote.setText(notes[w.id].orEmpty())
        holder.etNote.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                notes[w.id] = s?.toString().orEmpty()
            }
            override fun afterTextChanged(s: Editable?) = Unit
        })
    }

    /**
     * Collect current UI state into entries list to persist into JSON.
     */
    fun collect(date: LocalDate): List<AttendanceEntry> {
        val key = date.toString() // yyyy-MM-dd
        return workers.map { w ->
            AttendanceEntry(
                workerId = w.id,
                dateKey = key,
                amount = amounts[w.id] ?: defaultAmount,
                note = notes[w.id].orEmpty()
            )
        }
    }
}