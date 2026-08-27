package com.mytasks.app

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class TaskAdapter(
    private val tasks: MutableList<Task>,
    private val onToggle: (Task) -> Unit,
    private val onDelete: (Task) -> Unit
) : RecyclerView.Adapter<TaskAdapter.VH>() {

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val checkBox: CheckBox = view.findViewById(R.id.checkDone)
        val title: TextView = view.findViewById(R.id.textTitle)
        val deleteBtn: ImageButton = view.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_task, parent, false)
        return VH(v)
    }

    override fun getItemCount(): Int = tasks.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val task = tasks[position]
        holder.title.text = task.title
        holder.checkBox.setOnCheckedChangeListener(null)
        holder.checkBox.isChecked = task.done
        applyStrike(holder.title, task.done)

        holder.checkBox.setOnCheckedChangeListener { _, checked ->
            task.done = checked
            applyStrike(holder.title, checked)
            onToggle(task)
        }
        holder.deleteBtn.setOnClickListener {
            onDelete(task)
        }
    }

    private fun applyStrike(tv: TextView, done: Boolean) {
        tv.paintFlags = if (done) {
            tv.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
        } else {
            tv.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
        }
        tv.alpha = if (done) 0.5f else 1f
    }
}
