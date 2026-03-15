package com.example.uptmtvms

import android.app.AlertDialog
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
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.*

class CalendarActivity : AppCompatActivity() {

    private lateinit var calendarView: CalendarView
    private lateinit var recyclerView: RecyclerView
    private lateinit var tvSelectedDate: TextView
    private lateinit var btnBack: Button
    private lateinit var adapter: EventAdapter
    private val eventList = mutableListOf<Event>()
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_calendar)

        Log.d("CALENDAR", "CalendarActivity started")

        db = FirebaseFirestore.getInstance()
        initViews()
        setupListeners()
        loadEvents()
    }

    private fun initViews() {
        calendarView = findViewById(R.id.calendarView)
        recyclerView = findViewById(R.id.recyclerView)
        tvSelectedDate = findViewById(R.id.tvSelectedDate)
        btnBack = findViewById(R.id.btnBack)

        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = EventAdapter(eventList) { event, action ->
            when (action) {
                "edit" -> editEvent(event)
                "delete" -> deleteEvent(event)
                else -> showEventDetails(event)
            }
        }
        recyclerView.adapter = adapter

        val today = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
        tvSelectedDate.text = "Events on $today"
    }

    private fun setupListeners() {
        btnBack.setOnClickListener {
            finish()
        }

        calendarView.setOnDateChangeListener { _, year, month, day ->
            val selectedDate = String.format("%02d/%02d/%04d", day, month + 1, year)
            tvSelectedDate.text = "Events on $selectedDate"
            filterEventsByDate(selectedDate)
        }
    }

    private fun loadEvents() {
        db.collection("events")
            .orderBy("date")
            .get()
            .addOnSuccessListener { result ->
                eventList.clear()
                for (doc in result) {
                    // ✅ CARA BETUL: Guna data dari document
                    val data = doc.data

                    // Dapatkan date dari Firestore (format: yyyy-MM-dd)
                    val firestoreDate = data["date"] as? String ?: ""

                    // Convert ke format dd/MM/yyyy untuk display
                    val displayDate = convertToDisplayDate(firestoreDate)

                    val event = Event(
                        id = doc.id,  // Set ID masa buat object
                        title = data["title"] as? String ?: "",
                        date = firestoreDate,  // Simpan dalam format asal yyyy-MM-dd
                        description = data["description"] as? String ?: ""
                    )
                    eventList.add(event)
                    Log.d("CALENDAR", "Loaded event: ${event.title}, date: ${event.date}")
                }
                filterEventsByDate(getTodayDate())
            }
            .addOnFailureListener { e ->
                Log.e("CALENDAR", "Error loading events", e)
                Toast.makeText(this, "Failed to load events: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    // Convert yyyy-MM-dd ke dd/MM/yyyy untuk display
    private fun convertToDisplayDate(firestoreDate: String): String {
        return try {
            val parts = firestoreDate.split("-")
            if (parts.size == 3) {
                "${parts[2]}/${parts[1]}/${parts[0]}"  // dd/MM/yyyy
            } else {
                firestoreDate
            }
        } catch (e: Exception) {
            firestoreDate
        }
    }

    // Convert dd/MM/yyyy ke yyyy-MM-dd untuk banding dengan Firestore
    private fun convertToFirestoreDate(displayDate: String): String {
        return try {
            val parts = displayDate.split("/")
            if (parts.size == 3) {
                "${parts[2]}-${parts[1]}-${parts[0]}"  // yyyy-MM-dd
            } else {
                displayDate
            }
        } catch (e: Exception) {
            displayDate
        }
    }

    private fun getTodayDate(): String {
        val cal = Calendar.getInstance()
        return String.format("%02d/%02d/%04d",
            cal.get(Calendar.DAY_OF_MONTH),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.YEAR))
    }

    private fun filterEventsByDate(displayDate: String) {
        // Convert display date (dd/MM/yyyy) ke firestore format (yyyy-MM-dd)
        val firestoreDate = convertToFirestoreDate(displayDate)

        Log.d("CALENDAR", "Filtering by: $firestoreDate")

        val filtered = eventList.filter {
            it.date == firestoreDate
        }

        Log.d("CALENDAR", "Found ${filtered.size} events")
        adapter.updateList(filtered)
    }

    private fun showEventDetails(event: Event) {
        // Convert date untuk display
        val displayDate = convertToDisplayDate(event.date)

        AlertDialog.Builder(this)
            .setTitle(event.title)
            .setMessage("${event.description}\n\nDate: $displayDate")
            .setPositiveButton("OK", null)
            .show()
    }

    private fun editEvent(event: Event) {
        // Buka AddEventActivity dalam mode edit
        val intent = Intent(this, AddEventActivity::class.java)
        intent.putExtra("mode", "edit")
        intent.putExtra("event_id", event.id)
        intent.putExtra("event_title", event.title)
        intent.putExtra("event_date", event.date)
        intent.putExtra("event_description", event.description)
        startActivity(intent)
    }

    private fun deleteEvent(event: Event) {
        if (event.id.isEmpty()) {
            Toast.makeText(this, "Cannot delete: Invalid event", Toast.LENGTH_SHORT).show()
            return
        }

        AlertDialog.Builder(this)
            .setTitle("Delete Event")
            .setMessage("Are you sure you want to delete '${event.title}'?")
            .setPositiveButton("Yes") { _, _ ->
                db.collection("events").document(event.id)
                    .delete()
                    .addOnSuccessListener {
                        Toast.makeText(this, "Event deleted", Toast.LENGTH_SHORT).show()
                        eventList.remove(event)
                        // Refresh current filter
                        filterEventsByDate(getTodayDate())
                    }
                    .addOnFailureListener { e ->
                        Toast.makeText(this, "Failed: ${e.message}", Toast.LENGTH_SHORT).show()
                        Log.e("CALENDAR", "Error deleting event", e)
                    }
            }
            .setNegativeButton("No", null)
            .show()
    }

    override fun onResume() {
        super.onResume()
        // Refresh data bila balik ke activity ni
        loadEvents()
    }
}