package com.VKANVSolutionsPrivatedLimited.FefdyTeachers

import android.annotation.SuppressLint
import android.app.Dialog
import android.content.ContentValues
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.AlertDialogHelper.showCustomAlertDialog
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.databinding.ActivityLoginBinding
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.databinding.ActivitySplashBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class LoginActivity : BaseActivity(), AlertDialogHelper.ClickListener {

    lateinit var activityLoginBinding: ActivityLoginBinding

    lateinit var username: String
    lateinit var password: String
    lateinit var devicetoken: String
    private var apiRepository = ApiRepository()

    private lateinit var viewModel : MainViewModel
    private var TAG = "LoginActivity"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        activityLoginBinding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(activityLoginBinding.root)
        apiRepository = ApiRepository()

        viewModel = createViewModel()

        devicetoken = PrefUtils.getString("devicetoken", "").toString()

        Log.e("TAG", "onCreate::::devicetoken::$devicetoken")



        activityLoginBinding.login.setOnClickListener {
            FefdyTeacherApplication.preventMultiClick(activityLoginBinding.login)
            FefdyTeacherApplication.hideKeyboardFromLayout(activityLoginBinding.passwordlay)
            username = activityLoginBinding.username.text.toString().trim()
            password = activityLoginBinding.password.text.toString().trim()
            Log.e(ContentValues.TAG, "onCreate::::::::username:$username")
            Log.e(ContentValues.TAG, "onCreate::::::::password:$password")
            Log.e(ContentValues.TAG, "onCreate::::::::devicetoken:$devicetoken")
            Log.e("TAG", "onCreate::::devicetoken::$devicetoken")

            if (username.isEmpty()) {
                activityLoginBinding.username.error = "Your username is empty"
            } else if (password.isEmpty()) {
                activityLoginBinding.password.error = "Your password is empty"
            } else {
                if (isNetworkAvailable()) {

                    Log.e(TAG, "onCreate:::::devcicetoken when click login btn::::$devicetoken")
                    loginApi(username, password, devicetoken, "1")
                    AlertDialogHelper.showAlertDialog(this)
                } else {
                    CallNetwork()
                }
            }
        }


        activityLoginBinding.forgotlay.setOnClickListener {
            FefdyTeacherApplication.preventMultiClick(activityLoginBinding.forgotlay)
            if (isNetworkAvailable()) {
                showForgotDialog()
            } else {
                CallNetwork()
            }
        }


    }


    private fun loginApi(username: String, password: String, devicetoken: String, logfornext: String) {
        Log.e(ContentValues.TAG, "loginApi:::::params:::::$devicetoken")
        Log.e(
            ContentValues.TAG,
            "loginApi:::::::username:" + username + "password:" + password + "devicetoken:" + devicetoken
        )
        CoroutineScope(Dispatchers.Main).launch {
            val result = apiRepository.login(username, password, devicetoken, logfornext)
            Log.e(ContentValues.TAG, "loginApi::::::response::$result")
            if (result != null) {
                result.let {
                    if (result.status.equals("true", ignoreCase = true)) {

                        GetSet.setUserid(result.userid)
                        GetSet.setAccessToken(result.token)
                        GetSet.setSchoolName(result.school_name)
                        GetSet.setName(result.name)

                        Log.e("TAG", "loginApi::::::name"+ result.name )
                        Log.e("TAG", "loginApi::::::schoolname"+ result.school_name )

                        PrefUtils.save("isLoggedIn", true)
                        PrefUtils.save("userid", result.userid ?: "")
                        PrefUtils.save("token", result.token ?: "")

                        PrefUtils.save("name", result.name ?: "")
                        PrefUtils.save("schoolname", result.school_name ?: "")

                        /* PrefUtils.save("username", result.username?:"")
                         PrefUtils.save("name", result.name?:"")*/

                        val intent = Intent(this@LoginActivity, MainActivity::class.java)
                        startActivity(intent)
                        finish()


                    } else if (result.status.equals("false", ignoreCase = false)) {
                        Log.e(ContentValues.TAG, "loginApi:::::::false::::::${result.status}")
                        Log.e(ContentValues.TAG, "loginApi:::::::message::::::${result.message}")
                        AlertDialogHelper.dismissAlertDialog()
                        Toast.makeText(this@LoginActivity, result.message, Toast.LENGTH_SHORT)
                            .show()
                    } else if (result.status.equals("error")) {
                        Log.e(ContentValues.TAG, "loginApi:::::::false:::::: ${result.status}")
                        Log.e(ContentValues.TAG, "loginApi:::::::message::::::${result.message}")
                        AlertDialogHelper.dismissAlertDialog()
                        showCustomAlertDialog(
                            this@LoginActivity,
                            "You are currently logged in on another device. If you continue, you will be logged out from that device. Do you want to continue?",
                            this@LoginActivity,
                            "login",
                            "Continue"
                        )
                    }


                } ?: run {
                    // Handle error or null response
                }
            }
        }
    }



    @SuppressLint("MissingInflatedId")
    private fun showForgotDialog() {

        val dialogView = LayoutInflater.from(this).inflate(R.layout.forgotpassword, null)
        val linearLay = dialogView.findViewById<LinearLayout>(R.id.linearlayout)
      //  val cancellay = dialogView.findViewById<LinearLayout>(R.id.cancelButtonLayout)
        val mail = dialogView.findViewById<EditText>(R.id.usermail)

        mail.hint = "Enter Email"


        //cancellay.visibility = View.GONE

        val builder = AlertDialog.Builder(this)
            .setView(dialogView)
            .setCancelable(true)
            .create()


        builder.setOnShowListener {
            linearLay.setOnClickListener {
                FefdyTeacherApplication.preventMultiClick(linearLay)
                val email = mail.text.toString()
                if (email.isEmpty()) {
                    Toast.makeText(this@LoginActivity, "Email is Empty", Toast.LENGTH_SHORT).show()
                } else {
                    forgotApi(email, builder)
                    AlertDialogHelper.showAlertDialog(this)
                }
            }
        }

        builder.setOnCancelListener {
            builder.dismiss()
        }

        builder.show()
    }


    private fun forgotApi(email: String, dialog: Dialog){

        AlertDialogHelper.showAlertDialog(this)

        viewModel.forgotpassword(email)
            .observe(this, Observer { response ->

                Log.e(TAG, "forgotApi::::::::response$response")
                if (response != null ) {

                    if (response.get("status").equals("error")) {
                        AlertDialogHelper.dismissAlertDialog()
                        showCustomAlertDialog(
                            this@LoginActivity,
                            "Your account has used on another mobile, So we can't able to continue!",
                            this@LoginActivity,
                            "", "Logout"
                        )

                    } else if (response.get("status").equals("false")) {
                        AlertDialogHelper.dismissAlertDialog()
                        Toast.makeText(this, response.get("message"), Toast.LENGTH_SHORT).show()


                    } else{
                        AlertDialogHelper.dismissAlertDialog()
                        val intent = Intent(this@LoginActivity,PasswordOtpActivity::class.java)
                        intent.putExtra("email",email)
                        startActivity(intent)
                        finish()
                        Toast.makeText(this@LoginActivity, response.get("message"), Toast.LENGTH_LONG).show()
                        dialog.dismiss()

                    }



                } else {
                    // Handle no response or error
                    Toast.makeText(this, "No response from server", Toast.LENGTH_SHORT).show()
                }
            })


    }


