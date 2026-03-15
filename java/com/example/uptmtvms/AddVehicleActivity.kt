package com.example.uptmtvms

import android.content.Intent
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.bumptech.glide.Glide
import com.bumptech.glide.request.target.CustomTarget
import com.bumptech.glide.request.transition.Transition
import com.google.android.material.snackbar.Snackbar

class AddVehicleActivity : AppCompatActivity() {

    // UI Components
    private lateinit var btnBack: Button
    private lateinit var etName: EditText
    private lateinit var etPlateNumber: EditText
    private lateinit var etCapacity: EditText
    private lateinit var etPrice: EditText
    private lateinit var etImageUrl: EditText
    private lateinit var btnSave: Button
    private lateinit var btnCancel: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var heroIcon: TextView

    // Optional Preview Components
    private lateinit var cardImagePreview: CardView
    private lateinit var ivPreview: ImageView
    private lateinit var btnPreview: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_vehicle)

        initViews()
        setupClickListeners()
    }

    private fun initViews() {
        // Main UI Components
        btnBack = findViewById(R.id.btnBack)
        etName = findViewById(R.id.etName)
        etPlateNumber = findViewById(R.id.etPlateNumber)
        etCapacity = findViewById(R.id.etCapacity)
        etPrice = findViewById(R.id.etPrice)
        etImageUrl = findViewById(R.id.etImageUrl)
        btnSave = findViewById(R.id.btnSave)
        btnCancel = findViewById(R.id.btnCancel)
        progressBar = findViewById(R.id.progressBar)
        heroIcon = findViewById(R.id.heroIcon)

        // Optional Preview Components (kalau ada dalam layout)
        try {
            cardImagePreview = findViewById(R.id.cardImagePreview)
            ivPreview = findViewById(R.id.ivPreview)
            btnPreview = findViewById(R.id.btnPreview)

            // Set visibility gone by default
            cardImagePreview.visibility = CardView.GONE
        } catch (e: Exception) {
            // Preview components not found, ignore
        }
    }

    private fun setupClickListeners() {
        // Back button - balik tanpa save
        btnBack.setOnClickListener {
            showCancelConfirmation()
        }

        // Save button - validate dan save
        btnSave.setOnClickListener {
            validateAndSave()
        }

        // Cancel button - balik tanpa save
        btnCancel.setOnClickListener {
            showCancelConfirmation()
        }

        // Hero Icon klik - preview gambar
        heroIcon.setOnClickListener {
            previewImage()
        }

        // Auto preview bila image URL field lose focus
        etImageUrl.setOnFocusChangeListener { _, hasFocus ->
            if (!hasFocus && etImageUrl.text.toString().trim().isNotEmpty()) {
                previewImage()
            }
        }

        // Preview button (kalau ada)
        try {
            btnPreview.setOnClickListener {
                previewImage()
            }
        } catch (e: Exception) {
            // Preview button not found, ignore
        }
    }

    private fun validateAndSave() {
        // Get values dan trim whitespace
        val name = etName.text.toString().trim()
        val plateNumber = etPlateNumber.text.toString().trim()
        val capacityStr = etCapacity.text.toString().trim()
        val priceStr = etPrice.text.toString().trim()
        val imageUrl = etImageUrl.text.toString().trim()

        // Validation
        var isValid = true

        if (name.isEmpty()) {
            etName.error = "Vehicle name is required"
            isValid = false
        } else if (name.length < 3) {
            etName.error = "Name too short (min 3 characters)"
            isValid = false
        }

        if (plateNumber.isEmpty()) {
            etPlateNumber.error = "Plate number is required"
            isValid = false
        } else if (plateNumber.length < 4) {
            etPlateNumber.error = "Invalid plate number"
            isValid = false
        }

        if (capacityStr.isEmpty()) {
            etCapacity.error = "Capacity is required"
            isValid = false
        } else {
            val capacity = capacityStr.toIntOrNull()
            if (capacity == null || capacity <= 0) {
                etCapacity.error = "Please enter a valid number"
                isValid = false
            }
        }

        if (priceStr.isEmpty()) {
            etPrice.error = "Price is required"
            isValid = false
        } else {
            val price = priceStr.toDoubleOrNull()
            if (price == null || price <= 0) {
                etPrice.error = "Please enter a valid price"
                isValid = false
            }
        }

        // Image URL is optional - no validation needed

        if (!isValid) {
            return
        }

        // Convert to proper types
        val capacity = capacityStr.toInt()
        val price = priceStr.toDouble()

        // Show progress and save
        saveVehicle(name, plateNumber, capacity, price, imageUrl)
    }

    private fun saveVehicle(name: String, plateNumber: String, capacity: Int, price: Double, imageUrl: String) {
        // Show loading
        showLoading(true)

        // Simulate network/database operation
        btnSave.postDelayed({

            // Create new vehicle object
            val newVehicle = Vehicle(
                id = System.currentTimeMillis().toString(), // Generate unique ID
                name = name.uppercase(), // Convert to uppercase for consistency
                type = "Unknown", // Default type, boleh tambah field nanti
                plateNumber = plateNumber.uppercase(), // Convert to uppercase
                capacity = capacity,
                pricePerKm = price,
                imageUrl = imageUrl,
                status = "available", // Default status
                features = listOf(), // Empty features for now
                seats = mutableListOf(), // Empty seats list
                bookedUntil = null,
                bookedBy = null,
                isRequested = false,
                requestStatus = null
            )

            // TODO: Save to database / Firebase
            // Contoh:
            // 1. Firebase Firestore
            // db.collection("vehicles").document(newVehicle.id).set(newVehicle)
            //
            // 2. Room Database
            // vehicleDao.insert(newVehicle)
            //
            // 3. SharedPreferences (temporary)
            // saveToSharedPreferences(newVehicle)

            // Hide loading
            showLoading(false)

            // Show success message with Snackbar
            Snackbar.make(
                findViewById(android.R.id.content),
                "✅ Vehicle added successfully!",
                Snackbar.LENGTH_LONG
            ).setAction("OK") {
                // Return result and close activity
                val resultIntent = Intent()
                resultIntent.putExtra("vehicle_added", true)
                resultIntent.putExtra("vehicle_name", newVehicle.name)
                resultIntent.putExtra("vehicle_plate", newVehicle.plateNumber)
                setResult(RESULT_OK, resultIntent)
                finish()
            }.show()

        }, 1500) // 1.5 second delay for simulation
    }

    private fun previewImage() {
        val imageUrl = etImageUrl.text.toString().trim()

        if (imageUrl.isEmpty()) {
            Toast.makeText(this, "Please enter image URL first", Toast.LENGTH_SHORT).show()
            return
        }

        // Validate URL format
        if (!imageUrl.startsWith("http://") && !imageUrl.startsWith("https://")) {
            Toast.makeText(this, "Invalid URL format (must start with http:// or https://)", Toast.LENGTH_SHORT).show()
            return
        }

        // Show loading on hero icon
        heroIcon.text = "⏳" // Loading emoji
        heroIcon.isEnabled = false

        // Load image with Glide
        Glide.with(this)
            .load(imageUrl)
            .placeholder(android.R.drawable.ic_menu_gallery)
            .error(android.R.drawable.ic_menu_report_image)
            .centerCrop()
            .into(object : CustomTarget<Drawable>() {
                override fun onResourceReady(
                    resource: Drawable,
                    transition: Transition<in Drawable>?
                ) {
                    // Success - update hero icon with image
                    heroIcon.background = resource
                    heroIcon.text = "" // Remove emoji
                    heroIcon.setBackgroundResource(0) // Remove gradient background
                    heroIcon.isEnabled = true

                    // Show success toast
                    Toast.makeText(this@AddVehicleActivity, "✅ Image loaded successfully", Toast.LENGTH_SHORT).show()

                    // Also update preview card if available
                    try {
                        ivPreview.setImageDrawable(resource)
                        cardImagePreview.visibility = CardView.VISIBLE
                    } catch (e: Exception) {
                        // Preview card not available, ignore
                    }
                }

                override fun onLoadFailed(errorDrawable: Drawable?) {
                    // Failed to load image
                    heroIcon.text = "❌" // Error emoji
                    heroIcon.setBackgroundResource(R.drawable.circle_gradient) // Restore gradient
                    heroIcon.isEnabled = true

                    Toast.makeText(this@AddVehicleActivity, "❌ Failed to load image", Toast.LENGTH_SHORT).show()
                }

                override fun onLoadCleared(placeholder: Drawable?) {
                    // Cleanup if needed
                }
            })
    }

    private fun showCancelConfirmation() {
        AlertDialog.Builder(this)
            .setTitle("Discard Changes?")
            .setMessage("Are you sure you want to cancel? All entered data will be lost.")
            .setPositiveButton("Yes, Discard") { _, _ ->
                finish() // Close activity without saving
            }
            .setNegativeButton("No, Continue") { dialog, _ ->
                dialog.dismiss() // Stay on page
            }
            .setCancelable(false)
            .show()
    }

    private fun showLoading(isLoading: Boolean) {
        if (isLoading) {
            progressBar.visibility = ProgressBar.VISIBLE
            btnSave.isEnabled = false
            btnCancel.isEnabled = false
            btnBack.isEnabled = false
            heroIcon.isEnabled = false

            // Disable all edit texts
            etName.isEnabled = false
            etPlateNumber.isEnabled = false
            etCapacity.isEnabled = false
            etPrice.isEnabled = false
            etImageUrl.isEnabled = false
        } else {
            progressBar.visibility = ProgressBar.GONE
            btnSave.isEnabled = true
            btnCancel.isEnabled = true
            btnBack.isEnabled = true
            heroIcon.isEnabled = true

            // Enable all edit texts
            etName.isEnabled = true
            etPlateNumber.isEnabled = true
            etCapacity.isEnabled = true
            etPrice.isEnabled = true
            etImageUrl.isEnabled = true
        }
    }

    // Handle back button press
    override fun onBackPressed() {
        showCancelConfirmation()
    }

    //Save to SharedPreferences (temporary storage)
    private fun saveToSharedPreferences(vehicle: Vehicle) {
        val prefs = getSharedPreferences("vehicle_data", MODE_PRIVATE)
        val editor = prefs.edit()

        val vehicleString = "${vehicle.id}|${vehicle.name}|${vehicle.plateNumber}|${vehicle.capacity}|${vehicle.pricePerKm}|${vehicle.imageUrl}"

        // Get existing list or create new
        val existingList = prefs.getString("vehicles_list", "")
        val newList = if (existingList!!.isEmpty()) {
            vehicleString
        } else {
            "$existingList,$vehicleString"
        }

        editor.putString("vehicles_list", newList)
        editor.apply()
    }
}