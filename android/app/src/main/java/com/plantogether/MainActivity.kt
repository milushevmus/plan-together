package com.plantogether

import android.os.Bundle
import android.os.Build
import android.content.pm.PackageManager
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.plantogether.ui.PlanApp
import com.plantogether.ui.PlanViewModel
import com.plantogether.data.PersonalisationClient

class MainActivity : ComponentActivity() {
    private val localNetworkPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { }
    private val model by lazy {
        ViewModelProvider(this, viewModelFactory {
            initializer { PlanViewModel((application as PlanTogetherApplication).repository, PersonalisationClient(BuildConfig.BACKEND_URL)) }
        })[PlanViewModel::class.java]
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        model.lockChoices()
        setContent { PlanApp(model) }
        // Android 17 protects LAN sockets even with INTERNET granted. This local
        // development permission is declared only in the debug manifest.
        if (BuildConfig.DEBUG && BuildConfig.BACKEND_URL.startsWith("http://10.0.2.2:") && Build.VERSION.SDK_INT >= 37) {
            val permission = "android.permission.ACCESS_LOCAL_NETWORK"
            val preferences = getSharedPreferences("local-service", MODE_PRIVATE)
            if (checkSelfPermission(permission) != PackageManager.PERMISSION_GRANTED &&
                !preferences.getBoolean("permission-requested", false)) {
                preferences.edit().putBoolean("permission-requested", true).apply()
                localNetworkPermission.launch(permission)
            }
        }
    }
    override fun onPause() {
        model.lockChoices()
        super.onPause()
    }
}
