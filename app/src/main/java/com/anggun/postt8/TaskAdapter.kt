package com.anggun.postt8

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.anggun.postt8.databinding.ItemTaskBinding
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.database.DatabaseReference

class TaskAdapter(
    private val tasks: List<Task>,
    private val tasksRef: DatabaseReference,
    private val context: MainActivity
) :
    RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    inner class TaskViewHolder(private val binding: ItemTaskBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(task: Task){
            binding.tvTitle.text = task.title
            binding.tvDescription.text = task.description
            binding.tvDeadline.text = task.deadline
            binding.checkBoxTask.isChecked = task.isCompleted

            if (task.isCompleted) {
                binding.tvTitle.paintFlags = binding.tvTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                binding.tvTitle.setTextColor(ContextCompat.getColor(context, android.R.color.darker_gray))
                binding.taskItemLayout.backgroundTintList = ContextCompat.getColorStateList(context, android.R.color.white)
            } else {
                binding.tvTitle.paintFlags = binding.tvTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
                binding.tvTitle.setTextColor(ContextCompat.getColor(context, android.R.color.black))
            }



            binding.checkBoxTask.setOnCheckedChangeListener { _, isChecked ->
                task.id?.let { taskId ->
                    tasksRef.child(taskId).child("completed").setValue(isChecked)
                        .addOnSuccessListener {

                            val message = if (isChecked) "Tugas Selesai!" else "Tugas Belum Selesai"
                            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                        }
                        .addOnFailureListener { error ->
                            Toast.makeText(context, "Gagal update: ${error.message}", Toast.LENGTH_SHORT).show()
                        }
                }
            }

            binding.imageDelete.setOnClickListener {
                deleteTask(task, adapterPosition)
            }

            binding.root.setOnClickListener {
                val dialog = AddTaskDialog(context, tasksRef, task)
                dialog.show()
            }
        }

        private fun deleteTask(task: Task, position: Int) {
            task.id?.let { taskId ->
                tasksRef.child(taskId).removeValue()
                    .addOnSuccessListener {
                        Snackbar.make(binding.root, "Tugas dihapus", Snackbar.LENGTH_LONG)
                            .setAction("Undo") {
                                tasksRef.child(taskId).setValue(task) // Kembalikan data
                                Toast.makeText(context, "Tugas dikembalikan", Toast.LENGTH_SHORT).show()
                            }
                            .show()
                    }
                    .addOnFailureListener { error ->
                        Toast.makeText(context, "Gagal hapus: ${error.message}", Toast.LENGTH_SHORT).show()
                    }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val binding = ItemTaskBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return TaskViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val task = tasks[position]
        holder.bind(task)
    }

    override fun getItemCount() = tasks.size
}