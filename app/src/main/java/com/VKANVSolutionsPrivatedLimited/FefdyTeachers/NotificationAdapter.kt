package com.VKANVSolutionsPrivatedLimited.FefdyTeachers

import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.Messages
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.databinding.PushnotificationCustomBinding

class NotificationAdapter (val list: List<Messages>): RecyclerView.Adapter<NotificationAdapter.ViewHolder>() {

   inner class ViewHolder (val binding :PushnotificationCustomBinding): RecyclerView.ViewHolder(binding.root){


       fun bind(list : Messages){
           binding.title.text = list.title?:""
           binding.message.text = list.message?:""
           binding.receivedTime.text = list.received_time?:""

           Log.e("TAG", "bind::::::::::$list")


       }
    }


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NotificationAdapter.ViewHolder {
        val binding = PushnotificationCustomBinding.inflate(LayoutInflater.from(parent.context),parent,false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: NotificationAdapter.ViewHolder, position: Int) {
        val list = list[position]
        holder.bind(list)
    }

    override fun getItemCount(): Int {
        return list.size
    }

}