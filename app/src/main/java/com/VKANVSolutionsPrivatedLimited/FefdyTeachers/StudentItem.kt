package com.VKANVSolutionsPrivatedLimited.FefdyTeachers

import java.io.Serializable

sealed class StudentItem :Serializable {
    data class Name(val studentName: String, val studentid :String) : StudentItem()  // For the first screen
    data class Topic( val topicName: String, val topicId :String) : StudentItem()  // For the second screen
}
