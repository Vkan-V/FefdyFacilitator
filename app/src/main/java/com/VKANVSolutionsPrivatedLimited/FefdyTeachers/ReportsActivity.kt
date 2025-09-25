package com.VKANVSolutionsPrivatedLimited.FefdyTeachers

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import androidx.recyclerview.widget.LinearLayoutManager
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.databinding.ActivityReportsBinding

class ReportsActivity : BaseActivity(), OnStudentData, OnTopicClick {

    lateinit var activityReportsBinding: ActivityReportsBinding
    private val TAG = "ReportsActivity"
    var studentId = ""
    private var studentData: StudentItem.Name? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        activityReportsBinding = ActivityReportsBinding.inflate(layoutInflater)
        setContentView(activityReportsBinding.root)
        applyInsetsToAppBar( activityReportsBinding.appBarLayout)



        studentData = intent.getSerializableExtra(Constants.STUDENT_DATA) as? StudentItem.Name
        Log.e(TAG, "onCreate::::::studentData::$studentData")

        if (studentData != null) {
            studentId = studentData?.studentid.toString()
            activityReportsBinding.studentname.text =
                "Student name: " + studentData?.studentName ?: ""
        }



        activityReportsBinding.backicon.setOnClickListener {
            onBackPressed()
        }

/*
        activityReportsBinding.getreports.setOnClickListener {

            val intent = Intent(this@ReportsActivity, ReportsListActivity::class.java)
            intent.putExtra(Constants.STUDENT_NAME, studentData?.studentName)
            startActivity(intent)
        }
*/


        val list = listOf(
            StudentItem.Topic("CG1 - Children develop habit that keep them healthy and safe", "1"),
            StudentItem.Topic("CG2 - Children develop sharpness in sensorial perceptions", "2"),
            StudentItem.Topic("CG3 - Children develop a fit and flexible body", "3"),
            StudentItem.Topic("CG4 - Children develop emotional intelligence", "4"),
            StudentItem.Topic("CG5 - Children develop emotional intelligence", "5"),
            StudentItem.Topic("CG6 - Children develop emotional intelligence", "6"),
            StudentItem.Topic("CG7 - Children develop emotional intelligence", "7"),
        )


        val cglistAdapter = StudentListAdapter(this, list, this, this)
        activityReportsBinding.cglist.layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
        activityReportsBinding.cglist.adapter = cglistAdapter


    }


    override fun onBackPressed() {
        super.onBackPressed()
        // Handle any additional back press logic here if needed
    }

    override fun onStudentDataClick(studentItem: StudentItem.Name) {

        Log.e(TAG, "onStudentDataClick::::::::$studentItem")
    }

    override fun onTopicClick(topicdata: StudentItem.Topic) {

        Log.e(TAG, "onTopicClick:::::::::$topicdata")

        val intent = Intent(this, ReportsDetailActivity::class.java)
        intent.putExtra(Constants.STUDENT_DATA, studentData)
        intent.putExtra(Constants.TOPIC_DATA, topicdata)
        startActivity(intent)


    }


}