package com.khairi.praktikum8

data class Todo(
    val id: String? = null,
    val title: String? = null,
    val description: String? = null,
    val date: String? = null,
    var isCompleted: Boolean = false
)