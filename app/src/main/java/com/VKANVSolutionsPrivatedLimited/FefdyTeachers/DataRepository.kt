package com.VKANVSolutionsPrivatedLimited.FefdyTeachers

import android.util.Log
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.ActivityDetailModel
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.AdminDataModel
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.AttendanceReportResponse
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.AttendenceEntryRequest
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.DaysListModel
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.MarkAsReadRequest
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.NotificationResponse
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.ParentTeacherHistoryModel
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.StudentAttendanceResponse
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.StudentListModel
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.StudentNotificationResponse
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.StudentResponse
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.SubjectWiseResponse
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.TestFiles
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.VideoDurationModel
import okhttp3.MultipartBody
import okhttp3.RequestBody

class DataRepository {

    private val apiService = RetrofitClient.apiService
    private val TAG = "DataRepository"

    suspend fun getClassWiseActivity(
        userid: String,
        token: String,
        standard: String,
        section: String,
        from: String,
        to: String
    ): ActivityReportResponse? {
        return try {
            apiService.classWiseApi(userid, token, standard, section, from, to)
        } catch (e: Exception) {
            // Handle error
            null
        }
    }


    suspend fun activityDetail(userid: String, studentId : String, subject : String, token: String): ActivityDetailModel? {
        return try {

            apiService.activityDetail(userid,studentId,subject,token)

        } catch (e: Exception) {
            // Handle error
            null
        }
    }

    suspend fun getSubjectWiseActivity(userid: String, standard: String, section: String, subject: String, token: String): SubjectWiseResponse? {
        Log.e("TAG", "getSubjectWiseActivity params - userid: $userid, standard: $standard, section: $section, subject: $subject, token: $token")

        return try {
            val response = apiService.getSubjectWiseActivity(userid, standard, section, subject, token)
            Log.e("TAG", "API Response: $response")
            response
        } catch (e: Exception) {
            Log.e("TAG", "API Error: ${e.localizedMessage}")
            null
        }
    }



    suspend fun yourTasks(userid: String, type: String, taskid: String, status: String, remarks: String, token: String): YourTaskModel? {


        Log.e("TAG", "yourTasks::::::::::::$userid")
        Log.e("TAG", "yourTasks::::::::::::$type")
        Log.e("TAG", "yourTasks::::::::::::$taskid")
        Log.e("TAG", "yourTasks::::::::::::$status")
        Log.e("TAG", "yourTasks::::::::::::$remarks")
        Log.e("TAG", "yourTasks::::::::::::$token")

        return try {
            val response = apiService.yourTasks(userid, type, taskid, status, remarks,token)
            Log.e("TAG", "API Response::::::yourtask::$response")
            response
        } catch (e: Exception) {
            Log.e("TAG", "API Error: ${e.localizedMessage}")
            null
        }
    }

    suspend fun leaveRequest(userid: String, leavetype: String, from: String, to: String, reason: String, type: String, token: String): LeaveRequestModel? {


        return try {
            val response = apiService.leaveRequest(userid, leavetype, from, to, reason,type,token)
            Log.e("TAG", "API Response::leaverequest:: $response")
            response
        } catch (e: Exception) {
            Log.e("TAG", "API Error: ${e.localizedMessage}")
            null
        }
    }

    suspend fun syllabusStatus(userid: String, standard: String, section: String, subject: String, type: String, chapterid: String, status: String, batch: String,token : String): SyllabusStatusResponse? {


        return try {
            val response = apiService.syllabusStatus(userid,standard,section,subject,type,chapterid,status,batch, token)
            Log.e("TAG", "API Response::syllabusStatus:: $response")
            response
        } catch (e: Exception) {
            Log.e("TAG", "API Error: ${e.localizedMessage}")
            null
        }
    }


    suspend fun notification(userid: String, token: String): NotificationResponse? {

        return try {
            val response = apiService.notification(userid,token)
            Log.e("TAG", "API Response::syllabusStatus:: $response")
            response
        } catch (e: Exception) {
            Log.e("TAG", "API Error: ${e.localizedMessage}")
            null
        }
    }

