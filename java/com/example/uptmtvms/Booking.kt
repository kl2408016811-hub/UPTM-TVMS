package com.example.uptmtvms

import java.io.Serializable

data class Booking(
    var id: String = "",
    var studentId: String = "",
    var studentName: String = "",
    var studentEmail: String = "",
    var studentPhone: String = "",
    var tripType: String = "",
    var tripId: String = "",
    var from: String = "",
    var to: String = "",
    var distance: Double = 0.0,
    var price: Double = 0.0,
    var returnTrip: Boolean = false,
    var pickupLocation: String = "",
    var dropoffLocation: String = "",
    var timestamp: Long? = null,
    var bookingDate: String = "",
    var bookingTime: String = "",
    var status: String = "pending",
    var passengerCount: Int = 1,
    var notes: String = "",
    var driverId: String = "",
    var driverName: String = "",
    var vehicleId: String = "",
    var vehicleName: String = "",
    var vehicleType: String = "",
    var vehiclePlate: String = "",
    var vehicleNumber: String = "",
    var rejectionReason: String = ""
) : Serializable