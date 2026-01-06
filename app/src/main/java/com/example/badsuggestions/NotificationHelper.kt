package com.example.badsuggestions

import android.Manifest
import android.app.Activity
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.work.OneTimeWorkRequest
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import java.util.concurrent.TimeUnit

fun scheduleNotification(delayTime: Long, context: Context) {
    val workRequest = OneTimeWorkRequestBuilder<NotificationWorker>()
        .setInitialDelay(delayTime, TimeUnit.SECONDS)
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
    var shouldSendNotification = false
    fun sendNotification(title: String,message: String) {
        val builder = NotificationCompat.Builder(context, channelId)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setAutoCancel(true)

        notificationManager.notify(notificationId++, builder.build())

        if (shouldSendNotification)
            scheduleNotification(10, context)
    }
}

class NotificationWorker(context: Context, params: WorkerParameters): Worker(context, params) {
    override fun doWork(): Result {
        val ctx = applicationContext
        val notification = NotificationHelper(ctx)

        if (notification.hasPermission() == NotificationHelper.Permission.Allowed)
            notification.sendNotification("Hello", "Ive a message")

        return Result.success()
    }
}