

// 4) Add/Edit screen
// `app/src/main/java/com/example/tthnggic/ui/activity/ProjectEditActivity.kt`
package com.example.tthnggic.ui.activity

import android.os.Bundle
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import com.example.tthnggic.R
import com.example.tthnggic.data.Repository
import com.example.tthnggic.model.Project
import com.google.android.material.button.MaterialButton

class ProjectEditActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ID = "extra_project_id"
    }

    private lateinit var repo: Repository
    private var editingId: Long = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_project_edit)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        repo = Repository(this)
        editingId = intent.getLongExtra(EXTRA_ID, 0L)

        val etName = findViewById<EditText>(R.id.etName)
        val etAddress = findViewById<EditText>(R.id.etAddress)
        val etOwner = findViewById<EditText>(R.id.etOwnerName)
        val etDesc = findViewById<EditText>(R.id.etDescription)

        if (editingId != 0L) {
            supportActionBar?.title = "Sửa công trình"
            repo.getProjectById(editingId)?.let { p ->
                etName.setText(p.name)
                etAddress.setText(p.address)
                etOwner.setText(p.ownerName)
                etDesc.setText(p.description)
            }
        } else {
            supportActionBar?.title = "Thêm công trình"
        }

        findViewById<MaterialButton>(R.id.btnSave).setOnClickListener {
            val p = Project(
                id = editingId,
                name = etName.text.toString().trim(),
                address = etAddress.text.toString().trim(),
                ownerName = etOwner.text.toString().trim(),
                description = etDesc.text.toString().trim()
            )

            if (editingId == 0L) repo.insertProject(p) else repo.updateProject(p)
            finish()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}