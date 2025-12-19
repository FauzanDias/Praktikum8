package com.khairi.praktikum8

import android.app.DatePickerDialog
import android.content.Context
import android.view.LayoutInflater
import android.widget.Toast
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.database.DatabaseReference
import com.khairi.praktikum8.databinding.UploadDialogBinding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AddTodoDialog(
    private val context: Context,
    private val todoRef: DatabaseReference,
    private val currentTodo: Todo? = null // Mode Edit jika tidak null
) {

    fun show() {
        val dialogBinding = UploadDialogBinding.inflate(LayoutInflater.from(context))

        if (currentTodo != null) {
            dialogBinding.etTitle.setText(currentTodo.title)
            dialogBinding.etDesc.setText(currentTodo.description)
            dialogBinding.etDate.setText(currentTodo.date)
        }
        dialogBinding.etDate.setOnClickListener {
            val calendar = Calendar.getInstance()

            val datePickerDialog = DatePickerDialog(
                context,
                { _, year, month, day ->
                    val selectedCalendar = Calendar.getInstance()
                    selectedCalendar.set(year, month, day)
                    val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                    dialogBinding.etDate.setText(dateFormat.format(selectedCalendar.time))
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            )

            datePickerDialog.datePicker.minDate = System.currentTimeMillis() - 1000

            datePickerDialog.show()
        }

        val titleDialog = if (currentTodo != null) "Edit Tugas" else "Tambah Tugas Baru"
        val btnText = if (currentTodo != null) "Update" else "Simpan"


        MaterialAlertDialogBuilder(context)
            .setTitle(titleDialog)
            .setView(dialogBinding.root)
            .setPositiveButton(btnText) { _, _ ->
                val title = dialogBinding.etTitle.text.toString()
                val desc = dialogBinding.etDesc.text.toString()
                val date = dialogBinding.etDate.text.toString()

                if (title.isEmpty() || date.isEmpty()) {
                    Toast.makeText(context, "Judul dan Tanggal harus diisi!", Toast.LENGTH_SHORT).show()
                } else {
                    saveDataToFirebase(title, desc, date)
                }
            }
            .setNegativeButton("Batal") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun saveDataToFirebase(title: String, desc: String, date: String) {
        if (currentTodo != null) {
            val updatedMap = mapOf(
                "title" to title,
                "description" to desc,
                "date" to date
            )
            currentTodo.id?.let { id ->
                todoRef.child(id).updateChildren(updatedMap)
                    .addOnSuccessListener {
                        Toast.makeText(context, "Tugas diperbarui!", Toast.LENGTH_SHORT).show()
                    }
                    .addOnFailureListener {
                        Toast.makeText(context, "Gagal update: ${it.message}", Toast.LENGTH_SHORT).show()
                    }
            }
        } else {
            val id = todoRef.push().key
            val newTodo = Todo(id, title, desc, date, false)
            id?.let {
                todoRef.child(it).setValue(newTodo)
                    .addOnSuccessListener {
                        Toast.makeText(context, "Berhasil disimpan!", Toast.LENGTH_SHORT).show()
                    }
                    .addOnFailureListener {
                        Toast.makeText(context, "Gagal simpan: ${it.message}", Toast.LENGTH_SHORT).show()
                    }
            }
        }
    }
}