package com.VKANVSolutionsPrivatedLimited.FefdyTeachers

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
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
import kotlinx.coroutines.launch
import okhttp3.MultipartBody
import okhttp3.RequestBody


class MainViewModel(application: Application, private val repository: DataRepository) : AndroidViewModel(application) {

    fun getClassWiseActivity(
        userId: String,
        token: String,
        standard: String,
        section: String,
        from: String,
        to: String
    ): LiveData<ActivityReportResponse> {
        val data = MutableLiveData<ActivityReportResponse>()

        viewModelScope.launch {
            val response = repository.getClassWiseActivity(userId, token, standard, section, from, to)
            Log.e("MainViewModel", "API Response::MainViewModel::$response")
            response?.let {
                data.postValue(it)
            }
        }
        return data
    }



    fun getSubjectWiseActivity(
        userId: String,
        standard: String,
        section: String,
        subject: String,
        token: String
    ): LiveData<SubjectWiseResponse> {
        val data = MutableLiveData<SubjectWiseResponse>()

        viewModelScope.launch {
            val response = repository.getSubjectWiseActivity(userId, standard, section, subject, token)
            Log.e("MainViewModel", "SubjectWiseResponse: $response")
            data.postValue(response!!)
        }
        return data
    }


    fun yourTasks(userid: String, type: String, taskid: String, status: String, remarks: String, token: String): LiveData<YourTaskModel> {
        val data = MutableLiveData<YourTaskModel>()
        viewModelScope.launch {
            val response = repository.yourTasks(userid, type, taskid, status, remarks, token)
            Log.e("MainViewModel", "yourTasks:::::$response")
            data.postValue(response!!)
        }
        return data
    }

    fun leaveRequest(userid: String, leavetype: String, from: String, to: String, reason: String, type: String, token: String): LiveData<LeaveRequestModel> {
        val data = MutableLiveData<LeaveRequestModel>()
        viewModelScope.launch {
            val response = repository.leaveRequest(userid, leavetype, from, to, reason,type,token)
            Log.e("MainViewModel", "leaverequest:::::$response")
            data.postValue(response!!)
        }
        return data
    }


    fun syllabusStatus(userid: String, standard: String, section: String, subject: String, type: String, chapterid: String, status: String, batch : String ,token : String): LiveData<SyllabusStatusResponse> {
        val data = MutableLiveData<SyllabusStatusResponse>()
        viewModelScope.launch {
            val response = repository.syllabusStatus(userid,standard,section,subject,type,chapterid,status,batch,token)
            Log.e("MainViewModel", "syllabusStatus:::::$response")
            data.postValue(response!!)
        }
        return data
    }

    fun notification(userid: String, token: String): LiveData<NotificationResponse> {
        val data = MutableLiveData<NotificationResponse>()
        viewModelScope.launch {
            val response = repository.notification(userid,token)
            Log.e("MainViewModel", "notification:::::$response")
            data.postValue(response!!)
        }
        return data
    }


    fun adminData(userid: String, token: String): LiveData<AdminDataModel> {
        val data = MutableLiveData<AdminDataModel>()
        viewModelScope.launch {
            try {
                val response = repository.adminData(userid, token)
                Log.e("MainViewModel", "adminData:::::$response")

                if (response != null) {
                    data.postValue(response!!)
                } else {
                    Log.e("MainViewModel", "adminData response is null")
                    // Handle null response
                }
            } catch (e: Exception) {
                Log.e("MainViewModel", "Error fetching adminData", e)
                // Handle the error (e.g., show an error message to the user)
            }
        }
        return data
    }



    fun activityDetail(userid: String,  studentId: String, subject: String, token: String): LiveData<ActivityDetailModel> {
        val data = MutableLiveData<ActivityDetailModel>()
        viewModelScope.launch {
            val response = repository.activityDetail(userid,studentId,subject,token)
            Log.e("MainViewModel", "activityDetail:::::$response")
            data.postValue(response!!)
        }
        return data
    }


