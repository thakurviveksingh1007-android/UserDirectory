package com.example.userdirectory.ui.splash

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.userdirectory.databinding.ActivitySplashBinding
import com.example.userdirectory.ui.main.MainActivity
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        startSplash()
    }

    private fun startSplash() {
        lifecycleScope.launch {
            delay(2000)
            openMainActivity()
        }
    }

    private fun openMainActivity() {
        val intent = Intent(
            this@SplashActivity,
            MainActivity::class.java
        )

        startActivity(intent)
        finish()
    }
}