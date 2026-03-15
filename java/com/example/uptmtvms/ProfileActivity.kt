package com.example.uptmtvms

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class ProfileActivity : AppCompatActivity() {

    private lateinit var etName: EditText
    private lateinit var tvEmail: TextView
    private lateinit var btnSave: Button
    private lateinit var btnChangePassword: Button
    private lateinit var btnBack: Button
    private lateinit var progressBar: ProgressBar

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore
    private lateinit var prefs: android.content.SharedPreferences

    private var userId: String = ""
    private var userEmail: String = ""
    private var userRole: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Log.d("PROFILE", "onCreate started")

        try {
            setContentView(R.layout.activity_profile)
            Log.d("PROFILE", "ContentView set")

            auth = FirebaseAuth.getInstance()
            db = FirebaseFirestore.getInstance()
            prefs = getSharedPreferences("current_user", MODE_PRIVATE)
            Log.d("PROFILE", "Firebase and prefs initialized")

            userId = prefs.getString("uid", "") ?: ""
            userEmail = prefs.getString("email", "") ?: ""
            userRole = prefs.getString("role", "student") ?: "student"

            Log.d("PROFILE", "userId: $userId")
            Log.d("PROFILE", "userEmail: $userEmail")
            Log.d("PROFILE", "userRole: $userRole")
            Log.d("PROFILE", "auth.currentUser: ${auth.currentUser?.uid}")

            if (userId.isEmpty() || auth.currentUser == null) {
                Log.e("PROFILE", "Session invalid - userId: $userId, currentUser: ${auth.currentUser?.uid}")
                Toast.makeText(this, "Session expired. Please login again.", Toast.LENGTH_SHORT).show()
                redirectToLogin()
                return
            }

            initViews()
            loadUserData()
            setupListeners()

        } catch (e: Exception) {
            Log.e("PROFILE", "Error in onCreate: ${e.message}")
            e.printStackTrace()
            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            redirectToLogin()
        }
    }

    private fun initViews() {
        try {
            etName = findViewById(R.id.etName)
            tvEmail = findViewById(R.id.tvEmail)
            btnSave = findViewById(R.id.btnSave)
            btnChangePassword = findViewById(R.id.btnChangePassword)
            btnBack = findViewById(R.id.btnBack)
            progressBar = findViewById(R.id.progressBar)

            tvEmail.text = userEmail

            Log.d("PROFILE", "Views initialized successfully")
        } catch (e: Exception) {
            Log.e("PROFILE", "Error in initViews: ${e.message}")
            Toast.makeText(this, "Error loading profile page", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun loadUserData() {
        progressBar.visibility = View.VISIBLE
        Log.d("PROFILE", "Loading user data for userId: $userId")

        db.collection("users").document(userId)
            .get()
            .addOnSuccessListener { document ->
                progressBar.visibility = View.GONE
                Log.d("PROFILE", "User data loaded. Document exists: ${document.exists()}")

                if (document.exists()) {
                    val name = document.getString("name") ?: ""
                    etName.setText(name)
                    Log.d("PROFILE", "Name loaded: $name")
                } else {
                    Log.e("PROFILE", "User document does not exist")
                    Toast.makeText(this, "User data not found", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener { e ->
                progressBar.visibility = View.GONE
                Log.e("PROFILE", "Error loading user data: ${e.message}")

                if (e.message?.contains("PERMISSION_DENIED") == true) {
                    Toast.makeText(this, "Permission denied. Please login again.", Toast.LENGTH_SHORT).show()
                    redirectToLogin()
                } else {
                    Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
    }

    private fun setupListeners() {
        btnBack.setOnClickListener {
            Log.d("PROFILE", "Back button clicked")
            finish()
        }

        btnSave.setOnClickListener {
            Log.d("PROFILE", "Save button clicked")
            saveProfile()
        }

        btnChangePassword.setOnClickListener {
            Log.d("PROFILE", "Change password button clicked")
            showChangePasswordDialog()
        }
    }

    private fun saveProfile() {
        val name = etName.text.toString().trim()
        Log.d("PROFILE", "Saving profile with name: $name")

        if (name.isEmpty()) {
            etName.error = "Name cannot be empty"
            return
        }

        progressBar.visibility = View.VISIBLE
        btnSave.isEnabled = false

        val updates = mapOf(
            "name" to name
        )

        db.collection("users").document(userId)
            .update(updates)
            .addOnSuccessListener {
                progressBar.visibility = View.GONE
                btnSave.isEnabled = true

                prefs.edit().putString("name", name).apply()

                Log.d("PROFILE", "Profile updated successfully")
                Toast.makeText(this, "Profile updated!", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                progressBar.visibility = View.GONE
                btnSave.isEnabled = true
                Log.e("PROFILE", "Error updating profile: ${e.message}")
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun showChangePasswordDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_change_password, null)

        val etCurrentPassword = dialogView.findViewById<EditText>(R.id.etCurrentPassword)
        val etNewPassword = dialogView.findViewById<EditText>(R.id.etNewPassword)
        val etConfirmPassword = dialogView.findViewById<EditText>(R.id.etConfirmPassword)
        val tvPasswordHint = dialogView.findViewById<TextView>(R.id.tvPasswordHint)

        etNewPassword.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val password = s.toString()
                val hint = buildString {
                    append("Password must:\n")
                    append(if (password.length >= 8) "✓ " else "✗ ")
                    append("At least 8 characters\n")
                    append(if (password.any { it.isDigit() }) "✓ " else "✗ ")
                    append("Include at least 1 number\n")
                    append(if (password.any { it.isUpperCase() }) "✓ " else "✗ ")
                    append("Include at least 1 uppercase letter\n")
                    append(if (password.any { "!@#\$%^&*()".contains(it) }) "✓ " else "✗ ")
                    append("Include at least 1 symbol (!@#\$%^&*)")
                }
                tvPasswordHint.text = hint
            }
        })

        val dialog = AlertDialog.Builder(this)
            .setTitle("Change Password")
            .setView(dialogView)
            .setPositiveButton("Change", null)
            .setNegativeButton("Cancel", null)
            .create()

        dialog.setOnShowListener {
            val button = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            button.setOnClickListener {
                val currentPassword = etCurrentPassword.text.toString()
                val newPassword = etNewPassword.text.toString()
                val confirmPassword = etConfirmPassword.text.toString()

                Log.d("PROFILE", "Change password attempt")

                when {
                    currentPassword.isEmpty() -> {
                        Toast.makeText(this, "Current password required", Toast.LENGTH_SHORT).show()
                    }
                    newPassword.isEmpty() -> {
                        Toast.makeText(this, "New password required", Toast.LENGTH_SHORT).show()
                    }
                    newPassword != confirmPassword -> {
                        Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show()
                    }
                    !isPasswordValid(newPassword) -> {
                        Toast.makeText(this, "Password does not meet requirements", Toast.LENGTH_SHORT).show()
                    }
                    else -> {
                        dialog.dismiss()
                        changePassword(currentPassword, newPassword)
                    }
                }
            }
        }

        dialog.show()
    }

    private fun isPasswordValid(password: String): Boolean {
        return password.length >= 8 &&
                password.any { it.isDigit() } &&
                password.any { it.isUpperCase() } &&
                password.any { "!@#\$%^&*()".contains(it) }
    }

    private fun changePassword(currentPassword: String, newPassword: String) {
        progressBar.visibility = View.VISIBLE
        Log.d("PROFILE", "Changing password")

        val user = auth.currentUser ?: run {
            progressBar.visibility = View.GONE
            Log.e("PROFILE", "User not logged in")
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show()
            redirectToLogin()
            return
        }

        val credential = EmailAuthProvider.getCredential(userEmail, currentPassword)

        user.reauthenticate(credential)
            .addOnSuccessListener {
                Log.d("PROFILE", "Reauthentication successful")
                user.updatePassword(newPassword)
                    .addOnSuccessListener {
                        progressBar.visibility = View.GONE
                        Log.d("PROFILE", "Password changed successfully")
                        Toast.makeText(this, "Password changed!", Toast.LENGTH_SHORT).show()
                    }
                    .addOnFailureListener { e ->
                        progressBar.visibility = View.GONE
                        Log.e("PROFILE", "Error updating password: ${e.message}")
                        Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
            }
            .addOnFailureListener { e ->
                progressBar.visibility = View.GONE
                Log.e("PROFILE", "Reauthentication failed: ${e.message}")
                Toast.makeText(this, "Current password is incorrect", Toast.LENGTH_SHORT).show()
            }
    }

    private fun redirectToLogin() {
        Log.d("PROFILE", "Redirecting to login")
        val intent = Intent(this, SignInActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}