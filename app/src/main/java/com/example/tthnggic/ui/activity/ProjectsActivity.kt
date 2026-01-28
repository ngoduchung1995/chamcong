
// 3) Projects list screen (Activity + Adapter)
// `app/src/main/java/com/example/tthnggic/ui/activity/ProjectsActivity.kt`
package com.example.tthnggic.ui.activity

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.tthnggic.R
import com.example.tthnggic.data.Repository
import com.example.tthnggic.ui.adapter.ProjectsAdapter
import com.google.android.material.button.MaterialButton

class ProjectsActivity : AppCompatActivity() {

    private lateinit var repo: Repository
    private lateinit var adapter: ProjectsAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_projects)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Công trình"

        repo = Repository(this)

        val rv = findViewById<androidx.recyclerview.widget.RecyclerView>(R.id.rvProjects)
        rv.layoutManager = LinearLayoutManager(this)

        adapter = ProjectsAdapter(
            onClick = { id ->
                startActivity(Intent(this, ProjectEditActivity::class.java).putExtra(ProjectEditActivity.EXTRA_ID, id))
            },
            onDelete = { id ->
                repo.deleteProject(id)
                loadData()
            }
        )
        rv.adapter = adapter

        findViewById<MaterialButton>(R.id.btnAddProject).setOnClickListener {
            startActivity(Intent(this, ProjectEditActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        loadData()
    }

    private fun loadData() {
        adapter.submit(repo.getProjects())
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}