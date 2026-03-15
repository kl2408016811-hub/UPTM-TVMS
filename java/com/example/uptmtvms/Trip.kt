package com.example.uptmtvms

data class Trip(

    var id: String? = null,
    var name: String? = null,
    var from: String? = null,
    var to: String? = null,
    var vehicleType: String? = null,
    var price: Double = 0.0,
    var distance: Double? = null,
    var isActive: Boolean? = true,
    var duration: String? = null,
    var operatingHours: String? = null,
    var capacity: Int? = null,
    var imageUrl: String? = null,
    var description: String? = null,
    var createdAt: Long? = null,
    var updatedAt: Long? = null
) {

    fun getDisplayName(): String {
        return name ?: "$from → $to"
    }

    fun getFormattedPrice(): String {
        return String.format("RM %.2f", price)
    }

    fun getFormattedDistance(): String {
        return distance?.let {
            if (it >= 1) {
                String.format("%.1f km", it)
            } else {
                String.format("%.0f m", it * 1000)
            }
        } ?: "Distance not available"
    }


    fun getSummary(): String {
        val fromTo = if (!from.isNullOrEmpty() && !to.isNullOrEmpty()) {
            "$from → $to"
        } else {
            name ?: "Unknown Trip"
        }

        val priceStr = getFormattedPrice()
        val distanceStr = distance?.let { " • ${getFormattedDistance()}" } ?: ""

        return "$fromTo$distanceStr • $priceStr"
    }


    fun isDormitoryRoute(): Boolean {
        return to?.contains("Asrama", ignoreCase = true) == true
    }


    fun isUPTMRoute(): Boolean {
        return from?.contains("UPTM", ignoreCase = true) == true ||
                to?.contains("UPTM", ignoreCase = true) == true
    }

    override fun toString(): String {
        return "Trip(id=$id, name=$name, from=$from, to=$to, price=$price)"
    }
}

data class TripResponse(
    val trips: List<Trip> = emptyList(),
    val lastUpdated: Long? = null
)


fun List<Trip>.getActiveTrips(): List<Trip> {
    return this.filter { it.isActive == true }
}

fun List<Trip>.getTripsByDestination(destination: String): List<Trip> {
    return this.filter { it.to.equals(destination, ignoreCase = true) }
}

fun List<Trip>.getTripsByOrigin(origin: String): List<Trip> {
    return this.filter { it.from.equals(origin, ignoreCase = true) }
}

fun List<Trip>.sortByPrice(ascending: Boolean = true): List<Trip> {
    return if (ascending) {
        this.sortedBy { it.price }
    } else {
        this.sortedByDescending { it.price }
    }
}

fun List<Trip>.sortByDistance(ascending: Boolean = true): List<Trip> {
    return if (ascending) {
        this.sortedBy { it.distance ?: Double.MAX_VALUE }
    } else {
        this.sortedByDescending { it.distance ?: 0.0 }
    }
}