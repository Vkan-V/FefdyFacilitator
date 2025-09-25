package com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model

import com.google.gson.annotations.SerializedName

data class ParentTeacherHistoryModel(
    @SerializedName("status") val status: String,
    @SerializedName("message") val message: String,
    @SerializedName("messagelist") val messagelist: List<MessageItem>
)

data class MessageItem(
    @SerializedName("message") val message: String,
    @SerializedName("from_usertype") val fromUsertype: String,
    @SerializedName("to_usertype") val toUsertype: String,
    @SerializedName("sent_time") val sentTime: String,
    @SerializedName("messageid") val messageId: String,
    @SerializedName("read_status") val readStatus: String
)

