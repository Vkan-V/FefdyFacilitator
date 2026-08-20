package com.VKANVSolutionsPrivatedLimited.FefdyTeachers


// ---------- notification/historyList ----------

data class NotificationHistoryResponse(
    val status: String,
    val notification_list: List<NotificationHistoryItem>?
)

data class NotificationHistoryItem(
    val notification_id: Int,
    val sending_type: String,
    val standard: String,
    val section: String,
    val title: String,
    val message: String,
    val sent_date: String,
    val sent_time: String,
    val file_url: List<String>?
)

// ---------- notification/getStudentList ----------

data class StudentListResponse(
    val status: String,
    val standard: String?,
    val section: String?,
    val sending_type: String?,
    val title: String?,
    val message: String?,
    val sent_date: String?,
    val sent_time: String?,
    val file_url: List<String>?,
    val viewed_students: List<String>?,
    val viewed_count: Int?,
    val unviewed_students: List<String>?,
    val unviewed_count: Int?
)