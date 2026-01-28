package com.example.tthnggic.ui.activity
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.tthnggic.R
import com.example.tthnggic.data.Repository
import com.example.tthnggic.model.AttendanceEntry
import com.example.tthnggic.ui.adapter.AttendanceAdapter
import com.google.android.material.button.MaterialButton
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import com.google.android.material.appbar.MaterialToolbar


class AttendanceActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_DATE_ISO = "extra_date_iso" // yyyy-MM-dd
    }

    private val viewFmt = DateTimeFormatter.ofPattern("dd/MM/yyyy")

    private lateinit var repo: Repository
    private lateinit var adapter: AttendanceAdapter
    private lateinit var date: LocalDate

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_attendance)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Chấm công"


        repo = Repository(this)
        date = LocalDate.parse(intent.getStringExtra(EXTRA_DATE_ISO) ?: LocalDate.now().toString())

        findViewById<android.widget.TextView>(R.id.tvDate).text = "Attendance: ${date.format(viewFmt)}"

        val rv = findViewById<androidx.recyclerview.widget.RecyclerView>(R.id.rvAttendance)
        rv.layoutManager = LinearLayoutManager(this)

        val workers = repo.getWorkers()
        val existing = repo.getAttendanceForDate(date)

        adapter = AttendanceAdapter(
            workers = workers,
            existing = existing,
            defaultAmount = repo.defaultAmount()
        )
        rv.adapter = adapter

        findViewById<MaterialButton>(R.id.btnSaveAttendance).setOnClickListener {
            val entries: List<AttendanceEntry> = adapter.collect(date)
            repo.saveAttendanceForDate(date, entries)
            finish()
        }
    }
    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }

    override fun setSupportActionBar(toolbar: Toolbar?) {

    }
}