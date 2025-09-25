package com.VKANVSolutionsPrivatedLimited.FefdyTeachers

object GetSet {
    private var userid: String = ""
    private var std: String = ""
    private var accesstoken: String = ""
    private var name: String = ""
    private var sec: String = ""
    private var username: String = ""
    private var password: String = ""
    private var schoolname: String = ""
    private var majorStandard: String = ""

    var isChatGpt: Boolean = false
    var isToggleButtonEnabled: Boolean = false

    var accountStatus: Boolean = false

    fun getUserid(): String {
        return userid
    }

    fun setUserid(_user_id: String) {
        userid = _user_id
    }

    fun getStd(): String {
        return std
    }

    fun setStd(_std: String) {
        std = _std
    }

    fun getAccessToken(): String {
        return accesstoken
    }

    fun setAccessToken(_accesstoken: String) {
        accesstoken = _accesstoken
    }


    fun getName(): String {
        return name
    }

    fun setName(_name: String) {
        name = _name
    }

    fun getSec(): String {
        return sec
    }

    fun setSec(_sec: String) {
        sec = _sec
    }

    fun getUsername(): String {
        return username
    }

    fun setUsername(_username: String) {
        username = _username
    }

    fun getPassword(): String {
        return password
    }

    fun setPassword(_password: String) {
        password = _password
    }


    fun getSchoolName(): String {
        return username
    }

    fun setSchoolName(schoolname: String) {
        username = schoolname
    }

    fun getMajorStandard(): String {
        return schoolname
    }

    fun setMajorStandard(majorStandard: String) {
        schoolname = majorStandard
    }




}
