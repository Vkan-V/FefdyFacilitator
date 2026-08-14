package com.VKANVSolutionsPrivatedLimited.FefdyTeachers

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.AdapterView
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.databinding.ActivityLeaveRequestBinding
import com.google.android.material.datepicker.CalendarConstraints
import com.google.android.material.datepicker.MaterialDatePicker
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class LeaveRequestActivity : BaseActivity(), AlertDialogHelper.ClickListener {

    private lateinit var binding: ActivityLeaveRequestBinding
    private lateinit var viewModel: MainViewModel
    private val TAG = "LeaveRequestActivity"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLeaveRequestBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applyInsetsToAppBar(binding.appBarLayout)

        viewModel = createViewModel()

        val leavetypeList = listOf("Leave type", "Full Day", "Half Day")
        setupCustomSpinner(binding.leavetypespinner, leavetypeList)



        binding.backicon.setOnClickListener {
            onBackPressed()
        }



        binding.fromlay.setOnClickListener {
            showDatePicker { date -> binding.fromtext.text = date }
        }

        binding.tolay.setOnClickListener {
            showDatePicker { date -> binding.totext.text = date }
        }

        if (isNetworkAvailable()) {
            AlertDialogHelper.showAlertDialog(this)
            getdataApiCall()
        } else {
            Toast.makeText(this, "Enable mobile network!", Toast.LENGTH_SHORT).show()
        }


        binding.sumbitBtn.setOnClickListener {


            val leaveType = when (binding.leavetypespinner.selectedItem as String) {
                "Half Day" -> "halfday"
                "Full Day" -> "fullday"
                else -> ""
            }
            val fromDate = binding.fromtext.text.toString()
            val toDate = binding.totext.text.toString()
            val leaveReason = binding.leaverreason.text.toString()


            if (leaveType.isNullOrEmpty() || leaveType.equals("Leave type")) {
                Toast.makeText(this, "Choose Leave type", Toast.LENGTH_SHORT).show()
            } else if (fromDate.isNullOrEmpty()) {
                Toast.makeText(this, "Choose From date", Toast.LENGTH_SHORT).show()
            } else if (toDate.isNullOrEmpty() && leaveType != "halfday") {
                Toast.makeText(this, "Choose To date", Toast.LENGTH_SHORT).show()
            } else if (leaveReason.isNullOrEmpty()) {
                Toast.makeText(this, "Choose reason", Toast.LENGTH_SHORT).show()
            } else {

                AlertDialogHelper.showAlertDialog(this)

                viewModel.leaveRequest(
                    GetSet.getUserid(),
                    leaveType,
                    fromDate,
                    toDate,
                    leaveReason,
                    "put",
                    GetSet.getAccessToken()
                ).observe(this, Observer { response ->
                    if (response != null) {

                        Log.e("TAG", "onCreate::::::::ActivityRes::$response")
                        if (response.status == "error") {
                            AlertDialogHelper.dismissAlertDialog()

                            AlertDialogHelper.showCustomAlertDialog(
                                this@LeaveRequestActivity,
                                "Your account has used on another mobile, So we can't able to continue!",
                                this@LeaveRequestActivity,
                                "", "Logout"
                            )

                            Toast.makeText(this, "Incorrect data", Toast.LENGTH_SHORT).show()
                        } else if (response.status == "false") {
                            AlertDialogHelper.dismissAlertDialog()
                            Toast.makeText(this, "False data", Toast.LENGTH_SHORT).show()
                        } else {

                            binding.fromtext.text = ""
                            binding.totext.text = ""
                            binding.leaverreason.setText("")
                            binding.leavetypespinner.setSelection(0)
                            binding.leaverreason.clearFocus()

                            Toast.makeText(this, response.message, Toast.LENGTH_LONG).show()

                            if (response.leavedetails.isNullOrEmpty()) {
                                binding.noDataTextView.visibility = View.VISIBLE
                                binding.leavetakenrecyclerview.visibility = View.GONE

                            } else {
                                binding.noDataTextView.visibility = View.GONE
                                binding.leavetakenrecyclerview.visibility = View.VISIBLE


                                val leaveTakenAdapter = LeaveTakenAdapter(response.leavedetails)
                                binding.leavetakenrecyclerview.layoutManager =
                                    LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
                                binding.leavetakenrecyclerview.adapter = leaveTakenAdapter
                                AlertDialogHelper.dismissAlertDialog()
                            }


                        }
                    } else {
                        Toast.makeText(this, "No response from server", Toast.LENGTH_SHORT).show()
                    }
                })


            }


        }

    }

    override fun onResume() {
        super.onResume()
    }

    private fun getdataApiCall() {


        Log.e(TAG, "getdataApiCall::::::::inn")

        if (!GetSet.getUserid().isNullOrEmpty() && !GetSet.getAccessToken().isNullOrEmpty()) {


            viewModel.leaveRequest(
                GetSet.getUserid(),
                "",
                "",
                "",
                "",
                "get",
                GetSet.getAccessToken()
            )
                .observe(this, Observer { response ->
                    if (response != null) {

                        Log.e("TAG", "onCreate::::::::ActivityRes::$response")
                        if (response.status == "error") {
                            AlertDialogHelper.dismissAlertDialog()

                            AlertDialogHelper.showCustomAlertDialog(
                                this@LeaveRequestActivity,
                                "Your account has used on another mobile, So we can't able to continue!",
                                this@LeaveRequestActivity,
                                "", "Logout"
                            )

                            Toast.makeText(this, "Incorrect data", Toast.LENGTH_SHORT).show()
                        } else if (response.status == "false") {
                            AlertDialogHelper.dismissAlertDialog()
                            Toast.makeText(this, "False data", Toast.LENGTH_SHORT).show()
                        } else {
                            AlertDialogHelper.dismissAlertDialog()

                            if (response.leavedetails.isNullOrEmpty()) {
                                binding.noDataTextView.visibility = View.VISIBLE
                                binding.leavetakenrecyclerview.visibility = View.GONE

                            } else {

                                val leaveTakenAdapter = LeaveTakenAdapter(response.leavedetails)
                                binding.leavetakenrecyclerview.layoutManager =
                                    LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
                                binding.leavetakenrecyclerview.adapter = leaveTakenAdapter
                                AlertDialogHelper.dismissAlertDialog()
                            }

                        }
                    } else {
                        Toast.makeText(this, "No response from server", Toast.LENGTH_SHORT).show()
                    }
                })


        } else {

            Toast.makeText(this, "Missing required data. Please try again.", Toast.LENGTH_SHORT)
                .show()
        }


    }


    private fun showDatePicker(onDateSelected: (String) -> Unit) {
        val constraintsBuilder = CalendarConstraints.Builder()
            .setValidator(DateValidatorAnyDate()) // Use custom validator to allow all dates

        val datePicker = MaterialDatePicker.Builder.datePicker()
            .setTitleText("Select Leave Date")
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
                if (position != 0) {
                    val selectedItem = parent!!.getItemAtPosition(position) as String
                    Log.e(TAG, "onItemSelected::::selectedItem:::::: $selectedItem")
                    if (selectedItem == "Half Day") {
                        binding.tolay.visibility = View.GONE
                    } else {
                        binding.tolay.visibility = View.VISIBLE
                    }

                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
                // Handle the case where no item is selected
            }
        }

        spinner.setSelection(0)
    }

    override fun onBackPressed() {
        super.onBackPressed()
        // Handle any additional back press logic here if needed
    }

    override fun iscontinue(choose: Boolean) {
        ClearData.clearSessionAndNavigateToLogin(this, Constants.LoggedOut)
    }
}