/*
    private fun ForgotApiCall(email: String, dialog: Dialog) {
        Log.e(ContentValues.TAG, "fetchDataFromApi:::::::::::::username +$email")
        CoroutineScope(Dispatchers.Main).launch {
            val result = apiRepository.ForgotPassword(email)
            AlertDialogHelper.dismissAlertDialog()
            if (result != null) {
                result.let {
                    if (result.get("status").equals("true")) {

                        Log.e(TAG, "ForgotApiCall:::::::::message: "+ result.get("message") )
                        Log.e(TAG, "ForgotApiCall:::::::::status:"+ result.get("status"))
                        Log.e(TAG, "ForgotApiCall:::::::::resuly:$result")

                        val intent = Intent(this@LoginActivity, PasswordActivity::class.java)
                        intent.putExtra("email",email)
                        startActivity(intent)
                        Toast.makeText(this@LoginActivity, result.get("message"), Toast.LENGTH_SHORT).show()
                        dialog.dismiss()
                    } else if (result.get("status").equals("false")) {

                        Log.e(TAG, "ForgotApiCall:::::::::message: "+ result.get("message") )
                        Log.e(TAG, "ForgotApiCall:::::::::status:"+ result.get("status"))

                        Toast.makeText(
                            this@LoginActivity,
                            result.get("message"),
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                } ?: run {
                    // Handle error or null response
                }
            }
        }
    }
*/







    override fun iscontinue(choose: Boolean) {

        Log.e(ContentValues.TAG, "iscontinue:::::::::: $choose")
        loginApi(username, password, devicetoken, "0")

    }

}