package com.example.badsuggestions

import android.content.Context
import android.content.Intent
import androidx.compose.ui.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat.startActivity
import com.example.badsuggestions.ui.theme.BadSuggestionsTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

var appName = ""
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        appName = this.packageName

        setContent {
            BadSuggestionsTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    startUi(this, NotificationHelper(this))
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
fun startUi(context: Context, notifications: NotificationHelper) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 8.dp),
        verticalArrangement = Arrangement.Top,
    ) {
        val scope = rememberCoroutineScope()
        val settingsManager = remember { SettingsManager(context) }

        val perms = notifications.hasPermission()
        if (perms != NotificationHelper.Permission.Allowed) {
            Column(
                modifier = Modifier
                    .background(
                        color = Color(0x88FF6961),
                        shape = RoundedCornerShape(16.dp)
                    )
                    .padding(all = 12.dp)
            ) {
                Text("App Requires Notification Permission to Work!!!")
                Button(
                    modifier = Modifier
                        .fillMaxWidth(),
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
            Button(
                modifier = Modifier
                    .fillMaxWidth(),
                onClick = {
                    scope.launch {
                        notifications.sendNotification(
                            "Bad Suggestions",
                            "We wanted to remind you about your cars extended warranty",
                            true
                        )
                    }
                }
            ) {
                Text("Send a Test Notification")
            }

            Spacer(Modifier.height(8.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
            ) {

                Text("Send Repeated Notifications?")

                val repeatedNotificationsEnabled by settingsManager.isNotificationsEnabled.collectAsState(false)

                notifications.shouldSendRepeatedNotification = repeatedNotificationsEnabled

                Button(
                    onClick = {
                        scope.launch {
                            settingsManager.enableNotifications(!repeatedNotificationsEnabled)
                            notifications.shouldSendRepeatedNotification = repeatedNotificationsEnabled
                            if (repeatedNotificationsEnabled)
                                scheduleNotification(context, settingsManager)
                        }
                    }
                ) {
                    Text(if (repeatedNotificationsEnabled) "Disable" else "Enable")
                }
            }

            val timeInterval by settingsManager.timeInterval.collectAsState(100)
            val timeUnit by settingsManager.timeUnit.collectAsState("MINUTES")

            Row (
                modifier = Modifier,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Notification After")
                Spacer(Modifier.weight(1f))
                timeIntervalInput(timeInterval, settingsManager)
                Spacer(Modifier.width(12.dp))
                timeUnitInput(timeUnit, settingsManager)
            }
        }
    }
}

@Composable
fun timeIntervalInput(
    timeInterval: Int,
    settingsManager: SettingsManager,
) {
    val scope = rememberCoroutineScope()
    val min = 0
    val max = 100

    var textValue by remember { mutableStateOf(timeInterval.toString()) }
    BasicTextField(
        value = textValue,
        onValueChange = { newValue ->
            if (newValue.all { it.isDigit() ||  newValue.isEmpty() }) {
                if (newValue.isEmpty()) {
                    textValue = newValue
                } else {
                    val num = newValue.toIntOrNull() ?: 100
                    if (num in min..max) {
                        textValue = newValue
                        scope.launch {
                            settingsManager.setTimeInterval(num)
                        }
                    }
                }
            }
        },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        textStyle = TextStyle(fontSize = 20.sp, color = Color.Black),
        modifier = Modifier
            .width(IntrinsicSize.Min)
    )
}

@Composable
fun timeUnitInput(
    timeUnit: String,
    settingsManager: SettingsManager
) {
    val scope = rememberCoroutineScope()

    Row(
    ) {
        val selectedColor = 0xFFDBCC78
        val deselectedColor = 0xFFFFEE8C

        Text(
            " SEC ",
            modifier = Modifier
                .clickable(
                    onClick = {
                        scope.launch {
                            settingsManager.setTimeUnit("SECONDS")
                        }
                    },
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() }
                )
                .background(
                    color = Color(if (timeUnit=="SECONDS") selectedColor else deselectedColor),
                    shape = RoundedCornerShape(topStart = 8.dp, topEnd = 0.dp, bottomStart = 8.dp, bottomEnd = 0.dp)
                )
        )
        Text(
            " MIN ",
            modifier = Modifier
                .clickable(
                    onClick = {
                        scope.launch {
                            settingsManager.setTimeUnit("MINUTES")
                        }
                    },
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() }
                )
                .background(
                    color = Color(if (timeUnit=="MINUTES") selectedColor else deselectedColor,)
                )
        )
        Text(
            " HOUR ",
            modifier = Modifier
                .clickable(
                    onClick = {
                        scope.launch {
                            settingsManager.setTimeUnit("HOURS")
                        }
                    },
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() }
                )
                .background(
                    color = Color(if (timeUnit=="HOURS") selectedColor else deselectedColor),
                )
        )
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    BadSuggestionsTheme {
    }
}