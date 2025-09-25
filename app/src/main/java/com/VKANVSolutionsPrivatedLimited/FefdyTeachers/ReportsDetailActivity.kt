package com.VKANVSolutionsPrivatedLimited.FefdyTeachers

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import androidx.recyclerview.widget.LinearLayoutManager
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.ReportDetailModel
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.databinding.ActivityReportsDetailBinding

class ReportsDetailActivity : AppCompatActivity() {

    lateinit var activityReportsDetailBinding: ActivityReportsDetailBinding
    private val  TAG = "ReportsDetailActivity"
    private var studentData : StudentItem.Name? = null
    private var topicData : StudentItem.Topic? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        activityReportsDetailBinding = ActivityReportsDetailBinding.inflate(layoutInflater)
        setContentView(activityReportsDetailBinding.root)

        studentData = intent.getSerializableExtra(Constants.STUDENT_DATA) as? StudentItem.Name
        topicData = intent.getSerializableExtra(Constants.TOPIC_DATA) as? StudentItem.Topic

        Log.e(TAG, "onCreate::::studentItem::$studentData")
        Log.e(TAG, "onCreate::::topicData::$topicData")

        InitializeUI(topicData,studentData)

        val list :List<ReportDetailModel> = listOf(
            ReportDetailModel("C.11 Shows a liking for and understanding of nutritious food and does not waste food", "Beginner","1"),
            ReportDetailModel("C.11 Shows a liking for and understanding of nutritious food and does not waste food", "Intermediate","1"),
            ReportDetailModel("C.11 Shows a liking for and understanding of nutritious food and does not waste food", "Beginner","1"),
            ReportDetailModel("C.11 Shows a liking for and understanding of nutritious food and does not waste food", "Advanced","1"),
            ReportDetailModel("C.11 Shows a liking for and understanding of nutritious food and does not waste food", "Beginner","1"),
            ReportDetailModel("C.11 Shows a liking for and understanding of nutritious food and does not waste food", "Intermediate","1"),
            ReportDetailModel("C.11 Shows a liking for and understanding of nutritious food and does not waste food", "Advanced","1")
        )


        val reportsDetailAdapter = ReportsDetailAdapter(list)
        activityReportsDetailBinding.subtopicRecyclerview.layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL,false)
        activityReportsDetailBinding.subtopicRecyclerview.adapter = reportsDetailAdapter


        activityReportsDetailBinding.backicon.setOnClickListener {
            onBackPressed()
        }

        activityReportsDetailBinding.submit.setOnClickListener {
            // Get the changed items from the adapter
            val changedItems = reportsDetailAdapter.getChangedItems()

            Log.e(TAG, "onCreate::::::12$changedItems")

            // Check if there are any changes

            if (changedItems.isNotEmpty()) {
                // Perform the API call with the changed items
                //sendUpdatedDataToServer(changedItems)
            } else {
                // No changes made, you can either show a message or handle it differently
                Log.d(TAG, "No changes made by the user.")
            }

            /*finish()*/
        }





    }


    override fun onBackPressed() {
        super.onBackPressed()
        // Handle any additional back press logic here if needed
    }

    private fun InitializeUI(topicData: StudentItem.Topic?, studentItem: StudentItem.Name?) {

        activityReportsDetailBinding.studentname.text  = "Student name: " + studentItem?.studentName ?: ""
        activityReportsDetailBinding.topicname.text  = topicData?.topicName ?:""
    }

}