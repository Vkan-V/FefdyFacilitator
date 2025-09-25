package com.VKANVSolutionsPrivatedLimited.FefdyTeachers

import android.content.res.ColorStateList
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.ReportDetailModel
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.ReportsListModel
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.databinding.LeavetakenCustomBinding
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.databinding.ReportListCustomBinding
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.databinding.ReportdetailcustomBinding

class ReportsListAdapter(val list: List<ReportsListModel>) :RecyclerView.Adapter<ReportsListAdapter.ViewHolder>() {


    inner  class ViewHolder(val binding: ReportListCustomBinding) : RecyclerView.ViewHolder(binding.root) {


        fun bind(list:ReportsListModel){

            binding.topicname.text = list.topic
            binding.termonelevel.text = list.termonelevel?:""
            binding.termtwolevel.text = list.termtwolevel?:""

        }


    }


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReportsListAdapter.ViewHolder {

        val binding = ReportListCustomBinding.inflate(LayoutInflater.from(parent.context),parent,false)
        return ViewHolder(binding)

    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val reportList = list[position]
        Log.e("TAG", "onBindViewHolder::::::classActivityadapter:::::$reportList")
        holder.bind(reportList)
    }

    override fun getItemCount(): Int {

return  list.size

    }


}