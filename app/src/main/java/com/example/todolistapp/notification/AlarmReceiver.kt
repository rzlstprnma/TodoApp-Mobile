package com.example.todolistapp.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.todolistapp.alarm.AlarmScheduler
import com.example.todolistapp.data.DatabaseHelper

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        Log.d("AlarmReceiver", "onReceive called with action: ${intent?.action}")

        if (context == null || intent == null) {
            Log.e("AlarmReceiver", "Context or intent is null")
            return
        }

        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED -> {
                Log.d("AlarmReceiver", "Boot completed, rescheduling alarms")
                val dbHelper = DatabaseHelper(context)
                val alarmScheduler = AlarmScheduler(context)
                val todos = dbHelper.getAll()

                for (todo in todos) {
                    if (todo.alarmTime != null && todo.alarmTime > System.currentTimeMillis()) {
                        Log.d("AlarmReceiver", "Rescheduling alarm for: ${todo.title}")
                        alarmScheduler.scheduleAlarm(todo)
                    }
                }
            }
            else -> {
                val todoId = intent.getIntExtra("todo_id", -1)
                val todoTitle = intent.getStringExtra("todo_title") ?: "Todo"

                Log.d("AlarmReceiver", "Alarm triggered for todo id: $todoId, title: $todoTitle")

                if (todoId != -1) {
                    Log.d("AlarmReceiver", "Showing notification for: $todoTitle")
                    NotificationHelper.showNotification(context, todoId, todoTitle)
                } else {
                    Log.e("AlarmReceiver", "Invalid todo id: $todoId")
                }
            }
        }
    }
}
