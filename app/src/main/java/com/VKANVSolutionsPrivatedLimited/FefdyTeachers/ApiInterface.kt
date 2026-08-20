package com.VKANVSolutionsPrivatedLimited.FefdyTeachers

import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.ActivityDetailModel
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.AdminDataModel
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.AttendanceReportResponse
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.AttendenceEntryRequest
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.DaysListModel
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.EditResponse
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.MarkAsReadRequest
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.NotificationResponse
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.ParentTeacherHistoryModel
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.ProfileResponse
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.StudentAttendanceResponse
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.StudentListModel
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.StudentNotificationResponse
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.StudentResponse
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.SubjectWiseResponse
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.TestFiles
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.VideoDurationModel
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.Body
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part


interface ApiInterface {

    @FormUrlEncoded
    @POST("login")
    suspend fun login(
        @Field("username") username: String,
        @Field("password") password: String,
        @Field("devicetoken") devicetoken: String,
        @Field("logfornext") logfornext: String
    ): LoginResponse

    @FormUrlEncoded
    @POST("profile")
    suspend fun profile(
        @Field("userid") userid: String,
        @Field("token") accesstoken: String
    ) : ProfileResponse

    @Multipart
    @POST("editprofile")
    suspend fun editProfile(
        @Part("userid") userid: RequestBody,
        @Part("phonenumber") phonenumber: RequestBody,
        @Part("address") address: RequestBody,
        @Part profileimage: MultipartBody.Part?,
        @Part("token") accesstoken: RequestBody

    ): EditResponse

    @FormUrlEncoded
    @POST("accountdeletion")
    suspend fun accountdeletion(
        @Field("userid") userid: String,
        @Field("token") accesstoken: String
    ): HashMap<String, String>



    @FormUrlEncoded
    @POST("admindata")
    suspend fun adminData(
        @Field("userid") userid: String,
        @Field("token") accesstoken: String
    ): AdminDataModel


    @FormUrlEncoded
    @POST("classwiseactivity")
    suspend fun classWiseApi(
        @Field("userid") userid: String,
        @Field("token") accesstoken: String,
        @Field("standard") standard: String,
        @Field("section") section: String,
        @Field("from") from: String,
        @Field("to") to: String

    ): ActivityReportResponse


    @FormUrlEncoded
    @POST("activitydetail")
    suspend fun activityDetail(
        @Field("userid") userid: String,
        @Field("studentid") studentid: String,
        @Field("subject") subject: String,
        @Field("token") accesstoken: String,

    ): ActivityDetailModel


    @FormUrlEncoded
    @POST("subjectwiseactivity")
    suspend fun getSubjectWiseActivity(
        @Field("userid") userid: String,
        @Field("standard") standard: String,
        @Field("section") section: String,
        @Field("subject") subject: String,
        @Field("token") token: String
    ): SubjectWiseResponse

    @FormUrlEncoded
    @POST("yourtasks")
    suspend fun yourTasks(
        @Field("userid") userid: String,
        @Field("type") type: String,
        @Field("taskid") taskid: String,
        @Field("status") status: String,
        @Field("remarks") remarks: String,
        @Field("token") token: String
    ): YourTaskModel


    @FormUrlEncoded
    @POST("leaverequest")
    suspend fun leaveRequest(
        @Field("userid") userid: String,
        @Field("leavetype") leavetype: String,
        @Field("from") from: String,
        @Field("to") to: String,
        @Field("reason") reason: String,
        @Field("type") type: String,
        @Field("token") token: String,
    ): LeaveRequestModel


    @FormUrlEncoded
    @POST("syllabusstatus")
    suspend fun syllabusStatus(
        @Field("userid") userid: String,
        @Field("standard") standard: String,
        @Field("section") section: String,
        @Field("subject") subject: String,
        @Field("type") type: String,
        @Field("chapterid") chapterid: String,
        @Field("status") status: String,
        @Field("batch") batch: String,
        @Field("token") token: String,
    ): SyllabusStatusResponse


    @FormUrlEncoded
    @POST("notification")
    suspend fun notification(
        @Field("userid") userid: String,
        @Field("token") token: String,
    ): NotificationResponse


    @FormUrlEncoded
    @POST("dayslist")
    suspend fun daysList(
        @Field("userid") userid: String,
        @Field("standard") standard: String,
        @Field("token") token: String,
    ): DaysListModel


    @FormUrlEncoded
    @POST("timetable")
    suspend fun timetable(
        @Field("userid") userid: String,
        @Field("standard") standard: String,
        @Field("section") section: String,
        @Field("day") day: String,
        @Field("token") token: String,
    ): TimeTableModel


