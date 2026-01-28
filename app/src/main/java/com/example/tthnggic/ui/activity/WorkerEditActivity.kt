package com.example.tthnggic.ui.activity

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.tthnggic.R
import com.example.tthnggic.data.Repository
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText

class WorkerEditActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_WORKER_ID = "extra_worker_id"
    }

    private lateinit var repo: Repository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_worker_edit)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Sửa thông tin thợ"
        repo = Repository(this)

        val workerId = intent.getStringExtra(EXTRA_WORKER_ID)
        val worker = workerId?.let { id -> repo.getWorkers().firstOrNull { it.id == id } }

        val etName = findViewById<TextInputEditText>(R.id.etName)
        val etCode = findViewById<TextInputEditText>(R.id.etCode)
        val etTeam = findViewById<TextInputEditText>(R.id.etTeam)

        if (worker != null) {
            etName.setText(worker.fullName)
            etCode.setText(worker.code)
            etTeam.setText(worker.team)
        }

        findViewById<MaterialButton>(R.id.btnSave).setOnClickListener {
            // Basic validation; storage is auto persisted via Repository.
            repo.upsertWorker(
                id = workerId,
                fullName = etName.text?.toString().orEmpty(),
                code = etCode.text?.toString().orEmpty(),
                team = etTeam.text?.toString().orEmpty()
            )
            finish()
        }
    }
    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}