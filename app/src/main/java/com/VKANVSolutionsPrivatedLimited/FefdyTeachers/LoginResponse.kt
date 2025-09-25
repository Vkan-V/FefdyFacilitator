package com.VKANVSolutionsPrivatedLimited.FefdyTeachers

import com.google.gson.annotations.SerializedName

data class LoginResponse(
    @SerializedName("status")
    val status: String,
    @SerializedName("message")
    val message: String,
    @SerializedName("user_id")
    val userid: String,
    @SerializedName("accesstoken")
    val token: String,
    @SerializedName("name")
    val name: String,
    @SerializedName("school_name")
    val school_name: String,
)