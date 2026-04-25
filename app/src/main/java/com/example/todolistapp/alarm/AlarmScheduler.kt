package com.example.todolistapp.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.content.ContextCompat
import com.example.todolistapp.data.Todo
import com.example.todolistapp.notification.AlarmReceiver

class AlarmScheduler(private val context: Context) {

    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun scheduleAlarm(todo: Todo) {
        if (todo.alarmTime == null) {
            Log.d("AlarmScheduler", "Alarm time is null for todo: ${todo.title}")
            return
        }

        Log.d("AlarmScheduler", "Scheduling alarm for todo: ${todo.title}, alarmTime: ${todo.alarmTime}")

        val intent = Intent(context, AlarmReceiver::class.java).apply {
            putExtra("todo_id", todo.id)
            putExtra("todo_title", todo.title)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            todo.id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            // Check if we have permission to schedule exact alarms (Android 12+)
            val hasExactPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                ContextCompat.checkSelfPermission(
                    context,
                    android.Manifest.permission.SCHEDULE_EXACT_ALARM
                ) == PackageManager.PERMISSION_GRANTED
            } else {
                true
            }

            if (hasExactPermission) {
                Log.d("AlarmScheduler", "Has SCHEDULE_EXACT_ALARM permission, using exact alarm")
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    todo.alarmTime,
                    pendingIntent
                )
                Log.d("AlarmScheduler", "Alarm scheduled successfully (exact) for todo id: ${todo.id}")
            } else {
                Log.d("AlarmScheduler", "No SCHEDULE_EXACT_ALARM permission, using inexact alarm")
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    todo.alarmTime,
                    pendingIntent
                )
                Log.d("AlarmScheduler", "Alarm scheduled successfully (inexact) for todo id: ${todo.id}")
            }
        } catch (e: Exception) {
            Log.e("AlarmScheduler", "Exception when scheduling alarm: ${e.message}", e)
            e.printStackTrace()
        }
    }

    fun cancelAlarm(todo: Todo) {
        val intent = Intent(context, AlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            todo.id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
        pendingIntent.cancel()
    }
}
