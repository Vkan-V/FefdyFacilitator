package com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model

data class StudentNotificationRequest(
    val token: String,
    val standard: String,
    val section: String,
    val title: String,
    val message: String,
    val student: List<String>,

)

