package com.VKANVSolutionsPrivatedLimited.FefdyTeachers

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.Report
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.Section
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.SubjectTeacher
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.databinding.ActivitySubjectWiseBinding

import java.io.IOException

class SubjectWiseActivity : BaseActivity(), OnDataChanged, AlertDialogHelper.ClickListener {

    lateinit var activitySubjectWiseBinding: ActivitySubjectWiseBinding
    private lateinit var viewModel: MainViewModel
    private val TAG = "SubjectWiseActivity"

    lateinit var subjectTeacherList: List<SubjectTeacher>


    @SuppressLint("SuspiciousIndentation")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)


        activitySubjectWiseBinding = ActivitySubjectWiseBinding.inflate(layoutInflater)
        setContentView(activitySubjectWiseBinding.root)
        applyInsetsToAppBar( activitySubjectWiseBinding.appBarLayout)


        viewModel = createViewModel()


        subjectTeacherList = intent.getParcelableArrayListExtra<SubjectTeacher>("subjectteacherlist") ?: listOf()
        Log.e(TAG, "onCreate::::::list$subjectTeacherList")

        setupSpinners(this)

        activitySubjectWiseBinding.getreport.setOnClickListener {
            if (isNetworkAvailable()){
                getSelectedSpinnerValues()
            }else{
                Toast.makeText(this, Constants.NETWORKERROR, Toast.LENGTH_SHORT).show()
            }

        }

        activitySubjectWiseBinding.backicon.setOnClickListener {
            onBackPressed()
        }



    }

    @SuppressLint("SuspiciousIndentation")
    private fun getSelectedSpinnerValues() {

        var selectedStandard = activitySubjectWiseBinding.standardspinner.selectedItem as String
        var selectedSection = activitySubjectWiseBinding.sectionspinner.selectedItem as String
        var selectedSubject = activitySubjectWiseBinding.subjectspinner.selectedItem as String



                if (selectedStandard.isNullOrEmpty() || selectedStandard == "Standard") {
                    Toast.makeText(this, "Choose standard", Toast.LENGTH_SHORT).show()
                } else if (selectedSection.isNullOrEmpty() || selectedSection == "Section") {
                    Toast.makeText(this, "Choose section", Toast.LENGTH_SHORT).show()
                } else if (selectedSubject.isNullOrEmpty() || selectedSubject == "Subject") {
                    Toast.makeText(this, "Choose subject", Toast.LENGTH_SHORT).show()
                } else {

                    AlertDialogHelper.showAlertDialog(this)

                    viewModel.getSubjectWiseActivity(
                        GetSet.getUserid(),
                        selectedStandard,
                        selectedSection,
                        selectedSubject,
                        GetSet.getAccessToken()
                    ).observe(this, Observer { response ->
                        response?.let {

                            Log.e("TAG", "onCreate::::::::::subjectWiseActivity$response")

                            if (response.status == "error"){

                                AlertDialogHelper.dismissAlertDialog()
                                AlertDialogHelper.showCustomAlertDialog(
                                    this@SubjectWiseActivity,
                                    "Your account has used on another mobile, So we can't able to continue!",
                                    this@SubjectWiseActivity,
                                    "", "Logout"
                                )

                            } else if (response.status == "false"){
                                Toast.makeText(this, Constants.NO_REPORTS, Toast.LENGTH_SHORT).show()
                                AlertDialogHelper.dismissAlertDialog()

                            } else{

                                AlertDialogHelper.dismissAlertDialog()

                                if (response.reports.isNullOrEmpty()) {
                                    Toast.makeText(this, Constants.NO_REPORTS, Toast.LENGTH_SHORT).show()
                                    activitySubjectWiseBinding.reportLay.visibility = View.GONE

                                } else {
                                    val activityReportAdapter = SubjectWiseAdapter(response.reports, this)
                                    activitySubjectWiseBinding.studentsubjectrecyclerview.layoutManager =
                                        LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
                                    activitySubjectWiseBinding.studentsubjectrecyclerview.adapter =
                                        activityReportAdapter
                                    activitySubjectWiseBinding.reportLay.visibility = View.VISIBLE
                                }

                            }


                        } ?: run {
                            Log.e("TAG", "Response is null")
                            Toast.makeText(this, "Failed to retrieve data, please try again later.", Toast.LENGTH_SHORT).show()
                            activitySubjectWiseBinding.reportLay.visibility = View.GONE
                        }
                    })


                }



    }

    override fun onBackPressed() {
        super.onBackPressed()
        finish()
    }



    private fun setupSpinners(context: Context) {
        /* val classDetails = getClassDetailsFromJson(context)*/
        setupClassSpinner(context, subjectTeacherList)
    }


    private fun setupClassSpinner(context: Context, classDetails: List<SubjectTeacher>) {
        val classNames =
            classDetails.map { it.standard }.toMutableList().apply { add(0, "Standard") }

        val classAdapter = ArrayAdapter(context, android.R.layout.simple_spinner_item, classNames)
        classAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        activitySubjectWiseBinding.standardspinner.adapter = classAdapter

        activitySubjectWiseBinding.standardspinner.onItemSelectedListener =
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
                        setupSubjectSpinner(context, emptyList())
                    }
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {
                    // Do nothing
                }
            }
    }



    private fun setupSectionSpinner(context: Context, sections: List<Section>) {
        val sectionNames = sections.map { it.section }.toMutableList().apply { add(0, "Section") }

        val sectionAdapter =
            ArrayAdapter(context, android.R.layout.simple_spinner_item, sectionNames)
        sectionAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        activitySubjectWiseBinding.sectionspinner.adapter = sectionAdapter

        activitySubjectWiseBinding.sectionspinner.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    if (position > 0) { // Skip the first item ("Section")
                        val selectedSection = sections[position - 1]
                        setupSubjectSpinner(context, selectedSection.subject)
                    } else {
                        // Reset subject spinner if "Section" is selected
                        setupSubjectSpinner(context, emptyList())
                    }
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {
                    // Do nothing
                }
            }
    }

    private fun setupSubjectSpinner(context: Context, subjects: List<String>) {
        val subjectAdapter = ArrayAdapter(
            context,
            android.R.layout.simple_spinner_item,
            subjects.toMutableList().apply { add(0, "Subject") })
        subjectAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        activitySubjectWiseBinding.subjectspinner.adapter = subjectAdapter
    }

/*    override fun onDataClick(studentId: String, subjectDetail: SubjectDetail) {

        Log.e("TAG", "onDataClick:::::::::" + studentId)
        Log.e("TAG", "onDataClick:::::::::$subjectDetail")

        val intent = Intent(this@SubjectWiseActivity, ClassWiseDetailActivity::class.java)
        intent.putExtra(Constants.SUBJECT_NAME, subjectDetail.subjectName)
        intent.putExtra(Constants.STUDENT_ID, studentId)
        startActivity(intent)

    }*/

    override fun iscontinue(choose: Boolean) {
        ClearData.clearSessionAndNavigateToLogin(this,Constants.LoggedOut)
    }

    override fun OnDataChanged(report: Report) {

        Log.e(TAG, "OnDataChanged::::::::subname"+ report.subject )
        Log.e(TAG, "OnDataChanged::::::::studentid"+ report.studentId )

        val intent = Intent(this@SubjectWiseActivity, ClassWiseDetailActivity::class.java)
        intent.putExtra(Constants.SUBJECT_NAME, report.subject)
        intent.putExtra(Constants.STUDENT_ID, report.studentId.toString())
        startActivity(intent)



    }


}