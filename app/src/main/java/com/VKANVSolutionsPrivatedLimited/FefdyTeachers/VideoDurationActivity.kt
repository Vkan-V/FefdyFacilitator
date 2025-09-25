package com.VKANVSolutionsPrivatedLimited.FefdyTeachers


import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.ClassTeacher
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.ReportsListModel
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.Section
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.Student
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.SubjectTeacher
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.databinding.ActivityVideoDurationBinding

import java.io.IOException

class VideoDurationActivity : BaseActivity() ,AlertDialogHelper.ClickListener {

    lateinit var activityVideoDurationBinding: ActivityVideoDurationBinding
    val TAG = "VideoDurationActivity"
    private lateinit var viewModel: MainViewModel
    lateinit var classTeacherList: List<ClassTeacher>
    lateinit var subjectTeacherList: List<SubjectTeacher>
    private val selectedStudentsList = mutableListOf<Student>()

    private var selectedStudentId = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        activityVideoDurationBinding = ActivityVideoDurationBinding.inflate(layoutInflater)
        setContentView(activityVideoDurationBinding.root)
        viewModel = createViewModel()
        applyInsetsToAppBar( activityVideoDurationBinding.appBarLayout)




        classTeacherList = intent.getParcelableArrayListExtra<ClassTeacher>("classteacherlist") ?: listOf()
        Log.e(TAG, "onCreate::::::::::listclas:::::$classTeacherList")

       subjectTeacherList = intent.getParcelableArrayListExtra<SubjectTeacher>("subjectteacherlist") ?: listOf()
        Log.e(TAG, "onCreate::::::subjectTeacherList::$subjectTeacherList")

        setupSpinners(this)

        activityVideoDurationBinding.backicon.setOnClickListener {
            finish()
        }

