package com.example.uptmtvms

import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class BookingDetailActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_booking_details)

        val bookingId = intent.getStringExtra("BOOKING_ID") ?: ""

        Toast.makeText(this, "Booking ID: $bookingId", Toast.LENGTH_LONG).show()

        // Tutup activity lepas 2 saat (sementara)
        findViewById<TextView>(R.id.btnClose).setOnClickListener {
            finish()
        }
    }
}