    fun daysList(userid: String,standard:String, token: String): LiveData<DaysListModel> {
        val data = MutableLiveData<DaysListModel>()

        viewModelScope.launch {
            val response = repository.daysList(userid,standard, token)
            Log.e("MainViewModel", "daysList:::::$response")
            data.postValue(response!!)
        }
        return data
    }

/*
    fun timetable(userid: String,standard:String, section:String,day:String ,token: String): LiveData<TimeTableModel> {
        val data = MutableLiveData<TimeTableModel>()
        viewModelScope.launch {
            val response = repository.timetable(userid,standard,section, day,  token)
            Log.e("MainViewModel", "timetable:::::$response")
            data.postValue(response!!)
        }

        Log.e("MainViewModel", "timetable::::data$data")
        return data
    }
*/


    fun timetable(userid: String, standard: String, section: String, day: String, token: String): LiveData<TimeTableModel?> {
        val data = MutableLiveData<TimeTableModel?>()
        viewModelScope.launch {
            val response = try {
                repository.timetable(userid, standard, section, day, token)
            } catch (e: Exception) {
                Log.e("MainViewModel", "Error fetching timetable: ${e.message}")
                null // Handle the exception by returning null
            }

            Log.e("MainViewModel", "timetable response: $response")
            data.postValue(response) // No need to force unwrap response, it can be null
        }

        return data
    }



    fun forgotpassword(email: String): MutableLiveData<HashMap<String, String>> {
        val data = MutableLiveData<HashMap<String,String>>()
        viewModelScope.launch {
            val response = repository.forgotpassword(email)
            Log.e("MainViewModel", "forgotpassword:::::$response")
            data.postValue(response!!)
        }
        return data
    }

    fun verifyotp(email: String, otp :String): MutableLiveData<HashMap<String, String>> {
        val data = MutableLiveData<HashMap<String,String>>()
        viewModelScope.launch {
            val response = repository.verifyotp(email, otp)
            Log.e("MainViewModel", "verifyotp:::::$response")
            data.postValue(response!!)
        }
        return data
    }

    fun updatePassword(email: String, password :String, confirmpassword :String): MutableLiveData<HashMap<String, String>> {
        val data = MutableLiveData<HashMap<String,String>>()
        viewModelScope.launch {
            val response = repository.updatePassword(email, password, confirmpassword)
            Log.e("MainViewModel", "updatePassword:::::$response")
            data.postValue(response!!)
        }
        return data
    }

    fun accountDeletion(userid: String, token :String): MutableLiveData<HashMap<String, String>> {
        val data = MutableLiveData<HashMap<String,String>>()
        viewModelScope.launch {
            val response = repository.accountDeletion(userid, token)
            Log.e("MainViewModel", "accountDeletion:::::$response")
            data.postValue(response!!)
        }
        return data
    }

    fun logOut(userid: String, token :String): MutableLiveData<HashMap<String, String>> {
        val data = MutableLiveData<HashMap<String,String>>()
        viewModelScope.launch {
            val response = repository.logOut(userid, token)
            Log.e("MainViewModel", "logOut:::::$response")
            data.postValue(response!!)
        }
        return data
    }

    fun studentList(standard: String,section: String,  token :String): MutableLiveData<StudentResponse?> {
        val data = MutableLiveData<StudentResponse?>()
        viewModelScope.launch {
            val response = repository.studentList(standard,section, token)
            Log.e("MainViewModel", "studentList:::::$response")
            data.postValue(response!!)
        }
        return data
    }


    fun studentNotificationRequest(
        token: RequestBody, standard: RequestBody, section: RequestBody,
        title:RequestBody, message: RequestBody, student: RequestBody, sentfiles: List<MultipartBody.Part>
    ): MutableLiveData<StudentNotificationResponse> {
        val data = MutableLiveData<StudentNotificationResponse>()
        viewModelScope.launch {
            try {
                val response = repository.studentNotificationRequest(token,standard,section,title,message,student,sentfiles)
                Log.e("MainViewModel", "studentNotificationRequest Response:::::$response")

                // Post the response only if it's not null
                if (response != null) {
                    data.postValue(response!!)
                } else {
                    Log.e("MainViewModel", "Received null response from repository")
                    // Optionally, you can post a default value or handle this case as needed
                  //  data.postValue(hashMapOf("error" to "Response is null"))

                    data.postValue(response!!)
                }
            } catch (e: Exception) {
                Log.e("MainViewModel", "API Error: ${e.localizedMessage}")
                // Optionally, you can post an error message or handle the exception
                data.postValue(hashMapOf("error" to "API Error: ${e.localizedMessage}"))
            }
        }
        return data
    }




