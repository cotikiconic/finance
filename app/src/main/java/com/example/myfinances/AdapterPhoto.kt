package com.example.myfinances

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class AdapterPhoto(private val photos: MutableList<Photo>, val context: Context,
                   private val onItemClick: (Photo) -> Unit) : RecyclerView.Adapter<AdapterPhoto.PhotoViewHolder>() {

    class PhotoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val photo: ImageView = itemView.findViewById(R.id.itemphoto_iv_photo)
    }

    override fun onCreateViewHolder(parent: ViewGroup,viewType: Int): PhotoViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_photo, parent, false)
        return PhotoViewHolder(view)
    }

    override fun onBindViewHolder(holder: PhotoViewHolder, position: Int) {
        val photo = photos[position]
        val puth = context.resources.getIdentifier(
            photo.title, "drawable", context.packageName)
        holder.photo.setImageResource(puth)

        holder.photo.setOnClickListener {
            onItemClick(photo)
        }
    }

    override fun getItemCount() = photos.size
}