    @FormUrlEncoded
    @POST("forgotpassword")
    suspend fun forgotpassword(
        @Field("email") email: String
    ): HashMap<String,String>

    @FormUrlEncoded
    @POST("verifyotp")
    suspend fun verifyotp(
        @Field("email") email: String,
        @Field("otp") otp :String

    ): HashMap<String,String>

    @FormUrlEncoded
    @POST("updatepassword")
    suspend fun updatepassword(
        @Field("email") email: String,
        @Field("password") password: String,
        @Field("password_confirmation") confirmpassword: String
    ): HashMap<String,String>

    @FormUrlEncoded
    @POST("accountdeletion")
    suspend fun accountDeletion(
        @Field("userid") userid: String,
        @Field("token") token: String,
    ): HashMap<String,String>


    @FormUrlEncoded
    @POST("logout")
    suspend fun Logout(
        @Field("userid") userid: String,
        @Field("token") accesstoken: String
    ): HashMap<String, String>



/*
        @POST("sentnotification")
        suspend fun studentNotificationRequest(
            @Body request: StudentNotificationRequest
        ): StudentNotificationResponse
*/

   /* @FormUrlEncoded
    @POST("sentnotification")
    suspend fun studentNotificationRequest(
        @Field("token") accesstoken: RequestBody,
        @Field("standard") standard: RequestBody,
        @Field("section") section: RequestBody,
        @Field("title") title: RequestBody,
        @Field("message") message: RequestBody,
        @Field("student") student: RequestBody,
        @Field("sentfiles") sentfiles: List<MultipartBody.Part>
    ): HashMap<String,String>
*/

    @Multipart
    @POST("sentnotification-files")
    suspend fun studentNotificationRequest(
        @Part("token") accesstoken: RequestBody,
        @Part("standard") standard: RequestBody,
        @Part("section") section: RequestBody,
        @Part("title") title: RequestBody,
        @Part("message") message: RequestBody,
        @Part("student") student: RequestBody,
        @Part sentfiles: List<MultipartBody.Part>

    ): StudentNotificationResponse







    @FormUrlEncoded
    @POST("studentlist")
    suspend fun studentList(
        @Field("standard") standard: String,
        @Field("section") section: String,
        @Field("token") accesstoken: String
    ): StudentResponse

    @FormUrlEncoded
    @POST("studentslist")
    suspend fun studentListForChats(
        @Field("token") accesstoken: String
    ): StudentListModel


    @FormUrlEncoded
    @POST("chathistory")
    suspend fun getChats(
        @Field("token") accesstoken: String,
        @Field("studentid") studentId: String
    ): ParentTeacherHistoryModel

    @FormUrlEncoded
    @POST("chatrequest")
    suspend fun sendChat(
        @Field("token") accesstoken: String,
        @Field("studentid") studentId: String,
        @Field("message") message: String,
    ): ParentTeacherHistoryModel

    @POST("readstatus")
    suspend fun markAsRead(
        @Body request: MarkAsReadRequest
    ): HashMap<String,String>





    @Multipart
    @POST("testsentnotify")
    suspend fun sendFiles(
        @Part("token") accesstoken: RequestBody,
        @Part sentfiles: List<MultipartBody.Part>
    ): TestFiles




    @FormUrlEncoded
    @POST("chapterwatchhistory")
    suspend fun videoTracking(
        @Field("token") accesstoken: String,
        @Field("standard") standard: String,
        @Field("subject") subject: String,
        @Field("studentid") studentId: String,

    ): VideoDurationModel



    @POST("attendanceentry")
    suspend fun attendenceEntry(
        @Body request: AttendenceEntryRequest)
    : HashMap<String,String>

    @FormUrlEncoded
    @POST("attendencereport")
    suspend fun attendenceReport(
        @Field("token") accesstoken: String,
        @Field("standard") standard: String,
        @Field("section") section: String,
        @Field("from_month") from_month: String,
        @Field("to_month") to_month: String

    ): AttendanceReportResponse

    @FormUrlEncoded
    @POST("attendancestudents")
    suspend fun attendanceList(
        @Field("token") accesstoken: String ,
        @Field("standard") standard: String,
        @Field("section") section: String,
        @Field("date") date: String,
    ): StudentAttendanceResponse



    @FormUrlEncoded
    @POST("notification/historyList")
    suspend fun notificationHistoryList(
        @Field("token") token: String,
        @Field("month_id") monthId: Int
    ): NotificationHistoryResponse

    @FormUrlEncoded
    @POST("notification/getStudentList")
    suspend fun getStudentList(
        @Field("token") token: String,
        @Field("notification_id") notificationId: Int,
        @Field("type") type: String = "student"
    ): StudentListResponse






}

