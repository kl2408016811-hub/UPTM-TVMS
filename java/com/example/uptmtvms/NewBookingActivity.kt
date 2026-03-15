package com.example.uptmtvms

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.*


class NewBookingActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore

    // Vehicle Selection
    private lateinit var spinnerVehicle: Spinner
    private lateinit var seatLayout: LinearLayout
    private lateinit var seatGrid: GridLayout
    private lateinit var tvAvailableSeats: TextView
    private val vehicleList = mutableListOf<Vehicle>()
    private var selectedVehicle: Vehicle? = null

    // Trip Type Selection
    private lateinit var radioGroupTripType: RadioGroup
    private lateinit var rbFixedTrip: RadioButton
    private lateinit var rbInterstateTrip: RadioButton

    // Fixed Trip Views
    private lateinit var layoutFixedTrip: LinearLayout
    private lateinit var spinnerFixedTrip: Spinner
    private lateinit var tvFixedPrice: TextView
    private lateinit var tvFixedDistance: TextView

    // Interstate Trip Views
    private lateinit var layoutInterstateTrip: LinearLayout
    private lateinit var spinnerFromState: Spinner
    private lateinit var spinnerToState: Spinner
    private lateinit var etPickupAddress: EditText
    private lateinit var etDestinationAddress: EditText
    private lateinit var tvInterstatePrice: TextView
    private lateinit var tvInterstateDistance: TextView
    private lateinit var etCustomDistance: EditText
    private lateinit var btnCalculatePrice: Button

    // Date & Time
    private lateinit var tvSelectedDate: TextView
    private lateinit var btnSelectDate: Button
    private lateinit var tvSelectedTime: TextView
    private lateinit var btnSelectTime: Button

    // Return Trip
    private lateinit var cbReturnTrip: CheckBox
    private lateinit var tvReturnPrice: TextView

    // Other Views
    private lateinit var btnConfirmBooking: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var btnBack: Button

    // Data variables
    private var fixedTrips = listOf(
        Trip().apply {
            id = "1"
            name = "UPTM to Asrama Siswa"
            from = "UPTM"
            to = "Asrama Siswa"
            price = 5.00
            distance = 5.0
        },
        Trip().apply {
            id = "2"
            name = "UPTM to Asrama Siswi"
            from = "UPTM"
            to = "Asrama Siswi"
            price = 2.00
            distance = 1.6
        }
    )

    private val states = listOf(
        "Perlis", "Kedah", "Pulau Pinang", "Perak", "Selangor",
        "Kuala Lumpur", "Putrajaya", "Negeri Sembilan", "Melaka",
        "Johor", "Pahang", "Terengganu", "Kelantan"
    )

    private var selectedFixedTrip: Trip? = null
    private var selectedDate: String = ""
    private var selectedTime: String = ""
    private var studentId: String = ""
    private var studentName: String = ""
    private var studentEmail: String = ""
    private var calculatedPrice: Double = 0.0
    private var calculatedDistance: Double = 0.0
    private var finalPrice: Double = 0.0
    private val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_new_booking)

        db = FirebaseFirestore.getInstance()

        val prefs = getSharedPreferences("current_user", MODE_PRIVATE)
        studentId = prefs.getString("uid", "") ?: ""
        studentName = prefs.getString("name", "Student") ?: ""
        studentEmail = prefs.getString("email", "") ?: ""

        initViews()
        loadVehicles()
        setupSpinners()
        setupListeners()

        val today = Calendar.getInstance()
        selectedDate = dateFormat.format(today.time)
        tvSelectedDate.text = "Selected Date: $selectedDate"
    }

    private fun initViews() {
        btnBack = findViewById(R.id.btnBack)
        spinnerVehicle = findViewById(R.id.spinnerVehicle)
        seatLayout = findViewById(R.id.seatLayout)
        seatGrid = findViewById(R.id.seatGrid)
        tvAvailableSeats = findViewById(R.id.tvAvailableSeats)

        radioGroupTripType = findViewById(R.id.radioGroupTripType)
        rbFixedTrip = findViewById(R.id.rbFixedTrip)
        rbInterstateTrip = findViewById(R.id.rbInterstateTrip)

        layoutFixedTrip = findViewById(R.id.layoutFixedTrip)
        spinnerFixedTrip = findViewById(R.id.spinnerFixedTrip)
        tvFixedPrice = findViewById(R.id.tvFixedPrice)
        tvFixedDistance = findViewById(R.id.tvFixedDistance)

        layoutInterstateTrip = findViewById(R.id.layoutInterstateTrip)
        spinnerFromState = findViewById(R.id.spinnerFromState)
        spinnerToState = findViewById(R.id.spinnerToState)
        etPickupAddress = findViewById(R.id.etPickupAddress)
        etDestinationAddress = findViewById(R.id.etDestinationAddress)
        tvInterstatePrice = findViewById(R.id.tvInterstatePrice)
        tvInterstateDistance = findViewById(R.id.tvInterstateDistance)
        etCustomDistance = findViewById(R.id.etCustomDistance)
        btnCalculatePrice = findViewById(R.id.btnCalculatePrice)

        tvSelectedDate = findViewById(R.id.tvSelectedDate)
        btnSelectDate = findViewById(R.id.btnSelectDate)
        tvSelectedTime = findViewById(R.id.tvSelectedTime)
        btnSelectTime = findViewById(R.id.btnSelectTime)

        cbReturnTrip = findViewById(R.id.cbReturnTrip)
        tvReturnPrice = findViewById(R.id.tvReturnPrice)

        btnConfirmBooking = findViewById(R.id.btnConfirmBooking)
        progressBar = findViewById(R.id.progressBar)

        btnBack.setOnClickListener { finish() }
    }

    private fun loadVehicles() {
        db.collection("vehicles")
            .get()
            .addOnSuccessListener { result ->
                vehicleList.clear()
                for (document in result) {
                    val vehicle = document.toObject(Vehicle::class.java)
                    vehicle.id = document.id
                    vehicleList.add(vehicle)
                }
                setupVehicleSpinner()
            }
    }

    private fun setupVehicleSpinner() {
        val vehicleNames = vehicleList.map { "${it.name} (${it.plateNumber})" }
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, vehicleNames)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerVehicle.adapter = adapter

        spinnerVehicle.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                selectedVehicle = vehicleList[position]
                selectedVehicle?.let { vehicle ->
                    if (vehicle.type.lowercase() == "bus") {
                        seatLayout.visibility = View.VISIBLE
                        setupSeatLayout(vehicle)
                    } else {
                        seatLayout.visibility = View.GONE
                    }
                }
            }
            override fun onNothingSelected(parent: AdapterView<*>) {
                selectedVehicle = null
                seatLayout.visibility = View.GONE
            }
        }
    }

    private fun setupSeatLayout(vehicle: Vehicle) {
        seatGrid.removeAllViews()

        val seatsPerRow = 4
        val totalSeats = vehicle.capacity
        var availableCount = 0

        for (i in 1..totalSeats) {
            val seatButton = LayoutInflater.from(this)
                .inflate(R.layout.item_seat, seatGrid, false) as Button

            val row = (i - 1) / seatsPerRow
            val col = (i - 1) % seatsPerRow
            val seatNumber = "${'A' + row}${col + 1}"
            seatButton.text = seatNumber

            val seatStatus = getSeatStatus(vehicle, seatNumber)

            when (seatStatus) {
                "available" -> {
                    seatButton.setBackgroundColor(resources.getColor(android.R.color.holo_green_dark))
                    availableCount++
                }
                "booked" -> {
                    seatButton.setBackgroundColor(resources.getColor(android.R.color.holo_red_dark))
                }
                "pending" -> {
                    seatButton.setBackgroundColor(resources.getColor(android.R.color.holo_orange_dark))
                }
            }

            val params = GridLayout.LayoutParams()
            params.rowSpec = GridLayout.spec(row)
            params.columnSpec = GridLayout.spec(col)
            params.width = 0
            params.height = 0
            params.setMargins(4, 4, 4, 4)
            seatButton.layoutParams = params

            seatGrid.addView(seatButton)
        }

        tvAvailableSeats.text = "Available: $availableCount seats"
    }

    private fun getSeatStatus(vehicle: Vehicle, seatNumber: String): String {
        val seat = vehicle.seats.find { it.seatNumber == seatNumber }
        return seat?.status ?: "available"
    }

    private fun setupSpinners() {
        val fixedTripNames = fixedTrips.map { it.name ?: "Unknown" }
        val fixedAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, fixedTripNames)
        fixedAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerFixedTrip.adapter = fixedAdapter

        spinnerFixedTrip.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                selectedFixedTrip = fixedTrips[position]
                selectedFixedTrip?.let { trip ->
                    tvFixedPrice.text = "Price: RM${String.format("%.2f", trip.price)}"
                    tvFixedDistance.text = "Distance: ${trip.distance} km"
                    finalPrice = trip.price
                    updateReturnPrice()
                }
            }
            override fun onNothingSelected(parent: AdapterView<*>) {
                selectedFixedTrip = null
                tvFixedPrice.text = "Price: -"
                tvFixedDistance.text = "Distance: -"
            }
        }

        val stateAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, states)
        stateAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerFromState.adapter = stateAdapter
        spinnerToState.adapter = stateAdapter
    }

    private fun setupListeners() {
        radioGroupTripType.setOnCheckedChangeListener { _, checkedId ->
            when (checkedId) {
                R.id.rbFixedTrip -> {
                    layoutFixedTrip.visibility = View.VISIBLE
                    layoutInterstateTrip.visibility = View.GONE
                }
                R.id.rbInterstateTrip -> {
                    layoutFixedTrip.visibility = View.GONE
                    layoutInterstateTrip.visibility = View.VISIBLE
                }
            }
        }

        btnSelectDate.setOnClickListener {
            val calendar = Calendar.getInstance()
            DatePickerDialog(this, { _, year, month, dayOfMonth ->
                val selectedCal = Calendar.getInstance()
                selectedCal.set(year, month, dayOfMonth)
                selectedDate = dateFormat.format(selectedCal.time)
                tvSelectedDate.text = "Selected Date: $selectedDate"
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()
        }

        btnSelectTime.setOnClickListener {
            val calendar = Calendar.getInstance()
            TimePickerDialog(this, { _, hourOfDay, minute ->
                selectedTime = String.format("%02d:%02d", hourOfDay, minute)
                tvSelectedTime.text = "Selected Time: $selectedTime"
            }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), true).show()
        }

        btnCalculatePrice.setOnClickListener { calculateInterstatePrice() }
        cbReturnTrip.setOnCheckedChangeListener { _, _ -> updateReturnPrice() }
        btnConfirmBooking.setOnClickListener { confirmBooking() }
    }

    private fun calculateInterstatePrice() {
        val fromPos = spinnerFromState.selectedItemPosition
        val toPos = spinnerToState.selectedItemPosition

        if (fromPos == toPos) {
            Toast.makeText(this, "Please select different states", Toast.LENGTH_SHORT).show()
            return
        }

        val distanceStr = etCustomDistance.text.toString()
        if (distanceStr.isEmpty()) {
            Toast.makeText(this, "Please enter distance", Toast.LENGTH_SHORT).show()
            return
        }

        val distance = distanceStr.toDoubleOrNull()
        if (distance == null || distance <= 0) {
            Toast.makeText(this, "Please enter valid distance", Toast.LENGTH_SHORT).show()
            return
        }

        val roundedDistance = Math.round(distance).toDouble()
        calculatedDistance = roundedDistance
        calculatedPrice = roundedDistance
        finalPrice = calculatedPrice

        tvInterstateDistance.text = "Distance: ${String.format("%.0f", roundedDistance)} km"
        tvInterstatePrice.text = "Price: RM${String.format("%.2f", calculatedPrice)}"
        updateReturnPrice()
    }

    private fun updateReturnPrice() {
        if (cbReturnTrip.isChecked) {
            finalPrice = when {
                rbFixedTrip.isChecked && selectedFixedTrip != null -> (selectedFixedTrip?.price ?: 0.0) * 2
                rbInterstateTrip.isChecked -> calculatedPrice * 2
                else -> 0.0
            }
            tvReturnPrice.text = "Return Trip Total: RM${String.format("%.2f", finalPrice)}"
            tvReturnPrice.visibility = View.VISIBLE
        } else {
            finalPrice = when {
                rbFixedTrip.isChecked && selectedFixedTrip != null -> selectedFixedTrip?.price ?: 0.0
                rbInterstateTrip.isChecked -> calculatedPrice
                else -> 0.0
            }
            tvReturnPrice.visibility = View.GONE
        }
    }

    private fun confirmBooking() {
        if (selectedVehicle == null) {
            Toast.makeText(this, "Please select a vehicle", Toast.LENGTH_SHORT).show()
            return
        }

        val tripType = if (rbFixedTrip.isChecked) "fixed" else "interstate"
        val returnTrip = cbReturnTrip.isChecked

        if (selectedDate.isEmpty() || selectedTime.isEmpty()) {
            Toast.makeText(this, "Please select date and time", Toast.LENGTH_SHORT).show()
            return
        }

        progressBar.visibility = View.VISIBLE
        btnConfirmBooking.isEnabled = false

        val booking = Booking().apply {
            this.studentId = this@NewBookingActivity.studentId
            this.studentName = this@NewBookingActivity.studentName
            this.studentEmail = this@NewBookingActivity.studentEmail
            this.vehicleId = selectedVehicle?.id ?: ""
            this.vehicleName = selectedVehicle?.name ?: ""
            this.vehicleType = selectedVehicle?.type ?: ""
            this.vehicleNumber = selectedVehicle?.plateNumber ?: ""
            this.tripType = tripType
            this.bookingDate = selectedDate
            this.bookingTime = selectedTime
            this.returnTrip = returnTrip
            this.status = "pending"
            this.timestamp = System.currentTimeMillis()
        }

        if (tripType == "fixed") {
            selectedFixedTrip?.let { trip ->
                booking.tripId = trip.id ?: ""
                booking.from = trip.from ?: ""
                booking.to = trip.to ?: ""
                booking.distance = trip.distance ?: 0.0
                booking.price = finalPrice
                proceedWithBooking(booking)
            } ?: run {
                progressBar.visibility = View.GONE
                btnConfirmBooking.isEnabled = true
                Toast.makeText(this, "Please select a trip", Toast.LENGTH_SHORT).show()
            }
        } else {
            val fromState = states[spinnerFromState.selectedItemPosition]
            val toState = states[spinnerToState.selectedItemPosition]
            val pickupAddr = etPickupAddress.text.toString()
            val destAddr = etDestinationAddress.text.toString()

            if (pickupAddr.isEmpty() || destAddr.isEmpty()) {
                progressBar.visibility = View.GONE
                btnConfirmBooking.isEnabled = true
                Toast.makeText(this, "Please enter addresses", Toast.LENGTH_SHORT).show()
                return
            }

            if (calculatedPrice == 0.0) {
                progressBar.visibility = View.GONE
                btnConfirmBooking.isEnabled = true
                Toast.makeText(this, "Please calculate price first", Toast.LENGTH_SHORT).show()
                return
            }

            booking.from = "$fromState - $pickupAddr"
            booking.to = "$toState - $destAddr"
            booking.distance = calculatedDistance
            booking.price = finalPrice
            proceedWithBooking(booking)
        }
    }

    private fun proceedWithBooking(booking: Booking) {
        db.collection("bookings")
            .add(booking)
            .addOnSuccessListener {
                progressBar.visibility = View.GONE
                btnConfirmBooking.isEnabled = true
                Toast.makeText(this, "Booking submitted successfully!", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener { e ->
                progressBar.visibility = View.GONE
                btnConfirmBooking.isEnabled = true
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
}