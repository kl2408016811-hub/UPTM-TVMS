package com.example.uptmtvms

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class ManageBookingActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var emptyState: LinearLayout
    private lateinit var tabPending: TextView
    private lateinit var tabApproved: TextView
    private lateinit var tabRejected: TextView
    private lateinit var btnBack: Button
    private lateinit var tvEmptyMessage: TextView
    private lateinit var tvEmptySubMessage: TextView

    private lateinit var adapter: AdminBookingAdapter
    private var bookingList = mutableListOf<Booking>()
    private var filteredList = mutableListOf<Booking>()
    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth
    private var currentTab = "pending"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (!checkSession()) {
            return
        }

        try {
            setContentView(R.layout.activity_manage_booking)

            Log.d("MANAGE_BOOKING", "Activity started successfully")

            db = FirebaseFirestore.getInstance()
            auth = FirebaseAuth.getInstance()

            initViews()
            setupTabs()
            setupRecyclerView()
            loadBookings()

        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun checkSession(): Boolean {
        val prefs = getSharedPreferences("current_user", MODE_PRIVATE)
        val uid = prefs.getString("uid", "")
        val role = prefs.getString("role", "")

        Log.d("MANAGE_BOOKING", "Session check - UID: $uid, Role: $role")

        val currentUser = FirebaseAuth.getInstance().currentUser

        if (uid.isNullOrEmpty() || role != "admin" || currentUser == null) {
            Log.d("MANAGE_BOOKING", "Session invalid, redirecting to login")
            Toast.makeText(this, "Session expired. Please login again.", Toast.LENGTH_SHORT).show()

            val intent = Intent(this, SignInActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
            return false
        }

        return true
    }

    private fun initViews() {
        recyclerView = findViewById(R.id.recyclerView)
        progressBar = findViewById(R.id.progressBar)
        emptyState = findViewById(R.id.emptyState)
        tabPending = findViewById(R.id.tabPending)
        tabApproved = findViewById(R.id.tabApproved)
        tabRejected = findViewById(R.id.tabRejected)
        btnBack = findViewById(R.id.btnBack)

        tvEmptyMessage = emptyState.findViewById(R.id.tvEmptyMessage)
        tvEmptySubMessage = emptyState.findViewById(R.id.tvEmptySubMessage)

        btnBack.setOnClickListener {
            finish()
        }
    }

    private fun setupTabs() {
        updateTabSelection(tabPending, tabApproved, tabRejected)

        tabPending.setOnClickListener {
            updateTabSelection(tabPending, tabApproved, tabRejected)
            currentTab = "pending"
            filterBookings()
        }

        tabApproved.setOnClickListener {
            updateTabSelection(tabApproved, tabPending, tabRejected)
            currentTab = "approved"
            filterBookings()
        }

        tabRejected.setOnClickListener {
            updateTabSelection(tabRejected, tabPending, tabApproved)
            currentTab = "rejected"
            filterBookings()
        }
    }

    private fun updateTabSelection(selected: TextView, unselected1: TextView, unselected2: TextView) {
        selected.setBackgroundColor(resources.getColor(android.R.color.holo_blue_dark))
        selected.setTextColor(resources.getColor(android.R.color.white))

        unselected1.setBackgroundColor(resources.getColor(android.R.color.darker_gray))
        unselected1.setTextColor(resources.getColor(android.R.color.black))

        unselected2.setBackgroundColor(resources.getColor(android.R.color.darker_gray))
        unselected2.setTextColor(resources.getColor(android.R.color.black))
    }

    private fun setupRecyclerView() {
        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = AdminBookingAdapter(filteredList) { booking, action ->
            when (action) {
                "approve" -> showConfirmDialog(booking, "approve")
                "reject" -> showConfirmDialog(booking, "reject")
            }
        }
        recyclerView.adapter = adapter
    }

    private fun loadBookings() {
        if (!checkSession()) {
            return
        }

        progressBar.visibility = View.VISIBLE
        recyclerView.visibility = View.GONE
        emptyState.visibility = View.GONE

        db.collection("bookings")
            .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .get()
            .addOnSuccessListener { result ->
                bookingList.clear()

                Log.d("MANAGE_BOOKING", "Found ${result.size()} bookings")

                for (document in result) {
                    try {
                        val data = document.data

                        val booking = Booking().apply {
                            id = document.id
                            studentName = data["studentName"] as? String ?: ""
                            studentEmail = data["studentEmail"] as? String ?: ""
                            studentId = data["studentId"] as? String ?: ""
                            vehicleName = data["vehicleName"] as? String ?: ""
                            vehicleType = data["vehicleType"] as? String ?: ""
                            vehicleNumber = data["vehicleNumber"] as? String ?: ""
                            tripType = data["tripType"] as? String ?: ""
                            from = data["from"] as? String ?: ""
                            to = data["to"] as? String ?: ""
                            distance = data["distance"] as? Double ?: 0.0
                            price = data["price"] as? Double ?: 0.0
                            tripId = data["tripId"] as? String ?: ""
                            bookingDate = data["bookingDate"] as? String ?: ""
                            bookingTime = data["bookingTime"] as? String ?: ""
                            returnTrip = data["returnTrip"] as? Boolean ?: false
                            status = data["status"] as? String ?: "pending"
                            timestamp = data["timestamp"] as? Long ?: System.currentTimeMillis()
                            notes = data["notes"] as? String ?: ""
                            vehicleId = data["vehicleId"] as? String ?: ""
                        }

                        bookingList.add(booking)

                    } catch (e: Exception) {
                        Log.e("MANAGE_BOOKING", "Error parsing booking: ${e.message}")
                    }
                }

                filterBookings()
            }
            .addOnFailureListener { e ->
                progressBar.visibility = View.GONE

                when {
                    e.message?.contains("PERMISSION_DENIED") == true -> {
                        tvEmptyMessage.text = "Permission Denied"
                        tvEmptySubMessage.text = "Please check Firebase Rules"
                        Toast.makeText(this, "Firebase Rules: Check your rules!", Toast.LENGTH_LONG).show()

                        if (FirebaseAuth.getInstance().currentUser == null) {
                            redirectToLogin()
                        }
                    }
                    e.message?.contains("FAILED_PRECONDITION") == true -> {
                        tvEmptyMessage.text = "Index Required"
                        tvEmptySubMessage.text = "Create index in Firebase Console"
                    }
                    else -> {
                        tvEmptyMessage.text = "Error Loading Bookings"
                        tvEmptySubMessage.text = e.message ?: "Unknown error"
                    }
                }

                emptyState.visibility = View.VISIBLE
                Log.e("MANAGE_BOOKING", "Error loading bookings", e)
            }
    }

    private fun filterBookings() {
        if (!::adapter.isInitialized) {
            Log.e("MANAGE_BOOKING", "Adapter not initialized yet - skipping filter")
            return
        }

        filteredList.clear()
        filteredList.addAll(bookingList.filter { it.status == currentTab })
        adapter.notifyDataSetChanged()

        progressBar.visibility = View.GONE

        if (filteredList.isEmpty()) {
            emptyState.visibility = View.VISIBLE
            recyclerView.visibility = View.GONE

            tvEmptyMessage.text = when (currentTab) {
                "pending" -> "No Pending Bookings"
                "approved" -> "No Approved Bookings"
                "rejected" -> "No Rejected Bookings"
                else -> "No Bookings Found"
            }
            tvEmptySubMessage.text = when (currentTab) {
                "pending" -> "New bookings will appear here"
                "approved" -> "Approved bookings will appear here"
                "rejected" -> "Rejected bookings will appear here"
                else -> ""
            }
        } else {
            emptyState.visibility = View.GONE
            recyclerView.visibility = View.VISIBLE
        }
    }

    private fun showConfirmDialog(booking: Booking, action: String) {
        val actionText = if (action == "approve") "approve" else "reject"
        val vehicleInfo = when {
            booking.vehicleName.isNotEmpty() -> booking.vehicleName
            booking.vehicleNumber.isNotEmpty() -> "Vehicle ${booking.vehicleNumber}"
            else -> "this booking"
        }

        AlertDialog.Builder(this)
            .setTitle("${actionText.uppercase()} Booking")
            .setMessage("Are you sure you want to $actionText booking for $vehicleInfo?")
            .setPositiveButton("Yes") { _, _ ->
                updateBookingStatus(booking, action)
            }
            .setNegativeButton("No", null)
            .show()
    }

    private fun updateBookingStatus(booking: Booking, action: String) {
        val newStatus = if (action == "approve") "approved" else "rejected"

        db.collection("bookings").document(booking.id)
            .update("status", newStatus)
            .addOnSuccessListener {
                Toast.makeText(this, "Booking ${action}d successfully!", Toast.LENGTH_SHORT).show()

                booking.status = newStatus
                filterBookings()
                createNotification(booking, newStatus)

                Log.d("MANAGE_BOOKING", "Booking ${booking.id} updated to $newStatus")
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                Log.e("MANAGE_BOOKING", "Error updating booking", e)
            }
    }

    private fun createNotification(booking: Booking, status: String) {
        if (booking.studentEmail.isEmpty()) {
            Log.e("MANAGE_BOOKING", "No student email for notification")
            return
        }

        val notification = hashMapOf(
            "studentEmail" to booking.studentEmail,
            "studentName" to booking.studentName,
            "bookingId" to booking.id,
            "vehicleName" to booking.vehicleName,
            "status" to status,
            "message" to when (status) {
                "approved" -> "Your booking has been approved"
                "rejected" -> "Your booking has been rejected"
                else -> "Your booking status has been updated"
            },
            "read" to false,
            "timestamp" to System.currentTimeMillis()
        )

        db.collection("notifications").add(notification)
            .addOnSuccessListener {
                Log.d("MANAGE_BOOKING", "Notification created for ${booking.studentEmail}")
            }
            .addOnFailureListener { e ->
                Log.e("MANAGE_BOOKING", "Error creating notification", e)
            }
    }

    private fun redirectToLogin() {
        val intent = Intent(this, SignInActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    override fun onResume() {
        super.onResume()
        if (checkSession()) {
            loadBookings()
        }
    }
}