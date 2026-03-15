package com.example.uptmtvms

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val btnSignUp = findViewById<Button?>(R.id.btnSignUp)
        val btnSignIn = findViewById<Button?>(R.id.btnLogin)

        if (btnSignUp == null) {
            Toast.makeText(this, "Error: btnSignUp not found in layout", Toast.LENGTH_LONG).show()
            return
        }
        if (btnSignIn == null) {
            Toast.makeText(this, "Error: btnSignIn not found in layout", Toast.LENGTH_LONG).show()
            return
        }

        btnSignUp.setOnClickListener {
            startActivity(Intent(this, SignUpActivity::class.java))
        }

        btnSignIn.setOnClickListener {
            startActivity(Intent(this, SignInActivity::class.java))
        }
    }
}