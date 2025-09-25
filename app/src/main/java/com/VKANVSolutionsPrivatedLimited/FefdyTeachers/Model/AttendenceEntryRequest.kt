package com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model

data class AttendenceEntryRequest(val token :String,val standard :String, val section :String, val data: List<StudentAttendance>, val date: String)

data class StudentAttendance(val studentId: String, val status: String)