package com.VKANVSolutionsPrivatedLimited.FefdyTeachers

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.util.Log
import android.view.View
import android.view.WindowManager
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
/*import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.FefdyApplication.Companion.TAG*/
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.io.PrintWriter
import java.io.StringWriter


open class BaseActivity : AppCompatActivity(), NetworkMonitor.NetworkCallback {

    private var bottomSheetShown = false
    private var timerJob: Job? = null



    public val handleAppCrash = Thread.UncaughtExceptionHandler { thread, e ->
        val result = StringWriter()
        val printWriter = PrintWriter(result)
        e.printStackTrace(printWriter)
        printWriter.close()
        val arr = e.stackTrace
        val report = StringBuilder("${e.toString()}\n\n")
        report.append("--------- Stack trace ---------\n\n")
        arr.forEach {
            report.append("    ").append(it.toString()).append("\n")
        }
        report.append("-------------------------------\n\n")
        report.append("--------- Cause ---------\n\n")
        val cause = e.cause
        if (cause != null) {
            report.append("${cause.toString()}\n\n")
            val causeArr = cause.stackTrace
            causeArr.forEach {
                report.append("    ").append(it.toString()).append("\n")
            }
        }
        report.append("-------------------------------\n\n")
        sendEmail(report.toString())
    }



    private lateinit var networkMonitor: NetworkMonitor
    private var dialog: AlertDialog? = null
    var NetworkAvailable: Boolean = false
    var isLoggedIn = false
    var isFirstTimeClosed = false




    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.e("TAG", "onCreate:::baseactivity::::::")
        networkMonitor = NetworkMonitor(this, this)
        networkMonitor.startNetworkCallback()
        setupNetworkAlertDialog()

        NotificationHelper.createNotificationChannel(this)



        isLoggedIn = PrefUtils.getBoolean("isLoggedIn",false)
        Log.e("TAG", "onCreate:::::::isLoggedInBaseActivity$isLoggedIn")


        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)


        //Prevent screenshots and screen recording

       /* getWindow().setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE);*/



        // Set custom UncaughtExceptionHandler
        Thread.setDefaultUncaughtExceptionHandler(handleAppCrash)
    }




    fun CallNetwork() {
        networkMonitor.startNetworkCallback()
    }

    fun createViewModel(): MainViewModel {
        val repository = DataRepository() // Create your Repository instance here
        val factory = MainViewModelFactory(application, repository)
        return ViewModelProvider(this, factory).get(MainViewModel::class.java)
    }

    fun applyInsetsToAppBar(appBarLayout: View) {
        ViewCompat.setOnApplyWindowInsetsListener(appBarLayout) { view, insets ->
            val systemBarsInsets = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(
                view.paddingLeft,
                systemBarsInsets.top, // apply top inset
                view.paddingRight,
                view.paddingBottom
            )
            insets
        }
    }

    fun applyInsetsToBottomView(bottomView: View) {
        ViewCompat.setOnApplyWindowInsetsListener(bottomView) { view, insets ->
            val systemBarsInsets = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(
                view.paddingLeft,
                view.paddingTop,
                view.paddingRight,
                systemBarsInsets.bottom // apply bottom inset
            )
            insets
        }
    }




    override fun onResume() {
        super.onResume()
        Log.e("TAG", "onCreate:::baseactivity:::resume::: ")
        CallNetwork()

        if (timerJob == null || timerJob?.isCancelled == true) {
            timerJob = lifecycleScope.launch {
                // startTimer()
            }
        }
    }


    override fun onNetworkAvailable() {
        NetworkAvailable = true
        Log.e("TAG", "onCreate:::baseactivity:::11::: ")
        // Handle network available state if needed
        dialog?.dismiss()
    }


    override fun onNetworkLost() {
        NetworkAvailable = false
        Log.e("TAG", "onCreate:::baseactivity:::22::: ")
        if (!isFinishing) { // Check if the activity is finishing or not
            runOnUiThread {
                if (!isFinishing) { // Double check before showing the dialog
                    dialog?.show()
                }
            }
        }
    }

    override fun onPause() {
        super.onPause()
        networkMonitor.stopNetworkCallback() // Unregister callback when activity pauses
    }


    /*
        override fun onNetworkLost() {
            NetworkAvailable = false
            Log.e("TAG", "onCreate:::baseactivity:::22::: ")
            if (!isFinishing) { // Check if the activity is finishing or not
                runOnUiThread {
                    dialog?.show()
                }
            }
        }
    */


    override fun onDestroy() {
        super.onDestroy()
        networkMonitor.stopNetworkCallback()

    }




    private fun setupNetworkAlertDialog() {
        dialog = AlertDialog.Builder(this)
            .setTitle("Network Error")
            .setMessage("No Internet connection available. Please check your settings.")
            .setPositiveButton("Settings") { dialog, which ->
                startActivity(Intent(Settings.ACTION_SETTINGS))
            }
            .setCancelable(false)
            .setNegativeButton("Cancel") { dialog, which ->
                Log.e("TAG", "Dialog cancelled")
                dialog.dismiss()
            }
            .create()  // Note: create() instead of show()
    }


    fun isNetworkAvailable(): Boolean {
        return NetworkAvailable
    }



    // For Crash Report
    private fun sendEmail(crash: String) {
        Log.e("TAG", "sendEmail::::::::::::::: $crash")
        try {
            val reportContent = "\n\n" +
                    "DEVICE OS VERSION CODE: ${Build.VERSION.SDK_INT}\n" +
                    "DEVICE VERSION CODE NAME: ${Build.VERSION.CODENAME}\n" +
                    "DEVICE NAME: ${getDeviceNameModel()}\n" +
                    "VERSION CODE: ${"01"}\n" +
                    "VERSION NAME: ${"1.8"}\n" +
                    "PACKAGE NAME: ${"com.VKANVSolutionsPrivatedLimited.FefdyTeachers"}\n" +
                    "BUILD TYPE: ${"debug"}\n\n\n" +
                    crash


            val emailIntent = Intent(Intent.ACTION_SEND)
            emailIntent.type = "message/rfc822"
            emailIntent.putExtra(Intent.EXTRA_EMAIL, arrayOf("vkanvsolutionstore@gmail.com"))
            emailIntent.putExtra(Intent.EXTRA_SUBJECT, "Crash Report")
            emailIntent.putExtra(Intent.EXTRA_TEXT, reportContent)


            // Check if there's an email client available
            if (emailIntent.resolveActivity(packageManager) != null) {
                // Start email intent
                startActivity(Intent.createChooser(emailIntent, "Email"))
            } else {
                Log.e("TAG", "No email client installed")
            }
        } catch (e: Exception) {
            Log.e("TAG", "sendEmail: ${e.message}")
        }
    }



    private fun getDeviceNameModel(): String {
        val manufacturer = Build.MANUFACTURER
        val model = Build.MODEL
        return "$manufacturer $model"
    }




}
