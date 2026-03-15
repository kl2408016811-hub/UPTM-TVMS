package com.example.uptmtvms

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.CalendarView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.*

class StudentCalendarActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var btnBack: MaterialButton
    private lateinit var btnPrevMonth: Button
    private lateinit var btnNextMonth: Button
    private lateinit var tvCurrentMonth: TextView
    private lateinit var calendarView: CalendarView
    private lateinit var tvSelectedDate: TextView
    private lateinit var recyclerView: RecyclerView

    private lateinit var adapter: EventAdapter
    private val eventList = mutableListOf<Event>()
    private var selectedDate: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_student_calendar)

        db = FirebaseFirestore.getInstance()

        initViews()
        setupListeners()
        setupRecyclerView()
        updateMonthDisplay()
        loadAllEvents()
    }

    private fun initViews() {
        btnBack = findViewById(R.id.btnBack)
        btnPrevMonth = findViewById(R.id.btnPrevMonth)
        btnNextMonth = findViewById(R.id.btnNextMonth)
        tvCurrentMonth = findViewById(R.id.tvCurrentMonth)
        calendarView = findViewById(R.id.calendarView)
        tvSelectedDate = findViewById(R.id.tvSelectedDate)
        recyclerView = findViewById(R.id.recyclerView)

        // Set default selected date
        val today = SimpleDateFormat("dd MMMM yyyy", Locale.getDefault()).format(Date())
        tvSelectedDate.text = "Events on $today"
    }

    private fun setupRecyclerView() {
        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = EventAdapter(eventList) { event, action ->
            when (action) {
                "view" -> showEventDetails(event)
                "edit" -> Toast.makeText(this, "Students cannot edit events", Toast.LENGTH_SHORT).show()
                "delete" -> Toast.makeText(this, "Students cannot delete events", Toast.LENGTH_SHORT).show()
            }
        }
        recyclerView.adapter = adapter
    }

    private fun setupListeners() {
        btnBack.setOnClickListener {
            finish()
        }

        btnPrevMonth.setOnClickListener {
            // TODO: Implement previous month logic
            Toast.makeText(this, "Previous month", Toast.LENGTH_SHORT).show()
        }

        btnNextMonth.setOnClickListener {
            // TODO: Implement next month logic
            Toast.makeText(this, "Next month", Toast.LENGTH_SHORT).show()
        }

        calendarView.setOnDateChangeListener { _, year, month, dayOfMonth ->
            selectedDate = String.format("%02d/%02d/%04d", dayOfMonth, month + 1, year)
            val displayDate = String.format("%02d %s %04d", dayOfMonth, getMonthName(month), year)
            tvSelectedDate.text = "Events on $displayDate"
            loadEventsByDate(selectedDate)
        }
    }

    private fun getMonthName(month: Int): String {
        val months = arrayOf("January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December")
        return months[month]
    }

    private fun updateMonthDisplay() {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)

        val monthNames = arrayOf(
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"
        )

        tvCurrentMonth.text = "${monthNames[month]} $year"
    }

    private fun loadAllEvents() {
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
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Failed to load events: ${e.message}", Toast.LENGTH_SHORT).show()
                Log.e("STUDENT_CALENDAR", "Error loading events", e)
            }
    }

    private fun loadEventsByDate(displayDate: String) {
        val firestoreDate = convertToFirestoreDate(displayDate)

        db.collection("events")
            .whereEqualTo("date", firestoreDate)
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
            }
    }

    private fun convertToFirestoreDate(displayDate: String): String {
        return try {
            val parts = displayDate.split("/")
            if (parts.size == 3) {
                "${parts[2]}-${parts[1]}-${parts[0]}" // yyyy-MM-dd
            } else {
                displayDate
            }
        } catch (e: Exception) {
            displayDate
        }
    }

    private fun showEventDetails(event: Event) {
        val intent = Intent(this, EventDetailActivity::class.java)
        intent.putExtra("event_id", event.id)
        intent.putExtra("user_role", "student")
        startActivity(intent)
    }
}