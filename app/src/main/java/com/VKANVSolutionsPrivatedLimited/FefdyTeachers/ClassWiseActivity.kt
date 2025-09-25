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
import android.widget.Spinner
import android.widget.Toast
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.ClassTeacher
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.SubjectTeacher
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.databinding.ActivityReportBinding
import com.google.android.material.datepicker.CalendarConstraints
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.gson.Gson
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class ClassWiseActivity : BaseActivity() ,OnSelectedDataListener, AlertDialogHelper.ClickListener{

    lateinit var activityReportBinding: ActivityReportBinding

    private lateinit var viewModel: MainViewModel

    lateinit var classTeacherList: List<ClassTeacher>

    private var TAG  = "ClassWiseActivity"


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        activityReportBinding = ActivityReportBinding.inflate(layoutInflater)
        setContentView(activityReportBinding.root)
        applyInsetsToAppBar( activityReportBinding.appBarLayout)


        classTeacherList = intent.getParcelableArrayListExtra<ClassTeacher>("classteacherlist") ?: listOf()
        Log.e(TAG, "onCreate::::::::::list$classTeacherList")


        setupSpinners(this)

        viewModel = createViewModel()

        activityReportBinding.backicon.setOnClickListener {
            onBackPressed()
        }

        activityReportBinding.fromlay.setOnClickListener {
            showDatePicker { date -> activityReportBinding.fromtext.text = date }
        }

        activityReportBinding.tolay.setOnClickListener {
            showDatePicker { date -> activityReportBinding.totext.text = date }
        }



        activityReportBinding.getreport.setOnClickListener {

            if (!isNetworkAvailable()) {
                Toast.makeText(this, "No network available. Please check your internet connection.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val standardText = activityReportBinding.standardspinner.selectedItem as? String
            val sectionText = activityReportBinding.sectionSpinner.selectedItem as? String
            val fromDate = activityReportBinding.fromtext.text.toString()
            val toDate = activityReportBinding.totext.text.toString()

            Log.e("TAG", "onCreate::::::::$standardText")
            Log.e("TAG", "onCreate::::::::$sectionText")
            Log.e("TAG", "onCreate::::::::${GetSet.getAccessToken()}")
            Log.e("TAG", "onCreate::::::::${GetSet.getUserid()}")
            Log.e("TAG", "onCreate::::::::$fromDate")
            Log.e("TAG", "onCreate::::::::$toDate")



            if (standardText.isNullOrEmpty() || standardText.equals("Standard")) {
                Toast.makeText(this, "Choose standard", Toast.LENGTH_SHORT).show()
            } else if (sectionText.isNullOrEmpty() || sectionText.equals("Section")) {
                Toast.makeText(this, "Choose section", Toast.LENGTH_SHORT).show()
            } else if (fromDate.isEmpty()) {
                Toast.makeText(this, "Choose from date", Toast.LENGTH_SHORT).show()
            } else if (toDate.isEmpty()) {
                Toast.makeText(this, "Choose to date", Toast.LENGTH_SHORT).show()
            } else {

                AlertDialogHelper.showAlertDialog(this)

                Log.e(TAG, "onCreate::::::"+ GetSet.getUserid() )
                Log.e(TAG, "onCreate::::::"+ GetSet.getAccessToken() )
                Log.e(TAG, "onCreate::::::"+ standardText )
                Log.e(TAG, "onCreate::::::"+ sectionText )
                Log.e(TAG, "onCreate::::::"+fromDate )
                Log.e(TAG, "onCreate::::::"+ toDate )

                        viewModel.getClassWiseActivity(GetSet.getUserid(), GetSet.getAccessToken(), standardText, sectionText, fromDate, toDate).observe(this, Observer { response ->
                            response?.let {
                                Log.e("TAG", "onCreate::::::::::clasaswiseactivity$response")

                                if (response.status.equals("error")){
                                    AlertDialogHelper.dismissAlertDialog()

                                    AlertDialogHelper.showCustomAlertDialog(
                                        this@ClassWiseActivity,
                                        "Your account has used on another mobile, So we can't able to continue!",
                                        this@ClassWiseActivity,
                                        "", "Logout"
                                    )



                                } else if (response.status.equals("false")){
                                    AlertDialogHelper.dismissAlertDialog()
                                    Toast.makeText(this, Constants.NO_REPORTS, Toast.LENGTH_SHORT).show()
                                } else{

                                    AlertDialogHelper.dismissAlertDialog()

                                    if (response.reports.isNullOrEmpty()){
                                        Toast.makeText(this, Constants.NO_REPORTS, Toast.LENGTH_SHORT).show()
                                    } else{

                                        val list = response.reports

                                        Log.e(TAG, "onCreate:::::list::$list")

                                        activityReportBinding.reportLay.visibility = View.VISIBLE
                                        AlertDialogHelper.dismissAlertDialog()

                                        val activityReportAdapter = ClassWiseActivityAdapter(this, list, this)
                                        activityReportBinding.studentsactivityrecyclerview.layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
                                        activityReportBinding.studentsactivityrecyclerview.adapter = activityReportAdapter
                                    }
                                }


                            } ?: run {
                                AlertDialogHelper.dismissAlertDialog()
                                Toast.makeText(this, "Failed to load reports", Toast.LENGTH_SHORT).show()
                            }
                        })

            }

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
        activityReportBinding.standardspinner.adapter = classAdapter

        activityReportBinding.standardspinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                if (position > 0) { // Skip the first item ("Class")
                    val selectedClass = classDetails[position - 1]
                    setupSectionSpinner(context, selectedClass.sections)
                } else {
                    // Reset section spinner if "Class" is selected
                    setupSectionSpinner(context, emptyList())
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {

            }
        }
    }


    private fun setupSectionSpinner(context: Context, sections: List<String>) {
        val sectionAdapter = ArrayAdapter(context, android.R.layout.simple_spinner_item, sections.toMutableList().apply { add(0, "Section") })
        sectionAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        activityReportBinding.sectionSpinner.adapter = sectionAdapter
    }


    private fun showDatePicker(onDateSelected: (String) -> Unit) {
        val constraintsBuilder = CalendarConstraints.Builder()
            .setValidator(DateValidatorAnyDate()) // Use custom validator to allow all dates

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

    class DateValidatorAnyDate : CalendarConstraints.DateValidator {

        override fun isValid(date: Long): Boolean {
            return true // Allow all dates
        }

        override fun describeContents(): Int {
            return 0
        }

        override fun writeToParcel(dest: android.os.Parcel, flags: Int) {
            // No data to write
        }

        companion object CREATOR : android.os.Parcelable.Creator<DateValidatorAnyDate> {
            override fun createFromParcel(parcel: android.os.Parcel): DateValidatorAnyDate {
                return DateValidatorAnyDate()
            }

            override fun newArray(size: Int): Array<DateValidatorAnyDate?> {
                return arrayOfNulls(size)
            }
        }
    }


    override fun onBackPressed() {
        super.onBackPressed()
        finish()
    }

    override fun onDataClick(studentId: String, subjectDetail: SubjectDetail) {

        Log.e("TAG", "onDataClick:::::::$subjectDetail")
        Log.e("TAG", "onDataClick:::::::studentId$studentId")

        val intent =Intent(this@ClassWiseActivity, ClassWiseDetailActivity::class.java)
        intent.putExtra(Constants.SUBJECT_NAME, subjectDetail.subjectName)
        intent.putExtra(Constants.STUDENT_ID, studentId.toString())
        startActivity(intent)
    }

    override fun iscontinue(choose: Boolean) {
        ClearData.clearSessionAndNavigateToLogin(this, Constants.LoggedOut)
    }
}
