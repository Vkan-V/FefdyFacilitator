package com.VKANVSolutionsPrivatedLimited.FefdyTeachers

import android.annotation.SuppressLint
import android.app.Activity
import android.app.Application
import android.content.Context
import android.os.Handler
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner

class FefdyTeacherApplication : Application(), LifecycleEventObserver {

    companion object {
        val TAG = FefdyTeacherApplication::class.java.simpleName


        @SuppressLint("StaticFieldLeak")
        private var mCurrentActivity: Activity? = null
        private var isAppOpened: Boolean = false

        @SuppressLint("StaticFieldLeak")
        @Volatile
        private var mInstance: FefdyTeacherApplication? = null
        lateinit var mContext: Context

        @Synchronized
        fun getInstance(mContext: Context): FefdyTeacherApplication? {
            mInstance ?: synchronized(this) {
                this.mContext = mContext
                if (mInstance == null) {
                    mInstance = FefdyTeacherApplication()
                } else {
                    mInstance as FefdyTeacherApplication
                }
            }
            return mInstance
        }

        fun setCurrentActivity(activity: Activity?) {
            mCurrentActivity = activity
        }

        fun getCurrentActivity(): Activity? {
            return mCurrentActivity
        }

        fun preventMultiClick(view: View) {
            view.isEnabled = false
            Handler().postDelayed(Runnable { view.isEnabled = true }, 500)
        }

     /*   //Live Url
        const val prefixurl = "https://fefdygo.com/public/"
        const val videoprefixurl = "https://fefdygames.com/erpvideos/"*/


        // Image Prefix URl
        // Live Url
        const val prefixurl = "https://file.fefdygo.com/"

        // Dev Url
//        const val prefixurl = "https://staging-files.fefdygo.com/"

             //Dev Url
//             const val prefixurl = "https://fefdygo.com/public/"
//             const val videoprefixurl = "https://fefdygames.com/erpvideos/"





        fun hideKeyboardFromLayout(layout: View) {
            val inputMethodManager =
                layout.context.getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
            inputMethodManager.hideSoftInputFromWindow(layout.windowToken, 0)
        }


        fun hideKeyboardFromLayout(layout: EditText) {
            val inputMethodManager =
                layout.context.getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
            inputMethodManager.hideSoftInputFromWindow(layout.windowToken, 0)
        }

    }

    override fun onCreate() {
        super.onCreate()
        mContext = applicationContext
        mInstance = this
        isAppOpened = true
        ProcessLifecycleOwner.get().lifecycle.addObserver(this);
        PrefUtils.init(mContext)
        PrefUtils.init(this)
        NotificationHelper.createNotificationChannel(this)
    }



    override fun onStateChanged(source: LifecycleOwner, event: Lifecycle.Event) {

    }

}