package com.example.uptmtvms

import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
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
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query

class StudentDashboardActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth
    private var notificationListener: ListenerRegistration? = null
    private lateinit var statusIcon: TextView

    private lateinit var tvWelcome: TextView
    private lateinit var btnLogout: Button
    private lateinit var menuNewBooking: LinearLayout
    private lateinit var menuVehicleCatalog: LinearLayout
    private lateinit var menuMyBookings: LinearLayout
    private lateinit var menuProfile: LinearLayout
    private lateinit var menuCalendar: LinearLayout

    private var userEmail: String = ""
    private var userName: String = ""
    private var userRole: String = "student"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_student_dashboard)

        db = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()

        initViews()
        getUserData()

        tvWelcome.text = "Welcome, $userName"

        setupClickListeners()
        listenForNotifications(userEmail)
        updateBookingStatus(userEmail)
    }

    private fun initViews() {
        tvWelcome = findViewById(R.id.welcomeText)
        btnLogout = findViewById(R.id.btnLogout)
        menuNewBooking = findViewById(R.id.menuNewBooking)
        menuVehicleCatalog = findViewById(R.id.menuVehicleCatalog)
        menuMyBookings = findViewById(R.id.menuMyBookings)
        menuProfile = findViewById(R.id.menuProfile)
        menuCalendar = findViewById(R.id.menuCalendar)
        statusIcon = findViewById(R.id.statusIcon)

        statusIcon.visibility = View.GONE
    }

    private fun getUserData() {
        val sharedPref = getSharedPreferences("current_user", MODE_PRIVATE)
        userEmail = sharedPref.getString("email", "") ?: ""
        userName = sharedPref.getString("name", "Student") ?: "Student"
        userRole = sharedPref.getString("role", "student") ?: "student"

        Log.d("STUDENT_DASH", "User email: $userEmail")
        Log.d("STUDENT_DASH", "User name: $userName")
        Log.d("STUDENT_DASH", "User role: $userRole")
    }

    private fun setupClickListeners() {
        menuNewBooking.setOnClickListener {
            startActivity(Intent(this, NewBookingActivity::class.java))
        }

        menuVehicleCatalog.setOnClickListener {
            val intent = Intent(this, VehicleCatalogActivity::class.java)
            intent.putExtra("ROLE", userRole)
            startActivity(intent)
        }

        menuMyBookings.setOnClickListener {
            startActivity(Intent(this, MyBookingsActivity::class.java))
        }

        menuProfile.setOnClickListener {
            try {
                // Check session before opening profile
                if (auth.currentUser == null) {
                    Toast.makeText(this, "Session expired. Please login again.", Toast.LENGTH_SHORT).show()
                    logout()
                    return@setOnClickListener
                }

                val intent = Intent(this, ProfileActivity::class.java)
                startActivity(intent)
            } catch (e: Exception) {
                Log.e("STUDENT_DASH", "Error opening profile: ${e.message}")
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                e.printStackTrace()
            }
        }

        menuCalendar.setOnClickListener {
            try {
                startActivity(Intent(this, CalendarActivity::class.java))
            } catch (e: Exception) {
                Log.e("STUDENT_DASH", "Error opening calendar: ${e.message}")
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                e.printStackTrace()
            }
        }

        btnLogout.setOnClickListener {
            logout()
        }
    }

    private fun logout() {
        notificationListener?.remove()

        // Clear SharedPreferences
        val editor = getSharedPreferences("current_user", MODE_PRIVATE).edit()
        editor.clear()
        editor.apply()

        // Sign out from Firebase
        auth.signOut()

        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    private fun listenForNotifications(studentEmail: String) {
        if (studentEmail.isEmpty()) return

        notificationListener = db.collection("notifications")
            .whereEqualTo("studentEmail", studentEmail)
            .whereEqualTo("read", false)
            .addSnapshotListener { snapshots, error ->
                if (error != null) {
                    Log.e("STUDENT_DASH", "Error listening to notifications: ${error.message}")
                    return@addSnapshotListener
                }

                if (snapshots != null) {
                    for (document in snapshots) {
                        val notif = document.data
                        val bookingId = notif["bookingId"] as? String ?: continue
                        val status = notif["status"] as? String ?: continue

                        db.collection("bookings").document(bookingId)
                            .get()
                            .addOnSuccessListener { bookingDoc ->
                                if (bookingDoc.exists()) {
                                    val vehicleName = bookingDoc.getString("vehicleName") ?: "Vehicle"
                                    val date = bookingDoc.getString("bookingDate") ?: "20 February 2026"
                                    val time = bookingDoc.getString("bookingTime") ?: "10:00 AM - 2:00 PM"

                                    showStatusDialog(status, vehicleName, date, time)

                                    document.reference.update("read", true)

                                    updateBookingStatus(studentEmail)
                                }
                            }
                    }
                }
            }
    }

    private fun showStatusDialog(status: String, vehicleName: String, date: String, time: String) {
        try {
            val dialog = AlertDialog.Builder(this)
                .setView(R.layout.dialog_status)
                .create()

            dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            dialog.show()

            val ivStatusIcon = dialog.findViewById<TextView>(R.id.ivStatusIcon)
            val tvStatusTitle = dialog.findViewById<TextView>(R.id.tvStatusTitle)
            val tvStatusMessage = dialog.findViewById<TextView>(R.id.tvStatusMessage)
            val tvStatusBadge = dialog.findViewById<TextView>(R.id.tvStatusBadge)
            val tvVehicleName = dialog.findViewById<TextView>(R.id.tvVehicleName)
            val tvDate = dialog.findViewById<TextView>(R.id.tvDate)
            val tvTime = dialog.findViewById<TextView>(R.id.tvTime)
            val btnOk = dialog.findViewById<Button>(R.id.btnOk)

            tvVehicleName?.text = vehicleName
            tvDate?.text = date
            tvTime?.text = time

            when (status.lowercase()) {
                "approved" -> {
                    ivStatusIcon?.text = "✅"
                    ivStatusIcon?.setTextColor(Color.GREEN)
                    ivStatusIcon?.textSize = 60f
                    tvStatusTitle?.text = "Booking Approved ✅"
                    tvStatusMessage?.text = "Congratulations! Your booking has been approved."
                    tvStatusBadge?.text = "✅ APPROVED"
                    tvStatusBadge?.setBackgroundColor(Color.GREEN)
                }
                "rejected" -> {
                    ivStatusIcon?.text = "❌"
                    ivStatusIcon?.setTextColor(Color.RED)
                    ivStatusIcon?.textSize = 60f
                    tvStatusTitle?.text = "Booking Rejected ❌"
                    tvStatusMessage?.text = "Sorry, your booking has been rejected."
                    tvStatusBadge?.text = "❌ REJECTED"
                    tvStatusBadge?.setBackgroundColor(Color.RED)
                }
                "pending" -> {
                    ivStatusIcon?.text = "⏳"
                    ivStatusIcon?.setTextColor(Color.parseColor("#FF9800"))
                    ivStatusIcon?.textSize = 60f
                    tvStatusTitle?.text = "Booking Pending ⏳"
                    tvStatusMessage?.text = "Your booking is being processed."
                    tvStatusBadge?.text = "⏳ PENDING"
                    tvStatusBadge?.setBackgroundColor(Color.parseColor("#FF9800"))
                }
                else -> {
                    ivStatusIcon?.text = "ℹ️"
                    ivStatusIcon?.setTextColor(Color.BLUE)
                    ivStatusIcon?.textSize = 60f
                    tvStatusTitle?.text = "Notification"
                    tvStatusMessage?.text = "Your booking status has been updated."
                    tvStatusBadge?.text = "ℹ️ INFO"
                    tvStatusBadge?.setBackgroundColor(Color.BLUE)
                }
            }

            btnOk?.setOnClickListener {
                dialog.dismiss()
            }
        } catch (e: Exception) {
            Log.e("STUDENT_DASH", "Error showing dialog: ${e.message}")
        }
    }

    private fun updateBookingStatus(studentEmail: String) {
        // Function kept but does nothing - status icon is hidden
    }

    override fun onDestroy() {
        super.onDestroy()
        notificationListener?.remove()
    }
}