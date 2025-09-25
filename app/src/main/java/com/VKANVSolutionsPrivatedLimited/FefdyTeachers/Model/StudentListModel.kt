package com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model

data class StudentListModel(val status :String, val studentslist: List<StudentsList>)

data class StudentsList(val studentid :String, val studentname : String, val standard :String, val section: String , val unread_chat_count:String)