    suspend fun adminData(userid: String, token: String): AdminDataModel? {

        return try {
            val response = apiService.adminData(userid,token)
            Log.e(TAG, "API Response::adminData:: $response")
            response
        } catch (e: Exception) {
            Log.e(TAG, "API Error: ${e.localizedMessage}")
            null
        }
    }

    suspend fun daysList(userid: String, standard: String, token: String): DaysListModel? {

        return try {
            val response = apiService.daysList(userid,standard, token)
            Log.e(TAG, "API Response::adminData:: $response")
            response
        } catch (e: Exception) {
            Log.e(TAG, "API Error: ${e.localizedMessage}")
            null
        }
    }

    suspend fun timetable(userid: String, standard: String, section: String, day: String ,token: String): TimeTableModel? {

        return try {
            val response = apiService.timetable(userid,standard,section, day, token)
            Log.e(TAG, "API Response::adminData::::$response")
            response
        } catch (e: Exception) {
            Log.e(TAG, "API Error: ${e.localizedMessage}")
            null
        }
    }


    suspend fun forgotpassword(email: String): HashMap<String,String>? {

        return try {
            val response = apiService.forgotpassword(email)
            Log.e(TAG, "API Response::adminData:: $response")
            response
        } catch (e: Exception) {
            Log.e(TAG, "API Error: ${e.localizedMessage}")
            null
        }
    }


    suspend fun verifyotp(email: String, otp :String): HashMap<String,String>? {

        return try {
            val response = apiService.verifyotp(email, otp)
            Log.e(TAG, "API Response::adminData:: $response")
            response
        } catch (e: Exception) {
            Log.e(TAG, "API Error: ${e.localizedMessage}")
            null
        }
    }

    suspend fun updatePassword(email: String, password :String, confirmpassword :String): HashMap<String,String>? {

        return try {
            val response = apiService.updatepassword(email, password,confirmpassword)
            Log.e(TAG, "API Response::adminData:: $response")
            response
        } catch (e: Exception) {
            Log.e(TAG, "API Error: ${e.localizedMessage}")
            null
        }
    }

    suspend fun accountDeletion(userid: String, token :String): HashMap<String,String>? {

        return try {
            val response = apiService.accountDeletion(userid,token)
            Log.e(TAG, "API Response::accountDeletion:: $response")
            response
        } catch (e: Exception) {
            Log.e(TAG, "API Error: ${e.localizedMessage}")
            null
        }
    }

    suspend fun logOut(userid: String, token :String): HashMap<String,String>? {

        return try {
            val response = apiService.Logout(userid,token)
            Log.e(TAG, "API Response::logOut:::$response")
            response
        } catch (e: Exception) {
            Log.e(TAG, "API Error: ${e.localizedMessage}")
            null
        }
    }

    suspend fun studentList(standard: String, section :String,  token :String): StudentResponse? {

        return try {
            val response = apiService.studentList(standard, section, token)
            Log.e(TAG, "API Response::studentList::$response")
            response
        } catch (e: Exception) {
            Log.e(TAG, "API Error::${e.localizedMessage}")
            null
        }
    }


    suspend fun studentNotificationRequest(
        token: RequestBody, standard: RequestBody, section: RequestBody,
        title: RequestBody, message: RequestBody, student: RequestBody, sentfiles: List<MultipartBody.Part>
    ): StudentNotificationResponse? {


        return try {
            val response = apiService.studentNotificationRequest(token,standard,section,title,message,student,sentfiles)
            Log.e(TAG, "API Response::studentNotificationRequest:::$response")
            response
        } catch (e: Exception) {
            Log.e(TAG, "API Error:::${e.localizedMessage}")
            null
        }
    }

