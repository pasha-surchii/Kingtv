package com.example
import com.example.ui.components.LiaDashboard
import com.example.ui.components.AppGate
import com.example.ui.components.UpdatePrompt
import com.example.ui.theme.MyApplicationTheme

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.LiaViewModel

class MainActivity : ComponentActivity() {
    private val notificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (!granted) showNotificationsOffDialog()
        }

    private fun showNotificationsOffDialog() {
        android.app.AlertDialog.Builder(this)
            .setTitle("ئاگادارکردنەوە کوژاوەتەوە")
            .setMessage("بۆ وەرگرتنی ئاگادارکردنەوەی King TV، ڕێپێدانی Notifications چالاک بکە.")
            .setPositiveButton("ڕێکخستن") { _, _ ->
                startActivity(
                    android.content.Intent(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                        .putExtra(android.provider.Settings.EXTRA_APP_PACKAGE, packageName)
                )
            }
            .setNegativeButton("دواتر", null)
            .show()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        KingFix.installCrashLogger(this)
        KingFix.showLastCrash(this) { start() }
    }

    private fun start() {
        KingFix.seed(this)
        if (android.os.Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) !=
            android.content.pm.PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermission.launch(android.Manifest.permission.POST_NOTIFICATIONS)
        } else if (!androidx.core.app.NotificationManagerCompat.from(this).areNotificationsEnabled()) {
            showNotificationsOffDialog()
        }
        com.example.data.KingNotifier.warnIfSilenced(this)
        window.setFlags(
            android.view.WindowManager.LayoutParams.FLAG_SECURE,
            android.view.WindowManager.LayoutParams.FLAG_SECURE
        )
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                AppGate {
                    val viewModel: LiaViewModel = viewModel()
                    LiaDashboard(viewModel = viewModel, modifier = Modifier.fillMaxSize())
                    UpdatePrompt()
                }
            }
        }
    }
}
