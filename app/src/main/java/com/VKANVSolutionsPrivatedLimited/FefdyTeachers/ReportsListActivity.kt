package com.VKANVSolutionsPrivatedLimited.FefdyTeachers

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import androidx.recyclerview.widget.LinearLayoutManager
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.ReportsListModel
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.databinding.ActivityReportsListBinding

class ReportsListActivity : AppCompatActivity() {

    lateinit var  reportsListBinding: ActivityReportsListBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        reportsListBinding = ActivityReportsListBinding.inflate(layoutInflater)
        setContentView(reportsListBinding.root)

        val studentName =  intent.getStringExtra(Constants.STUDENT_NAME)
        Log.e("TAG", "onCreate:::::::$studentName")

        reportsListBinding.studentname.text = studentName?:""


        reportsListBinding.backicon.setOnClickListener {
            onBackPressed()
        }



        val list = listOf<ReportsListModel>(

            ReportsListModel("C.11 Shows a liking for and understanding of nutritious food and does not waste food","Beginner", "Advanced"),
            ReportsListModel("C.11 Shows a liking for and understanding of nutritious food and does not waste food","Beginner", "Advanced"),
            ReportsListModel("C.11 Shows a liking for and understanding of nutritious food and does not waste food","Beginner", "Advanced"),
            ReportsListModel("C.11 Shows a liking for and understanding of nutritious food and does not waste food","Beginner", "Advanced"),
            ReportsListModel("C.11 Shows a liking for and understanding of nutritious food and does not waste food","Beginner", "Advanced"),
            ReportsListModel("C.11 Shows a liking for and understanding of nutritious food and does not waste food","Beginner", "Advanced"),
            ReportsListModel("C.11 Shows a liking for and understanding of nutritious food and does not waste food","Beginner", "Advanced"),
            ReportsListModel("C.11 Shows a liking for and understanding of nutritious food and does not waste food","Beginner", "Advanced"),
            ReportsListModel("C.11 Shows a liking for and understanding of nutritious food and does not waste food","Beginner", "Advanced"),
            ReportsListModel("C.11 Shows a liking for and understanding of nutritious food and does not waste food","Beginner", "Advanced"),
            ReportsListModel("C.11 Shows a liking for and understanding of nutritious food and does not waste food","Beginner", "Advanced"),
            ReportsListModel("C.11 Shows a liking for and understanding of nutritious food and does not waste food","Beginner", "Advanced"),
            ReportsListModel("C.11 Shows a liking for and understanding of nutritious food and does not waste food","Beginner", "Advanced")
        )

        val reportsListAdapter = ReportsListAdapter(list)
        reportsListBinding.reportsList.layoutManager = LinearLayoutManager(this,LinearLayoutManager.VERTICAL,false)
        reportsListBinding.reportsList.adapter = reportsListAdapter
    }



    override fun onBackPressed() {
        super.onBackPressed()
        // Handle any additional back press logic here if needed
    }





}