package com.VKANVSolutionsPrivatedLimited.FefdyTeachers

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.databinding.ActivityPushNotificationBinding

class NotificationActivity : BaseActivity(), AlertDialogHelper.ClickListener {

    lateinit var binding: ActivityPushNotificationBinding
    private lateinit var viewModel: MainViewModel
    private val TAG = "NotificationActivity"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityPushNotificationBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applyInsetsToAppBar( binding.appBarLayout)

        viewModel = createViewModel()

        binding.backicon.setOnClickListener {
            onBackPressed()
        }


        if (isNetworkAvailable()){

            AlertDialogHelper.showAlertDialog(this)

            Log.e(TAG, "onCreate:::::::"+ GetSet.getAccessToken() )

            viewModel.notification(GetSet.getUserid(), GetSet.getAccessToken())
                .observe(this, Observer { response ->
                    if (response != null) {
                        Log.e("TAG", "onCreate::::::::ActivityRes::$response")
                        if (response.status == "error") {


                            AlertDialogHelper.dismissAlertDialog()
                            AlertDialogHelper.showCustomAlertDialog(
                                this@NotificationActivity,
                                "Your account has used on another mobile, So we can't able to continue!",
                                this@NotificationActivity,
                                "", "Logout"
                            )

                        } else if (response.status == "false") {
                            AlertDialogHelper.dismissAlertDialog()
                            Toast.makeText(this, "False data", Toast.LENGTH_SHORT).show()
                        } else {
                            AlertDialogHelper.dismissAlertDialog()
                            Log.e("TAG", "onCreate::::::::$response")

                            if (response.messages.isNullOrEmpty()){
                                Toast.makeText(this, "There is no notification data", Toast.LENGTH_SHORT).show()
                            }else{
                                val NotificationAdapter = NotificationAdapter(response.messages)
                                binding.pushrecyclerview.layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
                                binding.pushrecyclerview.adapter = NotificationAdapter
                            }


                        }
                    } else {
                        AlertDialogHelper.dismissAlertDialog()
                        Toast.makeText(this, "No response from server", Toast.LENGTH_SHORT).show()
                    }


                })


        } else{
            Toast.makeText(this, "Enable mobile network", Toast.LENGTH_SHORT).show()
        }





    }

    override fun onBackPressed() {
        super.onBackPressed()
    }

    override fun iscontinue(choose: Boolean) {

        ClearData.clearSessionAndNavigateToLogin(this,Constants.LoggedOut)

    }

}