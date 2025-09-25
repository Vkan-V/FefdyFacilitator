package com.VKANVSolutionsPrivatedLimited.FefdyTeachers

import android.content.Context
import android.content.Intent
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.databinding.CustomStandardBinding




/*class StudentListAdapter(private val context: Context, val imgurl:List<String>):RecyclerView.Adapter<StudentListAdapter.ViewHolder>() {


    inner class ViewHolder(val binding:CustomStandardBinding) :RecyclerView.ViewHolder(binding.root) {


        fun bind(urllist:String){
            binding.studentlist!!.text = urllist
        }



    }


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StudentListAdapter.ViewHolder {
        val binding = CustomStandardBinding.inflate(LayoutInflater.from(parent.context),parent,false)
        return ViewHolder(binding)
    }


    override fun onBindViewHolder(holder: StudentListAdapter.ViewHolder, position: Int) {
        val imageurl = imgurl[position]
        Log.e("TAG", "onBindViewHolder:::::::::::$imageurl")
        holder.bind(imageurl)


    }


    override fun getItemCount(): Int {
        return imgurl.size
    }


}*/


interface OnStudentData{
    fun onStudentDataClick (studentItem: StudentItem.Name)
}

interface OnTopicClick{
    fun onTopicClick (topicdata : StudentItem.Topic)
}

class StudentListAdapter(
    private val context: Context,
    private val items: List<StudentItem>, val onTopicClick: OnTopicClick, val onStudentData: OnStudentData
) : RecyclerView.Adapter<StudentListAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: CustomStandardBinding) : RecyclerView.ViewHolder(binding.root) {

        // Binding function to handle different data types
        fun bind(item: StudentItem) {
            when (item) {
                is StudentItem.Name -> {
                    binding.studentlistreport!!.text = item.studentName?:""

                    binding.studentlistreport.setOnClickListener {

                        onStudentData.onStudentDataClick(item)

                    }
                }
                is StudentItem.Topic -> {
                    Log.e("TAG", "bind::::::22222$item")

                    binding.studentlistreport!!.text = item.topicName?:""

                    binding.studentlistreport.setOnClickListener {
                        Log.e("TAG", "bind::::::::click" )

                        onTopicClick.onTopicClick(item)

                    }




                }

                else -> {


                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = CustomStandardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        Log.e("TAG", "onBindViewHolder::::::::::: ${item}")
        holder.bind(item)
    }

    override fun getItemCount(): Int = items.size
}

