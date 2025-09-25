package com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model

data class AttendanceReportResponse(
    val status: String,
    val totaldays: String,
    val reportsdetails: List<ReportDetail>
)
data class ReportDetail(
    val name: String,
    val present: String,
    val absent: String
)

