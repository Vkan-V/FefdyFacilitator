package com.VKANVSolutionsPrivatedLimited.FefdyTeachers

import android.content.Context
import android.content.Intent
import android.widget.Toast

object ClearData {
    fun clearSessionAndNavigateToLogin(context: Context, message: String?) {
        PrefUtils.save("isLoggedIn", false)
        PrefUtils.save("token", "")
        PrefUtils.save("schoolname", "")
        PrefUtils.save("name", "")
        PrefUtils.save("schoolname", "")
        PrefUtils.save("userid", "")
        PrefUtils.save("IsFirstTimeClosed", false)


        val intent = Intent(context, LoginActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        context.startActivity(intent)


        message?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
        }

    }

}