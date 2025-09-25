package com.VKANVSolutionsPrivatedLimited.FefdyTeachers

import android.R
import android.content.Context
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
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.Batch
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.ClassTeacher
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.Section
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.SubjectTeacher
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.databinding.ActivitySyllabusStatusBinding

class SyllabusStatusActivity : BaseActivity(), OnStatusChangeListener,
    AlertDialogHelper.ClickListener {

    lateinit var activitySyllabusStatusBinding: ActivitySyllabusStatusBinding
    lateinit var syllabusStatusAdapter: SyllabusStatusAdapter
    private lateinit var viewModel: MainViewModel

    lateinit var standardtext: String
    lateinit var sectiontext: String
    lateinit var subjecttext: String
    lateinit var batchtext: String
    var batchId: Int = 0
    private var TAG = "SyllabusStatusActivity"


    private var Standardlist: List<String> = listOf()
    private var sectionList: List<String> = listOf()
    private var subjectList: List<String> = listOf()

    private var batchList: List<Batch> = listOf()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        activitySyllabusStatusBinding = ActivitySyllabusStatusBinding.inflate(layoutInflater)
        setContentView(activitySyllabusStatusBinding.root)
        applyInsetsToAppBar( activitySyllabusStatusBinding.appBarLayout)



        viewModel = createViewModel()

        activitySyllabusStatusBinding.backicon.setOnClickListener {
            onBackPressed()
        }


        val subjectTeacherList = intent.getParcelableArrayListExtra<SubjectTeacher>("subjectteacherlist") ?: listOf()
        Log.e(TAG, "onCreate::::::subjectTeacherList::$subjectTeacherList")

        val classteacherlist = intent.getParcelableArrayListExtra<ClassTeacher>("classteacherlist") ?: listOf()
        Log.e(TAG, "onCreate::::::classteacherlist::$classteacherlist")

        batchList = intent.getParcelableArrayListExtra<Batch>("batches") ?: listOf()
        Log.e(TAG, "onCreate::::::batches::$batchList")

        val standardSet = mutableSetOf<String>()
        val sectionSet = mutableSetOf<String>()
        val subjectSet = mutableSetOf<String>()

        for (standard in subjectTeacherList) {
            standardSet.add(standard.standard)
        }

        for (standard in classteacherlist) {
            standardSet.add(standard.standard)
        }

        for (classteacher in classteacherlist) {
            sectionSet.addAll(classteacher.sections)
        }


        for (subjectteachersection in subjectTeacherList) {
            for (section in subjectteachersection.sections) {
                sectionSet.add(section.section)
            }
        }

        for (subjectteacher in subjectTeacherList) {
            for (sections in subjectteacher.sections) {
                subjectSet.addAll(sections.subject)
            }
        }

        sectionList = sectionSet.toList()
        Standardlist = standardSet.toList()
        subjectList = subjectSet.toList()


        setupSpinners(this)



        Log.e(TAG, "onCreate:::::::Standardlist$Standardlist")
        Log.e(TAG, "onCreate:::::::sectionList$sectionList")
        Log.e(TAG, "onCreate:::::::subjectList$subjectList")



        activitySyllabusStatusBinding.submit.setOnClickListener {


            standardtext = activitySyllabusStatusBinding.standardspinner.selectedItem as String
            sectiontext = activitySyllabusStatusBinding.sectionSpinner.selectedItem as String
            subjecttext = activitySyllabusStatusBinding.subjectspinner.selectedItem as String
            batchtext = activitySyllabusStatusBinding.batchspinner.selectedItem as String

            Log.e("TAG", "onCreate:::::::::::::::$standardtext")
            Log.e("TAG", "onCreate:::::::::::::::$sectiontext")
            Log.e("TAG", "onCreate:::::::::::::::$subjecttext")
            Log.e("TAG", "onCreate:::::::::::::::$batchtext")


            if (standardtext.isNullOrEmpty() || standardtext.equals("Standard")) {
                Toast.makeText(this@SyllabusStatusActivity, "Choose standard", Toast.LENGTH_SHORT)
                    .show()
            } else if (sectiontext.isNullOrEmpty() || sectiontext.equals("Section")) {
                Toast.makeText(this@SyllabusStatusActivity, "Choose section", Toast.LENGTH_SHORT)
                    .show()
            } else if (subjecttext.isNullOrEmpty() || subjecttext.equals("Subject")) {
                Toast.makeText(this@SyllabusStatusActivity, "Choose subject", Toast.LENGTH_SHORT)
                    .show()
            } else if (batchtext.isNullOrEmpty() || batchtext.equals("Batch")) {
                Toast.makeText(this@SyllabusStatusActivity, "Choose batch", Toast.LENGTH_SHORT)
                    .show()
            } else {

                AlertDialogHelper.showAlertDialog(this)

                Log.e(TAG, "onCreate::batchId::::$batchId")



                viewModel.syllabusStatus(
                    GetSet.getUserid(),
                    standardtext,
                    sectiontext,
                    subjecttext,
                    "get",
                    "",
                    "",
                    batchId.toString(),
                    GetSet.getAccessToken()
                ).observe(this, Observer { response ->
                    if (response != null) {

                        Log.e("TAG", "onCreate::::::::ActivityRes::$response")
                        if (response.status == "error") {

                            AlertDialogHelper.dismissAlertDialog()

                            AlertDialogHelper.showCustomAlertDialog(
                                this@SyllabusStatusActivity,
                                "Your account has used on another mobile, So we can't able to continue!",
                                this@SyllabusStatusActivity,
                                "", "Logout"
                            )

                            Toast.makeText(this, "Incorrect data", Toast.LENGTH_SHORT).show()
                        } else if (response.status == "false") {

                            AlertDialogHelper.dismissAlertDialog()
                            Toast.makeText(this, "False data", Toast.LENGTH_SHORT).show()
                        } else {

                            AlertDialogHelper.dismissAlertDialog()

                            if (response.list.isNullOrEmpty()) {

                                activitySyllabusStatusBinding.noDataTextView.visibility = View.VISIBLE
                                activitySyllabusStatusBinding.syllabusstatusrecyclerview.visibility = View.GONE
                                activitySyllabusStatusBinding.reportLay.visibility = View.VISIBLE


                            } else {

                                Log.e("TAG", "onCreate::::::::else$response")
                                syllabusStatusAdapter = SyllabusStatusAdapter(this, response.list)
                                syllabusStatusAdapter.statusChangeListener =
                                    this // Set the listener here
                                activitySyllabusStatusBinding.syllabusstatusrecyclerview.layoutManager =
                                    LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
                                activitySyllabusStatusBinding.syllabusstatusrecyclerview.adapter =
                                    syllabusStatusAdapter
                                activitySyllabusStatusBinding.reportLay.visibility = View.VISIBLE
                                activitySyllabusStatusBinding.syllabusstatusrecyclerview.visibility = View.VISIBLE
                                activitySyllabusStatusBinding.noDataTextView.visibility =
                                    View.GONE

                            }


                        }
                    } else {
                        AlertDialogHelper.dismissAlertDialog()
                        Toast.makeText(this, "No response from server", Toast.LENGTH_SHORT).show()
                    }
                })


            }


        }


    }


    private fun setupSpinners(context: Context) {
        /* val classDetails = getClassDetailsFromJson(context)*/
        setupClassSpinner(context, Standardlist)
    }

    private fun setupClassSpinner(context: Context, classDetails: List<String>) {

        Log.e(TAG, "setupClassSpinner::::::::list$classDetails")

        val classNames = mutableListOf("Standard").apply {
            addAll(classDetails)
        }

        val classAdapter = ArrayAdapter(context, R.layout.simple_spinner_item, classNames)
        classAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        activitySyllabusStatusBinding.standardspinner.adapter = classAdapter

        activitySyllabusStatusBinding.standardspinner.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    if (position > 0) {
                        val selectedClass = classDetails[position - 1]
                        setupSectionSpinner(context, sectionList)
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

        val sectionNames = mutableListOf("Section").apply {
            addAll(sections)
        }

        val sectionAdapter =
            ArrayAdapter(context, R.layout.simple_spinner_item, sectionNames)
        sectionAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        activitySyllabusStatusBinding.sectionSpinner.adapter = sectionAdapter

        activitySyllabusStatusBinding.sectionSpinner.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {

                    if (position > 0) { // Skip the first item ("Section")
                        val selectedSection = sections[position - 1]
                        setupSubjectSpinner(context, subjectList)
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
            R.layout.simple_spinner_item,
            subjects.toMutableList().apply { add(0, "Subject") })
        subjectAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        activitySyllabusStatusBinding.subjectspinner.adapter = subjectAdapter

        batchesSpinner(this, batchList)
    }


    private fun batchesSpinner(context: Context, batches: List<Batch>) {
        // Create a list of batch names
        val batchNames = mutableListOf("Batch").apply {
            addAll(batches.map { it.batch })
        }

        // Set up the spinner with batch names
        val batchAdapter = ArrayAdapter(context, android.R.layout.simple_spinner_item, batchNames)
        batchAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        activitySyllabusStatusBinding.batchspinner.adapter = batchAdapter

        // Set the onItemSelectedListener to handle selection events
        activitySyllabusStatusBinding.batchspinner.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    if (position > 0) { // Skip the placeholder item
                        val selectedBatchName = batchNames[position]
                        val selectedBatch = batches.find { it.batch == selectedBatchName }
                        if (selectedBatch != null) {
                            batchId = selectedBatch.id
                            batchtext = selectedBatch.batch // Or use batchId if needed
                            Log.e(TAG, "Selected BatchID::: $batchId")
                            Log.e(TAG, "Selected BatchText::: $batchtext")
                        }
                    } else {
                        // Handle case when "Batch" is selected
                        Log.e(TAG, "No batch selected")
                    }
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {
                    // Do nothing
                }
            }
    }


    /*  private fun setupSpinners() {
          setupCustomSpinner(activitySyllabusStatusBinding.subjectspinner, subjectlist)
          setupCustomSpinner(activitySyllabusStatusBinding.standardspinner, classlist)
          setupCustomSpinner(activitySyllabusStatusBinding.sectionSpinner, sectionlist)
          setupCustomSpinner(activitySyllabusStatusBinding.batchspinner, batchlist)

      }

      private fun setupCustomSpinner(spinner: Spinner, dataList: List<String>) {
          val adapter = CountryArrayAdapter(this, dataList)
          spinner.adapter = adapter

          spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
              override fun onItemSelected(
                  parent: AdapterView<*>?,
                  view: View?,
                  position: Int,
                  id: Long
              ) {
                  val selectedItem = parent!!.getItemAtPosition(position)
                  // Implement your logic here
              }

              override fun onNothingSelected(parent: AdapterView<*>?) {
                  // Use as per your wish
              }
          }
      }*/

    override fun onStatusChanged(syllabusStatusModel: SyllabusStatusModel, remarks: String) {

        Log.e("TAG", "onStatusChanged::::::::::::::::111$syllabusStatusModel")
        Log.e("TAG", "onStatusChanged::::::::::::::::222$remarks")

        Log.e("TAG", "onStatusChanged:::::::::params" + GetSet.getUserid())
        Log.e("TAG", "onStatusChanged:::::::::params" + standardtext)
        Log.e("TAG", "onStatusChanged:::::::::params" + sectiontext)
        Log.e("TAG", "onStatusChanged:::::::::params" + subjecttext)
        Log.e("TAG", "onStatusChanged:::::::::params" + syllabusStatusModel.chapterid)
        Log.e("TAG", "onStatusChanged:::::::::params" + syllabusStatusModel.status)
        Log.e("TAG", "onStatusChanged:::::::::params" + GetSet.getAccessToken())


        val userId = GetSet.getUserid()
        val classText = standardtext
        val sectionText = sectiontext
        val subjectText = subjecttext
        val chapterId = syllabusStatusModel.chapterid
        val status = syllabusStatusModel.status
        val accessToken = GetSet.getAccessToken()

        Log.e(TAG, "onStatusChanged::::::batchid$batchId")


        if (userId.isNullOrEmpty() || classText.isNullOrEmpty() || sectionText.isNullOrEmpty() || subjectText.isNullOrEmpty() || chapterId.isNullOrEmpty() || status.isNullOrEmpty() || accessToken.isNullOrEmpty()) {
            Toast.makeText(this, "Please make sure all required fields are filled out", Toast.LENGTH_SHORT).show()
        } else {
            viewModel.syllabusStatus(
                userId,
                classText,
                sectionText,
                subjectText,
                "put",
                chapterId,
                status,
                batchId.toString(),
                accessToken
            ).observe(this, Observer { response ->
                if (response != null) {
                    Log.e("TAG", "onCreate::::::::ActivityRes::$response")
                    if (response.status == "error") {
                        AlertDialogHelper.dismissAlertDialog()
                        AlertDialogHelper.showCustomAlertDialog(
                            this@SyllabusStatusActivity,
                            "Your account has used on another mobile, So we can't able to continue!",
                            this@SyllabusStatusActivity,
                            "", "Logout"
                        )
                    } else if (response.status == "false") {
                        AlertDialogHelper.dismissAlertDialog()
                        Toast.makeText(this, "False data", Toast.LENGTH_SHORT).show()
                    } else {
                        AlertDialogHelper.dismissAlertDialog()
                        Log.e("TAG", "onCreate::::::::putelse::$response")
                        syllabusStatusAdapter = SyllabusStatusAdapter(this, response.list)
                        syllabusStatusAdapter.statusChangeListener = this // Set the listener here
                        activitySyllabusStatusBinding.syllabusstatusrecyclerview.layoutManager =
                            LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
                        activitySyllabusStatusBinding.syllabusstatusrecyclerview.adapter =
                            syllabusStatusAdapter
                        activitySyllabusStatusBinding.reportLay.visibility = View.VISIBLE
                    }
                } else {
                    AlertDialogHelper.dismissAlertDialog()
                    Toast.makeText(this, "No response from server", Toast.LENGTH_SHORT).show()
                }
            })
        }


    }


    override fun iscontinue(choose: Boolean) {

        ClearData.clearSessionAndNavigateToLogin(this, Constants.LoggedOut)

    }


}