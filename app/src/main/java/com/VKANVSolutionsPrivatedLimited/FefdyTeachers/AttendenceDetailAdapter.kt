package com.VKANVSolutionsPrivatedLimited.FefdyTeachers

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.ReportDetail
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.databinding.AttendenceDetailCustomBinding

class AttendenceDetailAdapter (private val list: List<ReportDetail>): RecyclerView.Adapter<AttendenceDetailAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: AttendenceDetailCustomBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(model: ReportDetail) {

            binding.studentNameTV.text = model.name?:""
            binding.presentDays.text =  "Present days: " + model.present.toString()?:""
            binding.absentDays.text =    "Absent days : " + model.absent.toString()?:""

        }
    }


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AttendenceDetailAdapter.ViewHolder {
        val binding = AttendenceDetailCustomBinding.inflate(LayoutInflater.from(parent.context),parent,false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AttendenceDetailAdapter.ViewHolder, position: Int) {
        val list = list[position]
        holder.bind(list)
    }

    override fun getItemCount(): Int {
       return list.size
    }


}