package com.example.uptmtvms

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.google.android.material.button.MaterialButton
import com.google.firebase.firestore.FirebaseFirestore

class EventDetailActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var btnBack: MaterialButton
    private lateinit var tvEventDay: TextView
    private lateinit var tvEventMonth: TextView
    private lateinit var tvEventTitle: TextView
    private lateinit var tvEventDate: TextView
    private lateinit var tvEventTime: TextView
    private lateinit var tvEventLocation: TextView
    private lateinit var tvEventDescription: TextView
    private lateinit var layoutTime: LinearLayout
    private lateinit var layoutLocation: LinearLayout
    private lateinit var cardAdminButtons: CardView
    private lateinit var cardStudentButton: CardView
    private lateinit var btnEditEvent: Button
    private lateinit var btnDeleteEvent: Button
    private lateinit var btnBookEvent: Button
    private lateinit var progressBar: ProgressBar

    private var eventId: String = ""
    private var userRole: String = "student"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_event_detail)

        db = FirebaseFirestore.getInstance()

        eventId = intent.getStringExtra("event_id") ?: ""
        userRole = intent.getStringExtra("user_role") ?: "student"

        initViews()
        setupRoleBasedUI()
        loadEventFromFirestore()
        setupListeners()
    }

    private fun initViews() {
        btnBack = findViewById(R.id.btnBack)
        tvEventDay = findViewById(R.id.tvEventDay)
        tvEventMonth = findViewById(R.id.tvEventMonth)
        tvEventTitle = findViewById(R.id.tvEventTitle)
        tvEventDate = findViewById(R.id.tvEventDate)
        tvEventTime = findViewById(R.id.tvEventTime)
        tvEventLocation = findViewById(R.id.tvEventLocation)
        tvEventDescription = findViewById(R.id.tvEventDescription)
        layoutTime = findViewById(R.id.layoutTime)
        layoutLocation = findViewById(R.id.layoutLocation)
        cardAdminButtons = findViewById(R.id.cardAdminButtons)
        cardStudentButton = findViewById(R.id.cardStudentButton)
        btnEditEvent = findViewById(R.id.btnEditEvent)
        btnDeleteEvent = findViewById(R.id.btnDeleteEvent)
        btnBookEvent = findViewById(R.id.btnBookEvent)
        progressBar = findViewById(R.id.progressBar)
    }

    private fun setupRoleBasedUI() {
        if (userRole == "admin") {
            cardAdminButtons.visibility = View.VISIBLE
            cardStudentButton.visibility = View.GONE
        } else {
            cardAdminButtons.visibility = View.GONE
            cardStudentButton.visibility = View.VISIBLE
        }
    }

    private fun setupListeners() {
        btnBack.setOnClickListener {
            finish()
        }

        btnEditEvent.setOnClickListener {
            val intent = Intent(this, AddEventActivity::class.java)
            intent.putExtra("mode", "edit")
            intent.putExtra("event_id", eventId)
            startActivity(intent)
            finish()
        }

        btnDeleteEvent.setOnClickListener {
            confirmDelete()
        }

        btnBookEvent.setOnClickListener {
            // TODO: Implement booking logic
            Toast.makeText(this, "Booking request sent to admin!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun loadEventFromFirestore() {
        if (eventId.isEmpty()) {
            Toast.makeText(this, "Event ID missing", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        progressBar.visibility = View.VISIBLE

        db.collection("events").document(eventId)
            .get()
            .addOnSuccessListener { document ->
                progressBar.visibility = View.GONE

                if (document.exists()) {
                    val title = document.getString("title") ?: ""
                    val date = document.getString("date") ?: ""
                    val time = document.getString("time") ?: ""
                    val location = document.getString("location") ?: ""
                    val description = document.getString("description") ?: ""

                    displayEventDetails(title, date, time, location, description)
                } else {
                    Toast.makeText(this, "Event not found", Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
            .addOnFailureListener { e ->
                progressBar.visibility = View.GONE
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                Log.e("DETAIL", "Error loading event", e)
            }
    }

    private fun displayEventDetails(title: String, date: String, time: String, location: String, description: String) {
        val (day, month) = parseDateForDisplay(date)
        tvEventDay.text = day
        tvEventMonth.text = month

        tvEventTitle.text = title
        tvEventDate.text = formatDateForDisplay(date)

        if (time.isNotEmpty()) {
            layoutTime.visibility = View.VISIBLE
            tvEventTime.text = time
        } else {
            layoutTime.visibility = View.GONE
        }

        if (location.isNotEmpty()) {
            layoutLocation.visibility = View.VISIBLE
            tvEventLocation.text = location
        } else {
            layoutLocation.visibility = View.GONE
        }

        tvEventDescription.text = description.ifEmpty { "No description provided." }
    }

    private fun confirmDelete() {
        AlertDialog.Builder(this)
            .setTitle("Delete Event")
            .setMessage("Are you sure you want to delete this event?")
            .setPositiveButton("Yes") { _, _ ->
                deleteEvent()
            }
            .setNegativeButton("No", null)
            .show()
    }

    private fun deleteEvent() {
        progressBar.visibility = View.VISIBLE
        btnEditEvent.isEnabled = false
        btnDeleteEvent.isEnabled = false

        db.collection("events").document(eventId)
            .delete()
            .addOnSuccessListener {
                progressBar.visibility = View.GONE
                Toast.makeText(this, "Event deleted", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener { e ->
                progressBar.visibility = View.GONE
                btnEditEvent.isEnabled = true
                btnDeleteEvent.isEnabled = true
                Toast.makeText(this, "Failed: ${e.message}", Toast.LENGTH_SHORT).show()
                Log.e("DETAIL", "Error deleting event", e)
            }
    }

    private fun parseDateForDisplay(dateStr: String): Pair<String, String> {
        return try {
            val parts = dateStr.split("-")
            if (parts.size == 3) {
                val day = parts[2]
                val month = when(parts[1]) {
                    "01" -> "JAN"
                    "02" -> "FEB"
                    "03" -> "MAR"
                    "04" -> "APR"
                    "05" -> "MAY"
                    "06" -> "JUN"
                    "07" -> "JUL"
                    "08" -> "AUG"
                    "09" -> "SEP"
                    "10" -> "OCT"
                    "11" -> "NOV"
                    "12" -> "DEC"
                    else -> parts[1]
                }
                Pair(day, month)
            } else {
                Pair("17", "JUL")
            }
        } catch (e: Exception) {
            Pair("17", "JUL")
        }
    }

    private fun formatDateForDisplay(dateStr: String): String {
        return try {
            val parts = dateStr.split("-")
            if (parts.size == 3) {
                "${parts[2]}/${parts[1]}/${parts[0]}" // DD/MM/YYYY
            } else {
                dateStr
            }
        } catch (e: Exception) {
            dateStr
        }
    }
}