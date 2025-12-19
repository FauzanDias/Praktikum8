package com.khairi.praktikum8

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.khairi.praktikum8.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var rvTodos: RecyclerView
    private lateinit var todoRef : DatabaseReference
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        rvTodos = binding.rvTodos
        rvTodos.layoutManager = LinearLayoutManager(this)

        todoRef = FirebaseDatabase.getInstance().getReference("todos")

        fetchData()
        setupAddButton()
    }

    private fun fetchData() {
        todoRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val todoList = mutableListOf<Todo>()

                for (data in snapshot.children) {
                    val todo = data.getValue(Todo::class.java)
                    todo?.let { todoList.add(it) }
                }

                if (todoList.isEmpty()) {
                    binding.rvTodos.visibility = View.GONE
                    binding.layoutEmpty.visibility = View.VISIBLE
                } else {
                    binding.rvTodos.visibility = View.VISIBLE
                    binding.layoutEmpty.visibility = View.GONE

                    binding.rvTodos.adapter = TodoAdapter(
                        todoList,
                        onDeleteClick = { todoToDelete ->
                            deleteTodo(todoToDelete)
                        },
                        onEditClick = { todoToEdit ->
                            val dialog = AddTodoDialog(this@MainActivity, todoRef, todoToEdit)
                            dialog.show()
                        }
                    )
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@MainActivity, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun setupAddButton() {
        binding.fabAdd.setOnClickListener {
            val dialog = AddTodoDialog(this, todoRef)
            dialog.show()
        }
    }

    private fun deleteTodo(todo: Todo) {
        todo.id?.let { id ->
            todoRef.child(id).removeValue()
                .addOnSuccessListener {
                    Toast.makeText(this, "Tugas dihapus", Toast.LENGTH_SHORT).show()
                }
        }
    }
}