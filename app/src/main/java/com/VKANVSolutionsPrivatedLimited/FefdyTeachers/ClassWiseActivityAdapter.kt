package com.VKANVSolutionsPrivatedLimited.FefdyTeachers

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.databinding.ActivityreportCustomBinding
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.databinding.ChildActivityItemBinding


interface OnSelectedDataListener {
    fun onDataClick(studentId: String, subjectDetail: SubjectDetail)
}

class ClassWiseActivityAdapter(
    private val context: Context,
    val imgurl: List<StudentActivityModel>,
    val clickListener: OnSelectedDataListener
) : RecyclerView.Adapter<ClassWiseActivityAdapter.ViewHolder>() {
    inner class ViewHolder(val binding: ActivityreportCustomBinding) :
        RecyclerView.ViewHolder(binding.root) {


        fun bind(studentlist: StudentActivityModel) {

            binding.name.text = studentlist.studentname?:""

            val childLayoutManager =
                LinearLayoutManager(binding.childrecyclerview.context, RecyclerView.VERTICAL, false)
            binding.childrecyclerview.apply {
                layoutManager = childLayoutManager
                adapter = ChildActivityAdapter(studentlist.subjectdetail,clickListener, studentlist.studentId)
            }


        }


    }


    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ClassWiseActivityAdapter.ViewHolder {
        val binding =
            ActivityreportCustomBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }


    override fun onBindViewHolder(holder: ClassWiseActivityAdapter.ViewHolder, position: Int) {
        val imageurl = imgurl[position]
        holder.bind(imageurl)
    }

    override fun getItemCount(): Int {
        return imgurl.size
    }


}


class ChildActivityAdapter(private val activities: List<SubjectDetail>, val clickListener: OnSelectedDataListener, val studentId: String,) :
    RecyclerView.Adapter<ChildActivityAdapter.ChildViewHolder>() {

    inner class ChildViewHolder(val binding: ChildActivityItemBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(activity: SubjectDetail) {


            binding.subject.text = activity.subjectName?:""
            binding.activityStatus.text = activity.subjectPlayed?:""

            binding.subject.setOnClickListener {
                clickListener.onDataClick(studentId, activity)
            }


        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChildViewHolder {
        val binding =
            ChildActivityItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ChildViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ChildViewHolder, position: Int) {
        holder.bind(activities[position])
    }

    override fun getItemCount(): Int {
        return activities.size
    }
}

