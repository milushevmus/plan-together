package com.plantogether

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.plantogether.ui.PlanApp
import com.plantogether.ui.PlanViewModel

class MainActivity : ComponentActivity() {
    private val model by lazy {
        ViewModelProvider(this, viewModelFactory {
            initializer { PlanViewModel((application as PlanTogetherApplication).repository) }
        })[PlanViewModel::class.java]
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        model.lockChoices()
        setContent { PlanApp(model) }
    }
    override fun onPause() {
        model.lockChoices()
        super.onPause()
    }
}