    suspend fun studentListForChats( token :String): StudentListModel? {

        return try {
            val response = apiService.studentListForChats(token)
            Log.e(TAG, "API Response::studentListforChat::$response")
            response
        } catch (e: Exception) {
            Log.e(TAG, "API Error::${e.localizedMessage}")
            null
        }
    }

    suspend fun getChats( token :String, studentId: String ): ParentTeacherHistoryModel? {

        return try {
            val response = apiService.getChats(token,studentId)
            Log.e(TAG, "API Response::studentListforChat::$response")
            response
        } catch (e: Exception) {
            Log.e(TAG, "API Error::${e.localizedMessage}")
            null
        }
    }

    suspend fun markAsRead( markAsReadRequest: MarkAsReadRequest ): HashMap<String,String>? {

        return try {
            val response = apiService.markAsRead(markAsReadRequest)
            Log.e(TAG, "API Response::studentListforChat::$response")
            response
        } catch (e: Exception) {
            Log.e(TAG, "API Error::${e.localizedMessage}")
            null
        }
    }


    suspend fun sendChat( token :String, studentId: String, message :String ): ParentTeacherHistoryModel? {

        return try {
            val response = apiService.sendChat(token,studentId,message)
            Log.e(TAG, "API Response::studentListforChat::$response")
            response
        } catch (e: Exception) {
            Log.e(TAG, "API Error::${e.localizedMessage}")
            null
        }
    }


    suspend fun sendFiles(token: RequestBody, sentfiles: List<MultipartBody.Part>): TestFiles? {

        return try {
            val response = apiService.sendFiles(token,sentfiles)
            Log.e(TAG, "API Response::sendFiles::$response")
            response
        } catch (e: Exception) {
            Log.e(TAG, "API Error::${e.localizedMessage}")
            null
        }
    }

    suspend fun videoTracking( token :String , standard :String,subject :String, studentId :String ): VideoDurationModel? {

        return try {
            val response = apiService.videoTracking(token, standard,subject,studentId)
            Log.e(TAG, "API Response::videoTracking::$response")
            response
        } catch (e: Exception) {
            Log.e(TAG, "API Error::${e.localizedMessage}")
            null
        }
    }

    suspend fun attendenceEntry(attendenceEntryRequest: AttendenceEntryRequest): HashMap<String,String>? {

        return try {
            val response = apiService.attendenceEntry(attendenceEntryRequest)
            Log.e(TAG, "API Response::attendenceEntry::$response")
            response
        } catch (e: Exception) {
            Log.e(TAG, "API Error::${e.localizedMessage}")
            null
        }
    }


    suspend fun getAttendenceReport( token :String, standard: String, section :String, fromMonth :String , toMonth :String ): AttendanceReportResponse? {

        return try {
            val response = apiService.attendenceReport(token , standard, section, fromMonth,toMonth)
            Log.e(TAG, "API Response::studentList::$response")
            response
        } catch (e: Exception) {
            Log.e(TAG, "API Error::${e.localizedMessage}")
            null
        }
    }


    suspend fun getStudentAttendanceList(token :String , standard: String,section: String,date :String): StudentAttendanceResponse? {

        return try {
            val response = apiService.attendanceList(token, standard, section,date )
            Log.e(TAG, "API Response::studentList::$response")
            response
        } catch (e: Exception) {
            Log.e(TAG, "API Error::${e.localizedMessage}")
            null
        }
    }


    suspend fun notificationHistoryList(token: String, monthId: Int): NotificationHistoryResponse? {
        return try {
            apiService.notificationHistoryList(token, monthId)
        } catch (e: Exception) {
            Log.e("TAG", "API Error: ${e.localizedMessage}")
            null
        }
    }

    suspend fun getStudentList(
        token: String,
        notificationId: Int,
        type: String = "student"
    ): StudentListResponse? {
        return try {
            apiService.getStudentList(token, notificationId, type)
        } catch (e: Exception) {
            Log.e("TAG", "API Error: ${e.localizedMessage}")
            null
        }
    }






}
