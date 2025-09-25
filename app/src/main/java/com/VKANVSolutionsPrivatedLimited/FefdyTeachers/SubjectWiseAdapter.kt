package com.VKANVSolutionsPrivatedLimited.FefdyTeachers

import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.Report
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.SubjectWiseResponse
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.databinding.SubjectCustomBinding
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.databinding.SubjectwiseCustomBinding

interface OnDataChanged{
    fun OnDataChanged(report: Report)
}

class SubjectWiseAdapter(val imgurl:List<Report>,val OnDataChangedValue : OnDataChanged): RecyclerView.Adapter<SubjectWiseAdapter.ViewHolder>() {


    inner class ViewHolder(val binding: SubjectwiseCustomBinding) : RecyclerView.ViewHolder(binding.root) {


        fun bind(list:Report){

            Log.e("TAG", "bind::::::urllizt::"+ list )
            binding.name.text = list.studentname ?: ""
            binding.activitycount.text = list.activitiesplayed.toString()?:""



            binding.activitylayout.setOnClickListener {
                OnDataChangedValue.OnDataChanged(list)
            }


        }

    }


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SubjectWiseAdapter.ViewHolder {
        val binding = SubjectwiseCustomBinding.inflate(LayoutInflater.from(parent.context),parent,false)
        return ViewHolder(binding)
    }


    override fun onBindViewHolder(holder: SubjectWiseAdapter.ViewHolder, position: Int) {
        val imageurl = imgurl[position]
        Log.e("TAG", "onBindViewHolder::::::classActivityadapter:::::$imageurl")
        holder.bind(imageurl)


    }


    override fun getItemCount(): Int {
        return imgurl.size
    }


}