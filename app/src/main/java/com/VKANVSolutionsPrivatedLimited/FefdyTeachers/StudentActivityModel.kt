package com.VKANVSolutionsPrivatedLimited.FefdyTeachers

/*
data class StudentActivityModel(val studentname : String , val activity : String)*/


//For Classwise model,

data class ActivityReportResponse (val status : String, val reports: List<StudentActivityModel>)

data class StudentActivityModel(
    val studentname: String,
    val studentId: String,
    val subjectdetail: List<SubjectDetail>,
    /*val activitiesplayed : String*/
)

data class SubjectDetail(
    val subjectName: String,
    val subjectPlayed: String
)



/*
data class ActivityReportResponse (val status : String, val reports: List<StudentActivityModel>)

data class StudentActivityModel(
    val studentname: String,
    val studentId: String,
    val subject: String,
    val activitiesplayed : String
)

data class SubjectDetail(
    val subjectName: String,
    val subjectPlayed: String
)

*/

