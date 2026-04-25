package com.example.todolistapp

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import com.example.todolistapp.navigation.AppNavigation
import com.example.todolistapp.notification.NotificationHelper
import com.example.todolistapp.ui.theme.TodoListAppTheme
import com.example.todolistapp.utils.PermissionHelper
import com.example.todolistapp.viewmodel.TodoViewModel
import com.example.todolistapp.viewmodel.TodoViewModelFactory

class MainActivity : ComponentActivity() {

    private val requestNotificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (!isGranted) {
            android.util.Log.w("MainActivity", "Notification permission denied")
        }
    }

    private val requestScheduleExactAlarmLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (!isGranted) {
            android.util.Log.w("MainActivity", "Schedule exact alarm permission denied")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        NotificationHelper.createNotificationChannel(this)

        val permissionToRequest = PermissionHelper.getNotificationPermissionToRequest()
        if (permissionToRequest != null && !PermissionHelper.hasNotificationPermission(this)) {
            requestNotificationPermissionLauncher.launch(permissionToRequest)
        }

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            if (!PermissionHelper.hasScheduleExactAlarmPermission(this)) {
                requestScheduleExactAlarmLauncher.launch(Manifest.permission.SCHEDULE_EXACT_ALARM)
            }
        }

        android.util.Log.d("MainActivity", "Vibration permission: ${PermissionHelper.hasVibratePermission(this)}")

        val viewModel = ViewModelProvider(this, TodoViewModelFactory(application)).get(TodoViewModel::class.java)

        setContent {
            TodoListAppTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AppNavigation(viewModel = viewModel)
                }
            }
        }
    }
}