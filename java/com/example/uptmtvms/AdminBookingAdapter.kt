package com.example.uptmtvms

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView

class AdminBookingAdapter(
    private val bookings: List<Booking>,
    private val onAction: (Booking, String) -> Unit
) : RecyclerView.Adapter<AdminBookingAdapter.BookingViewHolder>() {

    class BookingViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val cardView: CardView = itemView.findViewById(R.id.cardView)
        val tvStudentName: TextView = itemView.findViewById(R.id.tvStudentName)
        val tvVehicleName: TextView = itemView.findViewById(R.id.tvVehicleName)
        val tvDateTime: TextView = itemView.findViewById(R.id.tvDateTime)
        val tvStatus: TextView = itemView.findViewById(R.id.tvStatus)
        val btnApprove: Button = itemView.findViewById(R.id.btnApprove)
        val btnReject: Button = itemView.findViewById(R.id.btnReject)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookingViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_booking_admin, parent, false)
        return BookingViewHolder(view)
    }

    override fun onBindViewHolder(holder: BookingViewHolder, position: Int) {
        val booking = bookings[position]

        // Student name - dengan null safety
        holder.tvStudentName.text = if (!booking.studentName.isNullOrEmpty()) {
            booking.studentName.uppercase()  // Buat uppercase lagi cantik
        } else {
            "UNKNOWN STUDENT"
        }

        // Vehicle name - dengan from → to info
        holder.tvVehicleName.text = when {
            !booking.vehicleName.isNullOrEmpty() && !booking.vehicleNumber.isNullOrEmpty() -> {
                "${booking.vehicleName} (${booking.vehicleNumber})"
            }
            !booking.vehicleName.isNullOrEmpty() -> {
                booking.vehicleName
            }
            !booking.vehicleNumber.isNullOrEmpty() -> {
                "Vehicle ${booking.vehicleNumber}"
            }
            !booking.from.isNullOrEmpty() && !booking.to.isNullOrEmpty() -> {
                "${booking.from} → ${booking.to}"
            }
            else -> {
                "No vehicle assigned"
            }
        }

        holder.tvDateTime.text = when {
            !booking.bookingDate.isNullOrEmpty() && !booking.bookingTime.isNullOrEmpty() -> {
                "${booking.bookingDate} • ${booking.bookingTime}"
            }
            !booking.bookingDate.isNullOrEmpty() -> {
                booking.bookingDate
            }
            !booking.bookingTime.isNullOrEmpty() -> {
                booking.bookingTime
            }
            else -> {
                "Date not set"
            }
        }

        when (booking.status) {
            "pending" -> {
                holder.tvStatus.text = "PENDING"
                holder.tvStatus.setBackgroundColor(
                    ContextCompat.getColor(holder.itemView.context, android.R.color.holo_orange_dark)
                )
                holder.tvStatus.setTextColor(ContextCompat.getColor(holder.itemView.context, android.R.color.white))
                holder.btnApprove.visibility = View.VISIBLE
                holder.btnReject.visibility = View.VISIBLE
            }
            "approved" -> {
                holder.tvStatus.text = "APPROVED"
                holder.tvStatus.setBackgroundColor(
                    ContextCompat.getColor(holder.itemView.context, android.R.color.holo_green_dark)
                )
                holder.tvStatus.setTextColor(ContextCompat.getColor(holder.itemView.context, android.R.color.white))
                holder.btnApprove.visibility = View.GONE
                holder.btnReject.visibility = View.GONE
            }
            "rejected" -> {
                holder.tvStatus.text = "REJECTED"
                holder.tvStatus.setBackgroundColor(
                    ContextCompat.getColor(holder.itemView.context, android.R.color.holo_red_dark)
                )
                holder.tvStatus.setTextColor(ContextCompat.getColor(holder.itemView.context, android.R.color.white))
                holder.btnApprove.visibility = View.GONE
                holder.btnReject.visibility = View.GONE
            }
            else -> {
                holder.tvStatus.text = booking.status?.uppercase() ?: "UNKNOWN"
                holder.tvStatus.setBackgroundColor(
                    ContextCompat.getColor(holder.itemView.context, android.R.color.darker_gray)
                )
                holder.tvStatus.setTextColor(ContextCompat.getColor(holder.itemView.context, android.R.color.white))
                holder.btnApprove.visibility = View.GONE
                holder.btnReject.visibility = View.GONE
            }
        }

        holder.btnApprove.setOnClickListener {
            onAction(booking, "approve")
        }

        holder.btnReject.setOnClickListener {
            onAction(booking, "reject")
        }

        holder.cardView.setOnClickListener {
        }
    }

    override fun getItemCount() = bookings.size
}