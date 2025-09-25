package com.VKANVSolutionsPrivatedLimited.FefdyTeachers

import android.R
import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.LinearLayout
import android.widget.Toast
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.ClassTeacher
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.databinding.ActivityTimeTableBinding
import com.google.android.material.tabs.TabLayout

class TimeTableActivity : BaseActivity(), AlertDialogHelper.ClickListener {

    private lateinit var binding: ActivityTimeTableBinding
    private var selectedLayout: LinearLayout? = null

    private lateinit var viewModel: MainViewModel
    private var TAG = "TimeTableActivity"

    private var isYourClassroomSelected = true
    lateinit var classTeacherList: List<ClassTeacher>
    private var selectedDay: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTimeTableBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applyInsetsToAppBar( binding.appBarLayout)


        viewModel = createViewModel()



        binding.backicon.setOnClickListener {
            onBackPressed()
        }

        classTeacherList = intent.getParcelableArrayListExtra<ClassTeacher>("classteacherlist") ?: listOf()
        Log.e(TAG, "onCreate::::::::::list$classTeacherList")
        setupSpinners(this)

        Log.e(TAG, "onCreate:::::::::majorfromgetset::::"+ GetSet.getMajorStandard() )

        if (isNetworkAvailable()){

            if (GetSet.getMajorStandard().isNullOrEmpty()){
                Toast.makeText(this, "Timetable not assigned! Please contact admin.", Toast.LENGTH_LONG).show()
            } else{
                fetchDaysList()
            }

        }else{
            Toast.makeText(this, "Enable mobile network!", Toast.LENGTH_SHORT).show()
        }


