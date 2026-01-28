package com.example.tthnggic.ui.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.tthnggic.R
import com.example.tthnggic.utils.LunarCalendarVN
import java.time.LocalDate
import java.time.YearMonth

class CalendarAdapter(
    private val onDayClick: (LocalDate) -> Unit
) : RecyclerView.Adapter<CalendarAdapter.VH>() {

    private val cells = mutableListOf<LocalDate?>()

    fun submitMonth(ym: YearMonth) {
        cells.clear()
        val first = ym.atDay(1)
        val daysInMonth = ym.lengthOfMonth()

        // Week starts Monday; LocalDate.dayOfWeek.value: Mon=1..Sun=7
        val leadingBlanks = first.dayOfWeek.value - 1
        repeat(leadingBlanks) { cells.add(null) }
        for (d in 1..daysInMonth) cells.add(ym.atDay(d))
        while (cells.size % 7 != 0) cells.add(null)

        notifyDataSetChanged()
    }

    class VH(parent: ViewGroup) : RecyclerView.ViewHolder(
        LayoutInflater.from(parent.context).inflate(R.layout.item_day, parent, false)
    ) {
        val tvSolar: android.widget.TextView = itemView.findViewById(R.id.tvSolar)
        val tvLunar: android.widget.TextView = itemView.findViewById(R.id.tvLunar)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH = VH(parent)

    override fun getItemCount(): Int = cells.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val date = cells[position]
        if (date == null) {
            holder.tvSolar.text = ""
            holder.tvLunar.text = ""
            holder.itemView.setBackgroundColor(Color.TRANSPARENT)
            holder.itemView.setOnClickListener(null)
            return
        }

        val lunar = LunarCalendarVN.solarToLunar(date)
        holder.tvSolar.text = date.dayOfMonth.toString()
        holder.tvLunar.text = "${lunar.day}/${lunar.month}${if (lunar.isLeap) "L" else ""}"

        val isToday = date == LocalDate.now()
        val isWeekend = date.dayOfWeek.value == 6 || date.dayOfWeek.value == 7

        // Simple highlighting, no heavy animations
        when {
            isToday -> holder.itemView.setBackgroundColor(Color.parseColor("#D1FAE5")) // light green
            isWeekend -> holder.itemView.setBackgroundColor(Color.parseColor("#FEE2E2")) // light red
            else -> holder.itemView.setBackgroundColor(Color.parseColor("#FFFFFF"))
        }

        holder.itemView.setOnClickListener { onDayClick(date) }
    }
}