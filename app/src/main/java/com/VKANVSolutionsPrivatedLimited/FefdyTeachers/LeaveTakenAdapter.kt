package com.VKANVSolutionsPrivatedLimited.FefdyTeachers

import android.content.res.ColorStateList
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.databinding.LeavetakenCustomBinding


class LeaveTakenAdapter(val imgurl:List<LeaveTakenModel>): RecyclerView.Adapter<LeaveTakenAdapter.ViewHolder>() {


    inner class ViewHolder(val binding: LeavetakenCustomBinding) : RecyclerView.ViewHolder(binding.root) {


        fun bind(list:LeaveTakenModel){

            binding.date.text = list.fromdate + " to " + list.todate
            binding.type.text = list.leavetype

            if (list.status == "Pending"){
                binding.statusIndicator.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(binding.statusIndicator.context, R.color.yellowleave))
            } else if (list.status == "Rejected"){
                binding.statusIndicator.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(binding.statusIndicator.context, R.color.redleave))
            } else{
                binding.statusIndicator.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(binding.statusIndicator.context, R.color.greenleave))
            }

        }

    }


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LeaveTakenAdapter.ViewHolder {
        val binding = LeavetakenCustomBinding.inflate(LayoutInflater.from(parent.context),parent,false)
        return ViewHolder(binding)
    }


    override fun onBindViewHolder(holder: LeaveTakenAdapter.ViewHolder, position: Int) {
        val imageurl = imgurl[position]
        Log.e("TAG", "onBindViewHolder::::::classActivityadapter:::::$imageurl")
        holder.bind(imageurl)


    }


    override fun getItemCount(): Int {
        return imgurl.size
    }


}