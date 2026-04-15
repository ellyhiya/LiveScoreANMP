package com.ubaya.livescore

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.FirebaseApp
import com.google.firebase.messaging.FirebaseMessaging
import com.ubaya.livescore.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    companion object  {
        var isVisible = false
    }
    private val fcmReceiver = object : BroadcastReceiver() {
        override fun onReceive(p0: Context?, intent: Intent?) {
            val title = intent?.getStringExtra("title") ?: "Message"
            val body = intent?.getStringExtra("body") ?: ""
            val root = findViewById<View>(android.R.id.content)
            Snackbar.make(root, "$title: $body", Snackbar.LENGTH_LONG).show()
        }
    }
    override fun onStart() {
        super.onStart()
        isVisible=true
        registerReceiver(fcmReceiver, IntentFilter("FCM_MESSAGE"), RECEIVER_EXPORTED)
    }

    override fun onStop() {
        super.onStop()
        isVisible=false
        unregisterReceiver(fcmReceiver)
    }
    private lateinit var binding: ActivityMainBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        binding=ActivityMainBinding.inflate(layoutInflater)
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        FirebaseApp.initializeApp(this)

        FirebaseMessaging.getInstance().token
            .addOnCompleteListener { task ->
                if (!task.isSuccessful) {
                    Log.w("FCM", "Fetching FCM token failed", task.exception)
                    return@addOnCompleteListener
                }
                val token = task.result
                Log.d("FCM", "FCM token: $token")
            }
        FirebaseMessaging.getInstance().subscribeToTopic("news")
            .addOnCompleteListener { task ->
                var msg = if (task.isSuccessful) "Subscribed to news" else "Subscription failed"
                Log.d("FCM", msg)
            }

    }
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { isGranted: Boolean ->
        if (isGranted) {
            // FCM SDK (and your app) can post notifications.
            Log.d("permission", "granted")
        } else {
            // Inform user that that your app will not show notifications.
            Log.d("permission", "deny")
        }
    }
    private fun askNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
            ) {
                // FCM SDK (and your app) can post notifications.
                Log.d("permission", "granted")
            } else if (shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS)) {
                // educate user that your beneficial feature needs post notification
                Log.d("permission", "deny")
            } else {
                // Directly ask for the permission
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }


}