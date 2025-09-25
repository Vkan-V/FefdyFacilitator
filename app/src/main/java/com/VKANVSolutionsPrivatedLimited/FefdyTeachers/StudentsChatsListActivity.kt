package com.VKANVSolutionsPrivatedLimited.FefdyTeachers

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.StudentsList
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.databinding.ActivityParentRequestsBinding
import java.io.IOException

class StudentsChatsListActivity : BaseActivity() ,onSendButtonClicked, AlertDialogHelper.ClickListener{

    lateinit var activityParentRequestsBinding: ActivityParentRequestsBinding
    val TAG = "ParentRequestsActivity"
    private lateinit var viewModel : MainViewModel


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        activityParentRequestsBinding = ActivityParentRequestsBinding.inflate(layoutInflater)
        setContentView(activityParentRequestsBinding.root)
        applyInsetsToAppBar( activityParentRequestsBinding.appBarLayout)


        activityParentRequestsBinding.backicon.setOnClickListener {
            finish()
        }

        viewModel = createViewModel()

        studentListForChats()


    }





    fun studentListForChats() {

        AlertDialogHelper.showAlertDialog(this)

        try {
            if (!GetSet.getUserid().isNullOrEmpty() && !GetSet.getAccessToken().isNullOrEmpty()) {
                viewModel.studentListForChats(GetSet.getAccessToken()).observe(this, Observer { response ->

                    Log.e(TAG, "onCreate::::::::studentList::Initial::$response")

                    if (response != null) {
                        Log.e(TAG, "onCreate::::::::studentList::nullcheck::$response")

                        when (response.status) {
                            "error" -> {
                                AlertDialogHelper.dismissAlertDialog()
                                AlertDialogHelper.showCustomAlertDialog(
                                    this@StudentsChatsListActivity,
                                    "Your account has been used on another mobile, so we can't continue!",
                                    this@StudentsChatsListActivity,
                                    "", "Logout"
                                )
                            }
                            "false" -> {
                                AlertDialogHelper.dismissAlertDialog()
                            }
                            else -> {
                                AlertDialogHelper.dismissAlertDialog()

                                Log.e(TAG, "studentListForChats:::::"+ response.studentslist )
                                Log.e(TAG, "studentListForChats:::::$response")
                                  val parentRequestAdapter = StudentsChatListAdapter(this,response.studentslist,this)
                                  activityParentRequestsBinding.studentlistrecyclerview.layoutManager = LinearLayoutManager(this,LinearLayoutManager.VERTICAL,false)
                                  activityParentRequestsBinding.studentlistrecyclerview.adapter = parentRequestAdapter

                            }
                        }
                    } else {
                        AlertDialogHelper.dismissAlertDialog()
                        Toast.makeText(this, "No response from server", Toast.LENGTH_SHORT).show()
                    }
                })
            } else {
                Log.e(TAG, "studentListApi::::::::::getset null or empty")
                AlertDialogHelper.dismissAlertDialog()
                Toast.makeText(this, "User ID or Access Token is missing", Toast.LENGTH_SHORT).show()
            }

        } catch (e: NullPointerException) {

            Log.e(TAG, "studentListApi::NullPointerException occurred", e)
            AlertDialogHelper.dismissAlertDialog()
            Toast.makeText(this, "Unexpected error occurred. Please try again.", Toast.LENGTH_SHORT).show()

        } catch (e: NoSuchElementException) {
            // Handle NoSuchElementException
            Log.e(TAG, "studentListApi: NoSuchElementException occurred", e)
            AlertDialogHelper.dismissAlertDialog()
            Toast.makeText(this, "Required element not found. Please try again.", Toast.LENGTH_SHORT).show()

        } catch (e: IOException) {
            // Handle network-related issues (e.g., no internet connection)
            Log.e(TAG, "studentListApi: IOException occurred", e)
            AlertDialogHelper.dismissAlertDialog()
            Toast.makeText(this, "Network error. Please check your internet connection.", Toast.LENGTH_SHORT).show()

        } catch (e: Exception) {
            // Handle any other unexpected exceptions
            Log.e(TAG, "studentListApi: Exception occurred", e)
            AlertDialogHelper.dismissAlertDialog()
            Toast.makeText(this, "An error occurred. Please try again.", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onResume() {
        super.onResume()

        Log.e(TAG, "onResume::::::::1111111" )

       // studentListForChats()
    }



    override fun iscontinue(choose: Boolean) {
        ClearData.clearSessionAndNavigateToLogin(this,Constants.LoggedOut)
    }

    override fun onButtonClicked(list: StudentsList) {
        Log.e(TAG, "onButtonClicked::::::11111111$list")

        val intent = Intent(this@StudentsChatsListActivity,StudentChatActivity::class.java)
        intent.putExtra("studentid", list.studentid)
        intent.putExtra("studentname", list.studentname)
        startActivity(intent)
    }
}