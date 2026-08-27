package com.mytasks.app

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class MainActivity : AppCompatActivity() {

    private lateinit var store: TaskStore
    private lateinit var tasks: MutableList<Task>
    private lateinit var adapter: TaskAdapter
    private lateinit var emptyView: TextView
    private lateinit var counterView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        store = TaskStore(this)
        tasks = store.load()

        emptyView = findViewById(R.id.textEmpty)
        counterView = findViewById(R.id.textCounter)
        val recycler: RecyclerView = findViewById(R.id.recyclerTasks)
        recycler.layoutManager = LinearLayoutManager(this)

        adapter = TaskAdapter(
            tasks,
            onToggle = {
                store.save(tasks)
                updateUi()
            },
            onDelete = { task -> confirmDelete(task) }
        )
        recycler.adapter = adapter

        findViewById<FloatingActionButton>(R.id.fabAdd).setOnClickListener {
            showAddDialog()
        }

        updateUi()
    }

    private fun showAddDialog() {
        val layout = layoutInflater.inflate(R.layout.dialog_add_task, null)
        val input: TextInputEditText = layout.findViewById(R.id.inputTask)
        val inputLayout: TextInputLayout = layout.findViewById(R.id.inputLayout)

        val dialog: AlertDialog = MaterialAlertDialogBuilder(this)
            .setTitle(R.string.add_task)
            .setView(layout)
            .setPositiveButton(R.string.add, null)
            .setNegativeButton(R.string.cancel, null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val text = input.text?.toString()?.trim().orEmpty()
                if (text.isEmpty()) {
                    inputLayout.error = getString(R.string.error_empty)
                } else {
                    val task = Task(id = System.currentTimeMillis(), title = text)
                    tasks.add(0, task)
                    adapter.notifyItemInserted(0)
                    findViewById<RecyclerView>(R.id.recyclerTasks).scrollToPosition(0)
                    store.save(tasks)
                    updateUi()
                    dialog.dismiss()
                }
            }
        }
        dialog.show()
        input.requestFocus()
    }

    private fun confirmDelete(task: Task) {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.delete_task)
            .setMessage(getString(R.string.delete_confirm, task.title))
            .setPositiveButton(R.string.delete) { _, _ ->
                val index = tasks.indexOfFirst { it.id == task.id }
                if (index >= 0) {
                    tasks.removeAt(index)
                    adapter.notifyItemRemoved(index)
                    store.save(tasks)
                    updateUi()
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun updateUi() {
        emptyView.visibility = if (tasks.isEmpty()) View.VISIBLE else View.GONE
        val doneCount = tasks.count { it.done }
        counterView.text = getString(R.string.counter, doneCount, tasks.size)
    }
}
