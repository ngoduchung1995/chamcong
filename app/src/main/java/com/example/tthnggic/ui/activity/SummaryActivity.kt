package com.example.tthnggic.ui.activity

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.tthnggic.R
import com.example.tthnggic.data.Repository
import com.example.tthnggic.ui.adapter.SummaryAdapter
import com.google.android.material.button.MaterialButton
import java.time.YearMonth
import java.time.format.DateTimeFormatter

class SummaryActivity : AppCompatActivity() {

    private lateinit var repo: Repository
    private lateinit var adapter: SummaryAdapter

    private var ym: YearMonth = YearMonth.now()
    private val monthFmt = DateTimeFormatter.ofPattern("MM/yyyy")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_summary)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Xem công hàng tháng"
        repo = Repository(this)

        val tv = findViewById<android.widget.TextView>(R.id.tvSummaryMonth)
        val rv = findViewById<androidx.recyclerview.widget.RecyclerView>(R.id.rvSummary)
        rv.layoutManager = LinearLayoutManager(this)
        adapter = SummaryAdapter()
        rv.adapter = adapter

        fun render() {
            tv.text = ym.atDay(1).format(monthFmt)
            val workers = repo.getWorkers()
            val totals = repo.getLunarMonthlyTotals(ym.year, ym.monthValue)
            adapter.submit(workers, totals)
        }

        findViewById<MaterialButton>(R.id.btnPrevMonth).setOnClickListener {
            ym = ym.minusMonths(1)
            render()
        }
        findViewById<MaterialButton>(R.id.btnNextMonth).setOnClickListener {
            ym = ym.plusMonths(1)
            render()
        }

        render()
    }
    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}