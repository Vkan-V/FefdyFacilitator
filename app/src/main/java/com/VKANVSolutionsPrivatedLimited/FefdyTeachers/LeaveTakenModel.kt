package com.VKANVSolutionsPrivatedLimited.FefdyTeachers

data class LeaveRequestModel(val status: String, val message: String, val leavedetails : List<LeaveTakenModel>)

data class LeaveTakenModel (val leavetype :String,val fromdate :String,val todate : String,val status :String)