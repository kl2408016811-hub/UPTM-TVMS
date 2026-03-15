package com.example.uptmtvms

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase

class MyBookingsActivity : AppCompatActivity() {

    private lateinit var btnBack: Button
    private lateinit var tabPending: TextView
    private lateinit var tabApproved: TextView
    private lateinit var tabRejected: TextView
    private lateinit var recyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var emptyState: LinearLayout
    private lateinit var tvEmptyMessage: TextView
    private lateinit var tvEmptySubMessage: TextView

    private lateinit var adapter: StudentBookingAdapter
    private val bookingList = mutableListOf<Booking>()
    private var currentFilter = "pending"

    private val db = Firebase.firestore

    private var studentEmail: String = ""
    private var studentName: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_my_bookings)

        val prefs = getSharedPreferences("current_user", MODE_PRIVATE)
        studentEmail = prefs.getString("email", "") ?: ""
        studentName = prefs.getString("name", "Student") ?: ""

        Log.d("MY_BOOKINGS", "Student email from prefs: $studentEmail")
        Log.d("MY_BOOKINGS", "Student name from prefs: $studentName")

        initViews()
        setupClickListeners()
        setupRecyclerView()
        updateTabStyles()

        if (studentEmail.isNotEmpty()) {
            loadBookings()
        } else {
            showError("Student email not found")
        }
    }

    private fun initViews() {
        try {
            btnBack = findViewById(R.id.btnBack)
            tabPending = findViewById(R.id.tabPending)
            tabApproved = findViewById(R.id.tabApproved)
            tabRejected = findViewById(R.id.tabRejected)
            recyclerView = findViewById(R.id.recyclerView)
            progressBar = findViewById(R.id.progressBar)
            emptyState = findViewById(R.id.emptyState)
            tvEmptyMessage = findViewById(R.id.tvEmptyMessage)
            tvEmptySubMessage = findViewById(R.id.tvEmptySubMessage)
        } catch (e: Exception) {
            Log.e("MY_BOOKINGS", "Error initializing views: ${e.message}")
            Toast.makeText(this, "Error loading page: ${e.message}", Toast.LENGTH_LONG).show()
            finish()
        }
    }

    private fun setupClickListeners() {
        btnBack.setOnClickListener { finish() }

        tabPending.setOnClickListener {
            currentFilter = "pending"
            updateTabStyles()
            filterBookings()
        }

        tabApproved.setOnClickListener {
            currentFilter = "approved"
            updateTabStyles()
            filterBookings()
        }

        tabRejected.setOnClickListener {
            currentFilter = "rejected"
            updateTabStyles()
            filterBookings()
        }

    }

    private fun updateTabStyles() {
        tabPending.setBackgroundColor(resources.getColor(android.R.color.darker_gray))
        tabApproved.setBackgroundColor(resources.getColor(android.R.color.darker_gray))
        tabRejected.setBackgroundColor(resources.getColor(android.R.color.darker_gray))

        tabPending.setTextColor(resources.getColor(android.R.color.white))
        tabApproved.setTextColor(resources.getColor(android.R.color.white))
        tabRejected.setTextColor(resources.getColor(android.R.color.white))

        when (currentFilter) {
            "pending" -> tabPending.setBackgroundColor(resources.getColor(android.R.color.holo_orange_dark))
            "approved" -> tabApproved.setBackgroundColor(resources.getColor(android.R.color.holo_green_dark))
            "rejected" -> tabRejected.setBackgroundColor(resources.getColor(android.R.color.holo_red_dark))
        }
    }

    private fun setupRecyclerView() {
        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = StudentBookingAdapter(bookingList) { booking ->
            openBookingDetail(booking)
        }
        recyclerView.adapter = adapter
    }

    private fun loadBookings() {
        showLoading(true)
        Log.d("MY_BOOKINGS", "Loading bookings for email: $studentEmail")

        db.collection("bookings")
            .whereEqualTo("studentEmail", studentEmail)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .get()
            .addOnSuccessListener { documents ->
                showLoading(false)
                bookingList.clear()

                Log.d("MY_BOOKINGS", "Found ${documents.size()} bookings for email: $studentEmail")

                for (document in documents) {
                    try {
                        val booking = document.toObject(Booking::class.java)
                        booking.id = document.id
                        bookingList.add(booking)
                        Log.d("MY_BOOKINGS", "Added booking: ${booking.id} - ${booking.vehicleName} - ${booking.status}")
                    } catch (e: Exception) {
                        Log.e("MY_BOOKINGS", "Error parsing booking: ${e.message}")
                    }
                }

                if (bookingList.isEmpty() && studentName.isNotEmpty()) {
                    Log.d("MY_BOOKINGS", "No bookings by email, trying by name: $studentName")
                    loadBookingsByName()
                } else {
                    Log.d("MY_BOOKINGS", "Total bookings loaded: ${bookingList.size}")
                    adapter.notifyDataSetChanged()
                    filterBookings()
                }
            }
            .addOnFailureListener { e ->
                Log.e("MY_BOOKINGS", "Error loading bookings: ${e.message}")
                handleFirestoreError(e)
            }
    }

    private fun loadBookingsByName() {
        db.collection("bookings")
            .whereEqualTo("studentName", studentName)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .get()
            .addOnSuccessListener { documents ->
                showLoading(false)

                Log.d("MY_BOOKINGS", "Found ${documents.size()} bookings by name: $studentName")

                for (document in documents) {
                    try {
                        val booking = document.toObject(Booking::class.java)
                        booking.id = document.id
                        bookingList.add(booking)
                        Log.d("MY_BOOKINGS", "Added booking by name: ${booking.id} - ${booking.vehicleName}")
                    } catch (e: Exception) {
                        Log.e("MY_BOOKINGS", "Error parsing booking: ${e.message}")
                    }
                }

                Log.d("MY_BOOKINGS", "Total bookings after name query: ${bookingList.size}")
                adapter.notifyDataSetChanged()
                filterBookings()
            }
            .addOnFailureListener { e ->
                Log.e("MY_BOOKINGS", "Error loading bookings by name: ${e.message}")
                handleFirestoreError(e)
            }
    }

    private fun handleFirestoreError(e: Exception) {
        showLoading(false)

        if (e is FirebaseFirestoreException) {
            when (e.code) {
                FirebaseFirestoreException.Code.FAILED_PRECONDITION -> {
                    showIndexRequiredDialog()
                }
                FirebaseFirestoreException.Code.PERMISSION_DENIED -> {
                    showError("Access denied. Please login again.")
                }
                else -> {
                    showError("Error: ${e.message}")
                }
            }
        } else {
            showError("Error: ${e.message}")
        }
    }

    private fun filterBookings() {
        val filtered = bookingList.filter { it.status == currentFilter }
        adapter.updateList(filtered)

        Log.d("MY_BOOKINGS", "Filter: $currentFilter, Total: ${bookingList.size}, Filtered: ${filtered.size}")

        if (filtered.isEmpty()) {
            showEmptyState(true)
        } else {
            showEmptyState(false)
        }
    }

    private fun showIndexRequiredDialog() {
        AlertDialog.Builder(this)
            .setTitle("Index Required")
            .setMessage("Firestore index is required for this query. Please open Firebase Console to create index.")
            .setPositiveButton("Open Console") { _, _ ->
                val intent = Intent(Intent.ACTION_VIEW)
                intent.data = Uri.parse("https://console.firebase.google.com")
                startActivity(intent)
            }
            .setNegativeButton("Close", null)
            .show()
    }

    private fun showEmptyState(show: Boolean) {
        if (show) {
            emptyState.visibility = View.VISIBLE
            recyclerView.visibility = View.GONE

            when (currentFilter) {
                "pending" -> {
                    tvEmptyMessage.text = "No Pending Bookings"
                    tvEmptySubMessage.text = "You don't have any pending bookings at the moment"
                }
                "approved" -> {
                    tvEmptyMessage.text = "No Approved Bookings"
                    tvEmptySubMessage.text = "You don't have any approved bookings yet"
                }
                "rejected" -> {
                    tvEmptyMessage.text = "No Rejected Bookings"
                    tvEmptySubMessage.text = "You don't have any rejected bookings"
                }
            }
        } else {
            emptyState.visibility = View.GONE
            recyclerView.visibility = View.VISIBLE
        }
    }

    private fun showLoading(show: Boolean) {
        progressBar.visibility = if (show) View.VISIBLE else View.GONE
        if (show) {
            recyclerView.visibility = View.GONE
            emptyState.visibility = View.GONE
        }
    }

    private fun showError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()

        tvEmptyMessage.text = "Error"
        tvEmptySubMessage.text = message
        emptyState.visibility = View.VISIBLE
        progressBar.visibility = View.GONE
        recyclerView.visibility = View.GONE
    }

    private fun openBookingDetail(booking: Booking) {
        val intent = Intent(this, BookingDetailActivity::class.java)
        intent.putExtra("BOOKING_ID", booking.id)
        intent.putExtra("BOOKING_DATA", booking)
        startActivity(intent)
    }

    override fun onResume() {
        super.onResume()
        if (studentEmail.isNotEmpty()) {
            loadBookings()
        }
    }
}