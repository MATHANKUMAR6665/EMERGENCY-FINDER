package com.emergency.finder.adapters

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.emergency.finder.R
import com.emergency.finder.models.Place

class PlaceAdapter(
    private val context: Context,
    private var places: List<Place>,
    private val onNavigateClick: (Place) -> Unit
) : RecyclerView.Adapter<PlaceAdapter.PlaceViewHolder>() {

    class PlaceViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val cardView: CardView = view.findViewById(R.id.cardView)
        val tvName: TextView = view.findViewById(R.id.tvPlaceName)
        val tvAddress: TextView = view.findViewById(R.id.tvAddress)
        val tvRating: TextView = view.findViewById(R.id.tvRating)
        val tvDistance: TextView = view.findViewById(R.id.tvDistance)
        val tvStatus: TextView = view.findViewById(R.id.tvStatus)
        val btnNavigate: ImageButton = view.findViewById(R.id.btnNavigate)
        val btnCall: ImageButton = view.findViewById(R.id.btnCall)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PlaceViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.item_place, parent, false)
        return PlaceViewHolder(view)
    }

    override fun onBindViewHolder(holder: PlaceViewHolder, position: Int) {
        val place = places[position]
        holder.tvName.text = place.name
        holder.tvAddress.text = place.address
        holder.tvRating.text = place.ratingText
        holder.tvDistance.text = place.distanceText

        when (place.isOpen) {
            true -> {
                holder.tvStatus.text = "Open Now"
                holder.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.green))
            }
            false -> {
                holder.tvStatus.text = "Closed"
                holder.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.red))
            }
            null -> {
                holder.tvStatus.text = "Status Unknown"
                holder.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.gray))
            }
        }

        if (position == 0) {
            holder.cardView.cardElevation = 12f
            holder.tvName.setTextColor(ContextCompat.getColor(context, R.color.primary))
        } else {
            holder.cardView.cardElevation = 4f
            holder.tvName.setTextColor(ContextCompat.getColor(context, R.color.text_primary))
        }

        holder.btnNavigate.setOnClickListener { onNavigateClick(place) }
        holder.btnCall.setOnClickListener {
            val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:"))
            context.startActivity(dialIntent)
        }
    }

    override fun getItemCount() = places.size

    fun updatePlaces(newPlaces: List<Place>) {
        places = newPlaces
        notifyDataSetChanged()
    }
}
