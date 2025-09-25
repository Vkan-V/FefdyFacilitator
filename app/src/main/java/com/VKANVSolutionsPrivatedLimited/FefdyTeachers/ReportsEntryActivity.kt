package com.VKANVSolutionsPrivatedLimited.FefdyTeachers

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.databinding.ActivityReportsEntryBinding

class ReportsEntryActivity : AppCompatActivity() {

    lateinit var activityReportsEntryBinding: ActivityReportsEntryBinding

    private var studentData: StudentItem.Name? = null
    var studentId = ""
    private val  TAG = "ReportsEntryActivity"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        activityReportsEntryBinding = ActivityReportsEntryBinding.inflate(layoutInflater)
        setContentView(activityReportsEntryBinding.root)

        studentData = intent.getSerializableExtra(Constants.STUDENT_DATA) as? StudentItem.Name
        Log.e("TAG", "onCreate:::::intentReportsActivity$studentData")

        if (studentData != null) {
            studentId = studentData?.studentid.toString()
            activityReportsEntryBinding.studentname.text =
                "Student name: " + studentData?.studentName ?: ""
        }

        activityReportsEntryBinding.backicon.setOnClickListener {
            onBackPressed()
        }

        activityReportsEntryBinding.getreports.setOnClickListener {
            val intent = Intent(this, ReportsListActivity::class.java)
            intent.putExtra(Constants.STUDENT_NAME, studentData?.studentName)
            startActivity(intent)
        }

        activityReportsEntryBinding.termoneentry.setOnClickListener {
            val intent = Intent(this, ReportsActivity::class.java)
            intent.putExtra(Constants.STUDENT_DATA, studentData)
            Log.e(TAG, "onCreate:::::123"+ studentData )
            startActivity(intent)
        }

    }

    override fun onBackPressed() {
        super.onBackPressed()
        // Handle any additional back press logic here if needed
    }
}