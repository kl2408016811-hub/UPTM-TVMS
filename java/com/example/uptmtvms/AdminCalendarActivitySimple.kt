package com.example.uptmtvms

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.floatingactionbutton.FloatingActionButton

class AdminCalendarActivitySimple : AppCompatActivity() {

    private lateinit var btnBack: com.google.android.material.button.MaterialButton
    private lateinit var btnShowAll: Button
    private lateinit var btnShowByDate: Button
    private lateinit var fabAddEvent: FloatingActionButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Log.e("🔥SIMPLE", "========================================")
        Log.e("🔥SIMPLE", "✅ AdminCalendarActivitySimple - WITH INTENTS")
        Log.e("🔥SIMPLE", "========================================")

        try {
            setContentView(R.layout.activity_admin_calendar)
            Log.e("🔥SIMPLE", "✅ Content view set")

            initViews()
            Log.e("🔥SIMPLE", "✅ Views initialized")

            setupListeners()
            Log.e("🔥SIMPLE", "✅ Listeners setup")

            Toast.makeText(this, "✅ Calendar Dibuka!", Toast.LENGTH_SHORT).show()

            Log.e("🔥SIMPLE", "🎉 ACTIVITY BERJAYA DIBUKA!")

        } catch (e: Exception) {
            Log.e("🔥SIMPLE", "❌ Error: ${e.message}")
            e.printStackTrace()
            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_LONG).show()
            finish()
        }
    }

    private fun initViews() {
        btnBack = findViewById(R.id.btnBack)
        btnShowAll = findViewById(R.id.btnShowAll)
        btnShowByDate = findViewById(R.id.btnShowByDate)
        fabAddEvent = findViewById(R.id.fabAddEvent)

        fabAddEvent.visibility = android.view.View.VISIBLE
    }

    private fun setupListeners() {
        // ========== BACK BUTTON ==========
        btnBack.setOnClickListener {
            Log.e("🔥SIMPLE", "🔙 Back button clicked - Returning to dashboard")
            finish()  // Tutup activity ni dan balik ke dashboard
        }

        // ========== SHOW ALL EVENTS ==========
        btnShowAll.setOnClickListener {
            Log.e("🔥SIMPLE", "📋 Show All Events clicked")
            Toast.makeText(this, "Show All Events clicked", Toast.LENGTH_SHORT).show()
            // TODO: Nanti nak load semua events dari Firestore
        }

        // ========== SHOW BY DATE ==========
        btnShowByDate.setOnClickListener {
            Log.e("🔥SIMPLE", "📅 Show By Date clicked")
            Toast.makeText(this, "Show By Date clicked", Toast.LENGTH_SHORT).show()
            // TODO: Nanti nak filter events ikut tarikh
        }

        // ========== FLOATING ACTION BUTTON - ADD EVENT ==========
        fabAddEvent.setOnClickListener {
            Log.e("🔥SIMPLE", "➕ FAB clicked - Opening AddEventActivity")

            // ✅ SEKARANG BUKA ADD EVENT ACTIVITY
            try {
                val intent = Intent(this, AddEventActivity::class.java)
                intent.putExtra("mode", "add")
                startActivity(intent)
                Toast.makeText(this, "Opening Add Event...", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Log.e("🔥SIMPLE", "❌ Error opening AddEventActivity: ${e.message}")
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }
}