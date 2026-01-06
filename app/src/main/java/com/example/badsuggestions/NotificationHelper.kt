package com.example.badsuggestions

import android.Manifest
import android.app.Activity
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.core.app.NotificationCompat
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.OneTimeWorkRequest
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlin.random.Random

suspend fun scheduleNotification(context: Context, settingsManager: SettingsManager) {
    val timeInterval = settingsManager.timeInterval.first()
    val timeUnit = settingsManager.timeUnit.first()

    val workRequest = OneTimeWorkRequestBuilder<NotificationWorker>()
        .setInitialDelay(
            timeInterval.toLong(),
            if (timeUnit == "SECONDS")
                        TimeUnit.SECONDS
                      else {
                        if (timeUnit == "MINUTES")
                            TimeUnit.MINUTES
                        else
                            TimeUnit.HOURS
            }
        )
        .addTag("notification")
        .build()

    WorkManager.getInstance(context).enqueue(workRequest)
}


class NotificationHelper(private val context: Context) {
    val channelId = "BadSuggestions"
    val channel: NotificationChannel?
    var notificationManager: NotificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    init {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            channel = NotificationChannel(channelId, "BadSuggestions", NotificationManager.IMPORTANCE_HIGH)
            notificationManager.createNotificationChannel(channel)
        } else {
            channel = null
        }
    }

    fun requestPermission() {
        ActivityCompat.requestPermissions(
            context as Activity,
            arrayOf(Manifest.permission.POST_NOTIFICATIONS),
            101 // Gave a random number
        )
    }

    enum class Permission {
        Allowed,       // User has allowed permission
        ShowDialog,      // User is opening app first time, basically permission dialog box has not been shown before or notification have not been denied or
                         // Dialog box has been denied before, but can try to ask permission again using dialog
        Blocked        // User has either turned off notifications for app or denied dialog box twice, only solution is to open settings
    }
    fun hasPermission(): Permission {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val status = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            )

            if (status != PackageManager.PERMISSION_GRANTED) {
                if (ActivityCompat.shouldShowRequestPermissionRationale(
                        context as Activity,
                        Manifest.permission.POST_NOTIFICATIONS)) {
                    return Permission.ShowDialog
                }
                return Permission.Blocked
            }
            return Permission.Allowed
        }
        return Permission.Blocked
    }

    var notificationId = 1;
    val settingsManager = SettingsManager(context)
    val readSuggestions = ReadSuggestions(context)
    var shouldSendRepeatedNotification = false

    // When the user sets repeated notifications(above variableO) to be false,
    // the next notification will still be shown because the worker for that
    // notification is already set. But the next to next notification is not shown
    // That is why .notify is under if statement
    //
    // When user want to send test notification and if send repeated notification is false
    // then the test notification will not be sent. To allow the notification to be sent
    // bypass is used, when sending test notification bypass is true otherwise false
    suspend fun sendNotification(title: String,message: String, bypass: Boolean) {
        shouldSendRepeatedNotification = settingsManager.isNotificationsEnabled.first()
        val suggestions = readSuggestions.readSuggestions()
        val suggestion = suggestions.random()

        val builder = NotificationCompat.Builder(context, channelId)
            .setContentTitle(suggestion.title)
            .setContentText(suggestion.suggestion)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setAutoCancel(true)

        println("System.out printing $shouldSendRepeatedNotification")
        if (shouldSendRepeatedNotification || bypass)
            notificationManager.notify(notificationId++, builder.build())

        // Do not repeat if notification is just for testing
        if (shouldSendRepeatedNotification && !bypass)
            scheduleNotification(context, settingsManager)
    }
}

class NotificationWorker(context: Context, params: WorkerParameters): CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val ctx = applicationContext
        val notification = NotificationHelper(ctx)

        if (notification.hasPermission() == NotificationHelper.Permission.Allowed) {
            notification.sendNotification("Hello", "Ive a message", false)
        }

        return Result.success()
    }
}