        binding.tablayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                when (tab.position) {
                    0 -> {
                        // Handle "Your classroom" tab selected
                        isYourClassroomSelected = true
                        showYourClassroomUI()
                        updateRecyclerViewData()
                    }
                    1 -> {
                        // Handle "Other classroom" tab selected
                        isYourClassroomSelected = false
                        showOtherClassroomUI()
                        updateRecyclerViewData()
                    }
                }
            }

            override fun onTabUnselected(tab: TabLayout.Tab) {
                // Handle tab unselected
            }

            override fun onTabReselected(tab: TabLayout.Tab) {
                // Handle tab reselected
            }
        })


        binding.submit.setOnClickListener {

            val standard = binding.standardspinner.selectedItem as String
            val section = binding.sectionspinner.selectedItem as String

            Log.e(TAG, "onCreate:::::::booleanvalue$isYourClassroomSelected")

            if (isYourClassroomSelected){

                Log.e(TAG, "onCreate:::::iff" )

                if (standard.isNullOrEmpty() || standard.equals("Standard")){
                    Toast.makeText(this, "Choose standard", Toast.LENGTH_SHORT).show()
                } else if (section.isNullOrEmpty() || section.equals("Section")){
                    Toast.makeText(this, "Choose section", Toast.LENGTH_SHORT).show()
                } else if (selectedDay.isNullOrEmpty()){
                    Toast.makeText(this, "Choose day format", Toast.LENGTH_SHORT).show()
                } else{

                    if (isNetworkAvailable()){

                        fetchTimeTableForDay(GetSet.getUserid(), standard, section, selectedDay,GetSet.getAccessToken() )
                    }else{
                        Toast.makeText(this, Constants.NETWORKERROR, Toast.LENGTH_SHORT).show()
                    }
                }

            } else{

                if (selectedDay.isNullOrEmpty()){
                    Toast.makeText(this, "select day format", Toast.LENGTH_SHORT).show()
                } else{

                    if (isNetworkAvailable()){
                        fetchTimeTableForDay(GetSet.getUserid(), "", "", selectedDay,GetSet.getAccessToken() )
                    }else{
                        Toast.makeText(this, Constants.NETWORKERROR, Toast.LENGTH_SHORT).show()
                    }

                }

            }



        }




    }

    private fun showYourClassroomUI() {
        binding.standardsectionlay.visibility = View.VISIBLE
        binding.daylistLayout.visibility = View.VISIBLE
        binding.submit.visibility = View.VISIBLE
    }

    private fun showOtherClassroomUI() {
        binding.standardsectionlay.visibility = View.GONE
        binding.daylistLayout.visibility = View.VISIBLE
        binding.submit.visibility = View.VISIBLE
    }



    private fun setupSpinners(context: Context) {
        val classDetails = classTeacherList
        setupStandardSpinner(context, classDetails)
    }

    private fun setupStandardSpinner(context: Context, classDetails: List<ClassTeacher>) {
        val classNames = classDetails.map { it.standard }.toMutableList().apply { add(0, "Standard") }

        val classAdapter = ArrayAdapter(context, R.layout.simple_spinner_item, classNames)
        classAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.standardspinner.adapter = classAdapter

        binding.standardspinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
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
        binding.sectionspinner.adapter = sectionAdapter
    }

    private fun fetchDaysList() {

        viewModel.daysList(GetSet.getUserid(), GetSet.getMajorStandard(), GetSet.getAccessToken())
            .observe(this, Observer { response ->

                Log.e(TAG, "fetchDaysList::::::::res::::$response")


                if (response.status == "error") {
                    AlertDialogHelper.dismissAlertDialog()
                    AlertDialogHelper.showCustomAlertDialog(
                        this@TimeTableActivity,
                        "Your account has used on another mobile, So we can't able to continue!",
                        this@TimeTableActivity,
                        "", "Logout"
                    )

                } else if (response.status == "false") {

                    AlertDialogHelper.dismissAlertDialog()
                    Toast.makeText(this, "No data found", Toast.LENGTH_SHORT).show()

                } else{

                    if (response.days.isNullOrEmpty()){
                        setupDayListSpinner(this, listOf())
                        Toast.makeText(this, "There is no timetable assigned yet", Toast.LENGTH_LONG).show()
                    }else{
                        setupDayListSpinner(this, response.days)
                    }

                }
            })
    }

    private fun setupDayListSpinner(context: Context, days: List<String>) {
        val dayAdapter = ArrayAdapter(context, android.R.layout.simple_spinner_item, days.toMutableList().apply { add(0, "Day Order") })
        dayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.daylistspinner.adapter = dayAdapter

        var isSpinnerInitialSelection = true

        binding.daylistspinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View, position: Int, id: Long) {
                if (isSpinnerInitialSelection) {
                    isSpinnerInitialSelection = false
                    return
                }

                if (position == 0) {
                    Toast.makeText(this@TimeTableActivity, "Choose a proper day format", Toast.LENGTH_LONG).show()
                } else {
                     selectedDay = days[position - 1]

                   // fetchTimeTableForDay(selectedDay)
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>) {
                // Do nothing
            }
        }
    }


    private fun fetchTimeTableForDay(userid :String, standard :String, section:String, selectedday :String,token: String) {
        AlertDialogHelper.showAlertDialog(this)

        Log.e(TAG, "fetchTimeTableForDay::::::$userid")
        Log.e(TAG, "fetchTimeTableForDay::::::$standard")
        Log.e(TAG, "fetchTimeTableForDay::::::$section")
        Log.e(TAG, "fetchTimeTableForDay::::::$selectedday")
        Log.e(TAG, "fetchTimeTableForDay::::::$token")

        if (isNetworkAvailable()){

            viewModel.timetable(userid, standard, section, selectedday, token)
                .observe(this, Observer { response ->

                    Log.e(TAG, "fetchTimeTableForDay response: $response")

                    if (response == null) {
                        // Handle null response
                        AlertDialogHelper.dismissAlertDialog()
                        Toast.makeText(this, "No response from server..Please try again later!", Toast.LENGTH_SHORT).show()
                        return@Observer
                    }

                    // Proceed with non-null response handling
                    if (response.status == "error") {
                        AlertDialogHelper.dismissAlertDialog()
                        AlertDialogHelper.showCustomAlertDialog(
                            this@TimeTableActivity,
                            "Your account has used on another mobile, so we can't continue!",
                            this@TimeTableActivity,
                            "", "Logout"
                        )
                    } else if (response.status == "false") {
                        AlertDialogHelper.dismissAlertDialog()
                        Toast.makeText(this, "No data found", Toast.LENGTH_SHORT).show()
                    } else {
                        AlertDialogHelper.dismissAlertDialog()

                        if (response.yourclassroom.isNullOrEmpty() && response.otherclassroom.isNullOrEmpty()) {
                            Toast.makeText(this, "There is no timetable data", Toast.LENGTH_SHORT).show()
                            binding.timetablerecyclrview.visibility = View.GONE
                        } else {
                            val timeTableAdapter = TimeTableAdapter(response.yourclassroom, response.otherclassroom)
                            binding.timetablerecyclrview.layoutManager = LinearLayoutManager(this)
                            binding.timetablerecyclrview.adapter = timeTableAdapter
                            binding.timetablerecyclrview.visibility = View.VISIBLE
                            updateRecyclerViewData()
                        }
                    }
                })

        }else{

            Toast.makeText(this, "Enable mobile network!", Toast.LENGTH_SHORT).show()

        }
    }







    private fun updateRecyclerViewData() {
        val adapter = binding.timetablerecyclrview.adapter as? TimeTableAdapter
        adapter?.setDisplayYourClassroom(isYourClassroomSelected)
    }

    override fun iscontinue(choose: Boolean) {
        ClearData.clearSessionAndNavigateToLogin(this, Constants.LoggedOut)
    }

}

