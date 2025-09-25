package com.VKANVSolutionsPrivatedLimited.FefdyTeachers

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.databinding.ActivityYourTaskBinding
import kotlin.math.log

class YourTaskActivity : BaseActivity(), OnClickEvent ,AlertDialogHelper.ClickListener {

    private lateinit var binding: ActivityYourTaskBinding
    private lateinit var viewModel: MainViewModel
    lateinit var context: Context

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityYourTaskBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applyInsetsToAppBar( binding.appBarLayout)


        context = this

        viewModel = createViewModel()

        binding.backicon.setOnClickListener {
            onBackPressed()
        }


        Log.e("TAG", "onCreate:::::::accesstok::"+ GetSet.getAccessToken() )

        if (isNetworkAvailable()){
            AlertDialogHelper.showAlertDialog(this)

            viewModel.yourTasks(GetSet.getUserid(), "get", "", "","", GetSet.getAccessToken()).observe(this, Observer { response ->

                Log.e("YourtaskActivity", "onCreate:::::::firstRespnse::$response")
                if (response != null) {
                    if (response.status == "error") {
                        AlertDialogHelper.dismissAlertDialog()

                        AlertDialogHelper.showCustomAlertDialog(
                            this@YourTaskActivity,
                            "Your account has used on another mobile, So we can't able to continue!",
                            this@YourTaskActivity,
                            "", "Logout"
                        )

                        Toast.makeText(this, "Incorrect data", Toast.LENGTH_SHORT).show()
                    } else if (response.status == "false") {
                        AlertDialogHelper.dismissAlertDialog()

                        Toast.makeText(this, response.message, Toast.LENGTH_SHORT).show()
                    } else {
                        AlertDialogHelper.dismissAlertDialog()

                        val tasks = response.tasks
                        if (!tasks.isNullOrEmpty()) {
                            val yourTaskAdapter = YourTaskAdapter(this, tasks, this)
                            binding.tasksRecyclerview.layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
                            binding.tasksRecyclerview.adapter = yourTaskAdapter
                            binding.tasksRecyclerview.visibility = View.VISIBLE
                            binding.noDataTextView.visibility = View.GONE
                        } else {
                            // Fallback in case tasks become null or empty due to some unexpected state
                            binding.tasksRecyclerview.visibility = View.GONE
                            binding.noDataTextView.visibility = View.VISIBLE
                        }
                    }


                } else {
                    Toast.makeText(this, "No response from server", Toast.LENGTH_SHORT).show()
                }
            })

        }else{
            Toast.makeText(this, "Enable Mobile Network", Toast.LENGTH_SHORT).show()
        }


    }

    override fun onBackPressed() {
        super.onBackPressed()
        // Handle any additional back press logic here if needed
    }

    override fun OnTaskStatusChanged(task: TaskModel) {
        Log.e("TAG", "OnTaskStatusChanged:::::::$task")

        val taskid = task.taskid
        val taskStatus = task.taskstatus
        val taskRemarks = task.remarks

        Log.e("TAG", "OnTaskStatusChanged:::::::::$taskid")
        Log.e("TAG", "OnTaskStatusChanged:::::::::$taskStatus")
        Log.e("TAG", "OnTaskStatusChanged:::::::::$taskRemarks")

        viewModel.yourTasks(GetSet.getUserid(), "put", taskid, taskStatus,taskRemarks, GetSet.getAccessToken()).observe(this, Observer { response ->
            if (response != null) {
                if (response.status == "error") {

                    AlertDialogHelper.showCustomAlertDialog(
                        this@YourTaskActivity,
                        "Your account has used on another mobile, So we can't able to continue!",
                        this@YourTaskActivity,
                        "", "Logout"
                    )

                    Toast.makeText(this, "Incorrect data", Toast.LENGTH_SHORT).show()
                } else if (response.status == "false") {
                    Toast.makeText(this, "False data", Toast.LENGTH_SHORT).show()
                } else {

                    val YourTaskAdapter = response.tasks?.let { YourTaskAdapter(this, it, this) }
                    binding.tasksRecyclerview.layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL,false)
                    binding.tasksRecyclerview.adapter = YourTaskAdapter
                    AlertDialogHelper.dismissAlertDialog()
                }
            } else {
                Toast.makeText(this, "No response from server", Toast.LENGTH_SHORT).show()
            }
        })

    }

    override fun iscontinue(choose: Boolean) {
        ClearData.clearSessionAndNavigateToLogin(context,Constants.LoggedOut)
    }
}
