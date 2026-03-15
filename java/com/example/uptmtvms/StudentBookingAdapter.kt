package com.example.uptmtvms

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView

class StudentBookingAdapter(
    private var bookings: List<Booking>,
    private val onItemClick: (Booking) -> Unit
) : RecyclerView.Adapter<StudentBookingAdapter.BookingViewHolder>() {

    class BookingViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val cardView: CardView = itemView.findViewById(R.id.cardView)
        val tvVehicleName: TextView = itemView.findViewById(R.id.tvVehicleName)
        val tvDateTime: TextView = itemView.findViewById(R.id.tvDateTime)
        val tvStatus: TextView = itemView.findViewById(R.id.tvStatus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookingViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_booking_student, parent, false)
        return BookingViewHolder(view)
    }

    override fun onBindViewHolder(holder: BookingViewHolder, position: Int) {
        val booking = bookings[position]

        holder.tvVehicleName.text = when {
            !booking.vehicleName.isNullOrEmpty() && !booking.vehicleNumber.isNullOrEmpty() -> {
                "${booking.vehicleName} (${booking.vehicleNumber})"
            }
            !booking.vehicleName.isNullOrEmpty() -> booking.vehicleName
            !booking.vehicleNumber.isNullOrEmpty() -> "Vehicle ${booking.vehicleNumber}"
            else -> "No vehicle assigned"
        }

        holder.tvDateTime.text = when {
            !booking.bookingDate.isNullOrEmpty() && !booking.bookingTime.isNullOrEmpty() -> {
                "${booking.bookingDate} • ${booking.bookingTime}"
            }
            !booking.bookingDate.isNullOrEmpty() -> booking.bookingDate
            !booking.bookingTime.isNullOrEmpty() -> booking.bookingTime
            else -> "Date not set"
        }

        when (booking.status) {
            "pending" -> {
                holder.tvStatus.text = "PENDING"
                holder.tvStatus.setBackgroundColor(
                    ContextCompat.getColor(holder.itemView.context, android.R.color.holo_orange_dark)
                )
            }
            "approved" -> {
                holder.tvStatus.text = "APPROVED"
                holder.tvStatus.setBackgroundColor(
                    ContextCompat.getColor(holder.itemView.context, android.R.color.holo_green_dark)
                )
            }
            "rejected" -> {
                holder.tvStatus.text = "REJECTED"
                holder.tvStatus.setBackgroundColor(
                    ContextCompat.getColor(holder.itemView.context, android.R.color.holo_red_dark)
                )
            }
            else -> {
                holder.tvStatus.text = booking.status?.uppercase() ?: "UNKNOWN"
                holder.tvStatus.setBackgroundColor(
                    ContextCompat.getColor(holder.itemView.context, android.R.color.darker_gray)
                )
            }
        }

        holder.tvStatus.setTextColor(ContextCompat.getColor(holder.itemView.context, android.R.color.white))

        holder.cardView.setOnClickListener {
            onItemClick(booking)
        }
    }

    override fun getItemCount() = bookings.size

    fun updateList(newList: List<Booking>) {
        bookings = newList
        notifyDataSetChanged()
    }
}