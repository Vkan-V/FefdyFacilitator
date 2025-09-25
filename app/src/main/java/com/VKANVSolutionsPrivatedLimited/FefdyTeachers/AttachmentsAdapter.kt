package com.VKANVSolutionsPrivatedLimited.FefdyTeachers

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.FileItem
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.databinding.AttachmentCustomBinding

import com.bumptech.glide.Glide

class AttachmentsAdapter(val list: MutableList<FileItem>, val context: Context) : RecyclerView.Adapter<AttachmentsAdapter.ViewHolder>() {

   inner class ViewHolder(val binding: AttachmentCustomBinding) : RecyclerView.ViewHolder(binding.root) {

       fun bind(model: FileItem){
           binding.deleteIcon.setOnClickListener {
               removeItem(adapterPosition)
           }
           when {
               model.mimeType.startsWith("image/") -> {
                   Glide.with(context)
                       .load(model.file)
                       .into(binding.attachmentsImage as ImageView)
               }
               model.mimeType == "application/pdf" -> {
                   binding.attachmentsImage.setImageResource(R.drawable.pdf_logo)
               }
               model.mimeType == "application/vnd.openxmlformats-officedocument.wordprocessingml.document" -> {
                   binding.attachmentsImage.setImageResource(R.drawable.docx)
               }
               else -> {
                   binding.attachmentsImage.setImageResource(R.drawable.docx)
               }
           }
       }

    }


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AttachmentsAdapter.ViewHolder {
        val binding = AttachmentCustomBinding.inflate(LayoutInflater.from(parent.context),parent,false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AttachmentsAdapter.ViewHolder, position: Int) {
        val list = list [position]
        holder.bind(list)

    }

    override fun getItemCount(): Int {
        return list.size
    }

    private fun removeItem(position: Int) {
        if (position in list.indices) {
            list.removeAt(position) // Remove the item from the list
            notifyItemRemoved(position) // Notify the adapter about the removed item
            notifyItemRangeChanged(position, list.size) // Optional: update subsequent items
        }
    }
}