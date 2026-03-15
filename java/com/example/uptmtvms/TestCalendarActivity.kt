package com.example.uptmtvms

import android.os.Bundle
import android.util.Log
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class TestCalendarActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // ========== LOG PENTING ==========
        Log.e("🔥🔥🔥 TEST", "========================================")
        Log.e("🔥🔥🔥 TEST", "✅✅✅ TEST ACTIVITY BERJAYA DIBUKA! ✅✅✅")
        Log.e("🔥🔥🔥 TEST", "========================================")

        // Guna layout ringkas - boleh guna R.layout.activity_main pun takpe
        setContentView(R.layout.activity_test)

        // Optional: tunjuk message
        Toast.makeText(this, "✅ TEST ACTIVITY BERJALAN!", Toast.LENGTH_LONG).show()
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.e("🔥🔥🔥 TEST", "❌ Test Activity DITUTUP")
    }
}