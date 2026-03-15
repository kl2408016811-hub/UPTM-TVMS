package com.example.uptmtvms

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class BookingsAdapter(
    private var bookings: List<Booking>,
    private val onItemClick: (Booking) -> Unit
) : RecyclerView.Adapter<BookingsAdapter.BookingViewHolder>() {

    class BookingViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val cardView: CardView = itemView.findViewById(R.id.cardView)
        val tvPickup: TextView = itemView.findViewById(R.id.tvPickup)
        val tvDropoff: TextView = itemView.findViewById(R.id.tvDropoff)
        val tvDate: TextView = itemView.findViewById(R.id.tvDate)
        val tvTime: TextView = itemView.findViewById(R.id.tvTime)
        val tvStatus: TextView = itemView.findViewById(R.id.tvStatus)
        val tvPassengerCount: TextView = itemView.findViewById(R.id.tvPassengerCount)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookingViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_booking, parent, false)
        return BookingViewHolder(view)
    }

    override fun onBindViewHolder(holder: BookingViewHolder, position: Int) {
        val booking = bookings[position]

        holder.tvPickup.text = "📍 ${booking.pickupLocation ?: " No location"}"
        holder.tvDropoff.text = "🏁 ${booking.dropoffLocation ?: "No location"}"

        booking.timestamp?.let { timestamp ->
            val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())

            holder.tvDate.text = "📅 ${dateFormat.format(Date(timestamp))}"
            holder.tvTime.text = "⏰ ${timeFormat.format(Date(timestamp))}"
        } ?: run {
            holder.tvDate.text = "📅 Date is not found"
            holder.tvTime.text = "⏰ Time is not found"
        }

        holder.tvStatus.text = when (booking.status) {
            "approved" -> "✅ Approved"
            "pending" -> "⏳ Pending"
            "rejected" -> "❌ Rejected"
            else -> "❓ ${booking.status ?: "Unknown"}"
        }

        // Set status background color
        val statusColor = when (booking.status) {
            "approved" -> R.color.status_approved
            "pending" -> R.color.status_pending
            "rejected" -> R.color.status_rejected
            else -> R.color.status_default
        }
        holder.tvStatus.setBackgroundResource(statusColor)

        // Set passenger count
        holder.tvPassengerCount.text = "👥 ${booking.passengerCount ?: 1} Penumpang"

        // Set click listener
        holder.cardView.setOnClickListener {
            onItemClick(booking)
        }
    }

    override fun getItemCount(): Int = bookings.size

    fun updateList(newList: List<Booking>) {
        bookings = newList
        notifyDataSetChanged()
    }
}