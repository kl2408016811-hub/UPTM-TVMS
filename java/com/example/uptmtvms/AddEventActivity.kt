package com.example.uptmtvms

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.firebase.firestore.FirebaseFirestore
import java.util.*

class AddEventActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var btnBack: MaterialButton
    private lateinit var etEventTitle: EditText
    private lateinit var etEventDate: EditText
    private lateinit var etEventTime: EditText
    private lateinit var etEventLocation: EditText
    private lateinit var etEventDescription: EditText
    private lateinit var btnSaveEvent: Button
    private lateinit var progressBar: ProgressBar

    private var selectedDate: String = ""
    private var selectedTime: String = ""
    private var eventId: String = ""
    private var mode: String = "add"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_event)

        db = FirebaseFirestore.getInstance()

        eventId = intent.getStringExtra("event_id") ?: ""
        mode = intent.getStringExtra("mode") ?: "add"

        initViews()
        setupDatePicker()
        setupTimePicker()

        if (mode == "edit") {
            populateFields()
            btnSaveEvent.text = "UPDATE EVENT"
        } else {
            selectedDate = intent.getStringExtra("selected_date") ?: ""
            if (selectedDate.isNotEmpty()) {
                etEventDate.setText(formatDateForDisplay(selectedDate))
            }
        }

        btnSaveEvent.setOnClickListener {
            if (mode == "add") {
                saveEvent()
            } else {
                updateEvent()
            }
        }

        btnBack.setOnClickListener {
            finish()
        }
    }

    private fun initViews() {
        btnBack = findViewById(R.id.btnBack)
        etEventTitle = findViewById(R.id.etEventTitle)
        etEventDate = findViewById(R.id.etEventDate)
        etEventTime = findViewById(R.id.etEventTime)
        etEventLocation = findViewById(R.id.etEventLocation)
        etEventDescription = findViewById(R.id.etEventDescription)
        btnSaveEvent = findViewById(R.id.btnSaveEvent)
        progressBar = findViewById(R.id.progressBar)
    }

    private fun populateFields() {
        etEventTitle.setText(intent.getStringExtra("event_title") ?: "")
        etEventDescription.setText(intent.getStringExtra("event_description") ?: "")
        etEventLocation.setText(intent.getStringExtra("event_location") ?: "")

        val date = intent.getStringExtra("event_date") ?: ""
        if (date.isNotEmpty()) {
            selectedDate = date
            etEventDate.setText(formatDateForDisplay(date))
        }

        val time = intent.getStringExtra("event_time") ?: ""
        if (time.isNotEmpty()) {
            selectedTime = time
            etEventTime.setText(time)
        }
    }

    private fun setupDatePicker() {
        etEventDate.setOnClickListener {
            val calendar = Calendar.getInstance()
            val year = calendar.get(Calendar.YEAR)
            val month = calendar.get(Calendar.MONTH)
            val day = calendar.get(Calendar.DAY_OF_MONTH)

            val datePicker = DatePickerDialog(this, { _, year, month, dayOfMonth ->
                selectedDate = String.format("%04d-%02d-%02d", year, month + 1, dayOfMonth)
                val displayDate = String.format("%02d/%02d/%04d", dayOfMonth, month + 1, year)
                etEventDate.setText(displayDate)
            }, year, month, day)

            datePicker.show()
        }
    }

    private fun setupTimePicker() {
        etEventTime.setOnClickListener {
            val calendar = Calendar.getInstance()
            val hour = calendar.get(Calendar.HOUR_OF_DAY)
            val minute = calendar.get(Calendar.MINUTE)

            val timePicker = TimePickerDialog(this, { _, hourOfDay, minute ->
                selectedTime = String.format("%02d:%02d", hourOfDay, minute)
                etEventTime.setText(selectedTime)
            }, hour, minute, true)

            timePicker.show()
        }
    }

    private fun saveEvent() {
        val title = etEventTitle.text.toString().trim()
        val location = etEventLocation.text.toString().trim()
        val description = etEventDescription.text.toString().trim()

        if (title.isEmpty()) {
            etEventTitle.error = "Title is required"
            etEventTitle.requestFocus()
            return
        }

        if (selectedDate.isEmpty()) {
            Toast.makeText(this, "Please select a date", Toast.LENGTH_SHORT).show()
            return
        }

        progressBar.visibility = View.VISIBLE
        btnSaveEvent.isEnabled = false

        val event = mapOf(
            "title" to title,
            "date" to selectedDate,
            "time" to selectedTime,
            "location" to location,
            "description" to description,
            "createdAt" to System.currentTimeMillis()
        )

        db.collection("events")
            .add(event)
            .addOnSuccessListener { documentReference ->
                progressBar.visibility = View.GONE
                btnSaveEvent.isEnabled = true

                Toast.makeText(this, "Event saved successfully!", Toast.LENGTH_SHORT).show()

                val resultIntent = intent
                resultIntent.putExtra("event_id", documentReference.id)
                setResult(RESULT_OK, resultIntent)
                finish()
            }
            .addOnFailureListener { e ->
                progressBar.visibility = View.GONE
                btnSaveEvent.isEnabled = true
                Toast.makeText(this, "Failed: ${e.message}", Toast.LENGTH_SHORT).show()
                Log.e("ADD_EVENT", "Error saving event", e)
            }
    }

    private fun updateEvent() {
        val title = etEventTitle.text.toString().trim()
        val location = etEventLocation.text.toString().trim()
        val description = etEventDescription.text.toString().trim()

        if (title.isEmpty()) {
            etEventTitle.error = "Title is required"
            etEventTitle.requestFocus()
            return
        }

        if (selectedDate.isEmpty()) {
            Toast.makeText(this, "Please select a date", Toast.LENGTH_SHORT).show()
            return
        }

        if (eventId.isEmpty()) {
            Toast.makeText(this, "Error: Event ID missing", Toast.LENGTH_SHORT).show()
            return
        }

        progressBar.visibility = View.VISIBLE
        btnSaveEvent.isEnabled = false

        val event = mapOf(
            "title" to title,
            "date" to selectedDate,
            "time" to selectedTime,
            "location" to location,
            "description" to description,
            "updatedAt" to System.currentTimeMillis()
        )

        db.collection("events").document(eventId)
            .update(event)
            .addOnSuccessListener {
                progressBar.visibility = View.GONE
                btnSaveEvent.isEnabled = true

                Toast.makeText(this, "Event updated successfully!", Toast.LENGTH_SHORT).show()
                setResult(RESULT_OK)
                finish()
            }
            .addOnFailureListener { e ->
                progressBar.visibility = View.GONE
                btnSaveEvent.isEnabled = true
                Toast.makeText(this, "Failed: ${e.message}", Toast.LENGTH_SHORT).show()
                Log.e("ADD_EVENT", "Error updating event", e)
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