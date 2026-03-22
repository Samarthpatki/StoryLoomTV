package com.samarth.storyloomtv.presentation.splash

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import com.samarth.storyloomtv.MainActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@SuppressLint("CustomSplashScreen")
@AndroidEntryPoint
class SplashActivity : ComponentActivity() {

    private val viewModel: SplashViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // No setContentView() here as we use the window background from the theme

        lifecycleScope.launch {
            viewModel.navigationRoute.collect { route ->
                if (route != null) {
                    navigateToMain(route)
                }
            }
        }
    }

    private fun navigateToMain(startDestination: String) {
        val intent = Intent(this, MainActivity::class.java).apply {
            putExtra(MainActivity.START_DESTINATION, startDestination)
        }
        startActivity(intent)
        finish()
        @Suppress("DEPRECATION")
        overridePendingTransition(
            android.R.anim.fade_in,
            android.R.anim.fade_out
        )
    }
}
