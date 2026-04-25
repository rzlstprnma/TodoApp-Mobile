package com.example.todolistapp.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todolistapp.alarm.AlarmScheduler
import com.example.todolistapp.data.DatabaseHelper
import com.example.todolistapp.data.Todo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class TodoViewModel(application: Application) : ViewModel() {

    private val databaseHelper = DatabaseHelper(application)
    private val alarmScheduler = AlarmScheduler(application)

    private val _todos = MutableStateFlow<List<Todo>>(emptyList())
    val todos: StateFlow<List<Todo>> = _todos

    init {
        loadTodos()
    }

    private fun loadTodos() {
        viewModelScope.launch(Dispatchers.IO) {
            val allTodos = databaseHelper.getAll()
            _todos.value = allTodos
        }
    }

    fun addTodo(title: String, description: String = "", alarmTime: Long? = null) {
        Log.d("TodoViewModel", "addTodo called with title: $title, alarmTime: $alarmTime")
        viewModelScope.launch(Dispatchers.IO) {
            val todo = Todo(
                title = title,
                description = description,
                alarmTime = alarmTime
            )
            val id = databaseHelper.insert(todo).toInt()
            val insertedTodo = todo.copy(id = id)

            Log.d("TodoViewModel", "Todo inserted with id: $id")

            if (alarmTime != null) {
                Log.d("TodoViewModel", "Scheduling alarm for inserted todo")
                alarmScheduler.scheduleAlarm(insertedTodo)
            } else {
                Log.d("TodoViewModel", "No alarm time set for todo")
            }

            loadTodos()
        }
    }

    fun updateTodo(todo: Todo) {
        viewModelScope.launch(Dispatchers.IO) {
            databaseHelper.update(todo)

            if (todo.alarmTime != null) {
                alarmScheduler.scheduleAlarm(todo)
            } else {
                alarmScheduler.cancelAlarm(todo)
            }

            loadTodos()
        }
    }

    fun deleteTodo(todo: Todo) {
        viewModelScope.launch(Dispatchers.IO) {
            alarmScheduler.cancelAlarm(todo)
            databaseHelper.delete(todo.id)
            loadTodos()
        }
    }

    fun toggleDone(todo: Todo) {
        viewModelScope.launch(Dispatchers.IO) {
            databaseHelper.markDone(todo.id, !todo.isDone)
            loadTodos()
        }
    }
}
