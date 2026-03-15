package com.example.uptmtvms

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView

class VehicleAdapter(
    private val vehicles: List<Vehicle>,
    private val userRole: String,
    private val onItemClick: (Vehicle) -> Unit,
    private val onActionClick: (Vehicle) -> Unit
) : RecyclerView.Adapter<VehicleAdapter.VehicleViewHolder>() {

    class VehicleViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val cardView: CardView = itemView.findViewById(R.id.cardView)
        val ivVehicleImage: TextView = itemView.findViewById(R.id.ivVehicleImage)
        val tvVehicleName: TextView = itemView.findViewById(R.id.tvVehicleName)
        val tvVehicleType: TextView = itemView.findViewById(R.id.tvVehicleType)
        val tvPlateNumber: TextView = itemView.findViewById(R.id.tvPlateNumber)
        val tvPrice: TextView = itemView.findViewById(R.id.tvPrice)
        val tvStatus: TextView = itemView.findViewById(R.id.tvStatus)
        val btnAction: Button = itemView.findViewById(R.id.btnAction)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VehicleViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_vehicle, parent, false)
        return VehicleViewHolder(view)
    }

    override fun onBindViewHolder(holder: VehicleViewHolder, position: Int) {
        val vehicle = vehicles[position]

        holder.tvVehicleName.text = vehicle.name ?: "-"
        holder.tvVehicleType.text = "${vehicle.type ?: "-"} • ${vehicle.capacity ?: 0} seats"
        holder.tvPlateNumber.text = vehicle.plateNumber ?: "-"
        holder.tvPrice.text = "RM${String.format("%.2f", vehicle.pricePerKm ?: 0.0)}/km"

        // Set icon based on vehicle type
        holder.ivVehicleImage.text = when (vehicle.type?.lowercase()) {
            "bus" -> "🚌"
            else -> "🚗"
        }

        // Set status
        when (vehicle.status?.lowercase()) {
            "available" -> {
                holder.tvStatus.text = "Available"
                holder.tvStatus.setBackgroundColor(
                    ContextCompat.getColor(holder.itemView.context, android.R.color.holo_green_dark)
                )
                holder.tvStatus.visibility = View.VISIBLE
            }
            "booked" -> {
                holder.tvStatus.text = "Booked"
                holder.tvStatus.setBackgroundColor(
                    ContextCompat.getColor(holder.itemView.context, android.R.color.holo_orange_dark)
                )
                holder.tvStatus.visibility = View.VISIBLE
            }
            "maintenance" -> {
                holder.tvStatus.text = "Maintenance"
                holder.tvStatus.setBackgroundColor(
                    ContextCompat.getColor(holder.itemView.context, android.R.color.holo_red_dark)
                )
                holder.tvStatus.visibility = View.VISIBLE
            }
            else -> holder.tvStatus.visibility = View.GONE
        }

        // Configure button based on user role
        when (userRole) {
            "student" -> {
                if (vehicle.status?.lowercase() == "available") {
                    holder.btnAction.text = "Request"
                    holder.btnAction.visibility = View.VISIBLE
                } else {
                    holder.btnAction.visibility = View.GONE
                }
            }
            "admin" -> {
                if (vehicle.isRequested == true && vehicle.requestStatus == "pending") {
                    holder.btnAction.text = "Pending"
                    holder.btnAction.visibility = View.VISIBLE
                } else {
                    holder.btnAction.visibility = View.GONE
                }
            }
            else -> holder.btnAction.visibility = View.GONE
        }

        // Click listeners
        holder.itemView.setOnClickListener {
            onItemClick(vehicle)
        }

        holder.btnAction.setOnClickListener {
            onActionClick(vehicle)
        }
    }

    override fun getItemCount() = vehicles.size
}