        activityVideoDurationBinding.submitTV.setOnClickListener {
            val selectedStandard = activityVideoDurationBinding.customSpinnerstandard.selectedItem as String
            val selectedSection = activityVideoDurationBinding.customSpinnersection.selectedItem as String
            val selectedSubject = activityVideoDurationBinding.customSpinnersubject.selectedItem as String

            Log.e(TAG, "onCreate::::::::::11111::$selectedStandard")
            Log.e(TAG, "onCreate::::::::::11111::$selectedSection")
            Log.e(TAG, "onCreate::::::::::11111::$selectedSubject")
            Log.e(TAG, "onCreate::::::::::11111::$selectedStudentId")


            if (selectedStandard == "Standard") {
                Toast.makeText(this, "Please choose standard", Toast.LENGTH_SHORT).show()
            } else if (selectedSection == "Section") {
                Toast.makeText(this, "Please choose section", Toast.LENGTH_SHORT).show()
            } else if (selectedSubject == "Subject") {
                Toast.makeText(this, "Please choose subject", Toast.LENGTH_SHORT).show()
            } else if (selectedStudentId.isNullOrEmpty()) {
                Toast.makeText(this, "There are no students selected for getting video tracking activities!", Toast.LENGTH_SHORT).show()
            }else {
                if (isNetworkAvailable()){
                    videoTrackingApi(selectedStandard,selectedSubject,selectedStudentId)
                }else{
                    Toast.makeText(this, Constants.NETWORKERROR, Toast.LENGTH_SHORT).show()
                }

            }

        }

    }

    private fun setupSpinners(context: Context) {
        setupClassSpinner(context, subjectTeacherList)
    }


    private fun setupClassSpinner(context: Context, classDetails: List<SubjectTeacher>) {
        val classNames =
            classDetails.map { it.standard }.toMutableList().apply { add(0, "Standard") }

        setupStudentsSpinner(this, emptyList())

        val classAdapter = ArrayAdapter(context, android.R.layout.simple_spinner_item, classNames)
        classAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        activityVideoDurationBinding.customSpinnerstandard.adapter = classAdapter

        activityVideoDurationBinding.customSpinnerstandard.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    if (position > 0) {
                        val selectedClass = classDetails[position - 1]
                        setupSectionSpinner(context, selectedClass.sections)
                    } else {

                        setupSectionSpinner(context, emptyList())

                    }
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {

                }
            }
    }



    private fun setupSectionSpinner(context: Context, sections: List<Section>) {
        val sectionNames = sections.map { it.section }.toMutableList().apply { add(0, "Section") }

        val sectionAdapter =
            ArrayAdapter(context, android.R.layout.simple_spinner_item, sectionNames)
        sectionAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        activityVideoDurationBinding.customSpinnersection.adapter = sectionAdapter

        activityVideoDurationBinding.customSpinnersection.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    if (position > 0) {
                        val selectedSection = sections[position - 1]
                        setupSubjectSpinner(context, selectedSection.subject)

                        val choosedClass = activityVideoDurationBinding.customSpinnerstandard.selectedItem as String
                        val choosedSection = activityVideoDurationBinding.customSpinnersection.selectedItem as String

                        if (choosedClass != "Standard" && choosedSection != "Section") {
                            studentList(choosedClass, choosedSection, GetSet.getAccessToken())
                        }

                    } else {
                        setupSubjectSpinner(context, emptyList())
                    }
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {
                }
            }
    }

    private fun setupSubjectSpinner(context: Context, subjects: List<String>) {


        val subjectAdapter = ArrayAdapter(
            context,
            android.R.layout.simple_spinner_item,
            subjects.toMutableList().apply { add(0, "Subject") })
        subjectAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        activityVideoDurationBinding.customSpinnersubject.adapter = subjectAdapter
    }


    private fun studentList(standard: String, section: String, accesstoken: String) {

        selectedStudentsList.clear()
        AlertDialogHelper.showAlertDialog(this)

        viewModel.studentList(standard, section, accesstoken)
            .observe(this, Observer { response ->
                if (response != null) {
                    if (response.status == "error") {

                        AlertDialogHelper.dismissAlertDialog()
                        AlertDialogHelper.showCustomAlertDialog(
                            this@VideoDurationActivity,
                            "Your account has used on another mobile, So we can't able to continue!",
                            this@VideoDurationActivity,
                            "", "Logout"
                        )

                    } else if (response.status == "false") {
                        AlertDialogHelper.dismissAlertDialog()
                        Toast.makeText(this, "False data", Toast.LENGTH_SHORT).show()
                    } else {

                        AlertDialogHelper.dismissAlertDialog()
                        if (response.studentlist.isEmpty()) {
                            setupStudentsSpinner(this, listOf())
                        } else {
                            setupStudentsSpinner(this, response.studentlist)
                        }
                    }
                } else {
                    AlertDialogHelper.dismissAlertDialog()
                    Toast.makeText(this, "No response from server", Toast.LENGTH_SHORT).show()
                }


            })
    }




    private fun setupStudentsSpinner(context: Context, students: List<Student>) {
        val studentListWithPlaceholder = mutableListOf<Student>().apply {
            add(Student(-1, "Select Student", "", ""))
            addAll(students)
        }
        val studentAdapter = ArrayAdapter(
            context,
            android.R.layout.simple_spinner_item,
            studentListWithPlaceholder.map { it.name }
        )

        studentAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        activityVideoDurationBinding.customSpinnerstudent.adapter = studentAdapter

        activityVideoDurationBinding.customSpinnerstudent.onItemSelectedListener = object :AdapterView.OnItemSelectedListener{
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {

                if (position > 0) {
                    val selectedClass = students[position - 1]
                    selectedStudentId = selectedClass.id.toString()
                } else {
                    selectedStudentId = ""
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {

            }

        }
    }


    fun videoTrackingApi(standard :String, subject :String, studentId :String) {

        AlertDialogHelper.showAlertDialog(this)

        try {
            if (!GetSet.getAccessToken().isNullOrEmpty()) {

                viewModel.videoTracking(GetSet.getAccessToken(), standard,subject,studentId ).observe(this, Observer { response ->

                    if (response != null) {

                        when (response.status) {
                            "error" -> {
                                AlertDialogHelper.dismissAlertDialog()
                                AlertDialogHelper.showCustomAlertDialog(
                                    this@VideoDurationActivity,
                                    "Your account has been used on another mobile, so we can't continue!",
                                    this@VideoDurationActivity,
                                    "", "Logout"
                                )
                            }
                            "false" -> {
                                AlertDialogHelper.dismissAlertDialog()
                            }
                            else -> {
                                AlertDialogHelper.dismissAlertDialog()

                                val videoDurationAdapter = VideoDurationAdapter(response.chapters)
                                activityVideoDurationBinding.videoactivityDetails.layoutManager = LinearLayoutManager(this,LinearLayoutManager.VERTICAL,false)
                                activityVideoDurationBinding.videoactivityDetails.adapter = videoDurationAdapter


                            }
                        }
                    } else {
                        AlertDialogHelper.dismissAlertDialog()
                        Toast.makeText(this, "No response from server", Toast.LENGTH_SHORT).show()
                    }
                })
            } else {
                AlertDialogHelper.dismissAlertDialog()
                Toast.makeText(this, "User ID or Access Token is missing", Toast.LENGTH_SHORT).show()
            }

        } catch (e: NullPointerException) {

            Log.e(TAG, "videoTrackingApi::NullPointerException occurred", e)
            AlertDialogHelper.dismissAlertDialog()
            Toast.makeText(this, "Unexpected error occurred. Please try again.", Toast.LENGTH_SHORT).show()

        } catch (e: NoSuchElementException) {
            // Handle NoSuchElementException
            Log.e(TAG, "videoTrackingApi: NoSuchElementException occurred", e)
            AlertDialogHelper.dismissAlertDialog()
            Toast.makeText(this, "Required element not found. Please try again.", Toast.LENGTH_SHORT).show()

        } catch (e: IOException) {
            // Handle network-related issues (e.g., no internet connection)
            Log.e(TAG, "videoTrackingApi: IOException occurred", e)
            AlertDialogHelper.dismissAlertDialog()
            Toast.makeText(this, "Network error. Please check your internet connection.", Toast.LENGTH_SHORT).show()

        } catch (e: Exception) {
            // Handle any other unexpected exceptions
            Log.e(TAG, "videoTrackingApi: Exception occurred", e)
            AlertDialogHelper.dismissAlertDialog()
            Toast.makeText(this, "An error occurred. Please try again.", Toast.LENGTH_SHORT).show()
        }
    }

    override fun iscontinue(choose: Boolean) {
        ClearData.clearSessionAndNavigateToLogin(this,Constants.LoggedOut)
    }


}