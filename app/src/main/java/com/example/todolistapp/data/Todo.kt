package com.example.todolistapp.data

data class Todo(
    val id: Int = 0,
    val title: String,
    val description: String = "",
    val isDone: Boolean = false,
    val alarmTime: Long? = null
)