package com.khairi.praktikum8

import android.graphics.Color
import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.FirebaseDatabase
import com.khairi.praktikum8.databinding.ItemTodoBinding

class TodoAdapter(
    private val todoList: List<Todo>,
    private val onDeleteClick: (Todo) -> Unit,
    private val onEditClick: (Todo) -> Unit
) : RecyclerView.Adapter<TodoAdapter.TodoViewHolder>() {

    class TodoViewHolder(val binding: ItemTodoBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TodoViewHolder {
        val binding = ItemTodoBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TodoViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TodoViewHolder, position: Int) {
        val todo = todoList[position]

        with(holder.binding) {
            // 1. Set Teks Data
            tvTitle.text = todo.title
            tvDescription.text = todo.description
            tvDate.text = todo.date

            fun updateTampilan(isDone: Boolean) {
                if (isDone) {
                    tvTitle.paintFlags = tvTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                    tvTitle.setTextColor(Color.GRAY)
                    root.setCardBackgroundColor(Color.parseColor("#F0F0F0"))
                } else {
                    tvTitle.paintFlags = tvTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
                    tvTitle.setTextColor(Color.BLACK)
                    root.setCardBackgroundColor(Color.WHITE)
                }
            }

            cbDone.setOnCheckedChangeListener(null)
            cbDone.isChecked = todo.isCompleted

            updateTampilan(todo.isCompleted)

            cbDone.setOnCheckedChangeListener { buttonView, isChecked ->
                if (buttonView.isPressed) {
                    todo.isCompleted = isChecked
                    updateTampilan(isChecked) // Update warna langsung

                    todo.id?.let { id ->
                        val dbRef = FirebaseDatabase.getInstance().getReference("todos")
                        dbRef.child(id).child("isCompleted").setValue(isChecked)
                    }
                }
            }

            btnDelete.setOnClickListener {
                onDeleteClick(todo)
            }

            root.setOnClickListener {
                onEditClick(todo)
            }
        }
    }

    override fun getItemCount() = todoList.size
}