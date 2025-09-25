package com.VKANVSolutionsPrivatedLimited.FefdyTeachers

import android.R
import android.content.Context
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.recyclerview.widget.LinearLayoutManager
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.ClassTeacher
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.Section
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.SubjectTeacher
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.databinding.ActivityStudentlistBinding

class StudentListActivity : AppCompatActivity()  ,OnStudentData, OnTopicClick {

    lateinit var activityCreditsBinding: ActivityStudentlistBinding
    private val  TAG = "StudentListActivity"

    lateinit var classTeacherList: List<ClassTeacher>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        activityCreditsBinding = ActivityStudentlistBinding.inflate(layoutInflater)
        setContentView(activityCreditsBinding.root)

        classTeacherList = intent.getParcelableArrayListExtra<ClassTeacher>("classteacherlist") ?: listOf()
        Log.e(TAG, "onCreate::::::::::listclas:::::$classTeacherList")

        setupSpinners(this)


        activityCreditsBinding.backicon.setOnClickListener {
            onBackPressed()
        }

        activityCreditsBinding.sumbitBtn.setOnClickListener {

            val standard = activityCreditsBinding.studentliststandard.selectedItem as String
            val section = activityCreditsBinding.studentlistsection.selectedItem as String

            Log.e(TAG, "onCreate:::::$standard $section")
        }


        val studentNames = listOf(
            StudentItem.Name("Akash", "1"),
            StudentItem.Name("Balaji" ,"2"),
            StudentItem.Name("Yaswanth","3"),
            StudentItem.Name("Kavin","4"),

            StudentItem.Name("Akash","5"),
            StudentItem.Name("Balaji","6"),
            StudentItem.Name("Yaswanth","7"),
            StudentItem.Name("Kavin","8"),

            StudentItem.Name("Akash","9"),
            StudentItem.Name("Balaji","10"),
            StudentItem.Name("Yaswanth","11"),
            StudentItem.Name("Kavin","12"),

            StudentItem.Name("Akash","13"),
            StudentItem.Name("Balaji","14"),
            StudentItem.Name("Yaswanth","15"),
            StudentItem.Name("Kavin","16")
        )



        val studentListAdapter = StudentListAdapter(this, studentNames, this, this)
        activityCreditsBinding.studentlist.layoutManager = LinearLayoutManager(this,LinearLayoutManager.VERTICAL,false)
        activityCreditsBinding.studentlist.adapter = studentListAdapter

    }

    override fun onBackPressed() {
        super.onBackPressed()
        // Handle any additional back press logic here if needed
    }

    private fun setupSpinners(context: Context) {
        setupClassSpinner(context, classTeacherList)
    }


    private fun setupClassSpinner(context: Context, classDetails: List<ClassTeacher>) {
        val classNames =
            classDetails.map { it.standard }.toMutableList().apply { add(0, "Standard") }

        val classAdapter = ArrayAdapter(context, R.layout.simple_spinner_item, classNames)
        classAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        activityCreditsBinding.studentliststandard.adapter = classAdapter

        activityCreditsBinding.studentliststandard.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    if (position > 0) { // Skip the first item ("Class")
                        val selectedClass = classDetails[position - 1]
                        setupSectionSpinner(context, selectedClass.sections)
                    } else {
                        // Reset section and subject spinners if "Class" is selected
                        setupSectionSpinner(context, emptyList())
                    }
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {
                    // Do nothing
                }
            }
    }

    private fun setupSectionSpinner(context: Context, sections: List<String>) {
        val sectionAdapter = ArrayAdapter(context, android.R.layout.simple_spinner_item, sections.toMutableList().apply { add(0, "Section") })
        sectionAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        activityCreditsBinding.studentlistsection.adapter = sectionAdapter
    }




    /*
        private fun setupSectionSpinner(context: Context, sections: List<String>) {
            val sectionNames = sections.map { it.section }.toMutableList().apply { add(0, "Section") }

            val sectionAdapter =
                ArrayAdapter(context, R.layout.simple_spinner_item, sectionNames)
            sectionAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            activityCreditsBinding.studentlistsection.adapter = sectionAdapter

            activityCreditsBinding.studentlistsection.onItemSelectedListener =
                object : AdapterView.OnItemSelectedListener {
                    override fun onItemSelected(
                        parent: AdapterView<*>?,
                        view: View?,
                        position: Int,
                        id: Long
                    ) {
                        if (position > 0) { // Skip the first item ("Section")

                        } else {

                        }
                    }

                    override fun onNothingSelected(parent: AdapterView<*>?) {
                        // Do nothing
                    }
                }
        }
    */

    override fun onStudentDataClick(studentItem: StudentItem.Name) {

        Log.e(TAG, "onStudentDataClick:::::::::::::$studentItem")

        val intent = Intent(this@StudentListActivity, ReportsEntryActivity::class.java )
        intent.putExtra(Constants.STUDENT_DATA, studentItem)
        startActivity(intent)

    }



    override fun onTopicClick(topicdata: StudentItem.Topic) {
        Log.e(TAG, "onTopicClick::::::::::::$topicdata")

    }

}