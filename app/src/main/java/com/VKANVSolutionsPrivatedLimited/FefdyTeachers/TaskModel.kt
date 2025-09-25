package com.VKANVSolutionsPrivatedLimited.FefdyTeachers



data class YourTaskModel( val status: String , val message : String , val tasks: List<TaskModel>?)

data class TaskModel(val taskname :String, var taskstatus : String, val taskid : String, var remarks : String)
