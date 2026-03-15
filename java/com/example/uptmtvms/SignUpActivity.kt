package com.example.uptmtvms

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.firestore.FirebaseFirestore

class SignUpActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    private lateinit var logoStudent: LinearLayout
    private lateinit var logoAdmin: LinearLayout
    private lateinit var signUpForm: LinearLayout
    private lateinit var tvFormTitle: TextView
    private lateinit var etFullName: EditText
    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var etConfirmPassword: EditText
    private lateinit var tvPasswordHint: TextView
    private lateinit var tvPasswordMatchError: TextView
    private lateinit var btnSignUp: Button
    private lateinit var tvSignInLink: TextView
    private lateinit var progressBar: ProgressBar

    private var selectedRole: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sign_up)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        initViews()
        setupClickListeners()
        setupTextWatchers()
    }

    private fun initViews() {
        logoStudent = findViewById(R.id.logoStudent)
        logoAdmin = findViewById(R.id.logoAdmin)
        signUpForm = findViewById(R.id.signUpForm)
        tvFormTitle = findViewById(R.id.tvFormTitle)
        etFullName = findViewById(R.id.etFullName)
        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        etConfirmPassword = findViewById(R.id.etConfirmPassword)
        tvPasswordHint = findViewById(R.id.tvPasswordHint)
        tvPasswordMatchError = findViewById(R.id.tvPasswordMatchError)
        btnSignUp = findViewById(R.id.btnSignUp)
        tvSignInLink = findViewById(R.id.tvSignInLink)
        progressBar = findViewById(R.id.progressBar)
    }

    private fun setupClickListeners() {
        logoStudent.setOnClickListener {
            selectedRole = "student"
            highlightLogo(logoStudent, logoAdmin)
            showSignUpForm("Student")
        }

        logoAdmin.setOnClickListener {
            selectedRole = "admin"
            highlightLogo(logoAdmin, logoStudent)
            showSignUpForm("Admin")
        }

        btnSignUp.setOnClickListener {
            registerUser()
        }

        tvSignInLink.setOnClickListener {
            startActivity(Intent(this, SignInActivity::class.java))
            finish()
        }
    }

    private fun setupTextWatchers() {
        etPassword.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                validatePassword(s.toString())
            }
        })

        etConfirmPassword.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                checkPasswordMatch()
            }
        })
    }

    private fun validatePassword(password: String) {
        val hasMinLength = password.length >= 8
        val hasNumber = password.any { it.isDigit() }
        val hasUpperCase = password.any { it.isUpperCase() }
        val hasSymbol = password.any { "!@#\$%^&*()_+-=[]{}|;:,.<>?".contains(it) }

        val hintText = buildString {
            append("• At least 8 characters")
            if (hasMinLength) append(" ✓") else append(" ✗")
            append("\n• Include 1 number")
            if (hasNumber) append(" ✓") else append(" ✗")
            append("\n• Include 1 uppercase letter")
            if (hasUpperCase) append(" ✓") else append(" ✗")
            append("\n• Include 1 symbol (!@#\$%)")
            if (hasSymbol) append(" ✓") else append(" ✗")
        }
        tvPasswordHint.text = hintText
    }

    private fun checkPasswordMatch() {
        val password = etPassword.text.toString()
        val confirmPassword = etConfirmPassword.text.toString()

        if (confirmPassword.isNotEmpty() && password != confirmPassword) {
            tvPasswordMatchError.visibility = View.VISIBLE
        } else {
            tvPasswordMatchError.visibility = View.GONE
        }
    }

    private fun highlightLogo(selected: LinearLayout, unselected: LinearLayout) {
        selected.setBackgroundResource(R.drawable.logo_selected)
        unselected.setBackgroundResource(R.drawable.logo_unselected)
    }

    private fun showSignUpForm(role: String) {
        tvFormTitle.text = "Complete $role Information"
        signUpForm.visibility = View.VISIBLE
    }

    private fun registerUser() {
        if (selectedRole.isEmpty()) {
            Toast.makeText(this, "Please select account type", Toast.LENGTH_SHORT).show()
            return
        }

        val fullName = etFullName.text.toString().trim()
        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString().trim()
        val confirmPassword = etConfirmPassword.text.toString().trim()

        if (fullName.isEmpty()) {
            etFullName.error = "Name is required"
            return
        }
        if (email.isEmpty()) {
            etEmail.error = "Email is required"
            return
        }
        if (password.isEmpty()) {
            etPassword.error = "Password is required"
            return
        }
        if (!isPasswordValid(password)) {
            Toast.makeText(this, "Password does not meet requirements", Toast.LENGTH_SHORT).show()
            return
        }
        if (password != confirmPassword) {
            etConfirmPassword.error = "Passwords do not match"
            return
        }

        progressBar.visibility = View.VISIBLE
        btnSignUp.isEnabled = false

        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val user = auth.currentUser
                    val uid = user?.uid ?: return@addOnCompleteListener

                    val userData = hashMapOf(
                        "uid" to uid,
                        "name" to fullName,
                        "email" to email,
                        "role" to selectedRole,
                        "createdAt" to com.google.firebase.Timestamp.now()
                    )

                    db.collection("users").document(uid)
                        .set(userData)
                        .addOnSuccessListener {
                            progressBar.visibility = View.GONE
                            Toast.makeText(this, "Account created successfully!", Toast.LENGTH_SHORT).show()
                            startActivity(Intent(this, SignInActivity::class.java))
                            finish()
                        }
                        .addOnFailureListener { e ->
                            progressBar.visibility = View.GONE
                            btnSignUp.isEnabled = true
                            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                        }
                } else {
                    progressBar.visibility = View.GONE
                    btnSignUp.isEnabled = true
                    val error = task.exception
                    when (error) {
                        is FirebaseAuthUserCollisionException -> {
                            Toast.makeText(this, "Email already registered", Toast.LENGTH_SHORT).show()
                        }
                        else -> {
                            Toast.makeText(this, "Registration failed: ${error?.message}", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
    }

    private fun isPasswordValid(password: String): Boolean {
        return password.length >= 8 &&
                password.any { it.isDigit() } &&
                password.any { it.isUpperCase() } &&
                password.any { "!@#\$%^&*()_+-=[]{}|;:,.<>?".contains(it) }
    }
}