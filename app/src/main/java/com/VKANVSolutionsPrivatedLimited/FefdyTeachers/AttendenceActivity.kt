package com.VKANVSolutionsPrivatedLimited.FefdyTeachers

import android.R
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.FrameLayout
import android.widget.Toast
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.AttendenceEntryRequest
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.ClassTeacher
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.Student
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.StudentAttendance
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.Studentlist
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.databinding.ActivityAttendenceBinding
import com.google.android.material.datepicker.CalendarConstraints
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.gson.Gson
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AttendenceActivity : BaseActivity() ,AlertDialogHelper.ClickListener {

    lateinit var activityAttendenceBinding: ActivityAttendenceBinding
    lateinit var classTeacherList: List<ClassTeacher>
    val TAG = "AttendenceActivity"
    private lateinit var viewModel: MainViewModel
     var studentList = mutableListOf<Studentlist>()
    lateinit var attendenceAdapter : AttendenceAdapter
    var selectedStandard :  String =""
    var selectedSection :  String =""
    var selectedDate :  String =""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        activityAttendenceBinding = ActivityAttendenceBinding.inflate(layoutInflater)
        setContentView(activityAttendenceBinding.root)
        applyInsetsToAppBar( activityAttendenceBinding.appBarLayout)


        viewModel = createViewModel()

        classTeacherList = intent.getParcelableArrayListExtra<ClassTeacher>("classteacherlist") ?: listOf()
        setupSpinners(this)


        activityAttendenceBinding.dateLay.setOnClickListener {
            showDatePicker { date -> activityAttendenceBinding.dateTV.text = date }
        }



        activityAttendenceBinding.attendencereport.setOnClickListener {
            val intent = Intent(this@AttendenceActivity, AttendenceReportActivity::class.java)
            intent.putParcelableArrayListExtra("classteacherlist", ArrayList(classTeacherList))
            startActivity(intent)
        }


        activityAttendenceBinding.getStudents.setOnClickListener {
             selectedStandard = activityAttendenceBinding.standardspinner.selectedItem.toString()
             selectedSection = activityAttendenceBinding.sectionspinner.selectedItem.toString()
             selectedDate  = activityAttendenceBinding.dateTV.text.toString()

            if (selectedStandard == "Standard") {
                Toast.makeText(this, "Please choose standard", Toast.LENGTH_SHORT).show()
            } else if (selectedSection == "Section") {
                Toast.makeText(this, "Please choose section", Toast.LENGTH_SHORT).show()
            } else if (selectedDate.isNullOrEmpty()) {
                Toast.makeText(this, "Please choose date", Toast.LENGTH_SHORT).show()
            }else {
                studentList(selectedStandard,selectedSection,GetSet.getAccessToken(),selectedDate)
            }
        }


        activityAttendenceBinding.submitReport.setOnClickListener {
            val selectedList = attendenceAdapter.getAttendanceList()
            val selectedDate = activityAttendenceBinding.dateTV.text.toString()
            val selectedStandard = activityAttendenceBinding.standardspinner.selectedItem.toString()
            val selectedSection = activityAttendenceBinding.sectionspinner.selectedItem.toString()



            if (selectedStandard == "Standard") {
                Toast.makeText(this, "Please choose standard", Toast.LENGTH_SHORT).show()
            } else if (selectedSection == "Section") {
                Toast.makeText(this, "Please choose section", Toast.LENGTH_SHORT).show()
            } else if (selectedDate.isNullOrEmpty()) {
                Toast.makeText(this, "Please choose date", Toast.LENGTH_SHORT).show()
            }else {

                val attendenceEntryRequest = AttendenceEntryRequest(GetSet.getAccessToken(),selectedStandard,selectedSection,selectedList, selectedDate)

                attendenceEntryRequestAPI(attendenceEntryRequest)
            }

        }

        activityAttendenceBinding.backicon.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

    }



    private fun showDatePicker(onDateSelected: (String) -> Unit) {
        val constraintsBuilder = CalendarConstraints.Builder()
            .setValidator(ClassWiseActivity.DateValidatorAnyDate())

        val datePicker = MaterialDatePicker.Builder.datePicker()
            .setTitleText("Select Date")
            .setCalendarConstraints(constraintsBuilder.build())
            .build()

        datePicker.show(supportFragmentManager, datePicker.toString())

        datePicker.addOnPositiveButtonClickListener {
            val dateFormat = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
            val date = dateFormat.format(Date(it))
            onDateSelected(date)
        }
    }


    private fun setupSpinners(context: Context) {
        val classDetails = classTeacherList
        setupStandardSpinner(context, classDetails)
    }

    private fun setupStandardSpinner(context: Context, classDetails: List<ClassTeacher>) {
        val classNames = classDetails.map { it.standard }.toMutableList().apply { add(0, "Standard") }

        val classAdapter = ArrayAdapter(context, R.layout.simple_spinner_item, classNames)
        classAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        activityAttendenceBinding.standardspinner.adapter = classAdapter

        activityAttendenceBinding.standardspinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {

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

    private fun setupSectionSpinner(context: Context, sections: List<String>) {
        val sectionAdapter = ArrayAdapter(context, R.layout.simple_spinner_item, sections.toMutableList().apply { add(0, "Section") })
        sectionAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        activityAttendenceBinding.sectionspinner.adapter = sectionAdapter
    }


    private fun studentList(standard: String, section: String, accesstoken: String ,date :String) {
        AlertDialogHelper.showAlertDialog(this)

        Log.e(TAG, "studentList::::::::1111$accesstoken")
        Log.e(TAG, "studentList::::::::1111$standard")
        Log.e(TAG, "studentList::::::::1111$section")
        Log.e(TAG, "studentList::::::::1111$date")


        try {
            viewModel.getStudentAttendanceList(accesstoken, standard, section  ,date )
                .observe(this, Observer { response ->
                    try {
                        if (response != null) {
                            Log.e("TAG", "onCreate::::::::studentList::response:::$response")

                            when (response.status) {
                                "error" -> {
                                    AlertDialogHelper.dismissAlertDialog()
                                    AlertDialogHelper.showCustomAlertDialog(
                                        this@AttendenceActivity,
                                        "Your account has been used on another mobile, so we can't continue!",
                                        this@AttendenceActivity,
                                        "", "Logout"
                                    )
                                }
                                "false" -> {
                                    AlertDialogHelper.dismissAlertDialog()
                                    Toast.makeText(this, "Invalid data received!", Toast.LENGTH_SHORT).show()
                                }
                                else -> {
                                    AlertDialogHelper.dismissAlertDialog()
                                    Log.e(TAG, "studentList::::::1212:::::")

                                    if (!response.studentlist.isNullOrEmpty()) {
                                        Log.e(TAG, "studentList::::::11111111::::::::")

                                        studentList = response.studentlist.toMutableList()
                                        initializeAdapter(studentList)

                                    } else {
                                        Toast.makeText(this, "No students available!", Toast.LENGTH_SHORT).show()
                                        initializeAdapter(mutableListOf())


                                    }
                                }
                            }
                        } else {
                            throw NullPointerException("Response is null")
                        }
                    } catch (e: Exception) {
                        AlertDialogHelper.dismissAlertDialog()
                        Log.e(TAG, "Error processing student list: ${e.message}", e)
                        Toast.makeText(this, "Error processing student list!", Toast.LENGTH_SHORT).show()
                    }
                })
        } catch (e: Exception) {
            AlertDialogHelper.dismissAlertDialog()
            Log.e(TAG, "API call failed: ${e.message}", e)
            Toast.makeText(this, "Failed to fetch student list!", Toast.LENGTH_SHORT).show()
        }
    }




    private fun attendenceEntryRequestAPI(attendenceEntryRequest: AttendenceEntryRequest) {

        Log.e(TAG, "attendenceEntryRequestAPI:::::::11:::::::$attendenceEntryRequest")
        AlertDialogHelper.showAlertDialog(this)

        try {
            viewModel.attendenceEntry(attendenceEntryRequest)
                .observe(this, Observer { response ->
                    try {
                        if (response != null) {
                            Log.e("TAG", "onCreate::::::::attendenceEntryApi::response:::$response")

                            when (response.get("status")) {
                                "error" -> {
                                    AlertDialogHelper.dismissAlertDialog()
                                    AlertDialogHelper.showCustomAlertDialog(
                                        this@AttendenceActivity,
                                        "Your account has been used on another mobile, so we can't continue!",
                                        this@AttendenceActivity,
                                        "", "Logout"
                                    )
                                }
                                "false" -> {
                                    AlertDialogHelper.dismissAlertDialog()
                                    Toast.makeText(this, "Invalid data received!", Toast.LENGTH_SHORT).show()
                                }
                                else -> {
                                    AlertDialogHelper.dismissAlertDialog()
                                    Log.e(TAG, "attendenceEntryApi::::::1212:::::")

                                   activityAttendenceBinding.lottieOverlay.visibility = View.VISIBLE
                                    Handler(Looper.getMainLooper()).postDelayed({
                                        activityAttendenceBinding.lottieOverlay.visibility = View.GONE
                                        Toast.makeText(this, "Attendance Registered Successfully!", Toast.LENGTH_SHORT).show()
                                        finish()
                                    }, 5000)

                                }
                            }
                        } else {
                            throw NullPointerException("Response is null")
                        }
                    } catch (e: Exception) {
                        AlertDialogHelper.dismissAlertDialog()
                        Log.e(TAG, "Error processing attendenceEntryApi::::: ${e.message}", e)
                        Toast.makeText(this, "Error processing attendenceEntryApi::", Toast.LENGTH_SHORT).show()
                    }
                })
        } catch (e: Exception) {
            AlertDialogHelper.dismissAlertDialog()
            Log.e(TAG, "API call failed: ${e.message}", e)
            Toast.makeText(this, "Failed to fetch attendenceEntryApi::!", Toast.LENGTH_SHORT).show()
        }
    }

    fun initializeAdapter(studentList :MutableList<Studentlist>){
        if (studentList.isNullOrEmpty()){
            attendenceAdapter = AttendenceAdapter(mutableListOf())
            activityAttendenceBinding.attendenceentry.layoutManager = LinearLayoutManager(this)
            activityAttendenceBinding.attendenceentry.adapter = attendenceAdapter
            activityAttendenceBinding.submitReport.visibility = View.GONE
        } else{
            attendenceAdapter = AttendenceAdapter(studentList)
            activityAttendenceBinding.attendenceentry.layoutManager = LinearLayoutManager(this)
            activityAttendenceBinding.attendenceentry.adapter = attendenceAdapter
            activityAttendenceBinding.submitReport.visibility = View.VISIBLE
        }
    }

    override fun iscontinue(choose: Boolean) {
        ClearData.clearSessionAndNavigateToLogin(this,Constants.LoggedOut)
    }


}