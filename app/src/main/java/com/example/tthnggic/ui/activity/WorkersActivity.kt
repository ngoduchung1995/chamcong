package com.example.tthnggic.ui.activity

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.tthnggic.R
import com.example.tthnggic.data.Repository
import com.example.tthnggic.ui.adapter.WorkersAdapter
import com.google.android.material.button.MaterialButton

class WorkersActivity : AppCompatActivity() {

    private lateinit var repo: Repository
    private lateinit var adapter: WorkersAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_workers)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Thông tin thợ"
        repo = Repository(this)

        val rv = findViewById<androidx.recyclerview.widget.RecyclerView>(R.id.rvWorkers)
        rv.layoutManager = LinearLayoutManager(this)

        adapter = WorkersAdapter(
            onEdit = { worker ->
                startActivity(Intent(this, WorkerEditActivity::class.java).apply {
                    putExtra(WorkerEditActivity.EXTRA_WORKER_ID, worker.id)
                })
            },
            onDelete = { worker ->
                repo.deleteWorker(worker.id)
                refresh()
            }
        )
        rv.adapter = adapter

        findViewById<MaterialButton>(R.id.btnAddWorker).setOnClickListener {
            startActivity(Intent(this, WorkerEditActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    private fun refresh() {
        adapter.submit(repo.getWorkers())
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}