    fun studentListForChats( token :String): MutableLiveData<StudentListModel?> {
        val data = MutableLiveData<StudentListModel?>()
        viewModelScope.launch {
            val response = repository.studentListForChats( token)
            Log.e("MainViewModel", "studentList:::::$response")
            data.postValue(response!!)
        }
        return data
    }


    fun getChats( token :String, studentId: String): MutableLiveData<ParentTeacherHistoryModel?> {
        val data = MutableLiveData<ParentTeacherHistoryModel?>()
        viewModelScope.launch {
            val response = repository.getChats( token,studentId)
            Log.e("MainViewModel", "studentList:::::$response")
            data.postValue(response!!)
        }
        return data
    }

    fun markAsRead( markAsReadRequest: MarkAsReadRequest): MutableLiveData<HashMap<String, String>> {
        val data = MutableLiveData<HashMap<String,String>>()
        viewModelScope.launch {
            val response = repository.markAsRead( markAsReadRequest)
            Log.e("MainViewModel", "studentList:::::$response")
            data.postValue(response!!)
        }
        return data
    }



    fun sendChat( token :String, studentId: String,message :String): MutableLiveData<ParentTeacherHistoryModel?> {
        val data = MutableLiveData<ParentTeacherHistoryModel?>()
        viewModelScope.launch {
            val response = repository.sendChat( token,studentId,message)
            Log.e("MainViewModel", "studentList:::::$response")
            data.postValue(response!!)
        }
        return data
    }




    fun videoTracking( token :String , standard :String, subject :String, studentId :String): MutableLiveData<VideoDurationModel?> {
        val data = MutableLiveData<VideoDurationModel?>()
        viewModelScope.launch {
            val response = repository.videoTracking(token, standard,subject,studentId)
            Log.e("MainViewModel", "studentList:::::$response")
            data.postValue(response!!)
        }
        return data
    }



    fun attendenceEntry(attendenceEntryRequest: AttendenceEntryRequest): MutableLiveData<HashMap<String,String>?> {
        val data = MutableLiveData<HashMap<String,String>?>()
        viewModelScope.launch {
            val response = repository.attendenceEntry(attendenceEntryRequest)
            Log.e("MainViewModel", "attendenceEntry:::::$response")
            data.postValue(response!!)
        }
        return data
    }

    fun getAttendenceReport( token :String,standard: String,section: String, fromMonth :String , toMonth :String): MutableLiveData<AttendanceReportResponse?> {
        val data = MutableLiveData<AttendanceReportResponse?>()
        viewModelScope.launch {
            val response = repository.getAttendenceReport(token, standard,section, fromMonth, toMonth)
            Log.e("MainViewModel", "studentList:::::$response")
            data.postValue(response!!)
        }
        return data
    }

    fun getStudentAttendanceList(token :String , standard: String,section: String,date :String  ): MutableLiveData<StudentAttendanceResponse?> {
        val data = MutableLiveData<StudentAttendanceResponse?>()
        viewModelScope.launch {
            val response = repository.getStudentAttendanceList(token,standard,section, date)
            Log.e("MainViewModel", "studentList:::::$response")
            data.postValue(response!!)
        }
        return data
    }




    fun notificationHistoryList(token: String, monthId: Int): LiveData<NotificationHistoryResponse> {
        val data = MutableLiveData<NotificationHistoryResponse>()
        viewModelScope.launch {
            val response = repository.notificationHistoryList(token, monthId)
            data.postValue(response!!)
        }
        return data
    }

    fun getStudentList(
        token: String,
        notificationId: Int,
        type: String = "student"
    ): LiveData<StudentListResponse> {
        val data = MutableLiveData<StudentListResponse>()
        viewModelScope.launch {
            val response = repository.getStudentList(token, notificationId, type)
            data.postValue(response!!)
        }
        return data
    }







}

private fun <T> MutableLiveData<T>.postValue(hashMapOf: HashMap<String, String>) {

}
