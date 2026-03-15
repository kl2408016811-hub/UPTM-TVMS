package com.example.uptmtvms

import android.content.Intent
import android.os.Bundle
import android.widget.*
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.firestore.FirebaseFirestore

class SignInActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore
    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnLogin: Button
    private lateinit var tvSignUpLink: TextView
    private lateinit var progressBar: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sign_in)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        btnLogin = findViewById(R.id.btnLogin)
        tvSignUpLink = findViewById(R.id.tvSignUpLink)
        progressBar = findViewById(R.id.progressBar)

        btnLogin.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (validateInput(email, password)) {
                loginUser(email, password)
            }
        }

        tvSignUpLink.setOnClickListener {
            startActivity(Intent(this, SignUpActivity::class.java))
            finish()
        }
    }

    private fun validateInput(email: String, password: String): Boolean {
        if (email.isEmpty()) {
            etEmail.error = "Email is required"
            return false
        }
        if (password.isEmpty()) {
            etPassword.error = "Password is required"
            return false
        }
        return true
    }

    private fun loginUser(email: String, password: String) {
        progressBar.visibility = View.VISIBLE
        btnLogin.isEnabled = false

        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val user = auth.currentUser

                    db.collection("users").document(user!!.uid)
                        .get()
                        .addOnSuccessListener { document ->
                            progressBar.visibility = View.GONE
                            btnLogin.isEnabled = true

                            if (document.exists()) {
                                val role = document.getString("role") ?: "student"
                                val name = document.getString("name") ?: "User"

                                val prefs = getSharedPreferences("current_user", MODE_PRIVATE)
                                prefs.edit().apply {
                                    putString("uid", user.uid)
                                    putString("email", email)
                                    putString("name", name)
                                    putString("role", role)
                                    apply()
                                }

                                Toast.makeText(this, "Login successful!", Toast.LENGTH_SHORT).show()

                                if (role == "admin") {
                                    startActivity(Intent(this, AdminDashboardActivity::class.java))
                                } else {
                                    startActivity(Intent(this, StudentDashboardActivity::class.java))
                                }
                                finish()
                            } else {
                                Toast.makeText(this, "User data not found", Toast.LENGTH_SHORT).show()
                            }
                        }
                        .addOnFailureListener { e ->
                            progressBar.visibility = View.GONE
                            btnLogin.isEnabled = true
                            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                        }
                } else {
                    progressBar.visibility = View.GONE
                    btnLogin.isEnabled = true
                    val error = task.exception
                    when (error) {
                        is FirebaseAuthInvalidUserException -> {
                            Toast.makeText(this, "Email not registered", Toast.LENGTH_SHORT).show()
                        }
                        is FirebaseAuthInvalidCredentialsException -> {
                            Toast.makeText(this, "Incorrect password", Toast.LENGTH_SHORT).show()
                        }
                        else -> {
                            Toast.makeText(this, "Login failed: ${error?.message}", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
    }
}