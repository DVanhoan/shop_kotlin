package com.hoan.myapplication.activities

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.hoan.myapplication.databinding.ActivitySplashBinding

class SplashActivity : AppCompatActivity() {

    private lateinit var binding : ActivitySplashBinding

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)

        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()

        binding.imgCarrot.alpha = 0f
        binding.imgCarrot.animate().setDuration(2000).alpha(1f).withEndAction {
            if (auth.currentUser != null) {
                intent = Intent(this, MainActivity::class.java)
                startActivity(intent)
            } else {
                intent = Intent(this, SignInActivity::class.java)
                startActivity(intent)
            }
            finish()
        }



    }

}