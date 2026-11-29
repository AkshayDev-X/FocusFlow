package com.example.focusflow.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.DiffUtil
import com.example.focusflow.R
import com.example.focusflow.data.Task

class TaskAdapter(
    private val onTaskChecked: (Task, Boolean) -> Unit,
    private val onTaskLongClick: (Task) -> Unit
) : ListAdapter<Task, TaskAdapter.TaskViewHolder>(DiffCallback()) {

    class TaskViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        private val title: TextView =
            itemView.findViewById(R.id.txtTaskTitle)

        private val description: TextView =
            itemView.findViewById(R.id.txtTaskDescription)

        private val checkBox: CheckBox =
            itemView.findViewById(R.id.checkTask)

        fun bind(
            task: Task,
            onTaskChecked: (Task, Boolean) -> Unit,
            onTaskLongClick: (Task) -> Unit
        ) {
            title.text = task.title
            description.text = task.description

            checkBox.setOnCheckedChangeListener(null)
            checkBox.isChecked = task.isCompleted

            checkBox.setOnCheckedChangeListener { _, checked ->
                onTaskChecked(task, checked)
            }

            itemView.setOnLongClickListener {
                onTaskLongClick(task)
                true
            }
        }
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): TaskViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_task, parent, false)

        return TaskViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: TaskViewHolder,
        position: Int
    ) {
        holder.bind(
            getItem(position),
            onTaskChecked,
            onTaskLongClick
        )
    }

    class DiffCallback : DiffUtil.ItemCallback<Task>() {

        override fun areItemsTheSame(
            oldItem: Task,
            newItem: Task
        ): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(
            oldItem: Task,
            newItem: Task
        ): Boolean {
            return oldItem == newItem
        }
    }
}
