package com.VKANVSolutionsPrivatedLimited.FefdyTeachers

import android.R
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
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.Student
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.databinding.ActivityAttendenceDetailBinding
import java.util.Date
import java.util.Locale

class AttendenceReportActivity : BaseActivity(), AlertDialogHelper.ClickListener {


    lateinit var activityAttendenceDetailBinding: ActivityAttendenceDetailBinding
    lateinit var classTeacherList: List<ClassTeacher>
    private val selectedStudentsList = mutableListOf<Student>()
    private lateinit var viewModel: MainViewModel
    val TAG = "AttendenceDetailActivity"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        activityAttendenceDetailBinding = ActivityAttendenceDetailBinding.inflate(layoutInflater)
        setContentView(activityAttendenceDetailBinding.root)
        applyInsetsToAppBar( activityAttendenceDetailBinding.appBarLayout )


        viewModel = createViewModel()

        classTeacherList = intent.getParcelableArrayListExtra<ClassTeacher>("classteacherlist") ?: listOf()
        Log.e("TAG", "onCreate::::::::::list::::::::::$classTeacherList")

        setupSpinners(this)

        activityAttendenceDetailBinding.backicon.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }



        activityAttendenceDetailBinding.getReports.setOnClickListener {

            val selectedStandard =
                activityAttendenceDetailBinding.standardspinner.selectedItem.toString()
            val selectedSection =
                activityAttendenceDetailBinding.sectionspinner.selectedItem.toString()
            val fromMonth = activityAttendenceDetailBinding.fromdateSpinner.selectedItem.toString()
            val toMonth = activityAttendenceDetailBinding.todateSpinner.selectedItem.toString()



            if (selectedStandard == "Standard") {
                Toast.makeText(this, "Please choose standard", Toast.LENGTH_SHORT).show()
            } else if (selectedSection == "Section") {
                Toast.makeText(this, "Please choose section", Toast.LENGTH_SHORT).show()
            } else if (fromMonth == "Select From") {
                Toast.makeText(this, "Select from month", Toast.LENGTH_SHORT).show()
            } else if (toMonth == "Select To") {
                Toast.makeText(this, "Select to month", Toast.LENGTH_SHORT).show()
            } else {
                val fromMonthId = getMonthId(fromMonth)
                val toMonthId = getMonthId(toMonth)

                getAttendenceReportApi(selectedStandard, selectedSection, fromMonthId, toMonthId)

            }


        }


    }

    private fun setupSpinners(context: Context) {
        val classDetails = classTeacherList
        setupStandardSpinner(context, classDetails)
    }


    private fun setupStandardSpinner(context: Context, classDetails: List<ClassTeacher>) {
        val classNames =
            classDetails.map { it.standard }.toMutableList().apply { add(0, "Standard") }

        val classAdapter = ArrayAdapter(context, R.layout.simple_spinner_item, classNames)
        classAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        activityAttendenceDetailBinding.standardspinner.adapter = classAdapter

        activityAttendenceDetailBinding.standardspinner.onItemSelectedListener =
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
                        // Reset section spinner if "Class" is selected
                        setupSectionSpinner(context, emptyList())
                    }

                }

                override fun onNothingSelected(parent: AdapterView<*>?) {

                }
            }

    }

    // Setup Section Spinner
    private fun setupSectionSpinner(context: Context, sections: List<String>) {
        val sectionAdapter = ArrayAdapter(
            context,
            R.layout.simple_spinner_item,
            sections.toMutableList().apply { add(0, "Section") }
        )
        sectionAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        activityAttendenceDetailBinding.sectionspinner.adapter = sectionAdapter

        activityAttendenceDetailBinding.sectionspinner.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    if (position > 0) {
                        // Pass month list to both "From Month" and "To Month" spinners
                        setupFromMonthSpinner(context, getFromMonthList())
                        setupToMonthSpinner(context, getToMonthList())
                    } else {
                        // Reset spinners if "Section" is selected
                        setupFromMonthSpinner(context, listOf("Select From"))
                        setupToMonthSpinner(context, listOf("Select To"))
                    }
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {

                }
            }
    }


    private fun getMonthId(selectedMonth: String): String {

        val months = listOf(
            "Select Month",
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"
        )

        // Find the index of the selected month
        val monthIndex = months.indexOf(selectedMonth)

        // If found, return the index; otherwise, return an empty string
        return if (monthIndex > 0) monthIndex.toString() else ""
    }

    private fun setupFromMonthSpinner(context: Context, months: List<String>) {
        val monthAdapter = ArrayAdapter(context, R.layout.simple_spinner_item, months)
        monthAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        activityAttendenceDetailBinding.fromdateSpinner.adapter = monthAdapter
    }


    private fun setupToMonthSpinner(context: Context, months: List<String>) {
        val monthAdapter = ArrayAdapter(context, R.layout.simple_spinner_item, months)
        monthAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        activityAttendenceDetailBinding.todateSpinner.adapter = monthAdapter
    }


    private fun getFromMonthList(): List<String> {
        return listOf(
            "Select From",
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"
        )
    }

    private fun getToMonthList(): List<String> {
        return listOf(
            "Select To",
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"
        )
    }



    private fun getAttendenceReportApi(standard: String, section: String, fromMonth: String, toMonth: String) {
        try {
            selectedStudentsList.clear()
            AlertDialogHelper.showAlertDialog(this)

            Log.e(TAG, "studentList::::::::1111$standard")
            Log.e(TAG, "studentList::::::::1111$section")
            Log.e(TAG, "studentList::::::::1111$fromMonth")
            Log.e(TAG, "studentList::::::::1111$toMonth")

            viewModel.getAttendenceReport(GetSet.getAccessToken(), standard, section, fromMonth, toMonth)
                .observe(this, Observer { response ->
                    try {
                        if (response != null) {
                            Log.e("TAG", "onCreate::::::::studentList::response:::$response")

                            when (response.status) {
                                "error" -> {
                                    Log.e(TAG, "studentList::::::::111::::")
                                    AlertDialogHelper.dismissAlertDialog()
                                    AlertDialogHelper.showCustomAlertDialog(
                                        this@AttendenceReportActivity,
                                        "Your account has been used on another mobile, so we can't continue!",
                                        this@AttendenceReportActivity,
                                        "", "Logout"
                                    )
                                }
                                "false" -> {
                                    Log.e(TAG, "studentList::::::::222::::")
                                    AlertDialogHelper.dismissAlertDialog()
                                    Toast.makeText(this, "False data", Toast.LENGTH_SHORT).show()
                                }
                                else -> {
                                    Log.e(TAG, "studentList::::::::333::::")
                                    AlertDialogHelper.dismissAlertDialog()

                                    activityAttendenceDetailBinding.totalworkingDaysTV.visibility = View.VISIBLE
                                    activityAttendenceDetailBinding.totalworkingDaysTV.text =
                                        "Total working days: " + (response.totaldays ?: "")

                                    if (!response.reportsdetails.isNullOrEmpty()) {
                                        val attendenceDetailAdapter = AttendenceDetailAdapter(response.reportsdetails)
                                        activityAttendenceDetailBinding.attendenceReport.layoutManager =
                                            LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
                                        activityAttendenceDetailBinding.attendenceReport.adapter = attendenceDetailAdapter
                                    } else {
                                        Toast.makeText(this, "There are no reports yet!", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            }
                        } else {
                            AlertDialogHelper.dismissAlertDialog()
                            Toast.makeText(this, "No response from server", Toast.LENGTH_SHORT).show()
                        }
                    } catch (e: Exception) {
                        AlertDialogHelper.dismissAlertDialog()
                        Log.e(TAG, "Exception in Observer: ${e.message}", e)
                        Toast.makeText(this, "Something went wrong. Please try again!", Toast.LENGTH_SHORT).show()
                    }
                })
        } catch (e: Exception) {
            AlertDialogHelper.dismissAlertDialog()
            Log.e(TAG, "Exception in getAttendenceReportApi: ${e.message}", e)
            Toast.makeText(this, "An unexpected error occurred. Please try again!", Toast.LENGTH_SHORT).show()
        }
    }

    /*
        private fun setupStudentsSpinner(context: Context, sections: List<Student>) {
            activityAttendenceDetailBinding.customSpinnerstudentText.setOnClickListener {
                showStudentSelectionDialog(context, sections)
            }
            activityAttendenceDetailBinding.customSpinnerstudentText.text = "Select student"
        }
    */


    /*
        private fun showStudentSelectionDialog(context: Context, students: List<Student>) {

            val dialogView = LayoutInflater.from(context).inflate(
                com.VKANVSolutionsPrivatedLimited.FefdyTeachers.R.layout.dialog_student_selection,
                null
            )

            val dialog = AlertDialog.Builder(context)
                .setView(dialogView)
                .create()

            val recyclerView =
                dialogView.findViewById<RecyclerView>(com.VKANVSolutionsPrivatedLimited.FefdyTeachers.R.id.studentRecyclerViewone)
            recyclerView.layoutManager = LinearLayoutManager(context)

            val noStudentsTextView =
                dialogView.findViewById<TextView>(com.VKANVSolutionsPrivatedLimited.FefdyTeachers.R.id.tvNoStudentsFound)

            // Add "All Students" option at the top of the list
            val allStudentsOption = Student(id = -1, name = "All Students", standard = "", section = "")
            val studentsWithAllOption = mutableListOf(allStudentsOption).apply { addAll(students) }

            Log.e("TAG", "showStudentSelectionDialog:::::$studentsWithAllOption")

            // Create and set the adapter with the updated student list
            val studentSelectionAdapter =
                StudentSelectionAdapter(context, studentsWithAllOption, selectedStudentsList)
            recyclerView.adapter = studentSelectionAdapter

            if (students.isEmpty()) {
                noStudentsTextView.visibility = View.VISIBLE
                recyclerView.visibility = View.GONE
            } else {
                noStudentsTextView.visibility = View.GONE
                recyclerView.visibility = View.VISIBLE
            }

            dialogView.findViewById<Button>(com.VKANVSolutionsPrivatedLimited.FefdyTeachers.R.id.btnDone)
                .setOnClickListener {

                    val selectedStudents = studentSelectionAdapter.getSelectedStudents()

                    // Check if "All Students" is selected
                    if (selectedStudents.any { it.id == -1 }) {
                        activityAttendenceDetailBinding.customSpinnerstudentText.text = "All Students"
                        selectedStudentsList.clear()
                        selectedStudentsList.addAll(students)

                    } else {
                        val selectedNames = selectedStudents.joinToString(", ") { it.name }
                        activityAttendenceDetailBinding.customSpinnerstudentText.text = if (selectedNames.isNotEmpty()) {
                            selectedNames
                        } else {
                            "Select student"
                        }

                        selectedStudentsList.clear()
                        selectedStudentsList.addAll(selectedStudents)
                    }

                    dialog.dismiss()
                }

            dialog.show()
        }
    */

    override fun iscontinue(choose: Boolean) {
        ClearData.clearSessionAndNavigateToLogin(this, Constants.LoggedOut)
    }


}