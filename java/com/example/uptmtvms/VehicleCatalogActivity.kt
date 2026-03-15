package com.example.uptmtvms

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup

class VehicleCatalogActivity : AppCompatActivity() {

    // UI Components
    private lateinit var recyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var emptyState: LinearLayout
    private lateinit var etSearch: EditText
    private lateinit var btnSearch: Button
    private lateinit var ivBack: Button

    // Stats Views
    private lateinit var tvTotalCount: TextView
    private lateinit var tvAvailableCount: TextView
    private lateinit var tvBookedCount: TextView
    private lateinit var tvResultCount: TextView

    // Filter Chips
    private lateinit var chipAll: Chip
    private lateinit var chipAvailable: Chip
    private lateinit var chipBooked: Chip

    // Adapter & Data
    private lateinit var adapter: VehicleAdapter
    private var vehicleList = mutableListOf<Vehicle>()
    private var filteredList = mutableListOf<Vehicle>()
    private var userRole: String = "student"
    private var currentFilter: String = "all"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        try {
            setContentView(R.layout.activity_vehicle_catalog)

            Log.d("VEHICLE_CAT", "Activity started")
            Toast.makeText(this, "VehicleCatalogActivity Opened", Toast.LENGTH_SHORT).show()

            userRole = intent.getStringExtra("ROLE") ?: "student"

            initViews()
            setupRecyclerView()
            loadVehicles()
            setupListeners()
            setupFilterListeners()

            Log.d("VEHICLE_CAT", "Setup complete. User role: $userRole")

        } catch (e: Exception) {
            Log.e("VEHICLE_CAT", "Error in onCreate", e)
            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun initViews() {
        recyclerView = findViewById(R.id.recyclerView)
        progressBar = findViewById(R.id.progressBar)
        emptyState = findViewById(R.id.layoutEmptyState)  // ✅ FIXED
        etSearch = findViewById(R.id.etSearch)
        btnSearch = findViewById(R.id.btnSearch)
        ivBack = findViewById(R.id.ivBack)

        // Stats views
        tvTotalCount = findViewById(R.id.tvTotalCount)
        tvAvailableCount = findViewById(R.id.tvAvailableCount)
        tvBookedCount = findViewById(R.id.tvBookedCount)
        tvResultCount = findViewById(R.id.tvResultCount)

        // Filter chips
        chipAll = findViewById(R.id.chipAll)
        chipAvailable = findViewById(R.id.chipAvailable)
        chipBooked = findViewById(R.id.chipBooked)
    }

    private fun setupRecyclerView() {
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.setHasFixedSize(true)

        adapter = VehicleAdapter(
            vehicles = filteredList,
            userRole = userRole,
            onItemClick = { vehicle ->
                showVehicleDetails(vehicle)
            },
            onActionClick = { vehicle ->
                handleActionClick(vehicle)
            }
        )
        recyclerView.adapter = adapter
    }

    private fun loadVehicles() {
        progressBar.visibility = View.VISIBLE
        recyclerView.visibility = View.GONE
        emptyState.visibility = View.GONE

        // Load from SharedPreferences
        val sharedPref = getSharedPreferences("vehicles", MODE_PRIVATE)
        val nextId = sharedPref.getInt("next_id", 1)

        vehicleList.clear()
        Log.d("VEHICLE_CAT", "Loading vehicles. next_id = $nextId")

        for (i in 1 until nextId) {
            val name = sharedPref.getString("vehicle_${i}_name", null)
            if (name != null) {
                try {
                    val vehicle = Vehicle().apply {
                        id = i.toString()
                        this.name = name
                        plateNumber = sharedPref.getString("vehicle_${i}_plate", "") ?: ""
                        capacity = sharedPref.getInt("vehicle_${i}_capacity", 4)
                        status = sharedPref.getString("vehicle_${i}_status", "available") ?: "available"

                        val priceStr = sharedPref.getString("vehicle_${i}_price", "0")
                        pricePerKm = priceStr?.toDoubleOrNull() ?: 0.0

                        imageUrl = sharedPref.getString("vehicle_${i}_image", "") ?: ""
                        isRequested = sharedPref.getBoolean("vehicle_${i}_requested", false)
                        requestStatus = sharedPref.getString("vehicle_${i}_requestStatus", "") ?: ""
                    }
                    vehicleList.add(vehicle)
                    Log.d("VEHICLE_CAT", "Loaded: $name")
                } catch (e: Exception) {
                    Log.e("VEHICLE_CAT", "Error loading vehicle $i", e)
                }
            }
        }

        Log.d("VEHICLE_CAT", "Total vehicles loaded: ${vehicleList.size}")

        updateStats()
        applyFilters()
    }

    private fun setupListeners() {
        ivBack.setOnClickListener {
            finish()
        }

        btnSearch.setOnClickListener {
            val query = etSearch.text.toString().trim()
            applyFilters()
        }

        etSearch.setOnEditorActionListener { _, _, _ ->
            applyFilters()
            true
        }
    }

    private fun setupFilterListeners() {
        chipAll.setOnClickListener {
            currentFilter = "all"
            updateChipSelection(chipAll)
            applyFilters()
        }

        chipAvailable.setOnClickListener {
            currentFilter = "available"
            updateChipSelection(chipAvailable)
            applyFilters()
        }

        chipBooked.setOnClickListener {
            currentFilter = "booked"
            updateChipSelection(chipBooked)
            applyFilters()
        }

        // Set default selection
        chipAll.isChecked = true
    }

    private fun updateChipSelection(selectedChip: Chip) {
        val chips = listOf(chipAll, chipAvailable, chipBooked)

        chips.forEach { chip ->
            chip.isChecked = (chip == selectedChip)
        }
    }

    private fun applyFilters() {
        val searchQuery = etSearch.text.toString().lowercase()

        // Search filter
        var filtered = if (searchQuery.isEmpty()) {
            vehicleList
        } else {
            vehicleList.filter { vehicle ->
                vehicle.name.lowercase().contains(searchQuery) ||
                        vehicle.plateNumber.lowercase().contains(searchQuery)
            }
        }

        // Status filter
        filtered = when (currentFilter) {
            "available" -> filtered.filter { it.status.lowercase() == "available" }
            "booked" -> filtered.filter { it.status.lowercase() == "booked" }
            else -> filtered
        }

        filteredList.clear()
        filteredList.addAll(filtered)
        adapter.notifyDataSetChanged()

        // Update result count
        val countText = when (currentFilter) {
            "available" -> "${filteredList.size} Available Vehicles"
            "booked" -> "${filteredList.size} Booked Vehicles"
            else -> "${filteredList.size} Total Vehicles"
        }
        tvResultCount.text = countText

        checkEmptyState()
    }

    private fun checkEmptyState() {
        if (filteredList.isEmpty()) {
            emptyState.visibility = View.VISIBLE
            recyclerView.visibility = View.GONE
        } else {
            emptyState.visibility = View.GONE
            recyclerView.visibility = View.VISIBLE
        }
    }

    private fun updateStats() {
        val total = vehicleList.size
        val available = vehicleList.count { it.status.lowercase() == "available" }
        val booked = vehicleList.count { it.status.lowercase() == "booked" }

        tvTotalCount.text = total.toString()
        tvAvailableCount.text = available.toString()
        tvBookedCount.text = booked.toString()
    }

    private fun showVehicleDetails(vehicle: Vehicle) {
        AlertDialog.Builder(this)
            .setTitle(vehicle.name ?: "Vehicle Details")
            .setMessage(
                "Plate: ${vehicle.plateNumber ?: "-"}\n" +
                        "Capacity: ${vehicle.capacity ?: 0} people\n" +
                        "Price: RM${String.format("%.2f", vehicle.pricePerKm ?: 0.0)}/km\n" +
                        "Status: ${vehicle.status ?: "-"}"
            )
            .setPositiveButton("OK") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    private fun handleActionClick(vehicle: Vehicle) {
        when (userRole) {
            "student" -> {
                if (vehicle.status == "available") {
                    AlertDialog.Builder(this)
                        .setTitle("Request Vehicle")
                        .setMessage("Request ${vehicle.name}?")
                        .setPositiveButton("Yes") { _, _ ->
                            Toast.makeText(this, "Request sent!", Toast.LENGTH_SHORT).show()

                            val index = vehicleList.indexOfFirst { it.id == vehicle.id }
                            if (index != -1) {
                                vehicleList[index].isRequested = true
                                vehicleList[index].requestStatus = "pending"
                                applyFilters()

                                val sharedPref = getSharedPreferences("vehicles", MODE_PRIVATE)
                                val editor = sharedPref.edit()
                                editor.putBoolean("vehicle_${vehicle.id}_requested", true)
                                editor.putString("vehicle_${vehicle.id}_requestStatus", "pending")
                                editor.apply()
                            }
                        }
                        .setNegativeButton("No", null)
                        .show()
                }
            }
            "admin" -> {
                val options = mutableListOf<String>()

                if (vehicle.isRequested == true && vehicle.requestStatus == "pending") {
                    options.add("Approve")
                    options.add("Reject")
                }

                options.add("Edit")
                options.add("Delete")

                AlertDialog.Builder(this)
                    .setTitle("Action for ${vehicle.name}")
                    .setItems(options.toTypedArray()) { _, which ->
                        when (options[which]) {
                            "Approve" -> approveVehicle(vehicle)
                            "Reject" -> rejectVehicle(vehicle)
                            "Edit" -> editVehicle(vehicle)
                            "Delete" -> deleteVehicle(vehicle)
                        }
                    }
                    .show()
            }
        }
    }

    private fun approveVehicle(vehicle: Vehicle) {
        val index = vehicleList.indexOfFirst { it.id == vehicle.id }
        if (index != -1) {
            vehicleList[index].requestStatus = "approved"
            vehicleList[index].status = "booked"
            applyFilters()
            updateStats()
            Toast.makeText(this, "Request approved", Toast.LENGTH_SHORT).show()

            val sharedPref = getSharedPreferences("vehicles", MODE_PRIVATE)
            val editor = sharedPref.edit()
            editor.putString("vehicle_${vehicle.id}_requestStatus", "approved")
            editor.putString("vehicle_${vehicle.id}_status", "booked")
            editor.apply()
        }
    }

    private fun rejectVehicle(vehicle: Vehicle) {
        val index = vehicleList.indexOfFirst { it.id == vehicle.id }
        if (index != -1) {
            vehicleList[index].requestStatus = "rejected"
            vehicleList[index].isRequested = false
            applyFilters()
            updateStats()
            Toast.makeText(this, "Request rejected", Toast.LENGTH_SHORT).show()

            val sharedPref = getSharedPreferences("vehicles", MODE_PRIVATE)
            val editor = sharedPref.edit()
            editor.putString("vehicle_${vehicle.id}_requestStatus", "rejected")
            editor.putBoolean("vehicle_${vehicle.id}_requested", false)
            editor.apply()
        }
    }

    private fun editVehicle(vehicle: Vehicle) {
        val intent = Intent(this, AddVehicleActivity::class.java)
        intent.putExtra("mode", "edit")
        intent.putExtra("vehicle_id", vehicle.id)
        intent.putExtra("vehicle_name", vehicle.name)
        intent.putExtra("vehicle_plate", vehicle.plateNumber)
        intent.putExtra("vehicle_capacity", vehicle.capacity)
        intent.putExtra("vehicle_price", vehicle.pricePerKm)
        intent.putExtra("vehicle_image", vehicle.imageUrl)
        startActivity(intent)
    }

    private fun deleteVehicle(vehicle: Vehicle) {
        AlertDialog.Builder(this)
            .setTitle("Delete Vehicle")
            .setMessage("Delete ${vehicle.name}?")
            .setPositiveButton("Yes") { _, _ ->
                val sharedPref = getSharedPreferences("vehicles", MODE_PRIVATE)
                val editor = sharedPref.edit()
                editor.remove("vehicle_${vehicle.id}_name")
                editor.remove("vehicle_${vehicle.id}_plate")
                editor.remove("vehicle_${vehicle.id}_capacity")
                editor.remove("vehicle_${vehicle.id}_status")
                editor.remove("vehicle_${vehicle.id}_price")
                editor.remove("vehicle_${vehicle.id}_image")
                editor.remove("vehicle_${vehicle.id}_requested")
                editor.remove("vehicle_${vehicle.id}_requestStatus")
                editor.apply()

                vehicleList.removeAll { it.id == vehicle.id }
                filteredList.removeAll { it.id == vehicle.id }
                adapter.notifyDataSetChanged()
                updateStats()
                checkEmptyState()

                Toast.makeText(this, "Vehicle deleted", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("No", null)
            .show()
    }

    override fun onResume() {
        super.onResume()
        loadVehicles()
    }
}