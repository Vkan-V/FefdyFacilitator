package com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model

data class NotificationResponse(val status : String ,val messages : List<Messages>)

data class Messages(val id : String, val from_usertype : String, val title : String, val message : String, val received_time : String )
