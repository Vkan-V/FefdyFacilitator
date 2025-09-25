package com.VKANVSolutionsPrivatedLimited.FefdyTeachers

import android.content.res.ColorStateList
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.CheckBox
import android.widget.EditText
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.NumberofDetails
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.StudentWiseDetailModel
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.databinding.ActivityClassWiseDetailBinding

class ClassWiseDetailActivity : BaseActivity(), AlertDialogHelper.ClickListener, OnItemClickListener  {

    lateinit var binding: ActivityClassWiseDetailBinding
    private lateinit var viewModel: MainViewModel
    private var TAG = "ClassWiseDetailActivity"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel = createViewModel()

        binding = ActivityClassWiseDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applyInsetsToAppBar( binding.appBarLayout)


        val subjectName =  intent.getStringExtra(Constants.SUBJECT_NAME)?:""
        val studentId = intent.getStringExtra(Constants.STUDENT_ID)?:""

        Log.e(TAG, "onCreate:::::::::::subname::$subjectName")
        Log.e(TAG, "onCreate:::::::::::studentId::$studentId")

        binding.titleTV.text = subjectName + " " + "Details"

        binding.backicon.setOnClickListener {
            onBackPressed()
        }

        Log.e(TAG, "onCreate::::::"+ GetSet.getUserid() )
        Log.e(TAG, "onCreate::::::"+ GetSet.getAccessToken())
        Log.e(TAG, "onCreate::::::studentId::$studentId")
        Log.e(TAG, "onCreate::::::subjectName::$subjectName")


        if (isNetworkAvailable()){

            if (!GetSet.getUserid().isNullOrEmpty() && !studentId.isNullOrEmpty() && !subjectName.isNullOrEmpty() && !GetSet.getAccessToken().isNullOrEmpty()){

                viewModel.activityDetail(GetSet.getUserid(),studentId,subjectName, GetSet.getAccessToken())
                    .observe(this, Observer { response ->

                        Log.e(TAG, "onCreate::::::::ClassWiseActivity::Initial::$response")

                        if (response != null) {
                            Log.e(TAG, "onCreate::::::::ClassWiseActivityResponse::nullcheck::$response")
                            if (response.status == "error") {
                                AlertDialogHelper.dismissAlertDialog()
                                AlertDialogHelper.showCustomAlertDialog(
                                    this@ClassWiseDetailActivity,
                                    "Your account has used on another mobile, So we can't able to continue!",
                                    this@ClassWiseDetailActivity,
                                    "", "Logout"
                                )

                            } else if (response.status == "false") {
                                AlertDialogHelper.dismissAlertDialog()

                            } else {
                                Log.e(TAG, "onCreate::::::::ClassWiseActivityResponse::else::trueresponse::$response")

                                if (response.studentwisedetails.isNullOrEmpty()){
                                    binding.classwisedetailrecyclerview.visibility = View.GONE

                                } else{
                                    val adapter = ClassWiseDetailAdapter(response.studentwisedetails, this)
                                    binding.classwisedetailrecyclerview.layoutManager = LinearLayoutManager(this,LinearLayoutManager.VERTICAL,false)
                                    binding.classwisedetailrecyclerview.adapter = adapter
                                }
                                AlertDialogHelper.dismissAlertDialog()

                            }
                        } else {
                            AlertDialogHelper.dismissAlertDialog()
                            Toast.makeText(this, "No response from server", Toast.LENGTH_SHORT).show()
                        }


                    })


            } else{
                Toast.makeText(this, Constants.DATAERROR, Toast.LENGTH_SHORT).show()
            }


        } else{
            Toast.makeText(this, Constants.NETWORKERROR, Toast.LENGTH_SHORT).show()
        }




    }

    override fun onBackPressed() {
        super.onBackPressed()
        finish()
    }

    override fun iscontinue(choose: Boolean) {
        ClearData.clearSessionAndNavigateToLogin(this, Constants.LoggedOut)

    }

    override fun onNumberofTimesClick(nooftimes: StudentWiseDetailModel) {
        Log.e(TAG, "onNumberofTimesClick::::::$nooftimes")

        if (nooftimes.nooftimesdetail.isNullOrEmpty()){
            Toast.makeText(this, "There is no data in No of times!", Toast.LENGTH_SHORT).show()
        }else{
           showCustomDialog(nooftimes.nooftimesdetail, nooftimes.activity)
        }

    }

    private fun showCustomDialog(list : List<NumberofDetails>, activityname: String) {
        Log.e("TAG", "showCustomDialog:::::::$list")

        val dialogView = LayoutInflater.from(this).inflate(R.layout.nooftimeslayout, null)

        val recyclerView = dialogView.findViewById<RecyclerView>(R.id.recyclerViewDialog)
        val activityText = dialogView.findViewById<TextView>(R.id.nooftimestext)
        recyclerView.layoutManager = LinearLayoutManager(this)

        activityText.text = activityname?:""

        val numberOfDetailsAdapter = NumberOfDetailsAdapter(list)
        recyclerView.adapter = numberOfDetailsAdapter

        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .setCancelable(true)
            .setOnCancelListener {

            }
            .create()

        dialog.show()
    }
}