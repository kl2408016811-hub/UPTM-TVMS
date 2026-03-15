package com.example.uptmtvms

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.firebase.firestore.FirebaseFirestore
import java.util.*

class ManageEventsActivity : AppCompatActivity() {

    private lateinit var btnBack: MaterialButton
    private lateinit var etEventTitle: EditText  // Tukar nama
    private lateinit var etEventDescription: EditText  // Tukar nama
    private lateinit var tvSelectedDate: TextView
    private lateinit var btnChooseDate: Button  // Dalam XML guna btnChooseDate
    private lateinit var btnAddEvent: Button
    private lateinit var recyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar

    private lateinit var adapter: EventAdapterAdmin
    private val eventList = mutableListOf<Event>()
    private lateinit var db: FirebaseFirestore
    private var selectedDate = ""
    private var isEditing = false
    private var editingEventId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_manage_events)

        db = FirebaseFirestore.getInstance()

        initViews()
        setupListeners()
        loadEvents()
    }

    private fun initViews() {
        btnBack = findViewById(R.id.btnBack)
        etEventTitle = findViewById(R.id.etEventTitle)  // Guna ID betul
        etEventDescription = findViewById(R.id.etEventDescription)  // Guna ID betul
        tvSelectedDate = findViewById(R.id.tvSelectedDate)
        btnChooseDate = findViewById(R.id.btnChooseDate)  // Guna ID betul
        btnAddEvent = findViewById(R.id.btnAddEvent)
        recyclerView = findViewById(R.id.recyclerView)
        progressBar = findViewById(R.id.progressBar)

        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = EventAdapterAdmin(eventList) { event, action ->
            when (action) {
                "edit" -> editEvent(event)
                "delete" -> deleteEvent(event)
                "view" -> showEventDetails(event)
            }
        }
        recyclerView.adapter = adapter

        btnBack.setOnClickListener { finish() }
    }

    private fun setupListeners() {
        btnChooseDate.setOnClickListener {
            showDatePicker()
        }

        btnAddEvent.setOnClickListener {
            if (isEditing) {
                updateEvent()
            } else {
                addEvent()
            }
        }
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        DatePickerDialog(this, { _, year, month, day ->
            selectedDate = String.format("%04d-%02d-%02d", year, month + 1, day)
            val displayDate = String.format("%02d/%02d/%04d", day, month + 1, year)
            tvSelectedDate.text = "Selected: $displayDate"
            tvSelectedDate.visibility = View.VISIBLE
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()
    }

    private fun addEvent() {
        val title = etEventTitle.text.toString().trim()
        val description = etEventDescription.text.toString().trim()

        if (title.isEmpty()) {
            etEventTitle.error = "Title is required"
            return
        }

        if (selectedDate.isEmpty()) {
            Toast.makeText(this, "Please select a date", Toast.LENGTH_SHORT).show()
            return
        }

        progressBar.visibility = View.VISIBLE
        btnAddEvent.isEnabled = false

        // Data class Event takde 'type', so kita tak hantar type
        val eventData = mapOf(
            "title" to title,
            "description" to description,
            "date" to selectedDate,
            "createdAt" to System.currentTimeMillis()
        )

        db.collection("events").add(eventData)
            .addOnSuccessListener {
                progressBar.visibility = View.GONE
                btnAddEvent.isEnabled = true
                Toast.makeText(this, "Event added!", Toast.LENGTH_SHORT).show()
                clearForm()
                loadEvents()
            }
            .addOnFailureListener { e ->
                progressBar.visibility = View.GONE
                btnAddEvent.isEnabled = true
                Log.e("MANAGE_EVENTS", "Error: ${e.message}")
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun loadEvents() {
        db.collection("events")
            .orderBy("date")
            .get()
            .addOnSuccessListener { result ->
                eventList.clear()
                for (doc in result) {
                    // ✅ Cara betul: set id masa buat object
                    val data = doc.data
                    val event = Event(
                        id = doc.id,
                        title = data["title"] as? String ?: "",
                        date = data["date"] as? String ?: "",
                        description = data["description"] as? String ?: ""
                    )
                    eventList.add(event)
                }
                adapter.updateList(eventList)
                progressBar.visibility = View.GONE
            }
            .addOnFailureListener { e ->
                progressBar.visibility = View.GONE
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun editEvent(event: Event) {
        etEventTitle.setText(event.title)
        etEventDescription.setText(event.description)
        selectedDate = event.date
        tvSelectedDate.text = "Selected: ${formatDateForDisplay(event.date)}"
        tvSelectedDate.visibility = View.VISIBLE

        isEditing = true
        editingEventId = event.id
        btnAddEvent.text = "UPDATE EVENT"
    }

    private fun updateEvent() {
        val title = etEventTitle.text.toString().trim()
        val description = etEventDescription.text.toString().trim()

        if (title.isEmpty()) {
            etEventTitle.error = "Title is required"
            return
        }

        if (selectedDate.isEmpty()) {
            Toast.makeText(this, "Please select a date", Toast.LENGTH_SHORT).show()
            return
        }

        if (editingEventId == null) {
            Toast.makeText(this, "Error: Event ID missing", Toast.LENGTH_SHORT).show()
            return
        }

        progressBar.visibility = View.VISIBLE
        btnAddEvent.isEnabled = false

        val updates = mapOf(
            "title" to title,
            "description" to description,
            "date" to selectedDate
        )

        db.collection("events").document(editingEventId!!)
            .update(updates)
            .addOnSuccessListener {
                progressBar.visibility = View.GONE
                btnAddEvent.isEnabled = true
                Toast.makeText(this, "Event updated!", Toast.LENGTH_SHORT).show()
                clearForm()
                loadEvents()
                resetAddButton()
            }
            .addOnFailureListener { e ->
                progressBar.visibility = View.GONE
                btnAddEvent.isEnabled = true
                Log.e("MANAGE_EVENTS", "Error: ${e.message}")
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun deleteEvent(event: Event) {
        AlertDialog.Builder(this)
            .setTitle("Delete Event")
            .setMessage("Delete '${event.title}'?")
            .setPositiveButton("Yes") { _, _ ->
                db.collection("events").document(event.id)
                    .delete()
                    .addOnSuccessListener {
                        Toast.makeText(this, "Event deleted!", Toast.LENGTH_SHORT).show()
                        loadEvents()
                    }
                    .addOnFailureListener { e ->
                        Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
            }
            .setNegativeButton("No", null)
            .show()
    }

    private fun showEventDetails(event: Event) {
        val intent = Intent(this, EventDetailActivity::class.java)
        intent.putExtra("event_id", event.id)
        intent.putExtra("user_role", "admin")
        startActivity(intent)
    }

    private fun clearForm() {
        etEventTitle.text.clear()
        etEventDescription.text.clear()
        selectedDate = ""
        tvSelectedDate.text = "Select Date"
        tvSelectedDate.visibility = View.GONE
    }

    private fun resetAddButton() {
        isEditing = false
        editingEventId = null
        btnAddEvent.text = "ADD EVENT"
    }

    private fun formatDateForDisplay(dateStr: String): String {
        return try {
            val parts = dateStr.split("-")
            if (parts.size == 3) {
                "${parts[2]}/${parts[1]}/${parts[0]}"
            } else {
                dateStr
            }
        } catch (e: Exception) {
            dateStr
        }
    }
}