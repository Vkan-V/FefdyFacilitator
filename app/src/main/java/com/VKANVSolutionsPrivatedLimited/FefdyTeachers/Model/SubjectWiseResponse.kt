package com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model

data class SubjectWiseResponse(
    val status: String,
    val reports: List<Report>
)

data class Report(
    val studentname: String,
    val studentId: Int,
    val subject: String,
    val activitiesplayed: Int
)

