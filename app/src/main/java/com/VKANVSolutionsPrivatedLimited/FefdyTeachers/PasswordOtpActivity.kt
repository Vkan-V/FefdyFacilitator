package com.VKANVSolutionsPrivatedLimited.FefdyTeachers

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.lifecycle.Observer
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.databinding.ActivityPasswordOtpBinding

class PasswordOtpActivity : BaseActivity() , AlertDialogHelper.ClickListener{


    private lateinit var activityPasswordOtpBinding: ActivityPasswordOtpBinding
    lateinit var emailGlobal : String
    private  lateinit var viewModel :MainViewModel
    private var TAG = "PasswordOtpActivity"


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        activityPasswordOtpBinding = ActivityPasswordOtpBinding.inflate(layoutInflater)
        setContentView(activityPasswordOtpBinding.root)

        viewModel = createViewModel()

        emailGlobal = intent.getStringExtra("email")?:""

        Log.e(TAG, "onCreate:::::::emailintentvalue::$emailGlobal")

        activityPasswordOtpBinding.ReenterPassFieldLinear.visibility = View.GONE

        activityPasswordOtpBinding.backicon.setOnClickListener {
            onBackPressed()
        }

        activityPasswordOtpBinding.linearlayout.setOnClickListener {
            FefdyTeacherApplication.preventMultiClick(activityPasswordOtpBinding.linearlayout)

            val otp = activityPasswordOtpBinding.otp.text.toString()

         if (otp.isNullOrEmpty() || emailGlobal.isNullOrEmpty()) {
                activityPasswordOtpBinding.otp.error = "Your Otp is empty"
            } else {
                verifyOtp(emailGlobal, otp)
            }


        }


        activityPasswordOtpBinding.linearlayoutconfirm.setOnClickListener {
            FefdyTeacherApplication.preventMultiClick(activityPasswordOtpBinding.linearlayoutconfirm)

            val enteredPassword = activityPasswordOtpBinding.passwordedit.text.toString()
            val reEnteredPassword = activityPasswordOtpBinding.reenteredit.text.toString()
            val email = emailGlobal

            if (enteredPassword.isNullOrEmpty()) {
                activityPasswordOtpBinding.passwordedit.error = "Your password is empty"
            } else if (reEnteredPassword.isNullOrEmpty()) {
                activityPasswordOtpBinding.reenteredit.error = "Your Re-enter password is empty"
            } else if (enteredPassword != reEnteredPassword) {
                // Optionally check if both passwords match
                activityPasswordOtpBinding.reenteredit.error = "Passwords do not match"
            } else {
                // All checks passed, proceed with updating the password
                UpdatePassword(email, enteredPassword, reEnteredPassword)
            }

        }

    }

    override fun onBackPressed() {
        super.onBackPressed()
        finish()
    }


    private fun UpdatePassword(email: String, enteredpassword: String, reEnteredPassWord: String) {


        AlertDialogHelper.showAlertDialog(this)

        viewModel.updatePassword(email, enteredpassword,reEnteredPassWord )

            .observe(this, Observer { response ->
                if (response != null ) {

                    if (response.get("status").equals("error")) {
                        AlertDialogHelper.dismissAlertDialog()
                        AlertDialogHelper.showCustomAlertDialog(
                            this@PasswordOtpActivity,
                            "Your account has used on another mobile, So we can't able to continue!",
                            this@PasswordOtpActivity,
                            "", "Logout"
                        )

                    } else if (response.get("status").equals("false")) {

                        Toast.makeText(this@PasswordOtpActivity, response.get("message"), Toast.LENGTH_SHORT).show()
                        AlertDialogHelper.dismissAlertDialog()


                    } else{

                        Toast.makeText(this@PasswordOtpActivity, response.get("message"), Toast.LENGTH_SHORT).show()
                        val intent = Intent(this@PasswordOtpActivity, LoginActivity::class.java)
                        startActivity(intent)
                        finish()
                        AlertDialogHelper.dismissAlertDialog()

                    }


                } else {
                    // Handle no response or error
                    Toast.makeText(this, "No response from server", Toast.LENGTH_SHORT).show()
                }
            })

    }

    private fun verifyOtp(email: String, otp: String) {

        Log.e(TAG, "verifyOtp:email::::$email")
        Log.e(TAG, "verifyOtp:::otp::$otp")

        AlertDialogHelper.showAlertDialog(this)


        viewModel.verifyotp(email, otp)
            .observe(this, Observer { response ->

                Log.e(TAG, "verifyOtp:::::::response$response")
                if (response != null ) {

                    if (response.get("status").equals("error")) {
                        AlertDialogHelper.dismissAlertDialog()
                        AlertDialogHelper.showCustomAlertDialog(
                            this@PasswordOtpActivity,
                            "Your account has used on another mobile, So we can't able to continue!",
                            this@PasswordOtpActivity,
                            "", "Logout"
                        )

                    } else if (response.get("status").equals("false")) {

                        AlertDialogHelper.dismissAlertDialog()
                        Toast.makeText(this, response.get("message"), Toast.LENGTH_SHORT).show()


                    } else{

                        Toast.makeText(this, response.get("message"), Toast.LENGTH_SHORT).show()

                        AlertDialogHelper.dismissAlertDialog()
                        activityPasswordOtpBinding.editFieldLinear.visibility= View.GONE
                        activityPasswordOtpBinding.ReenterPassFieldLinear.visibility= View.VISIBLE

                    }


                } else {
                    // Handle no response or error
                    Toast.makeText(this, "No response from server", Toast.LENGTH_SHORT).show()
                }
            })


    }

    override fun iscontinue(choose: Boolean) {



    }


}