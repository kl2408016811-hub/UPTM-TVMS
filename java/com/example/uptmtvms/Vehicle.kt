package com.example.uptmtvms

import java.io.Serializable

data class Vehicle(
    var id: String = "",
    var name: String = "",
    var type: String = "",
    var plateNumber: String = "",
    var capacity: Int = 0,
    var pricePerKm: Double = 0.0,
    var imageUrl: String = "",
    var status: String = "available",
    var features: List<String> = listOf(),
    var seats: MutableList<Seat> = mutableListOf(),
    val bookedUntil: String? = null,
    val bookedBy: String? = null,
    var isRequested: Boolean? = null,
    var requestStatus: String? = null
) : Serializable

data class Seat(
    var id: String = "",
    var seatNumber: String = "",
    var status: String = "available",
    var bookedBy: String = "",
    var bookingId: String = ""
) : Serializable