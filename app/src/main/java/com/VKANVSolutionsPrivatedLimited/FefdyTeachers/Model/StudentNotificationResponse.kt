package com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model

import com.google.gson.annotations.SerializedName

data class StudentNotificationResponse(val status :String, val message:String , val tokens : List<String>)

/*
data class StudentNotificationResponse(
    @SerializedName("status") val status: String,
    @SerializedName("test_file") val testFile: List<String>
)
*/

