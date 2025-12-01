package com.example.thu_android

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class TaskAdapter(
    private var taskList: List<Task>,
    private val onLongDelete: (Task) -> Unit
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    inner class TaskViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvId: TextView = itemView.findViewById(R.id.tvId)
        val tvTitle: TextView = itemView.findViewById(R.id.tvTitle)
        val tvDescription: TextView = itemView.findViewById(R.id.tvDescription)
        val tvCreatedAt: TextView = itemView.findViewById(R.id.tvCreatedAt)
        val tvStatus: TextView = itemView.findViewById(R.id.tvStatus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_task, parent, false)
        return TaskViewHolder(view)
    }

    override fun getItemCount(): Int = taskList.size

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val task = taskList[position]

        holder.tvId.text = "ID: ${task.id}"
        holder.tvTitle.text = task.title
        holder.tvDescription.text = task.description
        holder.tvCreatedAt.text = "Created at: ${task.createdAt}"
        holder.tvStatus.text = if (task.status == 1) "Done" else "Pending"
        holder.itemView.setOnLongClickListener {
            onLongDelete(task)
            true
        }
    }

    // 👉 cập nhật list khi refresh
    fun updateList(newList: List<Task>) {
        taskList = newList
        notifyDataSetChanged()
    }
}
