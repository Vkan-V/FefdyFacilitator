package com.VKANVSolutionsPrivatedLimited.FefdyTeachers

import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.Student
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.StudentAttendance
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.Studentlist
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.databinding.AttendenceEntryBinding


class AttendenceAdapter(private val list: MutableList<Studentlist>) : RecyclerView.Adapter<AttendenceAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: AttendenceEntryBinding) : RecyclerView.ViewHolder(binding.root) {

        fun bind(model: Studentlist, position: Int) {
            binding.studentNameTextView.text = model.name ?: ""

            // Treat empty status as "Present" initially
            if (model.status.isEmpty() || model.status == "Present") {
                model.status = "Present"
            }

            // Update UI based on status
            updateIcon(binding, model)

            // Handle p_icon click
            binding.imageV.setOnClickListener {
                if (model.status == "Present") {
                    model.status = "Absent"
                } else {
                    model.status = "Present"
                }
                updateIcon(binding, model) // Update UI
                notifyItemChanged(position)
            }
        }

        private fun updateIcon(binding: AttendenceEntryBinding, model: Studentlist) {
            Log.e("TAG", "updateIcon::::*****"+model.status )
            if (model.status == "Present" || model.status.isNullOrEmpty()) {
                binding.imageV.visibility = View.VISIBLE
                binding.imageV.setImageResource(R.drawable.p_icon) // Show present icon
            } else {
                binding.imageV.visibility = View.VISIBLE
                binding.imageV.setImageResource(R.drawable.absent) // Show absent icon
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = AttendenceEntryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(list[position], position)
    }

    override fun getItemCount(): Int {
        return list.size
    }

    fun getAttendanceList(): List<StudentAttendance> {
        return list.filter { it.id != -1 }
            .map { student ->
                StudentAttendance(
                    studentId = student.id.toString(),
                    status = student.status
                )
            }
    }
}















/*
class AttendenceAdapter(private val list: MutableList<Studentlist>) : RecyclerView.Adapter<AttendenceAdapter.ViewHolder>() {

    var isAllChecked = false
    private val closeBtnVisibility = MutableList(list.size) { false } // Track closeBtn visibility

    inner class ViewHolder(val binding: AttendenceEntryBinding) : RecyclerView.ViewHolder(binding.root) {

        fun bind(model: Studentlist, position: Int) {
            binding.studentNameTextView.text = model.name ?: ""

            binding.checkBox.visibility = if (closeBtnVisibility[position]) View.GONE else View.VISIBLE
            binding.closeBtn.visibility = if (closeBtnVisibility[position]) View.VISIBLE else View.GONE
            binding.checkBox.setOnCheckedChangeListener(null)

            // Set the checkbox state
            binding.checkBox.isChecked = model.isChecked

            // Handle checkbox click
            binding.checkBox.setOnCheckedChangeListener { _, isChecked ->
                model.isChecked = isChecked
                Log.e("TAG", "Checked: ${model.name} -> $isChecked")

                if (model.id == -1) {
                    isAllChecked = isChecked
                    list.forEachIndexed { index, student ->
                        student.isChecked = isChecked
                        closeBtnVisibility[index] = false // Reset closeBtn visibility when all selected/deselected
                    }
                    notifyDataSetChanged()
                } else {
                    if (!isChecked) {
                        closeBtnVisibility[position] = true
                    } else {
                        closeBtnVisibility[position] = false
                    }
                    notifyItemChanged(position) // Update only the changed item
                }
            }

            // Handle closeBtn click
            binding.closeBtn.setOnClickListener {
                model.isChecked = true
                closeBtnVisibility[position] = false
                binding.checkBox.visibility = View.VISIBLE
                binding.closeBtn.visibility = View.GONE
                binding.checkBox.isChecked = true
                notifyItemChanged(position)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = AttendenceEntryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(list[position], position)
    }

    override fun getItemCount(): Int {
        return list.size
    }

    fun getAttendanceList(): List<StudentAttendance> {
        return list.filter { it.id != -1 }
            .map { student ->
                StudentAttendance(
                    studentId = student.id.toString(),
                    status = if (student.isChecked) "Present" else "Absent"
                )
            }
    }
}
*/
