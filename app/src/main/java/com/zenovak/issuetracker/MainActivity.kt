package com.zenovak.issuetracker

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    private var recyclerView: RecyclerView? = null
    private val viewModel: IssueViewModel by viewModels { IssueViewModelFactory(this) }

    // Hold a reference so we can push new data into it later
    private lateinit var adapter: IssueTrackerAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        adapter = IssueTrackerAdapter(
            issues = emptyList(),
            onItemClick = { issue ->
                // Open the dialog in edit mode
                IssueDialogFragment.newInstance(issueId = issue.localId)
                    .show(supportFragmentManager, IssueDialogFragment.TAG)

            },
            onDeleteClick = { issue ->
                viewModel.deleteIssue(issue.localId, this)
            }
        )

        val fab = findViewById<FloatingActionButton>(R.id.fab)
        recyclerView = findViewById(R.id.recyclerView)

        fab.setOnClickListener {
            IssueDialogFragment.newInstance().show(supportFragmentManager, IssueDialogFragment.TAG)
        }

        recyclerView?.layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
        recyclerView?.adapter = adapter

        observeIssues()

        // Pull server state on cold start, in case other devices changed things
        SyncWorker.enqueue(this)
    }

    private fun observeIssues() {
        lifecycleScope.launch {
            // Only collects while the Activity is at least STARTED;
            // auto-pauses in background, auto-resumes in foreground
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.issues.collect { issueList ->
                    adapter.updateIssues(issueList)
                }
            }
        }
    }
}