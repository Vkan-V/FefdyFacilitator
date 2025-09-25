package com.VKANVSolutionsPrivatedLimited.FefdyTeachers



data class SyllabusStatusResponse( val status: String, val list: List<SyllabusStatusModel>)

data class SyllabusStatusModel(val chapter : String, var status :String,val chapterid :String)
