package com.VKANVSolutionsPrivatedLimited.FefdyTeachers


import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.databinding.ItemStudentStatusBinding

class StudentStatusAdapter(
    private var names: List<String>
) : RecyclerView.Adapter<StudentStatusAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemStudentStatusBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemStudentStatusBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.binding.studentNameTV.text = names[position]
    }

    override fun getItemCount(): Int = names.size

    fun updateList(newNames: List<String>) {
        names = newNames
        notifyDataSetChanged()
    }
}