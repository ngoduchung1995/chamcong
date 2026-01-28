package com.example.tthnggic.ui.activity

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import com.example.tthnggic.R
import com.example.tthnggic.ui.adapter.CalendarAdapter
import com.google.android.material.button.MaterialButton
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

class CalendarActivity : AppCompatActivity() {

    private val monthFmt = DateTimeFormatter.ofPattern("MM/yyyy")
    private var currentYm: YearMonth = YearMonth.now()

    private lateinit var adapter: CalendarAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_calendar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Lịch"
        val tvMonth = findViewById<android.widget.TextView>(R.id.tvMonth)
        val rv = findViewById<androidx.recyclerview.widget.RecyclerView>(R.id.rvCalendar)
        rv.layoutManager = GridLayoutManager(this, 7)

        adapter = CalendarAdapter(
            onDayClick = { date ->
                startActivity(Intent(this, AttendanceActivity::class.java).apply {
                    putExtra(AttendanceActivity.EXTRA_DATE_ISO, date.toString())
                })
            }
        )
        rv.adapter = adapter

        fun render() {
            tvMonth.text = currentYm.atDay(1).format(monthFmt)
            adapter.submitMonth(currentYm)
        }

        findViewById<MaterialButton>(R.id.btnPrev).setOnClickListener {
            currentYm = currentYm.minusMonths(1)
            render()
        }
        findViewById<MaterialButton>(R.id.btnNext).setOnClickListener {
            currentYm = currentYm.plusMonths(1)
            render()
        }

        render()
    }
    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}