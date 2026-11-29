package com.example.focusflow

import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.focusflow.data.Task
import com.example.focusflow.data.TaskDatabase
import com.example.focusflow.data.TaskRepository
import com.example.focusflow.ui.ConsistencyView
import com.example.focusflow.ui.TaskAdapter
import com.example.focusflow.viewmodel.TaskViewModel
import com.example.focusflow.viewmodel.TaskViewModelFactory
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var viewModel: TaskViewModel
    private lateinit var taskAdapter: TaskAdapter
    private lateinit var consistencyView: ConsistencyView
    private lateinit var consistencyTitle: TextView
    private lateinit var consistencySubtitle: TextView

    private var selectedDate = Calendar.getInstance()
    private var tasksJob: Job? = null

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val database = TaskDatabase.getDatabase(applicationContext)
        val repository = TaskRepository(database.taskDao())
        val factory = TaskViewModelFactory(repository)

        viewModel = ViewModelProvider(this, factory)[TaskViewModel::class.java]

        val recyclerView = findViewById<RecyclerView>(R.id.recyclerTasks)
        val pendingCount = findViewById<TextView>(R.id.txtPendingCount)
        val completedCount = findViewById<TextView>(R.id.txtCompletedCount)

        val btnAddTask = findViewById<Button>(R.id.btnAddTask)
        val btnPomodoro = findViewById<Button>(R.id.btnPomodoro)

        consistencyView = findViewById(R.id.consistencyView)
        consistencyTitle = findViewById(R.id.txtConsistencyTitle)
        consistencySubtitle = findViewById(R.id.txtConsistencySubtitle)

        recyclerView.layoutManager = LinearLayoutManager(this)

        taskAdapter = TaskAdapter(
            onTaskChecked = { task, checked ->
                viewModel.updateTask(task.copy(isCompleted = checked))
            },
            onTaskLongClick = { task ->
                showTaskOptionsDialog(task)
            }
        )

        recyclerView.adapter = taskAdapter

        updateDateLabel()
        createWeeklyStrip()
        observeSelectedDate()

        btnAddTask.setOnClickListener {
            showAddTaskDialog()
        }

        btnPomodoro.setOnClickListener {
            startActivity(Intent(this, PomodoroActivity::class.java))
        }
    }

    private fun dateKey(calendar: Calendar): String {
        return dateFormat.format(calendar.time)
    }

    private fun updateDateLabel() {
        findViewById<TextView>(R.id.txtTodayDate).text =
            SimpleDateFormat(
                "EEEE, d MMMM",
                Locale.getDefault()
            ).format(selectedDate.time)
    }

    private fun observeSelectedDate() {
        tasksJob?.cancel()

        tasksJob = lifecycleScope.launch {
            viewModel.getTasksForDate(dateKey(selectedDate)).collect { tasks ->

                taskAdapter.submitList(tasks)

                val completed = tasks.count { it.isCompleted }
                val pending = tasks.size - completed

                findViewById<TextView>(R.id.txtPendingCount).text =
                    pending.toString()

                findViewById<TextView>(R.id.txtCompletedCount).text =
                    completed.toString()

                val percentage = if (tasks.isEmpty()) {
                    0
                } else {
                    completed * 100 / tasks.size
                }

                consistencyView.setProgress(percentage)

                when {
                    tasks.isEmpty() -> {
                        consistencyTitle.text = "A fresh start"
                        consistencySubtitle.text =
                            "Add your first task for this day."
                    }

                    percentage == 100 -> {
                        consistencyTitle.text = "Amazing work!"
                        consistencySubtitle.text =
                            "You've completed every task."
                    }

                    percentage >= 50 -> {
                        consistencyTitle.text = "You're doing well"
                        consistencySubtitle.text =
                            "More than half your tasks are complete."
                    }

                    else -> {
                        consistencyTitle.text = "One step at a time"
                        consistencySubtitle.text =
                            "Every completed task is progress."
                    }
                }
            }
        }
    }

    private fun createWeeklyStrip() {
        val weekDays = findViewById<LinearLayout>(R.id.weekDays)
        weekDays.removeAllViews()

        val today = Calendar.getInstance()
        val monday = selectedDate.clone() as Calendar

        val dayOfWeek = monday.get(Calendar.DAY_OF_WEEK)
        val daysSinceMonday = (dayOfWeek + 5) % 7
        monday.add(Calendar.DAY_OF_YEAR, -daysSinceMonday)

        val names = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

        for (i in 0..6) {
            val date = monday.clone() as Calendar
            date.add(Calendar.DAY_OF_YEAR, i)

            val isSelected = dateKey(date) == dateKey(selectedDate)

            val column = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER

                layoutParams = LinearLayout.LayoutParams(
                    0,
                    (66 * resources.displayMetrics.density).toInt(),
                    1f
                ).apply {
                    marginEnd = (3 * resources.displayMetrics.density).toInt()
                }

                background = GradientDrawable().apply {
                    setColor(
                        if (isSelected) Color.rgb(113, 133, 107)
                        else Color.WHITE
                    )
                    cornerRadius = 18 * resources.displayMetrics.density
                }
                setPadding(2, 6, 2, 6)
            }

            val dayText = TextView(this).apply {
                text = names[i]
                textSize = 11f
                gravity = Gravity.CENTER
                setTextColor(
                    if (isSelected) Color.WHITE
                    else Color.rgb(133, 135, 127)
                )
            }

            val dateText = TextView(this).apply {
                text = date.get(Calendar.DAY_OF_MONTH).toString()
                textSize = 17f
                gravity = Gravity.CENTER
                setTypeface(null, android.graphics.Typeface.BOLD)
                setTextColor(
                    if (isSelected) Color.WHITE
                    else Color.rgb(48, 56, 47)
                )
            }

            column.addView(dayText)
            column.addView(dateText)

            column.setOnClickListener {
                selectedDate = date
                updateDateLabel()
                createWeeklyStrip()
                observeSelectedDate()
            }

            weekDays.addView(column)
        }
    }

    private fun showAddTaskDialog() {
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            val padding = (20 * resources.displayMetrics.density).toInt()
            setPadding(padding, padding, padding, 0)
        }

        val titleInput = EditText(this).apply {
            hint = "Enter task title"
            inputType = InputType.TYPE_CLASS_TEXT or
                    InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
        }

        val descriptionInput = EditText(this).apply {
            hint = "Enter task description"
            inputType = InputType.TYPE_CLASS_TEXT or
                    InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
        }

        container.addView(titleInput)
        container.addView(descriptionInput)

        AlertDialog.Builder(this)
            .setTitle("Add New Task")
            .setView(container)
            .setPositiveButton("Add") { _, _ ->
                val title = titleInput.text.toString().trim()
                val description = descriptionInput.text.toString().trim()

                if (title.isNotEmpty()) {
                    viewModel.insertTask(
                        Task(
                            title = title,
                            description = description,
                            taskDate = dateKey(selectedDate)
                        )
                    )
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showTaskOptionsDialog(task: Task) {
        val options = arrayOf("Edit task", "Delete task")

        AlertDialog.Builder(this)
            .setTitle(task.title)
            .setItems(options) { _, selected ->
                when (selected) {
                    0 -> showEditDialog(task)
                    1 -> {
                        AlertDialog.Builder(this)
                            .setTitle("Delete task?")
                            .setMessage("Are you sure you want to delete this task?")
                            .setPositiveButton("Delete") { _, _ ->
                                viewModel.deleteTask(task)
                            }
                            .setNegativeButton("Cancel", null)
                            .show()
                    }
                }
            }
            .show()
    }

    private fun showEditDialog(task: Task) {
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            val padding = (20 * resources.displayMetrics.density).toInt()
            setPadding(padding, padding, padding, 0)
        }

        val titleInput = EditText(this).apply {
            setText(task.title)
            hint = "Task title"
        }

        val descriptionInput = EditText(this).apply {
            setText(task.description)
            hint = "Task description"
        }

        container.addView(titleInput)
        container.addView(descriptionInput)

        AlertDialog.Builder(this)
            .setTitle("Edit task")
            .setView(container)
            .setPositiveButton("Save") { _, _ ->
                val title = titleInput.text.toString().trim()
                val description = descriptionInput.text.toString().trim()

                if (title.isNotEmpty()) {
                    viewModel.updateTask(
                        task.copy(
                            title = title,
                            description = description
                        )
                    )
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
