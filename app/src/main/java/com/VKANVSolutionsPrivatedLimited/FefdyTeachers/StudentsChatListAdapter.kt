package com.VKANVSolutionsPrivatedLimited.FefdyTeachers


import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.StudentsList
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.databinding.StudentlistCustomBinding


interface onSendButtonClicked {
    fun onButtonClicked(list: StudentsList)
}

class StudentsChatListAdapter(val context: Context,  val listData: List<StudentsList>, val onSendButtonClicked: onSendButtonClicked
) : RecyclerView.Adapter<StudentsChatListAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: StudentlistCustomBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(list: StudentsList) {

            val stdSec = list.standard + " " + list.section
            Log.e("TAG", "bind:::::std"+ stdSec )

            binding.studentTV.text = list.studentname + " - " + stdSec
            binding.badgeTV.text = list.unread_chat_count?:""

            binding.root.setOnClickListener {
                onSendButtonClicked.onButtonClicked(list)
            }

        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StudentsChatListAdapter.ViewHolder {
        val binding = StudentlistCustomBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: StudentsChatListAdapter.ViewHolder, position: Int) {
        val list = listData[position]
        holder.bind(list)
    }

    override fun getItemCount(): Int {
        return listData.size
    }
}