package com.VKANVSolutionsPrivatedLimited.FefdyTeachers

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.media.MediaPlayer
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.util.Log
import android.view.LayoutInflater
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.databinding.ActivitySplashBinding
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.UpdateAvailability
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SplashActivity : AppCompatActivity(), NetworkMonitor.NetworkCallback {
    private val SPLASH_DELAY: Long = 5000 // 3 seconds delay
    var mediaPlayer: MediaPlayer? = null
    lateinit var activitySplashBinding: ActivitySplashBinding
    var dialog: AlertDialog? = null
    var isNetworkAvailable: Boolean = false
    private lateinit var job: Job
    var isLoggedIn = false
    lateinit var userid: String
    private lateinit var networkMonitor: NetworkMonitor
    var accesstoken = ""
    private val handler = Handler(Looper.getMainLooper())
    lateinit var alertDialogBuilder: androidx.appcompat.app.AlertDialog
    private val TAG = "SplashActivity"
    private var isReturningFromUpdate = false

    companion object {
        private const val REQUEST_CODE_UPDATE = 100
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        activitySplashBinding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(activitySplashBinding.root)

        activitySplashBinding.lottieAnimationView.setAnimation(R.raw.loading_splash)
        activitySplashBinding.lottieAnimationView.playAnimation()

        networkMonitor = NetworkMonitor(this, this)
        networkMonitor.startNetworkCallback()
        mediaPlayer = MediaPlayer()

        isLoggedIn = PrefUtils.getBoolean("isLoggedIn", false)
        accesstoken = PrefUtils.getString("token", "").toString()
        userid = PrefUtils.getString("userid", "").toString()

        Log.e(TAG, "onCreate::::::::isloggedIn::$isLoggedIn")
        Log.e(TAG, "onCreate::::::::accesstoken::$accesstoken")
        Log.e(TAG, "onCreate::::::::userid::$userid")



        val message = intent.getStringExtra("message")
        if (message != null) {
            Log.e(FefdyTeacherApplication.TAG, "onCreate:::::::::::InMainActivity$message")

        }


    }

    override fun onResume() {
        super.onResume()

        if (isReturningFromUpdate) {
            isReturningFromUpdate = false
            return
        }


        job = CoroutineScope(Dispatchers.Main).launch {
            Log.e("TAG", "onResume:::::::::: ")
            while (true) {
                Log.e("TAG", "onResume::::1111:::::: ")
                checkForInAppUpdate()
                delay(2000)
            }
        }

        if (!isNetworkAvailable) {
            dialog = AlertDialog.Builder(this)
                .setTitle("Network Error")
                .setMessage("No Internet connection available. Please check your settings.")
                .setPositiveButton("Settings") { dialog, which ->
                    startActivity(Intent(Settings.ACTION_SETTINGS))
                }
                .setCancelable(false)
                .show()// Note: create() instead of show()
        }

    }


    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == REQUEST_CODE_UPDATE) {
            if (resultCode != Activity.RESULT_OK) {
                Log.e("TAG", "Update flow failed! Result code: $resultCode")
                isReturningFromUpdate = true
                RedirectionMethod()
            } else {
                Log.e("TAG", "Update flow completed successfully!")
            }
        }
    }





    fun checkForInAppUpdate() {
        val appUpdateManager = AppUpdateManagerFactory.create(this)

        val appUpdateInfoTask = appUpdateManager.appUpdateInfo
        Log.e("TAG", "checkForAppUpdate: Task initiated")

        appUpdateInfoTask.addOnSuccessListener { appUpdateInfo ->

            if (appUpdateInfo.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE &&
                appUpdateInfo.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE)) {
                Log.e("TAG", "Immediate update available. Starting update flow.")

                appUpdateManager.startUpdateFlowForResult(
                    appUpdateInfo,
                    AppUpdateType.IMMEDIATE,
                    this,
                    REQUEST_CODE_UPDATE
                )
            } else {
                Log.e("TAG", "No updates available or immediate update not allowed.")
                RedirectionMethod()
            }
        }.addOnFailureListener { exception ->
            Log.e("TAG", "Failed to fetch AppUpdateInfo: ${exception.message}")
            RedirectionMethod()
        }
    }






    fun RedirectionMethod() {

        Log.e(TAG, "RedirectionMethod::::::::funStart" )
        if (isNetworkAvailable) {
            job.cancel()
            Log.e("TAG", "onCreate::::splash:::")
            dialog?.dismiss()
            val intent = intent
            if (intent.hasExtra("type") && isLoggedIn) {
                // Extract data from the notification payload
                Log.e("splash", "onCreate::::::::::closed ifff condition")
                Log.e(TAG, "RedirectionMethod::::::::::iff" )
                val notificationtype = intent.getStringExtra("type")
                val studentId = intent.getStringExtra("studentid")
                val studentName = intent.getStringExtra("studentname")
                Log.e("TAG", "onCreate::::::notoficationdata::11$notificationtype")
                Log.e("TAG", "onCreate::::::notoficationdata::22$studentId")
                Log.e("TAG", "onCreate::::::notoficationdata::33$studentName")
                val intent = Intent(this@SplashActivity, MainActivity::class.java)
                intent.putExtra("from", notificationtype)
                intent.putExtra("studentid",studentId)
                intent.putExtra("studentname",studentName)
                startActivity(intent)
                finish()
            }else if (isLoggedIn){

                Log.e(TAG, "RedirectionMethod:::::::::elseif" )

                handler.postDelayed({
                    val intent = Intent(this@SplashActivity, MainActivity::class.java)
                    startActivity(intent)
                    finish()
                }, SPLASH_DELAY)

            } else {
                Log.e(TAG, "RedirectionMethod::::::::else" )
                handler.postDelayed({
                    val intent = Intent(this@SplashActivity, LoginActivity::class.java)
                    startActivity(intent)
                    finish()
                }, SPLASH_DELAY)
            }
        } else {
            Log.e("TAG", "onCreate::+++++::splash:::")
        }
    }

    override fun onPause() {
        super.onPause()
        job.cancel()
    }

    override fun onNetworkAvailable() {
        isNetworkAvailable = true
    }

    override fun onNetworkLost() {
        isNetworkAvailable = false
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacksAndMessages(null)
    }
}
