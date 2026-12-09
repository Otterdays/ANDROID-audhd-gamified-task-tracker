package app.audhd.tasktracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.lifecycle.ViewModelProvider
import app.audhd.tasktracker.data.LocalJsonAppStore
import app.audhd.tasktracker.notifications.AndroidReminderScheduler
import app.audhd.tasktracker.ui.TaskTrackerApp
import app.audhd.tasktracker.ui.TaskTrackerViewModel
import java.io.File

class MainActivity : ComponentActivity() {

    private lateinit var viewModel: TaskTrackerViewModel

    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val store = LocalJsonAppStore(File(filesDir, "audhd_task_tracker_v1.json"))
        val reminderScheduler = AndroidReminderScheduler(applicationContext)
        viewModel = ViewModelProvider(
            this,
            TaskTrackerViewModel.Factory(
                store = store,
                reminderScheduler = reminderScheduler,
            ),
        )[TaskTrackerViewModel::class.java]

        setContent {
            val windowSizeClass = calculateWindowSizeClass(this)
            TaskTrackerApp(
                controller = viewModel.controller,
                widthSizeClass = windowSizeClass.widthSizeClass,
            )
        }
    }
}
