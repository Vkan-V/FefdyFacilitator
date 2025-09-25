package com.VKANVSolutionsPrivatedLimited.FefdyTeachers



data class TimeTableModel(val status : String, val message : String, val yourclassroom : List<Yourclassroom>, val otherclassroom : List<Otherclassroom>)

data class  Yourclassroom(
     val period: String,
     val from: String,
     val to : String,
     val subject : String,
     val teachername : String
)

data class  Otherclassroom(
    val period: String,
    val from: String,
    val to : String,
    val standard : String,
    val section : String
)




