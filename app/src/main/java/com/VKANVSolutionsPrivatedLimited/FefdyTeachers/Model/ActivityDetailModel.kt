package com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model



data class ActivityDetailModel(
    val status: String,
    val studentwisedetails: List<StudentWiseDetailModel>
)

data class StudentWiseDetailModel(
    val activity: String,
    val points: String,
    val stars: String,
    val responsetime: String,
    val nooftimes: String,
    val nooftimesdetail: List<NumberofDetails>,
)

data class NumberofDetails(val points :String, val stars :String, val responsetime: String, val date :String)
