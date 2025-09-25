package com.VKANVSolutionsPrivatedLimited.FefdyTeachers

import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.NumberofDetails
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.StudentWiseDetailModel
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.databinding.SubjectwiselevelreportCustomBinding


interface OnItemClickListener  {
    fun onNumberofTimesClick(nooftimes: StudentWiseDetailModel)
}


class ClassWiseDetailAdapter(
    val list: List<StudentWiseDetailModel>,
    val nooftimesdata: OnItemClickListener
) : RecyclerView.Adapter<ClassWiseDetailAdapter.ViewHolder>() {
    private val colors = listOf(
        R.color.color1,
        R.color.chat_color_receiver,
        R.color.teacher_color,
        R.color.student_text_color,

        )

    inner class ViewHolder(val binding: SubjectwiselevelreportCustomBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(urllist: StudentWiseDetailModel) {
            binding.activity.text = urllist.activity?:""
            binding.starcount.text = urllist.stars?:""
            binding.points.text = urllist.points?:""
            binding.responsetime.text = urllist.responsetime?:""
            binding.numberoftimestext.text = urllist.nooftimes?:""

            binding.nooftimetay.setOnClickListener {

                if (urllist.nooftimesdetail.isNullOrEmpty()){
                    Toast.makeText(binding.root.context, "There is no data available!", Toast.LENGTH_SHORT).show()
                }else{
                    nooftimesdata.onNumberofTimesClick(urllist)
                }
            }


            val randomColor = colors.random()
            binding.itemContainer.setCardBackgroundColor(
                ContextCompat.getColor(
                    binding.root.context,
                    randomColor
                )
            )
        }
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ClassWiseDetailAdapter.ViewHolder {
        val binding = SubjectwiselevelreportCustomBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ClassWiseDetailAdapter.ViewHolder, position: Int) {
        val item = list[position]
        Log.e("TAG", "onBindViewHolder::::::classActivityadapter:::::$item")
        holder.bind(item)
    }

    override fun getItemCount(): Int {
        return list.size
    }
}
