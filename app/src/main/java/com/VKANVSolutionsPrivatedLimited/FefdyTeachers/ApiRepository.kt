package com.VKANVSolutionsPrivatedLimited.FefdyTeachers

import android.content.ContentValues
import android.util.Log
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.AdminDataModel
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.EditResponse
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.ProfileResponse
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.HttpException

class ApiRepository {


    suspend fun login(
        username: String,
        password: String,
        devicetoken: String,
        logfornext: String
    ): LoginResponse? {
        return try {

            RetrofitClient.apiService.login(username, password, devicetoken, logfornext)

        } catch (e: HttpException) {

            e.printStackTrace() // Print the stack trace for debugging purposes
            null // Return null to indicate an error condition
        } catch (e: Throwable) {

            e.printStackTrace() // Print the stack trace for debugging purposes
            null // Return null to indicate an error condition
        }
    }






    suspend fun profile(userid: String, accesstoken: String): ProfileResponse? {
        return try {

            RetrofitClient.apiService.profile(userid, accesstoken)
        } catch (e: HttpException) {

            e.printStackTrace() // Print the stack trace for debugging purposes
            null // Return null to indicate an error condition
        } catch (e: Throwable) {

            e.printStackTrace() // Print the stack trace for debugging purposes
            null // Return null to indicate an error condition
        }
    }

    suspend fun EditProfile(
        userid: RequestBody,
        phonenumber: RequestBody,
        address: RequestBody,
        imagePart: MultipartBody.Part?,
        accesstoken: RequestBody
    ): EditResponse? {
        return try {

            RetrofitClient.apiService.editProfile(
                userid,
                phonenumber,
                address,
                imagePart,
                accesstoken
            )
        } catch (e: HttpException) {

            e.printStackTrace() // Print the stack trace for debugging purposes
            null // Return null to indicate an error condition
        } catch (e: Throwable) {

            e.printStackTrace() // Print the stack trace for debugging purposes
            null // Return null to indicate an error condition
        }
    }


    suspend fun accountdeletion(user_id: String, accesstoken: String): HashMap<String, String>? {
        return try {

            Log.e("TAG", "accountdeletion::::::::::paramsfromApiRepository$user_id")
            RetrofitClient.apiService.accountdeletion(user_id, accesstoken)
        } catch (e: HttpException) {
            e.printStackTrace() // Print the stack trace for debugging purposes
            null
        } catch (e: Throwable) {
            e.printStackTrace() // Print the stack trace for debugging purposes
            null // Return null to indicate an error condition
        }
    }


}

