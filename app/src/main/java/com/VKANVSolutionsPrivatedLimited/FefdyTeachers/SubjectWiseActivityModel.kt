package com.VKANVSolutionsPrivatedLimited.FefdyTeachers

data class SubjectWiseActivityModel(
    val name: String,
    val activityplayed: String,
    val details: List<ActivityDetail>
)

data class ActivityDetail(
    val activityname: String,
    val subject: String,
    val stars: String,
    val score: String,
    val responsetime: String,
    val nooftimes: String
)

