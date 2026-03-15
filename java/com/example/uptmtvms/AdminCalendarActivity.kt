package com.example.uptmtvms

import android.view.View
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.CalendarView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.firebase.firestore.FirebaseFirestore
import java.util.*

class AdminCalendarActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var btnBack: com.google.android.material.button.MaterialButton
    private lateinit var calendarView: CalendarView
    private lateinit var tvSelectedDate: TextView
    private lateinit var btnShowAll: Button
    private lateinit var btnShowByDate: Button
    private lateinit var recyclerView: RecyclerView
    private lateinit var fabAddEvent: FloatingActionButton
    private lateinit var progressBar: ProgressBar
    private lateinit var emptyState: LinearLayout

    private lateinit var adapter: EventAdapterAdmin
    private val eventList = mutableListOf<Event>()
    private var selectedDateDisplay: String = ""
    private var selectedFirestoreDate: String = ""
    private var currentMode: String = "all"

    companion object {
        private const val REQUEST_ADD_EVENT = 1001
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_calendar)

        db = FirebaseFirestore.getInstance()
        initViews()
        setupListeners()
        setupRecyclerView()
        setTodayDate()
        loadAllEvents()
    }

    private fun initViews() {
        btnBack = findViewById(R.id.btnBack)
        calendarView = findViewById(R.id.calendarView)
        tvSelectedDate = findViewById(R.id.tvSelectedDate)
        btnShowAll = findViewById(R.id.btnShowAll)
        btnShowByDate = findViewById(R.id.btnShowByDate)
        recyclerView = findViewById(R.id.recyclerView)
        fabAddEvent = findViewById(R.id.fabAddEvent)
        progressBar = findViewById(R.id.progressBar)
        emptyState = findViewById(R.id.emptyState)

        fabAddEvent.visibility = View.VISIBLE
        progressBar.visibility = View.GONE
        emptyState.visibility = View.GONE
    }

    private fun setTodayDate() {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val monthNames = arrayOf("January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December")

        selectedDateDisplay = "$day ${monthNames[month]} $year"
        selectedFirestoreDate = String.format("%04d-%02d-%02d", year, month + 1, day)

        tvSelectedDate.text = "Events on $selectedDateDisplay"
    }

    private fun setupRecyclerView() {
        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = EventAdapterAdmin(eventList) { event, action ->
            when (action) {
                "edit" -> editEvent(event)
                "delete" -> deleteEvent(event)
                "view" -> showEventDetails(event)
            }
        }
        recyclerView.adapter = adapter
    }

    private fun setupListeners() {
        btnBack.setOnClickListener { finish() }

        calendarView.setOnDateChangeListener { _, year, month, dayOfMonth ->
            val monthNames = arrayOf("January", "February", "March", "April", "May", "June",
                "July", "August", "September", "October", "November", "December")
            selectedDateDisplay = "$dayOfMonth ${monthNames[month]} $year"
            selectedFirestoreDate = String.format("%04d-%02d-%02d", year, month + 1, dayOfMonth)
            tvSelectedDate.text = "Events on $selectedDateDisplay"

            loadEventsByDate(selectedFirestoreDate)
            currentMode = "date"
            updateButtonStyles()
        }

        btnShowAll.setOnClickListener {
            currentMode = "all"
            updateButtonStyles()
            loadAllEvents()
            Toast.makeText(this, "Showing all events", Toast.LENGTH_SHORT).show()
        }

        btnShowByDate.setOnClickListener {
            if (selectedFirestoreDate.isNotEmpty()) {
                currentMode = "date"
                updateButtonStyles()
                loadEventsByDate(selectedFirestoreDate)
                Toast.makeText(this, "Showing events on $selectedDateDisplay", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Please select a date first", Toast.LENGTH_SHORT).show()
            }
        }

        fabAddEvent.setOnClickListener {
            val intent = Intent(this, AddEventActivity::class.java)
            intent.putExtra("mode", "add")
            intent.putExtra("selected_date", selectedFirestoreDate)
            startActivityForResult(intent, REQUEST_ADD_EVENT)
        }
    }

    private fun updateButtonStyles() {
        if (currentMode == "all") {
            btnShowAll.setBackgroundColor(ContextCompat.getColor(this, R.color.uptm_blue))
            btnShowAll.setTextColor(ContextCompat.getColor(this, R.color.white))
            btnShowByDate.setBackgroundColor(ContextCompat.getColor(this, R.color.gray_medium))
            btnShowByDate.setTextColor(ContextCompat.getColor(this, R.color.gray_dark))
        } else {
            btnShowAll.setBackgroundColor(ContextCompat.getColor(this, R.color.gray_medium))
            btnShowAll.setTextColor(ContextCompat.getColor(this, R.color.gray_dark))
            btnShowByDate.setBackgroundColor(ContextCompat.getColor(this, R.color.uptm_blue))
            btnShowByDate.setTextColor(ContextCompat.getColor(this, R.color.white))
        }
    }

    private fun loadAllEvents() {
        progressBar.visibility = View.VISIBLE
        recyclerView.visibility = View.GONE
        emptyState.visibility = View.GONE

        db.collection("events")
            .orderBy("date")
            .get()
            .addOnSuccessListener { result ->
                eventList.clear()
                for (doc in result) {
                    val event = Event(
                        id = doc.id,
                        title = doc.getString("title") ?: "",
                        date = doc.getString("date") ?: "",
                        time = doc.getString("time") ?: "",
                        location = doc.getString("location") ?: "",
                        description = doc.getString("description") ?: ""
                    )
                    eventList.add(event)
                }

                adapter.updateList(eventList)
                progressBar.visibility = View.GONE

                if (eventList.isEmpty()) {
                    emptyState.visibility = View.VISIBLE
                    recyclerView.visibility = View.GONE
                } else {
                    emptyState.visibility = View.GONE
                    recyclerView.visibility = View.VISIBLE
                }
            }
            .addOnFailureListener { e ->
                progressBar.visibility = View.GONE
                emptyState.visibility = View.VISIBLE
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun loadEventsByDate(date: String) {
        progressBar.visibility = View.VISIBLE
        recyclerView.visibility = View.GONE
        emptyState.visibility = View.GONE

        db.collection("events")
            .whereEqualTo("date", date)
            .get()
            .addOnSuccessListener { result ->
                eventList.clear()
                for (doc in result) {
                    val event = Event(
                        id = doc.id,
                        title = doc.getString("title") ?: "",
                        date = doc.getString("date") ?: "",
                        time = doc.getString("time") ?: "",
                        location = doc.getString("location") ?: "",
                        description = doc.getString("description") ?: ""
                    )
                    eventList.add(event)
                }

                adapter.updateList(eventList)
                progressBar.visibility = View.GONE

                if (eventList.isEmpty()) {
                    emptyState.visibility = View.VISIBLE
                    recyclerView.visibility = View.GONE
                } else {
                    emptyState.visibility = View.GONE
                    recyclerView.visibility = View.VISIBLE
                }
            }
            .addOnFailureListener { e ->
                progressBar.visibility = View.GONE
                emptyState.visibility = View.VISIBLE
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun showEventDetails(event: Event) {
        val intent = Intent(this, EventDetailActivity::class.java)
        intent.putExtra("event_id", event.id)
        intent.putExtra("user_role", "admin")
        startActivity(intent)
    }

    private fun editEvent(event: Event) {
        val intent = Intent(this, AddEventActivity::class.java)
        intent.putExtra("mode", "edit")
        intent.putExtra("event_id", event.id)
        intent.putExtra("event_title", event.title)
        intent.putExtra("event_date", event.date)
        intent.putExtra("event_time", event.time)
        intent.putExtra("event_location", event.location)
        intent.putExtra("event_description", event.description)
        startActivityForResult(intent, REQUEST_ADD_EVENT)
    }

    private fun deleteEvent(event: Event) {
        android.app.AlertDialog.Builder(this)
            .setTitle("Delete Event")
            .setMessage("Are you sure you want to delete '${event.title}'?")
            .setPositiveButton("Yes") { _, _ ->
                db.collection("events").document(event.id)
                    .delete()
                    .addOnSuccessListener {
                        Toast.makeText(this, "Event deleted", Toast.LENGTH_SHORT).show()
                        if (currentMode == "all") {
                            loadAllEvents()
                        } else {
                            loadEventsByDate(selectedFirestoreDate)
                        }
                    }
                    .addOnFailureListener { e ->
                        Toast.makeText(this, "Failed: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
            }
            .setNegativeButton("No", null)
            .show()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_ADD_EVENT && resultCode == RESULT_OK) {
            if (currentMode == "all") {
                loadAllEvents()
            } else {
                loadEventsByDate(selectedFirestoreDate)
            }
        }
    }
}