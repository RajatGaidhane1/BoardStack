package com.projemanag.activities

import android.content.Intent
import android.os.Bundle
import android.view.WindowManager
import androidx.appcompat.app.AppCompatActivity
import com.projemanag.databinding.ActivityIntroBinding

class IntroActivity : AppCompatActivity() { // defines a screen in the app. An Activity is one screen.

    private lateinit var binding: ActivityIntroBinding

    override fun onCreate(savedInstanceState: Bundle?) { // onCreate : runs when the screen opens. It does the setup.
        super.onCreate(savedInstanceState)

        binding = ActivityIntroBinding.inflate(layoutInflater)
        setContentView(binding.root)

        window.setFlags(
            WindowManager.LayoutParams.FLAG_FULLSCREEN, // hides the phone's status bar at the top, so the screen fills the whole display.
            WindowManager.LayoutParams.FLAG_FULLSCREEN
        )
// Tells each button what to do when tapped. The sign-in button opens SignInActivity, and the sign-up button opens SignUpActivity.
        binding.btnSignInIntro.setOnClickListener {
            startActivity(Intent(this@IntroActivity, SignInActivity::class.java))
        }

        binding.btnSignUpIntro.setOnClickListener {
            startActivity(Intent(this@IntroActivity, SignUpActivity::class.java))
        }
    }
}