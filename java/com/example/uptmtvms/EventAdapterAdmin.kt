package com.example.uptmtvms

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView

class EventAdapterAdmin(
    private var events: List<Event>,
    private val onItemClick: (Event, String) -> Unit
) : RecyclerView.Adapter<EventAdapterAdmin.EventViewHolder>() {

    class EventViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val cardView: CardView = itemView.findViewById(R.id.cardView)
        val tvEventTitle: TextView = itemView.findViewById(R.id.tvEventTitle)
        val tvEventDate: TextView = itemView.findViewById(R.id.tvEventDate)
        val tvEventDescription: TextView = itemView.findViewById(R.id.tvEventDescription)
        val ivEdit: TextView = itemView.findViewById(R.id.ivEdit)
        val ivDelete: TextView = itemView.findViewById(R.id.ivDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EventViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_event_admin, parent, false)
        return EventViewHolder(view)
    }

    override fun onBindViewHolder(holder: EventViewHolder, position: Int) {
        val event = events[position]

        // Set data dengan handling null
        holder.tvEventTitle.text = event.title.ifEmpty { "Untitled Event" }

        // Format date dari yyyy-MM-dd ke dd/MM/yyyy
        val displayDate = formatDate(event.date)
        holder.tvEventDate.text = "Date: $displayDate"

        // Description dengan ellipsize kalau panjang
        holder.tvEventDescription.text = event.description.ifEmpty { "No description" }
        holder.tvEventDescription.alpha = if (event.description.isEmpty()) 0.5f else 1.0f

        // Click listeners
        holder.ivEdit.setOnClickListener {
            onItemClick(event, "edit")
        }

        holder.ivDelete.setOnClickListener {
            onItemClick(event, "delete")
        }

        holder.cardView.setOnClickListener {
            onItemClick(event, "view")
        }
    }

    private fun formatDate(dateStr: String): String {
        return try {
            val parts = dateStr.split("-")
            if (parts.size == 3) {
                "${parts[2]}/${parts[1]}/${parts[0]}" // dd/MM/yyyy
            } else {
                dateStr.ifEmpty { "Date not set" }
            }
        } catch (e: Exception) {
            "Invalid date"
        }
    }

    override fun getItemCount() = events.size

    fun updateList(newList: List<Event>) {
        events = newList
        notifyDataSetChanged()
    }
}