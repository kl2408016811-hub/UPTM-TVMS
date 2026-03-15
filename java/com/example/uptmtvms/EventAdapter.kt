package com.example.uptmtvms

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView

class EventAdapter(
    private var events: List<Event>,
    private val onItemClick: (Event, String) -> Unit
) : RecyclerView.Adapter<EventAdapter.EventViewHolder>() {

    class EventViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val cardView: CardView = itemView.findViewById(R.id.cardView)
        val tvEventDay: TextView = itemView.findViewById(R.id.tvEventDay)
        val tvEventMonth: TextView = itemView.findViewById(R.id.tvEventMonth)
        val tvEventTitle: TextView = itemView.findViewById(R.id.tvEventTitle)
        val tvEventTime: TextView = itemView.findViewById(R.id.tvEventTime)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EventViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_event, parent, false)
        return EventViewHolder(view)
    }

    override fun onBindViewHolder(holder: EventViewHolder, position: Int) {
        val event = events[position]

        // Parse date untuk dapatkan day dan month
        val dateParts = event.date.split("-")
        if (dateParts.size == 3) {
            holder.tvEventDay.text = dateParts[2] // DD
            holder.tvEventMonth.text = when(dateParts[1]) {
                "01" -> "JAN"
                "02" -> "FEB"
                "03" -> "MAR"
                "04" -> "APR"
                "05" -> "MAY"
                "06" -> "JUN"
                "07" -> "JUL"
                "08" -> "AUG"
                "09" -> "SEP"
                "10" -> "OCT"
                "11" -> "NOV"
                "12" -> "DEC"
                else -> dateParts[1]
            }
        }

        holder.tvEventTitle.text = event.title
        holder.tvEventTime.text = if (event.time.isNotEmpty()) event.time else "Time TBA"

        holder.cardView.setOnClickListener {
            onItemClick(event, "view")
        }
    }

    override fun getItemCount() = events.size

    fun updateList(newList: List<Event>) {
        events = newList
        notifyDataSetChanged()
    }
}