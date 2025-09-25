package com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model


data class StudentResponse(
    val status: String,
    val studentlist: List<Student>
)


data class Student(
    val id: Int,
    val name: String,
    val standard: String,
    val section: String,
    var isChecked: Boolean = false

)


data class StudentAttendanceResponse ( val status :String, val studentlist : List<Studentlist>)


data class Studentlist(
    val id: Int,
    val name: String,
    val standard: String,
    val section: String,
    var status: String,
    var isChecked: Boolean = false

)


