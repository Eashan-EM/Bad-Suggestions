package com.example.badsuggestions

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.content.ContextCompat.startActivity
import com.example.badsuggestions.ui.theme.BadSuggestionsTheme
var appName = ""
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        appName = this.packageName

        setContent {
            BadSuggestionsTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    startUi(this)
                }
            }
        }
    }
}

fun openSettingsForPermission(context: Context) {
    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
        data = Uri.fromParts("package", appName, null)
    }

    startActivity(context, intent, null)
}
@Composable
fun startUi(context: Context) {
    val notifications = NotificationHelper(context)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val perms = notifications.hasPermission()
        if (perms != NotificationHelper.Permission.Allowed) {
            Column(

            ) {
                Text("App Requires Notification Permission to Work!!!")
                Button(
                    onClick = {
                        if (perms == NotificationHelper.Permission.ShowDialog)
                            notifications.requestPermission()
                        else
                            openSettingsForPermission(context)
                    }
                ) {
                    Text("Enable Notifications")
                }
            }
        } else {
            Text("Permissions")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    BadSuggestionsTheme {
    }
}