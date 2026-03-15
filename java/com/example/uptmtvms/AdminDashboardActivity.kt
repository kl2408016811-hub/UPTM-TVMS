package com.example.uptmtvms

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class AdminDashboardActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth

    private lateinit var tvWelcome: TextView
    private lateinit var btnLogout: Button
    private lateinit var menuAddVehicle: LinearLayout
    private lateinit var menuVehicleCatalog: LinearLayout
    private lateinit var menuManageBookings: LinearLayout
    private lateinit var menuManageEvents: LinearLayout
    private lateinit var tvPendingCount: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Log.e("🔥HARDCORE", "========================================")
        Log.e("🔥HARDCORE", "AdminDashboardActivity - HARDCORE VERSION")
        Log.e("🔥HARDCORE", "========================================")

        try {
            setContentView(R.layout.activity_admin_dashboard)
            Log.e("🔥HARDCORE", "✅ Content view set")

            db = FirebaseFirestore.getInstance()
            auth = FirebaseAuth.getInstance()
            Log.e("🔥HARDCORE", "✅ Firebase initialized")

            initViews()
            Log.e("🔥HARDCORE", "✅ Views initialized")

            // // ❌❌❌ BYPASS ALL SESSION CHECKS ❌❌❌
            // // Takde checkSession langsung!

            getUserData()
            setupClickListeners()
            loadPendingCount()

            Log.e("🔥HARDCORE", "✅ Setup completed")

        } catch (e: Exception) {
            Log.e("🔥HARDCORE", "💥 CRASH: ${e.message}")
            e.printStackTrace()
        }
    }

    private fun initViews() {
        tvWelcome = findViewById(R.id.welcomeText)
        btnLogout = findViewById(R.id.btnLogout)
        menuAddVehicle = findViewById(R.id.menuAddVehicle)
        menuVehicleCatalog = findViewById(R.id.menuVehicleCatalog)
        menuManageBookings = findViewById(R.id.menuManageBookings)
        menuManageEvents = findViewById(R.id.menuManageEvents)
        tvPendingCount = findViewById(R.id.tvPendingCount)
    }

    private fun getUserData() {
        try {
            val sharedPref = getSharedPreferences("current_user", MODE_PRIVATE)
            val userName = sharedPref.getString("name", "Admin") ?: "Admin"
            tvWelcome.text = "Welcome, $userName!"
            Log.e("🔥HARDCORE", "✅ User data loaded: $userName")
        } catch (e: Exception) {
            Log.e("🔥HARDCORE", "⚠️ Error loading user data: ${e.message}")
            tvWelcome.text = "Welcome, Admin!"
        }
    }

    private fun setupClickListeners() {
        menuAddVehicle.setOnClickListener {
            Log.e("🔥HARDCORE", "Add Vehicle clicked")
            try {
                startActivity(Intent(this, AddVehicleActivity::class.java))
            } catch (e: Exception) {
                Log.e("🔥HARDCORE", "Error: ${e.message}")
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }

        menuVehicleCatalog.setOnClickListener {
            Log.e("🔥HARDCORE", "Vehicle Catalog clicked")
            try {
                val intent = Intent(this, VehicleCatalogActivity::class.java)
                intent.putExtra("ROLE", "admin")
                startActivity(intent)
            } catch (e: Exception) {
                Log.e("🔥HARDCORE", "Error: ${e.message}")
            }
        }

        menuManageBookings.setOnClickListener {
            Log.e("🔥HARDCORE", "Manage Bookings clicked")
            try {
                startActivity(Intent(this, ManageBookingActivity::class.java))
            } catch (e: Exception) {
                Log.e("🔥HARDCORE", "Error: ${e.message}")
            }
        }

        menuManageEvents.setOnClickListener {
            try {
                Log.e("🔥DASH", "🚀 Membuka AdminCalendarActivitySimple...")

                // ✅ GUNA VERSION SIMPLE
                val intent = Intent(this, AdminCalendarActivitySimple::class.java)
                startActivity(intent)

            } catch (e: Exception) {
                Log.e("🔥DASH", "❌ Error: ${e.message}")
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }

        btnLogout.setOnClickListener {
            Log.e("🔥HARDCORE", "Logout clicked")
            logout()
        }
    }

    private fun loadPendingCount() {
        try {
            db.collection("bookings")
                .whereEqualTo("status", "pending")
                .get()
                .addOnSuccessListener { result ->
                    val count = result.size()
                    if (count > 0) {
                        tvPendingCount.text = count.toString()
                        tvPendingCount.visibility = View.VISIBLE
                    } else {
                        tvPendingCount.visibility = View.GONE
                    }
                }
                .addOnFailureListener { e ->
                    Log.e("🔥HARDCORE", "Error loading pending count: ${e.message}")
                    tvPendingCount.visibility = View.GONE
                }
        } catch (e: Exception) {
            Log.e("🔥HARDCORE", "Error in loadPendingCount: ${e.message}")
        }
    }

    private fun logout() {
        try {
            getSharedPreferences("current_user", MODE_PRIVATE).edit().clear().apply()
            auth.signOut()
        } catch (e: Exception) {
            Log.e("🔥HARDCORE", "Error logging out: ${e.message}")
        }

        val intent = Intent(this, SignInActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    override fun onResume() {
        super.onResume()
        Log.e("🔥HARDCORE", "onResume() called")
    }
}